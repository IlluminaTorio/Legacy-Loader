package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;

                                                                        
                                                                            
public final class LegacySkillsState {
    private LegacySkillsState(){}
    public interface Access{
        Object lb$skillInventory();
        void lb$skills(Object inventory,Object slots);
        void lb$skillRestore(int amount);
    }
    private static Object sourceMod(){
        var owner=BridgeRuntime.ownerOfClass("mod_Skills");
        if(owner==null)return null;
        for(Object mod:owner.baseMods)if(mod.getClass().getName().equals("mod_Skills"))return mod;
        return null;
    }
    public static void initialize(Player p){
        if(!(p instanceof Access a)||a.lb$skillInventory()!=null)return;
        Object mod=sourceMod();if(mod==null)return;
        var owner=BridgeRuntime.ownerOfClass("mod_Skills");BridgeRuntime.pushOwner(owner);
        try{
            var loader=mod.getClass().getClassLoader();
            var inv=Class.forName("skillsMod.InventorySkills",true,loader);
            var menu=Class.forName("skillsMod.ContainerSkills",true,loader);
            mod.getClass().getMethod("setCurrentWorld",World.class).invoke(mod,p.world);
            Object inventory=inv.getConstructor(Player.class).newInstance(p);
            Object slots=menu.getConstructor(inv).newInstance(inventory);
            a.lb$skills(inventory,slots);
            Logger.info("[skills] attached 80 original skill slots to "+p.uuid);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Skills player inventory",e);}
        finally{BridgeRuntime.popOwner();}
    }
    public static void tick(Player p){
        initialize(p);
        if(p instanceof Access a&&a.lb$skillInventory()!=null&&p.tickCount%20==0){
            int d=p.world.getDifficulty().ordinal();
            if(d<=2)a.lb$skillRestore(3-d);
        }
    }
    public static void write(Player p,CompoundTag tag){
        if(!(p instanceof Access a)||a.lb$skillInventory()==null)return;
        Object inventory=a.lb$skillInventory();
        try{ListTag list=(ListTag)inventory.getClass().getMethod("writeToNBT",ListTag.class).invoke(inventory,new ListTag());tag.putList("Skill Inventory",list);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Skills save",e);}
    }
    public static void read(Player p,CompoundTag tag){
        initialize(p);if(!(p instanceof Access a)||a.lb$skillInventory()==null||!tag.containsKey("Skill Inventory"))return;
        Object inventory=a.lb$skillInventory(),mod=sourceMod();
        try{inventory.getClass().getMethod("readFromNBT",ListTag.class).invoke(inventory,tag.getList("Skill Inventory"));if(mod!=null)mod.getClass().getMethod("updateKeyBindingTypes").invoke(mod);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Skills load",e);}
    }
}
