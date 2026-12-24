package net.minecraft.src;

   
                                                                 
   
public class Tool {

    public final String name;

    public Tool(String name) {
        this.name = name;
    }

                                                                                         
    public boolean canHarvest(Block block) {
                                                                
        return true;
    }

    @Override
    public String toString() {
        return "Tool(" + name + ")";
    }
}
