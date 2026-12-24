package net.minecraft.src;

import com.legacybridge.LegacyIdMap;
import com.legacybridge.VanillaItems;
import com.legacybridge.LegacyVanillaVariants;
import com.mojang.nbt.tags.CompoundTag;

                                                                   
                                                                             
                                                                            
                                                                        
                                                            
public class ItemStack {
        public int itemID;
        public int stackSize;
                                                                                          
                                                                                        
        public boolean liveInventoryView;
        private transient Runnable liveInventoryChanged;
        private transient boolean liveNotifyFailed;
        public static int legacyStackCount(ItemStack stack) {
                if(stack.liveInventoryView&&stack.backing!=null)stack.stackSize=stack.backing.stackSize;
                return stack.stackSize;
        }
        public static void legacyStackCount(ItemStack stack, int value) {
                stack.stackSize = value;
                if (stack.liveInventoryView && stack.backing != null) {
                        int actual=Math.max(0,value);
                        if(stack.backing.stackSize!=actual){
                                stack.backing.stackSize=actual;
                                stack.notifyLiveInventoryChanged();
                        }
                }
        }
        public static int legacyStackDamage(ItemStack stack){
                return stack.liveInventoryView?stack.getItemDamage():stack.itemDamage;
        }
        public static void legacyStackDamage(ItemStack stack,int value){
                if(stack.liveInventoryView)stack.setItemDamage(value);else stack.itemDamage=value;
        }
        private void refreshLiveSnapshot(){
                if(liveInventoryView&&backing!=null){legacyStackCount(this);getItemDamage();}
        }

                                                                          
                                                                          
                                                                           
        public static ItemStack ofLiveInventory(net.minecraft.core.item.ItemStack stack,Runnable onChanged){
                ItemStack view=of(stack);
                if(view!=null){view.liveInventoryView=true;view.liveInventoryChanged=onChanged;}
                return view;
        }
        private void notifyLiveInventoryChanged(){
                if(liveInventoryChanged!=null)try{liveInventoryChanged.run();}
                catch(RuntimeException|LinkageError failure){
                        if(!liveNotifyFailed){liveNotifyFailed=true;com.legacybridge.Logger.warn("[stack] native inventory dirty callback failed: "+failure);}
                }
        }

        public int itemDamage;

                                                                                
        public transient net.minecraft.core.item.ItemStack backing;

        private transient net.minecraft.core.item.Item constructorItem;
        private transient int constructorItemId;
        private transient Block constructorBlock;
        private transient CompoundTag nativeData;
                                                                                 
        private static final String NATIVE_SAVE_KEY="LegacyBridgeNativeStack";
        private transient String savedNativeKey;
        private transient int savedLegacyId,savedLegacyDamage,savedNativeMeta;
        private transient int steelCanonicalId=-1, steelLegacyId=-1;

        public ItemStack(net.minecraft.core.item.Item item, int size) {
                this(0, size, 0);
                if (item != null) {
                        int legacyId = LegacyVanillaVariants.itemFamily(item);
                        if (legacyId > 0) itemDamage = LegacyVanillaVariants.itemMetadata(item,0);
                        else legacyId = item instanceof Item shim&&!shim.vanillaStatic?shim.legacyId:LegacyIdMap.legacyItemId(item);
                        itemID = legacyId >= 0 ? legacyId : idFallback(item);
                        constructorItem = item;
                        constructorItemId = itemID;
                }
        }

        public ItemStack(Item item) {
                this(item, 1, 0);
        }

        public ItemStack(Block block) {
                this(block, 1, 0);
        }

        public ItemStack(Item item, int size) {
                this(item, size, 0);
        }

        public ItemStack(Block block, int size) {
                this(block, size, 0);
        }

        public ItemStack(int id, int size) {
                this(id, size, 0);
        }

        public ItemStack(Block block, int size, int damage) {
                this(block == null ? 0 : block.legacyId, size, damage);
                constructorBlock = block;
                constructorItemId = itemID;
        }

        public ItemStack(Item item, int size, int damage) {
                this(item == null ? 0 : item.legacyId, size, damage);
                constructorItem = item;
                constructorItemId = itemID;
        }

