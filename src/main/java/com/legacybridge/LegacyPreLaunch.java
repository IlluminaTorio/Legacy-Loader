package com.legacybridge;

import com.legacybridge.bridge.LegacyBTA73Bridge;

   
                                                                           
                                                                            
                                                                
  
                                                                       
                                                                          
                                                                           
                                                                           
                                                                            
                                                                             
                                                                      
                                                                           
  
                                                                       
                                                                     
                                                                             
                                                                             
                                                                         
                                                                       
                                                                        
                                                                      
                    
  
                                                                         
                                                                        
                                                          
   
public class LegacyPreLaunch implements
                net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {

    @Override
    public void onPreLaunch() {
        try {
            LegacyBTA73Bridge.preLaunchHook();
        } catch (Throwable t) {
                                                         
            System.err.println("[LegacyBridge] preLaunch hook failed: " + t);
        }
        try {
                                                                            
                                                                             
                                                                          
                                                             
            com.legacybridge.bridge.BabricBridge.preLaunchSwap();
        } catch (Throwable t) {
            System.err.println("[LegacyBridge] babric preLaunch swap failed: " + t);
        }
        try {
                                                                                
                                                                         
                                                                       
                                                                            
                                                                           
            com.legacybridge.bridge.LegacyBTA73Bridge.softenNativeMixinConfigs();
        } catch (Throwable t) {
            System.err.println("[LegacyBridge] native mixin soften failed: " + t);
        }
    }
}
