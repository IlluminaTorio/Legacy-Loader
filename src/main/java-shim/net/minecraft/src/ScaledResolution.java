package net.minecraft.src;

                                                                            
                                                                  
public class ScaledResolution {
    public int scaledWidth, scaledHeight, scale;
    public double scaledWidthD, scaledHeightD;

    public ScaledResolution(GameSettings options, int width, int height) {
        int limit = options == null || options.guiScale == 0 ? 1000 : options.guiScale;
        scale = Math.max(1, Math.min(limit, Math.min(width / 320, height / 240)));
        scaledWidthD = (double) width / scale;
        scaledHeightD = (double) height / scale;
        scaledWidth = (int) Math.ceil(scaledWidthD);
        scaledHeight = (int) Math.ceil(scaledHeightD);
    }

    public int getScaledWidthScreenCoords() { return scaledWidth; }
    public int getScaledHeightScreenCoords() { return scaledHeight; }
    public int getScaledWidth() { return scaledWidth; }
    public int getScaledHeight() { return scaledHeight; }
    public int getScaleFactor() { return scale; }
}
