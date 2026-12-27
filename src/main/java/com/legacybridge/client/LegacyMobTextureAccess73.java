package com.legacybridge.client;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.collection.NamespaceID;
public interface LegacyMobTextureAccess73 {
    void legacybridge$assignTexture73(NamespaceID id);
    static void assignTexture(Mob mob,NamespaceID id){((LegacyMobTextureAccess73)mob).legacybridge$assignTexture73(id);}
}
