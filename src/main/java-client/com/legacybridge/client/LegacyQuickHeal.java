package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.item.ItemStack;

                                                                               
                                                                                  
public final class LegacyQuickHeal {
    public static boolean healLocal(){
        Minecraft m=Minecraft.getMinecraft();
        if(m==null||m.currentWorld==null||m.thePlayer==null||m.isMultiplayerWorld())return false;
        var player=m.thePlayer;
        if(!player.isAlive())return true;
        boolean[] refused=new boolean[36];
                                                                        
                                                                       
                                                                          
                                                                        
        for(int iterations=0;iterations<36*65;iterations++){
            int missing=player.getMaxHealth()-player.getHealth()-player.getTotalHealingRemaining();
            if(missing<=0)return true;
            int slot=-1;
            for(int i=0;i<36;i++){
                if(refused[i])continue;
                ItemStack stack=player.inventory.getItem(i);
                if(stack==null||stack.stackSize<1)continue;
                int heal=stack.getItem() instanceof net.minecraft.core.item.ItemFood food?food.getHealAmount(stack):
                    stack.getItem() instanceof net.minecraft.src.ItemFood legacy?legacy.getHealAmount():0;
                if(heal>0&&(missing>15||heal<=missing)){slot=i;break;}
            }
            if(slot<0)return true;
            ItemStack stack=player.inventory.getItem(slot);int count=stack.stackSize;
            ItemStack result=stack.getItem().onUse(stack,m.currentWorld,player);
            if(result==null||result.stackSize<=0)player.inventory.setItem(slot,null);
            else player.inventory.setItem(slot,result);
            if(result!=null&&result==stack&&result.stackSize>=count)refused[slot]=true;
        }
        return true;
    }
}
