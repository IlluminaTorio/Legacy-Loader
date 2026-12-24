package net.minecraft.src;

   
                                                        
   
public class MapColor {
                                         
        public static final MapColor[] mapColorArray = new MapColor[64];

        public final int colorValue;
        public final int colorIndex;

        static {
                for (int i = 0; i < mapColorArray.length; i++) {
                        mapColorArray[i] = new MapColor(i, i);
                }
        }

        public MapColor(int colorIndex, int colorValue) {
                this.colorIndex = colorIndex;
                this.colorValue = colorValue;
        }
}
