package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresCrownCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value=Explosion.class,remap=false)
public abstract class LegacyMoreOresOnyxMixin {





    @ModifyVariable(method="damageEntities()V",at=@At("STORE"),index=8,require=1)
    private List<Entity> lb$moreOresOnyx(List<Entity> targets){
        if(targets.stream().noneMatch(e->e instanceof Player p&&LegacyMoreOresCrownCompat.blastImmune(p)))return targets;
        var filtered=new ArrayList<>(targets);
        filtered.removeIf(e->e instanceof Player p&&LegacyMoreOresCrownCompat.blastImmune(p));
        return filtered;
    }
}
