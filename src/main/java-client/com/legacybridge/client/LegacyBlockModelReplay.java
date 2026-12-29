package com.legacybridge.client;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.core.block.Block;

public final class LegacyBlockModelReplay {
    private static final Map<Object, IdentityHashMap<Object, Object>> installed = new WeakHashMap<>();

    private LegacyBlockModelReplay() {}

    public static boolean alreadyInstalled(Object dispatcher, Object block) {
        if (!(dispatcher instanceof BlockModelDispatcher) || !(block instanceof Block)) return false;
        BlockModelDispatcher nativeDispatcher = (BlockModelDispatcher) dispatcher;
        Object actual = nativeDispatcher.hasDispatch((Block<?>) block)
                ? nativeDispatcher.getDispatch((Block<?>) block) : null;
        return recorded(dispatcher, block, actual);
    }

    public static void installed(Object dispatcher, Object block, Object model) {
        if (dispatcher instanceof BlockModelDispatcher && block instanceof Block && model instanceof BlockModel) {
            if (model instanceof LegacyLeafQuality73 leafModel) leafModel.legacybridge$enableLeafQuality();
            remember(dispatcher, block, model);
        }
    }

    static synchronized boolean recorded(Object dispatcher, Object block, Object actual) {
        IdentityHashMap<Object, Object> previous = installed.get(dispatcher);
        return actual != null && previous != null && previous.get(block) == actual;
    }

    static synchronized void remember(Object dispatcher, Object block, Object model) {
        installed.computeIfAbsent(dispatcher, k -> new IdentityHashMap<>()).put(block, model);
    }
}
