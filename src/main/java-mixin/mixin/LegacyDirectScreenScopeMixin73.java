package com.legacybridge.mixin;
import com.legacybridge.client.LegacyDirectRenderer73;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(value=WorldRenderer.class,remap=false)
public abstract class LegacyDirectScreenScopeMixin73 {
    @Redirect(method="updateCameraAndRender",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/Screen;render(IIF)V"))
    private void legacybridge$renderDirectScreen(Screen screen,int mouseX,int mouseY,float partial){
        if(!(screen instanceof LegacyDirectRenderer73)){screen.render(mouseX,mouseY,partial);return;}
        try(var scope=LegacyGL11.isolateEntityRender()){
            LegacyGL11.glMatrixMode(LegacyGL11.GL_MODELVIEW);
            screen.render(mouseX,mouseY,partial);
        }
    }
}
