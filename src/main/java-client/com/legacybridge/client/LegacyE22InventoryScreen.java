package com.legacybridge.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.src.GuiScreen;
import net.minecraft.core.entity.player.Player;
import com.legacybridge.*;
                                                                         
public final class LegacyE22InventoryScreen {
    private static boolean opening;
    private LegacyE22InventoryScreen(){}
    public static boolean open(Minecraft m,Screen screen){
        if(opening||screen==null||screen.getClass()!=ScreenInventory.class||m.thePlayer==null||!LegacyE22Compat.active())return false;
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");if(owner==null)return false;
        opening=true;BridgeRuntime.pushOwner(owner);
        try{
            Player p=m.thePlayer;
            if(LegacyE22Compat.container(p)==null)return false;
            var gui=(GuiScreen)Class.forName("LegacyE22GuiInventory",true,LegacyClassLoader.sharedOrNull()).getConstructor(Player.class).newInstance(p);
            LegacyGuiBridge.openGui(p,null,gui);
            if(m.currentScreen instanceof LegacyGuiHost host)host.lb$attachInventoryOverlay((ScreenInventory)screen);
            return m.currentScreen instanceof LegacyGuiHost;
        }catch(Throwable failure){Logger.warn("[E22] original GUI open: "+failure);failure.printStackTrace();return false;}
        finally{opening=false;BridgeRuntime.popOwner();}
    }
}
