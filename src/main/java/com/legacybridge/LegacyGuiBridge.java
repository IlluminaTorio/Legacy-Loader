package com.legacybridge;

   
                                                              
  
                                                                    
                                                                           
                                                                            
                                                                        
                                                                            
                                                                            
                              
   
public final class LegacyGuiBridge {

        private LegacyGuiBridge() {
        }

        private static final ThreadLocal<Object> ACTIVE = new ThreadLocal<Object>();
        private static final ThreadLocal<int[]> GUI_ORIGIN = new ThreadLocal<int[]>();
        private static final java.util.Map<String, Integer> TEXTURE_IDS =
                        new java.util.HashMap<String, Integer>();
        private static final java.util.Map<Integer, String> TEXTURE_PATHS =
                        new java.util.HashMap<Integer, String>();
        private static int nextTextureId = 1000;

                                                                             
                                                                     
        private static final boolean DEBUG_GUI =
                        Boolean.getBoolean("legacybridge.debug.gui");

                                                                                  

        public static void setActive(Object host) {
                ACTIVE.set(host);
        }

        public static void clearActive() {
                ACTIVE.remove();
                GUI_ORIGIN.remove();
        }

        public static void clearActive(Object closingHost) {
                if (ACTIVE.get() == closingHost) clearActive();
        }

                                                                                 
                                                                             
                                                                             
                                                                        
        public static void setGuiOrigin(int x, int y) {
                GUI_ORIGIN.set(new int[]{x, y});
        }

        private static int[] origin() {
                int[] o = GUI_ORIGIN.get();
                return o != null ? o : new int[]{0, 0};
        }

                                                                                 

                                                                            
        public static void displayGuiScreen(Object shimGui) {
                try {
                        if (shimGui == null) {
                                Object mc = clientMinecraft();
                                if (mc != null) {
                                        mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                                        .invoke(mc, (Object) null);
                                }
                                return;
                        }
                        if(shimGui instanceof net.minecraft.src.GuiScreen legacy&&com.legacybridge.client.LegacyInvTweaksViews.restore(net.minecraft.client.Minecraft.getMinecraft(),legacy))return;
                        openGui(null, null, (net.minecraft.src.GuiScreen) shimGui);
                } catch (Throwable t) {
                        Logger.warn("[gui] displayGuiScreen failed: " + t);
                }
        }

                                                                          
                                                                          
                                                                              
        public static void displayGuiScreen(net.minecraft.client.Minecraft mc, net.minecraft.src.GuiScreen shimGui) {
                displayGuiScreen(shimGui);
        }

                                                                             
                                                                             
                                                                          
        public static void displayGuiScreenForPlayer(net.minecraft.core.entity.player.Player player,
                                                     net.minecraft.src.GuiScreen gui) {
                if (gui == null) return;
                openGui(player, gui.tileEntity, gui);
        }

                                                                                             
        public static void openGui(net.minecraft.core.entity.player.Player player,
                                                           Object tileEntity, net.minecraft.src.GuiScreen screen) {
                if (screen == null) return;
                try {
                        Class<?> hostCls = Class.forName("com.legacybridge.client.LegacyGuiHost",
                                        true, LegacyGuiBridge.class.getClassLoader());
                        screen.tileEntity = tileEntity;
                        Object host = hostCls.getConstructor(Object.class).newInstance(screen);
                        Object mc = clientMinecraft();
                        if (mc == null) {
                                Logger.warn("[gui] no client Minecraft - cannot open GUI");
                                return;
                        }
                        mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                        .invoke(mc, host);
                } catch (Throwable t) {
                        Logger.warn("[gui] openGui failed: " + t);
                }
        }

