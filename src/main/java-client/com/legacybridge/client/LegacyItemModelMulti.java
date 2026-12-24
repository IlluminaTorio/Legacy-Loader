package com.legacybridge.client;

import java.util.Map;

import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

   
                                                             
  
                                                                              
                                                                              
                                                                                  
                                                                                 
                              
  
                                                                            
                                                                             
                                                                        
   
public class LegacyItemModelMulti extends ItemModelStandard {

    private final Map<Integer, IconCoordinate> iconsByMeta;

    public LegacyItemModelMulti(Item item, Map<Integer, IconCoordinate> iconsByMeta) {
        super(item);
        this.iconsByMeta = iconsByMeta;
                                                                           
                                                                        
        IconCoordinate base = iconsByMeta.get(Integer.valueOf(0));
        if (base == null && !iconsByMeta.isEmpty()) {
            base = iconsByMeta.values().iterator().next();
        }
        if (base != null) this.icon = base;
    }

    @Override
    public IconCoordinate getIcon(@Nullable Entity entity, @NotNull ItemStack stack) {
        try {
            IconCoordinate c = iconsByMeta.get(Integer.valueOf(stack.getMetadata()));
            if (c != null) return c;
        } catch (Throwable ignored) {
        }
        return super.getIcon(entity, stack);
    }
}
