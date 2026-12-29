package com.legacybridge.bridge;

import com.legacybridge.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.Type;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.regex.Pattern;
import java.util.zip.*;








public final class LegacyBabricIntermediary {
    private static final String ROOT="/assets/legacybridge/mappings/";
    private static final String TABLE_SHA="c309a83eb95f05114167b7346ab65fde4cd787fd018949251eb78ec98f26d011";
    private static final String VERSION="babric-intermediary-v6-source-packet-types";
    private static final String MINECRAFT="net/minecraft/client/Minecraft";
    private static final String TRACKER="net/minecraft/class_488";
    private static final String TRACKER_BRIDGE="com/legacybridge/bridge/LegacyStationServerTracker";
    private static final String CONVERTIBLE="net/modificationstation/stationapi/api/item/ItemConvertible";
    private static final String CONVERTIBLE_BRIDGE="net/minecraft/src/StationItemConvertible";
    private static final String TRANSLATION_ACCESSOR="net/minecraft/src/StationTranslationAccessor";
    private static final String HASH="net/minecraft/class_80";



    private static final String SOURCE_PLAYER_SERVER="net/minecraft/class_69",SOURCE_HANDLER_SERVER="net/minecraft/class_11",SOURCE_HANDLER="net/minecraft/class_240",SOURCE_PACKET="net/minecraft/class_169";
    private static final String NATIVE_PLAYER_SERVER="net/minecraft/server/entity/player/PlayerServer",NATIVE_HANDLER_SERVER="net/minecraft/server/net/handler/PacketHandlerServer",NATIVE_HANDLER="net/minecraft/core/net/handler/PacketHandler";
    private static final String APPLET="net/minecraft/client/MinecraftApplet";
    private static final Pattern NUMERIC_CLASS=Pattern.compile("net/minecraft/(?:class_[0-9]+|client/Minecraft(?:Applet)?\\$class_[0-9]+)(?:\\$[^/]+)*");
    private static final Pattern NUMERIC_MEMBER=Pattern.compile("(?:method|field)_[0-9]+");
    private static final int MAX_ENTRIES=16384, MAX_CLASS=16<<20, MAX_MANIFEST=1<<20;
    private static final long MAX_ARCHIVE=256L<<20, MAX_CLASS_TOTAL=64L<<20, MAX_EXPANDED=512L<<20;
    private static final LocalDateTime ZIP_TIME=LocalDateTime.of(2000,1,1,0,0);
    private static volatile Mappings mappings;
    private LegacyBabricIntermediary(){}

    private record Member(String owner,String name,String desc,boolean method){}
    private record Local(List<String> parents,Map<Member,Integer> declarations){}
    private record Mappings(Map<String,String> classes,Map<Member,String> members,Map<String,List<String>> parents,String identity){}
    private record Archive(List<ZipEntry> entries,Map<String,byte[]> classes,Map<String,Local> locals){}
    private record Normalized(Map<String,byte[]> classes,int changed,int unresolved,boolean recognized){}





    public static final class SharedHierarchy {
        private static final int MAX_ARCHIVES=256,MAX_CLASSES=65536,MAX_MEMBERS=1000000;
        private final Map<String,Local> pending=new LinkedHashMap<>();
        private final Map<Path,String> sources=new LinkedHashMap<>();
        private int members;
        private Map<String,Local> frozen;
        private String identity;
        public void add(File original)throws IOException {
            if(frozen!=null)throw new IllegalStateException("Intermediary hierarchy already frozen");
            Path source=original.getCanonicalFile().toPath();
            if(sources.containsKey(source))return;
            if(sources.size()>=MAX_ARCHIVES)throw new IOException("Too many shared intermediary archives");
            ensureSource(source);
            String hash=fingerprint(source,MAX_ARCHIVE);
            Map<String,Local> entries;
            try(ZipFile zip=new ZipFile(source.toFile())){
                entries=scan(zip,mappings(),false).locals;
            }
            if(!hash.equals(fingerprint(source,MAX_ARCHIVE)))throw new IOException("Dependency archive changed during intermediary hierarchy scan");
            int newClasses=0,newMembers=0;
            for(var entry:entries.entrySet())if(!pending.containsKey(entry.getKey())){
                newClasses++;newMembers+=entry.getValue().declarations.size();
                if(newClasses>MAX_CLASSES-pending.size()||newMembers>MAX_MEMBERS-members)
                    throw new IOException("Shared intermediary hierarchy size limit");
            }
            for(var entry:entries.entrySet())pending.putIfAbsent(entry.getKey(),entry.getValue());
            members+=newMembers;
            sources.put(source,hash);
        }
        public void freeze(){
            if(frozen!=null)return;
            MessageDigest digest=sha256();
            digest.update("shared-intermediary-hierarchy-v1".getBytes(StandardCharsets.US_ASCII));
            for(String hash:sources.values()){
                digest.update((byte)0);digest.update(hash.getBytes(StandardCharsets.US_ASCII));
            }
            identity=hex(digest.digest());
            frozen=Map.copyOf(pending);
            pending.clear();
        }
        public String cacheIdentity(){
            if(frozen==null)throw new IllegalStateException("Intermediary hierarchy must be frozen");
            return identity;
        }
        private void verify(File source,String hash)throws IOException {
            if(frozen==null)throw new IllegalStateException("Intermediary hierarchy must be frozen before normalization");
            if(!hash.equals(sources.get(source.getCanonicalFile().toPath())))
                throw new IOException("Source archive absent/changed since shared intermediary scan");
        }
    }



