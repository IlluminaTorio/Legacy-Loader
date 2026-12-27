package com.legacybridge;

import com.mojang.nbt.tags.*;
import java.util.*;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.monster.*;
import net.minecraft.src.DamageSource;
import net.minecraft.src.Potion;
import net.minecraft.src.PotionEffect;





public final class FuturePotions {
    private FuturePotions(){}
    private static final String TAG="ActiveEffects";
    @SuppressWarnings("unchecked")
    private static Map<Integer,PotionEffect> effects(Mob mob,boolean create){
        if(!((Object)mob instanceof LegacyEntityState state))return null;
        Object old=state.lb$legacyAttachment(FuturePotions.class);
        if(old instanceof Map<?,?>)return (Map<Integer,PotionEffect>)old;
        if(!create)return null;
        Map<Integer,PotionEffect> map=new HashMap<>();
        state.lb$setLegacyAttachment(FuturePotions.class,map);
        return map;
    }
    private static void forget(Mob mob){
        if((Object)mob instanceof LegacyEntityState state)state.lb$setLegacyAttachment(FuturePotions.class,null);
    }
    public static boolean undead(Mob mob){

        return mob instanceof MobZombie || mob instanceof MobSkeleton || mob instanceof MobZombiePig || mob instanceof MobGiant;
    }
    public static boolean eligible(Mob mob,PotionEffect e){
        if(e==null||e.id<=0||e.id>=Potion.potionTypes.length||Potion.potionTypes[e.id]==null)return false;
        return !undead(mob)||(e.id!=10&&e.id!=19);
    }
    public static void add(Mob mob,PotionEffect e){
        if(!eligible(mob,e))return;
        Map<Integer,PotionEffect> map=effects(mob,true);if(map==null)return;
        PotionEffect old=map.get(e.id);
        if(old==null)map.put(e.id,e);else old.combine(e);
    }
    public static PotionEffect get(Mob mob,Potion potion){
        Map<Integer,PotionEffect> map=effects(mob,false);
        return map==null||potion==null?null:map.get(potion.id);
    }
    public static Collection<PotionEffect> active(Mob mob){
        Map<Integer,PotionEffect> map=effects(mob,false);
        return map==null?Collections.emptyList():Collections.unmodifiableCollection(map.values());
    }
    public static void remove(Mob mob,int id){
        Map<Integer,PotionEffect> map=effects(mob,false);if(map!=null){map.remove(id);if(map.isEmpty())forget(mob);}
    }
    public static void clear(Mob mob){
        if(mob.world!=null&&!mob.world.isClientSide)forget(mob);
    }
    public static void tick(Mob mob){
        Map<Integer,PotionEffect> map=effects(mob,false);
        if(map==null||mob.world==null||mob.world.isClientSide)return;
        for(var e:new ArrayList<>(map.values())){
            if(map.get(e.id)!=e)continue;
            if(!e.onUpdate(mob)&&map.get(e.id)==e)map.remove(e.id);
        }
        if(map.isEmpty())forget(mob);
    }
    public static int level(Mob mob,int id){
        Map<Integer,PotionEffect> map=effects(mob,false);
        PotionEffect e=map==null?null:map.get(id);
        return e==null||e.duration<=0?0:e.amplifier+1;
    }
    public static float movementFactor(Mob mob){
        int speed=level(mob,1),slow=level(mob,2);
        return Math.max(0,(1+.2f*speed)*(1-.15f*slow));
    }
    public static float digFactor(Mob mob){
        int haste=level(mob,3),fatigue=level(mob,4);
        return Math.max(0,(1+.2f*haste)*(1-.2f*fatigue));
    }
    public static int melee(Mob mob,int base){
        int strength=level(mob,5),weakness=level(mob,18);
        if(strength>0)base+=3<<(strength-1);
        if(weakness>0)base-=2<<(weakness-1);
        return base;
    }
    public static boolean ready(int id,int duration,int amplifier){
        if(id==6||id==7)return duration>=1;
        if(id==10||id==19){int interval=25>>amplifier;return interval<=0||duration%interval==0;}
        if(id==17)return true;
        return false;
    }
    public static void perform(Mob mob,int id,int amp){
        if(mob.world==null||mob.world.isClientSide)return;
        if(id==10){if(mob.getHealth()<mob.getMaxHealth())mob.heal(1);}
        else if(id==19){if(mob.getHealth()>1)FutureDamage.hurt(mob,DamageSource.magic,1);}
        else if(id==6||id==7){
            int amount=6<<amp;
            if((id==6)!=undead(mob))mob.heal(amount);
            else FutureDamage.hurt(mob,DamageSource.magic,amount);
        }


    }
    public static void write(Mob mob,CompoundTag tag){
        Map<Integer,PotionEffect> map=effects(mob,false);if(map==null||map.isEmpty())return;
        ListTag list=new ListTag();
        for(PotionEffect e:map.values()){
            CompoundTag entry=new CompoundTag();entry.putByte("Id",(byte)e.id);entry.putByte("Amplifier",(byte)e.amplifier);entry.putInt("Duration",e.duration);list.addTag(entry);
        }
        tag.putList(TAG,list);
    }
    public static void read(Mob mob,CompoundTag tag){
        if(!tag.containsKey(TAG)){forget(mob);return;}
        forget(mob);
        ListTag list=tag.getList(TAG);
        for(int i=0;i<list.tagCount();i++){
            if(!(list.tagAt(i) instanceof CompoundTag e))continue;
            int id=e.getByte("Id")&255, amp=e.getByte("Amplifier")&255, duration=e.getIntegerOrDefault("Duration",0);
            if(duration<=0)continue;
            add(mob,new PotionEffect(id,duration,amp));
        }
    }
}
