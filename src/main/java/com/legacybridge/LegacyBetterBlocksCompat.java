package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;

                                                                          
                                                                          
                                                                          
                                                                         
                                                                  
public final class LegacyBetterBlocksCompat {
    private static final String ORIGINAL_ARCHIVE="e52ace05a5b4b27a88fc9639f2a7e44138e75c83da4a0d58b5da10c51bebfa3d";
    private static boolean verified;
    private static volatile int[] pendingStackLimits;
    private LegacyBetterBlocksCompat(){}
    public static void apply(LegacyModContainer c,Object mod){
        if(!"betterblocks".equals(c.id)||!mod.getClass().getName().equals("mod_BetterBlocks"))return;
        try{
            if(!ORIGINAL_ARCHIVE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return;
            verified=true;
                                                                              
                                                                     
            String[] options={"StackSizeFood","StackSizeVehicle","StackSizePlacable"};
            int[] limits=new int[options.length];
            for(int i=0;i<options.length;i++)limits[i]=mod.getClass().getField(options[i]).getInt(null);
            pendingStackLimits=limits;
            applyPendingStackLimits();
        }catch(Exception e){Logger.warn("[BetterBlocks] native stock settings not applied: "+e);}
    }
                                                                              
                                                                          
    public static synchronized void applyPendingStackLimits(){
        int[] limits=pendingStackLimits;
        if(limits==null||!VanillaItems.ready())return;
        int[][] categories={{260,282,297,319,320,322,349,350,357},{328,329,333,342,343},{323,324,330,355}};
        int changed=0;
        for(int i=0;i<categories.length;i++){
            int limit=limits[i];
            if(limit<1||limit>64)continue;
            for(int id:categories[i]){
                Object raw=VanillaItems.byLegacyId(id);
                if(raw instanceof Item it){it.setMaxStackSize(limit);changed++;}
            }
        }
        pendingStackLimits=null;
        Logger.info("[BetterBlocks] native source stack settings applied to "+changed+" stock items");
    }
    public static RecipeSymbol logIngredient(String mod,char key,ItemStack original){
        if(!verified||!"betterblocks".equals(mod)||original==null)return null;
        for(var p:LegacyContentRegistry.blocks()){
            if(!p.registered||!mod.equals(p.modId)||p.legacyId!=17||!p.shimBlock.getClass().getName().equals("BetterBlockLog")||!(p.btaBlock instanceof Block<?> b)||b.asItem()!=original.getItem())continue;
            Block<?> nativeLog=switch(original.getMetadata()){case 0->Blocks.LOG_OAK;case 1->Blocks.LOG_PINE;case 2->Blocks.LOG_BIRCH;default->null;};
            if(nativeLog==null)return null;
            return new RecipeSymbol(List.of(original.copy(),new ItemStack(nativeLog.asItem(),1,-1)));
        }
        return null;
    }
}
