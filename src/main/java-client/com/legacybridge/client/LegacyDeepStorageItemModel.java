package com.legacybridge.client;
import java.awt.Color;
import java.util.Map;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
                                                                               
public final class LegacyDeepStorageItemModel extends ItemModelStandard {
 private final Map<Integer,IconCoordinate> tiers;
 public LegacyDeepStorageItemModel(Item item,Map<Integer,IconCoordinate> tiers){
  super(item);this.tiers=Map.copyOf(tiers);if(tiers.containsKey(0))this.icon=tiers.get(0);
 }
 @Override public IconCoordinate getIcon(Entity entity,ItemStack stack){
  return tiers.getOrDefault((stack.getMetadata()>>>12)&15,this.icon);
 }
 @Override public int getColorFromMeta(int meta){return Color.HSBtoRGB((meta&255)/256f,1f,1f);}
}
