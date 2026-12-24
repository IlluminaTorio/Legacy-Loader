package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
                                                                              
                                                                         
public final class LegacySummoningSacksCompat{
 private static final Map<String,String> EXACT=Map.of("EntityFriendlyPig","1e100ef34e1f263379639c0188839ea6c2fc4ad7d872fa6fd7f80f9a97ad320a","EntityFriendlySheep","b4308173cd16e208b198ba57edbd10fb5efe2996ccd143b37919600f257c1adb","EntityFriendlySpider","f53e5cddff29a01ddd49c1673f6efc0f4cdff7c54deeee88b798c630326b67d5","EntityGuard","08ccdb930c97e87e39cf10ebf0d8f922ae09fc956a37a41134c0a9ad0e7bcaa3");
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);String name=r.getClassName();if(!EXACT.containsKey(name)||!EXACT.get(name).equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;
  for(var m:c.methods)if(m.name.equals("b")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.name.equals("Y")&&f.desc.equals("I")){
    m.instructions.insertBefore(i,new InsnNode(Opcodes.POP));m.instructions.set(i,new InsnNode(Opcodes.ICONST_0));count++;
  }
  if(count!=1){Logger.warn("[SummoningSacks] unexpected original watcher reads "+name+" "+count);return b;}
  var w=new ClassWriter(0);c.accept(w);Logger.info("[SummoningSacks] original watcher initialization preserved for "+name);return w.toByteArray();
 }catch(Exception e){Logger.warn("[SummoningSacks] watcher patch failed "+e);return b;}}
}
