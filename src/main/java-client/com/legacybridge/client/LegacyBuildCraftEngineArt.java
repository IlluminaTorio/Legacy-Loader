package com.legacybridge.client;

import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.Quad;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;



public final class LegacyBuildCraftEngineArt {
    private static final String PREFIX="/net/minecraft/src/buildcraft/energy/gui/";
    private static final Set<String> SHEETS=Set.of("base_wood","base_stone","base_iron","chamber","trunk_blue","trunk_green","trunk_yellow","trunk_red");
    private static final ThreadLocal<Capture> ACTIVE=new ThreadLocal<>();
    private LegacyBuildCraftEngineArt(){}


    private static boolean source(String name,String hash){
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(name);
        if(owner==null||owner.jar==null)return false;
        try(var zip=new java.util.zip.ZipFile(owner.jar)){
            var e=zip.getEntry(name.replace('.','/')+".class");
            if(e==null)return false;
            try(var in=zip.getInputStream(e)){return com.legacybridge.LegacyPortalOriginCompat.sourceClass(in.readAllBytes(),hash);}
        }catch(Exception ignored){return false;}
    }
    public static boolean exactFrame(Object block,Object mod){
        return block!=null&&mod!=null&&block.getClass().getName().equals("buildcraft.factory.BlockFrame")
            &&mod.getClass().getName().equals("mod_BuildCraftCore")
            &&source("mod_BuildCraftCore","6b024d678ef4bdd112e6f9bd22a9139de34897e6690e1a8a2f59c9e98e2afa45")
            &&source("buildcraft.factory.BlockFrame","990d43841b6d6a7332bf4f49a454c53b1ca60c43a2f75a35a3325d2809855cc6");
    }
    public static boolean exactEngine(Object block,Object mod){
        return block!=null&&mod!=null&&block.getClass().getName().equals("buildcraft.energy.BlockEngine")
            &&mod.getClass().getName().equals("mod_BuildCraftCore")
            &&source("mod_BuildCraftCore","6b024d678ef4bdd112e6f9bd22a9139de34897e6690e1a8a2f59c9e98e2afa45")
            &&source("buildcraft.energy.RenderEngine","25824376db4cbfc8174444cf4f43015855dd7af7a9797ff9b960be62ea460019");
    }
    public record V(float x,float y,float z,float u,float v){}
    public record Face(String sheet,List<V> vertices,float nx,float ny,float nz){}
    @FunctionalInterface public interface Original {void run() throws Exception;}
    private static final class Capture {
        Matrix4f matrix=new Matrix4f();
        final Deque<Matrix4f> stack=new ArrayDeque<>();
        final List<Face> faces=new ArrayList<>();
        String sheet;
        String ownedNamespace;
    }
    public static List<Face> capture(Original call)throws Exception {
        if(ACTIVE.get()!=null)throw new IllegalStateException("nested engine capture");
        Capture c=new Capture();ACTIVE.set(c);
        try{call.run();if(!c.stack.isEmpty())throw new IllegalStateException("unbalanced engine matrices");return List.copyOf(c.faces);}
        finally{ACTIVE.remove();}
    }
    public static boolean activeOwned(){Capture c=ACTIVE.get();return c!=null&&c.ownedNamespace!=null;}
    public static List<Face> captureOwned(String namespace,Original call)throws Exception {
        if(ACTIVE.get()!=null)throw new IllegalStateException("nested model capture");
        Capture c=new Capture();c.ownedNamespace=namespace;ACTIVE.set(c);
        try{call.run();if(!c.stack.isEmpty())throw new IllegalStateException("unbalanced model matrices");return List.copyOf(c.faces);}
        finally{ACTIVE.remove();}
    }
    public static void glPushMatrix(){Capture c=ACTIVE.get();if(c==null)LegacyGL11.glPushMatrix();else c.stack.push(new Matrix4f(c.matrix));}
    public static void glPopMatrix(){Capture c=ACTIVE.get();if(c==null)LegacyGL11.glPopMatrix();else c.matrix=c.stack.pop();}
    public static void glTranslatef(float x,float y,float z){Capture c=ACTIVE.get();if(c==null)LegacyGL11.glTranslatef(x,y,z);else c.matrix.translate(x,y,z);}
    public static void glDisable(int cap){if(ACTIVE.get()==null)LegacyGL11.glDisable(cap);}
    public static void glEnable(int cap){if(ACTIVE.get()==null)LegacyGL11.glEnable(cap);}
    public static void bindTexture(String path){
        String name=path!=null&&path.startsWith(PREFIX)&&path.endsWith(".png")?path.substring(PREFIX.length(),path.length()-4):"";
        Capture c=ACTIVE.get();
        if(c!=null&&c.ownedNamespace!=null){
            String id=com.legacybridge.LegacyOwnedModelTextures.iconId(c.ownedNamespace,path);
            if(id==null)throw new IllegalArgumentException("unregistered original model sheet "+path);
            c.sheet=id;
        }else if(c!=null){if(!SHEETS.contains(name))throw new IllegalArgumentException("unexpected engine art "+path);c.sheet=name;}
        else if(SHEETS.contains(name))com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(path);
        else forge.MinecraftForgeClient.bindTexture(path);
    }
    public static void renderPart(ModelPart part,float scale){
        Capture c=ACTIVE.get();if(c==null){part.render(scale);return;}
        if(c.sheet==null)throw new IllegalStateException("no engine sheet");
        if(part.isHidden||!part.showModel||part.quads.isEmpty())return;
        Matrix4f before=c.matrix;
        c.matrix=new Matrix4f(before).translate(part.rotationPointX*scale,part.rotationPointY*scale,part.rotationPointZ*scale)
                .rotateZ(part.rotateAngleZ).rotateY(part.rotateAngleY).rotateX(part.rotateAngleX)
                .translate(part.offsetX,part.offsetY,part.offsetZ);
        try{
            for(Quad q:part.quads){
                if(q.vertexPositions==null||q.vertexPositions.length!=4)throw new IllegalStateException("unexpected engine face");
                List<V> vs=new ArrayList<>(4);
                for(var v:q.vertexPositions){
                    Vector3f p=c.matrix.transformPosition(new Vector3f(v.x*scale,v.y*scale,v.z*scale));
                    vs.add(new V(p.x,p.y,p.z,v.texturePositionX,v.texturePositionY));
                }
                V a=vs.get(0),b=vs.get(1),d=vs.get(2);
                Vector3f n=new Vector3f(b.x-a.x,b.y-a.y,b.z-a.z).cross(d.x-a.x,d.y-a.y,d.z-a.z).normalize();
                if(q.invertNormal)n.negate();
                c.faces.add(new Face(c.sheet,List.copyOf(vs),n.x,n.y,n.z));
            }
            for(ModelPart child:part.childModels)renderPart(child,scale);
        }finally{c.matrix=before;}
    }
    public static boolean draw(TessellatorGeneral out,List<Face> faces,byte light){
        if(faces.isEmpty())return false;
        Map<String,IconCoordinate> icons=new HashMap<>();
        for(Face f:faces){var icon=LegacyTextureLookup.find(f.sheet().contains(":")?f.sheet():"buildcraftenergy:block/engine_model_"+f.sheet());if(icon==null||icon.getArea()<=0)return false;icons.put(f.sheet(),icon);}
        out.startDrawingQuads();
        try{
            out.setLightmapCoord1i(light&255);out.setColorOpaque3f(1,1,1);
            for(Face f:faces){
                var icon=icons.get(f.sheet());out.setNormal(f.nx(),f.ny(),f.nz());
                for(V v:f.vertices())out.addVertexWithUV(v.x(),v.y(),v.z(),icon.getIconUMin()+v.u()*icon.getIconUSize(),icon.getIconVMin()+v.v()*icon.getIconVSize());
            }
        }finally{out.draw();}
        return true;
    }
}
