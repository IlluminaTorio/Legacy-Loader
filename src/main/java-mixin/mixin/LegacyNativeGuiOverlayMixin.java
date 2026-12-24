package com.legacybridge.mixin;
import com.legacybridge.client.LegacyNativeGuiOverlay;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ScreenContainerAbstract.class,remap=false)
public abstract class LegacyNativeGuiOverlayMixin {
    @Inject(method="render(IIF)V",at=@At("TAIL"))private void lb$legacyButtons(int x,int y,float f,CallbackInfo ci){LegacyNativeGuiOverlay.render((ScreenContainerAbstract)(Object)this,x,y,f);}
    @Inject(method="mouseClicked(III)V",at=@At("HEAD"),cancellable=true)private void lb$legacyButtonClick(int x,int y,int button,CallbackInfo ci){if(LegacyNativeGuiOverlay.click((ScreenContainerAbstract)(Object)this,x,y,button))ci.cancel();}
    @Inject(method="mouseReleased(III)V",at=@At("HEAD"),cancellable=true)private void lb$legacyButtonRelease(int x,int y,int button,CallbackInfo ci){if(LegacyNativeGuiOverlay.release((ScreenContainerAbstract)(Object)this,x,y,button))ci.cancel();}
}
