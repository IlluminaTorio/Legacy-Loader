package com.legacybridge.bridge;

import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.impl.transformer.ClassStripper;
import net.fabricmc.loader.impl.transformer.EnvironmentStrippingData;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.Handle;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;




public final class LegacyBabricEnvironment {
    private LegacyBabricEnvironment(){}
    public static byte[] strip(String name,byte[] bytes,Function<String,byte[]> source)throws ClassNotFoundException{
        var environment=FabricLoader.getInstance().getEnvironmentType().name();
        ClassReader reader=new ClassReader(bytes);
        var data=new EnvironmentStrippingData(Opcodes.ASM9,environment);
        reader.accept(data,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        if(data.stripEntireClass())throw new ClassNotFoundException(name+" (original Fabric environment excludes "+environment+")");
        Set<String> methods=new HashSet<>(data.getStripMethods());
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(!node.interfaces.isEmpty()){
            Set<String> excluded=new HashSet<>(),common=new HashSet<>();
            for(String iface:node.interfaces)interfaceMethods(iface,environment,source,new HashSet<>(),excluded,common);
            excluded.removeAll(common);
            for(var method:node.methods){
                String id=method.name+method.desc;
                if(!excluded.contains(id)||(method.access&(Opcodes.ACC_STATIC|Opcodes.ACC_PRIVATE))!=0)continue;
                boolean called=false;
                for(var other:node.methods){
                    if(other==method||methods.contains(other.name+other.desc)||excluded.contains(other.name+other.desc))continue;
                    for(var insn:other.instructions){
                        if(insn instanceof MethodInsnNode call&&call.owner.equals(node.name)&&(call.name+call.desc).equals(id)){called=true;break;}
                        if(insn instanceof InvokeDynamicInsnNode dynamic)for(Object arg:dynamic.bsmArgs)if(arg instanceof Handle handle&&handle.getOwner().equals(node.name)&&(handle.getName()+handle.getDesc()).equals(id)){called=true;break;}
                    }
                    if(called)break;
                }
                if(!called)methods.add(id);
            }
        }
        if(data.isEmpty()&&methods.isEmpty())return bytes;
        ClassWriter writer=new ClassWriter(0);
        reader.accept(new ClassStripper(Opcodes.ASM9,writer,data.getStripInterfaces(),data.getStripFields(),methods),0);
        Logger.info("[babric] Original "+environment+" environment: "+name+" removed opposite-side interfaces="+data.getStripInterfaces().size()+", fields="+data.getStripFields().size()+", methods="+methods.size());
        return writer.toByteArray();
    }
    private static void interfaceMethods(String name,String environment,Function<String,byte[]> source,Set<String> seen,Set<String> excluded,Set<String> common){
        if(!seen.add(name)||seen.size()>64)return;
        byte[] raw=source.apply(name);if(raw==null)return;
        ClassReader reader=new ClassReader(raw);if((reader.getAccess()&Opcodes.ACC_INTERFACE)==0)return;
        var data=new EnvironmentStrippingData(Opcodes.ASM9,environment);
        reader.accept(data,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        ClassNode node=new ClassNode();reader.accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        for(var method:node.methods){
            if((method.access&(Opcodes.ACC_STATIC|Opcodes.ACC_PRIVATE))!=0)continue;
            String id=method.name+method.desc;
            if(data.stripEntireClass()||data.getStripMethods().contains(id))excluded.add(id);else common.add(id);
        }
        for(String parent:node.interfaces)interfaceMethods(parent,environment,source,seen,excluded,common);
    }
}
