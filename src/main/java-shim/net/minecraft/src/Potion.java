package net.minecraft.src;
import net.minecraft.core.entity.Mob;
public class Potion {
    public static final Potion[] potionTypes=new Potion[32];
    public final int id;
    private final boolean bad;
    private final int color;
    private String name="";
    public Potion(int id){this(id,id==2||id==4||id==7||id==9||id==15||id==17||id==18||id==19,0);}
    protected Potion(int id,boolean bad,int color){this.id=id;this.bad=bad;this.color=color;potionTypes[id]=this;}
    public Potion setPotionName(String name){this.name=name;return this;}
    public String getName(){return name;}
    public boolean isBadEffect(){return bad;}
    public int getLiquidColor(){return color;}
    public boolean isInstant(){return id==6||id==7;}
    public boolean isReady(int duration,int amplifier){return com.legacybridge.FuturePotions.ready(id,duration,amplifier);}
    public void performEffect(Mob mob,int amplifier){com.legacybridge.FuturePotions.perform(mob,id,amplifier);}

    public int getId(){return id;}
    public static final Potion potion1=new Potion(1,false,8171462).setPotionName("potion.moveSpeed");
    public static final Potion potion2=new Potion(2,true,5926017).setPotionName("potion.moveSlowdown");
    public static final Potion potion3=new Potion(3,false,14270531).setPotionName("potion.digSpeed");
    public static final Potion potion4=new Potion(4,true,4866583).setPotionName("potion.digSlowDown");
    public static final Potion potion5=new Potion(5,false,9643043).setPotionName("potion.damageBoost");
    public static final Potion potion6=new Potion(6,false,16262179).setPotionName("potion.heal");
    public static final Potion potion7=new Potion(7,true,4393481).setPotionName("potion.harm");
    public static final Potion potion8=new Potion(8,false,7889559).setPotionName("potion.jump");
    public static final Potion potion9=new Potion(9,true,5578058).setPotionName("potion.confusion");
    public static final Potion potion10=new Potion(10,false,13458603).setPotionName("potion.regeneration");
    public static final Potion potion11=new Potion(11,false,10044730).setPotionName("potion.resistance");
    public static final Potion potion12=new Potion(12,false,14981690).setPotionName("potion.fireResistance");
    public static final Potion potion13=new Potion(13,false,3035801).setPotionName("potion.waterBreathing");
    public static final Potion potion14=new Potion(14,false,8356754).setPotionName("potion.invisibility");
    public static final Potion potion15=new Potion(15,true,2039587).setPotionName("potion.blindness");
    public static final Potion potion16=new Potion(16,false,2039713).setPotionName("potion.nightVision");
    public static final Potion potion17=new Potion(17,true,5797459).setPotionName("potion.hunger");
    public static final Potion potion18=new Potion(18,true,4738376).setPotionName("potion.weakness");
    public static final Potion potion19=new Potion(19,true,5149489).setPotionName("potion.poison");
}
