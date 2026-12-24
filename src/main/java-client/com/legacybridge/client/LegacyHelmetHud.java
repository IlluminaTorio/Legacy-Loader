package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import javax.imageio.ImageIO;
import java.util.HashMap;
import java.util.zip.ZipFile;

                                                                            
                                                                          
                                                         
public final class LegacyHelmetHud {
    private static Class<?> owner;
    private static final HashMap<String,TextureBuffered> TEXTURES=new HashMap<>();
    private static boolean warned;
    private static LegacyModContainer container(){
        for(Object mod:BridgeRuntime.REGISTERED_MODS){
            if(!mod.getClass().getSimpleName().equals("mod_HelmetOverlay"))continue;
            try {
                if(Boolean.TRUE.equals(mod.getClass().getMethod("lb$nativeHelmetHud").invoke(null))){
                    owner=mod.getClass();return BridgeRuntime.ownerOfClass(owner.getName());
                }
            }catch(ReflectiveOperationException ignored){}
        }
        return null;
    }
    public static String selected(ItemStack helmet){
        if(helmet==null)return null;
        int[] ids={298,302,306,314,310};String[] names={"cloth","chain","iron","gold","diamond"};
        for(int i=0;i<ids.length;i++)if(helmet.getItem()==VanillaItems.byLegacyId(ids[i]))return names[i]+"helmetblur.png";
        return null;
    }
    public static void render(Minecraft mc){
        if(mc.thePlayer==null||mc.currentWorld==null||GameSettings.THIRD_PERSON_VIEW.value!=0)return;
        String name=selected(mc.thePlayer.inventory.armorItemInSlot(HumanArmorShape.HEAD));
        if(name==null)return;
        LegacyModContainer c=container();if(c==null)return;
        try {
            TextureBuffered tex=TEXTURES.get(name);
            if(tex==null){
                try(ZipFile zip=new ZipFile(c.jar)){
                    var e=zip.getEntry("misc/"+name);
                    if(e==null)throw new IllegalStateException("Missing original "+name);
                    try(var in=zip.getInputStream(e)){
                        var image=ImageIO.read(in);
                        tex=new TextureBuffered(image,true,false,false);TEXTURES.put(name,tex);
                    }
                }
            }
            int width=mc.resolution.getScaledWidthScreenCoords(),height=mc.resolution.getScaledHeightScreenCoords();
            GLRenderer.pushFrame();
            try{
                GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.DEPTH_TEST);
                GLRenderer.setDepthMask(false);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);
                GLRenderer.setColor4f(1,1,1,1);tex.bind();
                var t=GLRenderer.getTessellator();t.startDrawingQuads();
                t.addVertexWithUV(0,height,-90,0,1);t.addVertexWithUV(width,height,-90,1,1);
                t.addVertexWithUV(width,0,-90,1,0);t.addVertexWithUV(0,0,-90,0,0);t.draw();
            }finally{GLRenderer.popFrame();}
        }catch(Exception e){if(!warned){warned=true;Logger.warn("[HelmetOverlay] original HUD drawing failed: "+e);}}
    }
}
