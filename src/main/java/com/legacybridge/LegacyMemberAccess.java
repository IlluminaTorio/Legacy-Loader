package com.legacybridge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

                                                                       
public final class LegacyMemberAccess {
    private LegacyMemberAccess() {}

    private static final Map<String, Map<String, String>> LAYOUT = load();

    private static Map<String, Map<String, String>> load() {
        var result = new HashMap<String, Map<String, String>>();
        try (var stream = LegacyMemberAccess.class.getResourceAsStream("/assets/legacybridge/mappings/beta-fields.tsv")) {
            if (stream == null) return result;
            var input = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            for (String line; (line = input.readLine()) != null;) {
                String[] row = line.split("\t", -1);
                if (row.length != 4) continue;
                Map<String,String> fields = result.computeIfAbsent(row[0], k -> new HashMap<>());
                fields.put("#" + row[1], row[3]);
                fields.put(row[2], row[3]);
            }
        } catch (IOException e) {
            Logger.warn("Cannot read Beta field layout: " + e);
        }
        return result;
    }

    public static Field field(Class<?> owner, int index) throws NoSuchFieldException {
        var layout = LAYOUT.get(owner.getName());
        if (layout != null) {
            String mapped = layout.get("#" + index);
            if (mapped == null) throw new NoSuchFieldException(owner.getName() + "#" + index);
                                                                              
                                                         
            return exact(owner, mapped);
        }
        Field[] declared = owner.getDeclaredFields();
        if (index >= 0 && index < declared.length) return declared[index];
        throw new NoSuchFieldException(owner.getName() + "#" + index);
    }

    public static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        for (Class<?> c = owner; c != null; c = c.getSuperclass()) {
            var layout = LAYOUT.get(c.getName());
            String mapped = layout == null ? name : layout.getOrDefault(name, name);
            try {
                return exact(c, mapped);
            } catch (NoSuchFieldException ignored) {
                if (!mapped.equals(name)) {
                    try { return c.getDeclaredField(name); }
                    catch (NoSuchFieldException missing) {                             }
                }
            }
        }
        throw new NoSuchFieldException(owner.getName() + "." + name);
    }

    private static Field exact(Class<?> c, String name) throws NoSuchFieldException {
                                                                           
                                                                            
                                                                              
                                                                 
        if (c == net.minecraft.src.ItemTool.class && name.equals("efficiencyOnProperMaterial"))
            return c.getDeclaredField("efficiencyOnProperMaterialField");
        try {
            return c.getDeclaredField(name);
        } catch (NoSuchFieldException absent) {
                                                                             
            if (name.equals("instance")) return c.getDeclaredField("INSTANCE");
            throw absent;
        }
    }
}
