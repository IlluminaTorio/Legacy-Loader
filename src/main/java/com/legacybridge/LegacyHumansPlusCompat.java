package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import net.minecraft.core.entity.Mob;

                                                                         
                                                                         
                                                                              
public final class LegacyHumansPlusCompat {
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);
   if(!r.getClassName().equals("h_EntityHuman")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("56c2f01ca1c48f41ae8a4b8b1e0c8b56af60e83d415f4692a926bc533533e094"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("trollMobModsWithCreepers"))
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.owner.equals("gz")&&f.name.equals("aA")&&f.desc.equals("F")){
      boolean get=f.getOpcode()==Opcodes.GETFIELD;
      m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyHumansPlusCompat",get?"getPitch":"setPitch",get?"(Lnet/minecraft/core/entity/Mob;)F":"(Lnet/minecraft/core/entity/Mob;F)V",false));count++;
    }
   if(count!=2)throw new IllegalStateException("Humans+ pitch field count "+count);
   ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Humans+ original field adapter",e);}
 }
 private static final class Pitch {
  static final java.lang.reflect.Field FIELD=find();
  private static java.lang.reflect.Field find(){
   try{var f=Mob.class.getDeclaredField("defaultPitch");f.setAccessible(true);return f;}
   catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
  }
 }
 public static float getPitch(Mob mob){try{return Pitch.FIELD.getFloat(mob);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
 public static void setPitch(Mob mob,float value){try{Pitch.FIELD.setFloat(mob,value);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
}
