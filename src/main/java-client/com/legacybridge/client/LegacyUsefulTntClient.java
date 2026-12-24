package com.legacybridge.client;
import net.minecraft.client.render.block.model.*;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.entity.*;
                                                                             
                                                                      
public final class LegacyUsefulTntClient {
 private static volatile long renders;
 private static boolean warned;
 public static long renders(){return renders;}
 public static boolean render(TessellatorGeneral tess,Entity entity,Object legacy,double x,double y,double z,float partial){
  if(legacy==null||!entity.getClass().getName().startsWith("usefulTNT."))return false;
  if("usefulTNT.RenderFlyingBlock".equals(legacy.getClass().getName()))return renderFlying(tess,entity,x,y,z,partial);
  if(!(entity instanceof EntityPrimedTNT tnt)||!"usefulTNT.RenderSmartTNT".equals(legacy.getClass().getName()))return false;
  try{
   Object value=entity.getClass().getMethod("GetBlock").invoke(entity);
   if(!(value instanceof net.minecraft.src.Block block)||block.handle()==null)return false;
   int meta=0;
   if("usefulTNT.EntityCubeTNT".equals(entity.getClass().getName())){var f=entity.getClass().getDeclaredField("length");f.setAccessible(true);int len=f.getInt(entity);meta=len==5?1:len==2?2:0;}
   var model=(BlockModel<?>)BlockModelDispatcher.getInstance().getDispatch(block.handle());
   if(model==null)return false;
   GLRenderer.pushFrame();try{
    GLRenderer.modelM4f().translate((float)x,(float)y,(float)z);
    if(tnt.fuse-partial+1f<10f){float f=Math.max(0,Math.min(1,1f-(tnt.fuse-partial+1f)/10f));f*=f;f*=f;float scale=1f+f*.3f;GLRenderer.modelM4f().scale(scale,scale,scale);}
    TextureRegistry.worldAtlas.bind();
    model.renderStandalone(tess,meta,entity.getLightIndex(partial));
    if(tnt.fuse/5%2==0){GLRenderer.pushFrame();try{
     GLRenderer.setShader(Shaders.COLOR_WORLD);GLRenderer.globalSetLightEnabled(false);GLRenderer.enableState(State.BLEND);
     GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.DST_ALPHA);
     GLRenderer.setColor4f(1,1,1,(1f-(tnt.fuse-partial+1f)/100f)*.8f);
     model.renderStandalone(tess,meta,entity.getLightIndex(partial));
     GLRenderer.setColor4f(1,1,1,1);GLRenderer.disableState(State.BLEND);GLRenderer.globalSetLightEnabled(true);
    }finally{GLRenderer.popFrame();}}
   }finally{GLRenderer.popFrame();}
   renders++;return true;
  }catch(Exception|LinkageError failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[usefultnt] native block entity render "+failure);}return false;}
 }
 private static boolean renderFlying(TessellatorGeneral tess,Entity entity,double x,double y,double z,float partial){
  try{
   int id=entity.getClass().getField("blockID").getInt(entity),meta=entity.getClass().getField("metadata").getInt(entity);
   net.minecraft.core.block.Block<?> nativeBlock=null;
   if(id>=0&&id<net.minecraft.src.Block.blocksList.length){var source=net.minecraft.src.Block.blocksList[id];if(source!=null)nativeBlock=source.handle();}
   if(nativeBlock==null&&com.legacybridge.VanillaBlocks.byLegacyId(id) instanceof net.minecraft.core.block.Block<?> b)nativeBlock=b;
   if(nativeBlock==null)return false;
   var model=(BlockModel<?>)BlockModelDispatcher.getInstance().getDispatch(nativeBlock);if(model==null)return false;
   GLRenderer.pushFrame();try{GLRenderer.modelM4f().translate((float)x,(float)y,(float)z);TextureRegistry.worldAtlas.bind();model.renderStandalone(tess,meta,entity.getLightIndex(partial));}finally{GLRenderer.popFrame();}
   renders++;return true;
  }catch(Exception|LinkageError failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[usefultnt] native flying block render "+failure);}return false;}
 }
}
