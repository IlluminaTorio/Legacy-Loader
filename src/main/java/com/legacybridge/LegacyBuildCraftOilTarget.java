package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyBuildCraftOilTarget {
    private LegacyBuildCraftOilTarget(){}
    private static final String PUMP="fe6f7a9bbb4432b04e00c1f09444bca7a1a17de8b54f8f262916e27eb14f27a1";
    private static final String BUCKET="5c85e24895b49498b508420e44944093e08a799648895a923caa45405b29ce20";
    private static final String SELF="com/legacybridge/LegacyBuildCraftOilTarget";
    private static final String DESC="(Lnet/minecraft/core/world/World;IIILnet/minecraft/src/Block;)Z";
    public static boolean physicalMatches(World world,int x,int y,int z,Block oil){
        return world!=null&&oil!=null&&oil.handle()!=null&&world.getBlockType(new TilePos(x,y,z))==oil.handle();
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);boolean pump=r.getClassName().equals("buildcraft/factory/TilePump");
        String hash=pump?PUMP:r.getClassName().equals("buildcraft/energy/OilBucketHandler")?BUCKET:null;
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(bytes,hash))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int still=0,moving=0;
        for(var m:c.methods)if(m.name.equals(pump?"isOil":"fillCustomBucket")&&m.desc.equals(pump?"(Lbuildcraft/core/BlockIndex;)Z":"(Lfd;III)Liz;")){
            for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("BuildCraftEnergy")&&f.desc.equals("Luu;")&&(f.name.equals("oilStill")||f.name.equals("oilMoving"))){
                var p=prior(i);var n=next(i);var j=next(n);
                if(!(p instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("fd")||!call.name.equals("a")||!call.desc.equals("(III)I"))continue;
                if(!(n instanceof FieldInsnNode id)||id.getOpcode()!=Opcodes.GETFIELD||!id.owner.equals("uu")||!id.name.equals("bn")||!id.desc.equals("I"))continue;
                if(!(j instanceof JumpInsnNode jump)||(jump.getOpcode()!=Opcodes.IF_ICMPEQ&&jump.getOpcode()!=Opcodes.IF_ICMPNE))continue;


                m.instructions.remove(call);m.instructions.remove(id);
                m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"physicalMatches",DESC,false));
                m.instructions.set(jump,new JumpInsnNode(jump.getOpcode()==Opcodes.IF_ICMPEQ?Opcodes.IFNE:Opcodes.IFEQ,jump.label));
                if(f.name.equals("oilStill"))still++;else moving++;
            }
        }
        if(still!=1||moving!=1)throw new IllegalStateException("Exact BuildCraft oil physical predicate mismatch "+r.getClassName()+": "+still+"/"+moving);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] "+r.getClassName()+" exact physical oil target");return writer.toByteArray();
    }
}
