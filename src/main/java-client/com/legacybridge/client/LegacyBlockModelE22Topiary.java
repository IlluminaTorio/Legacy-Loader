package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.world.pos.TilePos;
import com.legacybridge.LegacyIdMap;
import org.joml.primitives.AABBd;

                                                                          
                                                                            
                                                                              
public final class LegacyBlockModelE22Topiary<T extends BlockLogic> extends BlockModelStandard<T> {
    private final boolean leaves;
    private final Part log,oak,pine,birch;
    private static final AABBd CORE=new AABBd(.25,.25,.25,.75,.75,.75),FULL=new AABBd(0,0,0,1,1,1),ITEM_LOG=new AABBd(.15,.15,.15,.85,.85,.85);
    private static final AABBd[] LINK={new AABBd(0,.25,.25,.25,.75,.75),new AABBd(.75,.25,.25,1,.75,.75),new AABBd(.25,0,.25,.75,.25,.75),new AABBd(.25,.75,.25,.75,1,.75),new AABBd(.25,.25,0,.75,.75,.25),new AABBd(.25,.25,.75,.75,.75,1)};
    private static final int[][] DELTA={{-1,0,0},{1,0,0},{0,-1,0},{0,1,0},{0,0,-1},{0,0,1}};
    public LegacyBlockModelE22Topiary(Block<T> block,boolean leaves){super(block);this.leaves=leaves;log=new Part(Blocks.LOG_OAK,false);oak=new Part(Blocks.LEAVES_OAK,true);pine=new Part(Blocks.LEAVES_PINE,true);birch=new Part(Blocks.LEAVES_BIRCH,true);}
    private static IconCoordinate tile(int i){return TextureRegistry.getTexture("2by2:block/legacy_render_tile_"+i);}
    private static int sprite(boolean foliage,Side side,int meta){if(foliage)return (meta&3)==1?132:52;if(side==Side.BOTTOM||side==Side.TOP)return 21;return meta==1?116:meta==2?117:20;}
    private static class Part extends BlockModelStandard<BlockLogic>{
        private final boolean foliage;
        @SuppressWarnings("unchecked") Part(Block<?> b,boolean foliage){super((Block<BlockLogic>)b);this.foliage=foliage;}
        @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){return tile(sprite(foliage,side,meta));}
    }
    private Part leaf(int meta){return (meta&3)==1?pine:(meta&3)==2?birch:oak;}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){return tile(sprite(leaves,side,meta));}
    @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc p){
        boolean result=false;int meta=world.getBlockData(p);
        for(int i=0;i<6;i++){
            int[] d=DELTA[i];TilePos neighborPos=new TilePos(p.x()+d[0],p.y()+d[1],p.z()+d[2]);Block<?> other=world.getBlockType(neighborPos);
            if(other==null||other==Blocks.AIR)continue;int id=LegacyIdMap.legacyBlockId(other);
            if(other.getLogic().isSolidRender()||id==18||net.minecraft.src.Block.trunkList.contains(id)&&id!=17||!leaves&&i==3&&id==32)
                result|=renderBlocks.renderStandardBlock(t,world,log,LINK[i],p);
        }
        result|=renderBlocks.renderStandardBlock(t,world,log,CORE,p);
        if(leaves)result|=renderBlocks.renderStandardBlock(t,world,leaf(meta),FULL,p);
        return result;
    }
    @Override public void renderStandalone(TessellatorGeneral t,int meta,byte light){
        t.offsetTranslation(-.5,-.5,-.5);
        try{if(leaves)leaf(meta).renderBlockWithBounds(t,FULL,meta,light,leaf(meta).getStandaloneTintColor(meta));log.renderBlockWithBounds(t,ITEM_LOG,meta,light,0xffe6e6e6);}finally{t.offsetTranslation(.5,.5,.5);}
    }
}
