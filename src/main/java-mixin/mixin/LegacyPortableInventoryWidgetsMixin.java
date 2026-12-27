package com.legacybridge.mixin;
import com.legacybridge.client.LegacyPortableInventoryWidgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.container.ScreenInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ScreenInventory.class)
public abstract class LegacyPortableInventoryWidgetsMixin {
    @Unique private LegacyPortableInventoryWidgets.Active legacybridge$portableWidgets;
    @Inject(method="init",at=@At("TAIL"))
    private void legacybridge$installPortableWidgets(CallbackInfo ci){legacybridge$portableWidgets=LegacyPortableInventoryWidgets.install((ScreenInventory)(Object)this,Minecraft.getMinecraft());}
    @Inject(method="tick",at=@At("TAIL"))
    private void legacybridge$refreshPortableWidgets(CallbackInfo ci){if(legacybridge$portableWidgets!=null)legacybridge$portableWidgets.refresh(Minecraft.getMinecraft().thePlayer);}
}
