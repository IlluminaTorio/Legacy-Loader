package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

                                                                                              
public final class LegacyBlockModelPortal<T extends BlockLogic> extends BlockModelGeneric<T> {
    private final String id;
    private final Block<T> portal;
    private StaticBlockModel zModel;
    private boolean attempted;
    public LegacyBlockModelPortal(Block<T> block, BlockModelData base, String id) {
        super(block, base);
        this.portal = block;
        this.id = id;
    }
    @Override public StaticBlockModel getModel(WorldSource source, TilePosc pos) {
        if (source.getBlockType(new TilePos(pos.x()-1,pos.y(),pos.z())) == portal ||
            source.getBlockType(new TilePos(pos.x()+1,pos.y(),pos.z())) == portal) return staticModel;
        return alongZ();
    }
    private synchronized StaticBlockModel alongZ() {
        if (!attempted) {
            attempted = true;
            try {
                Object model = BlockModelDispatcher.loadDataModel(id + "_portal_z");
                if (model instanceof BlockModelData data) zModel = data.asModel();
            } catch (Throwable t) {
                com.legacybridge.Logger.warn("[portal] world model " + id + ": " + t);
            }
        }
        return zModel == null ? staticModel : zModel;
    }
    @Override public int renderLayer() { return 1; }
}
