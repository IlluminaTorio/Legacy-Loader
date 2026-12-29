package com.legacybridge.experimental;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import com.legacybridge.FutureArchiveNormalizer;

public final class FutureLegacyNormalization {
    private FutureLegacyNormalization(){}
    public static final String MARKER="META-INF/legacybridge-future-generation";
    public static final String SNEAK_HELD="META-INF/legacybridge-future-sneak-held";
    public enum Generation {
        B181("b1.8.1","b181-to-b173-exact.tsv","b1.8.1-client.jar","354c8a7ecbed387c9b8a8896058a44f23d04fbddbe6ed485b11186fe674c6726",8815L),
        R125("1.2.5","r125-to-b173-exact-research.tsv","1.2.5-client.jar","35934959d8fb1c5627df512c4c9f3b2b10db8c543b19c24720a040be8e72cea0",6895L);
        public final String sourceVersion,mapName,donorName;private final String admittedSource;private final long admittedSize;
        Generation(String v,String m,String d,String s,long size){sourceVersion=v;mapName=m;donorName=d;admittedSource=s;admittedSize=size;}
        public boolean admitted(String sha){return admittedSource.equals(sha);}
    }
    public static final class Prepared {
        private final Generation generation;private final Path original,normalized;private final String originalSha,artifactSha;private final Set<String> classes; private final List<String> warnings;
        private final Set<String> dependencies,sneakHeldClasses;
        public boolean usesSneakHeldActivation(String sourceClass){return sneakHeldClasses.contains(sourceClass);}
        public Set<String> dependencies(){return dependencies;}
        private Prepared(Generation g,Path o,Path n,String os,String as,Set<String> c,List<String> warnings,Set<String> links,Set<String> sneak){this.sneakHeldClasses=Set.copyOf(sneak);this.dependencies=Set.copyOf(links);this.warnings=List.copyOf(warnings);generation=g;original=o;normalized=n;originalSha=os;artifactSha=as;classes=Set.copyOf(c);}
        public List<String> warnings(){return warnings;}
        public Generation generation(){return generation;}public Path original(){return original;}public Path normalized(){return normalized;}public String originalSha(){return originalSha;}public String artifactSha(){return artifactSha;}public Set<String> classes(){return classes;}
    }
    public static boolean knownFutureOriginal(Path candidate)throws IOException{
        if(!Files.isRegularFile(candidate))return false;long size=Files.size(candidate);for(var g:Generation.values())if(size==g.admittedSize){Path physical=candidate.toRealPath();if(regular(physical)&&g.admitted(hash(physical)))return true;}return false;
    }
    public static boolean verifyPreparedArtifact(Prepared p)throws IOException{
        if(p==null||!regular(p.original)||!regular(p.normalized)||!p.original.toRealPath().equals(p.original)||!p.normalized.toRealPath().equals(p.normalized)||!hash(p.original).equals(p.originalSha)||!hash(p.normalized).equals(p.artifactSha))return false;
        try(ZipFile zip=new ZipFile(p.normalized.toFile())){var marker=zip.getEntry(MARKER);if(marker==null||marker.getSize()>64)return false;try(InputStream in=zip.getInputStream(marker)){return new String(in.readNBytes(65),java.nio.charset.StandardCharsets.UTF_8).equals(p.generation.sourceVersion+"\n");}}
    }
    private static String hash(Path p)throws IOException{
        try(InputStream in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);return HexFormat.of().formatHex(md.digest());}
        catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    private static String hashText(String text){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}}
    private static boolean regular(Path p){return Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(p);}
    private static Path confinedDirectory(Path game,Path directory,boolean create)throws IOException{
        Path lexicalRoot=game.toAbsolutePath().normalize(),target=directory.toAbsolutePath().normalize();
        if(!target.startsWith(lexicalRoot)||target.equals(lexicalRoot))throw new IOException("Future path outside selected game profile: "+directory);
        Path relative=lexicalRoot.relativize(target);if(relative.getNameCount()>12)throw new IOException("Future directory depth limit: "+directory);
        Path root=lexicalRoot.toRealPath();if(!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS))throw new IOException("Selected game profile is not a directory");
        Path current=root;
        for(Path segment:relative){
            current=current.resolve(segment);
            if(!Files.exists(current,LinkOption.NOFOLLOW_LINKS)&&create){try{Files.createDirectory(current);}catch(FileAlreadyExistsException concurrent){ }}
            if(Files.exists(current,LinkOption.NOFOLLOW_LINKS)){
                if(!Files.isDirectory(current,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(current)||!current.toRealPath().equals(current))throw new IOException("Future directory contains symbolic link or non-directory: "+current);
            }else if(create)throw new IOException("Could not create confined future directory: "+current);
        }
        return current;
    }
    private static void cacheFile(Path p)throws IOException{
        if(Files.exists(p,LinkOption.NOFOLLOW_LINKS)&&(!regular(p)||!p.toRealPath().equals(p)))throw new IOException("Refusing non-regular or redirected future cache file: "+p);
    }
    private static Set<String> classNames(Path p)throws IOException{
        Set<String> names=new TreeSet<>();try(ZipFile zip=new ZipFile(p.toFile())){var entries=zip.entries();while(entries.hasMoreElements()){var e=entries.nextElement();if(!e.isDirectory()&&e.getName().endsWith(".class")){String n=e.getName();if(!names.add(n))throw new IOException("Duplicate class "+n);}}}if(names.isEmpty())throw new IOException("No normalized classes");return Set.copyOf(names);
    }
    private static Set<String> sneakHeldClasses(Path archive,Set<String> classes)throws IOException{
        try(ZipFile zip=new ZipFile(archive.toFile())){var entry=zip.getEntry(SNEAK_HELD);if(entry==null)return Set.of();if(entry.getSize()<0||entry.getSize()>65536)throw new IOException("Invalid source activation capability metadata");
            Set<String> result=new TreeSet<>();try(InputStream in=zip.getInputStream(entry)){String text=new String(in.readNBytes(65537),java.nio.charset.StandardCharsets.UTF_8);for(String n:text.split("\n")){if(n.isEmpty())continue;if(!n.matches("[A-Za-z0-9_$.]+")||!classes.contains(n.replace('.','/')+".class")||!result.add(n))throw new IOException("Invalid source activation capability class "+n);}}
            return Set.copyOf(result);
        }
    }
    private static String mapSha(Generation g){return g==Generation.B181?"7c21170377b47c8680b41d7e264110d185b5b39e28c47c579acce4cfb5043f54":"a917872c11a843f13fa577644e932bc61c53ed346fb283db056e3a9def0654b0";}
    private static String donorSha(Generation g){return g==Generation.B181?"3a61a9cb5b8b6cade30a8bfe21f6793122c7349d0c3bbe1cd0fc2a93add36f4a":"c1c3740a912ef523a8bd46605ab5708643498330140cba175c7ce6f177e468e1";}
    public static Path ensureBundledMap(Path game,Path directory,Generation g)throws IOException{
        Path safe=confinedDirectory(game,directory,false),target=safe.resolve(g.mapName);String expected=mapSha(g);
        if(Files.exists(target,LinkOption.NOFOLLOW_LINKS)){
            if(!regular(target)||!hash(target).equals(expected))throw new IOException("Existing pinned future mapping mismatch; refusing to overwrite "+target);
            return target;
        }
        byte[] source;
        try(InputStream in=FutureLegacyNormalization.class.getResourceAsStream("/legacybridge/future-mappings/"+g.mapName)){
            if(in==null)throw new IOException("Bundled pinned mapping unavailable for "+g.sourceVersion);
            source=in.readNBytes(2_000_001);if(source.length>2_000_000)throw new IOException("Bundled pinned mapping exceeds size limit");
        }
        String actual;try{actual=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source));}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
        if(!actual.equals(expected))throw new IOException("Bundled pinned mapping hash mismatch for "+g.sourceVersion);
        safe=confinedDirectory(game,directory,true);target=safe.resolve(g.mapName);
        try{Files.write(target,source,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);}catch(FileAlreadyExistsException concurrent){ }
        if(!regular(target)||!hash(target).equals(expected))throw new IOException("Existing pinned future mapping mismatch; refusing to overwrite "+target);
        return target;
    }
    public static void initializeFolders(Path game) {
        for (Generation g:Generation.values()) {
            try { System.out.println("[LegacyBridge] Future mods "+g.sourceVersion+" -> "+createInbox(game,g)); }
            catch (IOException | RuntimeException e) { System.err.println("[LegacyBridge] Future mods "+g.sourceVersion+": "+e); }
        }
    }
    public static Path createInbox(Path game,Generation g)throws IOException {
        return confinedDirectory(game,game.resolve("future-mods").resolve(g.sourceVersion),true);
    }
    static final class Batch {
        final FutureArchiveNormalizer.DependencyIndex index;
        final Map<Path,String> hashes=new LinkedHashMap<>();
        private final Path inbox;
        private final Generation generation;
        Batch(Path game,Generation g,Path maps)throws IOException {
            generation=g;
            inbox=createInbox(game,g);
            index=new FutureArchiveNormalizer.DependencyIndex(g,ensureBundledMap(game,maps,g));
        }
        void include(Path file)throws IOException {
            Path input=inbox.resolve(file.getFileName());
            if(!regular(input) || Files.size(input)>(256L<<20))throw new IOException("Invalid future dependency archive");
            String sha=hash(input);
            for(Generation other:Generation.values())if(other!=generation && other.admitted(sha))
                throw new IOException("Known archive belongs in future-mods/"+other.sourceVersion);
            if(!generation.admitted(sha))index.add(input);
            hashes.put(input,sha);
        }
    }
    public static Prepared prepare(Path game,Generation g,Path original,Path maps,Path donors,Path runtimeJar,boolean client)throws IOException{
        return prepare(game,g,original,maps,donors,runtimeJar,client,null);
    }
    static Prepared prepare(Path game,Generation g,Path original,Path maps,Path donors,Path runtimeJar,boolean client,Batch batch)throws IOException{
        if(!client)throw new IOException("Future generation experiment is client-only");
        Path expected=game.resolve("future-mods").resolve(g.sourceVersion).toAbsolutePath().normalize();Path input=original.toAbsolutePath().normalize();
        if(!input.getParent().equals(expected)||!regular(input))throw new IOException("Original archive must be in explicit future-mods/"+g.sourceVersion+" inbox");
        input=confinedDirectory(game,expected,false).resolve(input.getFileName());
        if(!regular(input))throw new IOException("Explicit future source must be a regular archive");
        if(!regular(runtimeJar))throw new IOException("Legacy Loader runtime must be a regular JAR");
        if(Files.size(input)>(256L<<20))throw new IOException("Oversized future archive");
        String inputHash=hash(input);
        for (Generation other:Generation.values()) if(other!=g && other.admitted(inputHash))
            throw new IOException("Known archive belongs in future-mods/"+other.sourceVersion);


        boolean atlas=g.admitted(inputHash);
        Path donor=atlas?confinedDirectory(game,donors,false).resolve(g.donorName):null;
        if(atlas && (!regular(donor)||Files.size(donor)>(8L<<20)||!hash(donor).equals(donorSha(g))))
            throw new IOException("This archive needs the original client texture atlas in future-donors/"+g.donorName);
        Path map=ensureBundledMap(game,maps,g);
        String mapHash=hash(map),donorHash=atlas?donorSha(g):"none";
        if(!mapHash.equals(mapSha(g)))throw new IOException("Pinned source mapping mismatch");
        if(batch!=null && !inputHash.equals(batch.hashes.get(input))) throw new IOException("Source changed after dependency scan");
        String namespace=batch==null?"single":hashText(String.join("\n",batch.hashes.values())+
            "\nisolated\n"+batch.index.isolationKey());
        String key=hashText("LL-future-normalization-v4\n"+namespace+"\n"+g.sourceVersion+"\nclient\n"+inputHash+"\n"+mapHash+"\n"+donorHash+"\n"+hash(runtimeJar));
        Path dir=confinedDirectory(game,game.resolve("config/legacybridge/cache/future").resolve(g.sourceVersion).resolve(key),true);
        Path target=dir.resolve("normalized.zip"),manifest=dir.resolve("sha256.txt");
        Path lock=dir.resolve("writer.lock");cacheFile(lock);cacheFile(target);cacheFile(manifest);
        try(var channel=java.nio.channels.FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);var guard=channel.lock()){
            cacheFile(target);cacheFile(manifest);


            Path work=Files.createTempDirectory(dir,"stage-");Path candidate=work.resolve("normalized.zip");try{
                List<String> warnings=List.of();
                Set<String> links=new TreeSet<>();
                if(!atlas)warnings=FutureArchiveNormalizer.normalize(g,map,input,candidate,batch==null?null:batch.index,links);
                else if(g==Generation.B181)LegacyB181Normalizer.normalize(map,input,candidate,donor);else LegacyR125Normalizer.normalize(map,input,candidate,donor);
                if(!hash(input).equals(inputHash)||!hash(map).equals(mapHash)||atlas&&!hash(donor).equals(donorHash))throw new IOException("Source admission inputs changed during normalization");
                String result=hash(candidate);Set<String> classes=classNames(candidate);Set<String> sneak=sneakHeldClasses(candidate,classes);
                cacheFile(target);cacheFile(manifest);
                boolean hit=regular(target)&&regular(manifest)&&Files.size(manifest)==65&&Files.readString(manifest).equals(result+"\n")&&hash(target).equals(result);
                if(!hit){Files.move(candidate,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);Path tmp=work.resolve("sha256.txt");Files.writeString(tmp,result+"\n",StandardOpenOption.CREATE_NEW);Files.move(tmp,manifest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
                return new Prepared(g,input,target,inputHash,result,classes,warnings,links,sneak);
            }finally{if(Files.isDirectory(work,LinkOption.NOFOLLOW_LINKS)&&work.toRealPath().equals(work)){Files.deleteIfExists(candidate);Files.deleteIfExists(work.resolve("sha256.txt"));Files.deleteIfExists(work);}}
        }
    }
}
