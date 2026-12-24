package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBridge;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

                                                                                   
public final class LegacyDoggyGui {
    private LegacyDoggyGui() {}
    public static final String SKIN_PREFIX = "/assets/legacybridge/textures/entity/doggytalents/doggytex";
    public static final String PACK_TEXTURE = "/assets/legacybridge/textures/gui/doggytalents/pack.png";
    private static volatile int availableSkins;
    private static volatile boolean packAvailable;

    public static boolean owns(MobWolf wolf, Player player) {
        return LegacyDoggyTalentsCompat.enabled() && wolf != null && player != null
                && wolf.isWolfTamed() && !wolf.isRemoved() && player.uuid != null
                && player.uuid.equals(wolf.getWolfOwner()) && player.world == wolf.world
                && player.distanceToSqr(wolf) <= 64.0;
    }
                                                                           
    public static boolean ctrlHeld() {
        try {
            Class<?> type=Class.forName("com.legacybridge.client.LegacyDoggyClientGui");
            return Boolean.TRUE.equals(type.getMethod("ctrlHeld").invoke(null));
        } catch (ReflectiveOperationException | LinkageError ignored) {return false;}
    }
    public static boolean openStats(MobWolf wolf, Player player) {
        return owns(wolf,player) && open("openStats",wolf,player);
    }
    public static boolean openPack(MobWolf wolf, Player player) {
        return owns(wolf,player) && LegacyDoggyTalentsCompat.state(wolf).levels[8] > 0
                && !LegacyDoggyTalentsCompat.state(wolf).incapacitated && open("openPack",wolf,player);
    }
    private static boolean open(String method, MobWolf wolf, Player player) {
        try {
            Class<?> type = Class.forName("com.legacybridge.client.LegacyDoggyClientGui");
            return Boolean.TRUE.equals(type.getMethod(method,MobWolf.class,Player.class).invoke(null,wolf,player));
        } catch (ClassNotFoundException ignored) {
            return false;                                   
        } catch (ReflectiveOperationException | LinkageError failure) {
            Logger.warn("[doggytalents] "+method+" failed: "+failure);
            return false;
        }
    }

                                                                                
    public static String texture(MobWolf wolf, String vanilla) {
        if (!LegacyDoggyTalentsCompat.enabled() || wolf == null || !wolf.isWolfTamed()) return vanilla;
        int n = LegacyDoggyTalentsCompat.state(wolf).skin;
        return n > 0 && n <= 8 && (availableSkins & (1 << n)) != 0 ? SKIN_PREFIX+n+".png" : vanilla;
    }
    public static boolean hasPackTexture() { return packAvailable; }

                                                                             
                                                                               
                                                                                
       
    public static void writeAssets(Path assets) {
        availableSkins = 0;
        packAvailable = false;
        LegacyBridge bridge = LegacyBridge.get();
        if (bridge == null || bridge.getModManager() == null) return;
        for (LegacyModContainer mod : bridge.getModManager().getLoaded()) {
            if (!mod.active() || !mod.entryClasses.contains("mod_DoggyTalents")) continue;
            try {
                for (int n=1;n<=8;n++) {
                    BufferedImage img=BridgeRuntime.textures().loadImageForModStrict(mod.id,"doggytex"+n+".png");
                    if (write(assets.resolve("legacybridge/textures/entity/doggytalents/doggytex"+n+".png"),img,64,32))
                        availableSkins |= 1 << n;
                }
                BufferedImage img=BridgeRuntime.textures().loadImageForModStrict(mod.id,"put these in the gui folder/doggytalentspackpuppygui.png");
                if (img == null) img=BridgeRuntime.textures().loadImageForModStrict(mod.id,"gui/doggytalentspackpuppygui.png");
                packAvailable=write(assets.resolve("legacybridge/textures/gui/doggytalents/pack.png"),img,256,256);
                Logger.info("[doggytalents] original skins="+Integer.bitCount(availableSkins)+", pack GUI art="+packAvailable);
            } catch (Exception e) {
                Logger.warn("[doggytalents] original artwork unavailable: "+e);
            }
            break;
        }
    }
    private static boolean write(Path p, BufferedImage image, int width, int height) throws java.io.IOException {
        if (image == null || image.getWidth()!=width || image.getHeight()!=height) return false;
        Files.createDirectories(p.getParent());
        return ImageIO.write(image,"png",p.toFile());
    }
}
