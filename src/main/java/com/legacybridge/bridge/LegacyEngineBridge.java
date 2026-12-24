package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.legacybridge.LegacyCompat;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

   
                                                                          
                                                                            
                                                                   
                                                                            
                                   
   
public final class LegacyEngineBridge {

                                                                         
                                                                           
                                                                         
    private static volatile boolean serverInstanceSeen = false;

                                                             
    public static void markServerInstance() {
        serverInstanceSeen = true;
    }

       
                                                                          
                                                                         
      
                                                                       
                                                                             
                                                                             
                                                                            
                                                                             
                                                                            
                                                                            
                                                              
       
    public static boolean spIsRemote(net.minecraft.core.world.World w) {
        if (w == null) return false;
        if (serverInstanceSeen) {
            try {
                return w.isClientSide;
            } catch (Throwable t) {
                return true;
            }
        }
        return false;                                                         
    }
        private static final Map<World, WeakReference<net.minecraft.src.WorldChunkManager>> WCM_CACHE =
                        new WeakHashMap<World, WeakReference<net.minecraft.src.WorldChunkManager>>();

        private LegacyEngineBridge() {}

                                                                                            

                                                                            
                                                                           
                                                                            
                                                                           
                                                                         
        private static final ThreadLocal<TilePos> SCRATCH_POS = new ThreadLocal<TilePos>() {
                @Override protected TilePos initialValue() { return new TilePos(0, 0, 0); }
        };