    public static boolean usesIntermediary(File original)throws IOException{
        ensureSource(original.toPath());
        Mappings m=mappings();
        try(ZipFile zip=new ZipFile(original)){
            Archive a=scan(zip,m);
            Session remap=new Session(m,a.locals);
            remap.translationAccessors=translationAccessors(a);
            for(byte[] b:a.classes.values()){
                transform(b,remap);
                if(remap.recognized)return true;
            }
            return false;
        }
    }





    public static File normalize(File original,File cacheDir)throws IOException{
        return normalize(original,cacheDir,null);
    }

    public static File normalize(File original,File cacheDir,SharedHierarchy shared)throws IOException{
        return normalize(original,cacheDir,shared,false);
    }

    public static File normalize(File original,File cacheDir,SharedHierarchy shared,boolean localizeClientPresentation)throws IOException{
        Path source=original.toPath();
        ensureSource(source);
        Mappings m=mappings();
        String sourceHash=fingerprint(source,MAX_ARCHIVE);
        if(shared!=null)shared.verify(original,sourceHash);
        String basename=original.getName();
        if(!safeName(basename,false)||basename.indexOf('/')>=0)throw new IOException("Unsafe source archive basename");



        Path root=directoryTree(cacheDir.toPath(),false);
        Path base=root.resolve((shared==null?VERSION:VERSION+"-shared")+(localizeClientPresentation?"-scoped-presentation-v2":""));
        Path location=base.resolve(sourceHash+"-"+m.identity+(shared==null?"":"-"+shared.identity));
        directoryTree(location,false);
        Path output=location.resolve(basename);
        Path digestFile=location.resolve(basename+".sha256");
        if(validCache(output,digestFile,sourceHash))return output.toFile();
        if(Files.isSymbolicLink(output)||Files.isSymbolicLink(digestFile))throw new IOException("Unsafe intermediary cache link");
        try(ZipFile zip=new ZipFile(original)){
            Archive a=scan(zip,m);
            Normalized normalized=normalize(a,m,shared==null?Map.of():shared.frozen,localizeClientPresentation);
            if(!normalized.recognized)return original;
            directoryTree(location,true);
            if(Files.isSymbolicLink(output)||Files.isSymbolicLink(digestFile))throw new IOException("Unsafe intermediary cache link");
            Path incoming=Files.createTempFile(location,".intermediary-",".tmp");
            Path digestIncoming=null;
            try{
                write(zip,a,normalized,incoming);
                if(!sourceHash.equals(fingerprint(source,MAX_ARCHIVE)))throw new IOException("Source archive changed during intermediary normalization");
                String sha=fingerprint(incoming,MAX_EXPANDED);
                digestIncoming=Files.createTempFile(location,".intermediary-digest-",".tmp");
                Files.writeString(digestIncoming,sourceHash+"\n"+sha+"\n",StandardCharsets.US_ASCII,StandardOpenOption.TRUNCATE_EXISTING);
                publish(incoming,output);
                publish(digestIncoming,digestFile);
                Logger.info("[babric intermediary] "+basename+" original="+sourceHash.substring(0,12)+
                    " normalized="+sha.substring(0,12)+" class changes="+normalized.changed+
                    " unresolved numeric members="+normalized.unresolved+
                    " (client namespace plus explicit server tracker; Mixin/access widener unchanged)");
                return output.toFile();
            }finally{
                Files.deleteIfExists(incoming);
                if(digestIncoming!=null)Files.deleteIfExists(digestIncoming);
            }
        }
    }

