package com.legacybridge.mixin;

import com.legacybridge.LegacyCraftingChoices;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.core.player.inventory.menu.MenuCrafting;
import net.minecraft.core.player.inventory.menu.MenuInventory;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                                 
                                                                            
@Mixin(value=ScreenContainerAbstract.class,remap=false)
public abstract class LegacyCraftingChoiceScreenMixin extends Screen {
    @Shadow public MenuAbstract inventorySlots;
    @Shadow public int xSize;
    @Shadow public int ySize;
    @Unique private ContainerCrafting legacybridge$grid(){
                                                                        
                                                           
        if(mc.currentWorld==null||mc.currentWorld.isClientSide)return null;
        if(inventorySlots instanceof MenuCrafting m)return m.craftSlots;
        if(inventorySlots instanceof MenuInventory m)return m.craftSlots;
        return null;
    }
    @Unique private int legacybridge$x(){return (width-xSize)/2+(inventorySlots instanceof MenuCrafting?119:139);}
    @Unique private int legacybridge$y(){return (height-ySize)/2+57;}
    @Inject(method="render",at=@At("TAIL"),require=1)
    private void legacybridge$drawChoice(int mx,int my,float delta,CallbackInfo ci){
        var grid=legacybridge$grid();if(grid==null)return;
        var choices=LegacyCraftingChoices.choices(Registries.RECIPES,grid);if(choices.size()<2)return;
        int x=legacybridge$x(),y=legacybridge$y();
        boolean hover=mx>=x&&mx<x+28&&my>=y&&my<y+12;
        drawRect(x,y,x+28,y+12,0xff444444);drawRect(x+1,y+1,x+27,y+11,hover?0xffded8ab:0xffb7b7b7);
        String label=(LegacyCraftingChoices.selectedIndex(grid,choices)+1)+"/"+choices.size();
        drawStringNoShadow(fontRenderer,label,x+4,y+2,0xff202020);
    }
    @Inject(method="mouseClicked",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$cycleChoice(int mx,int my,int button,CallbackInfo ci){
        if(button!=0)return;var grid=legacybridge$grid();if(grid==null)return;
        int x=legacybridge$x(),y=legacybridge$y();
        if(mx>=x&&mx<x+28&&my>=y&&my<y+12&&LegacyCraftingChoices.cycle(Registries.RECIPES,grid)){
            inventorySlots.slotsChanged(grid);ci.cancel();
        }
    }
}
