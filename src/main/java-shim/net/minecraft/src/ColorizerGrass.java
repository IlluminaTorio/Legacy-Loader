package net.minecraft.src;

import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

   
                                       
  
                                                                          
                                                                          
                                 
   
public class ColorizerGrass {
                                                                        
        public static int getGrassColorDefault() {
                return 0x7cbd6b;
        }

        private static int[] buffer;
        private static boolean loadFailed;

        private static synchronized int[] buffer() {
                if (buffer != null) return buffer;
                if (loadFailed) return null;
                try {
                        InputStream in = ColorizerGrass.class.getClassLoader()
                                        .getResourceAsStream("assets/legacybridge/colormaps/grasscolor.png");
                        if (in == null) {
                                loadFailed = true;
                                return null;
                        }
                        try {
                                BufferedImage img = ImageIO.read(in);
                                int[] px = new int[256 * 256];
                                img.getRGB(0, 0, 256, 256, px, 0, 256);
                                for (int i = 0; i < px.length; i++) {
                                        px[i] = px[i] & 0xFFFFFF;
                                }
                                buffer = px;
                                return buffer;
                        } finally {
                                in.close();
                        }
                } catch (Throwable t) {
                        loadFailed = true;
                        return null;
                }
        }

                                                                          
        public static int getGrassColor(double temperature, double humidity) {
                int[] b = buffer();
                if (b == null) return getGrassColorDefault();
                humidity *= temperature;
                int x = (int) ((1.0D - temperature) * 255D);
                int y = (int) ((1.0D - humidity) * 255D);
                if (x < 0) x = 0;
                if (x > 255) x = 255;
                if (y < 0) y = 0;
                if (y > 255) y = 255;
                return b[y << 8 | x];
        }
                                                                               
                                                                               
        public static synchronized void setGrassBiomeColorizer(int[] map){
                if(map!=null&&map.length>=256*256){buffer=map;loadFailed=false;}
        }
}
