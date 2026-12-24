package com.legacybridge.bridge;

   
                                                                     
  
                                                                              
                                                                         
                                                                           
                                                                             
                                                                            
                                                                    
  
                                                                          
                                                                         
                                                                             
   
public final class LegacyChunkSaveGuard {

	private static final java.util.Set<String> REPORTED =
		java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
	private static long suppressed;

	private LegacyChunkSaveGuard() {
	}

	                                                                           
	public static void teWriteFailed(Throwable t, Object te, Object tag) {
		String cls = te == null ? "?" : te.getClass().getName();
		if (REPORTED.add(cls)) {
			com.legacybridge.Logger.warn("[chunksave] " + cls
				+ ".writeToNBT failed (" + t
				+ ") - saving minimal TE tag (further failures for this class are logged every 100)");
		} else if (++suppressed % 100 == 0) {
			com.legacybridge.Logger.warn("[chunksave] " + cls
				+ " writeNBT failure suppressed x" + suppressed);
		}
		                                                                      
		                                                                     
		try {
			Class<?> tagCls = tag.getClass();
			tagCls.getMethod("putInt", String.class, int.class);
			java.lang.reflect.Field pos = null;
			for (java.lang.reflect.Field f : te.getClass().getFields()) {
				if (f.getName().equals("tilePos")) { pos = f; break; }
			}
			if (pos == null) return;
			Object tilePos = pos.get(te);
			int x = ((Number) tilePos.getClass().getField("x").get(tilePos)).intValue();
			int y = ((Number) tilePos.getClass().getField("y").get(tilePos)).intValue();
			int z = ((Number) tilePos.getClass().getField("z").get(tilePos)).intValue();
			                                                                  
			                                                         
			java.lang.reflect.Method hasKey = tagCls.getMethod("containsKey", String.class);
			java.lang.reflect.Method putInt = tagCls.getMethod("putInt", String.class, int.class);
			if (!(Boolean) hasKey.invoke(tag, "x")) {
				putInt.invoke(tag, "x", x);
				putInt.invoke(tag, "y", y);
				putInt.invoke(tag, "z", z);
				                                                         
				                                                          
				Class<?> disp = Class.forName("net.minecraft.core.block.entity.TileEntityDispatcher");
				Object nsid = disp.getMethod("getIDFromClass", Class.class).invoke(null, te.getClass());
				if (nsid != null) {
					tagCls.getMethod("putString", String.class, String.class)
						.invoke(tag, "id", String.valueOf(nsid));
				}
			}
		} catch (Throwable ignored) {
			                                                             
			                            
		}
	}
}
