package com.legacybridge;

import com.mojang.nbt.tags.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.InventoryPlayer;
import net.minecraft.src.ItemStack;
import com.legacybridge.bridge.LegacyEngineBridge;
import java.lang.reflect.*;

                                                                             
                                                                         
public final class LegacyAether101State {
    private LegacyAether101State(){}
    private record Held(ItemStack[] main,ItemStack[] armor){}
    private static final java.util.Map<Player,Held> heldAfterDeath=new java.util.WeakHashMap<>();
    private static ItemStack[] copyArray(ItemStack[] source){
        if(source==null)return null;ItemStack[] copy=new ItemStack[source.length];
        for(int n=0;n<source.length;n++)copy[n]=ItemStack.copyItemStack(source[n]);
        return copy;
    }
    private static ItemStack[] originalSaved(InventoryPlayer inventory,String name)throws ReflectiveOperationException{
        Field f=inventory.getClass().getDeclaredField(name);f.setAccessible(true);
        return copyArray((ItemStack[])f.get(null));
    }
    private static synchronized void rememberOldKeepDeath(Player p,InventoryPlayer inventory)throws ReflectiveOperationException{
        ItemStack[] main=originalSaved(inventory,"oldMainInventory"),armor=originalSaved(inventory,"oldArmorInventory");
        if(main==null||main.length!=36||armor==null||armor.length!=12)throw new IllegalStateException("Original old keep-items arrays invalid");
        heldAfterDeath.put(p,new Held(main,armor));
        Logger.info("[Aether101 KeepItems] captured exact original death arrays for "+p.uuid);
    }
                                                                          
                                                                         
                                                                      
    public static synchronized void afterNativeRespawn(Player previous,Player current){
        if(previous==null||current==null||previous==current||!current.isAlive()||
                !previous.uuid.equals(current.uuid)||!(current instanceof Access next))return;
        Held h=heldAfterDeath.get(previous);if(h==null)return;
        InventoryPlayer inv=next.lb$aetherInventory();
        if(inv==null||inv.armorInventory.length!=12)return;
        inv.syncFromCore();
        for(int n=0;n<36;n++)inv.setInventorySlotContents(n,ItemStack.copyItemStack(h.main()[n]));
        for(int n=0;n<12;n++)inv.setInventorySlotContents(36+n,ItemStack.copyItemStack(h.armor()[n]));
        inv.syncFromCore();
        clearConsumedKeepItems(inv);
        heldAfterDeath.remove(previous);
        Logger.info("[Aether101 KeepItems] delivered actual original arrays once after native respawn for "+current.uuid);
    }

