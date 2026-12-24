package com.legacybridge;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

                                                                           
                                                                         
                                                                            
                                                                                 
public final class LegacyMoreOresLavaCompat {
    private record Ore(Block<?> block,Item refined,boolean volatileMatter){}
    private static volatile Set<Object> lava=Set.of();
    private static volatile Map<Object,Ore> ores=Map.of();
    private LegacyMoreOresLavaCompat(){}
    static void prepare(Class<?> mod,String owner)throws ReflectiveOperationException{
        var picks=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
        var targets=new IdentityHashMap<Object,Ore>();
        for(String field:new String[]{"lpwo","lpst","lpir","lpgo","lpdi","lpco","lpti","lpbr","lpna"}){
            var p=LegacyContentRegistry.itemOf(mod.getField(field).get(null));
            if(p!=null&&p.registered&&owner.equals(p.modId)&&p.btaItem instanceof Item)picks.add(p.btaItem);
        }
        for(var field:Map.of("silv","silb","tita","titb").entrySet()){
            var block=LegacyContentRegistry.blockOf(mod.getField(field.getKey()).get(null));
            var refined=LegacyContentRegistry.itemOf(mod.getField(field.getValue()).get(null));
            if(block==null||refined==null||!block.registered||!refined.registered||
                !owner.equals(block.modId)||!owner.equals(refined.modId)||
                !(block.btaBlock instanceof Block<?> b)||!(refined.btaItem instanceof Item item))continue;
                                                                                           
            targets.put(block.shimBlock,new Ore(b,item,false));
        }
                                                                        
                                                                            
        for(String field:new String[]{"lsto","uura","vola"}){
            var block=LegacyContentRegistry.blockOf(mod.getField(field).get(null));
            if(block!=null&&block.registered&&owner.equals(block.modId)&&block.btaBlock instanceof Block<?> b)
                targets.put(block.shimBlock,new Ore(b,null,field.equals("vola")));
        }
        lava=picks;ores=targets;
        Logger.info("[MoreOres] per-player original Lava Pickaxes="+picks.size()+"/9 ore types="+targets.size()+"/2");
    }
                                                                         
                                                                      
                                                                        
                                                                            
    public static ItemStack[] stockDrops(BlockLogic logic,World world,EnumDropCause cause){
        var ore=ores.get(logic);
        if(ore==null)return null;
        if(cause!=EnumDropCause.PROPER_TOOL&&cause!=EnumDropCause.SILK_TOUCH&&cause!=EnumDropCause.EXPLOSION)return null;
        if(cause==EnumDropCause.SILK_TOUCH)return new ItemStack[]{new ItemStack(ore.block(),1,0)};
        int roll=world.rand.nextInt(10);
        if(ore.volatileMatter()){
                                                                     
                                                                        
            int id=switch(roll){case 0->280;case 1,3->3;case 2,4->263;case 5,6->265;case 7->266;case 8->264;default->-1;};
            Object item=id==-1?ore.block().asItem():id==3?net.minecraft.core.block.Blocks.DIRT.asItem():VanillaItems.byLegacyId(id);
            if(item instanceof Item nativeItem)return new ItemStack[]{new ItemStack(nativeItem,1,0)};
            return null;
        }
        return new ItemStack[]{new ItemStack(ore.block(),1,0)};
    }
                                                                          
                                                                              
    public static ItemStack[] drops(BlockLogic logic,World world,EnumDropCause cause,Player player){
        if(player==null||cause!=EnumDropCause.PROPER_TOOL)return null;
        var ore=ores.get(logic);
        if(ore==null||ore.refined()==null)return null;
        var held=player.getCurrentEquippedItem();
        if(held==null||!lava.contains(held.getItem()))return null;
                                                                            
        return new ItemStack[]{world.rand.nextInt(10)<=4
            ?new ItemStack(ore.refined(),1,0):new ItemStack(ore.block(),1,0)};
    }
}
