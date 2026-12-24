package com.legacybridge.client;
import com.legacybridge.LegacyGuiBridge;
import com.legacybridge.LegacyPlayerBases;
import com.legacybridge.BridgeRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.GuiScreen;

                                                                              
                                                                            
public final class LegacyAetherInventoryScreen {
    private LegacyAetherInventoryScreen(){}
    private static boolean opening;
    public static boolean open(Minecraft m,Screen screen){
        if(opening||screen==null||screen.getClass()!=ScreenInventory.class||m.thePlayer==null)return false;
        Player p=m.thePlayer;
        Object base=null;
        for(var candidate:LegacyPlayerBases.bases(p))if(candidate.getClass().getName().equals("PlayerBaseAether")){base=candidate;break;}
        if(base==null && !p.getClass().getName().equals("EntityPlayerAether"))return false;
        Object ownerSource=base!=null?base:p;
        var owner=BridgeRuntime.ownerOfClass(ownerSource.getClass().getName());
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        opening=true;
        try{
            Class<?> type=Class.forName("GuiInventoryMoreSlots",true,ownerSource.getClass().getClassLoader());
            Object raw=type.getConstructor(Player.class).newInstance(p);
            if(!(raw instanceof GuiScreen gui))return false;
            LegacyGuiBridge.openGui(p,null,gui);
            if(m.currentScreen instanceof LegacyGuiHost host)host.lb$attachInventoryOverlay((ScreenInventory)screen);
            return m.currentScreen!=null&&m.currentScreen.getClass().getName().equals("com.legacybridge.client.LegacyGuiHost");
        }catch(Throwable failure){
                                                                              
            com.legacybridge.Logger.warn("[PlayerAPI] Original Aether inventory GUI failed: "+failure);
            return false;
        }finally{opening=false;if(owner!=null)BridgeRuntime.popOwner();}
    }
                                                                                 
                                                                             
                                                                                
    public static boolean originalVanillaInventory(Object ignored){
        Minecraft m=Minecraft.getMinecraft();
        return m!=null&&m.currentScreen!=null&&m.currentScreen.getClass()==ScreenInventory.class;
    }
}
