package net.minecraft.src;

public class MaterialLiquid extends Material {
    public MaterialLiquid(MapColor color){
        super(color);
        setIsGroundCover();
        setNoPushMobility();
    }
    @Override public boolean isLiquid(){return true;}
    @Override public boolean getIsLiquid(){return true;}
    @Override public boolean isSolid(){return false;}
    @Override public boolean getIsSolid(){return false;}
    @Override public boolean blocksMotion(){return false;}
}
