package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

                                                                        
                                                                            
                                                                                 
public final class LegacyMineFactoryTextures {
    private static final String DIR="/feanorith/MineFactory/";
    private static final Map<Integer,BufferedImage> STRIPS=new LinkedHashMap<>();
    private LegacyMineFactoryTextures(){}
    public static void prepare(){
        STRIPS.clear();
        for(var c:LegacyModManager.loaded())for(var m:c.baseMods){
            if(!"minefactory".equals(c.id)||!"mod_MineFactory".equals(m.getClass().getName()))continue;
            try{
                if(!m.getClass().getField("AnimateBlockFaces").getBoolean(null))continue;
                String[] fields={"conveyorS","conveyorRS","harvesterAS"};
                String[] names={"conveyor","conveyorR","harvester"};
                for(int i=0;i<fields.length;i++){
                    int slot=m.getClass().getField(fields[i]).getInt(null);
                    BufferedImage original=LegacyTextureBridge.loadImage(c,null,DIR+names[i]+".png",true);
                    BufferedImage still=LegacyTextureBridge.loadImage(c,null,DIR+"still"+names[i]+".png",true);
                    if(original==null||still==null||original.getWidth()!=192||original.getHeight()!=16||still.getWidth()!=16||still.getHeight()!=16)throw new IllegalStateException("missing original frame "+names[i]);
                    BridgeRuntime.textures().addOverrideAt(c,null,"/terrain.png",DIR+"still"+names[i]+".png",slot);
                    BufferedImage vertical=new BufferedImage(16,192,BufferedImage.TYPE_INT_ARGB);
                    for(int f=0;f<12;f++)vertical.setRGB(0,f*16,16,16,original.getRGB(f*16,0,16,16,null,0,16),0,16);
                    STRIPS.put(slot,vertical);
                }
                Logger.info("[MineFactory] original 36 animated frames ready, exact still sprites for inventory");
            }catch(Exception e){Logger.warn("[MineFactory] animation resource setup incomplete: "+e);}
        }
    }
    public static void write(File root){
        for(var entry:STRIPS.entrySet())try{
            File path=new File(root,"minefactory/textures/block/legacy_render_tile_"+entry.getKey()+".png");
            path.getParentFile().mkdirs();ImageIO.write(entry.getValue(),"png",path);
            Files.writeString(new File(path.getPath()+".mcmeta").toPath(),"{\"animation\":{\"frametime\":1}}\n");
        }catch(Exception e){Logger.warn("[MineFactory] native animation strip write failed: "+e);}
    }
}
