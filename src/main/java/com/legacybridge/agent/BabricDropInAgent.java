package com.legacybridge.agent;

import net.fabricmc.loader.impl.lib.gson.JsonReader;
import net.fabricmc.loader.impl.lib.gson.JsonToken;
import org.objectweb.asm.*;
import java.io.*;
import java.lang.instrument.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.*;
import java.util.*;
import java.util.zip.*;

public final class BabricDropInAgent {
    private static final String VISITOR="net/fabricmc/loader/impl/discovery/DirectoryModCandidateFinder$1";
    private static final String VISITOR_SHA="b2580960a09cb78b9f8dac080f103d7536002e14a16f0d3af5079f40d79adf14";
    private static final String LOADER_SHA="d498d0279a4a72fbc95b56a9c9f8be4ffc5838d516423ec11f21899abe86e4f9";
    private static final String CLIENT_SHA="389f042bfd5c02f2bb282303a679a2371e6d6d8c80c6d7afec0a9f48c749b982";
    private static final String SERVER_SHA="8a148b80ee71f54c328a5a0b9d4859ed6ff5310d3317405a14e74357da940106";
    private static final String DESC="(Ljava/nio/file/Path;Ljava/nio/file/attribute/BasicFileAttributes;)Ljava/nio/file/FileVisitResult;";
    private static final long FILE_LIMIT=256L<<20, CLASS_LIMIT=96L<<20;
    private static final int META_LIMIT=1<<20,MAX_CLAIMS=256;
    private static volatile Path mods,agentJar;
    private static volatile boolean visitorInstalled;
    private static final StackWalker CALLERS=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final Map<Path,String> claims=new LinkedHashMap<>();
    private BabricDropInAgent(){}

    static void install(Instrumentation inst) { install(inst,false); }
    static void installAutomatic(Instrumentation inst) { install(inst,true); }
    private static void install(Instrumentation inst,boolean automatic) {
        try {
            String version=System.getProperty("fabric.gameVersion");
            if(version!=null&&!"8.0.1".equals(version)) throw new IOException("explicit Fabric game version is not 8.0.1");
            Path self=codePath(BabricDropInAgent.class.getProtectionDomain());
            if(self==null||!regular(self)||!self.getFileName().toString().endsWith(".jar")||self.getFileName().toString().startsWith(".")||Files.isHidden(self))throw new IOException("agent must be the actual enabled LL JAR");
            if(self.getParent()==null||!"mods".equals(self.getParent().getFileName().toString()))throw new IOException("agent JAR must be in the actual game mods directory");
            try(ZipFile zip=new ZipFile(self.toFile())) {
                if(!"legacybridge".equals(metadata(zip).get("id")))throw new IOException("agent is not an LL mod JAR");
            }
            if(!automatic&&!verifiedGame())throw new IOException("native BTA8.0.1 game JAR identity not verified; set -Dfabric.gameJarPath=<official BTA8.0.1 JAR>");
            mods=self.getParent().toRealPath();agentJar=self;
            inst.addTransformer(new ClassFileTransformer(){
                @Override public byte[] transform(ClassLoader loader,String name,Class<?> redef,ProtectionDomain domain,byte[] bytes) {
                    if(!VISITOR.equals(name)||redef!=null||bytes==null)return null;
                    try{
                        Path source=codePath(domain);
                        if(source==null||!regular(source)||!LOADER_SHA.equals(hash(source,16L<<20))||!VISITOR_SHA.equals(hex(MessageDigest.getInstance("SHA-256").digest(bytes))))throw new IOException("unsupported Fabric discovery class/archive");
                        if(loader!=ClassLoader.getSystemClassLoader())throw new IOException("unexpected Fabric discovery class loader");



                        if(automatic&&!verifiedProviderGame(loader,source))throw new IOException("actual native provider BTA8.0.1 game identity unverified");

                        byte[] transformed=inject(bytes);
                        visitorInstalled=true;
                        System.out.println("[LegacyAgent] Babric drop-in enabled: exact Fabric root discovery; no engine/donor transforms");
                        return transformed;
                    }catch(Exception|LinkageError failure){System.err.println("[LegacyAgent] Babric drop-in inactive: "+failure);return null;}
                }
            });
        }catch(Exception|LinkageError failure){System.err.println("[LegacyAgent] Babric drop-in inactive: "+failure);}
    }

