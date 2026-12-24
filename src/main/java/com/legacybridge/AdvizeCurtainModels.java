package com.legacybridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

                                                                           
                                                                                 
                                                                             
                                                                       
public final class AdvizeCurtainModels {
    private static final String ORIGINAL_SHA = "b9810085b27aa6d38d2113392a5e4645be59a01bf74bea9d46b4370135b8c3c3";
    private static final String[] FACES={"down","up","north","south","west","east"};
    private static final Map<File,Boolean> CHECKED = new HashMap<>();
    private static final java.util.Set<Object> GENERATED = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private AdvizeCurtainModels() {}

    public static boolean supports(LegacyContentRegistry.PendingBlock p) {
        if(p==null || p.shimBlock==null || !"curtains".equals(p.modId)
                || !"BlockCurtains".equals(p.shimBlock.getClass().getName())) return false;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("BlockCurtains");
        if(owner==null || owner.jar==null) return false;
        synchronized(CHECKED) {
            return CHECKED.computeIfAbsent(owner.jar, file -> {
                try(InputStream in=Files.newInputStream(file.toPath())) {
                    MessageDigest hash=MessageDigest.getInstance("SHA-256");
                    byte[] data=new byte[32768];int n;
                    while((n=in.read(data))!=-1) hash.update(data,0,n);
                    return ORIGINAL_SHA.equals(HexFormat.of().formatHex(hash.digest()));
                }catch(Exception e){Logger.warn("[curtains] source checksum failed: "+e);return false;}
            });
        }
    }

    public static boolean generated(LegacyContentRegistry.PendingBlock p){synchronized(GENERATED){return p!=null && GENERATED.contains(p.btaBlock);}}

    private static BufferedImage sheet;
    private static synchronized BufferedImage atlas(String modId) {
        if(sheet==null) sheet=BridgeRuntime.textures().loadImageForModStrict(modId,"/advize/AdvizeTextures.png");
        if(sheet==null || sheet.getWidth()!=256 || sheet.getHeight()!=256)
            throw new IllegalStateException("Advize Curtains original atlas expected 256x256");
        return sheet;
    }

    static BufferedImage sprite(BufferedImage atlas,int index) {
        if(index<0||index>=256) throw new IllegalArgumentException("Invalid curtain atlas index "+index);
        int x=index%16*16,y=index/16*16;
        BufferedImage out=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0,0,16,16,atlas.getRGB(x,y,16,16,null,0,16),0,16);
        return out;
    }

    private static int originalTexture(LegacyContentRegistry.PendingBlock p,int side,int meta) throws Exception {
        return ((Number)p.shimBlock.getClass().getMethod("getBlockTextureFromSideAndMetadata2",int.class,int.class)
                .invoke(p.shimBlock,side,meta)).intValue();
    }

    public static BufferedImage closedSprite(LegacyContentRegistry.PendingBlock p) {
        if(!supports(p)) return null;
        try{return sprite(atlas(p.modId),originalTexture(p,3,0));}
        catch(Exception e){Logger.warn("[curtains] original icon unavailable: "+e);return null;}
    }

    private static File path(File root,String id,String kind,String ext) {
        int split=id.indexOf(':');
        return new File(root,id.substring(0,split)+"/"+kind+"/"+id.substring(split+1)+ext);
    }

    private static void png(File root,String id,BufferedImage image)throws IOException{
        File out=path(root,id,"textures",".png");Files.createDirectories(out.toPath().getParent());
        if(!ImageIO.write(image,"png",out))throw new IOException("PNG encoder missing");
    }

    private static void json(File root,String id,JsonObject object)throws IOException{
        File out=path(root,id,"models",".json");Files.createDirectories(out.toPath().getParent());
        Files.writeString(out.toPath(),object.toString());
    }

                                                                                   
                                                                        
    static float[] bounds(int meta,boolean inventory) {
        if(inventory)return new float[]{0,0,0,3,16,16};
        if(meta>=12)return null;
        float y=(meta>=4 && meta<=7)?8:0;
        return switch(meta&3){
            case 0 -> new float[]{15.5f,y,0,16,16,16};
            case 1 -> new float[]{0,y,15.5f,16,16,16};
            case 2 -> new float[]{0,y,0,.5f,16,16};
            default -> new float[]{0,y,0,16,16,.5f};
        };
    }

    private static JsonArray array(float... nums){JsonArray a=new JsonArray();for(float n:nums)a.add(n);return a;}

                                                                             
                                                                      
    static float[] uv(float[] b,int side) {
        float x0=b[0],y0=b[1],z0=b[2],x1=b[3],y1=b[4],z1=b[5];
        return switch(side){
            case 0 -> new float[]{x0,16-z1,x1,16-z0};
            case 1 -> new float[]{x0,z0,x1,z1};
            case 2 -> new float[]{16-x1,16-y1,16-x0,16-y0};
            case 3 -> new float[]{x0,16-y1,x1,16-y0};
            case 4 -> new float[]{z0,16-y1,z1,16-y0};
            default -> new float[]{16-z1,16-y1,16-z0,16-y0};
        };
    }

    static JsonObject model(float[] b,String[] textureIds,String closedId) {
        JsonObject model=new JsonObject();model.addProperty("parent","minecraft:block/block");
        JsonObject textures=new JsonObject();
        textures.addProperty("all",closedId);
        textures.addProperty("overlay","#all");
        for(int s=0;s<6;s++){
            textures.addProperty(FACES[s],textureIds[s]);textures.addProperty("particle_"+FACES[s],"#all");
        }
        model.add("textures",textures);
        JsonArray elements=new JsonArray();
        if(b!=null){
            JsonObject element=new JsonObject();element.add("from",array(b[0],b[1],b[2]));element.add("to",array(b[3],b[4],b[5]));
            JsonObject faces=new JsonObject();
            for(int s=0;s<6;s++){
                JsonObject face=new JsonObject();face.addProperty("texture","#"+FACES[s]);
                face.add("uv",array(uv(b,s)));
                                                                              
                                                                         
                faces.add(FACES[s],face);
            }
            element.add("faces",faces);elements.add(element);
        }
        model.add("elements",elements);return model;
    }

                                                                           
                                                                      
                                                                                
    public static boolean write(File root,LegacyContentRegistry.PendingBlock p,String id) {
        if(!supports(p))return false;
        try{
            BufferedImage atlas=atlas(p.modId);
            Map<Integer,String> emitted=new HashMap<>();
            int closed=originalTexture(p,3,0);
            String closedId=id+"_curtain_sprite_"+closed;
            png(root,id,sprite(atlas,closed));
            for(int meta=-1;meta<16;meta++){
                boolean inventory=meta==-1;int state=inventory?0:meta;
                String[] ids=new String[6];
                for(int s=0;s<6;s++){
                    int index=originalTexture(p,s,state);
                    String texture=emitted.get(index);
                    if(texture==null){texture=id+"_curtain_sprite_"+index;png(root,texture,sprite(atlas,index));emitted.put(index,texture);}
                    ids[s]=texture;
                }
                json(root,inventory?id:id+"_curtain_m"+meta,model(bounds(meta,inventory),ids,closedId));
            }
            synchronized(GENERATED){GENERATED.add(p.btaBlock);}
            Logger.info("[curtains] original sprite "+closed+" / "+emitted.size()+" tiles and item+16 world states: "+id);
            return true;
        }catch(Exception e){Logger.warn("[curtains] native model generation failed "+id+": "+e);return false;}
    }
}
