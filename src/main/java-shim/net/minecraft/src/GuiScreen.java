package net.minecraft.src;

   
                                                                 
                                                                          
                                                                              
                                                                               
                                                                              
                                                                          
   
public class GuiScreen {
        public int width;
        public int height;
        public net.minecraft.client.Minecraft mc;
                                                                                                       
                                                                                    
                                                                         
                                                                                   
        public net.minecraft.client.render.font.FontRenderer fontRenderer;
        public float zLevel;
                                                                                
                                                                          
                             public int c;
                              public int d;
                                                  public java.util.List e = new java.util.ArrayList();
                                      public boolean f;
                                                                               
                                                                                 
        public Object a;
                                                                                                   
                                                                                              
                                                                                            
                                                                            
        public net.minecraft.client.render.font.FontRenderer g;
                                                                             
                                                                         
        public net.minecraft.client.Minecraft b;
                                                                                          
        public net.minecraft.src.GuiButton selectedButton;
                                                                                        
                                                                              
                                                                                     
        public Object tileEntity;

        public GuiScreen() {
        }

                                                                                       

        public void initGui() {
        }

        public void drawScreen(int mouseX, int mouseY, float partialTick) {
                for (Object widget : java.util.List.copyOf(controlList)) if (widget instanceof GuiButton button) button.drawButton(mc, mouseX, mouseY);
        }

        public void updateScreen() {
        }

        public void mouseClicked(int x, int y, int button) {
                if (button != 0) return;
                selectedButton=null;
                for (Object widget : java.util.List.copyOf(controlList)) if (widget instanceof GuiButton candidate && candidate.enabled2 && candidate.mousePressed(mc,x,y)) {
                        selectedButton=candidate;
                        actionPerformed(candidate);
                        return;
                }
        }

        public void mouseMovedOrUp(int x, int y, int which) {
                if(which==0 && selectedButton!=null){selectedButton.mouseReleased(x,y);selectedButton=null;}
        }

        public void keyTyped(char c, int keyCode) {
        }

        public void onGuiClosed() {
        }

        public boolean doesGuiPauseGame() {
                return true;
        }

        public void setWorldAndResolution(net.minecraft.client.Minecraft mc, int width, int height) {
                this.mc = mc;
                this.width = width;
                this.height = height;
                this.c = width;
                this.d = height;
                                                                                 
                                                                     
                try {
                    this.g = (net.minecraft.client.render.font.FontRenderer)
                            net.minecraft.client.Minecraft.class.getField("font").get(mc);
                } catch (Throwable ignored) {
                }
                this.b = mc;
                this.fontRenderer = this.g;
                setWorldAndResolutionHook();
        }

                                                                                    
        public void syncObfSize() {
                this.c = this.width;
                this.d = this.height;
        }

        void setWorldAndResolutionHook() {
        }

                                                                                           

        public void drawDefaultBackground() {
                com.legacybridge.LegacyGuiBridge.drawDefaultBackground(this);
        }

        public void drawBackground(int textureIndex) {
                drawDefaultBackground();
        }

        public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h) {
                com.legacybridge.LegacyGuiBridge.drawTexturedModalRect(this, x, y, u, v, w, h);
        }

                                                                          
                                                                              
        public void b(int x, int y, int u, int v, int w, int h) {
                drawTexturedModalRect(x, y, u, v, w, h);
        }

                                                                              
                                                                         
        public int getTexture(String path) {
                return com.legacybridge.LegacyGuiBridge.registerTexture(path);
        }

        public void bindTexture(int id) {
                com.legacybridge.LegacyGuiBridge.bindTextureId(id);
        }

        public void drawString(FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false, false);
        }

        public void drawStringWithShadow(FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false, true);
        }

        public void drawCenteredString(FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, true, false);
        }

                                                                              
                                                                           
        public void drawString(net.minecraft.client.render.font.FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false, false);
        }
        public void drawStringWithShadow(net.minecraft.client.render.font.FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, false, true);
        }
        public void drawCenteredString(net.minecraft.client.render.font.FontRenderer font, String text, int x, int y, int color) {
                com.legacybridge.LegacyGuiBridge.drawString(text, x, y, color, true, false);
        }

        public void drawRect(int x, int y, int w, int h, int color) {
                com.legacybridge.LegacyGuiBridge.drawRect(x, y, w, h, color);
        }

                                                                                           
        public void drawGradientRect(int x,int y,int right,int bottom,int topColor,int bottomColor){
                com.legacybridge.LegacyGuiBridge.drawGradientRect(x,y,right,bottom,topColor,bottomColor);
        }

                                                           
        public boolean isCtrlKeyDown() {
                return false;
        }

        public boolean isShiftKeyDown() {
                return false;
        }

                                                                                 
                                                                                    
                                                                         
        public void drawItemIntoGui(FontRenderer font, net.minecraft.src.ItemStack stack, int x, int y, int z, int slotX, int slotY) {
                if (stack != null && stack.toCore() != null) {
                        com.legacybridge.LegacyGuiBridge.drawItemStack(stack.toCore(), x, y);
                }
        }

        public void renderItemIntoGUI(FontRenderer font, net.minecraft.src.ItemStack stack, int x, int y) {
                if (stack != null && stack.toCore() != null) {
                        com.legacybridge.LegacyGuiBridge.drawItemStack(stack.toCore(), x, y);
                }
        }

        public void renderItemOverlayIntoGUI(FontRenderer font, net.minecraft.src.ItemStack stack, int x, int y) {
                                                                 
        }

                                                                     

                                                                                
        public java.util.List controlList = this.e;

                                             
        protected void actionPerformed(GuiButton button) {
        }

                                                              
        public void deleteWorld(boolean flag, int index) {
        }

                                                             
        public String getClipboardString() {
                return "";
        }

                                                                 
        public void handleMouseInput() {
        }

}
