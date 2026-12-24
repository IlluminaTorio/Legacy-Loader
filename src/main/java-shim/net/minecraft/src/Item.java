package net.minecraft.src;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyIdMap;
import com.legacybridge.bridge.LegacyContentRegistryBridge;

   
                                                                             
                                                                         
                                                                           
                                    
  
                                                                           
                                                                             
                                                                          
                                                                       
   
public class Item extends net.minecraft.core.item.Item {
                                                                                     
        public static boolean SNAPSHOT = true;

                                                                                           
        private static final java.util.Map<Integer, Item> BY_SHIFTED = new java.util.HashMap<Integer, Item>();
        private static final java.util.Map<Integer, Item> SYNTHETIC = new java.util.HashMap<Integer, Item>();

        public final int legacyId;
        public final boolean vanillaStatic;
        public final int shiftedIndex;

                                                  
        public int iconIndex;
        public String textureFile;
        public String itemName;
        public float efficiencyOnProperMaterial = 1.0F;
        public int damageVsEntity;
        public Item containerItem;
                                     
        public int maxStackSize = 64;
                                     
        public int maxDamage;
                                
        public boolean bFull3D;
                                 
        public boolean hasSubtypes;
                                                 
        public static java.util.Random itemRand = new java.util.Random();

                                                                    
        public static Item[] itemsList = new Item[65536];

                                                                                   

        public Item(int id) {
                this(id, 64);
        }

        public Item(int id, int maxStackSize) {
                this(id, maxStackSize, true);
        }

        public Item(int id, boolean allocate) {
                this(id, 64, allocate);
        }

        public Item(int id, int maxStackSize, boolean allocate) {
                this(id, maxStackSize, allocate, slotFor(id, allocate));
        }

                                                                                  
                                                                                    
        private Item(int id, int maxStackSize, boolean allocate, int slot) {
                super(keyFor(id, allocate, slot), nsidFor(id, allocate, slot), slot);
                                                                                   
                                                                              
                                                                               
                this.legacyId = id < 0 ? id + 256 : id;
                this.shiftedIndex = this.legacyId;
                this.vanillaStatic = (SNAPSHOT || !allocate) && !(id < 0 && allocate && !SNAPSHOT);
                this.maxStackSize = maxStackSize;
                super.setMaxStackSize(maxStackSize);
                BY_SHIFTED.put(Integer.valueOf(shiftedIndex), this);
                if (this.vanillaStatic) {
                        hideFromEngineRegistry(this);
                        LegacyIdMap.registerItem(this.legacyId, this);
                } else {
                        BridgeRuntime.shimTrackHookItem(this, this.legacyId, this.id);
                        LegacyIdMap.registerItem(this.legacyId, this);
                }
                                                                                   
                                                                                  
                                                                         
                if (this.legacyId >= 0 && this.legacyId < itemsList.length &&
                        (itemsList[this.legacyId] == null || (!vanillaStatic&&(com.legacybridge.LegacyE22Compat.nativeStock(this)!=null||com.legacybridge.LegacyXieCompat.nativeStock(this)!=null)))) {
                        itemsList[this.legacyId] = this;
                }
        }

                                                                              
                                                                            
                                                                           
                                                                             
                                                                          
                                                                            
                                                                           
                                                                  
