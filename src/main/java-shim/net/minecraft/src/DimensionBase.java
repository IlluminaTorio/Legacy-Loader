package net.minecraft.src;

import net.minecraft.core.entity.player.Player;

   
                                                                      
                                                       
   
public class DimensionBase {

                                                         
    public String name;

    public DimensionBase(String name) {
        this.name = name;
    }

                                                                                   
    public void usePortal(int dimension, Player player) {
                                                                            
    }

                                                                
    public static class EnumHelper {
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static Enum addEnum(Class enumClass, String name, Class[] types, Object[] values) {
                                                                             
                                                  
            try {
                Enum[] consts = (Enum[]) enumClass.getMethod("values").invoke(null);
                for (Enum c : consts) {
                    if (c.name().equalsIgnoreCase(name)) return c;
                }
                return consts.length > 0 ? consts[0] : null;
            } catch (Throwable t) {
                return null;
            }
        }
    }
}
