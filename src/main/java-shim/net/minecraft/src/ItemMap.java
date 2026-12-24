package net.minecraft.src;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Items;
import net.minecraft.core.world.World;

   
                                                                          
                                                                         
                                                                      
                                                                               
   
public class ItemMap extends Item {
    public ItemMap(int id){super(id,1);setMaxStackSize(1);setHasSubtypes(true);setItemName("map");}
    @Override public ItemStack onItemRightClick(ItemStack stack,World world,Player player){
        var actual=stack==null?null:stack.toCore();
        if(actual==null||actual.getItem()!=Items.MAP)return stack;
        return ItemStack.of(Items.MAP.onUse(actual,world,player));
    }
    @Override public void onUpdate(ItemStack stack,World world,Entity entity,int slot,boolean held){
        var actual=stack==null?null:stack.toCore();
        if(actual!=null&&actual.getItem()==Items.MAP)Items.MAP.inventoryTick(actual,world,entity,slot,held);
    }
}
