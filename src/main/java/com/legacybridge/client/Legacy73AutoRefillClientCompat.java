package com.legacybridge.client;

import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.Option;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.OptionFloat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;




public final class Legacy73AutoRefillClientCompat {
    private static Object provider;
    private Legacy73AutoRefillClientCompat(){}
    public static synchronized Object options(Class<?> type){
        if(!type.getName().equals("pitaah.auto_refill.IAutoRefillModOptions")||!type.isInterface())throw new IllegalArgumentException("Auto Refill original options interface required");
        if(provider!=null){if(!type.isInstance(provider))throw new IllegalStateException("Auto Refill option class identity changed");return provider;}
        var entries=new LinkedHashMap<String,Option<?>>();
        entries.put("autoRefillPlaySound",new OptionBoolean("playRefillSound",true));
        entries.put("autoRefillDoRefillOnDrop",new OptionBoolean("useRefillForDropping",true));
        entries.put("autoRefillDoRefillOnTools",new OptionBoolean("useRefillForTools",true));
        entries.put("autoRefillDoRefillOnFood",new OptionBoolean("useRefillForFood",true));
        entries.put("autoRefillDoAnyRefillOnItems",new OptionBoolean("useRefillOnItems",true));
        entries.put("autoRefillDoAnyRefill",new OptionBoolean("useAnyRefill",true));
        entries.put("autoRefillSoundVolume",new OptionFloat("refillSoundVolume",.5f));
        for(var entry:entries.values())if(GameSettings.getOption(entry.id)!=null)throw new IllegalStateException("Auto Refill option key collision: "+entry.id);
        entries.values().forEach(GameSettings::register);
        provider=Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)->{
            var value=entries.get(method.getName());if(value!=null&&method.getParameterCount()==0&&method.getReturnType().isInstance(value))return value;
            return switch(method.getName()){case "equals"->proxy==args[0];case "hashCode"->System.identityHashCode(proxy);case "toString"->"Auto Refill source native options";default->throw new UnsupportedOperationException(method.toString());};
        });
        return provider;
    }
    public static boolean local(Entity e){var mc=Minecraft.getMinecraft();return provider!=null&&e instanceof PlayerLocal p&&mc!=null&&mc.thePlayer==p&&p.world!=null&&p.world==mc.currentWorld&&!p.world.isClientSide;}
    public static boolean held(ItemStack stack,Entity e){return stack!=null&&local(e)&&((Player)e).getHeldItem()==stack;}
    public static boolean canCommit(Player p,World world,ItemStack source,int from,int to){
        if(!local(p)||world!=p.world||source==null||source.stackSize<=0||from==to)return false;
        var slots=p.inventory.mainInventory;if(from<0||to<0||from>=slots.length||to>=slots.length)return false;
        var target=slots[to];return slots[from]==source&&(target==null||target.stackSize<=0);
    }
}
