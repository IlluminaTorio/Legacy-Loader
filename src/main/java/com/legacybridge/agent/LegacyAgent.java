package com.legacybridge.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

   
                                                                             
                                                                             
                            
  
                                                 
                                                                         
   
public class LegacyAgent implements Opcodes {

    private static final String TILE_POS = "net/minecraft/core/world/pos/TilePos";
    private static final String TILE_POSC = "net/minecraft/core/world/pos/TilePosc";
    private static final String WORLD = "net/minecraft/core/world/World";
    private static final String TE = "net/minecraft/core/block/entity/TileEntity";
    private static final String BLOCK = "net/minecraft/core/block/Block";
    private static final String MATERIAL = "net/minecraft/core/block/material/Material";

    static class Bridge {
        String cls, name, desc, kind, tname, tdesc;
    }

    private static final Map<String, List<Bridge>> BRIDGES = new HashMap<String, List<Bridge>>();
    private static final Map<String, List<String[]>> TE_GETTERS = new HashMap<String, List<String[]>>();

                                                                              
                                                               
                                                                            
                                                                                   
    private static final String IDMAP = "com/legacybridge/LegacyIdMap";

                                                                                    
    private static final String[] DECOR_OVERWORLD = {
            "net/minecraft/core/world/generate/chunk/perlin/overworld/ChunkDecoratorOverworld",
            "net/minecraft/core/world/generate/chunk/perlin/overworld/b173/ChunkDecoratorOverworldB173",
            "net/minecraft/core/world/generate/chunk/perlin/overworld/woods/ChunkDecoratorOverworldWoods",
            "net/minecraft/core/world/generate/chunk/perlin/overworld/retro/ChunkDecoratorOverworldRetro",
            "net/minecraft/core/world/generate/chunk/flat/ChunkDecoratorFlat",
            "net/minecraft/core/world/generate/chunk/skyblock/ChunkDecoratorSkyblock",
    };
    private static final String[] DECOR_NETHER = {
            "net/minecraft/core/world/generate/chunk/perlin/nether/ChunkDecoratorNether",
            "net/minecraft/core/world/generate/chunk/perlin/nether/b173/ChunkDecoratorNetherB173",
            "net/minecraft/core/world/generate/chunk/skyblock/ChunkDecoratorSkyblockNether",
    };
    private static final String WORLDGEN = "com/legacybridge/LegacyWorldGen";

