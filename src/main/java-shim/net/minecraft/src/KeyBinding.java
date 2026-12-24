package net.minecraft.src;

   
                                                                       
                                                                        
                              
  
                                                                           
                                                                                     
                                                                      
                                                                         
   
public class KeyBinding {
        public String keyDescription;
        public int keyCode;
        public boolean repeat;

                                                                   
                                                                         
        public volatile boolean pressed;

                                                                         
                                                                               
        public int pressEvents;

        public KeyBinding(String name, int keyCode) {
                this.keyDescription = name;
                this.keyCode = keyCode;
        }

        public KeyBinding(String name, int keyCode, boolean repeat) {
                this(name, keyCode);
                this.repeat = repeat;
        }

                                                                          
        public boolean isPressed() {
                if (pressEvents > 0) {
                        pressEvents--;
                        return true;
                }
                return false;
        }

                                                                         
                                                                      
        public void setKeyBindState(boolean state) {
                this.pressed = state;
                if (state) this.pressEvents++;
        }
}
