package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2CableToolIdentity {
    private LegacyIC2CableToolIdentity(){}
    private static final String CUTTER="46e1296f6a6d211b6d62643e0db68cd2d5782964ae20a0a080df91c43e96b209";
    private static final String PAINTER="c3c0e0c27e1c1241a2a38e44543508145006c520f3542483c89e361d65d0531e";



    public static Block physicalRegisteredShim(World world,int x,int y,int z) {
        if(world==null)return null;
        Object actual=LegacyContentRegistry.shimOf(world.getBlockType(new TilePos(x,y,z)));
        return actual instanceof Block b?b:null;
    }

    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        String hash=switch(r.getClassName()){case "ic2/ItemToolCutter"->CUTTER;case "ic2/ItemToolPainter"->PAINTER;default->null;};
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(bytes,hash))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int edits=0;
        for(var m:c.methods)if(m.name.equals("a")&&m.desc.equals("(Liz;Lgs;Lfd;IIII)Z")){
            for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f
                    &&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")&&f.desc.equals("[Luu;")){
                var local=next(i);var load=next(local);var test=next(load);
                if(!(local instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ILOAD||v.var!=8
                        ||load==null||load.getOpcode()!=Opcodes.AALOAD
                        ||!(test instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.INSTANCEOF||!t.desc.equals("ic2/BlockCable"))continue;
                InsnList actual=new InsnList();actual.add(new VarInsnNode(Opcodes.ALOAD,3));
                for(int slot=4;slot<=6;slot++)actual.add(new VarInsnNode(Opcodes.ILOAD,slot));
                actual.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyIC2CableToolIdentity","physicalRegisteredShim","(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/Block;",false));
                m.instructions.insertBefore(i,actual);m.instructions.remove(i);m.instructions.remove(local);m.instructions.remove(load);edits++;
            }
        }
        if(edits!=1)throw new IllegalStateException("Exact IC2 cable tool physical block check mismatch "+r.getClassName()+": "+edits);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[IC2] "+r.getClassName()+" exact physical cable identity guard");
        return writer.toByteArray();
    }
}
