package com.legacybridge.mixin;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

   
                                                                        
                                                                         
                                                                         
                                                                           
                                                                            
                                                      
  
                                                                        
                                                                            
                                                                      
                                                                     
                                                                         
                                                                        
                                                                         
                                                                        
                                                                      
                                                               
                                                                          
                                                                        
                                                                      
                                                                  
   
@Implements(@Interface(iface = net.minecraft.src.IBlockAccess.class, prefix = "lb$"))
@Mixin(World.class)
public class WorldIBlockAccessMixin {

        @Unique
        public int lb$getBlockId(int x, int y, int z) {
                                                                       
                                                                           
                                                              
                                                                     
                net.minecraft.core.block.Block b = ((World) (Object) this).getBlockType(new TilePos(x, y, z));
                return b == null ? 0 : b.id();
        }

        @Unique
        public net.minecraft.src.TileEntity lb$getBlockTileEntity(int x, int y, int z) {
                return (net.minecraft.src.TileEntity) (Object) ((World) (Object) this).getTileEntity(new TilePos(x, y, z));
        }

                                                                       
                                                                              
                                                                   
        @Unique
        public int lb$getBlockMetadata(int x, int y, int z) {
                return ((World) (Object) this).getBlockData(new TilePos(x, y, z));
        }

                                                        
        @Unique
        public float lb$getLightBrightness(int x, int y, int z) {
                return ((World) (Object) this).getLightBrightness(new TilePos(x, y, z));
        }

                                                       
        @Unique
        public boolean lb$isBlockOpaqueCube(int x, int y, int z) {
                net.minecraft.core.block.Block b = ((World) (Object) this).getBlockType(new TilePos(x, y, z));
                try {
                        return b != null && b.isSolidRender();
                } catch (Throwable t) {
                        return b != null;
                }
        }

        @Unique
        public boolean lb$isBlockNormalCube(int x, int y, int z) {
                net.minecraft.core.block.material.Material m = ((World) (Object) this).getBlockMaterial(new TilePos(x, y, z));
                return m != null && m.isSolid();
        }

           
                                                                                 
                                                                              
                                                                            
                                                                                 
                                                                 
           
        @Unique
        public net.minecraft.src.Material lb$getBlockMaterial(int x, int y, int z) {
                World w=(World)(Object)this;
                return com.legacybridge.bridge.LegacyWorldBridge.getBlockMaterial(w,x,y,z);
        }

        @Unique
        private static final Map<net.minecraft.core.block.material.Material, net.minecraft.src.Material> MATERIAL_MAP =
                new IdentityHashMap<net.minecraft.core.block.material.Material, net.minecraft.src.Material>();

        @Unique
        private static synchronized net.minecraft.src.Material mapMaterial(net.minecraft.core.block.material.Material m) {
                net.minecraft.src.Material cached = MATERIAL_MAP.get(m);
                if (cached != null) return cached;
                net.minecraft.src.Material mapped = knownMaterial(m);
                if (mapped == null) mapped = new net.minecraft.src.Material(m.color);
                MATERIAL_MAP.put(m, mapped);
                return mapped;
        }

        @Unique
        private static net.minecraft.src.Material knownMaterial(net.minecraft.core.block.material.Material m) {
                                                                           
                if (m == net.minecraft.core.block.material.Materials.AIR) return net.minecraft.src.Material.air;
                if (m == net.minecraft.core.block.material.Materials.GRASS) return net.minecraft.src.Material.grass;
                if (m == net.minecraft.core.block.material.Materials.DIRT) return net.minecraft.src.Material.ground;
                if (m == net.minecraft.core.block.material.Materials.WOOD) return net.minecraft.src.Material.wood;
                if (m == net.minecraft.core.block.material.Materials.STONE) return net.minecraft.src.Material.rock;
                if (m == net.minecraft.core.block.material.Materials.WATER) return net.minecraft.src.Material.water;
                if (m == net.minecraft.core.block.material.Materials.LAVA) return net.minecraft.src.Material.lava;
                if (m == net.minecraft.core.block.material.Materials.LEAVES) return net.minecraft.src.Material.leaves;
                if (m == net.minecraft.core.block.material.Materials.PLANT) return net.minecraft.src.Material.plant;
                if (m == net.minecraft.core.block.material.Materials.VEGETABLE) return net.minecraft.src.Material.vegetable;
                if (m == net.minecraft.core.block.material.Materials.SPONGE) return net.minecraft.src.Material.sponge;
                if (m == net.minecraft.core.block.material.Materials.CLOTH) return net.minecraft.src.Material.cloth;
                if (m == net.minecraft.core.block.material.Materials.FIRE) return net.minecraft.src.Material.fire;
                if (m == net.minecraft.core.block.material.Materials.SAND) return net.minecraft.src.Material.sand;
                if (m == net.minecraft.core.block.material.Materials.GLASS) return net.minecraft.src.Material.glass;
                if (m == net.minecraft.core.block.material.Materials.EXPLOSIVE) return net.minecraft.src.Material.tnt;
                if (m == net.minecraft.core.block.material.Materials.ICE) return net.minecraft.src.Material.ice;
                if (m == net.minecraft.core.block.material.Materials.TOP_SNOW) return net.minecraft.src.Material.snowLayer;
                if (m == net.minecraft.core.block.material.Materials.SNOW) return net.minecraft.src.Material.builtSnow;
                if (m == net.minecraft.core.block.material.Materials.CACTUS) return net.minecraft.src.Material.cactus;
                if (m == net.minecraft.core.block.material.Materials.CLAY) return net.minecraft.src.Material.clay;
                if (m == net.minecraft.core.block.material.Materials.PORTAL) return net.minecraft.src.Material.portal;
                if (m == net.minecraft.core.block.material.Materials.WEB) return net.minecraft.src.Material.web;
                if (m == net.minecraft.core.block.material.Materials.CAKE) return net.minecraft.src.Material.cake;
                if (m == net.minecraft.core.block.material.Materials.DECORATION) return net.minecraft.src.Material.circuits;
                if (m == net.minecraft.core.block.material.Materials.IRON) return net.minecraft.src.Material.iron;
                return null;
        }

}
