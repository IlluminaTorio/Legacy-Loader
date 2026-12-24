package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import net.minecraft.core.block.entity.TileEntityFurnace;

                                                                    
                                                                                     
public final class LegacyInstaFurnaceCompat {
    private LegacyInstaFurnaceCompat() {}
    private static volatile boolean active;
    public static boolean activate(LegacyModContainer c) {
        if (c == null || !"insta-furnace_b173".equals(c.id) || c.jar == null) return false;
        try (var z = new ZipFile(c.jar)) {
            var e = z.getEntry("sk.class");
            if (e == null) return false;
            String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z, e)));
            if (!"8b2e2af551dcfb083aa98d27945114212d4d60cb555c05c5554244aff3450298".equals(sha)) return false;
            active = true;
            Logger.info("[Insta-Furnace] exact source base edit active for two-tick native stone furnace");
            return true;
        } catch (Exception | LinkageError err) {
            return false;
        }
    }
    public static boolean active() { return active; }
    public static boolean applies(TileEntityFurnace f) {
        return active && f != null && f.getClass() == TileEntityFurnace.class;
    }
    public static void normalize(TileEntityFurnace f) {
        if (!applies(f)) return;
        f.maxCookTime = 2;
                                                                             
                                                                                 
        if (f.currentCookTime >= 2) f.currentCookTime = 1;
    }
}
