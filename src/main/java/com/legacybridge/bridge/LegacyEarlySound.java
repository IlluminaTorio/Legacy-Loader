package com.legacybridge.bridge;
import java.util.*;
import java.util.zip.ZipFile;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlySound {
    private static Map<String,String> events(String id,Set<String> names){
        Map<String,String> map=new TreeMap<>();String prefix="assets/"+id+"/sound/";
        for(String name:names)if(name.startsWith(prefix)&&(name.endsWith(".wav")||name.endsWith(".ogg"))){
            String path=name.substring(prefix.length());
            if(path.matches("[a-z0-9_./-]+")&&!path.contains(".."))map.put(id+"."+path.substring(0,path.lastIndexOf('.')).replace('/','.'),path);
        }
        return map;
    }
    static byte[] rewrite(byte[] raw,String id,ZipFile archive){
        Set<String> names=new HashSet<>();archive.stream().forEach(e->names.add(e.getName()));
        Map<String,String> events=events(id,names);if(events.isEmpty())return raw;
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);boolean changed=false;
        for(var m:cn.methods)for(var i:m.instructions.toArray()){
            if(i instanceof LdcInsnNode l&&l.cst instanceof String key&&events.containsKey(key)){l.cst=id+":"+key.substring(id.length()+1);changed=true;}
            if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&(c.owner.equals("turniplabs/halplibe/helper/SoundHelper")||c.owner.equals("turniplabs/halplibe/helper/SoundHelper$Client"))&&c.name.equals("addSound")&&c.desc.equals("(Ljava/lang/String;Ljava/lang/String;)V")){
                c.owner="com/legacybridge/client/LegacyEarlySoundApi";changed=true;
            }
        }
        if(!changed)return raw;ClassWriter w=new ClassWriter(0);cn.accept(w);return w.toByteArray();
    }
    static void resources(String id,Map<String,byte[]> resources){
        Map<String,String> events=events(id,resources.keySet());if(events.isEmpty())return;
        String old="assets/"+id+"/sound/",target="assets/"+id+"/sounds/";
        if(resources.containsKey(target+"sounds.json"))return;
        Map<String,Object> json=new TreeMap<>();
        for(var e:events.entrySet()){
            resources.putIfAbsent(target+e.getValue(),resources.get(old+e.getValue()));
            json.put(e.getKey().substring(id.length()+1),Map.of("sounds",List.of(e.getValue())));
        }
        resources.put(target+"sounds.json",new com.google.gson.Gson().toJson(json).getBytes(StandardCharsets.UTF_8));
    }
}
