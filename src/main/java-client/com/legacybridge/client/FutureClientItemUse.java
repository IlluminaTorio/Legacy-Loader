package com.legacybridge.client;

import com.legacybridge.FutureItemUse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;



public final class FutureClientItemUse {
    private FutureClientItemUse(){}
    public static void tick(Minecraft mc){
        var player=mc.thePlayer;
        if(player==null||!FutureItemUse.active(player))return;
        boolean context=mc.currentWorld==player.world&&mc.currentScreen==null&&mc.inGameHasFocus&&!mc.isGamePaused;
        if(!context){FutureItemUse.clear(player);return;}
        boolean pressed=GameSettings.KEY_INTERACT.isPressed()||
            (mc.controllerInput!=null&&mc.controllerInput.buttonLeftTrigger.isPressed());
        FutureItemUse.tick(player,pressed,true);
    }
}
