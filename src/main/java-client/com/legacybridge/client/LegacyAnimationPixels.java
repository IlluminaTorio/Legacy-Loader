package com.legacybridge.client;
import java.awt.image.BufferedImage;



final class LegacyAnimationPixels {
    private LegacyAnimationPixels(){}
    static int pixel(int width,int height,int x,int y,byte[] rgba,boolean repeat){
        int q=(repeat?((y%16)*16+x%16):((y*16/height)*16+x*16/width))*4;
        return ((rgba[q+3]&255)<<24)|((rgba[q]&255)<<16)|((rgba[q+1]&255)<<8)|(rgba[q+2]&255);
    }
    static int[] convert(int width,int height,byte[] rgba,boolean repeat){
        int[] result=new int[width*height];
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)result[y*width+x]=pixel(width,height,x,y,rgba,repeat);
        return result;
    }
    static boolean stale(BufferedImage image,int x,int y,int width,int height,byte[] rgba,boolean repeat){
        return image.getRGB(x,y)!=pixel(width,height,0,0,rgba,repeat)
            ||image.getRGB(x+width/2,y+height/2)!=pixel(width,height,width/2,height/2,rgba,repeat);
    }
}
