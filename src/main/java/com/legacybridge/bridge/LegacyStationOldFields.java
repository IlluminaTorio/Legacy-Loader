package com.legacybridge.bridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;



public final class LegacyStationOldFields {
 private LegacyStationOldFields(){}
 private static final String P="Lnet/modificationstation/stationapi/api/mod/entrypoint/Entrypoint$";
 static boolean verified(java.io.File original,long size,String hash){
  if(original==null||original.length()!=size)return false;
  try(var in=java.nio.file.Files.newInputStream(original.toPath())){var digest=java.security.MessageDigest.getInstance("SHA-256");byte[] buffer=new byte[65536];long seen=0;for(int n;(n=in.read(buffer))!=-1;){seen+=n;if(seen>size)return false;digest.update(buffer,0,n);}return seen==size&&hash.equals(java.util.HexFormat.of().formatHex(digest.digest()));}catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
 }
 static boolean verifiedStation(java.util.List<BabricBridge.BabricMod> mods){return mods.stream().anyMatch(m->"stationapi".equals(m.id)&&verified(m.jar,34199301L,"1f4ae19a037a0d004768d2c718fc589d0d118ef5c7f09549246f4448dcd2a5de"));}
 static boolean verifiedGcapi(java.util.List<BabricBridge.BabricMod> mods){return mods.stream().anyMatch(m->"gcapi".equals(m.id)&&verified(m.jar,201941L,"b227f59e7e2f3cd6b0f23aaf9dc3d59b045ad4e3b1487c90f1733a75c7469c21"));}
 public static byte[] transform(byte[] bytes){
  var n=new ClassNode();new ClassReader(bytes).accept(n,0);if(!n.name.startsWith("net/modificationstation/stationapi/"))return bytes;boolean changed=false;
  for(var f:n.fields){if((f.access&(Opcodes.ACC_STATIC|Opcodes.ACC_FINAL))!=(Opcodes.ACC_STATIC|Opcodes.ACC_FINAL)||f.visibleAnnotations==null||f.value!=null)continue;
   for(var a:f.visibleAnnotations){boolean exact=a.desc.equals(P+"Namespace;")&&f.desc.equals("Lnet/modificationstation/stationapi/api/util/Namespace;")||a.desc.equals(P+"Logger;")&&f.desc.equals("Lorg/apache/logging/log4j/Logger;")||a.desc.equals(P+"Instance;")&&f.desc.equals("L"+n.name+";");if(exact){f.access&=~Opcodes.ACC_FINAL;changed=true;break;}}
  }if(!changed)return bytes;var out=new ClassWriter(0);n.accept(out);return out.toByteArray();
 }
}
