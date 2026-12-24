package net.minecraft.client;

                                                             

import java.io.File;

   
                                                                        
                                                                       
                                                                          
                                                                             
   
public class Minecraft {
        public Object theWorld;
        public Object thePlayer;
        public Object session;
        public Object myNetworkManager;
        public Object currentScreen;

                                                                                  
        public static File b() {
                return com.legacybridge.FabricPaths.gameDir().toFile();
        }

                                           
        public static File getMinecraftDir() {
                return b();
        }

        public static Minecraft getMinecraft() {
                throw new IllegalStateException("client-only");
        }

                                                                                                     
                                                         
    public int displayWidth;
    public int displayHeight;
                                                 
    public net.minecraft.client.render.texturepack.TexturePackList texturePackListRaw;
                                                     
    public java.awt.Canvas mcCanvas;
                                                                      
    public net.minecraft.client.render.entity.EntityRenderer entityRendererRaw;
                                                   
    public boolean J;
    public boolean N;
    public boolean n;
    public boolean o;
    public boolean w;

                                                   
    public void a(net.minecraft.core.world.World world) {
                                                                  
    }

                                                                                               
    public void a(net.minecraft.core.world.World world, String message,
                    net.minecraft.core.entity.player.Player player) {
    }

                                                                      
    public boolean b(String host) {
        return false;
    }

                                                                             
    public void b(net.minecraft.core.UnexpectedThrowable t) {
    }

                                      
    public void e() {
                                                                       
    }

                                                                 
    public void h() {
    }

                            
    public void j() {
    }

                            
    public void k() {
    }

                                          
    public boolean v() {
        return false;
    }

                                                  
    public boolean w2() {
        return false;
    }

                                               
    public net.minecraft.src.NetClientHandler s() {
        return null;
    }
}
