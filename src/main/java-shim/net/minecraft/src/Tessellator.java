package net.minecraft.src;

import com.legacybridge.gl.LegacyGL11;






public class Tessellator {

        public static final Tessellator instance = new Tessellator();

        public boolean convertQuadsToTriangles;

        private boolean drawing;
        private int mode;
        private double texU;
        private double texV;
        private boolean hasColor;
        private int color = 0xFFFFFFFF;
        private boolean hasNormal;
        private float nx, ny, nz;
        private double xOffset, yOffset, zOffset;

        private static final ThreadLocal<TerrainCapture> capture=new ThreadLocal<>();
        public static void beginLegacyTerrain(net.minecraft.client.render.tessellator.TessellatorGeneral out, int light){
            beginLegacyTerrain(out,light,"fcbetterthanwolves");
        }
        public static void beginLegacyTerrain(net.minecraft.client.render.tessellator.TessellatorGeneral out,int light,String namespace){capture.set(new TerrainCapture(out,light,namespace));}
        public static void beginLegacyTerrain(net.minecraft.client.render.tessellator.TessellatorGeneral out,int light,String namespace,String providerPrefix){
            var context=new TerrainCapture(out,light,namespace);
            if(providerPrefix!=null)context.tilePrefix=providerPrefix;
            capture.set(context);
        }
        public void setBrightness(int light) {
            TerrainCapture current=capture.get();
            if(current!=null)current.light=light;
        }
        public static boolean isLegacyTerrainCapture(){return capture.get()!=null;}



        public static boolean bindLegacyTerrainTexture(String path){
            var c=capture.get();
            if(c==null||!"redpowercore".equals(c.namespace))return false;
            c.tilePrefix=com.legacybridge.LegacyRedPowerCompat.rawTilePrefix(path);
            return true;
        }

        public static boolean ziplineTerrain(){var c=capture.get();return c!=null&&"zipline".equals(c.namespace);}
        public static void forceZiplineTile(int tile){var c=capture.get();if(c!=null&&"zipline".equals(c.namespace)&&tile>=0&&tile<256)c.forcedTile=tile;}




        public static void forceMultiuseDoorTile(int tile){var c=capture.get();if(c!=null&&"multiusedoors".equals(c.namespace)&&tile>=0&&tile<256)c.forcedTile=tile;}
        public static int legacyTerrainQuads(){var c=capture.get();return c==null?0:c.emitted;}
        public static void endLegacyTerrain(){capture.remove();}
        private static final class TerrainCapture {
            final net.minecraft.client.render.tessellator.TessellatorGeneral out;
            int light;final String namespace;String tilePrefix="legacy_render_tile_";final double[][] vertices=new double[4][9];
            int count,emitted,color=0xffffffff,forcedTile=-1;float nx,ny,nz;
            double u,v;
            TerrainCapture(net.minecraft.client.render.tessellator.TessellatorGeneral out,int light,String namespace){this.out=out;this.light=light;this.namespace=namespace;}
            void add(double x,double y,double z,double u,double v){
                double[] row=vertices[count++];
                row[0]=x;row[1]=y;row[2]=z;row[3]=u;row[4]=v;
                row[5]=color;row[6]=nx;row[7]=ny;row[8]=nz;
                if(count!=4)return;count=0;
                double minU=1,minV=1,maxU=0,maxV=0;
                for(double[] a:vertices){minU=Math.min(minU,a[3]);minV=Math.min(minV,a[4]);maxU=Math.max(maxU,a[3]);maxV=Math.max(maxV,a[4]);}
                int tx=forcedTile>=0?forcedTile%16:(int)Math.floor(minU*16+1e-5),ty=forcedTile>=0?forcedTile/16:(int)Math.floor(minV*16+1e-5);
                boolean exactDoor="multiusedoors".equals(namespace)&&forcedTile>=0;
                if(tx<0||tx>=16||ty<0||ty>=16)return;
                if(exactDoor){



                    double eps=.0101/256.0;
                    if(minU<tx/16.0-eps||minV<ty/16.0-eps||maxU>(tx+1)/16.0+eps||maxV>(ty+1)/16.0+eps)return;
                }else if(maxU>(tx+1)/16.0+1e-6||maxV>(ty+1)/16.0+1e-6)return;
                if(tilePrefix==null)return;
                var icon=net.minecraft.client.render.texture.stitcher.TextureRegistry.getTexture(namespace+":block/"+tilePrefix+(ty*16+tx));
                if(icon==null||icon.getArea()<=0)return;
                out.setLightmapCoord1i(light);
                for(double[] a:vertices){int rgb=(int)a[5];out.setColorOpaque3f(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f);
                    if(a[6]!=0||a[7]!=0||a[8]!=0)out.setNormal((float)a[6],(float)a[7],(float)a[8]);
                    double fracU=a[3]*16-tx,fracV=a[4]*16-ty;
                    if(exactDoor){fracU=Math.max(0,Math.min(1,fracU));fracV=Math.max(0,Math.min(1,fracV));}
                    out.addVertexWithUV(a[0],a[1],a[2],icon.getIconUMin()+fracU*icon.getIconUSize(),icon.getIconVMin()+fracV*icon.getIconVSize());}
                emitted++;
            }
        }

