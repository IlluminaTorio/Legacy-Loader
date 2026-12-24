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
           receiver instanceof net.minecraft.core.world.save.LevelStorage storage){
            return net.minecraft.src.MillenaireBlocks.saveDirectory(storage);
        }
        return field.get(receiver);
    }
    static byte[] remap(byte[] bytes){
        ClassReader r=new ClassReader(bytes);ClassNode c=new ClassNode();r.accept(c,0);
        boolean targetsSave=false;
        for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions)if(i instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getSort()==Type.OBJECT&&t.getInternalName().equals("net/minecraft/src/SaveHandler"))targetsSave=true;
        if(!targetsSave)return bytes;
        int count=0;
        for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("java/lang/reflect/Field")&&call.name.equals("get")&&call.desc.equals("(Ljava/lang/Object;)Ljava/lang/Object;")){
            m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySaveReflection","get","(Ljava/lang/reflect/Field;Ljava/lang/Object;)Ljava/lang/Object;",false));count++;
        }
        if(count==0)return bytes;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
}
