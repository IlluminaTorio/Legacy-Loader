package com.legacybridge.client;

import java.lang.invoke.MethodHandle;
import java.util.Map;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;





public final class LegacyItemModelDamageIcon extends LegacyFlatItemModel {
    private final MethodHandle selector;
    private final IconCoordinate[] icons;
    public LegacyItemModelDamageIcon(Item item,MethodHandle selector,Map<Integer,IconCoordinate> entries,IconCoordinate fallback){
        super(item);this.selector=selector;
        int max=entries.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
        icons=new IconCoordinate[max+1];
        entries.forEach((index,value)->icons[index]=value);
        icon=fallback!=null?fallback:entries.values().iterator().next();
    }
    @Override public IconCoordinate getIcon(@Nullable Entity entity,@NotNull ItemStack stack){
        if(stack!=null){
            try{
                int index=(int)selector.invokeExact(stack.getMetadata());
                if(index>=0&&index<icons.length&&icons[index]!=null)return icons[index];
            }catch(Throwable unsupported){}
        }
        return super.getIcon(entity,stack);
    }
}
