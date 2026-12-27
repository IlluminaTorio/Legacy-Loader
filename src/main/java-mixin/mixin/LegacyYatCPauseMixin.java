package com.legacybridge.mixin;

import com.legacybridge.LegacyYatCCompat;
import net.minecraft.client.gui.ScreenPause;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;



@Mixin(value=ScreenPause.class,remap=false)
public abstract class LegacyYatCPauseMixin {
    @ModifyArgs(method="render(IIF)V",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/gui/ScreenPause;drawStringCenteredShadow(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/CharSequence;III)V",
        ordinal=1),require=1)
    private void lb$humanScore(Args args) {
        var p=((ScreenPause)(Object)this).mc.thePlayer;
        if(!LegacyYatCCompat.active(p))return;
        int n=LegacyYatCCompat.score();
        args.set(1,n>0?"Score: "+n+" humans!":"No humans killed yet, get revenge!");
        args.set(4,16777215);
    }
}
