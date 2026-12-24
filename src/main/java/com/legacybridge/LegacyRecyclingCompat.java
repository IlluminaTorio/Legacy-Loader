package com.legacybridge;

import java.security.MessageDigest;
import java.util.Collections;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.zip.ZipFile;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;

                                                                    
                                                                            
                                                                           
                                                                                  
public final class LegacyRecyclingCompat {
    private LegacyRecyclingCompat() {}
    private static final String MOD="2e9e4e5dc579f4b56bec8bac90dcc44e13c06ef2ebfe1710f96410462f237088";
    private static final String GLASS="11062440e2401504526f04469805807d8f9c435cec91a60f58c8ceec5dd9ffbf";
    private static final Set<RecipeEntryFurnace> EMPTY_BUCKET_RECIPES=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private static boolean source(LegacyModContainer c,String name,String sha) {
        if(c==null||!c.active()||!"recycling".equals(c.id)||c.jar==null
                ||!c.entryClasses.contains("mod_Recycling"))return false;
        try(var zip=new ZipFile(c.jar)) {
            String root=c.classRoot==null?"":c.classRoot;
            var entry=zip.getEntry(root+name+".class");
            return entry!=null&&sha.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,entry))));
        }catch(Exception|LinkageError failure){return false;}
    }
    public static boolean hasGlassEdit(LegacyModContainer c) {
        return source(c,"mod_Recycling",MOD)&&source(c,"fk",GLASS);
    }
    public static void registerBucketRecipe(String modId,int legacyInput,Object entry) {
        if(!"recycling".equals(modId)||legacyInput!=325||!(entry instanceof RecipeEntryFurnace recipe))return;
        var output=recipe.getOutput();
        if(output.getItem()!=Items.INGOT_IRON||output.stackSize!=3||output.getMetadata()!=0)return;
        for(var c:LegacyModManager.loaded())if(source(c,"mod_Recycling",MOD)) {
            EMPTY_BUCKET_RECIPES.add(recipe);
            Logger.info("[recycling] original empty-bucket furnace recipe preserves native bucket fluid state");
            return;
        }
    }
    public static boolean rejects(RecipeEntryFurnace recipe,ItemStack stack) {
        return stack!=null&&stack.getItem()==Items.BUCKET_IRON&&EMPTY_BUCKET_RECIPES.contains(recipe)
            &&(!ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(stack))||ItemBucket.getCharges(stack)!=0);
    }
}
