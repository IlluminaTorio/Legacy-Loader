package com.legacybridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

   
                                                                        
                                                                         
                                                                          
                                                                   
   
public interface LegacyRemapper {

    boolean available();

    String describe();

    File remapJar(File jar, File outDir) throws Exception;

       
                                                                        
                                                                          
                                                                            
                                                                       
                                                                              
                                                                               
                                                                                
                                                         
       
    File remapJar(File jar, File outDir, String classRoot) throws Exception;

       
                                                                             
                                                                             
                                                                              
                                                                             
                                                                        
       
    default void preScanHierarchy(File jar, String classRoot) {
    }

    static LegacyRemapper create() {
        try {
            TinyMappings m = TinyMappings.loadFromOwnJar();
            if (m.classes.isEmpty() && m.members.isEmpty()) {
                return new NoopRemapper("mappings file missing (assets/legacybridge/mappings/b173-to-bta.tiny)");
            }
            return new AsmTinyRemapper(m);
        } catch (Throwable t) {
            return new NoopRemapper("remapper init failed: " + t);
        }
    }

    final class NoopRemapper implements LegacyRemapper {
        private final String reason;

        NoopRemapper(String reason) {
            this.reason = reason;
        }

        public boolean available() {
            return false;
        }

        public String describe() {
            return "disabled: " + reason;
        }

        public File remapJar(File jar, File outDir) {
            return jar;
        }

        public File remapJar(File jar, File outDir, String classRoot) {
            return jar;
        }
    }

    final class AsmTinyRemapper implements LegacyRemapper {
        private final TinyMappings mappings;
        private final Remapper remapper;
        private Map<String, List<String>> hierarchy = new HashMap<String, List<String>>();
                                                                                                  
        private final ThreadLocal<String> currentClass = new ThreadLocal<String>();
                                                                                                     
        private final ThreadLocal<Long> instrCounter = new ThreadLocal<Long>() {
            protected Long initialValue() { return Long.valueOf(0); }
        };
                                                                         
        private final ThreadLocal<Object[]> pendingMethodDesc = new ThreadLocal<Object[]>();
                                                                        
        private final ThreadLocal<Object[]> pendingFieldDesc = new ThreadLocal<Object[]>();

        private long nextInstr() {
            long v = instrCounter.get().longValue() + 1L;
            instrCounter.set(Long.valueOf(v));
            return v;
        }

        AsmTinyRemapper(final TinyMappings m) {
            this.mappings = m;
            this.remapper = new Remapper() {
                public String map(String internalName) {
                    String gl = mapLwjgl(internalName);
                    if (gl != null) return gl;
                    return m.mapClass(internalName);
                }

                public String mapMethodName(String owner, String name, String desc) {
                    String mapped = m.mapMember(owner, name, desc, true, hierarchy);
                    pendingMethodDesc.remove();
                    pendingFieldDesc.remove();
                                                                               
                                                                                
                                                                           
                                                                               
                    if (!isDeclaration(owner)) {
                        String generic = m.remapDescriptor(desc);
                        String actual = m.reconcileMethod(owner, name, desc, mapped, hierarchy);
                        if (actual != null && !actual.equals(generic)) {
                            pendingMethodDesc.set(new Object[]{desc, actual, Long.valueOf(nextInstr())});
                        }
                    }
                    return mapped;
                }

                public String mapFieldName(String owner, String name, String desc) {
                    String mapped = m.mapMember(owner, name, desc, false, hierarchy);
                    pendingMethodDesc.remove();
                    pendingFieldDesc.remove();
                    if (!isDeclaration(owner)) {
                        String generic = m.remapDescriptor(desc);
                        String actual = m.reconcileField(owner, name, desc, mapped, hierarchy);
                        if (actual != null && !actual.equals(generic)) {
                            pendingFieldDesc.set(new Object[]{desc, actual, Long.valueOf(nextInstr())});
                        }
                    }
                    return mapped;
                }

                public String mapMethodDesc(String desc) {
                    Object[] p = pendingMethodDesc.get();
                    if (p != null) {
                        pendingMethodDesc.remove();
                        if (p[0].equals(desc)) return (String) p[1];
                    }
                    return super.mapMethodDesc(desc);
                }

                public String mapDesc(String desc) {
                    Object[] p = pendingFieldDesc.get();
                    if (p != null && p[0].equals(desc)) {
                        pendingFieldDesc.remove();
                        return (String) p[1];
                    }
                    return m.remapDescriptor(desc);
                }

                public String mapType(String internalName) {
                    String gl = mapLwjgl(internalName);
                    if (gl != null) return gl;
                    return m.mapClass(internalName);
                }

                public Object mapValue(Object object) {
                    if (object instanceof String) {
                        String s = (String) object;
                        if (s.startsWith("[")) {
                            return m.remapDescriptor(s);
                        }
                        if (s.endsWith(";") && s.startsWith("L")) {
                            return "L" + m.mapClass(s.substring(1, s.length() - 1)) + ";";
                        }
                        if (s.contains("(") && (s.contains("/") || s.contains("["))) {
                            return m.remapDescriptor(s);
                        }
                    }
                    return super.mapValue(object);
                }
            };
        }

        public boolean available() {
            return true;
        }

           
                                                                               
                                                                            
                                                                             
                                                                   
           
        static String mapLwjgl(String internalName) {
            if (internalName.equals("org/lwjgl/opengl/GL11")
                    || internalName.equals("org/lwjgl/opengl/GL12")
                    || internalName.equals("org/lwjgl/opengl/GL13")
                    || internalName.equals("org/lwjgl/opengl/GL14")) {
                return "com/legacybridge/gl/LegacyGL11";
            }
            return null;
        }

        public String describe() {
            return "active (tiny v1: " + mappings.classes.size() + " classes, "
                    + mappings.members.size() + " members, ASM)";
        }

                                                                                               
        private boolean isDeclaration(String owner) {
            String cur = currentClass.get();
            return cur != null && cur.equals(owner);
        }

        public File remapJar(File jar, File outDir) throws Exception {
            return remapJar(jar, outDir, "");
        }

                                                                           
                                                                             
                                                   
        private static boolean isVanillaTileEntityName(String t) {
            if (t.contains("Renderer")) return false;
            if (t.startsWith("net/minecraft/core/block/entity/TileEntity")) {
                return !t.equals("net/minecraft/core/block/entity/TileEntity");
            }
            if (t.startsWith("net/minecraft/src/TileEntity")) {
                return !t.equals("net/minecraft/src/TileEntity");
            }
            return false;
        }

        static boolean skipRemapEntry(String path, String classRoot) {
            if (path == null) return true;
            String n = LegacyArchiveLayout.normalize(path);
            if (LegacyArchiveLayout.ignored(n) || LegacyArchiveLayout.otherBuild(n)) return true;
            if (n.startsWith("META-INF/") && (n.endsWith(".SF") || n.endsWith(".RSA") || n.endsWith(".DSA")))
                return true;                                                               
            return n.endsWith(".class") && classRoot != null && !classRoot.isEmpty() && !n.startsWith(classRoot);
        }

                                                                               
                                                                                
                                                                   
        private static boolean include(ZipFile zip, ZipEntry entry, String name, String root) {
            if (entry.isDirectory()) return false;
            if (!skipRemapEntry(name, root)) return true;
            if (root == null || root.isEmpty() || !name.endsWith(".class") || name.startsWith(root)
                    || LegacyArchiveLayout.ignored(name) || LegacyArchiveLayout.otherBuild(name)
                    || name.substring(name.lastIndexOf('/') + 1).startsWith("mod_")
                    || zip.getEntry(root + name) != null) return false;
            try {
                String binary = new ClassReader(LegacyArchiveLayout.readClass(zip, entry)).getClassName();
                return name.equals(binary + ".class");
            } catch (RuntimeException | java.io.IOException e) {
                return false;
            }
        }

        public File remapJar(File jar, File outDir, String classRoot) throws Exception {
            Files.createDirectories(outDir.toPath());
            buildHierarchy(jar, classRoot);
            File target = new File(outDir, jar.getName());
            int skippedClasses = 0;
            try (ZipFile zf = LegacyArchiveLayout.open(jar);
                 ZipOutputStream zos = new ZipOutputStream(new java.io.BufferedOutputStream(
                         Files.newOutputStream(target.toPath())))) {
                boolean btw264 = jar.length() == 303960L
                        && zf.getEntry("MINECRAFT-JAR/mod_FCBetterThanWolves.class") != null
                        && "3794d76f2b17006db8982bf52d8f6c7fb287ea6b091ccf50ae2d422a2c4c6379"
                                .equals(LegacyArchiveCache.fingerprint(jar.toPath()));
                boolean e22=jar.length()==888199L&&zf.getEntry("mod_ExpandInv.class")!=null
                        && "f5b63a9b91b43f8884b503a33a8deb408a1840dcb63c344ed92da21c71cda529".equals(LegacyArchiveCache.fingerprint(jar.toPath()));
                boolean exactOAReplicator = LegacyOAReplicatorCompat.verified(jar);
                LegacyToolMaterials tools = LegacyToolMaterials.read(zf, classRoot);
                LegacyArrowsArchive arrows=LegacyArrowsArchive.read(zf);
                LegacyHiddenDoorsArchive hiddenDoors=LegacyHiddenDoorsArchive.read(zf);
                boolean namekSky=LegacyNamekSkyArchive.verified(zf);
                boolean noBiomes=LegacyNoBiomesArchive.verified(zf);
                boolean plants=LegacyPlantsArchive.verified(zf);
                boolean dirtArmor=LegacyDirtArmorCompat.verified(zf);
                boolean playerModel=LegacyPlayerModelArchive.verified(zf);
                boolean moonArmor=LegacyMoonArmorCompat.verified(zf,classRoot);
                boolean emeraldTools=LegacyEmeraldToolsCompat.verified(zf,classRoot);
                boolean makeshiftTools=jar.length()==30292L && "b32b6c15761fd7d60dea2a217f4d8bd1f22499eef4b87ffc819a392c431147dc".equals(LegacyArchiveCache.fingerprint(jar.toPath())) && LegacyMakeshiftCompat.verified(zf,classRoot);
                Set<String> written = new HashSet<>();
                long remaining = 1L << 30;
                byte[] buffer = new byte[16384];
                Enumeration<? extends ZipEntry> en = zf.entries();
                while (en.hasMoreElements()) {
                    ZipEntry e = en.nextElement();
                    String name = LegacyArchiveLayout.normalize(e.getName());
                    if ((moonArmor&&!LegacyMoonArmorCompat.includeClass(name,classRoot)) || !include(zf, e, name, classRoot) || !written.add(name)) {
                        if (name.endsWith(".class")) skippedClasses++;
                        continue;
                    }
                    ZipEntry translated = new ZipEntry(dirtArmor?LegacyDirtArmorCompat.outputName(name):e22?LegacyE22Archive.name(name):playerModel?LegacyPlayerModelArchive.name(name):plants?LegacyPlantsArchive.name(name):noBiomes?LegacyNoBiomesArchive.name(name):namekSky?LegacyNamekSkyArchive.name(name):hiddenDoors!=null?hiddenDoors.outputName(name):arrows==null?name:arrows.outputName(name));
                    translated.setTimeLocal(java.time.LocalDateTime.of(2000, 1, 1, 0, 0));
                    zos.putNextEntry(translated);
                    if (name.endsWith(".class")) {
                        byte[] data = LegacyExternalPatches.classBytes(jar,zf,e);
                        if(arrows!=null)data=arrows.transform(data);
                        if(hiddenDoors!=null)data=hiddenDoors.transform(data);
                        if(namekSky)data=LegacyNamekSkyArchive.transform(data);
                        if(noBiomes)data=LegacyNoBiomesArchive.transform(data);
                        if(plants)data=LegacyPlantsArchive.transform(data);
                        if(playerModel)data=LegacyPlayerModelArchive.transform(data);
                        if(dirtArmor)data=LegacyDirtArmorCompat.transform(data);
                        if(moonArmor)data=LegacyMoonArmorCompat.transform(data);
                        if(emeraldTools)data=LegacyEmeraldToolsCompat.transform(data);
                        if(makeshiftTools)data=LegacyMakeshiftCompat.transform(data);
                        if ((remaining -= data.length) < 0) throw new java.io.IOException("Archive size limit: " + name);
                        try {
                            byte[] mapped=tools.bind(remapClass(data,btw264,exactOAReplicator));
                            zos.write(e22?LegacyE22Archive.transform(mapped):mapped);
                        } finally {
                            currentClass.remove();
                            pendingFieldDesc.remove();
                            pendingMethodDesc.remove();
                        }
                    } else {
                        byte[] replacement=LegacyExternalPatches.replacement(jar,e.getName());
                        if(replacement!=null){
                            if((remaining-=replacement.length)<0)throw new java.io.IOException("Archive size limit: "+name);
                            zos.write(replacement);
                        }else try (InputStream in = zf.getInputStream(e)) {
                            for (int n; (n = in.read(buffer)) != -1;) {
                                if ((remaining -= n) < 0) throw new java.io.IOException("Archive size limit: " + name);
                                zos.write(buffer, 0, n);
                            }
                        }
                    }
                    zos.closeEntry();
                }
            }
            if (skippedClasses > 0) Logger.info("[remap] " + jar.getName() + ": skipped " + skippedClasses
                    + " duplicate, packaging or alternate-build class files");
            return target;
        }

                                                                                
                                                                                
                                                                            
                                                                                
                                                                           
                                                                       
        public void preScanHierarchy(File jar, String classRoot) {
            try {
                buildHierarchy(jar, classRoot == null ? "" : classRoot);
            } catch (Throwable t) {
                Logger.warn("[remap] hierarchy pre-scan failed for " + jar.getName() + ": " + t);
            }
        }

        private final Set<String> scanned = new HashSet<>();
        private final Map<String,Set<String>> originalFields = new HashMap<>();

                                                                               
                                                                            
                                                                            
                                                                             
