package com.legacybridge.mixin;

import com.legacybridge.LegacyMoreHealthCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.HudComponentHealthBar;
import net.minecraft.client.gui.hud.component.layout.Layout;
import net.minecraft.client.option.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

   
                                                                                
                                                                          
                                                                        
   
@Mixin(HudComponentHealthBar.class)
public abstract class LegacyMoreHealthHudMixin {
    @Unique private static int lb$hearts() {
        if (!LegacyMoreHealthCompat.enabled()) return 10;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) return 10;
                                                              
        return Math.max(1, Math.min(20, (mc.thePlayer.getMaxHealth() + 1) / 2));
    }

    @ModifyConstant(method="render", constant=@Constant(intValue=10, ordinal=1), require=1)
    private int lb$renderCount(int stock) { return lb$hearts(); }

    @ModifyConstant(method="renderPreview", constant=@Constant(intValue=10), require=1)
    private int lb$previewCount(int stock) { return lb$hearts(); }

    @Unique private static boolean lb$vertical() { return GameSettings.VERTICAL_HEALTH_BAR.value; }
    @Unique private static boolean lb$flipped() { return GameSettings.FLIP_HEALTH_BAR.value; }

    @ModifyArgs(method="render", at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/hud/HudIngame;drawGuiIcon(IIIILnet/minecraft/client/render/texture/stitcher/IconCoordinate;)V"), require=8)
    private void lb$renderRows(Args args, HudIngame hud, int width, int height, float partialTick) {
        HudComponentHealthBar self=(HudComponentHealthBar)(Object)this;
        lb$rows(args,self,self.getLayout(),width,height);
    }

    @ModifyArgs(method="renderPreview", at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/Gui;drawGuiIcon(IIIILnet/minecraft/client/render/texture/stitcher/IconCoordinate;)V"), require=3)
    private void lb$previewRows(Args args, Gui gui, Layout layout, int width, int height) {
        lb$rows(args,(HudComponentHealthBar)(Object)this,layout,width,height);
    }

    @Unique private static void lb$rows(Args args,HudComponentHealthBar self,Layout layout,int width,int height) {
        if (lb$hearts() <= 10) return;
        boolean vertical=lb$vertical(), flipped=lb$flipped();
        int ox=layout.getComponentX(self,width),oy=layout.getComponentY(self,height);
        int x=args.get(0), y=args.get(1);
                                                                       
                                                                          
                                                                         
        boolean reverse=vertical ? !flipped : flipped;
        int offset=vertical ? y-oy : x-ox;
        int index=reverse ? 9-offset/8 : offset/8;
        if(index<0||index>=lb$hearts())return;
        int row=index/10;
        if(vertical) {
            args.set(0,x+9*(1-row));
            args.set(1,y+(reverse?80:-80)*row);
        } else {
            args.set(0,x+(reverse?80:-80)*row);
            args.set(1,y+9*(1-row));
        }
    }

    @Inject(method={"getDisplayedXSize","getTrueXSize"},at=@At("RETURN"),cancellable=true,require=2)
    private void lb$extraWidth(CallbackInfoReturnable<Integer> cir) {
        if (lb$hearts()>10 && lb$vertical()) lb$expand(cir);
    }

    @Inject(method={"getDisplayedYSize","getTrueYSize"},at=@At("RETURN"),cancellable=true,require=2)
    private void lb$extraHeight(CallbackInfoReturnable<Integer> cir) {
        if (lb$hearts()>10 && !lb$vertical()) lb$expand(cir);
    }

    @Unique private void lb$expand(CallbackInfoReturnable<Integer> cir) {
        int base=cir.getReturnValue();
        if(base>0) cir.setReturnValue(Math.round(18*((HudComponentHealthBar)(Object)this).getScale()));
    }
}
