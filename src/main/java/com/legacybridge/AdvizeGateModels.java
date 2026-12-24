package com.legacybridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

                                                                     
                                                                            
                                                                        
                                                         
public final class AdvizeGateModels {
    private static final String ORIGINAL_SHA="58aed602cf3f6095630a3acc56836c3fd36bc4c6208b39e7b72ce90c7f64c773";
    private static final String[] FACES={"down","up","north","south","west","east"};
    private static final Map<File,Boolean> CHECKED=new HashMap<>();
    private static final java.util.Set<Object> GENERATED=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private AdvizeGateModels(){}

    public static boolean supports(LegacyContentRegistry.PendingBlock p){
        return p!=null&&"advizegates".equals(p.modId)&&isExactGate(p.shimBlock);
    }
    public static boolean isExactGate(Object shim){
        if(shim==null||!"BlockAdvizeGate".equals(shim.getClass().getName())) return false;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("BlockAdvizeGate");
        if(owner==null||owner.jar==null)return false;
        synchronized(CHECKED){return CHECKED.computeIfAbsent(owner.jar,file->{
            try(InputStream in=Files.newInputStream(file.toPath())){
                MessageDigest hash=MessageDigest.getInstance("SHA-256");byte[] data=new byte[32768];int n;
                while((n=in.read(data))!=-1)hash.update(data,0,n);
                return ORIGINAL_SHA.equals(HexFormat.of().formatHex(hash.digest()));
            }catch(Exception e){Logger.warn("[advize-gates] source checksum failed: "+e);return false;}
        });}
    }
    public static boolean generated(LegacyContentRegistry.PendingBlock p){synchronized(GENERATED){return p!=null&&GENERATED.contains(p.btaBlock);}}

    public static BufferedImage sprite(){
        try(InputStream stream=AdvizeGateModels.class.getResourceAsStream("/b173assets/terrain.png")){
            if(stream==null)return null;
            BufferedImage atlas=ImageIO.read(stream);
            if(atlas==null||atlas.getWidth()!=256||atlas.getHeight()!=256)return null;
            BufferedImage out=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
            out.setRGB(0,0,16,16,atlas.getRGB(64,0,16,16,null,0,16),0,16);
            return out;
        }catch(IOException e){Logger.warn("[advize-gates] stock Beta texture failed: "+e);return null;}
    }
    private static File path(File root,String id,String kind,String ext){
        int split=id.indexOf(':');return new File(root,id.substring(0,split)+"/"+kind+"/"+id.substring(split+1)+ext);
    }
    private static void writeJson(File root,String id,JsonObject json)throws IOException{
        File file=path(root,id,"models",".json");Files.createDirectories(file.toPath().getParent());Files.writeString(file.toPath(),json.toString());
    }
    private static float[] box(float x0,float y0,float z0,float x1,float y1,float z1){return new float[]{x0,y0,z0,x1,y1,z1};}
    static List<float[]> inventory(){
        return List.of(box(6,0,0,10,16,4),box(6,0,12,10,16,16),box(7,2,-2,9,14,18));
    }
                                                                                 
    public static int state(int west,int east,int north,int south){return west+3*east+9*north+27*south;}
    static List<float[]> world(int state){
        int west=state%3,east=state/3%3,north=state/9%3,south=state/27%3;
        boolean fw=west==1,fe=east==1,fn=north==1,fs=south==1;
        boolean gw=west==2,ge=east==2,gn=north==2,gs=south==2;
        boolean railsX=fw||fe,railsZ=fn||fs;
        if(!railsX&&!railsZ)railsX=true;                                   
        List<float[]> result=new ArrayList<>();
        result.add(box(6,0,6,10,16,10));               
        float left=fw?-8:7,right=fe?24:9,front=fn?-8:7,back=fs?24:9;
        if(railsX)result.add(box(left,12,7,right,15,9));
        if(railsZ)result.add(box(7,12,front,9,15,back));
        if(railsX)result.add(box(left,6,7,right,9,9));
        if(railsZ)result.add(box(7,6,front,9,9,back));
        if(gw||ge)result.add(box(gw?0:7,2,7,ge?16:9,14,9));
        if(gn||gs)result.add(box(7,2,gn?0:7,9,14,gs?16:9));
        return result;
    }
    private static JsonArray array(float... nums){JsonArray a=new JsonArray();for(float n:nums)a.add(n);return a;}
                                                                              
                                                                             
                                                                          
    static float[] uv(float[] b,int side){
        float x0=b[0],y0=b[1],z0=b[2],x1=b[3],y1=b[4],z1=b[5];
        if(x0<0||x1>16){x0=0;x1=16;}
        if(y0<0||y1>16){y0=0;y1=16;}
        if(z0<0||z1>16){z0=0;z1=16;}
        return switch(side){
            case 0 -> new float[]{x0,16-z1,x1,16-z0};
            case 1 -> new float[]{x0,z0,x1,z1};
            case 2 -> new float[]{16-x1,16-y1,16-x0,16-y0};
            case 3 -> new float[]{x0,16-y1,x1,16-y0};
            case 4 -> new float[]{z0,16-y1,z1,16-y0};
            default -> new float[]{16-z1,16-y1,16-z0,16-y0};
        };
    }
    static JsonObject model(List<float[]> boxes,String id){
        JsonObject model=new JsonObject();model.addProperty("parent","minecraft:block/block");
        JsonObject textures=new JsonObject();textures.addProperty("all",id);textures.addProperty("overlay","#all");
        for(String face:FACES)textures.addProperty("particle_"+face,"#all");
        model.add("textures",textures);
        JsonArray elements=new JsonArray();
        for(float[] b:boxes){
            JsonObject element=new JsonObject();element.add("from",array(b[0],b[1],b[2]));element.add("to",array(b[3],b[4],b[5]));
            JsonObject faces=new JsonObject();
            for(int s=0;s<6;s++){
                JsonObject face=new JsonObject();face.addProperty("texture","#all");
                face.add("uv",array(uv(b,s)));faces.add(FACES[s],face);
            }
            element.add("faces",faces);elements.add(element);
        }
        model.add("elements",elements);return model;
    }
    public static boolean write(File root,LegacyContentRegistry.PendingBlock p,String id){
        if(!supports(p))return false;
        try{
            BufferedImage img=sprite();if(img==null)return false;
            File file=path(root,id,"textures",".png");Files.createDirectories(file.toPath().getParent());
            if(!ImageIO.write(img,"png",file))return false;
            writeJson(root,id,model(inventory(),id));
            for(int state=0;state<81;state++)writeJson(root,id+"_gate_s"+state,model(world(state),id));
            synchronized(GENERATED){GENERATED.add(p.btaBlock);}
            Logger.info("[advize-gates] original Beta plank sprite and 81 neighbour models: "+id);return true;
        }catch(IOException|RuntimeException e){Logger.warn("[advize-gates] model generation failed: "+e);return false;}
    }
}
