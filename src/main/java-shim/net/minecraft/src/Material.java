package net.minecraft.src;

import net.minecraft.core.block.material.MaterialColor;
import net.minecraft.core.block.material.Materials;

                                                                            
                                                                           
                                                                       
                                                                        
                                                                         
                                                                       
public class Material extends net.minecraft.core.block.material.Material {
        public boolean getIsSolid() { return this.isSolid(); }
                                                                               
                                                                             
                                                                          
        @Override public boolean isLiquid() {return coreWrapped!=null?coreWrapped.isLiquid():super.isLiquid();}
        public boolean getIsLiquid() {return isLiquid();}


                                                                            
                                                                            
                                                                      
                                                                     
                                                   
        private final net.minecraft.core.block.material.Material coreWrapped;

                                                                     
        public net.minecraft.core.block.material.Material coreMaterial() {
                return coreWrapped;
        }

                                                                            
                                                                              
                                                                                
        public static net.minecraft.core.block.material.Material engineMaterial(Material material) {
                if(material==null)return new Material();
                return material.coreWrapped==null?material:material.coreWrapped;
        }

        public Material(MaterialColor color) {
                super(color);
                this.coreWrapped = null;
        }

                                                                                 
                                                                              
        public Material(MapColor color) {
                super(null);
                this.coreWrapped = null;
        }

        public Material() {
                super(null);
                this.coreWrapped = null;
        }

        private Material(net.minecraft.core.block.material.Material core, boolean wrapped) {
                super((MaterialColor) null);
                this.coreWrapped = core;
        }

        public static final Material air = wrap(Materials.AIR);
        public static final Material grass = wrap(Materials.GRASS);
        public static final Material ground = wrap(Materials.DIRT);
        public static final Material wood = wrap(Materials.WOOD);
        public static final Material rock = wrap(Materials.STONE);
        public static final Material water = wrap(Materials.WATER);
        public static final Material lava = wrap(Materials.LAVA);
        public static final Material leaves = wrap(Materials.LEAVES);
        public static final Material plant = wrap(Materials.PLANT);
        public static final Material vegetable = wrap(Materials.PLANT);
        public static final Material sponge = wrap(Materials.SPONGE);
        public static final Material cloth = wrap(Materials.CLOTH);
        public static final Material fire = wrap(Materials.FIRE);
        public static final Material sand = wrap(Materials.SAND);
        public static final Material circuits = wrap(Materials.DECORATION);
        public static final Material glass = wrap(Materials.GLASS);
        public static final Material redstoneLight = wrap(Materials.STONE);
        public static final Material tnt = wrap(Materials.EXPLOSIVE);
        public static final Material snow = wrap(Materials.SNOW);
        public static final Material ice = wrap(Materials.ICE);
        public static final Material snowLayer = wrap(Materials.TOP_SNOW);
        public static final Material cactus = wrap(Materials.CACTUS);
        public static final Material clay = wrap(Materials.CLAY);
        public static final Material pumpkin = wrap(Materials.PLANT);
        public static final Material dragonEgg = wrap(Materials.DECORATION);
        public static final Material portal = wrap(Materials.PORTAL);
        public static final Material iron = wrap(Materials.IRON);
        public static final Material plants = plant;
        public static final Material web = wrap(Materials.WEB);
        public static final Material cake = wrap(Materials.CAKE);
        public static final Material builtSnow = wrap(Materials.SNOW);
        public static final Material piston = wrap(Materials.STONE);
        public static final Material cakeMaterial = cake;

                                     

                                        
        public static final Material grassMaterial = grass;

                                          
        public boolean getIsTranslucent() {
                return false;
        }

                                                                        
                                                                   
                                                                       
        private static Material wrap(net.minecraft.core.block.material.Material core) {
                Material m = new Material(core, true);
                if (core == null) {
                        return m;
                }
                try {
                        if (!core.isSolidBlocking()) {
                                m.notSolidBlocking();
                        }
                        if (core.isReplaceable()) {
                                m.replaceable();
                        }
                        if (core.isFlammable()) {
                                m.flammable();
                        }
                        if (!core.isAlwaysDestroyable()) {
                                m.notAlwaysDestroyable();
                        }
                        m.setConductivity(core.getConductivity());
                } catch (Throwable ignored) {
                }
                return m;
        }

                                                                       
                                                              
                                                                         
                                                                           
                                                                             
                                                                             
                                                                              
                                                                         
                                                                         
        public boolean isSolid() {
                return this.isSolidBlocking();
        }
}
