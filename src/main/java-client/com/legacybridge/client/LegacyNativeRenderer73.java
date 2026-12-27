package com.legacybridge.client;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.util.helper.LightIndexHelper;
public final class LegacyNativeRenderer73 {
    private LegacyNativeRenderer73(){}
    public static void scaleMobModel(float x,float y,float z){GLRenderer.modelM4f().scale(x,y,z);}
    public static TessellatorGeneral currentTessellator(){return GLRenderer.getTessellator();}
    public static boolean bindAtlas(AtlasStitcher atlas){
        boolean bound=atlas.colorTexture.bind();
        LegacyGL11.noteExternalTexture(atlas.colorTexture);
        return bound;
    }
    public static void renderAsItemEntity(net.minecraft.client.render.item.model.ItemModel model,TessellatorGeneral tess,net.minecraft.core.entity.Entity entity,java.util.Random random,net.minecraft.core.item.ItemStack stack,int copies,float yaw,float brightness,float partialTick){
        if(model==null||stack==null||copies<=0)return;


        try(var scope=LegacyGL11.isolateEntityRender()){
            GLRenderer.setShader(Shaders.ITEM);
            GLRenderer.textureM4f().identity();
            GLRenderer.setColor4f(brightness,brightness,brightness,1);
            GLRenderer.globalSetUniforms(Shaders.ITEM);
            boolean threeD=net.minecraft.client.option.GameSettings.ITEMS_3D.value;
            int age=entity instanceof net.minecraft.core.entity.EntityItem e?e.age:0;
            model.renderItemEntity(tess,stack,threeD,copies,age,yaw,GLRenderer.getLightIndex(),partialTick);
        }
    }
    private abstract static class SharedBlockModelAccess extends net.minecraft.client.render.block.model.BlockModelStandard<net.minecraft.core.block.BlockLogic> {
        SharedBlockModelAccess(net.minecraft.core.block.Block<net.minecraft.core.block.BlockLogic> block){super(block);}
        static net.minecraft.client.render.block.model.RenderBlocks shared(){return renderBlocks;}
    }
    public static net.minecraft.client.render.block.model.RenderBlocks sharedRenderBlocks(){return SharedBlockModelAccess.shared();}
    public static void renderBlockWithBounds(net.minecraft.client.render.block.model.BlockModelStandard<?> model,TessellatorGeneral tess,org.joml.primitives.AABBd bounds,int meta,float brightness,float alpha,Integer coord){
        byte light=coord==null?GLRenderer.getLightIndex():coord==-1?(byte)-1:LightIndexHelper.lightIndex2i((coord>>>20)&15,(coord>>>4)&15);
        try(var scope=LegacyGL11.isolateEntityRender()){
            GLRenderer.setShader(Shaders.ITEM);
            GLRenderer.textureM4f().identity();



            GLRenderer.globalSetUniforms(Shaders.ITEM);
            TextureRegistry.worldAtlas.bind();
            model.renderBlockWithBounds(tess,bounds,meta,light,0xffffffff);
        }
    }
    public static void renderBlockOnInventory(BlockModel<?> model,TessellatorGeneral tess,int meta,float brightness,Integer coord){
        renderBlockOnInventory(model,tess,meta,brightness,1,coord);
    }
    public static void renderBlockOnInventory(BlockModel<?> model,TessellatorGeneral tess,int meta,float brightness,float alpha,Integer coord){
        byte light=coord==null?GLRenderer.getLightIndex():coord==-1?(byte)-1:LightIndexHelper.lightIndex2i((coord>>>20)&15,(coord>>>4)&15);
        try(var scope=LegacyGL11.isolateEntityRender()){
            GLRenderer.setShader(Shaders.ITEM);
            GLRenderer.textureM4f().identity();
            GLRenderer.setColor4f(brightness,brightness,brightness,alpha);
            GLRenderer.globalSetUniforms(Shaders.ITEM);
            TextureRegistry.worldAtlas.bind();
            model.renderStandalone(tess,meta,light);
        }
    }
}
