package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import com.legacybridge.LegacyVanillaVariants;
import com.legacybridge.VanillaBlocks;
import com.legacybridge.LegacyRecipeInputs;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyNetherFurnaceCompat;
import com.legacybridge.LegacyModContainer;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.block.Block;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;

final class LegacyMachineRecipes {
    private static volatile boolean ready;

    private static boolean ic2PrivateSource(String hash){return "c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d".equals(hash)||"2e1a6263bbb85842674ac2d2366dc6667516c8b128bb4daa86c29b4e1f9139d0".equals(hash);}
    static void markReady(){ready=true;}
    record Fuel(ItemStack stack,int ticks,ItemStack remainder){
        Fuel(ItemStack stack,int ticks){this(stack,ticks,null);}
    }
    record Recipe(List<ItemStack> inputs,ItemStack result,List<Fuel> fuels,List<List<ItemStack>> additionalInputs,String note,int processingTicks,ItemStack remainder,boolean repair,ItemStack reusableCatalyst){
        Recipe(List<ItemStack> inputs,ItemStack result,List<Fuel> fuels,List<List<ItemStack>> additionalInputs,String note,int processingTicks,ItemStack remainder,boolean repair){this(inputs,result,fuels,additionalInputs,note,processingTicks,remainder,repair,null);}
        Recipe(List<ItemStack> inputs,ItemStack result,List<Fuel> fuels,List<List<ItemStack>> additionalInputs,String note){this(inputs,result,fuels,additionalInputs,note,0,null,false);}
        Recipe(List<ItemStack> inputs,ItemStack result,List<Fuel> fuels){this(inputs,result,fuels,List.of(),"");}
        Recipe(ItemStack source,ItemStack result,List<Fuel> fuels){this(List.of(source),result,fuels);}
        List<List<ItemStack>> consumedInputs(){
            List<List<ItemStack>> all=new ArrayList<>();if(!inputs.isEmpty())all.add(inputs);all.addAll(additionalInputs);return List.copyOf(all);
        }
        ItemStack source(){return inputs.isEmpty()?Objects.requireNonNull(reusableCatalyst):inputs.get(0);}
        boolean acceptsInput(ItemStack candidate){
            if(consumedInputs().stream().flatMap(List::stream).anyMatch(x->matches(x,candidate)))return true;
            return repair&&candidate!=null&&candidate.getItem()==source().getItem()
                    &&candidate.getMetadata()>=0&&candidate.getMetadata()<=candidate.getItem().getMaxDamage()
                    &&Objects.equals(candidate.getData(),source().getData());
        }
        int ticks(int fallback){return processingTicks>0?processingTicks:fallback;}
        String key(){
            String key=source().getItem().namespaceID.toString().replace(':','/')+"/"+source().getMetadata();
            if(source().getItem() instanceof ItemBucket)key+="/"+String.valueOf(ItemBucket.getState(source())).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]","_");
            return key;
        }
    }
    record Source(String owner,String id,String name,ItemStack tower,int ticks,List<Recipe> recipes,boolean passive){
        Source(String owner,String id,String name,ItemStack tower,int ticks,List<Recipe> recipes){this(owner,id,name,tower,ticks,recipes,false);}
    }





    record BurningFuel(ItemStack stack,int ticks,ItemStack remainder){}
    record BurningFurnace(ItemStack station,List<BurningFuel> fuels,List<Recipe> rows,boolean portable){
        String path(){return portable?"machine/2by2/smelting_pack":"machine/nether/netherrack_furnace";}
        String title(){return portable?"Smelt Pack":"Netherrack Furnace";}
    }
    static BurningFurnace netherFurnace(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_Nether");
        if(owner==null||!owner.active()||!"nether".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            if(!LegacyNetherFurnaceCompat.verified(owner.jar))return null;
            var mod=Class.forName("mod_Nether",false,owner.classLoader);var block=(net.minecraft.src.Block)mod.getField("inactivefurnace").get(null);
            ItemStack station=new net.minecraft.src.ItemStack(block,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var type=Class.forName("TileEntityNFurnace",false,owner.classLoader);Object tile=type.getDeclaredConstructor().newInstance();
            return burningFurnace(owner,station,type,tile,false);
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Netherrack Furnace unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }





    static BurningFurnace smeltingPack(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");
        if(owner==null||!owner.active()||!"2by2".equals(owner.id)||owner.jar.length()!=888199L)return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"f5b63a9b91b43f8884b503a33a8deb408a1840dcb63c344ed92da21c71cda529".equals(hash))return null;
            var mod=Class.forName("mod_ExpandInv",false,owner.classLoader);if(!mod.getField("ISENABLED").getBoolean(null))return null;
            var pack=(net.minecraft.src.Item)mod.getField("iPackFurnace").get(null);
            if(pack==null||!pack.getClass().getName().equals("EI_ItemPackFurnace"))return null;
            ItemStack station=new net.minecraft.src.ItemStack(pack,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var type=Class.forName("EI_TileEntitySmelt",false,owner.classLoader);Object tile=type.getDeclaredConstructor(net.minecraft.core.entity.player.Player.class).newInstance((Object)null);
            return burningFurnace(owner,station,type,tile,true);
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Smelting Pack unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }




    private static BurningFurnace burningFurnace(LegacyModContainer owner,ItemStack station,Class<?> type,Object tile,boolean portable)throws Exception{
            var fuel=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);fuel.setAccessible(true);
            var can=type.getDeclaredMethod("canSmelt");can.setAccessible(true);
            var set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            var get=type.getMethod("getStackInSlot",int.class);var operate=type.getMethod("smeltItem");
            List<BurningFuel> fuels=new ArrayList<>();
            for(Fuel option:registeredFuels(owner.id,tile,fuel))try{
                ItemStack input=option.stack();
                if(!legacyFuelIdentity(input))continue;



                if(input.getItem() instanceof ItemBucket&&(input.getItem()!=net.minecraft.core.item.Items.BUCKET_IRON||!ItemBucket.STATE_LAVA.equals(ItemBucket.getState(input))||ItemBucket.getCharges(input)!=1))continue;
                var shim=net.minecraft.src.ItemStack.of(input.copy());
                if(shim==null||!matches(input,shim.toCore())||shim.getItem()==null)continue;
                ItemStack remainder=null;
                if(shim.getItem().hasContainerItem()){
                    var container=shim.getItem().getContainerItem();if(container==null)continue;
                    remainder=new net.minecraft.src.ItemStack(container,1,0).toCore();if(remainder==null)continue;
                }
                fuels.add(new BurningFuel(input.copy(),option.ticks(),remainder==null?null:remainder.copy()));
            }catch(RuntimeException|LinkageError ignored){}
            if(fuels.isEmpty())return null;
            var source=Registries.RECIPES.getAllFurnaceRecipes();
            List<ItemStack> candidates=new ArrayList<>();
            for(var entry:source){if(entry==null)continue;for(var input:entry.getInput().resolve()){
                if(input==null||input.getItem()==null)continue;
                ItemStack copy=input.copy();copy.stackSize=1;if(copy.getMetadata()==-1)copy.setMetadata(0);
                if(entry.matches(copy)&&candidates.stream().noneMatch(x->matches(x,copy)))candidates.add(copy);
                if(input.getMetadata()==-1&&input.getItem().getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents){
                    if(creative==null||creative.getItem()!=input.getItem()||!entry.matches(creative))continue;
                    ItemStack variant=creative.copy();variant.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,variant)))candidates.add(variant);
                }
            }}
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(stack->String.valueOf(stack.getData())));
            Map<RecipeEntryFurnace,List<Recipe>> groups=new LinkedHashMap<>();
            for(ItemStack input:candidates)try{
                RecipeEntryFurnace winner=null;for(var entry:source)if(entry!=null&&entry.matches(input))winner=entry;if(winner==null)continue;
                var actual=net.minecraft.src.ItemStack.of(input.copy());
                if(actual==null||!matches(input,actual.toCore()))continue;
                ItemStack expected=winner.getOutput();
                var projected=net.minecraft.src.FurnaceRecipes.smelting().getSmeltingResult(actual);
                if(!sourceOutputMatches(projected,expected))continue;
                for(int slot=0;slot<3;slot++)set.invoke(tile,slot,(Object)null);
                set.invoke(tile,0,actual);
                if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                operate.invoke(tile);
                if(!sourceOutputMatches(get.invoke(tile,2),expected))continue;
                ItemStack remainder=get.invoke(tile,0) instanceof net.minecraft.src.ItemStack rest?rest.toCore():null;
                if(remainder!=null&&(remainder.stackSize<=0||matches(remainder,input)))continue;
                List<Recipe> list=groups.computeIfAbsent(winner,k->new ArrayList<>());int match=-1;
                for(int i=0;i<list.size();i++){var row=list.get(i);if((remainder==null&&row.remainder()==null)||(remainder!=null&&row.remainder()!=null&&remainder.stackSize==row.remainder().stackSize&&matches(remainder,row.remainder()))){match=i;break;}}
                if(match>=0){var row=list.get(match);List<ItemStack> variants=new ArrayList<>(row.inputs());variants.add(input.copy());list.set(match,new Recipe(List.copyOf(variants),row.result(),List.of(),List.of(),"",200,row.remainder(),false));}
                else list.add(new Recipe(List.of(input.copy()),expected.copy(),List.of(),List.of(),"",200,remainder==null?null:remainder.copy(),false));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            List<Recipe> rows=new ArrayList<>();for(var list:groups.values())rows.addAll(list);
            return rows.isEmpty()?null:new BurningFurnace(station.copy(),List.copyOf(fuels),List.copyOf(rows),portable);
    }





    record Grill(ItemStack grill,ItemStack cobble,int ticks,List<Recipe> rows){}
    static Grill grill(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_2by2");
        if(owner==null||!owner.active()||!"2by2".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"f5b63a9b91b43f8884b503a33a8deb408a1840dcb63c344ed92da21c71cda529".equals(hash))return null;
            var mod=Class.forName("mod_2by2",false,owner.classLoader);var original=(net.minecraft.src.Block)mod.getField("blockGrill").get(null);
            if(original==null||original.handle()==null||original.handle().asItem()==null)return null;
            ItemStack grill=new ItemStack(original.handle().asItem(),1,0),cobble=new net.minecraft.src.ItemStack(4,1,0).toCore();
            if(cobble==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(grill.getItem())))return null;
            var type=Class.forName("E22_TileEntityGrill",false,owner.classLoader);Object tile=type.getDeclaredConstructor().newInstance();
            int ticks=type.getField("cookTime").getInt(tile);
            if(ticks!=100||type.getField("uses").getInt(tile)!=1)return null;
            var can=type.getDeclaredMethod("canSmelt");can.setAccessible(true);
            var set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            var source=Registries.RECIPES.getAllFurnaceRecipes();
            List<ItemStack> candidates=new ArrayList<>();
            for(var entry:source){if(entry==null)continue;for(var input:entry.getInput().resolve()){
                if(input==null||input.getItem()==null)continue;
                ItemStack copy=input.copy();copy.stackSize=1;if(copy.getMetadata()==-1)copy.setMetadata(0);
                if(entry.matches(copy)&&candidates.stream().noneMatch(x->matches(x,copy)))candidates.add(copy);
                if(input.getMetadata()==-1&&input.getItem().getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents){
                    if(creative==null||creative.getItem()!=input.getItem()||!entry.matches(creative))continue;
                    ItemStack variant=creative.copy();variant.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,variant)))candidates.add(variant);
                }
            }}
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(stack->String.valueOf(stack.getData())));
            Map<RecipeEntryFurnace,Recipe> groups=new LinkedHashMap<>();
            for(ItemStack input:candidates)try{
                RecipeEntryFurnace winner=null;for(var entry:source)if(entry!=null&&entry.matches(input))winner=entry;if(winner==null)continue;
                var actual=net.minecraft.src.ItemStack.of(input.copy());
                if(actual==null||!matches(input,actual.toCore()))continue;
                var result=net.minecraft.src.FurnaceRecipes.smelting().getSmeltingResult(actual);
                if(!sourceOutputMatches(result,winner.getOutput())||!com.legacybridge.LegacyE22GrillCompat.isPhysicalFood(result))continue;
                for(int slot=0;slot<3;slot++)set.invoke(tile,slot,(Object)null);
                set.invoke(tile,0,actual);
                if(!Boolean.TRUE.equals(can.invoke(tile)))continue;


                ItemStack out=com.legacybridge.LegacyE22GrillCompat.oneFood(result).toCore();
                if(out==null||out.stackSize!=1)continue;
                Recipe existing=groups.get(winner);
                if(existing!=null){
                    if(!matches(existing.result(),out))continue;
                    List<ItemStack> variants=new ArrayList<>(existing.inputs());variants.add(input.copy());
                    groups.put(winner,new Recipe(List.copyOf(variants),out.copy(),List.of()));
                }else groups.put(winner,new Recipe(List.of(input.copy()),out.copy(),List.of()));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            return groups.isEmpty()?null:new Grill(grill,cobble,ticks,List.copyOf(groups.values()));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] E22 Grill unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }





    record PlasticMicrowave(ItemStack station,int ticks,List<Fuel> fuels,List<Recipe> rows){}
    static PlasticMicrowave plasticMicrowave(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_PlasticCraft");
        if(owner==null||!owner.active()||!"plasticcraft".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"77fa2e90e435536f3506c3af8f6fad72c11969e54be5c0723a159676625f5c46".equals(hash))return null;
            var mod=Class.forName("mod_PlasticCraft",false,owner.classLoader);var block=(net.minecraft.src.Block)mod.getField("blockMICROWAVEOFF").get(null);
            ItemStack station=new net.minecraft.src.ItemStack(block,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var type=Class.forName("TileEntityMicrowave",false,owner.classLoader);Object tile=type.getDeclaredConstructor().newInstance();
            int ticks=type.getField("cookTime").getInt(tile);if(ticks!=120)return null;
            var fuel=type.getDeclaredMethod("fuel",net.minecraft.src.ItemStack.class);fuel.setAccessible(true);
            var can=type.getDeclaredMethod("canSmelt");can.setAccessible(true);
            var set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            var get=type.getMethod("getStackInSlot",int.class);var operate=type.getMethod("smeltItem");
            ItemStack battery=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("itemBATTERY").get(null),1,0).toCore();
            List<Fuel> fuels=new ArrayList<>();
            ItemStack[] expectedFuel={new net.minecraft.src.ItemStack(331,1,0).toCore(),new net.minecraft.src.ItemStack(348,1,0).toCore(),battery};
            int[] expectedCharge={2000,4800,25000};
            for(int i=0;i<expectedFuel.length;i++){
                ItemStack input=expectedFuel[i];if(input==null||!legacyFuelIdentity(input)||!sourceNoContainer(input))return null;
                if((int)fuel.invoke(tile,net.minecraft.src.ItemStack.of(input.copy()))!=expectedCharge[i])return null;
                fuels.add(new Fuel(input.copy(),expectedCharge[i]));
            }
            var source=Registries.RECIPES.getAllFurnaceRecipes();
            List<ItemStack> candidates=new ArrayList<>();
            for(var entry:source){if(entry==null)continue;for(var input:entry.getInput().resolve()){
                if(input==null||input.getItem()==null)continue;
                ItemStack copy=input.copy();copy.stackSize=1;if(copy.getMetadata()==-1)copy.setMetadata(0);
                if(entry.matches(copy)&&candidates.stream().noneMatch(x->matches(x,copy)))candidates.add(copy);
                if(input.getMetadata()==-1&&input.getItem().getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents){
                    if(creative==null||creative.getItem()!=input.getItem()||!entry.matches(creative))continue;
                    ItemStack variant=creative.copy();variant.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,variant)))candidates.add(variant);
                }
            }}
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(stack->String.valueOf(stack.getData())));
            Map<RecipeEntryFurnace,List<Recipe>> groups=new LinkedHashMap<>();
            for(ItemStack input:candidates)try{
                RecipeEntryFurnace winner=null;for(var entry:source)if(entry!=null&&entry.matches(input))winner=entry;if(winner==null)continue;
                var actual=net.minecraft.src.ItemStack.of(input.copy());
                if(actual==null||!matches(input,actual.toCore()))continue;
                ItemStack expected=winner.getOutput();
                var projected=net.minecraft.src.FurnaceRecipes.smelting().getSmeltingResult(actual);
                if(!sourceOutputMatches(projected,expected))continue;
                for(int slot=0;slot<3;slot++)set.invoke(tile,slot,(Object)null);
                set.invoke(tile,0,actual);
                if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                operate.invoke(tile);
                if(!sourceOutputMatches(get.invoke(tile,2),expected))continue;
                ItemStack remainder=get.invoke(tile,0) instanceof net.minecraft.src.ItemStack rest?rest.toCore():null;
                if(remainder!=null&&(remainder.stackSize<=0||matches(remainder,input)))continue;
                List<Recipe> list=groups.computeIfAbsent(winner,k->new ArrayList<>());int match=-1;
                for(int i=0;i<list.size();i++){var row=list.get(i);if((remainder==null&&row.remainder()==null)||(remainder!=null&&row.remainder()!=null&&remainder.stackSize==row.remainder().stackSize&&matches(remainder,row.remainder()))){match=i;break;}}
                if(match>=0){var row=list.get(match);List<ItemStack> variants=new ArrayList<>(row.inputs());variants.add(input.copy());list.set(match,new Recipe(List.copyOf(variants),row.result(),List.copyOf(fuels),List.of(),"",ticks,row.remainder(),false));}
                else list.add(new Recipe(List.of(input.copy()),expected.copy(),List.copyOf(fuels),List.of(),"",ticks,remainder==null?null:remainder.copy(),false));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            List<Recipe> rows=new ArrayList<>();for(var list:groups.values())rows.addAll(list);
            return rows.isEmpty()?null:new PlasticMicrowave(station.copy(),ticks,List.copyOf(fuels),List.copyOf(rows));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] PlasticCraft Microwave unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }





    record ExtractRow(List<ItemStack> inputs,ItemStack main,ItemStack byproduct,String key){}
    record PlasticExtractor(ItemStack station,int ticks,List<Fuel> fuels,List<ExtractRow> rows){}
    static PlasticExtractor plasticExtractor(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_PlasticCraft");
        if(owner==null||!owner.active()||!"plasticcraft".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"77fa2e90e435536f3506c3af8f6fad72c11969e54be5c0723a159676625f5c46".equals(hash))return null;
            var mod=Class.forName("mod_PlasticCraft",false,owner.classLoader);var block=(net.minecraft.src.Block)mod.getField("blockEXTRACTOR").get(null);
            ItemStack station=new net.minecraft.src.ItemStack(block,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var source=Class.forName("ExtractRecipes",true,owner.classLoader);Object data=source.getMethod("smelting").invoke(null);
            if(!(source.getMethod("getSmeltingList").invoke(data) instanceof Map<?,?> smelts)||!(source.getMethod("getExtractionList").invoke(data) instanceof Map<?,?> extracts)||smelts.size()!=13||extracts.size()!=8)return null;
            var type=Class.forName("TileEntityExtract",false,owner.classLoader);Object tile=type.getDeclaredConstructor().newInstance();
            int ticks=type.getField("cookTime").getInt(tile);if(ticks!=180)return null;
            var fuel=type.getDeclaredMethod("fuel",net.minecraft.src.ItemStack.class);fuel.setAccessible(true);
            var can=type.getDeclaredMethod("canSmelt");can.setAccessible(true);
            var set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            var get=type.getMethod("getStackInSlot",int.class);var operate=type.getMethod("smeltItem");
            List<Fuel> fuels=registeredFuels(owner.id,tile,fuel).stream().filter(f->legacyFuelIdentity(f.stack())&&sourceNoContainer(f.stack())).toList();
            if(fuels.isEmpty())return null;
            List<ExtractRow> rows=new ArrayList<>();
            for(int key:smelts.keySet().stream().filter(Integer.class::isInstance).map(Integer.class::cast).sorted().toList()){
                ItemStack input=new net.minecraft.src.ItemStack(key,1,0).toCore();
                ItemStack main=((net.minecraft.src.ItemStack)smelts.get(key)).toCore();
                ItemStack byproduct=extracts.get(key) instanceof net.minecraft.src.ItemStack extra?extra.toCore():null;
                if(input==null||main==null||main.stackSize<=0||(extracts.containsKey(key)&&(byproduct==null||byproduct.stackSize<=0)))return null;
                List<ItemStack> candidates=new ArrayList<>();candidates.add(input);
                for(ItemStack item:MenuInventoryCreative.creativeContents){
                    if(item==null||item.getItem()==null||item.stackSize<=0||!legacyFuelIdentity(item)||originalItemId(item)!=key)continue;
                    ItemStack copy=item.copy();copy.stackSize=1;if(candidates.stream().noneMatch(a->matches(a,copy)))candidates.add(copy);
                }
                List<ItemStack> verified=new ArrayList<>();
                for(ItemStack candidate:candidates)try{
                    var actual=net.minecraft.src.ItemStack.of(candidate.copy());
                    if(actual==null||!matches(candidate,actual.toCore())||actual.getItem()==null||actual.getItem().shiftedIndex!=key)continue;
                    for(int i=0;i<4;i++)set.invoke(tile,i,(Object)null);
                    set.invoke(tile,0,actual);
                    if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                    operate.invoke(tile);
                    if(get.invoke(tile,0)!=null||!sourceOutputMatches(get.invoke(tile,2),main)||!sourceOutputMatches(get.invoke(tile,3),byproduct))continue;
                    verified.add(candidate.copy());
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                if(verified.isEmpty()||!matches(verified.getFirst(),input))return null;
                String id=input.getItem().namespaceID.toString().replace(':','/')+"/"+input.getMetadata();
                rows.add(new ExtractRow(List.copyOf(verified),main.copy(),byproduct==null?null:byproduct.copy(),id));
            }
            return rows.size()==13?new PlasticExtractor(station.copy(),ticks,fuels,List.copyOf(rows)):null;
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] PlasticCraft extractor unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
    private static boolean sourceOutputMatches(Object actual,ItemStack expected){
        if(expected==null)return actual==null;
        if(!(actual instanceof net.minecraft.src.ItemStack stack))return false;
        ItemStack physical=stack.toCore();return matches(physical,expected)&&physical.stackSize==expected.stackSize;
    }
    private static boolean sourceNoContainer(ItemStack input){
        try{var stack=net.minecraft.src.ItemStack.of(input.copy());return stack!=null&&matches(input,stack.toCore())&&stack.getItem()!=null&&!stack.getItem().hasContainerItem();}
        catch(RuntimeException|LinkageError failure){return false;}
    }





    record AdvancedMachine(String id,ItemStack workstation,String state,int fullTicks,List<Recipe> rows){}
    static List<AdvancedMachine> advancedMachines(){
        if(!ready)return List.of();
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        var addon=BridgeRuntime.ownerOfClass("mod_IC2_AdvMachine");
        if(owner==null||addon==null||!owner.active()||!addon.active()||!"ic2".equals(owner.id)||!"ic2_advmachine".equals(addon.id))return List.of();
        BridgeRuntime.pushOwner(owner);
        try{
            var digest=java.security.MessageDigest.getInstance("SHA-256");
            if(!"c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d".equals(HexFormat.of().formatHex(digest.digest(java.nio.file.Files.readAllBytes(owner.jar.toPath()))))
                    ||!"210752a14a67c3651681842c38082de85214c4c0f1b91d58cbcad4f908a6a1cc".equals(HexFormat.of().formatHex(digest.digest(java.nio.file.Files.readAllBytes(addon.jar.toPath())))))return List.of();
            var base=Class.forName("mod_IC2",false,owner.classLoader);
            var mod=Class.forName("mod_IC2_AdvMachine",false,addon.classLoader);
            var dust=(net.minecraft.src.Item)base.getField("itemDustIron").get(null);
            var block=(net.minecraft.src.Block)mod.getField("blockAdvMachine").get(null);
            if(dust==null||block==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(new net.minecraft.src.ItemStack(dust,1,0).toCore().getItem())))return List.of();
            List<AdvancedMachine> result=new ArrayList<>();
            for(int i=0;i<2;i++){
                boolean rotary=i==0;
                var type=Class.forName(rotary?"TileEntityRotary":"TileEntitySingularity",false,addon.classLoader);
                var raw=type.getField(rotary?"maceration":"compression").get(null);
                if(!(raw instanceof Map<?,?> map)||map.size()!=(rotary?16:10))return List.of();
                ItemStack station=new net.minecraft.src.ItemStack(block,1,i).toCore();
                if(station==null||station.getMetadata()!=i||!addon.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return List.of();
                List<Recipe> rows=new ArrayList<>();
                for(var entry:map.keySet().stream().filter(Integer.class::isInstance).map(Integer.class::cast).sorted().toList()){
                    if(!(map.get(entry) instanceof net.minecraft.src.ItemStack output))return List.of();
                    ItemStack in=new net.minecraft.src.ItemStack(entry,1,0).toCore(),out=output.toCore();
                    if(in==null||out==null||out.stackSize<1)return List.of();
                    var primary=net.minecraft.src.ItemStack.of(in.copy());



                    if(primary==null||LegacyRecipeInputs.lookupId(primary)!=entry||LegacyRecipeInputs.hasContainerItem(primary))return List.of();
                    List<ItemStack> alternatives=new ArrayList<>();alternatives.add(in);
                    for(ItemStack candidate:MenuInventoryCreative.creativeContents){
                        if(candidate==null||candidate.getItem()==null||candidate.stackSize<1)continue;


                        if(candidate.getItem()!=in.getItem()&&stockOreId(candidate)!=entry&&LegacyRecipeInputs.stockRawOreId(candidate.getItem())!=entry
                                &&(LegacyVanillaVariants.itemFamily(in.getItem())<0||LegacyVanillaVariants.itemFamily(candidate.getItem())!=LegacyVanillaVariants.itemFamily(in.getItem())))continue;
                        ItemStack copy=candidate.copy();copy.stackSize=1;
                        if(alternatives.stream().anyMatch(a->matches(a,copy)))continue;
                        var shim=net.minecraft.src.ItemStack.of(copy);
                        if(shim==null||!matches(copy,shim.toCore())||LegacyRecipeInputs.lookupId(shim)!=entry||LegacyRecipeInputs.hasContainerItem(shim)||rotary&&entry==263&&shim.getItemDamage()!=0)continue;
                        alternatives.add(copy);
                    }
                    rows.add(new Recipe(List.copyOf(alternatives),out.copy(),List.of()));
                }
                if(rows.size()!=map.size())return List.of();
                result.add(new AdvancedMachine(rotary?"rotary_macerator":"singularity_compressor",station,rotary?"speed":"pressure",rotary?13:20,List.copyOf(rows)));
            }
            return List.copyOf(result);
        }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Advanced Machines unavailable: "+bad);return List.of();}
        finally{BridgeRuntime.popOwner();}
    }







    record MassFabricator(ItemStack workstation,ItemStack matter,ItemStack amplifier){}
    static MassFabricator massFabricator(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!ic2PrivateSource(hash))return null;
            Class<?> type=Class.forName("ic2.TileEntityMatter",false,owner.classLoader),direction=Class.forName("ic2.Direction",false,owner.classLoader),mod=Class.forName("mod_IC2",false,owner.classLoader);
            if(type.getMethod("attemptGeneration").getReturnType()!=boolean.class||type.getMethod("injectEnergy",direction,int.class).getReturnType()!=int.class)return null;
            var block=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);var matterItem=(net.minecraft.src.Item)mod.getField("itemMatter").get(null);var scrapItem=(net.minecraft.src.Item)mod.getField("itemScrap").get(null);
            if(block==null||matterItem==null||scrapItem==null)return null;
            ItemStack workstation=new net.minecraft.src.ItemStack(block,1,14).toCore(),matter=new net.minecraft.src.ItemStack(matterItem,1,0).toCore(),amplifier=new net.minecraft.src.ItemStack(scrapItem,1,0).toCore();
            if(workstation==null||matter==null||amplifier==null||workstation.getMetadata()!=14||matter.getItem()==amplifier.getItem()||matter.getMetadata()!=0||amplifier.getMetadata()!=0||matter.stackSize!=1||amplifier.stackSize!=1
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(matter.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(amplifier.getItem())))return null;
            return new MassFabricator(workstation.copy(),matter.copy(),amplifier.copy());
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Mass Fabricator unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }





    record Recycler(ItemStack workstation,ItemStack scrap,List<ItemStack> alternatives,int ticks,int euPerTick,int chanceDivisor){}
    private record RecyclerKey(Item item,int meta,Object data){


        @Override public int hashCode(){return 31*System.identityHashCode(item)+meta;}
        @Override public boolean equals(Object other){return other instanceof RecyclerKey k&&item==k.item&&meta==k.meta&&Objects.equals(data,k.data);}
    }
    static Recycler recycler(List<ItemStack> visible){
        if(!ready||visible.isEmpty())return null;
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!ic2PrivateSource(hash))return null;
            Class<?> type=Class.forName("ic2.TileEntityRecycler",true,owner.classLoader),mod=Class.forName("mod_IC2",true,owner.classLoader);
            var block=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);var scrapItem=(net.minecraft.src.Item)mod.getField("itemScrap").get(null);
            if(block==null||scrapItem==null)return null;
            ItemStack workstation=new net.minecraft.src.ItemStack(block,1,11).toCore(),scrap=new net.minecraft.src.ItemStack(scrapItem,1,0).toCore();
            if(workstation==null||scrap==null||workstation.getMetadata()!=11||scrap.getMetadata()!=0||scrap.stackSize!=1||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(scrap.getItem())))return null;
            Object tile=type.getDeclaredConstructor().newInstance();
            int ticks=type.getField("operationLength").getInt(tile),energy=type.getField("energyconsume").getInt(tile),denom=((Number)type.getMethod("recycleChance").invoke(null)).intValue();
            if(ticks!=35||energy!=1||denom!=8||type.getField("maxInput").getInt(tile)!=32)return null;
            Method accept=type.getMethod("canRecycle",net.minecraft.src.ItemStack.class),can=type.getMethod("canOperate"),set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);
            Map<RecyclerKey,ItemStack> accepted=new LinkedHashMap<>();
            for(ItemStack candidate:visible)try{
                if(candidate==null||candidate.getItem()==null||candidate.stackSize<=0)continue;
                ItemStack input=candidate.copy();input.stackSize=1;
                var key=new RecyclerKey(input.getItem(),input.getMetadata(),input.getData());if(accepted.containsKey(key))continue;
                var physical=net.minecraft.src.ItemStack.of(input.copy());
                if(physical==null||physical.stackSize!=1||!matches(input,physical.toCore())||!Boolean.TRUE.equals(accept.invoke(tile,physical)))continue;
                set.invoke(tile,0,physical);if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                Object actual=get.invoke(tile,0);if(!(actual instanceof net.minecraft.src.ItemStack stack)||stack.stackSize!=1||!matches(input,stack.toCore())||get.invoke(tile,2)!=null)continue;
                accepted.put(key,input);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            if(accepted.isEmpty())return null;
            return new Recycler(workstation.copy(),scrap.copy(),List.copyOf(accepted.values()),ticks,energy,denom);
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Recycler unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }




    record SawRow(ItemStack input,ItemStack output,int wear){}
    record Saw(ItemStack tool,List<SawRow> rows){}
    static Saw ceilingSaw(){
        if(!ready)return null;
        var owner=BridgeRuntime.ownerOfClass("mod_Kaevator_UpStairs");
        if(owner==null||!owner.active()||!"kaevator_upstairs".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"15f4c116bed7ecdfb271ff915088e04a95895dad2d1d2cb3c30dabdfbbe4c0d3".equals(hash))return null;
            Class<?> mod=Class.forName("mod_Kaevator_UpStairs",false,owner.classLoader),sawClass=Class.forName("ItemSaw_Kaevator",false,owner.classLoader),shapeClass=Class.forName("BlockUpStairs_Kaevator",false,owner.classLoader);
            Object sourceSaw=mod.getField("ItemKaevSaw").get(null);
            if(sourceSaw==null||sourceSaw.getClass()!=sawClass)return null;
            var toolEntry=LegacyContentRegistry.items().stream().filter(p->p.registered&&owner.id.equals(p.modId)&&p.shimItem==sourceSaw).findFirst().orElse(null);
            if(toolEntry==null||!(toolEntry.btaItem instanceof Item tool)||tool.getMaxDamage()<=0)return null;
            ItemStack toolStack=new ItemStack(tool,1,0);
            if(!sawPhysical(toolStack))return null;
            int[] table=(int[])mod.getField("KaevBlocksList").get(null);
            if(table==null||table.length!=256)return null;




            int[] rawIds={5,4,20,24,3,1,12,80,45,13,41,42,49,57};
            String[] materials={"Wood","Cobblestone","Glass","Sandstone","Dirt","Stone","Sand","Snow","Bricks","Gravel","Gold","Steel","Obsidian","Diamond"};
            List<SawRow> rows=new ArrayList<>();Set<Item> seen=Collections.newSetFromMap(new IdentityHashMap<>());
            for(int j=0;j<rawIds.length;j++){
                int raw=rawIds[j];
                int outputId=table[raw];if(outputId<=0||outputId>=table.length||table[outputId]!=outputId)continue;
                var entry=LegacyContentRegistry.blockByLegacyId(owner.id,outputId);
                if(entry==null||!entry.registered||!owner.id.equals(entry.modId)||entry.shimBlock==null||entry.shimBlock.getClass()!=shapeClass||mod.getField("BlockKaev"+materials[j]+"UpStairs").get(null)!=entry.shimBlock||!(entry.btaBlock instanceof Block<?> shaped)||!(VanillaBlocks.byLegacyId(raw) instanceof Block<?> stock))continue;
                Item item=shaped.asItem(),material=stock.asItem();
                if(item==null||material==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(item))||LegacyContentRegistry.originalBlockItem(shaped)!=mod.getField("ItemKaev"+materials[j]+"UpStairs").get(null)||!seen.add(item)||item.isDamagable())continue;
                ItemStack input=new ItemStack(material,1,0);ItemStack[] shapes=new ItemStack[4];boolean physical=sawPhysical(input);
                for(int i=0;i<4;i++){shapes[i]=new ItemStack(item,1,i*4);physical&=sawPhysical(shapes[i]);}
                if(!physical)continue;
                rows.add(new SawRow(input,shapes[0],1));
                for(int i=0;i<4;i++)rows.add(new SawRow(shapes[i],shapes[(i+1)%4],2));
            }
            return rows.isEmpty()?null:new Saw(toolStack,List.copyOf(rows));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Ceiling Saw unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }

    private static boolean sawPhysical(ItemStack input){
        var shim=net.minecraft.src.ItemStack.of(input.copy());return shim!=null&&shim.stackSize==1&&matches(input,shim.toCore());
    }




    record BrewFuel(ItemStack stack,int ticks,ItemStack remainder){}
    record BrewReagent(ItemStack stack,ItemStack remainder){}
    record BrewRecipe(String key,List<BrewReagent> reagents,ItemStack output){}
    record BrewTier(int tier,ItemStack workstation,ItemStack vial,List<BrewFuel> fuels,List<BrewRecipe> recipes){}
    static List<BrewTier> apothecarium(){
        if(!ready)return List.of();
        var owner=BridgeRuntime.ownerOfClass("mod_Apothecarium");
        if(owner==null||!owner.active()||!"apothecarium".equals(owner.id))return List.of();
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"347554bf313738a8c5283e6bf697e30841b27ba30c4cd20c9f4c68232d7d41f2".equals(hash))return List.of();
            Class<?> mod=Class.forName("mod_Apothecarium",false,owner.classLoader),potion=Class.forName("Alchemy_ItemPotion",false,owner.classLoader);
            Method potency=mod.getMethod("getPotency",net.minecraft.src.ItemStack.class),accept=mod.getMethod("isReagent",net.minecraft.src.ItemStack.class);
            ItemStack vial=apothItem(mod,owner.id,"emptyVial");if(vial==null)return List.of();
            String[][] documented={
                {"healingPotion","d14","d14"},{"poisonVial","d14","d15"},{"antidotePotion","d14","d1"},{"fertilizerChemical","d1","d15"},
                {"slimeVial","failedChem","failedChem","failedChem"},{"bounceGelVial","d14","d14","d11"},{"speedGelVial","d14","d14","d9"},
                {"sunGelVial","bounceGelVial","antidotePotion","healingPotion"},{"explosiveVial","poisonVial","poisonVial","speedGelVial"},
                {"adhesiveVial","poisonVial","poisonVial","bounceGelVial"},{"creeperPotion","flameburstVial","frostburstVial","waterbreathPotion"},
                {"featherfallPotion","sunGelVial","healingPotion","antidotePotion","fertilizerChemical"},{"flameguardPotion","slimeVial","healingPotion","antidotePotion","fertilizerChemical"},
                {"waterbreathPotion","slimeVial","healingPotion","antidotePotion","adhesiveVial"},{"quickswimPotion","healingPotion","d14","poisonVial","antidotePotion"},
                {"fetidVial","failedChem","quickswimPotion","healingPotion","healingPotion"},{"airburstVial","healingPotion","adhesiveVial","waterbreathPotion","waterbreathPotion"},
                {"frostburstVial","healingPotion","adhesiveVial","poisonVial","airburstVial"},{"flameburstVial","adhesiveVial","poisonVial","poisonVial","frostburstVial"},
                {"stormburstVial","healingPotion","poisonVial","explosiveVial","flameburstVial"},{"regenerationPotion","poisonVial","poisonVial","poisonVial","explosiveVial"},
                {"elixirOfLife","bounceGelVial","slimeVial","frostburstVial","stormburstVial"}
            };
            List<BrewTier> tiers=new ArrayList<>();
            for(int tier=1;tier<=3;tier++){
                int slots=tier+1;var sourceBlock=(net.minecraft.src.Block)mod.getField("caldronIdleT"+tier).get(null);
                if(sourceBlock==null)continue;ItemStack machine=new net.minecraft.src.ItemStack(sourceBlock,1,0).toCore();
                if(!apothPhysical(machine)||!owner.id.equals(LegacyContentRegistry.ownerOfItem(machine.getItem())))continue;
                Class<?> type=Class.forName("Alchemy_TileEntityAlchemyCaldronTier"+tier,false,owner.classLoader);
                var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
                Method eval=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class),can=type.getDeclaredMethod("canBrew");eval.setAccessible(true);can.setAccessible(true);
                Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class),result=type.getMethod("resultPotion",int[].class),brew=type.getMethod("brewPotion");
                Field explosion=type.getDeclaredField("explosion"),capacity=type.getDeclaredField("slots");explosion.setAccessible(true);capacity.setAccessible(true);
                Object sample=ctor.newInstance();if(capacity.getInt(sample)!=slots)continue;


                List<ItemStack> fuelExamples=List.of(new ItemStack(net.minecraft.core.item.Items.COAL,1,0),new ItemStack(net.minecraft.core.item.Items.STICK,1,0),new ItemStack(net.minecraft.core.block.Blocks.PLANKS_OAK,1,0),new ItemStack(net.minecraft.core.block.Blocks.SAPLING_OAK,1,0),ItemBucket.createItemStack((ItemBucket)net.minecraft.core.item.Items.BUCKET_IRON,ItemBucket.STATE_LAVA,1),apothItem(mod,owner.id,"explosiveVial"),apothItem(mod,owner.id,"flameburstVial"),apothItem(mod,owner.id,"solidReject"));
                int[] base={1600,100,300,100,20000,3200,6400,100};List<BrewFuel> fuels=new ArrayList<>();
                for(int i=0;i<fuelExamples.size();i++){
                    ItemStack stack=fuelExamples.get(i);if(!apothPhysical(stack))continue;
                    var physical=net.minecraft.src.ItemStack.of(stack.copy());int ticks=((Number)eval.invoke(sample,physical)).intValue();if(ticks!=base[i]*(tier+3)/4)continue;
                    ItemStack remainder=null;
                    if(potion.isInstance(physical.getItem()))remainder=vial.copy();
                    else if(physical.getItem().hasContainerItem()){var container=physical.getItem().getContainerItem();if(container==null)continue;remainder=new net.minecraft.src.ItemStack(container,1,0).toCore();}
                    if(i==4&&(remainder==null||!(remainder.getItem() instanceof ItemBucket)||!ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(remainder))))continue;
                    if((i==5||i==6)&&!matches(remainder,vial))continue;
                    if(i!=4&&i!=5&&i!=6&&remainder!=null)continue;
                    fuels.add(new BrewFuel(stack.copy(),ticks,remainder));
                }
                if(fuels.isEmpty())continue;
                List<BrewRecipe> rows=new ArrayList<>();
                for(String[] formula:documented){if(formula.length-1>slots)continue;
                    ItemStack expected=apothItem(mod,owner.id,formula[0]);if(expected==null)continue;
                    Object tile=ctor.newInstance();List<BrewReagent> reagents=new ArrayList<>();int[] values=new int[slots];int returns=0;boolean valid=true;
                    for(int i=1;i<formula.length;i++){
                        String token=formula[i];ItemStack stack=token.matches("d[0-9]+")?new ItemStack(net.minecraft.core.item.Items.DYE,1,Integer.parseInt(token.substring(1))):apothItem(mod,owner.id,token);
                        if(!apothPhysical(stack)){valid=false;break;}
                        var physical=net.minecraft.src.ItemStack.of(stack.copy());if(!Boolean.TRUE.equals(accept.invoke(null,physical))){valid=false;break;}
                        int strength=((Number)potency.invoke(null,physical)).intValue();if(strength<=0){valid=false;break;}values[i-1]=strength;
                        if(physical.getItem().hasContainerItem()){valid=false;break;}
                        ItemStack remainder=potion.isInstance(physical.getItem())?vial.copy():null;if(remainder!=null)returns++;
                        set.invoke(tile,i-1,physical);reagents.add(new BrewReagent(stack.copy(),remainder));
                    }
                    if(!valid)continue;
                    set.invoke(tile,slots+2,net.minecraft.src.ItemStack.of(vial.copy()));
                    if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                    var computed=(net.minecraft.src.ItemStack)result.invoke(tile,(Object)values.clone());
                    if(explosion.getBoolean(tile)||computed==null||computed.stackSize!=1||!matches(computed.toCore(),expected))continue;


                    brew.invoke(tile);
                    if(explosion.getBoolean(tile))continue;
                    var product=(net.minecraft.src.ItemStack)get.invoke(tile,slots+1);var returned=(net.minecraft.src.ItemStack)get.invoke(tile,slots+2);
                    if(product==null||product.stackSize!=1||!matches(product.toCore(),expected))continue;
                    if(returns==0?returned!=null:returned==null||returned.stackSize!=returns||!matches(returned.toCore(),vial))continue;
                    for(int i=0;i<slots;i++)if(get.invoke(tile,i)!=null)valid=false;
                    if(valid)rows.add(new BrewRecipe(formula[0].replaceAll("([a-z])([A-Z])","$1_$2").toLowerCase(Locale.ROOT),List.copyOf(reagents),product.toCore()));
                }
                if(!rows.isEmpty())tiers.add(new BrewTier(tier,machine.copy(),vial.copy(),List.copyOf(fuels),List.copyOf(rows)));
            }
            return List.copyOf(tiers);
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Apothecarium documented brews unavailable: "+failure);return List.of();}
        finally{BridgeRuntime.popOwner();}
    }
    private static boolean apothPhysical(ItemStack stack){if(stack==null||stack.stackSize!=1)return false;var s=net.minecraft.src.ItemStack.of(stack.copy());return s!=null&&s.stackSize==1&&matches(stack,s.toCore());}
    private static ItemStack apothItem(Class<?> mod,String owner,String field)throws ReflectiveOperationException{
        Object raw=mod.getField(field).get(null);if(!(raw instanceof net.minecraft.src.Item item))return null;
        ItemStack stack=new net.minecraft.src.ItemStack(item,1,0).toCore();return apothPhysical(stack)&&owner.equals(LegacyContentRegistry.ownerOfItem(stack.getItem()))?stack:null;
    }




    static List<Source> emiSnapshot(){
        if(!ready)return List.of();
        List<Source> all=new ArrayList<>(snapshot());
        ic2Electrolyzer(all);
        ic2CannerFuel(all);
        eeGlowstoneAggregator(all);
        eeObsidianAggregator(all);
        xieCampfires(all);
        xieStove(all);
        eeDarkMatterLocus(all);
        eeDarkMatterFurnace(all);
        wildCraft(all);
        LegacyFossilsMachineRecipes.append(all);
        LegacyBeeMachineRecipes.incubator(all);
        LegacyBtwMachineRecipes.millstone(all);
        LegacyBtwMachineRecipes.crucible(all);
        return List.copyOf(all);
    }

    static List<Source> snapshot(){
        if(!ready)return List.of();
        List<Source> all=new ArrayList<>();
        try {Source train=train();if(train!=null)all.add(train);}
        catch(Exception|LinkageError ex){Logger.warn("[machine-recipes] Train unavailable: "+ex);}
        ic2Furnace(all,"IronFurnace",1,"iron_furnace","Iron Furnace",160,true);
        ic2Furnace(all,"ElecFurnace",2,"electric_furnace","Electric Furnace",100,false);
        ic2Furnace(all,"Induction",13,"induction_furnace","Induction Furnace",13,false);
        var currentIC2=BridgeRuntime.ownerOfClass("mod_IC2");
        if(currentIC2!=null&&currentIC2.future!=null)LegacyFutureMachineRecipes.append(all,currentIC2);
        else {
            ic2(all,"Macerator",3);
            ic2(all,"Extractor",4);
            ic2(all,"Compressor",5);
        }
        ic2Canner(all);
        try{Source plasma=plasmificator();if(plasma!=null)all.add(plasma);}
        catch(Exception|LinkageError ex){Logger.warn("[machine-recipes] Plasmificator unavailable: "+ex);}
        oresFurnace(all,"Bronze",190);
        oresFurnace(all,"Wooden",400);
        aetherMachine(all,"Enchanter","enchantments","enchant", "AmbrosiumShard",false);
        aetherMachine(all,"Freezer","frozen","frozen", "Icestone",true);
        beerMachines(all);
        washingMachine(all);
        LegacyNativeMachineRecipes.append(all);
        return List.copyOf(all);
    }




    private static void wildCraft(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_WildCraft");
        if(owner==null||!owner.active()||!"wildcraft".equals(owner.id)||owner.jar.length()!=41273L)return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"af8598b6059af0779fdb15bb4de9b8281afc651c86ec59446bf7cb3736c02ec9".equals(hash))return;
            var mod=Class.forName("mod_WildCraft",false,owner.classLoader);
            Item filled=((net.minecraft.src.Item)mod.getField("bottle").get(null)).toCore();
            Item empty=((net.minecraft.src.Item)mod.getField("bottleEmpty").get(null)).toCore();
            Item bubble=((net.minecraft.src.Item)mod.getField("waterBubble").get(null)).toCore();
            if(filled==null||empty==null||bubble==null)return;
            for(boolean bottler:new boolean[]{true,false}){
                String machine=bottler?"Bottler":"Upgrader",id=bottler?"bottler":"tool_upgrader";
                var original=(net.minecraft.src.Block)mod.getField(bottler?"bottlerOff":"upgraderOff").get(null);
                ItemStack station=new net.minecraft.src.ItemStack(original,1,0).toCore();
                if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))continue;
                var type=Class.forName("TileEntity"+machine,false,owner.classLoader);
                var table=Class.forName(machine+"Recipes",false,owner.classLoader);
                var source=table.getMethod("smelting").invoke(null);
                var entries=(Map<?,?>)table.getMethod("getSmeltingList").invoke(source);
                Method fuel=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);
                Method can=type.getDeclaredMethod("canSmelt");
                Method cook=type.getMethod("smeltItem");
                fuel.setAccessible(true);can.setAccessible(true);
                var ctor=type.getDeclaredConstructor();
                var sample=ctor.newInstance();
                Item coarse=bottler?bubble:net.minecraft.core.block.Blocks.STONE.asItem();
                List<Fuel> fuels=new ArrayList<>(2);
                for(Item item:List.of(coarse,filled)){
                    ItemStack stack=new ItemStack(item,1,0);
                    var shim=net.minecraft.src.ItemStack.of(stack.copy());
                    if(shim==null||!matches(stack,shim.toCore()))continue;
                    int burn=((Number)fuel.invoke(sample,shim)).intValue();
                    if(burn==(item==filled?6400:1600))fuels.add(new Fuel(stack,burn,item==filled&&bottler?new ItemStack(empty,1,0):null));
                }
                if(fuels.size()!=2)continue;
                List<Recipe> rows=new ArrayList<>();
                for(var entry:entries.entrySet()){
                    if(!(entry.getKey() instanceof Integer inputId)||!(entry.getValue() instanceof net.minecraft.src.ItemStack result))continue;
                    var inputShim=new net.minecraft.src.ItemStack(inputId,1,0);
                    ItemStack input=inputShim.toCore(),expected=result.toCore();
                    if(input==null||input.getItem()==null||originalItemId(input)!=inputId||expected==null||expected.getItem()==null)continue;
                    if(bottler&&(input.getItem()!=empty||expected.getItem()!=filled))continue;
                    var tile=(net.minecraft.src.IInventory)ctor.newInstance();
                    tile.setInventorySlotContents(0,inputShim);
                    if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                    cook.invoke(tile);
                    if(tile.getStackInSlot(0)!=null||!sourceOutputMatches(tile.getStackInSlot(2),expected))continue;
                    String note="200 ticks per item. One "+(bottler?"Water Bubble":"Stone")+" supplies 1,600 fuel ticks. A filled Water Bottle supplies 6,400 fuel ticks"+(bottler?" and leaves an Empty Bottle in the fuel slot.":" and is consumed completely.");
                    rows.add(new Recipe(List.of(input.copy()),expected.copy(),List.copyOf(fuels),List.of(),note,200,null,false));
                }
                rows.sort(Comparator.comparing(Recipe::key));
                if(!rows.isEmpty())all.add(new Source(owner.id,id,bottler?"Bottler":"Tool Upgrading Machine",station,200,List.copyOf(rows)));
            }
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] WildCraft unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }




    private static void xieCampfires(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_XieCooking");
        if(owner==null||!owner.active()||!"xiecooking".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"dc214dbf25ff4a798cf87450a8cedda9894275db848d226ecf65063c5efe1c21".equals(hash))return;
            Class<?> type=Class.forName("XieTileEntityCampfire",true,owner.classLoader),mod=Class.forName("XieMod",true,owner.classLoader);
            var ctor=type.getDeclaredConstructor(int.class);ctor.setAccessible(true);
            Method can=type.getDeclaredMethod("canCook"),query=type.getDeclaredMethod("getCookingResult",int.class),fuel=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);
            can.setAccessible(true);query.setAccessible(true);fuel.setAccessible(true);
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class),cook=type.getMethod("cookItem");
            String[] fields={"campfire","bonfire"},names={"Campfire","Bonfire"};int[] capacity={3,6},initial={400,4800};
            for(int i=0;i<fields.length;i++){
                var original=(net.minecraft.src.Block)mod.getField(fields[i]).get(null);if(original==null)continue;
                ItemStack workstation=new net.minecraft.src.ItemStack(original,1,0).toCore();if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))continue;
                Object sample=ctor.newInstance(capacity[i]);
                if(type.getField("burnTime").getInt(sample)!=initial[i])continue;
                List<Fuel> fuels=new ArrayList<>();
                for(Fuel f:registeredFuels(owner.id,sample,fuel))if(legacyFuelIdentity(f.stack())&&(f.ticks()==100||f.ticks()==300||f.ticks()==1200)){
                    ItemStack stack=f.stack().copy();stack.stackSize=(200+f.ticks()-1)/f.ticks();fuels.add(new Fuel(stack,f.ticks()));
                }
                if(fuels.isEmpty())continue;
                Map<String,Recipe> rows=new TreeMap<>();
                for(var entry:net.minecraft.src.FurnaceRecipes.smelting().getSmeltingList().entrySet())try{
                    ItemStack input=new net.minecraft.src.ItemStack(entry.getKey(),1,0).toCore();
                    if(input==null||input.getItem()==null||originalItemId(input)!=entry.getKey()||!legacyFuelIdentity(input))continue;
                    var physical=net.minecraft.src.ItemStack.of(input.copy());if(physical==null||!matches(input,physical.toCore()))continue;
                    Object tile=ctor.newInstance(capacity[i]);int outputId=((Number)query.invoke(tile,entry.getKey())).intValue();if(outputId<0)continue;
                    ItemStack expected=new net.minecraft.src.ItemStack(outputId,1,0).toCore();if(expected==null||expected.getItem()==null||originalItemId(expected)!=outputId)continue;
                    set.invoke(tile,0,physical);if(!Boolean.TRUE.equals(can.invoke(tile)))continue;cook.invoke(tile);
                    if(get.invoke(tile,0)!=null||!(get.invoke(tile,2) instanceof net.minecraft.src.ItemStack result))continue;
                    ItemStack out=result.toCore();if(out==null||out.stackSize!=1||!matches(expected,out))continue;
                    String note="200 burning ticks per item. A newly placed "+names[i]+" starts with "+initial[i]+" burn ticks, no additional fuel needed for the initial charge. Optional refuels shown; leftover burn charge may reduce fuel use. Add fuel before the flame expires or the original fire ejects its inventory and disappears.";
                    Recipe row=new Recipe(List.of(input.copy()),out.copy(),List.copyOf(fuels),List.of(),note,200,null,false);rows.put(row.key(),row);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                if(!rows.isEmpty())all.add(new Source(owner.id,fields[i],names[i],workstation,200,List.copyOf(rows.values())));
            }
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Xie campfires unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }





    private static void xieStove(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_XieCooking");
        if(owner==null||!owner.active()||!"xiecooking".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"dc214dbf25ff4a798cf87450a8cedda9894275db848d226ecf65063c5efe1c21".equals(hash))return;
            Class<?> type=Class.forName("XieTileEntityStove",true,owner.classLoader),mod=Class.forName("XieMod",true,owner.classLoader);
            var stove=(net.minecraft.src.Block)mod.getField("stoveIdle").get(null);if(stove==null)return;
            ItemStack workstation=new net.minecraft.src.ItemStack(stove,1,0).toCore();if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))return;
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
            Method click=type.getMethod("potClicked",net.minecraft.src.ItemStack.class),state=type.getMethod("setState",int.class),query=type.getDeclaredMethod("getCookingResult",int.class),fuel=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);
            query.setAccessible(true);fuel.setAccessible(true);
            Field last=type.getDeclaredField("lastItem"),count=type.getDeclaredField("ingredientCount"),pot=type.getDeclaredField("potState"),base=type.getDeclaredField("cookingBase"),duration=type.getDeclaredField("maxCookTime");
            for(Field f:List.of(last,count,pot,base,duration))f.setAccessible(true);
            Object sample=ctor.newInstance();if(duration.getInt(sample)!=150||pot.getInt(sample)!=-1)return;
            List<Fuel> rawFuels=registeredFuels(owner.id,sample,fuel).stream().filter(f->legacyFuelIdentity(f.stack())&&(f.ticks()==100||f.ticks()==300||f.ticks()==1600||f.ticks()==20000)).toList();if(rawFuels.isEmpty())return;
            List<Fuel> normal=new ArrayList<>(),doubleHeat=new ArrayList<>();
            for(Fuel f:rawFuels){ItemStack one=f.stack().copy(),two=f.stack().copy();one.stackSize=(150+f.ticks()-1)/f.ticks();two.stackSize=(300+f.ticks()-1)/f.ticks();normal.add(new Fuel(one,f.ticks()));doubleHeat.add(new Fuel(two,f.ticks()));}
            Map<String,Recipe> rows=new TreeMap<>();
            for(var entry:net.minecraft.src.FurnaceRecipes.smelting().getSmeltingList().entrySet())try{
                ItemStack input=new net.minecraft.src.ItemStack(entry.getKey(),1,0).toCore();if(input==null||input.getItem()==null||originalItemId(input)!=entry.getKey()||!legacyFuelIdentity(input))continue;
                var physical=net.minecraft.src.ItemStack.of(input.copy());if(physical==null||!matches(input,physical.toCore()))continue;
                Object tile=ctor.newInstance();if(click.invoke(tile,physical)!=null||pot.getInt(tile)!=6||base.getInt(tile)!=0||count.getInt(tile)!=1||last.getInt(tile)!=entry.getKey())continue;



                ItemStack out=xieStoveExtract(tile,click,state,query,last,pot);if(out==null||out.stackSize!=1)continue;
                String note="Dry empty pot: insert the food stack, then heat for 150 burning ticks and take it out with an empty hand. The entire inserted stack cooks together in the same time; the displayed row is one item. Fuel shown for a cold stove; leftover burn charge may reduce fuel use. Taking it out early returns the raw stack.";
                Recipe r=new Recipe(List.of(input.copy()),out.copy(),List.copyOf(normal),List.of(),note,150,null,false);rows.put(r.key(),r);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}


            var batter=(net.minecraft.src.Item)mod.getField("pancakeBatter").get(null);var pancake=(net.minecraft.src.Item)mod.getField("pancake").get(null);
            ItemStack empty=new net.minecraft.src.ItemStack(325,1,0).toCore();
            if(batter!=null&&pancake!=null&&empty!=null){
                ItemStack expected=new net.minecraft.src.ItemStack(pancake,1,0).toCore();
                for(int meta=0;meta<=56;meta+=8)try{
                    ItemStack input=new net.minecraft.src.ItemStack(batter,1,meta).toCore(),rem=meta==56?empty.copy():new net.minecraft.src.ItemStack(batter,1,meta+8).toCore();
                    if(input==null||rem==null||expected==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(input.getItem())))continue;
                    Object tile=ctor.newInstance();Object remaining=click.invoke(tile,net.minecraft.src.ItemStack.of(input.copy()));
                    if(!(remaining instanceof net.minecraft.src.ItemStack actual)||!matches(rem,actual.toCore())||actual.stackSize!=1||pot.getInt(tile)!=6||base.getInt(tile)!=0||count.getInt(tile)!=1||click.invoke(tile,new Object[]{null})!=null)continue;
                    ItemStack out=xieStoveExtract(tile,click,state,query,last,pot);if(out==null||out.stackSize!=1||!matches(expected,out))continue;
                    String note="Empty pot, one batter serving, 150 burning ticks. Original batter damage advances by 8 on insertion and is returned immediately; at damage 56 returns the empty bucket. Remove the cooked pancake with an empty hand. Canonical serving states shown, not arbitrary edited damage. Fuel shown for cold stove; leftover burn charge may reduce fuel use.";
                    Recipe r=new Recipe(List.of(input.copy()),out.copy(),List.copyOf(normal),List.of(),note,150,rem.copy(),false);rows.put(r.key(),r);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            }


            ItemStack milk=new net.minecraft.src.ItemStack(335,1,0).toCore(),flower=new net.minecraft.src.ItemStack(37,1,0).toCore();
            var cheese=(net.minecraft.src.Item)mod.getField("cheese").get(null);
            if(milk!=null&&flower!=null&&empty!=null&&cheese!=null)try{
                Object tile=ctor.newInstance();Object remainder=click.invoke(tile,net.minecraft.src.ItemStack.of(milk.copy()));
                if(remainder instanceof net.minecraft.src.ItemStack actual&&matches(empty,actual.toCore())&&actual.stackSize==1&&pot.getInt(tile)==4&&base.getInt(tile)==3){
                    Object denied=click.invoke(tile,net.minecraft.src.ItemStack.of(flower.copy()));
                    if(denied instanceof net.minecraft.src.ItemStack before&&matches(flower,before.toCore())&&pot.getInt(tile)==4){
                        state.invoke(tile,5);
                        if(click.invoke(tile,net.minecraft.src.ItemStack.of(flower.copy()))==null&&pot.getInt(tile)==6&&base.getInt(tile)==0&&count.getInt(tile)==1){
                            ItemStack out=xieStoveExtract(tile,click,state,query,last,pot),expected=new net.minecraft.src.ItemStack(cheese,1,0).toCore();
                            if(out!=null&&out.stackSize==1&&matches(expected,out)){
                                String note="Empty pot: insert milk bucket (empty bucket returned immediately), heat 150 burning ticks, add yellow flower only after milk is hot, then another 150 burning ticks. Take cheese with empty hand. Fuel shown for cold stove; leftover burn charge may reduce fuel use.";
                                Recipe r=new Recipe(List.of(milk.copy()),out.copy(),List.copyOf(doubleHeat),List.of(List.of(flower.copy())),note,300,empty.copy(),false);rows.put(r.key(),r);
                            }
                        }
                    }
                }
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            if(!rows.isEmpty())all.add(new Source(owner.id,"stove","Stove",workstation,150,List.copyOf(rows.values())));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Xie Stove unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }

    private static ItemStack xieStoveExtract(Object tile,Method click,Method state,Method query,Field last,Field pot)throws ReflectiveOperationException{
        int outputId=((Number)query.invoke(tile,last.getInt(tile))).intValue();if(outputId<0)return null;
        ItemStack expected=new net.minecraft.src.ItemStack(outputId,1,0).toCore();if(expected==null||expected.getItem()==null||originalItemId(expected)!=outputId)return null;
        last.setInt(tile,outputId);state.invoke(tile,7);
        Object result=click.invoke(tile,new Object[]{null});if(!(result instanceof net.minecraft.src.ItemStack actual)||pot.getInt(tile)!=-1)return null;
        ItemStack out=actual.toCore();return out!=null&&matches(expected,out)?out:null;
    }







    private static void eeGlowstoneAggregator(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_EE");
        if(owner==null||!owner.active()||!"ee".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));



            if(!"fee89445b1a87eaec8b0bcd96aaf8f47066f6168d13cb7c4aa03e73028a44dee".equals(hash)
                    &&!"a7dd97b2825851a9a2bce2310de217696d935e07b0b88019a253f705e4a77860".equals(hash))return;
            Class<?> mod=Class.forName("mod_EE",true,owner.classLoader),type=Class.forName("TileEntityAggregator",true,owner.classLoader);
            ItemStack workstation=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("glowStoneAggregator").get(null),1,0).toCore();
            if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))return;
            Method can=type.getDeclaredMethod("canAggregate");can.setAccessible(true);
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method get=type.getMethod("getStackInSlot",int.class);
            Field factor=type.getField("aggregationFactor");
            Object empty=type.getDeclaredConstructor().newInstance();
            if(Boolean.TRUE.equals(can.invoke(empty)))return;
            set.invoke(empty,0,new net.minecraft.src.ItemStack(264,1,0));
            if(Boolean.TRUE.equals(can.invoke(empty)))return;
            int[] inputs={331,348,3,1,4,87,88};
            int[] outputs={348,89,89,89,89,89,89};
            int[] factors={60,180,250,240,240,210,160};
            List<Recipe> rows=new ArrayList<>();
            Set<Item> identities=Collections.newSetFromMap(new IdentityHashMap<>());
            for(int i=0;i<inputs.length;i++){
                Object tile=type.getDeclaredConstructor().newInstance();
                var raw=new net.minecraft.src.ItemStack(inputs[i],1,0);
                ItemStack input=raw.toCore(),output=new net.minecraft.src.ItemStack(outputs[i],1,0).toCore();
                if(input==null||output==null||input.stackSize!=1||output.stackSize!=1
                        ||originalItemId(input)!=inputs[i]||originalItemId(output)!=outputs[i]
                        ||!identities.add(input.getItem()))return;
                set.invoke(tile,0,raw);
                if(!Boolean.TRUE.equals(can.invoke(tile))||factor.getFloat(tile)!=factors[i]
                        ||!(get.invoke(tile,0) instanceof net.minecraft.src.ItemStack admitted)
                        ||admitted.stackSize!=1||!matches(input,admitted.toCore()))return;
                String note="Requires "+(20*factors[i])+" light progress units. In the Overworld, each active tick adds twice the sum of the six neighboring light levels divided by 90 (up to 2 units/tick). Duration increases when dim; complete darkness pauses progress. In the Nether, the original fixed light sum is 60 (4/3 units/tick). No fuel or electricity; requires room for output.";
                rows.add(new Recipe(List.of(input.copy()),output.copy(),List.of(),List.of(),note,10*factors[i],null,false));
            }
            if(rows.size()==inputs.length)all.add(new Source(owner.id,"glowstone_aggregator","Glowstone Aggregator",workstation,600,List.copyOf(rows),true));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Glowstone Aggregator unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }





    private static void eeObsidianAggregator(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_EE");
        if(owner==null||!owner.active()||!"ee".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));



            if(!"fee89445b1a87eaec8b0bcd96aaf8f47066f6168d13cb7c4aa03e73028a44dee".equals(hash)
                    &&!"a7dd97b2825851a9a2bce2310de217696d935e07b0b88019a253f705e4a77860".equals(hash))return;
            Class<?> mod=Class.forName("mod_EE",true,owner.classLoader),type=Class.forName("TileEntityObsAgg",true,owner.classLoader);
            ItemStack workstation=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("obsAggregatorOff").get(null),1,0).toCore();
            if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))return;
            var water=new net.minecraft.src.ItemStack(326,1,0).toCore();
            var ice=new net.minecraft.src.ItemStack(79,1,0).toCore();
            var empty=new net.minecraft.src.ItemStack(325,1,0).toCore();
            var lava=new net.minecraft.src.ItemStack(327,1,0).toCore();
            var coal=new net.minecraft.src.ItemStack(263,1,0).toCore();
            var redstone=new net.minecraft.src.ItemStack(331,1,0).toCore();
            var obsidian=new net.minecraft.src.ItemStack(49,8,0).toCore();
            var evertide=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("evertide").get(null),1,0).toCore();
            var volcanite=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("volcanite").get(null),1,0).toCore();
            if(water==null||ice==null||empty==null||lava==null||coal==null||redstone==null||obsidian==null||evertide==null||volcanite==null
                    ||originalItemId(water)!=326||originalItemId(ice)!=79||originalItemId(empty)!=325||originalItemId(lava)!=327
                    ||originalItemId(coal)!=263||originalItemId(redstone)!=331||originalItemId(obsidian)!=49||obsidian.stackSize!=8
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(evertide.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(volcanite.getItem())))return;
            Method waterTime=type.getDeclaredMethod("getItemAggTime",net.minecraft.src.ItemStack.class);waterTime.setAccessible(true);
            Method can=type.getDeclaredMethod("canAggregate");can.setAccessible(true);
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method get=type.getMethod("getStackInSlot",int.class);
            Field factor=type.getField("aggFactor"),hasLava=type.getField("hasLava");
            Object probe=type.getDeclaredConstructor().newInstance();
            List<Fuel> waterCharge=new ArrayList<>();int[] expectedWater={14400,28800,14400};
            var waterOptions=List.of(water,ice,evertide);
            for(int i=0;i<waterOptions.size();i++){
                ItemStack input=waterOptions.get(i);
                int ticks=((Number)waterTime.invoke(probe,net.minecraft.src.ItemStack.of(input.copy()))).intValue();
                if(ticks!=expectedWater[i])return;
                waterCharge.add(new Fuel(input.copy(),ticks));
            }
            if(((Number)waterTime.invoke(probe,net.minecraft.src.ItemStack.of(coal.copy()))).intValue()!=0||Boolean.TRUE.equals(can.invoke(probe)))return;
            String common="Water is a shared stored charge, not fixed fuel per batch. Water Bucket is consumed when charging and returns an empty bucket (14400 charge ticks); Ice is consumed (28800); Evertide Amulet stays and replenishes 14400. Charge drains while lava is held and pauses when no lava is held. Output room is required.";
            List<Recipe> rows=new ArrayList<>();
            for(int mode=0;mode<3;mode++){
                Object tile=type.getDeclaredConstructor().newInstance();
                ItemStack lavaSource=mode==0?lava:mode==1?empty:volcanite;
                set.invoke(tile,0,net.minecraft.src.ItemStack.of(lavaSource.copy()));
                if(mode==1){set.invoke(tile,3,net.minecraft.src.ItemStack.of(redstone.copy()));set.invoke(tile,4,net.minecraft.src.ItemStack.of(coal.copy()));}
                if(mode==2){var two=redstone.copy();two.stackSize=2;set.invoke(tile,3,net.minecraft.src.ItemStack.of(two));}
                int f=mode==2?90:100;
                if(!Boolean.TRUE.equals(can.invoke(tile))||!hasLava.getBoolean(tile)||factor.getInt(tile)!=f
                        ||!(get.invoke(tile,0) instanceof net.minecraft.src.ItemStack retained)||retained.stackSize!=1
                        ||!matches(retained.toCore(),mode==2?volcanite:empty)||get.invoke(tile,3)!=null||get.invoke(tile,4)!=null)return;
                var two=redstone.copy();two.stackSize=2;
                List<ItemStack> inputs=List.of(mode==0?lava.copy():mode==1?coal.copy():two);
                List<List<ItemStack>> extra=mode==1?List.of(List.of(redstone.copy())):List.of();
                String lavaNote=mode==0?"Lava Bucket is consumed when loading lava and returns an empty bucket. ":mode==1?"Keep an empty Bucket in the lava slot and put one Coal and one Redstone in the two reagent slots. The empty Bucket stays. ":"Keep Volcanite Amulet in the lava slot; two Redstone are consumed per lava charge (together in one otherwise-empty reagent slot or one in each). The amulet stays. ";
                rows.add(new Recipe(inputs,obsidian.copy(),List.copyOf(waterCharge),extra,lavaNote+common,144*f,mode==0?empty.copy():null,false,mode==0?null:lavaSource.copy()));
            }
            if(rows.size()==3)all.add(new Source(owner.id,"obsidian_aggregator","Obsidian Aggregator",workstation,14400,List.copyOf(rows),true));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Obsidian Aggregator unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }






    private static void eeDarkMatterLocus(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_EE");
        if(owner==null||!owner.active()||!"ee".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));



            if(!"fee89445b1a87eaec8b0bcd96aaf8f47066f6168d13cb7c4aa03e73028a44dee".equals(hash)
                    &&!"a7dd97b2825851a9a2bce2310de217696d935e07b0b88019a253f705e4a77860".equals(hash))return;
            Class<?> mod=Class.forName("mod_EE",true,owner.classLoader),type=Class.forName("TileEntityLocus",true,owner.classLoader);
            ItemStack workstation=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("dmLocus").get(null),1,0).toCore();
            ItemStack fuel=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("mobiusFuel").get(null),1,0).toCore();
            ItemStack diamond=new net.minecraft.src.ItemStack(264,1,0).toCore(),diamondBlock=new net.minecraft.src.ItemStack(57,1,0).toCore();
            ItemStack darkMatter=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("darkMatter").get(null),1,0).toCore();
            ItemStack darkBlock=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("darkMatterBlock").get(null),1,0).toCore();
            if(workstation==null||fuel==null||diamond==null||diamondBlock==null||darkMatter==null||darkBlock==null
                    ||originalItemId(diamond)!=264||originalItemId(diamondBlock)!=57
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(fuel.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(darkMatter.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(darkBlock.getItem())))return;
            Method burn=type.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
            Method can=type.getDeclaredMethod("canCreate");can.setAccessible(true);
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method get=type.getMethod("getStackInSlot",int.class);
            Field factor=type.getField("createFactor");
            Object negative=type.getDeclaredConstructor().newInstance();
            int charge=((Number)burn.invoke(negative,net.minecraft.src.ItemStack.of(fuel.copy()))).intValue();
            if(charge!=10240||((Number)burn.invoke(negative,new net.minecraft.src.ItemStack(263,1,0))).intValue()!=0||Boolean.TRUE.equals(can.invoke(negative)))return;
            set.invoke(negative,0,new net.minecraft.src.ItemStack(263,1,0));set.invoke(negative,1,net.minecraft.src.ItemStack.of(fuel.copy()));
            if(Boolean.TRUE.equals(can.invoke(negative)))return;
            List<ItemStack> templates=List.of(diamond,diamondBlock,darkMatter,darkBlock);
            int[] factors={45,135,270,540};List<Recipe> rows=new ArrayList<>();
            for(int i=0;i<templates.size();i++){
                ItemStack template=templates.get(i);Object tile=type.getDeclaredConstructor().newInstance();
                set.invoke(tile,0,net.minecraft.src.ItemStack.of(template.copy()));
                if(Boolean.TRUE.equals(can.invoke(tile)))return;
                set.invoke(tile,1,net.minecraft.src.ItemStack.of(fuel.copy()));
                if(!Boolean.TRUE.equals(can.invoke(tile))||factor.getInt(tile)!=factors[i]
                        ||!(get.invoke(tile,0) instanceof net.minecraft.src.ItemStack retained)||retained.stackSize!=1||!matches(retained.toCore(),template)
                        ||!(get.invoke(tile,1) instanceof net.minecraft.src.ItemStack readyFuel)||readyFuel.stackSize!=1||!matches(readyFuel.toCore(),fuel))return;
                int ticks=20*factors[i],burnTicks=(2*charge+factors[i]-1)/factors[i];
                int freshFuel=1+(ticks-1)/burnTicks;
                String rate=java.math.BigDecimal.valueOf(factors[i]).divide(java.math.BigDecimal.valueOf(2)).stripTrailingZeros().toPlainString();
                String note="Template stays in its own slot; creates one copy. Only Mobius Fuel supplies 10240 stored burn units each; drains "+rate+" units per tick even while idle/blocked. Fresh uninterrupted batch consumes "+freshFuel+" Mobius Fuel; keep an additional reserve available in fuel slot or buffer (source requires it even while burning). Leftover charge is shared; not a fixed per-batch crafting cost. Output room is required.";
                rows.add(new Recipe(List.of(),template.copy(),List.of(new Fuel(fuel.copy(),charge)),List.of(),note,ticks,null,false,template.copy()));
            }
            if(rows.size()==4)all.add(new Source(owner.id,"dark_matter_locus","Dark Matter Locus",workstation,900,List.copyOf(rows),false));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Dark Matter Locus unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }






    private static final String EE_DUST_NO_BONUS="IC2EqEx excludes this industrial dust from the random extra ingot.";
    static boolean eeFurnaceHasBonus(Recipe row){return !row.note().contains(EE_DUST_NO_BONUS);}
    private static void eeDarkMatterFurnace(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_EE");
        if(owner==null||!owner.active()||!"ee".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));



            if(!"fee89445b1a87eaec8b0bcd96aaf8f47066f6168d13cb7c4aa03e73028a44dee".equals(hash)
                    &&!"a7dd97b2825851a9a2bce2310de217696d935e07b0b88019a253f705e4a77860".equals(hash))return;
            Class<?> mod=Class.forName("mod_EE",true,owner.classLoader),type=Class.forName("TileEntityDarkMatterFurnace",true,owner.classLoader);
            ItemStack workstation=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("darkMatterFurnaceOff").get(null),1,0).toCore();
            if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))return;
            Set<net.minecraft.src.Item> excludedBonus=Collections.newSetFromMap(new IdentityHashMap<>());
            var effective=BridgeRuntime.ownerOfClass("TileEntityDarkMatterFurnace");
            if(effective!=null&&effective.active()&&"ic2eqex".equals(effective.id)){
                String effectiveHash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(effective.jar.toPath())));
                if(!"98bb53f32197c51b21a5eb7aeac138c42be15f98436b930d2f2e8b9f21f81a28".equals(effectiveHash))return;
                var ic2=BridgeRuntime.ownerOfClass("mod_IC2");
                if(ic2==null||!ic2.active()||!"ic2".equals(ic2.id))return;
                Class<?> industrial=Class.forName("mod_IC2",false,ic2.classLoader);
                for(String f:List.of("itemDustCopper","itemDustBronze","itemDustTin","itemDustGold","itemDustIron")){
                    if(!(industrial.getField(f).get(null) instanceof net.minecraft.src.Item dust))return;
                    excludedBonus.add(dust);
                }
                if(excludedBonus.size()!=5)return;
            }
            Object tile=type.getDeclaredConstructor().newInstance();
            Method burn=type.getDeclaredMethod("getItemBurnTime", net.minecraft.src.ItemStack.class);burn.setAccessible(true);
            Method can=type.getDeclaredMethod("canSmelt");can.setAccessible(true);
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method get=type.getMethod("getStackInSlot",int.class);
            if(((Number)burn.invoke(tile,new net.minecraft.src.ItemStack(263,1,0))).intValue()!=1600
                    ||((Number)burn.invoke(tile,new net.minecraft.src.ItemStack(280,1,0))).intValue()!=100
                    ||((Number)burn.invoke(tile,new net.minecraft.src.ItemStack(327,1,0))).intValue()!=20000)return;
            List<Fuel> fuels=registeredFuels(owner.id,tile,burn).stream().filter(f->legacyFuelIdentity(f.stack())&&f.ticks()/16>0)
                    .map(f->new Fuel(f.stack(),f.ticks()/16)).toList();
            if(fuels.isEmpty())return;



            var source=Registries.RECIPES.getAllFurnaceRecipes();
            List<ItemStack> candidates=new ArrayList<>();
            for(var entry:source){if(entry==null)continue;for(var input:entry.getInput().resolve()){
                if(input==null||input.getItem()==null)continue;
                ItemStack copy=input.copy();copy.stackSize=1;if(copy.getMetadata()==-1)copy.setMetadata(0);
                if(entry.matches(copy)&&candidates.stream().noneMatch(x->matches(x,copy)))candidates.add(copy);
                if(input.getMetadata()==-1&&input.getItem().getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents){
                    if(creative==null||creative.getItem()!=input.getItem()||!entry.matches(creative))continue;
                    ItemStack variant=creative.copy();variant.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,variant)))candidates.add(variant);
                }
            }}
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(stack->stack.getData().toString()));
            Map<RecipeEntryFurnace,List<Recipe>> groups=new LinkedHashMap<>();
            var registry=net.minecraft.src.FurnaceRecipes.smelting();
            String commonNote="Five active smelting ticks. Fuel supplies original burn duration divided by 16 (rounded down), shared across operations. Fuel with a container returns it when loaded. ";
            String note=commonNote+"Base output plus 1 extra item with 1/3 probability if the output has room; the original near-full buffer can defer/lose the bonus. Not a fixed or doubled yield.";
            String dustNote=commonNote+EE_DUST_NO_BONUS;
            for(ItemStack input:candidates){
                RecipeEntryFurnace winner=null;for(var entry:source)if(entry!=null&&entry.matches(input))winner=entry;if(winner==null)continue;
                var original=net.minecraft.src.ItemStack.of(input.copy());
                if(original==null||!matches(input,original.toCore()))continue;
                var accepted=registry.getSmeltingResult(original);
                ItemStack base=accepted==null?null:accepted.toCore();


                if(base==null||base.stackSize<=0||base.stackSize>=Math.min(64,base.getMaxStackSize())
                        ||winner.getOutput().stackSize!=base.stackSize||!matches(winner.getOutput(),base))continue;
                set.invoke(tile,1,original);set.invoke(tile,10,(Object)null);
                if(!Boolean.TRUE.equals(can.invoke(tile))||!(get.invoke(tile,1) instanceof net.minecraft.src.ItemStack admitted)
                        ||admitted.stackSize!=1||!matches(input,admitted.toCore()))continue;
                ItemStack remainder=null;
                var legacy=original.getItem();
                if(legacy!=null&&legacy.hasContainerItem()){
                    var container=legacy.getContainerItem();if(container==null)continue;
                    remainder=new net.minecraft.src.ItemStack(container,1,0).toCore();if(remainder==null||matches(remainder,input))continue;
                }
                boolean noBonus=excludedBonus.contains(legacy);
                List<Recipe> rows=groups.computeIfAbsent(winner,k->new ArrayList<>());int same=-1;
                for(int n=0;n<rows.size();n++){Recipe row=rows.get(n);if(noBonus==eeFurnaceHasBonus(row))continue;if((remainder==null&&row.remainder()==null)||(remainder!=null&&row.remainder()!=null&&remainder.stackSize==row.remainder().stackSize&&matches(remainder,row.remainder()))){same=n;break;}}
                if(same>=0){Recipe row=rows.get(same);List<ItemStack> variants=new ArrayList<>(row.inputs());variants.add(input.copy());rows.set(same,new Recipe(List.copyOf(variants),row.result(),row.fuels(),List.of(),row.note(),5,row.remainder(),false));}
                else rows.add(new Recipe(List.of(input.copy()),base.copy(),fuels,List.of(),(noBonus?dustNote:note)+(remainder==null?"":" Returns "+remainder.getDisplayName()+" in the input slot."),5,remainder==null?null:remainder.copy(),false));
            }
            List<Recipe> rows=new ArrayList<>();for(var group:groups.values())rows.addAll(group);
            if(!rows.isEmpty())all.add(new Source(owner.id,"dark_matter_furnace","Dark Matter Furnace",workstation,5,List.copyOf(rows),false));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Dark Matter Furnace unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }







    private static void beerMachines(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_Beer");
        if(owner==null||!owner.active()||!"beer".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"751da16e65f2c3d4c5480c37b5a599113be64a44c27843bfa1740e4ed5593c58".equals(hash))return;
            Class<?> mod=Class.forName("mod_Beer",true,owner.classLoader);
            for(boolean passive:new boolean[]{true,false}){
                String machine=passive?"Tonneau":"Pompe";
                Class<?> registry=Class.forName(machine+"Recipes",true,owner.classLoader);
                Object instance=registry.getMethod("smelting").invoke(null);
                var table=registry.getDeclaredField("smeltingList");table.setAccessible(true);
                if(!(table.get(instance) instanceof Map<?,?> map))continue;
                Method lookup=registry.getMethod("getSmeltingResult",int.class);
                Class<?> tileType=Class.forName("TileEntity"+machine,true,owner.classLoader);
                Object tile=tileType.getDeclaredConstructor().newInstance();
                Method burn=tileType.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
                Method can=tileType.getDeclaredMethod("canSmelt");can.setAccessible(true);
                Method set=tileType.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
                Method get=tileType.getMethod("getStackInSlot",int.class),smelt=tileType.getMethod("smeltItem");
                var rawBlock=(net.minecraft.src.Block)mod.getField(passive?"tonneauOff":"pompeOff").get(null);
                ItemStack workstation=new net.minecraft.src.ItemStack(rawBlock,1,0).toCore();
                if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))continue;
                List<Fuel> fuels=new ArrayList<>();String note;
                if(passive){


                    if(((Number)burn.invoke(tile,(Object)null)).intValue()!=50)continue;
                    note="Keep the fuel slot empty; aging needs no fuel or electricity.";
                }else {
                    var names=new String[]{"bucketBeer","fut"};int[] expected={1600,6400};
                    for(int i=0;i<names.length;i++){
                        var raw=(net.minecraft.src.Item)mod.getField(names[i]).get(null);
                        var original=new net.minecraft.src.ItemStack(raw,1,0);
                        int actual=((Number)burn.invoke(tile,original)).intValue();ItemStack fuel=original.toCore();
                        if(actual!=expected[i]||fuel==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(fuel.getItem())))continue;
                        fuels.add(new Fuel(fuel.copy(),actual));
                    }
                    if(fuels.size()!=2)continue;
                    note="Beer Bucket supplies 1600 burn ticks (8 mugs of continuous work); full Barrel supplies 6400 (32 mugs) and returns an empty Barrel. Charge is consumed when started, not once per mug; unused charge expires.";
                }
                String[] inputs=passive?new String[]{"jusRaisin","vinBlanc","vinPetillant","rizMixe"}:new String[]{"chope"};
                int[] ticks=passive?new int[]{72000,48000,36000,72000}:new int[]{200};
                List<Recipe> rows=new ArrayList<>();
                for(int i=0;i<inputs.length;i++){
                    var item=(net.minecraft.src.Item)mod.getField(inputs[i]).get(null);
                    var rawInput=new net.minecraft.src.ItemStack(item,1,0);
                    ItemStack input=rawInput.toCore();
                    if(input==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(input.getItem()))||!map.containsKey(item.shiftedIndex)||originalItemId(input)!=item.shiftedIndex)continue;
                    if(!(lookup.invoke(instance,item.shiftedIndex) instanceof net.minecraft.src.ItemStack output))continue;
                    ItemStack expected=output.toCore();if(expected==null||expected.stackSize!=1||!owner.id.equals(LegacyContentRegistry.ownerOfItem(expected.getItem())))continue;
                    try{
                        set.invoke(tile,0,rawInput);set.invoke(tile,1,(Object)null);set.invoke(tile,2,(Object)null);
                        if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                        smelt.invoke(tile);
                        if(!(get.invoke(tile,2) instanceof net.minecraft.src.ItemStack actual))continue;
                        ItemStack made=actual.toCore();if(made==null||made.stackSize!=expected.stackSize||!matches(made,expected)||get.invoke(tile,0)!=null)continue;
                        rows.add(new Recipe(List.of(input.copy()),made.copy(),List.copyOf(fuels),List.of(),note,ticks[i],null,false));
                    }finally{for(int slot=0;slot<3;slot++)set.invoke(tile,slot,(Object)null);}
                }
                if(rows.size()==inputs.length)all.add(new Source(owner.id,passive?"aging_barrel":"beer_tap",passive?"Aging Barrel":"Beer Tap",workstation,passive?72000:200,List.copyOf(rows),passive));
            }
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Beer machinery unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }





    private static void washingMachine(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_Washingmachine");
        if(owner==null||!owner.active()||!"washingmachine".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"41058b3338e1f9b197e1e49c8a4591c90d81c9f73478e1792bfa14784c0226bd".equals(hash))return;
            Class<?> mod=Class.forName("mod_Washingmachine",true,owner.classLoader);
            Class<?> tile=Class.forName("TileEntityWashingmachine",true,owner.classLoader);
            var field=tile.getDeclaredField("washing");field.setAccessible(true);
            if(!(field.get(null) instanceof List<?> source)||source.size()!=16)return;
            var rawBlock=(net.minecraft.src.Block)mod.getField("Washingmachine").get(null);
            ItemStack workstation=new net.minecraft.src.ItemStack(rawBlock,1,0).toCore();
            if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))return;
            var fuels=new ArrayList<Fuel>();
            for(String name:new String[]{"soapyellow","soapred"}){
                var raw=(net.minecraft.src.Item)mod.getField(name).get(null);
                var shim=new net.minecraft.src.ItemStack(raw,1,0);
                ItemStack soap=shim.toCore();
                if(soap==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(soap.getItem()))
                        ||com.legacybridge.LegacyWashingCompat.fuelId(shim)!=shim.itemID)return;
                fuels.add(new Fuel(soap.copy(),250));
            }
            Map<String,Recipe> rows=new LinkedHashMap<>();
            for(Object entry:source){
                Class<?> row=entry.getClass();
                var from=(net.minecraft.src.ItemStack)row.getField("washingFrom").get(entry);
                var to=(net.minecraft.src.ItemStack)row.getField("washingTo").get(entry);
                int ticks=row.getField("washingPowerNeeded").getInt(entry);
                ItemStack input=from.toCore(),out=to.toCore();
                if(input==null||out==null||input.stackSize!=1||out.stackSize!=1
                        ||!(input.getItem() instanceof net.minecraft.core.item.ItemArmor)
                        ||input.getItem()!=out.getItem()||out.getMetadata()!=0||ticks<=0)return;
                input=input.copy();input.setMetadata(Math.max(1,input.getItem().getMaxDamage()/2));
                int soap=(ticks+249)/250;
                String note="Repairs one displayed armor piece at any wear, preserving item data. "
                        +"Empty output slot required. Either untagged soap supplies 250 processing ticks; "
                        +"an empty machine needs "+soap+" soap, leftover charge carries between repairs. "
                        +"Setup and completion add two ticks.";
                Recipe recipe=new Recipe(List.of(input),out.copy(),List.copyOf(fuels),List.of(),note,ticks,null,true);
                rows.put(recipe.key(),recipe);
            }
            if(rows.size()==16)all.add(new Source(owner.id,"washing_machine","Washing Machine",workstation,250,List.copyOf(rows.values())));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Washing Machine unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }






    private static void aetherMachine(List<Source> all,String machine,String listField,String prefix,String fuelField,boolean freezer){
        var owner=BridgeRuntime.ownerOfClass("mod_Aether");
        if(owner==null||!owner.active()||!("trivia".equals(owner.id)||"aether".equals(owner.id)))return;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> type=Class.forName("TileEntity"+machine,true,owner.classLoader);
            Class<?> blocks=Class.forName("AetherBlocks",true,owner.classLoader),items=Class.forName("AetherItems",true,owner.classLoader);
            Field recipes=type.getDeclaredField(listField);recipes.setAccessible(true);
            if(!(recipes.get(null) instanceof List<?> list))return;
            var workstation=(net.minecraft.src.Block)blocks.getField(machine).get(null);
            ItemStack tower=new net.minecraft.src.ItemStack(workstation,1,0).toCore();
            ItemStack fuel=freezer?new net.minecraft.src.ItemStack((net.minecraft.src.Block)blocks.getField(fuelField).get(null),1,0).toCore():
                    new net.minecraft.src.ItemStack((net.minecraft.src.Item)items.getField(fuelField).get(null),1,0).toCore();
            if(tower==null||fuel==null)return;
            Map<String,Recipe> rows=new LinkedHashMap<>();
            for(Object entry:list){
                if(entry==null)continue;Class<?> row=entry.getClass();
                Field from=row.getDeclaredField(prefix+"From"),to=row.getDeclaredField(prefix+"To"),power=row.getDeclaredField(prefix+"PowerNeeded");
                from.setAccessible(true);to.setAccessible(true);power.setAccessible(true);
                var original=(net.minecraft.src.ItemStack)from.get(entry);var originalOut=(net.minecraft.src.ItemStack)to.get(entry);
                int ticks=power.getInt(entry);if(original==null||originalOut==null||ticks<=0)continue;
                ItemStack input=original.toCore(),out=originalOut.toCore();if(input==null||out==null||input.getItem()==null||out.getItem()==null)continue;
                input=input.copy();out=out.copy();input.stackSize=1;out.stackSize=1;
                var legacyItem=original.getItem();
                boolean repair=!freezer&&input.getItem()==out.getItem()&&legacyItem!=null&&!legacyItem.getHasSubtypes()&&input.getItem().getMaxDamage()>1;
                if(repair)input.setMetadata(Math.max(1,input.getItem().getMaxDamage()/2));
                ItemStack remainder=null;
                if(freezer&&(original.itemID==326||original.itemID==327))remainder=new net.minecraft.src.ItemStack(325,1,0).toCore();
                else if(freezer&&original.itemID==((net.minecraft.src.Item)items.getField("Bucket").get(null)).shiftedIndex)
                    remainder=new net.minecraft.src.ItemStack((net.minecraft.src.Item)items.getField("Bucket").get(null),1,0).toCore();
                int fresh=(ticks+499)/500;ItemStack charged=fuel.copy();charged.stackSize=fresh;
                String note="Fresh machine: "+fresh+" "+fuel.getDisplayName()+"; leftover charge may reduce fuel use.";
                if(repair)note+=" Repairs the displayed item at any durability.";
                if(remainder!=null)note+=" Returns "+remainder.getDisplayName()+" in the input slot.";
                Recipe recipe=new Recipe(List.of(input),out,List.of(new Fuel(charged,500)),List.of(),note,ticks,remainder,repair);
                rows.put(recipe.key(),recipe);
            }
            if(!rows.isEmpty())all.add(new Source(owner.id,machine.toLowerCase(Locale.ROOT),machine,tower,500,List.copyOf(rows.values())));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] "+machine+" unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }





    private static void ic2Furnace(List<Source> all,String machine,int metadata,String id,String name,int ticks,boolean fueled){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> type=Class.forName("ic2.TileEntity"+machine,true,owner.classLoader),mod=Class.forName("mod_IC2",true,owner.classLoader);
            var block=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);
            ItemStack catalyst=new net.minecraft.src.ItemStack(block,1,metadata).toCore();if(catalyst==null)return;
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);Object tile=ctor.newInstance();
            Method result=type.getMethod("getResultFor",net.minecraft.src.ItemStack.class),can=type.getMethod("canOperate"),operate=type.getMethod("operate"),
                    set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);
            List<Fuel> fuels=List.of();
            if(fueled){
                Method eval=type.getMethod("getFuelValueFor",net.minecraft.src.ItemStack.class);



                fuels=registeredFuels(owner.id,tile,eval).stream().filter(f->legacyFuelIdentity(f.stack())).toList();if(fuels.isEmpty())return;
            }
            var source=Registries.RECIPES.getAllFurnaceRecipes();
            List<ItemStack> candidates=new ArrayList<>();
            for(var entry:source){if(entry==null)continue;for(var input:entry.getInput().resolve()){
                if(input==null||input.getItem()==null)continue;
                ItemStack copy=input.copy();copy.stackSize=1;if(copy.getMetadata()==-1)copy.setMetadata(0);
                if(entry.matches(copy)&&candidates.stream().noneMatch(x->matches(x,copy)))candidates.add(copy);
                if(input.getMetadata()==-1&&input.getItem().getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents){
                    if(creative==null||creative.getItem()!=input.getItem()||!entry.matches(creative))continue;
                    ItemStack variant=creative.copy();variant.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,variant)))candidates.add(variant);
                }
            }}
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(stack->stack.getData().toString()));


            Map<RecipeEntryFurnace,List<Recipe>> groups=new LinkedHashMap<>();
            String baseNote=fueled?"Fuel duration is per displayed fuel item. Short fuels may need multiple items.":metadata==13?"At 100% heat: 13 powered ticks. Heating from cold takes longer. Two slots process independently in parallel; only one input is required. Consumes 16 EU/t while processing.":"Consumes 3 EU/t.";
            for(ItemStack input:candidates){
                RecipeEntryFurnace winner=null;for(var entry:source)if(entry!=null&&entry.matches(input))winner=entry;if(winner==null)continue;
                var original=net.minecraft.src.ItemStack.of(input.copy());
                if(original==null||!matches(input,original.toCore()))continue;
                Object value=result.invoke(tile,original);if(!(value instanceof net.minecraft.src.ItemStack accepted))continue;
                ItemStack out=accepted.toCore();if(out==null||out.stackSize<=0||winner.getOutput().stackSize!=out.stackSize||!matches(winner.getOutput(),out))continue;
                set.invoke(tile,0,original);set.invoke(tile,2,null);if(metadata==13){set.invoke(tile,3,null);set.invoke(tile,4,null);}
                if(!Boolean.TRUE.equals(can.invoke(tile)))continue;operate.invoke(tile);
                Object produced=get.invoke(tile,2),returned=get.invoke(tile,0);if(!(produced instanceof net.minecraft.src.ItemStack actual))continue;
                ItemStack real=actual.toCore(),remainder=returned instanceof net.minecraft.src.ItemStack r?r.toCore():null;
                if(real==null||real.stackSize!=out.stackSize||!matches(real,out)||remainder!=null&&matches(remainder,input))continue;
                List<Recipe> rows=groups.computeIfAbsent(winner,k->new ArrayList<>());int same=-1;
                for(int n=0;n<rows.size();n++){Recipe row=rows.get(n);if((remainder==null&&row.remainder()==null)||(remainder!=null&&row.remainder()!=null&&remainder.stackSize==row.remainder().stackSize&&matches(remainder,row.remainder()))){same=n;break;}}
                if(same>=0){Recipe row=rows.get(same);List<ItemStack> variants=new ArrayList<>(row.inputs());variants.add(input.copy());rows.set(same,new Recipe(List.copyOf(variants),row.result(),row.fuels(),List.of(),row.note(),ticks,row.remainder(),false));}
                else rows.add(new Recipe(List.of(input.copy()),real.copy(),fuels,List.of(),baseNote+(remainder==null?"":" Returns "+remainder.getDisplayName()+" in the input slot."),ticks,remainder==null?null:remainder.copy(),false));
            }
            List<Recipe> rows=new ArrayList<>();for(var group:groups.values())rows.addAll(group);
            if(!rows.isEmpty())all.add(new Source(owner.id,id,name,catalyst,ticks,List.copyOf(rows)));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] "+name+" unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }

    private static boolean legacyFuelIdentity(ItemStack stack){
        if(stack==null||stack.getItem()==null)return false;
        Item item=stack.getItem();if(item instanceof net.minecraft.src.Item shim&&!shim.vanillaStatic)return LegacyContentRegistry.ownerOfItem(item)!=null;
        if(item instanceof ItemBucket)return net.minecraft.src.ItemStack.legacyBucketId(stack)>0;
        if(com.legacybridge.VanillaItems.legacyIdOf(item)>0)return true;
        return item instanceof net.minecraft.core.item.block.ItemBlock<?> block&&
                (VanillaBlocks.legacyIdOf(block.getBlock())>0||LegacyVanillaVariants.itemFamily(item)>0||LegacyContentRegistry.ownerOfItem(item)!=null);
    }

    private static void ic2(List<Source> all,String machine,int metadata){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> type=Class.forName("ic2.TileEntity"+machine,true,owner.classLoader);
            Class<?> mod=Class.forName("mod_IC2",true,owner.classLoader);
            if(!(type.getField("recipes").get(null) instanceof Map<?,?> map))return;
            var tower=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);
            ItemStack catalyst=new net.minecraft.src.ItemStack(tower,1,metadata).toCore();
            if(catalyst==null)return;
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
            Object tile=ctor.newInstance();
            Method result=type.getMethod("getResultFor",net.minecraft.src.ItemStack.class);
            List<Recipe> rows=new ArrayList<>();
            for(var key:map.keySet().stream().filter(Integer.class::isInstance).map(Integer.class::cast).sorted().toList()){
                var input=new net.minecraft.src.ItemStack(key,1,0);
                if("Macerator".equals(machine)){
                    var ore=LegacyRecipeInputs.maceratorOreInput(key);
                    if(ore!=null)input=net.minecraft.src.ItemStack.of(ore);
                }else if("Extractor".equals(machine)){
                    var rubber=com.legacybridge.LegacyMangoAdvancedCompat.extractorInput(key);
                    if(rubber!=null)input=net.minecraft.src.ItemStack.of(rubber);
                }
                ItemStack display=input.toCore();if(display==null)continue;
                if(!(checkedMachineResult(result,tile,input,machine,key) instanceof net.minecraft.src.ItemStack recipe))continue;
                ItemStack out=recipe.toCore();if(out==null||out.stackSize<=0)continue;
                List<ItemStack> variants=new ArrayList<>();variants.add(display.copy());


                int family=LegacyVanillaVariants.itemFamily(display.getItem());
                int oreFamily=stockOreId(display);
                for(ItemStack candidate:MenuInventoryCreative.creativeContents){
                    if(candidate==null||candidate.getItem()==null||candidate.stackSize<=0)continue;
                    if(candidate.getItem()!=display.getItem()
                            &&(family<0||LegacyVanillaVariants.itemFamily(candidate.getItem())!=family)
                            &&(oreFamily<0||(stockOreId(candidate)!=oreFamily&&LegacyRecipeInputs.stockRawOreId(candidate.getItem())!=oreFamily)))continue;
                    ItemStack copy=candidate.copy();copy.stackSize=1;
                    if(variants.stream().anyMatch(x->matches(x,copy)))continue;
                    var actual=net.minecraft.src.ItemStack.of(copy);
                    if(("Macerator".equals(machine)?LegacyRecipeInputs.lookupMaceratorId(actual):"Extractor".equals(machine)?com.legacybridge.LegacyMangoAdvancedCompat.lookupExtractorId(actual):LegacyRecipeInputs.lookupId(actual))!=key)continue;
                    if(!(checkedMachineResult(result,tile,actual,machine,key) instanceof net.minecraft.src.ItemStack accepted))continue;
                    ItemStack value=accepted.toCore();
                    if(value!=null&&value.stackSize==out.stackSize&&matches(value,out))variants.add(copy);
                }
                rows.add(new Recipe(List.copyOf(variants),out.copy(),List.of()));
            }
            if(!rows.isEmpty())all.add(new Source(owner.id,machine.toLowerCase(Locale.ROOT),machine,catalyst,300,List.copyOf(rows)));
        }catch(Exception|LinkageError ex){Logger.warn("[machine-recipes] "+machine+" unavailable: "+ex);}
        finally{BridgeRuntime.popOwner();}
    }




    private static Object checkedMachineResult(Method method,Object tile,net.minecraft.src.ItemStack input,String machine,int key){
        try{return method.invoke(tile,input);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure.getCause()!=null?failure.getCause():failure;
            Logger.warn("[machine-recipes] "+machine+" skipped source row "+key+": "+cause);
            return null;
        }
    }




    private static void ic2Canner(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> type=Class.forName("ic2.TileEntityCanner",true,owner.classLoader),mod=Class.forName("mod_IC2",true,owner.classLoader);
            var tower=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);
            var tin=(net.minecraft.src.Item)mod.getField("itemTinCan").get(null);
            ItemStack catalyst=new net.minecraft.src.ItemStack(tower,1,6).toCore();
            if(catalyst==null||tin==null)return;
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
            Method food=type.getMethod("getFoodValue",net.minecraft.src.ItemStack.class),mode=type.getMethod("getMode"),can=type.getMethod("canOperate"),operate=type.getMethod("operate"),
                    set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);
            List<ItemStack> candidates=new ArrayList<>();
            for(int id:new int[]{260,282,297,319,320,322,349,350,357}){
                ItemStack stack=new net.minecraft.src.ItemStack(id,1,0).toCore();
                if(stack!=null&&com.legacybridge.VanillaItems.legacyIdOf(stack.getItem())==id)candidates.add(stack);
            }
            for(var p:LegacyContentRegistry.items())if(p.registered&&p.btaItem instanceof net.minecraft.src.ItemFood item&&!item.vanillaStatic){
                ItemStack stack=new ItemStack(item,1,0);if(candidates.stream().noneMatch(x->matches(x,stack)))candidates.add(stack);
            }
            for(ItemStack item:MenuInventoryCreative.creativeContents){
                if(item==null||item.getItem()==null||item.stackSize<=0||!(item.getItem() instanceof net.minecraft.src.ItemFood f)||f.vanillaStatic||LegacyContentRegistry.ownerOfItem(f)==null)continue;
                ItemStack stack=item.copy();stack.stackSize=1;if(candidates.stream().noneMatch(x->matches(x,stack)))candidates.add(stack);
            }
            candidates.sort(Comparator.comparing((ItemStack stack)->stack.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata));
            Map<String,Recipe> rows=new LinkedHashMap<>();
            for(ItemStack input:candidates){
                Object tile=ctor.newInstance();
                var original=net.minecraft.src.ItemStack.of(input.copy());
                if(original==null||!matches(input,original.toCore()))continue;
                int count=((Number)food.invoke(tile,original)).intValue();if(count<=0||count>Integer.MAX_VALUE/50)continue;
                ItemStack empty=new net.minecraft.src.ItemStack(tin,count,0).toCore();
                if(empty==null||count>empty.getMaxStackSize())continue;
                set.invoke(tile,0,original);set.invoke(tile,3,net.minecraft.src.ItemStack.of(empty.copy()));
                if(((Number)mode.invoke(tile)).intValue()!=1||!Boolean.TRUE.equals(can.invoke(tile)))continue;
                operate.invoke(tile);
                Object output=get.invoke(tile,2),returnValue=get.invoke(tile,0);
                if(!(output instanceof net.minecraft.src.ItemStack actual)||get.invoke(tile,3)!=null)continue;
                ItemStack result=actual.toCore(),remainder=returnValue instanceof net.minecraft.src.ItemStack r?r.toCore():null;
                if(result==null||result.stackSize<=0||result.getItem()==null)continue;
                String note="Food mode only. Uses 1 EU/t."+(remainder==null?"":" Returns "+remainder.getDisplayName()+" in the input slot.");
                Recipe row=new Recipe(List.of(input.copy()),result.copy(),List.of(),List.of(List.of(empty.copy())),note,50*count,remainder==null?null:remainder.copy(),false);
                rows.putIfAbsent(row.key(),row);
            }
            if(!rows.isEmpty())all.add(new Source(owner.id,"canner_food","Canning Machine (Food)",catalyst,50,List.copyOf(rows.values())));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Canning Machine (Food) unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }






    private static void ic2CannerFuel(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!ic2PrivateSource(hash))return;
            Class<?> type=Class.forName("ic2.TileEntityCanner",true,owner.classLoader),mod=Class.forName("mod_IC2",true,owner.classLoader);
            var tower=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);
            var emptyCan=(net.minecraft.src.Item)mod.getField("itemFuelCanEmpty").get(null);
            var filledCan=(net.minecraft.src.Item)mod.getField("itemFuelCan").get(null);
            ItemStack catalyst=new net.minecraft.src.ItemStack(tower,1,6).toCore();
            ItemStack empty=new net.minecraft.src.ItemStack(emptyCan,1,0).toCore();
            if(catalyst==null||empty==null||filledCan==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(catalyst.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(empty.getItem())))return;
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
            Method value=type.getMethod("getFuelValue",int.class),mode=type.getMethod("getMode"),can=type.getMethod("canOperate"),operate=type.getMethod("operate"),
                    set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);
            Field progress=type.getField("progress"),quality=type.getField("fuelQuality"),length=type.getField("operationLength"),energy=type.getField("energyconsume");
            String[] fields={"itemCellCoalRef","itemCellBioRef"};int[] expected={2880,1080};
            List<Recipe> rows=new ArrayList<>();
            for(int i=0;i<fields.length;i++){
                var cell=(net.minecraft.src.Item)mod.getField(fields[i]).get(null);
                var raw=new net.minecraft.src.ItemStack(cell,6,0);ItemStack input=raw.toCore();
                if(input==null||input.stackSize!=6||input.getMetadata()!=0||!owner.id.equals(LegacyContentRegistry.ownerOfItem(input.getItem())))return;
                Object tile=ctor.newInstance();
                if(progress.getInt(tile)!=0||quality.getInt(tile)!=0||length.getInt(tile)!=600||energy.getInt(tile)!=1
                        ||((Number)value.invoke(tile,raw.itemID)).intValue()!=expected[i])return;
                set.invoke(tile,0,net.minecraft.src.ItemStack.of(input.copy()));set.invoke(tile,3,net.minecraft.src.ItemStack.of(empty.copy()));
                for(int stage=1;stage<=6;stage++){
                    if(((Number)mode.invoke(tile)).intValue()!=2||!Boolean.TRUE.equals(can.invoke(tile)))return;


                    progress.setInt(tile,stage*100);operate.invoke(tile);
                    if(stage<6){
                        Object remaining=get.invoke(tile,0),container=get.invoke(tile,3);
                        if(!(remaining instanceof net.minecraft.src.ItemStack r)||r.stackSize!=6-stage||!matches(input,r.toCore())
                                ||!(container instanceof net.minecraft.src.ItemStack c)||c.stackSize!=1||!matches(empty,c.toCore())
                                ||get.invoke(tile,2)!=null||quality.getInt(tile)!=stage*expected[i])return;
                    }
                }
                Object output=get.invoke(tile,2);
                if(!(output instanceof net.minecraft.src.ItemStack actual)||get.invoke(tile,0)!=null||get.invoke(tile,3)!=null
                        ||quality.getInt(tile)!=6*expected[i])return;
                ItemStack result=actual.toCore();
                if(result==null||result.getItem()!=filledCan.toCore()||result.stackSize!=1||result.getMetadata()!=6*expected[i]
                        ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(result.getItem())))return;
                String note="Fuel-can mode, fresh cycle with empty can in the container slot and empty output. Six identical refined cells are consumed sequentially in the same ingredient slot, one per 100 powered ticks; 1 EU/t, 600 EU over the complete cycle. Filled can quality (original item metadata): "+result.getMetadata()+". Other mixtures and Jetpack filling depend on source sequence and starting state and are not represented by these rows.";
                rows.add(new Recipe(List.of(input.copy()),result.copy(),List.of(),List.of(List.of(empty.copy())),note,600,null,false));
            }
            if(rows.size()==2)all.add(new Source(owner.id,"canner_fuel","Canning Machine (Fuel)",catalyst,600,List.copyOf(rows)));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Canning Machine (Fuel) unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }




    private static void ic2Electrolyzer(List<Source> all){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active()||!"ic2".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!ic2PrivateSource(hash))return;
            Class<?> mod=Class.forName("mod_IC2",true,owner.classLoader),type=Class.forName("ic2.TileEntityElectrolyzer",true,owner.classLoader);
            var machine=(net.minecraft.src.Block)mod.getField("blockMachine").get(null);
            var electric=(net.minecraft.src.Block)mod.getField("blockElectric").get(null);
            ItemStack workstation=new net.minecraft.src.ItemStack(machine,1,10).toCore();
            ItemStack water=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("itemCellWater").get(null),1,0).toCore();
            ItemStack charged=new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField("itemCellWaterElectro").get(null),1,0).toCore();
            if(workstation==null||water==null||charged==null||water.getItem()==charged.getItem()
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(water.getItem()))
                    ||!owner.id.equals(LegacyContentRegistry.ownerOfItem(charged.getItem())))return;
            List<Fuel> storageOptions=new ArrayList<>();
            int rate=((Number)type.getMethod("processRate").invoke(null)).intValue();
            if(rate!=10)return;
            Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method get=type.getMethod("getStackInSlot",int.class);
            Method drain=type.getMethod("drain"),power=type.getMethod("power"),shouldDrain=type.getMethod("shouldDrain"),shouldPower=type.getMethod("shouldPower"),canDrain=type.getMethod("canDrain"),canPower=type.getMethod("canPower");
            Field mfe=type.getField("mfe"),buffer=type.getField("energy");
            for(int meta=1;meta<=2;meta++){
                String name=meta==1?"MFE":"MFSU";
                Class<?> storageClass=Class.forName("ic2.TileEntityElectric"+name,true,owner.classLoader);
                Object storage=storageClass.getDeclaredConstructor().newInstance(),tile=type.getDeclaredConstructor().newInstance();
                Field energy=storageClass.getField("energy");
                int cap=storageClass.getField("maxStorage").getInt(storage);
                if(storageClass.getField("tier").getInt(storage)!=meta+1||cap<=20000)return;
                mfe.set(tile,storage);
                ItemStack adjacent=new net.minecraft.src.ItemStack(electric,1,meta).toCore();
                if(adjacent==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(adjacent.getItem())))return;
                set.invoke(tile,0,net.minecraft.src.ItemStack.of(water.copy()));
                energy.setInt(storage,cap*7/10-1);if(Boolean.TRUE.equals(shouldDrain.invoke(tile)))return;
                energy.setInt(storage,cap*7/10);if(!Boolean.TRUE.equals(shouldDrain.invoke(tile))||!Boolean.TRUE.equals(canDrain.invoke(tile)))return;
                int start=cap*7/10+15000;energy.setInt(storage,start);
                for(int n=0;n<1500;n++){
                    if(!Boolean.TRUE.equals(shouldDrain.invoke(tile))||!Boolean.TRUE.equals(canDrain.invoke(tile)))return;
                    if(Boolean.TRUE.equals(drain.invoke(tile))!=(n==1499))return;
                }
                if(get.invoke(tile,0)!=null||!(get.invoke(tile,1) instanceof net.minecraft.src.ItemStack out)||!matches(out.toCore(),charged)||out.stackSize!=1||energy.getInt(storage)!=start-15000||buffer.getInt(tile)!=0)return;
                energy.setInt(storage,cap*3/10+1);if(Boolean.TRUE.equals(shouldPower.invoke(tile)))return;
                energy.setInt(storage,cap*3/10);if(!Boolean.TRUE.equals(shouldPower.invoke(tile))||!Boolean.TRUE.equals(canPower.invoke(tile)))return;
                int low=cap*3/10-13500;energy.setInt(storage,low);
                if(!Boolean.TRUE.equals(power.invoke(tile))||buffer.getInt(tile)!=13500||energy.getInt(storage)!=low||get.invoke(tile,1)!=null
                        ||!(get.invoke(tile,0) instanceof net.minecraft.src.ItemStack returned)||!matches(returned.toCore(),water)||returned.stackSize!=1)return;
                for(int n=0;n<1350;n++){
                    if(!Boolean.TRUE.equals(shouldPower.invoke(tile))||Boolean.TRUE.equals(power.invoke(tile)))return;
                }
                if(energy.getInt(storage)!=low+13500||buffer.getInt(tile)!=0)return;
                storageOptions.add(new Fuel(adjacent.copy(),0));
            }
            String common="Requires an adjacent MFE or MFSU, not a BatBox. Slots must have room for the resulting cell. ";
            var charge=new Recipe(List.of(water.copy()),charged.copy(),List.copyOf(storageOptions),List.of(),
                    common+"Charge when storage is at least 70% full; draws 15,000 EU at 10 EU/t. Pauses below 70%.",1500,null,false);
            var discharge=new Recipe(List.of(charged.copy()),water.copy(),List.copyOf(storageOptions),List.of(),
                    common+"Discharge when storage is at most 30% full; consumes one charged cell into the internal 13,500 EU buffer and immediately returns a Water Cell. Releases 10 EU/t; pauses above 30%. 1350 energy-transfer ticks plus one setup tick.",1350,null,false);
            all.add(new Source(owner.id,"electrolyzer","Electrolyzer",workstation,1500,List.of(charge,discharge)));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Electrolyzer unavailable: "+failure);}
        finally{BridgeRuntime.popOwner();}
    }

    private static Source train() throws Exception {
        var owner=BridgeRuntime.ownerOfClass("mod_Train");
        if(owner==null||!owner.active()||!"train".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try {
        Class<?> mod=Class.forName("mod_Train",true,owner.classLoader);
        var tower=(net.minecraft.src.Block)mod.getField("distilBlockIdle").get(null);
        var crude=(net.minecraft.src.Block)mod.getField("petroleBlock").get(null);
        var sands=(net.minecraft.src.Block)mod.getField("sableBitumBlock").get(null);
        var diesel=(net.minecraft.src.Item)mod.getField("DieselItem").get(null);
        Class<?> dist=Class.forName("DistilRecipes",true,owner.classLoader);
        Object recipes=dist.getMethod("smelting").invoke(null);
        Object list=dist.getMethod("func_25194_b").invoke(recipes);
        if(!(list instanceof Map<?,?> map))return null;
        Map<Integer,ItemStack> inputs=new LinkedHashMap<>();
        inputs.put(crude.blockID,new net.minecraft.src.ItemStack(crude,1).toCore());
        inputs.put(sands.blockID,new net.minecraft.src.ItemStack(sands,1).toCore());
        inputs.put(338,new net.minecraft.src.ItemStack(338,1,0).toCore());
        Class<?> te=Class.forName("TileEntityDistil",true,owner.classLoader);
        var ctor=te.getDeclaredConstructor();ctor.setAccessible(true);Object tile=ctor.newInstance();
        Method burn=te.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
        List<ItemStack> candidates=new ArrayList<>();
        for(int id:new int[]{263,280,5,6,327})candidates.add(new net.minecraft.src.ItemStack(id,1,0).toCore());
        candidates.add(new net.minecraft.src.ItemStack(263,1,1).toCore());
        candidates.add(new net.minecraft.src.ItemStack(17,1,0).toCore());
        candidates.add(new net.minecraft.src.ItemStack(diesel,1).toCore());
        candidates.add(inputs.get(crude.blockID));candidates.add(inputs.get(sands.blockID));
        List<Fuel> fuels=new ArrayList<>();
        for(ItemStack item:candidates)if(item!=null)try{
            var source=net.minecraft.src.ItemStack.of(item.copy());
            if(source==null||!matches(item,source.toCore()))continue;
            int ticks=((Number)burn.invoke(tile,source)).intValue();
            if(ticks<=0||fuels.stream().anyMatch(f->matches(f.stack,item)))continue;
            ItemStack remainder=null;
            if(source.getItem()!=null&&source.getItem().hasContainerItem()){
                var container=source.getItem().getContainerItem();
                if(container==null)continue;
                remainder=new net.minecraft.src.ItemStack(container,1,0).toCore();
                if(remainder==null)continue;
            }
            fuels.add(new Fuel(item.copy(),ticks,remainder));
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        List<Recipe> rows=new ArrayList<>();
        for(var e:inputs.entrySet()){
            Object out=map.get(e.getKey());
            if(e.getValue()==null||!(out instanceof net.minecraft.src.ItemStack legacy))continue;
            ItemStack real=legacy.toCore();
            if(real==null||real.stackSize<=0)continue;
            rows.add(new Recipe(e.getValue().copy(),real.copy(),List.copyOf(fuels)));
        }
        ItemStack catalyst=new net.minecraft.src.ItemStack(tower,1).toCore();
        if(catalyst==null||rows.isEmpty()||fuels.isEmpty())return null;
        return new Source("train","distillation","Distillation tower",catalyst,200,List.copyOf(rows));
        } finally {BridgeRuntime.popOwner();}
    }





    private static List<Recipe> integerRegistryRows(Map<?,?> map,Object instance,Method query,
                                                     List<Fuel> fuels,java.util.function.ToIntFunction<ItemStack> lookup)throws ReflectiveOperationException{
        List<Recipe> result=new ArrayList<>();
        for(int key:map.keySet().stream().filter(Integer.class::isInstance).map(Integer.class::cast).sorted().toList()){
            ItemStack input=new net.minecraft.src.ItemStack(key,1,0).toCore();
            if(input==null||input.getItem()==null||lookup.applyAsInt(input)!=key)continue;
            Object value=query.invoke(instance,key);
            if(!(value instanceof net.minecraft.src.ItemStack recipe))continue;
            ItemStack out=recipe.toCore();if(out==null||out.getItem()==null||out.stackSize<=0)continue;
            List<ItemStack> alternatives=new ArrayList<>();alternatives.add(input.copy());
            int family=LegacyVanillaVariants.itemFamily(input.getItem());
            int oreFamily=stockOreId(input);
            for(ItemStack candidate:MenuInventoryCreative.creativeContents){
                if(candidate==null||candidate.getItem()==null||candidate.stackSize<=0)continue;
                if(candidate.getItem()!=input.getItem()&&(family<0||LegacyVanillaVariants.itemFamily(candidate.getItem())!=family)
                        &&(oreFamily<0||(stockOreId(candidate)!=oreFamily&&LegacyRecipeInputs.stockRawOreId(candidate.getItem())!=oreFamily)))continue;
                ItemStack copy=candidate.copy();copy.stackSize=1;
                if(alternatives.stream().anyMatch(x->matches(x,copy)))continue;
                int actual=lookup.applyAsInt(copy);if(actual!=key)continue;
                if(!(query.invoke(instance,actual) instanceof net.minecraft.src.ItemStack accepted))continue;
                ItemStack real=accepted.toCore();
                if(real!=null&&real.stackSize==out.stackSize&&matches(real,out))alternatives.add(copy);
            }
            result.add(new Recipe(List.copyOf(alternatives),out.copy(),fuels));
        }
        return List.copyOf(result);
    }

    private static int originalItemId(ItemStack nativeStack){
        try{
            var legacy=net.minecraft.src.ItemStack.of(nativeStack);
            var item=legacy==null?null:legacy.getItem();
            return item==null?-1:item.shiftedIndex;
        }catch(RuntimeException|LinkageError ex){return -1;}
    }




    private static List<Fuel> registeredFuels(String owner,Object tile,Method evaluator){
        List<ItemStack> candidates=new ArrayList<>();
        for(ItemStack stack:MenuInventoryCreative.creativeContents){
            if(stack==null||stack.getItem()==null||stack.stackSize<=0)continue;
            Item item=stack.getItem();
            if(item.namespaceID==null)continue;
            String namespace=item.namespaceID.namespace();
            if("minecraft".equals(namespace)||owner.equals(namespace)&&owner.equals(LegacyContentRegistry.ownerOfItem(item)))candidates.add(stack);
        }
        for(var item:LegacyContentRegistry.items())
            if(item.registered&&owner.equals(item.modId)&&item.btaItem instanceof Item nativeItem)candidates.add(new ItemStack(nativeItem,1,0));
        for(var block:LegacyContentRegistry.blocks())
            if(block.registered&&owner.equals(block.modId)&&block.btaBlock instanceof Block<?> nativeBlock&&nativeBlock.asItem()!=null)candidates.add(new ItemStack(nativeBlock,1,0));
        List<Fuel> result=new ArrayList<>();
        for(ItemStack candidate:candidates)try{
            if(candidate==null||candidate.getItem()==null||candidate.getItem().namespaceID==null||originalItemId(candidate)<0)continue;
            ItemStack input=candidate.copy();input.stackSize=1;
            if(result.stream().anyMatch(f->matches(f.stack(),input)))continue;
            int ticks=((Number)evaluator.invoke(tile,net.minecraft.src.ItemStack.of(input))).intValue();
            if(ticks>0)result.add(new Fuel(input,ticks));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        result.sort(Comparator.comparing((Fuel f)->f.stack().getItem().namespaceID.toString()).thenComparingInt(f->f.stack().getMetadata()));
        return List.copyOf(result);
    }

    private static Source plasmificator()throws Exception{
        var owner=BridgeRuntime.ownerOfClass("mod_PlasmaCraft");
        if(owner==null||!owner.active()||!"plasmacraft".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> mod=Class.forName("mod_PlasmaCraft",true,owner.classLoader);


            Class<?> registry=Class.forName("SMPlasmaRecipes",true,owner.classLoader);
            Object instance=registry.getMethod("getInstance").invoke(null);
            var table=registry.getDeclaredField("recipeDictionary");table.setAccessible(true);
            if(!(table.get(instance) instanceof Map<?,?> map))return null;
            Method query=registry.getMethod("getPlasmaRecipe",int.class);
            Class<?> tileType=Class.forName("SMTileEntityPlasmaBench",true,owner.classLoader);
            var ctor=tileType.getDeclaredConstructor();ctor.setAccessible(true);Object tile=ctor.newInstance();
            Method burn=tileType.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
            List<Fuel> fuels=registeredFuels(owner.id,tile,burn);
            if(fuels.isEmpty())return null;
            var block=(net.minecraft.src.Block)mod.getField("plasmificatorIdle").get(null);
            ItemStack workstation=new net.minecraft.src.ItemStack(block,1,0).toCore();
            List<Recipe> recipes=integerRegistryRows(map,instance,query,fuels,LegacyMachineRecipes::originalItemId);
            if(workstation==null||recipes.isEmpty())return null;
            if(recipes.size()!=map.size())Logger.warn("[machine-recipes] Plasmificator resolved "+recipes.size()+"/"+map.size()+" original entries");


            return new Source(owner.id,"plasmificator","Plasmificator",workstation,200,recipes);
        }finally{BridgeRuntime.popOwner();}
    }





    private static void oresFurnace(List<Source> all,String kind,int ticks){
        var owner=BridgeRuntime.ownerOfClass("mod_Ores");
        if(owner==null||!owner.active()||!"ores".equals(owner.id))return;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> mod=Class.forName("mod_Ores",true,owner.classLoader);
            Class<?> registry=Class.forName(kind+"FurnaceRecipes",true,owner.classLoader);
            Object instance=registry.getMethod("smelting").invoke(null);
            if(!(registry.getMethod("getSmeltingList").invoke(instance) instanceof Map<?,?> map))return;
            Method query=registry.getMethod("getSmeltingResult",int.class);
            Class<?> tileType=Class.forName("TileEntity"+kind+"Furnace",true,owner.classLoader);
            var ctor=tileType.getDeclaredConstructor();ctor.setAccessible(true);Object tile=ctor.newInstance();
            Method burn=tileType.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
            List<Fuel> fuels=registeredFuels(owner.id,tile,burn);if(fuels.isEmpty())return;
            var block=(net.minecraft.src.Block)mod.getField(kind+"Furnace").get(null);
            ItemStack workstation=new net.minecraft.src.ItemStack(block,1,0).toCore();
            List<Recipe> recipes=integerRegistryRows(map,instance,query,fuels,stack->verifiedFurnaceKey(stack,tile,kind.equals("Wooden")));
            if(kind.equals("Wooden")){
                List<Recipe> four=new ArrayList<>();
                String note="The four input slots each consume one item. The matching pattern shown is verified; the original extra slots do not check the type of non-container items.";
                for(Recipe row:recipes){
                    List<ItemStack> verified=row.inputs().stream().filter(LegacyMachineRecipes::nonContainerInput).map(ItemStack::copy).toList();
                    if(verified.isEmpty())continue;
                    four.add(new Recipe(row.inputs(),row.result(),row.fuels(),List.of(verified,verified,verified),note));
                }
                recipes=List.copyOf(four);
            }
            if(workstation==null||recipes.isEmpty())return;
            if(recipes.size()!=map.size())Logger.warn("[machine-recipes] "+kind+" Furnace resolved "+recipes.size()+"/"+map.size()+" original entries");
            all.add(new Source(owner.id,kind.toLowerCase(Locale.ROOT)+"_furnace",kind+" Furnace",workstation,ticks,recipes));
        }catch(Exception|LinkageError ex){Logger.warn("[machine-recipes] "+kind+" Furnace unavailable: "+ex);}
        finally{BridgeRuntime.popOwner();}
    }





    private static int verifiedFurnaceKey(ItemStack input,Object tile,boolean wooden){
        int actual=originalItemId(input),raw=LegacyRecipeInputs.stockRawOreId(input.getItem());
        if(raw<0||raw==actual)return actual;
        try{
            Method set=tile.getClass().getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
            Method can=tile.getClass().getDeclaredMethod("canSmelt");can.setAccessible(true);
            try{
                set.invoke(tile,0,net.minecraft.src.ItemStack.of(input.copy()));
                if(wooden)for(int slot:new int[]{3,4,5})set.invoke(tile,slot,net.minecraft.src.ItemStack.of(input.copy()));
                return Boolean.TRUE.equals(can.invoke(tile))?raw:actual;
            }finally{
                set.invoke(tile,0,(Object)null);
                if(wooden)for(int slot:new int[]{3,4,5})set.invoke(tile,slot,(Object)null);
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return actual;}
    }

    private static boolean nonContainerInput(ItemStack input){
        try{return !LegacyRecipeInputs.hasContainerItem(net.minecraft.src.ItemStack.of(input));}
        catch(RuntimeException|LinkageError ex){return false;}
    }



    static List<String> fuelDescriptions(List<Fuel> fuels){
        List<String> tips=new ArrayList<>();tips.add("Fuel (alternatives)");
        if(fuels.size()<=8){
            for(Fuel f:fuels)tips.add(f.stack().getDisplayName()+": "+f.ticks()+" burn ticks");
        }else{
            Map<Integer,List<Fuel>> groups=new TreeMap<>();
            for(Fuel f:fuels)groups.computeIfAbsent(f.ticks(),k->new ArrayList<>()).add(f);
            for(var e:groups.entrySet()){
                var group=e.getValue();
                tips.add(e.getKey()+" burn ticks — "+group.size()+" verified option"+(group.size()==1?"":"s")+", e.g. "+group.get(0).stack().getDisplayName());
            }
        }
        return List.copyOf(tips);
    }

    private static int stockOreId(ItemStack stack){
        return stack.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> item?VanillaBlocks.stockOreId(item.getBlock()):-1;
    }

    static boolean matches(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());}
}