    public static void premain(String args, Instrumentation inst) {
        try {
            loadSpec();
        } catch (Throwable t) {
            System.err.println("[LegacyAgent] spec load failed: " + t);
            return;
        }
        int n = 0;
        for (List<Bridge> l : BRIDGES.values()) n += l.size();
        try {
            loadDonors();
        } catch (Throwable t) {
            System.err.println("[LegacyAgent] donor load failed: " + t);
        }
        System.out.println("[LegacyAgent] ready: " + n + " bridges, "
                + (TE_GETTERS.isEmpty() ? 0 : 3) + " TE getters, "
                + DONORS.size() + " donors");
        inst.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader loader, String className, Class<?> cls,
                                    ProtectionDomain pd, byte[] bytes) {
                if (bytes == null) return null;
                List<Bridge> bs = BRIDGES.get(className);
                List<String[]> getters = TE_GETTERS.get(className);
                byte[] donor = DONORS.get(className);
                if (donor != null) {
                    if (donorBlacklisted(className) || Boolean.getBoolean("legacybridge.agent.nodonors")) {
                        donor = null;
                    } else {
                        String[] wl = donorWhitelist();
                        if (wl != null) {
                            boolean ok = false;
                            for (String p : wl) {
                                if (className.startsWith(p.trim())) { ok = true; break; }
                            }
                            if (!ok) donor = null;
                        }
                    }
                }
                                                                                 
                                                                          
                                                                                
                                                                              
                                                                            
                                                                                
                                                                          
                                                         
                boolean widen = !Boolean.getBoolean("legacybridge.agent.nowiden")
                        && className != null && className.startsWith("net/minecraft/");
                if (widen) {
                    byte[] w = AccessWidener.widen(bytes);
                    if (w != null) bytes = w;
                }
                if (bs == null && getters == null && donor == null && !CTOR_PATCHES.containsKey(className)
                        && !CoreGuards.needsGuard(className)
                        && !"net/fabricmc/loader/impl/FabricLoaderImpl".equals(className)
                        && !"net/fabricmc/loader/impl/metadata/ModMetadataParser".equals(className)) {
                    return widen ? bytes : null;
                }
                try {
                    byte[] out = bytes;
                                                                       
                                                                              
                                                                            
                                                                   
                    if ("net/fabricmc/loader/impl/FabricLoaderImpl".equals(className)) {
                        out = injectBta73ClaimGuard(out);
                    }
                                                                              
                                                                      
                                                                          
                    if ("net/fabricmc/loader/impl/metadata/ModMetadataParser".equals(className)) {
                        out = injectBta73MetadataRelax(out);
                    }
                    if (donor != null) {
                        out = mergeDonor(loader, className, out, donor);
                    }
                                                                             
                    String dumpDir = System.getProperty("legacybridge.agent.dump");
                    if (dumpDir != null && (className.endsWith("/World")
                                    || className.startsWith("net/fabricmc/"))) {
                        try {
                            File d = new File(dumpDir);
                            d.mkdirs();
                            java.io.FileOutputStream fo = new java.io.FileOutputStream(
                                    new File(d, className.replace('/', '.') + ".class"));
                            fo.write(out == null ? bytes : out);
                            fo.close();
                        } catch (Throwable ignored) {
                        }
                    }
                    if (CTOR_PATCHES.containsKey(className)) {
                        out = CtorPatch.injectCtors(className, out, CTOR_PATCHES.get(className));
                    }
                    if (bs != null || getters != null) {
                        out = inject(className, out, bs, getters);
                    }
                    if (widen && out != null) {
                        try {
                            byte[] w2 = AccessWidener.widen(out);
                            if (w2 != null) out = w2;
                        } catch (Throwable t) {
                            System.err.println("[LegacyAgent] widen(merged) failed for " + className + ": " + t);
                        }
                    }
                                                                                
                                                                           
                                                                              
                                                                              
                                                      
                    if (out != null) {
                        out = CoreGuards.apply(className, out, loader);
                    }
                    return out;
                } catch (Throwable t) {
                    System.err.println("[LegacyAgent] inject failed for " + className + ": " + t);
                    return null;
                }
            }
        });
    }

                                                                              
    private static void loadSpec() throws Exception {
        String src = System.getProperty("legacybridge.agent.jar");
        ZipFile zf = null;
        if (src != null) {
            zf = new ZipFile(src);
        } else {
            java.security.CodeSource cs = LegacyAgent.class.getProtectionDomain().getCodeSource();
            if (cs != null && cs.getLocation() != null) {
                java.io.File f = new java.io.File(cs.getLocation().toURI());
                if (f.isFile()) zf = new ZipFile(f);
            }
        }
        if (zf == null) throw new IllegalStateException("agent jar not located");
        String json = null;
        Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry e = en.nextElement();
            if (e.getName().endsWith("bridge_spec.json")) {
                json = read(zf.getInputStream(e));
                break;
            }
        }
        zf.close();
        if (json == null) throw new IllegalStateException("bridge_spec.json not found");
        parseSpec(json);
    }

    static void parseSpec(String json) {
        int bi = json.indexOf("\"bridges\"");
        if (bi >= 0) {
            int lb = json.indexOf('[', bi);
            int end = matching(json, lb, '[', ']');
            String body = json.substring(lb + 1, end);
            Matcher om = Pattern.compile("\\{[^{}]*\\}").matcher(body);
            while (om.find()) {
                Map<String, String> o = fields(om.group());
                Bridge b = new Bridge();
                b.cls = o.get("cls"); b.name = o.get("name"); b.desc = o.get("desc");
                b.kind = o.get("kind"); b.tname = o.get("tname"); b.tdesc = o.get("tdesc");
                if (b.cls != null && b.name != null && b.desc != null) {
                    List<Bridge> l = BRIDGES.get(b.cls);
                    if (l == null) { l = new ArrayList<Bridge>(); BRIDGES.put(b.cls, l); }
                    l.add(b);
                }
            }
        }
        int fi = json.indexOf("\"field_rewrites\"");
        if (fi >= 0) {
            int ob = json.indexOf('{', fi);
            int end = matching(json, ob, '{', '}');
            String body = json.substring(ob + 1, end);
            Matcher mm = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
            List<String[]> g = TE_GETTERS.get(TE);
            if (g == null) { g = new ArrayList<String[]>(); TE_GETTERS.put(TE, g); }
            while (mm.find()) {
                String getter = mm.group(2);
                if (getter.equals("getLegacyX")) g.add(new String[]{"getLegacyX", "x"});
                else if (getter.equals("getLegacyY")) g.add(new String[]{"getLegacyY", "y"});
                else if (getter.equals("getLegacyZ")) g.add(new String[]{"getLegacyZ", "z"});
            }
        }
    }

    private static int matching(String s, int open, char oc, char cc) {
        int depth = 0;
        for (int i = open; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == oc) depth++;
            else if (c == cc) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return s.length() - 1;
    }

    private static Map<String, String> fields(String obj) {
        Map<String, String> out = new HashMap<String, String>();
        Matcher mm = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"([^\"]*)\"").matcher(obj);
        while (mm.find()) out.put(mm.group(1), mm.group(2));
        return out;
    }

    private static String read(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        return new String(bos.toByteArray(), "UTF-8");
    }

                                                                              
    static byte[] inject(String className, byte[] bytes, List<Bridge> bridges,
                         List<String[]> getters) {
        byte[] work = bytes;
                                                                         
                                                                                     
                                                                                   
                                                                                 
                                                                               
                                                                             
                                                                              
                                                                   
                                                                            
                                                                               
                                                                                
                                                                                
                                               
        {                           
            String hook = null;
            for (String d : DECOR_OVERWORLD) if (className.equals(d)) hook = "onDecorateOverworld";
            for (String d : DECOR_NETHER) if (className.equals(d)) hook = "onDecorateNether";
            if (hook != null && hasMethod(work, "decorate", "(Lnet/minecraft/core/world/chunk/Chunk;)V")) {
                final String h = hook;
                ClassReader crR = new ClassReader(work);
                ClassWriter cwR = new ClassWriter(crR, 0);
                crR.accept(new ClassVisitor(Opcodes.ASM9, cwR) {
                    public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        if (n.equals("decorate") && d.equals("(Lnet/minecraft/core/world/chunk/Chunk;)V")) {
                            return super.visitMethod(acc, "decorate$lbOrig", d, s, ex);
                        }
                        return super.visitMethod(acc, n, d, s, ex);
                    }
                }, 0);
                work = cwR.toByteArray();
                ClassReader crW = new ClassReader(work);
                ClassWriter cwW = new ClassWriter(crW, 0);
                crW.accept(new ClassVisitor(Opcodes.ASM9, cwW) {
                }, 0);
                MethodVisitor mv = cwW.visitMethod(ACC_PUBLIC | ACC_SYNTHETIC, "decorate",
                        "(Lnet/minecraft/core/world/chunk/Chunk;)V", null, null);
                mv.visitCode();
                mv.visitVarInsn(ALOAD, 1);
                mv.visitMethodInsn(INVOKESTATIC, WORLDGEN, h,
                        "(Lnet/minecraft/core/world/chunk/Chunk;)V", false);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 1);
                mv.visitMethodInsn(INVOKEVIRTUAL, className, "decorate$lbOrig",
                        "(Lnet/minecraft/core/world/chunk/Chunk;)V", false);
                mv.visitInsn(RETURN);
                mv.visitMaxs(0, 0);
                mv.visitEnd();
                work = cwW.toByteArray();
                System.out.println("[LegacyAgent] worldgen hook " + h + " -> " + className);
            }
        }
        ClassReader cr = new ClassReader(work);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES) {
            protected String getCommonSuperClass(String a, String b) {
                return "java/lang/Object";
            }
        };
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
        }, 0);
        int added = 0;
                                                                              
        if (bridges != null) {
            for (Bridge b : bridges) {
                if (alreadyPresent(cr, b.name, b.desc)) continue;
                MethodVisitor mv = cw.visitMethod(ACC_PUBLIC | ACC_SYNTHETIC, b.name, b.desc, null, null);
                mv.visitCode();
                genBridge(mv, b);
                mv.visitMaxs(0, 0);
                mv.visitEnd();
                added++;
            }
        }
        if (getters != null) {
            for (String[] g : getters) {
                if (alreadyPresent(cr, g[0], "()I")) continue;
                MethodVisitor mv = cw.visitMethod(ACC_PUBLIC | ACC_SYNTHETIC, g[0], "()I", null, null);
                mv.visitCode();
                mv.visitVarInsn(ALOAD, 0);
                mv.visitFieldInsn(GETFIELD, className, "tilePos", "Lnet/minecraft/core/world/pos/TilePos;");
                mv.visitMethodInsn(INVOKEVIRTUAL, "net/minecraft/core/world/pos/TilePos", g[1], "()I", false);
                mv.visitInsn(IRETURN);
                mv.visitMaxs(0, 0);
                mv.visitEnd();
                added++;
            }
        }
        if (added > 0) System.out.println("[LegacyAgent] injected " + added + " bridge method(s) into " + className);
        return cw.toByteArray();
    }

    private static boolean hasMethod(byte[] bytes, final String name, final String desc) {
        final boolean[] found = {false};
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                if (n.equals(name) && d.equals(desc)) found[0] = true;
                return null;
            }
        }, 0);
        return found[0];
    }

                                                                            
    private static int paramSlots(String desc) {
        int n = 0;
        int i = 1;
        while (desc.charAt(i) != ')') {
            char c = desc.charAt(i);
            n++;
            i++;
            if (c == 'J' || c == 'D') n++;                                            
        }
        return n;
    }

    private static boolean alreadyPresent(ClassReader cr, final String name, final String desc) {
        final boolean[] found = {false};
        cr.accept(new ClassVisitor(Opcodes.ASM9) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                if (n.equals(name) && d.equals(desc)) found[0] = true;
                return null;
            }
        }, 0);
        return found[0];
    }

    private static void genBridge(MethodVisitor mv, Bridge b) {
        String ret = retType(b.desc);
        char rc = ret.isEmpty() ? 'V' : ret.charAt(0);
        switch (b.kind) {
            case "identity": {
                                                                            
                                                                         
                mv.visitVarInsn(ALOAD, 0);
                mv.visitInsn(ARETURN);
                return;
            }
            case "set_block": {
                                                                                  
                                                                               
                                                                                  
                mv.visitVarInsn(ALOAD, 0);
                for (int i = 1; i <= 4; i++) mv.visitVarInsn(ILOAD, i);
                mv.visitMethodInsn(INVOKESTATIC, WORLDGEN, "guardedSetBlock",
                        "(L" + WORLD + ";IIII)Z", false);
                mv.visitInsn(IRETURN);
                return;
            }
            case "set_block_meta": {
                                                                                 
                                                                              
                                                                                   
                mv.visitVarInsn(ALOAD, 0);
                for (int i = 1; i <= 5; i++) mv.visitVarInsn(ILOAD, i);
                mv.visitMethodInsn(INVOKESTATIC, WORLDGEN, "guardedSetBlockAndMetadata",
                        "(L" + WORLD + ";IIIII)Z", false);
                mv.visitInsn(IRETURN);
                return;
            }
            case "set_te": {
                                                                              
                                                                               
                org.objectweb.asm.Label doSet = new org.objectweb.asm.Label();
                org.objectweb.asm.Label end = new org.objectweb.asm.Label();
                mv.visitVarInsn(ALOAD, 4);
                mv.visitJumpInsn(org.objectweb.asm.Opcodes.IFNULL, doSet);
                pos(mv, 1);
                mv.visitVarInsn(ASTORE, 50);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "getBlockType",
                        "(" + L(TILE_POSC) + ")" + L(BLOCK), false);
                mv.visitVarInsn(ASTORE, 51);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitVarInsn(ALOAD, 51);
                mv.visitVarInsn(ALOAD, 4);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "setBlockTypeEntity",
                        "(" + L(TILE_POSC) + L(BLOCK) + L(TE) + ")Z", false);
                mv.visitInsn(POP);
                mv.visitJumpInsn(org.objectweb.asm.Opcodes.GOTO, end);
                mv.visitLabel(doSet);
                pos(mv, 1);
                mv.visitVarInsn(ASTORE, 50);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "removeTileEntity",
                        "(" + L(TILE_POSC) + ")V", false);
                mv.visitLabel(end);
                mv.visitInsn(RETURN);
                return;
            }
            case "notify_change": {
                pos(mv, 1);
                mv.visitVarInsn(ASTORE, 50);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "getBlockType",
                        "(" + L(TILE_POSC) + ")" + L(BLOCK), false);
                mv.visitVarInsn(ASTORE, 51);
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitVarInsn(ALOAD, 51);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "notifyBlockChange",
                        "(" + L(TILE_POSC) + L(BLOCK) + ")V", false);
                mv.visitInsn(RETURN);
                return;
            }
            case "get_te_shim": {
                                                                                 
                org.objectweb.asm.Label notShim = new org.objectweb.asm.Label();
                mv.visitVarInsn(ALOAD, 0);
                pos(mv, 1);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, "getTileEntity",
                        "(" + L(TILE_POSC) + ")" + L(TE), false);
                mv.visitVarInsn(ASTORE, 50);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitTypeInsn(org.objectweb.asm.Opcodes.INSTANCEOF, "net/minecraft/src/TileEntity");
                mv.visitJumpInsn(org.objectweb.asm.Opcodes.IFEQ, notShim);
                mv.visitVarInsn(ALOAD, 50);
                mv.visitTypeInsn(org.objectweb.asm.Opcodes.CHECKCAST, "net/minecraft/src/TileEntity");
                mv.visitInsn(ARETURN);
                mv.visitLabel(notShim);
                mv.visitInsn(org.objectweb.asm.Opcodes.ACONST_NULL);
                mv.visitInsn(ARETURN);
                return;
            }
            case "get_id": {
                                                                                 
                                                                              
                                                                             
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ILOAD, 1);
                mv.visitVarInsn(ILOAD, 2);
                mv.visitVarInsn(ILOAD, 3);
                mv.visitMethodInsn(INVOKESTATIC, WORLDGEN, "guardedGetBlockId",
                        "(L" + WORLD + ";III)I", false);
                mv.visitInsn(IRETURN);
                return;
            }
            case "normal_cube": {
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ILOAD, 1);
                mv.visitVarInsn(ILOAD, 2);
                mv.visitVarInsn(ILOAD, 3);
                mv.visitMethodInsn(INVOKESTATIC, WORLDGEN, "guardedNormalCube",
                        "(L" + WORLD + ";III)Z", false);
                mv.visitInsn(IRETURN);
                return;
            }
            default: {
                                                                                 
                mv.visitVarInsn(ALOAD, 0);
                pos(mv, 1);
                pushRest(mv, b.desc);
                mv.visitMethodInsn(INVOKEVIRTUAL, WORLD, b.tname, b.tdesc, false);
                switch (rc) {
                    case 'V': mv.visitInsn(RETURN); break;
                    case 'J': mv.visitInsn(LRETURN); break;
                    case 'D': mv.visitInsn(DRETURN); break;
                    case 'F': mv.visitInsn(FRETURN); break;
                    case 'I':
                    case 'Z':
                    case 'B':
                    case 'S':
                    case 'C': mv.visitInsn(IRETURN); break;
                    default: mv.visitInsn(ARETURN); break;
                }
                return;
            }
        }
    }

                                                                                              
    private static void pushRest(MethodVisitor mv, String desc) {
        List<String> params = new ArrayList<String>();
        int i = 1;
        while (desc.charAt(i) != ')') {
            int j = i;
            while (desc.charAt(j) == '[') j++;
            if (desc.charAt(j) == 'L') {
                j = desc.indexOf(';', j);
                params.add(desc.substring(i, j + 1));
            } else {
                params.add(desc.substring(i, i + 1));
            }
            i = j + 1;
        }
        int slot = 4;
        for (int p = 3; p < params.size(); p++) {
            String t = params.get(p);
            char c = t.charAt(0);
            if (c == 'L' || t.startsWith("[")) { mv.visitVarInsn(ALOAD, slot); slot++; }
            else if (c == 'J') { mv.visitVarInsn(LLOAD, slot); slot += 2; }
            else if (c == 'D') { mv.visitVarInsn(DLOAD, slot); slot += 2; }
            else if (c == 'F') { mv.visitVarInsn(FLOAD, slot); slot++; }
            else { mv.visitVarInsn(ILOAD, slot); slot++; }
        }
    }

                                                        
    private static void pos(MethodVisitor mv, int slot) {
        mv.visitTypeInsn(NEW, TILE_POS);
        mv.visitInsn(DUP);
        mv.visitVarInsn(ILOAD, slot);
        mv.visitVarInsn(ILOAD, slot + 1);
        mv.visitVarInsn(ILOAD, slot + 2);
        mv.visitMethodInsn(INVOKESPECIAL, TILE_POS, "<init>", "(III)V", false);
    }

    private static String L(String internal) {
        return "L" + internal + ";";
    }

    private static String retType(String desc) {
        int i = desc.indexOf(')') + 1;
        return desc.substring(i);
    }

                                                                              
                                                                     
                                                                             
                                                                              
                                                                        
                                                                           
                                                                          
                                                                               

                                           
    private static final Map<String, byte[]> DONORS = new HashMap<String, byte[]>();
                                                                             
                                                                             
    private static final Map<String, java.util.Set<String>> DONOR_CHAIN =
                    new HashMap<String, java.util.Set<String>>();

                                                                       
                                                                            
                                                                  
    private static final Map<String, String[]> CTOR_PATCHES = new HashMap<String, String[]>();
    static {
        CTOR_PATCHES.put("net/minecraft/core/entity/EntityItem", new String[]{
                "(Lnet/minecraft/core/world/World;DDDLnet/minecraft/src/ItemStack;)V"});
    }

    private static ZipFile agentJar() throws Exception {
        String src = System.getProperty("legacybridge.agent.jar");
        if (src != null) return new ZipFile(src);
        java.security.CodeSource cs = LegacyAgent.class.getProtectionDomain().getCodeSource();
        if (cs != null && cs.getLocation() != null) {
            java.io.File f = new java.io.File(cs.getLocation().toURI());
            if (f.isFile()) return new ZipFile(f);
        }
        throw new IllegalStateException("agent jar not located");
    }

    private static void loadDonors() throws Exception {
        ZipFile zf = agentJar();
        try {
            Enumeration<? extends ZipEntry> en = zf.entries();
            String chainJson = null;
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n.startsWith("legacybridge/donors/") && n.endsWith(".class")) {
                    String target = n.substring("legacybridge/donors/".length(), n.length() - 6);
                    InputStream in = zf.getInputStream(e);
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
                    in.close();
                    DONORS.put(target, bos.toByteArray());
                } else if (n.endsWith("augment_chain.json")) {
                    chainJson = read(zf.getInputStream(e));
                }
            }
            if (chainJson != null) parseChain(chainJson);
        } finally {
            zf.close();
        }
    }

                                                                                   
    private static void parseChain(String json) {
        java.util.regex.Matcher km = java.util.regex.Pattern
                        .compile("\"([^\"]+)\"\\s*:\\s*\\[(.*?)\\]").matcher(json);
        while (km.find()) {
            String target = km.group(1);
            java.util.Set<String> members = new java.util.HashSet<String>();
            java.util.regex.Matcher mm = java.util.regex.Pattern
                            .compile("\"([^\"]+)\"").matcher(km.group(2));
            while (mm.find()) members.add(mm.group(1).replace('|', '\u0001'));
            DONOR_CHAIN.put(target, members);
        }
    }

                                                                            
                                                                             
                                                                          
                                                                              
                                                                              
                                                        
    static byte[] stubDonorMethods(byte[] donor) {
        org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
        new ClassReader(donor).accept(cn, 0);
        for (Object o : cn.methods) {
            org.objectweb.asm.tree.MethodNode mn = (org.objectweb.asm.tree.MethodNode) o;
            if (mn.name.equals("<init>") || mn.name.equals("<clinit>")) continue;                       
            if ((mn.access & ACC_ABSTRACT) != 0 || (mn.access & ACC_NATIVE) != 0) continue;                   
            org.objectweb.asm.tree.InsnList insns = new org.objectweb.asm.tree.InsnList();
            String ret = mn.desc.substring(mn.desc.indexOf(')') + 1);
            if (ret.equals("V")) {
                insns.add(new org.objectweb.asm.tree.InsnNode(RETURN));
            } else if (ret.equals("I") || ret.equals("Z") || ret.equals("B") || ret.equals("C") || ret.equals("S")) {
                insns.add(new org.objectweb.asm.tree.InsnNode(ICONST_0));
                insns.add(new org.objectweb.asm.tree.InsnNode(IRETURN));
            } else if (ret.equals("J")) {
                insns.add(new org.objectweb.asm.tree.InsnNode(LCONST_0));
                insns.add(new org.objectweb.asm.tree.InsnNode(LRETURN));
            } else if (ret.equals("F")) {
                insns.add(new org.objectweb.asm.tree.InsnNode(FCONST_0));
                insns.add(new org.objectweb.asm.tree.InsnNode(FRETURN));
            } else if (ret.equals("D")) {
                insns.add(new org.objectweb.asm.tree.InsnNode(DCONST_0));
                insns.add(new org.objectweb.asm.tree.InsnNode(DRETURN));
            } else {
                insns.add(new org.objectweb.asm.tree.InsnNode(ACONST_NULL));
                insns.add(new org.objectweb.asm.tree.InsnNode(ARETURN));
            }
            mn.instructions.clear();
            mn.tryCatchBlocks = null;
            mn.localVariables = null;
            mn.instructions.add(insns);
            mn.visitMaxs(2, 0);
        }
        ClassWriter cw = new ClassWriter(0);
        cn.accept(cw);
        return cw.toByteArray();
    }

                                                                            
                                                                              
                                                                            
                                                                        
    private static boolean donorBlacklisted(String className) {
        return className.startsWith("net/minecraft/core/world/save/");
    }

                                                                           
                                                                             
    private static String[] donorWhitelist() {
        String v = System.getProperty("legacybridge.agent.donorwhitelist");
        if (v == null || v.length() == 0) return null;
        return v.split(",");
    }

    private static byte[] mergeDonor(ClassLoader loader, final String target, byte[] live, byte[] donor) {
        final java.util.Set<String> chain = DONOR_CHAIN.get(target);
        com.legacybridge.agent.DonorMerger.Exists ex = new com.legacybridge.agent.DonorMerger.Exists() {
            public boolean exists(String name, String desc, boolean isMethod) {
                if (chain == null) return false;
                String key = isMethod ? "m:" + name + "\u0001" + desc : "f:" + name;
                return chain.contains(key);
            }
        };
        com.legacybridge.agent.DonorMerger.ClassBytes cb = new com.legacybridge.agent.DonorMerger.ClassBytes() {
            public byte[] bytes(String internalName) {
                ClassLoader cl = loader != null ? loader : LegacyAgent.class.getClassLoader();
                InputStream in = cl.getResourceAsStream(internalName + ".class");
                if (in == null) return null;
                try {
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
                    in.close();
                    return bos.toByteArray();
                } catch (Throwable t) {
                    return null;
                }
            }
        };
        StringBuilder rep = new StringBuilder();
                                                                           
                                                                            
                                                                                
                                                                            
        byte[] d2 = stubDonorMethods(donor);
        byte[] merged = com.legacybridge.agent.DonorMerger.merge(live, d2, ex, cb, rep, true, true);
        System.out.println("[LegacyAgent] donor merge " + target + ": " + rep);
        return merged;
    }

                                                                            
                                                                        
    static final class CtorPatch {
        static byte[] injectCtors(String owner, byte[] bytes, String[] descs) {
            org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
            new ClassReader(bytes).accept(cn, 0);
            boolean added = false;
            for (String desc : descs) {
                boolean exists = false;
                for (Object m : cn.methods) {
                    org.objectweb.asm.tree.MethodNode mn = (org.objectweb.asm.tree.MethodNode) m;
                    if (mn.name.equals("<init>") && mn.desc.equals(desc)) { exists = true; break; }
                }
                if (!exists) {
                    cn.methods.add(bridge(owner, desc));
                    added = true;
                }
            }
            if (!added) return bytes;
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cn.accept(cw);
            System.out.println("[LegacyAgent] ctor bridge added to " + owner);
            return cw.toByteArray();
        }

                                                                                     
                                                                             
                                                                                 
        private static org.objectweb.asm.tree.MethodNode bridge(String owner, String shimDesc) {
            String coreDesc = shimDesc.replace(
                            "Lnet/minecraft/src/ItemStack;", "Lnet/minecraft/core/item/ItemStack;");
            org.objectweb.asm.tree.MethodNode mn = new org.objectweb.asm.tree.MethodNode(
                            ACC_PUBLIC, "<init>", shimDesc, null, null);
            MethodVisitor v = mn;
            v.visitVarInsn(ALOAD, 0);
            v.visitVarInsn(ALOAD, 1);
            v.visitVarInsn(DLOAD, 2);
            v.visitVarInsn(DLOAD, 4);
            v.visitVarInsn(DLOAD, 6);
            v.visitVarInsn(ALOAD, 8);
            v.visitMethodInsn(INVOKESTATIC, "com/legacybridge/bridge/LegacyEngineBridge",
                            "itemStackToCore", "(Lnet/minecraft/src/ItemStack;)Lnet/minecraft/core/item/ItemStack;", false);
            v.visitMethodInsn(INVOKESPECIAL, owner, "<init>", coreDesc, false);
            v.visitInsn(RETURN);
            v.visitMaxs(7, 9);
            return mn;
        }
    }
                                                                               

       
                                                                             
                                                                         
                                                                               
                                                                          
                                                                            
                                                                
       
    private static byte[] injectBta73MetadataRelax(byte[] bytes) {
        try {
            ClassReader cr = new ClassReader(bytes);
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES) {
                @Override
                protected ClassLoader getClassLoader() {
                    return LegacyAgent.class.getClassLoader();
                }
            };
            final String PARSE = "parseMetadata";
            cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                    MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                    if (!PARSE.equals(n) || !d.startsWith("(Ljava/io/InputStream;Ljava/lang/String;")) {
                        return mv;
                    }
                    return new MethodVisitor(Opcodes.ASM9, mv) {
                        public void visitCode() {
                            super.visitCode();
                                                                                         
                            visitVarInsn(Opcodes.ALOAD, 0);
                            visitVarInsn(Opcodes.ALOAD, 1);
                            visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "com/legacybridge/bridge/LegacyBTA73Bridge",
                                    "rewriteCandidateJson",
                                    "(Ljava/io/InputStream;Ljava/lang/String;)Ljava/io/InputStream;", false);
                            visitVarInsn(Opcodes.ASTORE, 0);
                        }
                    };
                }
            }, 0);
            System.out.println("[LegacyAgent] BTA 7.3x metadata pin-relax installed (ModMetadataParser.parseMetadata)");
            return cw.toByteArray();
        } catch (Throwable t) {
            System.err.println("[LegacyAgent] 7.3x metadata relax failed: " + t);
            return bytes;
        }
    }

                                                                                   

       
                                                                           
                                                                               
                                                                          
                                                                        
       
    private static byte[] injectBta73ClaimGuard(byte[] bytes) {
        try {
            ClassReader cr = new ClassReader(bytes);
                                                                            
                                                                              
                                                                          
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES) {
                @Override
                protected ClassLoader getClassLoader() {
                                                                               
                                                                               
                    return LegacyAgent.class.getClassLoader();
                }
            };
            final String ADD_MOD = "addMod";
            cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                    MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                    if (!ADD_MOD.equals(n) || !d.startsWith("(Lnet/fabricmc/loader/impl/discovery/ModCandidateImpl;)")) {
                        return mv;
                    }
                    return new MethodVisitor(Opcodes.ASM9, mv) {
                        public void visitCode() {
                            super.visitCode();
                                                                                  
                            visitVarInsn(Opcodes.ALOAD, 1);
                            visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "com/legacybridge/bridge/LegacyBTA73Bridge",
                                    "blockCandidate", "(Ljava/lang/Object;)Z", false);
                            org.objectweb.asm.Label cont = new org.objectweb.asm.Label();
                            visitJumpInsn(Opcodes.IFEQ, cont);
                            visitInsn(Opcodes.RETURN);
                            visitLabel(cont);
                        }
                    };
                }
            }, 0);
            System.out.println("[LegacyAgent] BTA 7.3x claim guard installed (FabricLoaderImpl.addMod)");
            return cw.toByteArray();
        } catch (Throwable t) {
            System.err.println("[LegacyAgent] 7.3x claim guard failed: " + t);
            return bytes;
        }
    }

}