        private static void hideFromEngineRegistry(Item item) {
                try {
                        if (preJunkHighest < 0) {
                                preJunkHighest = net.minecraft.core.item.Item.highestItemId;
                        }
                        net.minecraft.core.item.Item.itemsMap.remove(item.namespaceID);
                        net.minecraft.core.item.Item.nameToIdMap.remove(item.getKey());
                        if (item.id >= 0 && item.id < net.minecraft.core.item.Item.itemsList.length
                                        && net.minecraft.core.item.Item.itemsList[item.id] == item) {
                                net.minecraft.core.item.Item.itemsList[item.id] = null;
                        }
                        if (net.minecraft.core.item.Item.highestItemId <= item.id) {
                                net.minecraft.core.item.Item.highestItemId = preJunkHighest;
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                                   
        private static int preJunkHighest = -1;

        private static boolean snapshotPath(int id, boolean allocate) {
                if (!allocate) return true;                                           
                if (SNAPSHOT) return true;                                         
                if (id == 0) return true;                            
                return false;                                                                                          
        }

        private static String keyFor(int id, boolean allocate, int slot) {
                if (snapshotPath(id, allocate)) {
                        return "legacybridge.vanilla.item." + id + "." + slot;
                }
                return LegacyContentRegistryBridge.genItemKey(id, slot);
        }

        private static String nsidFor(int id, boolean allocate, int slot) {
        if (snapshotPath(id, allocate)) {
            return "legacybridge:vanilla/item/" + slot;
        }
        return LegacyContentRegistryBridge.genItemNsid(id, slot);
    }

private static int slotFor(int id, boolean allocate) {
        if (snapshotPath(id, allocate)) {
            return LegacyContentRegistryBridge.nextVanillaItemSlot();
        }
        return LegacyContentRegistryBridge.allocItemSlot(id);
    }

        private static void endSnapshot() {
                SNAPSHOT = false;
        }

                                                                                           
        public static Item byShiftedIndex(int shifted) {
                Item it = BY_SHIFTED.get(Integer.valueOf(shifted));
                if (it != null) return it;
                Integer key = Integer.valueOf(shifted);
                it = SYNTHETIC.get(key);
                if (it == null) {
                        it = new Item(shifted, false);
                        SYNTHETIC.put(key, it);
                }
                return it;
        }

           
                                                                         
                                                               
                                                                         
                                                                            
                                                                          
                                                                            
                                                                           
                                                            
           
        private static Item typedVanilla(int shiftedId, String simpleName) {
                try {
                        Class<?> cls = Class.forName("net.minecraft.src." + simpleName);
                        java.lang.reflect.Constructor<?> ctor = cls.getConstructor(int.class);
                        Item typed = (Item) ctor.newInstance(Integer.valueOf(shiftedId));
                        if (typed != null && typed.shiftedIndex == shiftedId) {
                                return typed;
                        }
                } catch (Throwable ignored) {
                                                                                
                                                                             
                }
                return new Item(shiftedId, false);
        }

                                                                                   

        public Item setItemName(String name) {
                this.itemName = name;
                com.legacybridge.LegacyContentRegistry.itemNamed(this, name);
                return this;
        }

        public Item setTextureFile(String file) {
                this.textureFile = file;
                return this;
        }

        public Item setEfficiencyOnProperMaterial(float efficiency) {
                this.efficiencyOnProperMaterial = efficiency;
                return this;
        }

        public Item setMaxStackSize(int size) {
                this.maxStackSize = size;
                super.setMaxStackSize(size);
                return this;
        }

        public Item setMaxDamage(int damage) {
                this.maxDamage = damage;
                super.setMaxDamage(damage);
                return this;
        }

        public Item setHasSubtypes(boolean flag) {
                this.hasSubtypes = flag;
                super.setHasSubtypes(flag);
                return this;
        }

        public Item setIconIndex(int index) {
                this.iconIndex = index;
                if(!vanillaStatic)com.legacybridge.LegacyContentRegistry.noteExplicitItemAtlasIcon(this,index);
                return this;
        }

        public Item setIconIndex(int blockIndex, int itemIndex) {
                this.iconIndex = itemIndex;
                return this;
        }

        public Item setNoRepair() {
                return this;
        }

        public Item setContainerItem(Item container) {
                this.containerItem = container;
                try {
                        if (container != null) {
                                Object bta = container.vanillaStatic
                                        ? com.legacybridge.VanillaItems.resolve(container.legacyId)
                                        : (Object) container;
                                if (bta instanceof net.minecraft.core.item.Item) {
                                        super.setContainerItem((net.minecraft.core.item.Item) bta);
                                }
                        }
                } catch (Throwable ignored) {
                }
                return this;
        }

        public Item getContainerItem() {
                if (this.containerItem != null) return this.containerItem;
                try {
                        net.minecraft.core.item.Item bta = super.getContainerItem();
                        if (bta == null) return null;
                        if (bta instanceof Item) return (Item) bta;
                        int lid = com.legacybridge.LegacyIdMap.legacyItemId(bta);
                        if (lid >= 0 && lid < itemsList.length && itemsList[lid] != null) return itemsList[lid];
                        return byShiftedIndex(lid);
                } catch (Throwable t) {
                        return null;
                }
        }

        public boolean hasContainerItem() {
                return containerItem != null || super.hasContainerItem();
        }

        public String getItemName() {
                return itemName == null ? "legacy.item." + legacyId : itemName;
        }

                                                                                     

           
                                                                           
                                                        
                                                                               
                                                                              
                                                          
          
                                                                                
                                                                            
                                                                              
                                                                        
           
        @Override
        public String getLanguageKey(net.minecraft.core.item.ItemStack stack) {
                if (stack!=null) {
                        String explicit=com.legacybridge.LegacyContentRegistry.itemVariantNameKey(this,stack.getMetadata());
                        if(explicit!=null)return explicit;
                }
                                                                                 
                                                                           
                                                                               
                                                                                
                                                                                 
                                                                            
                                                                         
                                                                              
                                                                             
                                                                              
                                                                             
                                                                        
                                                                           
                try {
                        net.minecraft.core.util.collection.NamespaceID nsid =
                                        this.namespaceID;
                        if (nsid != null) {
                                String ns = nsid.namespace();
                                if (ns != null && ns.length() > 0
                                                && !"legacybridge".equals(ns)
                                                && !"minecraft".equals(ns)) {
                                                                                       
                                                                                       
                                                                                       
                                                                                      
                                                                                  
                                                                                        
                                                                                   
                                                                                 
                                                                                        
                                                                             
                                        if (stack != null) {
                                                try {
                                                        String perMeta = getItemNameIS(
                                                                        com.legacybridge.LegacyCompat.stackOf(stack));
                                                        if (perMeta != null && perMeta.length() > 0
                                                                        && !perMeta.equals(this.itemName)) {
                                                                String owned=com.legacybridge.LegacyContentRegistry.itemCallbackNameKey(this,stack.getMetadata(),perMeta);
                                                                if(owned!=null)return owned;
                                                                com.legacybridge.LegacyContentRegistry.noteLegacyName(perMeta);
                                                                return perMeta;
                                                        }
                                                } catch (Throwable ignored) {
                                                }
                                        }
                                        return super.getLanguageKey(stack);
                                }
                        }
                } catch (Throwable ignored) {
                }
                String legacy = null;
                if (stack != null) {
                        try {
                                legacy = getItemNameIS(com.legacybridge.LegacyCompat.stackOf(stack));
                        } catch (Throwable ignored) {
                        }
                }
                if (legacy == null || legacy.length() == 0) legacy = this.itemName;
                if (legacy != null && legacy.length() > 0) {
                        com.legacybridge.LegacyContentRegistry.noteLegacyName(legacy);
                        return legacy;
                }
                return super.getLanguageKey(stack);
        }

        public int getItemIconFromDamage(int damage) {
                return iconIndex;
        }

        public int getMaxDamage() {
                return super.getMaxDamage();
        }

        public boolean isDamageable() {
                return super.getMaxDamage() > 0;
        }

        public ItemStack getContainerItemStack(ItemStack stack) {
                return null;
        }

        public String getItemNameIS(ItemStack stack) {
                return itemName;
        }

        public int getItemStackLimit() {
                return super.getItemStackLimit(null);
        }

                                                                        

        public boolean canHarvestBlock(Block block) {
                return false;
        }

                                                                                    
                                                                                 
                                                     

                                                                                 
                                                                        
                                                                                
                                                                                 
        public net.minecraft.core.item.Item toCore() {
                if(!vanillaStatic){var stock=com.legacybridge.LegacyE22Compat.nativeStock(this);if(stock!=null)return stock;stock=com.legacybridge.LegacyXieCompat.nativeStock(this);if(stock!=null)return stock;}
                if (vanillaStatic) {
                        Object real = com.legacybridge.VanillaItems.byLegacyId(legacyId);
                        if (real instanceof net.minecraft.core.item.Item && real != this) {
                                return (net.minecraft.core.item.Item) real;
                        }
                }
                return this;
        }

        @Override
        public boolean onUseOnBlock(net.minecraft.core.item.ItemStack stack, net.minecraft.core.world.World world,
                                    net.minecraft.core.entity.player.Player player, net.minecraft.core.world.pos.TilePosc pos,
                                    net.minecraft.core.util.helper.Side side, double hx, double hy) {
            if(com.legacybridge.LegacyCeilingStairsCompat.unsupportedSawTarget(this,world,pos))return false;
            net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(stack);
            int countBeforeUse = view == null ? 0 : view.stackSize;
                                                                              
                                                                             
                                                                          
            boolean ee=com.legacybridge.LegacyEquivalentExchangeCompat.usesPlayerContext(this);
            var priorEE=ee?com.legacybridge.LegacyEquivalentExchangeCompat.enter(player):null;
            boolean r;
            try {
                r = this instanceof ItemRecord record&&"ItemAetherRecord".equals(getClass().getName())&&com.legacybridge.BridgeRuntime.ownerOfClass("mod_Aether")!=null
                    ?record.insertNativeRecord(view,player,world,pos.x(),pos.y(),pos.z(),side.id)
                    :onItemUse(view, player, world, pos.x(), pos.y(), pos.z(),side.id,(float)hx,(float)hy,0.0F);
            } finally { if(ee)com.legacybridge.LegacyEquivalentExchangeCompat.exit(priorEE); }
                                                                                                         
                                                                                                   
            if (view != null && player != null && !player.getGamemode().hasBlockConsumption()
                            && view.stackSize < countBeforeUse) view.stackSize = countBeforeUse;
            com.legacybridge.LegacyCompat.syncBack(view);
            return r;
        }

                                                                                         
        public boolean onItemUse(ItemStack stack, net.minecraft.core.entity.player.Player player, net.minecraft.core.world.World world,
                                 int x, int y, int z, int side, float hx, float hy, float hz) {
            return onItemUse(stack, player, world, x, y, z, side, hx, hy);
        }

                                                
        public boolean onItemUse(ItemStack stack, net.minecraft.core.entity.player.Player player, net.minecraft.core.world.World world,
                                 int x, int y, int z, int side, float hx, float hy) {
            return onItemUse(stack, player, world, x, y, z, side);
        }

        @Override
        public net.minecraft.core.item.ItemStack onUse(net.minecraft.core.item.ItemStack stack, net.minecraft.core.world.World world,
                                                       net.minecraft.core.entity.player.Player player) {
                net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(stack);
                int originalCount = view.stackSize;
                int originalDamage = view.itemDamage;
                net.minecraft.src.ItemStack __out = onItemRightClick(view, world, player);
                net.minecraft.core.item.ItemStack brhFoodRemainder=com.legacybridge.LegacyBRHFoodCompat.remainder(this,stack,view,__out,originalCount,world,player);
                if(brhFoodRemainder!=null)return brhFoodRemainder;
                if (__out == view) {
                                                                           
                                                                        
                                                                          
                        if (view.stackSize == originalCount) view.stackSize = stack.stackSize;
                        if (view.itemDamage == originalDamage) view.itemDamage = stack.getMetadata();
                        com.legacybridge.LegacyCompat.syncBack(view);
                        return stack;
                }
                if (__out != null) com.legacybridge.LegacyCompat.syncBack(__out);
            return com.legacybridge.LegacyCompat.btaStackOf(__out);
        }

                                                                     
        public ItemStack onItemRightClick(ItemStack stack, net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player) {
                return stack;
        }

        @Override
        public void inventoryTick(net.minecraft.core.item.ItemStack stack, net.minecraft.core.world.World world,
                                  net.minecraft.core.entity.Entity entity, int slot, boolean selected) {
                onUpdate(com.legacybridge.LegacyCompat.stackOf(stack), world, entity, slot, selected);
        }

                               
        public void onUpdate(ItemStack stack, net.minecraft.core.world.World world, net.minecraft.core.entity.Entity entity, int slot, boolean selected) {
        }

                                                                                    

                                                                   
                                                                             
                                                                            
        public boolean hitEntity(ItemStack stack, net.minecraft.core.entity.Mob target, net.minecraft.core.entity.Mob attacker) {
            return false;
        }

        @Override
        public boolean hitEntity(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Mob target, net.minecraft.core.entity.Mob attacker) {
                net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(stack);
                boolean r = hitEntity(view, target, attacker);
                com.legacybridge.LegacyCompat.syncBack(view);
                return r;
        }

                                                                           
                                                                            
                                                                             
                                                                           
                                                                           
                                                       
        public int getDamageVsEntity(net.minecraft.core.entity.Entity entity) {
            return this.damageVsEntity < 1 ? 1 : this.damageVsEntity;
        }

                                                                                
        public boolean onBlockDestroyed(ItemStack stack, net.minecraft.core.world.World world, int x, int y, int z, int side, net.minecraft.core.entity.Mob mob) {
            return false;
        }

        @Override
        public boolean onBlockDestroyed(net.minecraft.core.item.ItemStack stack, net.minecraft.core.world.World world,
                                        net.minecraft.core.entity.Mob mob, net.minecraft.core.block.Block block,
                                        net.minecraft.core.world.pos.TilePosc pos, net.minecraft.core.util.helper.Side side) {
                net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(stack);
                                                                                 
                                                                                 
                                                                               
                                                                               
                int legacyBlockId=block==null?0:com.legacybridge.LegacyIdMap.legacyBlockId(block);
                if(legacyBlockId<0)legacyBlockId=block.id();
                boolean r = onBlockDestroyed(view, legacyBlockId, pos.x(), pos.y(), pos.z(), mob);
                if (!r) {
                        r = onBlockDestroyed(view, world, pos.x(), pos.y(), pos.z(), side.id, mob);
                }
                com.legacybridge.LegacyCompat.syncBack(view);
                return r;
        }

                                            
        public float getStrVsBlock(ItemStack stack, Block block) {
            return 1.0F;
        }

                                                
        @Override
        public float getStrVsBlock(net.minecraft.core.item.ItemStack stack, net.minecraft.core.block.Block block) {
            return getStrVsBlock(com.legacybridge.LegacyCompat.stackOf(stack), Block.shimOf(block));
        }

                                                                              
        @Override
        public boolean canHarvestBlock(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Mob mob, net.minecraft.core.block.Block block) {
            return canHarvestBlock(Block.shimOf(block));
        }

                                                            
        @Override
        public int getDamageVsEntity(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Entity entity) {
            return getDamageVsEntity(entity);
        }

                                                                                     
        public boolean itemInteractionForEntity(ItemStack stack, net.minecraft.core.entity.player.Player player, net.minecraft.core.entity.Mob target) {
            return false;
        }

           
                                                                              
                                                                             
                                                                             
                                                                    
           
        @Override
        public boolean interactsWithEntity(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Entity entity) {
            return super.interactsWithEntity(stack, entity);
        }

                                                                                   
        @Override
        public boolean useOnEntity(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.player.Player player, net.minecraft.core.entity.Mob target) {
            net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(stack);
            boolean handled = itemInteractionForEntity(view, player, target);
                                                                       
                                                                           
                                                                            
                                                                         
            if(!handled&&view!=null&&target!=null){
                int before=view.stackSize,damage=view.getItemDamage();
                saddleEntity(view,target);
                handled=view.stackSize!=before||view.getItemDamage()!=damage;
                if(handled&&!player.getGamemode().hasBlockConsumption())view.stackSize=before;
            }
            com.legacybridge.LegacyCompat.syncBack(view);
            return handled;
        }

        public boolean isDamagable() {
            return super.getMaxDamage() > 0;
        }

        public Item setFull3D() {
            return this;
        }

        public boolean isFull3D() {
            return false;
        }

        public boolean shouldRotateAroundWhenRendering() {
            return false;
        }

        public String getStatName() {
            return getItemName();
        }

        public int getColorFromDamage(int damage) {
            return this.iconIndex;
        }

        public int getIconIndex(ItemStack stack) {
            return this.iconIndex;
        }

                                                                         
                                                                                
        public int getPlacedBlockMetadata(int damage) {
            return 0;
        }

        public int getPlacedBlockMetadata(ItemStack stack) {
            return 0;
        }

        public void onCreated(ItemStack stack, net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player) {
        }

        public void saddleEntity(net.minecraft.core.world.World world, int x, int y, int z, ItemStack stack) {
        }

        public void saddleEntity(ItemStack stack, net.minecraft.core.entity.Mob mob) {
        }

        public Item setIconCoord(int blockIcon, int itemIcon) {
                                                                         
                                                                           
                                                                            
                                                                           
                                                                            
                                                                             
                                                                
            this.iconIndex = blockIcon + itemIcon * 16;
            if(!vanillaStatic)com.legacybridge.LegacyContentRegistry.noteExplicitItemAtlasIcon(this,this.iconIndex);
            return this;
        }

        public Item setIconCoord(double u, double v) {
            return this;
        }

                                                      
        public boolean onItemUse(ItemStack stack, net.minecraft.core.entity.player.Player player, net.minecraft.core.world.World world,
                                 int x, int y, int z, int side) {
            return false;
        }

                                                                                     
                                                                              
                                                                                     
                                                                          

        public static Item shovelSteel = new ItemSpade(256, EnumToolMaterial.IRON);
        public static Item pickaxeSteel = new ItemPickaxe(257, EnumToolMaterial.IRON);
        public static Item axeSteel = new ItemAxe(258, EnumToolMaterial.IRON);
           
                                                                             
                                                           
                                                                         
                                                                        
                                                                              
                                                                             
                                                                             
                                                                          
                                      
           
        public static Item flintAndSteel = typedVanilla(259, "ItemFlintAndSteel");
        public static Item appleRed = new Item(260, false);
        public static Item bow = new Item(261, false);
        public static Item arrow = new Item(262, false);
        public static Item coal = new Item(263, false);
        public static Item diamond = new Item(264, false);
        public static Item ingotIron = new Item(265, false);
        public static Item ingotGold = new Item(266, false);
        public static Item swordSteel = new ItemSword(267, EnumToolMaterial.IRON);
        public static Item swordWood = new ItemSword(268, EnumToolMaterial.WOOD);
        public static Item shovelWood = new ItemSpade(269, EnumToolMaterial.WOOD);
        public static Item pickaxeWood = new ItemPickaxe(270, EnumToolMaterial.WOOD);
        public static Item axeWood = new ItemAxe(271, EnumToolMaterial.WOOD);
        public static Item swordStone = new ItemSword(272, EnumToolMaterial.STONE);
        public static Item shovelStone = new ItemSpade(273, EnumToolMaterial.STONE);
        public static Item pickaxeStone = new ItemPickaxe(274, EnumToolMaterial.STONE);
        public static Item axeStone = new ItemAxe(275, EnumToolMaterial.STONE);
        public static Item swordDiamond = new ItemSword(276, EnumToolMaterial.EMERALD);
        public static Item shovelDiamond = new ItemSpade(277, EnumToolMaterial.EMERALD);
        public static Item pickaxeDiamond = new ItemPickaxe(278, EnumToolMaterial.EMERALD);
        public static Item axeDiamond = new ItemAxe(279, EnumToolMaterial.EMERALD);
        public static Item stick = new Item(280, false);
        public static Item bowlEmpty = new Item(281, false);
        public static Item bowlSoup = new Item(282, false);
        public static Item swordGold = new ItemSword(283, EnumToolMaterial.GOLD);
        public static Item shovelGold = new ItemSpade(284, EnumToolMaterial.GOLD);
        public static Item pickaxeGold = new ItemPickaxe(285, EnumToolMaterial.GOLD);
        public static Item axeGold = new ItemAxe(286, EnumToolMaterial.GOLD);
        public static Item silk = new Item(287, false);
        public static Item feather = new Item(288, false);
        public static Item gunpowder = new Item(289, false);
        public static Item hoeWood = new ItemHoe(290, EnumToolMaterial.WOOD);
        public static Item hoeStone = new ItemHoe(291, EnumToolMaterial.STONE);
        public static Item hoeSteel = new ItemHoe(292, EnumToolMaterial.IRON);
        public static Item hoeDiamond = new ItemHoe(293, EnumToolMaterial.EMERALD);
        public static Item hoeGold = new ItemHoe(294, EnumToolMaterial.GOLD);
        public static Item seeds = new Item(295, false);
        public static Item wheat = new Item(296, false);
        public static Item bread = new Item(297, false);
        public static Item helmetLeather = new ItemArmor(298, 0, 0, 0);
        public static Item plateLeather = new ItemArmor(299, 0, 0, 1);
        public static Item legsLeather = new ItemArmor(300, 0, 0, 2);
        public static Item bootsLeather = new ItemArmor(301, 0, 0, 3);
        public static Item helmetChain = new ItemArmor(302, 1, 1, 0);
        public static Item plateChain = new ItemArmor(303, 1, 1, 1);
        public static Item legsChain = new ItemArmor(304, 1, 1, 2);
        public static Item bootsChain = new ItemArmor(305, 1, 1, 3);
        public static Item helmetSteel = new ItemArmor(306, 2, 2, 0);
        public static Item plateSteel = new ItemArmor(307, 2, 2, 1);
        public static Item legsSteel = new ItemArmor(308, 2, 2, 2);
        public static Item bootsSteel = new ItemArmor(309, 2, 2, 3);
        public static Item helmetDiamond = new ItemArmor(310, 3, 3, 0);
        public static Item plateDiamond = new ItemArmor(311, 3, 3, 1);
        public static Item legsDiamond = new ItemArmor(312, 3, 3, 2);
        public static Item bootsDiamond = new ItemArmor(313, 3, 3, 3);
        public static Item helmetGold = new ItemArmor(314, 1, 4, 0);
        public static Item plateGold = new ItemArmor(315, 1, 4, 1);
        public static Item legsGold = new ItemArmor(316, 1, 4, 2);
        public static Item bootsGold = new ItemArmor(317, 1, 4, 3);
        public static Item flint = new Item(318, false);
        public static Item porkRaw = new Item(319, false);
        public static Item porkCooked = new Item(320, false);
        public static Item painting = new Item(321, false);
        public static Item appleGold = new Item(322, false);
        public static Item sign = new Item(323, false);
        public static Item doorWood = new Item(324, false);
        public static Item bucketEmpty = new Item(325, false);
        public static Item bucketWater = new Item(326, false);
        public static Item bucketLava = new Item(327, false);
        public static Item minecartEmpty = new Item(328, false);
        public static Item saddle = new Item(329, false);
        public static Item doorSteel = new Item(330, false);
        public static Item redstone = new Item(331, false);
        public static Item snowball = new Item(332, false);
        public static Item boat = new Item(333, false);
        public static Item leather = new Item(334, false);
        public static Item bucketMilk = new Item(335, false);
        public static Item brick = new Item(336, false);
        public static Item clay = new Item(337, false);
        public static Item reed = new Item(338, false);
        public static Item paper = new Item(339, false);
        public static Item book = new Item(340, false);
        public static Item slimeBall = new Item(341, false);
        public static Item minecartCrate = new Item(342, false);
        public static Item minecartPowered = new Item(343, false);
        public static Item egg = new Item(344, false);
        public static Item compass = new Item(345, false);
        public static Item fishingRod = new Item(346, false);
        public static Item pocketSundial = new Item(347, false);
        public static Item lightStoneDust = new Item(348, false);
        public static Item fishRaw = new Item(349, false);
        public static Item fishCooked = new Item(350, false);
        public static Item dyePowder = new Item(351, false);
        public static Item bone = new Item(352, false);
        public static Item sugar = new Item(353, false);
        public static Item cake = new Item(354, false);
        public static Item bed = new Item(355, false);
        public static Item redstoneRepeater = new Item(356, false);
        public static Item cookie = new Item(357, false);
        public static ItemMap mapItem = new ItemMap(358);
        public static ItemShears shears = new ItemShears(359);
        public static Item record13 = new Item(2256, false);
        public static Item recordCat = new Item(2257, false);

                                                           
        public static String recordName = "";

        static {
                                                                                      
                                                                                                 
                if (itemsList[35] == null) new Item(35, false);
                endSnapshot();
        }

                                     

                                                                            
                                                                                                  
                                                                                 
        public boolean onBlockDestroyed(ItemStack stack, int blockId, int x, int y,
                        int z, net.minecraft.core.entity.Mob mob) {
                return false;
        }



}
