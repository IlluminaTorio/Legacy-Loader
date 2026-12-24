package net.minecraft.core.world.generate.feature;

import net.minecraft.core.block.Block;

   
                                                                            
                                                                        
                                                                       
                                                                            
  
                                                                             
                                                                          
                                                                         
                                                         
  
                                                                 
                                                                 
                    
   
public class WorldFeatureOre$OreMap extends it.unimi.dsi.fastutil.ints.Int2IntArrayMap {

    public WorldFeatureOre$OreMap() {
        super();
    }

                                                   
    public void put(Block key, Block variant) {
        put(key.id(), variant.id());
    }

                                                       
    public int get(Block key) {
        return get(key.id());
    }

                           
    public boolean containsKey(Block key) {
        return containsKey(key.id());
    }
}
