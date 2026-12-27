package com.legacybridge.client;
import com.legacybridge.gl.LegacyGL11;
public final class LegacyEarlyDisplayListTess {
    public static void begin(Object tess){LegacyGL11.glBegin(7);}
    public static void normal(Object tess,float x,float y,float z){LegacyGL11.glNormal3f(x,y,z);}
    public static void vertex(Object tess,double x,double y,double z,double u,double v){LegacyGL11.glTexCoord2d(u,v);LegacyGL11.glVertex3d(x,y,z);}
    public static void draw(Object tess){LegacyGL11.glEnd();}
}
