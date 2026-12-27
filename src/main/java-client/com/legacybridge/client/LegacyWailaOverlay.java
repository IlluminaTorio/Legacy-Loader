package com.legacybridge.client;

import com.legacybridge.LegacyWailaData;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.core.block.entity.TileEntity;



public final class LegacyWailaOverlay {
    private LegacyWailaOverlay() {}
    private record Methods(Method game,Method draw,Object options,java.lang.reflect.Field remote) {}
    private static final ClassValue<Methods> BIND=new ClassValue<>(){
        protected Methods computeValue(Class<?> type){
            try{
                ClassLoader cl=type.getClassLoader();
                Class<?> opt=Class.forName("toufoumaster.btwaila.util.ProgressBarOptions",false,cl);
                Object args=opt.getConstructor(int.class,String.class,boolean.class,boolean.class).newInstance(0,"EU: ",true,true);
                Method draw=type.getMethod("drawProgressBarWithText",int.class,int.class,opt,int.class);
                var remote=Class.forName("toufoumaster.btwaila.BTWaila",false,cl).getField("canUseAdvancedTooltips");
                return new Methods(type.getMethod("getGame"),draw,args,remote);
            }catch(ReflectiveOperationException|LinkageError unsupported){return null;}
        }
    };
    public static void appendEnergy(Object overlay,TileEntity tile){
        if(tile==null||tile.worldObj==null)return;
        var energy=LegacyWailaData.energy(tile);
        if(energy==null)return;
        var api=BIND.get(overlay.getClass());
        if(api==null)return;
        try{
            if(!(api.game.invoke(overlay) instanceof Minecraft mc))return;
            if(mc.thePlayer instanceof PlayerLocalMultiplayer&&!api.remote.getBoolean(null))return;
            api.draw.invoke(overlay,energy.stored(),energy.capacity(),api.options,0);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError unsupported){}
    }
}
