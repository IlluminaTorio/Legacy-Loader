package com.legacybridge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.IItemConvertible;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.collection.NamespaceID;
import java.util.List;
import java.util.Map;

   
                                                                              
  
                                                                      
                                                                         
             
  
                                                                          
                                                                          
                         
                                                                 
                                                             
  
                                                                              
                                                         
   
public final class LegacyRecipeBridge {

    private static int counter;
    private static boolean classesBroken;
    private static boolean traceDumped;
                                                                            
    private static final java.util.List<String[]> RECIPE_LOG =
                    new java.util.ArrayList<String[]>();

                                                        
    public static java.util.List<String[]> registeredRecipeLog() {
        synchronized (RECIPE_LOG) {
            return new ArrayList<String[]>(RECIPE_LOG);
        }
    }

    private static void noteRecipe(String output, String ingredients) {
        synchronized (RECIPE_LOG) {
            RECIPE_LOG.add(new String[]{output, ingredients});
        }
    }

    private static final int RETRY_INTERVAL = 20;
    private static final int MAX_ATTEMPTS = 31;
    private static long flushNumber;
    private static final List<QueuedRecipe> queue = new ArrayList<QueuedRecipe>();

    private static final class QueuedRecipe {
        final String kind, modId;
        final Object output;
        final Object[] inputs;
        int attempts;
        long nextTry;
        QueuedRecipe(String kind, String modId, Object output, Object[] inputs) {
            this.kind = kind;
            this.modId = modId;
            this.output = output;
            this.inputs = inputs == null ? new Object[0] : inputs.clone();
        }
    }

    private static final class PendingIngredient extends Exception {
        PendingIngredient(String reason) { super(reason); }
    }

    private static void enqueue(String kind, String modId, Object output, Object[] inputs) {
        synchronized (queue) {
            queue.add(new QueuedRecipe(kind, modId, output, inputs));
        }
    }

                                                                                        
    public static void flush() {
        LegacyLazyMinerCompat.flush();
        LegacyDeepStorageCompat.flush();
        LegacyBetterBlocksCompat.applyPendingStackLimits();
        LegacyXieCompat.applyStacking();
        List<QueuedRecipe> batch = new ArrayList<QueuedRecipe>();
        final long now;
        synchronized (queue) {
            if (queue.isEmpty() || !VanillaItems.ready() || Registries.RECIPES == null) return;
            now = ++flushNumber;
            java.util.Iterator<QueuedRecipe> it = queue.iterator();
            while (it.hasNext()) {
                QueuedRecipe r = it.next();
                if (r.nextTry <= now) {
                    batch.add(r);
                    it.remove();
                }
            }
        }
        int ok = 0;
        for (QueuedRecipe r : batch) {
            try {
                boolean registered;
                if ("shaped".equals(r.kind)) registered = convertShaped(r.modId, r.output, r.inputs);
                else if ("shapeless".equals(r.kind)) registered = convertShapeless(r.modId, r.output, r.inputs);
                else registered = convertSmelting(r.modId, r.output, r.inputs);
                if (registered) ok++;
            } catch (PendingIngredient missing) {
                if (++r.attempts < MAX_ATTEMPTS) {
                    if (r.attempts == 1) Logger.warn("[recipe] waiting for " + r.kind + " recipe from " + r.modId + ": " + missing.getMessage());
                    r.nextTry = now + RETRY_INTERVAL;
                    synchronized (queue) { queue.add(r); }
                } else {
                    Logger.warn("[recipe] rejected unresolved " + r.kind + " recipe from " + r.modId + ": " + missing.getMessage());
                }
            } catch (Exception | LinkageError bad) {
                Logger.warn("[recipe] rejected " + r.kind + " recipe from " + r.modId + ": " + rootCause(bad));
            }
        }
        if (ok > 0) Logger.info("[recipe] registered " + ok + " queued recipe(s)");
    }

                                                                           

    public static void addShaped(String modId, Object outputShim, Object[] params) {
        enqueue("shaped", modId, outputShim, params);
    }

                                                                         
                                                                              
                                                                           
                                                                              
                                  
    private static final java.util.Map<String,ItemStack> firstConcreteShape=new java.util.HashMap<>();
    private static String concreteShapeKey(String modId,int width,int height,RecipeSymbol[] grid){
        StringBuilder key=new StringBuilder(modId).append(':').append(width).append('x').append(height);
        for(RecipeSymbol symbol:grid){
            if(symbol==null){key.append("|-");continue;}
            if(symbol.getStack()==null||symbol.getItemGroup()!=null||symbol.resolve().size()!=1)return null;
            ItemStack stack=symbol.getStack();key.append('|').append(stack.getItem().id).append(':').append(stack.getMetadata()).append(':').append(stack.getData().getValue());
        }
        return key.toString();
    }

