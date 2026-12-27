package cpw.mods.fml.client;

public abstract class FMLTextureFX extends net.minecraft.src.TextureFX {
    protected int tileSizeBase=16,tileSizeSquare=256,tileSizeMask=15,tileSizeSquareMask=255;
    protected boolean errored;
    protected FMLTextureFX(int index) { super(index); }
    protected void setup() {
        tileSizeSquare=tileSizeBase*tileSizeBase;
        tileSizeMask=tileSizeBase-1;
        tileSizeSquareMask=tileSizeSquare-1;
        imageData=new byte[tileSizeSquare*4];
    }
    public boolean getErrored(){return errored;}
    public void setErrored(boolean value){errored=value;}
}
