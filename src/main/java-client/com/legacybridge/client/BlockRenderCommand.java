package com.legacybridge.client;

import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

   
                                                                          
                                                                           
                                                    
  
                                              
                                                                            
                                                                           
                                 
                                                                          
                                                                            
                                                                                
                                                                        
                                                                       
                                                                            
                                                                            
                                         
                                                                          
   
public final class BlockRenderCommand {
    private static final int SIZE = 128;

    private BlockRenderCommand() {
    }

       
                                                                               
                                                                             
                                                                           
                                                                             
                                                                      
                                                                              
                                                                         
                                                                        
                                                                  
                                                                      
                                                                          
                                                                           
                                                                         
                                                                      
       
    public static void registerCommand() {
        try {
            Class<?> cm = Class.forName("net.minecraft.core.net.command.CommandManager");
            Class<?> registryIface = Class.forName("net.minecraft.core.net.command.CommandManager$CommandRegistry");
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                            BlockRenderCommand.class.getClassLoader(),
                            new Class<?>[]{registryIface},
                            new java.lang.reflect.InvocationHandler() {
                                public Object invoke(Object p, java.lang.reflect.Method m, Object[] a) {
                                    if (m.getName().equals("register") && a != null && a.length == 1) {
                                        registerOnDispatcher(a[0]);
                                    }
                                    return null;
                                }
                            });
                                                                              
                                                                              
                                                                                       
            cm.getMethod("registerCommand", registryIface).invoke(null, proxy);
            Logger.info("[blockrender] registered via CommandManager.registerCommand hook "
                            + "(in-game list + Tab completion, every future dispatcher)");
                                                                               
                                                                            
            try {
                Object existing = cm.getMethod("getDispatcher").invoke(null);
                if (existing != null) registerOnDispatcher(existing);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Logger.warn("[blockrender] brigadier registration failed: " + t);
        }
    }

                                                                     
    private static void registerOnDispatcher(Object dispatcher) {
        try {
            Class<?> dispatcherCls = Class.forName("com.mojang.brigadier.CommandDispatcher");
            Object root = dispatcherCls.getMethod("getRoot").invoke(dispatcher);
            Class<?> nodeCls = Class.forName("com.mojang.brigadier.tree.CommandNode");
            for (java.lang.reflect.Method gm : root.getClass().getMethods()) {
                if (!gm.getName().equals("getChild") || gm.getParameterCount() != 1
                                || gm.getParameterTypes()[0] != String.class) continue;
                Object existing = gm.invoke(root, "blockrender");
                if (existing != null) return;                              
                break;
            }
            Class<?> builderCls = Class.forName("com.mojang.brigadier.builder.LiteralArgumentBuilder");
            Class<?> abstractBuilder = Class.forName("com.mojang.brigadier.builder.ArgumentBuilder");
            Object builder = builderCls.getMethod("literal", String.class).invoke(null, "blockrender");
                                                                              
                                                                              
            Object executes = java.lang.reflect.Proxy.newProxyInstance(
                            BlockRenderCommand.class.getClassLoader(),
                            new Class<?>[]{Class.forName("com.mojang.brigadier.Command")},
                            new java.lang.reflect.InvocationHandler() {
                                public Object invoke(Object p, java.lang.reflect.Method m, Object[] a) {
                                    return Integer.valueOf(1);
                                }
                            });
            abstractBuilder.getMethod("executes", Class.forName("com.mojang.brigadier.Command"))
                            .invoke(builder, executes);
            Object node = abstractBuilder.getMethod("build").invoke(builder);
            dispatcherCls.getMethod("register", Class.forName("com.mojang.brigadier.tree.CommandNode"))
                            .invoke(dispatcher, node);
            Logger.info("[blockrender] node added to dispatcher " + dispatcher);
        } catch (Throwable t) {
            Logger.warn("[blockrender] dispatcher node registration failed: " + t);
        }
    }

                                                                          
    public static boolean tryHandle(String msg, Object player) {
        if (msg == null) return false;
        String t = msg.trim();
        if (!t.equalsIgnoreCase("/blockrender") && !t.toLowerCase().startsWith("/blockrender ")) return false;
        try {
            Object stack = heldStack(player);
            if (stack == null) {
                Logger.info("[blockrender] no block held - hold a block item and retry");
                chatFeedback(player, "Hold a block in your hand and run /blockrender again.");
                return true;
            }
            String name = stackName(stack);
            File out = render(stack, name);
            if (out != null) {
                Logger.info("[blockrender] written " + out.getPath() + " (" + name + ")");
                chatFeedback(player, "Block render saved to block_render/" + out.getName());
            } else {
                Logger.warn("[blockrender] render failed for " + name + " (see log above)");
                chatFeedback(player, "Block render failed for " + name + " - check the log.");
            }
        } catch (Throwable ex) {
            Logger.warn("[blockrender] failed: " + ex);
        }
        return true;
    }

                                                                         
    private static Object heldStack(Object player) {
        try {
            Object stack = player.getClass().getMethod("getCurrentEquippedItem").invoke(player);
            return stack == null ? null : stack;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String stackName(Object stack) {
        try {
            Object item = stack.getClass().getMethod("getItem").invoke(stack);
            Object md = stack.getClass().getMethod("getMetadata").invoke(stack);
            String ns = "item";
            for (String m : new String[]{"namespaceId", "namespaceID", "getNamespaceID"}) {
                try {
                    ns = String.valueOf(item.getClass().getMethod(m).invoke(item));
                    if (ns != null && !ns.equals("null")) break;
                } catch (Throwable ignored) {
                }
            }
            if (ns.equals("item")) {
                                                            
                try {
                    Object b = item.getClass().getMethod("getBlock").invoke(item);
                    ns = String.valueOf(b.getClass().getMethod("namespaceId").invoke(b));
                } catch (Throwable ignored) {
                }
            }
            return ns + "_" + md;
        } catch (Throwable t) {
            return "block";
        }
    }

                                                                                      
    private static Object heldBlock(Object player) {
        try {
            Object stack = player.getClass().getMethod("getCurrentEquippedItem").invoke(player);
            if (stack == null) return null;
            Object item = stack.getClass().getMethod("getItem").invoke(stack);
            Object block = null;
            try {
                block = item.getClass().getMethod("getBlock").invoke(item);
            } catch (Throwable ignored) {
            }
            if (block == null) {
                try {
                    block = item.getClass().getField("block").get(item);
                } catch (Throwable ignored) {
                }
            }
            if (block == null && item instanceof net.minecraft.src.ItemBlock) {
                try {
                    int legacyId = ((net.minecraft.src.ItemBlock) item).blockLegacyId;
                    Object handle = com.legacybridge.LegacyIdMap.blockHandleById(legacyId);
                    Object bta = null;
                    if (handle != null) {
                        try {
                            bta = handle.getClass().getMethod("getBlock").invoke(handle);
                        } catch (Throwable ignored) {
                        }
                    }
                    if (bta == null && handle instanceof net.minecraft.core.block.Block) {
                        bta = handle;
                    }
                    block = bta;
                } catch (Throwable ignored) {
                }
            }
            return block instanceof net.minecraft.core.block.Block ? block : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String blockName(Object block) {
        try {
            Object nsid = block.getClass().getMethod("namespaceId").invoke(block);
            return String.valueOf(nsid);
        } catch (Throwable t) {
            return block.getClass().getSimpleName();
        }
    }

                                                                          
    private static void chatFeedback(Object player, String text) {
        try {
                                                                               
            try {
                Class<?> tf = Class.forName("net.minecraft.core.net.command.TextFormatting");
                Object fmt = null;
                for (java.lang.reflect.Field f : tf.getFields()) {
                    if (f.getType() == tf && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                        fmt = f.get(null);
                        break;
                    }
                }
                Class<?> base = Class.forName("net.minecraft.core.net.command.TextFormatting$Base");
                if (fmt != null && base.isInstance(fmt)) {
                    player.getClass().getMethod("sendMessage", boolean.class, base, String.class)
                                    .invoke(player, Boolean.FALSE, fmt, text);
                    return;
                }
            } catch (Throwable ignored) {
            }
                                                     
            try {
                Object mc = Class.forName("net.minecraft.client.Minecraft")
                                .getMethod("getInstance").invoke(null);
                Object gui = mc.getClass().getField("gui").get(mc);
                for (Method m : gui.getClass().getMethods()) {
                    if (m.getName().equals("addChatMessage") && m.getParameterCount() == 1
                                    && m.getParameterTypes()[0] == String.class) {
                        m.invoke(gui, text);
                        return;
                    }
                }
            } catch (Throwable ignored) {
            }
            Logger.info("[blockrender] " + text);
        } catch (Throwable t) {
            Logger.info("[blockrender] " + text);
        }
    }

       
                                                                               
                                                                          
                                                                              
                                                                      
                                                                              
                                                                             
                                                                            
                                                                      
                                                                   
       
    private static File render(Object stack, String name) {
        try {
            Class<?> renderer = Class.forName("net.minecraft.client.render.renderer.GLRenderer");
            Class<?> m4f = Class.forName("org.joml.Matrix4f");
            Class<?> m4fc = Class.forName("org.joml.Matrix4fc");
            Class<?> lighting = Class.forName("net.minecraft.client.render.Lighting");
            Class<?> stateCls = Class.forName("net.minecraft.client.render.renderer.State");
            Class<?> itemDispatcher = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher");
            Class<?> tessCls = Class.forName("net.minecraft.client.render.tessellator.TessellatorGeneral");
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Class<?> lih = Class.forName("net.minecraft.core.util.helper.LightIndexHelper");

            org.lwjgl.opengl.GL11.glViewport(0, 0, SIZE, SIZE);
            renderer.getMethod("pushFrame").invoke(null);
            try {
                                                                   
                Object proj = renderer.getMethod("projectionM4f").invoke(null);
                Object ident = m4f.getConstructor().newInstance();
                m4f.getMethod("identity").invoke(ident);
                Object orthoM = m4f.getMethod("ortho", float.class, float.class, float.class, float.class,
                                float.class, float.class, boolean.class)
                                .invoke(m4f.getConstructor().newInstance(), 0f, 16f, 16f, 0f, 1000f, 3000f, true);
                proj.getClass().getMethod("set", m4fc).invoke(proj, orthoM);
                                                                             
                Object view = renderer.getMethod("viewM4f").invoke(null);
                view.getClass().getMethod("set", m4fc).invoke(view, ident);
                view.getClass().getMethod("translate", float.class, float.class, float.class)
                                .invoke(view, 0f, 0f, -2000f);
                                  
                Object modelM = renderer.getMethod("modelM4f").invoke(null);
                modelM.getClass().getMethod("set", m4fc).invoke(modelM, ident);

                org.lwjgl.opengl.GL11.glClearColor(0f, 0f, 0f, 0f);
                org.lwjgl.opengl.GL11.glClear(org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT
                        | org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT);
                lighting.getMethod("enableInventoryLight").invoke(null);
                renderer.getMethod("setColor4f", float.class, float.class, float.class, float.class)
                                .invoke(null, 1f, 1f, 1f, 1f);
                Object depth = stateCls.getField("DEPTH_TEST").get(null);
                renderer.getMethod("enableState", stateCls).invoke(null, depth);
                try {
                    Object item = stack.getClass().getMethod("getItem").invoke(stack);
                    Object model = itemDispatcher.getMethod("getInstance").invoke(null);
                    Object im = model.getClass().getMethod("getDispatch", Object.class).invoke(model, item);
                    if (im == null) {
                        Logger.warn("[blockrender] no ItemModel dispatched for " + item.getClass().getName());
                        return null;
                    }
                    Object tess = renderer.getMethod("getTessellator").invoke(null);
                    int lightI = ((Number) lih.getMethod("lightIndex2i", int.class, int.class)
                                    .invoke(null, 15, 15)).intValue();
                    byte light = (byte) lightI;
                    im.getClass().getMethod("renderGui", tessCls,
                                    Class.forName("net.minecraft.core.entity.Entity"), stackCls,
                                    int.class, int.class, byte.class, float.class)
                                    .invoke(im, tess, null, stack, 0, 0, light, 1.0f);
                } finally {
                    renderer.getMethod("disableState", stateCls).invoke(null, depth);
                    lighting.getMethod("disable").invoke(null);
                }
            } finally {
                renderer.getMethod("popFrame").invoke(null);
            }

                                             
            ByteBuffer buf = ByteBuffer.allocateDirect(SIZE * SIZE * 4).order(ByteOrder.nativeOrder());
            org.lwjgl.opengl.GL11.glReadPixels(0, 0, SIZE, SIZE,
                    org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, buf);
            buf.rewind();
            BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            boolean any = false;
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int r = buf.get() & 0xFF;
                    int g = buf.get() & 0xFF;
                    int b = buf.get() & 0xFF;
                    int a = buf.get() & 0xFF;
                    if (a != 0) any = true;
                    img.setRGB(x, SIZE - 1 - y, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
            if (!any) return null;

                                                                          
                                                           
            File dir = new File(FabricPaths.gameDir().toFile(), "block_render");
            dir.mkdirs();
            String safe = name.replaceAll("[^A-Za-z0-9_.-]", "_");
            File out = new File(dir, safe + ".png");
            javax.imageio.ImageIO.write(img, "png", out);
            return out;
        } catch (Throwable t) {
            Logger.warn("[blockrender] render failed: " + t);
            return null;
        }
    }

                                             
    private static int[] createFbo() {
        try {
            int fbo = org.lwjgl.opengl.GL30.glGenFramebuffers();
            int colorTex = org.lwjgl.opengl.GL11.glGenTextures();
            int depthRbo = org.lwjgl.opengl.GL30.glGenRenderbuffers();
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, colorTex);
            org.lwjgl.opengl.GL11.glTexImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                            org.lwjgl.opengl.GL11.GL_RGBA8, SIZE, SIZE, 0,
                            org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,
                            (java.nio.ByteBuffer) null);
            org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_NEAREST);
            org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_NEAREST);
            org.lwjgl.opengl.GL30.glBindRenderbuffer(org.lwjgl.opengl.GL30.GL_RENDERBUFFER, depthRbo);
            org.lwjgl.opengl.GL30.glRenderbufferStorage(org.lwjgl.opengl.GL30.GL_RENDERBUFFER,
                            org.lwjgl.opengl.GL30.GL_DEPTH_COMPONENT24, SIZE, SIZE);
            org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, fbo);
            org.lwjgl.opengl.GL30.glFramebufferTexture2D(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER,
                            org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0, org.lwjgl.opengl.GL11.GL_TEXTURE_2D, colorTex, 0);
            org.lwjgl.opengl.GL30.glFramebufferRenderbuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER,
                            org.lwjgl.opengl.GL30.GL_DEPTH_ATTACHMENT, org.lwjgl.opengl.GL30.GL_RENDERBUFFER, depthRbo);
            org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, 0);
            return new int[]{fbo, colorTex, depthRbo};
        } catch (Throwable t) {
            Logger.warn("[blockrender] FBO creation failed: " + t);
            return null;
        }
    }

    private static void destroyFbo(int[] fbo) {
        try {
            org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, 0);
            org.lwjgl.opengl.GL30.glDeleteFramebuffers(fbo[0]);
            org.lwjgl.opengl.GL11.glDeleteTextures(fbo[1]);
            org.lwjgl.opengl.GL30.glDeleteRenderbuffers(fbo[2]);
        } catch (Throwable ignored) {
        }
    }
}