    private static void ensureSource(Path p)throws IOException{
        if(!Files.isRegularFile(p)||Files.size(p)>MAX_ARCHIVE)throw new IOException("Missing or oversized intermediary archive");
    }

    private static Path directoryTree(Path requested,boolean create)throws IOException{
        Path absolute=requested.toAbsolutePath().normalize(),cursor=absolute.getRoot();
        if(cursor==null)throw new IOException("Missing intermediary cache root");
        for(Path component:absolute){
            cursor=cursor.resolve(component);
            if(!Files.exists(cursor,LinkOption.NOFOLLOW_LINKS)){
                if(!create)return absolute;
                try{Files.createDirectory(cursor);}catch(FileAlreadyExistsException exists){}
            }
            if(Files.isSymbolicLink(cursor)||!Files.isDirectory(cursor,LinkOption.NOFOLLOW_LINKS)||
                !cursor.toRealPath().equals(cursor))throw new IOException("Unsafe intermediary cache path component: "+component);
        }
        return absolute;
    }

    private static boolean validCache(Path output,Path digestFile,String source)throws IOException{
        if(!Files.isRegularFile(output,LinkOption.NOFOLLOW_LINKS)||!Files.isRegularFile(digestFile,LinkOption.NOFOLLOW_LINKS))return false;
        if(Files.size(digestFile)>132||Files.size(output)>MAX_EXPANDED)return false;
        try{
            String[] parts=Files.readString(digestFile,StandardCharsets.US_ASCII).split("\\R");
            return parts.length==2&&parts[0].equals(source)&&parts[1].matches("[a-f0-9]{64}")&&parts[1].equals(fingerprint(output,MAX_EXPANDED));
        }catch(IOException corrupt){return false;}
    }

