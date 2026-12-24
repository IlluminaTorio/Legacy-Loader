package net.minecraft.src;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.bridge.LegacyContentRegistryBridge;

import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;

import java.util.Random;

   
                                                                     
                                                                            
                                                                        
  
                                                                            
                                                                          
                                                                             
                                              
  
                                                                       
                                                                            
   
public class Block extends BlockLogic implements net.minecraft.core.item.IBonemealable {
                                                                           
                                                                        
                                                                      
                                                                          
        public static boolean disableValidation=false;

                                                                                     
        public static boolean SNAPSHOT = true;

        public final int legacyId;
                                              
        public final boolean vanillaStatic;

                                                                                    
                                                                               
        public static java.util.ArrayList<Integer> trunkList=new java.util.ArrayList<>(java.util.List.of(17));
        public static final Block[] blocksList = new Block[32768];
        public static boolean[] opaqueCubeLookup = new boolean[32768];
        public static int[] lightValue = new int[32768];
        public static int[] lightOpacity = new int[32768];
        public static boolean[] tickOnLoad = new boolean[32768];
        public static boolean[] isBlockContainer = new boolean[32768];
        public static boolean[] canBlockGrass = new boolean[32768];
        public static boolean[] setNeighborNotifyOnMetadataChange = new boolean[32768];

        public int blockID;
        public Material blockMaterial;
        public float blockHardness;
        public float blockResistance;
        public int blockIndexInTexture;
        public String textureFile;
        public String blockName;
        public float blockLightValue;
        public int blockLightOpacity;
        public boolean blockTickOnLoad;
        public boolean enableStats = true;
        public boolean blockIsContainer;
        public StepSound stepSound;
        public double minX, minY, minZ, maxX = 1.0, maxY = 1.0, maxZ = 1.0;
        public float slipperiness = 0.6F;
        public boolean usesNeighborBrightness;

                                                                                   

                                                                       
        public Block(int id, Material material) {
                this(id, material, false);
        }

                                                                                  
        public Block(int id, int textureIndex, Material material) {
                this(id, material, false);
                this.blockIndexInTexture = textureIndex;
        }

                                                                                               
        public Block(int id, int textureIndex) {
                this(id, Material.rock, false);
                this.blockIndexInTexture = textureIndex;
        }

           
                                                                           
                                                            
                                                                        
                                                                     
                                                                          
                                                                 
           
        public Block(int id, int textureIndex, boolean lazy) {
                this(id, textureIndex);
        }

           
                                                                              
                                                                             
                                                     
                                                                            
                                                                       
                                                                       
           
        public Block legacyStairBase;
        public Block(int id, Block source) {
                this(id, source == null || source.blockMaterial == null ? Material.rock : source.blockMaterial);
                this.legacyStairBase=source;
                if (source != null) {
                        this.blockHardness = source.blockHardness;
                        this.blockResistance = source.blockResistance / 3.0F;
                        this.stepSound = source.stepSound;
                        this.blockIndexInTexture = source.blockIndexInTexture;
                }
        }

           
                                                                                 
                                                                             
                                                                          
                                                                         
           
        public Block(int id, int textureIndex, EnumMobType mobType, Material material) {
                this(id, textureIndex, material);
        }

                                                                              
        public Block(int id, int textureIndex, Material material, boolean vanillaStyle) {
                this(id, textureIndex, material);
        }

                                                                                     
        public Block(int id, Material material, boolean vanillaStyle) {
                super(snapshotPath(id, vanillaStyle) ? null : LegacyContentRegistryBridge.createBlockWrapper(id),
                        Material.engineMaterial(material));
                this.vanillaStatic = SNAPSHOT || vanillaStyle;
                if (id > 0) this.blockID = id;
                this.blockMaterial = material;
                this.stepSound = soundPowderFootstep;
                this.legacyId = id;
                if (!this.vanillaStatic) {
                                                                                     
                        LegacyContentRegistryBridge.setPendingLogic(id, this);
                        BridgeRuntime.shimTrackHookBlock(this, id, LegacyContentRegistryBridge.allocBlockId(id));
                                                                                        
                                                                               
                                                                                 
                        if (id > 0 && id < blocksList.length) {
                                blocksList[id] = this;
                        }
                } else if (SNAPSHOT && id > 0 && id < blocksList.length && blocksList[id] == null) {
                        blocksList[id] = this;
                }
        }

        private static boolean snapshotPath(int id, boolean vanillaStyle) {
                return vanillaStyle || SNAPSHOT || id <= 0;
        }

                                                              
        private static void endSnapshot() {
                                                                     
                                                                           
                                                                         
                                                      
                                                                             
                                                                         
                                                                           
                                                                           
                                                              
                                                                           
                                                                            
                setMaterial(planks, Material.wood);
                setMaterial(wood, Material.wood);
                setMaterial(bookShelf, Material.wood);
                setMaterial(stairCompactPlanks, Material.wood);
                setMaterial(chest, Material.wood);
                setMaterial(workbench, Material.wood);
                setMaterial(doorWood, Material.wood);
                setMaterial(fence, Material.wood);
                setMaterial(trapDoor, Material.wood);
                setMaterial(music, Material.wood);
                setMaterial(jukebox, Material.wood);
                setMaterial(field_wood, Material.wood);
                setMaterial(minecartCrate, Material.wood);
                setMaterial(leaves, Material.leaves);
                setMaterial(glass, Material.glass);
                setMaterial(cloth, Material.cloth);
                setMaterial(sapling, Material.plants);
                setMaterial(tallGrass, Material.plants);
                setMaterial(deadBush, Material.plants);
                setMaterial(plantYellow, Material.plants);
                setMaterial(plantRed, Material.plants);
                setMaterial(mushroomBrown, Material.plants);
                setMaterial(mushroomRed, Material.plants);
                setMaterial(reed, Material.plants);
                setMaterial(tnt, Material.tnt);
                setMaterial(pumpkin, Material.pumpkin);
                setMaterial(pumpkinLantern, Material.pumpkin);
                setMaterial(cactus, Material.cactus);
                setMaterial(blockClay, Material.clay);
                setMaterial(snow, Material.builtSnow);
                setMaterial(blockSnow, Material.snow);
                setMaterial(ice, Material.ice);
                setMaterial(slowSand, Material.sand);
                setMaterial(sand, Material.sand);
                setMaterial(gravel, Material.sand);
                setMaterial(sponge, Material.sponge);
                setMaterial(web, Material.web);
                setMaterial(ladder, Material.circuits);
                setMaterial(rail, Material.circuits);
                setMaterial(railPowered, Material.circuits);
                setMaterial(railDetector, Material.circuits);
                setMaterial(torchWood, Material.circuits);
                setMaterial(redstoneWire, Material.circuits);
                setMaterial(lockedChest, Material.rock);
                                                                                           
                assignStock(1, Material.rock, 1);
                assignStock(2, Material.grassMaterial, 3);
                assignStock(3, Material.ground, 2);
                assignStock(4, Material.rock, 16);
                assignStock(5, Material.wood, 4);
                assignStock(6, Material.plants, 15);
                assignStock(7, Material.rock, 17);
                assignStock(8, Material.water, 205);
                assignStock(9, Material.water, 205);
                assignStock(10, Material.lava, 237);
                assignStock(11, Material.lava, 237);
                assignStock(12, Material.sand, 18);
                assignStock(13, Material.sand, 19);
                assignStock(14, Material.rock, 32);
                assignStock(15, Material.rock, 33);
                assignStock(16, Material.rock, 34);
                assignStock(17, Material.wood, 20);
                assignStock(18, Material.leaves, 52);
                assignStock(19, Material.sponge, 48);
                assignStock(20, Material.glass, 49);
                assignStock(21, Material.rock, 160);
                assignStock(22, Material.rock, 144);
                assignStock(23, Material.rock, 45);
                assignStock(24, Material.rock, 192);
                assignStock(25, Material.wood, 74);
                assignStock(26, Material.cloth, 134);
                assignStock(27, Material.circuits, 179);
                assignStock(28, Material.circuits, 195);
                assignStock(29, Material.piston, 106);
                assignStock(30, Material.web, 11);
                assignStock(31, Material.plants, 39);
                assignStock(32, Material.plants, 55);
                assignStock(33, Material.piston, 107);
                assignStock(34, Material.piston, 107);
                assignStock(35, Material.cloth, 64);
                assignStock(36, Material.piston, 0);
                assignStock(37, Material.plants, 13);
                assignStock(38, Material.plants, 12);
                assignStock(39, Material.plants, 29);
                assignStock(40, Material.plants, 28);
                assignStock(41, Material.iron, 23);
                assignStock(42, Material.iron, 22);
                assignStock(43, Material.rock, 6);
                assignStock(44, Material.rock, 6);
                assignStock(45, Material.rock, 7);
                assignStock(46, Material.tnt, 8);
                assignStock(47, Material.wood, 35);
                assignStock(48, Material.rock, 36);
                assignStock(49, Material.rock, 37);
                assignStock(50, Material.circuits, 80);
                assignStock(51, Material.fire, 31);
                assignStock(52, Material.rock, 65);
                assignStock(53, Material.wood, 4);
                assignStock(54, Material.wood, 26);
                assignStock(55, Material.circuits, 164);
                assignStock(56, Material.rock, 50);
                assignStock(57, Material.iron, 24);
                assignStock(58, Material.wood, 59);
                assignStock(59, Material.plants, 88);
                assignStock(60, Material.ground, 87);
                assignStock(61, Material.rock, 45);
                assignStock(62, Material.rock, 45);
                assignStock(63, Material.wood, 4);
                assignStock(64, Material.wood, 97);
                assignStock(65, Material.circuits, 83);
                assignStock(66, Material.circuits, 128);
                assignStock(67, Material.rock, 16);
                assignStock(68, Material.wood, 4);
                assignStock(69, Material.circuits, 96);
                assignStock(70, Material.rock, 1);
                assignStock(71, Material.iron, 98);
                assignStock(72, Material.wood, 4);
                assignStock(73, Material.rock, 51);
                assignStock(74, Material.rock, 51);
                assignStock(75, Material.circuits, 115);
                assignStock(76, Material.circuits, 99);
                assignStock(77, Material.circuits, 1);
                assignStock(78, Material.snowLayer, 66);
                assignStock(79, Material.ice, 67);
                assignStock(80, Material.builtSnow, 66);
                assignStock(81, Material.cactus, 70);
                assignStock(82, Material.clay, 72);
                assignStock(83, Material.plants, 73);
                assignStock(84, Material.wood, 74);
                assignStock(85, Material.wood, 4);
                assignStock(86, Material.pumpkin, 102);
                assignStock(87, Material.rock, 103);
                assignStock(88, Material.sand, 104);
                assignStock(89, Material.rock, 105);
                assignStock(90, Material.portal, 14);
                assignStock(91, Material.pumpkin, 102);
                assignStock(92, Material.cakeMaterial, 121);
                assignStock(93, Material.circuits, 6);
                assignStock(94, Material.circuits, 6);
                assignStock(95, Material.wood, 26);
                assignStock(96, Material.wood, 84);
                SNAPSHOT = false;
        }

        private static void assignStock(int id,Material material,int sprite){
                Block b=blocksList[id];if(b!=null&&b.vanillaStatic){b.blockMaterial=material;b.blockIndexInTexture=sprite;}
        }

                                                            
        private static void setMaterial(Block b, Material m) {
                if (b != null) b.blockMaterial = m;
        }

                                                                                    

                                                                     
        public net.minecraft.core.block.Block handle() {
                return this.block;
        }

        @Override
        public void initializeBlock() {
                                                                         
        }

                                                                                    