        public ItemStack(int id, int size, int damage) {
                this.itemID = id;
                this.stackSize = size;
                this.itemDamage = damage;
        }

                                                                               
        public ItemStack(CompoundTag tag) {
                readFromNBT(tag);
        }

                                                                               
                                                                                   
        public Block originalNamedBlock() {
                return itemID == constructorItemId ? constructorBlock : null;
        }
                                                                                 
        public net.minecraft.core.item.Item originalRecipeItem() {
                return itemID == constructorItemId ? constructorItem : null;
        }

        public Item getItem() {
                if(savedNativeKey!=null&&itemID==savedLegacyId){
                    var exact=resolveSavedItem();
                    if(exact==null)return null;                                                  
                    constructorItem=exact;constructorItemId=itemID;
                    if(exact instanceof Item shim)return shim;
                    if(exact instanceof net.minecraft.core.item.block.ItemBlock<?> block){
                        var original=com.legacybridge.LegacyContentRegistry.originalBlockItem(block.getBlock());
                        if(original!=null)return original;
                    }
                    if(LegacyIdMap.legacyItemId(exact)<0&&LegacyVanillaVariants.itemFamily(exact)<0)return null;
                }
                if (constructorItemId == itemID && constructorItem instanceof Item self) return self;
                                                                                
                                                                                
                Object o = LegacyIdMap.itemById(itemID);
                if (o instanceof Item) return (Item) o;
                                                                         
                                                                            
                                                                             
                                                                            
                if(itemID>=0&&itemID<Item.itemsList.length) {
                        Item exact=Item.itemsList[itemID];if(exact!=null&&exact.legacyId==itemID)return exact;
                }
                return Item.byShiftedIndex(itemID);
        }

           
                                                                                   
                                                                         
           
        public CompoundTag writeToNBT(CompoundTag tag) {
                refreshLiveSnapshot();
                tag.putShort("id",(short)itemID);
                tag.putShort("Count",(short)stackSize);
                tag.putShort("Damage",(short)itemDamage);
                int wk=lb$getWkBookId();if(wk>0)tag.putShort("bookId",(short)wk);
                                                                                
                                                                         
                try{
                    CompoundTag extra=new CompoundTag();
                    var actual=stackSize>0?toCore():null;
                    if(actual!=null&&registered(actual.getItem())!=null){
                        extra.putString("Item",actual.getItem().namespaceID.toString());
                        extra.putInt("LegacyId",itemID);extra.putInt("LegacyDamage",itemDamage);
                        extra.putInt("NativeDamage",actual.getMetadata());
                        extra.putCompound("Data",actual.getData().clone());
                        tag.putCompound(NATIVE_SAVE_KEY,extra);
                    }else if(savedNativeKey!=null&&itemID==savedLegacyId&&stackSize>0){
                                                                                  
                        extra.putString("Item",savedNativeKey);
                        extra.putInt("LegacyId",savedLegacyId);extra.putInt("LegacyDamage",savedLegacyDamage);
                        extra.putInt("NativeDamage",savedNativeMeta);
                        if(nativeData!=null)extra.putCompound("Data",nativeData.clone());
                        tag.putCompound(NATIVE_SAVE_KEY,extra);
                    }else if(tag.containsKey(NATIVE_SAVE_KEY))tag.getValue().remove(NATIVE_SAVE_KEY);
                }catch(RuntimeException|LinkageError failure){
                                                                             
                    com.legacybridge.Logger.warn("[stack] could not write native stack extension: "+failure);
                }
                return tag;
        }

                                                                             
                                                                              
