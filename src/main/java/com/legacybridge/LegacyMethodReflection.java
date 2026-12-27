package com.legacybridge;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Remapper;





public final class LegacyMethodReflection {
    private LegacyMethodReflection() {}
    private record Row(String name, String descriptor) {}
    private record Query(String owner, String original, String parameters) {}
    private record RawTarget(String owner, String descriptor, String target) {}
    private static final class Layout {
        static final Map<Query, List<Row>> ROWS = load();
    }
    private static Map<Query, List<Row>> load() {
        Map<String,String> owners = new HashMap<>();
        List<String[]> methods = new ArrayList<>();
        try (var stream = LegacyMethodReflection.class.getResourceAsStream("/assets/legacybridge/mappings/b173-to-bta.tiny")) {
            if (stream == null) return Map.of();
            try (var input = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                for (String line; (line = input.readLine()) != null;) {
                    String[] cells = line.split("\t", -1);
                    if (cells.length == 3 && cells[0].equals("c")) owners.put(cells[1],cells[2]);
                    if (cells.length == 5 && cells[0].equals("m")) methods.add(cells);
                }
            }
        } catch (IOException e) {
            Logger.warn("Cannot read legacy method reflection mappings: " + e);
            return Map.of();
        }
        Remapper descriptors = new Remapper() {
            @Override public String map(String name) { return owners.getOrDefault(name,name); }
        };
        Map<RawTarget,LinkedHashSet<String>> aliases = new HashMap<>();
        for (String[] row : methods) aliases.computeIfAbsent(new RawTarget(row[1],row[2],row[4]),k -> new LinkedHashSet<>()).add(row[3]);
        Map<Query,List<Row>> result = new HashMap<>();
        for (String[] row : methods) {



            if (aliases.get(new RawTarget(row[1],row[2],row[4])).size() > 1
                    && !(row[1].equals("mm") && row[2].equals("(I)Lsn;")
                         && row[3].equals("b") && row[4].equals("getEntityByID"))) continue;
            String owner = owners.getOrDefault(row[1],row[1]);

            if (!owner.startsWith("net/minecraft/") || row[3].startsWith("<")) continue;
            if (!row[2].startsWith("(")) continue;
            String descriptor;
            try { descriptor = descriptors.mapMethodDesc(row[2]); }
            catch (IllegalArgumentException e) { continue; }
            String parameters = descriptor.substring(0,descriptor.indexOf(')')+1);
            Query query = new Query(owner,row[3],parameters);
            Row mapped = new Row(row[4],descriptor);
            List<Row> matches = result.computeIfAbsent(query,k -> new ArrayList<>());
            if (!matches.contains(mapped)) matches.add(mapped);
        }
        return result;
    }

    public static Method getDeclaredMethod(Class<?> owner, String name, Class<?>[] params) throws NoSuchMethodException {
        try { return owner.getDeclaredMethod(name,params); }
        catch (NoSuchMethodException absent) {
            StringBuilder signature = new StringBuilder("(");
            if (params != null) for (Class<?> param : params) signature.append(Type.getDescriptor(param));
            signature.append(')');
            Query query = new Query(Type.getInternalName(owner),name,signature.toString());
            List<Row> targets = Layout.ROWS.get(query);
            if (targets == null || targets.size() != 1) throw absent;
            LinkedHashSet<Method> matches = new LinkedHashSet<>();
            for (Row row : targets) {
                boolean matchedThisRow = false;
                for (Class<?> c = owner; c != null; c = c.getSuperclass()) {
                    for (Method method : c.getDeclaredMethods()) {
                        if (method.getName().equals(row.name()) && Type.getMethodDescriptor(method).equals(row.descriptor())) {
                            matches.add(method);
                            matchedThisRow = true; break;
                        }
                    }

                    if (matchedThisRow) break;
                }
            }
            if (matches.size() == 1) return matches.iterator().next();
            throw absent;
        }
    }

}