        @Override
        public void onPlacedByWorld(World world, TilePosc pos) {
                                                                           
                                                                            
                                                                             
                                                                               
                                                                             
                                                                            
                                                                        
                if (lb$placementDedup(world, pos)) return;
                                                                           
                                                                              
                                                                          
                if(com.legacybridge.LegacyNamekDimension.ignite(this,world,pos.x(),pos.y(),pos.z()))return;
                onBlockAdded(world, pos.x(), pos.y(), pos.z());
                if (this.blockIsContainer || this instanceof BlockContainer) {
                                                                             
                                                                                
                                                                                
                                                                         
                        TileEntity te;
                        try {
                                int meta = world.getBlockData(pos);
                                te = ((BlockContainer) this).getBlockEntity(meta);
                        } catch (Throwable t) {
                                te = legacyGetBlockEntity();
                        }
                        if (te != null) {
                                try {
                                        te.tilePos = new TilePos(pos.x(), pos.y(), pos.z());
                                        te.worldObj = world;
                                } catch (Throwable ignored) {
                                }
                                world.setTileEntity(new TilePos(pos.x(), pos.y(), pos.z()), te);
                                                                                 
                                                                                
                                                                              
                                                                               
                                                                             
                                try {
                                        world.markBlockNeedsUpdate(new TilePos(pos.x(), pos.y(), pos.z()));
                                } catch (Throwable ignored) {
                                }
                        }
                }
        }

                                                                           
                                                                            
                                                                                
        private static final java.util.Map<String, Long> lb$PlaceDedup =
                        new java.util.concurrent.ConcurrentHashMap<String, Long>();
        private static final long lb$PlaceDedupTtlMs = 2000;

        private boolean lb$placementDedup(World world, TilePosc pos) {
                try {
                        long now = System.currentTimeMillis();
                        if (lb$PlaceDedup.size() > 4096) {
                                java.util.Iterator<java.util.Map.Entry<String, Long>> it =
                                                lb$PlaceDedup.entrySet().iterator();
                                while (it.hasNext()) {
                                        java.util.Map.Entry<String, Long> e = it.next();
                                        if (now - e.getValue() > lb$PlaceDedupTtlMs) it.remove();
                                }
                                if (lb$PlaceDedup.size() > 4096) lb$PlaceDedup.clear();
                        }
                        String key = lb$placementKey(world,pos);
                        Long prev = lb$PlaceDedup.put(key, now);
                        return prev != null && (now - prev) <= lb$PlaceDedupTtlMs;
                } catch (Throwable t) {
                        return false;
                }
        }

        private String lb$placementKey(World world, TilePosc pos) {
                return System.identityHashCode(world) + "|" + pos.x() + "|"
                                + pos.y() + "|" + pos.z() + "|" + this.blockID;
        }

        @Override
        public void onRemoved(World world, TilePosc pos, int data) {
                lb$PlaceDedup.remove(lb$placementKey(world,pos));
                                                                         
                                                                        
                                                                           
                                                                              
                if (world.getBlockType(pos) != handle()) {
                        onBlockRemoval(world,pos.x(),pos.y(),pos.z());
                        if(com.legacybridge.LegacyE22Compat.isTrunk(handle()))com.legacybridge.LegacyE22Compat.markAdjacentLeaves(world,pos);
                }
                super.onRemoved(world,pos,data);
        }

        @Override
        public void onPlacedByMob(World world, TilePosc pos, Side side, net.minecraft.core.entity.Mob mob, double xOff, double yOff) {
                                                                         
                                                                          
                                                                           
                                                                          
                                                                      
                                                                          
                                                                            
                                                                  
                                                                             
                                                                            
                                                                           
                                                                            
                lb$PlaceDedup.remove(lb$placementKey(world,pos));
                onPlacedByWorld(world, pos);
                boolean dbg = Boolean.getBoolean("legacybridge.debug");
                if (dbg) {
                        com.legacybridge.Logger.info("[shim] onPlacedByMob " + getClass().getSimpleName()
                                        + " at " + pos + " mob=" + (mob == null ? "null" : mob.getClass().getSimpleName())
                                        + " yaw=" + (mob == null ? "?" : String.valueOf(yawOf(mob))));
                }
                try {
                                                                         
                                                                             
                                                                        
                                                                         
                        onBlockPlaced(world,pos.x(),pos.y(),pos.z(),side.id);
                                                                                      
                                                                                                 
                        Block previousGate=GATE_DROP_SUPPRESS.get();
                        boolean creativeGate=com.legacybridge.AdvizeGateModels.isExactGate(this)
                                &&mob instanceof Player p&&!p.getGamemode().hasBlockConsumption();
                        if(creativeGate)GATE_DROP_SUPPRESS.set(this);
                        try{onBlockPlacedBy(world, pos.x(), pos.y(), pos.z(), mob);}
                        finally{if(creativeGate){if(previousGate==null)GATE_DROP_SUPPRESS.remove();
                                  else GATE_DROP_SUPPRESS.set(previousGate);}}
                        if (dbg) {
                                Object te = world.getTileEntity(pos);
                                String fc = "?";
                                if (te != null) {
                                        try {
                                                fc = String.valueOf(te.getClass().getField("facing").get(te));
                                        } catch (Throwable ignored) {
                                        }
                                }
                                com.legacybridge.Logger.info("[shim] after onBlockPlacedBy: te="
                                                + (te == null ? "null" : te.getClass().getSimpleName())
                                                + " facing=" + fc);
                        }
                } catch (Throwable t) {
                        if (tickErrCount++ < 3) {
                                com.legacybridge.Logger.warn("[guard] onBlockPlacedBy failed for "
                                                + this.getClass().getName() + ": " + t);
                        }
                }
                com.legacybridge.LegacyTrapdoorsCompat.update(this,world,pos);
        }

        @Override
        public void onPlacedOnSide(World world,TilePosc pos,Side side,double xOff,double yOff) {
                onPlacedByWorld(world,pos);
                onBlockPlaced(world,pos.x(),pos.y(),pos.z(),side.id);
        }

        private static float yawOf(net.minecraft.core.entity.Mob mob) {
                try {
                        return mob.getClass().getField("yRot").getFloat(mob);
                } catch (Throwable t) {
                        return -1f;
                }
        }

        @Override
        public void onNeighborChanged(World world, TilePosc pos, net.minecraft.core.block.Block neighbor) {
                if(com.legacybridge.LegacyWecraftCompat.burnerNeighbor(this,world,pos))return;
                                                                               
                                                      
                try {
                        int oldId=neighbor==null?0:com.legacybridge.LegacyIdMap.legacyBlockId(neighbor);
                        if(com.legacybridge.LegacyLightPillarsCompat.powerNeighbor(this,neighbor))oldId=0;
                        onNeighborBlockChange(world, pos.x(), pos.y(), pos.z(), oldId<0?neighbor.id():oldId);
                } catch (Throwable t) {
                        if (tickErrCount++ < 3) {
                                com.legacybridge.Logger.warn("[guard] onNeighborBlockChange failed for "
                                                + getClass().getName() + ": " + t);
                        }
                }
                com.legacybridge.LegacyTrapdoorsCompat.update(this,world,pos);
        }

        @Override
        public boolean onInteracted(World world, TilePosc pos, Player player, Side side, double hx, double hy) {
                com.legacybridge.Logger.info("[gui] Block.onInteracted " + getClass().getName()
                        + " at " + pos + " isClientSide=" + world.isClientSide);
                var pillarOpen=com.legacybridge.LegacyLightPillarsGui.openServer(this,world,pos,player);
                if(pillarOpen!=null)return pillarOpen;
                var steelOpen=com.legacybridge.LegacySteelChestCompat.open(this,world,pos,player);
                if(steelOpen!=null)return steelOpen;
                var armorStandOpen=com.legacybridge.LegacyArmorStandCompat.openServer(this,world,pos,player);
                if(armorStandOpen!=null)return armorStandOpen;
                var shelfOpen=com.legacybridge.LegacyShelfCompat.openServer(this,world,pos,player);
                if(shelfOpen!=null)return shelfOpen;
                var previous=com.legacybridge.bridge.LegacyEngineBridge.beginHeldInteraction(player);
                try{return blockActivated(world,pos.x(),pos.y(),pos.z(),player,side.id,hx,hy);}
                finally{com.legacybridge.bridge.LegacyEngineBridge.endHeldInteraction(previous);}
        }

        @Override
        public void updateTick(World world, TilePosc pos, Random random, boolean scheduled) {
                                                                                  
                                                                           
                                                                           
                                                                              
                                                                             
                                                             
                try {
                        updateTick(world, pos.x(), pos.y(), pos.z(), random);
                } catch (Throwable t) {
                        if (tickErrCount++ < 3) {
                                com.legacybridge.Logger.warn("[guard] updateTick failed for "
                                                + getClass().getName() + ": " + t);
                        }
                }
        }

        @Override
        public void animationTick(World world, TilePosc pos, Random random) {
                                                                                
                                                                                
                                                                            
                                                                             
                try {
                        randomDisplayTick(world, pos.x(), pos.y(), pos.z(), random);
                } catch (Throwable t) {
                        if (tickErrCount++ < 3) {
                                com.legacybridge.Logger.warn("[guard] randomDisplayTick failed for "
                                                + getClass().getName() + ": " + t);
                        }
                }
        }

                                                       
        private int tickErrCount;

        @Override
        public void onEntityCollision(World world, TilePosc pos, Entity entity) {
                if(com.legacybridge.LegacyNamekDimension.isPortal(handle()))return;
                onEntityCollidedWithBlock(world, pos.x(), pos.y(), pos.z(), entity);
        }

        @Override
        public ItemStack[] getBreakResult(World world, EnumDropCause cause, TilePosc pos, int meta, TileEntity te) {
                var discoDrop=com.legacybridge.LegacyDiscoTorchCompat.exactDrop(this);
                if(discoDrop!=null)return new ItemStack[]{discoDrop};
                var shelfPick=cause==EnumDropCause.PICK_BLOCK?com.legacybridge.LegacyShelfCompat.pick(this,meta):null;
                if(shelfPick!=null)return shelfPick;
                var fancyDrop=cause==EnumDropCause.PICK_BLOCK?com.legacybridge.LegacyFancyPackCompat.rotatedPick(this,meta):null;
                if(fancyDrop!=null)return fancyDrop;
                var superSlopePick=cause==EnumDropCause.PICK_BLOCK?com.legacybridge.LegacySuperSlopesCompat.rotatedPick(this,meta):null;
                if(superSlopePick!=null)return superSlopePick;
                var ceilingPick=cause==EnumDropCause.PICK_BLOCK?com.legacybridge.LegacyCeilingStairsCompat.rotatedPick(this,meta):null;
                if(ceilingPick!=null)return ceilingPick;
                var moreOresStock=com.legacybridge.LegacyMoreOresLavaCompat.stockDrops(this,world,cause);
                if(moreOresStock!=null)return moreOresStock;
                                                                      
                                                                              
                                                                          
                                                                            
                                         
                if (cause != EnumDropCause.PICK_BLOCK && lb$legacyDestroyOverridden() && !getClass().getName().equals("BlockNetherCrops")
                        && !com.legacybridge.LegacyRegenOresCompat.normalDrop(getClass())
                        && !com.legacybridge.LegacyZiplineCompat.tensile(this)) {
                        return new ItemStack[0];
                }
                                                                                
                                                                             
                                                                        
                if (cause == EnumDropCause.PICK_BLOCK) {
                        try {
                                net.minecraft.core.block.Block h = handle();
                                if (h != null) {
                                        Integer damage = com.legacybridge.LegacyContentRegistry.pickDamageForMetadata(h, meta);
                                        if (damage != null) return new ItemStack[]{new ItemStack(h, 1, damage)};
                                        return new ItemStack[]{h.getDefaultStack()};
                                }
                        } catch (Throwable ignored) {
                        }
                }
                                                                           
                                                                             
                                                                              
                                                                            
                if(cause!=EnumDropCause.PICK_BLOCK){
                        var bankOne=com.legacybridge.LegacyMoreOresCompat.bankOneDrops(this,meta);
                        if(bankOne!=null)return bankOne;
                }
                if(legacyStairBase!=null&&cause!=EnumDropCause.PICK_BLOCK){
                        var base=legacyStairBase.vanillaStatic?(net.minecraft.core.block.Block<?>)com.legacybridge.VanillaBlocks.byLegacyId(legacyStairBase.legacyId):legacyStairBase.handle();
                        if(base!=null&&base!=handle())return base.getBreakResult(world,cause,pos,0,te);
                }
                if(cause!=EnumDropCause.PICK_BLOCK){var individual=com.legacybridge.LegacyWillyCompat.drops(this,world,meta);if(individual!=null)return individual;}
                var aetherLogs=com.legacybridge.LegacyAetherHarvest.logDrops(getClass().getName(),handle(),world,meta,cause);
                if(aetherLogs!=null)return aetherLogs;
                var selected = com.legacybridge.LegacyDropProvenance.query(()->idDropped(meta,world.rand));
                int id = selected.id();
                int qty = quantityDropped(world.rand);
                int damage=damageDropped(meta);
                var aether=com.legacybridge.LegacyAetherHarvest.adjust(getClass().getName(),meta,qty,damage,cause);
                qty=aether.count();damage=aether.meta();
                if (id <= 0 || qty <= 0) return new ItemStack[0];
                if(selected.exact()){var exact=selected.stack(qty,damage);return exact==null?new ItemStack[0]:new ItemStack[]{exact};}
                com.legacybridge.LegacyModContainer owner =
                                com.legacybridge.BridgeRuntime.ownerOfClass(getClass().getName());
                String namespace = owner == null ? null : owner.id;
                                                                          
                                                                              
                                                                              
                                                                                 
                Object droppedBlock = com.legacybridge.LegacyIdMap.blockHandleById(namespace, id);
                if (droppedBlock instanceof net.minecraft.core.block.Block<?> nativeDrop) {
                        net.minecraft.core.item.Item nativeItem = net.minecraft.core.item.Item.getItem(nativeDrop.id());
                        if (nativeItem != null) return new ItemStack[]{new ItemStack(nativeDrop, qty, damage)};
                }
                Object item = com.legacybridge.LegacyIdMap.itemById(namespace, id);
                if(item==null&&id<256){
                        Object stock=com.legacybridge.VanillaBlocks.byLegacyId(id);
                        if(stock instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null) {
                                var variant=com.legacybridge.LegacyVanillaVariants.itemTarget(id,damage);
                                if(variant!=null&&variant.asItem()!=null)return new ItemStack[]{new ItemStack(variant,qty,0)};
                                return new ItemStack[]{new ItemStack(actual,qty,damage)};
                        }
                }
                if (item == null) item = com.legacybridge.VanillaItems.byLegacyId(id);
                if (item == null && !com.legacybridge.LegacyIdMap.itemIdConflicted(id)) {
                        item = com.legacybridge.LegacyIdMap.itemById(id);
                }
                if (item instanceof net.minecraft.src.Item) {
                        item = ((net.minecraft.src.Item) item).toCore();
                }
                if (item instanceof net.minecraft.core.item.Item nativeItem
                                && nativeItem.id >= 0 && nativeItem.id < net.minecraft.core.item.Item.itemsList.length
                                && net.minecraft.core.item.Item.itemsList[nativeItem.id] == nativeItem) {
                        return new ItemStack[]{new ItemStack(nativeItem, qty, damage)};
                }
                net.minecraft.core.block.Block b = world.getBlockType(new TilePos(pos.x(), pos.y(), pos.z()));
                return b == null || net.minecraft.core.item.Item.getItem(b.id()) == null
                        ? new ItemStack[0] : new ItemStack[]{new ItemStack(b, qty, damage)};
        }

                                                                                    

                                                                                   
                                                                                