        public ItemStack readFromNBT(CompoundTag tag) {
                itemID=tag.getShort("id");stackSize=tag.getShort("Count");itemDamage=tag.getShort("Damage");
                backing=null;liveInventoryView=false;liveInventoryChanged=null;
                constructorItem=null;constructorBlock=null;constructorItemId=-1;
                nativeData=null;savedNativeKey=null;steelCanonicalId=-1;steelLegacyId=-1;
                try{
                    if(tag.containsKey(NATIVE_SAVE_KEY)){
                        var ext=tag.getCompound(NATIVE_SAVE_KEY);
                        if(ext!=null){
                            String key=ext.getString("Item");int oldId=ext.getInteger("LegacyId");
                            if(key!=null&&!key.isBlank()&&oldId==itemID){
                                savedNativeKey=key;savedLegacyId=oldId;savedLegacyDamage=ext.getInteger("LegacyDamage");
                                savedNativeMeta=ext.getInteger("NativeDamage");
                                var data=ext.getCompound("Data");if(data!=null)nativeData=data.clone();
                                constructorItem=resolveSavedItem();constructorItemId=itemID;
                            }
                        }
                    }
                }catch(RuntimeException|LinkageError malformed){savedNativeKey=null;nativeData=null;}
                if(tag.getShort("bookId")>0)lb$setWkBookId(tag.getShort("bookId"));
                return this;
        }

        private net.minecraft.core.item.Item resolveSavedItem(){
                if(savedNativeKey==null)return null;
                try{return registered(net.minecraft.core.item.Item.itemsMap.get(net.minecraft.core.util.collection.NamespaceID.fromPool(savedNativeKey)));}
                catch(Exception|LinkageError bad){return null;}
        }

        public int getItemDamage() {
                                                                                 
                                                                          
                                                                                 
                                                                             
                                                                               
                if (backing != null && !(steelCanonicalId == backing.itemID && steelLegacyId == itemID)) {
                        try {
                                int d = LegacyVanillaVariants.itemMetadata(backing.getItem(),backing.getMetadata());
                                if (d != itemDamage) itemDamage = d;
                        } catch (Throwable ignored) {
                        }
                }
                return itemDamage;
        }

        public void setItemDamage(int d) {
                itemDamage=d;
                if(backing==null || steelCanonicalId==backing.itemID&&steelLegacyId==itemID)return;
                int beforeId=backing.itemID,beforeMeta=backing.getMetadata();
                try{
                        int family=LegacyVanillaVariants.itemFamily(backing.getItem());
                        if(family>0&&family==itemID){
                                var target=LegacyVanillaVariants.itemTarget(family,d);
                                if(target!=null&&target.asItem()!=null&&backing.itemID!=target.asItem().id){
                                        backing.itemID=target.asItem().id;backing.setMetadata(0);
                                }
                        }else backing.setMetadata(d);
                }catch(RuntimeException|LinkageError ignored){}
                if(beforeId!=backing.itemID||beforeMeta!=backing.getMetadata())notifyLiveInventoryChanged();
        }

        public int getMaxStackSize() {
                if (backing != null && itemID == constructorItemId) return backing.getMaxStackSize();
                if (constructorItem != null && itemID == constructorItemId) {
                        net.minecraft.core.item.Item entry = registered(constructorItem);
                        if (entry != null) return entry.getItemStackLimit(null);
                }
                Item item = getItem();
                return item == null ? 64 : item.getItemStackLimit();
        }

        public boolean isStackable() {
                return getMaxStackSize() > 1 && (!isItemStackDamageable() || !isItemDamaged());
        }

        public boolean isItemStackDamageable() { return getMaxDamage() > 0; }

        public static ItemStack copyItemStack(ItemStack stack) { return stack == null ? null : stack.copy(); }

        public static boolean areItemStacksEqual(ItemStack a, ItemStack b) {
                return a == b || a != null && a.isItemStackEqual(b);
        }

        public boolean isItemStackEqual(ItemStack other) {
                return isItemEqual(other) && legacyStackCount(this) == legacyStackCount(other);
        }

        public boolean isStackEqual(ItemStack other) { return isItemStackEqual(other); }

        public ItemStack splitStack(int amount) {
                int available=legacyStackCount(this);
                ItemStack out = copy();
                out.stackSize = Math.max(0, Math.min(amount, available));
                if(liveInventoryView)legacyStackCount(this,available-out.stackSize);
                else { stackSize=available-out.stackSize; if(backing!=null)backing.stackSize=stackSize; }
                return out;
        }

                                                                               
                                                                           