    private static byte[] inject(byte[] bytes)throws IOException {
        ClassReader reader=new ClassReader(bytes);
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        int[] matched={0};
        reader.accept(new ClassVisitor(Opcodes.ASM9,writer){
            @Override public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions){
                MethodVisitor delegate=super.visitMethod(access,name,desc,signature,exceptions);
                if(!"visitFile".equals(name)||!DESC.equals(desc)||(access&Opcodes.ACC_STATIC)!=0)return delegate;
                matched[0]++;
                return new MethodVisitor(Opcodes.ASM9,delegate){
                    @Override public void visitCode(){
                        super.visitCode();
                        Label keep=new Label();
                        super.visitVarInsn(Opcodes.ALOAD,1);super.visitVarInsn(Opcodes.ALOAD,2);
                        super.visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/agent/BabricDropInAgent","omitNative","(Ljava/nio/file/Path;Ljava/nio/file/attribute/BasicFileAttributes;)Z",false);
                        super.visitJumpInsn(Opcodes.IFEQ,keep);
                        super.visitFieldInsn(Opcodes.GETSTATIC,"java/nio/file/FileVisitResult","CONTINUE","Ljava/nio/file/FileVisitResult;");
                        super.visitInsn(Opcodes.ARETURN);
                        super.visitLabel(keep);super.visitFrame(Opcodes.F_SAME,0,null,0,null);
                    }
                };
            }
        },0);
        if(matched[0]!=1)throw new IOException("unexpected native discovery method");
        return writer.toByteArray();
    }

    public static boolean omitNative(Path candidate,BasicFileAttributes walked) {
        if(!visitorInstalled||candidate==null||walked==null||!walked.isRegularFile()||walked.isSymbolicLink())return false;
        Class<?> caller=CALLERS.getCallerClass();
        if(!VISITOR.replace('/','.').equals(caller.getName())||caller.getClassLoader()!=ClassLoader.getSystemClassLoader())return false;
        try{
            Path file=direct(candidate);
            if(file==null)return false;
            String filename=file.getFileName().toString();
            if(!filename.endsWith(".jar")||filename.startsWith(".")||filename.toLowerCase(Locale.ROOT).contains("legacybridge")||Files.isHidden(file)||file.equals(agentJar)||Files.isSameFile(file,agentJar))return false;
            BasicFileAttributes before=Files.readAttributes(file,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if(!same(before,walked)||before.size()>FILE_LIMIT||before.size()<22)return false;
            synchronized(claims){if(claims.size()>=MAX_CLAIMS&&!claims.containsKey(file))return false;}
            String initial=hash(file,FILE_LIMIT);
            String id;
            try(ZipFile zip=new ZipFile(file.toFile())){
                if(zip.size()>32768)return false;
                Map<?,?> meta=metadata(zip);
                if(!(meta.get("id") instanceof String value)||!value.matches("[a-z][a-z0-9_-]{1,63}")||"legacybridge".equals(value))return false;
                id=value;
                if(!(meta.get("depends") instanceof Map<?,?> dep)||!exactBeta(dep.get("minecraft")))return false;
                boolean source=false,nested=false;long total=0;
                Set<String> names=new HashSet<>();
                Enumeration<? extends ZipEntry> entries=zip.entries();
                while(entries.hasMoreElements()){
                    ZipEntry e=entries.nextElement();
                    if(!names.add(e.getName()))return false;
                    if(!e.getName().endsWith(".class"))continue;
                    byte[] data=bounded(zip,e,16<<20);
                    total+=data.length;if(total>CLASS_LIMIT)return false;
                    if(has(data,"net/minecraft/core/"))return false;
                    source|=has(data,"net/minecraft/src/")||has(data,"net/minecraft/class_");
                }
                if(meta.get("jars") instanceof List<?> list && !list.isEmpty()&&list.size()<=256){
                    nested=true;
                    for(Object child:list){
                        if(!(child instanceof Map<?,?> def)||!(def.get("file") instanceof String name)||name.startsWith("/")||name.contains("\\")||name.contains("..")||!name.endsWith(".jar"))return false;
                        ZipEntry e=zip.getEntry(name);if(e==null||e.isDirectory()||e.getSize()<22||e.getSize()>FILE_LIMIT)return false;
                    }
                }
                if(!source&&!nested)return false;
            }
            String digest=hash(file,FILE_LIMIT);
            if(!initial.equals(digest)||!same(before,Files.readAttributes(file,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS)))return false;
            synchronized(claims){
                if(claims.size()>=MAX_CLAIMS&&!claims.containsKey(file))return false;
                String prior=claims.putIfAbsent(file,digest);
                if(prior!=null&&!prior.equals(digest))return false;
            }
            System.out.println("[LegacyAgent] Babric drop-in deferred original "+id+" ("+file.getFileName()+") to LL, SHA256="+digest);
            return true;
        }catch(Exception|LinkageError ignored){return false;}
    }

    public static boolean claimedOriginal(Path candidate) throws IOException {
        if(!visitorInstalled||candidate==null)return false;
        Path file=directName(candidate);if(file==null)return false;
        String expected;
        synchronized(claims){expected=claims.get(file);}
        if(expected==null)return false;
        validate(file,expected);
        return true;
    }

    public static boolean validateDeferred(Path actualMods)throws IOException {
        if(!visitorInstalled)return false;
        if(actualMods==null||!actualMods.toRealPath().equals(mods))throw new IOException("Babric drop-in agent is not in this actual Fabric instance's mods directory");
        Map<Path,String> snapshot;
        synchronized(claims){snapshot=Map.copyOf(claims);}
        for(var receipt:snapshot.entrySet())validate(receipt.getKey(),receipt.getValue());
        return true;
    }

    private static void validate(Path file,String expected)throws IOException {
        if(!regular(file)||!expected.equals(hash(file,FILE_LIMIT)))throw new IOException("deferred Babric source removed, linked or changed after Fabric discovery: "+file);
    }

    private static Path direct(Path path)throws IOException {
        Path file=directName(path);
        return file!=null&&regular(file)?file:null;
    }

    private static Path directName(Path path)throws IOException {
        Path file=path.toAbsolutePath().normalize();
        if(file.getParent()==null||!file.getParent().toRealPath().equals(mods))return null;
        return mods.resolve(file.getFileName());
    }
    private static boolean same(BasicFileAttributes a,BasicFileAttributes b){
        return a.isRegularFile()&&b.isRegularFile()&&!a.isSymbolicLink()&&!b.isSymbolicLink()&&a.size()==b.size()&&a.lastModifiedTime().equals(b.lastModifiedTime())&&Objects.equals(a.fileKey(),b.fileKey());
    }
    private static boolean regular(Path path){return Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(path);}
    private static Path codePath(ProtectionDomain pd)throws Exception{
        if(pd==null||pd.getCodeSource()==null||pd.getCodeSource().getLocation()==null)return null;
        return Paths.get(pd.getCodeSource().getLocation().toURI()).toAbsolutePath().normalize();
    }

    static boolean verifiedProviderGame(ClassLoader loader,Path actualLoader)throws Exception{
        if(loader!=ClassLoader.getSystemClassLoader()||actualLoader==null||!regular(actualLoader)||!LOADER_SHA.equals(hash(actualLoader,16L<<20)))return false;
        Class<?> impl=Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl",false,loader);
        if(impl.getClassLoader()!=loader||!Files.isSameFile(actualLoader,codePath(impl.getProtectionDomain())))return false;
        Object provider=impl.getMethod("getGameProvider").invoke(impl.getField("INSTANCE").get(null));
        if(provider==null)return false;
        Class<?> type=provider.getClass();
        if(type.getClassLoader()!=loader||!"net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider".equals(type.getName())||!Files.isSameFile(actualLoader,codePath(type.getProtectionDomain())))return false;
        Object actual=type.getMethod("getGameJar").invoke(provider);
        return actual instanceof Path p&&nativeGame(p);
    }
    private static boolean verifiedGame()throws Exception{
        String configured=System.getProperty("fabric.gameJarPath");
        if(configured!=null&&!configured.isBlank())return nativeGame(Paths.get(configured));
        for(String path:System.getProperty("java.class.path","").split(java.util.regex.Pattern.quote(File.pathSeparator)))if(!path.isBlank()&&nativeGame(Paths.get(path)))return true;
        return false;
    }
    private static boolean nativeGame(Path path)throws Exception{
        if(!regular(path))return false;
        long size=Files.size(path);
        String expected=size==58525948L?CLIENT_SHA:size==32396643L?SERVER_SHA:null;
        return expected!=null&&expected.equals(hash(path,64L<<20));
    }
    private static boolean exactBeta(Object pin){
        return pin instanceof String s&&("1.0.0-beta.7.3".equals(s)||"b1.7.3".equals(s));
    }
    private static Map<?,?> metadata(ZipFile zip)throws IOException{
        ZipEntry entry=zip.getEntry("fabric.mod.json");
        if(entry==null)throw new IOException("missing metadata");
        try(JsonReader reader=new JsonReader(new InputStreamReader(new ByteArrayInputStream(bounded(zip,entry,META_LIMIT)),StandardCharsets.UTF_8))){
            Object data=readJson(reader,0);
            if(!(data instanceof Map<?,?> map)||reader.peek()!=JsonToken.END_DOCUMENT)throw new IOException("invalid metadata");
            return map;
        }
    }
    private static Object readJson(JsonReader reader,int depth)throws IOException{
        if(depth>32)throw new IOException("metadata nesting limit");
        switch(reader.peek()){
            case BEGIN_OBJECT:{
                reader.beginObject();Map<String,Object> out=new LinkedHashMap<>();
                while(reader.hasNext()){
                    String name=reader.nextName();
                    if(out.containsKey(name)||out.size()>=4096)throw new IOException("duplicate or oversized metadata object");
                    out.put(name,readJson(reader,depth+1));
                }
                reader.endObject();return out;
            }
            case BEGIN_ARRAY:{
                reader.beginArray();List<Object> out=new ArrayList<>();
                while(reader.hasNext()){if(out.size()>=4096)throw new IOException("metadata array limit");out.add(readJson(reader,depth+1));}
                reader.endArray();return out;
            }
            case STRING:return reader.nextString();
            case NUMBER:reader.nextString();return Boolean.FALSE;
            case BOOLEAN:return reader.nextBoolean();
            case NULL:reader.nextNull();return null;
            default:throw new IOException("unexpected metadata token");
        }
    }
    private static byte[] bounded(ZipFile zip,ZipEntry e,int cap)throws IOException{
        if(e.getSize()<0||e.getSize()>cap)throw new IOException("entry size limit");
        try(InputStream in=zip.getInputStream(e)){byte[] b=in.readNBytes(cap+1);if(b.length!=e.getSize()||b.length>cap)throw new IOException("entry size mismatch");return b;}
    }
    private static boolean has(byte[] bytes,String value){
        byte[] key=value.getBytes(StandardCharsets.US_ASCII);
        outer:for(int i=0;i<=bytes.length-key.length;i++){for(int k=0;k<key.length;k++)if(bytes[i+k]!=key[k])continue outer;return true;}return false;
    }
    private static String hash(Path file,long cap)throws IOException{
        if(!regular(file)||Files.size(file)>cap)throw new IOException("file size/type limit");
        try(InputStream in=Files.newInputStream(file,LinkOption.NOFOLLOW_LINKS)){
            MessageDigest d=MessageDigest.getInstance("SHA-256");byte[] b=new byte[65536];long size=0;int n;
            while((n=in.read(b))!=-1){size+=n;if(size>cap)throw new IOException("file size limit");d.update(b,0,n);}return hex(d.digest());
        }catch(NoSuchAlgorithmException e){throw new IOException(e);}
    }
    private static String hex(byte[] b){return HexFormat.of().formatHex(b);}
}
