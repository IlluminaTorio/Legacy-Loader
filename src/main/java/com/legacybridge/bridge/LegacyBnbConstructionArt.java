package com.legacybridge.bridge;
import net.minecraft.src.Block;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyBnbConstructionArt {
    private static final String SLAB="paulevs/bnb/block/slab/BNBSlab",BLOCK="net/minecraft/src/Block";
    private LegacyBnbConstructionArt(){}
    static int kind(Object block){
        return switch(block.getClass().getName()){
            case "paulevs.bnb.block.slab.BNBHalfSlab"->1;
            case "paulevs.bnb.block.slab.BNBFullSlab"->2;
            case "paulevs.bnb.block.BNBStairs"->3;
            case "paulevs.bnb.block.BNBFenceBlock"->4;
            case "paulevs.bnb.block.fluid.SulphuricAcidStillBlock","paulevs.bnb.block.fluid.SulphuricAcidFlowingBlock"->5;
            default->0;
        };
    }
    public static Block source(Object block){
        int kind=kind(block);if(kind<1||kind>4)return null;
        try{
            if(kind<=2){return (Block)block.getClass().getMethod("ll$sourceArtBlock").invoke(block);}
            var field=block.getClass().getDeclaredField("source");field.setAccessible(true);return (Block)field.get(block);
        }catch(ReflectiveOperationException|RuntimeException e){return null;}
    }
    public static boolean nativeCreative(net.minecraft.core.entity.player.Player player){
        return player!=null&&player.getGamemode()==net.minecraft.core.player.gamemode.Gamemodes.CREATIVE;
    }
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(reader.getClassName().equals("paulevs/bnb/BNB")){
            var node=new ClassNode();reader.accept(node,0);
            String owner="net/minecraft/core/entity/player/Player",desc="(L"+owner+";)Z";int changed=0;
            for(var method:node.methods)if(method.name.equals("isCreative")&&method.desc.equals(desc)){
                if((method.access&Opcodes.ACC_STATIC)==0)throw new IllegalStateException("Unexpected original BNB creative ABI");



                method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
                method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBnbConstructionArt","nativeCreative",desc,false));
                method.instructions.add(new InsnNode(Opcodes.IRETURN));changed++;
            }
            if(changed!=1)throw new IllegalStateException("Unexpected original BNB creative callback: "+changed);
            var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
        }
        if(!reader.getClassName().equals(SLAB))return raw;
        var node=new ClassNode();reader.accept(node,0);
        if(node.fields.stream().anyMatch(f->f.name.equals("ll$sourceArtBlock"))||node.methods.stream().anyMatch(m->m.name.equals("ll$sourceArtBlock")))throw new IllegalStateException("Reserved BNB slab bridge collision");
        node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_FINAL|Opcodes.ACC_SYNTHETIC,"ll$sourceArtBlock","L"+BLOCK+";",null,null));
        int changes=0;
        for(var method:node.methods)if(method.name.equals("<init>")&&method.desc.equals("(Lnet/modificationstation/stationapi/api/util/Identifier;L"+BLOCK+";)V")){
            for(var i:method.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){InsnList store=new InsnList();store.add(new VarInsnNode(Opcodes.ALOAD,0));store.add(new VarInsnNode(Opcodes.ALOAD,2));store.add(new FieldInsnNode(Opcodes.PUTFIELD,node.name,"ll$sourceArtBlock","L"+BLOCK+";"));method.instructions.insertBefore(i,store);changes++;}
        }
        if(changes!=1)throw new IllegalStateException("Unexpected original BNB slab constructor "+changes);
        var get=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL|Opcodes.ACC_SYNTHETIC,"ll$sourceArtBlock","()L"+BLOCK+";",null,null);
        get.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));get.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,node.name,"ll$sourceArtBlock","L"+BLOCK+";"));get.instructions.add(new InsnNode(Opcodes.ARETURN));node.methods.add(get);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
