package com.legacybridge.gl;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL20C;

import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.CompareFunc;
import net.minecraft.client.render.renderer.CullFace;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.client.render.renderer.FrontFace;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.texture.Texture;

   
                                                           
  
                                                                              
                                                                               
                                                   
  
                                                                             
                                                                              
                                                                              
                         
  
                                                                            
                                                                              
                                                                          
                                                                         
                                                                          
                                                                       
                                                                      
                                                                             
                                                                    
                                                                       
  
                                                                      
   
public final class LegacyGL11 {

        private LegacyGL11() {}

                                                                                       
        public static final int GL_FALSE = 0;
        public static final int GL_TRUE = 1;
        public static final int GL_BYTE = 0x1400;
        public static final int GL_UNSIGNED_BYTE = 0x1401;
        public static final int GL_FLOAT = 0x1406;
        public static final int GL_DOUBLE = 0x140A;

        public static final int GL_QUADS = 7;
        public static final int GL_TRIANGLES = 4;
        public static final int GL_TRIANGLE_STRIP = 5;
        public static final int GL_TRIANGLE_FAN = 6;
        public static final int GL_QUAD_STRIP = 8;
        public static final int GL_LINES = 1;
        public static final int GL_LINE_LOOP = 2;
        public static final int GL_LINE_STRIP = 3;
        public static final int GL_POINTS = 0;
        public static final int GL_POLYGON = 9;

        public static final int GL_MODELVIEW = 0x1700;
        public static final int GL_PROJECTION = 0x1701;
        public static final int GL_TEXTURE = 0x1702;
        public static final int GL_MATRIX_MODE = 0x0BA0;
        public static final int GL_MODELVIEW_MATRIX = 0x0BA6;
        public static final int GL_PROJECTION_MATRIX = 0x0BA7;
        public static final int GL_TEXTURE_MATRIX = 0x0BA8;

        public static final int GL_TEXTURE_2D = 0x0DE1;
        public static final int GL_BLEND = 0x0BE2;
        public static final int GL_ALPHA_TEST = 0x0BC0;
        public static final int GL_DEPTH_TEST = 0x0B71;
        public static final int GL_CULL_FACE = 0x0B44;
        public static final int GL_LIGHTING = 0x0B50;
        public static final int GL_LIGHT0 = 0x4000;
        public static final int GL_LIGHT1 = 0x4001;
        public static final int GL_COLOR_MATERIAL = 0x0B57;
        public static final int GL_FOG = 0x0B60;
        public static final int GL_SCISSOR_TEST = 0x0C11;
        public static final int GL_STENCIL_TEST = 0x0B90;
        public static final int GL_NORMALIZE = 0x0BA1;
        public static final int GL_RESCALE_NORMAL = 0x803A;
        public static final int GL_DEPTH_BUFFER_BIT = 0x100;
        public static final int GL_COLOR_BUFFER_BIT = 0x4000;
        public static final int GL_STENCIL_BUFFER_BIT = 0x400;
        public static final int GL_POLYGON_OFFSET_FILL = 0x8037;
        public static final int GL_TEXTURE_MIN_FILTER = 0x2801;
        public static final int GL_TEXTURE_MAG_FILTER = 0x2800;
        public static final int GL_TEXTURE_WRAP_S = 0x2802;
        public static final int GL_TEXTURE_WRAP_T = 0x2803;
        public static final int GL_NEAREST = 0x2600;
        public static final int GL_LINEAR = 0x2601;
        public static final int GL_NEAREST_MIPMAP_LINEAR = 0x2702;
        public static final int GL_CLAMP = 0x2900;
        public static final int GL_REPEAT = 0x2901;
        public static final int GL_SRC_ALPHA = 0x0302;
        public static final int GL_ONE_MINUS_SRC_ALPHA = 0x0303;
        public static final int GL_ONE = 1;
        public static final int GL_ZERO = 0;
        public static final int GL_SRC_COLOR = 0x0300;
        public static final int GL_ONE_MINUS_SRC_COLOR = 0x0301;
        public static final int GL_DST_COLOR = 0x0306;
        public static final int GL_ONE_MINUS_DST_COLOR = 0x0307;
        public static final int GL_DST_ALPHA = 0x0304;
        public static final int GL_ONE_MINUS_DST_ALPHA = 0x0305;
        public static final int GL_FRONT = 0x0404;
        public static final int GL_BACK = 0x0405;
        public static final int GL_FRONT_AND_BACK = 0x0408;
        public static final int GL_CW = 0x0900;
        public static final int GL_CCW = 0x0901;
        public static final int GL_LESS = 0x0201;
        public static final int GL_GREATER = 0x0204;
        public static final int GL_EQUAL = 0x0202;
        public static final int GL_NOTEQUAL = 0x0205;
        public static final int GL_LEQUAL = 0x0203;
        public static final int GL_GEQUAL = 0x0206;
        public static final int GL_ALWAYS = 0x0207;
        public static final int GL_NEVER = 0x0200;
        public static final int GL_FLAT = 0x1D00;
        public static final int GL_SMOOTH = 0x1D01;
        public static final int GL_AMBIENT = 0x1200;
        public static final int GL_DIFFUSE = 0x1201;
        public static final int GL_SPECULAR = 0x1202;
        public static final int GL_POSITION = 0x1203;
        public static final int GL_EMISSION = 0x1600;
        public static final int GL_SHININESS = 0x1601;
        public static final int GL_AMBIENT_AND_DIFFUSE = 0x1602;
        public static final int GL_DEPTH_RANGE = 0x0B70;
        public static final int GL_VIEWPORT = 0x0BA2;
        public static final int GL_TEXTURE_BINDING_2D = 0x8069;
        public static final int GL_CURRENT_COLOR = 0x0B00;
        public static final int GL_FOG_COLOR = 0x0B66;
        public static final int GL_FOG_MODE = 0x0B65;
        public static final int GL_FOG_DENSITY = 0x0B62;
        public static final int GL_FOG_START = 0x0B63;
        public static final int GL_FOG_END = 0x0B64;
        public static final int GL_EXP = 0x0800;
        public static final int GL_PERSPECTIVE_CORRECTION_HINT = 0x0C50;
        public static final int GL_FOG_HINT = 0x0C54;
        public static final int GL_NICEST = 0x1102;
        public static final int GL_FASTEST = 0x1101;
        public static final int GL_DONT_CARE = 0x1100;
        public static final int GL_PACK_ALIGNMENT = 0x0D05;
        public static final int GL_UNPACK_ALIGNMENT = 0x0CF5;
        public static final int GL_UNPACK_ROW_LENGTH = 0x0CF2;
        public static final int GL_UNPACK_FLIP_Y_ROW = 0x0D2A;

                                                                                         

        private static Matrix4fStack projStack;
        private static Matrix4fStack modelStack;
        private static Matrix4fStack texStack;
        private static Matrix4fStack viewStack;
        private static boolean stacksReady;

