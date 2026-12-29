package net.minecraft.src;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texturepack.TexturePackList;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import com.legacybridge.LegacyGuiBridge;
import com.legacybridge.Logger;


public final class FutureClientAccess {
    private FutureClientAccess() {}
    public static String sourceVersion() { return "1.2.5"; }

    public static TexturePackList packs(Minecraft minecraft) {
        if(minecraft==null)return null;
        try {return (TexturePackList)minecraft.getClass().getField("texturePackList").get(minecraft);}
        catch(ReflectiveOperationException ignored){return null;}
    }

    public static TexturePackBase selected(TexturePackList packs) {
        return new TexturePackBase(packs);
    }

    public static void openGui(Player player,BaseMod mod,int id,World world,int x,int y,int z) {
        var handler=forge.MinecraftForge.getGuiHandler(mod);
        if (handler==null) {
            Logger.warn("[future/gui] Missing GUI handler for "+mod+", id "+id);
            return;
        }
        try {
            Object gui=handler.getGuiElement(id,player,world,x,y,z);
            if (gui instanceof GuiScreen screen) {
                Object tile=world==null?null:world.getTileEntity(new net.minecraft.core.world.pos.TilePos(x,y,z));
                LegacyGuiBridge.openGui(player,tile,screen);
            } else if (gui!=null) {
                Logger.warn("[future/gui] Expected client screen, received "+gui.getClass().getName());
            }
        } catch (RuntimeException | LinkageError error) {
            Logger.error("[future/gui] Cannot open screen "+id+" for "+mod,error);
        }
    }

    public static GuiScreen currentScreen(Minecraft client) {
        return com.legacybridge.client.LegacyInvTweaksViews.screen(client);
    }

    public static boolean isCreativeInventory(Object screen) {
        if(screen instanceof com.legacybridge.client.LegacyInvTweaksViews.NativeGui facade)
            screen=facade.nativeScreen;
        return screen instanceof net.minecraft.client.gui.container.ScreenInventoryCreative;
    }

    public static float reach(Object controller) {
        Minecraft client=Minecraft.getMinecraft();
        return client==null || client.thePlayer==null?4.5F:(float)client.thePlayer.getGamemode().getBlockReachDistance();
    }
    public static int drawWithShadow(net.minecraft.client.render.font.FontRenderer font,String text,int x,int y,int color) {
        if(text==null)return x;
        LegacyGuiBridge.fontDrawString(font,text,x,y,color);
        return x+LegacyGuiBridge.fontGetStringWidth(font,text)+1;
    }
}
