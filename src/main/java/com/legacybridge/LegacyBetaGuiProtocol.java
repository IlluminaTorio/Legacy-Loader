package com.legacybridge;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.src.GuiContainer;
public final class LegacyBetaGuiProtocol {
    private LegacyBetaGuiProtocol(){}
    public static final String HELLO="LL:BetaGuiHello", OPEN="LL:BetaGuiOpen", CLICK="LL:BetaGuiClick", DATA="LL:BetaGuiData";
    public static final String BNB_WHEEL_SCREEN="paulevs.bnb.gui.screen.SpinningWheelScreen";
    public static final int BNB_WHEEL_PROGRESS=60000;
    public static boolean namedWheel(String name,TileEntity tile){
        if(!BNB_WHEEL_SCREEN.equals(name)||tile==null||!tile.getClass().getName().equals("paulevs.bnb.block.entity.SpinningWheelBlockEntity"))return false;
        var owner=BridgeRuntime.ownerOfClass(tile.getClass().getName());return owner!=null&&"bnb".equals(owner.id)&&"babric".equals(owner.kind)&&owner.classLoader==tile.getClass().getClassLoader()&&com.legacybridge.bridge.LegacyBnbTerrain.verified(owner.jar);
    }
    public static net.minecraft.src.Container wheelContainer(net.minecraft.core.entity.player.Player player,TileEntity tile)throws ReflectiveOperationException{
        if(!namedWheel(BNB_WHEEL_SCREEN,tile))throw new IllegalArgumentException("Unverified wheel");
        var type=Class.forName("paulevs.bnb.gui.container.SpinningWheelContainer",true,tile.getClass().getClassLoader());
        return (net.minecraft.src.Container)type.getConstructor(net.minecraft.src.InventoryPlayer.class,tile.getClass()).newInstance(net.minecraft.src.InventoryPlayer.viewOf(player),tile);
    }
    public static String wheelFingerprint(TileEntity tile)throws java.io.IOException{
        if(!namedWheel(BNB_WHEEL_SCREEN,tile))throw new java.io.IOException("Unverified source wheel");
        return LegacyArchiveCache.fingerprint(BridgeRuntime.ownerOfClass(tile.getClass().getName()).jar.toPath());
    }
    public static int wheelProcess(TileEntity tile)throws ReflectiveOperationException{
        if(!namedWheel(BNB_WHEEL_SCREEN,tile))return -1;var field=tile.getClass().getDeclaredField("process");field.setAccessible(true);return field.getInt(tile);
    }
    public static void wheelProgress(TileEntity tile,int value)throws ReflectiveOperationException{
        if(namedWheel(BNB_WHEEL_SCREEN,tile)&&value>=0&&value<=200)tile.getClass().getMethod("setProcess",int.class).invoke(tile,value);
    }
    public static boolean allowed(Class<?> gui,TileEntity tile){
        if(gui==null||tile==null||!GuiContainer.class.isAssignableFrom(gui)||gui.getClassLoader()!=tile.getClass().getClassLoader())return false;
        if(namedWheel(gui.getName(),tile))return BridgeRuntime.ownerOfClass(gui.getName())==BridgeRuntime.ownerOfClass(tile.getClass().getName());
        if(!(gui.getClassLoader() instanceof LegacyClassLoader)||!gui.getPackageName().equals(tile.getClass().getPackageName())||!gui.getSimpleName().startsWith("Gui"))return false;
        var guiOwner=BridgeRuntime.ownerOfClass(gui.getName());
        return guiOwner!=null&&guiOwner==BridgeRuntime.ownerOfClass(tile.getClass().getName())&&guiOwner.jar!=null&&guiOwner.jar.isFile()&&constructor(gui,tile)!=null;
    }
    public static java.lang.reflect.Constructor<?> constructor(Class<?> gui,TileEntity tile){
        java.lang.reflect.Constructor<?> match=null;
        for(var c:gui.getConstructors()){
            var a=c.getParameterTypes();
            if(a.length!=2&&a.length!=3)continue;
            if(a[0]!=net.minecraft.src.InventoryPlayer.class&&a[0]!=net.minecraft.src.IInventory.class)continue;
            if(a.length==3&&a[1]!=net.minecraft.core.world.World.class)continue;
            if(!a[a.length-1].isInstance(tile))continue;
            if(match!=null)return null;
            match=c;
        }
        return match;
    }
    public static String fingerprint(Class<?> gui)throws java.io.IOException{var owner=BridgeRuntime.ownerOfClass(gui.getName());if(owner==null||owner.jar==null)throw new java.io.IOException("Missing original source archive");return LegacyArchiveCache.fingerprint(owner.jar.toPath());}
    public static GuiContainer construct(Class<?> gui,net.minecraft.core.entity.player.Player player,TileEntity tile)throws ReflectiveOperationException{
        if(namedWheel(gui.getName(),tile)){
            var container=wheelContainer(player,tile);return (GuiContainer)gui.getConstructor(container.getClass()).newInstance(container);
        }
        var c=constructor(gui,tile);if(c==null)throw new NoSuchMethodException(gui.getName());
        var inventory=net.minecraft.src.InventoryPlayer.viewOf(player);
        return (GuiContainer)(c.getParameterCount()==2?c.newInstance(inventory,tile):c.newInstance(inventory,player.world,tile));
    }
}
