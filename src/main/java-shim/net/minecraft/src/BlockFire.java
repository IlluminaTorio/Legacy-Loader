package net.minecraft.src;

import java.util.Random;

import net.minecraft.core.world.World;

   
                                                                            
                                              
                                                                              
                                                                               
                                                                           
                                                                        
   
public class BlockFire extends Block {

                                                                                   
        public int[] chanceToEncourageFire = new int[256];
                                                                                    
        public int[] abilityToCatchFire = new int[256];

                                                                            
        public static java.util.ArrayList<Integer> infiniteBurnList=new java.util.ArrayList<>(java.util.List.of(87));

        protected BlockFire(int id, int textureIndex) {
                this(id,textureIndex,SNAPSHOT);
        }

                                                                                                                
        protected BlockFire(int id,int textureIndex,boolean vanillaStyle) {
                super(id, Material.fire, vanillaStyle);
                this.blockIndexInTexture = textureIndex;
                setTickOnLoad(true);
                                                                             
                                                                        
                setBurnRate(5,5,20);setBurnRate(85,5,20);setBurnRate(53,5,20);setBurnRate(17,5,5);
                setBurnRate(18,30,60);setBurnRate(47,30,20);setBurnRate(46,15,100);setBurnRate(31,60,100);setBurnRate(35,30,60);
        }

                                                     
        BlockFire(int id) {
                this(id, 31);
        }

                                        
        public void setBurnRate(int blockId, int chance, int ability) {
                if (blockId >= 0 && blockId < 256) {
                        chanceToEncourageFire[blockId] = chance;
                        abilityToCatchFire[blockId] = ability;
                }
        }

                                                                            
        public boolean canBlockCatchFire(IBlockAccess access, int x, int y, int z) {
                int id=access.getBlockId(x,y,z);
                return id>=0&&id<chanceToEncourageFire.length&&chanceToEncourageFire[id]>0;
        }

                                                     
        public boolean canNeighborCatchFire(World world, int x, int y, int z) {
                return chanceAt(world,x+1,y,z)>0||chanceAt(world,x-1,y,z)>0||chanceAt(world,x,y+1,z)>0||chanceAt(world,x,y-1,z)>0||chanceAt(world,x,y,z+1)>0||chanceAt(world,x,y,z-1)>0;
        }

                                                                    
        public int getChanceOfNeighborsEncouragingFire(World world, int x, int y, int z) {
                if(!world.isAirBlock(new net.minecraft.core.world.pos.TilePos(x,y,z)))return 0;
                return Math.max(Math.max(Math.max(chanceAt(world,x+1,y,z),chanceAt(world,x-1,y,z)),Math.max(chanceAt(world,x,y+1,z),chanceAt(world,x,y-1,z))),Math.max(chanceAt(world,x,y,z+1),chanceAt(world,x,y,z-1)));
        }

        private int chanceAt(World w,int x,int y,int z){
                int id=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(w,x,y,z);
                return id>=0&&id<chanceToEncourageFire.length?chanceToEncourageFire[id]:0;
        }

                                                          
        public int getChanceToEncourageFire(World world, int x, int y, int z, int age) {
                return Math.max(age,chanceAt(world,x,y,z));
        }

                                                                          
        public void tryToCatchBlockOnFire(World world, int x, int y, int z, int chance,
                        Random random, int arg) {
                var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
                int id=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(world,x,y,z);
                if(id<0||id>=abilityToCatchFire.length||random.nextInt(chance)>=abilityToCatchFire[id])return;
                var actual=world.getBlockType(pos);
                if(actual.getLogic() instanceof net.minecraft.core.block.BlockLogicTNT explosive)explosive.ignite(world,pos,true);
                if(random.nextInt(arg+10)<5&&!world.canBlockBeRainedOn(x,y,z)){
                        com.legacybridge.bridge.LegacyEngineBridge.setBlockAndMetadataWithNotify(world,x,y,z,legacyId,Math.min(15,arg+random.nextInt(5)/4));
                }else world.setBlockTypeNotify(pos,net.minecraft.core.block.Blocks.AIR);
        }
        @Override public boolean isOpaqueCube(){return false;}
        @Override public boolean renderAsNormalBlock(){return false;}
        @Override public int getRenderType(){return 3;}
        @Override public int quantityDropped(Random random){return 0;}
        @Override public int tickRate(){return 40;}
        @Override public org.joml.primitives.AABBd getCollisionBoundingBoxFromPool(World world,int x,int y,int z){return null;}
        @Override public boolean canPlaceBlockAt(World w,int x,int y,int z){
                return w.isBlockNormalCube(new net.minecraft.core.world.pos.TilePos(x,y-1,z))||canNeighborCatchFire(w,x,y,z);
        }
        @Override public void onBlockAddedLegacy(World w,int x,int y,int z){
                if(!canPlaceBlockAt(w,x,y,z)){w.setBlockTypeNotify(new net.minecraft.core.world.pos.TilePos(x,y,z),net.minecraft.core.block.Blocks.AIR);return;}
                w.scheduleBlockUpdate(new net.minecraft.core.world.pos.TilePos(x,y,z),handle(),tickRate());
        }
        @Override public void onNeighborBlockChange(World w,int x,int y,int z,int id){
                if(!canPlaceBlockAt(w,x,y,z))w.setBlockTypeNotify(new net.minecraft.core.world.pos.TilePos(x,y,z),net.minecraft.core.block.Blocks.AIR);
        }
}
