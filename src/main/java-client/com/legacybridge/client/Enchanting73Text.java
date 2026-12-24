package com.legacybridge.client;

import net.minecraft.client.render.font.FontRenderer;

public final class Enchanting73Text {
    private Enchanting73Text() {}

    public static int width(FontRenderer renderer, String text) {
        return renderer.stringWidth(text);
    }

    public static int height(FontRenderer renderer) {
        return renderer.getFont().fontHeight();
    }

    public static void shadow(FontRenderer renderer, String text, int x, int y, int color) {
        renderer.render(text, x, y).setColor((color & 0xFF000000) == 0 ? color | 0xFF000000 : color)
                .setShadow().call();
    }
}
