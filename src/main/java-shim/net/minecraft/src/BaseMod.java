package net.minecraft.src;

import java.util.Random;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;

   
                                                                  
  
                                                                     
                                                                          
   
public abstract class BaseMod {

    public BaseMod() {

    }

                                                                        

    public void load() {
    }

    public void modsLoaded() {
    }

    public String Version() { return getVersion(); }

    public String getVersion() {
        return "?";
    }

                                                                        

    public void GenerateSurface(World world, Random rand, int chunkX, int chunkZ) {
    }

    public void GenerateNether(World world, Random rand, int chunkX, int chunkZ) {
    }

                                                                        

    public void addRenderer(java.util.Map renderers) {
    }

                                                                     

                                                                           
                                                                         
    public boolean DispenseEntity(World world, double x, double y, double z,
                                  int xVel, int zVel, ItemStack item) {
        return false;
    }

    public void takenFromCrafting(Player player, ItemStack item, java.util.List craftList) {
    }

    public void takenFromFurnace(Player player, ItemStack item) {
    }

                                                                           
    public void ModsLoaded() {
    }
}
