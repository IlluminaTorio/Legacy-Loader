package com.legacybridge.client;

import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.util.helper.LightIndexHelper;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL21C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.system.MemoryUtil;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.Locale;
import javax.imageio.ImageIO;

public final class BlockRenderCommand {
    private static final int SIZE=128;
    private static boolean registered;
    private BlockRenderCommand(){}

    public static synchronized void registerCommand(){
        if(registered)return;
        CommandManager.registerCommand(dispatcher->{
            if(dispatcher.getRoot().getChild("blockrender")==null)
                dispatcher.register(ArgumentBuilderLiteral.<CommandSource>literal("blockrender").executes(context->1));
        });
        registered=true;
    }

    public static boolean tryHandle(String message,Object sender){
        if(message==null)return false;
        String command=message.trim().toLowerCase(Locale.ROOT);
        if(!command.equals("/blockrender")&&!command.startsWith("/blockrender "))return false;
        if(!(sender instanceof Player p))return false;
        ItemStack stack=p.getCurrentEquippedItem();
        if(stack==null||stack.getItem()==null||stack.stackSize<=0){p.sendMessage("Hold an item and run /blockrender again.");return true;}
        String name=String.valueOf(stack.getItem().namespaceID)+"_"+stack.getMetadata();
        try{
            BufferedImage image=render(stack);
            if(image==null){p.sendMessage("Block render failed for "+name+" - check the log.");return true;}
            File dir=FabricPaths.gameDir().resolve("block_render").toFile();
            if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException("Could not create block_render");
            File output=new File(dir,name.replaceAll("[^A-Za-z0-9_.-]","_")+".png");
            if(!ImageIO.write(image,"png",output))throw new java.io.IOException("No PNG writer");
            Logger.info("[blockrender] written "+output);
            p.sendMessage("Block render saved to block_render/"+output.getName());
        }catch(Exception|LinkageError failure){
            Logger.warn("[blockrender] render failed: "+failure);
            p.sendMessage("Block render failed for "+name+" - check the log.");
        }
        return true;
    }

