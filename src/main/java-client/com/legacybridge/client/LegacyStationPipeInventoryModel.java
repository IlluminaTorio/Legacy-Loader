package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyStationPipeArt;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBdc;
import org.useless.dragonfly.DisplayPos;
import java.lang.invoke.MethodHandles;
import java.util.Set;



public final class LegacyStationPipeInventoryModel<T extends BlockLogic> extends BlockModel<T> {
    private static final String P="net.danygames2014.buildcraft.block.";
    private static final String IDENTIFIER="net.modificationstation.stationapi.api.util.Identifier";
    private static final Set<String> TYPES=Set.of(P+"PipeBlock",P+"DiamondPipeBlock");
    private final BlockModel<T> previous;
    private final BlockModelStandard<T> standalone;
    private final IconCoordinate icon;
    private final String sourceId,nativeAlias;

    private LegacyStationPipeInventoryModel(Block<T> block,BlockModel<T> previous,IconCoordinate icon,String sourceId,String nativeAlias){
        super(block);this.previous=previous;this.icon=icon;this.sourceId=sourceId;this.nativeAlias=nativeAlias;


        this.standalone=new BlockModelStandard<>(block);
        this.standalone.setAllTextures(icon);
        this.standalone.withCustomItemBounds(.25,0,.25,.75,1,.75);
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    public static Object wrap(Block<?> block,Object source,Object previous){
        if(!(previous instanceof BlockModel<?> model)||!(source instanceof net.minecraft.src.Block shim)||block==null
                ||!TYPES.contains(shim.getClass().getName())||shim.handle()!=block||net.minecraft.src.Block.shimOf(block)!=shim
                ||!block.namespaceId().toString().startsWith("buildcraft:block/"))return previous;
        ClassLoader loader=shim.getClass().getClassLoader();
        if(!LegacyStationPipeArt.active(loader))return previous;
        try{
            var owner=BridgeRuntime.ownerOfClass(shim.getClass().getName());
            if(owner==null||!owner.active()||!"buildcraft".equals(owner.id)||owner.classLoader!=loader)return previous;
            Class<?> exact=Class.forName(P+"PipeBlock",false,loader),ids=Class.forName(IDENTIFIER,false,loader);
            if(exact.getClassLoader()!=loader||ids.getClassLoader()!=loader||!exact.isInstance(shim))return previous;



            if(shim.getClass()!=exact&&shim.getClass()!=Class.forName(P+"DiamondPipeBlock",false,loader))return previous;
            Object id=MethodHandles.privateLookupIn(exact,MethodHandles.lookup()).findGetter(exact,"texture",ids).invoke(shim);
            if(id==null||id.getClass()!=ids)return previous;
            String authored=id.toString(),alias=LegacyStationPipeArt.alias(loader,authored);
            if(alias==null||!TextureRegistry.hasTexture(alias))return previous;
            IconCoordinate actual=TextureRegistry.getTexture(alias);
            if(actual==null||actual.getArea()<=0||actual.width<=0||actual.width!=actual.height
                    ||actual.parentAtlas!=TextureRegistry.worldAtlas||actual.namespaceId==null||!alias.equals(actual.namespaceId.toString()))return previous;
            return new LegacyStationPipeInventoryModel((Block)block,(BlockModel)model,actual,authored,alias);
        }catch(Throwable failure){
            if(failure instanceof VirtualMachineError vm)throw vm;
            if(failure instanceof ThreadDeath death)throw death;
            Logger.warn("[stationapi] Original source pipe inventory model unavailable for "+block.namespaceId()+": "+failure);
            return previous;
        }
    }


    public String sourceTextureId(){return sourceId;}
    public String nativeTextureAlias(){return nativeAlias;}
    public AABBdc authoredInventoryBounds(){return standalone.getBlockBoundsForItemRender();}
    public IconCoordinate authoredInventoryTexture(Side side,int meta){return standalone.getBlockTextureFromSideAndMetadata(side,meta);}
    public BlockModel<T> previousWorldModel(){return previous;}
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){return previous.render(tess,world,pos);}
    @Override public boolean renderNoCulling(TessellatorGeneral tess,WorldSource world,TilePosc pos){return previous.renderNoCulling(tess,world,pos);}
    @Override public boolean renderWithOverrideTexture(TessellatorGeneral tess,WorldSource world,TilePosc pos,IconCoordinate override){return previous.renderWithOverrideTexture(tess,world,pos,override);}
    @Override public void renderStandalone(TessellatorGeneral tess,int meta,byte light){standalone.renderStandalone(tess,meta,light);}
    @Override public boolean shouldItemRender3d(){return true;}
    @Override public DisplayPos getItemDisplayPos(String name){return previous.getItemDisplayPos(name);}
    @Override public int renderLayer(){return previous.renderLayer();}
    @Override public IconCoordinate getParticleTexture(Side side,int meta){return previous.getParticleTexture(side,meta);}
    @Override public IconCoordinate getOverlayTexture(int meta){return icon;}
    @Override public int particleColorIndex(WorldSource world,TilePosc pos,Side side,int data){return previous.particleColorIndex(world,pos,side,data);}
    @Override public void onWorldChanged(World world){previous.onWorldChanged(world);}
    @Override public boolean isRetro(){return previous.isRetro();}
    @Override public long getPositionalSeed(TilePosc pos){return previous.getPositionalSeed(pos);}
}
