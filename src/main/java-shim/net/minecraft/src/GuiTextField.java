package net.minecraft.src;

   
                                                                           
                                                            
   
public class GuiTextField {
                                                                           
        public net.minecraft.client.render.font.FontRenderer fontRenderer;
                                          
        public GuiScreen parentGuiScreen;
                            
        public int xPos;
                            
        public int yPos;
                             
        public int width;
                              
        public int height;
                                             
        public String text = "";
                                       
        public int maxStringLength = 32;
                                     
        public int cursorCounter;
                                 
        public boolean isFocused;
                                 
        public boolean isEnabled = true;

                                                                                      
                                                                                                                                
        public GuiTextField(GuiScreen parent, net.minecraft.client.render.font.FontRenderer font, int x, int y, int w, int h, String defaultText) {
                this.parentGuiScreen = parent;
                this.fontRenderer = font;
                this.xPos = x;
                this.yPos = y;
                this.width = w;
                this.height = h;
                if (defaultText != null) this.text = defaultText;
        }

                                                  
        public String getText() {
                return this.text;
        }

                                                   
        public void setText(String s) {
                this.text = s != null ? s : "";
        }

                                     
        public void setFocused(boolean focused) {
                this.isFocused = focused;
        }

                                             
        public void setMaxStringLength(int len) {
                this.maxStringLength = len;
        }

                                           
        public void textboxKeyTyped(char c, int keyCode) {
                if (!isFocused || !isEnabled) return;
                if (keyCode==14 || c=='\b') {
                        if(!text.isEmpty())text=text.substring(0,text.length()-1);
                } else if (c>=32 && c!=127 && text.length()<maxStringLength) {
                        text+=c;
                }
        }

                                         
        public void mouseClicked(int mouseX, int mouseY, int button) {
                setFocused(mouseX >= this.xPos && mouseY >= this.yPos
                                && mouseX < this.xPos + this.width && mouseY < this.yPos + this.height);
        }

                                             
        public void updateCursorCounter() {
                this.cursorCounter++;
        }

                                     
        public void drawTextBox() {
                com.legacybridge.LegacyGuiBridge.drawRect(this.xPos - 1, this.yPos - 1,
                                this.xPos + this.width + 1, this.yPos + this.height + 1, 0xff000000);
                com.legacybridge.LegacyGuiBridge.drawString(this.text + (this.isFocused && (cursorCounter / 6) % 2 == 0 ? "_" : ""),
                                this.xPos + 4, this.yPos + (this.height - 8) / 2, 0xe0e0e0, false);
        }
}
