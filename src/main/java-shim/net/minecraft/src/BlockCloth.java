package net.minecraft.src;

   
                                                                           
   
public class BlockCloth extends Block {

    public BlockCloth(int id, int texture, Material material) {
        super(id, texture, material);
    }

                                                                                
    public int func_21033_c(int meta) {
        return ~meta & 15;
    }

                                                                      
                                                                               
    public static int getBlockFromDye(int dye) {
        return ~dye & 0xF;
    }

                                                                       
    public static int getDyeFromBlock(int meta) {
        return ~meta & 0xF;
    }
}
