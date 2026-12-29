package com.legacybridge;

import java.io.File;
import java.lang.reflect.Field;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacySaveReflection {
    private LegacySaveReflection(){}
    public static Object get(Field field,Object receiver)throws IllegalAccessException{
        if(field!=null&&field.getDeclaringClass().getName().equals("net.minecraft.src.SaveHandler")&&
           (field.getName().equals("saveDirectory")||field.getName().equals("b"))&&field.getType()==File.class&&
           receiver instanceof net.minecraft.core.world.save.LevelStorageBase storage){
            return net.minecraft.src.MillenaireBlocks.saveDirectory(storage);
        }
        return field.get(receiver);
    }



    private static int remapDirectStorage(ClassNode c){
        int count=0;
        for(MethodNode m:c.methods){
          boolean directoryQuery=false;
          for(AbstractInsnNode i:m.instructions.toArray()){
            if(!(i instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST||!cast.desc.equals("net/minecraft/src/SaveHandler"))continue;
            AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
            AbstractInsnNode next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
            if(!(prev instanceof MethodInsnNode getter)||getter.getOpcode()!=Opcodes.INVOKESTATIC||!getter.owner.equals("com/legacybridge/bridge/LegacyWorldBridge")||!getter.name.equals("getLevelStorage")||!getter.desc.equals("(Lnet/minecraft/core/world/World;)Lnet/minecraft/core/world/save/LevelStorage;"))continue;
            if(!(next instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals(cast.desc)||!call.name.equals("getSaveDirectory")||!call.desc.equals("()Ljava/io/File;"))continue;
            cast.desc="net/minecraft/core/world/save/LevelStorageBase";
            m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/src/MillenaireBlocks","saveDirectory","(Lnet/minecraft/core/world/save/LevelStorage;)Ljava/io/File;",false));count++;directoryQuery=true;
          }



          if(directoryQuery) for(AbstractInsnNode i:m.instructions.toArray()){
            if(!(i instanceof TypeInsnNode test)||test.getOpcode()!=Opcodes.INSTANCEOF||!test.desc.equals("net/minecraft/src/SaveHandler"))continue;
            AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
            if(prev instanceof MethodInsnNode getter&&getter.getOpcode()==Opcodes.INVOKESTATIC&&getter.owner.equals("com/legacybridge/bridge/LegacyWorldBridge")&&getter.name.equals("getLevelStorage")&&getter.desc.equals("(Lnet/minecraft/core/world/World;)Lnet/minecraft/core/world/save/LevelStorage;")){



                test.desc="net/minecraft/core/world/save/LevelStorageBase";count++;
            }
          }
        }
        return count;
    }
    static byte[] remap(byte[] bytes){
        ClassReader r=new ClassReader(bytes);ClassNode c=new ClassNode();r.accept(c,0);
        boolean targetsSave=false;
        for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions)if(i instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getSort()==Type.OBJECT&&t.getInternalName().equals("net/minecraft/src/SaveHandler"))targetsSave=true;
        int count=remapDirectStorage(c);
        if(targetsSave)for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("java/lang/reflect/Field")&&call.name.equals("get")&&call.desc.equals("(Ljava/lang/Object;)Ljava/lang/Object;")){
            m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySaveReflection","get","(Ljava/lang/reflect/Field;Ljava/lang/Object;)Ljava/lang/Object;",false));count++;
        }
        if(count==0)return bytes;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
}
