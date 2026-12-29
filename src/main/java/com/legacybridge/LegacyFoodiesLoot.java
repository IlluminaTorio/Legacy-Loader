package com.legacybridge;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.*;
import net.minecraft.core.entity.monster.MobZombiePig;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.lang.ref.*;
import java.lang.reflect.*;
import java.util.*;




public final class LegacyFoodiesLoot {
    private static final String SHA="7ced09626d41c50af79fc46f552d2962d5da77a66b0b184aa98ddb934ca3a330";
    private static final String P="io.github.sayuzaur.foodies.mixin.";
    private record Source(LegacyModContainer owner,Method living,Method sheep,Method squid,Object bush,Method bushDrop,Item mystery){}
    private static volatile Source source;
    private static volatile ClassLoader rejected;
    private static final ReferenceQueue<Mob> queue=new ReferenceQueue<>();
    private static final Map<Key,Random> independent=new HashMap<>();
    private static final class Key extends WeakReference<Mob>{
        final int hash;Key(Mob m,ReferenceQueue<Mob> q){super(m,q);hash=System.identityHashCode(m);}
        @Override public int hashCode(){return hash;}
        @Override public boolean equals(Object other){if(this==other)return true;return other instanceof Key k&&get()!=null&&get()==k.get();}
    }
    private LegacyFoodiesLoot(){}


    public static synchronized Random random(Mob mob){
        Reference<? extends Mob> stale;while((stale=queue.poll())!=null)independent.remove(stale);
        var key=new Key(mob,queue);return independent.computeIfAbsent(key,unused->new Random());
    }
    private static synchronized void discardRandom(Mob mob){independent.remove(new Key(mob,null));}
    public static synchronized void release(ClassLoader loader){
        if(source!=null&&source.owner.classLoader==loader)source=null;
        if(rejected==loader)rejected=null;
    }
    private static Method callback(LegacyModContainer owner,String simple)throws Exception{
        Class<?> c=Class.forName(P+simple,true,owner.classLoader);
        Method m=c.getMethod("lb$nativeDropItems",Mob.class,CallbackInfo.class);
        if(!Modifier.isStatic(m.getModifiers())||m.getReturnType()!=void.class)throw new IllegalStateException("Unexpected original Foodies loot bridge "+simple);return m;
    }
    private static synchronized Source load(){
        if(source!=null&&source.owner.active())return source;
        for(var c:LegacyModManager.loaded())if(c.active()&&"foodies".equals(c.id)&&c.classLoader!=rejected){
            try{
                if(c.jar==null||c.jar.length()!=594173L||!SHA.equals(LegacyArchiveCache.fingerprint(c.jar.toPath()))){rejected=c.classLoader;continue;}
                var living=callback(c,"LivingEntityMixin");var sheep=callback(c,"SheepEntityMixin");var squid=callback(c,"SquidEntityMixin");
                var bushClass=Class.forName(P+"DeadBushBlockMixin",true,c.classLoader);
                var bdrop=bushClass.getDeclaredMethod("getDroppedItemId",int.class,Random.class,CallbackInfoReturnable.class);bdrop.setAccessible(true);
                var listener=Class.forName("io.github.sayuzaur.foodies.events.init.ItemListener",true,c.classLoader);var mysterySource=listener.getField("MYSTERY_SEEDS").get(null);
                var pending=LegacyContentRegistry.itemOf(mysterySource);if(pending==null||!pending.registered||!c.id.equals(pending.modId)||!(pending.btaItem instanceof Item mystery))throw new IllegalStateException("Original mystery seed not physically registered");
                source=new Source(c,living,sheep,squid,bushClass.getConstructor().newInstance(),bdrop,mystery);
                Logger.info("[stationapi] Exact original Foodies mob/deadbush loot callbacks active");return source;
            }catch(Exception|LinkageError failure){rejected=c.classLoader;Logger.warn("[stationapi] Original Foodies loot unavailable: "+failure);}
        }
        return null;
    }
    public static boolean drop(Mob mob){
        if(mob==null||mob.world==null||mob.world.isClientSide)return false;
        Class<?> type=mob.getClass();if(type!=MobCow.class&&type!=MobChicken.class&&type!=MobZombiePig.class&&type!=MobSheep.class&&type!=MobSquid.class)return false;


        if(type==MobChicken.class&&LegacyBRHFoodCompat.hasChickenDrops())return false;
        Source s=load();if(s==null)return false;var ci=new CallbackInfo("foodies:original_mob_drop",true);
        Method m=type==MobSheep.class?s.sheep:type==MobSquid.class?s.squid:s.living;BridgeRuntime.pushOwner(s.owner);
        try{m.invoke(null,mob,ci);return ci.isCancelled();}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[stationapi] Exact original Foodies mob drop failed: "+(failure.getCause()==null?failure:failure.getCause()));


            return true;
        }finally{BridgeRuntime.popOwner();discardRandom(mob);}
    }
    public static ItemStack[] deadBush(BlockLogic logic,World world,EnumDropCause cause,int meta){
        if(logic==null||logic.id()!=Blocks.DEADBUSH.id()||world==null||cause==EnumDropCause.SILK_TOUCH||cause==EnumDropCause.PICK_BLOCK)return null;
        Source s=load();if(s==null)return null;var ci=new CallbackInfoReturnable<Integer>("foodies:original_deadbush",true,-1);
        BridgeRuntime.pushOwner(s.owner);
        try{
            s.bushDrop.invoke(s.bush,meta,world.rand,ci);if(!ci.isCancelled())return null;
            int id=ci.getReturnValue();if(id<0)return new ItemStack[0];
            var resolved=LegacyIdMap.itemById(s.owner.id,id);


            if(resolved!=s.mystery){var view=new net.minecraft.src.ItemStack(id,1,0).toCore();if(view==null||view.getItem()!=s.mystery)throw new IllegalStateException("Original mystery seed numeric ID not owned");}
            return new ItemStack[]{new ItemStack(s.mystery,1,0)};
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original deadbush loot failed: "+(failure.getCause()==null?failure:failure.getCause()));return null;}
        finally{BridgeRuntime.popOwner();}
    }
}
