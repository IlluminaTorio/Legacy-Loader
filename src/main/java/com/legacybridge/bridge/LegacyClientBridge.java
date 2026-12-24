package com.legacybridge.bridge;

import com.legacybridge.Logger;
import com.legacybridge.ReflectionHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

   
                                                                         
                                                                     
                                                              
   
public final class LegacyClientBridge {

                                                                                 
    public static boolean legacyGuiVisible(){return net.minecraft.client.option.GameSettings.IMMERSIVE_MODE.drawNames();}
    public static boolean legacyFancyGraphics(){return net.minecraft.client.option.GameSettings.LEAVES_QUALITY.value==net.minecraft.client.option.enums.LeavesQuality.FANCY;}
    public static boolean legacyDebugVisible(){return Boolean.TRUE.equals(net.minecraft.client.option.GameSettings.SHOW_DEBUG_SCREEN.value);}
    public static boolean legacyAmbientOcclusion(){return net.minecraft.client.option.GameSettings.AMBIENT_OCCLUSION.value;}

    private LegacyClientBridge() {
    }

    private static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

                                                                          

                                                                 
    public static Object font(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("fontRenderer");
            return f.get(m);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                     
    public static Object playerController(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("playerController");
            return f.get(m);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                                   
    public static Object gameRenderer(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("gameRenderer");
            return f.get(m);
        } catch (Throwable t) {
            try {
                Object m2 = mc();
                Field f = m2.getClass().getField("camera");
                return f.get(m2);
            } catch (Throwable t2) {
                return null;
            }
        }
    }

                                                        
    public static Object itemRenderer(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("itemRenderer");
            return f.get(m);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                    
    public static FloatBuffer fogColorBuffer(Object self) {
        return java.nio.ByteBuffer.allocateDirect(16 * 4).asFloatBuffer();
    }

                                                                
    public static float fogColorRed(Object self) { return fogChannel(0); }

    public static float fogColorGreen(Object self) { return fogChannel(1); }

    public static float fogColorBlue(Object self) { return fogChannel(2); }

    private static float fogChannel(int channel) {
        try {
            Object m = mc();
            Object fog = m.getClass().getField("fogManager").get(m);
            Object rgb = fog.getClass().getMethod("getFogColor").invoke(fog);
            if (rgb instanceof float[] && channel < ((float[]) rgb).length) return ((float[]) rgb)[channel];
        } catch (Throwable ignore) {
        }
        return channel == 2 ? 1.0f : 0.75f;
    }

                                        
    public static float renderPartialTicks(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("tickDelta");
            return f.getFloat(m);
        } catch (Throwable t) {
            return 0.0f;
        }
    }

                                                  
    public static int scaleFactor(Object self) {
        try {
            return self.getClass().getMethod("getScale").invoke(self) instanceof Integer
                    ? (Integer) self.getClass().getMethod("getScale").invoke(self) : 2;
        } catch (Throwable t) {
            return 2;
        }
    }

                                                   
    public static Object inventorySlots(Object self) {
        try {
            Field f = self.getClass().getField("inventoryMenu");
            return f.get(self);
        } catch (Throwable t) {
            return null;
        }
    }

                                       
    private static final java.util.Map<net.minecraft.core.entity.player.Player,net.minecraft.src.MovementInput> movementViews=new java.util.WeakHashMap<>();
    public static net.minecraft.src.MovementInput movementInput(net.minecraft.core.entity.player.Player self) {
        if(self==null)return null;
        synchronized(movementViews){
            var view=movementViews.computeIfAbsent(self,p->new net.minecraft.src.MovementInput());
            if(self instanceof net.minecraft.client.entity.player.PlayerLocal local&&local.input!=null){
                view.a=view.moveStrafe=local.input.moveStrafe;
                view.b=view.moveForward=local.input.moveForward;
                view.d=view.jump=local.input.jump;
                view.e=view.sneak=local.input.sneak;
            }
            return view;
        }
    }
    public static Object movementInput(Object self) {
        return self instanceof net.minecraft.core.entity.player.Player p?movementInput(p):null;
    }

                                             
    public static Object selectedTexturePack(Object self) {
        try {
            java.util.List<?> packs = (java.util.List<?>)
                    self.getClass().getMethod("selectedTexturePacks").invoke(self);
            return packs != null && !packs.isEmpty() ? packs.get(0) : null;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                           

                                                         
    @SuppressWarnings("unchecked")
    public static void addEntityToWorld(Object world, int id, Entity entity) {
        try {
            Object entities = world.getClass().getField("entities").get(world);
            if (entities instanceof Map && entity != null) {
                ((Map<Object, Object>) entities).put(Integer.valueOf(id), entity);
            }
        } catch (Throwable t) {
            Logger.warn("[bridge] addEntityToWorld failed: " + t);
        }
    }

                                                       
    public static void clickBlock(Object controller, int x, int y, int z, int side) {
                                                                          
    }

                                                                    
    public static Object handleMouseClick(Object controller, int x, int y, int z, int side,
            Entity player) {
        return null;
    }

                                                                    
    public static void renderItem(Object renderer, Object living, ItemStack stack) {
        if(living instanceof net.minecraft.core.entity.Mob mob)com.legacybridge.client.LegacyVillagerClient.renderOriginalHeld(mob,stack);
    }

    private static Field mcField(String name) throws Exception {
        return mc().getClass().getField(name);
    }

                                              
    public static void cameraSetPosition(Object camera, double x, double y, double z) {
        try {
            camera.getClass().getMethod("setPosition", double.class, double.class, double.class)
                    .invoke(camera, x, y, z);
        } catch (Throwable ignore) {
        }
    }

                                                          
    private static int nextList = 1;

    public static int generateDisplayLists(Object self, int count) {
        int base = nextList;
        nextList += count;
        return base;
    }

       
                                                                           
                                                                          
                                                                          
                                                                            
       
    public static int generateDisplayLists(int count) {
        return generateDisplayLists((Object) null, count);
    }

                                                                 
    public static boolean hasSpecialRenderer(Object dispatcher, Object tileEntity) {
        try {
            Object r = dispatcher.getClass().getMethod("getSpecialRenderer",
                    Class.forName("net.minecraft.core.block.entity.TileEntity"))
                    .invoke(dispatcher, tileEntity);
            return r != null;
        } catch (Throwable t) {
            return false;
        }
    }

                                                                     
    public static void renderTileEntityAt(Object dispatcher, Object tileEntity,
            double x, double y, double z, float partialTick) {
                                                                          
    }

                                                    
    public static Object tileEntityRendererInstance(Object self) {
        try {
            Field f = self.getClass().getField("INSTANCE");
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

                                                        
    public static Object tileEntityRenderEngine(Object self) {
        try {
            Object m = mc();
            Field f = m.getClass().getField("textureManager");
            return f.get(m);
        } catch (Throwable t) {
            return null;
        }
    }

                                                            
    public static Object[] statArray(Object self, String kind) {
        return kind.equals("mine") ? net.minecraft.src.StatisticList.C
                : net.minecraft.src.StatisticList.E;
    }

                                         
    private static final String[] DYE_NAMES = {
            "black", "red", "green", "brown", "blue", "purple", "cyan", "silver",
            "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
    };

    public static String[] dyeColorNames(Object self) {
        return DYE_NAMES;
    }

                                                                           
    public static String[] dyeColorNames() {
        return DYE_NAMES;
    }

                                                                               
                                                                              

                                                     
    public static void addEntityToWorld(net.minecraft.client.world.WorldClient world, int id, Entity entity) {
        addEntityToWorld((Object) world, id, entity);
    }

                                                         
    public static void clickBlock(net.minecraft.client.player.controller.PlayerController controller,
                    int x, int y, int z, int side) {
        if(controller==null||side<0||side>5)return;
        var mc=net.minecraft.client.Minecraft.getMinecraft();
        if(mc==null||mc.thePlayer==null||mc.currentWorld==null)return;
        var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
        var face=net.minecraft.core.util.helper.Side.fromId(side);
        var b=mc.currentWorld.getBlockType(pos);
        controller.startDestroyBlock(pos,face,.5,.5,false);
                                                                             
                                                                                 
        if(mc.thePlayer.getGamemode().hasBlockBreakingAnimation()&&
           mc.currentWorld.getBlockType(pos)==b&&b.getStrength(mc.currentWorld,pos,face,mc.thePlayer)>=1.0F)
            controller.continueDestroyBlock(pos,face,.5,.5);
    }

    public static boolean sendPlaceBlock(net.minecraft.client.player.controller.PlayerController controller,
            net.minecraft.core.entity.player.Player player,net.minecraft.core.world.World world,
            net.minecraft.src.ItemStack legacy,int x,int y,int z,int side){
        if(controller==null||player==null||world==null||side<0||side>5)return false;
        net.minecraft.core.item.ItemStack stack=legacy==null?null:legacy.toCore();
        if(legacy!=null&&stack==null)return false;
        var held=player.getCurrentEquippedItem();
        if(held!=null&&stack!=null&&held.getItem()==stack.getItem()&&held.getMetadata()==stack.getMetadata()&&held.stackSize==stack.stackSize)stack=held;
        boolean result=controller.useOrPlaceItemStackOnTile(player,world,stack,new net.minecraft.core.world.pos.TilePos(x,y,z),net.minecraft.core.util.helper.Side.fromId(side),.5,.5);
        if(legacy!=null&&stack!=null){legacy.stackSize=stack.stackSize;legacy.itemDamage=stack.getMetadata();legacy.syncToBacking();}
        return result;
    }

                                                                                   
    public static net.minecraft.src.ItemStack handleMouseClick(
                    net.minecraft.client.player.controller.PlayerController controller,
                    int x, int y, int z, boolean sneaking,
                    net.minecraft.core.entity.player.Player player) {
        return null;
    }

                                                                   
    public static void renderItem(net.minecraft.client.render.ItemRenderer renderer,
                    net.minecraft.core.entity.Mob living, net.minecraft.src.ItemStack stack) {
        if(living!=null&&stack!=null)com.legacybridge.client.LegacyVillagerClient.renderOriginalHeld(living,stack.toCore());
    }

                                                     
    public static void cameraSetPosition(net.minecraft.src.Frustrum camera, double x, double y, double z) {
        cameraSetPosition((Object) camera, x, y, z);
    }

                                                  
    public static int generateDisplayLists(net.minecraft.client.GLAllocation self, int count) {
        return generateDisplayLists((Object) self, count);
    }

                                                            
    public static boolean hasSpecialRenderer(net.minecraft.client.render.tileentity.TileEntityRenderer dispatcher,
                    net.minecraft.src.TileEntity tileEntity) {
        return hasSpecialRenderer((Object) dispatcher, (Object) tileEntity);
    }

                                                      
    public static void renderTileEntityAt(
                    net.minecraft.client.render.tileentity.TileEntityRenderer dispatcher,
                    net.minecraft.src.TileEntity tileEntity, double x, double y, double z, float partial) {
        try {
            Object special = dispatcher.getClass().getMethod("getSpecialRenderer",
                    Class.forName("net.minecraft.core.block.entity.TileEntity"))
                    .invoke(dispatcher, tileEntity);
            if (special != null) {
                special.getClass().getMethod("setTileEntity",
                        Class.forName("net.minecraft.core.block.entity.TileEntity"))
                        .invoke(special, tileEntity);
                special.getClass().getMethod("renderTileEntity", double.class, double.class,
                        double.class, float.class).invoke(special, x, y, z, partial);
            }
        } catch (Throwable ignore) {
        }
    }
}
