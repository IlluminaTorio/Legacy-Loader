package com.legacybridge.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.input.Keyboard;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureBuffered;

   
                                                                           
                                                                          
                                                                        
                                                                            
   
public class LegacyGuiHost extends Screen {

        public final Object delegate;                               
        private final Map<Integer, Texture> textures = new HashMap<Integer, Texture>();
        private final java.util.Set<Texture> ownedTextures =
                        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Texture, Boolean>());
        private Texture lastTexture;
        private boolean initDone;

                                                                                
                                                                              
                                                                            
                                                                             
                                                                         
                                                                            
                                                                             
        private final java.util.Set<String> failedLoads = new java.util.HashSet<String>();
        private Texture fallbackTexture;

                                                                             
                                                                              
        private Method charWidthMethod;
                                                                                      
        private static final Map<Class<?>, Field> Z_LEVEL_FIELDS =
                        new HashMap<Class<?>, Field>();

        private LegacyInventoryOverlay inventoryOverlay;
        private net.minecraft.client.gui.TooltipElement nativeTooltip;
                                                                             
                                                                           
                                                   
        private void renderNativeTooltip(int mouseX,int mouseY){
            if(!(delegate instanceof net.minecraft.src.GuiContainer gui)||gui.inventorySlots==null||this.mc==null)return;
            var view=gui.inventorySlots.containerPlayerView();
            if(view==null&&this.mc.thePlayer!=null)view=net.minecraft.src.InventoryPlayer.viewOf(this.mc.thePlayer);
            if(view!=null&&view.getCarried()!=null)return;
            int left=(width-(gui.a>0?gui.a:176))/2,top=(height-(gui.i>0?gui.i:166))/2;
            for(var slot:gui.inventorySlots.slots){
                int sx=left+slot.xDisplayPosition,sy=top+slot.yDisplayPosition;
                if(mouseX<sx-1||mouseX>=sx+17||mouseY<sy-1||mouseY>=sy+17)continue;
                var old=slot.getStack();if(old==null)return;
                var stack=old.toCore();if(stack==null||stack.stackSize<=0)return;
                if(nativeTooltip==null)nativeTooltip=new net.minecraft.client.gui.TooltipElement(this.mc);
                boolean show=net.minecraft.client.option.enums.DescriptionPromptEnum.showDescription();
                String text=nativeTooltip.getTooltipText(stack,show);
                if(!text.isEmpty())nativeTooltip.render(text,mouseX,mouseY,8,-8);
                return;
            }
        }
        private int overlayWidth=-1,overlayHeight=-1,overlayGuiWidth=-1,overlayGuiHeight=-1;
        public void lb$attachInventoryOverlay(net.minecraft.client.gui.container.ScreenInventory nativeScreen){
            if(nativeScreen instanceof LegacyInventoryOverlay overlay){inventoryOverlay=overlay;overlayWidth=-1;}
        }
        private void lb$refreshInventoryOverlay(){
            if(inventoryOverlay==null||!(delegate instanceof net.minecraft.src.GuiContainer gui))return;
            int gw=gui.a>0?gui.a:176,gh=gui.i>0?gui.i:166;
            if(width!=overlayWidth||height!=overlayHeight||gw!=overlayGuiWidth||gh!=overlayGuiHeight){
                                                                          
                                                                           
                                                                             
                boolean overlap=false;
                if(gui.inventorySlots!=null)for(var slot:gui.inventorySlots.slots){
                    if(slot.xDisplayPosition-1<77&&slot.xDisplayPosition+17>68&&slot.yDisplayPosition-1<18&&slot.yDisplayPosition+17>9){overlap=true;break;}
                }
                inventoryOverlay.lb$initOverlay(width,height,gw,gh,overlap);
                overlayWidth=width;overlayHeight=height;overlayGuiWidth=gw;overlayGuiHeight=gh;
            }
        }

        public Object legacyDelegate(){return delegate;}

        public LegacyGuiHost(Object delegate) {
                this.delegate = delegate;
        }

                                                                                    

        @Override
        public void init() {
                                                            
                try {
                        ((net.minecraft.src.GuiScreen) delegate).setWorldAndResolution(shimMinecraft(), this.width, this.height);
                } catch (Throwable t) {
                        log("setWorldAndResolution", t);
                }
                com.legacybridge.LegacyGuiBridge.setActive(this);
                if (!initDone) {
                        initDone = true;
                        try {
                                invoke("initGui");
                        } catch (Throwable t) {
                                log("initGui", t);
                        }
                }
        }

        @Override
        public void removed() {
                try {
                        invoke("onGuiClosed");
                } catch (Throwable t) {
                        log("onGuiClosed", t);
                } finally {
                        com.legacybridge.LegacyGuiBridge.clearActive(this);
                        disposeOwnedTextures(ownedTextures);
                        textures.clear();
                        failedLoads.clear();
                        lastTexture = null;
                        fallbackTexture = null;
                        initDone = false;
                }
        }

        static void disposeOwnedTextures(java.util.Set<Texture> owned) {
                try {
                        for (Texture texture : owned) {
                                try {
                                        texture.delete();
                                } catch (RuntimeException | LinkageError failure) {
                                        log("release GUI texture", failure);
                                }
                        }
                } finally {
                        owned.clear();
                }
        }

        @Override
        public boolean isPauseScreen() {
                                                                           
                                                                          
                                                                              
                                                                         
                return false;
        }

        @Override
        public void render(int mouseX, int mouseY, float partialTick) {
                                                                            
                                                                            
                                                                          
                                                                       
                                                                              
                                                                           
                                                                             
                                                           
                boolean pushedFrame = false;
                try {
                        net.minecraft.client.render.renderer.GLRenderer.pushFrame();
                        pushedFrame = true;
                        net.minecraft.client.render.renderer.GLRenderer
                                        .setLightmapCoord2i(15, 15);
                        net.minecraft.client.render.renderer.GLRenderer
                                        .setLightMapStrength(0.0f);
                } catch (Throwable ignored) {
                }
                int[] depthMark=com.legacybridge.gl.LegacyGL11.markDepth();
                try {
                        renderInner(mouseX, mouseY, partialTick);
                        lb$refreshInventoryOverlay();if(inventoryOverlay!=null)inventoryOverlay.lb$renderOverlay(mouseX,mouseY,partialTick);
                        renderNativeTooltip(mouseX,mouseY);
                } finally {
                                                                                
                                                                                    
                        com.legacybridge.gl.LegacyGL11.restoreDepth(depthMark);
                        if (pushedFrame) {
                                try {
                                        net.minecraft.client.render.renderer.GLRenderer.popFrame();
                                } catch (Throwable ignored) {
                                }
                        }
                }
        }

        private void renderInner(int mouseX, int mouseY, float partialTick) {
                                                                              
                                                                           
                                                                              
                final long t0 = System.nanoTime();
                try {
                        net.minecraft.src.GuiScreen d = (net.minecraft.src.GuiScreen) delegate;
                        d.width = this.width;
                        d.height = this.height;
                        d.syncObfSize();
                } catch (Throwable ignored) {
                }
                try {
                        Method m = delegate.getClass().getMethod("drawScreen",
                                        int.class, int.class, float.class);
                        m.invoke(delegate, mouseX, mouseY, partialTick);
                } catch (Throwable t) {
                        log("drawScreen", t);
                }
                long tookMs = (System.nanoTime() - t0) / 1_000_000L;
                if (tookMs > 1500L) {
                        if (slowFrameLogged++ < 5 || (slowFrameLogged % 50) == 0) {
                                com.legacybridge.Logger.warn("[gui] SLOW FRAME: drawScreen of "
                                                + delegate.getClass().getName() + " took " + tookMs
                                                + " ms (occurrence " + slowFrameLogged + ")");
                        }
                }
        }

        private int slowFrameLogged;

        @Override
        public void mouseClicked(int x, int y, int button) {
                lb$refreshInventoryOverlay();if(inventoryOverlay!=null&&inventoryOverlay.lb$clickOverlay(x,y,button))return;
                try {
                        invokeI("mouseClicked", x, y, button);
                } catch (Throwable t) {
                        log("mouseClicked", t);
                }
        }

        @Override
        public void mouseReleased(int x, int y, int button) {
                try {
                        invokeI("mouseMovedOrUp", x, y, button);
                } catch (Throwable t) {
                        log("mouseMovedOrUp", t);
                }
        }

        static boolean closesForKey(int key, boolean container, KeyBinding inventoryKey) {
                return key == Keyboard.KEY_ESCAPE || container && (key == Keyboard.KEY_BACK || inventoryKey.isKeyboardKey(key));
        }

        @Override
        public void keyPressed(char c, int key, int mx, int my) {
                if (closesForKey(key, delegate instanceof net.minecraft.src.GuiContainer, GameSettings.KEY_INVENTORY)) {
                        try {
                                this.mc.getClass().getMethod("displayScreen", Screen.class)
                                                .invoke(this.mc, (Object) null);
                        } catch (ReflectiveOperationException e) {
                                log("closeOnKey", e);
                        }
                        return;
                }
                try {
                        Method m = delegate.getClass().getMethod("keyTyped", char.class, int.class);
                        m.invoke(delegate, c, key);
                } catch (Throwable t) {
                        log("keyTyped", t);
                }
        }

        @Override
        public void tick() {
                try {
                        invoke("updateScreen");
                } catch (Throwable t) {
                        log("updateScreen", t);
                }
        }

                                                                                

                                                                                        
                                                                                
                                                                              
                                                                          
        public int lbGetTexture(String path) {
                if (path == null) path = "";
                int id = com.legacybridge.LegacyGuiBridge.freshTextureId(path);
                lastTexture = textureFor(id, path);
                return id;
        }

        private Texture textureFor(int id, String path) {
                Texture cached = textures.get(id);
                if (cached != null) return cached;
                if (path == null) return null;                                            
                Texture texture = null;
                if (failedLoads.add(path) && !path.isEmpty()) {
                        texture = loadTextureReflective(path);
                        if (texture != null) {
                                com.legacybridge.Logger.info("[gui] texture loaded: " + path
                                                + " -> " + texture.getClass().getSimpleName());
                        } else {
                                com.legacybridge.Logger.warn("[gui] texture not found (fallback): " + path);
                        }
                }
                if (texture == null) texture = fallbackTexture();
                if (texture != null) textures.put(id, texture);
                return texture;
        }

                                                                              
                                                                         
        private Texture fallbackTexture() {
                if (fallbackTexture != null) return fallbackTexture;
                try {
                        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                                        16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                        for (int y = 0; y < 16; y++) {
                                for (int x = 0; x < 16; x++) {
                                        boolean magenta = ((x >> 2) + (y >> 2)) % 2 == 0;
                                        img.setRGB(x, y, magenta ? 0xFFF800F8 : 0xFF000000);
                                }
                        }
                        Texture t = uploadOwnedTexture(img);
                        if (t != null) {
                                fallbackTexture = t;
                                return t;
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

                                                                              
                                                                                 
        public void lbBindTextureId(int id) {
                Texture texture = lbResolveTexture(id);
                if (texture != null) lastTexture = texture;
        }

                                                                                                          
        public Texture lbResolveTexture(int id) {
                Texture texture = textures.get(id);
                return texture != null ? texture : textureFor(id, com.legacybridge.LegacyGuiBridge.pathOfTexture(id));
        }

        public void lbDrawTexturedModalRect(int x, int y, int u, int v, int w, int h) {
                try {
                        this.zLevel = readDelegateZLevel();
                } catch (Throwable ignored) {
                }
                if (lastTexture != null) {
                        bindTextureReflective(lastTexture);
                }
                drawTexturedModalRect(x, y, u, v, w, h);
        }

        public void lbDrawString(String s, int x, int y, int color, boolean centered) {
                lbDrawString(s, x, y, color, centered, true);
        }

                                                                              
                                                                               
                                                                              
                                                          
        public void lbDrawString(String s, int x, int y, int color, boolean centered, boolean shadow) {
                if (centered) {
                        if (shadow) drawStringCenteredShadow(this.fontRenderer, s, x, y, color);
                        else drawStringCenteredNoShadow(this.fontRenderer, s, x, y, color);
                } else {
                        if (shadow) drawStringShadow(this.fontRenderer, s, x, y, color);
                        else drawStringNoShadow(this.fontRenderer, s, x, y, color);
                }
        }

        public void lbDrawDefaultBackground() {
                renderBackground();
        }

        public void lbDrawRect(int x, int y, int w, int h, int color) {
                drawRect(x, y, w, h, color);
        }

        public void lbDrawGradientRect(int x,int y,int right,int bottom,int topColor,int bottomColor){
                drawGradientRect(x,y,right,bottom,topColor,bottomColor);
        }

                                                                                 
                                                                                   
        public void lbDrawSlotHighlight(int x, int y) {
                try {
                        net.minecraft.client.render.Lighting.disable();
                } catch (Throwable ignored) {}
                try {
                        net.minecraft.client.render.renderer.GLRenderer
                                .disableState(net.minecraft.client.render.renderer.State.DEPTH_TEST);
                } catch (Throwable ignored) {}
                drawRect(x, y, x + 16, y + 16, 0x80FFFFFF);
                try {
                        net.minecraft.client.render.renderer.GLRenderer
                                .enableState(net.minecraft.client.render.renderer.State.DEPTH_TEST);
                } catch (Throwable ignored) {}
                try {
                        net.minecraft.client.render.Lighting.enableInventoryLight();
                } catch (Throwable ignored) {}
        }

        public int lbStringWidth(String s) {
                if (s == null) return 0;
                try {
                        if (charWidthMethod == null) {
                                charWidthMethod = this.fontRenderer.getClass().getMethod("charWidth", char.class);
                                charWidthMethod.setAccessible(true);
                        }
                        int sum = 0;
                        for (int i = 0; i < s.length(); i++) {
                                sum += ((Number) charWidthMethod.invoke(this.fontRenderer, s.charAt(i))).intValue();
                        }
                        return sum;
                } catch (Throwable t) {
                        return s.length() * 6;
                }
        }

                                                                                        
                                                                              
                                                                             
                                                                              
                                                                                
                                                                               
                                                                             
                                               
        public void lbDrawItemStack(Object btaStack, int x, int y) {
                try {
                        net.minecraft.core.item.ItemStack stack = (net.minecraft.core.item.ItemStack) btaStack;
                        Object model = net.minecraft.client.render.item.model.ItemModelDispatcher
                                        .getInstance().getDispatch(stack.getItem());
                        if (model == null) return;
                        try {
                                net.minecraft.client.render.Lighting.enableInventoryLight();
                        } catch (Throwable ignored) {
                        }
                        try {
                                net.minecraft.client.render.renderer.GLRenderer.setColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                        } catch (Throwable ignored) {
                        }
                        try {
                                model.getClass().getMethod("renderGui",
                                                net.minecraft.client.render.tessellator.TessellatorGeneral.class,
                                                net.minecraft.core.entity.Entity.class,
                                                net.minecraft.core.item.ItemStack.class,
                                                int.class, int.class, byte.class, float.class)
                                                .invoke(model,
                                                                net.minecraft.client.render.renderer.GLRenderer.getTessellator(),
                                                                null, stack, x, y,
                                                                net.minecraft.core.util.helper.LightIndexHelper
                                                                                .lightIndex2i(15, 15),
                                                                1.0f);
                                                                                         
                                Object tm = textureManager();
                                Object font = this.fontRenderer;
                                if (tm != null && font != null) {
                                        model.getClass().getMethod("renderItemOverlayIntoGUI",
                                                        net.minecraft.client.render.tessellator.TessellatorGeneral.class,
                                                        net.minecraft.client.render.font.FontRenderer.class,
                                                        net.minecraft.client.render.TextureManager.class,
                                                        net.minecraft.core.item.ItemStack.class,
                                                        int.class, int.class, String.class, float.class)
                                                        .invoke(model,
                                                                        net.minecraft.client.render.renderer.GLRenderer.getTessellator(),
                                                                        font, tm, stack, x, y,
                                                                        null, 1.0f);
                                }
                        } finally {
                                try {
                                        net.minecraft.client.render.Lighting.disable();
                                } catch (Throwable ignored) {
                                }
                        }
                } catch (Throwable t) {
                        if (LB_ITEM_DRAW_ERRORS.incrementAndGet() <= 5) {
                                com.legacybridge.Logger.warn("[gui] lbDrawItemStack failed: " + t);
                        }
                }
        }

                                                                                  
        public static final java.util.concurrent.atomic.AtomicLong LB_ITEM_DRAW_ERRORS =
                        new java.util.concurrent.atomic.AtomicLong();

                                                                                 

        private Texture loadTextureReflective(String path) {
                path = com.legacybridge.LegacyGuiBridge.textureResourcePath(path);
                                                                                 
                                                                                
                                                                                   
                                                              
                                                                           
                                           
                try {
                        String clean = path.startsWith("/") ? path.substring(1) : path;
                        ClassLoader modCl = delegate.getClass().getClassLoader();
                        java.io.InputStream in = modCl != null ? modCl.getResourceAsStream(clean) : null;
                        if (in == null) {
                                in = getClass().getResourceAsStream(path);
                        }
                        if (in != null) {
                                java.awt.image.BufferedImage img;
                                try (java.io.InputStream resource = in) {
                                        img = javax.imageio.ImageIO.read(resource);
                                }
                                if (img != null) {
                                        Texture t = uploadOwnedTexture(img);
                                        if (t == null) com.legacybridge.Logger.warn("[gui] GUI-local texture upload failed for " + path);
                                        return t;
                                }
                                com.legacybridge.Logger.warn("[gui] ImageIO.read null for " + path);
                        } else {
                                com.legacybridge.Logger.warn("[gui] resource not found via mod classloader: " + path + " cl=" + modCl);
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[gui] mod-resource load failed for " + path + ": " + t);
                }
                                                                                 
                                                                             
                                                                               
                try {
                        String clean = path.startsWith("/") ? path.substring(1) : path;
                        String mapped = mapVanillaGuiPath(clean);
                        if (mapped != null) {
                                java.lang.reflect.Method m = net.minecraft.client.render.TextureManager.class
                                                .getMethod("loadTexture", String.class);
                                Object tm = textureManager();
                                if (tm != null) {
                                        Texture t = (Texture) m.invoke(tm, mapped);
                                        if (t != null) return t;
                                }
                        }
                } catch (Throwable ignored) {
                }
                                                                                       
                try {
                        Object tm = textureManager();
                        if (tm instanceof net.minecraft.client.render.TextureManager && !path.isEmpty()) {
                                return ((net.minecraft.client.render.TextureManager) tm).loadTexture(path);
                        }
                } catch (RuntimeException | LinkageError ignored) {
                }
                return null;
        }

                                                                               
        private static String mapVanillaGuiPath(String clean) {
                if (!clean.startsWith("gui/")) return null;
                String name = clean.substring(4);
                String base = "/assets/minecraft/textures/gui/container/";
                if ("furnace.png".equals(name)) return base + "furnace.png";
                if ("container.png".equals(name)) return base + "container.png";
                if ("crafting.png".equals(name)) return base + "crafting.png";
                if ("inventory.png".equals(name)) return base + "inventory.png";
                if ("trap.png".equals(name)) return base + "dispenser.png";
                return null;
        }

        private Texture uploadOwnedTexture(java.awt.image.BufferedImage image) {
                try {
                                                                                             
                                                                                             
                                                                                             
                        Texture texture = new TextureBuffered(image, false, false, false);
                        ownedTextures.add(texture);
                        return texture;
                } catch (RuntimeException | LinkageError ignored) {
                        return null;
                }
        }

        private Object textureManager() {
                try {
                        java.lang.reflect.Field f = net.minecraft.client.Minecraft.class.getField("textureManager");
                        Object mc = this.mc;
                        if (mc == null) mc = RealMinecraftHolder.get();
                        return f.get(mc);
                } catch (Throwable t) {
                        return null;
                }
        }

        private void bindTextureReflective(Texture t) {
                                                                                
                                                                              
                                 
                try {
                        Object tm = textureManager();
                        if (tm != null) {
                                Method m = tm.getClass().getMethod("bindTexture", Texture.class);
                                m.invoke(tm, t);
                                return;
                        }
                } catch (Throwable ignored) {
                }
                try {
                    Method m = Texture.class.getMethod("bind");
                    m.invoke(t);
                } catch (Throwable ignored) {
                }
        }

        private float readDelegateZLevel() throws Exception {
                Class<?> cls = delegate.getClass();
                Field f;
                synchronized (Z_LEVEL_FIELDS) {
                        f = Z_LEVEL_FIELDS.get(cls);
                        if (f == null) {
                                f = cls.getField("zLevel");
                                Z_LEVEL_FIELDS.put(cls, f);
                        }
                }
                return f.getFloat(delegate);
        }

                                                                                      
        private net.minecraft.client.Minecraft shimMinecraft() {
                return RealMinecraftHolder.get();
        }

        private void invoke(String name) throws Exception {
                Method m = delegate.getClass().getMethod(name);
                m.invoke(delegate);
        }

        private void invokeI(String name, int a, int b, int c) throws Exception {
                Method m = delegate.getClass().getMethod(name, int.class, int.class, int.class);
                m.invoke(delegate, a, b, c);
        }

        private static final java.util.Set<String> LOGGED_FAILURES=java.util.concurrent.ConcurrentHashMap.newKeySet();
        private static void log(String what, Throwable t) {
                Throwable c = t;
                if (t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null) {
                        c = t.getCause();
                }
                if(LOGGED_FAILURES.add(what+":"+c)){System.out.println("[LegacyBridge][gui] " + what + " failed: " + c);c.printStackTrace();}
        }
}
