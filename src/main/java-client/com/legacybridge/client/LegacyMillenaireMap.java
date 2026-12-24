package com.legacybridge.client;

import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;

                                                                             
                                                                           
                                                                        
                                                                            
public final class LegacyMillenaireMap {
    private LegacyMillenaireMap(){}
    private static final class Buffer {
        int[] values=new int[3*16384];
        int size;
    }
    private static final ThreadLocal<Buffer> buffer=ThreadLocal.withInitial(Buffer::new);
    private static long frames,drawCalls,lastMicros;
    private static int lastPixels;
    public static long frames(){return frames;}
    public static long drawCalls(){return drawCalls;}
    public static int lastPixels(){return lastPixels;}
    public static long lastMicros(){return lastMicros;}
    public static void clear(){buffer.get().size=0;}
    public static void pixel(int x,int y,int argb){
        Buffer b=buffer.get();
        if(b.size+3>b.values.length)b.values=java.util.Arrays.copyOf(b.values,b.values.length*2);
        b.values[b.size++]=x;b.values[b.size++]=y;b.values[b.size++]=argb;
    }
    public static void flush(){
        Buffer b=buffer.get();if(b.size==0)return;
        long start=System.nanoTime();lastPixels=b.size/3;
        GLRenderer.pushFrame();
        try{
            GLRenderer.setShader(Shaders.COLOR);
            GLRenderer.enableState(State.BLEND);
            GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);
            var t=GLRenderer.getTessellator();
            final int STEP=4096*3;
            for(int from=0;from<b.size;from+=STEP){
                int to=Math.min(b.size,from+STEP);
                t.startDrawingQuads();
                for(int i=from;i<to;i+=3){
                    int x=b.values[i],y=b.values[i+1],c=b.values[i+2];
                    float a=((c>>>24)&255)/255f,r=((c>>>16)&255)/255f,g=((c>>>8)&255)/255f,blue=(c&255)/255f;
                    t.setColor4f(r,g,blue,a);
                                                                 
                    t.addVertex(x+1,y,0);t.addVertex(x,y,0);
                    t.addVertex(x,y+1,0);t.addVertex(x+1,y+1,0);
                }
                t.draw();drawCalls++;
            }
            frames++;
        }finally{
            GLRenderer.disableState(State.BLEND);GLRenderer.popFrame();
            b.size=0;lastMicros=(System.nanoTime()-start)/1000;
        }
    }
}
