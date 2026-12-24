package com.legacybridge.bridge;

   
                                                                    
                                                                    
  
                                                                          
                                                               
                                                                             
                                                                         
                                                                            
                              
   
public final class LegacyEntityGuard {

        private static final java.util.Set<String> REPORTED =
                        java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
        private static long suppressed;

        private LegacyEntityGuard() {
        }

                                                                               
        public static void tickFailed(Throwable t, Object entity) {
                String cls = entity == null ? "?" : entity.getClass().getName();
                if (REPORTED.add(cls)) {
                        com.legacybridge.Logger.warn("[entity] tick crashed for " + cls
                                        + " (" + t + ") - removing entity (further crashes for this class are logged every 100)");
                } else if (++suppressed % 100 == 0) {
                        com.legacybridge.Logger.warn("[entity] tick crash for " + cls
                                        + " suppressed x" + suppressed);
                }
        }
}
