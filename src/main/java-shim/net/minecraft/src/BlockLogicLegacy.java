package net.minecraft.src;

import com.legacybridge.LegacyIdMap;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.entity.Mob;

import java.lang.reflect.Method;

                                                                                   
public class BlockLogicLegacy extends BlockLogic implements net.minecraft.core.item.IBonemealable {
        @Override public boolean onBonemealUsed(net.minecraft.core.item.ItemStack stack, Player player,
                World world, TilePosc pos, Side side, double hx, double hy) {
                if (!(legacyBlock instanceof net.minecraft.src.Block block)) return false;
                int before = stack.stackSize;
                boolean accepted = block.onBonemealUsed(stack,player,world,pos,side,hx,hy);
                if (accepted && !world.isClientSide && before > 0 && stack.stackSize == before
                        && (player == null || player.getGamemode().hasBlockConsumption()))
                        stack.stackSize--;
                return accepted;
        }

        @Override public void onHarvest(World world,Player player,TilePosc pos,int data,TileEntity te){
                var previous=com.legacybridge.LegacyAetherHarvest.enter(legacyBlock.getClass().getName(),player);
                try{if(!(legacyBlock instanceof net.minecraft.src.Block b)||!com.legacybridge.LegacyHarvestCallbacks.route(b,this.block,world,player,pos,data,()->super.onHarvest(world,player,pos,data,te)))super.onHarvest(world,player,pos,data,te);}
                finally{com.legacybridge.LegacyAetherHarvest.exit(previous);}
        }
        public final int legacyId;
        public final Object legacyBlock;

