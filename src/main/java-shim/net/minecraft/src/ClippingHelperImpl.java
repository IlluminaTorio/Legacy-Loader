package net.minecraft.src;

   
                                                                    
   
public class ClippingHelperImpl extends ClippingHelper {
        private static final ClippingHelperImpl INSTANCE = new ClippingHelperImpl();

                                                               
        public static ClippingHelper getInstance() {
                return INSTANCE;
        }
}