        private static TilePos pos(int x, int y, int z) {
                TilePos p = SCRATCH_POS.get();
                p.x = x; p.y = y; p.z = z;
                return p;
        }

                                                                               
                                                                                 
                                                                                    
        public static net.minecraft.core.world.World getClientWorld(net.minecraft.client.Minecraft mc) {
                if (mc == null) return null;
                try {
                        java.lang.reflect.Field f = mc.getClass().getField("currentWorld");
                        Object w = f.get(mc);
                        if (w == null) w = mc.getClass().getField("theWorld").get(mc);
                        return (net.minecraft.core.world.World) w;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                     
        public static net.minecraft.core.entity.player.Player getClientPlayer(net.minecraft.client.Minecraft mc) {
                if (mc == null) return null;
                try {
                        Object p = mc.getClass().getField("thePlayer").get(mc);
                        return (net.minecraft.core.entity.player.Player) p;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                   
                                                                                   
                                                                                 
        public static net.minecraft.src.GuiScreen getClientGuiNull(net.minecraft.client.Minecraft mc) {
                return null;
        }

        public static int getBlockId(World w, int x, int y, int z) {
                if (w == null) return 0;
                try {
                        Block b = w.getBlockType(pos(x, y, z));
                        if (b == null) return 0;
                                                                                 
                                                                                 
                                                                               
                        int bta = b.id();
                        int legacy = com.legacybridge.LegacyVanillaVariants.family(b);
                        if (legacy < 0) legacy = com.legacybridge.LegacyIdMap.blockLegacy(bta);
                                                                             
                                                                             
                                                                    
                                                                           
                                                                            
                        if (legacy > 0) {
                                Object[] arr = net.minecraft.src.Block.blocksList;
                                if (arr == null || legacy >= arr.length || arr[legacy] == null) {
                                        return 0;
                                }
                        }
                        return legacy;
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                                            
                                                                            
                                                                            
                                                                            
                                                                   
                                                                         
                                                                              
                                                                        
                                                     
        public static int getBlockIdViaIBlockAccess(net.minecraft.src.IBlockAccess iba, int x, int y, int z) {
                if (iba == null) return 0;
                if (iba instanceof World) {
                        return getBlockId((World) iba, x, y, z);
                }
                                                                             
                                                                            
                                                                            
                try {
                    return iba.getBlockId(x, y, z);
                } catch (Throwable t) {
                    return 0;
                }
        }

        public static int getBlockMetadata(World w, int x, int y, int z) {
                if (w == null) return 0;
                try {
                        TilePos p = pos(x, y, z);
                        return com.legacybridge.LegacyVanillaVariants.worldMetadata(w.getBlockType(p), w.getBlockData(p));
                } catch (Throwable t) {
                        return 0;
                }
        }


        public static int getBlockMetadataViaIBlockAccess(net.minecraft.src.IBlockAccess iba, int x, int y, int z) {
                if (iba instanceof World) return getBlockMetadata((World) iba,x,y,z);
                return iba == null ? 0 : iba.getBlockMetadata(x,y,z);
        }

        public static boolean setBetaBlockMetadata(World w,int x,int y,int z,int meta) {
                return w != null && com.legacybridge.LegacyVanillaVariants.setMetadata(w,new TilePos(x,y,z),meta,false);
        }

        public static void setBetaBlockMetadataNotify(World w,int x,int y,int z,int meta) {
                if(w != null) com.legacybridge.LegacyVanillaVariants.setMetadata(w,new TilePos(x,y,z),meta,true);
        }

                                                                                  
                                                                                
                                                                                 
        public static net.minecraft.src.TileEntity getBlockTileEntity(World w, int x, int y, int z) {
                if (w == null) return null;
                try {
                        TileEntity te = w.getTileEntity(pos(x, y, z));
                        if (te instanceof net.minecraft.src.TileEntity) {
                                return (net.minecraft.src.TileEntity) te;
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                }
        }

        public static boolean setBlock(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
                                                                             
                                                                                
                                                                            
                                                                                
                                                                             
                                                                          
                                                                               
                                                                              
                                                                              
                                                                           
                                                                              
                                                                         
                                                             
                                                                               
                                                                           
                                                               
                        return placeLegacy(w, x, y, z, id, -1, false);
                } catch (Throwable t) {
                        return false;
                }
        }

        public static boolean setBlockAndMetadata(World w, int x, int y, int z, int id, int meta) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, meta, false);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                              
                                                                        
        public static boolean setBlockWithNotify(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, -1, true);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                           
                                                                          
                                                                          
                                                                              
                                                                            
                                                                
        public static boolean setBlockAndMetadataWithNotify(World w, int x, int y, int z, int id, int meta) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, meta, true);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                               
                                                                                
                                                                      
                                                                               
                                                                               
                                                                                
                                
        private static boolean placeLegacy(World w, int x, int y, int z, int legacyId, int meta, boolean notify) {
                                                                           
                                                                                
                                                                             
                                                                               
                                              
                if (legacyId == 0) {
                        try {
                                Block<?> air = (Block<?>) Class.forName("net.minecraft.core.block.Blocks")
                                                .getField("AIR").get(null);
                                TilePos apos = new TilePos(x, y, z);
                                if (notify) return w.setBlockTypeDataNotify(apos, air, 0);
                                return w.setBlockTypeData(apos, air, 0);
                        } catch (Throwable t) {
                                return false;
                        }
                }
                int engineId = com.legacybridge.LegacyIdMap.blockBta(legacyId);
                if (engineId == 0) return false;
                Block<?> block = null;
                try {
                        Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
                        block = (Block<?>) blocks.getMethod("getBlock", int.class).invoke(null, engineId);
                } catch (Throwable t) {
                        return false;
                }
                if (block == null) return false;
                int data = meta < 0 ? 0 : meta;
                TilePos pos = new TilePos(x, y, z);
                                                                           
                                                                     
                if (block == com.legacybridge.VanillaBlocks.byLegacyId(legacyId)) {
                        Block<?> variant = com.legacybridge.LegacyVanillaVariants.target(legacyId,data);
                        if (variant == null && com.legacybridge.LegacyVanillaVariants.family(block)>0) return false;
                        if (variant != null) {
                                block = variant;
                                data = com.legacybridge.LegacyVanillaVariants.nativeData(legacyId,data,0);
                        }
                }
                try {
                        if (com.legacybridge.LegacyContentRegistry.hasLegacyTileFactory(block)) {
                                Object te = com.legacybridge.LegacyContentRegistry.createTileEntity(block, data);
                                if (te instanceof TileEntity) {
                                        if (notify) {
                                                return w.setBlockTypeDataEntityNotify(pos, block, data, (TileEntity) te);
                                        }
                                        return w.setBlockTypeDataEntity(pos, block, data, (TileEntity) te);
                                }
                        }
                } catch (Throwable ignored) {
                }
                if (notify) {
                        return w.setBlockTypeDataNotify(pos, block, data);
                }
                                                                             
                                                                             
                                                            
                boolean r = w.setBlockTypeData(pos, block, data);
                if (r) {
                        try {
                                w.markBlockNeedsUpdate(pos);
                        } catch (Throwable ignored) {
                        }
                }
                return r;
        }

                                                                            
        public static boolean setBlockRaw(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
                        return w.setBlockRaw(x, y, z, com.legacybridge.LegacyIdMap.blockBta(id));
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                
        public static void notifyBlocksOfNeighborChange(World w, int x, int y, int z, int id) {
                if (w == null) return;
                try {
                        w.notifyBlocksOfNeighborChange(x, y, z, com.legacybridge.LegacyIdMap.blockBta(id));
                } catch (Throwable t) {
                                                                                  
                }
        }

        private static forge.IBlockSecondaryProperties forgeSecondary(World w,int x,int y,int z) {
                var b=w.getBlockType(pos(x,y,z));
                if(b!=null && b.getLogic() instanceof net.minecraft.src.BlockLogicLegacy l && l.legacyBlock instanceof forge.IBlockSecondaryProperties custom)return custom;
                if(b!=null && b.getLogic() instanceof forge.IBlockSecondaryProperties custom)return custom;
                return null;
        }
        public static boolean isAirBlock(World w,int x,int y,int z){
                if(w==null)return true;
                var custom=forgeSecondary(w,x,y,z);
                return custom==null?w.isAirBlock(pos(x,y,z)):custom.isAirBlock(w,x,y,z);
        }
        public static boolean isBlockNormalCube(World w, int x, int y, int z) {
                if (w == null) return false;
                try {
                        var custom=forgeSecondary(w,x,y,z);
                        return custom==null?w.isBlockNormalCube(pos(x,y,z)):custom.isBlockNormalCube(w,x,y,z);
                } catch (Throwable t) {
                        return false;
                }
        }

        public static boolean isBlockGettingPowered(World w, int x, int y, int z) {
                if (w == null) return false;
                try {
                        return w.hasDirectSignal(pos(x, y, z));
                } catch (Throwable t) {
                        return false;
                }
        }

        public static boolean isBlockIndirectlyGettingPowered(World w, int x, int y, int z) {
                if (w == null) return false;
                try {
                        return w.hasNeighborSignal(new TilePos(x, y, z));
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                                         
                                                                                 
                                                                            
                                                                               
                                                                     
                                                                          
                               
        public static void setBlockTileEntity(World w, int x, int y, int z,
                        net.minecraft.core.block.entity.TileEntity te) {
                if (w == null) return;
                try {
                        var position=pos(x,y,z);
                        if(te==null){w.removeTileEntity(position);return;}
                                                                            
                                                                           
                                                                               
                                                                              
                        if(w.getTileEntity(position)!=te) {
                            var block=w.getBlockType(position);
                            if(block==null||!block.isEntityTile)return;
                            if(te.isInvalid())te.validate();
                            w.setTileEntity(position,te);
                        }
                                                                                 
                                                                                
                        w.markBlockNeedsUpdate(pos(x, y, z));
                } catch (Throwable ignored) {
                }
        }

                                                                                     

        public static void playSoundEffect(World w, double x, double y, double z, String name, float vol, float pitch) {
                if (w == null) return;
                try {
                        w.playSoundEffect(null, SoundCategory.WORLD_SOUNDS, x, y, z, name, vol, pitch);
                } catch (Throwable ignored) {
                }
        }

        public static void playSoundAtEntity(World w, Entity e, String name, float vol, float pitch) {
                if (w == null) return;
                try {
                        w.playSoundAtEntity(null, e, name, vol, pitch);
                } catch (Throwable ignored) {
                }
        }

                                                                                               

        private static AABBd toJoml(net.minecraft.src.AxisAlignedBB bb) {
                if (bb == null) return null;
                return new AABBd(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ);
        }

                                                            
        public static List getEntitiesWithinAABB(World w, Class c, AABBd bb) {
                return getEntitiesWithinAABB(w, c, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ));
        }

        public static List getEntitiesWithinAABBExcludingEntity(World w, Entity e, AABBd bb) {
                return getEntitiesWithinAABBExcludingEntity(w, e, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ));
        }

        public static List getCubes(World w, Entity e, AABBd bb) {
                java.util.ArrayList<AABBd> out=new java.util.ArrayList<>();
                if(w==null||e==null||bb==null)return out;
                try{for(org.joml.primitives.AABBdc box:w.getCubes(e,(org.joml.primitives.AABBdc)bb))out.add(new AABBd(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()));}
                catch(Throwable bad){out.clear();}
                return out;
        }

                                                                    
                                                                               
                                                                               
                                                                           
                                                                         
        public static List getEntitiesWithinAABB(World w, Class c, net.minecraft.src.AxisAlignedBB bb) {
                if (w == null) return new java.util.ArrayList();
                try { return new java.util.ArrayList(w.getEntitiesWithinAABB(c, toJoml(bb))); }
                catch (Throwable t) { return new java.util.ArrayList(); }
        }

        public static List getEntitiesWithinAABBExcludingEntity(World w, Entity e, net.minecraft.src.AxisAlignedBB bb) {
                if (w == null) return new java.util.ArrayList();
                try { return new java.util.ArrayList(w.getEntitiesWithinAABBExcludingEntity(e, toJoml(bb))); }
                catch (Throwable t) { return new java.util.ArrayList(); }
        }

        public static List getCubes(World w, Entity e, net.minecraft.src.AxisAlignedBB bb) {
                java.util.ArrayList<net.minecraft.src.AxisAlignedBB> out=new java.util.ArrayList<>();
                if(w==null||e==null||bb==null)return out;
                try{
                    for(org.joml.primitives.AABBdc box:w.getCubes(e,toJoml(bb)))
                        out.add(net.minecraft.src.AxisAlignedBB.getBoundingBox(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()));
                }catch(Throwable bad){out.clear();}
                return out;
        }

                                                                       
                                                                            
                                                                    
        private static final java.util.Map<World,java.util.Map<String,java.lang.ref.WeakReference<LegacyArrayListView<?>>>> WORLD_LISTS=new java.util.WeakHashMap<>();
        @SuppressWarnings({"rawtypes","unchecked"})
        private static synchronized List liveList(World w,String kind,List backing){
                if(w==null||backing==null)return new java.util.ArrayList();
                if(backing instanceof java.util.ArrayList)return backing;
                var lists=WORLD_LISTS.computeIfAbsent(w,k->new java.util.HashMap<>());
                var ref=lists.get(kind);LegacyArrayListView view=ref==null?null:ref.get();
                if(view==null||!view.wraps(backing)){view=new LegacyArrayListView(backing);lists.put(kind,new java.lang.ref.WeakReference<>(view));}
                return view;
        }
        public static List getLoadedEntityList(World w){return liveList(w,"entities",w==null?null:w.getLoadedEntityList());}
        public static List getLoadedTileEntityList(World w){return liveList(w,"tiles",w==null?null:w.getLoadedTileEntityList());}
        public static List getWeatherEffects(World w){return liveList(w,"weather",w==null?null:w.weatherEffects);}

                                                                               
        public static boolean canBlockBePlacedAt(World w, int legacyId, int x, int y, int z, boolean collideCheck) {
                if (w == null) return false;
                try {
                        var custom=forgeSecondary(w,x,y,z);
                        if(custom!=null)return custom.isAirBlock(w,x,y,z)||custom.isBlockReplaceable(w,x,y,z);
                        if (w.isAirBlock(x, y, z)) return true;
                        net.minecraft.core.block.Block existing = w.getBlockType(new net.minecraft.core.world.pos.TilePos(x, y, z));
                        if (existing == null || existing.getLogic() == null) return true;
                        return existing.getLogic().getMaterial().isReplaceable();
                } catch (Throwable t) {
                        return false;
                }
        }

        public static net.minecraft.src.WorldChunkManager getWorldChunkManager(World w) {
                if (w == null) return null;
                net.minecraft.src.WorldChunkManager aether = com.legacybridge.LegacyAetherDimension.originalBiomes(w);
                if(aether!=null)return aether;
                var namek=com.legacybridge.LegacyNamekDimension.originalBiomes(w);if(namek!=null)return namek;
                net.minecraft.src.WorldChunkManager biosphere=com.legacybridge.LegacyBiosphereDimension.originalBiomes(w);
                if(biosphere!=null)return biosphere;
                net.minecraft.src.WorldChunkManager moon=com.legacybridge.LegacyMoonDimension.originalBiomes(w);if(moon!=null)return moon;
                net.minecraft.src.WorldChunkManager pagamos=com.legacybridge.LegacyPagamosDimension.originalBiomes(w);
                if(pagamos!=null)return pagamos;
                synchronized (WCM_CACHE) {
                        WeakReference<net.minecraft.src.WorldChunkManager> ref = WCM_CACHE.get(w);
                        net.minecraft.src.WorldChunkManager wcm = ref == null ? null : ref.get();
                        if (wcm == null) {
                                wcm = new net.minecraft.src.WorldChunkManager(w.getBiomeProvider());
                                WCM_CACHE.put(w, new WeakReference<>(wcm));
                        }
                        return wcm;
                }
        }

                                                                                  

        public static void spawnParticle(World w, String name, double x, double y, double z,
                                         double dx, double dy, double dz) {
                if (w == null) return;
                try {
                        w.spawnParticle(name, x, y, z, dx, dy, dz, 0, true);
                } catch (Throwable ignored) {
                }
        }

                                                                                           

           
                                                                              
                                                                       
                                                                             
                                                                             
                                                                            
                                                             
           
        public static net.minecraft.src.ItemStack getEntityItemStack(net.minecraft.core.entity.EntityItem e) {
                if (e == null) return null;
                try {
                        return net.minecraft.src.ItemStack.of(e.item);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                    
                                                                          
                                                                               
                                                                              
                                                                      
        public static void setEntityItemStack(net.minecraft.core.entity.EntityItem e,
                        net.minecraft.src.ItemStack stack) {
                if (e == null) return;
                try {
                        java.lang.reflect.Field f = net.minecraft.core.entity.EntityItem.class
                                        .getDeclaredField("item");
                        f.setAccessible(true);
                        f.set(e, itemStackToCore(stack));
                } catch (Throwable ignored) {
                }
        }

                                                                             
                                                                        
                                                                            
                                                                                
                                                                            
                                                              
        public static net.minecraft.core.item.ItemStack itemStackToCore(net.minecraft.src.ItemStack stack) {
                if (stack == null) return null;
                net.minecraft.core.item.ItemStack core = stack.toCore();
                if (core != null) return core;
                try {
                        Object stone = net.minecraft.core.item.Items.class.getField("STONE").get(null);
                        if (stone instanceof net.minecraft.core.item.Item) {
                                return new net.minecraft.core.item.ItemStack(
                                                (net.minecraft.core.item.Item) stone, stack.stackSize, 0);
                        }
                } catch (Throwable ignored) {
                }
                try {
                        Object[] itemsList = (Object[]) net.minecraft.core.item.Item.class
                                        .getField("itemsList").get(null);
                        for (int i = 1; i < itemsList.length && i < 512; i++) {
                                if (itemsList[i] instanceof net.minecraft.core.item.Item) {
                                        return new net.minecraft.core.item.ItemStack(
                                                        (net.minecraft.core.item.Item) itemsList[i],
                                                        stack.stackSize, 0);
                                }
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

                                                                              
                                                                                
                                                                                
        public record HeldInteraction(Player player,net.minecraft.core.item.ItemStack core,net.minecraft.src.ItemStack view,int count,int meta){}
        private static final ThreadLocal<HeldInteraction> HELD_INTERACTION=new ThreadLocal<>();
        public static HeldInteraction beginHeldInteraction(Player player){
            HeldInteraction old=HELD_INTERACTION.get();
            if(player!=null&&player.getCurrentEquippedItem()!=null){
                var core=player.getCurrentEquippedItem();var view=net.minecraft.src.ItemStack.of(core);
                HELD_INTERACTION.set(new HeldInteraction(player,core,view,view.stackSize,view.itemDamage));
            }else HELD_INTERACTION.remove();
            return old;
        }
        public static void endHeldInteraction(HeldInteraction previous){
            HeldInteraction current=HELD_INTERACTION.get();
            try{
                if(current!=null&&current.player().getCurrentEquippedItem()==current.core()){
                    var v=current.view();
                    if(v.stackSize!=current.count()||v.itemDamage!=current.meta()){
                        if(!current.player().getGamemode().hasBlockConsumption()&&v.stackSize<current.count())v.stackSize=current.count();
                        if(v.stackSize!=current.count())current.core().stackSize=v.stackSize;
                        if(v.itemDamage!=current.meta())current.core().setMetadata(v.itemDamage);
                    }
                }
            }finally{if(previous==null)HELD_INTERACTION.remove();else HELD_INTERACTION.set(previous);}
        }
                                                           
        public static net.minecraft.src.ItemStack getCurrentEquippedItemView(Player p) {
                if (p == null) return null;
                try {
                        HeldInteraction current=HELD_INTERACTION.get();
                        if(current!=null&&current.player()==p&&current.core()==p.getCurrentEquippedItem())return current.view();
                        return net.minecraft.src.ItemStack.of(p.getCurrentEquippedItem());
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                       
                                                                           
                                                                
        public static net.minecraft.core.entity.EntityItem dropLegacyId(Player p,int id,int count){
                if(p==null||count<=0)return null;
                var core=new net.minecraft.src.ItemStack(id,count,0).toCore();
                return core==null?null:p.dropItem(core,0f);
        }

                                                                   
        public static void dropPlayerItemLegacy(Player p, net.minecraft.src.ItemStack stack) {
                if (p == null || stack == null) return;
                try {
                        net.minecraft.core.item.ItemStack core = stack.toCore();
                        if (core != null) p.dropPlayerItem(core);
                } catch (Throwable ignored) {
                }
        }

                                                                                       
        public static net.minecraft.src.ItemStack getHeldItemView(Mob m) {
                return null;
        }

                                                                                     

                                                                              
                                                                     
                                                                               
                                                                              
                                                                           
                                                                              
        public static net.minecraft.src.ItemStack[] getMainInventory(net.minecraft.src.InventoryPlayer inv) {
                if (inv == null) return new net.minecraft.src.ItemStack[36];
                inv.syncFromCore();
                return inv.mainInventory;
        }

                                                                                
                                                                           
                                                                              
                                                                        
                                                               
                                                                      
                                                                          
                                                                         
                                                                      
                                                                                   
        public static net.minecraft.src.ItemStack[] getArmorInventory(net.minecraft.src.InventoryPlayer inv) {
                if (inv == null) return new net.minecraft.src.ItemStack[4];
                inv.syncFromCore();
                return inv.armorInventory;
        }

                                                                           
                                                                               
                                                        
        private static net.minecraft.src.ItemStack liveView(net.minecraft.core.item.ItemStack core) {
                if (core == null) return null;
                net.minecraft.src.ItemStack v = net.minecraft.src.ItemStack.of(core);
                if (v != null) v.backing = core;
                return v;
        }

                                                     
        public static net.minecraft.src.ItemStack getCurrentItemView(net.minecraft.src.InventoryPlayer inv) {
                return inv == null ? null : inv.getCurrentItem();
        }

        private static final Map<Player, WeakReference<net.minecraft.src.InventoryPlayer>> INV_CACHE =
                        new WeakHashMap<Player, WeakReference<net.minecraft.src.InventoryPlayer>>();

                                                                                
        public static net.minecraft.src.InventoryPlayer getInventoryPlayer(Player p) {
                if (p == null) return null;
                synchronized (INV_CACHE) {
                        WeakReference<net.minecraft.src.InventoryPlayer> ref = INV_CACHE.get(p);
                        net.minecraft.src.InventoryPlayer inv = ref == null ? null : ref.get();
                        if (inv == null) {
                                inv = new net.minecraft.src.InventoryPlayer();
                                inv.player = p;
                                if (com.legacybridge.LegacyE22Compat.active() && p instanceof com.legacybridge.LegacyE22Compat.Access a) {
                                    if(a.lb$e22Inventory()!=null)inv=a.lb$e22Inventory();
                                    else a.lb$e22Inventory(inv);
                                }
                                INV_CACHE.put(p, new WeakReference<>(inv));
                        }
                        return inv;
                }
        }

                                                                                                  
        public static void registerLegacyInventory(Player p, net.minecraft.src.InventoryPlayer inventory) {
                if (inventory == null || p == null || inventory.player != p)
                        throw new IllegalArgumentException("Invalid legacy inventory owner");
                synchronized (INV_CACHE) { INV_CACHE.put(p,new WeakReference<>(inventory)); }
        }

                                                                     
                                                                               
                                                                             
                                                                              
                                                 
        public static void syncAllInventories() {
                java.util.List<net.minecraft.src.InventoryPlayer> views;
                synchronized (INV_CACHE) {
                        views = new java.util.ArrayList<net.minecraft.src.InventoryPlayer>(INV_CACHE.size());
                        for (WeakReference<net.minecraft.src.InventoryPlayer> ref : INV_CACHE.values()) {
                                net.minecraft.src.InventoryPlayer inv = ref == null ? null : ref.get();
                                if (inv != null) views.add(inv);
                        }
                }
                for (net.minecraft.src.InventoryPlayer inv : views) {
                        try {
                                inv.syncFromCore();
                        } catch (Throwable ignored) {
                        }
                }
        }

        public static void damageEntity(Mob m, int amount) {
                if (m == null) return;
                try {
                        m.hurt(null, amount, DamageType.GENERIC);
                } catch (Throwable ignored) {
                }
        }

        private static Block<?> playerBlock(net.minecraft.src.Block block) {
                if (block == null) return null;
                if (block.block != null) return block.block;
                Object actual = block.vanillaStatic
                        ? com.legacybridge.VanillaBlocks.byLegacyId(block.legacyId)
                        : com.legacybridge.LegacyIdMap.blockHandleById(block.legacyId);
                return actual instanceof Block<?> b ? b : null;
        }

        public static boolean canHarvestBlock(Player p, net.minecraft.src.Block block) {
                Block<?> b = playerBlock(block);
                return p != null && b != null && p.canHarvestBlock(b);
        }

        public static float getCurrentPlayerStrVsBlock(Player p, net.minecraft.src.Block block) {
                if (p == null || block == null) return 1.0F;
                try {
                        Block<?> b = playerBlock(block);
                        return b == null ? 1.0F : p.getCurrentPlayerStrVsBlock(b);
                } catch (Throwable t) {
                        return 1.0F;
                }
        }

                                                                                         
                                                                             
                                                                                 
                                                                                   
                                                                             

        public static int getTEX(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.x;
        }

        public static int getTEY(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.y;
        }

        public static int getTEZ(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.z;
        }

           
                                                                           
                                                                         
                                                                            
                                                                     
                                         
           
        public static net.minecraft.core.world.World getTEWorld(net.minecraft.core.block.entity.TileEntity te) {
                return te == null ? null : te.worldObj;
        }

                                                                                 
                                                                               
                                                                                 
                                                                             
                                                                             
                                                                            
                                                                           
                                             

        public static int jetpackCeilingFuel() {
                return scaledCeiling(1.0f);
        }

        public static int jetpackCeilingElectric() {
                return scaledCeiling(0.78125f);
        }

        private static int scaledCeiling(float ratio) {
                try {
                        Object mc = Class.forName("net.minecraft.client.Minecraft")
                                        .getMethod("getMinecraft").invoke(null);
                        java.lang.reflect.Field wf = null;
                        for (java.lang.reflect.Field f : mc.getClass().getFields()) {
                                if (net.minecraft.core.world.World.class.isAssignableFrom(f.getType())) {
                                        wf = f;
                                        break;
                                }
                        }
                        if (wf != null) {
                                net.minecraft.core.world.World w = (net.minecraft.core.world.World) wf.get(mc);
                                if (w != null) {
                                        int h = w.getHeightBlocks();
                                        if (h > 128) return Math.max(128, (int) (h * ratio));
                                }
                        }
                } catch (Throwable ignored) {
                }
                return (int) (128 * ratio);
        }
}
