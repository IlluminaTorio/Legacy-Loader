package net.minecraft.src;

   
                                                                                    
                                                               
   
public class BlockTNT extends Block {

        public BlockTNT(int id, int texture) {
                super(id, texture,Material.tnt);
        }

        public BlockTNT(int id, int texture, Material material) {
                super(id, texture, material);
        }

        public BlockTNT(int id, int texture, Material material, boolean fancyGraphics) {
                super(id, texture, material, fancyGraphics);
        }

        public BlockTNT(int id, Material material) {
                super(id, material);
        }
                                                                        
                                                                              
                                                                                 
        private boolean usefulGameBlock(){return getClass().getName().startsWith("usefulTNT.")&&com.legacybridge.BridgeRuntime.ownerOfClass("mod_usefulTNT")!=null;}
        private void usefulPower(net.minecraft.core.world.World world,int x,int y,int z){
                if(!usefulGameBlock()||world.isClientSide)return;
                var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
                if(world.getBlockType(pos)!=handle()||!world.hasNeighborSignal(pos))return;
                if(getClass().getName().equals("usefulTNT.BlockCubeTNT")){
                                                                                   
                                                                
                        try{var field=getClass().getDeclaredField("metadetaBuf");field.setAccessible(true);field.setInt(this,world.getBlockData(pos));}
                        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
                }
                onBlockDestroyedByPlayer(world,x,y,z,1);
                if(world.getBlockType(pos)==handle())world.setBlockTypeNotify(pos,net.minecraft.core.block.Blocks.AIR);
        }
        @Override public void onBlockAdded(net.minecraft.core.world.World world,int x,int y,int z){
                super.onBlockAdded(world,x,y,z);usefulPower(world,x,y,z);
        }
        @Override public void onNeighborBlockChange(net.minecraft.core.world.World world,int x,int y,int z,int neighbor){
                super.onNeighborBlockChange(world,x,y,z,neighbor);usefulPower(world,x,y,z);
        }
}
