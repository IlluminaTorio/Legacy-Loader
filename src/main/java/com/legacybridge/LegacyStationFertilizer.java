package com.legacybridge;

import com.legacybridge.bridge.LegacyStationContent;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.lang.reflect.Method;
import java.util.Set;





public final class LegacyStationFertilizer {
    private static final String ORIGINAL="7ced09626d41c50af79fc46f552d2962d5da77a66b0b184aa98ddb934ca3a330";
    private static final Set<String> CROPS=Set.of("foodies:carrot_crops","foodies:potato_crops","foodies:onion_crops","foodies:cabbage_crops","foodies:tomato_crops");
    private record Callback(LegacyModContainer owner,Object listener,Method method){}
    private static volatile Callback callback;
    private static volatile ClassLoader rejected;
    private LegacyStationFertilizer(){}
    public static synchronized void release(ClassLoader loader){if(callback!=null&&callback.owner.classLoader==loader)callback=null;if(rejected==loader)rejected=null;}
    private static synchronized Callback callback(LegacyModContainer owner){
        if(callback!=null&&callback.owner==owner)return callback;
        if(rejected==owner.classLoader)return null;
        try{
            if(!ORIGINAL.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()))){rejected=owner.classLoader;return null;}
            Class<?> type=Class.forName("io.github.sayuzaur.foodies.mixin.DyeItemMixin",true,owner.classLoader);
            Method method=type.getDeclaredMethod("useOnBlock",net.minecraft.src.ItemStack.class,Player.class,World.class,int.class,int.class,int.class,int.class,CallbackInfoReturnable.class);
            method.setAccessible(true);return callback=new Callback(owner,type.getConstructor().newInstance(),method);
        }catch(Exception|LinkageError failure){rejected=owner.classLoader;Logger.warn("[stationapi] Original Foodies fertilizer mixin unavailable: "+failure);return null;}
    }
    public static boolean apply(ItemStack stack,World world,Player player,TilePosc pos,Side side){
        if(stack==null||stack.stackSize<1||world==null||player==null||pos==null||side==null)return false;
        Object logic=world.getBlockType(pos).getLogic();if(!(logic instanceof net.minecraft.src.Block b)||!CROPS.contains(LegacyStationContent.namedIdentifier(b)))return false;
        var owner=BridgeRuntime.ownerOfClass(b.getClass().getName());if(owner==null||!owner.active()||!"foodies".equals(owner.id))return false;
        var view=LegacyCompat.stackOf(stack);if(view==null||view.getItemDamage()!=15)return false;
        Callback c=callback(owner);if(c==null)return false;
        var result=new CallbackInfoReturnable<Boolean>("foodies:original_dye_injection",true,false);int before=stack.stackSize;
        BridgeRuntime.pushOwner(owner);
        try{
            c.method.invoke(c.listener,view,player,world,pos.x(),pos.y(),pos.z(),side.id,result);
            if(result.isCancelled()){LegacyCompat.syncBack(view);if(!player.getGamemode().hasItemDrops())stack.stackSize=before;return Boolean.TRUE.equals(result.getReturnValue());}
            return false;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original Foodies fertilizer callback failed: "+(failure.getCause()==null?failure:failure.getCause()));return false;}
        finally{BridgeRuntime.popOwner();}
    }
}
