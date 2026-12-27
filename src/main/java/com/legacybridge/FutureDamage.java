package com.legacybridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.src.DamageSource;




public final class FutureDamage {
    private FutureDamage(){}
    private record Frame(Entity target, DamageSource source, Frame previous){}
    private static final ThreadLocal<Frame> CONTEXT=new ThreadLocal<>();
    public static boolean bypassArmor(Entity target){
        Frame frame=CONTEXT.get();
        return frame!=null && frame.target==target && frame.source.isUnblockable();
    }
    public static boolean allowsCreative(Entity target){
        Frame frame=CONTEXT.get();
        return frame!=null && frame.target==target && frame.source.canHarmInCreative();
    }
    public static DamageType type(DamageSource source){
        if(source==null)return DamageType.GENERIC;
        if(source.isFireDamage())return DamageType.FIRE;
        String name=source.getDamageType();
        if("fall".equals(name))return DamageType.FALL;
        if("drown".equals(name))return DamageType.DROWN;
        if("explosion".equals(name))return DamageType.BLAST;
        if(source.isProjectile()||source.getEntity()!=null||"cactus".equals(name))return DamageType.COMBAT;

        return source.isUnblockable()?DamageType.GENERIC:DamageType.COMBAT;
    }
    public static boolean hurt(Entity target,DamageSource source,int amount){
        if(source==null)throw new NullPointerException("damage source");
        Frame previous=CONTEXT.get();
        CONTEXT.set(new Frame(target,source,previous));
        try{return target.hurt(source.getEntity(),amount,type(source));}
        finally{if(previous==null)CONTEXT.remove();else CONTEXT.set(previous);}
    }
}
