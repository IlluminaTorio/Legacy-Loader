package com.legacybridge.client;

import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModManager;
import com.legacybridge.LegacyPortableWorkbench;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class LegacyPortableInventoryWidgets {
    private static final String ORIGINAL="58e276941b7cb3ce198f9663d96fc6539757c86f48e6d7266d5ad14dee98092c";
    private static final int CRAFT=0x4c425001,FURNACE=0x4c425002;
    private LegacyPortableInventoryWidgets(){}
    public record Active(ButtonElement craft,ButtonElement furnace,Method allowed,Method find,Method craftOpen,Method furnaceOpen) {
        public void refresh(Player p){
            boolean local=p!=null&&!p.isRemoved()&&LegacyPortableWorkbench.localSourceWorld(p.world);
            boolean validCraft=false,validFurnace=false;
            if(local)try{validCraft=Boolean.TRUE.equals(allowed.invoke(null,p));validFurnace=find.invoke(null,p)!=null;}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}
            craft.visible=craft.enabled=validCraft;furnace.visible=furnace.enabled=validFurnace;
        }
    }
    private static final class IconButton extends ButtonElement {
        private final ItemStack icon;
        private ItemElement renderer;
        IconButton(int id,int x,int y,ItemStack icon){super(id,x,y,15,15,"");this.icon=icon;visible=false;enabled=false;}
        @Override public void drawButton(Minecraft m,int mx,int my){
            if(!visible)return;
            if(renderer==null)renderer=new ItemElement(m);
            renderer.render(icon,xPosition,yPosition-(isHovered(mx,my)?1:0));
        }
    }
    private static boolean fits(ScreenInventory screen,int x,int y){
        if(x<0||y<0||x+15>screen.width||y+15>screen.height)return false;
        for(var button:screen.buttons)if(x<button.getX()+button.getWidth()&&x+15>button.getX()&&y<button.getY()+button.getHeight()&&y+15>button.getY())return false;
        for(int i=0;i<15;i++)for(int j=0;j<15;j++)if(screen.getSlotAtPosition(x+i,y+j)!=null)return false;
        return true;
    }
    private static int[] position(ScreenInventory screen,int which){
        int x=screen.width/2+(which==0?40:60),y=screen.height/2-21;
        if(fits(screen,x,y))return new int[]{x,y};
        int right=(screen.width+screen.xSize)/2+3,top=(screen.height-screen.ySize)/2+4;
        for(int[] point:new int[][]{{right,top+which*18},{screen.width/2-12+which*18,top-18},{screen.width/2+40+which*18,top+screen.ySize+3}})if(fits(screen,point[0],point[1]))return point;
        return null;
    }
    public static Active install(ScreenInventory screen,Minecraft m){
        if(screen==null||m==null||m.thePlayer==null||!LegacyPortableWorkbench.localSourceWorld(m.thePlayer.world))return null;
        try{
            var owner=LegacyModManager.loaded().stream().filter(x->x.id.equals("portable_tables")&&x.active()).findFirst().orElse(null);
            if(owner==null||owner.jar.length()!=59485L||owner.classLoader!=LegacyClassLoader.sharedOrNull())return null;
            byte[] raw=Files.readAllBytes(owner.jar.toPath());if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw))))return null;
            ClassLoader l=owner.classLoader;
            Class<?> craft=Class.forName("me.alphamode.portabletables.tables.menus.PortableCraftingMenu",true,l);
            Class<?> furn=Class.forName("me.alphamode.portabletables.tables.menus.PortableFurnaceMenu",true,l);
            Class<?> finder=Class.forName("me.alphamode.portabletables.tables.PortableFurnace",true,l);
            Method allowed=craft.getMethod("lb$portableValid",Player.class),find=finder.getMethod("findFirstFurnace",Player.class);
            Method craftOpen=craft.getMethod("openTable",Player.class,Void.class),furnaceOpen=furn.getMethod("openTable",Player.class,net.minecraft.src.ItemStack.class);
            int[] cp=position(screen,0);if(cp==null)return null;
            var cb=new IconButton(CRAFT,cp[0],cp[1],new ItemStack(Blocks.WORKBENCH,1,0));screen.buttons.add(cb);
            int[] fp=position(screen,1);if(fp==null){screen.buttons.remove(cb);return null;}
            var fb=new IconButton(FURNACE,fp[0],fp[1],new ItemStack(Blocks.FURNACE_STONE_IDLE,1,0));screen.buttons.add(fb);
            Active active=new Active(cb,fb,allowed,find,craftOpen,furnaceOpen);
            cb.setListener(ignored->{try{Player p=m.thePlayer;active.refresh(p);if(cb.enabled)craftOpen.invoke(null,p,null);}catch(ReflectiveOperationException|LinkageError|RuntimeException failure){}});
            fb.setListener(ignored->{try{Player p=m.thePlayer;active.refresh(p);if(fb.enabled){Object item=find.invoke(null,p);if(item!=null)furnaceOpen.invoke(null,p,item);}}catch(ReflectiveOperationException|LinkageError|RuntimeException failure){}});
            active.refresh(m.thePlayer);return active;
        }catch(Exception|LinkageError failure){return null;}
    }
}
