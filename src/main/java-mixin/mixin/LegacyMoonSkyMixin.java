package com.legacybridge.mixin;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.RenderGlobal;
import net.minecraft.client.render.TextureManager;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureBuffered;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
                                                                          
                                                                               
@Mixin(RenderGlobal.class)
public abstract class LegacyMoonSkyMixin {
 @Unique private static TextureBuffered lb$moonEarth;
 @Unique private static boolean lb$isMoon(){
  var m=Minecraft.getMinecraft();return m!=null&&m.currentWorld!=null&&LegacyMoonDimension.active()
      &&m.currentWorld.getDimension()==LegacyMoonDimension.registeredDimension();
 }
 @Redirect(method="renderSky",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/TextureManager;loadTexture(Ljava/lang/String;)Lnet/minecraft/client/render/texture/Texture;"),require=1)
 private Texture lb$moonEarthTexture(TextureManager manager,String path){
  if(lb$isMoon()&&path.endsWith("/terrain/moon.png")){
   if(lb$moonEarth==null)try{
    var owner=BridgeRuntime.ownerOfClass("mod_MoonDimension");if(owner!=null){
     var image=BridgeRuntime.textures().loadImageForModStrict(owner.id,"/moon/earth.png");
     if(image!=null)lb$moonEarth=new TextureBuffered(image,false,false,false);
    }
   }catch(RuntimeException e){Logger.warn("[Moon] original Earth art unavailable "+e);}
   if(lb$moonEarth!=null)return lb$moonEarth;
  }
  return manager.loadTexture(path);
 }
 @Redirect(method="renderSky",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/renderer/GLRenderer;setColor3f(FFF)V",ordinal=0),require=1)
 private void lb$moonBlackSky(float r,float g,float b){if(lb$isMoon())GLRenderer.setColor3f(0,0,0);else GLRenderer.setColor3f(r,g,b);}
}
