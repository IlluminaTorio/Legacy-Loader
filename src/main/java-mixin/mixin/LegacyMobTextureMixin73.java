package com.legacybridge.mixin;
import com.legacybridge.client.LegacyMobTextureAccess73;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.collection.NamespaceID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyMobTextureMixin73 implements LegacyMobTextureAccess73 {
    @Shadow protected NamespaceID textureIdentifier;
    @Shadow protected abstract void setTextureIdentifier(String namespace,String value);
    @Override public void legacybridge$assignTexture73(NamespaceID id){
        if(id==null){textureIdentifier=null;return;}
        setTextureIdentifier(id.namespace(),id.value());
    }
}
