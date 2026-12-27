package com.legacybridge;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2MagnetizerCompat implements Opcodes {
    private static final String MAGNET="ic2/TileEntityMagnetizer",POLE="ic2/BlockPoleFence";
    private static final String M_HASH="434edacbcec6fa07e5d9cc1d5f4efeaaf736dc851df412092ea6b392fd519f6b",P_HASH="f195228644622454cac55e5abf3f521ec0932191721c75b144a4bc97f499187a";
    private static final String HELPER="com/legacybridge/LegacyIC2MagnetizerCompat",ENGINE="com/legacybridge/bridge/LegacyEngineBridge",WORLD="Lnet/minecraft/core/world/World;",BLOCK="net/minecraft/src/Block",TE="Lnet/minecraft/core/block/entity/TileEntity;";
    private LegacyIC2MagnetizerCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(MAGNET)&&LegacyPortalOriginCompat.sourceClass(bytes,M_HASH)||name.equals(POLE)&&LegacyPortalOriginCompat.sourceClass(bytes,P_HASH);
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);boolean magnet=node.name.equals(MAGNET);int height=0,comparisons=0;
        for(var m:node.methods)if(magnet?m.name.equals("tick")&&m.desc.equals("()V"):m.name.equals("isPole")&&m.desc.equals("("+WORLD+"III)Z")){
            for(var i:m.instructions.toArray()){
                if(magnet&&i instanceof IntInsnNode limit&&limit.getOpcode()==SIPUSH&&limit.operand==128&&i.getNext().getOpcode()==IF_ICMPGE){
                    var a=new InsnList();a.add(new VarInsnNode(ALOAD,0));a.add(new MethodInsnNode(INVOKESTATIC,ENGINE,"getTEWorld","("+TE+")"+WORLD,false));
                    a.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));
                    m.instructions.insertBefore(limit,a);m.instructions.remove(limit);height++;
                }else if(i instanceof MethodInsnNode get&&get.getOpcode()==INVOKESTATIC&&get.owner.equals(ENGINE)&&get.name.equals("getBlockId")&&get.desc.equals("("+WORLD+"III)I")){
                    var expected=get.getNext();var id=expected==null?null:expected.getNext();var branch=id==null?null:id.getNext();
                    boolean shape=magnet?expected instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("mod_IC2")&&f.name.equals("blockFenceIron")&&f.desc.equals("L"+BLOCK+";"):
                            expected instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==0;
                    if(!shape||!(id instanceof FieldInsnNode field&&field.getOpcode()==GETFIELD&&field.name.equals("blockID")&&field.desc.equals("I")&&field.owner.equals(magnet?BLOCK:POLE))||!(branch instanceof JumpInsnNode jump&&jump.getOpcode()==IF_ICMPEQ))continue;



                    m.instructions.remove(get);m.instructions.set(id,new MethodInsnNode(INVOKESTATIC,HELPER,"samePhysicalFence","("+WORLD+"IIIL"+BLOCK+";)Z",false));
                    m.instructions.set(jump,new JumpInsnNode(IFNE,jump.label));comparisons++;
                }
            }
        }
        if(height!=(magnet?1:0)||comparisons!=(magnet?2:4))throw new IllegalStateException("IC2 Magnetizer shape "+node.name+" "+height+"/"+comparisons);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] "+node.name+" exact native height and physical pole path");return writer.toByteArray();
    }
    public static boolean samePhysicalFence(World world,int x,int y,int z,net.minecraft.src.Block expected){
        if(world==null||expected==null||expected.handle()==null)return false;
        var pos=new TilePos(x,y,z);var actual=world.getBlockType(pos);
        if(actual==Blocks.AIR){


            LegacyEngineBridge.getBlockId(world,x,y,z);actual=world.getBlockType(pos);
        }
        return actual==expected.handle();
    }
}
