package com.legacybridge.experimental;

import com.legacybridge.*;
import com.legacybridge.LegacyModScanner.ScanResult;
import com.legacybridge.experimental.FutureLegacyNormalization.Generation;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.EnvType;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public final class FutureLegacyInbox {
    private FutureLegacyInbox(){}
    private static volatile boolean admitted;
    public static boolean hasAdmitted(){return admitted;}

    private static Set<String> classes(ScanResult result)throws IOException {
        Set<String> all=new HashSet<>();
        String root=result.classRoot==null?"":result.classRoot;
        try(ZipFile zip=FutureArchiveNormalizer.openForIndex(result.jar)){
            var en=zip.entries();
            while(en.hasMoreElements()){
                String n=en.nextElement().getName();
                if(n.startsWith(root)&&n.endsWith(".class"))all.add(n.substring(root.length()));
            }
        }
        return all;
    }

    public static void append(Path game,List<ScanResult> normal){append(game,normal,new ArrayList<>());}

    private static void reject(List<LegacyModContainer> failures,Path source,String version,String cause){
        String name=source.getFileName().toString();
        var failed=new LegacyModContainer("future_"+Integer.toUnsignedString(source.toString().hashCode(),36),name,source.toFile(),"future "+version,null);
        failed.status="unsupported";failed.displayName=name;failed.version=version;failed.error=cause;
        failures.add(failed);
        Logger.warn("[future/"+version+"] "+name+" rejected: "+cause);
    }

    private static boolean archive(Path file){
        String name=file.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".jar")||name.endsWith(".zip");
    }

    private static void stage(Path game,Generation g,Path runtime,Set<String> occupied,List<ScanResult> staged,
                              List<LegacyModContainer> failures)throws IOException {
        Path maps=game.resolve("config/legacybridge/future-mappings");
        Path inbox=game.resolve("future-mods").resolve(g.sourceVersion);
        Logger.info("[future/"+g.sourceVersion+"] "+FutureLegacyNormalization.createInbox(game,g));
        List<Path> inputs;
        try(var stream=Files.list(inbox)){inputs=stream.filter(FutureLegacyInbox::archive).sorted().toList();}
        FutureLegacyNormalization.Batch batch=null;


        if(inputs.size()>1 || !inputs.isEmpty() && !staged.isEmpty()){
            batch=new FutureLegacyNormalization.Batch(game,g,maps);
            var valid=new ArrayList<Path>();
            for(Path input:inputs)try{
                batch.include(input);
                valid.add(input);
            }catch(Exception|LinkageError failure){reject(failures,input,g.sourceVersion,failure.toString());}
            inputs=valid;
            if(!staged.isEmpty()){
                Set<String> external=new HashSet<>();
                for(var earlier:staged)external.addAll(earlier.future.classes());
                var isolated=batch.index.isolateEmbeddedApis(external);
                for(String root:isolated)Logger.info("[future/api] isolated "+g.sourceVersion+" embedded "+root);
            }
        }
        for(Path input:inputs)try{
            var result=FutureLegacyNormalization.prepare(game,g,input,maps,game.resolve("future-donors"),runtime,true,batch);
            var scanned=LegacyModScanner.scanFuture(result);
            if(scanned.size()!=1)throw new IOException("Expected one normalized client archive");
            var r=scanned.get(0);
            if(!r.jar.toPath().toAbsolutePath().normalize().equals(result.normalized().toAbsolutePath().normalize())
               ||!r.classRoot.isEmpty())throw new IOException("Unexpected normalized archive root");
            for(String c:result.classes())if(occupied.contains(c))
                throw new IOException("Class collision with an ordinary Beta archive: "+c);
            if(r.modClassNames.isEmpty()){
                r.kind="library";
                r.modId="futurelib_"+LegacyModManager.sanitize(input.getFileName().toString())+"_"+result.originalSha().substring(0,10);
            }
            if(!result.warnings().isEmpty())Logger.warn("[future/"+g.sourceVersion+"] "+input.getFileName()+" unresolved: "+String.join(", ",result.warnings()));
            staged.add(r);
        }catch(Exception|LinkageError failure){reject(failures,input,g.sourceVersion,failure.toString());}
    }



    private static boolean shareable(String name,List<ScanResult> providers,Map<ScanResult,ZipFile> files) throws IOException {
        var first=providers.get(0).future;
        String binary=name.substring(0,name.length()-6).replace('/','.');
        byte[] reference=null;
        for(var r:providers){
            if(r.future.generation()!=first.generation() || r.modClassNames.contains(binary))return false;
            ZipFile zip=files.get(r);
            if(zip==null){zip=new ZipFile(r.jar);files.put(r,zip);}
            var entry=zip.getEntry(name);
            if(entry==null || entry.getSize()<0 || entry.getSize()>(16L<<20))return false;
            if(reference!=null && reference.length!=entry.getSize())return false;
            try(var in=zip.getInputStream(entry)){
                byte[] bytes=in.readNBytes((int)entry.getSize()+1);
                if(bytes.length!=entry.getSize() || reference!=null && !Arrays.equals(reference,bytes))return false;
                reference=bytes;
            }
        }
        return true;
    }

    private static void link(List<ScanResult> staged,List<ScanResult> normal,List<LegacyModContainer> failures){
        Map<String,List<ScanResult>> byClass=new TreeMap<>();
        Map<ScanResult,String> bad=new LinkedHashMap<>();
        for(var r:staged)for(String c:r.future.classes())byClass.computeIfAbsent(c,k->new ArrayList<>()).add(r);
        Map<ScanResult,ZipFile> files=new HashMap<>();
        Map<String,ScanResult> preferred=new TreeMap<>();
        try{
            for(var entry:byClass.entrySet()){
                var owners=entry.getValue();
                if(owners.size()<2)continue;
                try{
                    var provider=FutureApiReconciler.provider(entry.getKey(),owners,files);
                    if(provider!=null){
                        preferred.put(entry.getKey(),provider);
                        provider.futureApiOwnedClasses.add(entry.getKey());
                        for(var r:owners)if(r!=provider)r.futureApiProviders.put(entry.getKey(),provider);
                        Logger.info("[future/api] owner "+provider.modId+" selected for ABI-identical "+entry.getKey());
                        continue;
                    }
                    if(shareable(entry.getKey(),owners,files))continue;
                }
                catch(IOException|RuntimeException ex){Logger.warn("[future] Cannot compare "+entry.getKey()+": "+ex);}
                String cause="Conflicting class "+entry.getKey()+" in "+owners.stream().map(r->r.future.original().getFileName().toString()).toList();
                for(var r:owners)bad.putIfAbsent(r,cause);
            }
        }finally{
            for(var zip:files.values())try{zip.close();}catch(IOException ignored){}
        }


        Map<ScanResult,Set<ScanResult>> deps=new LinkedHashMap<>();
        boolean changed;
        do{
            changed=false;
            for(var r:staged)if(!bad.containsKey(r)){
                var needed=new LinkedHashSet<ScanResult>();
                for(var provider:r.futureApiProviders.values()){
                    if(bad.containsKey(provider)){bad.put(r,"Rejected canonical API provider: "+provider.modId);changed=true;break;}
                    needed.add(provider);
                }
                if(bad.containsKey(r))continue;
                for(String name:new TreeSet<>(r.future.dependencies())){
                    var canonical=preferred.get(name);
                    var provider=canonical!=null&&canonical.future.generation()==r.future.generation()&&!bad.containsKey(canonical)?canonical:
                        canonical!=null?null:byClass.getOrDefault(name,List.of()).stream()
                        .filter(p->p.future.generation()==r.future.generation()&&!bad.containsKey(p)).findFirst().orElse(null);
                    if(provider==null){
                        bad.put(r,"Missing or rejected dependency: "+name);
                        changed=true;
                        break;
                    }
                    if(provider!=r)needed.add(provider);
                }
                deps.put(r,needed);
            }
        }while(changed);

        Set<ScanResult> reachable=new LinkedHashSet<>();
        var queue=new ArrayDeque<ScanResult>();
        for(var r:staged)if(!bad.containsKey(r)&&!r.modClassNames.isEmpty())queue.add(r);
        while(!queue.isEmpty()){
            var r=queue.remove();
            if(reachable.add(r))queue.addAll(deps.get(r));
        }
        for(var r:staged)if(!reachable.contains(r))
            reject(failures,r.future.original(),r.future.generation().sourceVersion,
                bad.getOrDefault(r,"No ModLoader entry point and no client mod references this library"));



        var remaining=new LinkedHashSet<>(staged);
        remaining.retainAll(reachable);
        while(!remaining.isEmpty()){
            var next=remaining.stream().filter(r->Collections.disjoint(deps.get(r),remaining)).findFirst().orElse(null);
            if(next==null){
                next=remaining.iterator().next();
                Logger.warn("[future] Circular class references, initializing "+next.future.original().getFileName()+" first");
            }
            remaining.remove(next);
            normal.add(next);
            admitted=true;
            Logger.info("[future] accepted "+next.future.generation().sourceVersion+" "+next.future.original().getFileName()+
                " ("+next.kind+", "+deps.get(next).size()+" dependencies) sha256="+next.future.originalSha());
        }
    }

    public static void append(Path game,List<ScanResult> normal,List<LegacyModContainer> failures){
        admitted=false;
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return;
        var staged=new ArrayList<ScanResult>();
        Set<String> occupied=new HashSet<>();
        for(var r:normal)try{occupied.addAll(classes(r));}
        catch(IOException failure){Logger.warn("[future] Cannot index "+r.jar.getName()+": "+failure);}
        try{
            Path runtime=Path.of(FutureLegacyInbox.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for(var g:Generation.values())try{stage(game,g,runtime,occupied,staged,failures);}
            catch(Exception|LinkageError error){Logger.warn("[future/"+g.sourceVersion+"] "+error);}
            link(staged,normal,failures);
        }catch(Exception|LinkageError fatal){Logger.warn("[future] inbox disabled: "+fatal);}
    }
}
