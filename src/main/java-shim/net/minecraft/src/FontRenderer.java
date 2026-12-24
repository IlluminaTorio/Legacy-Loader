package net.minecraft.src;

                                                                               
public class FontRenderer {
        public FontRenderer(Object core) {
                this.core = core;
        }

        public Object core;

        public int getStringWidth(String text) {
                return com.legacybridge.LegacyGuiBridge.stringWidth(text);
        }

        public int getStringWidthFor(String text) {
                return getStringWidth(text);
        }

        public void drawString(String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false);
        }

        public void drawStringWithShadow(String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false);
        }

        public void drawCenteredString(String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, true);
        }
}
