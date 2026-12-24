package com.legacybridge;

import java.lang.invoke.*;
import java.io.IOException;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                               
                                                                                  
final class LegacyExactHook {
    record Hook(String name,MethodHandle handle){}
    static Hook find(Class<?> cls,String[] names,String[] descriptors,LinkageError original){
        for(Class<?> c=cls;c!=null&&c!=Object.class;c=c.getSuperclass()){
            if(c==net.minecraft.src.BaseMod.class||c==net.minecraft.src.BaseModMp.class)break;
            try(var in=c.getClassLoader().getResourceAsStream(c.getName().replace('.','/')+".class")){
                if(in==null)throw original;
                ClassNode cn=new ClassNode();new ClassReader(in).accept(cn,ClassReader.SKIP_CODE|ClassReader.SKIP_FRAMES|ClassReader.SKIP_DEBUG);
                if(!cn.name.equals(c.getName().replace('.','/')))throw original;
                for(String name:names)for(String desc:descriptors)for(MethodNode m:cn.methods){
                    if(!m.name.equals(name)||!m.desc.equals(desc)||(m.access&Opcodes.ACC_STATIC)!=0)continue;
                    MethodType type=MethodType.fromMethodDescriptorString(desc,c.getClassLoader());
                    return new Hook(name,MethodHandles.privateLookupIn(c,MethodHandles.lookup()).findVirtual(c,name,type));
                }
            }catch(IOException|ReflectiveOperationException e){original.addSuppressed(e);throw original;}
        }
        return null;
    }
    static MethodHandle findPublicStaticVoid(Class<?> cls,String name,LinkageError original){
        for(Class<?> c=cls;c!=null&&c!=Object.class;c=c.getSuperclass()){
            if(c==net.minecraft.src.BaseMod.class||c==net.minecraft.src.BaseModMp.class)break;
            try(var in=c.getClassLoader().getResourceAsStream(c.getName().replace('.','/')+".class")){
                if(in==null)throw original;
                ClassNode cn=new ClassNode();new ClassReader(in).accept(cn,ClassReader.SKIP_CODE|ClassReader.SKIP_FRAMES|ClassReader.SKIP_DEBUG);
                if(!cn.name.equals(c.getName().replace('.','/')))throw original;
                for(MethodNode m:cn.methods)if(m.name.equals(name)&&m.desc.equals("()V")&&(m.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC))
                    return MethodHandles.privateLookupIn(c,MethodHandles.lookup()).findStatic(c,name,MethodType.methodType(void.class));
            }catch(IOException|ReflectiveOperationException e){original.addSuppressed(e);throw original;}
        }
        return null;
    }
}