    private static void publish(Path from,Path to)throws IOException{
        if(Files.isSymbolicLink(to))throw new IOException("Unsafe intermediary cache link");
        try{Files.move(from,to,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        catch(AtomicMoveNotSupportedException unavailable){Files.move(from,to,StandardCopyOption.REPLACE_EXISTING);}
    }

    private static MessageDigest sha256(){
        try{return MessageDigest.getInstance("SHA-256");}
        catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    private static String hex(byte[] b){return HexFormat.of().formatHex(b);}
    private static String fingerprint(Path p,long maximum)throws IOException{
        MessageDigest sha=sha256();long total=0;byte[] buffer=new byte[8192];
        try(InputStream in=Files.newInputStream(p)){
            for(int n;(n=in.read(buffer))!=-1;){total+=n;if(total>maximum)throw new IOException("Oversized intermediary artifact");sha.update(buffer,0,n);}
        }
        return hex(sha.digest());
    }

    private static Mappings mappings()throws IOException{
        Mappings cached=mappings;if(cached!=null)return cached;
        synchronized(LegacyBabricIntermediary.class){
            if(mappings!=null)return mappings;
            byte[] tiny=resource(ROOT+"babric-b173-intermediary.tiny",1<<20);
            if(!hex(sha256().digest(tiny)).equals(TABLE_SHA))throw new IOException("Pinned Babric mapping checksum mismatch");
            byte[] hierarchy=resource(ROOT+"obf-hierarchy.tsv",1<<20);
            Map<String,String> classes=new HashMap<>();
            Map<Member,String> members=new HashMap<>();
            Map<String,String> inverse=new HashMap<>();
            try(BufferedReader br=new BufferedReader(new InputStreamReader(new ByteArrayInputStream(tiny),StandardCharsets.UTF_8))){
                if(!"v1\tintermediary\tglue\tserver\tclient".equals(br.readLine()))throw new IOException("Unexpected Babric Tiny header");
                for(String line;(line=br.readLine())!=null;){
                    if(line.startsWith("#")||line.isEmpty())continue;
                    String[] f=line.split("\t",-1);
                    if("CLASS".equals(f[0])&&f.length==5){
                        if(f[4].isEmpty())continue;
                        if(classes.putIfAbsent(f[1],f[4])!=null||inverse.putIfAbsent(f[4],f[1])!=null)throw new IOException("Duplicate client mapping");
                    }else if(("METHOD".equals(f[0])||"FIELD".equals(f[0]))&&f.length==7){
                        if(f[6].isEmpty())continue;
                        Member key=new Member(f[1],f[3],f[2],"METHOD".equals(f[0]));
                        String prior=members.putIfAbsent(key,f[6]);
                        if(prior!=null&&!prior.equals(f[6]))throw new IOException("Conflicting intermediary member mapping");
                    }else throw new IOException("Unexpected Babric Tiny record");
                }
            }


            if(classes.size()!=675)throw new IOException("Unexpected pinned client class count");
            classes.put(MINECRAFT,"Minecraft");
            classes.put(APPLET,"MinecraftApplet");
            inverse.put(MINECRAFT,MINECRAFT);inverse.put(APPLET,APPLET);
            inverse.put("Minecraft",MINECRAFT);inverse.put("MinecraftApplet",APPLET);
            Map<String,List<String>> parents=new HashMap<>();
            try(BufferedReader br=new BufferedReader(new InputStreamReader(new ByteArrayInputStream(hierarchy),StandardCharsets.UTF_8))){
                for(String line;(line=br.readLine())!=null;){
                    if(line.isEmpty())continue;
                    String[] f=line.split("\t",-1);
                    if(f.length<2||f[0].isEmpty())throw new IOException("Malformed original class hierarchy");
                    List<String> chain=new ArrayList<>();
                    if(!f[1].isEmpty())chain.add(inverse.getOrDefault(f[1],f[1]));
                    if(f.length>2)for(String i:f[2].split(","))if(!i.isEmpty())chain.add(inverse.getOrDefault(i,i));
                    parents.put(inverse.getOrDefault(f[0],f[0]),List.copyOf(chain));
                }
            }
            if(parents.isEmpty())throw new IOException("Missing original class hierarchy");
            MessageDigest fingerprint=sha256();
            fingerprint.update(VERSION.getBytes(StandardCharsets.US_ASCII));fingerprint.update(tiny);fingerprint.update(hierarchy);

            List<Class<?>> implementation=new ArrayList<>();implementation.add(LegacyBabricIntermediary.class);
            for(int i=0;i<implementation.size();i++)implementation.addAll(Arrays.asList(implementation.get(i).getDeclaredClasses()));
            implementation.sort(Comparator.comparing(Class::getName));
            for(Class<?> c:implementation)fingerprint.update(resource("/"+c.getName().replace('.','/')+".class",MAX_CLASS));
            mappings=new Mappings(Map.copyOf(classes),Map.copyOf(members),Map.copyOf(parents),hex(fingerprint.digest()));
            return mappings;
        }
    }

    private static byte[] resource(String name,int limit)throws IOException{
        try(InputStream in=LegacyBabricIntermediary.class.getResourceAsStream(name)){
            if(in==null)throw new IOException("Missing intermediary resource "+name);
            byte[] b=in.readNBytes(limit+1);if(b.length>limit)throw new IOException("Oversized intermediary resource");return b;
        }
    }

    private static boolean safeName(String name,boolean directory){
        if(name.isEmpty()||name.length()>2048||name.startsWith("/")||name.indexOf('\\')>=0||name.indexOf(':')>=0)return false;
        if(name.chars().anyMatch(c->c<32||c==127))return false;
        String n=directory&&name.endsWith("/")?name.substring(0,name.length()-1):name;
        if(n.isEmpty())return false;
        for(String segment:n.split("/",-1))if(segment.isEmpty()||segment.equals(".")||segment.equals(".."))return false;
        return true;
    }

    private static Archive scan(ZipFile zip,Mappings m)throws IOException{
        return scan(zip,m,true);
    }
    private static Archive scan(ZipFile zip,Mappings m,boolean retainClasses)throws IOException{
        if(zip.size()>MAX_ENTRIES)throw new IOException("Too many intermediary archive entries");
        List<ZipEntry> entries=new ArrayList<>();
        Set<String> names=new HashSet<>(),folded=new HashSet<>(),files=new HashSet<>();
        long expanded=0,classBytes=0;
        Map<String,byte[]> classes=new LinkedHashMap<>();
        Map<String,Local> locals=new HashMap<>();
        for(Enumeration<? extends ZipEntry> it=zip.entries();it.hasMoreElements();){
            ZipEntry e=it.nextElement();String name=e.getName();
            if(!safeName(name,e.isDirectory()))throw new IOException("Unsafe intermediary archive path: "+name);
            String key=e.isDirectory()&&name.endsWith("/")?name.substring(0,name.length()-1):name;
            if(!names.add(key)||!folded.add(key.toLowerCase(Locale.ROOT)))throw new IOException("Duplicate intermediary archive path: "+name);
            if(!e.isDirectory())files.add(key.toLowerCase(Locale.ROOT));
            long size=e.getSize();
            if(size<0||size>MAX_EXPANDED-expanded)throw new IOException("Expanded intermediary archive limit");
            expanded+=size;entries.add(e);
            if(e.isDirectory()||!name.endsWith(".class")||name.startsWith("META-INF/versions/"))continue;
            if(size>MAX_CLASS||size>MAX_CLASS_TOTAL-classBytes)throw new IOException("Intermediary class size limit");
            classBytes+=size;
            byte[] bytes=read(zip,e,MAX_CLASS);
            ClassNode c=new ClassNode();
            try{new ClassReader(bytes).accept(c,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
            catch(RuntimeException bad){throw new IOException("Invalid intermediary class: "+name,bad);}
            if(!name.equals(c.name+".class"))throw new IOException("Intermediary class/path mismatch: "+name);
            if((NUMERIC_CLASS.matcher(c.name).matches()&&m.classes.containsKey(c.name))||MINECRAFT.equals(c.name)||APPLET.equals(c.name))
                throw new IOException("Bundled vanilla intermediary class replacement unsupported: "+name);
            List<String> chain=new ArrayList<>(); if(c.superName!=null)chain.add(c.superName);chain.addAll(c.interfaces);
            Map<Member,Integer> declarations=new HashMap<>();
            c.fields.forEach(f->declarations.put(new Member(c.name,f.name,f.desc,false),f.access));
            c.methods.forEach(v->declarations.put(new Member(c.name,v.name,v.desc,true),v.access));
            if(locals.putIfAbsent(c.name,new Local(List.copyOf(chain),Map.copyOf(declarations)))!=null)throw new IOException("Duplicate intermediary class: "+name);
            if(retainClasses)classes.put(name,bytes);
        }
        for(String name:folded)for(int slash=name.indexOf('/');slash>=0;slash=name.indexOf('/',slash+1))
            if(files.contains(name.substring(0,slash)))throw new IOException("File used as archive directory: "+name);
        return new Archive(List.copyOf(entries),Map.copyOf(classes),Map.copyOf(locals));
    }

    private static byte[] read(ZipFile zip,ZipEntry e,int limit)throws IOException{
        if(e.getSize()>limit)throw new IOException("Oversized intermediary entry "+e.getName());
        try(InputStream in=zip.getInputStream(e)){
            byte[] data=in.readNBytes(limit+1);if(data.length>limit||data.length!=e.getSize())throw new IOException("Invalid intermediary entry size "+e.getName());
            CRC32 crc=new CRC32();crc.update(data);if(e.getCrc()!=crc.getValue())throw new IOException("Invalid intermediary entry CRC "+e.getName());return data;
        }
    }

    private static Normalized normalize(Archive a,Mappings m,Map<String,Local> shared,boolean localizeClientPresentation)throws IOException{
        Session remap=new Session(m,a.locals,shared);
        remap.translationAccessors=translationAccessors(a);
        Map<String,byte[]> replaced=new HashMap<>();
        boolean presentationChanged=false;
        for(ZipEntry e:a.entries){
            byte[] bytes=a.classes.get(e.getName());if(bytes==null)continue;
            byte[] before=LegacyScopedPresentationTransform.transform(bytes,localizeClientPresentation);
            if(before!=bytes)presentationChanged=true;
            byte[] result=transform(before,remap);
            if(result!=bytes)replaced.put(e.getName(),result);
        }
        return new Normalized(Map.copyOf(replaced),replaced.size(),remap.unresolved.size(),remap.recognized||presentationChanged);
    }

    private static AnnotationNode annotation(List<AnnotationNode> visible,List<AnnotationNode> invisible,String desc){
        if(visible!=null)for(var a:visible)if(desc.equals(a.desc))return a;
        if(invisible!=null)for(var a:invisible)if(desc.equals(a.desc))return a;
        return null;
    }
    private static Object annotationValue(AnnotationNode annotation,String key){
        if(annotation!=null&&annotation.values!=null)for(int i=0;i+1<annotation.values.size();i+=2)
            if(key.equals(annotation.values.get(i)))return annotation.values.get(i+1);
        return null;
    }



    private static boolean sourceEntityAccessors(ClassNode node){
        if((node.access&Opcodes.ACC_INTERFACE)==0)return false;
        var mixin=annotation(node.visibleAnnotations,node.invisibleAnnotations,"Lorg/spongepowered/asm/mixin/Mixin;");
        Object targets=annotationValue(mixin,"value");
        if(!(targets instanceof List<?> list)||list.size()!=1||!(list.get(0) instanceof Type target)
                ||!"net/minecraft/class_206".equals(target.getInternalName()))return false;
        boolean changed=false;
        for(var method:node.methods){
            if((method.access&Opcodes.ACC_STATIC)==0||!"()Ljava/util/Map;".equals(method.desc))continue;
            var accessor=annotation(method.visibleAnnotations,method.invisibleAnnotations,"Lorg/spongepowered/asm/mixin/gen/Accessor;");
            Object field=annotationValue(accessor,"value");
            String bridge="field_757".equals(field)?"view":"field_758".equals(field)?"reverseView":null;
            if(bridge==null||method.tryCatchBlocks!=null&&!method.tryCatchBlocks.isEmpty())continue;
            var ops=new ArrayList<AbstractInsnNode>();
            for(var insn:method.instructions.toArray())if(insn.getOpcode()>=0)ops.add(insn);
            if(ops.size()!=3||!(ops.get(0) instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC
                ||!"net/modificationstation/stationapi/api/util/Util".equals(call.owner)||!"assertMixin".equals(call.name)
                ||!"()Ljava/lang/Object;".equals(call.desc)||!(ops.get(1) instanceof TypeInsnNode cast)
                ||cast.getOpcode()!=Opcodes.CHECKCAST||!"java/util/Map".equals(cast.desc)||ops.get(2).getOpcode()!=Opcodes.ARETURN)continue;
            method.instructions.clear();
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyEntityNameMap",bridge,"()Ljava/util/Map;",false));
            method.instructions.add(new InsnNode(Opcodes.ARETURN));
            method.localVariables=null;method.maxStack=1;method.maxLocals=0;changed=true;
        }
        return changed;
    }



    private static Set<String> translationAccessors(Archive archive) {
        Set<String> names=new HashSet<>();
        for(byte[] bytes:archive.classes.values()){
            ClassReader reader=new ClassReader(bytes);
            if((reader.getAccess()&Opcodes.ACC_INTERFACE)==0)continue;
            ClassNode tree=new ClassNode();reader.accept(tree,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            var mixin=annotation(tree.visibleAnnotations,tree.invisibleAnnotations,"Lorg/spongepowered/asm/mixin/Mixin;");
            Object targets=annotationValue(mixin,"value");
            if(!(targets instanceof List<?> list)||list.size()!=1||!(list.get(0) instanceof Type target)
                ||!"net/minecraft/class_300".equals(target.getInternalName())||tree.methods.size()!=1
                ||!tree.interfaces.isEmpty())continue;
            var method=tree.methods.get(0);
            if((method.access&Opcodes.ACC_ABSTRACT)==0||(method.access&Opcodes.ACC_STATIC)!=0
                ||!"getTranslations".equals(method.name)||!"()Ljava/util/Properties;".equals(method.desc))continue;
            var access=annotation(method.visibleAnnotations,method.invisibleAnnotations,"Lorg/spongepowered/asm/mixin/gen/Accessor;");
            if("field_1174".equals(annotationValue(access,"value")))names.add(tree.name);
        }
        return Set.copyOf(names);
    }

    private static byte[] transform(byte[] bytes,Session remap)throws IOException{
        remap.changed=false;
        try{
            ClassReader reader=new ClassReader(bytes);remap.currentClass=reader.getClassName();


            ClassWriter writer=new ClassWriter(0);
            ClassNode tree=null;
            if((reader.getAccess()&Opcodes.ACC_INTERFACE)!=0){
                ClassNode candidate=new ClassNode();reader.accept(candidate,0);
                if(sourceEntityAccessors(candidate)){tree=candidate;remap.changed=true;remap.recognized=true;}
            }
            ClassRemapper visitor=new ClassRemapper(writer,remap){
                @Override protected MethodVisitor createMethodRemapper(MethodVisitor mv){
                    return new MethodRemapper(mv,remap){
                        @Override public void visitMethodInsn(int opcode,String owner,String name,String desc,boolean itf){
                            if(opcode==Opcodes.INVOKEVIRTUAL&&remap.serverHashContains(owner,name,desc)){
                                super.visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyServerHash","contains","(Ljx;I)Z",false);
                                return;
                            }
                            super.visitMethodInsn(opcode,owner,name,desc,itf);
                        }
                    };
                }
            };
            if(tree==null)reader.accept(visitor,0);else tree.accept(visitor);
            return remap.changed?writer.toByteArray():bytes;
        }catch(RuntimeException bad){throw new IOException("Intermediary bytecode mapping failed",bad);}
    }

    private static final class Session extends Remapper{
        final Mappings m;
        final Map<String,Local> local,shared;
        final Map<Member,String> resolved=new HashMap<>();
        final Set<Member> unresolved=new HashSet<>();
        boolean recognized,changed;String currentClass;Set<String> translationAccessors=Set.of();
        Session(Mappings m,Map<String,Local> local){this(m,local,Map.of());}
        Session(Mappings m,Map<String,Local> local,Map<String,Local> shared){
            this.m=m;this.local=local;this.shared=shared;
        }
        @Override public String map(String name){






            if(translationAccessors.contains(name)&&!name.equals(currentClass)){recognized=true;changed=true;return TRANSLATION_ACCESSOR;}
            if(CONVERTIBLE.equals(name)&&!name.equals(currentClass)){
                Local declaration=local.get(name);if(declaration==null)declaration=shared.get(name);
                if(declaration!=null&&declaration.declarations.containsKey(new Member(name,"asItem","()Lnet/minecraft/class_124;",true))){
                    recognized=true;changed=true;return CONVERTIBLE_BRIDGE;
                }
            }
            if(local.containsKey(name))return name;



            if(TRACKER.equals(name)){recognized=true;changed=true;return TRACKER_BRIDGE;}



            String nativeType=switch(name){case SOURCE_PLAYER_SERVER->NATIVE_PLAYER_SERVER;case SOURCE_HANDLER_SERVER->NATIVE_HANDLER_SERVER;case SOURCE_HANDLER->NATIVE_HANDLER;default->null;};
            if(nativeType!=null){recognized=true;changed=true;return nativeType;}
            String value=m.classes.get(name);
            if(value==null||value.equals(name))return name;
            if(NUMERIC_CLASS.matcher(name).matches())recognized=true;
            changed=true;return value;
        }
        @Override public String mapMethodName(String owner,String name,String descriptor){
            if(name.startsWith("<"))return name;
            return member(new Member(owner,name,descriptor,true));
        }
        @Override public String mapFieldName(String owner,String name,String descriptor){
            return member(new Member(owner,name,descriptor,false));
        }
        boolean serverHashContains(String owner,String name,String desc){
            if(!HASH.equals(owner)||!"method_777".equals(name)||!"(I)Z".equals(desc)||local.containsKey(owner))return false;
            recognized=true;changed=true;return true;
        }
        @Override public Object mapValue(Object value){
            if(value instanceof Handle h&&h.getTag()==Opcodes.H_INVOKEVIRTUAL&&serverHashContains(h.getOwner(),h.getName(),h.getDesc()))
                return new Handle(Opcodes.H_INVOKESTATIC,"com/legacybridge/bridge/LegacyServerHash","contains","(Ljx;I)Z",false);
            return super.mapValue(value);
        }
        private String member(Member key){
            String value=resolved.get(key);
            if(value==null){
                String v=find(key,new HashSet<>(),0);
                value=v==null?key.name:v;
                resolved.put(key,value);
            }
            if(!key.name.equals(value)){
                if(NUMERIC_MEMBER.matcher(key.name).matches())recognized=true;
                changed=true;
            }else if(NUMERIC_MEMBER.matcher(key.name).matches()&&m.classes.containsKey(key.owner)&&!local.containsKey(key.owner)&&unresolved.size()<256){
                unresolved.add(key);
            }
            return value;
        }
        private static String sourcePacketMember(Member key){
            if(key.method&&SOURCE_PACKET.equals(key.owner)){
                if(key.name.equals("method_798")&&key.desc.equals("()I"))return "getEstimatedSize";
                if(key.name.equals("method_806")&&key.desc.equals("(Ljava/io/DataInputStream;)V"))return "read";
                if(key.name.equals("method_807")&&key.desc.equals("(Ljava/io/DataOutputStream;)V"))return "write";
                if(key.name.equals("method_808")&&key.desc.equals("(Lnet/minecraft/class_240;)V"))return "handlePacket";
                if(key.name.equals("method_802")&&key.desc.equals("(Ljava/io/DataInputStream;I)Ljava/lang/String;"))return "readStringUTF16BE";
                if(key.name.equals("method_804")&&key.desc.equals("(Ljava/lang/String;Ljava/io/DataOutputStream;)V"))return "writeStringUTF16BE";
            }
            if(!key.method&&SOURCE_PLAYER_SERVER.equals(key.owner)&&key.name.equals("field_255")&&key.desc.equals("Lnet/minecraft/class_11;"))return "playerNetServerHandler";
            if(key.method&&SOURCE_HANDLER_SERVER.equals(key.owner)){
                if(key.name.equals("method_835")&&key.desc.equals("(Lnet/minecraft/class_169;)V"))return "sendPacket";
                if(key.name.equals("getPlayer")&&key.desc.equals("()Lnet/minecraft/class_69;"))return "legacybridge$getStationPlayer";
            }
            return null;
        }
        private String find(Member key,Set<String> seen,int depth){
            if(depth>128||!seen.add(key.owner))return null;
            Local own=local.get(key.owner);



            if(own==null&&!m.classes.containsKey(key.owner))own=shared.get(key.owner);
            Integer declaration=own==null?null:own.declarations.get(key);
            if(declaration!=null&&(!key.method||(declaration&(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC))!=0))
                return key.name;
            if(own==null){
                String nativeMember=sourcePacketMember(key);
                if(nativeMember!=null)return nativeMember;
                String direct=m.members.get(key);
                if(direct!=null)return direct;
            }
            List<String> parents=own==null?m.parents.getOrDefault(key.owner,List.of()):own.parents;
            String result=null;
            for(String parent:parents){
                String next=find(new Member(parent,key.name,key.desc,key.method),seen,depth+1);
                if(next==null)continue;
                if(result!=null&&!result.equals(next))return key.name;
                result=next;
            }
            return result;
        }
    }

    private static boolean signatureEntry(String name){
        String n=name.toUpperCase(Locale.ROOT);
        if(!n.startsWith("META-INF/")||n.substring(9).contains("/"))return false;
        String tail=n.substring(9);
        return tail.endsWith(".SF")||tail.endsWith(".RSA")||tail.endsWith(".DSA")||tail.endsWith(".EC")||tail.startsWith("SIG-");
    }
    private static boolean digestAttribute(Object entry){
        String n=entry.toString().toUpperCase(Locale.ROOT);
        return n.equals("SIGNATURE-VERSION")||n.equals("MAGIC")||n.equals("DIGEST-ALGORITHMS")||n.endsWith("-DIGEST")||n.endsWith("-DIGEST-MANIFEST")||n.endsWith("-DIGEST-MANIFEST-MAIN-ATTRIBUTES");
    }
    private static byte[] manifest(byte[] original)throws IOException{
        String raw=new String(original,StandardCharsets.UTF_8).toUpperCase(Locale.ROOT);
        if(!raw.contains("-DIGEST")&&!raw.contains("SIGNATURE-VERSION:")&&!raw.contains("DIGEST-ALGORITHMS:")&&!raw.contains("MAGIC:"))return original;
        Manifest m=new Manifest(new ByteArrayInputStream(original));
        boolean changed=m.getMainAttributes().keySet().removeIf(LegacyBabricIntermediary::digestAttribute);
        Iterator<Attributes> it=m.getEntries().values().iterator();
        while(it.hasNext()){
            Attributes a=it.next();boolean removed=a.keySet().removeIf(LegacyBabricIntermediary::digestAttribute);changed|=removed;
            if(removed&&a.isEmpty())it.remove();
        }
        if(!changed)return original;
        ByteArrayOutputStream out=new ByteArrayOutputStream();m.write(out);return out.toByteArray();
    }
    private static void write(ZipFile zip,Archive a,Normalized n,Path output)throws IOException{
        long written=0;
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(output))){
            for(ZipEntry e:a.entries){
                String name=e.getName();if(signatureEntry(name))continue;
                ZipEntry fresh=new ZipEntry(name);fresh.setTimeLocal(ZIP_TIME);out.putNextEntry(fresh);
                if(!e.isDirectory()){
                    byte[] replacement=n.classes.get(name);
                    if(replacement!=null){written+=replacement.length;if(written>MAX_EXPANDED)throw new IOException("Intermediary output limit");out.write(replacement);}
                    else if("META-INF/MANIFEST.MF".equalsIgnoreCase(name)){
                        byte[] bytes=manifest(read(zip,e,MAX_MANIFEST));written+=bytes.length;if(written>MAX_EXPANDED)throw new IOException("Intermediary output limit");out.write(bytes);
                    }else{
                        CRC32 crc=new CRC32();long count=0;byte[] buffer=new byte[8192];
                        try(InputStream in=zip.getInputStream(e)){
                            for(int len;(len=in.read(buffer))!=-1;){count+=len;written+=len;if(count>e.getSize()||written>MAX_EXPANDED)throw new IOException("Intermediary output limit");crc.update(buffer,0,len);out.write(buffer,0,len);}
                        }
                        if(count!=e.getSize()||crc.getValue()!=e.getCrc())throw new IOException("Invalid intermediary asset CRC/size "+name);
                    }
                }
                out.closeEntry();
            }
        }
    }
}
