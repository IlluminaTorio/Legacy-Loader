package com.legacybridge.mixin;

import com.legacybridge.client.LegacyGuiApiScreen;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.options.ScreenOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                                                      
@Mixin(ScreenOptions.class)
public abstract class GuiApiOptionsMixin {
    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private void legacybridge$addGuiApiOptions(CallbackInfo ci) {
        ScreenOptions self = (ScreenOptions) (Object) this;
        boolean settings=LegacyGuiApiScreen.available();
        boolean mods=com.legacybridge.client.LegacyModMenuScreen.available();
        if(!settings&&!mods)return;
        for (ButtonElement done : self.buttons) {
            if (done.id != 0 || done.getY() != self.height - 24) continue;
            int x = done.getX(), y = done.getY();
            int left=x;
            if(settings&&mods) {
                self.add(new ButtonElement(0x4741,left,y,90,20,"Mod Settings")
                    .setListener(button -> LegacyGuiApiScreen.display(self,LegacyGuiApiScreen.open(self))));
                self.add(new ButtonElement(0x4742,left+94,y,52,20,"Mods")
                    .setListener(button -> LegacyGuiApiScreen.display(self,com.legacybridge.client.LegacyModMenuScreen.open(self))));
                done.setX(left+150);done.setWidth(50);
            } else {
                done.setX(x+134);done.setWidth(66);
                if(settings)self.add(new ButtonElement(0x4741,x,y,129,20,"Legacy Mod Settings...")
                    .setListener(button -> LegacyGuiApiScreen.display(self, LegacyGuiApiScreen.open(self))));
                else self.add(new ButtonElement(0x4742,x,y,129,20,"Mods")
                    .setListener(button -> LegacyGuiApiScreen.display(self,com.legacybridge.client.LegacyModMenuScreen.open(self))));
            }
            return;
        }
    }
}
