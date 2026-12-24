package com.legacybridge;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                          
                                                                               
public final class LegacyFlashShelterCompat {
 private static final Set<String> HASHES=Set.of("b51e179670423e2a8191f08f77d87a87bf6b220c13bbaabe00cbc6a82685e81d","9ab7ca7bcbbdd7440720b08720ca9b8e9d134010309ddfe3ea3ad469f8ed8a99","bd3181ff89c2a50370a2da19c7153d4816dc2b99c9f7df53720205b06bf3fbd1","d17952f0d0b79f56d2aae66aa059fc9b79010e759aee4ed3e96b001e840a4ed6","854a2fe2a1158c8a2d3ea876e8b6fe2174ac236b56270f16ef041543f127b25a","901f3680d65530f13c8f31a2b134874806da46424ea48dcb922d7279787b488a");
 private LegacyFlashShelterCompat(){}
 public static String path(String old){String name=Path.of(old).getFileName().toString();if(!name.equals("FlashShelterIDs.properties")&&!name.equals("house.properties"))return old;
  Path target=FabricPaths.gameDir().resolve(name);if(Files.isRegularFile(target))return target.toString();
  var owner=BridgeRuntime.owner(null);if(owner!=null&&"flashshelter".equals(owner.id))for(var file:new java.io.File[]{owner.jar,owner.parentJar}){if(file==null)continue;try(var archive=new ZipFile(file)){
    var entries=archive.stream().filter(e->!e.isDirectory()&&(e.getName().equals(name)||e.getName().endsWith("/"+name))).toList();if(entries.size()!=1)continue;
    try(var in=archive.getInputStream(entries.get(0))){Files.copy(in,target);}return target.toString();
  }catch(java.io.IOException e){if(Files.isRegularFile(target))return target.toString();}}
  return target.toString();
 }
 public static byte[] remapOriginal(byte[] b){ClassReader r=new ClassReader(b);try{
  if(!HASHES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
  ClassNode n=new ClassNode();r.accept(n,0);int edits=0;for(MethodNode m:n.methods)for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESPECIAL&&c.owner.equals("java/io/FileInputStream")&&c.name.equals("<init>")&&c.desc.equals("(Ljava/lang/String;)V")){m.instructions.insertBefore(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFlashShelterCompat","path","(Ljava/lang/String;)Ljava/lang/String;",false));edits++;}
  int expected=r.getClassName().equals("BlockCustomhouse")?2:1;if(edits!=expected)throw new IllegalStateException("source shape "+edits);ClassWriter w=new ClassWriter(r,0);n.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[FlashShelter] original config path patch rejected: "+e);return b;}}
}