        private String inheritedFieldOwner(String owner,String name,String desc) {
            if(!originalFields.containsKey(owner)||mappings.classes.containsKey(owner))return owner;
            String mapped=mappings.mapMember(owner,name,desc,false,hierarchy);
            if(mapped.equals(name))return owner;
            boolean shadow=false;
            String cur=owner;
            Set<String> visited=new HashSet<>();
            while(cur!=null&&visited.add(cur)){
                Set<String> local=originalFields.get(cur);
                if(local!=null){
                    if(local.contains(name+"\t"+desc))return owner;
                    if(local.contains(mapped+"\t"+desc))shadow=true;
                }
                if(mappings.classes.containsKey(cur)){
                    if(!shadow)return owner;
                    try{
                        var target=TinyMappings.loadTarget(mappings.mapClass(cur));
                        if(target==null)return owner;
                        var f=target.getField(mapped);
                        if(java.lang.reflect.Modifier.isPublic(f.getModifiers()) && org.objectweb.asm.Type.getDescriptor(f.getType()).equals(mappings.remapDescriptor(desc))){
                            Logger.info("[remap] resolved inherited field shadow: "+owner+"."+name+" -> "+cur+"."+mapped);
                            return cur;
                        }
                    }catch(ReflectiveOperationException|LinkageError ignored){}
                    return owner;
                }
                List<String> parents=hierarchy.get(cur);
                cur=parents==null||parents.isEmpty()?null:parents.get(0);
            }
            return owner;
        }

