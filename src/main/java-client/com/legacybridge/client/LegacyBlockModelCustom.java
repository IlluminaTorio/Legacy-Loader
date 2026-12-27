package com.legacybridge.client;

import java.lang.reflect.Method;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.IBlockAccess;

import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;



















public class LegacyBlockModelCustom<T extends BlockLogic> extends BlockModelStandard<T> {

    private final Object shimBlock;
    private final Object mod;
    private final int modelId;
    private Method renderWorldBlock;
    private boolean methodResolved;
    private boolean warned;
    private static final Object LOCK=new Object();
    private final String rawNamespace;
    private final String providerPrefix;
    private final String futureNamespace;
    private final boolean futureWorldTextureOverride;
    private final boolean originalBetterBlocks;
    private final boolean originalFancyPack;
    private final boolean originalFreeRun;
    private final boolean originalKaevator;
    private final boolean originalRedPower;
    private final boolean originalZipline;
    private final boolean originalShelf;
    private final boolean originalColoredSand;
    private final boolean originalBuildCraftPipe;
    private final boolean originalBuildCraftFrame;
    private Method renderInvBlock;
    private boolean invResolved;
    private Boolean directInventorySupported;
    private final ThreadLocal<net.minecraft.src.RenderBlocks> current=new ThreadLocal<>();

    public LegacyBlockModelCustom(Block<T> block, Object shimBlock, Object mod, int modelId) {
        super(block);
        this.shimBlock = shimBlock;
        this.mod = mod;
        this.modelId = modelId;
        this.originalBetterBlocks=mod!=null&&mod.getClass().getName().equals("mod_BetterBlocks");
        this.originalFancyPack=mod!=null&&mod.getClass().getName().equals("mod_FancyPack");
        this.originalFreeRun=mod!=null&&mod.getClass().getName().equals("mod_FreeRun");
        this.originalKaevator=mod!=null&&java.util.Set.of("mod_Kaevator_UpStairs","mod_Kaevator_Hedges","mod_Kaevator_Corners","mod_Kaevator_IntCorners","mod_Kaevator_Slopes").contains(mod.getClass().getName());
        this.originalZipline=mod!=null&&"mod_zipline".equals(mod.getClass().getName())&&com.legacybridge.LegacyZiplineCompat.tensile(shimBlock);
        this.originalRedPower=mod!=null&&"mod_RedPowerCore".equals(mod.getClass().getName());
        this.originalShelf=mod!=null&&"mod_Shelf".equals(mod.getClass().getName());
        this.originalColoredSand=mod!=null&&"mod_coloredsand".equals(mod.getClass().getName());
        this.originalBuildCraftFrame=LegacyBuildCraftEngineArt.exactFrame(shimBlock,mod);
        this.originalBuildCraftPipe=mod!=null&&"mod_BuildCraftCore".equals(mod.getClass().getName())&&shimBlock!=null
                &&shimBlock.getClass().getName().startsWith("buildcraft.transport.Block")&&shimBlock.getClass().getName().endsWith("Pipe");
        var futureOwner=mod==null?null:com.legacybridge.BridgeRuntime.ownerOfClass(mod.getClass().getName());
        var blockOwner=shimBlock==null?null:com.legacybridge.BridgeRuntime.ownerOfClass(shimBlock.getClass().getName());
        this.futureNamespace=futureOwner!=null&&futureOwner.future!=null&&futureOwner==blockOwner&&futureOwner.id.equals(block.namespaceId().namespace())?futureOwner.id:null;
        boolean worldOverride=false;
        if(futureNamespace!=null)try{worldOverride=shimBlock.getClass().getMethod("getBlockTexture",IBlockAccess.class,int.class,int.class,int.class,int.class).getDeclaringClass()!=net.minecraft.src.Block.class;}catch(ReflectiveOperationException|LinkageError unavailable){}
        this.futureWorldTextureOverride=worldOverride;
        this.rawNamespace=mod!=null&&"mod_PortalGun".equals(mod.getClass().getName())&&"portalgun".equals(block.namespaceId().namespace())?"portalgun":originalZipline?"zipline":com.legacybridge.LegacyConveyorAutomationCompat.renderer(mod)?"conveyor":(originalBuildCraftPipe||originalBuildCraftFrame)?"buildcraftcore":originalColoredSand?"coloredsand":originalRedPower?"redpowercore":originalShelf?"shelf":mod!=null&&"mod_MineFactory".equals(mod.getClass().getName())?"minefactory":originalKaevator?block.namespaceId().namespace():originalFreeRun?"freerun":originalFancyPack?"fancypack":originalBetterBlocks?"betterblocks":mod!=null&&mod.getClass().getName().equals("mod_FCBetterThanWolves")?"fcbetterthanwolves":null;
        var provider="fcbetterthanwolves".equals(rawNamespace)?com.legacybridge.LegacyPrivateBlockAtlas.providerSheet(rawNamespace,shimBlock):null;
        this.providerPrefix=provider==null?null:provider.prefix();
    }




