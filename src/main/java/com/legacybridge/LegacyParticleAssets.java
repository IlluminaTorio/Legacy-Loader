package com.legacybridge;

import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.*;

                                                                            
                                                                             
                                            
public final class LegacyParticleAssets {
    private static final String[] STOCK={"b173assets/particles.png","b173assets/terrain.png","gui/items.png"};
    private static final String[] ORIGINAL={"/particles.png","/terrain.png","/gui/items.png"};
    private static final Map<String,String> owners=new HashMap<>();
    private LegacyParticleAssets(){}
    private static String key(String owner,int layer,int tile){return owner+":"+layer+":"+tile;}
    private static String safe(String owner){return owner.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]","_");}
    public static synchronized String sprite(String owner,int layer,int tile){return owners.getOrDefault(key(owner,layer,tile),"legacybridge:particle/beta_"+layer+"_"+tile);}
    private static void write(Path root,String name,BufferedImage tile)throws IOException{Path file=root.resolve("legacybridge/textures/particle/"+name+".png");Files.createDirectories(file.getParent());if(!ImageIO.write(tile,"png",file.toFile()))throw new IOException("PNG encoder missing");}
    private static BufferedImage cut(BufferedImage sheet,int idx){int w=sheet.getWidth()/16,h=sheet.getHeight()/16;return sheet.getSubimage(idx%16*w,idx/16*h,w,h);}
    public static synchronized void writeAssets(Path root){owners.clear();int count=0;
        try{
            for(int layer=0;layer<3;layer++)try(InputStream in=LegacyParticleAssets.class.getClassLoader().getResourceAsStream(STOCK[layer])){
                if(in==null){Logger.warn("[particle] missing original sheet "+STOCK[layer]);continue;}
                BufferedImage sheet=ImageIO.read(in);if(sheet==null||sheet.getWidth()%16!=0||sheet.getHeight()%16!=0)continue;
                for(int tile=0;tile<256;tile++){write(root,"beta_"+layer+"_"+tile,cut(sheet,tile));count++;}
            }
                                                                            
                                                                         
            var bridge=LegacyBridge.get();if(bridge!=null&&bridge.getModManager()!=null)for(var mod:bridge.getModManager().getLoaded()){
                if(!mod.active())continue;
                for(int layer=0;layer<3;layer++){
                    BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict(mod.id,ORIGINAL[layer]);
                    if(sheet==null||sheet.getWidth()%16!=0||sheet.getHeight()%16!=0)continue;
                    for(int tile=0;tile<256;tile++){
                        String name="beta_"+safe(mod.id)+"_"+layer+"_"+tile;
                        write(root,name,cut(sheet,tile));owners.put(key(mod.id,layer,tile),"legacybridge:particle/"+name);count++;
                    }
                }
            }
                                                                                    
            for(var entries:BridgeRuntime.textures().getPending().values())for(var entry:entries){
                int layer=-1;for(int l=0;l<3;l++)if(ORIGINAL[l].equals(entry.targetFile))layer=l;
                if(layer<0||entry.index<0||entry.index>=256||entry.image==null)continue;
                String name="beta_"+safe(entry.modId)+"_"+layer+"_"+entry.index;
                write(root,name,entry.image);owners.put(key(entry.modId,layer,entry.index),"legacybridge:particle/"+name);count++;
            }
        }catch(Exception e){Logger.warn("[particle] atlas export failed: "+e);}
        Logger.info("[particle] original sprite tiles exported: "+count);
    }
}
