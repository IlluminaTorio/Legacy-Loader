package net.minecraft.src;
import net.minecraft.core.entity.player.Player;





public class FoodStats {
    private final Player player;
    private int food=20,previous=20;
    private float saturation=5,exhaustion;
    public FoodStats(){this(null);}
    public FoodStats(Player player){this.player=player;}
    public void addStats(int value,float modifier) {
        previous=getFoodLevel();
        if(player==null)food=Math.min(20,Math.max(0,food+value));
        else if(value>0&&player.world!=null&&!player.world.isClientSide)player.heal(value);
        saturation=Math.min(getFoodLevel(),Math.max(0,saturation+value*modifier*2));
    }
    public void addStats(ItemFood item){if(item!=null)addStats(item.getHealAmount(),item.getSaturationModifier());}
    public int getFoodLevel(){
        if(player==null)return food;
        int max=player.getMaxHealth();return max<=0?0:Math.min(20,Math.max(0,Math.round(20f*player.getHealth()/max)));
    }
    public int getPrevFoodLevel(){return previous;}
    public float getSaturationLevel(){return saturation;}
    public boolean needFood(){return player==null?food<20:player.getHealth()<player.getMaxHealth();}
    public void addExhaustion(float value){exhaustion=Math.min(40,exhaustion+value);}
    public void setFoodLevel(int value){
        previous=getFoodLevel();
        if(player==null)food=Math.min(20,Math.max(0,value));
        else if(player.world!=null&&!player.world.isClientSide){
            int desired=Math.round(Math.min(20,Math.max(0,value))*player.getMaxHealth()/20f);
            if(desired>player.getHealth())player.heal(desired-player.getHealth());
        }
    }
    public void setFoodSaturationLevel(float value){saturation=Math.min(getFoodLevel(),Math.max(0,value));}
}
