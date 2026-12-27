package com.legacybridge.bridge;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

import java.lang.reflect.Field;
























public final class LegacyBlockBridge {

    private static Field entitySupplierField;

    private LegacyBlockBridge() {
    }






    public static TileEntity supplyTileEntity(World world, TilePosc pos, Block<?> block) {
        try {
            if (LegacyContentRegistry.hasLegacyTileFactory(block)) {
                if(block.getLogic() instanceof com.legacybridge.FutureGameplay.Machine &&
                   com.legacybridge.FutureGameplay.alreadyPlaced(world,pos))return null;
                int meta = com.legacybridge.FutureGameplay.placementMeta(world,pos,block);
                Object te = LegacyContentRegistry.createTileEntity(block, meta);
                return te instanceof TileEntity ? (TileEntity) te : null;
            }

            Object supplier = supplierOf(block);
            if (supplier == null) return null;
            Object te = ((java.util.function.Supplier<?>) supplier).get();
            return te instanceof TileEntity ? (TileEntity) te : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object supplierOf(Block<?> block) throws Exception {
        if (entitySupplierField == null) {
            entitySupplierField = Block.class.getDeclaredField("entitySupplier");
            entitySupplierField.setAccessible(true);
        }
        return entitySupplierField.get(block);
    }
}