        private static synchronized void initStacks() {
                if (stacksReady) return;
                stacksReady = true;
                try {
                        Class<?> glr = Class.forName("net.minecraft.client.render.renderer.GLRenderer");
                                                                                      
                                                                                      
                        java.lang.reflect.Field fInst = glr.getDeclaredField("instance");
                        fInst.setAccessible(true);
                        Object inst = fInst.get(null);
                        projStack = (Matrix4fStack) declared(glr, inst, "projectionMatrixStack");
                        modelStack = (Matrix4fStack) declared(glr, inst, "modelMatrixStack");
                        texStack = (Matrix4fStack) declared(glr, inst, "textureMatrixStack");
                        try {
                                viewStack = (Matrix4fStack) declared(glr, inst, "viewMatrixStack");
                        } catch (Throwable ignored) {
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[gl11] cannot reach GLRenderer matrix stacks: " + t);
                }
        }

        private static Matrix4fStack declared(Class<?> c, Object inst, String field) throws Exception {
                java.lang.reflect.Field f = c.getDeclaredField(field);
                f.setAccessible(true);
                Object v = f.get(inst);
                                            
                if (v == null) v = f.get(null);
                return (Matrix4fStack) v;
        }

        private static int matrixMode = GL_MODELVIEW;

                                                                           
        private static final int GLB_VIEW = -1703;

                                                                              
                                                                                
                                                                         
                                                                            
                                                                            
                                                                               
        private static final int[] legacyDepth = new int[4];
        private static int depthSlot(int mode) {
                if (mode == GL_PROJECTION) return 1;
                if (mode == GL_TEXTURE) return 2;
                if (mode == GLB_VIEW) return 3;
                return 0;
        }
        private static boolean pushPopWarned;

                                                                         
        public static int[] markDepth() {
                int[] mark=java.util.Arrays.copyOf(legacyDepth,6);
                mark[4]=attribStack.size();mark[5]=attribOverflow;return mark;
        }

                                                                           
                                                                        
                                                                        
        public static void restoreDepth(int[] mark) {
                if (mark == null) return;
                for (int slot = 0; slot < 4; slot++) {
                        while (legacyDepth[slot] > mark[slot]) {
                                Matrix4fStack s = stackFor(modeOf(slot));
                                if (s != null) {
                                        try {
                                                s.popMatrix();
                                        } catch (Throwable t) {
                                                if (!pushPopWarned) {
                                                        pushPopWarned = true;
                                                        com.legacybridge.Logger.warn("[gl11] restoreDepth pop failed: " + t);
                                                }
                                                break;
                                        }
                                }
                                legacyDepth[slot]--;
                        }
                        if (legacyDepth[slot] < mark[slot]) {
                                                                                
                                                                                 
                                legacyDepth[slot] = mark[slot];
                        }
                }
                                                                          
                                                                   
                if(mark.length>=6){
                        if(attribOverflow>mark[5])attribOverflow=mark[5];
                        while(attribStack.size()>mark[4])restoreAttrib(attribStack.pop());
                }
        }

        private static int modeOf(int slot) {
                switch (slot) {
                        case 1: return GL_PROJECTION;
                        case 2: return GL_TEXTURE;
                        case 3: return GLB_VIEW;
                        default: return GL_MODELVIEW;
                }
        }

        private static Matrix4fStack stackFor(int mode) {
                initStacks();
                if (mode == GL_PROJECTION) return projStack;
                if (mode == GL_TEXTURE) return texStack;
                if (mode == GLB_VIEW) return viewStack;
                return modelStack;
        }

                                                                            
        private static Matrix4fStack stackForPublic(int mode) {
                return stackFor(mode);
        }

                                                                                        

        private static float cr = 1, cg = 1, cb = 1, ca = 1;
        private static boolean hasUV, hasNormal;
        private static float tu, tv;
        private static float nx, ny, nz;
                                                                        
                                                                         
                                                                               
        private static boolean texture2DEnabled = true;
        private static boolean blendEnabled;
        private static boolean alphaTestEnabled;
        private static float alphaTestRef = 0.1F;
        private static int blendS = GL_SRC_ALPHA, blendD = GL_ONE_MINUS_SRC_ALPHA;
        private static int boundTexture;                                               
                                                                     
                                                                                 
                                                                          
                                                                              
        private static net.minecraft.client.render.texture.Texture externalTexture;
        private static boolean drawing;
        private static int drawModePrim;
        private static boolean TEX_DUMPED;                                         
        private static final List<float[]> verts = new ArrayList<float[]>();
                                                                                          
        public static final boolean ENT_NOTEX = Boolean.getBoolean("legacybridge.entnotex");
                                              
        public static int ENT_TRACE;
        public static volatile int ENT_FLUSHES;
        private static final List<int[]> vflags = new ArrayList<int[]>();                                 

                                                                            
        private static final Map<Integer, List<String>> listNames = new HashMap<Integer, List<String>>();

                                                                               
                                                         
        public static final java.util.concurrent.atomic.AtomicLong LB_LISTS_RECORDED =
                        new java.util.concurrent.atomic.AtomicLong();
                                                                            
        private static final java.util.Set<Integer> LIST_MISS_LOGGED =
                        java.util.Collections.synchronizedSet(new java.util.HashSet<Integer>());
        public static final java.util.concurrent.atomic.AtomicLong LB_BATCHES_REPLAYED =
                        new java.util.concurrent.atomic.AtomicLong();
        private static final Map<Integer, List<Float>> listArgs = new HashMap<Integer, List<Float>>();
        private static int compilingList = 0;
        private static int nextListId = 1;

                                                                                  
        private static int resolveAndBind(int id) {
                if (!glReady()) {
                                                                                
                        return id == 0 ? 0 : id;
                }
                externalTexture = null;                                                               
                if (id == 0) {
                        GL11C.glBindTexture(GL_TEXTURE_2D, 0);
                        return 0;
                }
                Texture t = com.legacybridge.LegacyGuiBridge.resolveTexture(id);
                if (t != null) {
                        try {
                                t.bind();
                                externalTexture = t;
                                return t.id();
                        } catch (Throwable ignored) {
                        }
                }
                if (com.legacybridge.LegacyGuiBridge.pathOfTexture(id) != null) {
                        GL11C.glBindTexture(GL_TEXTURE_2D, 0);
                        return 0;                                                       
                }
                GL11C.glBindTexture(GL_TEXTURE_2D, id);
                return id;
        }

                                                                  
                                                                            
                                                                             
                                                                              
                                                 
        public static void noteExternalTexture(Texture t) {
                externalTexture = t;
                if (t != null) texture2DEnabled = true;
        }

                                                                    
        private static Object tmCache;

        private static void bindThroughManager(Texture t) {
                if (tmCache == null) {
                        try {
                                Object mc = Class.forName("net.minecraft.client.Minecraft")
                                                .getMethod("getMinecraft").invoke(null);
                                tmCache = mc.getClass().getField("textureManager").get(mc);
                        } catch (Throwable ignored) {
                        }
                }
                if (tmCache != null) {
                        try {
                                tmCache.getClass().getMethod("bindTexture", Texture.class).invoke(tmCache, t);
                                return;
                        } catch (Throwable ignored) {
                        }
                }
                try {
                        t.bind();
                } catch (Throwable ignored) {
                }
        }

                                                                                        

        public static void glMatrixMode(int mode) {
                matrixMode = mode;
        }

        public static void glPushMatrix() {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) {
                        try {
                                s.pushMatrix();
                                legacyDepth[depthSlot(matrixMode)]++;
                        } catch (Throwable t) {
                                                                                  
                                                                                 
                                                                                
                                if (!pushPopWarned) {
                                        pushPopWarned = true;
                                        com.legacybridge.Logger.warn("[gl11] glPushMatrix failed (stack full): " + t);
                                }
                        }
                }
        }

