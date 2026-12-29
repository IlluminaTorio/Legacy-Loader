package com.legacybridge.client;

import com.legacybridge.bridge.LegacyBTA73Bridge;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texturepack.TexturePackDefault;
import net.minecraft.client.render.customatlas.CustomAtlasHandler;

public final class LegacySaplingPigments {
    private record Pigment(String mod, String jarSha256, String sprite, String argbSha256,
                           String seasonalMap, String mapSha256) {}

    private static final Pigment[] MISSING_PIGMENTS = {
        new Pigment("shieldmod", "e5714d8787289d6a20f8d035a36b2d7a6d3b2830a5a84d040ec04f6ae896e37f",
            "shieldmod:block/sapling_apple", "1dfd4aad1f95738e4e67f15600c40b9bc4e497d9107ee1e1209e585b7c421441",
            "/assets/minecraft/textures/colormap/apple/overworld_summer.png", "20b433899d71e7538d209cd17088936c42e40ddbd99e2ded4153d9b3b8b2c08b")
    };

    private LegacySaplingPigments() {}

    public static BufferedImage repair(String id, BufferedImage image) {
        if (image == null || image.getWidth() != 16 || image.getHeight() != 16) return image;
        for (Pigment pigment : MISSING_PIGMENTS) {
            if (!pigment.sprite.equals(id)) continue;
            try {
                if (!sourceMatches(pigment) || !pixelHash(image).equals(pigment.argbSha256)) return image;
                var packs = Minecraft.getMinecraft().texturePackList;
                String texturePath = "/assets/" + pigment.mod + "/textures/block/" + id.substring(id.lastIndexOf('/') + 1) + ".png";
                if (CustomAtlasHandler.getTextureOverride(packs, texturePath)!=null
                        || !(packs.getHighestPriorityTexturePackWithFile(texturePath) instanceof TexturePackDefault)) return image;
                var palettePack = packs.getHighestPriorityTexturePackWithFile(pigment.seasonalMap);
                if (!(palettePack instanceof TexturePackDefault)) return image;
                try (InputStream stream = palettePack.getResourceAsStream(pigment.seasonalMap)) {
                    if (stream == null) return image;
                    byte[] data = stream.readAllBytes();
                    if (!sha256(data).equals(pigment.mapSha256)) return image;
                    BufferedImage map = ImageIO.read(new ByteArrayInputStream(data));
                    if (map == null || map.getWidth() != 256 || map.getHeight() != 256) return image;
                    int color = map.getRGB(127, 191);
                    return tintFoliage(image, color);
                }
            } catch (Exception | LinkageError unavailable) {
                return image;
            }
        }
        return image;
    }

    private static boolean sourceMatches(Pigment pigment) throws Exception {
        if (LegacyBTA73Bridge.sourceArchiveMatches(pigment.mod, pigment.jarSha256)) return true;
        var mod = FabricLoader.getInstance().getModContainer(pigment.mod);
        if (mod.isEmpty()) return false;
        for (var path : mod.get().getOrigin().getPaths()) {
            if (!Files.isRegularFile(path) || Files.size(path) > 4_000_000L) continue;
            if (sha256(Files.readAllBytes(path)).equals(pigment.jarSha256)) return true;
        }
        return false;
    }

    private static String sha256(byte[] input) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
    }

    private static String pixelHash(BufferedImage image) throws Exception {
        byte[] bytes = new byte[16*16*4]; int offset = 0;
        for (int y=0;y<16;y++) for (int x=0;x<16;x++) {
            int pixel = image.getRGB(x,y);
            for (int shift=24;shift>=0;shift-=8) bytes[offset++] = (byte)(pixel >>> shift);
        }
        return sha256(bytes);
    }

    static BufferedImage tintFoliage(BufferedImage image, int color) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y=0;y<image.getHeight();y++) for (int x=0;x<image.getWidth();x++) {
            int pixel=image.getRGB(x,y), a=pixel>>>24, r=(pixel>>>16)&255, g=(pixel>>>8)&255, b=pixel&255;
            if (a>0 && g>=r && g>=b && g-Math.min(r,b)<=8) {
                r=r*((color>>>16)&255)/255; g=g*((color>>>8)&255)/255; b=b*(color&255)/255;
                pixel=(a<<24)|(r<<16)|(g<<8)|b;
            }
            result.setRGB(x,y,pixel);
        }
        return result;
    }
}
