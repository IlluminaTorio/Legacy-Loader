package com.legacybridge.client;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.client.render.block.model.BlockModelStandard;
import java.util.function.Function;
public final class LegacyEarlyBlockModels {
    private LegacyEarlyBlockModels(){}
    @SuppressWarnings({"rawtypes","unchecked"}) public static Object standard(Block<?> b,String texture){return new BlockModelStandard(b).withTextures(texture);}
    public static void queueItem(Block<?> b,Function<Item,?> f){com.legacybridge.bridge.Halplibe53Bridge.setBlockItemModel(b,()->f.apply(b.asItem()));}
}