        private static final java.util.Map<net.minecraft.core.block.Block, Block> SHIM_CACHE =
                new java.util.concurrent.ConcurrentHashMap<net.minecraft.core.block.Block, Block>();

        public static Block shimOf(net.minecraft.core.block.Block handle) {
                if (handle == null) return null;
                Block s = SHIM_CACHE.get(handle);
                if (s != null) return s;
                int lid = com.legacybridge.LegacyIdMap.legacyBlockId(handle);
                int engineId = engineIdOf(handle);
                                                                                  
                                                                          
                                                                                  
                                                                             
                                                                                 
                                                                                
                                                                             
                                                                   
                boolean realMapping = lid > 0 && lid != engineId;
                if (!realMapping) {
                                                                               
                                                        
                        realMapping = com.legacybridge.VanillaBlocks.legacyIdOf(handle) > 0;
                }
                if (realMapping && lid > 0 && lid < blocksList.length && blocksList[lid] != null) {
                        SHIM_CACHE.put(handle, blocksList[lid]);
                        return blocksList[lid];
                }
                                                                               
                                                                               
                                                                             
                                                           
                Block family = woodFamilyShim(handle);
                if (family != null) {
                        SHIM_CACHE.put(handle, family);
                        return family;
                }
                if (lid > 0 && lid < blocksList.length && blocksList[lid] != null) {
                        SHIM_CACHE.put(handle, blocksList[lid]);
                        return blocksList[lid];
                }
                s = new Block(-1, null, true);
                SHIM_CACHE.put(handle, s);
                return s;
        }

                                                                                
        private static int engineIdOf(net.minecraft.core.block.Block handle) {
                try {
                        return handle.id();
                } catch (Throwable t) {
                        return -1;
                }
        }

                                                                       
                                                                     
                                                               
        private static Block woodFamilyShim(net.minecraft.core.block.Block handle) {
                try {
                        Object material = handle.getMaterial();
                        boolean leaves = isBtaMaterial(material, "LEAVES");
                        boolean wood = isBtaMaterial(material, "WOOD");
                        if (!leaves && !wood) return null;
                        String nsid = String.valueOf(handle.namespaceId());
                        if (leaves && nsid.contains("leaves")) return blocksList[18] != null ? blocksList[18] : null;
                        if (nsid.contains("bookshelf")) return blocksList[47];
                        if (nsid.contains("chest")) return blocksList[54];
                        if (nsid.contains("log")) return blocksList[17];
                        if (nsid.contains("workbench") || nsid.contains("crafting")) return blocksList[58];
                        if (nsid.contains("fence")) return blocksList[85];
                        if (nsid.contains("door")) return blocksList[64];
                        if (nsid.contains("planks") || nsid.contains("slab") || nsid.contains("stairs")) {
                                return blocksList[5];
                        }
                        if (wood) return blocksList[5];
                        if (leaves) return blocksList[18] != null ? blocksList[18] : null;
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static boolean isBtaMaterial(Object material, String field) {
                try {
                        Class<?> c = Class.forName("net.minecraft.core.block.material.Materials");
                        return material == c.getField(field).get(null);
                } catch (Throwable t) {
                        return false;
                }
        }

        public TileEntity legacyGetBlockEntity() {
                return getBlockEntity();
        }

        public TileEntity getBlockEntity() {
                return null;
        }

        public void onBlockAddedLegacy(World world, int x, int y, int z) {
        }

        public void onBlockAdded(World world, int x, int y, int z) {
                onBlockAddedLegacy(world, x, y, z);
        }

        public void onNeighborBlockChange(World world, int x, int y, int z, int blockId) {
        }

        public boolean blockActivated(World world, int x, int y, int z, Player player, int side, double hitX, double hitY) {
                                                                             
                return blockActivated(world, x, y, z, player);
        }

                                                                              
        public boolean blockActivated(World world, int x, int y, int z, Player player) {
                return false;
        }

        public void updateTick(World world, int x, int y, int z, Random random) {
        }

        public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        }

        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        }

        public int idDropped(int meta, Random random, int fortune) {
                                                                           
                                                                             
                                                                                  
                if(vanillaStatic){int drop=com.legacybridge.LegacyVanillaDropQuery.id(legacyId,random);if(drop>=0)return drop;}
                com.legacybridge.LegacyContentRegistry.PendingBlock registered = com.legacybridge.LegacyContentRegistry.blockOf(this);
                return registered != null && registered.registered && registered.btaBlock == handle() ? blockID : 0;
        }

        public int quantityDropped(Random random) {
                if(vanillaStatic){int count=com.legacybridge.LegacyVanillaDropQuery.count(legacyId,random);if(count>=0)return count;}
                return 1;
        }

        public int damageDropped(int meta) {
                if(vanillaStatic&&legacyId==21)return 4;
                if(com.legacybridge.LegacyZiplineCompat.tensile(this))return 0;
                if(com.legacybridge.LegacyArmorStandCompat.ownsBlock(this))return 0;
                if(com.legacybridge.LegacyTrapdoorsCompat.dropDamageZero(this))return 0;
                if(com.legacybridge.LegacyOreHostCompat.tagged(this))return 0;
                if(com.legacybridge.LegacyOneWayGlassCompat.exactBlock(this))return 0;
                if(com.legacybridge.LegacyLampCompat.kind(this)!=0)return 0;
                if(com.legacybridge.LegacyLightSensorCompat.exactBlock(this))return 0;
                                                                             
                                                                               
                if(getClass().getName().equals("BlockPamCottonCrop")||getClass().getName().equals("BlockPamCandleberryCrop")||getClass().getName().equals("BlockGlowstoneTorch")||getClass().getName().equals("BlockBoneTorch")||getClass().getName().equals("BlockCropMalt")||getClass().getName().equals("BlockCropRice"))return 0;
                return meta;
        }

        public Block setHardness(float hardness) {
                this.blockHardness = hardness;
                try { var actual=lightPropertyTarget(); if(actual!=null)actual.withHardness(hardness); } catch (Throwable ignored) {}
                return this;
        }

        public Block setBlockUnbreakable() {
                this.blockHardness = -1.0F;
                try { var actual=lightPropertyTarget(); if(actual!=null)actual.withHardness(-1.0F); } catch (Throwable ignored) {}
                return this;
        }

        public Block setResistance(float resistance) {
                this.blockResistance = resistance * 3.0F;
                try { var actual=lightPropertyTarget(); if(actual!=null)actual.withBlastResistance(this.blockResistance); } catch (Throwable ignored) {}
                return this;
        }

                                                                           
                                                                            
                                                                               
        private net.minecraft.core.block.Block<?> lightPropertyTarget(){
                if(this.block!=null)return this.block;
                if(vanillaStatic&&com.legacybridge.BridgeRuntime.owner(null)!=null){
                        Object b=com.legacybridge.VanillaBlocks.byLegacyId(legacyId);
                        if(b instanceof net.minecraft.core.block.Block<?> actual)return actual;
                                                                                         
                        if(BTA_OPAQUE.containsKey(legacyId))return net.minecraft.core.block.Blocks.getBlock(legacyId);
                }
                return null;
        }
        public Block setLightValue(float value) {
                this.blockLightValue = value;
                                                                               
                                                                               
                                                                              
                                                                               
                                                                              
                                                                           
                                               
                try { var actual=lightPropertyTarget();if(actual!=null)actual.withLightEmission(value); } catch (Throwable ignored) {}
                return this;
        }

        public Block setLightOpacity(int opacity) {
                this.blockLightOpacity = opacity;
                try{var actual=lightPropertyTarget();if(actual!=null)actual.withLightBlock(Math.max(0,Math.min(15,opacity)));}catch(Throwable ignored){}
                return this;
        }

        public Block setStepSound(StepSound sound) {
                this.stepSound = sound;
                return this;
        }

        public Block setTickOnLoad(boolean flag) {
                this.blockTickOnLoad = flag;
                this.propagateTicking();
                return this;
        }

