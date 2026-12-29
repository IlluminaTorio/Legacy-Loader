package com.legacybridge.bridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.block.*;
import net.minecraft.core.data.gamerule.GameRules;
import org.joml.primitives.AABBd;
public final class LegacyEarlySwim {
    private LegacyEarlySwim(){}
    public static final String HELLO="LB73:SwimHello", INPUT="LB73:SwimInput", STATE="LB73:SwimState";
    public static boolean dedicated(){return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER;}

    private static volatile java.lang.reflect.Method enabled;
    public static boolean active(){
        var mod=net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("better_with_aquatic");
        if(mod.isEmpty()||!mod.get().getMetadata().getVersion().getFriendlyString().equals("4.4.0-7.2"))return false;
        try{
            var m=enabled;
            if(m==null){m=Class.forName("baguchan.better_with_aquatic.BetterWithAquatic").getMethod("isEnableSwim");enabled=m;}
            return Boolean.TRUE.equals(m.invoke(null));
        }catch(ReflectiveOperationException|LinkageError e){return false;}
    }
    public static boolean resize(Player p,boolean swimming){return resize(p,swimming,true);}


    public static boolean resize(Player p,boolean swimming,boolean checkClearance){
        float width=.6F;
        boolean dwarf=p.world.getGameRuleValue(GameRules.DWARF_MODE);
        float height=swimming?.6F:dwarf?(p.isSneaking()?.5F:.8F):(p.isSneaking()?1.5F:1.8F);
        if(checkClearance&&!swimming&&height>p.bbHeight){
            var box=new AABBd(p.bb.minX,p.bb.minY,p.bb.minZ,p.bb.maxX,p.bb.minY+height,p.bb.maxZ);
            if(!p.world.getCollidingSolidBlockBoundingBoxes(p,box).isEmpty())return true;
        }
        p.bbWidth=width;p.bbHeight=height;p.setBounds();
        return swimming;
    }
    public static Block<?> oldBlock(World w,int x,int y,int z){Block<?> b=w.getBlock(x,y,z);return b==Blocks.AIR?null:b;}
}
