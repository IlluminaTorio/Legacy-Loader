package net.minecraft.src;

   
                                                                          
                                                                     
                                                                               
   
public class GameSettings {
                                   
        public float musicVolume = 1.0F;
                                   
        public float soundVolume = 1.0F;
                                        
        public float mouseSensitivity = 0.5F;
                                   
        public boolean invertMouse;
                                      
        public int renderDistance = 2;
                                   
        public boolean viewBobbing = true;
                                
        public boolean anaglyph;
                                      
        public boolean advancedOpengl;
                                      
        public int limitFramerate;
                                     
        public boolean fancyGraphics = true;
                                        
        public boolean ambientOcclusion;
                                             
        public String skin = "Default";
                                      
        public KeyBinding keyBindForward = new KeyBinding("key.forward", 17);
        public KeyBinding keyBindLeft = new KeyBinding("key.left", 30);
        public KeyBinding keyBindBack = new KeyBinding("key.back", 31);
        public KeyBinding keyBindRight = new KeyBinding("key.right", 32);
        public KeyBinding keyBindJump = new KeyBinding("key.jump", 57);
        public KeyBinding keyBindInventory = new KeyBinding("key.inventory", 23);
        public KeyBinding keyBindDrop = new KeyBinding("key.drop", 16);
        public KeyBinding keyBindChat = new KeyBinding("key.chat", 20);
        public KeyBinding keyBindToggleFog = new KeyBinding("key.toggleFog", 33);
        public KeyBinding keyBindSneak = new KeyBinding("key.sneak", 42);
                                       
        public KeyBinding[] keyBindings = {
                        keyBindForward, keyBindLeft, keyBindBack, keyBindRight, keyBindJump,
                        keyBindInventory, keyBindDrop, keyBindChat, keyBindToggleFog, keyBindSneak };
                                       
        public boolean thirdPersonView;
                                     
        public boolean showDebugInfo;
                                                   
        public String lastServer = "";
                              
        public boolean noclip;
                                    
        public boolean smoothCamera;
                                      
        public boolean debugCamEnable;
                                  
        public float noclipRate = 1.0F;
                                    
        public float debugCamRate = 1.0F;
                                
        public int guiScale = 2;
                                  
        public int difficulty = 2;
                               
        public boolean hideGUI;
                                                         
        @SuppressWarnings("unused")
        private java.io.File optionsFile;

        public GameSettings() {
        }

                                                        
        public GameSettings(net.minecraft.client.Minecraft mc, java.io.File optionsFile) {
                this.optionsFile = optionsFile;
        }

                                     
        public void loadOptions() {
        }

                                     
        public void saveOptions() {
        }

                                                                    
        public String getKeyBindingDescription(int index) {
                KeyBinding[] arr = this.keyBindings;
                if (index >= 0 && index < arr.length && arr[index] != null) {
                        return arr[index].keyDescription;
                }
                return "";
        }

                                         
        public void setKeyBinding(int index, int keyCode) {
                KeyBinding[] arr = this.keyBindings;
                if (index >= 0 && index < arr.length && arr[index] != null) {
                        arr[index].keyCode = keyCode;
                }
        }

                                                                  
        public String getOptionDisplayString(int option) {
                return "";
        }

                                                                                
    public boolean Debug_TWG;
    public boolean TWGStatus;
    public KeyBinding ofKeyBindZoom;
    public boolean use74sFarViewMod;
}
