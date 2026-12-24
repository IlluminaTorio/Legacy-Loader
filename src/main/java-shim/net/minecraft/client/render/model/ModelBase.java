package net.minecraft.client.render.model;

   
                                                                         
  
                                                                          
                                                                             
                                                                 
                                                                             
                                                                        
                                                  
  
                                                          
                                              
                                                                          
                                                                
   
public class ModelBase {

                                                                    
    public float onGround;
    public boolean isRiding;

                                                                          
                                                                          
                                                           
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
    }

                                                                
    public void setupAnimation(float f1, float f2, float f3, float f4, float f5, float f6) {
    }

                                                      
    public void setLivingAnimations(net.minecraft.core.entity.Mob mob, float f1, float f2, float f3) {
    }

                                                                      
    public void onUnload() {
    }
}