        public static void glPopMatrix() {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) {
                        try {
                                s.popMatrix();
                                legacyDepth[depthSlot(matrixMode)]--;
                        } catch (Throwable t) {
                                if (!pushPopWarned) {
                                        pushPopWarned = true;
                                        com.legacybridge.Logger.warn("[gl11] glPopMatrix failed (stack bottom): " + t);
                                }
                        }
                }
        }

        public static void glLoadIdentity() {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) s.identity();
        }

        public static void glTranslatef(float x, float y, float z) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) s.translate(x, y, z);
        }

        public static void glTranslated(double x, double y, double z) {
                glTranslatef((float) x, (float) y, (float) z);
        }

        public static void glScalef(float x, float y, float z) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) s.scale(x, y, z);
        }

        public static void glScaled(double x, double y, double z) {
                glScalef((float) x, (float) y, (float) z);
        }

        public static void glRotatef(float angle, float x, float y, float z) {
                glRotated(angle,x,y,z);
        }

                                                                           
                                                                            
                                                                             
        public static void glRotated(double angle,double x,double y,double z) {
                double scale=Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)));
                if(!Double.isFinite(angle)||!Double.isFinite(scale)||scale==0)return;
                x/=scale;y/=scale;z/=scale;
                double n=Math.sqrt(x*x+y*y+z*z);
                Matrix4fStack s=stackFor(matrixMode);
                if(s!=null)s.rotate((float)Math.toRadians(angle%360.0),(float)(x/n),(float)(y/n),(float)(z/n));
        }

        public static void glOrtho(double left, double right, double bottom, double top, double near, double far) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) s.ortho((float) left, (float) right, (float) bottom, (float) top, (float) near, (float) far);
        }

        public static void glFrustum(double l, double r, double b, double t, double n, double f) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) s.frustum((float) l, (float) r, (float) b, (float) t, (float) n, (float) f);
        }

        public static void glLoadMatrix(FloatBuffer m) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) {
                        Matrix4f tmp = new Matrix4f();
                        tmp.set(m);
                        s.set(tmp);
                }
        }

        public static void glMultMatrix(FloatBuffer m) {
                Matrix4fStack s = stackFor(matrixMode);
                if (s != null) {
                        Matrix4f tmp = new Matrix4f();
                        tmp.set(m);
                        s.mul(tmp);
                }
        }

                                                                          
                                                                           
                                                                     
        private static int queryWidth(int pname){
                switch(pname){
                        case GL_MODELVIEW_MATRIX:case GL_PROJECTION_MATRIX:case GL_TEXTURE_MATRIX:return 16;
                        case GL_CURRENT_COLOR:case 0x0B03:case GL_VIEWPORT:case 0x0C10:case 0x0C22:case 0x0C23:return 4;
                        case 0x0B02:return 3;case GL_DEPTH_RANGE:case 0x0B12:case 0x846D:case 0x846E:return 2;
                        default:return 1;
                }
        }
        private static boolean nativeQueryable(int p){
                switch(p){
                        case GL_VIEWPORT:case GL_DEPTH_RANGE:
                        case 0x0C10:case 0x0C22:case 0x0C23:                                    
                        case 0x0B72:case 0x0B73:case 0x0B74:                            
                        case 0x0B45:case 0x0B46:                       
                        case 0x0B21:case 0x0B12:case 0x846D:case 0x846E:                
                        case 0x8038:case 0x2A00:                  
                        case 0x0BE1:case 0x0BE0:case 0x80C9:case 0x80C8:case 0x80CB:case 0x80CA:
                        case 0x0D33:case 0x0D3A:case 0x0D52:case 0x0D53:case 0x0D54:case 0x0D55:case 0x0D56:case 0x0D57:
                        case 0x84E0:case 0x8872:case 0x8B4D:case 0x0CF5:case 0x0D05:
                                return true;
                        default:return false;
                }
        }
        private static double[] queryState(int pname){
                double[] out=new double[pname==0x0D3A?2:queryWidth(pname)];
                switch(pname){
                        case GL_MODELVIEW_MATRIX:case GL_PROJECTION_MATRIX:case GL_TEXTURE_MATRIX:{
                                Matrix4fStack stack=glReady()?stackFor(pname==GL_MODELVIEW_MATRIX?GL_MODELVIEW:pname==GL_PROJECTION_MATRIX?GL_PROJECTION:GL_TEXTURE):null;
                                if(stack!=null){float[] v=new float[16];stack.get(v);for(int k=0;k<16;k++)out[k]=v[k];}
                                else out[0]=out[5]=out[10]=out[15]=1;
                                return out;
                        }
                        case GL_CURRENT_COLOR:return new double[]{cr,cg,cb,ca};
                        case 0x0B02:return new double[]{nx,ny,nz};
                        case 0x0B03:return new double[]{tu,tv,0,1};
                        case GL_MATRIX_MODE:out[0]=matrixMode;return out;
                        case GL_TEXTURE_BINDING_2D:out[0]=boundTexture;return out;
                        case 0x0BC2:out[0]=alphaTestRef;return out;
                        case 0x0B21:out[0]=glReady()?GLRenderer.getLineWidth():1;return out;                                     
                        case 0x0D36:case 0x0D38:case 0x0D39:out[0]=64;return out;                          
                        case 0x0BA3:out[0]=legacyDepth[depthSlot(GL_MODELVIEW)]+1;return out;
                        case 0x0BA4:out[0]=legacyDepth[depthSlot(GL_PROJECTION)]+1;return out;
                        case 0x0BA5:out[0]=legacyDepth[depthSlot(GL_TEXTURE)]+1;return out;
                        case 0x0BB0:out[0]=attribStack.size();return out;
                        case 0x0D35:out[0]=64;return out;
                        case GL_BLEND:case GL_ALPHA_TEST:case GL_TEXTURE_2D:case GL_DEPTH_TEST:case GL_CULL_FACE:case GL_SCISSOR_TEST:case GL_STENCIL_TEST:case GL_POLYGON_OFFSET_FILL:
                                out[0]=glIsEnabled(pname)?1:0;return out;
                        default:
                                if(glReady()&&nativeQueryable(pname)){GL11C.glGetDoublev(pname,out);return out;}
                                                                                               
                                if(pname==0x0B21||pname==0x0B72||pname==0x0B73)out[0]=1;
                                if(pname==GL_DEPTH_RANGE)out[1]=1;
                                if(pname==0x0C23)java.util.Arrays.fill(out,1);
                                if(pname==0x0BE1)out[0]=blendS;
                                if(pname==0x0BE0)out[0]=blendD;
                                return out;
                }
        }
        private static void querySpace(int available,int required){
                if(available<required)throw new java.nio.BufferOverflowException();
        }
        private static int integerValue(int pname,double value){
                                                                            
                                                                   
                if(pname==GL_CURRENT_COLOR||pname==0x0B02||pname==0x0C22)
                        return (int)Math.round(Math.max(-1,Math.min(1,value))*Integer.MAX_VALUE);
                return (int)Math.round(value);
        }
        public static void glGetFloat(int pname, FloatBuffer params) {
                double[] v=queryState(pname);querySpace(params.remaining(),v.length);
                for(int k=0;k<v.length;k++)params.put(params.position()+k,(float)v[k]);
        }
        public static float glGetFloat(int pname){return (float)queryState(pname)[0];}
        public static void glGetInteger(int pname, IntBuffer params) {
                double[] v=queryState(pname);querySpace(params.remaining(),v.length);
                for(int k=0;k<v.length;k++)params.put(params.position()+k,integerValue(pname,v[k]));
        }
        public static int glGetInteger(int pname){return integerValue(pname,queryState(pname)[0]);}
        public static void glGetDouble(int pname, java.nio.DoubleBuffer params){
                double[] v=queryState(pname);querySpace(params.remaining(),v.length);
                for(int k=0;k<v.length;k++)params.put(params.position()+k,v[k]);
        }
        public static double glGetDouble(int pname){return queryState(pname)[0];}
        public static void glGetBoolean(int pname, java.nio.ByteBuffer params){
                double[] v=queryState(pname);querySpace(params.remaining(),v.length);
                for(int k=0;k<v.length;k++)params.put(params.position()+k,(byte)(v[k]==0?0:1));
        }
        public static boolean glGetBoolean(int pname){return queryState(pname)[0]!=0;}

                                                                                               

        public static void glColor4f(float r, float g, float b, float a) {
                                                                                  
                if (Boolean.getBoolean("legacybridge.colortrace") && r > 0.4f && g < 0.2f && b < 0.2f
                                && COLOR_TRACE_COUNT < 6) {
                        COLOR_TRACE_COUNT++;
                        com.legacybridge.Logger.warn("[colortrace] glColor4f(" + r + "," + g + "," + b + "," + a
                                        + ") from:\n" + java.util.Arrays.toString(
                                        new Throwable().getStackTrace()).replace(", ", "\n  "));
                }
                cr = r; cg = g; cb = b; ca = a;
                if (!glReady()) return;                                                 
                GLRenderer.setColor4f(r, g, b, a);
        }

        private static int COLOR_TRACE_COUNT;
        private static int BATCH_TRACE_COUNT;

                                                                           
        private static void colorTrace(String fn, float r, float g, float b, float a) {
                if (!Boolean.getBoolean("legacybridge.colortrace") || COLOR_TRACE_COUNT >= 10) return;
                if (r < 0.4f || g > 0.2f || b > 0.2f) return;
                COLOR_TRACE_COUNT++;
                com.legacybridge.Logger.warn("[colortrace] " + fn + "(" + r + "," + g + "," + b + "," + a
                                + ") from:\n" + java.util.Arrays.toString(
                                new Throwable().getStackTrace()).replace(", ", "\n  "));
        }

        public static void glColor3f(float r, float g, float b) {
                glColor4f(r, g, b, 1f);
        }

        public static void glColor4d(double r, double g, double b, double a) {
                glColor4f((float) r, (float) g, (float) b, (float) a);
        }

        public static void glColor3d(double r, double g, double b) {
                glColor4f((float) r, (float) g, (float) b, 1.0f);
        }

        public static void glColor4i(int r, int g, int b, int a) {
                colorTrace("glColor4i", r / 255f, g / 255f, b / 255f, a / 255f);
                glColor4f(r / 255f, g / 255f, b / 255f, a / 255f);
        }

        public static void glColor3i(int r, int g, int b) {
                glColor4i(r, g, b, 255);
        }

        public static void glColor4ub(byte r, byte g, byte b, byte a) {
                colorTrace("glColor4ub", (r & 255) / 255f, (g & 255) / 255f, (b & 255) / 255f, (a & 255) / 255f);
                glColor4f((r & 255) / 255f, (g & 255) / 255f, (b & 255) / 255f, (a & 255) / 255f);
        }

        public static void glColor3ub(byte r, byte g, byte b) {
                glColor4ub(r, g, b, (byte) 255);
        }

        public static void glColor4ui(int r, int g, int b, int a) {
                glColor4i((int) (r & 0xFFFFFFFFL), (int) (g & 0xFFFFFFFFL), (int) (b & 0xFFFFFFFFL), (int) (a & 0xFFFFFFFFL));
        }

        public static void glColor4us(short r, short g, short b, short a) {
                glColor4f((r & 0xFFFF) / 65535f, (g & 0xFFFF) / 65535f, (b & 0xFFFF) / 65535f, (a & 0xFFFF) / 65535f);
        }

        public static void glColor4bv(java.nio.ByteBuffer buf) {
                glColor4ub(buf.get(), buf.get(), buf.get(), buf.get());
        }

        public static void glColorPointer(int size, int type, int stride, java.nio.Buffer pointer) {                            }
        public static void glVertexPointer(int size, int type, int stride, java.nio.Buffer pointer) {                            }
        public static void glTexCoordPointer(int size, int type, int stride, java.nio.Buffer pointer) {                            }
        public static void glNormalPointer(int type, int stride, java.nio.Buffer pointer) {                            }
        public static void glEnableClientState(int cap) { }
        public static void glDisableClientState(int cap) { }
        public static void glDrawArrays(int mode, int first, int count) { }
        public static void glDrawElements(int mode, java.nio.ByteBuffer indices) { }

        public static void glTexCoord2f(float u, float v) {
                tu = u; tv = v; hasUV = true;
        }

        public static void glTexCoord2d(double u, double v) {
                glTexCoord2f((float) u, (float) v);
        }

        public static void glTexCoord2i(int u, int v) {
                glTexCoord2f((float) u, (float) v);
        }

        public static void glMultiTexCoord2f(int unit, float u, float v) {
                glTexCoord2f(u, v);
        }

        public static void glActiveTexture(int unit) {                   }

        public static void glNormal3f(float x, float y, float z) {
                nx = x; ny = y; nz = z; hasNormal = true;
        }

        public static void glNormal3d(double x, double y, double z) {
                glNormal3f((float) x, (float) y, (float) z);
        }

        public static void glNormal3i(int x, int y, int z) {
                glNormal3f((float) x, (float) y, (float) z);
        }

                                                                          
                                                                       
        public static volatile long VERTEX_TOTAL = 0;

                                                           
        public static long vertexCount() {
                return VERTEX_TOTAL;
        }

        public static void glBegin(int mode) {
                drawing = true;
                drawModePrim = mode;
                verts.clear();
                vflags.clear();
                hasUV = false;
                hasNormal = false;
        }

        public static void glVertex2f(float x, float y) {
                glVertex3f(x, y, 0f);
        }

        public static void glVertex3f(float x, float y, float z) {
                VERTEX_TOTAL++;
                verts.add(new float[]{x, y, z, hasUV ? tu : 0f, hasUV ? tv : 0f, hasNormal ? nx : 0f, hasNormal ? ny : 0f, hasNormal ? nz : 0f});
                vflags.add(new int[]{hasUV ? 1 : 0, hasNormal ? 1 : 0,
                                ((int) (ca * 255f) & 255) << 24 | ((int) (cr * 255f) & 255) << 16 | ((int) (cg * 255f) & 255) << 8 | ((int) (cb * 255f) & 255)});
        }

        public static void glVertex2d(double x, double y) {
                glVertex3f((float) x, (float) y, 0f);
        }

        public static void glVertex3d(double x, double y, double z) {
                glVertex3f((float) x, (float) y, (float) z);
        }

        public static void glVertex2i(int x, int y) {
                glVertex3f((float) x, (float) y, 0f);
        }

        public static void glVertex3i(int x, int y, int z) {
                glVertex3f((float) x, (float) y, (float) z);
        }

        public static void glVertex4f(float x, float y, float z, float w) {
                glVertex3f(x / w, y / w, z / w);
        }

                                                                             
                                                                                
                                                                              
                                                                        
                                                                             
        public static net.minecraft.client.render.tessellator.TessellatorGeneral activeEntityTess;

                                                                                  
                                                                          
                                                                       
                                                                             
                                                                           
                                                                             
                                                                        
                                                                             
                                                                      
                                                                       
                                                                              
                                                                            
                                                                          
                                                                             
                                                                         
                                                                         
                               
        private static boolean entityGLSaved;
        private static int savedU0, savedU2, savedU3;
        private static int blackLayerTex;

                                                                           
                                                                          
                                                             
        private static byte entityLight = -1;

                                                                           
                                                                           
        public static boolean canBatchLegacyEntityQuads() {
                return activeEntityTess != null && compilingList == 0 && !drawing
                        && !Boolean.getBoolean("legacybridge.disableModelQuadBatching");
        }
                                                                         
                                                                         
                                                                           
                                                                              
                                                                             
                                                                               
           
        private static final java.util.Set<String> nativeStandaloneWarned=java.util.concurrent.ConcurrentHashMap.newKeySet();
        public static boolean renderNativeStandaloneBlock(net.minecraft.src.Block shim,int legacyMeta){
                if(shim==null||activeEntityTess==null||compilingList!=0||drawing||!glReady())return false;
                net.minecraft.core.block.Block<?> nativeBlock=null;
                int meta=legacyMeta;
                if(shim.vanillaStatic){
                        var variant=com.legacybridge.LegacyVanillaVariants.target(shim.legacyId,legacyMeta);
                        if(variant!=null){nativeBlock=variant;meta=com.legacybridge.LegacyVanillaVariants.nativeData(shim.legacyId,legacyMeta,0);}
                        else if(legacyMeta==0&&com.legacybridge.VanillaBlocks.byLegacyId(shim.legacyId) instanceof net.minecraft.core.block.Block<?> b)nativeBlock=b;
                }else {
                        var registered=com.legacybridge.LegacyContentRegistry.blockOf(shim);
                        if(registered!=null&&registered.registered&&registered.btaBlock instanceof net.minecraft.core.block.Block<?> b)nativeBlock=b;
                }
                if(nativeBlock==null)return false;
                var model=net.minecraft.client.render.block.model.BlockModelDispatcher.getInstance().getDispatch(nativeBlock);
                if(model==null||!model.shouldItemRender3d()||model instanceof com.legacybridge.client.LegacyBlockModelCustom<?>)return false;
                int program=GL11C.glGetInteger(GL20C.GL_CURRENT_PROGRAM);
                int active=GL11C.glGetInteger(GL13C.GL_ACTIVE_TEXTURE);
                int[] bindings=new int[4];
                for(int i=0;i<4;i++){GL13C.glActiveTexture(GL13C.GL_TEXTURE0+i);bindings[i]=GL11C.glGetInteger(GL_TEXTURE_BINDING_2D);}
                GL13C.glActiveTexture(active);
                GLRenderer.pushFrame();
                try{
                        GLRenderer.setShader(Shaders.ITEM);
                        GLRenderer.textureM4f().identity();
                        GLRenderer.setColor4f(1,1,1,1);
                        GLRenderer.globalSetUniforms(Shaders.ITEM);
                        net.minecraft.client.render.texture.stitcher.TextureRegistry.worldAtlas.bind();
                        model.renderStandalone(activeEntityTess,meta,entityLight);
                        return true;
                }catch(RuntimeException|LinkageError bad){
                        if(nativeStandaloneWarned.add(nativeBlock.namespaceId().toString()))
                                com.legacybridge.Logger.warn("[renderblocks] native entity standalone failed: "+bad);
                        return false;
                }finally{
                        GLRenderer.popFrame();
                        for(int i=0;i<4;i++){GL13C.glActiveTexture(GL13C.GL_TEXTURE0+i);GL11C.glBindTexture(GL_TEXTURE_2D,bindings[i]);}
                        GL13C.glActiveTexture(active);GL20C.glUseProgram(program);
                }
        }
        public static volatile long ENTITY_BATCH_TOTAL = 0;
        public static long entityBatchCount() { return ENTITY_BATCH_TOTAL; }

        public static void beginEntityDraw(net.minecraft.client.render.tessellator.TessellatorGeneral t) {
                beginEntityDraw(t, (byte) -1);
        }

        public static void beginEntityDraw(net.minecraft.client.render.tessellator.TessellatorGeneral t, byte light) {
                activeEntityTess = t;
                entityLight = light;
                entityGLSaved = false;                                       
        }

                                                                             
                                                                          
        private static void saveAndNeutralizeLayers() {
                if (entityGLSaved) return;
                entityGLSaved = true;
                try {
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                        savedU0 = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE2);
                        savedU2 = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                        org.lwjgl.opengl.GL13.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, blackLayerTexture());
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE3);
                        savedU3 = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                        org.lwjgl.opengl.GL13.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, blackLayerTexture());
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[gl11] layer neutralize failed: " + t);
                }
        }

        public static void endEntityDraw() {
                activeEntityTess = null;
                entityLight = -1;
                if (!entityGLSaved) return;
                entityGLSaved = false;
                try {
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, savedU0);
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE2);
                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, savedU2);
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE3);
                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, savedU3);
                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[gl11] layer restore failed: " + t);
                }
        }

                                                                                     
        private static int blackLayerTexture() {
                if (blackLayerTex != 0) return blackLayerTex;
                int id = org.lwjgl.opengl.GL11.glGenTextures();
                java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocateDirect(4);
                bb.put(new byte[]{0, 0, 0, (byte) 255}).flip();
                org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, id);
                org.lwjgl.opengl.GL11.glTexImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                                org.lwjgl.opengl.GL11.GL_RGBA, 1, 1, 0,
                                org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, bb);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_NEAREST);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_NEAREST);
                org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, entityGLSaved ? savedU0 : 0);
                blackLayerTex = id;
                com.legacybridge.Logger.info("[gl11] black layer texture created: glId=" + id);
                return id;
        }

                                                                             
                                                                                
                                                                         
                                                                         
                                                                               
        public static boolean glReady() {
                try {
                        return org.lwjgl.opengl.GL.getCapabilities() != null;
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                           
                                                            
        private static int fakeTexName = 0x70000000;

        private static int nextFakeTextureName() {
                return fakeTexName++;
        }

                                                                              
        private static int BATCH_TRACE_LEFT = Integer.getInteger("legacybridge.batchtrace", 0);

        public static void glEnd() {
                drawing = false;
                if (verts.isEmpty()) return;
                if (activeEntityTess != null && compilingList == 0) ENTITY_BATCH_TOTAL++;
                                                                                  
                                                                                    
                                                                          
                                                                              
                                                                               
                if (BATCH_TRACE_LEFT > 0) {
                        boolean smallOnly = Boolean.getBoolean("legacybridge.batchtrace.small");
                        boolean skip = false;
                        if (smallOnly) {
                                for (int i = 0; i < verts.size() && !skip; i++) {
                                        float[] v = verts.get(i);
                                        if (Math.abs(v[0]) > 5f || Math.abs(v[1]) > 5f || Math.abs(v[2]) > 5f) skip = true;
                                }
                        }
                        if (!skip) {
                                BATCH_TRACE_LEFT--;
                                StringBuilder sb = new StringBuilder("[batchtrace] mode=" + drawModePrim
                                                + " n=" + verts.size() + " compiling=" + (compilingList != 0));
                                for (int i = 0; i < Math.min(verts.size(), 8); i++) {
                                        float[] v = verts.get(i);
                                        int[] f = vflags.get(i);
                                        sb.append(String.format(" | v%d p=(%.2f,%.2f,%.2f) uv=(%.4f,%.4f)%s",
                                                        i, v[0], v[1], v[2], v[3], v[4], (f[0] != 0 ? "" : " NOTEX")));
                                }
                                com.legacybridge.Logger.info(sb.toString());
                        }
                }
                if (compilingList != 0) {
                                                                              
                                                                           
                                                                             
                                                                           
                                                                          
                                                                            
                                                                             
                                                                          
                                                                              
                                                                        
                                                       
                        List<String> cmds = listNames.get(compilingList);
                        List<Float> args = listArgs.get(compilingList);
                        if (cmds != null && args != null) {
                                                                                
                                if (Boolean.getBoolean("legacybridge.colortrace")
                                                && !vflags.isEmpty() && BATCH_TRACE_COUNT < 6) {
                                        int c0 = vflags.get(0)[2];
                                        int rr = (c0 >> 16) & 255, gg = (c0 >> 8) & 255, bb2 = c0 & 255;
                                        if (rr > 100 && gg < 50 && bb2 < 50) {
                                                BATCH_TRACE_COUNT++;
                                                com.legacybridge.Logger.warn("[colortrace] batch record list=" + compilingList
                                                                + " color=0x" + Integer.toHexString(c0) + " from:\n"
                                                                + java.util.Arrays.toString(new Throwable().getStackTrace())
                                                                                .replace(", ", "\n  "));
                                        }
                                }
                                cmds.add("batch");
                                args.add((float) drawModePrim);
                                args.add((float) verts.size());
                                for (int i = 0; i < verts.size(); i++) {
                                        float[] v = verts.get(i);
                                        int[] f = vflags.get(i);
                                        args.add(v[0]); args.add(v[1]); args.add(v[2]);       
                                        args.add(v[3]); args.add(v[4]);                      
                                        args.add(v[5]); args.add(v[6]); args.add(v[7]);          
                                        args.add((float) ((f[0] != 0 ? 1 : 0) | (f[1] != 0 ? 2 : 0)));
                                                                                      
                                                                                         
                                                                                  
                                                                                         
                                                                                      
                                                                                   
                                                                                         
                                                                              
                                        args.add((float) (f[2] & 0xFFFF));
                                        args.add((float) ((f[2] >>> 16) & 0xFFFF));
                                }
                        }
                        LB_LISTS_RECORDED.incrementAndGet();
                        verts.clear();
                        vflags.clear();
                        return;
                }
                if (!glReady()) {
                                                                                  
                                                                              
                        verts.clear();
                        vflags.clear();
                        return;
                }
                DrawMode mode;
                switch (drawModePrim) {
                        case GL_TRIANGLES: mode = DrawMode.TRIANGLES; break;
                        case GL_TRIANGLE_STRIP: mode = DrawMode.TRIANGLE_STRIP; break;
                        case GL_TRIANGLE_FAN: mode = DrawMode.TRIANGLE_FAN; break;
                        case GL_LINES: mode = DrawMode.LINES; break;
                        case GL_LINE_STRIP: mode = DrawMode.LINE_STRIP; break;
                        case GL_LINE_LOOP: mode = DrawMode.LINE_LOOP; break;
                        case GL_POINTS: mode = DrawMode.POINTS; break;
                        default: mode = DrawMode.QUADS; break;
                }
                try {
                        GLRenderer.pushFrame();
                        if (blendEnabled) {
                                GLRenderer.enableState(State.BLEND);
                                GLRenderer.setBlendFunc(blendOf(blendS), blendOf(blendD));
                        }
                        if (alphaTestEnabled) {
                                GLRenderer.setAlphaTest(alphaTestRef);
                        }
                        boolean textured = texture2DEnabled && (boundTexture != 0 || externalTexture != null) && hasUV;
                        if (ENT_NOTEX) textured = false;                                      
                        net.minecraft.client.render.tessellator.TessellatorGeneral gen = activeEntityTess;
                        if (gen != null) {
                                ENT_FLUSHES++;
                                if (Boolean.getBoolean("legacybridge.enttexdebug") && ENT_FLUSHES <= 60) {
                                        int boundNow = 0, activeUnit = 0, u0bind = 0, u1bind = 0;
                                        try {
                                                activeUnit = org.lwjgl.opengl.GL11.glGetInteger(0x84E0);                     
                                                boundNow = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                                                org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                                                u0bind = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                                                org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE1);
                                                u1bind = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                                                org.lwjgl.opengl.GL13.glActiveTexture(activeUnit);
                                        } catch (Throwable ignored) {
                                        }
                                                                                                  
                                                                                                   
                                                                                                    
                                        int dumpId = Integer.getInteger("legacybridge.texdump", 0);
                                        if (dumpId != 0 && dumpId == u0bind && ENT_FLUSHES <= 40 && !TEX_DUMPED) {
                                                TEX_DUMPED = true;
                                                try {
                                                        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                                                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, dumpId);
                                                        int tw = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(
                                                                        org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, 0x1000);                    
                                                        int th = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(
                                                                        org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, 0x1001);                     
                                                        java.nio.ByteBuffer pb = java.nio.ByteBuffer.allocateDirect(
                                                                        Math.max(1, tw) * Math.max(1, th) * 4);
                                                        org.lwjgl.opengl.GL11.glGetTexImage(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                                                                        org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, pb);
                                                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, u0bind);
                                                        pb.rewind();
                                                        StringBuilder sb = new StringBuilder();
                                                        int r = 0, g = 0, b = 0, n = 0;
                                                        int maxPx = Math.min(64, pb.remaining() / 4);
                                                        for (int px = 0; px < maxPx; px++) {
                                                                int R = pb.get() & 255, G = pb.get() & 255, B = pb.get() & 255, A = pb.get() & 255;
                                                                if (px < 12) sb.append(String.format("(%d,%d,%d,%d) ", R, G, B, A));
                                                                r += R; g += G; b += B; n++;
                                                        }
                                                        com.legacybridge.Logger.info("[texdump] glId=" + dumpId + " " + tw + "x" + th
                                                                        + " first pixels: " + sb
                                                                        + " avg64=(" + (r / Math.max(1, n)) + "," + (g / Math.max(1, n)) + "," + (b / Math.max(1, n)) + ")");
                                                } catch (Throwable t) {
                                                        com.legacybridge.Logger.warn("[texdump] failed: " + t);
                                                }
                                        }
                                        Matrix4fStack mdl = stackFor(GL_MODELVIEW);
                                        String ndc = "?";
                                        try {
                                                if (!verts.isEmpty() && mdl != null) {
                                                        org.joml.Matrix4fStack vw = stackFor(GLB_VIEW);
                                                        org.joml.Matrix4fStack pr = stackFor(GL_PROJECTION);
                                                        org.joml.Vector4f v4 = new org.joml.Vector4f(
                                                                        verts.get(0)[0], verts.get(0)[1], verts.get(0)[2], 1.0f);
                                                        if (mdl != null) mdl.transform(v4);
                                                        if (vw != null) vw.transform(v4);
                                                        if (pr != null) pr.transform(v4);
                                                        if (v4.w != 0) {
                                                                ndc = String.format("%.2f,%.2f,%.2f",
                                                                                v4.x / v4.w, v4.y / v4.w, v4.z / v4.w);
                                                        }
                                                }
                                        } catch (Throwable ignored) {
                                        }
                                                                                              
                                        String colDiag = "";
                                        try {
                                                Object inst = GLRenderer.class.getField("instance").get(null);
                                                java.lang.reflect.Field cc = inst.getClass().getDeclaredField("currentColor");
                                                cc.setAccessible(true);
                                                int cur = cc.getInt(inst);
                                                Object l0 = GLRenderer.class.getMethod("globalGetLight0").invoke(null);
                                                Object l0d = l0.getClass().getField("diffuse").get(l0);
                                                Object amb = GLRenderer.class.getMethod("globalGetLightModelAmbient").invoke(null);
                                                colDiag = " curCol=0x" + Integer.toHexString(cur)
                                                                + " l0diff=" + l0d
                                                                + " ambient=" + amb;
                                        } catch (Throwable ignored) {
                                        }
                                        com.legacybridge.Logger.info("[enttex] flush#" + ENT_FLUSHES
                                                        + " textured=" + textured
                                                        + " tex2d=" + texture2DEnabled
                                                        + " boundTex=" + boundTexture
                                                        + " ext=" + (externalTexture == null ? "null"
                                                                        : String.valueOf(externalTexture.id()))
                                                        + " glBoundNow=" + boundNow
                                                        + " activeUnit=" + (activeUnit - 33984)
                                                        + " u0bind=" + u0bind + " u1bind=" + u1bind
                                                        + " hasUV=" + hasUV + " verts=" + verts.size()
                                                        + " model=" + (mdl == null ? "NULL" : diag(mdl))
                                                        + " v0=" + (verts.isEmpty() ? "-" : (verts.get(0)[0] + "," + verts.get(0)[1] + "," + verts.get(0)[2]))
                                                        + " ndc0=(" + ndc + ")" + colDiag);
                                }
                                                                                              
                                                                                              
                                                                                              
                                                                                             
                                                                                            
                                                                                            
                                                                                              
                                                                                        
                                                                                    
                                                                                     
                                                                              
                                net.minecraft.client.render.shader.Shader eshader =
                                                textured ? Shaders.ITEM : Shaders.COLOR;
                                GLRenderer.setShader(eshader);
                                                                                                 
                                                                                                
                                                                                              
                                GLRenderer.globalSetUniforms(eshader);
                                if (textured) {
                                                                                               
                                                                                                   
                                        saveAndNeutralizeLayers();
                                        try {
                                                org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                                        } catch (Throwable ignored) {
                                        }
                                }
                                if (textured && externalTexture != null) {
                                        bindThroughManager(externalTexture);
                                                                                                 
                                                                                                  
                                                                                                  
                                                                                             
                                                                                                 
                                                                                               
                                        try {
                                                org.lwjgl.opengl.GL11.glTexParameteri(
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER,
                                                                org.lwjgl.opengl.GL11.GL_NEAREST);
                                                org.lwjgl.opengl.GL11.glTexParameteri(
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER,
                                                                org.lwjgl.opengl.GL11.GL_NEAREST);
                                                org.lwjgl.opengl.GL11.glTexParameteri(
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S,
                                                                org.lwjgl.opengl.GL11.GL_CLAMP);
                                                org.lwjgl.opengl.GL11.glTexParameteri(
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                                                                org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T,
                                                                org.lwjgl.opengl.GL11.GL_CLAMP);
                                        } catch (Throwable ignored) {
                                        }
                                }
                                try {
                                        GLRenderer.textureM4f().identity();
                                } catch (Throwable ignored) {
                                }
                                byte lb;
                                if (entityLight != -1) {
                                                                                                 
                                        lb = entityLight;
                                } else {
                                        lb = 0;
                                        lb = net.minecraft.core.util.helper.LightIndexHelper.setBlockLight(lb, 15);
                                        lb = net.minecraft.core.util.helper.LightIndexHelper.setSkyLight(lb, 15);
                                }
                                GLRenderer.setLightmapCoord1i(lb & 0xFF);
                                                                                       
                                                                                                
                                                                                               
                                                                                            
                                                                                              
                                                                                                
                                                                                                  
                                int lb$savedProgram = 0, lb$savedUnit = 0, lb$savedTex = 0;
                                boolean lb$stateSaved = false;
                                try {
                                        java.nio.IntBuffer tmp = java.nio.ByteBuffer.allocateDirect(16)
                                                        .order(java.nio.ByteOrder.nativeOrder()).asIntBuffer();
                                        GL20C.glGetIntegerv(GL20C.GL_CURRENT_PROGRAM, tmp);
                                        lb$savedProgram = tmp.get(0);
                                        GL11C.glGetIntegerv(GL13C.GL_ACTIVE_TEXTURE, tmp);
                                        lb$savedUnit = tmp.get(0);
                                        GL11C.glGetIntegerv(GL11C.GL_TEXTURE_BINDING_2D, tmp);
                                        lb$savedTex = tmp.get(0);
                                        lb$stateSaved = true;
                                } catch (Throwable ignored) {
                                }
                                gen.startDrawing(mode);
                                                                                              
                                                                                      
                                try {
                                        gen.setLightmapCoord1i(lb & 0xFF);
                                } catch (Throwable ignored) {
                                }
                                for (int i = 0; i < verts.size(); i++) {
                                        float[] v = verts.get(i);
                                        int[] f = vflags.get(i);
                                        gen.setColor1i(f[2]);
                                        if (!ENT_NOTEX) {
                                                if (f[1] != 0) gen.setNormal(v[5], v[6], v[7]);
                                                if (f[0] != 0) gen.addVertexWithUV(v[0], v[1], v[2], v[3], v[4]);
                                                else gen.addVertex(v[0], v[1], v[2]);
                                        } else {
                                                gen.addVertex(v[0], v[1], v[2]);
                                        }
                                }
                                gen.draw();
                                if (lb$stateSaved) {
                                        try {
                                                GL13C.glActiveTexture(lb$savedUnit);
                                                GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, lb$savedTex);
                                                GL20C.glUseProgram(lb$savedProgram);
                                        } catch (Throwable ignored) {
                                        }
                                }
                                return;
                        }
                        GLRenderer.setShader(textured ? Shaders.INTERFACE : Shaders.COLOR);
                                                                                   
                                                                                 
                                                                                      
                        if (textured && externalTexture != null) {
                                bindThroughManager(externalTexture);
                                String requested = com.legacybridge.LegacyGuiBridge.pathOfTexture(boundTexture);
                                if (requested != null && !requested.equals(com.legacybridge.LegacyGuiBridge.textureResourcePath(requested))) {
                                        if (requested.contains("%blur%")) {
                                                GL11C.glTexParameteri(GL_TEXTURE_2D, GL11C.GL_TEXTURE_MIN_FILTER, GL11C.GL_LINEAR);
                                                GL11C.glTexParameteri(GL_TEXTURE_2D, GL11C.GL_TEXTURE_MAG_FILTER, GL11C.GL_LINEAR);
                                        }
                                        if (requested.contains("%clamp%")) {
                                                GL11C.glTexParameteri(GL_TEXTURE_2D, GL11C.GL_TEXTURE_WRAP_S, 33071);
                                                GL11C.glTexParameteri(GL_TEXTURE_2D, GL11C.GL_TEXTURE_WRAP_T, 33071);
                                        }
                                }
                        }
                        net.minecraft.client.render.tessellator.TessellatorShader t = GLRenderer.getTessellator();
                        t.startDrawing(mode);
                                                                                   
                                                                                   
                                                                                      
                                                                               
                                                                 
                        try {
                                GLRenderer.textureM4f().identity();
                        } catch (Throwable ignored) {
                        }
                                                                                      
                                                                             
                                                                               
                                                                                
                                                                              
                                                                  
                        try {
                                byte li = net.minecraft.core.util.helper.LightIndexHelper.setBlockLight((byte) 0, 15);
                                li = net.minecraft.core.util.helper.LightIndexHelper.setSkyLight(li, 15);
                                t.setLightmapCoord1i(li & 0xFF);
                                GLRenderer.setLightmapCoord1i(li & 0xFF);
                        } catch (Throwable ignored) {
                        }
                        for (int i = 0; i < verts.size(); i++) {
                                float[] v = verts.get(i);
                                int[] f = vflags.get(i);
                                t.setColor1i(f[2]);
                                if (f[1] != 0) t.setNormal(v[5], v[6], v[7]);
                                if (f[0] != 0) t.addVertexWithUV(v[0], v[1], v[2], v[3], v[4]);
                                else t.addVertex(v[0], v[1], v[2]);
                        }
                        t.draw();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[gl11] glEnd flush failed: " + t);
                } finally {
                        try {
                                GLRenderer.popFrame();
                        } catch (Throwable ignored) {
                        }
                }
        }

                                                                           
                                                                             
                                                                        
        public static void entDebugQuad(double x, double y, double z) {
                try {
                                                                                
                                                                            
                        try {
                                org.joml.Matrix4fStack view = stackFor(GLB_VIEW);                                    
                                org.joml.Matrix4fStack proj = stackFor(GL_PROJECTION);
                                org.joml.Matrix4fStack model = stackFor(GL_MODELVIEW);
                                com.legacybridge.Logger.info("[entdebug] model=" + (model == null ? "NULL" : diag(model))
                                                + " proj=" + (proj == null ? "NULL" : diag(proj))
                                                + " view=" + (view == null ? "NULL" : diag(view)));
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[entdebug] matrix dump failed: " + t);
                        }
                        GLRenderer.pushFrame();
                        GLRenderer.setShader(Shaders.COLOR);
                        GLRenderer.globalSetUniforms(Shaders.COLOR);
                        net.minecraft.client.render.tessellator.TessellatorGeneral g = activeEntityTess;
                        if (g == null) {
                                com.legacybridge.Logger.warn("[entdebug] no active entity tessellator - skipping");
                                return;
                        }
                        byte li = net.minecraft.core.util.helper.LightIndexHelper.setBlockLight((byte) 0, 15);
                        li = net.minecraft.core.util.helper.LightIndexHelper.setSkyLight(li, 15);
                        GLRenderer.setLightmapCoord1i(li & 0xFF);
                        g.startDrawing(DrawMode.QUADS);
                                                                                    
                                                                                  
                        g.setLightmapCoord1i(li & 0xFF);
                        float s = 0.6f;
                        float x0 = (float) x - s, y0 = (float) y, z0 = (float) z - s;
                        float x1 = (float) x + s, y1 = (float) y + 2 * s, z1 = (float) z + s;
                        g.setColor1i(0xFFFF00FF);           
                        g.addVertex(x0, y0, z0);
                        g.addVertex(x1, y0, z0);
                        g.addVertex(x1, y1, z0);
                        g.addVertex(x0, y1, z0);
                        g.draw();
                        com.legacybridge.Logger.info("[entdebug] quad A (COLOR) drawn at " + x + "/" + y + "/" + z);
                                                                 
                                                             
                                                                                  
                        try {
                                GLRenderer.setShader(Shaders.ENTITY);
                                GLRenderer.globalSetUniforms(Shaders.ENTITY);
                                try { Shaders.ENTITY.uniformVec2f("uLightmap", 0.96875f, 0.96875f); } catch (Throwable ignored) {}
                                g.startDrawing(DrawMode.QUADS);
                                g.setLightmapCoord1i(li & 0xFF);
                                g.setColor1i(0xFF00FF00);         
                                g.addVertex(x0, y0, z1);
                                g.addVertex(x1, y0, z1);
                                g.addVertex(x1, y1, z1);
                                g.addVertex(x0, y1, z1);
                                g.draw();
                                com.legacybridge.Logger.info("[entdebug] quad B (ENTITY, no tex) drawn");
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[entdebug] quad B failed: " + t);
                        }
                        try {
                                if (externalTexture != null) {
                                        GLRenderer.setShader(Shaders.ENTITY);
                                        GLRenderer.globalSetUniforms(Shaders.ENTITY);
                                        try { Shaders.ENTITY.uniformVec2f("uLightmap", 0.96875f, 0.96875f); } catch (Throwable ignored) {}
                                        bindThroughManager(externalTexture);
                                        GLRenderer.textureM4f().identity();
                                        g.startDrawing(DrawMode.QUADS);
                                        g.setLightmapCoord1i(li & 0xFF);
                                        g.setColor1i(0xFFFFFFFF);
                                        g.addVertexWithUV(x0, y0 + 1.2f, z0, 0.0, 1.0);
                                        g.addVertexWithUV(x1, y0 + 1.2f, z0, 1.0, 1.0);
                                        g.addVertexWithUV(x1, y1 + 1.2f, z0, 1.0, 0.0);
                                        g.addVertexWithUV(x0, y1 + 1.2f, z0, 0.0, 0.0);
                                        g.draw();
                                        com.legacybridge.Logger.info("[entdebug] quad C (ENTITY + extTex " + externalTexture.id() + ") drawn");
                                }
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[entdebug] quad C failed: " + t);
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[entdebug] quad failed: " + t);
                } finally {
                        try {
                                GLRenderer.popFrame();
                        } catch (Throwable ignored) {
                        }
                }
        }

                                                                         
        private static String diag(org.joml.Matrix4f m) {
                return String.format("[%.2f %.2f %.2f %.2f | %.3f %.3f %.3f]",
                                m.m00(), m.m11(), m.m22(), m.m33(),
                                m.m30(), m.m31(), m.m32());
        }

        private static BlendFactor blendOf(int f) {
                switch (f) {
                        case GL_ONE: return BlendFactor.ONE;
                        case GL_SRC_COLOR: return BlendFactor.SRC_COLOR;
                        case GL_ONE_MINUS_SRC_COLOR: return BlendFactor.ONE_MINUS_SRC_COLOR;
                        case GL_DST_COLOR: return BlendFactor.DST_COLOR;
                        case GL_ONE_MINUS_DST_COLOR: return BlendFactor.ONE_MINUS_DST_COLOR;
                        case GL_SRC_ALPHA: return BlendFactor.SRC_ALPHA;
                        case GL_ONE_MINUS_SRC_ALPHA: return BlendFactor.ONE_MINUS_SRC_ALPHA;
                        case GL_DST_ALPHA: return BlendFactor.DST_ALPHA;
                        case GL_ONE_MINUS_DST_ALPHA: return BlendFactor.ONE_MINUS_DST_ALPHA;
                        default: return BlendFactor.ZERO;
                }
        }

        private static CompareFunc depthOf(int f) {
                switch (f) {
                        case GL_NEVER: return CompareFunc.NEVER;
                        case GL_ALWAYS: return CompareFunc.ALWAYS;
                        case GL_EQUAL: return CompareFunc.EQUAL;
                        case GL_NOTEQUAL: return CompareFunc.NOT_EQUAL;
                        case GL_GREATER: return CompareFunc.GREATER;
                        case GL_GEQUAL: return CompareFunc.GREATER_EQUAL;
                        case GL_LEQUAL: return CompareFunc.LESS_EQUAL;
                        default: return CompareFunc.LESS;
                }
        }

                                                                                   

        public static void glEnable(int cap) {
                glEnableDisable(cap, true);
        }

        public static void glDisable(int cap) {
                glEnableDisable(cap, false);
        }

        private static void glEnableDisable(int cap, boolean on) {
                if (!glReady()) {
                                                                        
                        switch (cap) {
                                case GL_BLEND: blendEnabled = on; break;
                                case GL_ALPHA_TEST: alphaTestEnabled = on; break;
                                case GL_TEXTURE_2D: texture2DEnabled = on; if (!on) externalTexture = null; break;
                                default: break;
                        }
                        return;
                }
                switch (cap) {
                        case GL_BLEND:
                                blendEnabled = on;
                                if (on) {
                                        GLRenderer.enableState(State.BLEND);
                                        GLRenderer.setBlendFunc(blendOf(blendS), blendOf(blendD));
                                } else GLRenderer.disableState(State.BLEND);
                                break;
                        case GL_DEPTH_TEST:
                                if (on) GLRenderer.enableState(State.DEPTH_TEST);
                                else GLRenderer.disableState(State.DEPTH_TEST);
                                break;
                        case GL_CULL_FACE:
                                if (on) GLRenderer.enableState(State.CULL_FACE);
                                else GLRenderer.disableState(State.CULL_FACE);
                                break;
                        case GL_SCISSOR_TEST:
                                if (on) GLRenderer.enableState(State.SCISSOR_TEST);
                                else GLRenderer.disableState(State.SCISSOR_TEST);
                                break;
                        case GL_STENCIL_TEST:
                                if (on) GLRenderer.enableState(State.STENCIL_TEST);
                                else GLRenderer.disableState(State.STENCIL_TEST);
                                break;
                        case GL_POLYGON_OFFSET_FILL:
                                if (on) GLRenderer.enableState(State.POLYGON_OFFSET_FILL);
                                else GLRenderer.disableState(State.POLYGON_OFFSET_FILL);
                                break;
                        case GL_ALPHA_TEST:
                                alphaTestEnabled = on;
                                GLRenderer.setAlphaTest(on ? alphaTestRef : 0f);
                                break;
                        case GL_TEXTURE_2D:
                                texture2DEnabled = on;
                                if (!on) externalTexture = null;
                                break;
                        default:
                                                                                                         
                                break;
                }
        }

        public static boolean glIsEnabled(int cap) {
                switch (cap) {
                        case GL_BLEND: return blendEnabled;
                        case GL_TEXTURE_2D: return texture2DEnabled;
                        case GL_ALPHA_TEST: return alphaTestEnabled;
                        case GL_DEPTH_TEST: return glReady()&&GLRenderer.isStateEnabled(State.DEPTH_TEST);
                        case GL_CULL_FACE: return glReady()&&GLRenderer.isStateEnabled(State.CULL_FACE);
                        case GL_SCISSOR_TEST: return glReady()&&GLRenderer.isStateEnabled(State.SCISSOR_TEST);
                        case GL_STENCIL_TEST: return glReady()&&GLRenderer.isStateEnabled(State.STENCIL_TEST);
                        case GL_POLYGON_OFFSET_FILL: return glReady()&&GLRenderer.isStateEnabled(State.POLYGON_OFFSET_FILL);
                        default: return false;
                }
        }

        public static void glBlendFunc(int s, int d) {
                blendS = s;
                blendD = d;
                if (blendEnabled) GLRenderer.setBlendFunc(blendOf(s), blendOf(d));
        }

        public static void glAlphaFunc(int func, float ref) {
                alphaTestRef = ref;
                if (alphaTestEnabled) GLRenderer.setAlphaTest(ref);
        }

        public static void glDepthFunc(int func) {
                GLRenderer.setDepthFunc(depthOf(func));
        }

        public static void glDepthMask(boolean mask) {
                GLRenderer.setDepthMask(mask);
        }

        public static void glCullFace(int face) {
                if (face == GL_FRONT) GLRenderer.setCullFace(CullFace.FRONT);
                else if (face == GL_BACK) GLRenderer.setCullFace(CullFace.BACK);
                else GLRenderer.setCullFace(CullFace.FRONT_AND_BACK);
        }

        public static void glFrontFace(int winding) {
                GLRenderer.setFrontFace(winding == GL_CW ? FrontFace.CW : FrontFace.CCW);
        }

        public static void glLineWidth(float w) {
                GLRenderer.setLineWidth(w);
        }

        public static void glPolygonOffset(float factor, float units) {
                GLRenderer.setPolygonOffset(factor, units);
        }

        public static void glColorMask(boolean r, boolean g, boolean b, boolean a) {
                GLRenderer.setColorMask(r, g, b, a);
        }

                                                                                      

        public static void glBindTexture(int target, int id) {
                if (target != GL_TEXTURE_2D) return;
                if(com.legacybridge.LegacyTextureProbe.captureBind(id))return;
                boundTexture = id;
                                                                               
                                                                                  
                                            
                if (compilingList != 0) {
                        List<String> cmds = listNames.get(compilingList);
                        List<Float> args = listArgs.get(compilingList);
                        if (cmds != null && args != null && (cmds.isEmpty() || !"tex".equals(cmds.get(cmds.size() - 1)))) {
                                cmds.add("tex");
                                args.add((float) id);
                        }
                }
                resolveAndBind(id);
        }

        public static int glGenTextures() {
                if (!glReady()) return nextFakeTextureName();
                return GL11C.glGenTextures();
        }

        public static void glGenTextures(int n, IntBuffer ids) {
                if (!glReady()) { for (int i = 0; i < n; i++) ids.put(i, nextFakeTextureName()); return; }
                GL11C.glGenTextures(ids);
        }

        public static void glDeleteTextures(int id) {
                if (!glReady()) return;
                GL11C.glDeleteTextures(id);
        }

        public static void glDeleteTextures(IntBuffer ids) {
                if (!glReady()) return;
                GL11C.glDeleteTextures(ids);
        }

        public static void glTexParameteri(int target, int pname, int value) {
                if (!glReady()) return;
                GL11C.glTexParameteri(target, pname, value);
        }

        public static void glTexEnvi(int target, int pname, int value) {                             }
        public static void glTexEnvf(int target, int pname, float value) { }
        public static void glTexEnvi(int target, int pname, IntBuffer values) { }

        public static void glCopyTexSubImage2D(int target, int level, int xoff, int yoff, int x, int y, int w, int h) {
                if (!glReady()) return;
                GL11C.glCopyTexSubImage2D(target, level, xoff, yoff, x, y, w, h);
        }

        public static void glPixelStorei(int pname, int value) {                           }
        public static void glPixelTransferi(int pname, int value) { }
        public static void glPixelTransferf(int pname, float value) { }
        public static void glPixelZoom(float a, float b) { }

                                                                                           

        public static void glClear(int mask) {
                if (!glReady()) return;
                GL11C.glClear(mask);
        }

        public static void glClearColor(float r, float g, float b, float a) {
                if (!glReady()) return;
                GL11C.glClearColor(r, g, b, a);
        }

        public static void glViewport(int x, int y, int w, int h) {
                if (!glReady()) return;
                GL11C.glViewport(x, y, w, h);
        }

        public static void glScissor(int x, int y, int w, int h) {
                if (!glReady()) return;
                GL11C.glScissor(x, y, w, h);
        }

        public static void glDepthRange(double n, double f) {
                if (!glReady()) return;
                GL11C.glDepthRange(n, f);
        }

        public static void glShadeModel(int mode) {                    }
        public static void glColorMaterial(int face, int mode) {                    }
        public static void glLight(int light, int pname, FloatBuffer v) {                    }
        public static void glLightModel(int pname, FloatBuffer v) {                    }
        public static void glLight(int light, int pname, float v) {                    }
        public static void glLightModel(int pname, float v) {                    }
        public static void glMaterial(int face, int pname, FloatBuffer v) {                    }
        public static void glMaterialf(int face, int pname, float v) { }
        public static void glFog(int pname, FloatBuffer v) {                         }
        public static void glFogf(int pname, float v) { }
        public static void glFogi(int pname, int v) { }
        public static void glHint(int target, int mode) { }
        public static void glLogicOp(int op) { }
        public static void glStencilFunc(int func, int ref, int mask) { }
        public static void glStencilOp(int fail, int zfail, int zpass) { }
        public static void glStencilMask(int mask) { }
                                                                         
                                                                              
                                                                       
        private static final int ATTR_CURRENT=1,ATTR_LINE=4,ATTR_POLYGON=8,
            ATTR_DEPTH=0x100,ATTR_VIEWPORT=0x800,ATTR_TRANSFORM=0x1000,
            ATTR_ENABLE=0x2000,ATTR_COLOR=0x4000,ATTR_TEXTURE=0x40000,ATTR_SCISSOR=0x80000;
        private static final java.util.ArrayDeque<AttribFrame> attribStack=new java.util.ArrayDeque<>();
        private static int attribOverflow;
        private static boolean attribWarned;
        private static final class AttribFrame{
            final int mask,mode,texture,bs,bd;
            final boolean tex,blend,alpha,uv,normal;
            final float r,g,b,a,u,v,x,y,z,alphaRef;
            final net.minecraft.client.render.texture.Texture ext;
            boolean nativeReady;
            boolean nBlend,nDepth,nCull,nScissor,nStencil,nOffset,nDepthMask;
            int nColor,nCullFace,nActive,nTexture;
            byte nColorMask;
            float nAlpha,nLine,nFactor,nUnits;
            BlendFactor nBlendS,nBlendD;
            CompareFunc nDepthFunc;
            FrontFace nFront;
            int[] nScissorBox,nViewport;
            float[] nClearColor;
            double[] nDepthRange;
            AttribFrame(int m){
                mask=m; mode=matrixMode;texture=boundTexture;bs=blendS;bd=blendD;
                tex=texture2DEnabled;blend=blendEnabled;alpha=alphaTestEnabled;alphaRef=alphaTestRef;
                r=cr;g=cg;b=cb;a=ca;uv=hasUV;normal=hasNormal;u=tu;v=tv;x=nx;y=ny;z=nz;ext=externalTexture;
                if(glReady())try{captureNative();nativeReady=true;}catch(RuntimeException|LinkageError failure){warnAttrib(failure);}
            }
            boolean group(int g){return (mask&g)!=0;}
            void captureNative(){
                nBlend=GLRenderer.isStateEnabled(State.BLEND);nDepth=GLRenderer.isStateEnabled(State.DEPTH_TEST);
                nCull=GLRenderer.isStateEnabled(State.CULL_FACE);nScissor=GLRenderer.isStateEnabled(State.SCISSOR_TEST);
                nStencil=GLRenderer.isStateEnabled(State.STENCIL_TEST);nOffset=GLRenderer.isStateEnabled(State.POLYGON_OFFSET_FILL);
                nDepthMask=GLRenderer.getDepthMask();nDepthFunc=GLRenderer.getDepthFunc();nColor=GLRenderer.getColor();
                nColorMask=GLRenderer.getColorMask();nBlendS=GLRenderer.getBlendSFactor();nBlendD=GLRenderer.getBlendDFactor();
                nAlpha=GLRenderer.getAlphaTest();nFront=GLRenderer.getFrontFace();nLine=GLRenderer.getLineWidth();
                nFactor=GLRenderer.getPolygonFactor();nUnits=GLRenderer.getPolygonUnits();
                if(group(ATTR_POLYGON))nCullFace=GL11C.glGetInteger(GL11C.GL_CULL_FACE_MODE);
                if(group(ATTR_TEXTURE)){
                    nActive=org.lwjgl.opengl.GL13C.glGetInteger(org.lwjgl.opengl.GL13C.GL_ACTIVE_TEXTURE);
                    nTexture=GL11C.glGetInteger(GL_TEXTURE_BINDING_2D);
                }
                if(group(ATTR_SCISSOR)){
                    nScissorBox=new int[4];GL11C.glGetIntegerv(GL11C.GL_SCISSOR_BOX,nScissorBox);
                }
                if(group(ATTR_VIEWPORT)){
                    nViewport=new int[4];GL11C.glGetIntegerv(GL_VIEWPORT,nViewport);
                    nDepthRange=new double[2];GL11C.glGetDoublev(GL_DEPTH_RANGE,nDepthRange);
                }
                if(group(ATTR_COLOR)){
                    nClearColor=new float[4];GL11C.glGetFloatv(GL11C.GL_COLOR_CLEAR_VALUE,nClearColor);
                }
            }
        }
        private static void warnAttrib(Throwable failure){
            if(!attribWarned){attribWarned=true;com.legacybridge.Logger.warn("[gl11] legacy attribute state: "+failure);}
        }
        private static void nativeEnable(State state,boolean on){
            if(on)GLRenderer.enableState(state);else GLRenderer.disableState(state);
        }
        private static void restoreAttrib(AttribFrame f){
            boolean enable=f.group(ATTR_ENABLE),color=f.group(ATTR_COLOR),texture=f.group(ATTR_TEXTURE),
                    depth=f.group(ATTR_DEPTH),polygon=f.group(ATTR_POLYGON),scissor=f.group(ATTR_SCISSOR);
            if(f.group(ATTR_CURRENT)){
                cr=f.r;cg=f.g;cb=f.b;ca=f.a;hasUV=f.uv;hasNormal=f.normal;
                tu=f.u;tv=f.v;nx=f.x;ny=f.y;nz=f.z;
            }
            if(enable||color){blendEnabled=f.blend;alphaTestEnabled=f.alpha;}
            if(color){blendS=f.bs;blendD=f.bd;alphaTestRef=f.alphaRef;}
            if(enable||texture)texture2DEnabled=f.tex;
            if(texture){boundTexture=f.texture;externalTexture=f.ext;}
            if(f.group(ATTR_TRANSFORM))matrixMode=f.mode;
            if(!f.nativeReady||!glReady())return;
            try{
                if(f.group(ATTR_CURRENT))GLRenderer.setColor1i(f.nColor);
                if(enable||color){
                    nativeEnable(State.BLEND,f.nBlend);
                    GLRenderer.setAlphaTest(color||!f.alpha?f.nAlpha:alphaTestRef);
                }
                if(color){
                    GLRenderer.setBlendFunc(f.nBlendS,f.nBlendD);
                    GLRenderer.setColorMask((f.nColorMask&8)!=0,(f.nColorMask&4)!=0,(f.nColorMask&2)!=0,(f.nColorMask&1)!=0);
                    if(f.nClearColor!=null)GL11C.glClearColor(f.nClearColor[0],f.nClearColor[1],f.nClearColor[2],f.nClearColor[3]);
                }
                if(enable||depth)nativeEnable(State.DEPTH_TEST,f.nDepth);
                if(depth){GLRenderer.setDepthFunc(f.nDepthFunc);GLRenderer.setDepthMask(f.nDepthMask);}
                if(enable||polygon){nativeEnable(State.CULL_FACE,f.nCull);nativeEnable(State.POLYGON_OFFSET_FILL,f.nOffset);}
                if(polygon){
                    GLRenderer.setCullFace(f.nCullFace==GL_FRONT?CullFace.FRONT:f.nCullFace==GL_BACK?CullFace.BACK:CullFace.FRONT_AND_BACK);
                    GLRenderer.setFrontFace(f.nFront);GLRenderer.setPolygonOffset(f.nFactor,f.nUnits);
                }
                if(enable||scissor)nativeEnable(State.SCISSOR_TEST,f.nScissor);
                if(enable||f.group(GL_STENCIL_BUFFER_BIT))nativeEnable(State.STENCIL_TEST,f.nStencil);
                if(scissor&&f.nScissorBox!=null)GL11C.glScissor(f.nScissorBox[0],f.nScissorBox[1],f.nScissorBox[2],f.nScissorBox[3]);
                if(f.group(ATTR_LINE))GLRenderer.setLineWidth(f.nLine);
                if(f.group(ATTR_VIEWPORT)&&f.nViewport!=null){
                    GL11C.glViewport(f.nViewport[0],f.nViewport[1],f.nViewport[2],f.nViewport[3]);
                    if(f.nDepthRange!=null)GL11C.glDepthRange(f.nDepthRange[0],f.nDepthRange[1]);
                }
                if(texture){
                    org.lwjgl.opengl.GL13C.glActiveTexture(f.nActive);
                    GL11C.glBindTexture(GL_TEXTURE_2D,f.nTexture);
                }
            }catch(RuntimeException|LinkageError failure){warnAttrib(failure);}
        }
        public static void glPushAttrib(int mask) {
            if(compilingList!=0)record("attrpush",mask);
            if(attribStack.size()>=64){attribOverflow++;warnAttrib(new IllegalStateException("attribute stack full"));return;}
            attribStack.push(new AttribFrame(mask));
        }
        public static void glPopAttrib() {
            if(compilingList!=0)record("attrpop");
            if(attribOverflow>0){attribOverflow--;return;}
            if(attribStack.isEmpty())return;
            restoreAttrib(attribStack.pop());
        }
        public static void glPushClientAttrib(int mask) { }
        public static void glPopClientAttrib() { }

        public static int glGetError() {
                return 0;
        }

        public static String glGetString(int pname) {
                if(!glReady())return "";
                try {
                                                                       
                                                                             
                                                                               
                        if(pname==GL11C.GL_EXTENSIONS){
                                int count=GL11C.glGetInteger(org.lwjgl.opengl.GL30C.GL_NUM_EXTENSIONS);
                                StringBuilder result=new StringBuilder();
                                for(int i=0;i<count;i++){
                                        String extension=org.lwjgl.opengl.GL30C.glGetStringi(pname,i);
                                        if(extension!=null){if(result.length()>0)result.append(' ');result.append(extension);}
                                }
                                return result.toString();
                        }
                        String value=GL11C.glGetString(pname);return value==null?"":value;
                } catch (Throwable t) {
                        return "";
                }
        }

                                                                                           

        public static int glGenLists(int range) {
                int first = nextListId;
                for (int i = 0; i < range; i++) {
                        listNames.put(nextListId, new ArrayList<String>());
                        listArgs.put(nextListId, new ArrayList<Float>());
                        nextListId++;
                }
                return first;
        }

        public static void glDeleteLists(int list, int range) {
                for (int i = 0; i < range; i++) {
                        listNames.remove(list + i);
                        listArgs.remove(list + i);
                }
        }

        public static void glNewList(int list, int mode) {
                compilingList = list;
                if (!listNames.containsKey(list)) {
                        listNames.put(list, new ArrayList<String>());
                        listArgs.put(list, new ArrayList<Float>());
                } else {
                        listNames.get(list).clear();
                        listArgs.get(list).clear();
                }
        }

        public static void glEndList() {
                compilingList = 0;
        }

        public static void glCallList(int list) {
                LB_BATCHES_REPLAYED.incrementAndGet();
                List<String> cmds = listNames.get(list);
                List<Float> args = listArgs.get(list);
                if (cmds == null) {
                        if (LIST_MISS_LOGGED.add(list) && LIST_MISS_LOGGED.size() < 20) {
                                com.legacybridge.Logger.warn("[gl] glCallList(" + list + ") - DISPLAY LIST NOT FOUND"
                                                + " (empty compile or id mismatch); total recorded="
                                                + LB_LISTS_RECORDED.get());
                        }
                        return;
                }
                int ai = 0;
                for (String c : cmds) {
                        if ("batch".equals(c)) {
                                                                                 
                                                                             
                                                                                
                                                                            
                                                                              
                                                                                
                                int mode = (int) args.get(ai++).floatValue();
                                int n = (int) args.get(ai++).floatValue();
                                glBegin(mode);
                                for (int i = 0; i < n; i++) {
                                        float x = args.get(ai++), y = args.get(ai++), z = args.get(ai++);
                                        float u = args.get(ai++), v = args.get(ai++);
                                        float nx = args.get(ai++), ny = args.get(ai++), nz = args.get(ai++);
                                        int flags = (int) args.get(ai++).floatValue();
                                        int color = ((int) args.get(ai++).floatValue() & 0xFFFF)
                                                        | (((int) args.get(ai++).floatValue() & 0xFFFF) << 16);
                                        if ((flags & 1) != 0) glTexCoord2f(u, v);
                                        if ((flags & 2) != 0) glNormal3f(nx, ny, nz);
                                        int ca8 = (color >>> 24) & 255, cr8 = (color >>> 16) & 255,
                                                        cg8 = (color >>> 8) & 255, cb8 = color & 255;
                                        glColor4f(cr8 / 255f, cg8 / 255f, cb8 / 255f, ca8 / 255f);
                                        glVertex3f(x, y, z);
                                }
                                glEnd();
                        } else if ("quad".equals(c)) {
                                float x = args.get(ai++), y = args.get(ai++), z = args.get(ai++);
                                float u = args.get(ai++), v = args.get(ai++);
                                glTexCoord2f(u, v);
                                glVertex3f(x, y, z);
                        } else if ("col".equals(c)) {
                                float r = args.get(ai++), g = args.get(ai++), b = args.get(ai++), a = args.get(ai++);
                                glColor4f(r, g, b, a);
                        } else if ("tex".equals(c)) {
                                glBindTexture(GL_TEXTURE_2D, args.get(ai++).intValue());
                        } else if ("attrpush".equals(c)) {
                                glPushAttrib(args.get(ai++).intValue());
                        } else if ("attrpop".equals(c)) {
                                glPopAttrib();
                        }
                }
        }

        public static void glListBase(int base) { }

                                                                              
        static void record(String cmd, float... a) {
                if (compilingList == 0) return;
                listNames.get(compilingList).add(cmd);
                List<Float> l = listArgs.get(compilingList);
                for (float f : a) l.add(f);
        }

        static int compiling() {
                return compilingList;
        }

                                                                            
                                                                              
        public static void enableStandardItemLighting(boolean enable) {
                itemLighting = enable;
        }

        static boolean itemLighting;

                                                                 
    public static void glTexSubImage2D(int target, int level, int xoffset, int yoffset,
                    int width, int height, int format, int type, java.nio.ByteBuffer pixels) {
        try {
            org.lwjgl.opengl.GL11.glTexSubImage2D(target, level, xoffset, yoffset,
                            width, height, format, type, pixels);
        } catch (Throwable t) {
                                                                        
        }
    }
}
