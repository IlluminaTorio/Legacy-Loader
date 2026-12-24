package com.legacybridge;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.WeakHashMap;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.src.InventoryPlayer;

                                                                              
                                                                             
                                                                              
                                                                                  
public final class LegacyInventoryWatchCompat {
    private static boolean resolved, warned;
    private static Method created, change, selection, drop, armorTotal, armorDefault, armorDamaged;
    private static final WeakHashMap<Player,State> states=new WeakHashMap<>();
    private record Stamp(Item item,int count,int meta) {}
    private record State(int selected,Stamp[] stacks) {}
    private LegacyInventoryWatchCompat() {}
    public static boolean enabled() {
        if(!resolved) {
            var cl=LegacyClassLoader.sharedOrNull();
            if(cl==null)return false;
            resolved=true;
            try {
                var c=Class.forName("InventoryWatch",false,cl);
                created=c.getMethod("onInventoryCreated",InventoryPlayer.class,Player.class);
                change=c.getMethod("onInventoryChange",InventoryPlayer.class);
                selection=c.getMethod("onCurrentItemChange",InventoryPlayer.class);
                drop=c.getMethod("dropAllItems",InventoryPlayer.class);
                armorTotal=c.getMethod("getTotalArmourValue",InventoryPlayer.class);
                armorDefault=c.getMethod("getDefaultArmourValue",InventoryPlayer.class);
                armorDamaged=c.getMethod("onArmourDamaged",InventoryPlayer.class,int.class);
                Logger.info("[inventorywatch] original API callbacks connected");
            } catch(ClassNotFoundException absent) { } catch(ReflectiveOperationException|LinkageError bad) {
                Logger.warn("[inventorywatch] unsupported API: "+bad);
                created=change=selection=drop=armorTotal=armorDefault=armorDamaged=null;
            }
        }
        return change!=null;
    }
                                                                          
                                                                            
                                                                          
                                                                          
    public static void beforeNativeDrop(Player player){
        if(player==null||!enabled()||drop==null)return;
        var inv=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(player);
        if(inv==null)return;
        inv.syncFromCore();
        try{drop.invoke(null,inv);}
        catch(ReflectiveOperationException|LinkageError e){Logger.warn("[inventorywatch] real drop callback "+e);}
        finally{inv.syncFromCore();}
    }
                                                                           
                                                                          
                                                                              
                                                                            
                                                        
    public static Float legacyProtection(Player p,net.minecraft.core.util.helper.DamageType type){
        if(p==null||type==null||!LegacyBuiltinArmor.damageType(type)||!enabled()||armorTotal==null)return null;
        InventoryPlayer inv=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
        if(inv==null)return null;
        try{
            inv.syncFromCore();
            Integer total=(Integer)armorTotal.invoke(null,inv);
            if(total==null)return null;
            int delta=total-((Number)armorDefault.invoke(null,inv)).intValue();
            int points=0,remaining=0,max=0;
            float nominal=0;boolean balanced=false;
            for(var stack:p.inventory.armorInventory){
                if(stack==null||!(stack.getItem() instanceof net.minecraft.src.ItemArmor old))continue;
                int m=stack.getMaxDamage();points+=old.damageReduceAmount;max+=m;remaining+=Math.max(0,m-stack.getMetadata());
                var profile=LegacyBuiltinArmor.profile(old);
                var manual=LegacyArmorBridge.patchedStatsFor(LegacyArmorBridge.owningModId(old),old);
                if(profile!=null&&manual==null){nominal+=profile.value(type);balanced=true;}
                else if(manual!=null&&old.getArmorMaterial()!=null)nominal+=manual.pctFor(LegacyArmorBridge.damageTypeName(type))*old.getArmorMaterial().getProtection(type);
                else nominal+=old.damageReduceAmount/25f;
            }
            int base=max==0?0:(points-1)*remaining/max+1;
            if(balanced&&points>0)return Math.max(0,nominal*(base+delta)/points);
            return Math.max(0,Math.min(.8f,(base+delta)/25f));
        }catch(ReflectiveOperationException|LinkageError bad){if(!warned){warned=true;Logger.warn("[inventorywatch] original armor calculation "+bad);}return null;}
    }
                                                                        
                                                                      
    public static void onNativeArmourDamaged(Player p,int amount){
        if(p==null||amount<=0||!enabled()||armorDamaged==null)return;
        var inv=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
        if(inv==null)return;
        inv.syncFromCore();
        try{armorDamaged.invoke(null,inv,amount);}
        catch(ReflectiveOperationException|LinkageError bad){if(!warned){warned=true;Logger.warn("[inventorywatch] original armour damage "+bad);}}
        finally{inv.syncFromCore();}
    }
    private static State state(InventoryPlayer inv) {
        var core=inv.core();
        Stamp[] stamps=new Stamp[core.mainInventory.length+core.armorInventory.length];int i=0;
        for(var s:core.mainInventory)stamps[i++]=stamp(s);
        for(var s:core.armorInventory)stamps[i++]=stamp(s);
        return new State(core.getCurrentSlot(),stamps);
    }
    private static Stamp stamp(net.minecraft.core.item.ItemStack s) {
        return s==null||s.stackSize<=0?null:new Stamp(s.getItem(),s.stackSize,s.getMetadata());
    }
    public static void tick(Player p,InventoryPlayer inv) {
        if(p==null||inv==null||inv.core()==null||!enabled())return;
        State next=state(inv), prev=states.get(p);
        try {
            if(prev==null)created.invoke(null,inv,p);
            else {
                if(prev.selected()!=next.selected())selection.invoke(null,inv);
                if(!Arrays.equals(prev.stacks(),next.stacks()))change.invoke(null,inv);
            }
                                                                   
            inv.syncFromCore();
        } catch(ReflectiveOperationException|LinkageError bad) {
            if(!warned){warned=true;Logger.warn("[inventorywatch] callback failed: "+bad.getCause());}
        } finally { states.put(p,state(inv)); }
    }
}
