package net.minecraft.src;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;

public class DamageSource {
    public static final DamageSource inFire=new DamageSource("inFire").setFireDamage();
    public static final DamageSource onFire=new DamageSource("onFire").setDamageBypassesArmor().setFireDamage();
    public static final DamageSource lava=new DamageSource("lava").setFireDamage();
    public static final DamageSource inWall=new DamageSource("inWall").setDamageBypassesArmor();
    public static final DamageSource drown=new DamageSource("drown").setDamageBypassesArmor();
    public static final DamageSource starve=new DamageSource("starve").setDamageBypassesArmor();
    public static final DamageSource cactus=new DamageSource("cactus");
    public static final DamageSource fall=new DamageSource("fall").setDamageBypassesArmor();
    public static final DamageSource outOfWorld=new DamageSource("outOfWorld").setDamageBypassesArmor().setDamageAllowedInCreativeMode();
    public static final DamageSource generic=new DamageSource("generic").setDamageBypassesArmor();
    public static final DamageSource explosion=new DamageSource("explosion");
    public static final DamageSource magic=new DamageSource("magic").setDamageBypassesArmor();


    public static final DamageSource beta181InFire=new DamageSource("inFire").setFireDamage();
    public static final DamageSource beta181OnFire=new DamageSource("onFire").setDamageBypassesArmor().setFireDamage();
    public static final DamageSource beta181Lava=new DamageSource("lava").setFireDamage();
    public static final DamageSource beta181InWall=new DamageSource("inWall").setDamageBypassesArmor();
    public static final DamageSource beta181Drown=new DamageSource("drown").setDamageBypassesArmor();
    public static final DamageSource beta181Starve=new DamageSource("starve").setDamageBypassesArmor();
    public static final DamageSource beta181Cactus=new DamageSource("cactus");
    public static final DamageSource beta181Fall=new DamageSource("fall");
    public static final DamageSource beta181OutOfWorld=new DamageSource("outOfWorld").setDamageBypassesArmor().setDamageAllowedInCreativeMode();
    public static final DamageSource beta181Generic=new DamageSource("generic").setDamageBypassesArmor();
    public static final DamageSource beta181Explosion=new DamageSource("explosion");
    public static final DamageSource beta181Magic=new DamageSource("magic").setDamageBypassesArmor();
    public final String damageType;
    private boolean bypassArmor,creative,fire,projectile;
    private float hungerDamage=.3f;
    private Entity attacker,direct;
    public DamageSource(String type){damageType=type;}
    public String getDamageType(){return damageType;}
    public Entity getEntity(){return attacker;}
    public Entity getSourceOfDamage(){return direct==null?getEntity():direct;}
    public boolean isProjectile(){return projectile;}
    public DamageSource setProjectile(){projectile=true;return this;}
    public boolean isUnblockable(){return bypassArmor;}
    public float getHungerDamage(){return hungerDamage;}
    public boolean canHarmInCreative(){return creative;}
    public DamageSource setDamageBypassesArmor(){bypassArmor=true;hungerDamage=0;return this;}
    public DamageSource setDamageAllowedInCreativeMode(){creative=true;return this;}
    public DamageSource setFireDamage(){fire=true;return this;}
    public boolean isFireDamage(){return fire;}
    public static DamageSource causeMobDamage(Mob attacker){DamageSource s=new DamageSource("mob");s.attacker=attacker;return s;}
    public static DamageSource causePlayerDamage(Player attacker){DamageSource s=new DamageSource("player");s.attacker=attacker;return s;}
}
