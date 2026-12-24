package net.minecraft.src;
                                                                                    
public class BlockSandStone extends Block {
    public BlockSandStone(int id){super(id,192,Material.rock);}
    @Override public int getBlockTextureFromSide(int side){return side==1?blockIndexInTexture-16:side==0?blockIndexInTexture+16:blockIndexInTexture;}
}