        public int lb$getWkBookId(){
                CompoundTag data=backing!=null?backing.getData():nativeData;
                return data==null?0:data.getInteger("LegacyBridgeWkBookId");
        }
        public void lb$setWkBookId(int id){
                if(id<=0)return;
                if(backing!=null){backing.getData().putInt("LegacyBridgeWkBookId",id);return;}
                if(nativeData==null)nativeData=new CompoundTag();
                nativeData.putInt("LegacyBridgeWkBookId",id);constructorItemId=itemID;
        }
        public ItemStack copy() {
                refreshLiveSnapshot();
                ItemStack out = new ItemStack(itemID, stackSize, itemDamage);
                out.savedNativeKey=savedNativeKey;out.savedNativeMeta=savedNativeMeta;
                out.savedLegacyId=savedLegacyId;out.savedLegacyDamage=savedLegacyDamage;
                out.constructorItem = constructorItem;
                out.constructorItemId = constructorItemId;
                out.constructorBlock = constructorBlock;
                CompoundTag data = backing != null ? backing.getData() : nativeData;
                if (data != null) out.nativeData = data.clone();
                return out;
        }

        public boolean isItemEqual(ItemStack other) {
                if(other==null)return false;
                refreshLiveSnapshot();other.refreshLiveSnapshot();
                if (other.itemID != itemID || other.itemDamage != itemDamage) return false;
                String identity=knownIdentity(),otherIdentity=other.knownIdentity();
                if(identity!=null&&otherIdentity!=null&&!identity.equals(otherIdentity))return false;
                if (itemID == constructorItemId && other.itemID == other.constructorItemId) {
                        if (constructorItem instanceof Item a && other.constructorItem instanceof Item b
                                && !a.vanillaStatic && !b.vanillaStatic && a != b) return false;
                        if (constructorBlock != null && other.constructorBlock != null
                                && !constructorBlock.vanillaStatic && !other.constructorBlock.vanillaStatic
                                && constructorBlock != other.constructorBlock) return false;
                }
                return true;
        }

        private String knownIdentity(){
                if(savedNativeKey!=null&&itemID==savedLegacyId)return savedNativeKey;
                if(itemID==constructorItemId&&constructorItem!=null){
                    var actual=registered(constructorItem);if(actual!=null)return actual.namespaceID.toString();
                }
                return null;
        }

                                                                                       

                                                                                
        public static ItemStack steelView(net.minecraft.core.item.ItemStack core) {
                var alias = com.legacybridge.SteelUnifier.legacyAlias(core);
                if(alias == null || !(alias.item() instanceof Item item)) return null;
                ItemStack shim = new ItemStack(item, core.stackSize, alias.meta());
                shim.itemID = alias.id();
                shim.constructorItemId = alias.id();
                shim.backing = core;
                shim.steelCanonicalId = alias.canonicalId();
                shim.steelLegacyId = alias.id();
                return shim;
        }

                                                                                    
        public static int legacyBucketId(net.minecraft.core.item.ItemStack stack) {
                if(stack==null||!(stack.getItem() instanceof net.minecraft.core.item.ItemBucket))return -1;
                var state=net.minecraft.core.item.ItemBucket.getState(stack);
                if(net.minecraft.core.item.ItemBucket.STATE_WATER.equals(state))return 326;
                if(net.minecraft.core.item.ItemBucket.STATE_LAVA.equals(state))return 327;
                if(net.minecraft.core.item.ItemBucket.STATE_MILK.equals(state))return 335;
                return net.minecraft.core.item.ItemBucket.STATE_EMPTY.equals(state)?325:-1;
        }
        private static net.minecraft.core.util.collection.NamespaceID bucketState(int id) {
                return switch(id) {
                    case 325 -> net.minecraft.core.item.ItemBucket.STATE_EMPTY;
                    case 326 -> net.minecraft.core.item.ItemBucket.STATE_WATER;
                    case 327 -> net.minecraft.core.item.ItemBucket.STATE_LAVA;
                    case 335 -> net.minecraft.core.item.ItemBucket.STATE_MILK;
                    default -> null;
                };
        }
        public static ItemStack of(net.minecraft.core.item.ItemStack core) {
                if (core == null) return null;
                ItemStack steel = steelView(core);
                if (steel != null) return steel;
                int id = legacyBucketId(core);
                int family=LegacyVanillaVariants.itemFamily(core.getItem());
                if(family>0)id=family;
                if(id<0&&core.getItem() instanceof Item token&&!token.vanillaStatic)id=token.legacyId;
                if(id<0)id=LegacyIdMap.legacyItemId(core.getItem());
                if (id < 0 && core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> blockItem) {
                        int beta = LegacyIdMap.legacyBlockId(blockItem.getBlock());
                        if (beta > 0) id = beta;
                }
                ItemStack shim;
                if (id < 0) {
                                                                                   
                                                                           
                                                                       
                        shim = new ItemStack(idFallback(core.getItem()), core.stackSize, core.getMetadata());
                } else {
                        shim = new ItemStack(id, core.stackSize, family>0?LegacyVanillaVariants.itemMetadata(core.getItem(),core.getMetadata()):core.getMetadata());
                }
                shim.backing = core;
                shim.constructorItem = core.getItem();
                shim.constructorItemId = shim.itemID;
                return shim;
        }

                                                                        
                                                                  
