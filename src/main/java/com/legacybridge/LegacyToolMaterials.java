package com.legacybridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

   
                                                                             
                                                                                
                                                                           
   
final class LegacyToolMaterials implements Opcodes {
    private static final String TYPE = "net/minecraft/src/EnumToolMaterial";
    private static final String DESC = "L" + TYPE + ";";
    private static final LegacyToolMaterials NONE = new LegacyToolMaterials(Map.of());
    private final Map<String, String> definitions;
    private final String table;

    private LegacyToolMaterials(Map<String, String> definitions) {
        this.definitions = definitions;
        table = String.join(";", new java.util.LinkedHashSet<>(definitions.values()));
    }

    static LegacyToolMaterials read(ZipFile jar, String root) {
        for (String prefix : new String[]{root == null ? "" : root, ""}) {
            for (String path : new String[]{"bu.class", TYPE + ".class"}) {
                ZipEntry entry = jar.getEntry(prefix + path);
                if (entry == null) continue;
                try {
                    return parse(LegacyArchiveLayout.readClass(jar, entry));
                } catch (IOException | RuntimeException e) {
                    Logger.warn("[materials] Cannot read " + entry.getName() + ": " + e);
                }
            }
        }
        return NONE;
    }

    static LegacyToolMaterials parse(byte[] source) {
        ClassNode node = new ClassNode();
        new ClassReader(source).accept(node, ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
        if (!"java/lang/Enum".equals(node.superName)) return NONE;
        Map<String, String> definitions = new LinkedHashMap<>();
        for (MethodNode m : node.methods) {
            if (!"<clinit>".equals(m.name)) continue;
            for (AbstractInsnNode n : m.instructions) {
                if (!(n instanceof FieldInsnNode f) || f.getOpcode() != PUTSTATIC
                        || !node.name.equals(f.owner) || !f.desc.equals("L" + node.name + ";")) continue;
                if (!(prev(n) instanceof MethodInsnNode ctor) || !ctor.owner.equals(node.name)
                        || !ctor.name.equals("<init>") || !ctor.desc.endsWith("Ljava/lang/String;IIIFI)V")) continue;
                AbstractInsnNode cur = ctor;
                Number[] args = new Number[5];
                for (int i = 4; i >= 0; i--) {
                    cur = prev(cur);
                    args[i] = literal(cur);
                }
                if (!(prev(cur) instanceof LdcInsnNode ldc) || !(ldc.cst instanceof String name)
                        || name.indexOf(';') >= 0 || name.indexOf(':') >= 0 || name.length() > 200
                        || java.util.Arrays.asList(args).contains(null)) continue;
                int ordinal = args[0].intValue();
                                                                                  
                                                                                         
                                                                                        
                                                                                     
                if (ordinal < 0 || ordinal > 4096 || !Float.isFinite(args[3].floatValue())) continue;
                String fieldName=switch(f.name){
                    case "a","WOOD" -> "WOOD";
                    case "b","STONE" -> "STONE";
                    case "c","IRON" -> "IRON";
                    case "d","EMERALD","DIAMOND" -> "EMERALD";
                    case "e","GOLD" -> "GOLD";
                    default -> f.name;
                };
                String spec=name + ":" + ordinal + ":" + args[1].intValue() + ":"
                        + args[2].intValue() + ":" + args[3].floatValue() + ":" + args[4].intValue();
                definitions.put(fieldName,spec);
                if(fieldName.equals("EMERALD"))definitions.put("DIAMOND",spec);
            }
        }
        return definitions.isEmpty() ? NONE : new LegacyToolMaterials(definitions);
    }

    private static AbstractInsnNode prev(AbstractInsnNode n) {
        do { if (n == null) return null; n = n.getPrevious(); } while (n != null && n.getOpcode() < 0);
        return n;
    }

    private static Number literal(AbstractInsnNode n) {
        if (n == null) return null;
        int op = n.getOpcode();
        if (op >= ICONST_M1 && op <= ICONST_5) return op - ICONST_0;
        if (op >= FCONST_0 && op <= FCONST_2) return (float) (op - FCONST_0);
        if (op == BIPUSH || op == SIPUSH) return ((IntInsnNode)n).operand;
        return n instanceof LdcInsnNode ldc && ldc.cst instanceof Number number ? number : null;
    }

    byte[] bind(byte[] mapped) {
        if (definitions.isEmpty()) return mapped;
        ClassReader reader = new ClassReader(mapped);
        if (TYPE.equals(reader.getClassName())) return mapped;
        ClassNode node = new ClassNode();
        reader.accept(node, 0);
        boolean changed = false;
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode n : method.instructions.toArray()) {
                if (n instanceof FieldInsnNode field && n.getOpcode() == GETSTATIC
                        && TYPE.equals(field.owner) && DESC.equals(field.desc)) {
                    String spec = definitions.get(field.name);
                    if (spec == null) continue;
                    method.instructions.insertBefore(n, new LdcInsnNode(spec));
                    method.instructions.set(n, new MethodInsnNode(INVOKESTATIC, TYPE, "fromLegacyDefinition",
                            "(Ljava/lang/String;)" + DESC, false));
                    changed = true;
                } else if (n instanceof MethodInsnNode call && n.getOpcode() == INVOKESTATIC
                        && TYPE.equals(call.owner) && table.length() <= 16000
                        && (call.name.equals("values") && call.desc.equals("()[" + DESC)
                          || call.name.equals("valueOf") && call.desc.equals("(Ljava/lang/String;)" + DESC))) {
                    method.instructions.insertBefore(n, new LdcInsnNode(table));
                    call.desc = call.desc.replace(")", "Ljava/lang/String;)");
                    changed = true;
                }
            }
        }
        if (!changed) return mapped;
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
