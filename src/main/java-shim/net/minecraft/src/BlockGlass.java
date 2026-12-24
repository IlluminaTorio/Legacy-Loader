package net.minecraft.src;

   
                                                                                      
                                                               
   
public class BlockGlass extends Block {

        public BlockGlass(int id, int texture) {
                super(id, texture);
        }

        public BlockGlass(int id, int texture, Material material) {
                super(id, texture, material);
        }

        public BlockGlass(int id, int texture, Material material, boolean fancyGraphics) {
                super(id, texture, material, fancyGraphics);
        }

        public BlockGlass(int id, Material material) {
                super(id, material);
        }
}
