package com.legacybridge.client;
import com.legacybridge.compat.catalyst1.core.util.MpGuiEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
public final class LegacyCatalyst1Client {
    public static void drawString(net.minecraft.client.render.font.FontRenderer f,String text,int x,int y,int color){f.render(text,x,y).setColor(color).call();}
    public static void glCullFace(int face){if(face==0x404||face==0x405||face==0x408)com.legacybridge.gl.LegacyGL11.glCullFace(face);}
    public static int textureId(net.minecraft.client.render.TextureManager manager,String path){return manager.loadTexture(path).id();}
    public static void open(Player player,TileEntity tile,MpGuiEntry entry){var mc=Minecraft.getMinecraft();if(mc.currentWorld!=null&&mc.currentWorld.isClientSide)return;   if(mc.thePlayer!=player||mc.currentWorld==null)throw new IllegalArgumentException("Historical Catalyst local GUI actor mismatch");if(entry==null||!entry.inventoryClass.isInstance(tile))throw new IllegalArgumentException("Missing old native GUI registration");
        for(var c:entry.guiClass.getDeclaredConstructors()){var args=c.getParameterTypes();if(args.length==2&&args[0].isInstance(player.inventory)&&args[1].isInstance(tile)){try{var screen=(Screen)c.newInstance(player.inventory,tile);mc.displayScreen(screen);return;}catch(ReflectiveOperationException e){throw new IllegalStateException("Old source GUI constructor failed",e);}}}
        throw new IllegalStateException("No matching original source GUI constructor: "+entry.guiClass);
    }
}