    private static Lighting.LightSource copyLight(Lighting.LightSource source){
        Lighting.LightSource copy=new Lighting.LightSource().set(source);
        copy.enabled=source.enabled;return copy;
    }
    private static void restoreLight(Lighting.LightSource target,Lighting.LightSource saved){
        target.set(saved);target.enabled=saved.enabled;
    }
    private static BufferedImage render(ItemStack stack){
        int draw=GL11C.glGetInteger(GL30C.GL_DRAW_FRAMEBUFFER_BINDING),read=GL11C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
        int renderbuffer=GL11C.glGetInteger(GL30C.GL_RENDERBUFFER_BINDING);
        int active=GL11C.glGetInteger(GL13C.GL_ACTIVE_TEXTURE),program=GL11C.glGetInteger(GL20C.GL_CURRENT_PROGRAM);
        int pack=GL11C.glGetInteger(GL11C.GL_PACK_ALIGNMENT),unpack=GL11C.glGetInteger(GL11C.GL_UNPACK_ALIGNMENT);
        int packBuffer=GL11C.glGetInteger(GL21C.GL_PIXEL_PACK_BUFFER_BINDING),unpackBuffer=GL11C.glGetInteger(GL21C.GL_PIXEL_UNPACK_BUFFER_BINDING);
        int[] viewport=new int[4],bindings=new int[4];float[] clear=new float[4];
        GL11C.glGetIntegerv(GL11C.GL_VIEWPORT,viewport);GL11C.glGetFloatv(GL11C.GL_COLOR_CLEAR_VALUE,clear);
        for(int i=0;i<bindings.length;i++){GL13C.glActiveTexture(GL13C.GL_TEXTURE0+i);bindings[i]=GL11C.glGetInteger(GL11C.GL_TEXTURE_BINDING_2D);}
        GL13C.glActiveTexture(active);
        boolean lightEnabled=GLRenderer.globalGetLightEnabled();
        Lighting.LightSource light0=copyLight(GLRenderer.globalGetLight0()),light1=copyLight(GLRenderer.globalGetLight1());
        Vector4f ambient=new Vector4f(GLRenderer.globalGetLightModelAmbient());
        Matrix4f normal=new Matrix4f(GLRenderer.globalGetNormalTransformMatrix());
        int fbo=0,texture=0,depth=0;boolean frame=false;ByteBuffer pixels=null;
        try{
            GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER,0);GL15C.glBindBuffer(GL21C.GL_PIXEL_UNPACK_BUFFER,0);
            GL13C.glActiveTexture(GL13C.GL_TEXTURE0);
            fbo=GL30C.glGenFramebuffers();texture=GL11C.glGenTextures();depth=GL30C.glGenRenderbuffers();
            GL30C.glBindFramebuffer(GL30C.GL_FRAMEBUFFER,fbo);
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D,texture);
            GL11C.glTexImage2D(GL11C.GL_TEXTURE_2D,0,GL11C.GL_RGBA8,SIZE,SIZE,0,GL11C.GL_RGBA,GL11C.GL_UNSIGNED_BYTE,(ByteBuffer)null);
            GL11C.glTexParameteri(GL11C.GL_TEXTURE_2D,GL11C.GL_TEXTURE_MIN_FILTER,GL11C.GL_NEAREST);
            GL11C.glTexParameteri(GL11C.GL_TEXTURE_2D,GL11C.GL_TEXTURE_MAG_FILTER,GL11C.GL_NEAREST);
            GL30C.glFramebufferTexture2D(GL30C.GL_FRAMEBUFFER,GL30C.GL_COLOR_ATTACHMENT0,GL11C.GL_TEXTURE_2D,texture,0);
            GL30C.glBindRenderbuffer(GL30C.GL_RENDERBUFFER,depth);
            GL30C.glRenderbufferStorage(GL30C.GL_RENDERBUFFER,GL30C.GL_DEPTH_COMPONENT24,SIZE,SIZE);
            GL30C.glFramebufferRenderbuffer(GL30C.GL_FRAMEBUFFER,GL30C.GL_DEPTH_ATTACHMENT,GL30C.GL_RENDERBUFFER,depth);
            int status=GL30C.glCheckFramebufferStatus(GL30C.GL_FRAMEBUFFER);
            if(status!=GL30C.GL_FRAMEBUFFER_COMPLETE)throw new IllegalStateException("Framebuffer status 0x"+Integer.toHexString(status));
            GL11C.glViewport(0,0,SIZE,SIZE);
            GLRenderer.pushFrame();frame=true;
            GLRenderer.projectionM4f().identity().ortho(0,16,16,0,1000,3000);
            GLRenderer.viewM4f().identity().translate(0,0,-2000);
            GLRenderer.modelM4f().identity();GLRenderer.textureM4f().identity();
            GLRenderer.disableState(State.SCISSOR_TEST);GLRenderer.disableState(State.STENCIL_TEST);
            GLRenderer.setColorMask(true,true,true,true);GLRenderer.setDepthMask(true);
            GL11C.glClearColor(0,0,0,0);GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT|GL11C.GL_DEPTH_BUFFER_BIT);
            Lighting.enableInventoryLight();GLRenderer.setColor4f(1,1,1,1);GLRenderer.enableState(State.DEPTH_TEST);
            var model=ItemModelDispatcher.getInstance().getDispatch(stack.getItem());
            if(model==null)return null;
            model.renderGui(GLRenderer.getTessellator(),null,stack,0,0,LightIndexHelper.lightIndex2i(15,15),1f);
            GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER,fbo);GL11C.glReadBuffer(GL30C.GL_COLOR_ATTACHMENT0);
            GL11C.glPixelStorei(GL11C.GL_PACK_ALIGNMENT,1);
            pixels=MemoryUtil.memAlloc(SIZE*SIZE*4);
            GL11C.glReadPixels(0,0,SIZE,SIZE,GL11C.GL_RGBA,GL11C.GL_UNSIGNED_BYTE,pixels);
            BufferedImage image=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_ARGB);boolean any=false;
            for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++){
                int offset=(y*SIZE+x)*4;
                int r=pixels.get(offset)&255,g=pixels.get(offset+1)&255,b=pixels.get(offset+2)&255,a=pixels.get(offset+3)&255;
                any|=a!=0;image.setRGB(x,SIZE-1-y,(a<<24)|(r<<16)|(g<<8)|b);
            }
            return any?image:null;
        }finally{
            if(pixels!=null)MemoryUtil.memFree(pixels);
            if(frame)GLRenderer.popFrame();
            GLRenderer.globalSetLightEnabled(lightEnabled);restoreLight(GLRenderer.globalGetLight0(),light0);restoreLight(GLRenderer.globalGetLight1(),light1);
            GLRenderer.globalGetLightModelAmbient().set(ambient);GLRenderer.globalGetNormalTransformMatrix().set(normal);
            GL30C.glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER,draw);GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER,read);
            GL30C.glBindRenderbuffer(GL30C.GL_RENDERBUFFER,renderbuffer);
            GL11C.glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);GL11C.glClearColor(clear[0],clear[1],clear[2],clear[3]);
            GL11C.glPixelStorei(GL11C.GL_PACK_ALIGNMENT,pack);GL11C.glPixelStorei(GL11C.GL_UNPACK_ALIGNMENT,unpack);
            GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER,packBuffer);GL15C.glBindBuffer(GL21C.GL_PIXEL_UNPACK_BUFFER,unpackBuffer);
            for(int i=0;i<bindings.length;i++){GL13C.glActiveTexture(GL13C.GL_TEXTURE0+i);GL11C.glBindTexture(GL11C.GL_TEXTURE_2D,bindings[i]);}
            GL13C.glActiveTexture(active);GL20C.glUseProgram(program);
            if(fbo!=0)GL30C.glDeleteFramebuffers(fbo);if(texture!=0)GL11C.glDeleteTextures(texture);if(depth!=0)GL30C.glDeleteRenderbuffers(depth);
        }
    }
}
