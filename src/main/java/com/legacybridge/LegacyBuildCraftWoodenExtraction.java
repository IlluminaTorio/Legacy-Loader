package com.legacybridge;

import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.entity.TileEntityChest;
import java.util.Objects;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyBuildCraftWoodenExtraction {
    private LegacyBuildCraftWoodenExtraction(){}
    private static final String SELF="com/legacybridge/LegacyBuildCraftWoodenExtraction";
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";

    private static TileEntityChest chest(IInventory inventory){
        if(!(inventory instanceof TileEntity t)||t.worldObj==null||t.tilePos==null||
                !t.getClass().getName().equals("com.legacybridge.bridge.LegacyBuildCraftPipeCompat$Chest"))return null;
        var world=t.worldObj;var pos=t.tilePos;
        var actual=world.getTileEntity(pos);
        return actual instanceof TileEntityChest c&&c.worldObj==world&&c.tilePos.equals(pos)&&
                world.getBlockType(pos).getLogic() instanceof BlockLogicChest?c:null;
    }
    private static boolean tagged(net.minecraft.core.item.ItemStack s){
        return s.getData()!=null&&!s.getData().getValues().isEmpty();
    }
    private static boolean same(net.minecraft.core.item.ItemStack a,net.minecraft.core.item.ItemStack b){
        return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&a.stackSize==b.stackSize&&
                (!tagged(a)&&!tagged(b)||tagged(a)&&tagged(b)&&Objects.equals(a.getData().getValue(),b.getData().getValue()));
    }
    private static ItemStack exact(TileEntityChest chest,int slot){
        if(chest==null||slot<0||slot>=chest.getContainerSize())return null;
        var core=chest.getItem(slot);if(core==null||core.stackSize<=0)return null;


        var view=ItemStack.of(core.copy());
        if(view==null||!same(core,view.toCore()))return null;
        int id=view.itemID;
        boolean contested=LegacyIdMap.itemIdConflicted(id)||(id>0&&id<256&&LegacyIdMap.blockIdConflicted(id));
        boolean stockVariant=LegacyVanillaVariants.itemFamily(core.getItem())>0&&view.getItemDamage()!=core.getMetadata();
        return contested||stockVariant||tagged(core)?view:null;
    }
    public static ItemStack read(IInventory inventory,int slot){
        var exact=exact(chest(inventory),slot);
        return exact!=null?exact:inventory.getStackInSlot(slot);
    }
    public static ItemStack extract(IInventory inventory,int slot,int amount){
        var chest=chest(inventory);var exact=exact(chest,slot);
        if(exact==null)return inventory.decrStackSize(slot,amount);


        if(amount<=0)return null;
        var removed=chest.removeItem(slot,Math.min(amount,exact.stackSize));
        if(removed==null)return null;
        chest.setChanged();
        return ItemStack.of(removed);
    }




    static void patchVerified(ClassNode c){
        if(!c.name.equals("buildcraft/transport/TileWoodenPipe"))throw new IllegalArgumentException(c.name);
        int reads=0,extracts=0;
        for(var m:c.methods)if(m.name.equals("checkExtractGeneric")&&m.desc.equals("(Llw;ZLbuildcraft/api/Orientations;)Liz;"))
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEINTERFACE&&call.owner.equals("lw")){
                if(call.name.equals("f_")&&call.desc.equals("(I)Liz;")){
                    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"read","("+INV+"I)"+STACK,false));reads++;
                }else if(call.name.equals("a")&&call.desc.equals("(II)Liz;")){
                    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"extract","("+INV+"II)"+STACK,false));extracts++;
                }
            }
        if(reads!=3||extracts!=1)throw new IllegalStateException("Exact BuildCraft WoodenPipe extraction callback mismatch "+reads+"/"+extracts);
        Logger.info("[BuildCraft] exact original TileWoodenPipe physical native chest withdrawal");
    }
}
