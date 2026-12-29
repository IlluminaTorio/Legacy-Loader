package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyStationBuildcraftAssembly;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyCreativeVisibility;
import com.legacybridge.LegacyIC2BlastAlloyCompat;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryBlastFurnace;
import java.util.function.Predicate;
import com.legacybridge.client.LegacyMachineRecipes.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import java.util.function.Consumer;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;

public final class LegacyEmiAdapter implements LanguageAdapter {
    private static final String API="dev.emi.emi.api.";
    @Override public <T> T create(ModContainer mod,String value,Class<T> type)throws LanguageAdapterException {
        if(!LegacyEmiAdapter.class.getName().equals(value))throw new LanguageAdapterException(value);
        try{
            ClassLoader loader=LegacyEmiAdapter.class.getClassLoader();
            Class<?> plugin=Class.forName(API+"EmiPlugin",false,loader);
            return type.cast(Proxy.newProxyInstance(loader,new Class<?>[]{plugin},new Plugin(loader)));
        }catch(ReflectiveOperationException|LinkageError|IllegalArgumentException ex){
            throw new LanguageAdapterException("Legacy Loader EMI adapter unavailable",ex);
        }
    }


    public static void registerTranslationKeys(){
        LegacyMachineRecipes.markReady();
        categoryTranslation("forestry","carpenter","Carpenter (Bronze Assembly)");
        categoryTranslation("forestry","assembly_kit","Assembly Kit (Right-click)");
        categoryTranslation("buildcraft","station_assembly_table","BuildCraft Assembly Table (Laser)");
        categoryTranslation("buildcraft","station_engine_fuel","BuildCraft Engine Fuel");
        categoryTranslation("buildcraft","station_engine_coolant","BuildCraft Engine Coolant");
        categoryTranslation("buildcraft","station_refinery","BuildCraft Refinery (Fluids)");
        categoryTranslation("buildcraft","station_integration_table","BuildCraft Integration Table (Gate Examples)");
        categoryTranslation("train","distillation","Distillation tower");
        categoryTranslation("ic2","iron_furnace","Iron Furnace");
        categoryTranslation("ic2","electric_furnace","Electric Furnace");
        categoryTranslation("ic2","induction_furnace","Induction Furnace");
        categoryTranslation("ic2","macerator","Macerator");
        categoryTranslation("ic2","extractor","Extractor");
        categoryTranslation("ic2","compressor","Compressor");
        categoryTranslation("ic2","canner_food","Canning Machine (Food)");
        categoryTranslation("ic2","canner_fuel","Canning Machine (Fuel)");
        categoryTranslation("xiecooking","campfire","Campfire");
        categoryTranslation("xiecooking","bonfire","Bonfire");
        categoryTranslation("xiecooking","stove","Stove");
        categoryTranslation("ic2","electrolyzer","Electrolyzer");
        categoryTranslation("nether","netherrack_furnace","Netherrack Furnace");
        categoryTranslation("2by2","smelting_pack","Smelt Pack");
        categoryTranslation("2by2","grill","Grill (Single-use)");
        categoryTranslation("alchemy","station","Alchemy Station");
        categoryTranslation("plasticcraft","microwave","Microwave");
        categoryTranslation("plasticcraft","extracting_furnace","Extracting Furnace");
        categoryTranslation("ic2_advmachine","rotary_macerator","Rotary Macerator");
        categoryTranslation("ic2_advmachine","singularity_compressor","Singularity Compressor");
        categoryTranslation("advancedmachines","rotary_macerator","Rotary Macerator");
        categoryTranslation("advancedmachines","singularity_compressor","Singularity Compressor");
        categoryTranslation("advancedmachines","centrifuge_extractor","Centrifuge Extractor");
        categoryTranslation("ic2","mass_fabricator","Mass Fabricator");
        categoryTranslation("ic2","recycler","Recycler");
        categoryTranslation("kaevator_upstairs","ceiling_saw","Ceiling Saw (In-world use)");
        categoryTranslation("apothecarium","cauldron_t1","Novice Alchemist Cauldron");
        categoryTranslation("apothecarium","cauldron_t2","Adept Alchemist Cauldron");
        categoryTranslation("apothecarium","cauldron_t3","Master Alchemist Cauldron");
        categoryTranslation("plasmacraft","plasmificator","Plasmificator");
        categoryTranslation("ores","bronze_furnace","Bronze Furnace");
        categoryTranslation("ores","wooden_furnace","Wooden Furnace");
        categoryTranslation("trivia","enchanter","Enchanter");
        categoryTranslation("trivia","freezer","Freezer");
        categoryTranslation("trivia","incubator","Moa Incubator");
        categoryTranslation("aether","enchanter","Enchanter");
        categoryTranslation("aether","freezer","Freezer");
        for(String kind:List.of("macerator","compressor","extractor","wiremill","cannery","furnace","blasting")){
            String title=kind.equals("blasting")?"Furnace (Blasting)":Character.toUpperCase(kind.charAt(0))+kind.substring(1);
            categoryTranslation("industry",kind,"Industry "+title);
            if(!kind.equals("cannery"))categoryTranslation("industry","advanced_"+kind,"Industry Advanced "+title);
        }
        categoryTranslation("deep","freezer","DEEP Freezer");
        categoryTranslation("deep","brick_oven","Brick Oven");
        categoryTranslation("beer","aging_barrel","Aging Barrel");
        categoryTranslation("beer","beer_tap","Beer Tap");
        categoryTranslation("washingmachine","washing_machine","Washing Machine");
        categoryTranslation("wildcraft","bottler","Bottler");
        categoryTranslation("wildcraft","tool_upgrader","Tool Upgrading Machine");
        categoryTranslation("ee","glowstone_aggregator","Glowstone Aggregator");
        categoryTranslation("ee","obsidian_aggregator","Obsidian Aggregator");
        categoryTranslation("ee","dark_matter_locus","Dark Matter Locus");
        categoryTranslation("ee","alchemical_chest","Alchemical Chest (Density Gem)");
        categoryTranslation("ee","dark_matter_furnace","Dark Matter Furnace");
        categoryTranslation("fcbetterthanwolves","anvil","Anvil");
        categoryTranslation("fcbetterthanwolves","cauldron","Cauldron");
        categoryTranslation("fcbetterthanwolves","stoked_cauldron","Stoked Cauldron");
        categoryTranslation("fcbetterthanwolves","millstone","Millstone");
        categoryTranslation("fcbetterthanwolves","crucible","Crucible");
        categoryTranslation("fcbetterthanwolves","saw","Mechanical Saw");
        categoryTranslation("fcbetterthanwolves","turntable","Turntable Shaping");
        categoryTranslation("fcbetterthanwolves","kiln","Pottery Kiln");
        categoryTranslation("minefactory","rancher","Rancher (Live Creatures)");
        categoryTranslation("minefactory","fisher","Fisher (Water / Ice)");
        categoryTranslation("fossil","worktable","Archaeology Worktable");
        categoryTranslation("fossil","analyzer","Archaeology Analyzer");
        categoryTranslation("fossil","cultivate","Cultivate Vat");
        categoryTranslation("beekeeping","comb_presser","Comb Presser");
        categoryTranslation("beekeeping","beehive","Beehive");
        categoryTranslation("beekeeping","incubator","Bee Incubator");
        categoryTranslation("buildcraftbuilders","filler","Filler Patterns (Reusable)");
    }

    private static void categoryTranslation(String owner,String id,String name){
        LegacyContentRegistry.putTranslation("emi.category.legacybridge.machine."+owner+"."+id,name);



        LegacyContentRegistry.putTranslation(name,name);
    }






    public static boolean needsNativeInventoryContext(){
        if(!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("emi"))return false;
        return StackWalker.getInstance().walk(frames->frames.anyMatch(f->f.getClassName().equals("dev.emi.emi.api.EmiApi")
                &&(f.getMethodName().equals("setPages")||f.getMethodName().equals("viewRecipeTree"))));
    }




    public static boolean legacyInventoryKey(int key,ItemStack hovered){
        if(!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("emi"))return false;
        try{
            ClassLoader loader=LegacyEmiAdapter.class.getClassLoader();
            Class<?> manager=Class.forName("dev.emi.emi.screen.EmiScreenManager",false,loader);
            if(Boolean.TRUE.equals(manager.getMethod("isDisabled").invoke(null)))return false;
            Class<?> util=Class.forName("net.minecraft.client.util.InputUtil",false,loader);
            int glfw=(Integer)util.getMethod("lwjglToGlfw",int.class).invoke(null,key);
            Class<?> api=Class.forName("dev.emi.emi.api.EmiApi",false,loader);
            Class<?> input=Class.forName("dev.emi.emi.input.EmiInput",false,loader);
            if(glfw==org.lwjgl.glfw.GLFW.GLFW_KEY_Y&&Boolean.TRUE.equals(input.getMethod("isControlDown").invoke(null))){
                api.getMethod("displayAllRecipes").invoke(null);return net.minecraft.client.Minecraft.getMinecraft().currentScreen.getClass().getName().equals("dev.emi.emi.screen.RecipeScreen");
            }
            if(hovered==null||hovered.getItem()==null||hovered.stackSize<=0)return false;
            Class<?> config=Class.forName("dev.emi.emi.config.EmiConfig",false,loader);
            Class<?> ingredient=Class.forName("dev.emi.emi.api.stack.EmiIngredient",false,loader),stack=Class.forName("dev.emi.emi.api.stack.EmiStack",false,loader);
            Object shown=stack.getMethod("of",ItemStack.class).invoke(null,hovered.copy());
            for(String[] pair:new String[][]{{"viewRecipes","displayRecipes"},{"viewUses","displayUses"}}){
                Object bind=config.getField(pair[0]).get(null);
                if(Boolean.TRUE.equals(bind.getClass().getMethod("matchesKey",int.class,int.class).invoke(bind,glfw,0))){
                    api.getMethod(pair[1],ingredient).invoke(null,shown);
                    var screen=net.minecraft.client.Minecraft.getMinecraft().currentScreen;
                    return screen!=null&&screen.getClass().getName().equals("dev.emi.emi.screen.RecipeScreen");
                }
            }
        }catch(ReflectiveOperationException|LinkageError|RuntimeException unavailable){}
        return false;
    }

    private static class Api {
        final ClassLoader loader;
        Api(ClassLoader loader){this.loader=loader;}
        Class<?> cls(String name)throws ClassNotFoundException{return Class.forName(API+name,false,loader);}
        Object call(Class<?> type,Object instance,String name,Class<?>[] args,Object... values)throws ReflectiveOperationException{
            Method method=type.getMethod(name,args);return method.invoke(instance,values);
        }
        Class<?> idType()throws ClassNotFoundException{return Class.forName("net.minecraft.util.Identifier",false,loader);}
        Object identifier(String path)throws ReflectiveOperationException{return idType().getConstructor(String.class,String.class).newInstance("legacybridge",path);}
        Object stack(ItemStack item)throws ReflectiveOperationException{
            Class<?> type=cls("stack.EmiStack");
            Object stack=call(type,null,"of",new Class<?>[]{ItemStack.class},item.copy());
            if(item.getData()!=null&&item.getData().getValue()!=null&&!item.getData().getValue().isEmpty()){
                Class<?> comparison=cls("stack.Comparison");
                Object compare=call(comparison,null,"compareNbt",new Class<?>[0]);
                call(type,stack,"comparison",new Class<?>[]{comparison},compare);
            }
            return stack;
        }
        Object fallback(Object proxy,Method method,Object[] args)throws Throwable {
            return switch(method.getName()){
                case "equals"->proxy==args[0];
                case "hashCode"->System.identityHashCode(proxy);
                case "toString"->"Legacy Loader machine recipes";
                default->{if(method.isDefault())yield InvocationHandler.invokeDefault(proxy,method,args==null?new Object[0]:args);throw new UnsupportedOperationException(method.toString());}
            };
        }
    }

