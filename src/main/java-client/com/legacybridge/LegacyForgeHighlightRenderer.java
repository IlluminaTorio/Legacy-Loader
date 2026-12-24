package com.legacybridge;

import forge.ForgeHooksClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.src.ItemStack;
import net.minecraft.src.MovingObjectPosition;
import net.minecraft.src.RenderEngine;
import net.minecraft.src.RenderGlobal;

public final class LegacyForgeHighlightRenderer extends RenderGlobal {
    private static final ThreadLocal<Boolean> ACTIVE = new ThreadLocal<>();
    private final net.minecraft.client.render.RenderGlobal nativeRenderer;
    private final ICamera camera;
    private final HitResult hit;

    private LegacyForgeHighlightRenderer(Minecraft mc, net.minecraft.client.render.RenderGlobal nativeRenderer,
                                         ICamera camera, HitResult hit) {
        super(mc, new RenderEngine());
        this.nativeRenderer = nativeRenderer;
        this.camera = camera;
        this.hit = hit;
    }

    public static boolean dispatch(Minecraft mc, net.minecraft.client.render.RenderGlobal renderer,
                                   ICamera camera, HitResult hit, int pass, float partialTick) {
        if (Boolean.TRUE.equals(ACTIVE.get()) || !ForgeHooksClient.hasHighlightHandlers()
                || !(hit instanceof HitResult.Tile)) return false;
        Player player = com.legacybridge.bridge.LegacyEngineBridge.getClientPlayer(mc);
        if (player == null) return false;
        MovingObjectPosition mop = com.legacybridge.bridge.LegacyWorldBridge.toMop(hit);
        ItemStack held = LegacyCompat.stackOf(player.getHeldItem());
        ACTIVE.set(Boolean.TRUE);
        try {
            return ForgeHooksClient.onBlockHighlight(new LegacyForgeHighlightRenderer(mc, renderer, camera, hit),
                    player, mop, pass, held, partialTick);
        } finally {
            ACTIVE.remove();
        }
    }

    @Override public void drawSelectionBox(Player player, MovingObjectPosition mop, int pass, ItemStack stack, float partialTick) {
        nativeRenderer.drawSelectionBox(camera, hit, partialTick);
    }

    @Override public void drawBlockBreaking(Player player, MovingObjectPosition mop, int pass, ItemStack stack, float partialTick) {
        if (hit instanceof HitResult.Tile) nativeRenderer.drawBlockBreaking(camera, (HitResult.Tile)hit, partialTick);
    }
}
