package com.legacybridge.client;

import com.legacybridge.LegacyClassLoader;
import java.io.*;
import java.lang.reflect.Method;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.src.Block;
import net.minecraft.src.RenderBlocks;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;








public final class LegacyInventoryFaces {
    private static final String RB="net/minecraft/src/RenderBlocks", BLOCK="net/minecraft/src/Block";
    private static final String TESS="net/minecraft/src/Tessellator", GL="com/legacybridge/gl/LegacyGL11";
    private static final String FACE_DESC="(Lnet/minecraft/src/Block;DDDI)V";
    private static final Set<String> FACES=Set.of("renderBottomFace","renderTopFace","renderEastFace",
        "renderWestFace","renderNorthFace","renderSouthFace");
    private static final ThreadLocal<Capture> ACTIVE=new ThreadLocal<>();
    private LegacyInventoryFaces(){}


    public static boolean supports(Method callback,Block block){
        return supports(callback,block,false);
    }
    private static boolean supports(Method callback,Block block,boolean privateAtlas){
        if(callback==null||block==null)return false;
        try{
            if(!check(callback,new HashSet<>(),privateAtlas))return false;
            for(var method:List.of(
                    block.getClass().getMethod("getBlockTextureFromSideAndMetadata",int.class,int.class),
                    block.getClass().getMethod("getBlockTextureFromSide",int.class),
                    block.getClass().getMethod("setBlockBoundsForItemRender"),
                    block.getClass().getMethod("setBlockBounds",float.class,float.class,float.class,float.class,float.class,float.class))){
                if(method.getDeclaringClass().getClassLoader() instanceof LegacyClassLoader&&!check(method,new HashSet<>(),false))return false;
            }
            return true;
        }catch(Exception|LinkageError ignored){return false;}
    }
    private static boolean check(Method method,Set<String> active,boolean privateAtlas)throws Exception{
        Class<?> c=method.getDeclaringClass();
        if(!(c.getClassLoader() instanceof LegacyClassLoader loader))return false;
        String path=loader.jarOfClass(c.getName());
        if(path==null)return false;
        String owner=Type.getInternalName(c),entryName=owner+".class";
        ClassNode node=new ClassNode();
        try(ZipFile zip=new ZipFile(path)){
            var entry=zip.getEntry(entryName);
            if(entry==null){
                for(var e:Collections.list(zip.entries()))if(e.getName().endsWith("/"+entryName)){
                    if(entry!=null)return false;entry=e;
                }
            }
            if(entry==null)return false;
            new ClassReader(zip.getInputStream(entry)).accept(node,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        }
        if(!owner.equals(node.name))return false;
        return checkMethod(node,method.getName(),Type.getMethodDescriptor(method),active,privateAtlas);
    }
    private static boolean checkMethod(ClassNode node,String name,String desc,Set<String> active,boolean privateAtlas){
        String key=node.name+"."+name+desc;
        if(!active.add(key))return false;
        try{
            MethodNode method=null;
            for(var candidate:node.methods)if(candidate.name.equals(name)&&candidate.desc.equals(desc)){method=candidate;break;}
            if(method==null||method.instructions.size()>12000||!method.tryCatchBlocks.isEmpty())return false;
            for(var insn:method.instructions){
                if(insn instanceof MethodInsnNode call){
                    if(call.owner.equals(node.name)){
                        if(!checkMethod(node,call.name,call.desc,active,privateAtlas))return false;
                    }else if(!safeCall(call,privateAtlas))return false;
                }else if(insn instanceof InvokeDynamicInsnNode||insn instanceof MultiANewArrayInsnNode)return false;
                else if(insn instanceof TypeInsnNode t&&(t.getOpcode()==Opcodes.NEW||t.getOpcode()==Opcodes.ANEWARRAY))return false;
                else if(insn instanceof FieldInsnNode field){
                    int op=field.getOpcode();
                    if(op==Opcodes.PUTSTATIC)return false;
                    if(op==Opcodes.PUTFIELD&&!(field.owner.equals(RB)&&
                        (field.name.equals("overrideBlockTexture")||field.name.equals("flipTexture"))))return false;



                    boolean primitiveArray=field.desc.length()==2&&field.desc.charAt(0)=='['&&"ZBCSIJFD".indexOf(field.desc.charAt(1))>=0
                            &&(op==Opcodes.GETSTATIC||op==Opcodes.GETFIELD);
                    if((field.desc.startsWith("L")||field.desc.startsWith("["))&&!primitiveArray&&
                        !(op==Opcodes.GETSTATIC&&field.owner.equals(TESS)&&field.name.equals("instance")&&field.desc.equals("L"+TESS+";")))return false;
                }else if(insn instanceof JumpInsnNode jump&&method.instructions.indexOf(jump.label)<method.instructions.indexOf(insn))return false;
                else if(insn instanceof TableSwitchInsnNode sw){
                    int at=method.instructions.indexOf(insn);if(method.instructions.indexOf(sw.dflt)<at)return false;
                    for(var label:sw.labels)if(method.instructions.indexOf(label)<at)return false;
                }else if(insn instanceof LookupSwitchInsnNode sw){
                    int at=method.instructions.indexOf(insn);if(method.instructions.indexOf(sw.dflt)<at)return false;
                    for(var label:sw.labels)if(method.instructions.indexOf(label)<at)return false;
                }else if(insn instanceof LdcInsnNode ldc&&!(ldc.cst instanceof Number||ldc.cst instanceof String))return false;
                else if(insn.getOpcode()==Opcodes.MONITORENTER||insn.getOpcode()==Opcodes.MONITOREXIT||insn.getOpcode()==Opcodes.ATHROW||insn.getOpcode()==Opcodes.NEWARRAY
                    ||(insn.getOpcode()>=Opcodes.IASTORE&&insn.getOpcode()<=Opcodes.SASTORE))return false;
            }
            return true;
        }finally{active.remove(key);}
    }
    private static boolean safeCall(MethodInsnNode c,boolean privateAtlas){
        if(privateAtlas){
            if(c.owner.equals("net/minecraft/src/ModLoader")&&c.name.equals("getMinecraftInstance")&&
                    c.desc.equals("()Lnet/minecraft/client/Minecraft;"))return true;
            if(c.owner.equals("com/legacybridge/bridge/MinecraftFieldBridge")&&c.name.equals("renderEngine")&&
                    c.desc.equals("(Lnet/minecraft/client/Minecraft;)Lnet/minecraft/src/RenderEngine;"))return true;
            if(c.owner.equals("net/minecraft/src/RenderEngine")&&
                    (c.name.equals("getTexture")&&c.desc.equals("(Ljava/lang/String;)I")||
                     c.name.equals("bindTexture")&&c.desc.equals("(I)V")))return true;
        }
        if(c.owner.equals(RB))return FACES.contains(c.name)&&c.desc.equals(FACE_DESC);
        if(c.owner.equals(GL))return c.name.equals("glTranslatef")&&c.desc.equals("(FFF)V");
        if(c.owner.equals(TESS))return switch(c.name+c.desc){
            case "startDrawingQuads()V","startDrawing(I)V","draw()V","setNormal(FFF)V",
                 "setColorOpaque_F(FFF)V","setColorOpaque(III)V","setColorOpaque_I(I)V" -> true;
            default -> false;
        };
        if(c.owner.equals(BLOCK))return switch(c.name+c.desc){
            case "getBlockTextureFromSideAndMetadata(II)I","getBlockTextureFromSide(I)I",
                 "setBlockBoundsForItemRender()V","setBlockBounds(FFFFFF)V" -> true;
            default -> false;
        };
        return false;
    }

    private record Vertex(double x,double y,double z,double u,double v){}
    private record Face(IconCoordinate icon,Vertex[] vertices,float nx,float ny,float nz,int color){}
    private static final class Capture {
        final String namespace,prefix,privatePath; final List<Face> faces=new ArrayList<>(8);
        double tx,ty,tz; boolean drawing,normal,invalid,privateBound;
        int pendingTexture;
        float nx,ny,nz;int color=0xffffff;
        Capture(String namespace,String prefix,String privatePath){this.namespace=namespace;this.prefix=prefix;this.privatePath=privatePath;}
        void fail(){invalid=true;throw new IllegalStateException("unsupported direct-face inventory callback");}
        void face(Block block,int side,double x,double y,double z,int tile,boolean flip){
            if(!drawing||!normal||faces.size()>=256||tile<0||tile>255||pendingTexture!=0||
                    (privatePath!=null&&!privateBound))fail();
            var icon=LegacyTextureLookup.find(namespace+":block/"+prefix+tile);
            if(icon==null)fail();



            double x0=x+block.minX,x1=x+block.maxX,y0=y+block.minY,y1=y+block.maxY,z0=z+block.minZ,z1=z+block.maxZ;
            double a=side<4?block.minX:block.minZ,b=side<4?block.maxX:block.maxZ;
            double c=side<2?block.minZ:1-block.maxY,d=side<2?block.maxZ:1-block.minY;
            double u0=a,u1=b-.000625,v0=c,v1=d-.000625;
            if(side>=2&&flip){double t=u0;u0=u1;u1=t;}
            if(a<0||b>1){u0=0;u1=.999375;}
            if(c<0||d>1){v0=0;v1=.999375;}
            Vertex[] vs=switch(side){
                case 0->new Vertex[]{v(x0,y0,z1,u0,v1),v(x0,y0,z0,u0,v0),v(x1,y0,z0,u1,v0),v(x1,y0,z1,u1,v1)};
                case 1->new Vertex[]{v(x1,y1,z1,u1,v1),v(x1,y1,z0,u1,v0),v(x0,y1,z0,u0,v0),v(x0,y1,z1,u0,v1)};
                case 2->new Vertex[]{v(x0,y1,z0,u1,v0),v(x1,y1,z0,u0,v0),v(x1,y0,z0,u0,v1),v(x0,y0,z0,u1,v1)};
                case 3->new Vertex[]{v(x0,y1,z1,u0,v0),v(x0,y0,z1,u0,v1),v(x1,y0,z1,u1,v1),v(x1,y1,z1,u1,v0)};
                case 4->new Vertex[]{v(x0,y1,z1,u1,v0),v(x0,y1,z0,u0,v0),v(x0,y0,z0,u0,v1),v(x0,y0,z1,u1,v1)};
                case 5->new Vertex[]{v(x1,y0,z1,u1,v1),v(x1,y0,z0,u0,v1),v(x1,y1,z0,u0,v0),v(x1,y1,z1,u1,v0)};
                default->throw new IllegalArgumentException("face");
            };
            for(Vertex v:vs)if(!Double.isFinite(v.x)||!Double.isFinite(v.y)||!Double.isFinite(v.z)||
                 !Double.isFinite(v.u)||!Double.isFinite(v.v)||v.u<-.001||v.u>1.001||v.v<-.001||v.v>1.001)fail();
            faces.add(new Face(icon,vs,nx,ny,nz,color));
        }
        Vertex v(double x,double y,double z,double u,double v){return new Vertex(x+tx,y+ty,z+tz,u,v);}
    }
    public static boolean active(){return ACTIVE.get()!=null;}


    public static Integer requestTexture(String path){
        var c=ACTIVE.get();if(c==null)return null;
        if(c.privatePath==null||c.pendingTexture!=0||c.drawing)c.fail();
        if(c.privatePath.equals(path))c.pendingTexture=-1;
        else if("/terrain.png".equals(path))c.pendingTexture=-2;
        else c.fail();
        return c.pendingTexture;
    }
    public static boolean bindTexture(int id){
        var c=ACTIVE.get();if(c==null)return false;
        if(id==0||id!=c.pendingTexture||c.drawing)c.fail();
        c.privateBound=id==-1;c.pendingTexture=0;return true;
    }
    public static boolean translate(float x,float y,float z){
        var c=ACTIVE.get();if(c==null)return false;
        if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(z))c.fail();
        c.tx+=x;c.ty+=y;c.tz+=z;return true;
    }
    public static boolean begin(int mode){
        var c=ACTIVE.get();if(c==null)return false;
        if(mode!=7||c.drawing)c.fail();
        c.drawing=true;c.normal=false;c.color=0xffffff;return true;
    }
    public static boolean normal(float x,float y,float z){
        var c=ACTIVE.get();if(c==null)return false;


        if(!c.drawing||!((Math.abs(x)==1&&y==0&&z==0)||(Math.abs(y)==1&&x==0&&z==0)||(Math.abs(z)==1&&x==0&&y==0)))c.fail();
        c.nx=x;c.ny=y;c.nz=z;c.normal=true;return true;
    }
    public static boolean color(int r,int g,int b,int a){
        var c=ACTIVE.get();if(c==null)return false;
        if(!c.drawing||a!=255)c.fail();
        c.color=(Math.max(0,Math.min(r,255))<<16)|(Math.max(0,Math.min(g,255))<<8)|Math.max(0,Math.min(b,255));return true;
    }
    public static boolean end(){
        var c=ACTIVE.get();if(c==null)return false;
        if(!c.drawing)c.fail();c.drawing=false;return true;
    }
    public static void rejectUnexpected(){var c=ACTIVE.get();if(c!=null)c.fail();}
    private static final class Faces extends RenderBlocks{
        final Capture capture;
        Faces(Capture capture){this.capture=capture;}
        void f(Block b,int side,double x,double y,double z,int tile){
            if(enableAO)capture.fail();
            capture.face(b,side,x,y,z,overrideBlockTexture>=0?overrideBlockTexture:tile,flipTexture);
        }
        @Override public void renderBottomFace(Block b,double x,double y,double z,int t){f(b,0,x,y,z,t);}
        @Override public void renderTopFace(Block b,double x,double y,double z,int t){f(b,1,x,y,z,t);}
        @Override public void renderEastFace(Block b,double x,double y,double z,int t){f(b,2,x,y,z,t);}
        @Override public void renderWestFace(Block b,double x,double y,double z,int t){f(b,3,x,y,z,t);}
        @Override public void renderNorthFace(Block b,double x,double y,double z,int t){f(b,4,x,y,z,t);}
        @Override public void renderSouthFace(Block b,double x,double y,double z,int t){f(b,5,x,y,z,t);}
    }



