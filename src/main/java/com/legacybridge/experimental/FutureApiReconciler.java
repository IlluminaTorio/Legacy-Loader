package com.legacybridge.experimental;
import com.legacybridge.LegacyModScanner.ScanResult;
import com.legacybridge.LegacyModManager;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;




final class FutureApiReconciler {
    private static ClassNode read(ScanResult r,String entry,Map<ScanResult,ZipFile> files)throws IOException{
        ZipFile z=files.get(r);if(z==null){z=new ZipFile(r.jar);files.put(r,z);}
        var e=z.getEntry(entry);if(e==null||e.getSize()<0||e.getSize()>(16L<<20))throw new IOException("invalid API class "+entry);
        try(var in=z.getInputStream(e)){byte[] bytes=in.readNBytes((int)e.getSize()+1);
            if(bytes.length!=e.getSize())throw new IOException("invalid API size "+entry);
            var node=new ClassNode();new ClassReader(bytes).accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);return node;}
    }
    private static final int CLASS=Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL|Opcodes.ACC_ABSTRACT|Opcodes.ACC_INTERFACE|Opcodes.ACC_ENUM|Opcodes.ACC_ANNOTATION;
    private static final int MEMBER=Opcodes.ACC_PUBLIC|Opcodes.ACC_PROTECTED|Opcodes.ACC_STATIC|Opcodes.ACC_FINAL|Opcodes.ACC_ABSTRACT;
    private static Set<String> api(ClassNode c){
        Set<String> abi=new TreeSet<>();
        for(var f:c.fields)if((f.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_PROTECTED))!=0)
            abi.add("F:"+f.name+":"+f.desc+":"+(f.access&MEMBER)+":"+Objects.toString(f.value,""));
        for(var m:c.methods)if((m.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_PROTECTED))!=0)
            abi.add("M:"+m.name+":"+m.desc+":"+(m.access&MEMBER));
        return abi;
    }
    private static boolean sameContract(ClassNode canonical,ClassNode embedded){
        return canonical.name.equals(embedded.name)&&(canonical.access&CLASS)==(embedded.access&CLASS)
            &&Objects.equals(canonical.superName,embedded.superName)
            &&new TreeSet<>(canonical.interfaces).equals(new TreeSet<>(embedded.interfaces))&&api(canonical).equals(api(embedded));
    }
    static ScanResult provider(String name,List<ScanResult> owners,Map<ScanResult,ZipFile> files)throws IOException{
        int at=name.indexOf("/api/");
        if(at<=0)return null;
        String prefix=name.substring(0,at+1),api=prefix+"api/";
        String id=prefix.substring(0,prefix.length()-1);id=id.substring(id.lastIndexOf('/')+1);
        String expected=LegacyModManager.sanitize(id);
        var candidates=owners.stream().filter(r->expected.equals(r.modId)&&!r.modClassNames.isEmpty()
              &&r.future.classes().stream().anyMatch(c->c.startsWith(prefix)&&!c.startsWith(api))).toList();
        if(candidates.size()!=1)return null;var owner=candidates.get(0);
        var names=owner.future.classes();
        for(var consumer:owners){
            if(consumer.future.generation()!=owner.future.generation()
              ||consumer.modClassNames.contains(name.substring(0,name.length()-6).replace('/','.')))return null;
            if(consumer==owner)continue;
            if(consumer.future.classes().stream().anyMatch(c->c.startsWith(prefix)&&!c.startsWith(api)))return null;


            for(String extra:consumer.future.classes())if(extra.startsWith(api)&&!names.contains(extra)){
                var c=read(consumer,extra,files);
                if((c.access&Opcodes.ACC_INTERFACE)==0)return null;
            }
            if(!sameContract(read(owner,name,files),read(consumer,name,files)))return null;
        }
        return owner;
    }
}
