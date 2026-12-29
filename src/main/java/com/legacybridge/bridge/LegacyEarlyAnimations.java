package com.legacybridge.bridge;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import com.google.gson.*;
final class LegacyEarlyAnimations {
 private LegacyEarlyAnimations(){}
 static Map<String,byte[]> convert(Map<String,byte[]> resources){
  var result=new LinkedHashMap<String,byte[]>();
  for(var key:List.copyOf(resources.keySet())){
   if(!key.matches("assets/[a-z0-9_\\-]+/anim/animations\\.json"))continue;
   String namespace=key.split("/")[1],root="assets/"+namespace+"/";
   try{
    var list=JsonParser.parseString(new String(resources.get(key),StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("animations");
    if(list==null)continue;
    for(var e:list)try{
     var record=e.getAsJsonObject();String type=record.get("type").getAsString(),id=record.get("id").getAsString(),name=record.get("name").getAsString();
     if(!id.startsWith(namespace+":")||!name.matches("[a-zA-Z0-9_/-]+")||name.contains(".."))continue;
     String path=id.substring(namespace.length()+1);if(!path.matches("[a-zA-Z0-9_/-]+")||path.contains(".."))continue;
     String atlas=switch(type){case "terrain"->"block";case "item","items"->"item";default->null;};if(atlas==null)continue;
     String target=root+"textures/"+atlas+"/"+path+".png",base=root+"anim/"+name;
     byte[] original=resources.get(target),strip=resources.get(base+".png"),json=resources.get(base+".json");
     if(original==null||strip==null||json==null||resources.containsKey(target+".mcmeta")||original.length<24||strip.length<24)continue;
     if(ByteBuffer.wrap(strip).getLong()!=0x89504E470D0A1A0AL||ByteBuffer.wrap(original).getLong()!=0x89504E470D0A1A0AL)continue;
     int width=ByteBuffer.wrap(original).getInt(16),height=ByteBuffer.wrap(original).getInt(20),sw=ByteBuffer.wrap(strip).getInt(16),sh=ByteBuffer.wrap(strip).getInt(20);
     if(width<=0||height!=width||sw!=width||sh<=height||sh%height!=0)continue;
     JsonObject data=JsonParser.parseString(new String(json,StandardCharsets.UTF_8)).getAsJsonObject();
     if(data.has("frametime")&&data.get("frametime").getAsInt()<=0)continue;
     JsonObject metadata=new JsonObject();metadata.add("animation",data);
     result.put(target,strip);result.put(target+".mcmeta",metadata.toString().getBytes(StandardCharsets.UTF_8));
    }catch(RuntimeException malformedEntry){}
   }catch(RuntimeException malformedManifest){}
  }
  return result;
 }
}
