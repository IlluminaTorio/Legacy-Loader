package net.minecraft.src;

import java.util.ArrayList;

   
                                                                               
                                                                             
   
public class ToolBase {

                                           
    public static final ToolBase Axe = new ToolBase("Axe");
                                               
    public static final ToolBase Pickaxe = new ToolBase("Pickaxe");
                                              
    public static final ToolBase Shovel = new ToolBase("Shovel");

                                                             
    public static final ArrayList<Integer> mineBlocks = new ArrayList<Integer>();

    public final String name;

    public ToolBase(String name) {
        this.name = name;
    }

                                                                         
    @Override
    public String toString() {
        return name;
    }
}
