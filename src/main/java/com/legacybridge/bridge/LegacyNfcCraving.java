package com.legacybridge.bridge;
import com.legacybridge.*;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
public final class LegacyNfcCraving {
    private static final String ROOT="net.newfrontiercraft.nfc.";
    private static volatile Hooks hooks;
    private static volatile boolean warned;
    private record Hooks(LegacyModContainer owner,Constructor<?> player,Method bind,Method tick,Method read,Method write,Method manager,Method mastered,Method hardening,Method ready,Constructor<?> inventory,Field inventoryPlayer,Method inspect){}
    public interface Access {Object ll$nfcCraving();void ll$nfcCraving(Object value);Object ll$nfcInventory();void ll$nfcInventory(Object value);}
    private LegacyNfcCraving(){}
    public static boolean active(){return hooks!=null;}
    public static synchronized void register()throws ReflectiveOperationException{
        if(active())return;
        for(var owner:LegacyModManager.loaded())if(owner.active()&&LegacyNfcMaterialCompat.verifiedOwner(owner)){
            var loader=owner.classLoader;var p=Class.forName(ROOT+"mixin.PlayerEntityMixin",false,loader);var i=Class.forName(ROOT+"mixin.PlayerInventoryMixin",false,loader);
            var field=i.getField("field_748");
            hooks=new Hooks(owner,p.getConstructor(),p.getMethod("ll$bindPlayer",Player.class),p.getMethod("craveTicking",CallbackInfo.class),p.getMethod("readCraves",CompoundTag.class,CallbackInfo.class),p.getMethod("writeCraves",CompoundTag.class,CallbackInfo.class),p.getMethod("getCraveManager"),p.getMethod("masteredCheese"),p.getMethod("readyForHardening"),p.getMethod("readyForPortal"),i.getConstructor(),field,i.getMethod("inspectForStrangeTraits",net.minecraft.src.ItemStack.class));
            LegacyNfcCravingMessages.register();
            Logger.info("[NFC] Original per-player craving graph and inventory progression linked");
            return;
        }
    }
    private static boolean authoritative(Object player){return hooks!=null&&player instanceof Player p&&p instanceof Access&&p.world!=null&&!LegacyWorldBridge.isRemote(p.world);}
    private static void warn(Throwable failure){if(!warned){warned=true;Logger.error("[NFC] Original craving callback failed",failure);}}
    public static Object holder(Object value){
        if(!authoritative(value))return null;
        Player p=(Player)value;Access state=(Access)p;
        if(state.ll$nfcCraving()!=null)return state.ll$nfcCraving();
        Hooks h=hooks;BridgeRuntime.pushOwner(h.owner);
        try{
            Object instance=h.player.newInstance();h.bind.invoke(instance,p);h.tick.invoke(instance,(Object)null);
            if(h.manager.invoke(instance)==null)throw new IllegalStateException("Original NFC craving graph did not initialize");
            state.ll$nfcCraving(instance);return instance;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){warn(failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
    public static boolean has(Object value){return holder(value)!=null;}
    public static void tick(Player p){if(!authoritative(p))return;Object existing=((Access)p).ll$nfcCraving();if(existing==null){holder(p);return;}invoke(hooks.tick,existing,(Object)null);}
    public static void read(Player p,CompoundTag nbt){if(!authoritative(p))return;Object instance=holder(p);if(instance!=null)invoke(hooks.read,instance,nbt,null);}
    public static void write(Player p,CompoundTag nbt){if(!authoritative(p))return;Object instance=((Access)p).ll$nfcCraving();if(instance!=null)invoke(hooks.write,instance,nbt,null);}
    private static Object invoke(Method method,Object receiver,Object... args){
        BridgeRuntime.pushOwner(hooks.owner);try{return method.invoke(receiver,args);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){warn(failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
    public static boolean mastered(Player p){Object instance=holder(p);return instance!=null&&Boolean.TRUE.equals(invoke(hooks.mastered,instance));}
    public static boolean readyForHardening(Player p){Object instance=holder(p);return instance!=null&&Boolean.TRUE.equals(invoke(hooks.hardening,instance));}
    public static boolean readyForPortal(Player p){Object instance=holder(p);return instance!=null&&Boolean.TRUE.equals(invoke(hooks.ready,instance));}
    private static boolean source(ItemStack stack){return stack!=null&&stack.getItem()!=null&&stack.getItem().namespaceID!=null&&"nfc".equals(stack.getItem().namespaceID.namespace());}
    private static boolean restricted(ItemStack stack){if(!source(stack))return false;String name=stack.getItem().namespaceID.toString();return name.equals("nfc:item/blue_cheese")||name.equals("nfc:item/purple_cheese");}
    public static boolean mayPlace(Player p,ItemStack stack){return !authoritative(p)||!restricted(stack)||mastered(p);}
    public static boolean inspect(Player p,ItemStack stack){
        if(!authoritative(p)||!source(stack))return true;
        Object state=holder(p);if(state==null)return !restricted(stack);
        Access access=(Access)p;Hooks h=hooks;Object inventory=access.ll$nfcInventory();
        if(inventory==null){try{inventory=h.inventory.newInstance();h.inventoryPlayer.set(inventory,p);access.ll$nfcInventory(inventory);}
            catch(ReflectiveOperationException|RuntimeException|LinkageError failure){warn(failure);return !restricted(stack);}}
        if(stack.stackSize<=0)return true;
        Object result=invoke(h.inspect,inventory,net.minecraft.src.ItemStack.of(stack));
        return result instanceof Boolean b?b:!restricted(stack);
    }
}
