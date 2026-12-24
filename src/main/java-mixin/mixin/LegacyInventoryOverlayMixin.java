package com.legacybridge.mixin;

import com.legacybridge.client.LegacyInventoryOverlay;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.sound.SoundCategory;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=ScreenInventory.class,remap=false)
public abstract class LegacyInventoryOverlayMixin extends ScreenContainerAbstract implements LegacyInventoryOverlay {
    protected LegacyInventoryOverlayMixin(MenuAbstract menu){super(menu);}
    @Shadow private ButtonElement armorButton;
    @Shadow protected int armourValuesFloat;
    @Shadow protected int armourButtonFloatX;
    @Shadow protected abstract void checkForArmor();
    @Shadow protected abstract void buttonClicked(ButtonElement button);
    @Unique private boolean lb$overlayOnly;
    @Unique private int lb$guiWidth,lb$guiHeight,lb$offsetY;
    @Redirect(method="render(IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/container/ScreenContainerAbstract;render(IIF)V"),require=1)
    private void lb$skipInventoryOnlyDuringOverlay(ScreenContainerAbstract receiver,int mx,int my,float partial){
        if(!lb$overlayOnly)super.render(mx,my,partial);
    }
    @Override public void lb$initOverlay(int width,int height,int guiWidth,int guiHeight,boolean armorButtonOutside){
        this.width=width;this.height=height;lb$guiWidth=guiWidth;lb$guiHeight=guiHeight;
        lb$offsetY=(166-guiHeight)/2;
        this.armourValuesFloat=guiWidth/2+42;
        this.armourButtonFloatX=guiWidth/2-68;
        ((ScreenInventory)(Object)this).init();
        if(armorButtonOutside&&armorButton!=null){armorButton.xPosition=width/2-guiWidth/2-11;armorButton.yPosition=height/2-94;}
    }
    @Override public void lb$renderOverlay(int mx,int my,float partial){
        if(armorButton==null)return;
        checkForArmor();lb$overlayOnly=true;GLRenderer.pushFrame();
        try{GLRenderer.modelM4f().translate(0,lb$offsetY,0);((ScreenInventory)(Object)this).render(mx,my-lb$offsetY,partial);}
        finally{GLRenderer.popFrame();lb$overlayOnly=false;}
    }
    @Override public boolean lb$clickOverlay(int mx,int my,int button){
        if(button!=0||armorButton==null)return false;
        checkForArmor();int nativeY=my-lb$offsetY;
        for(ButtonElement b:buttons){
                                                                               
                                                                                
            if(!b.enabled||!b.isHovered(mx,nativeY)||!b.mouseClicked(mc,mx,nativeY))continue;
            if(b.playSound)mc.sndManager.playSound("random.click",SoundCategory.GUI_SOUNDS,1f,1f);
            if(b.listener!=null)b.listener.listen(b);else buttonClicked(b);
            b.mouseReleased(mx,nativeY);return true;
        }
        return false;
    }
}
