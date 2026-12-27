package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;





public final class LegacyDirectDropCompat {
    private LegacyDirectDropCompat() {}

    public static boolean emit(net.minecraft.src.Block shim,World world,int x,int y,int z,int meta,float chance) {
        if(shim==null||shim.vanillaStatic)return false;
        var pending=LegacyContentRegistry.blockOf(shim);
        if(pending==null||!pending.registered||pending.btaBlock!=shim.handle())return false;
        if(world.isClientSide)return true;
        var owner=BridgeRuntime.ownerOfClass(shim.getClass().getName());
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try{


            int qty=shim.quantityDropped(world.rand);
            for(int i=0;i<qty;i++){
                if(!(world.rand.nextFloat()<=chance))continue;
                var choice=LegacyDropProvenance.query(()->shim.idDropped(meta,world.rand));
                if(choice.id()<=0)continue;
                int damage=shim.damageDropped(meta);
                ItemStack stack=resolve(pending,choice,meta,damage);
                if(stack==null)continue;


                var old=LegacyCompat.stackOf(stack);
                if(old!=null)shim.dropBlockAsItem_do(world,x,y,z,old);
            }
            return true;
        }finally{if(owner!=null)BridgeRuntime.popOwner();}
    }

    private static ItemStack resolve(LegacyContentRegistry.PendingBlock p,LegacyDropProvenance.Choice c,int meta,int damage) {
        if(c.exact())return c.stack(1,damage);
        int id=c.id();


        if(p.shimBlock instanceof LegacyMoreOresCompat.BankOne){
            var exact=LegacyMoreOresCompat.bankOneDrops(p.shimBlock,meta);
            if(exact!=null&&exact.length==1)return exact[0];
        }
        Object target=LegacyIdMap.blockHandleById(p.modId,id);
        if(target instanceof Block<?> b){
            Item i=Item.getItem(b.id());if(i!=null)return new ItemStack(b,1,damage);
        }
        target=LegacyIdMap.itemById(p.modId,id);
        if(target instanceof net.minecraft.src.Item shim)target=shim.toCore();
        if(target instanceof Item item&&item.id>=0&&item.id<Item.itemsList.length&&Item.itemsList[item.id]==item)
            return new ItemStack(item,1,damage);
        return LegacyCompat.btaStackOf(new net.minecraft.src.ItemStack(id,1,damage));
    }




    public static void spawn(World world,int x,int y,int z,ItemStack stack) {
        if(world.isClientSide||stack==null||stack.stackSize<=0)return;
        float spread=.7F;
        double ox=(double)(world.rand.nextFloat()*spread)+(double)(1F-spread)*.5;
        double oy=(double)(world.rand.nextFloat()*spread)+(double)(1F-spread)*.5;
        double oz=(double)(world.rand.nextFloat()*spread)+(double)(1F-spread)*.5;
        var entity=new EntityItem(world,x+ox,y+oy,z+oz,stack);
        entity.pickupDelay=10;
        world.entityJoinedWorld(entity);
    }
}