        public BlockLogicLegacy(Block handle, Material material, int legacyId, Object legacyBlock) {
                super(handle, Material.engineMaterial(material));
                this.legacyId = legacyId;
                this.legacyBlock = legacyBlock;
        }

                                                                 
                                                                   
                                                                         
                                                                          
                                                                             
                                                                        
                                                                    
                                                                       
                                                                 
        @Override
        public boolean isSolidRender() {
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                return ((net.minecraft.src.Block) legacyBlock).isSolidRender();
                        } catch (Throwable ignored) {
                        }
                }
                return super.isSolidRender();
        }

                                                                             
                                                                          
                                                                        
                                                                         
        @Override
        public boolean renderAsNormalBlockOnCondition(net.minecraft.core.world.WorldSource source, TilePosc pos) {
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                net.minecraft.src.Block sb = (net.minecraft.src.Block) legacyBlock;
                                if (com.legacybridge.LegacyShapeRegistry.isNonCubeRender(sb.getClass())) {
                                        return false;
                                }
                                return sb.renderAsNormalBlock();
                        } catch (Throwable ignored) {
                        }
                }
                return super.renderAsNormalBlockOnCondition(source, pos);
        }

                                                                             
                                                                          
                                                                            
                                               
        @Override
        public boolean blocksLight() {
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                return ((net.minecraft.src.Block) legacyBlock).blocksLight();
                        } catch (Throwable ignored) {
                        }
                }
                return super.blocksLight();
        }

                                                                            
                                                                             
                                                                           
                                                                           
                                                                        
                                                                        
                                         
        private boolean lbNoCollision() {
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                net.minecraft.src.Block sb = (net.minecraft.src.Block) legacyBlock;
                                return sb.lb$isCrossBlock() || sb.lb$isRailBlock()
                                                || "torch".equals(sb.lb$shapeTag());
                        } catch (Throwable ignored) {
                        }
                }
                return false;
        }

        @Override
        public boolean collidesWithEntity(net.minecraft.core.entity.Entity entity, World world, TilePosc pos) {
                if (lbNoCollision()) return false;
                return super.collidesWithEntity(entity, world, pos);
        }

        @Override
        public void getCollisionAABBs(World world, TilePosc pos,
                        org.joml.primitives.AABBdc query, java.util.List<org.joml.primitives.AABBdc> out) {
                if(legacyBlock instanceof net.minecraft.src.Block multi && multi.lb$hasMultiCollisionOverride()){
                        try{multi.lb$appendLegacyCollisionList(world,pos,query,out);return;}catch(RuntimeException|LinkageError ignored){}
                }
                if (legacyBlock instanceof net.minecraft.src.Block shim && shim.lb$hasCollisionOverride()) {
                        try { net.minecraft.src.Block.lb$appendCollision(shim.lb$originalCollision(world,pos), query, out); return; }
                        catch (Throwable ignored) {                                                   }
                }
                if (lbNoCollision()) return;                                       
                super.getCollisionAABBs(world, pos, query, out);
        }

        private boolean lbTorchGeometry() {
                return legacyBlock instanceof net.minecraft.src.Block
                                && "torch".equals(((net.minecraft.src.Block) legacyBlock).lb$shapeTag());
        }

        @Override
        public boolean isCubeShaped() {
                return !lbTorchGeometry() && super.isCubeShaped();
        }

        @Override
        public org.joml.primitives.AABBdc getCollisionAABB(net.minecraft.core.world.WorldSource source, TilePosc pos) {
                if (source instanceof World world && legacyBlock instanceof net.minecraft.src.Block shim && shim.lb$hasCollisionOverride()) {
                        try { return shim.lb$originalCollision(world,pos); }
                        catch (Throwable ignored) {}
                }
                return lbTorchGeometry() ? null : super.getCollisionAABB(source, pos);
        }

        @Override public net.minecraft.core.util.phys.HitResult collisionRayTrace(net.minecraft.core.world.World world,TilePosc pos, org.joml.Vector3dc start,org.joml.Vector3dc end,boolean useSelectionAABB){
                if(!lbTorchGeometry()&&legacyBlock instanceof net.minecraft.src.Block shim&&shim.lb$hasOriginalRayOverride()){
                        try{return shim.lb$originalNativeRayTrace(world,pos,start,end);}
                        catch(RuntimeException|LinkageError bad){}
                }
                return super.collisionRayTrace(world,pos,start,end,useSelectionAABB);
        }

        @Override
        public org.joml.primitives.AABBdc getSelectionAABB(net.minecraft.core.world.WorldSource source, TilePosc pos){
                if(!lbTorchGeometry()&&legacyBlock instanceof net.minecraft.src.Block shim&&!shim.lb$isCrossBlock()&&!shim.lb$isRailBlock()){
                        var box=shim.lb$originalSelection(source,pos);if(box!=null)return box;
                }
                return super.getSelectionAABB(source,pos);
        }

        @Override
        public org.joml.primitives.AABBdc getBoundsFromState(net.minecraft.core.world.WorldSource source, TilePosc pos) {
                if(!lbTorchGeometry()&&legacyBlock instanceof net.minecraft.src.Block shim&&!shim.lb$isCrossBlock()&&!shim.lb$isRailBlock()){
                        var box=shim.lb$originalStateBounds(source,pos);if(box!=null)return box;
                }
                if(legacyBlock!=null&&(legacyBlock.getClass().getName().equals("SdkBlockPlaque")||legacyBlock.getClass().getName().equals("SdkBlockRope"))){
                        var bounds=com.legacybridge.LegacySdkCompat.plaqueBounds(source.getBlockData(pos));if(bounds!=null)return bounds;
                }
                return lbTorchGeometry() ? net.minecraft.core.block.Blocks.TORCH_COAL.getBoundsFromState(source, pos)
                                : super.getBoundsFromState(source, pos);
        }

        @Override
        public boolean canPlaceAt(World world, TilePosc pos) {
                if (lbTorchGeometry()) return ((net.minecraft.src.Block) legacyBlock).canPlaceAt(world, pos);
                if (!super.canPlaceAt(world, pos)) return false;
                if (legacyBlock instanceof net.minecraft.src.Block shim) {
                                                                               
                                                                          
                                                                            
                        try { return shim.canPlaceBlockAt(world, pos.x(), pos.y(), pos.z()); }
                        catch (RuntimeException | LinkageError incompatible) {
                                com.legacybridge.Logger.warn("[placement] legacy canPlaceBlockAt failed for " + shim.getClass().getName() + ": " + incompatible);
                                return false;
                        }
                }
                return true;
        }

        @Override
        public int getPlacedData(Player player, net.minecraft.core.item.ItemStack stack, World world, TilePosc pos,
                        Side side, double xOff, double yOff) {
                return lbTorchGeometry() ? ((net.minecraft.src.Block) legacyBlock).getPlacedData(player, stack, world, pos, side, xOff, yOff)
                                : super.getPlacedData(player, stack, world, pos, side, xOff, yOff);
        }

        public void onPlacedByWorld(World world, TilePosc pos) {
                                                                               
                                                                            
                                                                        
                                                                           
                                                                           
                                                                        
                                                                   
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                ((net.minecraft.src.Block) legacyBlock).onPlacedByWorld(world, pos);
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[te] shim onPlacedByWorld failed for "
                                                + legacyBlock.getClass().getName() + ": " + t);
                        }
                } else {
                        super.onPlacedByWorld(world, pos);
                }
                attachLegacyTileEntity(world, pos);
        }

        @Override
        public void onPlacedOnSide(World world,TilePosc pos,Side side,double xOff,double yOff) {
                if(legacyBlock instanceof net.minecraft.src.Block b)b.onPlacedOnSide(world,pos,side,xOff,yOff);
                else super.onPlacedOnSide(world,pos,side,xOff,yOff);
                attachLegacyTileEntity(world,pos);
        }

        public void onPlacedByMob(World world, TilePosc pos, Side side, Mob mob, double xOff, double yOff) {
                                                                          
                                                                          
                                                                        
                                                                              
                                                                  
                                                                               
                                                                           
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                ((net.minecraft.src.Block) legacyBlock).onPlacedByMob(world, pos, side, mob, xOff, yOff);
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[te] shim onPlacedByMob failed for "
                                                + legacyBlock.getClass().getName() + ": " + t);
                        }
                } else {
                        super.onPlacedByMob(world, pos, side, mob, xOff, yOff);
                }
                                                                            
                                                                          
                attachLegacyTileEntity(world, pos);
        }

                                                                                  
        public boolean onInteracted(World world, TilePosc pos, Player player, Side side, double hx, double hy) {
                com.legacybridge.Logger.info("[gui] onInteracted " + legacyBlock.getClass().getName()
                        + " at " + pos + " isRemote=" + world.isClientSide);
                                                                             
                                                                           
                                                                               
                                                                                
                                                                               
                                                                         
                repairLegacyTileEntity(world, pos);
                if (legacyBlock instanceof net.minecraft.src.Block) {
                        try {
                                return ((net.minecraft.src.Block) legacyBlock)
                                                .blockActivated(world, pos.x(), pos.y(), pos.z(), player);
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[gui] blockActivated threw for "
                                        + legacyBlock.getClass().getName() + " at " + pos + ": " + t);
                        }
                }
                return super.onInteracted(world, pos, player, side, hx, hy);
        }

                                                                      
                                                                           
                                                                              
                                                                              
                                                                           
                                                                       
                                                                               
                                                                               
                                                                              
                                                                     
        public void repairLegacyTileEntity(World world, TilePosc pos) {
                try {
                        if (!(legacyBlock instanceof net.minecraft.src.BlockContainer)) return;
                        net.minecraft.src.BlockContainer bc = (net.minecraft.src.BlockContainer) legacyBlock;
                        int meta = world.getBlockData(pos);
                        java.lang.reflect.Method f = null;
                        try {
                                f = bc.getClass().getMethod("getBlockEntity", int.class);
                                                                              
                                                                                 
                                Class<?> d = f.getDeclaringClass();
                                if (d.getName().startsWith("net.minecraft.")
                                        || d == net.minecraft.src.BlockContainer.class) {
                                    f = null;
                                }
                        } catch (NoSuchMethodException ignored) {
                        }
                        if (f == null) return;
                        TileEntity current = world.getTileEntity(new TilePos(pos.x(), pos.y(), pos.z()));
                        Object expected;
                        try {
                                f.setAccessible(true);
                                expected = f.invoke(bc, meta);
                        } catch (Throwable t) {
                                return;
                        }
                        if (expected == null || !(expected instanceof TileEntity)) return;
                        Class<?> want = expected.getClass();
                        if (current != null && want.isAssignableFrom(current.getClass())) {
                                return;                                              
                        }
                        TileEntity te = (TileEntity) expected;
                        try { te.tilePos = new TilePos(pos.x(), pos.y(), pos.z()); } catch (Throwable ignored) {}
                        try { te.worldObj = world; } catch (Throwable ignored) {}
                        try {
                                world.setTileEntity(new TilePos(pos.x(), pos.y(), pos.z()), te);
                                com.legacybridge.Logger.info("[te] repaired " + pos + " meta=" + meta
                                        + " " + (current == null ? "null" : current.getClass().getSimpleName())
                                        + " -> " + want.getSimpleName()
                                        + " (" + legacyBlock.getClass().getSimpleName() + ")");
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[te] repair failed at " + pos + ": " + t);
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[te] repair error: " + t);
                }
        }

        private void attachLegacyTileEntity(World world, TilePosc pos) {
                try {
                        if (legacyBlock == null) return;
                        int x = pos.x(), y = pos.y(), z = pos.z();
                        Chunk c = world.getChunk(pos);
                                                                                
                                                                            
                        if (c != null && c.getTileEntity(x, y, z) != null) return;
                        Method m = legacyBlock.getClass().getMethod("getBlockEntity", int.class);
                        Object teObj = m.invoke(legacyBlock, world.getBlockData(pos));
                        if (!(teObj instanceof TileEntity)) return;
                        TileEntity te = (TileEntity) teObj;
                        try { te.worldObj = world; } catch (Throwable ignored) {}
                        try { te.tilePos = new TilePos(x, y, z); } catch (Throwable ignored) {}
                        if (c != null) {
                                boolean ok = c.setTileEntity(x, y, z, te);
                                com.legacybridge.Logger.info("[te] attached " + te.getClass().getName()
                                        + " at " + x + "," + y + "," + z + " ok=" + ok
                                        + " world=" + world.getClass().getSimpleName());
                        } else {
                                com.legacybridge.Logger.warn("[te] no chunk for TE attach at " + x + "," + y + "," + z);
                        }
                } catch (NoSuchMethodException ignored) {
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[te] attach failed: " + t);
                }
        }
}
