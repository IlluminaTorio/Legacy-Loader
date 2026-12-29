package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.*;
public final class LegacyBlockModelBnbSandstone<T extends BlockLogic> extends BlockModelStandard<T> {
    public LegacyBlockModelBnbSandstone(Block<T> block,String id){
        super(block);String[] names={"down","up","north","south","west","east"};for(int i=0;i<6;i++)setTex(id+"_"+names[i],Side.fromId(i));
    }
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        if(side!=Side.BOTTOM&&side!=Side.TOP){
            Block<?> above=source.getBlockType(new TilePos(pos.x(),pos.y()+1,pos.z()));
            if(above==this.block||above!=null&&above.namespaceId().toString().equals("bnb:block/soul_sandstone_stairs"))return getBlockTextureFromSideAndMetadata(Side.BOTTOM,0);
        }
        return super.getBlockTexture(source,pos,side);
    }
}
