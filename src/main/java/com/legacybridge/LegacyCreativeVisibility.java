package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tag.ItemTags;
import java.util.*;
import java.util.regex.Pattern;



public final class LegacyCreativeVisibility {
    private static volatile Map<Item,Integer> INVALID_META=Map.of();
    private static volatile Map<Item,Integer> IC2_META=Map.of();
    private static final String IC2_100="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final Map<String,Integer> IC2_BLOCK_VARIANTS=Map.of(
            "ic2.ItemMachine",16,"ic2.ItemMachine2",2,"ic2.ItemGenerator",6,"ic2.ItemElectricBlock",6,
            "ic2.ItemBlockMetal",4,"ic2.ItemPersonalBlock",2);
    private static final String MILLENAIRE_144="bd7de07c9ecafa9caf61b2faaf0a5189673f767dfd40c03f41bbddc7b740955a";
    private static final String MILLENAIRE_144B="c8ffc318104ef8fbd778f1efc3a86070753209b9c023057377d2c750fb6ee208";
    private static final Set<Item> HIDDEN=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private static final Pattern CAMEL=Pattern.compile("([a-z0-9])([A-Z])");
    private static final Set<String> EXACT=Set.of("debug","testblock","blocktest","testitem","itemtest","testtool","tooltest",
            "dummyblock","blockdummy","dummyitem","itemdummy","placeholderblock","blockplaceholder","placeholderitem","itemplaceholder");
    private LegacyCreativeVisibility(){}
    public static boolean explicitDebugName(String input){
        if(input==null||input.isBlank())return false;
        String s=input.trim().replaceFirst("_[0-9]+$","");
        s=CAMEL.matcher(s).replaceAll("$1 $2").toLowerCase(Locale.ROOT);
        String compact=s.replaceAll("[^a-z0-9]","");



        return EXACT.contains(compact)||Arrays.asList(s.split("[^a-z0-9]+")).contains("debug");
    }
    private static String simple(Object object){return object==null?null:object.getClass().getSimpleName();}
    private static boolean owned(Item item,String mod){return item!=null&&item.namespaceID!=null&&mod.equals(item.namespaceID.namespace())&&!mod.equals("minecraft");}
    public static void markRegistered(){
        FutureSpawnerRules.prepareCatalog();
        FutureStockUse.prepare();
        for(var p:LegacyContentRegistry.items()){
            if(!p.registered||!(p.btaItem instanceof Item item)||!owned(item,p.modId))continue;
            if(explicitDebugName(p.slug)||explicitDebugName(p.display)||explicitDebugName(simple(p.shimItem))||LegacyXieCompat.hiddenDebug(p)||FutureSpawnerRules.hidden(item)||FutureStockUse.hidden(item))mark(item);
        }
        for(var p:LegacyContentRegistry.blocks()){
            if(!p.registered)continue;
            if(isTechnicalBlock(p))markTechnicalBlock(p);
        }
    }
    static void prepareCatalogVariants(){
        prepareRegisteredVariants();
        prepareIC2CatalogVariants();
    }






    private static void prepareRegisteredVariants(){
        Map<Item,Integer> invalid=new IdentityHashMap<>();
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!"millenaire".equals(c.id)||!c.entryClasses.contains("mod_Millenaire"))continue;
            try{
                if(c.jar==null)continue;
                String source=LegacyArchiveCache.fingerprint(c.jar.toPath());
                if(!MILLENAIRE_144.equals(source)&&!MILLENAIRE_144B.equals(source))continue;
                Class<?> type=Class.forName("MLBlockDecorative",false,c.classLoader);
                var names=type.getDeclaredField("names");names.setAccessible(true);
                var textures=type.getDeclaredField("textures");textures.setAccessible(true);
                for(var p:LegacyContentRegistry.blocks()){
                    if(!p.registered||!"millenaire".equals(p.modId)||p.shimBlock==null||p.shimBlock.getClass()!=type
                            ||!(p.btaBlock instanceof Block<?> block)||!p.modId.equals(block.namespaceId().namespace()))continue;
                    var provider=LegacyContentRegistry.originalBlockItem(block);
                    if(provider==null||LegacyContentRegistry.nativeBlockForOriginalItem(provider)!=block||provider.getClass().getClassLoader()!=c.classLoader
                            ||!"MLBlockDecorative$ItemDecorative".equals(provider.getClass().getName()))continue;
                    Item item=block.asItem();if(item==null||!item.getHasSubtypes()||Item.getItem(item.id)!=item)continue;
                    if(!(textures.get(p.shimBlock) instanceof Map<?,?> authoredTextures)||authoredTextures.isEmpty()
                            ||!(names.get(p.shimBlock) instanceof Map<?,?> authoredNames))continue;
                    int mask=0;
                    for(int meta=0;meta<16;meta++)
                        if(!authoredTextures.containsKey(meta)&&!authoredNames.containsKey(meta)
                                &&!LegacyContentRegistry.hasExplicitBlockVariant(p,meta))mask|=1<<meta;
                    if(mask!=0)invalid.put(item,mask);
                }
            }catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError bad){Logger.warn("[catalog] Millenaire registered variants unavailable: "+bad);}
        }
        prepareBtwCatalogVariants(invalid);
        for(var p:LegacyContentRegistry.blocks()){
            if(!p.stationNamed||!p.registered||!(p.btaBlock instanceof Block<?> b)||!p.modId.equals(b.namespaceId().namespace()))continue;
            int valid=com.legacybridge.bridge.LegacyStationContent.authoredAtlasCatalogMask(p.shimBlock);
            if(valid==0)continue;Item item=b.asItem();var token=com.legacybridge.bridge.LegacyStationBlockItems.sourceForNative(item);
            if(item==null||Item.getItem(item.id)!=item||!(token instanceof net.minecraft.src.ItemBlock original)||original.ll$stationFactoryBlock()!=p.shimBlock||!Set.of("net.modificationstation.stationapi.api.template.item.MetaNamedBlockItem","net.newfrontiercraft.nfc.block.item.BioluminescentMushroomBlockItem","net.newfrontiercraft.nfc.block.item.BloodMoonFlowerBlockItem","net.newfrontiercraft.nfc.block.item.SlabBlockItem","net.newfrontiercraft.nfc.block.item.StairBlockItem").contains(original.getClass().getName()))continue;
            int excluded=0xffff&~valid;if(excluded!=0)invalid.put(item,excluded);
        }
        INVALID_META=Collections.unmodifiableMap(invalid);
        if(!invalid.isEmpty())Logger.info("[catalog] exact decorative variant filters="+invalid.size());
    }




    private static void prepareBtwCatalogVariants(Map<Item,Integer> invalid){
        final String exact="4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78";
        Map<String,Integer> counts=Map.of("FCBlockCompanionCube",2,"FCBlockOmniSlab",2,
                "FCBlockPlanter",2,"FCBlockUnfiredPottery",3,"FCBlockVase",16);
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!"fcbetterthanwolves".equals(c.id)||!c.entryClasses.contains("mod_FCBetterThanWolves"))continue;
            try{
                if(c.jar==null||!exact.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
                for(var p:LegacyContentRegistry.blocks()){
                    if(!p.registered||!c.id.equals(p.modId)||p.shimBlock==null||p.shimBlock.getClass().getClassLoader()!=c.classLoader||!(p.btaBlock instanceof Block<?> block)||!c.id.equals(block.namespaceId().namespace()))continue;
                    String klass=p.shimBlock.getClass().getName();Integer count=counts.get(klass);if(count==null)continue;
                    var original=LegacyContentRegistry.originalBlockItem(block);
                    if(original==null||original.getClass().getClassLoader()!=c.classLoader||!original.getClass().getName().equals(klass.replace("FCBlock","FCItem"))||LegacyContentRegistry.nativeBlockForOriginalItem(original)!=block)continue;
                    Item item=block.asItem();if(!owned(item,c.id)||Item.getItem(item.id)!=item)continue;
                    int mask=0xffff&~((1<<count)-1);
                    if(mask!=0)invalid.put(item,mask);
                }
            }catch(java.io.IOException|RuntimeException|LinkageError bad){Logger.warn("[catalog] BTW variants unavailable: "+bad);}
        }
    }




    private static void prepareIC2CatalogVariants(){
        Map<Item,Integer> valid=new IdentityHashMap<>();
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!"ic2".equals(c.id)||!c.entryClasses.contains("mod_IC2"))continue;
            try{
                if(c.jar==null||!IC2_100.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
                for(var p:LegacyContentRegistry.blocks()){
                    if(!p.registered||!"ic2".equals(p.modId)||!(p.btaBlock instanceof Block<?> block)||!p.modId.equals(block.namespaceId().namespace()))continue;
                    var provider=LegacyContentRegistry.originalBlockItem(block);
                    if(provider==null||LegacyContentRegistry.nativeBlockForOriginalItem(provider)!=block||provider.getClass().getClassLoader()!=c.classLoader)continue;
                    Integer count=IC2_BLOCK_VARIANTS.get(provider.getClass().getName());if(count==null)continue;
                    Item item=block.asItem();if(item==null||item.getHasSubtypes()||Item.getItem(item.id)!=item)continue;
                    int mask=0;boolean verified=true;
                    try{
                        for(int meta=0;meta<16;meta++){
                            String name=provider.getItemNameIS(new net.minecraft.src.ItemStack(provider,1,meta));
                            if(meta<count){if(name==null||name.isBlank()){verified=false;break;}mask|=1<<meta;}
                            else if(name!=null){verified=false;break;}
                            else if(LegacyContentRegistry.hasExplicitBlockVariant(p,meta))mask|=1<<meta;
                        }
                    }catch(RuntimeException|LinkageError bad){verified=false;}
                    if(verified&&mask!=0)valid.put(item,mask);
                }
            }catch(java.io.IOException|RuntimeException|LinkageError bad){Logger.warn("[catalog] IC2 variants unavailable: "+bad);}
        }
        IC2_META=Collections.unmodifiableMap(valid);
        if(!valid.isEmpty())Logger.info("[catalog] exact IC2 variant groups="+valid.size());
    }


    public static void appendVerifiedEmiVariants(List<?> stacks){
        var valid=IC2_META;
        appendFutureCatalog(stacks);
        if(valid.isEmpty())return;
        try{
            ClassLoader loader=LegacyCreativeVisibility.class.getClassLoader();
            if(Class.forName("dev.emi.emi.config.EmiConfig",false,loader).getField("populateByCreativeInventory").getBoolean(null))return;
            Map<Item,Integer> present=new IdentityHashMap<>();
            for(Object entry:stacks){
                if(entry==null)continue;
                var method=STACK_METHOD.get(entry.getClass());
                if(method.isEmpty())continue;
                Object raw=method.get().invoke(entry);
                if(raw instanceof ItemStack stack&&valid.containsKey(stack.getItem())&&stack.getMetadata()>=0&&stack.getMetadata()<16)
                    present.merge(stack.getItem(),1<<stack.getMetadata(),(a,b)->a|b);
            }
            var of=Class.forName("dev.emi.emi.api.stack.EmiStack",false,loader).getMethod("of",ItemStack.class);
            @SuppressWarnings("unchecked") List<Object> out=(List<Object>)stacks;

            for(Item item:Item.itemsList){
                Integer mask=valid.get(item);if(mask==null)continue;
                int missing=mask&~present.getOrDefault(item,0);
                for(int meta=0;meta<16;meta++)if((missing&(1<<meta))!=0)
                    out.add(of.invoke(null,new ItemStack(item,1,meta)));
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[catalog] bEMI IC2 variants unavailable: "+bad);}
    }
    private static void appendFutureCatalog(List<?> stacks){
        if(!FutureItemPresentation.hasCatalogEntries())return;
        try{
            ClassLoader loader=LegacyCreativeVisibility.class.getClassLoader();
            if(Class.forName("dev.emi.emi.config.EmiConfig",false,loader).getField("populateByCreativeInventory").getBoolean(null))return;
            Map<Item,List<ItemStack>> present=new IdentityHashMap<>();
            for(Object entry:stacks){if(entry==null)continue;var m=STACK_METHOD.get(entry.getClass());if(m.isEmpty())continue;
                Object raw=m.get().invoke(entry);if(raw instanceof ItemStack stack&&FutureItemPresentation.hasCatalog(stack.getItem()))present.computeIfAbsent(stack.getItem(),k->new ArrayList<>()).add(stack);
            }
            var of=Class.forName("dev.emi.emi.api.stack.EmiStack",false,loader).getMethod("of",ItemStack.class);
            @SuppressWarnings("unchecked") List<Object> out=(List<Object>)stacks;
            for(Item item:Item.itemsList){
                if(item==null||hidden(item)||!FutureItemPresentation.hasCatalog(item))continue;
                var found=present.computeIfAbsent(item,k->new ArrayList<>());
                for(var stack:FutureItemPresentation.catalog(item))if(!FutureItemPresentation.catalogContains(found,stack)){
                    out.add(of.invoke(null,stack.copy()));found.add(stack);
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[future-ui] bEMI source catalog unavailable: "+bad);}
    }
    public static boolean invalidCatalogVariant(ItemStack stack){
        if(stack==null||stack.getItem()==null)return false;
        if(FutureItemPresentation.invalidCatalog(stack))return true;
        if(stack.getMetadata()<0||stack.getMetadata()>=16)return false;
        if(com.legacybridge.experimental.Beta181ItemBlockBridge.invalidCatalogVariant(stack))return true;
        Integer mask=INVALID_META.get(stack.getItem());
        return mask!=null&&(mask&(1<<stack.getMetadata()))!=0;
    }
    private static void mark(Item item){if(item!=null&&HIDDEN.add(item))item.withTags(ItemTags.NOT_IN_CREATIVE_MENU);}
    public static void markAuthored73HiddenBlock(Item item, Block<?> block) {
        if(item instanceof net.minecraft.core.item.block.ItemBlock<?> ib
                && ib.getBlock()==block && block.asItem()==item
                && block.hasTag(BlockTags.NOT_IN_CREATIVE_MENU)) mark(item);
    }
    static void markTechnicalBlock(LegacyContentRegistry.PendingBlock p){
        if(!(p.btaBlock instanceof Block<?> block))return;
        if(LegacyContentRegistry.shimOf(block)!=p.shimBlock&&!(p.stationNamed&&p.modId.equals(block.namespaceId().namespace())&&block.namespaceId().toString().equals(p.modId+":block/"+p.slug)&&com.legacybridge.bridge.LegacyStationContent.authoredTechnicalBlock(p.shimBlock)))return;
        Item item;
        try{item=block.asItem();}catch(RuntimeException|LinkageError noInventoryRepresentation){return;}
        if(!owned(item,p.modId))return;
        block.withTags(BlockTags.NOT_IN_CREATIVE_MENU);mark(item);
    }

    static boolean isTechnicalBlock(LegacyContentRegistry.PendingBlock p) {
        String cls = p.shimBlock == null ? "" : p.shimBlock.getClass().getName();
        String simple = cls.substring(cls.lastIndexOf('.') + 1);
        if(LegacyWecraftCompat.hidden(p))return true;
        if(p.stationNamed&&com.legacybridge.bridge.LegacyStationContent.authoredTechnicalBlock(p.shimBlock))return true;
        try{if(p.btaBlock instanceof Block<?> actual&&com.legacybridge.bridge.LegacyStationBlockItems.automaticItemExcluded(actual.asItem()))return true;}catch(RuntimeException|LinkageError unavailable){}



        if("buildcraftenergy".equals(p.modId)&&(cls.equals("buildcraft.energy.BlockOilFlowing")||cls.equals("buildcraft.energy.BlockOilStill")))return true;

        if (LegacyCreativeVisibility.explicitDebugName(p.slug) || LegacyCreativeVisibility.explicitDebugName(p.display)
                || LegacyCreativeVisibility.explicitDebugName(simple)) return true;



        if(p.shimBlock instanceof net.minecraft.src.BlockContainer container&&container.blockHardness<0&&p.display!=null){
            String lower=p.display.toLowerCase(java.util.Locale.ROOT);
            if(lower.contains("unbreakable")&&lower.contains("inventory storage"))return true;
        }


        if("2by2".equals(p.modId)&&(cls.equals("E22_BlockStep")||cls.equals("E22_BlockCoalStep")))try{
            if(p.shimBlock.getClass().getField("fullStep").get(p.shimBlock)==p.shimBlock&&
               p.shimBlock.getClass().getField("halfStep").get(p.shimBlock)!=p.shimBlock)return true;
        }catch(ReflectiveOperationException ignored){}

        if("allocator".equals(p.modId)&&cls.equals("BlockFan"))try{
            var active=p.shimBlock.getClass().getDeclaredField("isActive");active.setAccessible(true);
            if(active.getBoolean(p.shimBlock))return true;
        }catch(ReflectiveOperationException ignored){}




        if ("ic2".equals(p.modId)) {
            if (cls.equals("ic2.BlockMiningTip") || cls.equals("ic2.BlockResin")
                    || cls.equals("ic2.BlockDynamite") || cls.equals("ic2.BlockIC2Door")
                    || cls.equals("ic2.BlockCable")) return true;
        }



        if ("beer".equals(p.modId)) {
            if (cls.equals("BlockPompe") && p.legacyId == 168
                    || cls.equals("BlockTonneau") && p.legacyId == 163
                    || cls.equals("BlockCropRice") && p.legacyId == 165
                    || cls.equals("BlockCropMalt") && p.legacyId == 166) return true;
        }



        if ("nether".equals(p.modId)) {
            if (cls.equals("BlockNFurnace") && p.slug != null
                    && p.slug.matches("activefurnace(?:_[0-9]+)?")) return true;
            if (cls.equals("BlockNDoor") || cls.equals("BlockNetherCrops")
                    || cls.equals("BlockNetherReed")) return true;
        }


        if ("sunday_drive".equals(p.modId)&&simple.equals("BlockHeadlightBlock"))return true;
        if ("camping".equals(p.modId)&&simple.equals("BlockFabricDoor"))return true;
        if ("fcbetterthanwolves".equals(p.modId)&&simple.equals("FCBlockStokedFire"))return true;
        return p.btaBlock instanceof net.minecraft.core.block.Block<?> b
                && b.hasTag(net.minecraft.core.block.tag.BlockTags.NOT_IN_CREATIVE_MENU);
    }

    public static boolean hiddenBlock(LegacyContentRegistry.PendingBlock p){
        if(isTechnicalBlock(p))return true;
        try{return p.btaBlock instanceof Block<?> b&&hidden(b.asItem());}
        catch(RuntimeException|LinkageError noInventoryRepresentation){return false;}
    }
    public static boolean hidden(Object item){return com.legacybridge.bridge.LegacyStationBlockItems.automaticItemExcluded(item)||HIDDEN.contains(item)||LegacyMillenairePresentation.internalPanelItem(item)||FutureSpawnerRules.hidden(item)||FutureStockUse.hidden(item);}
    private static final ClassValue<java.util.Optional<java.lang.reflect.Method>> STACK_METHOD=new ClassValue<>(){
        @Override protected java.util.Optional<java.lang.reflect.Method> computeValue(Class<?> type){
            try{return java.util.Optional.of(type.getMethod("getItemStack"));}
            catch(ReflectiveOperationException e){return java.util.Optional.empty();}
        }
    };
    public static boolean hiddenEmiStack(Object stack){
        if(stack==null)return false;
        try{
            var method=STACK_METHOD.get(stack.getClass());
            if(method.isEmpty())return false;
            Object s=method.get().invoke(stack);
            return s instanceof ItemStack nativeStack&&(hidden(nativeStack.getItem())||LegacyIc2CableCompat.invalidCatalogStack(nativeStack)||invalidCatalogVariant(nativeStack));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return false;}
    }
}
