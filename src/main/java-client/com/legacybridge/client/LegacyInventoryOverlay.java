package com.legacybridge.client;

                                                                         
                                                                           
                                                                                   
public interface LegacyInventoryOverlay {
    void lb$initOverlay(int width,int height,int guiWidth,int guiHeight,boolean armorButtonOutside);
    void lb$renderOverlay(int mouseX,int mouseY,float partial);
    boolean lb$clickOverlay(int mouseX,int mouseY,int button);
}
