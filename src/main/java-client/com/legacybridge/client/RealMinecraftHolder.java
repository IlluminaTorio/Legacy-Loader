package com.legacybridge.client;

   
                                                                              
                                                                                          
                                                                           
                                                                             
                                                                
   
public final class RealMinecraftHolder {

	private RealMinecraftHolder() {
	}

	private static net.minecraft.client.Minecraft real;

	public static net.minecraft.client.Minecraft get() {
		if (real == null) {
			try {
				real = (net.minecraft.client.Minecraft) Class.forName("net.minecraft.client.Minecraft")
						.getMethod("getMinecraft").invoke(null);
			} catch (Throwable ignored) {
			}
		}
		return real;
	}
}
