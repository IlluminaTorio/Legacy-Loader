package com.legacybridge;

import java.util.Random;
import net.minecraft.core.block.BlockLogicSaplingBase;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyIC2TerraformCompat implements Opcodes {
    private static final String IRRIGATION="ic2/ItemTFBPIrrigation",BLUEPRINT="ic2/ItemTFBP";
    private static final String I_HASH="229c12bb4018f82c7357a294eab663f44f01582eeea988898664b846a5727353",B_HASH="8d0cba2ef684ba7c2889ab9fad61f0968a34c991611bc4b98e108f4f82c743ca";
    private static final String HELPER="com/legacybridge/LegacyIC2TerraformCompat",ENGINE="com/legacybridge/bridge/LegacyEngineBridge",WORLD="Lnet/minecraft/core/world/World;",PLAYER="Lnet/minecraft/core/entity/player/Player;",INV="Lnet/minecraft/src/InventoryPlayer;";
    private LegacyIC2TerraformCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(IRRIGATION)&&LegacyPortalOriginCompat.sourceClass(bytes,I_HASH)||name.equals(BLUEPRINT)&&LegacyPortalOriginCompat.sourceClass(bytes,B_HASH);
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);int changes=0;
        if(node.name.equals(IRRIGATION)){
            for(var m:node.methods)if(m.name.equals("terraform")&&m.desc.equals("("+WORLD+"III)Z")){
                int casts=0,calls=0;
                for(var i:m.instructions.toArray()){
                    if(i instanceof TypeInsnNode cast&&cast.getOpcode()==CHECKCAST&&cast.desc.equals("net/minecraft/src/BlockSapling")&&cast.getPrevious() instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/src/Block")&&f.name.equals("sapling")){
                        m.instructions.remove(cast);casts++;
                    }else if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals("net/minecraft/src/BlockSapling")&&call.name.equals("growTree")&&call.desc.equals("("+WORLD+"IIILjava/util/Random;)V")){
                        m.instructions.set(call,new MethodInsnNode(INVOKESTATIC,HELPER,"growStockSapling","(Lnet/minecraft/src/Block;"+WORLD+"IIILjava/util/Random;)V",false));calls++;
                    }
                }
                if(casts!=1||calls!=1)throw new IllegalStateException("IC2 irrigation source shape "+casts+"/"+calls);
                changes++;
            }
        }else if(node.name.equals(BLUEPRINT)){
            for(var m:node.methods)if(m.name.equals("onItemUse")&&m.desc.equals("(Lnet/minecraft/src/ItemStack;"+PLAYER+WORLD+"IIII)Z")){
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode first&&first.owner.equals(ENGINE)&&first.name.equals("getInventoryPlayer")&&first.desc.equals("("+PLAYER+")"+INV)){




                    var array=first.getNext();var playerAgain=array.getNext();var second=playerAgain.getNext();var slot=second.getNext();var nil=slot.getNext();var store=nil.getNext();
                    if(!(array instanceof MethodInsnNode a&&a.owner.equals(ENGINE)&&a.name.equals("getMainInventory")&&a.desc.equals("("+INV+")[Lnet/minecraft/src/ItemStack;")&&playerAgain instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==2&&second instanceof MethodInsnNode b&&b.owner.equals(ENGINE)&&b.name.equals("getInventoryPlayer")&&b.desc.equals(first.desc)&&slot instanceof FieldInsnNode field&&field.owner.equals("net/minecraft/src/InventoryPlayer")&&field.name.equals("currentItem")&&field.desc.equals("I")&&nil.getOpcode()==ACONST_NULL&&store.getOpcode()==AASTORE))continue;
                    m.instructions.set(array,new MethodInsnNode(INVOKESTATIC,HELPER,"clearCurrentSlot","("+INV+")V",false));
                    m.instructions.remove(playerAgain);m.instructions.remove(second);m.instructions.remove(slot);m.instructions.remove(nil);m.instructions.remove(store);changes++;break;
                }
            }
        }
        if(changes!=1)throw new IllegalStateException("IC2 terraforming source shape "+node.name+" "+changes);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] "+node.name+" exact native Terraformer path");return writer.toByteArray();
    }
    public static void growStockSapling(net.minecraft.src.Block ignored,World world,int x,int y,int z,Random random){
        if(world==null||world.isClientSide)return;
        var pos=new TilePos(x,y,z);var sapling=world.getBlockType(pos);
        if(sapling!=Blocks.SAPLING_OAK&&sapling!=Blocks.SAPLING_PINE&&sapling!=Blocks.SAPLING_BIRCH)return;
        if(sapling.getLogic() instanceof BlockLogicSaplingBase logic)logic.growTree(world,pos,random);


    }
    public static void clearCurrentSlot(net.minecraft.src.InventoryPlayer inventory){
        if(inventory==null||inventory.player==null)return;
        inventory.syncFromCore();var core=inventory.player.inventory;int slot=inventory.currentItem;
        if(core==null||slot<0||slot>=core.mainInventory.length)return;
        core.setItem(slot,null);inventory.syncFromCore();
    }
}
