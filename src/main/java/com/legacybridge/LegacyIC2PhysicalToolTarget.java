package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2PhysicalToolTarget {
    private LegacyIC2PhysicalToolTarget(){}
    private static final String WRENCH="c183455323324aa67fcf1bf624e4b39d4c2f2b28b867fc6fff50afe490ca325e";
    private static final String TAP="b60bbf3c14a357986f2e9c3329aac38cca04c14b27c58b7f097b71f6bd179d55";
    private static final String HELPER="com/legacybridge/LegacyIC2PhysicalToolTarget";
    private static final String DESC="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/Block;";


    public static Block physicalSource(World world,int x,int y,int z){
        if(world==null)return null;
        var nativeBlock=world.getBlockType(new TilePos(x,y,z));
        var shim=Block.shimOf(nativeBlock);
        return shim!=null&&!shim.vanillaStatic&&shim.handle()==nativeBlock?shim:null;
    }



    public static Block physicalStockOrSource(World world,int x,int y,int z){
        return world==null?null:Block.shimOf(world.getBlockType(new TilePos(x,y,z)));
    }

    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean field(AbstractInsnNode i,int op,String owner,String name,String desc){
        return i instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);
    }
    private static boolean local(AbstractInsnNode i,int op,int slot){return i instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==slot;}
    private static InsnList target(String method){
        InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,3));for(int i=4;i<=6;i++)ins.add(new VarInsnNode(Opcodes.ILOAD,i));
        ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,method,DESC,false));return ins;
    }

    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);boolean wrench=r.getClassName().equals("ic2/ItemToolWrench");
        String hash=wrench?WRENCH:r.getClassName().equals("ic2/ItemTreetap")?TAP:null;
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(bytes,hash))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int arrays=0,comparisons=0;
        for(var m:c.methods)if(m.name.equals(wrench?"onItemUseFirst":"a")&&m.desc.equals("(Liz;Lgs;Lfd;IIII)Z")){
            for(var i:m.instructions.toArray()){
                if(wrench&&field(i,Opcodes.GETSTATIC,"uu","m","[Luu;")){
                    var id=next(i);var load=next(id);var use=next(load);
                    if(!local(id,Opcodes.ILOAD,8)||load==null||load.getOpcode()!=Opcodes.AALOAD)continue;
                    boolean sourceClass=use instanceof TypeInsnNode t&&
                            (t.getOpcode()==Opcodes.INSTANCEOF||t.getOpcode()==Opcodes.CHECKCAST)&&
                            (t.desc.equals("ic2/BlockElectric")||t.desc.equals("ic2/IWrenchableBlock"));
                    boolean stockMaterialBranch=local(use,Opcodes.ASTORE,9);
                    if(!sourceClass&&!stockMaterialBranch)continue;
                    m.instructions.insertBefore(i,target(stockMaterialBranch?"physicalStockOrSource":"physicalSource"));
                    m.instructions.remove(i);m.instructions.remove(id);m.instructions.remove(load);arrays++;
                }
                if(field(i,Opcodes.GETSTATIC,"mod_IC2",wrench?"blockMachine":"blockRubWood","Luu;")){
                    var id=next(i);var compare=next(id);var left=prior(i);
                    if(!field(id,Opcodes.GETFIELD,"uu","bn","I")||!(compare instanceof JumpInsnNode jump))continue;
                    if(wrench&&local(left,Opcodes.ILOAD,8)&&jump.getOpcode()==Opcodes.IF_ICMPNE){
                        m.instructions.insertBefore(left,target("physicalSource"));m.instructions.remove(left);m.instructions.remove(id);
                        m.instructions.set(jump,new JumpInsnNode(Opcodes.IF_ACMPNE,jump.label));comparisons++;
                    }else if(!wrench&&left instanceof MethodInsnNode call&&call.owner.equals("fd")&&call.name.equals("a")&&call.desc.equals("(III)I")&&jump.getOpcode()==Opcodes.IF_ICMPEQ){

                        m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"physicalSource",DESC,false));
                        m.instructions.remove(id);m.instructions.set(jump,new JumpInsnNode(Opcodes.IF_ACMPEQ,jump.label));comparisons++;
                    }
                }
            }
        }
        if(arrays!=(wrench?5:0)||comparisons!=1)throw new IllegalStateException("Exact IC2 physical tool guard mismatch "+r.getClassName()+": "+arrays+"/"+comparisons);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[IC2] "+r.getClassName()+" exact physical world target predicates");
        return writer.toByteArray();
    }
}
