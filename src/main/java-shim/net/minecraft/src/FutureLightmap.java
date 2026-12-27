package net.minecraft.src;


public final class FutureLightmap {
    private FutureLightmap() {}
    public static final int lightmapTexUnit=33985;
    private static int level(float value){return Math.max(0,Math.min(15,Math.round(value/16F)));}
    public static void setLightmapTextureCoords(int unit,float block,float sky){
        if(unit==lightmapTexUnit)
            net.minecraft.client.render.renderer.GLRenderer.setLightmapCoord1i((level(sky)<<4)|level(block));
        else com.legacybridge.gl.LegacyGL11.glMultiTexCoord2f(unit,block,sky);
    }
}
