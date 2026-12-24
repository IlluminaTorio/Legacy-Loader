package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Set;
import java.io.File;

                                                                       
                                                                       
                                                               
public final class LegacyIsraphelCompat {
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);String n=r.getClassName();
   if(!Set.of("EIfix","mod_Ifix").contains(n))return b;
   String h=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
   boolean entity=n.equals("EIfix")&&h.equals("7aa9e377946aed2cf9ec29fd35c88bba8e3f58c4e9580f4c5b43626de37bca2c");
   boolean mod=n.equals("mod_Ifix")&&h.equals("2471b774a80d3b8a92d60f7ad3c25bf5422af2b9b80121a046237b6340098d8b");
   if(!entity&&!mod)return b;
   ClassNode c=new ClassNode();r.accept(c,0);
   Set<String> names=Set.of("world","x","z");
   if(entity)for(FieldNode f:c.fields)if((f.access&Opcodes.ACC_STATIC)!=0&&names.contains(f.name))f.name="lb$israphel$"+f.name;
   for(MethodNode m:c.methods){
    for(AbstractInsnNode i:m.instructions.toArray()){
     if(i instanceof FieldInsnNode f&&f.owner.equals("EIfix")&&(f.getOpcode()==Opcodes.GETSTATIC||f.getOpcode()==Opcodes.PUTSTATIC)&&names.contains(f.name))f.name="lb$israphel$"+f.name;
     if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("net/minecraft/client/Minecraft")&&call.name.equals("a")&&call.desc.equals("(Ljava/lang/String;)Ljava/io/File;")){
      call.owner="com/legacybridge/LegacyIsraphelCompat";call.name="currentSave";
     }
    }
    if(entity&&m.name.equals("<init>")&&m.desc.equals("(Lfd;)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){
      InsnList x=new InsnList();x.add(new VarInsnNode(Opcodes.ALOAD,1));x.add(new FieldInsnNode(Opcodes.PUTSTATIC,n,"lb$israphel$world","Lfd;"));m.instructions.insertBefore(i,x);
    }
   }
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Israphel original source state",e);}
 }
 public static File currentSave(String ignored){
    return ClientSave.current();
 }
                                                                         
                                                                              
 private static final class ClientSave {
  static File current(){
    var m=net.minecraft.client.Minecraft.getMinecraft();
    if(m==null||m.currentWorld==null)throw new IllegalStateException("No active world save");
    return LegacyProps303Compat.worldDirectory(m.currentWorld);
  }
 }
}
