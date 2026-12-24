package net.minecraft.src;

   
                                                                              
                                                                             
                                                                    
   
public class GuiButton {
                             
        public int width;
                              
        public int height;
                                 
        public int xPosition;
                                 
        public int yPosition;
                                                      
        public String displayString;
                          
        public int id;
                               
        public boolean enabled = true;
                                                              
        public boolean enabled2 = true;

                                                                   
        public GuiButton(int id, int x, int y, String label) {
                this(id, x, y, 200, 20, label);
        }

                                                                                 
        public GuiButton(int id, int x, int y, int w, int h, String label) {
                this.id = id;
                this.xPosition = x;
                this.yPosition = y;
                this.width = w;
                this.height = h;
                this.displayString = label;
        }

                                                                         
        public int getHoverState(boolean mouseOver) {
                if (!this.enabled) return 0;
                return mouseOver ? 2 : 1;
        }

                                                                      
        public void drawButton(net.minecraft.client.Minecraft mc, int mouseX, int mouseY) {
                if (!this.enabled2) return;
                boolean hover = mouseX >= this.xPosition && mouseY >= this.yPosition
                                && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
                com.legacybridge.LegacyGuiBridge.drawButtonRect(this.xPosition, this.yPosition,
                                this.width, this.height, getHoverState(hover));
                if (this.displayString != null) {
                        com.legacybridge.LegacyGuiBridge.drawString(this.displayString,
                                        this.xPosition + this.width / 2,
                                        this.yPosition + (this.height - 8) / 2, hover ? 0xffffa0 : 0xe0e0e0, true);
                }
        }

                                                                        
        public boolean mousePressed(net.minecraft.client.Minecraft mc, int mouseX, int mouseY) {
                return this.enabled && mouseX >= this.xPosition && mouseY >= this.yPosition
                                && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
        }

                                         
        public void mouseReleased(int mouseX, int mouseY) {
        }

                                                                        
        public void mouseDragged(net.minecraft.client.Minecraft mc, int mouseX, int mouseY) {
        }
                                                                           
        public void drawString(net.minecraft.client.render.font.FontRenderer font,String text,int x,int y,int color){
                com.legacybridge.LegacyGuiBridge.drawString(text,x,y,color,false,false);
        }
        public void drawCenteredString(net.minecraft.client.render.font.FontRenderer font,String text,int x,int y,int color){
                com.legacybridge.LegacyGuiBridge.drawString(text,x,y,color,true,false);
        }
        public void drawRect(int x,int y,int right,int bottom,int color){
                com.legacybridge.LegacyGuiBridge.drawRect(x,y,right,bottom,color);
        }
        public void drawTexturedModalRect(int x,int y,int u,int v,int w,int h){
                com.legacybridge.LegacyGuiBridge.drawTexturedModalRect(null,x,y,u,v,w,h);
        }
}
