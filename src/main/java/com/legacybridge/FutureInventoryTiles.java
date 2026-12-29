package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class FutureInventoryTiles {
    private FutureInventoryTiles(){}
    public static TileEntity lookup(World world,int x,int y,int z){
        if(world==null)return null;
        var pos=new TilePos(x,y,z);
        if(!com.legacybridge.bridge.LegacyFarChunkAccess.ensure(world,pos,false))return null;
        return adapt(world.getTileEntity(pos));
    }
    public static TileEntity lookupAccess(IBlockAccess access,int x,int y,int z){
        if(access instanceof World w)return lookup(w,x,y,z);
        if(access==null)return null;
        return adapt(com.legacybridge.bridge.LegacyNativeTileAccess.getNativeViaAccess(access,x,y,z));
    }
    static boolean isNativeView(TileEntity tile){return tile instanceof NativeInventory;}
    static TileEntity adapt(net.minecraft.core.block.entity.TileEntity tile){
        if(tile instanceof TileEntity legacy)return legacy;
        if(tile instanceof Container inventory)return new NativeInventory(tile,inventory);
        return null;
    }
    private static final class NativeInventory extends TileEntity implements IInventory{
        private final Container inv;
        NativeInventory(net.minecraft.core.block.entity.TileEntity tile,Container inventory){inv=inventory;worldObj=tile.worldObj;tilePos=tile.tilePos;}
        public int getSizeInventory(){return inv.getContainerSize();}
        public ItemStack getStackInSlot(int slot){return ItemStack.ofLiveInventory(inv.getItem(slot),inv::setChanged);}
        public ItemStack decrStackSize(int slot,int amount){return amount>0?ItemStack.of(inv.removeItem(slot,amount)):null;}
        public void setInventorySlotContents(int slot,ItemStack stack){
            if(stack==null){inv.setItem(slot,null);return;}
            var actual=stack.toCore();
            if(actual!=null)inv.setItem(slot,actual);
        }
        public String getInvName(){return inv.getNameTranslationKey();}
        public int getInventoryStackLimit(){return inv.getMaxStackSize();}
        public void onInventoryChanged(){inv.setChanged();}
        public boolean isUseableByPlayer(Player p){return p!=null&&inv.stillValid(p);}
        public boolean canInteractWith(Player p){return isUseableByPlayer(p);}
    }
    private static final String WORLD="net/minecraft/core/world/World", ACCESS="net/minecraft/src/IBlockAccess", SHIM="net/minecraft/src/TileEntity";
    public static byte[] remap(byte[] mapped){
        var reader=new ClassReader(mapped);var node=new ClassNode();reader.accept(node,0);boolean changed=false;
        for(var m:node.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c && c.name.equals("getBlockTileEntity")){
            boolean world=c.owner.equals(WORLD)&&c.desc.equals("(III)L"+SHIM+";");
            boolean bridge=c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.desc.equals("(L"+WORLD+";III)L"+SHIM+";");
            boolean access=c.owner.equals(ACCESS)&&c.desc.equals("(III)L"+SHIM+";");
            if(!world&&!bridge&&!access)continue;
            c.owner="com/legacybridge/FutureInventoryTiles";c.name=access?"lookupAccess":"lookup";c.desc="(L"+(access?ACCESS:WORLD)+";III)L"+SHIM+";";c.setOpcode(Opcodes.INVOKESTATIC);c.itf=false;changed=true;
        }
        if(!changed)return mapped;ClassWriter out=new ClassWriter(reader,0);node.accept(out);return out.toByteArray();
    }
}