    public static final class PrivateRenderer {
        private final Method method;private final Object owner;private final Block block;
        private final int modelId;private final String namespace,prefix,path;
        private PrivateRenderer(Method method,Object owner,Block block,int modelId,String namespace,
                                com.legacybridge.LegacyPrivateBlockAtlas.Sheet sheet){
            this.method=method;this.owner=owner;this.block=block;this.modelId=modelId;
            this.namespace=namespace;prefix=sheet.prefix();path=sheet.path();
        }
        public boolean render(TessellatorGeneral out,int light,int metadata){
            synchronized(block){
                var c=capture(namespace,prefix,path,method,owner,block,metadata,modelId);
                return c!=null&&draw(out,light,c);
            }
        }
        private boolean ready(){
            synchronized(block){return capture(namespace,prefix,path,method,owner,block,0,modelId)!=null;}
        }
    }
    public static PrivateRenderer privateRenderer(Block block,String namespace){
        try{
            int id=block.getRenderType();
            if(!com.legacybridge.LegacyShapeRegistry.isCustomModelId(id)||!com.legacybridge.LegacyShapeRegistry.customModelItem3D(id))return null;
            var owner=com.legacybridge.LegacyShapeRegistry.customModelMod(id);
            if(owner==null)return null;
            var sheet=com.legacybridge.LegacyPrivateBlockAtlas.resolve(namespace,block);
            if(sheet==null)return null;
            Method method=null;
            for(var m:owner.getClass().getMethods()){
                if(m.getName().equalsIgnoreCase("RenderInvBlock")&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{RenderBlocks.class,Block.class,int.class,int.class})&&m.getReturnType()==Void.TYPE){
                    method=m;break;
                }
            }
            if(method==null||!supports(method,block,true))return null;
            method.setAccessible(true);
            var result=new PrivateRenderer(method,owner,block,id,namespace,sheet);
            return result.ready()?result:null;
        }catch(Exception|LinkageError failure){return null;}
    }


    public static boolean render(TessellatorGeneral out,int light,String namespace,Method method,Object owner,Block block,int metadata,int modelId){
        return render(out,light,namespace,null,method,owner,block,metadata,modelId);
    }
    public static boolean render(TessellatorGeneral out,int light,String namespace,String providerPrefix,Method method,Object owner,Block block,int metadata,int modelId){
        var c=capture(namespace,providerPrefix==null?"legacy_render_tile_":providerPrefix,null,method,owner,block,metadata,modelId);
        return c!=null&&draw(out,light,c);
    }
    private static Capture capture(String namespace,String prefix,String privatePath,Method method,Object owner,Block block,int metadata,int modelId){
        if(ACTIVE.get()!=null||namespace==null)return null;
        var c=new Capture(namespace,prefix,privatePath);
        double x0=block.minX,y0=block.minY,z0=block.minZ,x1=block.maxX,y1=block.maxY,z1=block.maxZ;
        ACTIVE.set(c);com.legacybridge.LegacyInventoryBounds.begin();
        try{
            method.invoke(owner,new Faces(c),block,metadata,modelId);
            if(c.invalid||c.drawing||c.faces.isEmpty()||c.pendingTexture!=0||c.privateBound||Math.abs(c.tx)+Math.abs(c.ty)+Math.abs(c.tz)>1e-5)return null;
            return c;
        }catch(Exception|LinkageError failure){return null;}
        finally{
            ACTIVE.remove();com.legacybridge.LegacyInventoryBounds.end();
            block.lb$restoreSharedBounds(x0,y0,z0,x1,y1,z1);
        }
    }
    private static boolean draw(TessellatorGeneral out,int light,Capture c){
        out.startDrawingQuads();
        try{
            out.setLightmapCoord1i(light);
            for(Face f:c.faces){
                out.setNormal(f.nx,f.ny,f.nz);
                out.setColorOpaque3f(((f.color>>16)&255)/255f,((f.color>>8)&255)/255f,(f.color&255)/255f);
                for(Vertex v:f.vertices)out.addVertexWithUV(v.x,v.y,v.z,
                    f.icon.getIconUMin()+v.u*f.icon.getIconUSize(),f.icon.getIconVMin()+v.v*f.icon.getIconVSize());
            }
        }finally{out.draw();}
        return true;
    }
}