        private static Object clientMinecraft() {
                try {
                        return Class.forName("net.minecraft.client.Minecraft")
                                        .getMethod("getMinecraft").invoke(null);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                      
        private static net.minecraft.src.GuiScreen GUI_STUB;

                                                                               
                                                                         
                                                                                
                                                          
        public static net.minecraft.src.GuiScreen getGuiStub(net.minecraft.client.Minecraft mc) {
                if (GUI_STUB == null) GUI_STUB = new net.minecraft.src.GuiScreen();
                return GUI_STUB;
        }

        private static final net.minecraft.src.RenderEngine LEGACY_RENDER_ENGINE=new net.minecraft.src.RenderEngine();
        public static net.minecraft.src.RenderEngine getRenderEngine() {
                return LEGACY_RENDER_ENGINE;
        }

                                                                               
                                                                             
        public static net.minecraft.src.RenderEngine getRenderEngine(net.minecraft.client.Minecraft mc) {
                return getRenderEngine();
        }

           
                                                                           
                                                                            
                                                                              
                                          
           
        public static net.minecraft.src.GuiScreen getCurrentScreen(net.minecraft.client.Minecraft mc) {
                if(mc==null)return null;
                Object screen=mc.currentScreen;
                if(screen instanceof com.legacybridge.client.LegacyGuiHost host
                    &&host.legacyDelegate() instanceof net.minecraft.src.GuiScreen legacy)return legacy;
                if(screen instanceof net.minecraft.src.GuiScreen legacy)return legacy;
                return null;
        }

                                                                       
                                                                          
        public static void restoreRecipeViewerParent(net.minecraft.src.GuiScreen parent){
                var mc=net.minecraft.client.Minecraft.getMinecraft();
                if(mc==null)return;
                if(com.legacybridge.client.LegacyInvTweaksViews.restore(mc,parent))return;
                if(mc.thePlayer!=null)mc.thePlayer.containerMenu=mc.thePlayer.inventoryMenu;
                setCurrentScreen(mc,parent);
        }

        public static void setCurrentScreen(net.minecraft.client.Minecraft mc,net.minecraft.src.GuiScreen gui){
                if(mc==null)return;
                if(gui==null){mc.displayScreen(null);return;}
                if(com.legacybridge.client.LegacyInvTweaksViews.restore(mc,gui))return;
                if(getCurrentScreen(mc)==gui)return;
                openGui(null,gui.tileEntity,gui);
        }

                                                                            
                                                               
        public static Object getItemRenderer() {
                return getGuiStub(null);
        }

                                                                                 

                                                                                    
                                                                                            
        public static int registerTexture(String path) {
                if(LegacyTextureProbe.active())return freshTextureId(path);
                Object host = ACTIVE.get();
                if (host != null) {
                        try {
                                Object r = host.getClass().getMethod("lbGetTexture", String.class).invoke(host, path);
                                return ((Number) r).intValue();
                        } catch (Throwable ignored) {
                        }
                }
                return freshTextureId(path);
        }

                                                                        
                                                               
        public static void bindTextureId(int id) {
                if(LegacyTextureProbe.captureBind(id))return;
                if(com.legacybridge.client.LegacyDynamicTextures.resolve(id)!=null){
                    com.legacybridge.gl.LegacyGL11.glBindTexture(3553,id);return;
                }
                Object host = ACTIVE.get();
                if (host == null) {
                        com.legacybridge.gl.LegacyGL11.glBindTexture(3553, id);
                        return;
                }
                try {
                        host.getClass().getMethod("lbBindTextureId", int.class).invoke(host, id);
                } catch (Throwable ignored) {
                }
        }

        public static synchronized int freshTextureId(String path) {
                if (path == null) path = "";
                Integer id = TEXTURE_IDS.get(path);
                if (id == null) {
                        id = nextTextureId++;
                        TEXTURE_IDS.put(path, id);
                        TEXTURE_PATHS.put(id, path);
                }
                return id;
        }

                                                                                  
        public static synchronized Integer textureIdOf(String path) {
                return TEXTURE_IDS.get(path == null ? "" : path);
        }

                                                                                
        public static String textureResourcePath(String path) {
                if (path == null) return null;
                while (path.startsWith("%blur%") || path.startsWith("%clamp%")) {
                        path = path.substring(path.startsWith("%blur%") ? 6 : 7);
                }
                return path;
        }

        public static synchronized String pathOfTexture(int id) {
                return TEXTURE_PATHS.get(id);
        }

           
                                                                             
                                                                          
                                                                              
                                                                         
                                                                       
           
        public static net.minecraft.client.render.texture.Texture resolveTexture(int id) {
                var dynamic=com.legacybridge.client.LegacyDynamicTextures.resolve(id);
                if(dynamic!=null)return dynamic;
                String path = pathOfTexture(id);
                if (path == null) return null;
                Object host = ACTIVE.get();
                if (host == null) return com.legacybridge.bridge.LegacyEntityBridge.resolveModTexture(path);
                try {
                        Object r = host.getClass().getMethod("lbResolveTexture", int.class).invoke(host, id);
                        return (net.minecraft.client.render.texture.Texture) r;
                } catch (Throwable ignored) {
                }
                return null;
        }

                                                                                 

        public static void drawTexturedModalRect(net.minecraft.src.GuiScreen gui,
                                                                                         int x, int y, int u, int v, int w, int h) {
                if (com.legacybridge.client.LegacyForgeHud.drawing()) {com.legacybridge.client.LegacyForgeHud.rect(gui,x,y,u,v,w,h);return;}
                Object host = ACTIVE.get();
                if (host == null) return;
                try {
                        host.getClass().getMethod("lbDrawTexturedModalRect",
                                        int.class, int.class, int.class, int.class, int.class, int.class)
                                        .invoke(host, x, y, u, v, w, h);
                } catch (Throwable ignored) {
                }
        }

                                                                             
                                                                                
                                                                               
        private static final String[] BETA_TEXT_COLORS={"000000","0000aa","00aa00","00aaaa","aa0000","aa00aa","ffaa00","aaaaaa","555555","5555ff","55ff55","55ffff","ff5555","ff55ff","ffff55","ffffff"};
        public static String legacyTextColors(String text){
                if(text==null||text.indexOf('\u00a7')<0)return text;
                StringBuilder out=new StringBuilder(text.length()+16);
                for(int i=0;i<text.length();i++){
                    char c=text.charAt(i);
                    if(c=='\u00a7'&&i+1<text.length()){
                        int code=Character.digit(text.charAt(i+1),16);
                        if(code>=0){out.append("\u00a7<").append(BETA_TEXT_COLORS[code]).append('>');i++;continue;}
                    }
                    out.append(c);
                }
                return out.toString();
        }

        public static void drawString(String text, int x, int y, int color, boolean centered) {
                drawString(text, x, y, color, centered, true);
        }

                                                                                          
        public static void drawString(String text, int x, int y, int color, boolean centered, boolean shadow) {
                Object host = ACTIVE.get();
                if (DEBUG_GUI) {
                        int[] o0 = origin();
                        Logger.info(String.format(
                                        "[gui-dbg] drawString \"%s\" in=(%d,%d) origin=(%d,%d) host=%s active=%b",
                                        text, x, y, o0[0], o0[1],
                                        host == null ? "null" : host.getClass().getSimpleName(), host != null));
                }
                if(text==null)return;
                if(host==null){
                    if(com.legacybridge.gl.LegacyGL11.activeEntityTess!=null){
                        var mc=net.minecraft.client.Minecraft.getMinecraft();
                        if(mc!=null&&mc.font!=null)drawWorldFont(mc.font,text,x,y,color,centered,shadow);
                    }
                    return;
                }
                                                                              
                                                                         
                                                                             
                                                                           
                                                                              
                                                                            
                                                                           
                                                                         
                                                          
                try {
                        host.getClass().getMethod("lbDrawString",
                                        String.class, int.class, int.class, int.class, boolean.class, boolean.class)
                                        .invoke(host, legacyTextColors(text), x, y, color, centered, shadow);
                } catch (Throwable ignored) {
                }
        }

                                                                                            
        private static void drawWorldFont(net.minecraft.client.render.font.FontRenderer font,String raw,int x,int y,int color,boolean centered,boolean shadow){
                String text=legacyTextColors(raw);
                if(text.isEmpty())return;
                if((color&0xfc000000)==0)color|=0xff000000;
                net.minecraft.client.render.renderer.GLRenderer.pushFrame();
                try{
                    int left=centered?x-font.stringWidth(text)/2:x;
                    var call=font.render((CharSequence)text,left,y).setColor(color);
                    if(shadow)call.setShadow();
                    call.call();
                }finally{net.minecraft.client.render.renderer.GLRenderer.popFrame();}
        }

        public static void drawDefaultBackground(net.minecraft.src.GuiScreen gui) {
                Object host = ACTIVE.get();
                if (host == null) return;
                try {
                        host.getClass().getMethod("lbDrawDefaultBackground").invoke(host);
                } catch (Throwable ignored) {
                }
        }

        public static void drawRect(int x, int y, int w, int h, int color) {
                Object host = ACTIVE.get();
                if (host == null) return;
                                                                            
                                                                               
                                                                           
                                                                              
                                                 
                try {
                        host.getClass().getMethod("lbDrawRect",
                                        int.class, int.class, int.class, int.class, int.class)
                                        .invoke(host, x, y, w, h, color);
                } catch (Throwable ignored) {
                }
        }

        public static void drawGradientRect(int x,int y,int right,int bottom,int topColor,int bottomColor){
                Object host=ACTIVE.get();
                if(host==null)return;
                try { host.getClass().getMethod("lbDrawGradientRect",int.class,int.class,int.class,int.class,int.class,int.class)
                    .invoke(host,x,y,right,bottom,topColor,bottomColor); }
                catch(ReflectiveOperationException e){Logger.warn("[gui] gradient draw failed: "+e);}
        }

                                                                   
        public static void drawSlotHighlight(int x, int y) {
                Object host = ACTIVE.get();
                if (host == null) return;
                try {
                        host.getClass().getMethod("lbDrawSlotHighlight",
                                        int.class, int.class).invoke(host, x, y);
                } catch (Throwable ignored) {
                }
        }

                                                                              
                                                                              
                                        
        public static void slotRenderSkipped(Object shimStack) {
                try {
                        Object id = shimStack.getClass().getField("itemID").get(shimStack);
                        String key = shimStack.getClass().getName() + "@" + id;
                        if (SKIPPED_LOGGED.add(key) && SKIPPED_LOGGED.size() < 40) {
                                com.legacybridge.Logger.warn("[gui] slot stack not renderable (no core mapping): "
                                                + shimStack.getClass().getSimpleName() + " id=" + id);
                        }
                } catch (Throwable ignored) {
                }
        }

        private static final java.util.Set<String> SKIPPED_LOGGED =
                        java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

                                                                              
        public static void drawButtonRect(int x, int y, int w, int h, int hoverState) {
                int top = hoverState == 2 ? 0xffffffa0 : 0xffefefef;
                int body = hoverState == 0 ? 0xff303030 : hoverState == 2 ? 0xff565670 : 0xff404040;
                                                                                              
                drawRect(x + 1, y + 1, x + w - 1, y + h - 1, body);
                drawRect(x, y, x + w - 1, y + 1, top);
                drawRect(x, y, x + 1, y + h - 1, top);
                drawRect(x + w - 1, y, x + w, y + h - 1, 0xff808080);
                drawRect(x, y + h - 1, x + w, y + h, 0xff808080);
        }

        public static int stringWidth(String text) {
                Object host = ACTIVE.get();
                if (text == null) return 0;
                if(host==null){
                    if(com.legacybridge.gl.LegacyGL11.activeEntityTess!=null){
                        var mc=net.minecraft.client.Minecraft.getMinecraft();
                        if(mc!=null&&mc.font!=null)return mc.font.stringWidth((CharSequence)legacyTextColors(text));
                    }
                    return text.length()*6;
                }
                try {
                        Object r = host.getClass().getMethod("lbStringWidth", String.class).invoke(host, legacyTextColors(text));
                        return ((Number) r).intValue();
                } catch (Throwable ignored) {
                        return text.length() * 6;
                }
        }

                                                                                   
                                                                                  
                                                                                   
                                           

                                                                              
                                                                           
                                
        public static void fontDrawString(net.minecraft.client.render.font.FontRenderer font, String s, int x, int y, int color) {
                if(com.legacybridge.client.LegacyAetherHud.drawing()&&s!=null){font.render((CharSequence)legacyTextColors(s),x,y+com.legacybridge.client.LegacyAetherHud.bossYOffset()).setZ(-90.0).setShadow().setColor(color).call();return;}
                drawString(s, x, y, color, false, true);
        }

                                                                        
                                                                           
                                                                           
        public static void fontDrawStringShadow(net.minecraft.client.render.font.FontRenderer font, String s, int x, int y, int color) {
                drawString(s, x, y, color, false, false);
        }

                                                                          
        public static void fontDrawStringFlag(net.minecraft.client.render.font.FontRenderer font, String s, int x, int y, int color, boolean shadow) {
                drawString(s, x, y, color, false, shadow);
        }

                                                                                   
        public static void fontDrawString4(net.minecraft.client.render.font.FontRenderer font, String s, int x, int y, int color, int flag) {
                drawString(s, x, y, color, false, flag != 0);
        }

                                                             
        public static int fontGetStringWidth(net.minecraft.client.render.font.FontRenderer font, String s) {
                if(com.legacybridge.client.LegacyAetherHud.drawing()&&s!=null)return font.stringWidth((CharSequence)legacyTextColors(s));
                return stringWidth(s);
        }

                                                                
        public static int fontSplitWidth(net.minecraft.client.render.font.FontRenderer font, String s, int wrap) {
                return stringWidth(s);
        }

                                                                                 

                                                                              
        public static void drawItemStack(Object btaStack, int x, int y) {
                if (com.legacybridge.client.LegacyAetherHud.drawingBoss() && btaStack instanceof net.minecraft.core.item.ItemStack t) {com.legacybridge.client.LegacyAetherHud.bossStack(t,x,y);return;}
                if (com.legacybridge.client.LegacyForgeHud.drawing() && btaStack instanceof net.minecraft.core.item.ItemStack s) {com.legacybridge.client.LegacyForgeHud.stack(s,x,y);return;}
                Object host = ACTIVE.get();
                if (host == null || btaStack == null) return;
                try {
                        host.getClass().getMethod("lbDrawItemStack",
                                        Object.class, int.class, int.class).invoke(host, btaStack, x, y);
                } catch (Throwable ignored) {
                }
        }

                                                         
        public static int mouseWheel() {
                return 0;
        }

                                                                       
        public static void openContainerGui(net.minecraft.core.entity.player.Player player, Object container) {
                try {
                        player.getClass().getMethod("displayContainerScreen",
                                        Class.forName("net.minecraft.core.player.inventory.container.Container"))
                                        .invoke(player, container);
                } catch (Throwable t) {
                        com.legacybridge.Logger.debug("[gui] openContainerGui: " + t);
                }
        }

                                                                       
        public static void displayGUIChest(net.minecraft.core.entity.player.Player player,
                        net.minecraft.src.IInventory inventory) {
                try {
                        if (inventory instanceof net.minecraft.core.player.inventory.container.Container) {
                                openContainerGui(player, inventory);
                                return;
                        }
                                                                                   
                                                                                   
                                                                                 
                                                                          
                        if (inventory != null && inventory.getSizeInventory() > 0) {
                                openContainerGui(player, new com.legacybridge.bridge.LegacyChestContainer(
                                                (net.minecraft.src.IInventory) inventory));
                                com.legacybridge.Logger.debug("[gui] displayGUIChest: opened LegacyChestContainer for "
                                                + inventory.getClass().getName());
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.debug("[gui] displayGUIChest: " + t);
                }
        }

                                                                               
        public static void onCraftGuiOpened(Object container, Object craftingListener) {
                                                                       
        }

                                                                                     
        public static void onCraftGuiOpened(net.minecraft.src.Container container,
                        net.minecraft.src.ICrafting craftingListener) {
                                                                       
        }
}