package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.src.Item;
import net.minecraft.src.TextureFX;
import java.util.*;
import java.nio.ByteBuffer;




public final class LegacyAnimatedItems {
    private LegacyAnimatedItems(){}
    private record Frame(IconCoordinate icon,byte[] pixels){}
    private static final Set<Object> initialized=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Object> warned=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<String,Frame> frames=new HashMap<>();
    private static final Map<String,List<String>> terrainTargets=new HashMap<>();
    private record Route(int tileImage,String sheet){}
    private static final Map<TextureFX,Route> routes=new IdentityHashMap<>();
    private static final Set<net.minecraft.client.render.texture.Texture> mipDirty=Collections.newSetFromMap(new IdentityHashMap<>());
    private static ByteBuffer buffer=ByteBuffer.allocateDirect(1024);
    private static final LegacyAnimationUploadBatch.Backend<net.minecraft.client.render.texture.Texture> UPLOAD_BINDINGS=new LegacyAnimationUploadBatch.Backend<>(){
        @Override public int current(){return org.lwjgl.opengl.GL41.glGetInteger(org.lwjgl.opengl.GL41.GL_TEXTURE_BINDING_2D);}
        @Override public void bind(net.minecraft.client.render.texture.Texture texture){texture.bind();}
        @Override public void restore(int id){org.lwjgl.opengl.GL41.glBindTexture(org.lwjgl.opengl.GL41.GL_TEXTURE_2D,id);}
    };
    private static int uploads;
    public static int uploads(){return uploads;}
    private static boolean specialized(Object mod){return Set.of("mod_SdkUtility","mod_WirelessTriangulator").contains(mod.getClass().getName());}
    public static void tick(Minecraft mc){
        if(mc==null||mc.currentWorld==null||mc.thePlayer==null)return;
        for(Object mod:BridgeRuntime.REGISTERED_MODS){
            if(mod==null||specialized(mod)||!initialized.add(mod))continue;
            var owner=BridgeRuntime.ownerOfClass(mod.getClass().getName());if(owner==null||!owner.active())continue;
            try{
                java.lang.reflect.Method method;
                try{method=mod.getClass().getMethod("RegisterAnimation",Minecraft.class);}
                catch(NoSuchMethodException absent){try{method=mod.getClass().getMethod("registerAnimation",Minecraft.class);}catch(NoSuchMethodException none){continue;}}
                if(method.getReturnType()!=void.class||java.lang.reflect.Modifier.isStatic(method.getModifiers()))continue;
                BridgeRuntime.pushOwner(owner);try{method.invoke(mod,mc);}finally{BridgeRuntime.popOwner();}
            }catch(ReflectiveOperationException|LinkageError bad){if(warned.add(mod))Logger.warn("[animation] original animation registration failed: "+bad);}
        }
        try{
            for(Object raw:BridgeRuntime.registry().ANIMATIONS){
                if(!(raw instanceof TextureFX fx)||fx.tileSize<1||fx.tileSize>4)continue;
                var owner=BridgeRuntime.registry().animationOwner(raw);
                if(owner==null||!owner.active()||owner.baseMods.stream().anyMatch(LegacyAnimatedItems::specialized))continue;
                try{



                    String oilTarget=null;
                    if("buildcraftenergy".equals(owner.id)){
                        if(fx.getClass().getName().equals("buildcraft.energy.TextureOilFX"))oilTarget="buildcraftenergy:block/legacy_oil_still";
                        if(fx.getClass().getName().equals("buildcraft.energy.TextureOilFlowFX"))oilTarget="buildcraftenergy:block/legacy_oil_flow";
                    }
                    if(oilTarget!=null){
                        BridgeRuntime.pushOwner(owner);try{fx.onTick();}finally{BridgeRuntime.popOwner();}
                        if(fx.imageData!=null&&fx.imageData.length==1024)try(var batch=new LegacyAnimationUploadBatch<>(UPLOAD_BINDINGS)){
                            upload(oilTarget,fx.imageData,batch);
                        }
                        continue;
                    }
                    Route route=routes.get(fx);
                    if(route==null||route.tileImage!=fx.tileImage){
                        String sheet;
                        if(fx.getClass().getMethod("bindImage",net.minecraft.src.RenderEngine.class).getDeclaringClass()==TextureFX.class){
                            sheet=fx.tileImage==0?"/terrain.png":fx.tileImage==1?"/gui/items.png":null;
                        }else{
                            BridgeRuntime.pushOwner(owner);
                            try{sheet=LegacyTextureProbe.identify(fx);}finally{BridgeRuntime.popOwner();}
                        }
                        route=new Route(fx.tileImage,sheet);routes.put(fx,route);
                    }
                    if(route.sheet==null)continue;
                    String sheet=route.sheet;
                    String id=owner.id+"\0"+sheet+"\0"+fx.iconIndex+"\0"+fx.tileSize;
                    List<String> targets=terrainTargets.computeIfAbsent(id,k->LegacyContentRegistry.animationTargets(owner,sheet,fx.iconIndex,fx.tileSize));
                    if(targets.isEmpty()||targets.stream().noneMatch(k->LegacyTextureLookup.find(k)!=null))continue;
                    BridgeRuntime.pushOwner(owner);try{fx.onTick();}finally{BridgeRuntime.popOwner();}
                    if(fx.imageData==null||fx.imageData.length!=1024)continue;



                    try(var batch=new LegacyAnimationUploadBatch<>(UPLOAD_BINDINGS)){
                        for(String target:targets)upload(target,fx.imageData,batch);
                    }
                }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){if(warned.add(raw))Logger.warn("[animation] original frame failed: "+bad);}
            }
        }finally{


            if(!mipDirty.isEmpty()){
                int prev=org.lwjgl.opengl.GL41.glGetInteger(org.lwjgl.opengl.GL41.GL_TEXTURE_BINDING_2D);
                try{for(var tex:mipDirty){tex.bind();org.lwjgl.opengl.GL41.glGenerateMipmap(org.lwjgl.opengl.GL41.GL_TEXTURE_2D);}}
                finally{org.lwjgl.opengl.GL41.glBindTexture(org.lwjgl.opengl.GL41.GL_TEXTURE_2D,prev);mipDirty.clear();}
            }
        }
    }
    private static void upload(String key,byte[] rgba,LegacyAnimationUploadBatch<net.minecraft.client.render.texture.Texture> batch){
        var icon=LegacyTextureLookup.find(key);if(icon==null||icon.width<=0||icon.height<=0||icon.width>256||icon.height>256)return;
        var atlas=icon.parentAtlas;var tex=atlas.layerTextureMap.get("color");var image=atlas.layerImageMap.get("color");if(tex==null||!tex.isGenerated()||image==null)return;
        Frame last=frames.get(key);boolean changed=last==null||last.icon!=icon||!Arrays.equals(last.pixels,rgba);
        boolean repeat=key.equals("buildcraftenergy:block/legacy_oil_flow");
        if(!changed&&!LegacyAnimationPixels.stale(image,icon.iconX,icon.iconY,icon.width,icon.height,rgba,repeat))return;
        int[] argb=LegacyAnimationPixels.convert(icon.width,icon.height,rgba,repeat);
        int bytes=argb.length*4;if(buffer.capacity()<bytes)buffer=ByteBuffer.allocateDirect(bytes);
        buffer.clear();for(int p:argb){buffer.put((byte)(p>>16));buffer.put((byte)(p>>8));buffer.put((byte)p);buffer.put((byte)(p>>24));}buffer.flip();
        image.setRGB(icon.iconX,icon.iconY,icon.width,icon.height,argb,0,icon.width);
        batch.bind(tex);
        org.lwjgl.opengl.GL41.glTexSubImage2D(org.lwjgl.opengl.GL41.GL_TEXTURE_2D,0,icon.iconX,icon.iconY,icon.width,icon.height,org.lwjgl.opengl.GL41.GL_RGBA,org.lwjgl.opengl.GL41.GL_UNSIGNED_BYTE,buffer);
        if(atlas.hasMipmaps())mipDirty.add(tex);
        frames.put(key,new Frame(icon,rgba.clone()));uploads++;
    }
}