    public interface Access {
        InventoryPlayer lb$aetherInventory();
        void lb$aetherInventory(InventoryPlayer inventory);
        int lb$aetherMaxHealth();
        void lb$aetherMaxHealth(int health);
    }
    public static void attach(Player p, InventoryPlayer inventory) {
        if(!(p instanceof Access a)) throw new IllegalStateException("Aether 1.01 player subclass missing");
        if(inventory.armorInventory.length!=12) throw new IllegalStateException("Original Aether inventory does not expose twelve slots");
        a.lb$aetherInventory(inventory);                                                        
        LegacyEngineBridge.registerLegacyInventory(p,inventory);
        inventory.syncFromCore();
    }
    public static void write(Player p, CompoundTag tag) {
        if(!(p instanceof Access a) || a.lb$aetherInventory()==null)return;
        InventoryPlayer i=a.lb$aetherInventory();
        i.syncFromCore();
        ListTag extra=new ListTag();
        for(int n=4;n<i.armorInventory.length;n++){
            ItemStack stack=i.armorInventory[n]; if(stack==null||stack.stackSize<=0)continue;
            CompoundTag e=new CompoundTag(); e.putByte("Slot",(byte)n); stack.writeToNBT(e); extra.addTag(e);
        }
        tag.putInt("LegacyAether101MaxHealth",a.lb$aetherMaxHealth());
        tag.putList("LegacyAether101Accessories",extra);
    }
    public static void read(Player p, CompoundTag tag) {
        if(!(p instanceof Access a) || a.lb$aetherInventory()==null)return;
        if(!tag.containsKey("LegacyAether101MaxHealth")&&!tag.containsKey("LegacyAether101Accessories"))return;
        a.lb$aetherMaxHealth(Math.max(20,Math.min(40,tag.getIntegerOrDefault("LegacyAether101MaxHealth",20))));
        InventoryPlayer inv=a.lb$aetherInventory();
        java.util.Arrays.fill(inv.armorInventory,4,inv.armorInventory.length,null);
        if(tag.containsKey("LegacyAether101Accessories")) {
            ListTag list=tag.getList("LegacyAether101Accessories");
            for(int j=0;j<list.tagCount();j++){
                if(!(list.tagAt(j) instanceof CompoundTag e))continue;
                int n=e.getByte("Slot")&255;
                if(n<4||n>=inv.armorInventory.length)continue;
                ItemStack stack=new ItemStack(e.getShort("id"),e.getShort("Count"),e.getShort("Damage"));
                if(stack.stackSize>0&&stack.toCore()!=null)inv.armorInventory[n]=stack;
            }
        }
        inv.syncFromCore();
    }
                                                                              
                                                                           
                                                                           
                                                                                  
    public static void beforeDeath(Player p) {
        if(!(p instanceof Access a)||a.lb$aetherInventory()==null)return;
        InventoryPlayer i=a.lb$aetherInventory();
        i.syncFromCore();
        try {
            Method keep=i.getClass().getDeclaredMethod("dropAllItems");
            keep.invoke(i); rememberOldKeepDeath(p,i); i.syncFromCore(); return;
        } catch(NoSuchMethodException absent) {                            }
        catch(ReflectiveOperationException error){throw new IllegalStateException("Original Aether keep-items callback failed",error);}
        for(int n=4;n<i.armorInventory.length;n++) {
            ItemStack stack=i.armorInventory[n]; if(stack==null)continue;
            net.minecraft.core.item.ItemStack nativeStack=stack.toCore();
            if(nativeStack!=null && nativeStack.stackSize>0) p.dropPlayerItem(nativeStack);
            i.armorInventory[n]=null;
        }
    }
    public static void copyDuringRespawn(Player previous, Player current){
        if(previous==current || previous.world!=current.world || !(previous instanceof Access old) || !(current instanceof Access next))return;
                                                                                     
        next.lb$aetherMaxHealth(old.lb$aetherMaxHealth());
    }
    public static float strength(Player p,net.minecraft.core.block.Block<?> nativeBlock,float fallback) {
        net.minecraft.src.Block block=net.minecraft.src.Block.shimOf(nativeBlock);
        if(block==null)return fallback;
        try{return ((Number)p.getClass().getMethod("getCurrentPlayerStrVsBlock",net.minecraft.src.Block.class).invoke(p,block)).floatValue();}
        catch(ReflectiveOperationException t){throw new IllegalStateException("Aether 1.01 mining strength callback",t);}
    }
    public static float protection(Player p,net.minecraft.core.util.helper.DamageType damageType,float fallback) {
        if(!(p instanceof Access a)||a.lb$aetherInventory()==null||damageType==null||!LegacyBuiltinArmor.damageType(damageType))return fallback;
        try{
            InventoryPlayer inv=a.lb$aetherInventory();
            inv.syncFromCore();
                                                                           
                                                                         
                                                                             
                                                                             
                                                                        
            ClassLoader loader=inv.getClass().getClassLoader();
            Class<?> items=Class.forName("AetherItems",false,loader);
            Class<?> accessory=Class.forName("ItemMoreArmor",false,loader);
            java.util.Set<Object> inverse=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for(String name:new String[]{"ZaniteHelmet","ZaniteChestplate","ZaniteLeggings","ZaniteBoots","ZaniteGlove"})
                inverse.add(items.getField(name).get(null));
            int points=0,remaining=0,max=0;
            float nativeProtection=0,nominal=0;boolean balanced=false;
            for(int n=0;n<inv.armorInventory.length;n++){
                ItemStack stack=inv.armorInventory[n];if(stack==null)continue;
                net.minecraft.core.item.ItemStack core=stack.toCore();
                if(core==null)continue;
                net.minecraft.core.item.Item item=core.getItem();
                int value;
                if(item instanceof net.minecraft.src.ItemArmor original)value=original.damageReduceAmount;
                else if(accessory.isInstance(item))value=accessory.getField("damageReduceAmount").getInt(item);
                else {
                    if(n<4&&item instanceof net.minecraft.core.item.IArmorItem armour&&armour.getArmorMaterial()!=null)
                        nativeProtection+=armour.getArmorMaterial().getProtection(damageType)*armour.getArmorPieceProtectionPercentage();
                    continue;
                }
                int durability=stack.getMaxDamage(),wear=stack.getItemDamage();
                var profile=LegacyBuiltinArmor.profile(item);
                var manual=LegacyArmorBridge.patchedStatsFor(LegacyArmorBridge.owningModId(item),item);
                                                                                
                                                                            
                if(profile!=null&&manual==null&&!"aether".equals(profile.owner())){
                    nativeProtection+=LegacyBuiltinArmor.direct(profile,core,damageType,true);continue;
                }
                points+=value;max+=durability;
                remaining+=inverse.contains(item)?wear:durability-wear;
                if(profile!=null&&manual==null){nominal+=profile.value(damageType);balanced=true;}
                else if(manual!=null&&item instanceof net.minecraft.core.item.IArmorItem armour&&armour.getArmorMaterial()!=null)
                    nominal+=manual.pctFor(LegacyArmorBridge.damageTypeName(damageType))*armour.getArmorMaterial().getProtection(damageType);
                else nominal+=value/25f;
            }
            int betaPoints=max==0?0:(points-1)*remaining/max+1;
            if(max==0)return nativeProtection;
            if(balanced&&points>0)return nativeProtection+Math.max(0,nominal*betaPoints/points);
            return Math.min(.95f,nativeProtection+Math.max(0,Math.min(.8f,betaPoints/25f)));
        }catch(ReflectiveOperationException t){throw new IllegalStateException("Aether 1.01 armour protection callback",t);}
    }

    public static void damageArmor(Player p,int amount){
        if(!(p instanceof Access a)||a.lb$aetherInventory()==null||amount<=0)return;
        try{
            a.lb$aetherInventory().getClass().getMethod("damageArmor",int.class).invoke(a.lb$aetherInventory(),amount);
            a.lb$aetherInventory().syncFromCore();
        }catch(ReflectiveOperationException t){throw new IllegalStateException("Aether 1.01 armour wear callback",t);}
    }
    public static void clearConsumedKeepItems(InventoryPlayer inventory) {
        for(String name:new String[]{"oldMainInventory","oldArmorInventory"})try{
            Field f=inventory.getClass().getDeclaredField(name);f.setAccessible(true);f.set(null,null);
        }catch(NoSuchFieldException absent){                   }
        catch(ReflectiveOperationException t){throw new IllegalStateException(t);}
    }
    public static void failUnsafeReplacement(net.minecraft.client.Minecraft game) {
        throw new IllegalStateException("Aether 1.01 did not receive its original native PlayerLocal subclass from the player factory; refusing mid-tick player removal");
    }
}