        private static int idFallback(net.minecraft.core.item.Item item) {
                return 30000 + Math.abs(System.identityHashCode(item) % 2000);
        }

                                                                      
                                                                                  
        static net.minecraft.core.item.Item registered(net.minecraft.core.item.Item item) {
                if (item instanceof Item shim) item = shim.toCore();
                if (item == null || item.id < 0 || item.id >= net.minecraft.core.item.Item.itemsList.length) return null;
                return net.minecraft.core.item.Item.itemsList[item.id] == item ? item : null;
        }

        private net.minecraft.core.item.ItemStack stackFor(net.minecraft.core.item.Item item) {return stackFor(item,itemDamage);}

        private net.minecraft.core.item.ItemStack stackFor(net.minecraft.core.item.Item item,int metadata) {
                item = registered(item);
                if (item == null) return null;
                CompoundTag data = itemID != constructorItemId ? null : backing == null ? nativeData : backing.getData();
                if (data != null) return new net.minecraft.core.item.ItemStack(item, stackSize, metadata, data);
                return new net.minecraft.core.item.ItemStack(item, stackSize, metadata);
        }

        private net.minecraft.core.item.ItemStack variantStack(Object actual) {
                if(!(actual instanceof net.minecraft.core.block.Block<?> b) || LegacyVanillaVariants.family(b)!=itemID) return null;
                var target=LegacyVanillaVariants.itemTarget(itemID,itemDamage);
                return target==null?null:stackFor(target.asItem(),backing!=null&&backing.getItem()==target.asItem()?backing.getMetadata():0);
        }

        private net.minecraft.core.item.ItemStack blockStack(Object actual) {
                if (!(actual instanceof net.minecraft.core.block.Block<?> b)) return null;
                try { var actualItem=b.asItem();var result=stackFor(actualItem);if(result!=null)return result; } catch(NullPointerException pendingNativeItem){}
                int id=b.id();return id<0||id>=net.minecraft.core.item.Item.itemsList.length?null:stackFor(net.minecraft.core.item.Item.itemsList[id]);
        }

