package com.legacybridge;

import net.minecraft.core.item.Item;



public final class LegacyFailedContent {
    private LegacyFailedContent() {}

    public static boolean ownerFailed(String owner) {
        if (owner == null || "minecraft".equals(owner)) return false;
        boolean failed = false;
        for (LegacyModContainer c : LegacyModManager.loaded()) {
            if (!owner.equals(c.id)) continue;
            if (c.active()) return false;
            if ("failed".equals(c.status)) failed = true;
        }

        return failed;
    }

    public static boolean itemFailed(Item item) {
        if (item == null || item.namespaceID == null
                || !ownerFailed(item.namespaceID.namespace())) return false;
        return ownerFailed(LegacyContentRegistry.ownerOfItem(item));
    }
}
