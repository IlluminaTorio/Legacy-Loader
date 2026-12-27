package com.legacybridge.client;

import com.legacybridge.LegacyItemRenderPasses;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.*;





public final class LegacyItemModelPasses extends ItemModelStandard {
 private final LegacyItemRenderPasses.Plan plan;
 public LegacyItemModelPasses(Item item,LegacyItemRenderPasses.Plan plan){super(item);this.plan=plan;}
 private IconCoordinate iconFor(ItemStack stack,int pass){
  try{String id=plan.iconId(plan.icon(stack,pass));return LegacyTextureLookup.find(id);}
  catch(RuntimeException|LinkageError invalid){return null;}
 }
 @Override public IconCoordinate getIcon(Entity entity,ItemStack stack){
  var icon=iconFor(stack,0);return icon!=null?icon:super.getIcon(entity,stack);
 }
 @Override public int getColor(ItemStack stack){try{return plan.color(stack,0);}catch(RuntimeException|LinkageError invalid){return -1;}}
 @Override protected void renderSingle(TessellatorGeneral tess,Entity entity,ItemStack stack,boolean items3d,byte light,int color,float partialTick,boolean mirror){
  try{
   int passes=plan.passes(stack);IconCoordinate[] icons=new IconCoordinate[passes];int[] colors=new int[passes];
   for(int i=0;i<passes;i++){icons[i]=iconFor(stack,i);colors[i]=plan.color(stack,i);}
   if(icons[0]==null){super.renderSingle(tess,entity,stack,items3d,light,color,partialTick,mirror);return;}


   byte packed=itemfullBright?net.minecraft.core.util.helper.LightIndexHelper.lightIndex2i(15,15):light;
   for(int i=0;i<passes;i++)if(icons[i]!=null)renderCoordinate(tess,icons[i],packed,colors[i],items3d,mirror);
  }catch(RuntimeException|LinkageError invalid){super.renderSingle(tess,entity,stack,items3d,light,color,partialTick,mirror);}
 }
}