        private void buildHierarchy(File jar, String classRoot) throws Exception {
            String source = jar.getCanonicalPath() + "\u0000" + classRoot;
            if (scanned.contains(source)) return;
            java.util.Set<String> jarClasses = new HashSet<String>();
            ZipFile zf = LegacyArchiveLayout.open(jar);
            try {
                LegacyArrowsArchive arrows=LegacyArrowsArchive.read(zf);
                LegacyHiddenDoorsArchive hiddenDoors=LegacyHiddenDoorsArchive.read(zf);
                boolean namekSky=LegacyNamekSkyArchive.verified(zf);
                boolean noBiomes=LegacyNoBiomesArchive.verified(zf);
                boolean plants=LegacyPlantsArchive.verified(zf);
                boolean dirtArmor=LegacyDirtArmorCompat.verified(zf);
                boolean playerModel=LegacyPlayerModelArchive.verified(zf);
                Enumeration<? extends ZipEntry> en = zf.entries();
                while (en.hasMoreElements()) {
                    ZipEntry e = en.nextElement();
                    if (!e.getName().endsWith(".class")) continue;
                    if (!include(zf, e, LegacyArchiveLayout.normalize(e.getName()), classRoot)) continue;
                    try {
                        byte[] original=LegacyExternalPatches.classBytes(jar,zf,e);
                        ClassReader r = new ClassReader(playerModel?LegacyPlayerModelArchive.transform(original):plants?LegacyPlantsArchive.transform(original):noBiomes?LegacyNoBiomesArchive.transform(original):namekSky?LegacyNamekSkyArchive.transform(original):hiddenDoors!=null?hiddenDoors.transform(original):arrows==null?original:arrows.transform(original));
                        jarClasses.add(r.getClassName());
                        List<String> parents = new ArrayList<String>(2);
                        if (r.getSuperName() != null) parents.add(r.getSuperName());
                                                                        
                                                                          
                                                                            
                        if(hiddenDoors!=null&&"LegacyHiddenDoorBlock".equals(r.getClassName())){
                            parents.add("le");parents.add("uu");
                        }
                        for (String i : r.getInterfaces()) parents.add(i);
                                                                               
                                                                              
                        if (!hierarchy.containsKey(r.getClassName())) {
                            hierarchy.put(r.getClassName(), parents);
                            Set<String> fields=new HashSet<>();
                            r.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9){
                                @Override public org.objectweb.asm.FieldVisitor visitField(int acc,String n,String d,String sig,Object v){fields.add(n+"\t"+d);return null;}
                            },ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                            originalFields.put(r.getClassName(),fields);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            } finally {
                zf.close();
            }
            scanned.add(source);
                                                                       
                                                                                                       
                                                                                              
            for (Map.Entry<String, List<String>> en2 : hierarchy.entrySet()) {
                List<String> ps = en2.getValue();
                List<String> add = new ArrayList<String>();
                for (String p : ps) {
                    if (jarClasses.contains(p) || hierarchy.containsKey(p)) continue;
                    String t = mappings.classes.get(p);
                    if (t == null) continue;
                    String o = mappings.reverse.get(t);
                    if (o != null && !o.equals(p)) add.add(o);
                                                                                  
                    String shimSuper = mappings.SHIM_SUPER.get(t);
                    if (shimSuper == null && t.startsWith("net/minecraft/src/Item") && !t.equals("net/minecraft/src/Item")) {
                        shimSuper = "net/minecraft/src/Item";
                    }
                    if (shimSuper == null && t.startsWith("net/minecraft/src/Block") && !t.equals("net/minecraft/src/Block")) {
                        shimSuper = "net/minecraft/src/Block";
                    }
                    int guard = 0;
                    while (shimSuper != null && guard++ < 12) {
                        String o2 = mappings.reverse.get(shimSuper);
                        if (o2 != null && !o2.equals(p)) add.add(o2);
                        shimSuper = mappings.SHIM_SUPER.get(shimSuper);
                    }
                }
                for (String parent : add) if (!ps.contains(parent)) ps.add(parent);
            }
                                                                        
                                                                      
                                                                            
                                                                
                                                                             
                                                                      
                                
            if (!mappings.obfHierarchy.isEmpty()) {
                boolean grown = true;
                int guard = 0;
                while (grown && guard++ < 12) {
                    grown = false;
                    Map<String, List<String>> addKeys = new HashMap<String, List<String>>();
                    for (List<String> ps : hierarchy.values()) {
                        for (String p : ps) {
                            if (p == null || hierarchy.containsKey(p) || addKeys.containsKey(p)) continue;
                            List<String> van = mappings.obfHierarchy.get(p);
                            if (van != null) {
                                addKeys.put(p, new ArrayList<String>(van));
                                grown = true;
                            }
                        }
                    }
                    hierarchy.putAll(addKeys);
                }
            }
        }

        byte[] remapClass(byte[] bytes) {
            return remapClass(bytes, false,false);
        }

                                                                      
                                                                     
                                                                        
                                                                     
                                                                          
                                                                 
        private byte[] restoreDirectFlowerAllocations(byte[] bytes) {
            ClassReader reader = new ClassReader(bytes);
            org.objectweb.asm.tree.ClassNode node = new org.objectweb.asm.tree.ClassNode();
            reader.accept(node, 0);
            boolean changed = false;
            final String flower = "net/minecraft/src/BlockFlower";
            for (org.objectweb.asm.tree.MethodNode method : node.methods) {
                java.util.ArrayDeque<org.objectweb.asm.tree.TypeInsnNode> pending = new java.util.ArrayDeque<>();
                for (org.objectweb.asm.tree.AbstractInsnNode insn : method.instructions.toArray()) {
                    if (insn instanceof org.objectweb.asm.tree.TypeInsnNode alloc
                            && alloc.getOpcode() == org.objectweb.asm.Opcodes.NEW
                            && ("wb".equals(alloc.desc)||"vm".equals(alloc.desc)||"gk".equals(alloc.desc)||"vg".equals(alloc.desc))) {
                        pending.push(alloc);
                    } else if (insn instanceof org.objectweb.asm.tree.MethodInsnNode ctor
                            && ctor.getOpcode() == org.objectweb.asm.Opcodes.INVOKESPECIAL
                            && ("wb".equals(ctor.owner)||"vm".equals(ctor.owner)||"gk".equals(ctor.owner)||"vg".equals(ctor.owner)) && "<init>".equals(ctor.name)
                            && ("vg".equals(ctor.owner)?"(I)V".equals(ctor.desc):"(II)V".equals(ctor.desc)) && !pending.isEmpty() && pending.peek().desc.equals(ctor.owner)) {
                        org.objectweb.asm.tree.TypeInsnNode alloc = pending.pop();
                        String actual="wb".equals(alloc.desc)?flower:"vm".equals(alloc.desc)?"net/minecraft/src/BlockLegacyTorch":"vg".equals(alloc.desc)?"net/minecraft/src/BlockLegacyLog":"net/minecraft/src/BlockLegacyFalling";
                        alloc.desc = actual;
                        ctor.owner = actual;
                        changed = true;
                    }
                }
            }
            if (!changed) return bytes;
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            Logger.info("[remap] restored direct Beta specialized block construction in " + reader.getClassName());
            return writer.toByteArray();
        }

        private byte[] remapClass(byte[] bytes, boolean btw264, boolean exactOAReplicator) {
            String pfaeffClass=LegacyPfaeffCompat.match(bytes);
            String washingClass=LegacyWashingCompat.match(bytes);
            String machineCraftClass=LegacyMachineCraftCompat.match(bytes);
            String chestWebClass=LegacyChestWebCompat.match(bytes);
            boolean oaReplicator=exactOAReplicator&&LegacyOAReplicatorCompat.match(bytes);
            String conveyorClass=LegacyConveyorAutomationCompat.match(bytes);
            bytes=LegacyDeepStorageCompat.remapOriginal(bytes);
            String quantumClass=LegacyMagicChestQuantumCompat.match(bytes);
            final boolean exactAppleTree=LegacyAppleTreeCompat.matches(bytes);
            final String exactCocoa=LegacyCocoaTreesCompat.match(bytes);
            final String exactZLK=LegacyZLKFoodCompat.match(bytes);
            bytes=LegacyMagicChestFurnaceCompat.remapOriginal(bytes);
            boolean exactMagicChest=LegacyMagicChestTypeCompat.matches(bytes);
            if(exactMagicChest) bytes=LegacyMagicChestTypeCompat.remapOriginal(bytes);
            bytes = LegacyApothecariumCompat.remapOriginal(bytes);
            final boolean originalEntApi=LegacyEntApiCompat.matches(bytes);
            final boolean originalHedge=LegacyHedgeCompat.matches(bytes);
            final boolean originalArmorStand=LegacyArmorStandRemap.matches(bytes);
            final boolean originalFlatLandPortal=LegacyFlatLandDimension.originalPortalItem(bytes);
            bytes = LegacyMoCreaturesTextureCompat.remapOriginal(bytes);
            bytes = LegacyEarlyAnimalCompat.remapOriginal(bytes);
            bytes = LegacyAetherMoaCompat.remapOriginal(bytes);
            bytes = LegacyEarlyUtilityCompat.remapOriginal(bytes);
            bytes = LegacyLabyrinthArmorCompat.remapOriginal(bytes);
            bytes = LegacyBtwItemIds.remapOriginal(bytes);
            bytes = LegacyBaconItemIds.remapOriginal(bytes);
            bytes = LegacyMakaqueItemIds.remapOriginal(bytes);
            bytes = LegacyMedievalCompat.remapOriginal(bytes);
            bytes = LegacyMinecessityProps.remapOriginal(bytes);
            bytes = LegacyMinerHelmetCompat.remapOriginal(bytes);
            bytes = LegacyMineralManiacsIds.remapOriginal(bytes);
            bytes = LegacyRegenOresCompat.remapOriginal(bytes);
            bytes = LegacyReiMinimapCompat.remapOriginal(bytes);
            bytes = LegacyRopePlusCompat.remapOriginal(bytes);
            bytes = LegacyRunescapeTreesCompat.remapOriginal(bytes);
            bytes = LegacySpcCompat.remapOriginal(bytes);
            bytes = LegacyScubaCompat.remapOriginal(bytes);
            bytes = LegacySapiR8Compat.remapOriginal(bytes);
            bytes = LegacySkinFixCompat.remapOriginal(bytes);
            bytes = LegacyCctvCompat.remapOriginal(bytes);
            bytes = LegacyLettersCompat.remapOriginal(bytes);
            bytes = LegacyLightPillarsCompat.remapOriginal(bytes);
            bytes = LegacyIronFenceCompat.remapOriginal(bytes);
            bytes = LegacyIronCraftCompat.remapOriginal(bytes);
            bytes = LegacyLiquidTankCompat.remapOriginal(bytes);
            bytes = LegacyLightModCompat.remapOriginal(bytes);
            bytes = LegacyOneWayGlassCompat.remapOriginal(bytes);
            bytes = LegacySpawnerBlockCompat.remapOriginal(bytes);
            bytes = LegacySpongesCompat.remapOriginal(bytes);
            bytes = LegacySpringBootsCompat.remapOriginal(bytes);
            bytes = LegacySpecialArmorCompat.remapOriginal(bytes);
            bytes = LegacySquirrelCompat.remapOriginal(bytes);
            bytes = LegacyColoredSandCompat.remapOriginal(bytes);
            bytes = LegacySunDialerCompat.remapOriginal(bytes);
            bytes = LegacyTerrariaCompat.remapOriginal(bytes);
            bytes = LegacySwordCraftCompat.remapOriginal(bytes);
            bytes = LegacyMinerrariaCompat.remapOriginal(bytes);
            bytes = LegacyModMenuCompat.remapOriginal(bytes);
            bytes = LegacySummoningSacksCompat.remapOriginal(bytes);
            bytes = LegacyMoonCompat.remapOriginal(bytes);
            bytes = LegacyNamekCompat.remapOriginal(bytes);
            bytes = LegacyNeonCompat.remapOriginal(bytes);
            bytes = LegacyNetherInfection.remapOriginal(bytes);
            bytes = LegacyNightmareCompat.remapOriginal(bytes);
            bytes = LegacyNummyNomsCompat.remapOriginal(bytes);
            bytes = LegacyMoreItemsRocksCompat.remapOriginal(bytes);
            bytes = LegacyMoreThanEnoughCompat.remapOriginal(bytes);
            bytes = LegacyMoreOresCompat.remapOriginal(bytes);
            bytes = LegacyBuildCraftSideCompat.remapOriginal(bytes);
            bytes = LegacyMultiMineCompat.remapOriginal(bytes);
            bytes = LegacyBetaTweaksCompat.remapOriginal(bytes);
            bytes = LegacyBetterBoatCompat.remapOriginal(bytes);
            bytes = LegacyBirthstonesCompat.remapOriginal(bytes);
            bytes = LegacyBuildersCompat.remapOriginal(bytes);
            bytes = LegacyChainsawCompat.remapOriginal(bytes);
            bytes = LegacyProps303Compat.remapOriginal(bytes);
            bytes = LegacyBackpackCompat.remapOriginal(bytes);
            bytes = LegacyTodoCompat.remapOriginal(bytes);
            bytes = LegacyToggleSneakCompat.remapOriginal(bytes);
            String clayClass=LegacyClayCompat.match(bytes);
            bytes = LegacyClayCompat.remapOriginal(bytes);
            bytes = LegacyAetherCloudBottleCompat.remapOriginal(bytes);
            bytes = LegacyCocoaConfig.remapOriginal(bytes);
            bytes = LegacyColoredWoodCompat.remapOriginal(bytes);
            bytes = LegacyRadioCompat.remapOriginal(bytes);
            bytes = LegacyMowerCompat.remapOriginal(bytes);
            bytes = LegacyQuickHealCompat.remapOriginal(bytes);
            bytes = LegacyBookCompat.remapOriginal(bytes);
            bytes = LegacyZiplineCompat.remapOriginal(bytes);
            bytes = LegacyYatCCompat.remapOriginal(bytes);
            bytes = LegacySubmarineCompat.remapOriginal(bytes);
            bytes = LegacyXieCompat.remapOriginal(bytes);
            bytes = LegacyWirelessCompat.remapOriginal(bytes);
            bytes = LegacyWecraftCompat.remapOriginal(bytes);
            bytes = LegacyVillagerCompat.remapOriginal(bytes);
            bytes = LegacyToolsNStuffCompat.remapOriginal(bytes);
            bytes = LegacyUsefulTntCompat.remapOriginal(bytes);
            bytes = LegacySdkCompat.remapOriginal(bytes);
            bytes = LegacyRealisticTimeCompat.remapOriginal(bytes);
            bytes = LegacyRecipeViewerCompat.remapOriginal(bytes);
            bytes = LegacyAetherPaxelCompat.remapOriginal(bytes);
            bytes = LegacyDeathChestCompat.remapOriginal(bytes);
            bytes = LegacySavePointChestCompat.remapOriginal(bytes);
            bytes = LegacyOreTreesCompat.remapOriginal(bytes);
            bytes = LegacyCaveFlowerCompat.remapOriginal(bytes);
            bytes = LegacyClimbVinesCompat.remapOriginal(bytes);
            bytes = LegacyStarFlowerCompat.remapOriginal(bytes);
            bytes = LegacyAdobeCompat.remapOriginal(bytes);
            bytes = LegacySteelChestCompat.remapOriginal(bytes);
            bytes = LegacyPReaderCompat.remapOriginal(bytes);
            bytes = LegacyConveyorCompat.remapOriginal(bytes);
            bytes = LegacyMineFactoryCompat.remapOriginal(bytes);
            bytes = LegacyCraftingBookCompat.remapOriginal(bytes);
            bytes = LegacyCustomPaintingCompat.remapOriginal(bytes);
            bytes = LegacyDiscoTorchCompat.remapOriginal(bytes);
            bytes = LegacyDwarfCraftCompat.remapOriginal(bytes);
            bytes = LegacyDynamicLightSourceCompat.remapOriginal(bytes);
            bytes = LegacyFriendlyCreeperCompat.remapOriginal(bytes);
            bytes = LegacyFireworksCompat.remapOriginal(bytes);
            bytes = LegacyFlashShelterCompat.remapOriginal(bytes);
            bytes = LegacyFloatingRuinsCompat.remapOriginal(bytes);
            bytes = LegacyFriendOffline.remapOriginal(bytes);
            bytes = LegacyGarageCompat.remapOriginal(bytes);
            bytes = LegacyHeavyArmorCompat.remapOriginal(bytes);
            bytes = LegacyHelmetHoverCompat.remapOriginal(bytes);
            bytes = LegacyHmiConfigCompat.remapOriginal(bytes);
            bytes = LegacyHumansPlusCompat.remapOriginal(bytes);
            bytes = LegacyHaloVisualCompat.remapOriginal(bytes);
            bytes = LegacyInvTweaksCompat.remapOriginal(bytes);
            bytes = LegacyIsraphelCompat.remapOriginal(bytes);
            bytes = LegacyRarityCompat.remapOriginal(bytes);
            bytes = LegacyJaffaCompat.remapOriginal(bytes);
            bytes = LegacyJediOreCompat.remapOriginal(bytes);
            bytes = LegacyPagamosCompat.remapOriginal(bytes);
            bytes = LegacyKillBlockCompat.remapOriginal(bytes);
            bytes = LegacyLightnikCompat.remapOriginal(bytes);
            bytes = LegacyLoafCatLostSoulCompat.remapOriginal(bytes);
            bytes = LegacyMAtmosCompat.remapOriginal(bytes);
            bytes = NetherCraftRemap.original(bytes);
            bytes = com.legacybridge.bridge.LegacyIC2RubberTreeCompat.remapOriginal(bytes);
            bytes = com.legacybridge.bridge.LegacyDoggyTalentsCompat.remapOriginal(bytes);
            bytes = com.legacybridge.bridge.LegacyBeerCompat.remapOriginal(bytes);
            bytes = LegacyCrystalWingCompat.remapOriginal(bytes);
            bytes = com.legacybridge.bridge.LegacyIC2ShockCompat.remapOriginal(bytes);
            bytes = com.legacybridge.bridge.LegacyMoreOresCompat.remapOriginal(bytes);
            bytes = LegacyMoreHealthCompat.remapOriginal(bytes);
            bytes = LegacyRedPowerCompat.remapOriginal(bytes);
            bytes = LegacyEquivalentExchangeCompat.remapOriginal(bytes);
            bytes = restoreDirectFlowerAllocations(bytes);
            String fossilClass = LegacyFossilCompat.match(bytes);
            bytes = LegacyFossilCompat.remapOriginal(bytes, fossilClass);
            if (!mappings.SUPER_REWRITE.isEmpty()) {
                                                                              
                                                                               
                                                                             
                                                                               
                                                                              
                                                                                 
                                                                        
                final String[] superSwap = new String[3];
                ClassReader rS = new ClassReader(bytes);
                                                                         
                                                                            
                                                                      
                boolean hasOriginalLogCtor=false, hasOtherBaseCtor=false;
                if ("vg".equals(rS.getSuperName())) {
                    org.objectweb.asm.tree.ClassNode logNode=new org.objectweb.asm.tree.ClassNode();
                    rS.accept(logNode,0);
                    for(var m:logNode.methods) if("<init>".equals(m.name))
                        for(var i:m.instructions) if(i instanceof org.objectweb.asm.tree.MethodInsnNode c &&
                                c.getOpcode()==org.objectweb.asm.Opcodes.INVOKESPECIAL && "<init>".equals(c.name)) {
                            if("vg".equals(c.owner)&&"(I)V".equals(c.desc))hasOriginalLogCtor=true;
                            if("uu".equals(c.owner)||"vg".equals(c.owner)&&!"(I)V".equals(c.desc))hasOtherBaseCtor=true;
                        }
                }
                final boolean originalLogChain=hasOriginalLogCtor&&!hasOtherBaseCtor;
                ClassWriter wS = new ClassWriter(rS, 0);
                currentClass.set(rS.getClassName());
                rS.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, wS) {
                    private String ownerName;
                    private String ownerTarget;
                    @Override
                    public void visit(int version, int access, String name, String sig, String superName, String[] ifcs) {
                        ownerName = name;
                        if ("vm".equals(superName) || "db".equals(superName)) {
                            String[] originalIfcs = ifcs == null ? new String[0] : ifcs;
                            ifcs = java.util.Arrays.copyOf(originalIfcs, originalIfcs.length + 1);
                            ifcs[originalIfcs.length] = "com/legacybridge/LegacyTorchShape";
                        }
                        String t = mappings.classes.get(superName);
                        ownerTarget = t;
                                                                              
                                                                                  
                                                                                
                                                                                  
                                                                               
                                                                
                        if (t != null && !name.startsWith("net/minecraft/src/")) {
                            try {
                                com.legacybridge.LegacyShapeRegistry.noteSuper(name, superName);
                            } catch (Throwable ignored) {
                            }
                        }
                        String shim = t == null ? null : mappings.SUPER_REWRITE.get(t);
                        String mode = "direct";
                        if ("wb".equals(superName)) {
                                                                                              
                                                                                              
                            shim = "net/minecraft/src/BlockFlower";
                            mode = "aggressive";
                        } else if ("vg".equals(superName) && originalLogChain) {
                            shim = "net/minecraft/src/BlockLegacyLog";
                            mode = "aggressive";
                        } else if ("gk".equals(superName)) {
                            shim = "net/minecraft/src/BlockLegacyFalling";
                            mode = "aggressive";
                        } else if (superName.equals("e")&&name.equals("BlockChestTrap")) {
                            shim="net/minecraft/src/LegacyTrapChestBlock";mode="aggressive";
                        } else if (superName.equals("e") && java.util.Set.of("BlockHut","EasyChest_BlockEasyChest").contains(name)) {
                            shim = "net/minecraft/src/LegacyChestBlock";
                            mode = "aggressive";
                        } else if (superName.equals("js") && java.util.Set.of("TileEntityHut","EasyChest_TileEntityEasyChest").contains(name)) {
                            shim = "net/minecraft/src/LegacyChestTile";
                            mode = "aggressive";
                        } else if (name.equals("MLBlockBuilding") && superName.equals("e")) {
                            shim = "net/minecraft/src/MillenaireBlocks$Building";
                            mode = "aggressive";
                        } else if (name.equals("MLBlockPanel") && superName.equals("uj")) {
                            shim = "net/minecraft/src/MillenaireBlocks$Panel";
                            mode = "aggressive";
                        } else if (name.equals("TileEntityTrashCan") && superName.equals("js")) {
                            shim = "net/minecraft/src/LegacyTrashCanTile";
                            mode = "aggressive";
                        } else if (name.equals("MLTileEntityBuilding") && superName.equals("js")) {
                            shim = "net/minecraft/src/MillenaireBlocks$BuildingTile";
                            mode = "aggressive";
                        } else if (name.equals("MLTileEntityPanel") && superName.equals("yk")) {
                            shim = "net/minecraft/src/MillenaireBlocks$PanelTile";
                            mode = "aggressive";
                        }
                        if (shim == null && t != null && isVanillaTileEntityName(t)) {
                                                                                
                                                                                    
                                                                                      
                                                                           
                                                                               
                                                                           
                            shim = "net/minecraft/src/hook/TileEntityHook";
                            mode = "aggressive";
                            Logger.info("[remap] TE subclass re-root: " + name + " extends "
                                    + superName + " (-> " + t + ") now -> " + shim);
                        }
                        if (shim != null && !ownerName.startsWith("net/minecraft/src/")) {
                            superSwap[0] = superName;
                            superSwap[1] = shim;
                            superSwap[2] = mode;
                            superName = shim;
                        }
                        super.visit(version, access, name, sig, superName, ifcs);
                    }
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                                                                                        
                                                                                     
                                                                                    
                                                                                    
                                                                               
                                                                                
                        if (ownerTarget != null && !ownerName.startsWith("net/minecraft/src/")) {
                            String remappedDesc = mappings.remapDescriptor(d);
                            String mappedName = mappings.mapMember(ownerName, n, d, true, hierarchy);
                            if (mappedName == null) mappedName = n;
                            if (mappings.isFinalOnChain(ownerTarget, mappedName, remappedDesc)) {
                                n = n + "Legacy";
                            }
                        }
                        final String origSuper = superSwap[0];
                        final String newSuper = superSwap[1];
                        final boolean aggressive = "aggressive".equals(superSwap[2]);
                        org.objectweb.asm.MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                        if (origSuper != null) {
                            final org.objectweb.asm.MethodVisitor fm = mv;
                            mv = new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9, fm) {
                                @Override
                                public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                                                                                                  
                                                                                               
                                                                                              
                                                                                         
                                                                                          
                                                                                        
                                                                                      
                                    if (op == org.objectweb.asm.Opcodes.INVOKESPECIAL
                                            && owner.equals(origSuper)) {
                                        if (name.equals("<init>")) {
                                            owner = newSuper;
                                        } else if (aggressive) {
                                                                                                
                                                                                             
                                                                                               
                                                                                    
                                                                                               
                                                              
                                            String mappedName = mappings.mapMember(origSuper, name, desc, true, hierarchy);
                                            if (mappedName != null && !mappedName.equals(name)) {
                                                name = mappedName;
                                            }
                                            owner = newSuper;
                                        }
                                    }
                                    fm.visitMethodInsn(op, owner, name, desc, itf);
                                }
                            };
                        }
                        return mv;
                    }
                }, 0);
                bytes = wS.toByteArray();
            }
            if (!mappings.methodRedirects.isEmpty()) {
                                                                             
                                                                                 
                                                        
                ClassReader r0 = new ClassReader(bytes);
                final boolean originalAetherEntrypoint = "mod_Aether".equals(r0.getClassName()) || "ItemBiospherePortal".equals(r0.getClassName()) || "ItemLabyrinthPortal".equals(r0.getClassName()) || originalFlatLandPortal;
                ClassWriter w0 = new ClassWriter(r0, ClassWriter.COMPUTE_MAXS);
                r0.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, w0) {
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        final org.objectweb.asm.MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                        return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9, mv) {
                            public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                                                                                           
                                                                                           
                                if(op==org.objectweb.asm.Opcodes.INVOKEVIRTUAL&&"java/lang/Class".equals(owner)&&
                                   (("getResource".equals(name)&&"(Ljava/lang/String;)Ljava/net/URL;".equals(desc))||
                                    ("getResourceAsStream".equals(name)&&"(Ljava/lang/String;)Ljava/io/InputStream;".equals(desc)))){
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/LegacyClassResources",name,
                                        "(Ljava/lang/Class;"+desc.substring(1),false);return;
                                }
                                                                                       
                                                                                       
                                                                                       
                                                                                       
                                                                                         
                                if(op==org.objectweb.asm.Opcodes.INVOKESPECIAL&&"<init>".equals(name)&&"sl".equals(owner)){
                                    if("(Lfd;Lls;)V".equals(desc)){
                                        mv.visitInsn(org.objectweb.asm.Opcodes.DUP);
                                        mv.visitTypeInsn(org.objectweb.asm.Opcodes.INSTANCEOF,"gs");
                                        mv.visitInsn(org.objectweb.asm.Opcodes.ICONST_0);
                                        mv.visitMethodInsn(op,owner,name,"(Lfd;Lls;ZI)V",false);return;
                                    }
                                    if("(Lfd;DDD)V".equals(desc)){
                                        mv.visitInsn(org.objectweb.asm.Opcodes.ICONST_0);
                                        mv.visitMethodInsn(op,owner,name,"(Lfd;DDDI)V",false);return;
                                    }
                                }
                                                                                       
                                                                                         
                                                                                        
                                                                                       
                                if(op==org.objectweb.asm.Opcodes.INVOKEVIRTUAL&&"()V".equals(d)
                                      &&("l_".equals(n)||"positionRider".equals(n)||"updateRiderPosition".equals(n))
                                      &&"sn".equals(owner)&&"I".equals(name)&&"()D".equals(desc)){
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","legacySeatOffset","(Lnet/minecraft/core/entity/Entity;)D",false);return;
                                }
                                if(op==org.objectweb.asm.Opcodes.INVOKESTATIC&&owner.equals("net/minecraft/client/Minecraft")&&name.equals("v")&&desc.equals("()Z")){
                                    mv.visitMethodInsn(op,"com/legacybridge/bridge/MinecraftFieldBridge","legacyAmbientOcclusion","()Z",false);return;
                                }
                                if (originalAetherEntrypoint && op == org.objectweb.asm.Opcodes.INVOKESTATIC && "DimensionBase".equals(owner) && "usePortal".equals(name) && "(I)V".equals(desc)) {
                                    mv.visitMethodInsn(op,"com/legacybridge/client/LegacyAetherTravel","usePortal",desc,false);return;
                                }
                                if(op==org.objectweb.asm.Opcodes.INVOKEVIRTUAL&&"ls".equals(owner)&&"a".equals(name)&&"(I)V".equals(desc)){
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","legacyBurn","(Lnet/minecraft/core/entity/Entity;I)V",false);return;
                                }
                                if(op==org.objectweb.asm.Opcodes.INVOKEVIRTUAL&&"sn".equals(owner)&&"a".equals(name)&&"(I)V".equals(desc)){
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","legacyBurn","(Lnet/minecraft/core/entity/Entity;I)V",false);return;
                                }
                                if(op==org.objectweb.asm.Opcodes.INVOKEVIRTUAL&&("ls".equals(owner)||"gz".equals(owner))){
                                    if("q".equals(name)&&"()V".equals(desc)){
                                        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","legacyMobDropDeathItems","(Lnet/minecraft/core/entity/Mob;)V",false);return;
                                    }
                                    String target="()Ljava/lang/String;".equals(desc)?switch(name){case "j_"->"legacyMobHurtSound";case "g"->"legacyMobLivingSound";case "i"->"legacyMobDeathSound";default->null;}:"()F".equals(desc)&&"k".equals(name)?"legacyMobSoundVolume":null;
                                    if(target!=null){mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge",target,"(Lnet/minecraft/core/entity/Mob;"+desc.substring(1),false);return;}
                                }
                                String key = owner + "\t" + name + "\t" + (desc == null ? "" : desc);
                                String red = mappings.methodRedirects.get(key);
                                                                                    
                                                                                       
                                                                                      
                                                                                      
                                                                                        
                                                                                        
                                                                        
                                String redOwner = owner;
                                if (red == null && owner.equals("gs") && name.equals("G")) {
                                    Logger.warn("pass0 probe gs.G: key=" + key.replace("\t", "|")
                                            + " direct=" + mappings.methodRedirects.get("gs\tG\t()Liz;"));
                                }
                                if (red == null && !name.startsWith("<")) {
                                                                                
                                    Set<String> seen = new HashSet<String>();
                                    List<String> stack = new ArrayList<String>();
                                    List<String> ps = hierarchy.get(owner);
                                    if (ps == null) ps = mappings.obfHierarchy.get(owner);
                                    if (ps != null) stack.addAll(ps);
                                    while (red == null && !stack.isEmpty()) {
                                        String cur = stack.remove(0);
                                        if (cur == null || !seen.add(cur)) continue;
                                        red = mappings.methodRedirects.get(cur + "\t" + name + "\t" + (desc == null ? "" : desc));
                                        if (red != null) { redOwner = cur; break; }
                                        List<String> pp = hierarchy.get(cur);
                                        if (pp == null) pp = mappings.obfHierarchy.get(cur);
                                        if (pp != null) stack.addAll(pp);
                                    }
                                }
                                if (red != null) {
                                    String[] parts = red.split("\t");
                                    if (parts.length >= 3 && "static".equals(parts[2])) {
                                                                                                  
                                                                                             
                                                                                               
                                                                                             
                                                                                             
                                                                                             
                                                          
                                        String newDesc = op == org.objectweb.asm.Opcodes.INVOKESTATIC
                                                        ? desc : "(L" + (parts.length > 3 ? parts[3] : redOwner) + ";" + desc.substring(1);
                                        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                                                parts[0], parts[1], newDesc, false);
                                        return;
                                    }
                                    if (op == org.objectweb.asm.Opcodes.INVOKESTATIC) {
                                        mv.visitMethodInsn(op, parts[0], parts[1], desc, false);
                                        return;
                                    }
                                }
                                mv.visitMethodInsn(op, owner, name, desc, itf);
                            }
                        };
                    }
                }, 0);
                bytes = w0.toByteArray();
            }
            if (!mappings.fieldGetters.isEmpty()) {
                                                                             
                                                                                
                                                                             
                                                          
                ClassReader r1 = new ClassReader(bytes);
                ClassWriter w1 = new ClassWriter(r1, 0);
                r1.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, w1) {
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        final org.objectweb.asm.MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                        return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9, mv) {
                            public void visitFieldInsn(int op, String owner, String name, String dsc) {
                                                                                              
                                                                                            
                                                                                    
                                if(op==org.objectweb.asm.Opcodes.GETFIELD&&("gs".equals(owner)||"dc".equals(owner))&&
                                   "Ldw;".equals(dsc)&&("d".equals(name)||"e".equals(name))&&
                                   !java.util.Set.of("mod_Aether","PlayerBaseAether","AetherExtendedPlayer","PlayerBaseKeepItems","spc_PlayerBase").contains(r1.getClassName())){
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyNativeMenuViews",
                                        "d".equals(name)?"player":"current","(Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/Container;",false);return;
                                }
                                                                                             
                                                                                   
                                                                                       
                                                                                         
                                                                         
                                if (op == org.objectweb.asm.Opcodes.GETFIELD
                                                && "isClientSide".equals(name) && "Z".equals(dsc)
                                                && "net/minecraft/core/world/World".equals(owner)) {
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                                                    "com/legacybridge/bridge/LegacyEngineBridge",
                                                    "spIsRemote", "(Lnet/minecraft/core/world/World;)Z", false);
                                    return;
                                }
                                                                                            
                                                                                                 
                                                                                                
                                if((op==org.objectweb.asm.Opcodes.GETFIELD||op==org.objectweb.asm.Opcodes.PUTFIELD)
                                    &&(("skillInv".equals(name)&&"LskillsMod/InventorySkills;".equals(dsc))||("skillSlots".equals(name)&&"LskillsMod/ContainerSkills;".equals(dsc)))) {
                                    mv.visitFieldInsn(op,owner,name,"Ljava/lang/Object;");
                                    if(op==org.objectweb.asm.Opcodes.GETFIELD)mv.visitTypeInsn(org.objectweb.asm.Opcodes.CHECKCAST,dsc.substring(1,dsc.length()-1));
                                    return;
                                }
                                String spec = mappings.fieldGetters.get(owner + "\t" + name + "\t" + dsc);
                                if (spec == null) {
                                                                                    
                                                                             
                                                                            
                                                                                 
                                                                             
                                    Set<String> fSeen = new HashSet<String>();
                                    List<String> fStack = new ArrayList<String>();
                                    List<String> fps = hierarchy.get(owner);
                                    if (fps == null) fps = mappings.obfHierarchy.get(owner);
                                    if (fps != null) fStack.addAll(fps);
                                    while (spec == null && !fStack.isEmpty()) {
                                        String fcur = fStack.remove(0);
                                        if (fcur == null || !fSeen.add(fcur)) continue;
                                        spec = mappings.fieldGetters.get(fcur + "\t" + name + "\t" + dsc);
                                        if (spec != null) break;
                                        List<String> fpp = hierarchy.get(fcur);
                                        if (fpp == null) fpp = mappings.obfHierarchy.get(fcur);
                                        if (fpp != null) fStack.addAll(fpp);
                                    }
                                }
                                if (spec == null && (owner.equals("gs") || owner.equals("dc")) && name.equals("c")) {
                                    Logger.warn("fieldGetters MISS: " + owner + " " + name + " " + dsc
                                            + " keys=" + mappings.fieldGetters.keySet().size()
                                            + " probe=" + mappings.fieldGetters.get("gs\tc\tLix;"));
                                }
                                if (spec == null) {
                                    mv.visitFieldInsn(op, owner, name, dsc);
                                    return;
                                }
                                String[] p = spec.split("\t");
                                if (op == org.objectweb.asm.Opcodes.GETFIELD) {
                                    if ("getter".equals(p[0])) {
                                        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL, owner, p[1], p[2], false);
                                    } else {
                                        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC, p[1], p[2], p[3], false);
                                    }
                                } else if (op == org.objectweb.asm.Opcodes.PUTFIELD) {
                                    if ("static".equals(p[0]) && p.length >= 5) {
                                        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC, p[1], p.length >= 6 ? p[5] : p[2], p[4], false);
                                    } else {
                                        mv.visitInsn(org.objectweb.asm.Opcodes.POP2);
                                        if ("D".equals(dsc) || "J".equals(dsc)) mv.visitInsn(org.objectweb.asm.Opcodes.POP);
                                    }
                                } else if (op == org.objectweb.asm.Opcodes.PUTSTATIC
                                                && "static".equals(p[0]) && p.length >= 5 && p[3].startsWith("()")) {
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,p[1],p.length>=6?p[5]:p[2],p[4],false);
                                } else if (op == org.objectweb.asm.Opcodes.GETSTATIC
                                                && "static".equals(p[0]) && p[3].startsWith("()")) {
                                                                                             
                                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC, p[1], p[2], p[3], false);
                                } else {
                                    mv.visitFieldInsn(op, owner, name, dsc);
                                }
                            }
                        };
                    }
                }, 0);
                bytes = w1.toByteArray();
            }
            ClassReader reader = new ClassReader(bytes);
            ClassWriter writer = new ClassWriter(0);
            currentClass.set(reader.getClassName());
                                                                              
                                                                            
                                                                            
                                                                           
                                                                          
                                                                          
                                           
            final java.util.Map<String, String> fieldRenames = new HashMap<String, String>();
            try {
                final String cls = reader.getClassName();
                final java.util.List<String[]> flds = new ArrayList<String[]>();
                reader.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                    @Override
                    public org.objectweb.asm.FieldVisitor visitField(int acc, String n, String d, String s, Object v) {
                        flds.add(new String[]{n, d});
                        return null;
                    }
                }, 0);
                java.util.Map<String, String> taken = new HashMap<String, String>();
                boolean any = false;
                for (String[] f : flds) {
                    String mappedName = remapper.mapFieldName(cls, f[0], f[1]);
                    String mappedDesc = remapper.mapDesc(f[1]);
                    String key = mappedName + "\t" + mappedDesc;
                    if (taken.containsKey(key)) {
                                                                                          
                        String base = mappedName;
                        String cand = null;
                        for (int i = 1; i < 64; i++) {
                            cand = base + "$lbdup" + i;
                            if (!taken.containsKey(cand + "\t" + mappedDesc)) break;
                            cand = null;
                        }
                        if (cand == null) continue;                                       
                        fieldRenames.put(f[0] + "\t" + f[1], cand);
                        taken.put(cand + "\t" + mappedDesc, f[0]);
                        any = true;
                        Logger.warn("[remap] duplicate field renamed: " + cls + "." + f[0]
                                + " -> " + cand + " (collides with " + taken.get(key) + " on " + key.replace('\t', ' ') + ")");
                    } else {
                        taken.put(key, f[0]);
                    }
                }
                if (any) {
                                                                                      
                    reader = new ClassReader(bytes);
                }
            } catch (Throwable t) {
                Logger.warn("[remap] field dedup pre-pass failed: " + t);
            }
            ClassRemapper adapter = new ClassRemapper(writer, remapper) {
                @Override
                public org.objectweb.asm.FieldVisitor visitField(int acc, String name, String desc, String sig, Object v) {
                    String forced = fieldRenames.get(name + "\t" + desc);
                    if (forced != null) name = forced;
                    return super.visitField(acc, name, desc, sig, v);
                }
                @Override
                public org.objectweb.asm.MethodVisitor visitMethod(int acc, String name, String desc, String sig, String[] ex) {
                    org.objectweb.asm.MethodVisitor mv = super.visitMethod(acc, name, desc, sig, ex);
                    final String cls = currentClass.get();
                    return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9, mv) {
                        @Override
                        public void visitFieldInsn(int op, String owner, String fname, String fdesc) {
                            if (cls != null && owner.equals(cls)) {
                                String forced = fieldRenames.get(fname + "\t" + fdesc);
                                if (forced != null) fname = forced;
                            }
                            super.visitFieldInsn(op, inheritedFieldOwner(owner,fname,fdesc), fname, fdesc);
                        }
                    };
                }
            };
            reader.accept(adapter, 0);
            currentClass.remove();
            bytes = writer.toByteArray();
                                                                               
                                                                             
                                                             
            String dumpDir = System.getProperty("legacybridge.dumpremapped");
            if (dumpDir != null && dumpDir.length() > 0) {
                try {
                    String cn = new ClassReader(bytes).getClassName();
                    java.io.File out = new java.io.File(dumpDir, cn + ".class");
                    if (out.getParentFile() != null) out.getParentFile().mkdirs();
                    java.io.FileOutputStream fos = new java.io.FileOutputStream(out);
                    fos.write(bytes);
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
            bytes = fixCallDescs(bytes);
            bytes = addCovariantBridges(bytes);
            bytes = dedupMethodSigs(bytes);
            bytes = widenOverriddenAccess(bytes);
            bytes = appendLegacySapiCompat(bytes);
            bytes = fixNativeChunkLoadedField(bytes);
            bytes = fixMillenaire(bytes);
            bytes = LegacyAetherBossRemap.remap(bytes);
            bytes = LegacyNbtFieldCompat.remap(bytes);
            bytes = LegacySaveReflection.remap(bytes);
            if(exactMagicChest) bytes=LegacyMagicChestTypeCompat.remapMapped(bytes);
            if(quantumClass!=null) bytes=LegacyMagicChestQuantumCompat.remapMapped(bytes,quantumClass);
            if(washingClass!=null) bytes=LegacyWashingCompat.remapMapped(bytes,washingClass);
            if(machineCraftClass!=null) bytes=LegacyMachineCraftCompat.remapMapped(bytes,machineCraftClass);
            if(chestWebClass!=null) bytes=LegacyChestWebCompat.remapMapped(bytes,chestWebClass);
            if(oaReplicator) bytes=LegacyOAReplicatorCompat.remapMapped(bytes);
            if(conveyorClass!=null) bytes=LegacyConveyorAutomationCompat.remapMapped(bytes,conveyorClass);
            bytes = LegacyNativeChestRemap.remap(bytes);
            if(pfaeffClass!=null)bytes=LegacyPfaeffCompat.remapMapped(bytes,pfaeffClass);
            if(originalEntApi)bytes=LegacyEntApiCompat.remapMapped(bytes);
            if(originalHedge)bytes=LegacyHedgeCompat.remapMapped(bytes);
            if(exactAppleTree)bytes=LegacyAppleTreeCompat.remapMapped(bytes);
            if(exactCocoa!=null)bytes=LegacyCocoaTreesCompat.mapped(bytes,exactCocoa);
            if(exactZLK!=null)bytes=LegacyZLKFoodCompat.mapped(bytes,exactZLK);
            if(originalArmorStand)bytes=LegacyArmorStandRemap.remapMapped(bytes);
            bytes = LegacyPlayerAPIRemap.remap(bytes);
            bytes = LegacyAether101Remap.remap(bytes);
            bytes = LegacyMillenaireHeights.remap(bytes);
            bytes = LegacyMillenaireBiome.remap(bytes);
            bytes = retainRecipeViewerNativeFuels(bytes);
            bytes = LegacyMillenaireTiles.remap(bytes);
            bytes = com.legacybridge.bridge.LegacyBuildCraftCompat.remap(bytes);
            if (btw264) bytes = com.legacybridge.bridge.LegacyBtwEntityCompat.remap(bytes);
            return LegacyDropProvenance.remap(LegacyMobInitialHealth.remap(NetherCraftRemap.mapped(LegacyClayCompat.remapMapped(LegacyFossilCompat.remapMapped(com.legacybridge.bridge.LegacyIC2FurnaceCompat.remap(bytes), fossilClass),clayClass))));
        }

        private byte[] retainRecipeViewerNativeFuels(byte[] bytes){
            ClassReader r=new ClassReader(bytes);if(!r.getClassName().equals("TabRecipeViewerFurnace"))return bytes;
            org.objectweb.asm.tree.ClassNode c=new org.objectweb.asm.tree.ClassNode();r.accept(c,0);
            if(c.fields.stream().noneMatch(f->f.name.equals("fuels")&&f.desc.equals("Ljava/util/ArrayList;")))return bytes;
            int changed=0;
            for(var method:c.methods)if(method.name.equals("<init>")&&method.desc.equals("()V")){
                for(var insn:method.instructions.toArray())if(insn.getOpcode()==org.objectweb.asm.Opcodes.RETURN){
                    var append=new org.objectweb.asm.tree.InsnList();append.add(new org.objectweb.asm.tree.VarInsnNode(org.objectweb.asm.Opcodes.ALOAD,0));
                    append.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETFIELD,c.name,"fuels","Ljava/util/ArrayList;"));
                    append.add(new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFuelCallbacks","retainNativeFuels","(Ljava/util/List;)V",false));
                    method.instructions.insertBefore(insn,append);changed++;
                }
            }
            if(changed==0)return bytes;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
        }

                                                                                   
        private byte[] fixNativeChunkLoadedField(byte[] bytes) {
            ClassReader reader=new ClassReader(bytes);
            org.objectweb.asm.tree.ClassNode node=new org.objectweb.asm.tree.ClassNode();
            reader.accept(node,0);
            boolean changed=false;
            for(var method:node.methods) for(var insn:method.instructions.toArray()) {
                if(insn instanceof org.objectweb.asm.tree.FieldInsnNode f
                        && f.owner.equals("net/minecraft/core/world/chunk/Chunk")
                        && f.name.equals("isChunkLoaded") && f.desc.equals("Z")) {
                    f.name="isLoaded"; changed=true;
                }
            }
            if(!changed)return bytes;
            ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
        }

        private byte[] fixMillenaire(byte[] bytes) {
            ClassReader reader = new ClassReader(bytes);
            String ownerClass = reader.getClassName();
            if (ownerClass.equals("MLPoint") || ownerClass.equals("MLEntityVillager")
                    || ownerClass.equals("MLWorldInfo") || ownerClass.equals("mod_Millenaire")
                    || ownerClass.equals("MLTileEntityBuilding")) {
                org.objectweb.asm.tree.ClassNode node=new org.objectweb.asm.tree.ClassNode();
                reader.accept(node,0);
                for (org.objectweb.asm.tree.MethodNode method : node.methods) {
                    for (org.objectweb.asm.tree.AbstractInsnNode instruction : method.instructions.toArray()) {
                        if (ownerClass.equals("mod_Millenaire")) {
                            String storage="net/minecraft/core/world/save/LevelStorage", legacy="net/minecraft/src/SaveHandler";
                            if (instruction instanceof org.objectweb.asm.tree.TypeInsnNode && instruction.getOpcode()==org.objectweb.asm.Opcodes.CHECKCAST) {
                                org.objectweb.asm.tree.TypeInsnNode cast=(org.objectweb.asm.tree.TypeInsnNode)instruction;
                                if(cast.desc.equals(legacy)) cast.desc=storage;
                            } else if (instruction instanceof org.objectweb.asm.tree.FrameNode) {
                                org.objectweb.asm.tree.FrameNode frame=(org.objectweb.asm.tree.FrameNode)instruction;
                                if (frame.local!=null) java.util.Collections.replaceAll(frame.local,legacy,storage);
                                if (frame.stack!=null) java.util.Collections.replaceAll(frame.stack,legacy,storage);
                            } else if (instruction instanceof org.objectweb.asm.tree.MethodInsnNode) {
                                org.objectweb.asm.tree.MethodInsnNode call=(org.objectweb.asm.tree.MethodInsnNode)instruction;
                                if (call.owner.equals(legacy) && call.name.equals("getSaveDirectory") && call.desc.equals("()Ljava/io/File;")) {
                                    method.instructions.set(call,new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC,
                                            "net/minecraft/src/MillenaireBlocks","saveDirectory","(L"+storage+";)Ljava/io/File;",false));
                                }
                            }
                        }
                        if (!(instruction instanceof org.objectweb.asm.tree.FieldInsnNode)) continue;
                        org.objectweb.asm.tree.FieldInsnNode field=(org.objectweb.asm.tree.FieldInsnNode) instruction;
                        if (field.owner.equals("net/minecraft/core/world/chunk/Chunk") && field.name.equals("isChunkLoaded") && field.desc.equals("Z")) {
                            field.name="isLoaded";
                            continue;
                        }
                        if (!field.owner.equals("net/minecraft/src/PathPoint") || !field.desc.equals("D")
                                || field.getOpcode()!=org.objectweb.asm.Opcodes.GETFIELD) continue;
                        org.objectweb.asm.tree.AbstractInsnNode next=field.getNext();
                        if (next != null && next.getOpcode()==org.objectweb.asm.Opcodes.I2D) method.instructions.remove(next);
                        else method.instructions.insert(field,new org.objectweb.asm.tree.MethodInsnNode(
                                org.objectweb.asm.Opcodes.INVOKESTATIC,"net/minecraft/core/util/helper/MathHelper","floor","(D)I",false));
                    }
                }
                ClassWriter fixed=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
                node.accept(fixed);
                if (!ownerClass.equals("MLTileEntityBuilding")) return fixed.toByteArray();
                reader=new ClassReader(fixed.toByteArray());
            }
            if (!ownerClass.equals("MLBlockPanel") && !ownerClass.equals("MLTileEntityBuilding")) return bytes;
            final ClassReader actualReader = reader;
            ClassWriter writer = new ClassWriter(actualReader, ClassWriter.COMPUTE_MAXS);
            actualReader.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9,writer) {
                @Override public org.objectweb.asm.MethodVisitor visitMethod(int a,String n,String d,String s,String[] x) {
                    org.objectweb.asm.MethodVisitor delegate = super.visitMethod(a,n,d,s,x);
                    if (!ownerClass.equals("MLTileEntityBuilding") || !n.equals("getChestsContent")) return delegate;
                    return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9,delegate) {
                        @Override public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf) {
                            if (op == org.objectweb.asm.Opcodes.INVOKEVIRTUAL
                                    && owner.equals("net/minecraft/core/block/entity/TileEntityChest")) {
                                if (name.equals("getSizeInventory") && desc.equals("()I")) {
                                    super.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"net/minecraft/src/MillenaireBlocks",
                                            "chestSize","(Lnet/minecraft/core/block/entity/TileEntityChest;)I",false);
                                    return;
                                }
                                if (name.equals("getStackInSlot") && desc.equals("(I)Lnet/minecraft/src/ItemStack;")) {
                                    super.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,"net/minecraft/src/MillenaireBlocks",
                                            "chestStack","(Lnet/minecraft/core/block/entity/TileEntityChest;I)Lnet/minecraft/src/ItemStack;",false);
                                    return;
                                }
                            }
                            super.visitMethodInsn(op,owner,name,desc,itf);
                        }
                    };
                }

                @Override public void visitEnd() {
                    if (ownerClass.equals("MLBlockPanel") && actualReader.getSuperName().equals("net/minecraft/src/MillenaireBlocks$Panel")) {
                        String desc="(I)Lnet/minecraft/core/block/entity/TileEntity;";
                        org.objectweb.asm.MethodVisitor m=super.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                                "getBlockEntity",desc,null,null);
                        m.visitCode();
                        m.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD,0);
                        m.visitVarInsn(org.objectweb.asm.Opcodes.ILOAD,1);
                        m.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,actualReader.getSuperName(),"getBlockEntity",desc,false);
                        m.visitInsn(org.objectweb.asm.Opcodes.ARETURN);
                        m.visitMaxs(2,2);
                        m.visitEnd();
                    }
                    super.visitEnd();
                }
            },0);
            return writer.toByteArray();
        }

           
                                                                          
                                                                               
                                                                            
                                                                         
                                                                       
                                                                           
                                                   
           
        private byte[] appendLegacySapiCompat(byte[] bytes) {
            try {
                ClassReader probe = new ClassReader(bytes);
                if (!probe.getClassName().equals("SAPI")) return bytes;
                boolean[] hasIt = new boolean[1];
                probe.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        if (n.equals("reachAdd") && d.equals("(LIReach;)V")) hasIt[0] = true;
                        return null;
                    }
                }, 0);
                if (hasIt[0]) return bytes;
                ClassWriter cw = new ClassWriter(probe, org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
                probe.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, cw) {}, 0);
                org.objectweb.asm.MethodVisitor mv = cw.visitMethod(
                                org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_STATIC,
                                "reachAdd", "(LIReach;)V", null, null);
                mv.visitCode();
                mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                mv.visitMaxs(0, 0);
                mv.visitEnd();
                Logger.info("[remap] SAPI compat: appended legacy reachAdd(LIReach;)V to SAPI");
                return cw.toByteArray();
            } catch (Throwable t) {
                Logger.warn("[remap] SAPI compat append failed: " + t);
                return bytes;
            }
        }

           
                                                                            
                                                                              
                                                                             
                                                                         
                                                                                 
                                                                             
                                                                      
                                                                                
                                                                             
                                                                 
           
        private byte[] fixCallDescs(byte[] bytes) {
            ClassReader r = new ClassReader(bytes);
            ClassWriter w = new ClassWriter(r, 0);
            r.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, w) {
                public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                                                                                
                                                                               
                                                                        
                                                                            
                                                                              
                                                                               
                    if (n.equals("lb$getBlockEntityShim")
                                    && d.equals("()Lnet/minecraft/src/TileEntity;")) {
                        d = "()Lnet/minecraft/core/block/entity/TileEntity;";
                    }
                    final String md = d;
                    return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9,
                                    super.visitMethod(acc, n, md, s, ex)) {
                        public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                            String to = TinyMappings.CALL_DESC_FIXUPS.get(owner + "\t" + name + "\t" + desc);
                            if (to == null && name.equals("lb$getBlockEntityShim")
                                            && desc.equals("()Lnet/minecraft/src/TileEntity;")) {
                                                                               
                                                                   
                                to = "()Lnet/minecraft/core/block/entity/TileEntity;";
                            }
                            if (to != null) {
                                mv.visitMethodInsn(op, owner, name, to, itf);
                                return;
                            }
                            mv.visitMethodInsn(op, owner, name, desc, itf);
                        }

                        public void visitFieldInsn(int op, String owner, String name, String desc) {
                                                                            
                                                                                
                                                                                
                                                                           
                            String[] to = TinyMappings.FIELD_STATIC_FIXUPS.get(owner + "\t" + name + "\t" + desc);
                            if (to != null && op == org.objectweb.asm.Opcodes.GETFIELD) {
                                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                                        to[0], to[1], to[2], false);
                                return;
                            }
                            mv.visitFieldInsn(op, owner, name, desc);
                        }
                    };
                }
            }, 0);
                                                                        
                                                                               
                                                                           
                                                                            
                                                                               
                                                             
            bytes = patchJetpackCeilings(w.toByteArray());
            return bytes;
        }

                                                                             
                                                                           
        private byte[] patchJetpackCeilings(byte[] bytes) {
            try {
                ClassReader r = new ClassReader(bytes);
                if (!r.getClassName().equals("ic2/ItemArmorJetpack")) return bytes;
                org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
                r.accept(cn, 0);
                int patched = 0;
                for (Object o : cn.methods) {
                    org.objectweb.asm.tree.MethodNode mn = (org.objectweb.asm.tree.MethodNode) o;
                    if (!mn.name.equals("useJetpack")) continue;
                    for (Object io : mn.instructions.toArray()) {
                        org.objectweb.asm.tree.AbstractInsnNode in = (org.objectweb.asm.tree.AbstractInsnNode) io;
                        if (in.getOpcode() == org.objectweb.asm.Opcodes.SIPUSH) {
                            org.objectweb.asm.tree.IntInsnNode ii = (org.objectweb.asm.tree.IntInsnNode) in;
                            if (ii.operand == 128) {
                                mn.instructions.set(ii, bridgeCeilingInsn(true));
                                patched++;
                            }
                        } else if (in.getOpcode() == org.objectweb.asm.Opcodes.BIPUSH) {
                            org.objectweb.asm.tree.IntInsnNode ii = (org.objectweb.asm.tree.IntInsnNode) in;
                            if (ii.operand == 100) {
                                mn.instructions.set(ii, bridgeCeilingInsn(false));
                                patched++;
                            }
                        }
                    }
                }
                if (patched > 0) {
                    ClassWriter cw = new ClassWriter(0);
                    cn.accept(cw);
                    Logger.info("[remap] jetpack ceiling patch: " + patched
                                    + " constant(s) -> world-height-scaled (ic2/ItemArmorJetpack.useJetpack)");
                    return cw.toByteArray();
                }
                return bytes;
            } catch (Throwable t) {
                Logger.warn("[remap] jetpack ceiling patch failed: " + t);
                return bytes;
            }
        }

        private static org.objectweb.asm.tree.AbstractInsnNode bridgeCeilingInsn(boolean fuel) {
            return new org.objectweb.asm.tree.MethodInsnNode(
                            org.objectweb.asm.Opcodes.INVOKESTATIC,
                            "com/legacybridge/bridge/LegacyEngineBridge",
                            fuel ? "jetpackCeilingFuel" : "jetpackCeilingElectric",
                            "()I", false);
        }

           
                                                                              
                                                                
                                                                             
                                                                    
                                                                             
                                                                            
                                                                              
                                                                  
           
        private byte[] addCovariantBridges(byte[] bytes) {
            try {
                ClassReader cr = new ClassReader(bytes);
                final String className = cr.getClassName();
                final String superName = cr.getSuperName();
                                                         
                final java.util.Set<String> declared = new HashSet<String>();
                final java.util.List<String[]> methods = new ArrayList<String[]>();
                cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        declared.add(n + d);
                        if((acc & (org.objectweb.asm.Opcodes.ACC_STATIC|org.objectweb.asm.Opcodes.ACC_PRIVATE))==0&&!n.startsWith("<")) methods.add(new String[]{n, d});
                        return null;
                    }
                }, 0);
                                                                               
                                                                       
                                                                         
                java.util.Map<String, String> inheritedReturn = new HashMap<String, String>();
                ClassLoader cl = LegacyRemapper.class.getClassLoader();
                String cur = superName;
                int depth = 0;
                while (cur != null && !cur.equals("java/lang/Object") && depth++ < 12) {
                    Class<?> k;
                    try {
                        k = Class.forName(cur.replace('/', '.'), false, cl);
                    } catch (Throwable t) {
                        break;
                    }
                    for (java.lang.reflect.Method mm : k.getDeclaredMethods()) {
                        if(java.lang.reflect.Modifier.isStatic(mm.getModifiers())||java.lang.reflect.Modifier.isPrivate(mm.getModifiers()))continue;
                        String params = paramsOf(mm);
                        inheritedReturn.putIfAbsent(mm.getName() + params, org.objectweb.asm.Type.getDescriptor(mm.getReturnType()));
                    }
                    Class<?> sup = k.getSuperclass();
                    cur = sup == null ? null : sup.getName().replace('.', '/');
                }
                if (inheritedReturn.isEmpty()) return bytes;
                                                           
                java.util.List<String[]> bridges = new ArrayList<String[]>();
                for (String[] m : methods) {
                    String name = m[0];
                    String desc = m[1];
                    if (desc.startsWith("<")) continue;
                    String params = paramPart(desc);
                    String ret = retPart(desc);
                    String inhRet = inheritedReturn.get(name + params);
                    if (inhRet == null || inhRet.equals(ret)) continue;
                    if (inhRet.equals("V")) continue;
                                                                    
                    if (inhRet.length() == 1 || ret.length() == 1) continue;
                    {
                                                                          
                                                                          
                                                                             
                                                                               
                                                                         
                                                 
                        if (inhRet.length() > 1 && ret.length() > 1
                                        && !isAssignable(ret, inhRet)) {
                            Logger.warn("[remap] skipping covariant bridge " + className + "."
                                            + name + params + ": " + ret + " is not assignable to "
                                            + inhRet + " (unrelated remap targets)");
                            continue;
                        }
                        bridges.add(new String[]{name, params, ret, inhRet});
                    }
                }
                if (bridges.isEmpty()) return bytes;
                                                         
                ClassReader cr2 = new ClassReader(bytes);
                ClassWriter cw2 = new ClassWriter(cr2, org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
                cr2.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, cw2) {
                    @Override
                    public void visit(int v, int a, String n, String s, String sup, String[] itf) {
                        super.visit(v, a, n, s, sup, itf);
                    }
                }, 0);
                for (String[] b : bridges) {
                    String name = b[0], params = b[1], ret = b[2], inhRet = b[3];
                    String bridgeDesc = params + inhRet;
                    if (declared.contains(name + bridgeDesc)) continue;
                    org.objectweb.asm.MethodVisitor mv = cw2.visitMethod(
                            org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_SYNTHETIC | org.objectweb.asm.Opcodes.ACC_BRIDGE,
                            name, bridgeDesc, null, null);
                    mv.visitCode();
                                                                                
                    mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                    int slot = 1;
                    for (org.objectweb.asm.Type t : org.objectweb.asm.Type.getArgumentTypes(params)) {
                        mv.visitVarInsn(t.getOpcode(org.objectweb.asm.Opcodes.ILOAD), slot);
                        slot += t.getSize();
                    }
                    mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL, className, name, params + ret, false);
                    if (inhRet.equals("V")) {
                        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                    } else {
                        org.objectweb.asm.Type rt = org.objectweb.asm.Type.getType(inhRet);
                        if (rt.getSort() >= org.objectweb.asm.Type.ARRAY || rt.getSort() == org.objectweb.asm.Type.OBJECT) {
                            mv.visitInsn(org.objectweb.asm.Opcodes.ARETURN);
                        } else {
                            mv.visitInsn(rt.getOpcode(org.objectweb.asm.Opcodes.IRETURN));
                        }
                    }
                    mv.visitMaxs(6, 6);
                    mv.visitEnd();
                    Logger.info("[remap] covariant bridge added: " + className + "." + name + bridgeDesc + " -> " + ret);
                }
                return cw2.toByteArray();
            } catch (Throwable t) {
                Logger.warn("[remap] covariant bridge pass failed for a class: " + t);
                return bytes;
            }
        }

           
                                                                               
                                                                          
                                                                           
                                                                            
                                                                           
                                                                            
           
        private byte[] dedupMethodSigs(byte[] bytes) {
            try {
                ClassReader cr = new ClassReader(bytes);
                final java.util.Map<String, java.util.List<String>> dupNames = new HashMap<String, java.util.List<String>>();
                cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        String sig = n + "\t" + d;
                        if (!dupNames.containsKey(sig)) {
                            dupNames.put(sig, null);                                 
                            return null;
                        }
                        java.util.List<String> l = dupNames.get(sig);
                        if (l == null) l = new ArrayList<String>();
                                                                
                        int i = 0;
                        String cand;
                        do { cand = n + "$lbdup" + (i++); }
                        while (nameTaken(dupNames, cand, d));
                        l.add(cand);
                        dupNames.put(sig, l);
                        return null;
                    }
                }, 0);
                boolean any = false;
                for (java.util.Map.Entry<String, java.util.List<String>> e : dupNames.entrySet()) {
                    if (e.getValue() != null) any = true;
                }
                if (!any) return bytes;
                for (java.util.Map.Entry<String, java.util.List<String>> e : dupNames.entrySet()) {
                    if (e.getValue() == null) continue;
                    Logger.warn("[remap] duplicate method signature renamed: " + cr.getClassName()
                            + "." + e.getKey().replace('\t', ' ') + " -> " + e.getValue());
                }
                ClassReader cr2 = new ClassReader(bytes);
                ClassWriter cw2 = new ClassWriter(cr2, 0);
                final java.util.Map<String, java.util.List<String>> pending = new HashMap<String, java.util.List<String>>();
                for (java.util.Map.Entry<String, java.util.List<String>> e : dupNames.entrySet()) {
                    if (e.getValue() != null) pending.put(e.getKey(), new ArrayList<String>(e.getValue()));
                }
                cr2.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, cw2) {
                    private final java.util.Set<String> passed = new HashSet<String>();
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        String sig = n + "\t" + d;
                        String to = null;
                        if (pending.containsKey(sig) && passed.contains(sig)) {
                            java.util.List<String> l = pending.get(sig);
                            if (!l.isEmpty()) to = l.remove(0);
                        }
                        passed.add(sig);
                        return super.visitMethod(acc, to != null ? to : n, d, s, ex);
                    }
                }, 0);
                return cw2.toByteArray();
            } catch (Throwable t) {
                Logger.warn("[remap] dedup pass failed for a class: " + t);
                return bytes;
            }
        }

        private static boolean nameTaken(java.util.Map<String, java.util.List<String>> dupNames, String cand, String d) {
            String sig = cand + "\t" + d;
            if (dupNames.containsKey(sig)) return true;
            for (java.util.List<String> l : dupNames.values()) {
                if (l != null && l.contains(cand)) return true;
            }
            return false;
        }

        private static String paramsOf(java.lang.reflect.Method m) {
            StringBuilder sb = new StringBuilder("(");
            for (Class<?> p : m.getParameterTypes()) sb.append(org.objectweb.asm.Type.getDescriptor(p));
            return sb.append(')').toString();
        }

        private static String descOf(java.lang.reflect.Method m) {
            return org.objectweb.asm.Type.getMethodDescriptor(m);
        }

        private static String paramPart(String desc) {
            return desc.substring(0, desc.indexOf(')') + 1);
        }

           
                                                                             
                                                                          
                                                                        
                                                                               
                                                                              
                                                                             
                                                                              
                                                                            
                                                                        
                                                                    
                                                        
           
        private byte[] widenOverriddenAccess(byte[] bytes) {
            try {
                ClassReader cr = new ClassReader(bytes);
                final String className = cr.getClassName();
                final String superName = cr.getSuperName();
                if (superName == null || superName.equals("java/lang/Object")) return bytes;
                                                                            
                ClassLoader cl = LegacyRemapper.class.getClassLoader();
                java.util.Set<String> publicSigs = new HashSet<String>();
                try {
                    Class<?> sup = Class.forName(superName.replace('/', '.'), false, cl);
                    int guard = 0;
                    while (sup != null && guard++ < 24) {
                        for (java.lang.reflect.Method m : sup.getMethods()) {
                                                                                   
                            publicSigs.add(m.getName() + "\t" + descOf(m));
                        }
                        sup = sup.getSuperclass();
                    }
                } catch (Throwable t) {
                    return bytes;                                               
                }
                if (publicSigs.isEmpty()) return bytes;
                final java.util.Set<String> widen = new HashSet<String>();
                cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        boolean priv = (acc & 0x0002) != 0;
                        boolean stat = (acc & 0x0008) != 0;
                        if (!priv && !stat && (acc & 0x0001) == 0
                                        && !n.startsWith("<")
                                        && publicSigs.contains(n + "\t" + d)) {
                            widen.add(n + "\t" + d);
                        }
                        return null;
                    }
                }, 0);
                if (widen.isEmpty()) return bytes;
                ClassReader cr2 = new ClassReader(bytes);
                ClassWriter cw2 = new ClassWriter(cr2, 0);
                cr2.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, cw2) {
                    private final java.util.Set<String> passed = new HashSet<String>();
                    @Override
                    public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                        String sig = n + "\t" + d;
                        if (widen.contains(sig) && !passed.contains(sig)) {
                            passed.add(sig);                                
                            acc = (acc & ~0x0006) | 0x0001;
                            Logger.info("[remap] access widened to public: " + className + "." + n + d);
                        }
                        return super.visitMethod(acc, n, d, s, ex);
                    }
                }, 0);
                return cw2.toByteArray();
            } catch (Throwable t) {
                Logger.warn("[remap] access-widen pass failed for a class: " + t);
                return bytes;
            }
        }

        private static String retPart(String desc) {
            return desc.substring(desc.indexOf(')') + 1);
        }

           
                                                                        
                                                                             
                                                                        
                                                                            
           
        private static boolean isAssignable(String fromDesc, String toDesc) {
            ClassLoader cl = LegacyRemapper.class.getClassLoader();
            Class<?> from = loadDesc(fromDesc, cl);
            Class<?> to = loadDesc(toDesc, cl);
            if (from == null || to == null) return true;
            return to.isAssignableFrom(from);
        }

                                                                            
        private static Class<?> loadDesc(String desc, ClassLoader cl) {
            try {
                if (desc.startsWith("L") && desc.endsWith(";")) {
                    return Class.forName(desc.substring(1, desc.length() - 1).replace('/', '.'), false, cl);
                }
                if (desc.startsWith("[")) {
                    return Class.forName(desc.replace('/', '.'), false, cl);
                }
                return null;
            } catch (Throwable t) {
                return null;
            }
        }

                                                                                             
        private boolean inheritsFromTileEntity(String owner) {
            Set<String> seen = new HashSet<String>();
            java.util.ArrayDeque<String> stack = new java.util.ArrayDeque<String>();
            stack.add(owner);
            while (!stack.isEmpty()) {
                String cur = stack.poll();
                if (cur == null || !seen.add(cur)) continue;
                if (cur.equals("ow") || cur.equals("jh")) return true;
                List<String> ps = hierarchy.get(cur);
                if (ps != null) stack.addAll(ps);
            }
            return false;
        }

    }

                                                                             
    final class TinyMappings {

        final Map<String, String> classes = new HashMap<String, String>();

        static final Map<String, String> DEFAULT_PKG_RENAMES = new HashMap<String, String>();
        static {
                                                                                                         
            DEFAULT_PKG_RENAMES.put("ModLoader", "net/minecraft/src/ModLoader");
            DEFAULT_PKG_RENAMES.put("BaseMod", "net/minecraft/src/BaseMod");
            DEFAULT_PKG_RENAMES.put("BaseModMp", "net/minecraft/src/BaseModMp");
            DEFAULT_PKG_RENAMES.put("MLProp", "net/minecraft/src/MLProp");
            DEFAULT_PKG_RENAMES.put("ModTextureStatic", "net/minecraft/src/ModTextureStatic");
            DEFAULT_PKG_RENAMES.put("Packet230ModLoader", "net/minecraft/src/Packet230ModLoader");
            DEFAULT_PKG_RENAMES.put("ISpawnable","net/minecraft/src/ISpawnable");
            DEFAULT_PKG_RENAMES.put("ModLoaderMp", "net/minecraft/src/ModLoaderMp");
            DEFAULT_PKG_RENAMES.put("AudioMod", "net/minecraft/src/AudioMod");
        }
                                                            
        final Map<String, String> members = new HashMap<String, String>();
                                                                                    
        final Map<String, String> fieldRewrites = new HashMap<String, String>();
                                                             
        final Map<String, Map<String, String>> ownerFieldRewrites = new HashMap<String, Map<String, String>>();
                                                                                                                                  
        final Map<String, String> methodRedirects = new HashMap<String, String>();
                                                                                                                          
        final Map<String, String> fieldGetters = new HashMap<String, String>();
                                                                               
                                                                                
                                                             
        static final Map<String, String> CALL_DESC_FIXUPS = new HashMap<String, String>();
        static {
                                                                              
            CALL_DESC_FIXUPS.put("net/minecraft/core/world/World\tsetBlockTileEntity\t(IIILnet/minecraft/src/TileEntity;)V",
                    "(IIILnet/minecraft/core/block/entity/TileEntity;)V");
                                                                                 
                                                                             
                                                                        
            CALL_DESC_FIXUPS.put("com/legacybridge/bridge/LegacyEngineBridge\tsetBlockTileEntity\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/src/TileEntity;)V",
                    "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/block/entity/TileEntity;)V");
                                                                                     
                                                                                   
            CALL_DESC_FIXUPS.put("com/legacybridge/bridge/LegacyEntityBridge\tsetLegacyPath\t(Lnet/minecraft/src/EntityCreature;Lnet/minecraft/src/PathEntity;)V",
                    "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/src/PathEntity;)V");
                                                                               
                                                                                
                                                                            
                                                                   
                                                                              
            CALL_DESC_FIXUPS.put("com/legacybridge/bridge/LegacyWorldBridge\tcanRespawnHere\t(Lnet/minecraft/src/WorldProvider;)Z",
                    "(Ljava/lang/Object;)Z");
        }
                                                                              
                                                                               
                                                                              
                                                                           
                                                                             
                                                     
        static final Map<String, String[]> FIELD_STATIC_FIXUPS = new HashMap<String, String[]>();
        static {
            FIELD_STATIC_FIXUPS.put("net/minecraft/src/WorldProvider\tisNether\tZ",
                    new String[]{"com/legacybridge/bridge/LegacyWorldBridge", "isNether", "(Ljava/lang/Object;)Z"});
            FIELD_STATIC_FIXUPS.put("net/minecraft/src/WorldProvider\tisHellWorld\tZ",
                    new String[]{"com/legacybridge/bridge/LegacyWorldBridge", "isHellWorld", "(Ljava/lang/Object;)Z"});
        }
                                                                                                                 
        static final Map<String, String> SUPER_REWRITE = new HashMap<String, String>();
        static {
                                                                          
                                                                                  
                                                                                  
                                                                               
            SUPER_REWRITE.put("net/minecraft/core/block/entity/TileEntity", "net/minecraft/src/hook/TileEntityHook");
            SUPER_REWRITE.put("net/minecraft/src/TileEntity", "net/minecraft/src/hook/TileEntityHook");
            SUPER_REWRITE.put("net/minecraft/core/entity/Entity", "net/minecraft/src/hook/EntityHook");
            SUPER_REWRITE.put("net/minecraft/core/entity/Mob", "net/minecraft/src/hook/EntityLivingHook");
        }
                                                                               
        final Map<String, String> targetSuper = new HashMap<String, String>();
                                                                   
        final Map<String, List<String>> targetToObfs = new HashMap<String, List<String>>();
                                                                                 
                                                                                       
        final Map<String, List<String>> obfHierarchy = new HashMap<String, List<String>>();

        static final Map<String, String> REVERSE_CANONICAL = new HashMap<String, String>();

        static TinyMappings loadFromOwnJar() {
            TinyMappings m = new TinyMappings();
            String[] candidates = {
                    "assets/legacybridge/mappings/b173-to-bta.tiny",
                    "mappings/b173-to-bta.tiny"
            };
            for (String path : candidates) {
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(path);
                if (in == null) continue;
                try {
                    m.parse(in);
                    Logger.info("Mappings loaded: " + path);
                } catch (Throwable t) {
                    Logger.error("mappings parse failed: " + path, t);
                }
                break;
            }
                                           
            for (String path : candidates) {
                String specPath = path.replace("b173-to-bta.tiny", "bridge_spec.json");
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(specPath);
                if (in == null) continue;
                try {
                    m.parseBridgeSpec(in);
                    Logger.info("Bridge spec loaded: " + specPath);
                } catch (Throwable t) {
                    Logger.error("bridge spec parse failed: " + specPath, t);
                }
                break;
            }
                                    
            for (String path : candidates) {
                String fgPath = path.replace("b173-to-bta.tiny", "field_getters.json");
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(fgPath);
                if (in == null) continue;
                try {
                    m.parseFieldGetters(in);
                    Logger.info("field getters loaded: " + fgPath + " (" + m.fieldGetters.size() + ")");
                } catch (Throwable t) {
                    Logger.error("field getters parse failed: " + fgPath, t);
                }
                break;
            }
                                                
            for (String path : candidates) {
                String fmPath = path.replace("b173-to-bta.tiny", "final_methods.json");
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(fmPath);
                if (in == null) continue;
                try {
                    m.parseFinalMethods(in);
                    Logger.info("final methods loaded (collision renames)");
                } catch (Throwable t) {
                    Logger.error("final_methods parse failed", t);
                }
                break;
            }
                                    
            for (String path : candidates) {
                String supPath = path.replace("b173-to-bta.tiny", "bta-super.json");
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(supPath);
                if (in == null) continue;
                try {
                    m.parseBtaSuper(in);
                    Logger.info("BTA superchain loaded: " + supPath + " (" + m.targetSuper.size() + ")");
                } catch (Throwable t) {
                    Logger.error("bta-super parse failed: " + supPath, t);
                }
                break;
            }
                                                                           
                                                                                
                                                                             
                                                                           
                                                                  
            for (String path : candidates) {
                String hierPath = path.replace("b173-to-bta.tiny", "obf-hierarchy.tsv");
                InputStream in = LegacyBridge.class.getClassLoader().getResourceAsStream(hierPath);
                if (in == null) continue;
                try {
                    m.parseObfHierarchy(in);
                    Logger.info("obf hierarchy loaded: " + hierPath + " (" + m.obfHierarchy.size() + " classes)");
                } catch (Throwable t) {
                    Logger.error("obf hierarchy parse failed: " + hierPath, t);
                }
                break;
            }
            return m;
        }

        void parseObfHierarchy(InputStream in) throws Exception {
            java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] p = line.split("\t", -1);
                if (p.length < 2 || p[0].isEmpty()) continue;
                List<String> parents = new ArrayList<String>(2);
                if (!p[1].isEmpty()) parents.add(p[1]);
                if (p.length > 2 && !p[2].isEmpty()) {
                    String[] itfs = p[2].split(",");
                    for (String itf : itfs) {
                        if (!itf.isEmpty()) parents.add(itf);
                    }
                }
                obfHierarchy.put(p[0], parents);
            }
            br.close();
        }

        void parseFieldGetters(InputStream in) throws Exception {
            byte[] b = readAllBytes(in);
            String s = new String(b, "UTF-8");
                                                                         
            int fg = s.indexOf("field_getters");
            if (fg < 0) return;
            java.util.regex.Matcher om = java.util.regex.Pattern.compile("\\{[^{}]*\\}").matcher(s.substring(fg));
            java.util.regex.Matcher em = java.util.regex.Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher("");
            while (om.find()) {
                String obj = om.group();
                em.reset(obj);
                while (em.find()) {
                    String key = em.group(1).replace("\\t", "\t");
                    String val = em.group(2).replace("\\t", "\t");
                    fieldGetters.put(key, val);
                }
            }
        }

                                                          
        final Map<String, List<String[]>> finalMethods = new HashMap<String, List<String[]>>();

        void parseFinalMethods(InputStream in) throws Exception {
            byte[] b = readAllBytes(in);
            String s = new String(b, "UTF-8");
                                                                                        
                                                                                
                                                                             
                                                                           
                                                                               
                                                                           
                                                                              
                                                                   
            java.util.regex.Pattern clsPat = java.util.regex.Pattern
                    .compile("\"(net/[^\"]+)\"\\s*:\\s*\\[");
            java.util.regex.Matcher om = clsPat.matcher(s);
            java.util.List<String> names = new ArrayList<String>();
            java.util.List<int[]> marks = new ArrayList<int[]>();
            while (om.find()) {
                names.add(om.group(1));
                marks.add(new int[]{om.start(), om.end()});
            }
            java.util.regex.Pattern pairPat = java.util.regex.Pattern
                    .compile("\\[\\s*\"([^\"]+)\"\\s*,\\s*\"([^\"]+)\"\\s*\\]");
            for (int i = 0; i < names.size(); i++) {
                int from = marks.get(i)[1];
                int to = i + 1 < marks.size() ? marks.get(i + 1)[0] : s.length();
                String seg = s.substring(from, to);
                                                                              
                                                                            
                                                          
                java.util.List<String[]> lst = new ArrayList<String[]>();
                java.util.regex.Matcher mm = pairPat.matcher(seg);
                while (mm.find()) {
                    lst.add(new String[]{mm.group(1), mm.group(2)});
                }
                if (!lst.isEmpty()) {
                    finalMethods.put(names.get(i), lst);
                }
            }
            if (finalMethods.isEmpty()) {
                Logger.warn("final_methods.json parsed EMPTY - final renames disabled");
            }
        }

                                                                                    
        boolean isFinalOnChain(String target, String name, String remappedDesc) {
            int guard = 0;
            String cur = target;
            while (cur != null && guard++ < 16) {
                List<String[]> fm = finalMethods.get(cur);
                if (fm != null) {
                    for (String[] e : fm) {
                        if (e[0].equals(name) && e[1].equals(remappedDesc)) return true;
                    }
                }
                cur = targetSuper.get(cur);
            }
            return false;
        }

        void parseBtaSuper(InputStream in) throws Exception {
            byte[] b = readAllBytes(in);
            String s = new String(b, "UTF-8");
            java.util.regex.Matcher em = java.util.regex.Pattern
                    .compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            while (em.find()) {
                targetSuper.put(em.group(1), em.group(2));
            }
        }

                                                                  
        final Map<String, String> reverse = new HashMap<String, String>();
                                                             
        static final Map<String, String> SHIM_SUPER = new HashMap<String, String>();
        static {
            SHIM_SUPER.put("net/minecraft/src/BlockContainer", "net/minecraft/src/Block");
            SHIM_SUPER.put("net/minecraft/src/ItemTool", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/ItemPickaxe", "net/minecraft/src/ItemTool");
            SHIM_SUPER.put("net/minecraft/src/ItemAxe", "net/minecraft/src/ItemTool");
            SHIM_SUPER.put("net/minecraft/src/ItemSpade", "net/minecraft/src/ItemTool");
            SHIM_SUPER.put("net/minecraft/src/ItemSword", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/ItemHoe", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/ItemFood", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/ItemArmor", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/ItemShears", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/BaseModMp", "net/minecraft/src/BaseMod");
                                                                          
            SHIM_SUPER.put("net/minecraft/src/hook/ItemHook", "net/minecraft/src/Item");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemToolHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemPickaxeHook", "net/minecraft/src/hook/ItemToolHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemAxeHook", "net/minecraft/src/hook/ItemToolHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemSpadeHook", "net/minecraft/src/hook/ItemToolHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemSwordHook", "net/minecraft/src/hook/ItemToolHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemHoeHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemFoodHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemArmorHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemShearsHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/ItemBlockHook", "net/minecraft/src/hook/ItemHook");
            SHIM_SUPER.put("net/minecraft/src/hook/BlockHook", "net/minecraft/src/Block");
            SHIM_SUPER.put("net/minecraft/src/hook/BlockContainerHook", "net/minecraft/src/hook/BlockHook");
        }

        void parse(InputStream in) throws Exception {
            java.util.Scanner sc = new java.util.Scanner(in, "UTF-8");
            int srcIdx = -1, dstIdx = -1;
            boolean headerSeen = false;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                String[] p = line.split("\t");
                if (!headerSeen) {
                    if (!p[0].equals("v1")) continue;
                    for (int i = 1; i < p.length; i++) {
                        if (p[i].equals("official")) srcIdx = i;
                        if (p[i].equals("named")) dstIdx = i;
                    }
                    if (srcIdx >= 0 && dstIdx >= 0) headerSeen = true;
                    continue;
                }
                if (p[0].equals("c")) {
                    if (p.length > Math.max(srcIdx, dstIdx)) {
                        String o = p[srcIdx].replace('.', '/');
                        String t = p[dstIdx].replace('.', '/');
                        classes.put(o, t);
                        List<String> obfs = targetToObfs.get(t);
                        if (obfs == null) {
                            obfs = new ArrayList<String>(2);
                            targetToObfs.put(t, obfs);
                        }
                        obfs.add(o);
                        if (!reverse.containsKey(t)) reverse.put(t, o);
                    }
                } else if (p[0].equals("m") || p[0].equals("f")) {
                                                   
                    if (p.length >= 5) {
                        String owner = p[1].replace('.', '/');
                        String desc = p[2] == null ? "" : p[2];
                        members.put(owner + "\t" + p[3] + "\t" + desc + "\t" + p[0], p[4]);
                    }
                }
            }
            sc.close();
                                                                       
            for (Map.Entry<String, String> ec : REVERSE_CANONICAL.entrySet()) {
                if (classes.containsKey(ec.getValue())) reverse.put(ec.getKey(), ec.getValue());
            }
        }

                                                                                                   
        static {
                                                                                       
            REVERSE_CANONICAL.put("net/minecraft/src/Block", "uu");
            REVERSE_CANONICAL.put("net/minecraft/src/Item", "gm");
            REVERSE_CANONICAL.put("net/minecraft/src/ItemStack", "iz");
            REVERSE_CANONICAL.put("net/minecraft/src/Material", "ln");
            REVERSE_CANONICAL.put("net/minecraft/src/BaseMod", "BaseMod");
            REVERSE_CANONICAL.put("net/minecraft/src/ModLoader", "ModLoader");
            REVERSE_CANONICAL.put("net/minecraft/src/BaseModMp", "BaseModMp");
            REVERSE_CANONICAL.put("net/minecraft/src/MLProp", "MLProp");
        }

        void parseBridgeSpec(InputStream in) throws Exception {
            byte[] b = readAllBytes(in);
            String s = new String(b, "UTF-8");
                                     
            int fr = s.indexOf("\"field_rewrites\"");
            if (fr >= 0) {
                int ob = s.indexOf('{', fr);
                if (ob >= 0) {
                    int depth = 0;
                    int end = ob;
                    for (int i = ob; i < s.length(); i++) {
                        char c = s.charAt(i);
                        if (c == '{') depth++;
                        else if (c == '}') {
                            depth--;
                            if (depth == 0) { end = i; break; }
                        }
                    }
                    String body = s.substring(ob + 1, end);
                    java.util.regex.Matcher mm = java.util.regex.Pattern
                            .compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
                    while (mm.find()) {
                        fieldRewrites.put(mm.group(1), mm.group(2));
                    }
                }
            }
                                                                                         
            int mr = s.indexOf("\"method_redirects\"");
            if (mr >= 0) {
                java.util.regex.Matcher om = java.util.regex.Pattern.compile("\\{[^{}]*\\}").matcher(s.substring(mr));
                while (om.find()) {
                    String o = om.group();
                    String owner = jsonStr(o, "owner"), name = jsonStr(o, "name"), desc = jsonStr(o, "desc");
                    String newOwner = jsonStr(o, "new_owner"), newName = jsonStr(o, "new_name");
                    String receiver = jsonStr(o, "receiver");
                    String st = jsonStr(o, "static");
                    if (st == null) {
                                                                                   
                        java.util.regex.Matcher bm = java.util.regex.Pattern
                                .compile("\"static\"\\s*:\\s*true").matcher(o);
                        if (bm.find()) st = "true";
                    }
                    if (owner != null && name != null && newOwner != null && newName != null) {
                        methodRedirects.put(owner + "\t" + name + "\t" + (desc == null ? "" : desc),
                                newOwner + "\t" + newName + ("true".equals(st) ? "\tstatic" : "")
                                + (receiver != null ? "\t" + receiver : ""));
                    }
                }
                if (!methodRedirects.isEmpty()) {
                    Logger.info("method redirects: " + methodRedirects.size());
                }
            }
        }

        private static String jsonStr(String obj, String key) {
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(obj);
            return m.find() ? m.group(1) : null;
        }

        private static byte[] readAllBytes(InputStream in) throws Exception {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        }

                                                                                                
                                                                               
                                                                              
                                                                               
                                                                                
        final Map<String, String> reconcileCache = new HashMap<String, String>();
        final Map<String, String> reconcileFieldCache = new HashMap<String, String>();

        String resolveTargetOwner(String owner, Map<String, List<String>> hierarchy) {
            String t = classes.get(owner);
            if (t != null) return t;
            List<String> seeds = null;
            if (hierarchy != null) seeds = hierarchy.get(owner);
            if (seeds == null) seeds = obfHierarchy.get(owner);
            if (seeds != null) {
                Set<String> seen = new HashSet<String>();
                List<String> stack = new ArrayList<String>(seeds);
                while (!stack.isEmpty()) {
                    String cur = stack.remove(0);
                    if (cur == null || !seen.add(cur)) continue;
                    String tt = classes.get(cur);
                    if (tt != null) return tt;
                    List<String> pp = hierarchy != null ? hierarchy.get(cur) : null;
                    if (pp == null) pp = obfHierarchy.get(cur);
                    if (pp != null) stack.addAll(pp);
                }
            }
            return null;
        }

        static Class<?> loadTarget(String internal) {
            if (internal == null) return null;
            String dot = internal.replace('/', '.');
            if (!dot.startsWith("net.minecraft.")) return null;                          
            try {
                return Class.forName(dot, false, LegacyBridge.class.getClassLoader());
            } catch (Throwable t) {
                return null;
            }
        }

        static int argcOf(String desc) {
            int n = 0, i = 1;
            while (i < desc.length() && desc.charAt(i) != ')') {
                char c = desc.charAt(i);
                if (c == 'L') {
                    i = desc.indexOf(';', i) + 1;
                    n++;
                } else if (c == '[') {
                    i++;
                } else {
                    i++;
                    n++;
                }
            }
            return n;
        }

        static String descOf(Class<?> c) {
            if (c == int.class) return "I";
            if (c == long.class) return "J";
            if (c == float.class) return "F";
            if (c == double.class) return "D";
            if (c == boolean.class) return "Z";
            if (c == byte.class) return "B";
            if (c == char.class) return "C";
            if (c == short.class) return "S";
            if (c == void.class) return "V";
            String n = c.getName().replace('.', '/');
            return c.isArray() ? n : 'L' + n + ';';
        }

        static String typeDescOf(Class<?>[] params, Class<?> ret) {
            StringBuilder sb = new StringBuilder("(");
            for (Class<?> p : params) sb.append(descOf(p));
            sb.append(')').append(descOf(ret));
            return sb.toString();
        }

           
                                                                               
                                                                                 
           
        String reconcileMethod(String owner, String name, String obfDesc, String newName,
                               Map<String, List<String>> hierarchy) {
            if (newName == null || obfDesc == null || !obfDesc.startsWith("(")) return null;
                                                                            
                                                                           
                                                                             
                                                                           
            if (owner != null && owner.startsWith("com/legacybridge/")) return null;
            String key = owner + "\t" + name + "\t" + obfDesc;
            String cached = reconcileCache.get(key);
            if (cached != null) return cached.isEmpty() ? null : cached;
            String result = null;
            try {
                String target = resolveTargetOwner(owner, hierarchy);
                Class<?> k = loadTarget(target);
                if (k != null) {
                    int argc = argcOf(obfDesc);
                    String generic = remapDescriptor(obfDesc);
                                                                                     
                    for (Class<?> c = k; c != null && c != Object.class; c = c.getSuperclass()) {
                        boolean exact = false;
                        for (java.lang.reflect.Method mm : c.getDeclaredMethods()) {
                            if (mm.getName().equals(newName) && typeDescOf(mm.getParameterTypes(), mm.getReturnType()).equals(generic)) {
                                exact = true;
                                break;
                            }
                        }
                        if (exact) {
                            result = null;                                      
                            break;
                        }
                    }
                                                                                    
                    if (result == null) {
                        boolean stop = false;
                        for (Class<?> c = k; c != null && c != Object.class && result == null && !stop; c = c.getSuperclass()) {
                            java.lang.reflect.Method hit = null;
                            int matches = 0;
                            for (java.lang.reflect.Method mm : c.getDeclaredMethods()) {
                                if (!mm.getName().equals(newName)) continue;
                                if (mm.getParameterCount() != argc) continue;
                                matches++;
                                hit = mm;
                            }
                            if (matches == 1) {
                                result = typeDescOf(hit.getParameterTypes(), hit.getReturnType());
                            } else if (matches > 1) {
                                stop = true;                                          
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            reconcileCache.put(key, result == null ? "" : result);
            return result;
        }

                                                                                          
        String reconcileField(String owner, String name, String obfDesc, String newName,
                              Map<String, List<String>> hierarchy) {
            if (newName == null || obfDesc == null) return null;
            String key = owner + "\t" + name + "\t" + obfDesc;
            String cached = reconcileFieldCache.get(key);
            if (cached != null) return cached.isEmpty() ? null : cached;
            String result = null;
            try {
                String target = resolveTargetOwner(owner, hierarchy);
                Class<?> k = loadTarget(target);
                if (k != null) {
                    while (k != null && k != Object.class) {
                        java.lang.reflect.Field hit = null;
                        int matches = 0;
                        for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                            if (!f.getName().equals(newName)) continue;
                            matches++;
                            hit = f;
                        }
                        if (matches == 1) {
                            result = descOf(hit.getType());
                            break;
                        }
                        k = k.getSuperclass();
                    }
                }
            } catch (Throwable ignored) {
            }
            reconcileFieldCache.put(key, result == null ? "" : result);
            return result;
        }

        String mapClass(String internalName) {
            int dims = 0;
            while (dims < internalName.length() && internalName.charAt(dims) == '[') dims++;
            if (dims > 0) {
                String elem = internalName.substring(dims);
                if (elem.startsWith("L") && elem.endsWith(";")) {
                    elem = elem.substring(1, elem.length() - 1);
                    return internalName.substring(0, dims) + "L" + mapClass(elem) + ";";
                }
                return internalName;
            }
            String m = classes.get(internalName);
            if (m == null) m = DEFAULT_PKG_RENAMES.get(internalName);
            return m == null ? internalName : m;
        }

        String mapMember(String owner, String name, String desc, boolean isMethod,
                         Map<String, List<String>> hierarchy) {
                                                                                 
                                                                                         
            String key = owner + "\t" + name + "\t" + (desc == null ? "" : desc) + "\t" + (isMethod ? "m" : "f");
            String to = members.get(key);
            if (to != null) return to;
                                                                          
            String target = classes.get(owner);
            if (target != null) {
                List<String> aliases = targetToObfs.get(target);
                if (aliases != null) {
                    for (String alias : aliases) {
                        if (alias.equals(owner)) continue;
                        String v = members.get(alias + "\t" + name + "\t" + (desc == null ? "" : desc) + "\t" + (isMethod ? "m" : "f"));
                        if (v != null) return v;
                    }
                }
            }
                                                                                 
                                                                                 
            if (classes.containsKey(owner)) {
                String t = classes.get(owner);
                int guard = 0;
                while (t != null && guard++ < 12) {
                    String orig = reverse.get(t);
                    if (orig != null) {
                        String v = members.get(orig + "\t" + name + "\t" + (desc == null ? "" : desc) + "\t" + (isMethod ? "m" : "f"));
                        if (v != null) return v;
                    }
                    String sup = SHIM_SUPER.get(t);
                    if (sup == null && t.startsWith("net/minecraft/src/Item") && !t.equals("net/minecraft/src/Item")) sup = "net/minecraft/src/Item";
                    else if (sup == null && t.startsWith("net/minecraft/src/Block") && !t.equals("net/minecraft/src/Block")) sup = "net/minecraft/src/Block";
                    else if (sup == null && t.startsWith("net/minecraft/src/WorldGen") && !t.equals("net/minecraft/src/WorldGenerator")) sup = "net/minecraft/src/WorldGenerator";
                    t = sup;
                }
            }
            if (hierarchy != null && !classes.containsKey(owner) == false) {
                                                                               
                                                                               
                                                    
            }
                                                                                
                                                                                
                                                                                  
                                                                            
                                                                            
                                                                             
            {
                List<String> ps = hierarchy != null ? hierarchy.get(owner) : null;
                if (ps == null) ps = obfHierarchy.get(owner);
                if (ps != null || hierarchy != null || !obfHierarchy.isEmpty()) {
                Set<String> seen = new HashSet<String>();
                List<String> stack = new ArrayList<String>();
                if (ps != null) stack.addAll(ps);
                while (!stack.isEmpty()) {
                    String cur = stack.remove(0);
                    if (cur == null || !seen.add(cur)) continue;
                    String k2 = cur + "\t" + name + "\t" + (desc == null ? "" : desc) + "\t" + (isMethod ? "m" : "f");
                    String v2 = members.get(k2);
                    if (v2 != null) return v2;
                    List<String> pp = hierarchy != null ? hierarchy.get(cur) : null;
                    if (pp == null) pp = obfHierarchy.get(cur);
                    if (pp != null) stack.addAll(pp);
                }
                }
            }
            if (!isMethod && name.length() <= 3 && members.get(key) == null) {
                if ("uu".equals(owner) || "bn".equals(name)) {
                    Logger.warn("MISS: owner=" + owner + " name=" + name + " desc=" + desc);
                }
            }
            if (!isMethod && !classes.containsKey(owner) && name.length() <= 2) {
                                                                                 
                                                                        
                                                                         
                                                                            
                                                             
                if (owner.indexOf('/') < 0) {
                    String key2 = owner + "\t" + name;
                                                                              
                                                                          
                                                                           
                                                             
                    Logger.debug("unmapped field: " + owner + " . " + name + " " + desc
                            + " chain=" + hierarchyChainOf(owner, hierarchy));
                }
            }
            return name;
        }

        private String hierarchyChainOf(String owner, Map<String, List<String>> hier) {
            if (hier == null) return "null";
            List<String> ps = hier.get(owner);
            return ps == null ? "none" : String.join(",", ps);
        }

        String remapDescriptor(String desc) {
            StringBuilder out = new StringBuilder();
            int i = 0;
            while (i < desc.length()) {
                char c = desc.charAt(i);
                if (c == 'L') {
                    int semi = desc.indexOf(';', i);
                    if (semi < 0) { out.append(desc.substring(i)); break; }
                    out.append('L').append(mapClass(desc.substring(i + 1, semi))).append(';');
                    i = semi + 1;
                } else {
                    out.append(c);
                    i++;
                }
            }
            return out.toString();
        }
    }
}
