package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.menu.*;
import net.minecraft.src.Container;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.GuiContainer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Slot;

                                                                        
                                                                 
public final class LegacyInvTweaksViews {
    private LegacyInvTweaksViews(){}
    public static class View extends Container {
        final MenuAbstract nativeMenu;
        View(MenuAbstract menu){
            this.nativeMenu=menu;this.windowId=menu.containerId;
            for(var slot:menu.slots){
                int physical=slot.index;
                                                                            
                                                                              
                var c=slot.getContainer();
                for(int i=0;i<c.getContainerSize();i++)if(slot.isAt(c,i)){physical=i;break;}
                slots.add(slot.getClass()==net.minecraft.core.player.inventory.slot.Slot.class?
                    new Slot(slot,physical):new SpecialSlot(slot,physical));
            }
        }
    }
    private static final class SpecialSlot extends Slot {
        SpecialSlot(net.minecraft.core.player.inventory.slot.Slot slot,int index){super(slot,index);}
    }
    public static final class PlayerView extends View {PlayerView(MenuAbstract m){super(m);}}
    public static final class ChestView extends View {ChestView(MenuAbstract m){super(m);}}
    public static final class FurnaceView extends View {FurnaceView(MenuAbstract m){super(m);}}
    public static final class CraftView extends View {CraftView(MenuAbstract m){super(m);}}
    private static View view(MenuAbstract menu){
        if(menu==null)return null;
        if(menu instanceof MenuInventory)return new PlayerView(menu);
        if(menu instanceof MenuContainer||menu instanceof MenuDispenser)return new ChestView(menu);
        if(menu instanceof MenuFurnace)return new FurnaceView(menu);
        if(menu instanceof MenuCrafting)return new CraftView(menu);
        return new View(menu);
    }
    public static Container current(Player p){return p==null?null:view(p.containerMenu);}
    public static Container player(Player p){return p==null?null:view(p.inventoryMenu);}
                                                                   
                                                                   
    public static class NativeGui extends GuiContainer {
        public final Screen nativeScreen;
        NativeGui(Screen screen,View view){super(view);nativeScreen=screen;if(screen instanceof ScreenContainerAbstract c){this.xSize=c.xSize;this.ySize=c.ySize;}}
    }
    public static final class NativeInventoryGui extends NativeGui {
        NativeInventoryGui(Screen s,View v){super(s,v);}
    }
    private static Screen lastScreen;private static MenuAbstract lastMenu;
    private static GuiScreen lastFacade;
    public static GuiScreen screen(Minecraft mc){
        if(mc==null||mc.currentScreen==null)return null;
        GuiScreen legacy=com.legacybridge.LegacyGuiBridge.getCurrentScreen(mc);
        if(legacy!=null)return legacy;
        Screen nativeScreen=mc.currentScreen;
        MenuAbstract nativeMenu=mc.thePlayer==null?null:mc.thePlayer.containerMenu;
        if(lastScreen==nativeScreen&&lastMenu==nativeMenu&&lastFacade!=null)return lastFacade;
        GuiScreen facade;
        if(nativeScreen instanceof ScreenContainerAbstract&&nativeMenu!=null){
            View view=view(nativeMenu);
            facade=view instanceof PlayerView?new NativeInventoryGui(nativeScreen,view):new NativeGui(nativeScreen,view);
        }else facade=new GuiScreen();
        facade.setWorldAndResolution(mc,mc.resolution.getScaledWidthScreenCoords(),mc.resolution.getScaledHeightScreenCoords());
        lastScreen=nativeScreen;lastMenu=nativeMenu;return lastFacade=facade;
    }
    public static boolean restore(Minecraft mc,GuiScreen screen){
        if(mc==null||!(screen instanceof NativeGui nativeGui))return false;
        if(mc.thePlayer!=null&&nativeGui.container() instanceof View v)mc.thePlayer.containerMenu=v.nativeMenu;
        mc.displayScreen(nativeGui.nativeScreen);return true;
    }
                                                                          
                                                                             
                                                        
    public static NativeGui nativeFacade(Screen screen){
        return screen==lastScreen&&lastFacade instanceof NativeGui n?n:null;
    }
    public static boolean chest(GuiScreen gui){
        return gui instanceof NativeGui n&&n.container() instanceof ChestView;
    }
    public static ItemStack click(PlayerController controller,int window,int slot,int button,boolean shift,Player p){
        if(controller==null||p==null||p.containerMenu==null||p.containerMenu.containerId!=window)return null;
        InventoryAction action=slot==-999?(button==0?InventoryAction.DROP_HELD_STACK:InventoryAction.DROP_HELD_SINGLE):
            shift?InventoryAction.MOVE_STACK:button==0?InventoryAction.CLICK_LEFT:InventoryAction.CLICK_RIGHT;
        return ItemStack.of(controller.handleInventoryMouseClick(window,action,new int[]{slot},p));
    }
}
