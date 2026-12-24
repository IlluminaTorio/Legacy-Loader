package com.legacybridge.client;

import net.minecraft.client.Minecraft;

                                                                            
                                                                             
                                                               
public final class LegacyMillenaireAmulets {
    private LegacyMillenaireAmulets(){}
    private static int height(){
        Minecraft mc=Minecraft.getMinecraft();
        return mc==null||mc.currentWorld==null?128:Math.max(1,mc.currentWorld.getHeightBlocks());
    }
    public static int oreCeiling(){return height()-1;}
    public static int elevationBand(int y){return Math.max(0,Math.min(15,(int)((long)y*16/height())));}
}