    public static boolean renderNativeTerrainBox(net.minecraft.client.render.tessellator.TessellatorGeneral tess,
            net.minecraft.core.world.WorldSource source,net.minecraft.client.render.block.model.BlockModelStandard<?> model,
            org.joml.primitives.AABBdc bounds,net.minecraft.core.world.pos.TilePosc pos){
        return renderBlocks.renderStandardBlock(tess,source,model,bounds,pos);
    }

    @Override public boolean shouldItemRender3d(){
        return com.legacybridge.LegacyShapeRegistry.customModelItem3D(modelId);
    }



    private Method resolveRenderWorldBlock() {
        if (methodResolved) return renderWorldBlock;
        methodResolved = true;
        for (Method m : mod.getClass().getMethods()) {
            if (!m.getReturnType().equals(Boolean.TYPE)) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length != 7 || p[6] != Integer.TYPE) continue;
            if (!net.minecraft.src.RenderBlocks.class.isAssignableFrom(p[0])) continue;
            if (!IBlockAccess.class.isAssignableFrom(p[1])) continue;
            boolean coords = true;
            for (int i = 2; i <= 4; i++) {
                if (!p[i].equals(Integer.TYPE)) coords = false;
            }
            if (!coords || !net.minecraft.src.Block.class.isAssignableFrom(p[5])) continue;
            String n = m.getName().toLowerCase(java.util.Locale.ROOT);
            if (n.equals("renderworldblock")) {
                m.setAccessible(true);
                renderWorldBlock = m;
                return renderWorldBlock;
            }
        }
        return null;
    }

    @Override
    public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource source,
                          @NotNull TilePosc pos) {
        synchronized(LOCK){
            if(!(shimBlock instanceof net.minecraft.src.Block b))return renderLocked(tessellator,source,pos);
            synchronized(b){
                double a=b.minX,c=b.minY,d=b.minZ,e=b.maxX,f=b.maxY,g=b.maxZ;
                try{return renderLocked(tessellator,source,pos);}
                finally{b.lb$restoreSharedBounds(a,c,d,e,f,g);}
            }
        }
    }
    private boolean renderLocked(TessellatorGeneral tessellator,WorldSource source,TilePosc pos){
        if(shimBlock.getClass().getName().equals("BC_BlockBanner")) return false;
        IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyBlockAccessView(source);



        try {
            if (shimBlock instanceof net.minecraft.src.Block) {
                ((net.minecraft.src.Block) shimBlock).setBlockBoundsBasedOnState(
                                access, pos.x(), pos.y(), pos.z());
            }
        } catch (Throwable ignored) {
        }

        Method m = resolveRenderWorldBlock();
        if (m != null) {
            try {
                net.minecraft.src.RenderBlocks rb = new net.minecraft.src.RenderBlocks(access);
                net.minecraft.src.RenderBlocks.terrainTess = tessellator;
                net.minecraft.src.RenderBlocks.terrainSource = source;
                net.minecraft.src.RenderBlocks.terrainPos = pos;
                net.minecraft.src.RenderBlocks.terrainModel = this;
                current.set(rb);
                if(rawNamespace!=null)net.minecraft.src.Tessellator.beginLegacyTerrain(tessellator,this.block.getLightIndex(source,pos)&255,rawNamespace,providerPrefix);
                try (var lighting=rawNamespace==null?null:com.legacybridge.LegacyTerrainLight.begin(access,pos.x(),pos.y(),pos.z())) {
                    Object r = m.invoke(mod, rb, access,
                                    Integer.valueOf(pos.x()), Integer.valueOf(pos.y()), Integer.valueOf(pos.z()),
                                    shimBlock, Integer.valueOf(modelId));
                    if (rb.terrainBoxes>0||(rawNamespace!=null&&net.minecraft.src.Tessellator.legacyTerrainQuads()>0)||(!originalRedPower&&!originalZipline&&Boolean.TRUE.equals(r))) return true;
                } finally {
                    if(rawNamespace!=null)net.minecraft.src.Tessellator.endLegacyTerrain();
                    current.remove();
                    net.minecraft.src.RenderBlocks.terrainTess = null;
                    net.minecraft.src.RenderBlocks.terrainSource = null;
                    net.minecraft.src.RenderBlocks.terrainPos = null;
                    net.minecraft.src.RenderBlocks.terrainModel = null;
                }
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    com.legacybridge.Logger.warn("[client] custom model renderWorldBlock failed for "
                                    + shimBlock.getClass().getName() + ": " + (t.getCause()!=null?t.getCause():t));
                }
            }
        }



        if(futureNamespace!=null && shimBlock instanceof net.minecraft.src.Block b
                && !b.isOpaqueCube() && !b.renderAsNormalBlock()){
            var tile=source.getTileEntity(pos);
            if(tile!=null && LegacyTileEntityRendererAdapter.ownsFutureTile(tile,futureNamespace))return false;
        }

        try {
            if (shimBlock instanceof net.minecraft.src.Block) {
                net.minecraft.src.Block sb = (net.minecraft.src.Block) shimBlock;
                return renderBlocks.renderStandardBlock(tessellator, source, this,
                                new AABBd(sb.minX, sb.minY, sb.minZ, sb.maxX, sb.maxY, sb.maxZ), pos);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
    private Method resolveInventory(){
        if(invResolved)return renderInvBlock;invResolved=true;
        if(mod==null)return null;
        for(Method m:mod.getClass().getMethods()){
            Class<?>[] p=m.getParameterTypes();if(m.getName().equalsIgnoreCase("RenderInvBlock")&&p.length==4&&m.getReturnType()==Void.TYPE&&net.minecraft.src.RenderBlocks.class.isAssignableFrom(p[0])&&net.minecraft.src.Block.class.isAssignableFrom(p[1])&&p[2]==Integer.TYPE&&p[3]==Integer.TYPE){m.setAccessible(true);return renderInvBlock=m;}
        }
        return null;
    }
    @Override public void renderStandalone(TessellatorGeneral tess,int meta,byte light){
        synchronized(LOCK){
            if(!(shimBlock instanceof net.minecraft.src.Block b)){renderStandaloneLocked(tess,meta,light);return;}
            synchronized(b){
                double a=b.minX,c=b.minY,d=b.minZ,e=b.maxX,f=b.maxY,g=b.maxZ;
                try{renderStandaloneLocked(tess,meta,light);}
                finally{b.lb$restoreSharedBounds(a,c,d,e,f,g);}
            }
        }
    }
    private void renderStandaloneLocked(TessellatorGeneral tess,int meta,byte light){
        if(mod!=null&&"mod_BuildCraftCore".equals(mod.getClass().getName())&&shimBlock!=null
                &&"buildcraft.energy.BlockEngine".equals(shimBlock.getClass().getName())&&resolveInventory()!=null){
            try{
                synchronized(LOCK){
                    var mesh=LegacyBuildCraftEngineArt.capture(()->resolveInventory().invoke(mod,new net.minecraft.src.RenderBlocks(),shimBlock,meta,modelId));
                    if(LegacyBuildCraftEngineArt.draw(tess,mesh,light))return;
                }
            }catch(Throwable failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[client] original BuildCraft engine inventory: "+failure);}}
        }
        if(futureNamespace!=null&&com.legacybridge.LegacyOwnedModelTextures.has(futureNamespace)
                &&shouldItemRender3d()&&resolveInventory()!=null){
            try{
                var mesh=LegacyBuildCraftEngineArt.captureOwned(futureNamespace,()->resolveInventory().invoke(mod,new net.minecraft.src.RenderBlocks(),shimBlock,meta,modelId));
                if(LegacyBuildCraftEngineArt.draw(tess,mesh,light))return;
            }catch(Throwable failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[client] original future owner model: "+failure);}}
        }
        if(originalBuildCraftFrame&&shimBlock instanceof net.minecraft.src.Block b&&resolveInventory()!=null
                &&LegacyInventoryFaces.render(tess,light&255,"buildcraftcore",resolveInventory(),mod,b,meta,modelId))return;
        if(!(originalBetterBlocks||originalFancyPack||originalFreeRun||originalKaevator||originalRedPower||originalShelf)||resolveInventory()==null){
            if(!originalBuildCraftPipe&&shouldItemRender3d()&&shimBlock instanceof net.minecraft.src.Block sb){
                if(directInventorySupported==null)directInventorySupported=LegacyInventoryFaces.supports(resolveInventory(),sb);
                if(directInventorySupported&&LegacyInventoryFaces.render(tess,light&255,
                        rawNamespace!=null?rawNamespace:block.namespaceId().namespace(),providerPrefix,resolveInventory(),mod,sb,meta,modelId))return;
            }
            super.renderStandalone(tess,meta,light);return;
        }
        synchronized(LOCK){



            net.minecraft.src.Block b=(net.minecraft.src.Block)shimBlock;
            double x0=b.minX,y0=b.minY,z0=b.minZ,x1=b.maxX,y1=b.maxY,z1=b.maxZ;
            boolean emitted=false;
            if(!originalRedPower)tess.offsetTranslation(-.5,-.5,-.5);tess.startDrawingQuads();
            try{
                net.minecraft.src.Tessellator.beginLegacyTerrain(tess,light&255,rawNamespace);
                resolveInventory().invoke(mod,new net.minecraft.src.RenderBlocks(),b,meta,modelId);
                emitted=net.minecraft.src.Tessellator.legacyTerrainQuads()>0;
            }catch(Throwable t){if(!warned){warned=true;com.legacybridge.Logger.warn("[client] original legacy inventory render: "+t);}}
            finally{
                net.minecraft.src.Tessellator.endLegacyTerrain();
                b.lb$restoreSharedBounds(x0,y0,z0,x1,y1,z1);
                tess.draw();if(!originalRedPower)tess.offsetTranslation(.5,.5,.5);
            }
            if(!emitted)super.renderStandalone(tess,meta,light);
        }
    }
    private static int betaSide(net.minecraft.core.util.helper.Side side){return switch(side){case BOTTOM->0;case TOP->1;case NORTH->2;case SOUTH->3;case WEST->4;case EAST->5;default->1;};}
    @Override public net.minecraft.client.render.texture.stitcher.IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,net.minecraft.core.util.helper.Side side){
        if(futureNamespace!=null&&shimBlock instanceof net.minecraft.src.Block b){
            try{var rb=current.get();int index=rb==null?-1:rb.overrideBlockTexture;
                if(index<0){int legacySide=betaSide(side);



                    if(futureWorldTextureOverride){IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyBlockAccessView(source);index=b.getBlockTexture(access,pos.x(),pos.y(),pos.z(),legacySide);}
                    else index=b.getBlockTextureFromSideAndMetadata(legacySide,source.getBlockData(pos));}
                var icon=LegacyTextureLookup.find(futureNamespace+":block/legacy_render_tile_"+index);
                if(icon!=null)return icon;
            }catch(RuntimeException|LinkageError ignored){}
        }

        if((originalColoredSand||originalBuildCraftPipe||originalBuildCraftFrame)&&shimBlock instanceof net.minecraft.src.Block b){
            try{var rb=current.get();int index=rb==null?-1:rb.overrideBlockTexture;
                if(index<0){IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyBlockAccessView(source);index=b.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id);}
                var icon=LegacyTextureLookup.find(rawNamespace+":block/legacy_render_tile_"+index);
                if(icon!=null&&icon.getArea()>0)return icon;
            }catch(RuntimeException|LinkageError ignored){}
        }
        return super.getBlockTexture(source,pos,side);
    }




    @Override public org.joml.primitives.AABBdc getBlockBoundsForItemRender(){
        if(originalBuildCraftPipe||originalBuildCraftFrame)return new AABBd(.25,0,.25,.75,1,.75);
        return super.getBlockBoundsForItemRender();
    }
    @Override public int renderLayer(){if(originalColoredSand&&"BlockStainedGlass".equals(shimBlock.getClass().getName())&&shimBlock instanceof net.minecraft.src.Block b&&b.legacyId!=20)return 1;return super.renderLayer();}
    @Override public net.minecraft.client.render.texture.stitcher.IconCoordinate getBlockTextureFromSideAndMetadata(net.minecraft.core.util.helper.Side side,int meta){
        if(providerPrefix!=null&&shimBlock instanceof net.minecraft.src.Block b){
            try{var rb=current.get();int index=rb==null?-1:rb.overrideBlockTexture;
                if(index<0)index=b.getBlockTextureFromSideAndMetadata(betaSide(side),meta);
                var icon=LegacyTextureLookup.find(rawNamespace+":block/"+providerPrefix+index);
                if(icon!=null)return icon;
            }catch(RuntimeException|LinkageError ignored){}
        }

        if(futureNamespace!=null&&shimBlock instanceof net.minecraft.src.Block b){
            try{var rb=current.get();int index=rb==null?-1:rb.overrideBlockTexture;if(index<0)index=b.getBlockTextureFromSideAndMetadata(betaSide(side),meta);
                var icon=LegacyTextureLookup.find(futureNamespace+":block/legacy_render_tile_"+index);if(icon!=null)return icon;
            }catch(RuntimeException|LinkageError ignored){}
        }

        var rb=current.get();
        if(rawNamespace!=null&&(rb!=null||originalBetterBlocks||originalFancyPack||originalFreeRun||originalKaevator||originalShelf||originalColoredSand||originalBuildCraftPipe||originalBuildCraftFrame||"minefactory".equals(rawNamespace)||"conveyor".equals(rawNamespace))&&shimBlock instanceof net.minecraft.src.Block b){
            int index=rb==null?-1:rb.overrideBlockTexture;
            if(index<0){int legacySide=switch(side){case BOTTOM->0;case TOP->1;case NORTH->2;case SOUTH->3;case WEST->4;case EAST->5;default->1;};
                index=b.getBlockTextureFromSideAndMetadata(legacySide,meta);}
            var icon=LegacyTextureLookup.find(rawNamespace+":block/legacy_render_tile_"+index);
            if(icon!=null)return icon;
        }
        return super.getBlockTextureFromSideAndMetadata(side,meta);
    }

}