        public Tessellator() {
        }


        public void startDrawing(int mode) {
                var c=capture.get();if(c!=null){c.count=0;return;}
                if(com.legacybridge.client.LegacyInventoryFaces.begin(mode))return;
                this.mode = mode;
                this.drawing = true;
                this.hasColor = false;
                this.hasNormal = false;
                if(UV_TRACE_LEFT>0)uvTrace("startDrawing(" + mode + ")");
                LegacyGL11.glBegin(mode);
        }


        public void startDrawingQuads() {
                startDrawing(LegacyGL11.GL_QUADS);
        }


        public void setTextureUV(double u, double v) {
                var c=capture.get();if(c!=null){c.u=u;c.v=v;return;}
                this.texU = u;
                this.texV = v;
        }


        public void setNormal(float x, float y, float z) {
                var c=capture.get();if(c!=null){c.nx=x;c.ny=y;c.nz=z;return;}
                if(com.legacybridge.client.LegacyInventoryFaces.normal(x,y,z))return;
                this.nx = x;
                this.ny = y;
                this.nz = z;
                this.hasNormal = true;
        }


        public void addVertex(double x, double y, double z) {
                var c=capture.get();if(c!=null){c.add(x,y,z,c.u,c.v);return;}
                if (!drawing) return;
                if (hasColor) {



                        LegacyGL11.glColor4f(((color >> 16) & 255) / 255.0F,
                                        ((color >> 8) & 255) / 255.0F,
                                        (color & 255) / 255.0F,
                                        ((color >> 24) & 255) / 255.0F);
                }
                if (hasNormal) {
                        LegacyGL11.glNormal3f(nx, ny, nz);
                }
                if(UV_TRACE_LEFT>0)uvTrace("addVertex(" + x + "," + y + "," + z + ")");
                LegacyGL11.glVertex3d(x + xOffset, y + yOffset, z + zOffset);
        }


        public void addVertexWithUV(double x, double y, double z, double u, double v) {
                var c=capture.get();if(c!=null){c.add(x,y,z,u,v);return;}
                if (!drawing) return;
                if (hasColor) {

                        LegacyGL11.glColor4f(((color >> 16) & 255) / 255.0F,
                                        ((color >> 8) & 255) / 255.0F,
                                        (color & 255) / 255.0F,
                                        ((color >> 24) & 255) / 255.0F);
                }
                if (hasNormal) {
                        LegacyGL11.glNormal3f(nx, ny, nz);
                }
                if(UV_TRACE_LEFT>0)uvTrace("addVertexWithUV(" + x + "," + y + "," + z + " uv=" + u + "," + v + ")");
                LegacyGL11.glTexCoord2d(u, v);
                LegacyGL11.glVertex3d(x + xOffset, y + yOffset, z + zOffset);
        }

