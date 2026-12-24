package net.minecraft.src;

   
                                                                           
                                                                            
                                                                 
   
public abstract class TileEntitySpecialRenderer {

    protected TileEntityRenderer tileEntityRenderer;

    public void setTileEntityRenderer(TileEntityRenderer renderer) {
        this.tileEntityRenderer = renderer;
    }

                                                                                             
    public void bindTextureByName(String path) {
        com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(path);
    }

    public abstract void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTick);
}
