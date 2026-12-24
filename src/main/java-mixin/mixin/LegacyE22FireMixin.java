package com.legacybridge.mixin;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFire;
import net.minecraft.core.data.tag.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
                                                                             
@Mixin(value=BlockLogicFire.class,remap=false)
public abstract class LegacyE22FireMixin {
    @Redirect(method="updateTick",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/Block;hasTag(Lnet/minecraft/core/data/tag/Tag;)Z"),require=1)
    private boolean lb$originalInfiniteBurn(Block<?> b,Tag<Block<?>> tag){
        if(b.hasTag(tag))return true;
        return com.legacybridge.LegacyE22Compat.active() && net.minecraft.src.BlockFire.infiniteBurnList.contains(com.legacybridge.LegacyIdMap.legacyBlockId(b));
    }
}
