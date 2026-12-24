package com.legacybridge.client;

import org.joml.Matrix4f;
import org.joml.Math;

import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;

   
                                                       
  
                                                                             
                                                                             
                                                                            
                                                                         
                                                                           
                                                                          
                                             
   
public class LegacyItemModelBlock3D extends ItemModelStandard {

    private static final java.util.Random RANDOM = new java.util.Random();

    private final Block block;
                                                                   
                                                                        
                                                                            
                                                           
    private final boolean ic2MachineGui;
                                                                         
                                                                           
    private final ItemModelStandard torchGui;

                                                                              
                                                                              
                                                                           
                                                                          
                                                                   
    private BlockModel blockModel;
    private boolean blockModelResolved;

    public LegacyItemModelBlock3D(Item item, Block block) {
        super(item);
        this.block = block;
        Object logic = block.getLogic();
        if (logic instanceof net.minecraft.src.BlockLogicLegacy) {
            logic = ((net.minecraft.src.BlockLogicLegacy) logic).legacyBlock;
        }
        this.ic2MachineGui = com.legacybridge.LegacyContentRegistry.isIc2MachineBlock(logic)
                || (block.namespaceId().toString().startsWith("train:")&&logic!=null&&"BlockDistil".equals(logic.getClass().getName()));
        this.torchGui = logic instanceof net.minecraft.src.Block
                && "torch".equals(((net.minecraft.src.Block) logic).lb$shapeTag())
                ? new ItemModelStandard(item).setIcon(block.namespaceId()).setFullBright()
                : null;
    }

    private BlockModel blockModel() {
        if (blockModelResolved) return blockModel;
        try {
            blockModel = BlockModelDispatcher.getInstance().getDispatch(block);
        } catch (Throwable ignored) {
        }
        if (blockModel != null) blockModelResolved = true;
        return blockModel;
    }

    private boolean is3d() {
        BlockModel m = blockModel();
        try {
            return m != null && m.shouldItemRender3d();
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public IconCoordinate getIcon(Entity entity, ItemStack stack) {
        BlockModel m = blockModel();
        if (m == null) return super.getIcon(entity, stack);
        try {
            IconCoordinate icon = m.getOverlayTexture(stack == null ? 0 : stack.getMetadata());
            if (icon != null) return icon;
        } catch (Throwable ignored) {
        }
        return super.getIcon(entity, stack);
    }

    @Override
    public org.useless.dragonfly.DisplayPos getDisplayPos(String pos) {
        BlockModel m = blockModel();
        if (is3d()) {
            try {
                org.useless.dragonfly.DisplayPos display = m.getItemDisplayPos(pos);
                if (ic2MachineGui && "gui".equals(pos)) {
                                                                          
                                                                              
                    return new org.useless.dragonfly.DisplayPos(
                            display.tx, display.ty, display.tz,
                            display.rx, -45.0f, display.rz,
                            display.sx, display.sy, display.sz);
                }
                return display;
            } catch (Throwable ignored) {
            }
        }
        return super.getDisplayPos(pos);
    }

    @Override
    public int getColor(ItemStack stack) {
        try {
            return net.minecraft.client.render.block.color.BlockColorDispatcher.getInstance()
                    .getDispatch(block).getFallbackColor(stack == null ? 0 : stack.getMetadata(), 0);
        } catch (Throwable t) {
            return 0xFFFFFF;
        }
    }

                                                                         
                                                                        
                                                                             
                                                                           
                                                                             
                                                                           
                                                    
    @Override
    protected void renderSingle(net.minecraft.client.render.tessellator.TessellatorGeneral tess,
                                Entity entity, ItemStack stack, boolean noShade,
                                byte tint, int color, float scale, boolean guiLighting) {
        BlockModel m = blockModel();
        if (!is3d()) {
            super.renderSingle(tess, entity, stack, noShade, tint, color, scale, guiLighting);
            return;
        }
        TextureRegistry.worldAtlas.bind();
        m.renderStandalone(tess, stack == null ? 0 : stack.getMetadata(), tint);
    }

                                                                        
                                                                     
                                                                            
                                                                                 
    @Override
    public void render(net.minecraft.client.render.tessellator.TessellatorGeneral tess,
                       Entity entity, ItemStack stack, String pos,
                       boolean items3d, int count, byte lightIndex, float partialTick, boolean leftHanded) {
        if (!is3d()) {
            super.render(tess, entity, stack, pos, items3d, count, lightIndex, partialTick, leftHanded);
            return;
        }
        RANDOM.setSeed(187L);
        GLRenderer.setShader(Shaders.ITEM);
        org.useless.dragonfly.DisplayPos dp = getDisplayPos(pos);
        Matrix4f m = GLRenderer.modelM4f();
        m.translate(leftHanded ? -dp.tx : dp.tx, dp.ty, dp.tz);
        m.rotateX(Math.toRadians(dp.rx));
        m.rotateY(Math.toRadians(leftHanded ? -dp.ry : dp.ry));
        m.rotateZ(Math.toRadians(leftHanded ? -dp.rz : dp.rz));
        m.scale(dp.sx, dp.sy, dp.sz);
        for (int i = 0; i < count; i++) {
            float bx = 0f, by = 0f, bz = 0f;
            if (i > 0) {
                bx = (RANDOM.nextFloat() * 2.0f - 1.0f) * 0.2f / dp.sx;
                by = (RANDOM.nextFloat() * 2.0f - 1.0f) * 0.2f / dp.sy;
                bz = (RANDOM.nextFloat() * 2.0f - 1.0f) * 0.2f / dp.sz;
            }
            m.translate(bx, by, bz);
            renderSingle(tess, entity, stack, items3d, lightIndex, getColor(stack), partialTick, leftHanded);
            m.translate(-bx, -by, -bz);
        }
    }

                                                                           
                                                                             
    @Override
    public void renderGui(net.minecraft.client.render.tessellator.TessellatorGeneral tess,
                          Entity entity, ItemStack stack, int x, int y, byte flags, float z) {
        if (torchGui != null) {
            torchGui.renderGui(tess, entity, stack, x, y, flags, z);
            return;
        }
        if (!is3d()) {
            super.renderGui(tess, entity, stack, x, y, flags, z);
            return;
        }
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.ITEM);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.enableState(State.CULL_FACE);
        Matrix4f m = GLRenderer.modelM4f();
        m.translate((float) (x + 8), (float) (y + 8), 8.0f);
        m.scale(16.0f, -16.0f, 16.0f);
        render(tess, entity, stack, "gui", false, 1, flags, z, false);
        GLRenderer.popFrame();
    }

                                                                            
                                                                                  
    @Override
    public void renderItemEntity(net.minecraft.client.render.tessellator.TessellatorGeneral tess,
                                 ItemStack stack, boolean items3d, int clusterSize, int ticks,
                                 float yaw, byte lightIndex, float partialTick) {
        if (!is3d()) {
            super.renderItemEntity(tess, stack, items3d, clusterSize, ticks, yaw, lightIndex, partialTick);
            return;
        }
        GLRenderer.enableState(State.BLEND);
        GLRenderer.modelM4f().rotateY(Math.toRadians(yaw));
        render(tess, null, stack, "ground", items3d, clusterSize, lightIndex, partialTick, false);
        GLRenderer.disableState(State.BLEND);
    }
}
