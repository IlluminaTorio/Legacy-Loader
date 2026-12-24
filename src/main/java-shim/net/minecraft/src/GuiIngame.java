package net.minecraft.src;

   
                                                                       
                                                                            
                                                                        
   
public class GuiIngame extends GuiScreen {
                                            
        public float damageGuiPartialTime;

                                               
        public GuiIngame(net.minecraft.client.Minecraft mc) {
                this.mc = mc;
                this.b = mc;
        }

                                                          
        public void addChatMessage(String message) {
                com.legacybridge.BridgeRuntime.shimAddChatMessage(message);
        }

                                           
        public void clearChatMessages() {
        }

                                                                                       
        public void renderGameOverlay(float partialTick, boolean hasScreen, int mouseX, int mouseY) {
        }

                                    
        public void updateTick() {
        }

                                                                                      
        public void func_175162_h(String message) {
                addChatMessage(message);
        }
}
