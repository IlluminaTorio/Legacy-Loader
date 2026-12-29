package com.legacybridge.bridge;

import com.legacybridge.*;
import java.io.*;
import java.security.*;
import java.util.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.*;
import net.minecraft.core.data.registry.recipe.entry.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyNfcStorageProgression {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/events/init/RecipeListener";
    private static final String SELF="com/legacybridge/bridge/LegacyNfcStorageProgression";
    private static final String WORKBENCH="/recipes/workbench.json";
    private static final String SHA="c148152995799c47b58fa520b9f995dedc84a4892dd08f99b2f5e7c6d56affaa";
    private record Pair(String pack,String unpack,Item unit,Item storage){}
    private record Rows(RecipeEntryCrafting<?,?> packing,RecipeEntryCrafting<?,?> unpacking){}
    private static final Map<String,RecipeEntryBase<?,?,?>> STOCK=new HashMap<>();
    private static LegacyModContainer verifiedOwner;private static ClassLoader completed;
    private LegacyNfcStorageProgression(){}
    private static Pair[] pairs(){return new Pair[]{
        new Pair("block_of_gold","block_of_gold_to_gold_ingot",Items.INGOT_GOLD,Blocks.BLOCK_GOLD.asItem()),
        new Pair("block_of_iron","block_of_iron_to_iron_ingot",Items.INGOT_IRON,Blocks.BLOCK_IRON.asItem()),
        new Pair("block_of_diamond","block_of_diamond_to_diamond",Items.DIAMOND,Blocks.BLOCK_DIAMOND.asItem())};}
    private static boolean verifiedOwner(ClassLoader source){
        if(source==null||source!=LegacyClassLoader.sharedOrNull())return false;
        var owner=BridgeRuntime.ownerOfClass(ORIGINAL.replace('/','.'));
        if(owner==null||owner.classLoader!=source||!owner.active()||!"nfc".equals(owner.id)||!"babric".equals(owner.kind))return false;
        if(verifiedOwner==owner)return true;
        if(!LegacyNfcMaterialCompat.verified(owner.jar))return false;verifiedOwner=owner;return true;
    }
    private static boolean verifiedStockFile(){
        try(var in=DataLoader.class.getResourceAsStream(WORKBENCH)){
            if(in==null)return false;byte[] data=in.readNBytes(259197);return data.length==259196&&SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));
        }catch(IOException|GeneralSecurityException failure){return false;}
    }

    public static synchronized void captureStock(String path){
        if(!WORKBENCH.equals(path)||!verifiedOwner(LegacyClassLoader.sharedOrNull())||!verifiedStockFile())return;
        var wb=Registries.RECIPES.WORKBENCH;STOCK.clear();
        for(Pair p:pairs()){
            var pack=wb.getItem(p.pack);var unpack=wb.getItem(p.unpack);
            if(isPack(pack,p,3))STOCK.put(p.pack,pack);
            if(isUnpack(unpack,p,9))STOCK.put(p.unpack,unpack);
        }
        Logger.info("[nfc] Genuine native stock storage rows captured="+STOCK.size());
    }
    public static synchronized void sourceCompleted(Class<?> listener){
        if(listener==null||!ORIGINAL.replace('/','.').equals(listener.getName())||!verifiedOwner(listener.getClassLoader()))throw new IllegalStateException("Unverified original NFC recipe lifecycle");
        completed=listener.getClassLoader();
    }
    private static boolean exactStack(ItemStack stack,Item item,int count){return stack!=null&&item!=null&&stack.getItem()==item&&Item.getItem(item.id)==item&&stack.stackSize==count&&stack.getMetadata()==0&&stack.getData().getValue().isEmpty();}
    private static boolean exactIngredient(RecipeSymbol symbol,Item item){
        if(symbol==null||symbol.getAmount()!=1)return false;
        var choices=symbol.resolve();if(choices==null||choices.size()!=1)return false;var s=choices.get(0);return s!=null&&s.getItem()==item&&Item.getItem(item.id)==item&&s.stackSize==1&&(s.getMetadata()==0||s.getMetadata()==-1)&&s.getData().getValue().isEmpty();
    }
    private static boolean isPack(RecipeEntryBase<?,?,?> row,Pair p,int width){
        if(!(row instanceof RecipeEntryCraftingShaped shaped)||shaped.recipeWidth!=width||shaped.recipeHeight!=width||!(row.getOutput() instanceof ItemStack out)||!exactStack(out,p.storage,1)||!(row.getInput() instanceof RecipeSymbol[] symbols)||symbols.length!=width*width)return false;
        for(var symbol:symbols)if(!exactIngredient(symbol,p.unit))return false;return true;
    }
    private static boolean isUnpack(RecipeEntryBase<?,?,?> row,Pair p,int amount){
        if(!(row instanceof RecipeEntryCraftingShapeless)||!(row.getOutput() instanceof ItemStack out)||!exactStack(out,p.unit,amount)||!(row.getInput() instanceof List<?> symbols)||symbols.size()!=1||!(symbols.get(0) instanceof RecipeSymbol symbol))return false;
        return exactIngredient(symbol,p.storage);
    }
    private static Rows actualNfcRows(RecipeGroup<RecipeEntryCrafting<?,?>> group,Pair p){
        RecipeEntryCrafting<?,?> packing=null,unpacking=null;
        for(var row:group.getAllRecipes()){
            String key=group.getKey(row);if(key==null||!key.startsWith("nfc:workbench/"))continue;
            if(isPack(row,p,2)){if(packing!=null)return null;packing=row;}
            if(isUnpack(row,p,4)){if(unpacking!=null)return null;unpacking=row;}
        }
        return packing!=null&&unpacking!=null?new Rows(packing,unpacking):null;
    }
    private static int disableSourceRows(RecipeGroup<RecipeEntryCrafting<?,?>> group,Pair p){
        int removed=0;
        for(var row:new ArrayList<>(group.getAllRecipes())){
            String key=group.getKey(row);
            if(key==null||!key.startsWith("nfc:workbench/")||group.getItem(key)!=row||!isPack(row,p,2)&&!isUnpack(row,p,4))continue;
            group.unregister(key);LegacyCraftingChoices.unregister(row);removed++;
        }
        return removed;
    }

    public static synchronized void commit(){
        ClassLoader sourceLoader=LegacyClassLoader.sharedOrNull();
        if(!verifiedOwner(sourceLoader)||Registries.RECIPES==null)return;
        var wb=Registries.RECIPES.WORKBENCH;int removed=0;
        for(Pair p:pairs()){
            Rows source=actualNfcRows(wb,p);
            if(completed!=sourceLoader||source==null){


                int partial=disableSourceRows(wb,p);removed+=partial;
                if(partial>0)Logger.warn("[nfc] Incomplete original source 4↔4 storage registration; retained stock and disabled "+partial+" conflicting NFC rows for "+p.pack);
                continue;
            }
            var stockPack=STOCK.get(p.pack);var stockUnpack=STOCK.get(p.unpack);
            var foundPack=wb.getItem(p.pack);var foundUnpack=wb.getItem(p.unpack);
            if(stockPack!=null&&stockPack==foundPack&&isPack(stockPack,p,3)&&stockUnpack!=null&&stockUnpack==foundUnpack&&isUnpack(stockUnpack,p,9)){
                wb.unregister(p.pack);wb.unregister(p.unpack);removed+=2;Logger.info("[nfc] Replaced exact original 9↔9 stock storage with authored 4↔4: "+p.pack);continue;
            }


            String packKey=wb.getKey(source.packing),unpackKey=wb.getKey(source.unpacking);
            if(packKey!=null&&unpackKey!=null&&wb.getItem(packKey)==source.packing&&wb.getItem(unpackKey)==source.unpacking){
                removed+=disableSourceRows(wb,p);Logger.warn("[nfc] Stock storage identity changed or unavailable; kept native mod/datapack recipes and disabled conflicting NFC 4↔4 pair "+p.pack);
            }
        }
        if(removed>0){Registries.RECIPES.invalidateCaches();LegacyCraftingChoices.invalidateIngredientCache();}
    }
    public static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;
        var n=new ClassNode();r.accept(n,0);int changed=0;
        for(var m:n.methods)if(m.name.equals("registerRecipes")&&m.desc.equals("(Lnet/modificationstation/stationapi/api/event/recipe/RecipeRegisterEvent;)V")){
            int returns=0;AbstractInsnNode last=null;for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){returns++;last=i;}
            if(returns!=2||last==null)throw new IllegalStateException("Unexpected exact source NFC recipe completion shape");

            var hook=new InsnList();hook.add(new LdcInsnNode(Type.getObjectType(ORIGINAL)));hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"sourceCompleted","(Ljava/lang/Class;)V",false));m.instructions.insertBefore(last,hook);changed++;
        }
        if(changed!=1)throw new IllegalStateException("Missing exact source NFC recipe registration completion");
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
    }
}
