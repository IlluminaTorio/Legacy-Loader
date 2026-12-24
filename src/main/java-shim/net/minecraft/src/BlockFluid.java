package net.minecraft.src;

   
                                                                                                       
                                                               
   
public class BlockFluid extends Block {

        public BlockFluid(int id, int texture) {
                super(id, texture);
        }

        public BlockFluid(int id, int texture, Material material) {
                super(id, texture, material);
        }

        public BlockFluid(int id, int texture, Material material, boolean fancyGraphics) {
                super(id, texture, material, fancyGraphics);
        }

        public BlockFluid(int id, Material material) {
                super(id, material);
        }
}
