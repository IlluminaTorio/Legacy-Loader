package net.minecraft.src;
import net.minecraft.core.entity.Mob;
public class PotionEffect {
    public final int id;
    public int amplifier,duration;
    public PotionEffect(int id,int duration,int amplifier){this.id=id;this.duration=duration;this.amplifier=amplifier;}
    public PotionEffect(PotionEffect original){this(original.id,original.duration,original.amplifier);}
    public int getPotionID(){return id;}
    public int getDuration(){return duration;}
    public int getAmplifier(){return amplifier;}
    public void combine(PotionEffect other){
        if(other.id!=id)return;
        if(other.amplifier>amplifier){amplifier=other.amplifier;duration=other.duration;}
        else if(other.amplifier==amplifier&&other.duration>duration)duration=other.duration;
    }
    public boolean onUpdate(Mob mob){
        if(duration>0){
            if(Potion.potionTypes[id].isReady(duration,amplifier))performEffect(mob);
            duration--;
        }
        return duration>0;
    }
    public void performEffect(Mob mob){if(duration>0)Potion.potionTypes[id].performEffect(mob,amplifier);}
}
