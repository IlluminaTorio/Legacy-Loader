package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresCrownCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.Explosion;
import net.minecraft.core.world.World;
import org.joml.primitives.AABBdc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=Explosion.class,remap=false)
public abstract class LegacyMoreOresOnyxMixin {
                                                                          
                                                                             
                                                                              
    @Redirect(method="damageEntities()V",at=@At(value="INVOKE",
        target="Lnet/minecraft/core/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/core/entity/Entity;Lorg/joml/primitives/AABBdc;)Ljava/util/List;"),require=1)
    private List<Entity> lb$moreOresOnyx(World world,Entity source,AABBdc area){
        var targets=world.getEntitiesWithinAABBExcludingEntity(source,area);
        if(targets.stream().noneMatch(e->e instanceof Player p&&LegacyMoreOresCrownCompat.blastImmune(p)))return targets;
        var filtered=new ArrayList<>(targets);
        filtered.removeIf(e->e instanceof Player p&&LegacyMoreOresCrownCompat.blastImmune(p));
        return filtered;
    }
}
