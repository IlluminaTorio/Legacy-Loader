package net.minecraft.src;

import java.awt.image.BufferedImage;




public class ModTextureStatic extends TextureFX {
    private final int[] argb;
    private boolean lastAnaglyph;
    private boolean initialized;
    public ModTextureStatic(int index, int sheet, BufferedImage image) {
        super(index);
        tileImage=sheet;
        if(image==null)throw new IllegalArgumentException("missing static texture image");
        BufferedImage scaled=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        var graphics=scaled.createGraphics();
        try {
            graphics.setComposite(java.awt.AlphaComposite.Src);
            graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(image,0,0,16,16,null);
        } finally { graphics.dispose(); }
        argb=scaled.getRGB(0,0,16,16,null,0,16);
        updatePixels();
    }
    public BufferedImage staticImage(){
        BufferedImage image=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0,0,16,16,argb,0,16);return image;
    }
    @Override public void onTick(){updatePixels();}
    private void updatePixels(){
        if(initialized&&lastAnaglyph==anaglyphEnabled)return;
        for(int i=0;i<argb.length;i++){
            int p=argb[i],r=(p>>>16)&255,g=(p>>>8)&255,b=p&255;
            if(anaglyphEnabled){int nr=(r*30+g*59+b*11)/100,ng=(r*30+g*70)/100,nb=(r*30+b*70)/100;r=nr;g=ng;b=nb;}
            int j=i*4;imageData[j]=(byte)r;imageData[j+1]=(byte)g;imageData[j+2]=(byte)b;imageData[j+3]=(byte)(p>>>24);
        }
        lastAnaglyph=anaglyphEnabled;initialized=true;
    }
}
