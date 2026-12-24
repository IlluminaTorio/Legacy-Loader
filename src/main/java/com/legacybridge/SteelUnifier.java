package com.legacybridge;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import java.util.*;

                                                                                              
public final class SteelUnifier {
    private SteelUnifier() {}
    private record Target(int id, int meta) {}
    public record LegacyAlias(int id, int meta, int canonicalId, Object item) {}
    private record Found(Target target, String owner, int legacyId, int legacyMeta, Item original) {}
    private static volatile Map<Long, Found> aliases = Map.of();
    private static final ThreadLocal<Boolean> discovering = ThreadLocal.withInitial(() -> false);
    private static long key(int id, int meta) { return ((long) id << 32) | (meta & 0xffffffffL); }
    private static String token(String name) {
        if (name == null) return "";
        int colon=name.lastIndexOf(':'); if(colon>=0) name=name.substring(colon+1);
        int slash=name.lastIndexOf('/'); if(slash>=0) name=name.substring(slash+1);
        name=name.replaceFirst("(?i)\\.name$", "").replaceFirst("[_./][0-9]+$", "");
        name=name.replaceFirst("(?i)^(item|tile)\\.[^.]+\\.", "");
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "")
                .replaceFirst("^(item|tile)(?=steel|ingot|block|crude|refined)", "");
    }
                                                                                                                    
    static String kind(String name, boolean block) {
        String local=name==null?"":name.toLowerCase(Locale.ROOT).strip().replaceAll("\\s+", " ");
        if (block && Set.of("сталь", "стальной блок", "блок стали").contains(local)) return "block";
        if (!block && Set.of("сталь", "стальной слиток", "слиток стали").contains(local)) return "ingot";
        if (!block && Set.of("сырая сталь", "необработанная сталь", "слиток сырой стали").contains(local)) return "crude";
        String s=token(name);
        if (block) return switch(s) {
            case "steel", "steelblock", "blocksteel", "blockofsteel", "steelstorageblock", "solidsteelblock" -> "block";
            default -> null;
        };
        return switch(s) {
            case "steel", "steelingot", "ingotsteel", "refinedsteelingot", "ingotrefinedsteel", "refinedsteel" -> "ingot";
            case "crudesteel", "crudesteelingot", "ingotcrudesteel", "steelcrudeingot", "ingotsteelcrude" -> "crude";
            default -> null;
        };
    }
    private static Target target(String kind) {
        if (kind == null) return null;
        Item i=switch(kind) {
            case "ingot" -> Items.INGOT_STEEL;
            case "crude" -> Items.INGOT_STEEL_CRUDE;
            case "block" -> Item.itemsList[Blocks.BLOCK_STEEL.id()];
            default -> null;
        };
        return i==null?null:new Target(i.id,0);
    }
    private static Found find(int id,int meta) {
        Found f=aliases.get(key(id,meta));
        if(f==null&&meta==-1) { Found zero=aliases.get(key(id,0)); if(zero!=null&&!zero.original.getHasSubtypes())f=zero; }
        return f;
    }
    public static boolean isAlias(int id,int meta) { return find(id,meta)!=null; }
    public static void normalize(ItemStack stack) {
        if(stack==null||aliases.isEmpty())return;
        Found f=find(stack.itemID,stack.getMetadata());
        if(f==null||discovering.get())return;
        stack.itemID=f.target.id;
        stack.setMetadata(f.target.meta);
    }
                                                                                 
    public static synchronized void refresh() {
        if (!VanillaItems.ready() || Items.INGOT_STEEL == null || Item.itemsList==null || discovering.get()) return;
        discovering.set(true);
        try {
            Map<Long,Found> next=new LinkedHashMap<>();
            IdentityHashMap<Item,LegacyContentRegistry.PendingItem> oldItems=new IdentityHashMap<>();
            Map<Integer,LegacyContentRegistry.PendingBlock> oldBlocks=new HashMap<>();
            for(var p: LegacyContentRegistry.items()) if(p.btaItem instanceof Item i)oldItems.put(i,p);
            for(var p: LegacyContentRegistry.blocks()) if(p.btaBlock instanceof net.minecraft.core.block.Block<?> b)oldBlocks.put(b.id(),p);
            Set<Item> seen=Collections.newSetFromMap(new IdentityHashMap<>());
            for(Item item:Item.itemsList){
                if(item==null||!seen.add(item)||item.namespaceID==null||"minecraft".equals(item.namespaceID.namespace()))continue;
                if(item==Items.INGOT_STEEL||item==Items.INGOT_STEEL_CRUDE||item.id==Blocks.BLOCK_STEEL.id())continue;
                if(item instanceof net.minecraft.src.Item shim && shim.vanillaStatic)continue;
                boolean block=item instanceof ItemBlock<?>||item instanceof net.minecraft.src.ItemBlock;
                var pending=oldItems.get(item);
                var pb=item instanceof ItemBlock<?> i?oldBlocks.get(i.getBlock().id()):null;
                if(pb==null&&item instanceof net.minecraft.src.ItemBlock i){
                    for(var q:oldBlocks.values())if(q.legacyId==i.getBlockID()&&pending!=null&&pending.modId.equals(q.modId)){pb=q;break;}
                }
                String owner=pending!=null?pending.modId:pb!=null?pb.modId:item.namespaceID.namespace();
                int legacyId=pending!=null?pending.legacyId:pb!=null?pb.legacyId:-1;
                boolean subtype=item.getHasSubtypes()||block;
                int limit=subtype?16:1;
                for(int meta=0;meta<limit;meta++){
                    try{
                        ItemStack probe=new ItemStack(item,1,meta);
                        String lang=item.getLanguageKey(probe);
                        String original=LegacyContentRegistry.steelTranslation(lang);
                        String k=kind(original,block);
                        if(k==null)k=kind(lang,block);
                        if(k==null && meta==0){
                            k=kind(pending!=null?pending.display:pb!=null?pb.display:null,block);
                            if(k==null)k=kind(item.namespaceID.value(),block);
                        }
                                                                                                                    
                        if(meta>0 && k!=null && lang!=null && lang.equals(item.getLanguageKey(new ItemStack(item,1,0)))
                                && (original==null || original.equals(LegacyContentRegistry.steelTranslation(item.getLanguageKey(new ItemStack(item,1,0)))))) continue;
                        Target t=target(k);
                        if(t==null||t.id==item.id)continue;
                        next.put(key(item.id,meta),new Found(t,owner,legacyId,meta,item));
                    }catch(RuntimeException|LinkageError ignored){}
                }
            }
            if(!next.equals(aliases)){
                aliases=Map.copyOf(next);
                for(var entry:next.entrySet()) Logger.info("[steel] "+entry.getValue().original.namespaceID+":"+entry.getValue().legacyMeta+" -> "+Item.itemsList[entry.getValue().target.id].namespaceID);
                Logger.info("[steel] "+next.size()+" duplicate steel variants unified");
            }
        } catch(RuntimeException|LinkageError ex){Logger.warn("[steel] discovery failed: "+ex);}
        finally{discovering.remove();}
        if(!aliases.isEmpty()) { normalizeRecipes(); normalizeGroups(); }
    }
                                                                                                                   
    public static LegacyAlias legacyAlias(ItemStack core) {
        if(core==null||aliases.isEmpty()||discovering.get())return null;
        normalize(core);
        if(core.itemID!=Items.INGOT_STEEL.id&&core.itemID!=Items.INGOT_STEEL_CRUDE.id&&core.itemID!=Blocks.BLOCK_STEEL.id())return null;
        LegacyModContainer c=BridgeRuntime.owner(null);
        Found found=null;
        for(Found f:aliases.values()){
            if(f.legacyId<0||f.target.id!=core.itemID||!(f.original instanceof net.minecraft.src.Item))continue;
            if(c!=null&&!c.id.equals(f.owner))continue;
            if(found!=null&&(found.legacyId!=f.legacyId||found.legacyMeta!=f.legacyMeta||!found.owner.equals(f.owner)))return null;
            found=f;
        }
        return found==null?null:new LegacyAlias(found.legacyId,found.legacyMeta,found.target.id,found.original);
    }
    public static void normalizeTree(Object value){if(aliases.isEmpty()||value==null)return;if(value instanceof ItemStack stack){normalize(stack);return;}normalizeTree(value,Collections.newSetFromMap(new IdentityHashMap<>()),0);}
    private static void normalizeTree(Object v,Set<Object> seen,int depth){
        if(v==null||depth>8||!seen.add(v))return;
        if(v instanceof ItemStack s)normalize(s);
        else if(v instanceof RecipeSymbol s) {normalize(s.getStack()); try{normalizeTree(s.resolve(),seen,depth+1);}catch(RuntimeException|LinkageError ignored){}}
        else if(v instanceof net.minecraft.core.WeightedRandomBag<?> bag)normalizeTree(bag.getEntries(),seen,depth+1);
        else if(v instanceof Iterable<?> values)for(Object x:values)normalizeTree(x,seen,depth+1);
        else if(v instanceof Object[] values)for(Object x:values)normalizeTree(x,seen,depth+1);
        else if(v instanceof Map<?,?> m)for(Object x:m.values())normalizeTree(x,seen,depth+1);
    }
                                                                                                                   
    public static boolean redundantRecipe(RecipeEntryBase<?,?,?> e) {
        if (aliases.isEmpty() || e == null) return false;
        if (!(e instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped
                || e instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless
                || e instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace)) return false;
        if (!(e.getOutput() instanceof ItemStack output)) return false;
        normalize(output);
        if (output.itemID!=Items.INGOT_STEEL.id && output.itemID!=Items.INGOT_STEEL_CRUDE.id && output.itemID!=Blocks.BLOCK_STEEL.id()) return false;
        if (!output.getData().getValue().isEmpty()) return false;
        Object input=e.getInput(); List<?> symbols;
        if(input instanceof RecipeSymbol s)symbols=List.of(s);
        else if(input instanceof Object[] a)symbols=Arrays.asList(a);
        else if(input instanceof List<?> list)symbols=list;
        else return false;
        long consumed=0;
        for(Object value:symbols){
            if(value==null) continue;
            if(!(value instanceof RecipeSymbol symbol)) return false;
            List<ItemStack> choices=symbol.resolve();
            if(choices.isEmpty())return false;
            for(ItemStack choice:choices){normalize(choice);if(choice.itemID!=output.itemID||choice.getMetadata()!=output.getMetadata()||!choice.getData().getValue().isEmpty())return false;}
            consumed+=Math.max(1,symbol.getAmount());
        }
        return consumed>0&&output.stackSize>=consumed;
    }
    public static void normalizeRecipes(){
        if(aliases.isEmpty()||Registries.RECIPES==null)return;
        try{
            for(Object v:new ArrayList<>(Registries.RECIPES.getAllRecipes()))if(v instanceof RecipeEntryBase<?,?,?> e){
                normalizeTree(e.getInput());normalizeTree(e.getOutput());normalizeTree(e.getData());
                if(redundantRecipe(e)&&e.parent!=null){String recipeKey=e.parent.getKey(e);if(recipeKey!=null){e.parent.unregister(recipeKey);Logger.info("[steel] removed redundant conversion "+recipeKey);}}
            }
            Registries.RECIPES.invalidateCaches();
        } catch(RuntimeException|LinkageError ex){Logger.warn("[steel] recipe normalization failed: "+ex);}
    }
    public static void dedupe(List<?> list){
        if(aliases.isEmpty()||list==null)return;
        Set<Long> seen=new HashSet<>();
        try{var it=list.iterator();while(it.hasNext())if(it.next() instanceof ItemStack s){normalize(s);if(s.itemID==Items.INGOT_STEEL.id||s.itemID==Items.INGOT_STEEL_CRUDE.id||s.itemID==Blocks.BLOCK_STEEL.id()){if(!seen.add(key(s.itemID,s.getMetadata())))it.remove();}}}
        catch(UnsupportedOperationException ignored){}
    }
    private static void normalizeGroups(){try{for(List<ItemStack> group:Registries.ITEM_GROUPS.values())dedupe(group);}catch(RuntimeException|LinkageError ex){Logger.warn("[steel] group normalization failed: "+ex);}}
    public static void normalizeCreative(){try{dedupe(net.minecraft.core.player.inventory.menu.MenuInventoryCreative.creativeContents);}catch(RuntimeException|LinkageError ignored){}}
}