        public net.minecraft.core.item.ItemStack toCore() {
                if(savedNativeKey!=null){
                    if(itemID==savedLegacyId){
                        var exact=resolveSavedItem();
                        if(exact==null)return null;
                        constructorItem=exact;constructorItemId=itemID;
                        if(itemDamage==savedLegacyDamage)return stackFor(exact,savedNativeMeta);
                                                                        
                                                                
                    }else savedNativeKey=null;
                }
                var bucket=bucketState(itemID);
                if(bucket!=null) {
                        if(backing!=null && legacyBucketId(backing)==itemID) {
                                var out=backing.copy();out.stackSize=stackSize;return out;
                        }
                                                                                                
                                                                                             
                        if(net.minecraft.core.item.Items.BUCKET_IRON==null)return null;
                        var actual=net.minecraft.core.item.ItemBucket.createItemStack(net.minecraft.core.item.Items.BUCKET_IRON,bucket,itemID==325?0:1);
                        actual.stackSize=stackSize;return actual;
                }
                if(itemID==constructorItemId && constructorBlock!=null) {
                        Object handle=constructorBlock.vanillaStatic?com.legacybridge.VanillaBlocks.byLegacyId(itemID):constructorBlock.handle();
                        var exact=constructorBlock.vanillaStatic?variantStack(handle):null;
                        if(exact==null)exact=blockStack(handle);if(exact!=null)return exact;
                }
                                                                             
                                                                           
                if(itemID==constructorItemId&&constructorItem instanceof Item explicit&&
                        !explicit.vanillaStatic&&!(explicit instanceof ItemBlock)){
                        var exact=stackFor(explicit);if(exact!=null)return exact;
                }
                                                                            
                                                                            
                                                             
                if (itemID > 0 && itemID < 256) {
                        Object handle=null;
                        if(itemID==constructorItemId&&constructorItem instanceof ItemBlock original)handle=com.legacybridge.LegacyContentRegistry.nativeBlockForOriginalItem(original);
                        if(handle==null&&itemID==constructorItemId&&constructorItem instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)handle=nativeItem.getBlock();
                        if(handle==null)handle=LegacyIdMap.blockHandleById(itemID);
                        if(handle==null)handle=com.legacybridge.VanillaBlocks.byLegacyId(itemID);
                        var block=variantStack(handle);if(block==null)block=blockStack(handle);if(block!=null)return block;
                }
                if(itemID==constructorItemId&&constructorItem!=null) {
                        var exact=stackFor(constructorItem);if(exact!=null)return exact;
                }
                Object h = VanillaItems.isVanillaItem(itemID)
                        ? VanillaItems.resolve(itemID) : LegacyIdMap.itemById(itemID);
                if (h instanceof net.minecraft.core.item.Item item) {
                        var result = stackFor(item);
                        if (result != null) return result;
                }
                if (VanillaItems.isVanillaItem(itemID)) return null;
                                                                                 
                                                                          
                                                                               
                                                                               
                                                                              
                                                                              
                                                                              
                                                               
                Object eng = engineItemById(itemID);
                if (eng instanceof net.minecraft.core.item.Item) {
                        return new net.minecraft.core.item.ItemStack((net.minecraft.core.item.Item) eng, stackSize, itemDamage);
                }
                return null;
        }

        private static Object engineItemById(int id) {
                if (id <= 0) return null;
                try {
                        if (CORE_ITEMS_LIST == null) {
                                CORE_ITEMS_LIST = (Object[]) Class.forName("net.minecraft.core.item.Item")
                                                .getField("itemsList").get(null);
                        }
                        Object[] list = CORE_ITEMS_LIST;
                        if (list == null || id >= list.length) return null;
                        Object it = list[id];
                        if (it == null) return null;
                        if (it instanceof Item && ((Item) it).vanillaStatic) return null;
                        if (it instanceof net.minecraft.core.item.Item) return it;
                        return null;
                } catch (Throwable t) {
                        CORE_ITEMS_LIST = null;                                      
                        return null;
                }
        }

        private static volatile Object[] CORE_ITEMS_LIST;

        public int getIconIndex() {
                Item it = getItem();
                return it == null ? 0 : it.getItemIconFromDamage(itemDamage);
        }

        public int getMaxDamage() {
                if (backing != null && itemID == constructorItemId) return backing.getMaxDamage();
                if (constructorItem != null && itemID == constructorItemId) {
                        var entry = registered(constructorItem);
                        if (entry != null) return entry.getMaxDamage();
                }
                Item it = getItem();
                return it == null ? 0 : it.getMaxDamage();
        }

                                                                                  
                                                                             
                                                                  
                                                                               