    private static final class Plugin extends Api implements InvocationHandler {
        Plugin(ClassLoader loader){super(loader);}
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            if(!"register".equals(method.getName()))return fallback(proxy,method,args);
            Object registry=args[0];
            Class<?> r=cls("EmiRegistry"),categoryType=cls("recipe.EmiRecipeCategory"),ingredientType=cls("stack.EmiIngredient"),recipeType=cls("recipe.EmiRecipe");
            List<Source> sources=LegacyMachineRecipes.emiSnapshot();
            List<BrewTier> brewing=LegacyMachineRecipes.apothecarium();
            BurningFurnace nether=LegacyMachineRecipes.netherFurnace(),pack=LegacyMachineRecipes.smeltingPack();
            try{registerForestryAssembly(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Forestry Assembly unavailable: "+ex);}
            try{registerStationBuildcraftAssembly(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Station BuildCraft Assembly unavailable: "+ex);}
            try{registerStationBuildcraftRefinery(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Station BuildCraft Refinery unavailable: "+ex);}
            try{registerStationBuildcraftIntegration(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Station BuildCraft Integration unavailable: "+ex);}
            try{registerStationBuildcraftEngineFluids(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Station BuildCraft engine fluid information unavailable: "+ex);}
            try{registerBeePresser(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Bee Comb Presser unavailable: "+ex);}
            try{registerFossilRandom(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Fossils Analyzer/Cultivate unavailable: "+ex);}
            try{registerBeehive(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Beehive unavailable: "+ex);}
            try{registerBtwWorldMachine(registry,r,recipeType,categoryType,ingredientType,LegacyBtwMachineRecipes.kiln(),"kiln");}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] BTW kiln unavailable: "+ex);}
            try{registerBtwWorldMachine(registry,r,recipeType,categoryType,ingredientType,LegacyBtwMachineRecipes.turntable(),"turntable");}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] BTW Turntable unavailable: "+ex);}
            try{registerBtwSaw(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] BTW Saw unavailable: "+ex);}
            try{registerAetherIncubator(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Aether Incubator unavailable: "+ex);}
            try{registerMineFactoryRancher(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] MineFactory Rancher unavailable: "+ex);}
            try{registerMineFactoryFisher(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] MineFactory Fisher unavailable: "+ex);}
            try{registerAlchemyChest(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Alchemical Chest unavailable: "+ex);}
            try{registerBtwPrivate(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] BTW private recipe tables unavailable: "+ex);}
            try{registerApothecarium(registry,r,recipeType,categoryType,ingredientType,brewing);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Apothecarium documented brews unavailable: "+ex);}
            try{registerCeilingSaw(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Ceiling Saw unavailable: "+ex);}
            try{registerPaintedMetadataComparisons(registry,r,recipeType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] painted item comparisons unavailable: "+ex);}
            try{registerRecyclerDeferred(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Recycler unavailable: "+ex);}
            try{registerBurningFurnace(registry,r,recipeType,categoryType,ingredientType,nether);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Netherrack Furnace unavailable: "+ex);}
            try{registerBurningFurnace(registry,r,recipeType,categoryType,ingredientType,pack);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Smelting Pack unavailable: "+ex);}
            try{registerGrill(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] E22 Grill unavailable: "+ex);}
            try{registerAlchemyStation(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Alchemy Station unavailable: "+ex);}
            try{registerPlasticMicrowave(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] PlasticCraft Microwave unavailable: "+ex);}
            try{registerPlasticExtractor(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] PlasticCraft extractor unavailable: "+ex);}
            try{registerAdvancedMachines(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Advanced Machines unavailable: "+ex);}
            try{registerFillerPatterns(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Filler patterns unavailable: "+ex);}
            try{registerMassFabricator(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Mass Fabricator unavailable: "+ex);}
            try{registerIC2BlastAmounts(registry,r,recipeType,categoryType,ingredientType);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] IC2 blast quantities unavailable: "+ex);}
            try{registerBucketFuelComparisons(registry,r,sources,brewing,nether,pack);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] bucket state comparisons unavailable: "+ex);}
            try{registerElectrolyzerStorageComparisons(registry,r,sources);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] IC2 storage comparisons unavailable: "+ex);}
            try{registerXieBatterComparisons(registry,r,sources);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Xie batter quality comparisons unavailable: "+ex);}
            try{registerCannerFuelComparisons(registry,r,sources);}
            catch(Exception|LinkageError ex){Logger.warn("[machine-emi] IC2 fuel-can quality comparisons unavailable: "+ex);}
            for(Source source:sources)try{
                Object id=identifier("machine/"+source.owner()+"/"+source.id());
                Object workstation=stack(source.tower());
                Object category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(id,workstation);
                List<Object> recipes=new ArrayList<>();
                for(Recipe row:source.recipes()){
                    Object recipeId=identifier("machine/"+source.owner()+"/"+source.id()+"/"+row.key());
                    List<Object> inputs=new ArrayList<>();
                    for(List<ItemStack> group:row.consumedInputs()){
                        List<Object> alternatives=new ArrayList<>();
                        for(ItemStack entry:group){
                            Object ingredient=stack(entry);
                            if(row.remainder()!=null&&inputs.isEmpty())call(cls("stack.EmiStack"),ingredient,"setRemainder",new Class<?>[]{cls("stack.EmiStack")},stack(row.remainder()));
                            alternatives.add(ingredient);
                        }
                        inputs.add(call(ingredientType,null,"of",new Class<?>[]{List.class},alternatives));
                    }
                    Object output=stack(row.result());
                    Object bonus=null;
                    if("ee".equals(source.owner())&&"dark_matter_furnace".equals(source.id())&&LegacyMachineRecipes.eeFurnaceHasBonus(row)){
                        ItemStack extra=row.result().copy();extra.stackSize=1;bonus=stack(extra);
                        call(cls("stack.EmiStack"),bonus,"setChance",new Class<?>[]{float.class},1f/3f);
                    }
                    Object fuel=null;
                    if(!row.fuels().isEmpty()){
                        List<Object> fuels=new ArrayList<>();
                        for(Fuel f:row.fuels()){
                            Object option=stack(f.stack());
                            if(f.remainder()!=null)call(cls("stack.EmiStack"),option,"setRemainder",new Class<?>[]{cls("stack.EmiStack")},stack(f.remainder()));
                            fuels.add(option);
                        }
                        fuel=call(ingredientType,null,"of",new Class<?>[]{List.class},fuels);
                    }
                    Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new Display(loader,category,recipeId,List.copyOf(inputs),output,fuel,row.fuels(),row.ticks(source.ticks()),row.note(),source.passive(),"ic2".equals(source.owner())&&"electrolyzer".equals(source.id()),"ee".equals(source.owner())&&"glowstone_aggregator".equals(source.id()),"ee".equals(source.owner())&&"obsidian_aggregator".equals(source.id()),"ee".equals(source.owner())&&"dark_matter_locus".equals(source.id()),"fcbetterthanwolves".equals(source.owner())&&"crucible".equals(source.id()),row.reusableCatalyst()==null?null:stack(row.reusableCatalyst()),bonus));
                    recipes.add(recipe);
                }
                call(r,registry,"addCategory",new Class<?>[]{categoryType},category);
                call(r,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,workstation);
                for(Object recipe:recipes)call(r,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
                Logger.info("[machine-emi] registered "+recipes.size()+" "+source.name()+" recipes");
            }catch(Exception|LinkageError ex){Logger.warn("[machine-emi] "+source.name()+" unavailable: "+ex);}
            return null;
        }

















        private void registerPaintedMetadataComparisons(Object registry,Class<?> rt,Class<?> recipeType,Class<?> ingredientType)throws ReflectiveOperationException{
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack"),defaults=Class.forName("dev.emi.emi.registry.EmiComparisonDefaults",false,loader);
            Method getNative=stackType.getMethod("getItemStack"),getKey=stackType.getMethod("getKey"),defaultFor=defaults.getMethod("get",Object.class);
            Object ordinary=comparisonType.getField("DEFAULT_COMPARISON").get(null);
            Function<Object,Object> metadata=emi->{try{Object s=getNative.invoke(emi);return s instanceof ItemStack st?st.getMetadata():null;}catch(ReflectiveOperationException|RuntimeException ex){return null;}};
            Object compare=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},metadata);
            Map<Item,List<ItemStack>> byKind=new IdentityHashMap<>();
            Object raw=Class.forName("dev.emi.emi.registry.EmiStackList",false,loader).getField("stacks").get(null);
            List<ItemStack> visible=new ArrayList<>(MenuInventoryCreative.creativeContents);
            if(raw instanceof List<?> index)for(Object candidate:index)if(stackType.isInstance(candidate)&&getNative.invoke(candidate) instanceof ItemStack st&&!LegacyCreativeVisibility.hiddenEmiStack(candidate))visible.add(st);
            for(ItemStack item:visible){if(item==null||item.getItem()==null||item.stackSize<1)continue;String ns=item.getItem().namespaceID.toString();if(!(ns.startsWith("minecraft:")&&ns.endsWith("_painted"))&&!(ns.contains(":block/") && LegacyContentRegistry.ownerOfItem(item.getItem())!=null))continue;
                if(LegacyCreativeVisibility.hiddenEmiStack(stack(item)))continue;
                List<ItemStack> list=byKind.computeIfAbsent(item.getItem(),k->new ArrayList<>());ItemStack copy=item.copy();copy.stackSize=1;if(list.stream().noneMatch(i->LegacyMachineRecipes.matches(i,copy)))list.add(copy);}
            var recipesField=Class.forName("dev.emi.emi.registry.EmiRecipes",false,loader).getDeclaredField("recipes");recipesField.setAccessible(true);
            Object found=recipesField.get(null);if(!(found instanceof List<?> recipes))return;
            Class<?> fuelType=Class.forName("dev.emi.emi.recipe.EmiFuelRecipe",false,loader);Field inputField=fuelType.getDeclaredField("stack"),timeField=fuelType.getDeclaredField("time");inputField.setAccessible(true);timeField.setAccessible(true);
            int registered=0,fixedFuels=0,restored=0;
            for(var entry:byKind.entrySet()){
                Item kind=entry.getKey();List<ItemStack> variants=entry.getValue();if(variants.size()<2)continue;

                Set<Object> keys=new HashSet<>();List<Object> observed=new ArrayList<>();for(ItemStack in:variants){Object probe=stack(in),key=getKey.invoke(probe);if(defaultFor.invoke(null,key)==ordinary){keys.add(key);observed.add(probe);}}
                if(keys.isEmpty())continue;
                boolean inconsistent=false;Method isEqual=stackType.getMethod("isEqual",stackType,comparisonType);
                for(int a=0;a<observed.size()&&!inconsistent;a++)for(int b=a+1;b<observed.size();b++){
                    Object x=observed.get(a),y=observed.get(b);Object kx=getKey.invoke(x),ky=getKey.invoke(y);
                    if(kx!=null&&ky!=null&&kx.hashCode()!=ky.hashCode()&&Boolean.TRUE.equals(isEqual.invoke(x,y,ordinary))){inconsistent=true;break;}}
                if(!inconsistent)continue;
                for(Object key:keys){call(rt,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,compare);registered++;}
                for(Object recipe:List.copyOf(recipes))if(fuelType.isInstance(recipe)){
                    Object original=inputField.get(recipe);if(!(call(ingredientType,original,"getEmiStacks",new Class<?>[0]) instanceof List<?> inputs)||inputs.size()!=1)continue;
                    if(!(getNative.invoke(inputs.get(0)) instanceof ItemStack old)||old.getItem()!=kind)continue;
                    int time=timeField.getInt(recipe);if(time<=0||net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(old)!=time)continue;
                    List<Object> fuels=new ArrayList<>();for(ItemStack in:variants)if(net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(in)==time)fuels.add(stack(in));
                    if(fuels.size()>1){Object group=cls("stack.ListEmiIngredient").getConstructor(List.class,long.class).newInstance(List.copyOf(fuels),1L);inputField.set(recipe,group);fixedFuels++;}
                }
                if(raw instanceof List<?> index)for(ItemStack item:variants){Object emi=stack(item);if(LegacyCreativeVisibility.hiddenEmiStack(emi))continue;boolean present=false;for(Object candidate:index)if(stackType.isInstance(candidate)&&getNative.invoke(candidate) instanceof ItemStack st&&LegacyMachineRecipes.matches(st,item)){present=true;break;}if(!present){call(rt,registry,"addEmiStack",new Class<?>[]{stackType},emi);restored++;}}
            }
            Logger.info("[machine-emi] native/legacy visible block variant comparisons="+registered+", native fuel variants="+fixedFuels+", restored creative variants="+restored);
        }

        private void registerRecyclerDeferred(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            Consumer<Consumer<Object>> late=sink->{
                long start=System.nanoTime();
                try{
                    Class<?> stackType=cls("stack.EmiStack");Method physical=stackType.getMethod("getItemStack");
                    var index=Class.forName("dev.emi.emi.registry.EmiStackList",false,loader).getField("filteredStacks").get(null);
                    if(!(index instanceof List<?> visible))return;
                    List<ItemStack> alternatives=new ArrayList<>();
                    for(Object entry:visible)try{
                        if(!stackType.isInstance(entry)||LegacyCreativeVisibility.hiddenEmiStack(entry))continue;
                        Object value=physical.invoke(entry);
                        if(value instanceof ItemStack item&&item.getItem()!=null&&item.stackSize>0){ItemStack copy=item.copy();copy.stackSize=1;alternatives.add(copy);}
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                    Recycler data=LegacyMachineRecipes.recycler(alternatives);if(data==null)return;
                    List<Object> stacks=new ArrayList<>();for(ItemStack input:data.alternatives())stacks.add(stack(input));
                    Object group=cls("stack.ListEmiIngredient").getConstructor(List.class,long.class).newInstance(List.copyOf(stacks),1L);
                    Object output=stack(data.scrap());call(stackType,output,"setChance",new Class<?>[]{float.class},1f/data.chanceDivisor());
                    Object workstation=stack(data.workstation()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/ic2/recycler"),workstation);
                    Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new RecyclerDisplay(loader,category,identifier("machine/ic2/recycler/scrap_chance"),group,output,data.ticks(),data.euPerTick(),data.chanceDivisor(),stacks.size()));
                    call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
                    call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,workstation);
                    sink.accept(recipe);
                    Logger.info("[machine-emi] registered Recycler one stochastic recipe, visible source-confirmed alternatives="+stacks.size()+" of "+visible.size()+"; "+((System.nanoTime()-start)/1000000)+" ms");
                }catch(Exception|LinkageError ex){Logger.warn("[machine-emi] Recycler deferred source unavailable: "+ex);}
            };
            call(registryType,registry,"addDeferredRecipes",new Class<?>[]{Consumer.class},late);
        }

        private void registerStationBuildcraftAssembly(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            var data=LegacyStationBuildcraftAssembly.snapshot(new ArrayList<>(MenuInventoryCreative.creativeContents));
            if(data==null)return;
            for(String rejected:data.rejected())Logger.warn("[machine-emi] Station BuildCraft Assembly omitted "+rejected);
            if(data.rows().isEmpty())return;
            String categoryPath="machine/buildcraft/station_assembly_table";
            Object station=stack(data.workstation()),laser=stack(data.laser());
            Object category=categoryType.getConstructor(idType(),cls("render.EmiRenderable"))
                    .newInstance(identifier(categoryPath),station);
            List<Object> rows=new ArrayList<>();
            for(var row:data.rows()){
                List<Object> inputs=new ArrayList<>();
                for(var group:row.inputs()){
                    int count=group.get(0).stackSize;
                    if(group.size()==1){inputs.add(stack(group.get(0)));continue;}



                    List<Object> alternatives=new ArrayList<>();
                    for(ItemStack item:group){ItemStack unit=item.copy();unit.stackSize=1;alternatives.add(stack(unit));}
                    inputs.add(cls("stack.ListEmiIngredient").getConstructor(List.class,long.class)
                            .newInstance(List.copyOf(alternatives),(long)count));
                }
                Object output=stack(row.output());
                Class<?> comparison=cls("stack.Comparison");


                call(cls("stack.EmiStack"),output,"comparison",new Class<?>[]{comparison},
                        call(comparison,null,"compareNbt",new Class<?>[0]));
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new StationBuildcraftAssemblyDisplay(loader,
                        category,identifier(categoryPath+"/"+row.path()),List.copyOf(inputs),output,laser,row.laserEnergy()));
                rows.add(recipe);
            }
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object recipe:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            Logger.info("[machine-emi] registered "+rows.size()+"/"+data.sourceRows()+" original Station BuildCraft Assembly Table recipes");
        }

        private void registerStationBuildcraftIntegration(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            var data=com.legacybridge.bridge.LegacyStationBuildcraftIntegration.snapshot(new ArrayList<>(MenuInventoryCreative.creativeContents));
            if(data==null)return;
            for(String rejected:data.rejected())Logger.warn("[machine-emi] Station BuildCraft Integration omitted "+rejected);
            if(data.rows().isEmpty()||!data.rejected().isEmpty()||data.rows().size()!=(long)data.sourceRows()*data.sourceRows()*data.gateVariants())return;
            String path="machine/buildcraft/station_integration_table";
            Object station=stack(data.workstation()),laser=stack(data.laser());
            Object category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            Class<?> stackType=cls("stack.EmiStack"),comparison=cls("stack.Comparison");Object exact=call(comparison,null,"compareNbt",new Class<?>[0]);
            List<Object> rows=new ArrayList<>();
            for(var row:data.rows()){
                Object gate=stack(row.gate()),out=stack(row.output());
                call(stackType,gate,"comparison",new Class<?>[]{comparison},exact);call(stackType,out,"comparison",new Class<?>[]{comparison},exact);
                List<Object> chips=new ArrayList<>();for(ItemStack item:row.chips()){var unit=item.copy();unit.stackSize=1;chips.add(stack(unit));}
                Object chip=chips.size()==1?chips.get(0):cls("stack.ListEmiIngredient").getConstructor(List.class,long.class).newInstance(List.copyOf(chips),1L);
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new StationBuildcraftIntegrationDisplay(loader,category,identifier(path+"/"+row.path()),gate,chip,out,laser,row.laserEnergy(),row.expansion(),row.priorExpansion(),row.gate(),row.output())));
            }
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object recipe:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            Logger.info("[machine-emi] registered "+rows.size()+" exact representative Integration examples across "+data.sourceRows()+" original source recipes / "+data.gateVariants()+" gate variants");
        }

        private void registerStationBuildcraftRefinery(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            var data=com.legacybridge.bridge.LegacyStationBuildcraftRefinery.snapshot();if(data==null)return;
            for(String rejected:data.rejected())Logger.warn("[machine-emi] Station BuildCraft Refinery omitted "+rejected);if(data.rows().isEmpty())return;
            String path="machine/buildcraft/station_refinery";Object station=stack(data.workstation()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            Class<?> fluidType=Class.forName("net.minecraft.fluid.Fluid",false,loader),stackType=cls("stack.EmiStack"),fluidStack=cls("stack.FluidEmiStack");
            int bucket=Class.forName("dev.emi.emi.config.FluidUnit",false,loader).getField("BUCKET").getInt(null);if(bucket<=0)throw new IllegalStateException("Invalid bEMI fluid unit");
            Set<String> indexed=new HashSet<>();List<Object> rows=new ArrayList<>();
            for(var row:data.rows()){
                List<Object> inputs=new ArrayList<>();for(var input:row.inputs())inputs.add(refineryFluid(registry,rt,fluidType,stackType,fluidStack,bucket,indexed,input));
                Object output=refineryFluid(registry,rt,fluidType,stackType,fluidStack,bucket,indexed,row.output());
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new StationBuildcraftRefineryDisplay(loader,category,identifier(path+"/"+row.path()),List.copyOf(inputs),output,row)));
            }
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);for(Object row:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},row);
            Logger.info("[machine-emi] registered "+rows.size()+"/"+data.sourceRows()+" genuine source Refinery fluid recipes");
        }
        private Object refineryFluid(Object registry,Class<?> rt,Class<?> fluidType,Class<?> stackType,Class<?> fluidStack,int bucket,Set<String> indexed,com.legacybridge.bridge.LegacyStationBuildcraftRefinery.Fluid source)throws ReflectiveOperationException{


            Object fluid=call(fluidType,null,"of",new Class<?>[]{net.minecraft.core.block.Block.class},source.still());
            if(call(fluidType,fluid,"getBlock",new Class<?>[0])!=source.still())throw new IllegalStateException("bEMI substituted original source fluid identity");
            long scaled=Math.multiplyExact((long)source.milliBuckets(),(long)bucket);
            if(scaled%1000L!=0)throw new IllegalStateException("Original mB amount not exactly representable in bEMI units");
            Object result=call(stackType,null,"of",new Class<?>[]{fluidType,long.class},fluid,scaled/1000L);
            if(!fluidStack.isInstance(result)||call(stackType,result,"getKey",new Class<?>[0])!=fluid)throw new IllegalStateException("No genuine bEMI fluid stack");
            if(indexed.add(source.sourceId()))call(rt,registry,"addEmiStack",new Class<?>[]{stackType},call(stackType,null,"of",new Class<?>[]{fluidType},fluid));
            return result;
        }

        private void registerStationBuildcraftEngineFluids(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            var data=com.legacybridge.bridge.LegacyStationBuildcraftEngineFluids.snapshot();if(data==null)return;
            for(String rejected:data.rejected())Logger.warn("[machine-emi] Station BuildCraft combustion engine fluid omitted "+rejected);
            if(data.fuels().size()!=2||data.coolants().size()!=1||data.sourceFuelCount()!=data.fuels().size()||data.sourceCoolantCount()!=data.coolants().size()||!data.rejected().isEmpty())return;
            String fuelPath="machine/buildcraft/station_engine_fuel",coolantPath="machine/buildcraft/station_engine_coolant";
            Object station=stack(data.workstation()),fuelCategory=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(fuelPath),station),
              coolantCategory=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(coolantPath),station);
            Class<?> fluidType=Class.forName("net.minecraft.fluid.Fluid",false,loader),stackType=cls("stack.EmiStack"),fluidStack=cls("stack.FluidEmiStack");
            int bucket=Class.forName("dev.emi.emi.config.FluidUnit",false,loader).getField("BUCKET").getInt(null);if(bucket<=0||bucket%1000!=0)throw new IllegalStateException("Actual source mB cannot be exactly represented in bEMI");
            List<Object> rows=new ArrayList<>();
            for(var fuel:data.fuels()){
                Object in=engineInfoFluid(registry,rt,fluidType,stackType,fluidStack,bucket,fuel.fluid());
                String id=fuelPath+"/"+fuel.fluid().sourceId().replace(':','/');
                var lines=List.of("Fuel: "+fuel.fluid().sourceId(),"Power per cycle: "+fuel.powerPerCycle()+" MJ",
                  "Registered burn time: "+fuel.registeredBurnTime()+" ticks","Per 1 mB: "+fuel.ticksPerMb()+" ticks",
                  "Burn time uses the source config.","Fluid info, not item crafting.");
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new StationBuildcraftEngineFluidDisplay(loader,fuelCategory,identifier(id),in,lines,
                  "Source uses burnTime / 1000 (integer ticks) per mB while powered. Registered burn time is the original nominal per-1000 mB value. Actual operation depends on engine heat and power state.")));
            }
            for(var coolant:data.coolants()){
                Object in=engineInfoFluid(registry,rt,fluidType,stackType,fluidStack,bucket,coolant.fluid());
                String id=coolantPath+"/"+coolant.fluid().sourceId().replace(':','/');
                var lines=List.of("Coolant: "+coolant.fluid().sourceId(),"Cooling per mB: "+coolant.degreesPerMbAtZeroHeat()+" degrees",
                  "Source coefficient at zero heat.","Biome modifies actual cooling.","Fluid info, not item crafting.");
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new StationBuildcraftEngineFluidDisplay(loader,coolantCategory,identifier(id),in,lines,
                  "Original AMI evaluates getDegreesCooledPerMb(0). The engine applies actual heat and biome conditions; no fixed total temperature reduction is promised.")));
            }
            for(Object c:List.of(fuelCategory,coolantCategory)){
                call(rt,registry,"addCategory",new Class<?>[]{categoryType},c);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},c,station);
            }
            for(Object r:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},r);
            Logger.info("[machine-emi] registered "+data.fuels().size()+" authentic source engine fuels and "+data.coolants().size()+" coolant information rows");
        }
        private Object engineInfoFluid(Object registry,Class<?> rt,Class<?> fluidType,Class<?> stackType,Class<?> fluidStack,int bucket,com.legacybridge.bridge.LegacyStationBuildcraftEngineFluids.Fluid source)throws ReflectiveOperationException{
            Object fluid=call(fluidType,null,"of",new Class<?>[]{net.minecraft.core.block.Block.class},source.still());
            if(call(fluidType,fluid,"getBlock",new Class<?>[0])!=source.still())throw new IllegalStateException("bEMI substituted original source fuel/coolant fluid");
            if("minecraft:water".equals(source.sourceId())&&fluid!=Class.forName("net.minecraft.fluid.Fluids",false,loader).getField("WATER").get(null))throw new IllegalStateException("Stock water is not the canonical bEMI identity");
            Object result=call(stackType,null,"of",new Class<?>[]{fluidType,long.class},fluid,(long)bucket/1000L);
            if(!fluidStack.isInstance(result)||call(stackType,result,"getKey",new Class<?>[0])!=fluid)throw new IllegalStateException("No genuine bEMI fluid input");




            Object raw=Class.forName("dev.emi.emi.registry.EmiStackList",false,loader).getField("stacks").get(null);
            if(!(raw instanceof List<?> entries))throw new IllegalStateException("Actual bEMI index unavailable");
            boolean found=false;
            for(Object e:entries)if(fluidStack.isInstance(e)){
                Object key=call(stackType,e,"getKey",new Class<?>[0]);
                if(fluidType.isInstance(key)&&call(fluidType,key,"getBlock",new Class<?>[0])==source.still()){found=true;break;}
            }
            if(!found)call(rt,registry,"addEmiStack",new Class<?>[]{stackType},call(stackType,null,"of",new Class<?>[]{fluidType},fluid));
            return result;
        }

        private void registerForestryAssembly(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyForestryAssemblyRecipes.data();if(data==null)return;
            Object station=stack(data.station()),carpenter=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/forestry/carpenter"),station);
            Object assembly=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/forestry/assembly_kit"),stack(data.rows().get(0).kit()));
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},carpenter);call(rt,registry,"addCategory",new Class<?>[]{categoryType},assembly);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},carpenter,station);
            for(var row:data.rows()){
                List<Object> grid=new ArrayList<>(),inputs=new ArrayList<>();
                for(var alternatives:row.grid()){
                    if(alternatives.isEmpty()){grid.add(null);continue;}
                    List<Object> options=new ArrayList<>();for(var item:alternatives)options.add(stack(item));
                    Object ingredient=options.size()==1?options.get(0):call(ingredientType,null,"of",new Class<?>[]{List.class},List.copyOf(options));
                    grid.add(ingredient);inputs.add(ingredient);
                }
                Object carton=stack(row.carton()),kit=stack(row.kit()),tool=stack(row.tool());inputs.add(carton);
                Object dry=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new ForestryAssemblyDisplay(loader,carpenter,identifier("machine/forestry/carpenter/"+row.id()),inputs,grid,carton,kit,"Dry Carpenter: "+row.work()+" work steps. Set the recipe in ghost slots. Supply ingredients in storage and carton in box slot; all are consumed.",true));
                Object use=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new ForestryAssemblyDisplay(loader,assembly,identifier("machine/forestry/assembly_kit/"+row.id()),List.of(kit),List.of(kit),null,tool,"Right-click the assembly kit in-world. One kit is consumed; the source drops the assembled tool.",false));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},dry);call(rt,registry,"addRecipe",new Class<?>[]{recipeType},use);
            }
            Class<?> fluidType=Class.forName("net.minecraft.fluid.Fluid",false,loader);Object water=Class.forName("net.minecraft.fluid.Fluids",false,loader).getField("WATER").get(null);
            long bucket=Class.forName("dev.emi.emi.config.FluidUnit",false,loader).getField("BUCKET").getInt(null);
            for(var row:data.prerequisites()){
                List<Object> grid=new ArrayList<>(),inputs=new ArrayList<>();
                for(var alternatives:row.grid()){
                    if(alternatives.isEmpty()){grid.add(null);continue;}
                    List<Object> options=new ArrayList<>();for(var item:alternatives)options.add(stack(item));
                    Object ingredient=options.size()==1?options.get(0):call(ingredientType,null,"of",new Class<?>[]{List.class},List.copyOf(options));grid.add(ingredient);inputs.add(ingredient);
                }
                Object fluid=call(cls("stack.EmiStack"),null,"of",new Class<?>[]{fluidType,long.class},water,row.water()*bucket/1000);inputs.add(fluid);
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new ForestryAssemblyDisplay(loader,carpenter,identifier("machine/forestry/carpenter/"+row.id()),inputs,grid,fluid,stack(row.output()),"Carpenter: "+row.work()+" work steps; "+row.water()+" mB water consumed from tank. One water bucket adds 1000 mB and returns the empty bucket. Supply actual ingredients in storage.",true));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
            Logger.info("[machine-emi] registered "+data.rows().size()+" exact Forestry bronze Carpenter kits, their right-click assembly recipes and "+data.prerequisites().size()+" prerequisite recipes");
        }
        private void registerBeePresser(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyBeeMachineRecipes.presser();if(data==null)return;
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/"+data.owner()+"/comb_presser"),station);
            List<Object> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(var row:data.rows()){
                String key=row.input().getItem().namespaceID.toString().replace(':','/')+"/"+row.input().getMetadata();
                if(!seen.add(key))continue;
                List<Object> outputs=new ArrayList<>();for(var result:row.outputs())outputs.add(stack(result));
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new BeePresserDisplay(loader,category,identifier("machine/"+data.owner()+"/comb_presser/"+key),stack(row.input()),outputs)));
            }
            if(rows.isEmpty())return;
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object row:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},row);
        }
        private void registerFossilRandom(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            for(var data:LegacyFossilRandomRecipes.all()){
                String path="machine/"+data.owner()+"/"+data.name();
                Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
                List<Object> fuels=new ArrayList<>();List<String> fuelNotes=new ArrayList<>();
                for(var fuel:data.fuels()){
                    Object option=stack(fuel.item());fuels.add(option);
                    String details=fuel.item().getItem().namespaceID+": "+fuel.burn()+" ticks per item, fresh cycle needs "+((data.ticks()+fuel.burn()-1)/fuel.burn());if(!fuelNotes.contains(details))fuelNotes.add(details);
                }
                Object fuel=fuels.isEmpty()?null:call(ingredientType,null,"of",new Class<?>[]{List.class},fuels);
                call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
                call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
                for(var row:data.rows()){
                    Object in=stack(row.input()),out=stack(row.output());call(cls("stack.EmiStack"),out,"setChance",new Class<?>[]{float.class},row.chance());
                    String key=row.input().getItem().namespaceID.toString().replace(':','/')+"/"+row.input().getMetadata()+"/"+row.output().getItem().namespaceID.toString().replace(':','/')+"/"+row.output().getMetadata();
                    Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new FossilRandomDisplay(loader,category,identifier(path+"/"+key),in,out,fuel,data.ticks(),row.chance(),row.note(),fuelNotes));
                    call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
                }
            }
        }
        private void registerBeehive(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyBeehiveRecipes.data();if(data==null)return;String path="machine/"+data.owner()+"/beehive";
            Object station=stack(data.station()),queen=stack(data.queen()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var row:data.rows()){
                Object out=stack(row.output());call(cls("stack.EmiStack"),out,"setChance",new Class<?>[]{float.class},row.chance());
                String key=row.output().getItem().namespaceID.toString().replace(':','/')+"/"+row.output().getMetadata();
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new BeehiveDisplay(loader,category,identifier(path+"/"+key),queen,out,row.chance()));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
        }
        private void registerBtwSaw(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            registerBtwWorldMachine(registry,rt,recipeType,categoryType,ingredientType,LegacyBtwMachineRecipes.saw(),"saw");
        }






        private void registerAuthoredWorldMachineComparisons(Object registry,Class<?> rt,LegacyBtwMachineRecipes.Saw data)throws ReflectiveOperationException{
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack"),defaults=Class.forName("dev.emi.emi.registry.EmiComparisonDefaults",false,loader);
            Method getNative=stackType.getMethod("getItemStack"),getKey=stackType.getMethod("getKey"),defaultFor=defaults.getMethod("get",Object.class),isEqual=stackType.getMethod("isEqual",stackType,comparisonType);
            Object ordinary=comparisonType.getField("DEFAULT_COMPARISON").get(null);
            Function<Object,Object> metadata=emi->{try{Object s=getNative.invoke(emi);return s instanceof ItemStack st?st.getMetadata():null;}catch(ReflectiveOperationException|RuntimeException ex){return null;}};
            Object compare=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},metadata);
            Map<Item,Map<Integer,ItemStack>> variants=new IdentityHashMap<>();
            for(var row:data.rows())for(var entries:List.of(row.inputs(),row.outputs()))for(ItemStack in:entries){
                if(in==null||in.getItem()==null||in.getMetadata()<0||!data.owner().equals(LegacyContentRegistry.ownerOfItem(in.getItem()))||!in.getItem().namespaceID.toString().contains(":block/"))continue;
                variants.computeIfAbsent(in.getItem(),k->new LinkedHashMap<>()).putIfAbsent(in.getMetadata(),in);
            }
            for(var group:variants.values()){
                if(group.size()<2)continue;
                List<Object> observed=new ArrayList<>();Set<Object> keys=new HashSet<>();
                for(ItemStack item:group.values()){Object sample=stack(item),key=getKey.invoke(sample);if(key!=null&&defaultFor.invoke(null,key)==ordinary){observed.add(sample);keys.add(key);}}
                boolean inconsistent=false;
                for(int a=0;a<observed.size()&&!inconsistent;a++)for(int b=a+1;b<observed.size();b++){
                    Object x=observed.get(a),y=observed.get(b),kx=getKey.invoke(x),ky=getKey.invoke(y);
                    if(kx.hashCode()!=ky.hashCode()&&Boolean.TRUE.equals(isEqual.invoke(x,y,ordinary))){inconsistent=true;break;}
                }
                if(inconsistent)for(Object key:keys)call(rt,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,compare);
            }
        }
        private void registerBtwWorldMachine(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType,LegacyBtwMachineRecipes.Saw data,String machine)throws Exception{
            if(data==null)return;
            registerAuthoredWorldMachineComparisons(registry,rt,data);
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/"+data.owner()+"/"+machine),station);
            List<Object> rows=new ArrayList<>();
            for(var row:data.rows()){
                if(row.inputs().isEmpty()||row.outputs().isEmpty()||row.inputs().stream().anyMatch(Objects::isNull)||row.outputs().stream().anyMatch(Objects::isNull))continue;
                var source=row.inputs().getFirst();String key=source.getItem().namespaceID.toString().replace(':','/')+"/"+source.getMetadata();
                List<Object> inputs=new ArrayList<>(),outputs=new ArrayList<>();
                for(var st:row.inputs())inputs.add(stack(st));for(var st:row.outputs())outputs.add(stack(st));
                Object input=call(ingredientType,null,"of",new Class<?>[]{List.class},inputs);
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new BtwSawDisplay(loader,category,identifier("machine/"+data.owner()+"/"+machine+"/"+key),input,outputs,row.note())));
            }
            if(rows.isEmpty())return;
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object row:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},row);
        }
        private void registerAetherIncubator(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyAetherIncubatorRecipes.rows();if(data==null)return;
            String path="machine/"+data.owner()+"/incubator";
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var row:data.rows()){
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new MoaHatchDisplay(loader,category,identifier(path+"/"+row.egg().getMetadata()),stack(row.egg()),stack(data.fuel()),row.name(),row.jumps()));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
        }
        private void registerMineFactoryRancher(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyMineFactoryRancherRecipes.data();if(data==null)return;String path="machine/"+data.owner()+"/rancher";
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var row:data.rows()){
                List<Object> inputs=new ArrayList<>(),outputs=new ArrayList<>();for(var input:row.inputs())inputs.add(stack(input));
                for(var output:row.outputs()){Object item=stack(output.stack());if(output.chance()!=1f)call(cls("stack.EmiStack"),item,"setChance",new Class<?>[]{float.class},output.chance());outputs.add(item);}
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new FisherDisplay(loader,category,identifier(path+"/"+row.id()),inputs,outputs,row.label(),row.note()));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
        }
        private void registerMineFactoryFisher(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyMineFactoryFisherRecipes.read();if(data==null)return;
            String path="machine/"+data.owner()+"/fisher";
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var row:data.rows()){
                List<Object> inputs=new ArrayList<>(),outputs=new ArrayList<>();for(var input:row.inputs())inputs.add(stack(input));
                for(var output:row.outputs()){Object item=stack(output.stack());if(output.chance()!=1f)call(cls("stack.EmiStack"),item,"setChance",new Class<?>[]{float.class},output.chance());outputs.add(item);}
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new FisherDisplay(loader,category,identifier(path+"/"+row.id()),inputs,outputs,row.label(),row.note()));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
        }




        private void registerAlchemyChest(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var data=LegacyAlchemyChestRecipes.read();if(data==null)return;String path="machine/"+data.owner()+"/alchemical_chest";
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var row:data.rows()){
                String key=row.method().toLowerCase(java.util.Locale.ROOT)+"/"+row.input().getItem().namespaceID.toString().replace(':','/')+"/"+row.input().getMetadata()+"/"+row.input().stackSize;
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new AlchemyChestDisplay(loader,category,identifier(path+"/"+key),stack(row.input()),stack(row.output()),stack(row.gem()),row.charge(),row.note()));
                call(rt,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
        }
        private void registerBtwPrivate(Object registry,Class<?> rt,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var owner=com.legacybridge.BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");
            if(owner==null||!owner.active()||!"fcbetterthanwolves".equals(owner.id))return;
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(hash))return;
            com.legacybridge.BridgeRuntime.pushOwner(owner);
            try{
                var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);
                String[] managers={"FCCraftingManagerAnvil","FCCraftingManagerCauldron","FCCraftingManagerCauldronStoked"};
                String[] categoryIds={"anvil","cauldron","stoked_cauldron"};
                for(int k=0;k<managers.length;k++){
                    boolean anvil=k==0;
                    var workstation=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField(anvil?"fcAnvil":"fcCauldron").get(null),1,0).toCore();
                    if(workstation==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(workstation.getItem())))continue;
                    Class<?> type=Class.forName(managers[k],true,owner.classLoader);
                    Object manager=type.getMethod("getInstance").invoke(null);
                    Field table=anvil?type.getDeclaredField("recipes"):type.getSuperclass().getDeclaredField("m_recipes");table.setAccessible(true);
                    if(!(table.get(manager) instanceof List<?> source))continue;
                    Object station=stack(workstation),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/"+owner.id+"/"+categoryIds[k]),station);
                    List<Object> rows=new ArrayList<>();Set<String> unique=new HashSet<>();
                    Method matcher=anvil?type.getMethod("findMatchingRecipe",net.minecraft.src.InventoryCrafting.class):type.getMethod("GetCraftingResult",net.minecraft.src.IInventory.class);
                    for(Object row:source){
                        List<?> pattern;int width=3,height=3;boolean shaped=false;net.minecraft.src.ItemStack result;
                        if(row instanceof net.minecraft.src.ShapedRecipes sr){
                            var c=row.getClass();Field items=c.getDeclaredField("recipeItems"),w=c.getDeclaredField("recipeWidth"),h=c.getDeclaredField("recipeHeight");
                            items.setAccessible(true);w.setAccessible(true);h.setAccessible(true);
                            pattern=Arrays.asList((Object[])items.get(row));width=w.getInt(row);height=h.getInt(row);shaped=true;result=sr.getRecipeOutput();}
                        else if(row instanceof net.minecraft.src.ShapelessRecipes sr){
                            Field items=row.getClass().getDeclaredField("recipeItems");items.setAccessible(true);pattern=(List<?>)items.get(row);result=sr.getRecipeOutput();}
                        else if(!anvil&&row.getClass().getName().equals("FCCraftingManagerBulkRecipe")){
                            Field input=row.getClass().getDeclaredField("m_recipeInputStacks"),output=row.getClass().getDeclaredField("m_recipeOutputStack");input.setAccessible(true);output.setAccessible(true);pattern=(List<?>)input.get(row);result=(net.minecraft.src.ItemStack)output.get(row);
                        }else continue;
                        if(result==null||pattern.isEmpty()||pattern.size()>9||width>3||height>3)continue;
                        var output=result.toCore();if(output==null||output.stackSize<1)continue;
                        var inv=new net.minecraft.src.InventoryCrafting(null,3,3);
                        List<Object> cells=new ArrayList<>(),inputs=new ArrayList<>();StringBuilder signature=new StringBuilder("shape="+shaped+":"+width+":"+height);
                        boolean valid=true;int index=0;
                        for(Object obj:pattern){
                            int slot=shaped?(index%width)+(index/width)*3:index;index++;
                            if(obj==null){cells.add(null);signature.append("|empty");continue;}
                            if(!(obj instanceof net.minecraft.src.ItemStack raw)||raw.stackSize<=0){valid=false;break;}
                            List<ItemStack> alternatives=new ArrayList<>();
                            if(raw.getItemDamage()==-1){
                                for(var creative:MenuInventoryCreative.creativeContents){
                                    if(creative==null)continue;var legacy=net.minecraft.src.ItemStack.of(creative.copy());
                                    if(legacy==null||legacy.itemID!=raw.itemID)continue;
                                    var e=raw.toCore();if(e==null&&creative.getItem()==null)continue;
                                    if(e!=null&&e.getItem()!=creative.getItem()&&com.legacybridge.LegacyVanillaVariants.itemFamily(creative.getItem())!=raw.itemID)continue;
                                    var a=creative.copy();a.stackSize=raw.stackSize;
                                    if(alternatives.stream().noneMatch(r->r.getItem()==a.getItem()&&r.getMetadata()==a.getMetadata()&&Objects.equals(r.getData(),a.getData())))alternatives.add(a);
                                }
                                if(alternatives.isEmpty()){var sample=raw.copy();sample.setItemDamage(0);var a=sample.toCore();if(a!=null)alternatives.add(a);}
                            }else{var exact=raw.toCore();if(exact!=null)alternatives.add(exact);}
                            if(alternatives.isEmpty()){valid=false;break;}
                            var representative=net.minecraft.src.ItemStack.of(alternatives.getFirst().copy());
                            if(representative==null){valid=false;break;}
                            inv.setInventorySlotContents(slot,representative);
                            List<Object> stacks=new ArrayList<>();for(var a:alternatives){stacks.add(stack(a));signature.append('|').append(a.getItem().namespaceID).append('/').append(a.getMetadata()).append('/').append(a.stackSize).append('/').append(a.getData());}
                            Object ing=call(ingredientType,null,"of",new Class<?>[]{List.class},stacks);cells.add(ing);inputs.add(ing);
                        }
                        if(!valid||inputs.isEmpty())continue;
                        Object made=matcher.invoke(manager,inv);
                        if(!(made instanceof net.minecraft.src.ItemStack actual))continue;
                        var a=actual.toCore();
                        if(a==null||a.getItem()!=output.getItem()||a.getMetadata()!=output.getMetadata()||a.stackSize!=output.stackSize)continue;
                        signature.append("=>").append(output.getItem().namespaceID).append('/').append(output.getMetadata()).append('/').append(output.stackSize).append('/').append(output.getData());
                        String key=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(signature.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                        if(!unique.add(key))continue;
                        String note=anvil?(shaped?"Craft in the Better Than Wolves Anvil using this exact pattern.":"Combine these ingredients in the Better Than Wolves Anvil (shapeless)."):k==1?"Cook these ingredients with normal fire under the Better Than Wolves Cauldron.":"Requires stoked fire beneath the Better Than Wolves Cauldron.";
                        rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new BtwPrivateDisplay(loader,category,identifier("machine/"+owner.id+"/"+categoryIds[k]+"/"+key),inputs,cells,stack(output),width,note)));
                    }
                    if(rows.isEmpty())continue;
                    call(rt,registry,"addCategory",new Class<?>[]{categoryType},category);
                    call(rt,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
                    for(Object row:rows)call(rt,registry,"addRecipe",new Class<?>[]{recipeType},row);
                    Logger.info("[machine-emi] BTW actual "+categoryIds[k]+" source-validated "+rows.size()+" of "+source.size()+" rows");
                }
            }finally{com.legacybridge.BridgeRuntime.popOwner();}
        }

        private void registerApothecarium(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType,List<BrewTier> tiers)throws ReflectiveOperationException{
            Class<?> stackType=cls("stack.EmiStack"),listType=cls("stack.ListEmiIngredient");
            for(BrewTier tier:tiers){
                String path="machine/apothecarium/cauldron_t"+tier.tier();Object workstation=stack(tier.workstation()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),workstation);
                List<Object> fuels=new ArrayList<>();List<String> fuelTips=new ArrayList<>();
                for(BrewFuel source:tier.fuels()){
                    Object fuel=stack(source.stack());if(source.remainder()!=null)call(stackType,fuel,"setRemainder",new Class<?>[]{stackType},stack(source.remainder()));
                    fuels.add(fuel);fuelTips.add(source.stack().getDisplayName()+": "+source.ticks()+" burn ticks per item; cold minimum "+((200+source.ticks()-1)/source.ticks())+(source.remainder()==null?"":"; returns "+source.remainder().getDisplayName()+" per fuel item when room allows"));
                }
                Object fuelGroup=listType.getConstructor(List.class,long.class).newInstance(List.copyOf(fuels),1L);
                List<Object> rows=new ArrayList<>();
                for(BrewRecipe formula:tier.recipes()){
                    List<Object> inputs=new ArrayList<>();int returned=0;
                    for(BrewReagent reagent:formula.reagents()){
                        Object ingredient=stack(reagent.stack());if(reagent.remainder()!=null){call(stackType,ingredient,"setRemainder",new Class<?>[]{stackType},stack(reagent.remainder()));returned++;}
                        inputs.add(ingredient);
                    }
                    inputs.add(stack(tier.vial()));
                    Object id=identifier(path+"/"+formula.key()),output=stack(formula.output());
                    rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new ApothecariumDisplay(loader,category,id,List.copyOf(inputs),fuelGroup,output,tier.tier(),returned,List.copyOf(fuelTips))));
                }
                call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,workstation);
                for(Object recipe:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
                Logger.info("[machine-emi] registered "+rows.size()+" original Apothecarium tier"+tier.tier()+" documented brews, "+fuels.size()+" verified example fuels");
            }
        }

        private void registerCeilingSaw(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            Saw data=LegacyMachineRecipes.ceilingSaw();if(data==null)return;
            if(!prepareCeilingSawComparisons(registry,registryType,recipeType,ingredientType,data))return;
            Object tool=stack(data.tool()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/kaevator_upstairs/ceiling_saw"),tool);
            List<Object> recipes=new ArrayList<>();
            for(SawRow row:data.rows()){
                String key=row.input().getItem().namespaceID.toString().replace(':','/')+"/"+row.input().getMetadata();
                Object id=identifier("machine/kaevator_upstairs/ceiling_saw/"+key);
                recipes.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new SawDisplay(loader,category,id,stack(row.input()),stack(row.output()),tool,row.wear())));
            }
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,tool);
            for(Object recipe:recipes)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            Logger.info("[machine-emi] registered "+recipes.size()+" original in-world Ceiling Saw transitions");
        }







        @SuppressWarnings("unchecked")
        private boolean prepareCeilingSawComparisons(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> ingredientType,Saw source)throws ReflectiveOperationException{
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack"),shapedType=Class.forName("dev.emi.emi.recipe.EmiShapedRecipe",false,loader);
            Class<?> comparisonDefaults=Class.forName("dev.emi.emi.registry.EmiComparisonDefaults",false,loader);
            Method defaultFor=comparisonDefaults.getMethod("get",Object.class),getNative=stackType.getMethod("getItemStack"),getKey=stackType.getMethod("getKey");Object defaultComparison=comparisonType.getField("DEFAULT_COMPARISON").get(null);
            Function<Object,Object> shape=emi->{try{Object value=getNative.invoke(emi);return value instanceof ItemStack st?st.getMetadata()&12:null;}catch(ReflectiveOperationException|RuntimeException ex){return null;}};
            Object comparison=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},shape);
            var recipesField=Class.forName("dev.emi.emi.registry.EmiRecipes",false,loader).getDeclaredField("recipes");recipesField.setAccessible(true);
            Object all=recipesField.get(null);if(!(all instanceof List<?> recipes))return false;
            var workbench=net.minecraft.core.data.registry.Registries.RECIPES.WORKBENCH;
            record Replace(List<Object> slots,int index,Object group){}
            List<Replace> replacements=new ArrayList<>();Set<Object> keys=new HashSet<>();
            for(SawRow conversion:source.rows())if(conversion.wear()==1){
                Item kind=conversion.output().getItem();Object key=null;
                for(String id:workbench.keySet()){
                    if(!id.startsWith("kaevator_upstairs:workbench/"))continue;
                    if(!(workbench.getItem(id) instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped nativeRecipe)||nativeRecipe.recipeWidth!=1||nativeRecipe.recipeHeight!=1||nativeRecipe.getInput().length!=1)continue;
                    var symbol=nativeRecipe.getInput()[0];var input=symbol==null?null:symbol.getStack();
                    if(input==null||input.getItem()!=kind||input.getMetadata()!=-1||!LegacyMachineRecipes.matches(nativeRecipe.getOutput(),conversion.input())||nativeRecipe.getOutput().stackSize!=1)continue;
                    if(key!=null)return false;key=Class.forName("net.minecraft.util.SyntheticIdentifier",false,loader).getConstructor(Object.class).newInstance(nativeRecipe);
                }
                if(key==null)return false;
                Object original=null;for(Object candidate:recipes)if(shapedType.isInstance(candidate)&&key.equals(call(recipeType,candidate,"getId",new Class<?>[0]))){if(original!=null)return false;original=candidate;}
                if(original==null)return false;
                Object ins=call(recipeType,original,"getInputs",new Class<?>[0]),outs=call(recipeType,original,"getOutputs",new Class<?>[0]);
                if(!(ins instanceof List<?> inputSlots)||!(outs instanceof List<?> outputSlots)||outputSlots.size()!=1||!LegacyMachineRecipes.matches((ItemStack)getNative.invoke(outputSlots.get(0)),conversion.input()))return false;
                int index=-1;
                for(int i=0;i<inputSlots.size();i++){
                    Object ingredient=inputSlots.get(i);if(Boolean.TRUE.equals(call(ingredientType,ingredient,"isEmpty",new Class<?>[0])))continue;
                    if(index!=-1)return false;Object variants=call(ingredientType,ingredient,"getEmiStacks",new Class<?>[0]);
                    if(!(variants instanceof List<?> entries)||entries.isEmpty())return false;
                    for(Object v:entries)if(!(getNative.invoke(v) instanceof ItemStack st)||st.getItem()!=kind||st.stackSize!=1||!Boolean.TRUE.equals(call(stackType,call(stackType,v,"getRemainder",new Class<?>[0]),"isEmpty",new Class<?>[0])))return false;
                    index=i;
                }
                if(index<0)return false;
                List<Object> alternatives=new ArrayList<>();
                for(int meta=0;meta<16;meta++){
                    Object entry=stack(new ItemStack(kind,1,meta)),prototype=getKey.invoke(entry);
                    if(defaultFor.invoke(null,prototype)!=defaultComparison)return false;keys.add(prototype);
                    if((meta&3)==0)alternatives.add(entry);
                }
                Object group=cls("stack.ListEmiIngredient").getConstructor(List.class,long.class).newInstance(List.copyOf(alternatives),1L);
                replacements.add(new Replace((List<Object>)inputSlots,index,group));
            }
            if(replacements.size()*5!=source.rows().size())return false;
            for(Replace replacement:replacements)replacement.slots().set(replacement.index(),replacement.group());
            for(Object key:keys)call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);





            Object raw=Class.forName("dev.emi.emi.registry.EmiStackList",false,loader).getField("stacks").get(null);int restored=0;
            if(raw instanceof List<?> index)for(SawRow row:source.rows())if(row.wear()==2){
                ItemStack original=row.input();
                if(net.minecraft.core.player.inventory.menu.MenuInventoryCreative.creativeContents.stream().noneMatch(entry->LegacyMachineRecipes.matches(entry,original)))continue;
                Object entry=stack(original);if(LegacyCreativeVisibility.hiddenEmiStack(entry))continue;
                boolean present=false;for(Object candidate:index)if(stackType.isInstance(candidate)&&getNative.invoke(candidate) instanceof ItemStack st&&LegacyMachineRecipes.matches(st,original)){present=true;break;}
                if(!present){call(registryType,registry,"addEmiStack",new Class<?>[]{stackType},entry);restored++;}
            }
            Logger.info("[machine-emi] original Ceiling Saw shape prototype comparisons="+keys.size()+", native wildcard recovery views="+replacements.size()+", missing actual creative shapes restored="+restored);
            return true;
        }

        private void registerBurningFurnace(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType,BurningFurnace data)throws ReflectiveOperationException{
            if(data==null)return;
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(data.path()),station);
            Class<?> list=cls("stack.ListEmiIngredient"),stackType=cls("stack.EmiStack");List<Object> fuels=new ArrayList<>();
            for(BurningFuel f:data.fuels()){
                Object entry=stack(f.stack());if(f.remainder()!=null)call(stackType,entry,"setRemainder",new Class<?>[]{stackType},stack(f.remainder()));fuels.add(entry);
            }
            Object fuel=list.getConstructor(List.class,long.class).newInstance(List.copyOf(fuels),1L);List<Object> rows=new ArrayList<>();
            for(Recipe row:data.rows()){
                List<Object> alternatives=new ArrayList<>();
                for(ItemStack in:row.inputs()){Object entry=stack(in);if(row.remainder()!=null)call(stackType,entry,"setRemainder",new Class<?>[]{stackType},stack(row.remainder()));alternatives.add(entry);}
                Object input=alternatives.size()==1?alternatives.getFirst():list.getConstructor(List.class,long.class).newInstance(List.copyOf(alternatives),1L);
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new BurningFurnaceDisplay(loader,category,identifier(data.path()+"/"+row.key()),input,fuel,stack(row.result()),data.fuels(),data.portable())));
            }
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object row:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},row);
            Logger.info("[machine-emi] registered "+rows.size()+" "+data.title()+" native recipes, verified fuel examples="+fuels.size());
        }

        private void registerGrill(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            Grill data=LegacyMachineRecipes.grill();if(data==null)return;
            Object grill=stack(data.grill()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/2by2/grill"),grill);
            Class<?> list=cls("stack.ListEmiIngredient");List<Object> rows=new ArrayList<>();
            for(Recipe row:data.rows()){
                List<Object> alternatives=new ArrayList<>();for(ItemStack in:row.inputs())alternatives.add(stack(in));
                Object input=alternatives.size()==1?alternatives.getFirst():list.getConstructor(List.class,long.class).newInstance(List.copyOf(alternatives),1L);
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new GrillDisplay(loader,category,identifier("machine/2by2/grill/"+row.key()),input,stack(data.grill()),stack(row.result()),stack(data.cobble()),data.ticks())));
            }
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,grill);
            for(Object row:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},row);
            Logger.info("[machine-emi] registered "+rows.size()+" E22 single-use in-world Grill food recipes");
        }







        private void registerAlchemyStation(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws Exception{
            var owner=com.legacybridge.BridgeRuntime.ownerOfClass("mod_Alchemy");
            if(owner==null||!owner.active()||!"alchemy".equals(owner.id))return;
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"5baf417d71be1ecc8cd3b4912130af13b7f487f1978ddc6ab233ae1949964d63".equals(hash))return;
            var mod=Class.forName("mod_Alchemy",false,owner.classLoader);var block=(net.minecraft.src.Block)mod.getField("alchemyStation").get(null);
            ItemStack station=new net.minecraft.src.ItemStack(block,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return;
            Class<?> shapedType=Class.forName("dev.emi.emi.recipe.EmiShapedRecipe",false,loader),stackType=cls("stack.EmiStack");
            Method resolve=shapedType.getMethod("resolveSymbol",net.minecraft.core.data.registry.recipe.RecipeSymbol.class),getNative=stackType.getMethod("getItemStack");
            var listField=Class.forName("dev.emi.emi.registry.EmiRecipes",false,loader).getDeclaredField("recipes");listField.setAccessible(true);
            if(!(listField.get(null) instanceof List<?> recipes))return;
            var nativeRegistry=Registries.RECIPES.WORKBENCH;
            var synthetic=Class.forName("net.minecraft.util.SyntheticIdentifier",false,loader).getConstructor(Object.class);
            Object workstation=stack(station),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/alchemy/station"),workstation);
            Set<Object> originals=Collections.newSetFromMap(new IdentityHashMap<>());List<Object> replacements=new ArrayList<>();
            for(String key:nativeRegistry.keySet()){
                if(!key.startsWith("alchemy:workbench/"))continue;
                if(!(nativeRegistry.getItem(key) instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped nativeRecipe)||nativeRecipe.recipeWidth<=3&&nativeRecipe.recipeHeight<=3)continue;
                if(nativeRecipe.recipeWidth!=4||nativeRecipe.recipeHeight!=3||nativeRecipe.getInput().length!=12||nativeRecipe.getInput()[11]!=null)return;
                Object id=synthetic.newInstance(nativeRecipe),original=null;
                for(Object candidate:recipes)if(shapedType.isInstance(candidate)&&id.equals(call(recipeType,candidate,"getId",new Class<?>[0]))){if(original!=null)return;original=candidate;}
                if(original==null)return;
                Object oldInputs=call(recipeType,original,"getInputs",new Class<?>[0]),oldOutputs=call(recipeType,original,"getOutputs",new Class<?>[0]);
                if(!(oldInputs instanceof List<?> oldSlots)||oldSlots.size()!=9||!(oldOutputs instanceof List<?> outputs)||outputs.size()!=1)return;
                ItemStack expected=nativeRecipe.getOutput(),prior=(ItemStack)getNative.invoke(outputs.getFirst());
                if(!LegacyMachineRecipes.matches(expected,prior)||expected.stackSize!=prior.stackSize)return;
                List<Object> inputs=new ArrayList<>();
                for(var symbol:nativeRecipe.getInput()){
                    Object ingredient=resolve.invoke(null,symbol);
                    if(symbol!=null){
                        if(Boolean.TRUE.equals(call(ingredientType,ingredient,"isEmpty",new Class<?>[0]))||((Number)call(ingredientType,ingredient,"getAmount",new Class<?>[0])).longValue()!=1L)return;
                        if(!(call(ingredientType,ingredient,"getEmiStacks",new Class<?>[0]) instanceof List<?> entries)||entries.isEmpty())return;
                        for(Object entry:entries){
                            if(!(getNative.invoke(entry) instanceof ItemStack item)||item.stackSize!=1||!symbol.matches(item)||item.getItem().hasContainerItem())return;
                        }
                    }
                    inputs.add(ingredient);
                }
                originals.add(original);


                replacements.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new AlchemyStationDisplay(loader,category,call(recipeType,original,"getId",new Class<?>[0]),List.copyOf(inputs),stack(expected))));
            }
            if(replacements.size()!=34||originals.size()!=34)return;
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,workstation);
            Predicate<Object> remove=originals::contains;call(registryType,registry,"removeRecipes",new Class<?>[]{Predicate.class},remove);
            for(Object replacement:replacements)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},replacement);
            Logger.info("[machine-emi] replaced "+replacements.size()+" truncated native Alchemy Station views with exact eleven-slot source layout");
        }

        private void registerPlasticMicrowave(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            PlasticMicrowave data=LegacyMachineRecipes.plasticMicrowave();if(data==null)return;
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/plasticcraft/microwave"),station);
            Class<?> list=cls("stack.ListEmiIngredient"),stackType=cls("stack.EmiStack");List<Object> fuels=new ArrayList<>();for(Fuel f:data.fuels())fuels.add(stack(f.stack()));
            Object fuel=list.getConstructor(List.class,long.class).newInstance(List.copyOf(fuels),1L);
            List<Object> rows=new ArrayList<>();
            for(Recipe row:data.rows()){
                List<Object> alternatives=new ArrayList<>();
                for(ItemStack in:row.inputs()){Object entry=stack(in);if(row.remainder()!=null)call(stackType,entry,"setRemainder",new Class<?>[]{stackType},stack(row.remainder()));alternatives.add(entry);}
                Object input=alternatives.size()==1?alternatives.getFirst():list.getConstructor(List.class,long.class).newInstance(List.copyOf(alternatives),1L);
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new MicrowaveDisplay(loader,category,identifier("machine/plasticcraft/microwave/"+row.key()),input,fuel,stack(row.result()),data.ticks(),data.fuels())));
            }
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object row:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},row);
            Logger.info("[machine-emi] registered "+rows.size()+" PlasticCraft Microwave native furnace recipes");
        }

        private void registerPlasticExtractor(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            PlasticExtractor data=LegacyMachineRecipes.plasticExtractor();if(data==null)return;
            Object station=stack(data.station()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/plasticcraft/extracting_furnace"),station);
            Class<?> list=cls("stack.ListEmiIngredient");List<Object> fuels=new ArrayList<>();for(Fuel f:data.fuels())fuels.add(stack(f.stack()));
            Object fuel=list.getConstructor(List.class,long.class).newInstance(List.copyOf(fuels),1L);
            List<Object> rows=new ArrayList<>();
            for(ExtractRow row:data.rows()){
                List<Object> alternatives=new ArrayList<>();for(ItemStack in:row.inputs())alternatives.add(stack(in));
                Object input=alternatives.size()==1?alternatives.getFirst():list.getConstructor(List.class,long.class).newInstance(List.copyOf(alternatives),1L);
                List<Object> outputs=row.byproduct()==null?List.of(stack(row.main())):List.of(stack(row.main()),stack(row.byproduct()));
                rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new ExtractorDisplay(loader,category,identifier("machine/plasticcraft/extracting_furnace/"+row.key()),input,fuel,outputs,data.ticks(),data.fuels())));
            }
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(Object row:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},row);
            Logger.info("[machine-emi] registered "+rows.size()+" PlasticCraft extractor dual-output recipes, fuel alternatives="+fuels.size());
        }

        private void registerAdvancedMachines(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            List<AdvancedMachine> machines=new ArrayList<>(LegacyMachineRecipes.advancedMachines());machines.addAll(LegacyMangoAdvancedRecipes.read());
            for(AdvancedMachine data:machines){
                String owner=LegacyContentRegistry.ownerOfItem(data.workstation().getItem());if(owner==null)continue;
                String path="machine/"+owner+"/"+data.id();
                Object station=stack(data.workstation()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
                List<Object> rows=new ArrayList<>();
                for(Recipe row:data.rows()){
                    List<Object> alternatives=new ArrayList<>();
                    for(ItemStack item:row.inputs())alternatives.add(stack(item));
                    Object input=call(ingredientType,null,"of",new Class<?>[]{List.class},alternatives);
                    rows.add(Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new AdvancedDisplay(loader,category,identifier(path+"/"+row.key()),input,stack(row.result()),data.state(),data.fullTicks(),"centrifuge_extractor".equals(data.id())?3:1,"advancedmachines".equals(owner)&&!"rotary_macerator".equals(data.id()))));
                }
                call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
                call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
                for(Object row:rows)call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},row);
                Logger.info("[machine-emi] registered "+rows.size()+" Advanced Machines "+data.id()+" variable-rate recipes");
            }
        }

        private void registerFillerPatterns(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            var data=LegacyFillerPatterns.read();if(data==null)return;
            String path="machine/buildcraftbuilders/filler";Object station=stack(data.station());
            Object category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier(path),station);
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,station);
            for(var pattern:data.patterns()){
                List<Object> grid=new ArrayList<>(),templates=new ArrayList<>();
                Object empty=cls("stack.EmiStack").getField("EMPTY").get(null);
                for(ItemStack cell:pattern.grid())grid.add(cell==null?empty:stack(cell));
                for(ItemStack template:pattern.templates())templates.add(stack(template));
                Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new FillerPatternDisplay(loader,category,identifier(path+"/"+pattern.key()),List.copyOf(grid),List.copyOf(templates),pattern.title(),pattern.action(),pattern.key()));
                call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            }
            Logger.info("[machine-emi] registered "+data.patterns().size()+" original non-consuming BuildCraft Filler patterns");
        }

        private void registerMassFabricator(Object registry,Class<?> registryType,Class<?> recipeType,Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            MassFabricator data=LegacyMachineRecipes.massFabricator();if(data==null)return;
            Object workstation=stack(data.workstation()),category=categoryType.getConstructor(idType(),cls("render.EmiRenderable")).newInstance(identifier("machine/ic2/mass_fabricator"),workstation);
            Object recipe=Proxy.newProxyInstance(loader,new Class<?>[]{recipeType},new MassFabricatorDisplay(loader,category,identifier("machine/ic2/mass_fabricator/uu_matter"),stack(data.matter()),stack(data.amplifier())));
            call(registryType,registry,"addCategory",new Class<?>[]{categoryType},category);
            call(registryType,registry,"addWorkstation",new Class<?>[]{categoryType,ingredientType},category,workstation);
            call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},recipe);
            Logger.info("[machine-emi] registered Mass Fabricator energy-only process");
        }

        private void registerIC2BlastAmounts(Object registry,Class<?> registryType,Class<?> recipeType,
                Class<?> categoryType,Class<?> ingredientType)throws ReflectiveOperationException{
            if(LegacyIC2BlastAlloyCompat.registeredCount()==0)return;
            Class<?> nativeRecipe=Class.forName("dev.emi.emi.recipe.EmiBlastSmeltingRecipe",false,loader);
            Object category=Class.forName("dev.emi.emi.VanillaPlugin",false,loader).getField("BLAST_SMELTING").get(null);
            var idConstructor=Class.forName("net.minecraft.util.SyntheticIdentifier",false,loader).getConstructor(Object.class);
            var recipeConstructor=nativeRecipe.getConstructor(idType(),categoryType,ingredientType,ingredientType,cls("stack.EmiStack"));
            Map<Object,Object> replacements=new HashMap<>();
            for(RecipeEntryBlastFurnace recipe:Registries.RECIPES.getAllBlastFurnaceRecipes()){
                if(!LegacyIC2BlastAlloyCompat.owns(recipe))continue;
                Object id=idConstructor.newInstance(recipe);
                var input=recipe.getInput();
                replacements.put(id,recipeConstructor.newInstance(id,category,stack(input[0].getStack()),stack(input[1].getStack()),stack(recipe.getOutput())));
            }
            if(replacements.isEmpty())return;
            Method getId=recipeType.getMethod("getId");
            Predicate<Object> removeOriginal=row->{
                if(!nativeRecipe.isInstance(row))return false;
                try{
                    Object replacement=replacements.get(getId.invoke(row));
                    return replacement!=null&&replacement!=row;
                }catch(ReflectiveOperationException unavailable){return false;}
            };
            for(Object replacement:replacements.values())call(registryType,registry,"addRecipe",new Class<?>[]{recipeType},replacement);
            call(registryType,registry,"removeRecipes",new Class<?>[]{Predicate.class},removeOriginal);
            Logger.info("[machine-emi] native IC2 blast quantities corrected="+replacements.size());
        }






        private void registerElectrolyzerStorageComparisons(Object registry,Class<?> registryType,List<Source> sources)throws ReflectiveOperationException{
            ItemStack storage=null;
            for(Source source:sources)if("ic2".equals(source.owner())&&"electrolyzer".equals(source.id())&&!source.recipes().isEmpty()){
                var options=source.recipes().get(0).fuels();
                if(options.size()==2&&options.get(0).stack().getItem()==options.get(1).stack().getItem()){
                    storage=options.get(0).stack().copy();break;
                }
            }
            if(storage==null)return;
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack");
            Method getNativeStack=stackType.getMethod("getItemStack");
            Function<Object,Object> metadata=emi->{
                try{
                    Object value=getNativeStack.invoke(emi);
                    return value instanceof ItemStack stack?stack.getMetadata():null;
                }catch(ReflectiveOperationException|RuntimeException ex){return null;}
            };
            Object comparison=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},metadata);
            Set<Object> keys=new HashSet<>();
            for(int meta=0;meta<16;meta++){
                ItemStack variant=storage.copy();variant.setMetadata(meta);
                Object emi=stack(variant),key=call(stackType,emi,"getKey",new Class<?>[0]);
                if(keys.add(key))call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);
            }
            Logger.info("[machine-emi] IC2 storage metadata comparisons="+keys.size());
        }








        private void registerXieBatterComparisons(Object registry,Class<?> registryType,List<Source> sources)throws ReflectiveOperationException{
            Source stove=sources.stream().filter(s->"xiecooking".equals(s.owner())&&"stove".equals(s.id())).findFirst().orElse(null);if(stove==null)return;
            List<Recipe> portions=stove.recipes().stream().filter(r->r.remainder()!=null&&r.source().getItem()==r.remainder().getItem()&&r.remainder().getMetadata()==r.source().getMetadata()+8&&"xiecooking".equals(LegacyContentRegistry.ownerOfItem(r.source().getItem()))).toList();
            if(portions.size()!=7)return;Item kind=portions.getFirst().source().getItem();if(portions.stream().anyMatch(r->r.source().getItem()!=kind)||stove.recipes().stream().noneMatch(r->r.source().getItem()==kind&&r.source().getMetadata()==56&&r.remainder()!=null&&r.remainder().getItem() instanceof ItemBucket))return;
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack");Method getNativeStack=stackType.getMethod("getItemStack");
            Function<Object,Object> damage=emi->{try{Object value=getNativeStack.invoke(emi);return value instanceof ItemStack st?st.getMetadata():null;}catch(ReflectiveOperationException|RuntimeException ex){return null;}};
            Object comparison=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},damage);Set<Object> keys=new HashSet<>();
            for(int meta=0;meta<=56;meta+=8){Object key=call(stackType,stack(new ItemStack(kind,1,meta)),"getKey",new Class<?>[0]);if(keys.add(key))call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);}
            Logger.info("[machine-emi] Xie exact batter serving comparisons="+keys.size());
        }

        private void registerCannerFuelComparisons(Object registry,Class<?> registryType,List<Source> sources)throws ReflectiveOperationException{
            Source canner=sources.stream().filter(s->"ic2".equals(s.owner())&&"canner_fuel".equals(s.id())&&s.recipes().size()==2).findFirst().orElse(null);
            if(canner==null)return;
            Item kind=canner.recipes().get(0).result().getItem();
            if(canner.recipes().stream().anyMatch(r->r.result().getItem()!=kind))return;
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack");
            Method getNativeStack=stackType.getMethod("getItemStack");
            Function<Object,Object> metadata=emi->{
                try{Object value=getNativeStack.invoke(emi);return value instanceof ItemStack st?st.getMetadata():null;}
                catch(ReflectiveOperationException|RuntimeException ex){return null;}
            };
            Object comparison=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},metadata);
            Set<Object> keys=new HashSet<>();
            List<ItemStack> candidates=new ArrayList<>();
            for(Recipe row:canner.recipes())candidates.add(row.result().copy());
            candidates.add(new ItemStack(kind,1,0));candidates.add(new ItemStack(kind,1,1));
            for(ItemStack candidate:candidates){Object emi=stack(candidate),key=call(stackType,emi,"getKey",new Class<?>[0]);
                if(keys.add(key))call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);}
            Logger.info("[machine-emi] IC2 exact fuel can quality comparisons="+keys.size());
        }






        private void registerBucketFuelComparisons(Object registry,Class<?> registryType,List<Source> sources,List<BrewTier> brewing,BurningFurnace... burning)throws ReflectiveOperationException{
            Set<Item> kinds=Collections.newSetFromMap(new IdentityHashMap<>());
            List<ItemStack> candidates=new ArrayList<>();
            for(Source source:sources)for(Recipe recipe:source.recipes()){
                List<ItemStack> uses=new ArrayList<>(recipe.fuels().stream().map(Fuel::stack).toList());
                if(recipe.remainder()!=null||"fcbetterthanwolves".equals(source.owner())&&"crucible".equals(source.id()))uses.addAll(recipe.inputs());
                for(ItemStack stack:uses)if(stack.getItem() instanceof ItemBucket){kinds.add(stack.getItem());candidates.add(stack);}
            }
            for(BrewTier tier:brewing)for(BrewFuel fuel:tier.fuels())if(fuel.stack().getItem() instanceof ItemBucket){kinds.add(fuel.stack().getItem());candidates.add(fuel.stack());}
            for(BurningFurnace furnace:burning)if(furnace!=null)for(BurningFuel fuel:furnace.fuels())if(fuel.stack().getItem() instanceof ItemBucket){kinds.add(fuel.stack().getItem());candidates.add(fuel.stack());}
            if(kinds.isEmpty())return;
            for(ItemStack item:MenuInventoryCreative.creativeContents)
                if(item!=null&&kinds.contains(item.getItem()))candidates.add(item);
            for(Item kind:kinds){
                candidates.add(new ItemStack(kind,1,0));
                for(var state:List.of(ItemBucket.STATE_EMPTY,ItemBucket.STATE_WATER,ItemBucket.STATE_LAVA,
                        ItemBucket.STATE_MILK,ItemBucket.STATE_ACID,ItemBucket.STATE_ICECREAM)){
                    candidates.add(ItemBucket.createItemStack(kind,state,1));
                }
            }
            Class<?> comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack");
            Method getNativeStack=stackType.getMethod("getItemStack");
            Function<Object,Object> state=emi->{
                try{
                    Object value=getNativeStack.invoke(emi);
                    return value instanceof ItemStack stack?ItemBucket.getState(stack):null;
                }catch(ReflectiveOperationException|RuntimeException ex){return null;}
            };
            Object comparison=call(comparisonType,null,"compareData",new Class<?>[]{Function.class},state);
            Set<Object> keys=new HashSet<>();
            for(ItemStack candidate:candidates){
                if(candidate==null)continue;
                Object emi=stack(candidate),key=call(stackType,emi,"getKey",new Class<?>[0]);
                if(keys.add(key))call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);
            }
            Logger.info("[machine-emi] native fuel bucket state comparisons="+keys.size());







            Set<Item> registeredKinds=Collections.newSetFromMap(new IdentityHashMap<>());registeredKinds.addAll(kinds);
            Consumer<Consumer<Object>> complete=unused->{try{completeObservedBucketComparisons(registry,registryType,registeredKinds,comparison);}catch(Exception|LinkageError failure){Logger.warn("[machine-emi] native observed bucket comparisons unavailable: "+failure);}};
            call(registryType,registry,"addDeferredRecipes",new Class<?>[]{Consumer.class},complete);
        }

        private void completeObservedBucketComparisons(Object registry,Class<?> registryType,Set<Item> registeredKinds,Object comparison)throws ReflectiveOperationException{
            Class<?> comparisons=Class.forName("dev.emi.emi.registry.EmiComparisonDefaults",false,loader),comparisonType=cls("stack.Comparison"),stackType=cls("stack.EmiStack"),ingredientType=cls("stack.EmiIngredient"),recipeType=cls("recipe.EmiRecipe");
            Object existing=comparisons.getField("comparisons").get(null),defaultComparison=comparisonType.getField("DEFAULT_COMPARISON").get(null);
            if(!(existing instanceof Map<?,?> definitions))return;
            Method defaultFor=comparisons.getMethod("get",Object.class),getStack=stackType.getMethod("getItemStack"),getKey=stackType.getMethod("getKey"),getStacks=ingredientType.getMethod("getEmiStacks");
            var recipesField=Class.forName("dev.emi.emi.registry.EmiRecipes",false,loader).getDeclaredField("recipes");recipesField.setAccessible(true);
            Object all=recipesField.get(null);if(!(all instanceof List<?> recipes))return;
            int added=0;
            for(Object recipe:List.copyOf(recipes))for(String getter:List.of("getInputs","getCatalysts","getOutputs"))try{
                Object value=call(recipeType,recipe,getter,new Class<?>[0]);if(!(value instanceof List<?> ingredients))continue;
                for(Object ingredient:ingredients){if(!ingredientType.isInstance(ingredient))continue;Object options=getStacks.invoke(ingredient);if(!(options instanceof List<?> stacks))continue;
                    for(Object stack:stacks){if(!stackType.isInstance(stack))continue;Object physical=getStack.invoke(stack);if(!(physical instanceof ItemStack item)||!registeredKinds.contains(item.getItem()))continue;
                        Object key=getKey.invoke(stack);if(key==null||definitions.containsKey(key)||defaultFor.invoke(null,key)!=defaultComparison)continue;
                        call(registryType,registry,"setDefaultComparison",new Class<?>[]{Object.class,comparisonType},key,comparison);added++;
                    }
                }
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            Logger.info("[machine-emi] completed observed native bucket prototype comparisons="+added);
        }
    }











    private static final class ApothecariumDisplay extends Api implements InvocationHandler{
        final Object category,id,fuel,output;final List<Object> inputs;final int tier,returned;final List<String> fuelTips;
        ApothecariumDisplay(ClassLoader loader,Object category,Object id,List<Object> inputs,Object fuel,Object output,int tier,int returned,List<String> fuelTips){super(loader);this.category=category;this.id=id;this.inputs=inputs;this.fuel=fuel;this.output=output;this.tier=tier;this.returned=returned;this.fuelTips=fuelTips;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->inputs;case "getCatalysts"->List.of(fuel);case "getOutputs"->List.of(output);case "getDisplayWidth"->134;case "getDisplayHeight"->66;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("Original documented potency formula example, not every possible reagent combination. Order does not matter; put each reagent in a separate slot.","Tier "+tier+" has "+(tier+1)+" reagent slots; any unused slots in this example remain empty. Consumes one of each displayed reagent and one required empty vial.","200 burning ticks (10 seconds) of uninterrupted usable heat. Unused burn charge carries over; fuel is not a fixed count per batch.","Returns "+returned+" empty vial(s) from the consumed potion reagents to the vial slot when room allows; keep space for returned vials. Potion fuel can supply an additional vial when used, but a vial must already be present to start.");
            List<Object> tips=new ArrayList<>();for(String note:notes)tips.add(literal.invoke(null,note));
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Separate reagent slots"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Empty vial + fuel"),1,34,0x404040,false);
            for(int i=0;i<inputs.size()-1;i++){Object cell=call(h,holder,"addSlot",pos,inputs.get(i),1+i*19,13);for(Object tip:tips)call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            Object vial=call(h,holder,"addSlot",pos,inputs.get(inputs.size()-1),1,46);for(Object tip:tips)call(slot,vial,"appendTooltip",new Class<?>[]{text},tip);
            Object fuelCell=call(h,holder,"addSlot",pos,fuel,26,46);for(Object tip:tips)call(slot,fuelCell,"appendTooltip",new Class<?>[]{text},tip);
            call(slot,fuelCell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,"Source-verified fuel examples, quantity shown per fuel item; other original fuels may be accepted."));
            for(String tip:fuelTips)call(slot,fuelCell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,tip));
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},78,25,10000);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,78,25,24,17);
            Object out=call(h,holder,"addSlot",pos,output,108,22);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);for(Object tip:tips)call(slot,out,"appendTooltip",new Class<?>[]{text},tip);
        }
    }

    private static final class SawDisplay extends Api implements InvocationHandler{
        final Object category,id,input,output,tool;final int wear;
        SawDisplay(ClassLoader loader,Object category,Object id,Object input,Object output,Object tool,int wear){super(loader);this.category=category;this.id=id;this.input=input;this.output=output;this.tool=tool;this.wear=wear;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of(tool);case "getOutputs"->List.of(output);case "getDisplayWidth"->134;case "getDisplayHeight"->42;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("Use the original saw on the already placed input block. The same position changes shape; no inventory stack is created.","Required saw loses "+wear+" durability per successful use. No fixed processing time, fuel or item output.","The icons identify canonical block shapes; player facing sets world rotation. To obtain an item, harvest the resulting block according to normal drop rules.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"In world: "+wear+" durability"),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,17),required=call(h,holder,"addSlot",pos,tool,25,17),out=call(h,holder,"addSlot",pos,output,105,14);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,17);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,required,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,57,17,24,17);
        }
    }

    private static final class BurningFurnaceDisplay extends Api implements InvocationHandler{
        final Object category,id,input,fuel,output;final List<BurningFuel> fuels;final boolean portable;
        BurningFurnaceDisplay(ClassLoader loader,Object category,Object id,Object input,Object fuel,Object output,List<BurningFuel> fuels,boolean portable){super(loader);this.category=category;this.id=id;this.input=input;this.fuel=fuel;this.output=output;this.fuels=fuels;this.portable=portable;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of(fuel);case "getOutputs"->List.of(output);case "getDisplayWidth"->134;case "getDisplayHeight"->61;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=new ArrayList<>(List.of("200 burning ticks (10 seconds) with uninterrupted usable heat and room for the result.","Fuel heat is consumed while the fire burns, including idle time. Unused burn may carry over to another operation.","Verified original fuel examples, duration per item, not a fixed fuel count per batch. Other installed mods may provide additional fuels."));
            if(portable)notes.addFirst("Equip the Smelt Pack in the back slot and use its three inventory furnace slots. Unequipping drops the actual slot contents and resets the pack heat.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Input"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Fuel"),1,30,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,11),f=call(h,holder,"addSlot",pos,fuel,1,41),out=call(h,holder,"addSlot",pos,output,105,19);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,f,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            for(int duration:fuels.stream().map(BurningFuel::ticks).distinct().sorted().toList()){
                call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,duration+" burn ticks per item; cold minimum "+((200+duration-1)/duration)+" if this is the only fuel"));
                List<String> names=fuels.stream().filter(option->option.ticks()==duration).map(option->option.stack().getDisplayName()).distinct().toList();
                for(int i=0;i<names.size();i+=3)call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,String.join(", ",names.subList(i,Math.min(i+3,names.size())))));
            }
            for(BurningFuel option:fuels)if(option.remainder()!=null)call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,option.stack().getDisplayName()+" -> "+option.remainder().getDisplayName()+" returned, "+option.ticks()+" burn ticks"));
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},54,26,10000);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,54,26,24,17);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
        }
    }

    private static final class GrillDisplay extends Api implements InvocationHandler{
        final Object category,id,input,grill,food,cobble;final int ticks;
        GrillDisplay(ClassLoader loader,Object category,Object id,Object input,Object grill,Object food,Object cobble,int ticks){super(loader);this.category=category;this.id=id;this.input=input;this.grill=grill;this.food=food;this.cobble=cobble;this.ticks=ticks;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input,grill);case "getCatalysts"->List.of();case "getOutputs"->List.of(food,cobble);case "getDisplayWidth"->160;case "getDisplayHeight"->61;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("Place one single-use Grill in the world and put one input item in it. The block above must stay empty.","100 cooking ticks (5 seconds) without obstruction. No additional fuel required; keep the optional second slot empty, since the original consumes an item there if filled.","The Grill is destroyed and drops exactly one cooked food and one cobblestone into the world. The displayed Grill is consumed, not a reusable catalyst or a normal inventory craft.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Input"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Consumed grill"),1,30,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"World drops"),105,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,11),g=call(h,holder,"addSlot",pos,grill,1,41),out=call(h,holder,"addSlot",pos,food,105,19),by=call(h,holder,"addSlot",pos,cobble,132,19);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,g,out,by))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},61,26,ticks*50);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,61,26,24,17);
            for(Object cell:List.of(out,by)){call(slot,cell,"large",new Class<?>[]{boolean.class},true);call(slot,cell,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);}
        }
    }

    private static final class AlchemyStationDisplay extends Api implements InvocationHandler{
        private static final int[][] POS={{4,4},{58,4},{22,13},{40,13},{13,31},{31,31},{49,31},{22,49},{40,49},{4,58},{58,58}};
        final Object category,id,output;final List<Object> inputs;
        AlchemyStationDisplay(ClassLoader loader,Object category,Object id,List<Object> inputs,Object output){super(loader);this.category=category;this.id=id;this.inputs=inputs;this.output=output;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->inputs;case "getCatalysts"->List.of();case "getOutputs"->List.of(output);case "getDisplayWidth"->135;case "getDisplayHeight"->80;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            String note="Use the Alchemy Station's eleven arranged slots exactly as shown. Its hidden twelfth matrix cell stays empty. This recipe cannot be made in a standard 3x3 table; place ingredients manually.";
            Object tip=literal.invoke(null,note);
            for(int i=0;i<POS.length;i++){Object cell=call(h,holder,"addSlot",pos,inputs.get(i),POS[i][0],POS[i][1]);call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),79,33);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),79,33,24,17);
            Object out=call(h,holder,"addSlot",pos,output,107,31);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);
        }
    }

    private static final class MicrowaveDisplay extends Api implements InvocationHandler{
        final Object category,id,input,fuel,output;final int ticks;final List<Fuel> fuels;
        MicrowaveDisplay(ClassLoader loader,Object category,Object id,Object input,Object fuel,Object output,int ticks,List<Fuel> fuels){super(loader);this.category=category;this.id=id;this.input=input;this.fuel=fuel;this.output=output;this.ticks=ticks;this.fuels=fuels;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of(fuel);case "getOutputs"->List.of(output);case "getDisplayWidth"->134;case "getDisplayHeight"->61;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("120 powered processing ticks (6 seconds), with usable charge and room for the result.","Fuel adds stored charge when empty. Charge is not spent while the machine is idle or unable to process.","Fuel quantities shown per item; unused stored charge carries over, not a fixed fuel count per batch.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Input"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Stored charge"),1,30,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,11),f=call(h,holder,"addSlot",pos,fuel,1,41),out=call(h,holder,"addSlot",pos,output,105,19);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,f,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            for(Fuel option:fuels)call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,option.stack().getDisplayName()+": "+option.ticks()+" charge ticks per item"));
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},54,26,ticks*50);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,54,26,24,17);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
        }
    }

    private static final class ExtractorDisplay extends Api implements InvocationHandler{
        final Object category,id,input,fuel;final List<Object> outputs;final int ticks;final List<Fuel> fuels;
        ExtractorDisplay(ClassLoader loader,Object category,Object id,Object input,Object fuel,List<Object> outputs,int ticks,List<Fuel> fuels){super(loader);this.category=category;this.id=id;this.input=input;this.fuel=fuel;this.outputs=outputs;this.ticks=ticks;this.fuels=fuels;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of(fuel);case "getOutputs"->outputs;case "getDisplayWidth"->134;case "getDisplayHeight"->61;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("Consumes one displayed input and produces all displayed outputs together in separate source slots.","180 burning ticks (9 seconds) with uninterrupted usable heat and room for every required output.","Unused burn time carries over. Fuel examples are per item, not a fixed number consumed in each batch.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Input"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Fuel"),1,30,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,outputs.size()==2?"Both outputs":"Output"),79,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,11),f=call(h,holder,"addSlot",pos,fuel,1,41);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,f))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            for(String note:LegacyMachineRecipes.fuelDescriptions(fuels))call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,note));
            for(int duration:fuels.stream().map(Fuel::ticks).distinct().sorted().toList())call(slot,f,"appendTooltip",new Class<?>[]{text},literal.invoke(null,duration+" burn ticks per item; cold minimum "+((ticks+duration-1)/duration)+" if this is the only fuel"));
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},42,26,ticks*50);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,42,26,24,17);
            for(int i=0;i<outputs.size();i++){Object out=call(h,holder,"addSlot",pos,outputs.get(i),79+i*27,18);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);for(Object tip:tips)call(slot,out,"appendTooltip",new Class<?>[]{text},tip);}
        }
    }




    private static final class AdvancedDisplay extends Api implements InvocationHandler{
        final Object category,id,input,output;final String state;final int fullTicks,outputSlots;final boolean inheritedTick;
        AdvancedDisplay(ClassLoader loader,Object category,Object id,Object input,Object output,String state,int fullTicks,int outputSlots,boolean inheritedTick){super(loader);this.category=category;this.id=id;this.input=input;this.output=output;this.state=state;this.fullTicks=fullTicks;this.outputSlots=outputSlots;this.inheritedTick=inheritedTick;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of();case "getOutputs"->List.of(output);case "getDisplayWidth"->134;case "getDisplayHeight"->42;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=new ArrayList<>(List.of("Consumes one displayed item and produces the displayed amount when powered, with room in "+(outputSlots==3?"one of the three output slots.":"the output slot."),"Variable "+state+" rises with energy and processable input or a redstone signal; otherwise it decays. No fixed processing duration.","At maximum "+state+" (10000) with sufficient energy, from zero progress: "+fullTicks+" ticks; cold starts take longer.","While maintaining/ramping "+state+": 1 EU/t; additional 15 EU/t while able to process. Requires power; no fixed EU cost per batch."));
            if(inheritedTick)notes.add("This original Mango port also runs the inherited IC2 loop: another 1 EU/t when processable, and a separate operation at 10000 inherited progress ticks.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Variable "+state+"; requires EU"),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,16),out=call(h,holder,"addSlot",pos,output,105,14);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,16);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            List<Object> tips=new ArrayList<>();for(String note:notes){Object tip=literal.invoke(null,note);tips.add(tip);for(Object cell:List.of(in,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,57,16,24,17);
        }
    }

    private static final class RecyclerDisplay extends Api implements InvocationHandler{
        final Object category,id,group,output;final int ticks,eu,denom,count;
        RecyclerDisplay(ClassLoader loader,Object category,Object id,Object group,Object output,int ticks,int eu,int denom,int count){super(loader);this.category=category;this.id=id;this.group=group;this.output=output;this.ticks=ticks;this.eu=eu;this.denom=denom;this.count=count;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(group);case "getCatalysts"->List.of();case "getOutputs"->List.of(output);case "getDisplayWidth"->112;case "getDisplayHeight"->40;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=List.of("One accepted input is consumed per attempt, regardless of the result; no container remainder.","1 in "+denom+" chance (12.5%) to make one Scrap; 7 in 8 attempts make nothing. Sticks and Scrap are rejected.",ticks+" powered ticks at "+eu+" EU/t ("+(ticks*eu)+" EU per attempt). Requires room for Scrap even on a failed roll.",count+" source-confirmed alternatives from the current visible recipe-browser index; not a guessed exhaustive list of every possible stack.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"12.5% Scrap chance"),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,group,1,16);for(String note:notes)call(slot,in,"appendTooltip",new Class<?>[]{text},literal.invoke(null,note));
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},40,16,ticks*50);
            List<Object> tips=new ArrayList<>();for(String note:notes)tips.add(literal.invoke(null,note));call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,40,16,24,17);
            Object out=call(h,holder,"addSlot",pos,output,83,12);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);for(String note:notes)call(slot,out,"appendTooltip",new Class<?>[]{text},literal.invoke(null,note));
        }
    }


    private static final class FillerPatternDisplay extends Api implements InvocationHandler{
        final Object category,id;final List<Object> grid,templates;final String title,action,key;
        FillerPatternDisplay(ClassLoader loader,Object category,Object id,List<Object> grid,List<Object> templates,String title,String action,String key){super(loader);this.category=category;this.id=id;this.grid=grid;this.templates=templates;this.title=title;this.action=action;this.key=key;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of();case "getCatalysts"->templates;case "getOutputs"->List.of();case "getDisplayWidth"->160;case "getDisplayHeight"->66;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            List<String> notes=new ArrayList<>(List.of("Reusable 3x3 pattern; bricks and glass are NOT consumed.","Fill the Filler's pattern slots 0-8 as shown; leave blank cells empty.","Mark a bounded area and power the Filler. Each work step requests 25 BuildCraft energy; total time and energy depend on the world.","No crafted item output."));
            if(!key.equals("clear"))notes.add("Supply placement blocks in material slots 9 and above. These blocks, not the pattern, are consumed when placed.");
            if(key.equals("clear"))notes.add("Clears the marked region; protected blocks may remain.");
            if(key.equals("fill"))notes.add("Fill all empty/soft cells inside the marked box.");
            if(key.equals("walls"))notes.add("Build the six outer faces, including floor and ceiling, leaving the interior hollow.");
            if(key.equals("flatten"))notes.add("Levels the marked footprint by filling holes below the marker plane and clearing above it.");
            if(key.equals("pyramid")||key.equals("stairs"))notes.add("Orientation/shape depends on the Filler position relative to the marked area.");
            List<Object> tips=new ArrayList<>();for(String note:notes)tips.add(literal.invoke(null,note));
            for(int i=0;i<9;i++){Object cell=call(h,holder,"addSlot",pos,grid.get(i),(i%3)*18,(i/3)*18+10);call(slot,cell,"catalyst",new Class<?>[]{boolean.class},true);for(Object tip:tips)call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,title+" pattern"),60,1,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,action),60,15,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"25 energy/work"),60,32,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Not consumed"),60,47,0x404040,false);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,58,0,102,64);
        }
    }

    private static final class MassFabricatorDisplay extends Api implements InvocationHandler{
        final Object category,id,output,amplifier;
        private static final List<String> ENERGY=List.of("One UU-Matter costs 1,000,000 internal EU. Without amplification, 1,000,000 external EU are needed from an empty buffer.","Variable processing time: depends on incoming power and amplifier charge, not a fixed duration.","Accepts packets up to 512 EU; internal buffer capacity 1,100,000 EU. Generation requires output room; excess retained charge may carry over.");
        private static final List<String> AMPLIFIER=List.of("Optional scrap amplifier (not a required recipe input). Consumed when stored amplifier is below 1,000; one scrap adds 5,000 amplifier charge.","For incoming EU, up to the stored amplifier is consumed at one charge per incoming EU and adds five bonus internal EU each (up to sixfold total).", "Actual scrap consumption and external EU depend on incoming packets and stored charge; no fixed per-batch amount.");
        MassFabricatorDisplay(ClassLoader loader,Object category,Object id,Object output,Object amplifier){super(loader);this.category=category;this.id=id;this.output=output;this.amplifier=amplifier;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of();case "getCatalysts"->List.of(amplifier);case "getOutputs"->List.of(output);case "getDisplayWidth"->138;case "getDisplayHeight"->54;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Method literal=text.getMethod("literal",String.class);Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"1,000,000 internal EU"),1,0,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Variable processing time"),1,12,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Optional"),22,34,0x404040,false);
            Object scrap=call(h,holder,"addSlot",pos,amplifier,1,29);
            for(String tip:AMPLIFIER)call(slot,scrap,"appendTooltip",new Class<?>[]{text},literal.invoke(null,tip));
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),81,29);
            List<Object> tips=new ArrayList<>();for(String tip:ENERGY)tips.add(literal.invoke(null,tip));for(String tip:AMPLIFIER)tips.add(literal.invoke(null,tip));
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},tips,81,29,24,17);
            Object out=call(h,holder,"addSlot",pos,output,111,27);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            for(String tip:ENERGY)call(slot,out,"appendTooltip",new Class<?>[]{text},literal.invoke(null,tip));
        }
    }

    private static final class BeePresserDisplay extends Api implements InvocationHandler {
        final Object category,id,input;final List<Object> outputs;
        BeePresserDisplay(ClassLoader l,Object category,Object id,Object input,List<Object> outputs){super(l);this.category=category;this.id=id;this.input=input;this.outputs=List.copyOf(outputs);}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of();case "getOutputs"->outputs;case "getDisplayWidth"->120;case "getDisplayHeight"->58;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Object tip=text.getMethod("literal",String.class).invoke(null,"125 active pressing ticks. Both displayed results are produced together; keep output slots free. The original process does not require fuel.");Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addSlot",pos,input,2,20);
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},36,23,6250);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),36,23,24,17);
            for(int i=0;i<outputs.size();i++){Object out=call(h,holder,"addSlot",pos,outputs.get(i),80,outputs.size()==1?20:3+i*27);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);}
        }
    }

    private static final class FossilRandomDisplay extends Api implements InvocationHandler {
        final Object category,id,input,output,fuel;final int ticks;final float chance;final String note;final List<String> fuels;
        FossilRandomDisplay(ClassLoader l,Object category,Object id,Object input,Object output,Object fuel,int ticks,float chance,String note,List<String> fuels){super(l);this.category=category;this.id=id;this.input=input;this.output=output;this.fuel=fuel;this.ticks=ticks;this.chance=chance;this.note=note;this.fuels=List.copyOf(fuels);}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->fuel==null?List.of():List.of(fuel);case "getOutputs"->List.of(output);case "getDisplayWidth"->144;case "getDisplayHeight"->fuel==null?40:62;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);
            Object tip=literal.invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,String.format(java.util.Locale.ROOT,"%.2f%% chance",chance*100)),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,13),out=call(h,holder,"addSlot",pos,output,110,12);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            for(Object cell:List.of(in,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},57,15,ticks*50);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),57,15,24,17);
            if(fuel!=null){Object cell=call(h,holder,"addSlot",pos,fuel,1,37);call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);for(String s:fuels)call(slot,cell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,s));}
        }
    }

    private static final class BeehiveDisplay extends Api implements InvocationHandler {
        final Object category,id,queen,output;final float chance;
        BeehiveDisplay(ClassLoader l,Object category,Object id,Object queen,Object output,float chance){super(l);this.category=category;this.id=id;this.queen=queen;this.output=output;this.chance=chance;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of();case "getCatalysts"->List.of(queen);case "getOutputs"->List.of(output);case "getDisplayWidth"->144;case "getDisplayHeight"->48;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);
            Object tip=literal.invoke(null,"Keep a reusable Queen Bee in the hive's designated queen slot. Each cycle produces exactly one mutually exclusive random result if a storage slot is empty. Timing varies with the original same-height flower/hive scan. Base calculation starts at 3500 ticks; each eligible flower multiplies by 0.95 and each hive divides by 0.85. No bee or material is consumed.");
            Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,Math.round(chance*100)+"% chance"),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,queen,1,16),out=call(h,holder,"addSlot",pos,output,110,15);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            for(Object cell:List.of(in,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,17);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),57,17,24,17);
        }
    }

    private static final class BtwSawDisplay extends Api implements InvocationHandler {
        final Object category,id,input;final List<Object> outputs;final String note;
        BtwSawDisplay(ClassLoader l,Object category,Object id,Object input,List<Object> outputs,String note){super(l);this.category=category;this.id=id;this.input=input;this.outputs=List.copyOf(outputs);this.note=note;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of();case "getOutputs"->outputs;case "getDisplayWidth"->120;case "getDisplayHeight"->58;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Object tip=text.getMethod("literal",String.class).invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addSlot",pos,input,2,20);
            var texture=cls("render.EmiTexture");call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),36,23);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),36,23,24,17);
            for(int i=0;i<outputs.size();i++){Object out=call(h,holder,"addSlot",pos,outputs.get(i),80,outputs.size()==1?20:3+i*27);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);}
        }
    }

    private static final class MoaHatchDisplay extends Api implements InvocationHandler {
        final Object category,id,egg,fuel;final String name;final int jumps;
        MoaHatchDisplay(ClassLoader l,Object category,Object id,Object egg,Object fuel,String name,int jumps){super(l);this.category=category;this.id=id;this.egg=egg;this.fuel=fuel;this.name=name;this.jumps=jumps;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(egg,fuel);case "getCatalysts"->List.of();case "getOutputs"->List.of();case "getDisplayWidth"->170;case "getDisplayHeight"->66;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Method literal=text.getMethod("literal",String.class);
            Object note=literal.invoke(null,"One "+name+" baby Moa hatches into the world (not an item). Takes 6000 powered incubation ticks; each Ambrosium Torch provides 1000 ticks, so six torches for a fresh uninterrupted hatch. Existing charge can be reused.");
            Class<?>[] pos={ing,int.class,int.class};
            Object in=call(h,holder,"addSlot",pos,egg,1,4),torches=call(h,holder,"addSlot",pos,fuel,1,30);
            for(Object cell:List.of(in,torches))call(slot,cell,"appendTooltip",new Class<?>[]{text},note);
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},34,16,300000);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(note),34,16,24,17);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,name+" baby Moa"),62,9,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Entity, "+jumps+" jumps"),62,25,0x404040,false);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Not an item"),62,41,0x404040,false);
        }
    }

    private static final class FisherDisplay extends Api implements InvocationHandler {
        final Object category,id;final List<Object> input,output;final String label,note;
        FisherDisplay(ClassLoader l,Object category,Object id,List<Object> input,List<Object> output,String label,String note){super(l);this.category=category;this.id=id;this.input=List.copyOf(input);this.output=List.copyOf(output);this.label=label;this.note=note;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->input;case "getCatalysts"->List.of();case "getOutputs"->output;case "getDisplayWidth"->160;case "getDisplayHeight"->82;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader),texture=cls("render.EmiTexture");Method literal=text.getMethod("literal",String.class);
            Object tip=literal.invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,label),1,0,0x404040,false);
            for(int i=0;i<input.size();i++){Object in=call(h,holder,"addSlot",pos,input.get(i),2,18+i*20);call(slot,in,"appendTooltip",new Class<?>[]{text},tip);}
            if(input.isEmpty())call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"No item input"),1,25,0x404040,false);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),75,28);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),67,17,40,36);
            for(int i=0;i<output.size();i++){Object out=call(h,holder,"addSlot",pos,output.get(i),123,14+i*21);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);}
        }
    }

    private static final class AlchemyChestDisplay extends Api implements InvocationHandler {
        final Object category,id,input,output,gem;final int charge;final String note;
        AlchemyChestDisplay(ClassLoader l,Object category,Object id,Object input,Object output,Object gem,int charge,String note){super(l);this.category=category;this.id=id;this.input=input;this.output=output;this.gem=gem;this.charge=charge;this.note=note;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(input);case "getCatalysts"->List.of(gem);case "getOutputs"->List.of(output);case "getDisplayWidth"->144;case "getDisplayHeight"->66;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);
            Object tip=literal.invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Min. gem charge: "+charge),1,0,0x404040,false);
            Object in=call(h,holder,"addSlot",pos,input,1,16),required=call(h,holder,"addSlot",pos,gem,1,39),out=call(h,holder,"addSlot",pos,output,110,15);
            call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            for(Object cell:List.of(in,required,out))call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,17);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),57,17,24,17);
        }
    }

    private static final class ForestryAssemblyDisplay extends Api implements InvocationHandler {
        final Object category,id,carton,output;final List<Object> inputs,grid;final String note;final boolean machine;
        ForestryAssemblyDisplay(ClassLoader l,Object category,Object id,List<Object> inputs,List<Object> grid,Object carton,Object output,String note,boolean machine){super(l);this.category=category;this.id=id;this.inputs=List.copyOf(inputs);this.grid=new ArrayList<>(grid);this.carton=carton;this.output=output;this.note=note;this.machine=machine;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->inputs;case "getCatalysts"->List.of();case "getOutputs"->List.of(output);case "getDisplayWidth"->125;case "getDisplayHeight"->machine?76:40;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Object tip=text.getMethod("literal",String.class).invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            for(int i=0;i<grid.size();i++){if(grid.get(i)==null)continue;Object cell=call(h,holder,"addSlot",pos,grid.get(i),machine?(i%3)*18:18,machine?(i/3)*18:11);call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            if(machine){Object box=call(h,holder,"addSlot",pos,carton,18,56);call(slot,box,"appendTooltip",new Class<?>[]{text},tip);}
            int y=machine?24:11;call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),62,y);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),62,y,24,17);
            Object out=call(h,holder,"addSlot",pos,output,95,y-4);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);
        }
    }
    private static final class BtwPrivateDisplay extends Api implements InvocationHandler {
        final Object category,id,output;final List<Object> inputs,cells;final int width;final String note;
        BtwPrivateDisplay(ClassLoader l,Object category,Object id,List<Object> inputs,List<Object> cells,Object output,int width,String note){super(l);this.category=category;this.id=id;this.inputs=List.copyOf(inputs);this.cells=new ArrayList<>(cells);this.output=output;this.width=width;this.note=note;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->inputs;case "getCatalysts"->List.of();case "getOutputs"->List.of(output);case "getDisplayWidth"->125;case "getDisplayHeight"->66;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);
        };}
        void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Object tip=text.getMethod("literal",String.class).invoke(null,note);Class<?>[] pos={ing,int.class,int.class};
            for(int i=0;i<cells.size();i++){if(cells.get(i)==null)continue;Object cell=call(h,holder,"addSlot",pos,cells.get(i),(i%width)*18,(i/width)*18);call(slot,cell,"appendTooltip",new Class<?>[]{text},tip);}
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),62,24);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(tip),62,24,24,17);
            Object out=call(h,holder,"addSlot",pos,output,95,20);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},tip);
        }
    }






    public static List<?> filterStationIntegrationGateIndex(Object stack,List<?> original,boolean input){
        if(stack==null||original==null||original.isEmpty())return null;
        try{
            var owner=com.legacybridge.BridgeRuntime.ownerOfClass("net.danygames2014.buildcraft.item.GateItem");
            if(owner==null||!owner.active()||!"buildcraft".equals(owner.id)||!"babric".equals(owner.kind)||owner.classLoader!=com.legacybridge.LegacyClassLoader.sharedOrNull())return null;
            Class<?> type=Class.forName("dev.emi.emi.api.stack.EmiStack",false,stack.getClass().getClassLoader());
            if(!type.isInstance(stack)||!(type.getMethod("getItemStack").invoke(stack) instanceof ItemStack query)||query.getItem()==null||!query.getItem().getClass().getName().equals("net.danygames2014.buildcraft.item.GateItem")||query.getItem().getClass().getClassLoader()!=owner.classLoader)return null;
            List<Object> filtered=null;
            for(int i=0;i<original.size();i++){
                Object entry=original.get(i);boolean accept=true;
                if(entry!=null&&Proxy.isProxyClass(entry.getClass())&&Proxy.getInvocationHandler(entry) instanceof StationBuildcraftIntegrationDisplay row){
                    ItemStack expected=input?row.gatePhysical:row.outputPhysical;
                    accept=query.getItem()==expected.getItem()&&query.getMetadata()==expected.getMetadata()&&Objects.equals(query.getData(),expected.getData());
                }
                if(!accept&&filtered==null)filtered=new ArrayList<>(original.subList(0,i));
                if(accept&&filtered!=null)filtered.add(entry);
            }
            return filtered==null?null:List.copyOf(filtered);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return null;}
    }

    private static final class StationBuildcraftIntegrationDisplay extends Api implements InvocationHandler {
        final Object category,id,gate,chip,output,laser;final int energy;final String expansion,prior;final ItemStack gatePhysical,outputPhysical;
        StationBuildcraftIntegrationDisplay(ClassLoader loader,Object category,Object id,Object gate,Object chip,Object output,Object laser,int energy,String expansion,String prior,ItemStack gatePhysical,ItemStack outputPhysical){super(loader);this.category=category;this.id=id;this.gate=gate;this.chip=chip;this.output=output;this.laser=laser;this.energy=energy;this.expansion=expansion;this.prior=prior;this.gatePhysical=gatePhysical.copy();this.outputPhysical=outputPhysical.copy();}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(gate,chip);case "getOutputs"->List.of(output);case "getCatalysts"->List.of(laser);
            case "getDisplayWidth"->180;case "getDisplayHeight"->76;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);};}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture");Class<?> text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);
            Class<?>[] pos={ing,int.class,int.class};
            Object explanation=literal.invoke(null,"Exact representative gate NBT only. Actual table accepts any gate without this expansion and preserves existing expansions and other data.");
            Object threshold=literal.invoke(null,"Laser energy: "+energy);Object added=literal.invoke(null,"Adds: "+expansion);Object previous=literal.invoke(null,prior==null?"Example: blank gate":"Example: already has "+prior.substring(prior.indexOf(':')+1));
            Object a=call(h,holder,"addSlot",pos,gate,3,13),b=call(h,holder,"addSlot",pos,chip,25,13);
            call(slot,a,"appendTooltip",new Class<?>[]{text},explanation);call(slot,b,"appendTooltip",new Class<?>[]{text},literal.invoke(null,"One chip is consumed."));
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,14);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(threshold,explanation),57,14,24,17);
            Object out=call(h,holder,"addSlot",pos,output,109,8);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);call(slot,out,"appendTooltip",new Class<?>[]{text},added);call(slot,out,"appendTooltip",new Class<?>[]{text},explanation);
            Object power=call(h,holder,"addSlot",pos,laser,157,13);call(slot,power,"catalyst",new Class<?>[]{boolean.class},true);call(slot,power,"appendTooltip",new Class<?>[]{text},literal.invoke(null,"Laser is not consumed. Duration depends on supplied energy."));
            for(Object[] line:new Object[][]{{previous,0},{added,37},{threshold,49},{literal.invoke(null,"Existing data preserved"),61}})call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},line[0],3,(Integer)line[1],0x404040,false);
        }
    }

    private static final class StationBuildcraftRefineryDisplay extends Api implements InvocationHandler {
        final Object category,id,output;final List<Object> inputs;final com.legacybridge.bridge.LegacyStationBuildcraftRefinery.Row source;
        StationBuildcraftRefineryDisplay(ClassLoader loader,Object category,Object id,List<Object> inputs,Object output,com.legacybridge.bridge.LegacyStationBuildcraftRefinery.Row source){super(loader);this.category=category;this.id=id;this.inputs=inputs;this.output=output;this.source=source;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->inputs;case "getOutputs"->List.of(output);case "getCatalysts"->List.of();
            case "getDisplayWidth"->180;case "getDisplayHeight"->76+10*Math.max(0,source.inputs().size()-1);case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(proxy,args[0]);yield null;}default->fallback(proxy,method,args);};}
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ingredient=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture");Class<?> text=Class.forName("net.minecraft.text.Text",false,loader);Method literal=text.getMethod("literal",String.class);
            Class<?>[] pos={ingredient,int.class,int.class};
            for(int i=0;i<inputs.size();i++){
                var src=source.inputs().get(i);Object cell=call(h,holder,"addSlot",pos,inputs.get(i),3+i*21,12);call(slot,cell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,src.sourceId()+" : "+src.milliBuckets()+" mB consumed from tank"));
            }
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),57,13);
            Object out=call(h,holder,"addSlot",pos,output,110,7);call(slot,out,"large",new Class<?>[]{boolean.class},true);call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            call(slot,out,"appendTooltip",new Class<?>[]{text},literal.invoke(null,source.output().sourceId()+" : "+source.output().milliBuckets()+" mB into output tank"));
            Object timing=literal.invoke(null,"Cycle cadence: "+source.cadenceTicks()+" tick(s)");Object power=literal.invoke(null,"Energy: "+source.energyPerCycle()+" MJ / cycle");
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(timing,power,literal.invoke(null,"Needs sufficient fluid, energy and output capacity. Buckets are not consumed.")),57,13,24,17);
            int y=34;for(var src:source.inputs()){call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Input: "+src.sourceId()+" "+src.milliBuckets()+" mB"),3,y,0x404040,false);y+=10;}
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Output: "+source.output().sourceId()+" "+source.output().milliBuckets()+" mB"),3,y,0x404040,false);y+=10;
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},power,3,y,0x404040,false);y+=10;call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},timing,3,y,0x404040,false);
        }
    }

    private static final class StationBuildcraftEngineFluidDisplay extends Api implements InvocationHandler {
        final Object category,id,fluid;final List<String> lines;final String notes;
        StationBuildcraftEngineFluidDisplay(ClassLoader loader,Object category,Object id,Object fluid,List<String> lines,String notes){super(loader);this.category=category;this.id=id;this.fluid=fluid;this.lines=lines;this.notes=notes;}
        public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{return switch(method.getName()){
            case "getCategory"->category;case "getId"->id;case "getInputs"->List.of(fluid);case "getOutputs","getCatalysts"->List.of();
            case "getDisplayWidth"->190;case "getDisplayHeight"->lines.size()*11+25;case "supportsRecipeTree"->false;case "hideCraftable"->true;
            case "addWidgets"->{widgets(args[0]);yield null;}default->fallback(proxy,method,args);};}
        private void widgets(Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ingredient=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),text=Class.forName("net.minecraft.text.Text",false,loader);
            Method literal=text.getMethod("literal",String.class);
            Object cell=call(h,holder,"addSlot",new Class<?>[]{ingredient,int.class,int.class},fluid,2,2);
            call(slot,cell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,"1 mB reference, not a bucket ingredient"));
            call(slot,cell,"appendTooltip",new Class<?>[]{text},literal.invoke(null,notes));
            int y=24;for(String line:lines){call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,line),2,y,0x404040,false);y+=11;}
        }
    }

    private static final class StationBuildcraftAssemblyDisplay extends Api implements InvocationHandler {
        final Object category,id,output,laser;
        final List<Object> inputs;
        final int laserEnergy,height;
        StationBuildcraftAssemblyDisplay(ClassLoader loader,Object category,Object id,List<Object> inputs,Object output,Object laser,int laserEnergy){
            super(loader);this.category=category;this.id=id;this.inputs=inputs;this.output=output;this.laser=laser;this.laserEnergy=laserEnergy;
            this.height=Math.max(68,18*((inputs.size()+3)/4)+39);
        }
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            return switch(method.getName()){
                case "getCategory"->category;
                case "getId"->id;
                case "getInputs"->inputs;
                case "getCatalysts"->List.of(laser);
                case "getOutputs"->List.of(output);
                case "getDisplayWidth"->158;
                case "getDisplayHeight"->height;
                case "supportsRecipeTree"->false;
                case "hideCraftable"->true;
                case "addWidgets"->{widgets(proxy,args[0]);yield null;}
                default->fallback(proxy,method,args);
            };
        }
        private void widgets(Object proxy,Object holder)throws ReflectiveOperationException{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget"),texture=cls("render.EmiTexture");
            Class<?> text=Class.forName("net.minecraft.text.Text",false,loader);
            Method literal=text.getMethod("literal",String.class);
            Class<?>[] pos={ing,int.class,int.class};
            Object threshold=literal.invoke(null,"Laser energy: "+laserEnergy);
            Object rate=literal.invoke(null,"Actual duration depends on supplied laser energy; not a fixed number of ticks.");
            Object separate=literal.invoke(null,"Supply each listed ingredient in a separate input slot.");
            Object delivered=literal.invoke(null,"Source does not consume the laser; power one or more lasers.");
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},literal.invoke(null,"Inputs"),1,0,0x404040,false);
            for(int i=0;i<inputs.size();i++){
                Object cell=call(h,holder,"addSlot",pos,inputs.get(i),1+(i%4)*18,12+(i/4)*18);
                call(slot,cell,"appendTooltip",new Class<?>[]{text},separate);
            }
            int arrowY=12+9*((inputs.size()+3)/4-1);
            call(h,holder,"addTexture",new Class<?>[]{texture,int.class,int.class},texture.getField("EMPTY_ARROW").get(null),78,arrowY);
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},List.of(threshold,rate),78,arrowY,24,17);
            Object out=call(h,holder,"addSlot",pos,output,128,Math.max(1,arrowY-5));
            call(slot,out,"large",new Class<?>[]{boolean.class},true);
            call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            call(slot,out,"appendTooltip",new Class<?>[]{text},threshold);
            Object power=call(h,holder,"addSlot",pos,laser,136,height-22);
            call(slot,power,"catalyst",new Class<?>[]{boolean.class},true);
            call(slot,power,"appendTooltip",new Class<?>[]{text},delivered);
            call(slot,power,"appendTooltip",new Class<?>[]{text},rate);
            call(h,holder,"addText",new Class<?>[]{text,int.class,int.class,int.class,boolean.class},threshold,1,height-12,0x404040,false);
        }
    }

    private static final class Display extends Api implements InvocationHandler {
        final Object category,output,fuel,reusable,bonus;
        final List<Object> inputs;
        final Object id;
        final int ticks;
        final List<Fuel> fuelOptions;
        final String note;
        final boolean passive,energyStorage,variableLight,waterCharge,templateLocus,stokedHeat;
        Display(ClassLoader loader,Object category,Object id,List<Object> inputs,Object output,Object fuel,List<Fuel> fuelOptions,int ticks,String note,boolean passive,boolean energyStorage,boolean variableLight,boolean waterCharge,boolean templateLocus,boolean stokedHeat,Object reusable,Object bonus){
            super(loader);this.category=category;this.id=id;this.inputs=inputs;this.output=output;this.fuel=fuel;this.fuelOptions=fuelOptions;this.ticks=ticks;this.note=note;this.passive=passive;this.energyStorage=energyStorage;this.variableLight=variableLight;this.waterCharge=waterCharge;this.templateLocus=templateLocus;this.stokedHeat=stokedHeat;this.reusable=reusable;this.bonus=bonus;
        }
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{
            return switch(method.getName()){
                case "getCategory"->category;
                case "getId"->id;

                case "getInputs"->inputs;
                case "getCatalysts"->reusable!=null?(fuel==null?List.of(reusable):List.of(fuel,reusable)):fuel==null?List.of():List.of(fuel);
                case "getOutputs"->bonus==null?List.of(output):List.of(output,bonus);
                case "getDisplayWidth"->100;
                case "getDisplayHeight"->bonus!=null?52:inputs.size()>1?68:fuel==null&&reusable==null?28:46;
                case "supportsRecipeTree"->fuel==null&&inputs.size()==1;
                case "addWidgets"->{widgets(proxy,args[0]);yield null;}
                default->fallback(proxy,method,args);
            };
        }
        private void widgets(Object proxy,Object holder)throws Exception{
            Class<?> h=cls("widget.WidgetHolder"),ing=cls("stack.EmiIngredient"),slot=cls("widget.SlotWidget");
            Class<?>[] positions={ing,int.class,int.class};
            Class<?> text=Class.forName("net.minecraft.text.Text",false,loader);
            boolean multiple=inputs.size()>1;
            for(int i=0;i<inputs.size();i++){
                Object cell=call(h,holder,"addSlot",positions,inputs.get(i),multiple?(i%2)*20:0,multiple?(i/2)*20:fuel==null?5:1);
                if(!note.isBlank())call(slot,cell,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},note));
            }
            if(fuel!=null){
                Object f=call(h,holder,"addSlot",positions,fuel,multiple&&!waterCharge?10:0,multiple?46:23);
                for(String description:templateLocus?List.of("Mobius Fuel: 10240 burn units per item, variable charged consumption", "Keep an additional reserve in the fuel slot or buffer"):waterCharge?List.of("Shared water charge, not a fixed per-batch fuel", "Water Bucket: 14400 charge ticks, empty bucket returned", "Ice: 28800 charge ticks, consumed", "Evertide Amulet: reusable 14400 charge ticks"):energyStorage?List.of("Adjacent energy storage (not consumed)"):LegacyMachineRecipes.fuelDescriptions(fuelOptions))
                    call(slot,f,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},description));
                if(!note.isBlank())call(slot,f,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},note));
            }
            if(reusable!=null){
                Object cell=call(h,holder,"addSlot",positions,reusable,templateLocus?0:20,templateLocus?1:multiple?46:23);
                call(slot,cell,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},templateLocus?"Required original template (not consumed)":fuel==null?"Required reusable component (not consumed)":"Required in lava slot (not consumed)"));
                if(!note.isBlank())call(slot,cell,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},note));
            }
            int arrowX=multiple?44:33,arrowY=multiple?23:fuel==null?6:15;
            call(h,holder,"addFillingArrow",new Class<?>[]{int.class,int.class,int.class},arrowX,arrowY,ticks*50);
            String seconds=java.math.BigDecimal.valueOf(ticks).divide(java.math.BigDecimal.valueOf(20)).stripTrailingZeros().toPlainString();
            Object time=call(text,null,"literal",new Class<?>[]{String.class},(variableLight||stokedHeat?"Theoretical minimum ":"")+ticks+" ticks ("+seconds+" seconds)"+(variableLight?" at 2 light units/tick":stokedHeat?" at full stoked heat":templateLocus?" (active creation; requires Mobius charge)":waterCharge?" (active aggregation; requires water charge)":energyStorage?" (energy transfer)":fuel==null?(passive?" (no fuel required)":" (requires power)"):""));
            List<Object> timingTips=new ArrayList<>();timingTips.add(time);
            if(!note.isBlank())for(String line:note.split("(?<=[.!?])\\s+"))timingTips.add(call(text,null,"literal",new Class<?>[]{String.class},line));
            call(h,holder,"addTooltipText",new Class<?>[]{List.class,int.class,int.class,int.class,int.class},timingTips,arrowX,arrowY,24,17);
            Object out=call(h,holder,"addSlot",positions,output,74,bonus!=null?1:multiple?18:fuel==null?1:10);
            if(!note.isBlank())call(slot,out,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},note));
            call(slot,out,"large",new Class<?>[]{boolean.class},true);
            call(slot,out,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            if(bonus!=null){
                Object extra=call(h,holder,"addSlot",positions,bonus,78,30);
                call(slot,extra,"appendTooltip",new Class<?>[]{text},call(text,null,"literal",new Class<?>[]{String.class},"Original one-third chance of one extra item with output room"));
                call(slot,extra,"recipeContext",new Class<?>[]{cls("recipe.EmiRecipe")},proxy);
            }
        }
    }
}