        public Block setTickRandomly(boolean randomly) {
                this.blockTickOnLoad = this.blockTickOnLoad || randomly;
                this.propagateTicking();
                return this;
        }

                                                                            
                                                                          
                                                       
        private void propagateTicking() {
                if (!this.blockTickOnLoad) {
                        return;
                }
                try {
                        net.minecraft.core.block.Block core = lb$handleBlock();
                        if (core != null) {
                                core.setTicking(true);
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                            
        public net.minecraft.core.block.Block lb$handleBlock() {
                try {
                        Object o = getShimFieldThis("block");
                        if (o instanceof net.minecraft.core.block.Block) {
                                return (net.minecraft.core.block.Block) o;
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

                                                                               
                                                                          
                                                                             
        public boolean onBonemealUsed(net.minecraft.core.item.ItemStack stack,
                        net.minecraft.core.entity.player.Player player,
                        net.minecraft.core.world.World world, TilePosc pos,
                        net.minecraft.core.util.helper.Side side, double hx, double hy) {
                try {
                        for (java.lang.reflect.Method m : this.getClass().getMethods()) {
                                if (m.getName().equals("fertilize")) {
                                        Class<?>[] pt = m.getParameterTypes();
                                        if (pt.length == 4 && pt[0].getName().endsWith("World")) {
                                                Object r = m.invoke(this, world, pos.x(), pos.y(), pos.z());
                                                return r instanceof Boolean && (Boolean) r;
                                        }
                                }
                        }
                                                                                          
                                                                                          
                                                                        
                        if (this instanceof BlockFlower &&
                                getClass().getMethod("growTree", net.minecraft.core.world.World.class,
                                        int.class, int.class, int.class, Random.class).getDeclaringClass() != Block.class) {
                                if (world.isClientSide) return true;
                                growTree(world,pos.x(),pos.y(),pos.z(),world.rand);
                                                                                         
                                                                                         
                                if(stack!=null&&(player==null||player.getGamemode().hasBlockConsumption()))
                                    stack.stackSize--;
                                return true;
                        }
                        if (!(this instanceof BlockFlower)) return false;
                        int data = world.getBlockData(pos);
                        if (data >= 15) {
                                return false;
                        }
                        int next = data + 2 > 15 ? 15 : data + 2;
                        world.setBlockData((TilePosc) new TilePos(pos.x(), pos.y(), pos.z()), next);
                        return true;
                } catch (Throwable t) {
                        return false;
                }
        }

        private Object getShimFieldThis(String name) {
                Class<?> c = this.getClass();
                while (c != null && c != Object.class) {
                        try {
                            java.lang.reflect.Field f = c.getDeclaredField(name);
                            f.setAccessible(true);
                            return f.get(this);
                        } catch (NoSuchFieldException absent) {
                                            
                        } catch (Throwable t) {
                            return null;
                        }
                        c = c.getSuperclass();
                }
                return null;
        }

        public Block setBlockName(String name) {
                this.blockName = name;                                        
                                                                              
                com.legacybridge.LegacyContentRegistry.blockNamed(this, name);
                return this;
        }

                                                                        
        public String getBlockName() {
                if (blockName != null) return blockName;
                return "tile." + (vanillaStatic ? "minecraft" : "legacy") + "." + legacyId;
        }

           
                                                                                
                                                                         
                                                                  
                                                                           
                                                                           
                                                                             
                                                
           
        @Override
        public String getLanguageKey(int metadata) {
                                                                           
                                                                               
                                                                                 
                                                                           
                                                                               
                                                                                
                                                                           
                try {
                        if (BLOCK_NS_FIELD == null) {
                                BLOCK_NS_FIELD = getClass().getField("namespaceID");
                                                                               
                                if (BLOCK_NS_FIELD == null) BLOCK_NS_FIELD = findNsField(getClass());
                        }
                        if (BLOCK_NS_FIELD != null) {
                                Object nsid = BLOCK_NS_FIELD.get(this);
                                if (nsid != null) {
                                        String ns = (String) nsid.getClass().getMethod("namespace").invoke(nsid);
                                        if (ns != null && ns.length() > 0
                                                        && !"legacybridge".equals(ns)
                                                        && !"minecraft".equals(ns)) {
                                                return super.getLanguageKey(metadata);
                                        }
                                }
                        }
                } catch (Throwable ignored) {
                }
                String legacy = null;
                try {
                        legacy = getBlockName(metadata);
                } catch (Throwable ignored) {
                }
                if (legacy == null || legacy.length() == 0) legacy = this.blockName;
                if (legacy != null && legacy.length() > 0) {
                        com.legacybridge.LegacyContentRegistry.noteLegacyName(legacy);
                        return legacy;
                }
                return super.getLanguageKey(metadata);
        }

        private static java.lang.reflect.Field BLOCK_NS_FIELD;

        private static java.lang.reflect.Field findNsField(Class<?> c) {
                for (Class<?> k = c; k != null; k = k.getSuperclass()) {
                        try {
                                java.lang.reflect.Field f = k.getDeclaredField("namespaceID");
                                f.setAccessible(true);
                                return f;
                        } catch (NoSuchFieldException ignored) {
                        }
                }
                return null;
        }

                                                               
        public String getBlockName(int metadata) {
                return this.blockName;
        }

        public Block setUnlocalizedName(String name) {
                this.blockName = name;
                com.legacybridge.LegacyContentRegistry.blockNamed(this, name);
                return this;
        }

        public Block setRequiresSelfNotify() {
                return this;
        }

        public Block setRequiresNoSelfNotify() {
                return this;
        }

        public Block setTextureFile(String path) {
                this.textureFile = path;
                return this;
        }

        public boolean hasTileEntity(int meta) {
                return this.blockIsContainer || this instanceof BlockContainer;
        }

        public float getBlockHardness() {
                return this.blockHardness;
        }

                                                                                  
        public float getHardness() {
                return this.blockHardness;
        }

                                                              
        public String translateBlockName() {
                return this.blockName != null ? this.blockName : "block";
        }

                                            
        public boolean canCollideCheck(int meta, boolean fullCube) {
                return this.isCollidable();
        }

                                                                              
        public int idDropped(int meta, Random random) {
                return idDropped(meta, random, 0);
        }

                                                                             
        public void onBlockPlacedBy(net.minecraft.core.world.World world, int x, int y, int z,
                        net.minecraft.core.entity.Mob placer) {
                if(legacyStairBase!=null&&placer!=null){
                        int direction=((int)Math.floor(yawOf(placer)*4.0/360.0+0.5))&3;
                        world.setBlockData(new TilePos(x,y,z),new int[]{2,1,3,0}[direction]);
                        return;
                }
                onBlockPlacedBy(world, x, y, z, (net.minecraft.core.entity.Entity) placer);
        }

                                                                                 
                                                                          
        public void getCollidingBoundingBoxes(net.minecraft.core.world.World world, int x, int y, int z,
                        org.joml.primitives.AABBd bb, java.util.ArrayList<org.joml.primitives.AABBd> out) {
                                                                              
                                                                                 
                                                                            
                if(com.legacybridge.LegacyZiplineCompat.tensile(this)&&"BlockRope".equals(getClass().getName())&&getCollisionBoundingBoxFromPool(world,x,y,z)==null)return;

                if(legacyStairBase!=null){
                        for(var local:lb$stairBoxes(world.getBlockData(new TilePos(x,y,z)))){
                                var shifted=new org.joml.primitives.AABBd(local.minX()+x,local.minY()+y,local.minZ()+z,local.maxX()+x,local.maxY()+y,local.maxZ()+z);
                                if(bb==null||(shifted.minX<bb.maxX&&shifted.maxX>bb.minX&&shifted.minY<bb.maxY&&shifted.maxY>bb.minY&&shifted.minZ<bb.maxZ&&shifted.maxZ>bb.minZ))out.add(shifted);
                        }
                        return;
                }
                org.joml.primitives.AABBd own = new org.joml.primitives.AABBd(
                                x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
                if (bb != null && bb.minX < own.maxX && bb.maxX > own.minX
                                && bb.minY < own.maxY && bb.maxY > own.minY
                                && bb.minZ < own.maxZ && bb.maxZ > own.minZ) {
                        out.add(own);
                }
        }

                                                                          
        public boolean isIndirectlyPoweringTo(net.minecraft.core.world.World world, int x, int y, int z, int side) {
                if (!vanillaStatic || world == null || side < 0 || side > 5) return false;
                net.minecraft.core.world.pos.TilePos pos = new net.minecraft.core.world.pos.TilePos(x,y,z);
                net.minecraft.core.block.Block<?> b = world.getBlockType(pos);
                return b != null && b.isSignalSource() && b.isEmittingDirectSignal(world,pos,net.minecraft.core.util.helper.Side.fromId(side));
        }

                                                                
        public void setGraphicsLevel(boolean fancy) {
        }

                                                                                 
        public void growTree(net.minecraft.core.world.World world, int x, int y, int z, Random random) {
        }

        public int getLightValue() {
                return (int) this.blockLightValue;
        }

        public boolean isOpaqueCube() {
                if(legacyStairBase!=null)return false;
                                                                                  
                                                                           
                                                                                 
                                                                            
                                      
                String tag = lb$shapeTag();
                if (RAIL_SHAPE.equals(tag) || CROSS_SHAPE.equals(tag) || TORCH_SHAPE.equals(tag)) {
                        return false;
                }
                                                                               
                                                                               
                                                                          
                                                                            
                                                                        
                if (com.legacybridge.LegacyShapeRegistry.isNonOpaque(getClass())) {
                        return false;
                }
                                                                        
                                                                              
                                                                         
                Object mat = this.blockMaterial;
                if (mat == net.minecraft.src.Material.glass
                                || mat == net.minecraft.src.Material.ice) {
                        return false;
                }
                Boolean bta = BTA_OPAQUE.get(Integer.valueOf(this.blockID));
                if (bta != null) return bta.booleanValue();
                return true;
        }

                                                                             
                                                                           
                                                                          
                                                                        
        @Override
        public boolean isSolidRender() {
                if(com.legacybridge.LegacyWecraftCompat.nonCube(this))return false;
                Boolean bta = BTA_OPAQUE.get(Integer.valueOf(this.blockID));
                if (bta != null) return bta.booleanValue();
                if (!this.vanillaStatic) return isOpaqueCube();
                return super.isSolidRender();
        }

                                                                                    
        public static final java.util.Map<Integer, Boolean> BTA_OPAQUE =
                        new java.util.concurrent.ConcurrentHashMap<Integer, Boolean>();

                                                                                  
          
                                                                        
                                                                          
                                                                         
                                                                           
                                                                         
                                                                            
                                                                         
                                                                              
                                                 

                                                                       
                                                                         
        public boolean lb$isCrossBlock() {
                if (CROSS_SHAPE.equals(lb$shapeTag())) return true;
                if (this.blockMaterial == Material.plants) return true;
                try {
                        if (getRenderType() == 1) return true;
                } catch (Throwable ignored) {
                }
                String cn = getClass().getSimpleName();
                return cn.contains("Sapling") || cn.contains("Flower")
                                || cn.contains("TallGrass") || cn.contains("DeadBush")
                                || (cn.contains("Plant")&&!cn.contains("Planter")&&!blockIsContainer);
        }

                                                                           
                                                                              
                                                                               
                                                                              
                                                                          
                                                                        
                                                                      
        public String lb$shapeTag() {
                try {
                        int rt = getRenderType();
                        if (rt == 1) return CROSS_SHAPE;
                        if (rt == 9) return RAIL_SHAPE;
                        if (rt == 2) return TORCH_SHAPE;
                } catch (Throwable ignored) {
                }
                if((java.util.Set.of("BlockPortalIce","BlockMoonPortal","BlockPortalNamek","BlockPortalSky").contains(getClass().getName()))&&this.blockMaterial==Material.portal)return PORTAL_SHAPE;
                if (this instanceof com.legacybridge.LegacyTorchShape) return TORCH_SHAPE;
                String tag = com.legacybridge.LegacyShapeRegistry.shapeOf(getClass());
                if (tag != null) return tag;
                if (this.blockMaterial == Material.plants) return CROSS_SHAPE;
                return null;
        }

                                                                           
                                                                          
                                                        
        public boolean lb$isRailBlock() {
                return RAIL_SHAPE.equals(lb$shapeTag());
        }

                                                                         
                                                                            
                                                                           
                                                                           
                                                                     
                                                                            
                                                                             
        public static boolean isRailBlock(int id) {
                if (id == rail.blockID || id == railPowered.blockID || id == railDetector.blockID) {
                        return true;
                }
                if (id > 0 && id < blocksList.length) {
                        Block b = blocksList[id];
                        if (b != null) return b.lb$isRailBlock();
                }
                return false;
        }

                                                                           
                                                                               
        public boolean lb$isLeavesBlock() {
                return LEAVES_SHAPE.equals(lb$shapeTag());
        }

        private static final String CROSS_SHAPE = "cross";
        private static final String RAIL_SHAPE = "rail";
        private static final String TORCH_SHAPE = "torch";
        private static final String PORTAL_SHAPE = "portal";
        private static final String LEAVES_SHAPE = "leaves";

                                                                              
                                                                             
                                                                              
                                      
        public boolean lb$isCableBlock() {
                try {
                        getClass().getMethod("getCableThickness", int.class);
                        return true;
                } catch (Throwable ignored) {
                }
                String cn = getClass().getSimpleName();
                return cn.contains("Cable");
        }

                                                                            
                                                                          
                                                   
        @Override
        public org.joml.primitives.AABBdc getCollisionAABB(net.minecraft.core.world.WorldSource source,
                        net.minecraft.core.world.pos.TilePosc pos) {
                if (source instanceof net.minecraft.core.world.World world && lb$hasCollisionOverride()) {
                        try { return lb$originalCollision(world,pos); }
                        catch (Throwable ignored) {                                                   }
                }
                if (lb$isCrossBlock()) return null;
                if (lb$isRailBlock() || TORCH_SHAPE.equals(lb$shapeTag()) || PORTAL_SHAPE.equals(lb$shapeTag())) return null;
                return super.getCollisionAABB(source, pos);
        }

                                                                            
                                                                              
                                                                             
                                                                          
                                                                        
                                                                           
                                                           
        @Override
        public void getCollisionAABBs(net.minecraft.core.world.World world,
                        net.minecraft.core.world.pos.TilePosc pos,
                        org.joml.primitives.AABBdc query,
                        java.util.List<org.joml.primitives.AABBdc> out) {
                if(lb$hasMultiCollisionOverride()){
                        try{lb$appendLegacyCollisionList(world,pos,query,out);return;}catch(RuntimeException|LinkageError ignored){}
                }
                if (lb$hasCollisionOverride()) {
                        try { lb$appendCollision(lb$originalCollision(world,pos), query, out); return; }
                        catch (Throwable ignored) {                                                   }
                }
                if (lb$isCrossBlock()) return;
                if (lb$isRailBlock() || TORCH_SHAPE.equals(lb$shapeTag()) || PORTAL_SHAPE.equals(lb$shapeTag())) return;
                super.getCollisionAABBs(world, pos, query, out);
        }

        private static final ClassValue<Boolean> LB_MULTI_COLLISION_OVERRIDE=new ClassValue<>(){
                @Override protected Boolean computeValue(Class<?> type){
                        try{return type.getMethod("getCollidingBoundingBoxes",net.minecraft.core.world.World.class,
                                int.class,int.class,int.class,org.joml.primitives.AABBd.class,java.util.ArrayList.class).getDeclaringClass()!=Block.class;}
                        catch(ReflectiveOperationException e){return false;}
                }
        };
        public boolean lb$hasMultiCollisionOverride(){return legacyStairBase!=null||LB_MULTI_COLLISION_OVERRIDE.get(getClass());}
        public static org.joml.primitives.AABBd[] lb$stairBoxes(int meta){
                var lower=new org.joml.primitives.AABBd(0,0,0,1,.5,1);
                var upper=switch(meta&3){
                    case 0->new org.joml.primitives.AABBd(.5,.5,0,1,1,1);
                    case 1->new org.joml.primitives.AABBd(0,.5,0,.5,1,1);
                    case 2->new org.joml.primitives.AABBd(0,.5,.5,1,1,1);
                    default->new org.joml.primitives.AABBd(0,.5,0,1,1,.5);
                };
                return new org.joml.primitives.AABBd[]{lower,upper};
        }
                                                                            
                                                                         
                                                                         
        public synchronized void lb$appendLegacyCollisionList(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,
                org.joml.primitives.AABBdc query,java.util.List<org.joml.primitives.AABBdc> out){
                double a=minX,b=minY,c=minZ,d=maxX,e=maxY,f=maxZ;
                try{
                        var legacyQuery=query==null?new org.joml.primitives.AABBd(pos.x()-2,pos.y()-2,pos.z()-2,pos.x()+3,pos.y()+3,pos.z()+3):new org.joml.primitives.AABBd(query);
                        var boxes=new java.util.ArrayList<org.joml.primitives.AABBd>();
                        getCollidingBoundingBoxes(world,pos.x(),pos.y(),pos.z(),legacyQuery,boxes);
                        for(var box:boxes)if(box!=null)lb$appendCollision(new org.joml.primitives.AABBd(box),query,out);
                }finally{lb$restoreSharedBounds(a,b,c,d,e,f);}
        }
        private static final ClassValue<Boolean> LB_COLLISION_OVERRIDE = new ClassValue<>() {
                @Override protected Boolean computeValue(Class<?> type) {
                        try { return type.getMethod("getCollisionBoundingBoxFromPool", net.minecraft.core.world.World.class,
                                        int.class, int.class, int.class).getDeclaringClass() != Block.class; }
                        catch (ReflectiveOperationException e) { return false; }
                }
        };
        public boolean lb$hasCollisionOverride() { return LB_COLLISION_OVERRIDE.get(getClass()); }
        private static final ClassValue<Boolean> LB_SELECTION_OVERRIDE=new ClassValue<>(){
                @Override protected Boolean computeValue(Class<?> type){
                        try{return type.getMethod("getSelectedBoundingBoxFromPool",net.minecraft.core.world.World.class,int.class,int.class,int.class).getDeclaringClass()!=Block.class;}
                        catch(ReflectiveOperationException e){return false;}
                }
        };
        private static final ClassValue<Boolean> LB_STATE_BOUNDS_OVERRIDE=new ClassValue<>(){
                @Override protected Boolean computeValue(Class<?> type){
                        try{return type.getMethod("setBlockBoundsBasedOnState",IBlockAccess.class,int.class,int.class,int.class).getDeclaringClass()!=Block.class;}
                        catch(ReflectiveOperationException e){return false;}
                }
        };
        private static boolean lb$validBounds(org.joml.primitives.AABBdc b){
                return b!=null&&Double.isFinite(b.minX())&&Double.isFinite(b.minY())&&Double.isFinite(b.minZ())&&
                        Double.isFinite(b.maxX())&&Double.isFinite(b.maxY())&&Double.isFinite(b.maxZ())&&
                        b.maxX()>b.minX()&&b.maxY()>b.minY()&&b.maxZ()>b.minZ();
        }
        public synchronized void lb$restoreSharedBounds(double a,double b,double c,double d,double e,double f){
                                                                              
                                                                             
                                                                        
                this.minX=a;this.minY=b;this.minZ=c;this.maxX=d;this.maxY=e;this.maxZ=f;
                try{super.setBlockBounds(a,b,c,d,e,f);}catch(RuntimeException|LinkageError ignored){}
        }
                                                                            
                                                                            
                                                                         
        public synchronized org.joml.primitives.AABBd lb$originalSelection(net.minecraft.core.world.WorldSource source,
                        net.minecraft.core.world.pos.TilePosc pos){
                if(vanillaStatic||source==null||pos==null)return null;
                boolean selection=source instanceof net.minecraft.core.world.World&&LB_SELECTION_OVERRIDE.get(getClass());
                boolean state=LB_STATE_BOUNDS_OVERRIDE.get(getClass());
                if(!selection&&!state)return null;
                double a=minX,b=minY,c=minZ,d=maxX,e=maxY,f=maxZ;
                try{
                        if(state){IBlockAccess view=source instanceof IBlockAccess i?i:new com.legacybridge.LegacyWorldSourceAccess(source);
                                setBlockBoundsBasedOnState(view,pos.x(),pos.y(),pos.z());}
                        org.joml.primitives.AABBd box=selection?getSelectedBoundingBoxFromPool((net.minecraft.core.world.World)source,pos.x(),pos.y(),pos.z()):
                            new org.joml.primitives.AABBd(pos.x()+minX,pos.y()+minY,pos.z()+minZ,pos.x()+maxX,pos.y()+maxY,pos.z()+maxZ);
                        return lb$validBounds(box)?new org.joml.primitives.AABBd(box):null;
                }catch(RuntimeException|LinkageError bad){return null;}
                finally{lb$restoreSharedBounds(a,b,c,d,e,f);}
        }
                                                                               
                                                                             
                                                                                 
        public synchronized org.joml.primitives.AABBd lb$originalStateBounds(net.minecraft.core.world.WorldSource source,
                        net.minecraft.core.world.pos.TilePosc pos){
                if(vanillaStatic||source==null||pos==null)return null;
                if(!LB_STATE_BOUNDS_OVERRIDE.get(getClass()))return lb$selectionLocal(lb$originalSelection(source,pos),pos);
                double a=minX,b=minY,c=minZ,d=maxX,e=maxY,f=maxZ;
                try{
                        IBlockAccess view=source instanceof IBlockAccess i?i:new com.legacybridge.LegacyWorldSourceAccess(source);
                        setBlockBoundsBasedOnState(view,pos.x(),pos.y(),pos.z());
                        var box=new org.joml.primitives.AABBd(minX,minY,minZ,maxX,maxY,maxZ);
                        return lb$validBounds(box)?box:null;
                }catch(RuntimeException|LinkageError bad){return null;}
                finally{lb$restoreSharedBounds(a,b,c,d,e,f);}
        }
        private static final ClassValue<Boolean> LB_RAY_OVERRIDE=new ClassValue<>(){
                @Override protected Boolean computeValue(Class<?> type){
                        try{return type.getMethod("collisionRayTrace",net.minecraft.core.world.World.class,int.class,int.class,int.class,Vec3D.class,Vec3D.class).getDeclaringClass()!=Block.class;}
                        catch(ReflectiveOperationException e){return false;}
                }
        };
        public boolean lb$hasOriginalRayOverride(){
                return !vanillaStatic&&!lb$isCrossBlock()&&!lb$isRailBlock()&&!TORCH_SHAPE.equals(lb$shapeTag())&&!PORTAL_SHAPE.equals(lb$shapeTag())&&LB_RAY_OVERRIDE.get(getClass());
        }
                                                                        
                                                                               
        public synchronized net.minecraft.src.MovingObjectPosition lb$originalRayTrace(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,Vec3D start,Vec3D end){
                double a=minX,b=minY,c=minZ,d=maxX,e=maxY,f=maxZ;
                try{return collisionRayTrace(world,pos.x(),pos.y(),pos.z(),start,end);}
                finally{lb$restoreSharedBounds(a,b,c,d,e,f);}
        }
        public net.minecraft.core.util.phys.HitResult lb$originalNativeRayTrace(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,org.joml.Vector3dc start,org.joml.Vector3dc end){
                var hit=lb$originalRayTrace(world,pos,new Vec3D(start.x(),start.y(),start.z()),new Vec3D(end.x(),end.y(),end.z()));
                if(hit==null||hit.typeOfHit!=net.minecraft.src.EnumMovingObjectType.TILE||hit.hitVec==null||hit.sideHit<0||hit.sideHit>5)return null;
                net.minecraft.core.util.helper.Side side=null;
                for(var s:net.minecraft.core.util.helper.Side.values())if(s.id==hit.sideHit){side=s;break;}
                if(side==null)return null;
                var v=hit.hitVec;
                if(!Double.isFinite(v.xCoord)||!Double.isFinite(v.yCoord)||!Double.isFinite(v.zCoord))return null;
                return new net.minecraft.core.util.phys.HitResult.Tile(new TilePos(hit.blockX,hit.blockY,hit.blockZ),side,new org.joml.Vector3d(v.xCoord,v.yCoord,v.zCoord));
        }
        @Override public net.minecraft.core.util.phys.HitResult collisionRayTrace(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos, org.joml.Vector3dc start,org.joml.Vector3dc end,boolean useSelectionAABB){
                if(lb$hasOriginalRayOverride()){
                        try{return lb$originalNativeRayTrace(world,pos,start,end);}
                        catch(RuntimeException|LinkageError bad){}
                }
                return super.collisionRayTrace(world,pos,start,end,useSelectionAABB);
        }
        public synchronized org.joml.primitives.AABBd lb$originalCollision(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos){
                double a=minX,b=minY,c=minZ,d=maxX,e=maxY,f=maxZ;
                try{var box=getCollisionBoundingBoxFromPool(world,pos.x(),pos.y(),pos.z());return box==null?null:new org.joml.primitives.AABBd(box);}
                finally{lb$restoreSharedBounds(a,b,c,d,e,f);}
        }
        public static org.joml.primitives.AABBd lb$selectionLocal(org.joml.primitives.AABBdc worldBox,net.minecraft.core.world.pos.TilePosc pos){
                return worldBox==null?null:new org.joml.primitives.AABBd(worldBox.minX()-pos.x(),worldBox.minY()-pos.y(),worldBox.minZ()-pos.z(),worldBox.maxX()-pos.x(),worldBox.maxY()-pos.y(),worldBox.maxZ()-pos.z());
        }

        public static void lb$appendCollision(org.joml.primitives.AABBdc box, org.joml.primitives.AABBdc query,
                        java.util.List<org.joml.primitives.AABBdc> out) {
                if (box == null || box.minX() >= box.maxX() || box.minY() >= box.maxY() || box.minZ() >= box.maxZ()) return;
                if (query == null || (box.minX() < query.maxX() && box.maxX() > query.minX()
                        && box.minY() < query.maxY() && box.maxY() > query.minY()
                        && box.minZ() < query.maxZ() && box.maxZ() > query.minZ())) out.add(box);
        }

                                                                       
                                                                            
                                                      
        @Override
        public org.joml.primitives.AABBdc getSelectionAABB(net.minecraft.core.world.WorldSource source,
                        net.minecraft.core.world.pos.TilePosc pos) {
                if(getClass().getName().equals("SdkBlockPlaque")||getClass().getName().equals("SdkBlockRope")){
                        var nativeSelection=lb$originalSelection(source,pos);if(nativeSelection!=null)return nativeSelection;
                        var b=com.legacybridge.LegacySdkCompat.plaqueBounds(source.getBlockData(pos));
                        if(b!=null)return new org.joml.primitives.AABBd(b.minX()+pos.x(),b.minY()+pos.y(),b.minZ()+pos.z(),b.maxX()+pos.x(),b.maxY()+pos.y(),b.maxZ()+pos.z());
                }
                if (lb$isCrossBlock()) {
                        return new org.joml.primitives.AABBd(pos.x() + 0.1, pos.y(), pos.z() + 0.1,
                                        pos.x() + 0.9, pos.y() + 0.8, pos.z() + 0.9);
                }
                if(PORTAL_SHAPE.equals(lb$shapeTag())) {
                        var box=getBoundsFromState(source,pos);
                        return new org.joml.primitives.AABBd(box.minX()+pos.x(),box.minY()+pos.y(),box.minZ()+pos.z(),box.maxX()+pos.x(),box.maxY()+pos.y(),box.maxZ()+pos.z());
                }
                if(!lb$isRailBlock()&&!TORCH_SHAPE.equals(lb$shapeTag())){
                        var nativeSelection=lb$originalSelection(source,pos);if(nativeSelection!=null)return nativeSelection;
                }
                return super.getSelectionAABB(source, pos);
        }

                                                                            
                                                                            
                                               
        @Override
        public org.joml.primitives.AABBdc getBoundsFromState(net.minecraft.core.world.WorldSource source,
                        net.minecraft.core.world.pos.TilePosc pos) {
                if(getClass().getName().equals("SdkBlockPlaque")||getClass().getName().equals("SdkBlockRope")){
                        var b=lb$selectionLocal(lb$originalSelection(source,pos),pos);if(b!=null)return b;
                        var fallback=com.legacybridge.LegacySdkCompat.plaqueBounds(source.getBlockData(pos));if(fallback!=null)return fallback;
                }
                if (lb$isCrossBlock()) {
                        return new org.joml.primitives.AABBd(0.1, 0.0, 0.1, 0.9, 0.8, 0.9);
                }
                if (lb$isRailBlock()) {
                                                                                
                        return new org.joml.primitives.AABBd(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                }
                if (TORCH_SHAPE.equals(lb$shapeTag())) {
                        int lamp=com.legacybridge.LegacyLampCompat.kind(this);
                        if(lamp!=0)return com.legacybridge.LegacyLampCompat.bounds(lamp,source.getBlockData(pos));
                        return net.minecraft.core.block.Blocks.TORCH_COAL.getBoundsFromState(source, pos);
                }
                if(PORTAL_SHAPE.equals(lb$shapeTag())) {
                        var block=source.getBlockType(pos);
                        boolean alongX=source.getBlockType(new TilePos(pos.x()-1,pos.y(),pos.z()))==block||source.getBlockType(new TilePos(pos.x()+1,pos.y(),pos.z()))==block;
                                                                          
                        return alongX?new org.joml.primitives.AABBd(0,0,.375,1,1,.625):new org.joml.primitives.AABBd(.375,0,0,.625,1,1);
                }
                                                                         
                                                                                   
                var local=lb$originalStateBounds(source,pos);if(local!=null)return local;
                return super.getBoundsFromState(source, pos);
        }

                                                                              
                                                                           
                                                                        
        @Override
        public boolean blocksLight() {
                if(com.legacybridge.LegacyWecraftCompat.nonCube(this))return false;
                Boolean bta = BTA_OPAQUE.get(Integer.valueOf(this.blockID));
                if (bta != null) return bta.booleanValue();
                return isOpaqueCube();
        }

                                                                 
                                                                               
                                                                               
                                                                            
        public static void populateBtaBlocks() {
                try {
                        Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
                        java.lang.reflect.Field fl = blocks.getField("blocksList");
                        Object[] arr = (Object[]) fl.get(null);
                        java.lang.reflect.Field solidF = null;
                        boolean[] solid = null;
                        try { solidF = blocks.getField("solid"); solid = (boolean[]) solidF.get(null); } catch (Throwable ignored) {}
                        int made = 0;
                        for (int id = 1; id < arr.length && id < blocksList.length; id++) {
                                Object btaBlock = arr[id];
                                if (btaBlock == null || blocksList[id] != null) continue;
                                Block dummy = new Block(id, null, true);
                                blocksList[id] = dummy;
                                if (solid != null) BTA_OPAQUE.put(Integer.valueOf(id), Boolean.valueOf(solid[id]));
                                made++;
                        }
                                                                              
                                                                                     
                                                                                       
                        opaqueCubeLookup[0]=false;
                        for(int i=1;i<blocksList.length;i++){
                                Block legacy=blocksList[i];
                                if(legacy==null)continue;
                                try {
                                        Object nativeStock=legacy.vanillaStatic?com.legacybridge.VanillaBlocks.byLegacyId(i):null;
                                        opaqueCubeLookup[i]=nativeStock instanceof net.minecraft.core.block.Block<?> b
                                                ? b.isSolidRender() : legacy.isOpaqueCube();
                                }catch(RuntimeException|LinkageError incompatible){opaqueCubeLookup[i]=false;}
                        }
                        com.legacybridge.Logger.info("[content] BTA-native blocks populated into blocksList: " + made);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[content] populateBtaBlocks failed: " + t);
                }
        }

        @Override
        public boolean isCubeShaped() {
                                                                      
                                                                          
                                                                             
                                                                 
                if(com.legacybridge.LegacyZiplineCompat.tensile(this)||com.legacybridge.LegacyWecraftCompat.nonCube(this))return false;
                return legacyStairBase==null && !TORCH_SHAPE.equals(lb$shapeTag()) && !PORTAL_SHAPE.equals(lb$shapeTag()) && super.isCubeShaped();
        }

        @Override
        public boolean canPlaceAt(World world, TilePosc pos) {
                if (TORCH_SHAPE.equals(lb$shapeTag())) {
                        if(com.legacybridge.LegacyLampCompat.kind(this)!=0)return super.canPlaceAt(world,pos)&&canPlaceBlockAt(world,pos.x(),pos.y(),pos.z());
                        return net.minecraft.core.block.Blocks.TORCH_COAL.canPlaceAt(world, pos);
                }
                if (!super.canPlaceAt(world, pos)) return false;
                                                                              
                                                                              
                try { return canPlaceBlockAt(world, pos.x(), pos.y(), pos.z()); }
                catch (RuntimeException | LinkageError incompatible) {
                        if (tickErrCount++ < 3) com.legacybridge.Logger.warn("[placement] legacy canPlaceBlockAt failed for " + getClass().getName() + ": " + incompatible);
                        return false;
                }
        }

        @Override
        public int getPlacedData(Player player, ItemStack stack, World world, TilePosc pos,
                        Side side, double xOff, double yOff) {
                if (TORCH_SHAPE.equals(lb$shapeTag())) {
                        if(com.legacybridge.LegacyLampCompat.kind(this)!=0)return 0;
                        return net.minecraft.core.block.Blocks.TORCH_COAL
                                        .getPlacedData(player, stack, world, pos, side, xOff, yOff);
                }
                return super.getPlacedData(player, stack, world, pos, side, xOff, yOff);
        }

        public boolean renderAsNormalBlock() {
                return legacyStairBase==null && !TORCH_SHAPE.equals(lb$shapeTag()) && !PORTAL_SHAPE.equals(lb$shapeTag());
        }

        public boolean isBlockNormalCube(World world, int x, int y, int z) {
                return this.isSolidRender();
        }

        public int getBlockTextureFromSide(int side) {
                return vanillaStatic ? com.legacybridge.LegacyBetaBlockTextures.get(legacyId,side,0,blockIndexInTexture) : this.blockIndexInTexture;
        }

        public int getBlockTextureFromSideAndMetadata(int side, int meta) {
                if(vanillaStatic)return com.legacybridge.LegacyBetaBlockTextures.get(legacyId,side,meta,blockIndexInTexture);
                return getBlockTextureFromSide(side);
        }

        public void setBlockBounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
                this.minX = minX; this.minY = minY; this.minZ = minZ;
                this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
                try { super.setBlockBounds(minX, minY, minZ, maxX, maxY, maxZ); } catch (Throwable ignored) {}
        }

        public boolean onBlockEventReceived(World world, int x, int y, int z, int event, int data) {
                return false;
        }

        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
                return super.canPlaceAt(world, new TilePos(x, y, z));
        }

        public boolean canBlockStay(World world, int x, int y, int z) {
                return true;
        }

        public void onBlockClicked(World world, int x, int y, int z, Player player) {
        }

        public void onBlockPlacedBy(World world, int x, int y, int z, net.minecraft.core.entity.Entity entity) {
        }

        public boolean shouldSideBeRendered(net.minecraft.src.IBlockAccess world, int x, int y, int z, int side) {
                return true;
        }

        public float getExplosionResistance(Entity entity) {
                return this.blockResistance / 3.0F;
        }

                                                                                     

                                                                                    

        public float getExplosionResistance(net.minecraft.core.entity.Entity entity, net.minecraft.core.world.World world, int x, int y, int z) {
                return getExplosionResistance(entity);
        }

        public int getRenderType() {
                return legacyStairBase!=null?10:0;
        }

        public int getRenderBlockPass() {
                return 0;
        }

        public int tickRate() {
                return 10;
        }

                                                                            
                                                                                  
        @Override public boolean isSignalSource() {
                return !vanillaStatic && canProvidePower();
        }
        @Override public boolean isEmittingSignal(WorldSource source, TilePosc pos, Side side) {
                if(com.legacybridge.LegacyWecraftCompat.sensor(this)&&source instanceof World world&&side!=null)return isIndirectlyPoweringTo(world,pos.x(),pos.y(),pos.z(),side.id);
                return !vanillaStatic && source instanceof net.minecraft.src.IBlockAccess access
                        && side != null && isPoweringTo(access,pos.x(),pos.y(),pos.z(),side.id);
        }
        @Override public boolean isEmittingDirectSignal(World world, TilePosc pos, Side side) {
                return !vanillaStatic && side != null && isIndirectlyPoweringTo(world,pos.x(),pos.y(),pos.z(),side.id);
        }

                                                                        
                                                                          
        public static boolean isPowerProviderOrWire(IBlockAccess access,int x,int y,int z,int direction) {
                if(access==null)return false;
                int id=access.getBlockId(x,y,z);
                if(id==55)return true;
                if(id==0)return false;
                if(id==93||id==94) {
                        int[] legacyOpposite={2,3,0,1};
                        return direction==legacyOpposite[access.getBlockMetadata(x,y,z)&3];
                }
                if((Object)access instanceof net.minecraft.core.world.WorldSource source) {
                        var b=source.getBlockType(new TilePos(x,y,z));
                        return b!=null&&b.isSignalSource();
                }
                return id>0&&id<blocksList.length&&blocksList[id]!=null&&blocksList[id].canProvidePower();
        }

        public boolean canProvidePower() {
                if (!vanillaStatic) return false;
                Object b = com.legacybridge.VanillaBlocks.byLegacyId(blockID);
                return b instanceof net.minecraft.core.block.Block<?> && ((net.minecraft.core.block.Block<?>)b).isSignalSource();
        }

        public boolean isPoweringTo(net.minecraft.src.IBlockAccess world, int x, int y, int z, int side) {
                if (!vanillaStatic || !((Object)world instanceof net.minecraft.core.world.WorldSource) || side < 0 || side > 5) return false;
                net.minecraft.core.world.WorldSource source = (net.minecraft.core.world.WorldSource)(Object)world;
                net.minecraft.core.world.pos.TilePos pos = new net.minecraft.core.world.pos.TilePos(x,y,z);
                net.minecraft.core.block.Block<?> b = source.getBlockType(pos);
                return b != null && b.isSignalSource() && b.isEmittingSignal(source,pos,net.minecraft.core.util.helper.Side.fromId(side));
        }

        public boolean isIndirectlyPoweringTo(net.minecraft.src.IBlockAccess world, int x, int y, int z, int side) {
                return (Object)world instanceof net.minecraft.core.world.World && isIndirectlyPoweringTo((net.minecraft.core.world.World)(Object)world,x,y,z,side);
        }


        public boolean isBlockNormalCube(net.minecraft.core.world.WorldSource world, int x, int y, int z) {
                return this.isSolidRender();
        }

        public void setBlockBoundsBasedOnState(net.minecraft.src.IBlockAccess world, int x, int y, int z) {
        }

        public int getBlockTexture(net.minecraft.src.IBlockAccess world, int x, int y, int z, int side) {
                return getBlockTextureFromSide(side);
        }

        public int colorMultiplier(net.minecraft.src.IBlockAccess world, int x, int y, int z) {
                return 0xffffff;
        }

        public int getRenderColor(int meta) {
                return 0xffffff;
        }

        public float getBlockBrightness(net.minecraft.src.IBlockAccess world, int x, int y, int z) {
                return world==null?0.0F:world.getLightBrightness(x,y,z);
        }

        public boolean getIsBlockSolid(net.minecraft.src.IBlockAccess world, int x, int y, int z, int side) {
                return this.isSolidRender();
        }

        public int getLightOpacity(net.minecraft.core.world.WorldSource world, int x, int y, int z) {
                return this.blockLightOpacity;
        }

        public void onBlockRemoval(net.minecraft.core.world.World world, int x, int y, int z) {
        }

                                                                                    
        @Override public void onEntityWalkedOn(World world,TilePosc pos,Entity entity){onEntityWalking(world,pos.x(),pos.y(),pos.z(),entity);}
        public void onEntityWalking(net.minecraft.core.world.World world, int x, int y, int z, net.minecraft.core.entity.Entity entity) {
                                                                                        
        }

        @Override public void onHarvest(World world,net.minecraft.core.entity.player.Player player,TilePosc pos,int data,TileEntity te){
                if(java.util.Set.of("E22_BlockTopiary","E22_BlockBranch").contains(getClass().getName())){
                    try{getClass().getMethod("dropBlockAsItemWithChance",World.class,Player.class,int.class,int.class,int.class,int.class,float.class).invoke(this,world,player,pos.x(),pos.y(),pos.z(),data,1f);return;}
                    catch(ReflectiveOperationException|LinkageError failure){com.legacybridge.Logger.warn("[E22] original topiary harvest "+failure);return;}
                }
                var previous=com.legacybridge.LegacyAetherHarvest.enter(getClass().getName(),player);
                try{if(!com.legacybridge.LegacyHarvestCallbacks.route(this,handle(),world,player,pos,data,()->super.onHarvest(world,player,pos,data,te)))super.onHarvest(world,player,pos,data,te);}
                finally{com.legacybridge.LegacyAetherHarvest.exit(previous);}
        }

        public void harvestBlock(net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player, int x, int y, int z, int meta) {
                if(com.legacybridge.LegacyHarvestCallbacks.base(this,world,x,y,z))return;
                dropBlockAsItem(world, x, y, z, meta);
        }

        public void dropBlockAsItem(net.minecraft.core.world.World world, int x, int y, int z, int meta) {
                dropBlockAsItemWithChance(world, x, y, z, meta, 1.0F);
        }

           
                                                                         
                                                                   
                                                                               
                                                                              
                                                                           
                                                                             
                                                                             
                                                  
                                                                           
                                                                    
                                                                       
                                                                             
                                                               
           
        public void dropBlockAsItemWithChance(net.minecraft.core.world.World world, int x, int y, int z, int meta, float chance) {
                if(GATE_DROP_SUPPRESS.get()==this)return;
                if(PAM_SEEDS_ONLY.get()==this)return;                                  
                var discoDrop=com.legacybridge.LegacyDiscoTorchCompat.exactDrop(this);
                if(discoDrop!=null){if(world.rand.nextFloat()<chance)world.dropItem(new TilePos(x,y,z),discoDrop);return;}
                try {
                                                                                 
                        var selected = com.legacybridge.LegacyDropProvenance.query(()->idDropped(meta,world.rand));
                        int id = selected.id();
                        int qty = quantityDropped(world.rand);
                        if (id > 0 && qty > 0 && world.rand.nextFloat() < chance) {
                                net.minecraft.core.item.ItemStack st = selected.exact()?selected.stack(qty,damageDropped(meta)):com.legacybridge.LegacyCompat
                                                .btaStackOf(new net.minecraft.src.ItemStack(id, qty, damageDropped(meta)));
                                if (st != null) {
                                        world.dropItem(new TilePos(x, y, z), st);
                                        return;
                                }
                        }
                                                                                  
                        net.minecraft.core.block.Block real = world.getBlockType(new TilePos(x, y, z));
                        if (real != null) {
                                ItemStack[] drops = real.getBreakResult(world,
                                                net.minecraft.core.enums.EnumDropCause.EXPLOSION,
                                                new TilePos(x, y, z), meta, null);
                                if (drops != null) {
                                        for (ItemStack st : drops) {
                                                if (st != null && world.rand.nextFloat() < chance) {
                                                        world.dropItem(new TilePos(x, y, z), st);
                                                }
                                        }
                                }
                        }
                } catch (Throwable t) {
                        dropFailLog(t);
                }
        }

        private static final java.util.Set<String> DROP_FAIL_CLASSES =
                        java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

        private void dropFailLog(Throwable t) {
                if (DROP_FAIL_CLASSES.add(getClass().getName())) {
                        com.legacybridge.Logger.warn("[drop] dropBlockAsItemWithChance failed for "
                                        + getClass().getName() + ": " + t);
                }
        }

        public void dropBlockAsItem_do(net.minecraft.core.world.World world, int x, int y, int z, ItemStack stack) {
                try {
                        if (stack != null) world.dropItem(new TilePos(x, y, z), stack);
                } catch (Throwable ignored) {
                }
        }

        public void playBlock(net.minecraft.core.world.World world, int x, int y, int z, int extra) {
        }

        public void velocityToAddToEntity(net.minecraft.core.world.World world, int x, int y, int z, net.minecraft.core.entity.Entity entity, net.minecraft.src.Vec3D vec) {
        }

        public boolean canPlaceBlockOnSide(net.minecraft.core.world.World world, int x, int y, int z, int side) {
                return canPlaceBlockAt(world, x, y, z);
        }

        public void onBlockPlaced(net.minecraft.core.world.World world, int x, int y, int z, int side) {
        }

        public void onBlockDestroyedByPlayer(net.minecraft.core.world.World world, int x, int y, int z, int meta) {
        }

                                                                             
                                                                             
                                                                             
                                                                             
                                                                             
                                                                             
                              
        @Override
        public void onDestroyedByPlayer(net.minecraft.core.world.World world,
                        net.minecraft.core.world.pos.TilePosc pos,
                        net.minecraft.core.util.helper.Side side, int data,
                        net.minecraft.core.entity.player.Player player,
                        net.minecraft.core.item.Item heldItem) {
                if (lb$legacyDestroyOverridden()) {
                        try {
                                if(com.legacybridge.AdvizeGateModels.isExactGate(this)){
                                                                                                          
                                                                                                        
                                                                                                       
                                        Block prev=GATE_DROP_SUPPRESS.get();
                                        GATE_DROP_SUPPRESS.set(this);
                                        try{onBlockDestroyedByPlayer(world,pos.x(),pos.y(),pos.z(),data);}
                                        finally{if(prev==null)GATE_DROP_SUPPRESS.remove();else GATE_DROP_SUPPRESS.set(prev);}
                                        if(!world.isClientSide&&player!=null&&player.getGamemode().hasItemDrops())
                                                world.dropItem(new TilePos(pos.x(),pos.y(),pos.z()),new ItemStack(handle(),1,0));
                                }else onBlockDestroyedByPlayer(world, pos.x(), pos.y(), pos.z(), data);
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[block] legacy onBlockDestroyedByPlayer failed on "
                                                + getClass().getSimpleName() + ": " + t);
                        }
                }
                                                                                  
                                                                                   
                                                                                 
                String cls=getClass().getName();
                if(player!=null&&player.getGamemode().equals(net.minecraft.core.player.gamemode.Gamemodes.SURVIVAL)
                        &&(cls.equals("BlockPamCottonCrop")||cls.equals("BlockPamCrops")||cls.equals("BlockPamCandleberryCrop")||cls.equals("BlockCropMalt")||cls.equals("BlockCropRice"))){
                        PAM_SEEDS_ONLY.set(this);
                        try{dropBlockAsItemWithChance(world,pos.x(),pos.y(),pos.z(),data,1f);}
                        finally{PAM_SEEDS_ONLY.remove();}
                }
                super.onDestroyedByPlayer(world, pos, side, data, player, heldItem);
        }
        private static final ThreadLocal<Block> PAM_SEEDS_ONLY=new ThreadLocal<>();
        private static final ThreadLocal<Block> GATE_DROP_SUPPRESS=new ThreadLocal<>();

                                                                             
                                                                               
                                                                        
        public void lb$dispatchBlockClicked(net.minecraft.core.world.World world, int x, int y, int z,
                        net.minecraft.core.entity.player.Player player) {
                if (!lb$legacyClickOverridden()) return;
                try {
                        onBlockClicked(world, x, y, z, player);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[block] legacy onBlockClicked failed on "
                                        + getClass().getSimpleName() + ": " + t);
                }
        }

                                                                   
                                                                            
        public boolean lb$legacyDestroyOverridden() {
                Class<?> c = getClass();
                java.util.concurrent.ConcurrentMap<Class<?>, Boolean> cache = LB_DESTROY_CACHE;
                Boolean cached = cache.get(c);
                if (cached != null) return cached.booleanValue();
                boolean found = false;
                try {
                        for (Class<?> k = c; k != null && k != Block.class; k = k.getSuperclass()) {
                                for (java.lang.reflect.Method m : k.getDeclaredMethods()) {
                                        if (m.getName().equals("onBlockDestroyedByPlayer") && m.getParameterCount() == 5) {
                                                found = true;
                                                break;
                                        }
                                }
                                if (found) break;
                        }
                } catch (Throwable ignored) {
                }
                cache.put(c, Boolean.valueOf(found));
                return found;
        }

        private static final java.util.concurrent.ConcurrentMap<Class<?>, Boolean> LB_DESTROY_CACHE =
                        new java.util.concurrent.ConcurrentHashMap<Class<?>, Boolean>();

                                                                     
        public boolean lb$legacyClickOverridden() {
                Class<?> c = getClass();
                Boolean cached = LB_CLICK_CACHE.get(c);
                if (cached != null) return cached.booleanValue();
                boolean found = false;
                try {
                        for (Class<?> k = c; k != null && k != Block.class; k = k.getSuperclass()) {
                                for (java.lang.reflect.Method m : k.getDeclaredMethods()) {
                                        if (m.getName().equals("onBlockClicked") && m.getParameterCount() == 5) {
                                                found = true;
                                                break;
                                        }
                                }
                                if (found) break;
                        }
                } catch (Throwable ignored) {
                }
                LB_CLICK_CACHE.put(c, Boolean.valueOf(found));
                return found;
        }

        private static final java.util.concurrent.ConcurrentMap<Class<?>, Boolean> LB_CLICK_CACHE =
                        new java.util.concurrent.ConcurrentHashMap<Class<?>, Boolean>();

        public void onBlockDestroyedByExplosion(net.minecraft.core.world.World world, int x, int y, int z) {
        }

        public org.joml.primitives.AABBd getCollisionBoundingBoxFromPool(net.minecraft.core.world.World world, int x, int y, int z) {
                return new org.joml.primitives.AABBd(x + this.minX, y + this.minY, z + this.minZ,
                        x + this.maxX, y + this.maxY, z + this.maxZ);
        }

        public org.joml.primitives.AABBd getSelectedBoundingBoxFromPool(net.minecraft.core.world.World world, int x, int y, int z) {
                return new org.joml.primitives.AABBd(x + this.minX, y + this.minY, z + this.minZ,
                        x + this.maxX, y + this.maxY, z + this.maxZ);
        }

                                                                             
                                                                             
                                                                              
        public synchronized net.minecraft.src.MovingObjectPosition collisionRayTrace(net.minecraft.core.world.World world, int x, int y, int z,
                                        net.minecraft.src.Vec3D vec1, net.minecraft.src.Vec3D vec2) {
                if (world == null || vec1 == null || vec2 == null) return null;
                if (vanillaStatic) {
                        var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
                        var nativeBlock=world.getBlockType(pos);
                        if(nativeBlock!=null&&"minecraft".equals(nativeBlock.namespaceId().namespace())&&nativeBlock.getLogic()!=null){
                                var hit=nativeBlock.getLogic().collisionRayTrace(world,pos,
                                        new org.joml.Vector3d(vec1.xCoord,vec1.yCoord,vec1.zCoord),
                                        new org.joml.Vector3d(vec2.xCoord,vec2.yCoord,vec2.zCoord),false);
                                return com.legacybridge.bridge.LegacyWorldBridge.toMop(hit);
                        }
                }
                                                                           
                                                                             
                double oldA=minX,oldB=minY,oldC=minZ,oldD=maxX,oldE=maxY,oldF=maxZ;
                try{
                IBlockAccess view=world instanceof IBlockAccess i?i:new com.legacybridge.LegacyWorldSourceAccess(world);
                setBlockBoundsBasedOnState(view,x,y,z);
                net.minecraft.src.Vec3D a=vec1.addVector(-x,-y,-z),b=vec2.addVector(-x,-y,-z);
                net.minecraft.src.Vec3D[] hits={
                        a.getIntermediateWithYValue(b,minY),a.getIntermediateWithYValue(b,maxY),
                        a.getIntermediateWithZValue(b,minZ),a.getIntermediateWithZValue(b,maxZ),
                        a.getIntermediateWithXValue(b,minX),a.getIntermediateWithXValue(b,maxX)};
                net.minecraft.src.Vec3D best=null;int side=-1;double distance=Double.POSITIVE_INFINITY;
                for(int i:new int[]{4,5,0,1,2,3}){
                        var hit=hits[i];if(hit==null)continue;
                        boolean inside=switch(i){
                                case 0,1 -> hit.xCoord>=minX&&hit.xCoord<=maxX&&hit.zCoord>=minZ&&hit.zCoord<=maxZ;
                                case 2,3 -> hit.xCoord>=minX&&hit.xCoord<=maxX&&hit.yCoord>=minY&&hit.yCoord<=maxY;
                                default -> hit.yCoord>=minY&&hit.yCoord<=maxY&&hit.zCoord>=minZ&&hit.zCoord<=maxZ;
                        };
                        if(!inside)continue;double d=a.squareDistanceTo(hit);
                        if(d<distance){distance=d;best=hit;side=i;}
                }
                return best==null?null:new net.minecraft.src.MovingObjectPosition(x,y,z,side,best.addVector(x,y,z));
                }finally{lb$restoreSharedBounds(oldA,oldB,oldC,oldD,oldE,oldF);}
        }

        public void setBlockBoundsForItemRender() {
                setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

                                                                                    
        public Block disableNeighborNotifyOnMetadataChange() {
                return this;
        }

        public Block enableNeighborNotifyOnMetadataChange() {
                return this;
        }

        public Block disableStats() {
                return this;
        }

        public Block enableStats() {
                return this;
        }

        public Block disableEnableStats() {
                return this;
        }

                                                           
                                                                               
        public static boolean fallInstantly;

        public static Block stone = new Block(1, Material.rock, true);
        public static Block grass = new Block(2, Material.rock, true);
        public static Block dirt = new Block(3, Material.rock, true);
        public static Block cobblestone = new Block(4, Material.rock, true);
        public static Block planks = new Block(5, Material.rock, true);
        public static Block sapling = new Block(6, Material.rock, true);
        public static Block bedrock = new Block(7, Material.rock, true);
        public static Block waterMoving = new Block(8, Material.rock, true);
        public static Block waterStill = new Block(9, Material.rock, true);
        public static Block lavaMoving = new Block(10, Material.rock, true);
        public static Block lavaStill = new Block(11, Material.rock, true);
        public static Block sand = new Block(12, Material.rock, true);
        public static Block gravel = new Block(13, Material.rock, true);
        public static Block oreGold = new Block(14, Material.rock, true);
        public static Block oreIron = new Block(15, Material.rock, true);
        public static Block oreCoal = new Block(16, Material.rock, true);
        public static Block wood = new Block(17, Material.rock, true);
        public static Block leaves = new Block(18, Material.rock, true);
        public static Block sponge = new Block(19, Material.rock, true);
        public static Block glass = new Block(20, Material.rock, true);
        public static Block oreLapis = new Block(21, Material.rock, true);
        public static Block blockLapis = new Block(22, Material.rock, true);
        public static Block dispenser = new Block(23, Material.rock, true);
        public static Block sandStone = new Block(24, Material.rock, true);
        public static Block music = new Block(25, Material.rock, true);
        public static Block bed = new Block(26, Material.rock, true);
        public static Block railPowered = new Block(27, Material.rock, true);
        public static Block railDetector = new Block(28, Material.rock, true);
        public static Block pistonStickyBase = new Block(29, Material.rock, true);
        public static Block web = new Block(30, Material.rock, true);
        public static Block tallGrass = new Block(31, Material.rock, true);
        public static Block deadBush = new Block(32, Material.rock, true);
        public static Block pistonBase = new Block(33, Material.rock, true);
        public static Block pistonExtension = new Block(34, Material.rock, true);
        public static Block cloth = new Block(35, Material.rock, true);
        public static Block pistonMoving = new Block(36, Material.rock, true);
        public static Block plantYellow = new Block(37, Material.rock, true);
        public static Block plantRed = new Block(38, Material.rock, true);
        public static Block mushroomBrown = new Block(39, Material.rock, true);
        public static Block mushroomRed = new Block(40, Material.rock, true);
        public static Block blockGold = new Block(41, Material.rock, true);
        public static Block blockSteel = new Block(42, Material.rock, true);
        public static Block stairDouble = new Block(43, Material.rock, true);
        public static Block stairSingle = new Block(44, Material.rock, true);
        public static Block brick = new Block(45, Material.rock, true);
        public static Block tnt = new Block(46, Material.tnt, true);
        public static Block bookShelf = new Block(47, Material.rock, true);
        public static Block cobblestoneMossy = new Block(48, Material.rock, true);
        public static Block obsidian = new Block(49, Material.rock, true);
        public static Block torchWood = new Block(50, Material.rock, true);
                                                                                
                                                                       
                                                                             
                                                                 
        public static BlockFire fire = new BlockFire(51);
        public static Block mobSpawner = new Block(52, Material.rock, true);
        public static Block stairCompactPlanks = new Block(53, Material.rock, true);
        public static Block chest = new Block(54, Material.rock, true);
        public static Block redstoneWire = new Block(55, Material.rock, true);
        public static Block oreDiamond = new Block(56, Material.rock, true);
        public static Block blockDiamond = new Block(57, Material.rock, true);
        public static Block workbench = new Block(58, Material.rock, true);
        public static Block crops = new Block(59, Material.rock, true);
        public static Block tilledField = new Block(60, Material.rock, true);
        public static Block stoneOvenIdle = new Block(61, Material.rock, true);
        public static Block stoneOvenBurning = new Block(62, Material.rock, true);
                                                                  
        public static Block stoneOvenActive = stoneOvenBurning;
        public static Block signPost = new Block(63, Material.rock, true);
        public static Block doorWood = new Block(64, Material.rock, true);
        public static Block ladder = new Block(65, Material.rock, true);
        public static Block rail = new Block(66, Material.rock, true);
        public static Block stairCompactCobblestone = new Block(67, Material.rock, true);
        public static Block signWall = new Block(68, Material.rock, true);
        public static Block lever = new Block(69, Material.rock, true);
        public static Block pressurePlateStone = new Block(70, Material.rock, true);
        public static Block doorSteel = new Block(71, Material.rock, true);
        public static Block pressurePlatePlanks = new Block(72, Material.rock, true);
        public static Block oreRedstone = new Block(73, Material.rock, true);
        public static Block oreRedstoneGlowing = new Block(74, Material.rock, true);
        public static Block torchRedstoneIdle = new Block(75, Material.rock, true);
        public static Block torchRedstoneActive = new Block(76, Material.rock, true);
        public static Block button = new Block(77, Material.rock, true);
        public static Block snow = new Block(78, Material.rock, true);
        public static Block ice = new Block(79, Material.rock, true);
        public static Block blockSnow = new Block(80, Material.rock, true);
        public static Block cactus = new Block(81, Material.rock, true);
        public static Block blockClay = new Block(82, Material.rock, true);
        public static Block reed = new Block(83, Material.rock, true);
        public static Block jukebox = new Block(84, Material.rock, true);
        public static Block fence = new Block(85, Material.rock, true);
        public static Block pumpkin = new Block(86, Material.rock, true);
        public static Block netherrack = new Block(87, Material.rock, true);
        public static Block slowSand = new Block(88, Material.rock, true);
        public static Block glowStone = new Block(89, Material.rock, true);
        public static Block netherPortal = new Block(90, Material.rock, true);
                                            
        public static Block portal = netherPortal;
        public static Block pumpkinLantern = new Block(91, Material.rock, true);
        public static Block cake = new Block(92, Material.rock, true);
        public static Block redstoneRepeaterIdle = new Block(93, Material.rock, true);
        public static Block redstoneRepeaterActive = new Block(94, Material.rock, true);
        public static Block lockedChest = new Block(95, Material.rock, true);
        public static Block trapDoor = new Block(96, Material.rock, true);
                                              
        public static Block trapdoor = trapDoor;
        public static Block blockSilverfish = new Block(97, Material.rock, true);
                                          
        public static Block field_wood = new Block(60, Material.rock, true);
        public static Block furnaceIdle = new Block(61, Material.rock, true);
        public static Block furnaceBurning = new Block(62, Material.rock, true);
        public static Block musicBlock = new Block(25, Material.rock, true);
        public static Block blockBed = new Block(26, Material.rock, true);
        public static Block minecartCrate = new Block(34, Material.rock, true);

        public static final StepSound soundPowderFootstep = new StepSound("stone", 0.5F, 1.0F);
        public static final StepSound soundWoodFootstep = new StepSound("wood", 1.0F, 1.0F);
        public static final StepSound soundGravelFootstep = new StepSound("gravel", 1.0F, 1.0F);
        public static final StepSound soundGrassFootstep = new StepSound("grass", 1.0F, 1.0F);
        public static final StepSound soundStoneFootstep = new StepSound("stone", 1.0F, 1.0F);
        public static final StepSound soundMetalFootstep = new StepSound("metal", 1.0F, 1.5F);
        public static final StepSound soundGlassFootstep = new StepSound("stone", 1.0F, 1.2F);
        public static final StepSound soundClothFootstep = new StepSound("cloth", 1.0F, 1.0F);
        public static final StepSound soundSandFootstep = new StepSound("sand", 1.0F, 1.0F);

        static {
                for (Block block : blocksList) {
                        if (block != null && block.stepSound == null) block.stepSound = soundPowderFootstep;
                }
                endSnapshot();
        }

                                                                                             

                                                
    public boolean canPlace(net.minecraft.core.world.World world, int x, int y, int z) {
        return true;
    }

                                                                      
    public void doPhysics(net.minecraft.core.world.World world, int x, int y, int z, int neighborId) {
                                                                 
    }

                                                               
    public void remove(net.minecraft.core.world.World world, int x, int y, int z) {
                                                               
    }

    @Override public float getStrength(World world,TilePosc pos,Side side,Player player){
        if(com.legacybridge.LegacyIronFenceCompat.exactFence(this))return blockStrength(player);
        return super.getStrength(world,pos,side,player);
    }

                                                                     
    public float blockStrength(net.minecraft.core.entity.player.Player player) {
        return blockHardness;
    }

                                                              
    public float blockStrength(net.minecraft.core.entity.player.Player player, int meta) {
        return blockHardness;
    }

                                
    public float getHardness(int meta) {
        return blockHardness;
    }

                                                                               
    public void ejectRecord(net.minecraft.core.world.World world, int x, int y, int z, int meta) {
                                                                            
    }

                                                                           
                                                                             
                                                        
    public static int getBlockFromDye(int dye) {
        return ~dye & 0xF;
    }

    public static int getDyeFromBlock(int meta) {
        return ~meta & 0xF;
    }
}