        public void onCrafting(net.minecraft.core.world.World world,net.minecraft.core.entity.player.Player player){
            var stats=com.legacybridge.LegacyCompat.objectCraftStats();
            if(itemID>=0&&itemID<stats.length)player.addStat(stats[itemID],stackSize);
            Item item=getItem();if(item!=null)item.onCreated(this,world,player);
            com.legacybridge.LegacyModCrafting.taken(player,this);
            syncToBacking();
        }
        public void damageItem(int amount, net.minecraft.core.entity.Entity entity) {
                if (backing != null) {
                        try {
                                refreshLiveSnapshot();
                                syncToBacking();
                                int beforeCount=backing.stackSize,beforeMeta=backing.getMetadata();
                                backing.damageItem(amount, entity);
                                this.itemDamage = LegacyVanillaVariants.itemMetadata(backing.getItem(),backing.getMetadata());
                                this.stackSize = backing.stackSize;
                                if (backing.stackSize <= 0) this.stackSize = 0;
                                if(beforeCount!=backing.stackSize||beforeMeta!=backing.getMetadata())notifyLiveInventoryChanged();
                                return;
                        } catch (Throwable ignored) {
                        }
                }
                Item it = getItem();
                int maxDmg = getMaxDamage();
                if (it != null && maxDmg > 0) {
                        itemDamage += amount;
                        if (itemDamage > maxDmg) {
                                stackSize = Math.max(0, stackSize - 1);
                                itemDamage = 0;
                        }
                }
        }

                                                                              
                                                                              
                                                       
                                                                            
                                                  
        public void lb$setLiveCount(int value){stackSize=value;syncToBacking();}

        public void syncToBacking() {
                if (backing == null) return;
                int beforeId=backing.itemID,beforeCount=backing.stackSize,beforeMeta=backing.getMetadata();
                try {
                        var bucket=bucketState(itemID);
                        if(bucket!=null && backing.getItem() instanceof net.minecraft.core.item.ItemBucket && legacyBucketId(backing)!=itemID) {
                                net.minecraft.core.item.ItemBucket.setState(backing,bucket);
                                net.minecraft.core.item.ItemBucket.setCharges(backing,itemID==325?0:1);
                        }
                        if (stackSize <= 0) {
                                backing.stackSize = 0;
                        } else if (stackSize != backing.stackSize) {
                                backing.stackSize = stackSize;
                        }
                        int family=LegacyVanillaVariants.itemFamily(backing.getItem());
                        if(family>0 && family==itemID) {
                                var target=LegacyVanillaVariants.itemTarget(family,itemDamage);
                                if(target!=null && target.asItem()!=null && backing.itemID!=target.asItem().id) {
                                        backing.itemID=target.asItem().id;
                                        backing.setMetadata(0);
                                }
                                return;
                        }
                        if (!(steelCanonicalId == backing.itemID && steelLegacyId == itemID) && itemDamage != backing.getMetadata()) {
                                try {
                                        java.lang.reflect.Method sm = backing.getClass()
                                                        .getMethod("setMetadata", int.class);
                                        sm.invoke(backing, itemDamage);
                                } catch (Throwable ignored) {
                                }
                        }
                } catch (Throwable ignored) {
                }finally{
                        if(beforeId!=backing.itemID||beforeCount!=backing.stackSize||beforeMeta!=backing.getMetadata())
                                notifyLiveInventoryChanged();
                }
        }

        public static ItemStack loadItemStackFromNBT(CompoundTag tag) {
                return new ItemStack(tag);
        }

                                     

                                                      
        public net.minecraft.src.ItemStack useItemRightClick(net.minecraft.core.world.World world,
                        net.minecraft.core.entity.player.Player player) {
                return this;
        }

                                        
        public boolean getHasSubtypes() {
                return getItem() != null && getItem().hasSubtypes;
        }

                                       
        public boolean isItemDamaged() {
                return isItemStackDamageable() && itemDamage > 0;
        }

                                                      
        public String getItemName() {
                return getItem() != null && getItem().itemName != null ? getItem().itemName : "item";
        }

                                                                                         
        public String toString() {
                Item it = null;
                if (itemID >= 0 && itemID < Item.itemsList.length) it = Item.itemsList[itemID];
                if (it == null) it = getItem();
                return (it != null && it.itemName != null ? it.itemName : "item#" + itemID) + "x" + stackSize;
        }

}