        public void beginEntityFace(com.legacybridge.bridge.LegacyEntityBridge.TerrainFace face){
                if(capture.get()!=null||!drawing||face==null)return;
                LegacyGL11.glEnd();
                if(LegacyGL11.currentExternalTexture()!=face.wanted())
                        com.legacybridge.bridge.LegacyEntityBridge.bindFaceTexture(face.wanted());
                LegacyGL11.glBegin(mode);
                LegacyGL11.entityTerrainFace(hasColor&&!hasNormal,face.translucent());
        }
        public void endEntityFace(com.legacybridge.bridge.LegacyEntityBridge.TerrainFace face){
                if(capture.get()!=null||!drawing||face==null)return;
                LegacyGL11.glEnd();
                if(LegacyGL11.currentExternalTexture()!=face.previous())
                        com.legacybridge.bridge.LegacyEntityBridge.bindFaceTexture(face.previous());
                LegacyGL11.glBegin(mode);
        }


        public void draw() {
                if(capture.get()!=null)return;
                if(com.legacybridge.client.LegacyInventoryFaces.end())return;
                if (!drawing) return;
                drawing = false;
                if(UV_TRACE_LEFT>0)uvTrace("draw()");
                LegacyGL11.glEnd();
        }





        private static int UV_TRACE_LEFT = Integer.getInteger("legacybridge.uvtrace", 0);
        private static final String UV_TRACE_FILTER = System.getProperty("legacybridge.uvtrace.filter", "CustomTexturedQuad");

        private void uvTrace(String what) {
                if (UV_TRACE_LEFT <= 0) return;
                StackTraceElement[] st = new Throwable().getStackTrace();

                String caller = st.length > 2 ? st[2].getClassName() : "?";
                if (UV_TRACE_FILTER.length() > 0 && !caller.contains(UV_TRACE_FILTER)) return;
                UV_TRACE_LEFT--;
                com.legacybridge.Logger.info("[uvtrace] " + what + " <- " + caller
                                + (st.length > 3 ? "." + st[3].getMethodName() : ""));
        }


        public void setColorOpaque_F(float r, float g, float b) {
                setColorRGBA((int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F), 255);
        }


        public void setColorRGBA_F(float r, float g, float b, float a) {
                setColorRGBA((int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F), (int) (a * 255.0F));
        }


        public void setColorOpaque(int r, int g, int b) {
                setColorRGBA(r, g, b, 255);
        }


        public void setColorRGBA(int r, int g, int b, int a) {
                var c=capture.get();if(c!=null){c.color=(a&255)<<24|(r&255)<<16|(g&255)<<8|(b&255);return;}
                if(com.legacybridge.client.LegacyInventoryFaces.color(r,g,b,a))return;
                this.color = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255);
                this.hasColor = true;
                if (r > 100 && g < 50 && b < 50 && TESS_TRACE < 6
                                && Boolean.getBoolean("legacybridge.colortrace")) {
                        TESS_TRACE++;
                        com.legacybridge.Logger.warn("[colortrace] Tessellator.setColorRGBA(" + r + "," + g + "," + b + "," + a
                                        + ") from:\n" + java.util.Arrays.toString(new Throwable().getStackTrace())
                                        .replace(", ", "\n  "));
                }
        }

        private static int TESS_TRACE;


        public void disableColor() {
                var c=capture.get();if(c!=null){c.color=0xffffffff;return;}
                com.legacybridge.client.LegacyInventoryFaces.rejectUnexpected();
                this.hasColor = false;
        }


        public void setTranslationD(double x, double y, double z) {
                this.xOffset = x;
                this.yOffset = y;
                this.zOffset = z;
        }


        public void setTranslationF(float x, float y, float z) {
                setTranslationD(x, y, z);
        }




        public void setColorRGBA_I(int rgba, int unused) {
                setColorRGBA((rgba >> 16) & 255, (rgba >> 8) & 255, rgba & 255, (rgba >> 24) & 255);
        }


        public void setColorOpaque_I(int rgb) {
                setColorOpaque((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255);
        }



    public static Tessellator firstInstance;
}