    private static boolean convertShaped(String modId, Object output, Object[] params) throws Exception {
        if (classesBroken) return false;
        List<String> shape = new ArrayList<String>();
        Map<Character, Object> ingredients = new LinkedHashMap<Character, Object>();
        parseShapedParams(modId, params, shape, ingredients);
                                                                         
                                                                           
                                                                           
        if ("ic2".equals(modId)) {
            java.util.Set<Character> used = new java.util.HashSet<>();
            for (String row : shape) for (char c : row.toCharArray()) if (c != ' ') used.add(c);
            for (char c : used) if (!ingredients.containsKey(c) && Character.isLetter(c)) {
                char opposite = Character.isUpperCase(c) ? Character.toLowerCase(c) : Character.toUpperCase(c);
                if (!used.contains(opposite) && ingredients.containsKey(opposite)) {
                    ingredients.put(c, ingredients.get(opposite));
                    Logger.info("[recipe] recovered IC2 case typo '" + c + "' from '" + opposite + "'");
                }
            }
        }
        int height = shape.size();
        int width = 0;
        for (String row : shape) width = Math.max(width, row.length());
        if (height < 1 || height > 16 || width < 1 || width > 16)
            throw new IllegalArgumentException("Invalid workbench shape: " + shape);
        RecipeSymbol[] grid = new RecipeSymbol[width * height];
        Map<Character,RecipeSymbol> resolved = new LinkedHashMap<Character,RecipeSymbol>();
        for (int y = 0; y < height; y++) {
            String row = shape.get(y);
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (c == ' ') continue;
                                                                            
                                                                          
                                                                              
                                                              
                if (!ingredients.containsKey(c)) {
                    Logger.info("[recipe] original Beta unbound cell '"+c+"' treated as empty in "+modId);
                    continue;
                }
                RecipeSymbol symbol = resolved.get(c);
                if (symbol == null) {
                    symbol = ingredient(modId, c, ingredients.get(c), 0);
                    resolved.put(c, symbol);
                }
                grid[y * width + x] = symbol;
            }
        }
        if (resolved.isEmpty()) throw new IllegalArgumentException("Empty shaped recipe");
                                                                    
                                                                   
                                                                           
                                                                        
        if(width>3||height>3){
            int occupiedWidth=0,occupiedHeight=0;
            for(int y=0;y<height;y++)for(int x=0;x<width;x++)if(grid[x+y*width]!=null){
                occupiedWidth=Math.max(occupiedWidth,x+1);occupiedHeight=Math.max(occupiedHeight,y+1);
            }
            if(occupiedWidth<=3&&occupiedHeight<=3){
                int newWidth=Math.min(width,3),newHeight=Math.min(height,3);
                RecipeSymbol[] compact=new RecipeSymbol[newWidth*newHeight];
                for(int y=0;y<newHeight;y++)System.arraycopy(grid,y*width,compact,y*newWidth,newWidth);
                Logger.info("[recipe] removed excess empty Beta shape padding "+width+"x"+height+" -> "+newWidth+"x"+newHeight+" in "+modId);
                grid=compact;width=newWidth;height=newHeight;
            }
        }
        ItemStack outStack = requiredStack(modId, output, "output");
        outStack=LegacyObsidianToolsCompat.output(modId,outStack);
        String exactInput=concreteShapeKey(modId,width,height,grid);
        if(exactInput!=null&&firstConcreteShape.containsKey(exactInput)){
            ItemStack prior=firstConcreteShape.get(exactInput);
            if(!prior.toString().equals(outStack.toString()))Logger.info("[recipe] original duplicate shaped input kept first: "+prior+" instead of "+outStack);
            return true;
        }
        boolean mirror=!LegacyMachineCraftCompat.exactPadRecipe(modId,output,width,height);
        if("something".equals(modId)&&output instanceof net.minecraft.src.ItemStack legacy&&(legacy.itemID==3012||legacy.itemID==3013)){
            for(var c:LegacyModManager.loaded())if(c.id.equals(modId)&&c.jar!=null&&"d5ec9f35bfe35a3dfaff2c83fe3b9d3d9a9f82f4640420461eb77fb172dadf7f".equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))mirror=false;
        }
        Object entry = LegacyArmorRepairCompat.entry(modId,width,height,grid,outStack,mirror);
        if(entry==null)entry=new net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped(
                width, height, grid, outStack, false, mirror);
        boolean ok = register("WORKBENCH", modId, entry);
        if (ok) {
            if(exactInput!=null)firstConcreteShape.put(exactInput,outStack.copy());
            StringBuilder description = new StringBuilder();
            for (Map.Entry<Character,Object> e : ingredients.entrySet())
                description.append(e.getKey()).append('=').append(describe(e.getValue())).append(' ');
            noteRecipe(String.valueOf(outStack), shape + " " + description.toString().trim());
        }
        return ok;
    }

                                                                            

    public static void addShapeless(String modId, Object outputShim, Object[] params) {
        enqueue("shapeless", modId, outputShim, params);
    }

    private static final java.util.Map<String,ItemStack> eeFirstConcreteShapeless=new java.util.HashMap<>();
    private static String exactShapelessKey(List<RecipeSymbol> symbols){
        List<String> key=new ArrayList<>();
        for(RecipeSymbol symbol:symbols){
            if(symbol.getStack()==null||symbol.getItemGroup()!=null||symbol.resolve().size()!=1)return null;
            ItemStack stack=symbol.getStack();
            key.add(stack.getItem().id+":"+stack.getMetadata()+":"+stack.getData().getValue());
        }
        java.util.Collections.sort(key);return String.join("|",key);
    }

    private static boolean convertShapeless(String modId, Object output, Object[] params) throws Exception {
        if (classesBroken) return false;
        List<RecipeSymbol> symbols = new ArrayList<RecipeSymbol>();
        if (params.length < 1 || params.length > 256)
            throw new IllegalArgumentException("Invalid number of shapeless ingredients: " + params.length);
        char key = 'a';
        for (Object value : params) {
                                                                          
                                                                             
                                                                          
            if(value==null&&key=='a'&&params.length==2&&"ee".equals(modId)
                &&LegacyEquivalentExchangeCompat.original()
                &&output instanceof net.minecraft.src.ItemStack legacy&&legacy.itemID==345
                &&params[1] instanceof net.minecraft.src.ItemStack catalyst
                &&catalyst.getItem()!=null&&"ItemPhilosopherStone".equals(catalyst.getItem().getClass().getName())){
                value=new ItemStack(Items.MAP,1,0);
                Logger.info("[recipe] recovered EE original map -> compass ingredient");
            }
            symbols.add(ingredient(modId, key++, value, 0));
        }
        ItemStack outStack = requiredStack(modId, output, "output");
        String eeInput="ee".equals(modId)&&LegacyEquivalentExchangeCompat.original()?exactShapelessKey(symbols):null;
        if(eeInput!=null&&eeFirstConcreteShapeless.containsKey(eeInput)){
            var prior=eeFirstConcreteShapeless.get(eeInput);
            Logger.info("[recipe] original EE duplicate shapeless input kept first: "+prior+" instead of "+outStack);
            return true;
        }
        Object entry = new net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless(symbols, outStack);
        boolean ok = register("WORKBENCH", modId, entry);
        if (ok) {
            if(eeInput!=null)eeFirstConcreteShapeless.put(eeInput,outStack.copy());
            StringBuilder description = new StringBuilder();
            for (Object p : params) description.append(describe(p)).append(' ');
            noteRecipe(String.valueOf(outStack), description.toString().trim());
        }
        return ok;
    }

                                                                             

    public static void addSmelting(String modId, int inputId, Object outputShim) {
        enqueue("smelting", modId, outputShim, new Object[]{inputId});
    }

    public static void addSmeltingWithDamage(String modId, int inputId, int damage, Object outputShim) {
        enqueue("smelting", modId, outputShim, new Object[]{inputId, damage});
    }

                                                                                
                                                                          
                                                                          
                                                                              
    public static Object getSmeltingResult(int legacyInputId) {
        Object out;
        synchronized (SMELT_RESULTS) {
            out = SMELT_RESULTS.get(Integer.valueOf(legacyInputId));
            if (out != null) {
                return out;
            }
        }
        Object vanilla = vanillaFurnaceResult(legacyInputId);
        if (vanilla != null) {
            synchronized (SMELT_RESULTS) {
                SMELT_RESULTS.put(Integer.valueOf(legacyInputId), vanilla);
            }
            return vanilla;
        }
        return null;
    }

    private static final java.util.Map<Integer, Object> SMELT_RESULTS = new java.util.HashMap<Integer, Object>();

                                                                      
    private static final java.util.Map<Integer, Object> VANILLA_SMELT = new java.util.HashMap<Integer, Object>();

                                                                              
                                                                           
                                                                            
                                                   
    private static Object vanillaFurnaceResult(int legacyInputId) {
        try {
            synchronized (VANILLA_SMELT) {
                Object cached = VANILLA_SMELT.get(Integer.valueOf(legacyInputId));
                if (cached != null) {
                    return cached instanceof Boolean ? null : cached;
                }
            }
                                                                         
            Object inputCore = toBtaStackFromId(null, legacyInputId);
            if (inputCore == null) {
                return null;
            }
            Object recipes = Class.forName("net.minecraft.core.data.registry.Registries")
                            .getField("RECIPES").get(null);
            Object furnaceRegistry = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry")
                            .getField("FURNACE").get(recipes);
                                                                             
                                                                                
                                                                           
                                                                                
            java.util.List<?> entryList = (java.util.List<?>) furnaceRegistry.getClass()
                            .getMethod("getAllRecipes").invoke(furnaceRegistry);
            if (entryList == null) {
                Logger.warn("[recipe] vanilla furnace: getAllRecipes() returned null");
                return null;
            }
            for (Object entry : entryList) {
                if (entry == null) continue;
                try {
                    Object outStack = entry.getClass().getMethod("getOutput").invoke(entry);
                    if (!(outStack instanceof net.minecraft.core.item.ItemStack)) continue;
                    if (entry instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace
                            && inputCore instanceof net.minecraft.core.item.ItemStack) {
                                                                                                  
                        if (!((net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace) entry)
                                .matches((net.minecraft.core.item.ItemStack) inputCore)) continue;
                    } else {
                        Object sym = entry.getClass().getMethod("getInput").invoke(entry);
                        Object inStack = sym == null ? null
                                : sym.getClass().getMethod("getStack").invoke(sym);
                        if (inStack == null || !stackMatches(inputCore, inStack)) continue;
                    }
                    Object shimOut = LegacyCompat.stackOf((net.minecraft.core.item.ItemStack) outStack);
                    if (shimOut == null) continue;
                    synchronized (VANILLA_SMELT) {
                        VANILLA_SMELT.put(Integer.valueOf(legacyInputId), shimOut);
                    }
                    Logger.info("[recipe] vanilla furnace fallback: legacy id " + legacyInputId
                                    + " -> " + outStack.getClass().getSimpleName());
                    return shimOut;
                } catch (Throwable ignored) {
                }
            }
            synchronized (VANILLA_SMELT) {
                VANILLA_SMELT.put(Integer.valueOf(legacyInputId), Boolean.FALSE);
            }
            Logger.warn("[recipe] vanilla furnace: no recipe for legacy id " + legacyInputId
                            + " (input=" + (inputCore == null ? "null" : inputCore.getClass().getSimpleName())
                            + ", entries=" + entryList.size() + ")");
            return null;
        } catch (Throwable t) {
            Logger.warn("[recipe] vanilla furnace fallback failed: " + t);
            return null;
        }
    }

                                                                            
    private static Object readFurnaceOutput(Object entry) {
        Class<?> c = entry.getClass();
        while (c != null && c != Object.class) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (net.minecraft.core.item.ItemStack.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(entry);
                        if (v != null) return v;
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

                                                                               
                                                                            
    private static Object readFurnaceInput(Object entry) {
        Class<?> c = entry.getClass();
        while (c != null && c != Object.class) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                Class<?> ft = f.getType();
                if (net.minecraft.core.item.ItemStack.class.isAssignableFrom(ft)) {
                    try {
                        f.setAccessible(true);
                        return f.get(entry);
                    } catch (Throwable ignored) {
                    }
                }
                if (ft.getName().endsWith("RecipeSymbol")) {
                    try {
                        f.setAccessible(true);
                        Object sym = f.get(entry);
                        if (sym == null) continue;
                        Class<?> sc = sym.getClass();
                        while (sc != null && sc != Object.class) {
                            for (java.lang.reflect.Field sf : sc.getDeclaredFields()) {
                                if (net.minecraft.core.item.ItemStack.class.isAssignableFrom(sf.getType())) {
                                    sf.setAccessible(true);
                                    Object v = sf.get(sym);
                                    if (v != null) return v;
                                }
                                if (net.minecraft.core.item.Item.class.isAssignableFrom(sf.getType())) {
                                    sf.setAccessible(true);
                                    Object v = sf.get(sym);
                                    if (v != null) return v;
                                }
                            }
                            sc = sc.getSuperclass();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

                                                                        
    private static boolean stackMatches(Object inputCore, Object candidate) {
        if (candidate instanceof net.minecraft.core.item.ItemStack) {
            net.minecraft.core.item.ItemStack cand = (net.minecraft.core.item.ItemStack) candidate;
            net.minecraft.core.item.ItemStack in;
            if (inputCore instanceof net.minecraft.core.item.ItemStack) {
                in = (net.minecraft.core.item.ItemStack) inputCore;
                if (cand.getItem() != in.getItem()) return false;
                try {
                    int cm = cand.getMetadata();
                    int im = in.getMetadata();
                    return cm <= 0 || cm == im;
                } catch (Throwable t) {
                    return true;
                }
            }
            return false;
        }
        if (candidate instanceof net.minecraft.core.item.Item) {
            if (inputCore instanceof net.minecraft.core.item.ItemStack) {
                return candidate == ((net.minecraft.core.item.ItemStack) inputCore).getItem();
            }
            return candidate == inputCore;
        }
        return false;
    }

    private static boolean convertSmelting(String modId, Object output, Object[] params) throws Exception {
        if (classesBroken) return false;
        int inputId = (Integer) params[0];
        ItemStack outStack = requiredStack(modId, output, "furnace output");
                                                                               
                                                                                
                                                                                 
                                                                                
                                                                           
        ItemStack inStack;
        if (output instanceof net.minecraft.src.ItemStack legacyOut
                && legacyOut.itemID == inputId
                && (legacyOut.originalNamedBlock() != null || legacyOut.originalRecipeItem() != null)) {
            inStack=outStack.copy();
            inStack.stackSize=1;
            if(params.length>1)inStack.setMetadata((Integer)params[1]);
        } else {
            inStack = requiredStack(modId, params.length > 1 ? new net.minecraft.src.ItemStack(inputId, 1, (Integer) params[1]) : inputId, "furnace input");
        }
        if(params.length == 1 && legacyBucketState(inputId)==null)inStack.setMetadata(-1);
        Object entry = new net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace(new RecipeSymbol('x', inStack), outStack);
        boolean ok = register("FURNACE", modId, entry);
        if(ok&&params.length==1)LegacyRecyclingCompat.registerBucketRecipe(modId,inputId,entry);
        if (ok && params.length == 1) {
            synchronized (SMELT_RESULTS) { SMELT_RESULTS.put(inputId, output); }
        }
        return ok;
    }

                                                                              

    private static boolean register(String groupField, String modId, Object entry) throws Exception {
        Class<?> recipesClass = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry");
        Object registry = Class.forName("net.minecraft.core.data.registry.Registries")
                .getField("RECIPES").get(null);
        Object group = recipesClass.getField(groupField).get(registry);
        if (group == null) throw new IllegalStateException("RecipeRegistry." + groupField + " is null");
                                                                              
                                                                                
                                           
        String owner = modId == null || modId.length() == 0 ? "legacybridge" : modId;
        LegacyContentRegistry.registerNamespace(owner);
        String key = owner + ":" + groupField.toLowerCase() + "/" + Integer.toHexString(counter++);
        if (entry instanceof net.minecraft.core.data.registry.recipe.RecipeEntryBase<?,?,?> recipe
                && SteelUnifier.redundantRecipe(recipe)) {
            Logger.info("[steel] ignored redundant conversion " + key);
            return false;
        }
        Method registerM = group.getClass().getMethod("register", String.class,
                Class.forName("net.minecraft.core.data.registry.recipe.RecipeEntryBase"));
        registerM.invoke(group, key, entry);
        if(entry instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting<?,?> craft){
            LegacyCraftingChoices.register(craft);
            if("ee".equals(owner))LegacyEquivalentExchangeCompat.registerRecipe(craft);
        }
        try {
            registry.getClass().getMethod("invalidateCaches").invoke(registry);
        } catch (Throwable ignored) {
        }
        BridgeRuntime.REGISTRY_LOG.add(new String[]{modId, "recipe", groupField.toLowerCase() + " " + key});
        Logger.info("[recipe] registered " + key + " into " + groupField);
        return true;
    }

                                                                             

                                                                                      
                                                                              
    private static void parseShapedParams(String modId, Object[] params, List<String> shape,
                                          Map<Character, Object> ingredients) {
        List<Object> tokens = new ArrayList<Object>(Arrays.asList(params));
        int i = 0;
        int expansions = 0;
        while (i < tokens.size()) {
            Object value = tokens.get(i);
            if (value instanceof String) {
                shape.add((String) value);
                i++;
            } else if (value instanceof Object[]) {
                if (++expansions > 64) throw new IllegalArgumentException("Nested recipe structure is too deep");
                tokens.remove(i);
                tokens.addAll(i, Arrays.asList((Object[]) value));
            } else break;
        }
        while (i < tokens.size()) {
            Object first = tokens.get(i);
            Object second = i + 1 < tokens.size() ? tokens.get(i + 1) : null;
            if (first instanceof Character && i + 1 < tokens.size()) {
                                                                           
                                                                              
                char symbol = (Character) first;
                if ("ic2".equals(modId) && symbol == 'I'
                        && shape.equals(Arrays.asList("ILI", "CGC"))
                        && !ingredients.containsKey('C')
                        && ingredients.get('I') instanceof net.minecraft.src.Item
                        && second instanceof net.minecraft.src.Item
                        && ingredients.get('I') != second
                        && ingredients.containsKey('L') && ingredients.containsKey('G')) {
                    ingredients.put('C', second);
                    Logger.info("[recipe] recovered IC2 quantum helmet circuit binding");
                } else ingredients.put(symbol, second);
                i += 2;
            } else if (second instanceof Character) {
                ingredients.put((Character) second, first);
                i += 2;
            } else if (first instanceof Object[]) {
                if (++expansions > 64) throw new IllegalArgumentException("Nested recipe structure is too deep");
                tokens.remove(i);
                tokens.addAll(i, Arrays.asList((Object[]) first));
            } else {
                throw new IllegalArgumentException("Malformed shaped symbol mapping at " + i);
            }
        }
    }

    private static ItemStack requiredStack(String mod, Object input, String role) throws PendingIngredient {
        Object converted;
        if (input instanceof Integer || input instanceof net.minecraft.src.Item || input instanceof net.minecraft.src.Block
                || input instanceof net.minecraft.src.ItemStack) {
            converted = toBtaStack(mod, input);
        } else if (input instanceof ItemStack) {
            converted = ((ItemStack) input).copy();
        } else if (input instanceof IItemConvertible) {
            converted = ((IItemConvertible) input).getDefaultStack();
        } else {
            throw new IllegalArgumentException(role + " " + describe(input));
        }
        if (!(converted instanceof ItemStack) || ((ItemStack) converted).getItem() == null)
            throw new PendingIngredient(role + " " + describe(input));
        if (((ItemStack) converted).stackSize <= 0) throw new IllegalArgumentException("Nonpositive " + role + " count");
        return (ItemStack) converted;
    }

    private static RecipeSymbol ingredient(String mod, char key, Object input, int depth) throws PendingIngredient {
        if (depth > 8) throw new IllegalArgumentException("Nested ingredient alternatives are too deep");
        if (input instanceof RecipeSymbol) {
            List<ItemStack> resolved = ((RecipeSymbol) input).resolve();
            if (resolved == null || resolved.isEmpty())
                throw new PendingIngredient("ingredient '" + key + "' has no alternatives yet");
            return (RecipeSymbol) input;
        }
        if (input instanceof String) {
            String group = (String) input;
            if (group.startsWith("#")) group = group.substring(1);
            if (group.isEmpty()) throw new IllegalArgumentException("Empty ingredient group");
            List<ItemStack> members = Registries.ITEM_GROUPS.getItem(group);
            if (members == null || members.isEmpty())
                throw new PendingIngredient("ingredient '" + key + "' group '" + group + "'");
            return new RecipeSymbol(key, null, group);
        }
        if (input instanceof Collection || input instanceof Object[]) {
            Collection<?> members = input instanceof Collection ? (Collection<?>) input : Arrays.asList((Object[]) input);
            if (members.isEmpty()) throw new PendingIngredient("ingredient '" + key + "' has no alternatives yet");
            if (members.size() > 256) throw new IllegalArgumentException("Too many alternatives for '" + key + "'");
            if (members.size() == 1) return ingredient(mod, key, members.iterator().next(), depth + 1);
            List<ItemStack> alternatives = new ArrayList<ItemStack>();
            for (Object member : members) {
                RecipeSymbol nested = ingredient(mod, key, member, depth + 1);
                for (ItemStack choice : nested.resolve()) alternatives.add(choice.copy());
                if (alternatives.size() > 256) throw new IllegalArgumentException("Too many alternatives for '" + key + "'");
            }
            return new RecipeSymbol(alternatives);
        }
                                                                             
                                                                           
                                                                   
        if(input instanceof net.minecraft.src.ItemStack original){var copy=original.copy();copy.stackSize=1;input=copy;}
        int legacyId = input instanceof net.minecraft.src.ItemStack st ? st.itemID
                : input instanceof net.minecraft.src.Item it ? it.legacyId
                : input instanceof Integer id ? id : -1;
        NamespaceID bucketState = legacyBucketState(legacyId);
        if (bucketState != null) {
            return new LegacyBucketRecipeSymbol(key,bucketState);
        }
        ItemStack stack = requiredStack(mod, input, "ingredient '" + key + "'");
        int meta = input instanceof net.minecraft.src.ItemStack ? ((net.minecraft.src.ItemStack) input).itemDamage : stack.getMetadata();
        int stockFamily=LegacyVanillaVariants.itemFamily(stack.getItem());
        if(stockFamily>0 && (meta==-1 || meta==32767 || input instanceof net.minecraft.src.Block b && b.vanillaStatic)) {
            List<ItemStack> alternatives=new ArrayList<>();
            for(int i=0;i<3;i++) {
                var block=LegacyVanillaVariants.itemTarget(stockFamily,i);
                if(block!=null && block.asItem()!=null) alternatives.add(new ItemStack(block,1,0));
            }
            if(alternatives.size()==3)return new RecipeSymbol(alternatives);
        }
        if (meta == -1 || meta == 32767) stack.setMetadata(-1);                                          
        if(LegacyCeilingStairsCompat.recipeWildcard(mod,input,stack))stack.setMetadata(-1);
        if(LegacyLettersCompat.recipeWildcard(mod,input,stack))stack.setMetadata(-1);
        if(LegacyChainCompat.recipeWildcard(mod,input,stack))stack.setMetadata(-1);
        if(LegacyLightPillarsCompat.recipeWildcard(mod,input,stack))stack.setMetadata(-1);
        if(LegacySuperSlopesCompat.recipeWildcard(mod,input,stack))stack.setMetadata(-1);
        RecipeSymbol oldIngot=LegacyObsidianToolsCompat.ingredient(mod,stack);
        if(oldIngot!=null)return oldIngot;
        RecipeSymbol stockLog=LegacyBetterBlocksCompat.logIngredient(mod,key,stack);
        return stockLog!=null?stockLog:new RecipeSymbol(key, stack);
    }

                                                                              

    private static Object toBtaStack(Object legacy) {
        return toBtaStack(null, legacy);
    }

                                                                             
                                                                          
    private static Object toBtaStack(String ownerModId, Object legacy) {
        if (legacy == null) return null;
        try {
                                                                           
            if (legacy instanceof Object[]) {
                Object[] arr = (Object[]) legacy;
                if (arr.length == 1) legacy = arr[0];
            }
            if (legacy instanceof net.minecraft.src.ItemStack) {
                net.minecraft.src.ItemStack s = (net.minecraft.src.ItemStack) legacy;
                                                                            
                                                                           
                                                                        
                Object exact = s.originalNamedBlock();
                if (exact == null) exact = s.originalRecipeItem();
                ItemStack concrete=exactRegisteredStack(exact,s.stackSize,s.itemDamage);
                if(concrete!=null)return concrete;
                return toBtaStackFromIdDamage(recipeOwner(ownerModId,exact), s.itemID, s.stackSize, s.itemDamage);
            }
            if (legacy instanceof net.minecraft.src.Item) {
                ItemStack concrete=exactRegisteredStack(legacy,1,0);
                if(concrete!=null)return concrete;
                return toBtaStackFromIdDamage(recipeOwner(ownerModId,legacy), ((net.minecraft.src.Item) legacy).legacyId, 1, 0);
            }
            if (legacy instanceof net.minecraft.src.Block) {
                ItemStack concrete=exactRegisteredStack(legacy,1,0);
                if(concrete!=null)return concrete;
                return toBtaStackFromIdDamage(recipeOwner(ownerModId,legacy), ((net.minecraft.src.Block) legacy).legacyId, 1, 0);
            }
            if (legacy instanceof Integer) {
                return toBtaStackFromIdDamage(ownerModId, (Integer) legacy, 1, 0);
            }
        } catch (Throwable t) {
            Logger.warn("[recipe] stack conversion failed: " + t);
        }
        return null;
    }

                                                                              
                                                                          
                                                                               
    private static ItemStack exactRegisteredStack(Object exact,int size,int damage) {
        if(exact instanceof net.minecraft.src.Block shim) {
            if(shim.vanillaStatic) {
                var variant=LegacyVanillaVariants.itemTarget(shim.legacyId,damage);
                if(variant!=null&&variant.asItem()!=null)return new ItemStack(variant,size,0);
            }
            var p=LegacyContentRegistry.blockOf(exact);
            if(p!=null) {
                if(!p.registered)LegacyContentRegistry.registerBlockNow(p);
                if(p.btaBlock instanceof net.minecraft.core.block.Block<?> b&&b.asItem()!=null)
                    return new ItemStack(b,size,damage);
            }
        }else if(exact instanceof net.minecraft.src.Item shim&&!shim.vanillaStatic) {
            var xieStock=LegacyXieCompat.nativeStock(shim);if(xieStock!=null)return new ItemStack(xieStock,size,damage);
            if(shim instanceof net.minecraft.src.ItemBlock) {
                Object b=LegacyContentRegistry.nativeBlockForOriginalItem((net.minecraft.src.ItemBlock)shim);
                if(b instanceof net.minecraft.core.block.Block<?> block&&block.asItem()!=null)
                    return new ItemStack(block,size,damage);
            }else {
                var p=LegacyContentRegistry.itemOf(shim);
                if(p!=null) {
                    if(!p.registered)LegacyContentRegistry.registerItemNow(p);
                    if(p.btaItem instanceof net.minecraft.core.item.Item item) {
                                                                         
                                                                              
                                                                                 
                        if(damage!=0&&!item.getHasSubtypes()&&!preserveCharge(p.modId,item))damage=0;
                        return new ItemStack(item,size,damage);
                    }
                }
            }
        }
        return null;
    }

    private static boolean preserveCharge(String owner,net.minecraft.core.item.Item item){
        return "ic2".equals(owner)||"industrialcraft".equals(owner)||item.getClass().getName().startsWith("ic2.")||("mine4dead".equals(owner)&&"ItemChantBook".equals(item.getClass().getName()))||("zipline".equals(owner)&&"ItemArrowRope".equals(item.getClass().getName()));
    }

    private static String recipeOwner(String fallback,Object exact) {
        if (exact instanceof net.minecraft.src.Block) {
            var p=LegacyContentRegistry.blockOf(exact);
            if(p!=null)return p.modId;
        }
        if (exact instanceof net.minecraft.src.Item) {
            var p=LegacyContentRegistry.itemOf(exact);
            if(p!=null)return p.modId;
        }
        return fallback;
    }

    private static Object toBtaStackFromId(int id) {
        return toBtaStackFromIdDamage(null, id, 1, 0);
    }

    private static Object toBtaStackFromId(String ownerModId, int id) {
        return toBtaStackFromIdDamage(ownerModId, id, 1, 0);
    }

    private static NamespaceID legacyBucketState(int legacyId) {
        return switch (legacyId) {
            case 325 -> ItemBucket.STATE_EMPTY;
            case 326 -> ItemBucket.STATE_WATER;
            case 327 -> ItemBucket.STATE_LAVA;
            case 335 -> ItemBucket.STATE_MILK;
            default -> null;
        };
    }

    private static Object toBtaStackFromIdDamage(String ownerModId, int legacyId, int size, int damage) {
        try {
            NamespaceID bucketState = legacyBucketState(legacyId);
            if (bucketState != null) {
                ItemStack bucket = ItemBucket.createItemStack(Items.BUCKET_IRON, bucketState,
                        ItemBucket.STATE_EMPTY.equals(bucketState) ? 0 : 1);
                bucket.stackSize = size;
                return bucket;
            }
            Object btaItem = null;
            if (legacyId >= 256) {
                btaItem = resolveItem(ownerModId, legacyId);
            } else {
                                                                               
                Object btaBlock = resolveBlock(ownerModId, legacyId);
                                                                                
                                                                             
                                                                               
                                                       
                if (btaBlock == null) {
                    var variant=LegacyVanillaVariants.itemTarget(legacyId,damage);
                    if(variant!=null&&variant.asItem()!=null)return new ItemStack(variant,size,0);
                    btaBlock = VanillaBlocks.byLegacyId(legacyId);
                }
                if (btaBlock != null) {
                                                                             
                                                                          
                                                                              
                                                                                
                    try {
                        Class<?> stackClass2 = Class.forName("net.minecraft.core.item.ItemStack");
                        for (Constructor<?> c : stackClass2.getDeclaredConstructors()) {
                            Class<?>[] pt = c.getParameterTypes();
                            if (pt.length == 3 && pt[0].getName().endsWith("IItemConvertible")
                                            && pt[1] == int.class && pt[2] == int.class) {
                                c.setAccessible(true);
                                return c.newInstance(btaBlock, size, damage);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    return Class.forName("net.minecraft.core.block.Block")
                            .getMethod("getDefaultStack").invoke(btaBlock);
                }
                btaItem = resolveItem(ownerModId, legacyId);
            }
            if (btaItem == null) return null;
                                                                               
                                                                                
                                                                          
                                                                        
                                                                            
                                                                            
                                                                              
                                                                         
                                                                              
                                                               
            if (damage != 0 && btaItem instanceof net.minecraft.src.Item) {
                boolean subtypes;
                try {
                    subtypes = ((net.minecraft.src.Item) btaItem).toCore().getHasSubtypes();
                } catch (Throwable t) {
                    subtypes = ((net.minecraft.src.Item) btaItem).hasSubtypes;
                }
                if (!subtypes&&!preserveCharge(ownerModId,(net.minecraft.core.item.Item)btaItem)) {
                    damage = 0;
                }
            }
            Class<?> stackClass = Class.forName("net.minecraft.core.item.ItemStack");
            for (Constructor<?> c : stackClass.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 3 && pt[0] == Class.forName("net.minecraft.core.item.Item")
                        && pt[1] == int.class && pt[2] == int.class) {
                    c.setAccessible(true);
                    return c.newInstance(btaItem, size, damage);
                }
            }
            for (Constructor<?> c : stackClass.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 2 && pt[0] == Class.forName("net.minecraft.core.item.Item")
                        && pt[1] == int.class) {
                    c.setAccessible(true);
                    return c.newInstance(btaItem, size);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[recipe] stack build failed for id " + legacyId + ": " + rootCause(t));
        }
        return null;
    }

    private static Object resolveItem(int legacyId) {
        return resolveItem(null, legacyId);
    }

    private static Object resolveItem(String ownerModId, int legacyId) {
                        
        Object vanilla = VanillaItems.resolve(legacyId);
        if (vanilla != null) return vanilla;
                                                                             
                                                                            
        Object shim = LegacyIdMap.itemById(ownerModId, legacyId);
        if (shim instanceof net.minecraft.src.Item) {
            LegacyContentRegistry.PendingItem p = LegacyContentRegistry.itemOf(shim);
            if (p != null) {
                if (!p.registered) LegacyContentRegistry.registerItemNow(p);
                return p.btaItem;
            }
        }
                                                                              
        LegacyContentRegistry.PendingItem byId = LegacyContentRegistry.itemByLegacyId(ownerModId, legacyId);
        if (byId != null) {
            if (!byId.registered) LegacyContentRegistry.registerItemNow(byId);
            return byId.btaItem;
        }
        return null;
    }

    private static Object resolveBlock(int legacyId) {
        return resolveBlock(null, legacyId);
    }

    private static Object resolveBlock(String ownerModId, int legacyId) {
        Object shim = LegacyIdMap.blockHandleById(ownerModId, legacyId);
        if (shim instanceof net.minecraft.src.Block) {
            LegacyContentRegistry.PendingBlock p = LegacyContentRegistry.blockOf(shim);
            if (p != null) {
                if (!p.registered) LegacyContentRegistry.registerBlockNow(p);
                return p.btaBlock;
            }
        }
        LegacyContentRegistry.PendingBlock byId = LegacyContentRegistry.blockByLegacyId(ownerModId, legacyId);
        if (byId != null) {
            if (!byId.registered) LegacyContentRegistry.registerBlockNow(byId);
            return byId.btaBlock;
        }
        return null;
    }

    private static String rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) c = c.getCause();
        return c.toString();
    }

    private static String describe(Object o) {
        if (o instanceof net.minecraft.src.ItemStack) {
            return "ItemStack(" + ((net.minecraft.src.ItemStack) o).itemID + ")";
        }
        if (o instanceof net.minecraft.src.Item) {
            return "Item(" + ((net.minecraft.src.Item) o).legacyId + ")";
        }
        if (o instanceof net.minecraft.src.Block) {
            return "Block(" + ((net.minecraft.src.Block) o).legacyId + ")";
        }
        return String.valueOf(o);
    }
}
