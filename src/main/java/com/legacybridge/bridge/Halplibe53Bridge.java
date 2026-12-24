package com.legacybridge.bridge;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.util.collection.NamespaceID;
import turniplabs.halplibe.helper.BlockBuilder;

   
                                                                            
  
                                                                            
                                                                             
                                                                       
                                                                      
                                                                      
                                                                 
   
public final class Halplibe53Bridge {

    private Halplibe53Bridge() {
    }

                                                                          
                                                                              
    public static void oreMapPut(net.minecraft.core.world.generate.feature.WorldFeatureOre$OreMap m, int key, int value) {
        m.put(key, value);                                                    
    }

                                                                         
                                                                         
                                                                          
                                                                               
                                                
    public static boolean canPlaceOnSurfaceOfBlock73(net.minecraft.core.world.World w, int x, int y, int z) {
        try {
            int id = w.getBlockId(x, y, z);
            if (id == 0) return false;
            net.minecraft.core.block.Block b = net.minecraft.core.block.Blocks.blocksList[id];
            if (b == null) return false;
            net.minecraft.core.block.BlockLogic l = b.getLogic();
            if (l == null) return false;
            net.minecraft.core.block.material.Material mat = l.getMaterial();
            if (mat != null && mat.isLiquid()) return false;
            return l.isCollidable();
        } catch (Throwable t) {
            return false;
        }
    }

                                                                        
                                                                         
                                              
    public static int worldTypeMinY(net.minecraft.core.world.World world) {
        return world.getWorldType().getMinY((net.minecraft.core.world.WorldSource) world);
    }

                                                                  
    public static int worldTypeMaxY(net.minecraft.core.world.World world) {
        return world.getWorldType().getMaxY((net.minecraft.core.world.WorldSource) world);
    }

                                                                    
    public static int worldTypeYRange(net.minecraft.core.world.World world) {
        return world.getWorldType().getYRange(world);
    }

                                                                          
                                                                          
                                                    
    public static net.minecraft.core.block.Fluid fluidFor(net.minecraft.core.block.material.Material material) {
        try {
            if (material == net.minecraft.core.block.material.Materials.LAVA) {
                return new net.minecraft.core.block.FluidLava();
            }
            if (material == net.minecraft.core.block.material.Materials.ACID) {
                return new net.minecraft.core.block.FluidAcid();
            }
            return new net.minecraft.core.block.FluidWater();
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] fluidFor failed: " + t);
            return new net.minecraft.core.block.FluidWater();
        }
    }

                                                                           
                                                                      
    public static BlockBuilder setBlockBuilderNoop(BlockBuilder b) {
        return b;
    }

                                                                
    public static BlockBuilder blockBuilderTickOnLoad(BlockBuilder b) {
        try {
            b.setTicking(true);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] BlockBuilder.setTicking failed: " + t);
        }
        return b;
    }

                                                                
                                                                         
                                                                             
                                                                    
                                                                             
                                                                           
                                                                         
                                  
    public static void createEntity(final Class<?> entityClass, NamespaceID nsid, String name) {
        try {
            Class<?> factoryClass = Class.forName("net.minecraft.core.entity.factories.EntityFactory");
            Object factory = java.lang.reflect.Proxy.newProxyInstance(
                            Halplibe53Bridge.class.getClassLoader(),
                            new Class<?>[] {factoryClass},
                            (proxy, method, args) -> {
                                if (!method.getName().equals("createEntity")) {
                                    if (method.getName().equals("toString")) return "LegacyBridge73EntityFactory";
                                    if (method.getName().equals("hashCode")) return Integer.hashCode(System.identityHashCode(proxy));
                                    if (method.getName().equals("equals")) return proxy == args[0];
                                    return null;
                                }
                                return entityClass.getConstructor(net.minecraft.core.world.World.class)
                                                .newInstance(args[0]);
                            });
            Class<?> dispatcherClass = Class.forName("net.minecraft.core.entity.EntityDispatcher");
            Object dispatcher = dispatcherClass.getMethod("getInstance").invoke(null);
            boolean done = false;
            for (Method mm : dispatcherClass.getMethods()) {
                if (!mm.getName().equals("addMapping")) continue;
                Class<?>[] p = mm.getParameterTypes();
                if (p.length == 3 && p[0] == Class.class && p[1] == NamespaceID.class) {
                    mm.invoke(dispatcher, entityClass, nsid, factory);
                    done = true;
                    break;
                }
            }
            if (done) {
                com.legacybridge.Logger.info("[bta73] entity registered: " + nsid + " -> " + entityClass.getName());
                                                                           
                                                
                try {
                    com.legacybridge.bridge.LegacyEntityBridge.noteLegacyEntityClass(entityClass);
                } catch (Throwable ignored) {
                }
                                                                           
                                                                            
                                                                              
                                                                            
                                                                            
                                                                         
                try {
                                                                               
                                                                            
                                                                            
                                                                           
                                                                            
                                                                           
                                                                           
                                                                            
                                                                             
                                                                             
                    com.legacybridge.bridge.LegacyBTA73Bridge.noteEntityTex73(entityClass,
                            "/assets/" + nsid.namespace() + "/textures/entity/" + nsid.value() + "/");
                } catch (Throwable ignored) {
                }
            } else {
                com.legacybridge.Logger.warn("[bta73] EntityDispatcher.addMapping(Class,NamespaceID,EntityFactory) not found");
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] createEntity(" + nsid + ") failed: " + t);
            t.printStackTrace();
        }
    }

                                                                         
                                                                             
    private static Object invokeMaybeInstance(Class<?> helper, Method m, Object... args) throws Exception {
        if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
            return m.invoke(null, args);
        }
        Object instance = helper.getDeclaredConstructor().newInstance();
        return m.invoke(instance, args);
    }

                                                                         
                                                                          
                                                                  
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.block.model.BlockModelStandard setTexDropInt(
                    net.minecraft.client.render.block.model.BlockModelStandard model, int layer,
                    String tex, net.minecraft.core.util.helper.Side[] sides) {
        return model.setTex(tex, sides);
    }

    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.block.model.BlockModelStandard setTexDropInt(
                    net.minecraft.client.render.block.model.BlockModelHorizontalRotation model, int layer,
                    String tex, net.minecraft.core.util.helper.Side[] sides) {
        return model.setTex(tex, sides);
    }

                                                                                    
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.block.model.BlockModelStandard setAllTexturesDropInt(
                    net.minecraft.client.render.block.model.BlockModelStandard model, int layer, String tex) {
        return model.setAllTextures(tex);
    }

                                                                               
                                                                              
                                                                             
                                                                              
                                                                             
                                                                           
                                                   
    @SuppressWarnings("unchecked")
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.block.model.BlockModel setTexDropIntTorch(
                    net.minecraft.client.render.block.model.generic.BlockModelGenericTorch model, int layer,
                    String tex, net.minecraft.core.util.helper.Side[] sides) {
        return model;
    }

    @SuppressWarnings("unchecked")
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.block.model.BlockModel setAllTexturesDropIntTorch(
                    net.minecraft.client.render.block.model.generic.BlockModelGenericTorch model, int layer, String tex) {
        return model;
    }

                                                                            
                                                                        
                                                                       
                                                                          
                                                   
    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace builder,
                    net.minecraft.core.item.IItemConvertible ingredient) {
        builder.setInput(ingredient);
        return builder;
    }

                                                                         
                                                                             
    @SuppressWarnings("unchecked")
    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderBlastFurnace builder,
                    net.minecraft.core.item.IItemConvertible ingredient) {
        builder.setInput(ingredient);
                                                                        
                                                                           
                                                                   
        return null;
    }

    @SuppressWarnings("unchecked")
    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderBlastFurnace builder,
                    net.minecraft.core.item.ItemStack stack) {
        builder.setInput(stack);
        return null;
    }

    @SuppressWarnings("unchecked")
    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderBlastFurnace builder,
                    String key) {
        builder.setInput(key);
        return null;
    }

    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace builder,
                    net.minecraft.core.item.ItemStack stack) {
        builder.setInput(stack);
        return builder;
    }

    public static turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace recipeSetInput(
                    turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderFurnace builder,
                    String key) {
        builder.setInput(key);
        return builder;
    }

                                                                      
                                                                        
                                                                        
                                   
    public static void recipeCreateAny(Object builder, String name,
                    net.minecraft.core.item.ItemStack output) {
        if (builder == null) return;
        try {
            for (Method mm : builder.getClass().getMethods()) {
                if (!mm.getName().equals("create")) continue;
                Class<?>[] pp = mm.getParameterTypes();
                if (pp.length == 2 && pp[0] == String.class && pp[1].isInstance(output)) {
                    mm.invoke(builder, name, output);
                    return;
                }
            }
            com.legacybridge.Logger.warn("[bta73] recipeCreateAny: no create(String,ItemStack) on "
                            + builder.getClass().getName());
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] recipeCreateAny failed: " + t);
        }
    }

                                                                            
                                                                       
                                                                 
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static net.minecraft.client.render.item.model.ItemModelStandard itemModelIdentity(
                    net.minecraft.client.render.item.model.ItemModelStandard m) {
        return m;
    }

                                                                                 
    public static net.minecraft.core.enums.IArmorShape armorShapeFor(int legacyShape) {
        net.minecraft.core.enums.HumanArmorShape[] vals = net.minecraft.core.enums.HumanArmorShape.values();
        return vals[legacyShape & 3];
    }

                                                                         
                                                                            
                                                                    
    public static net.minecraft.core.item.ItemStack armorItemInSlot(
                    net.minecraft.core.player.inventory.container.ContainerInventory inv, int legacySlot) {
        try {
            return inv.armorItemInSlot(Halplibe53Bridge.armorShapeFor(legacySlot));
        } catch (Throwable t) {
            return null;
        }
    }

                                                                                  
                                                                                      
    public static net.minecraft.core.block.Block blockIdentity(net.minecraft.core.block.Block b) {
        return b;
    }

                                                                            
                                                                            
                                                                             
                                                                          
                                                                          
                                                                             
                                                                            
                                           
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void armorModelNoop(Object self, net.minecraft.client.render.model.ModelBase m) {
    }

    public static turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier modifyTrommelSafe(
                    String modid, String name) {
        net.minecraft.core.data.registry.recipe.RecipeRegistry recipes =
                        net.minecraft.core.data.registry.Registries.RECIPES;
        net.minecraft.core.data.registry.recipe.RecipeNamespace namespace = recipes.getItem(modid);
        net.minecraft.core.data.registry.recipe.RecipeGroup<?> group =
                        namespace == null ? null : namespace.getItem("trommel");
        String leaf = name.startsWith("trommel/") ? name.substring("trommel/".length()) : name;
        if (hasTrommelRecipe(group, leaf)) {
            return turniplabs.halplibe.helper.RecipeBuilder.ModifyTrommel(modid, leaf);
        }
        String renamed = leaf.replace("_", "");
        if (!leaf.equals(renamed) && hasTrommelRecipe(group, renamed)) {
            return turniplabs.halplibe.helper.RecipeBuilder.ModifyTrommel(modid, renamed);
        }
        com.legacybridge.Logger.warn("[bta73] trommel recipe " + modid + ":" + name
                        + " not found - modification skipped");
                                                                             
                                                                           
        if (hasTrommelRecipe(recipes.TROMMEL, "sand")) return new LbNoopTrommelModifier("sand");
        java.util.List<String> anchors = new java.util.ArrayList<String>(recipes.TROMMEL.keySet());
        java.util.Collections.sort(anchors);
        for (String anchor : anchors) {
            if (hasTrommelRecipe(recipes.TROMMEL, anchor)) return new LbNoopTrommelModifier(anchor);
        }
        throw new IllegalStateException("No native trommel recipe can anchor the inert modifier for " + modid + ":" + name);
    }

    private static boolean hasTrommelRecipe(net.minecraft.core.data.registry.recipe.RecipeGroup<?> group, String key) {
        return group != null && group.getItem(key) instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryTrommel;
    }

    public static turniplabs.halplibe.helper.recipeBuilders.modifiers.WorkbenchModifier modifyWorkbenchSafe(
                    String name) {
        try {
            return turniplabs.halplibe.helper.RecipeBuilder.ModifyWorkbench(name);
        } catch (Throwable t) {
            String alt = name.replace("_", "");
            if (!alt.equals(name)) {
                try {
                        return turniplabs.halplibe.helper.RecipeBuilder.ModifyWorkbench(alt);
                } catch (Throwable ignored) {
                }
            }
            com.legacybridge.Logger.warn("[bta73] workbench recipe " + name
                            + " not found - modification skipped");
            return LbNoopWorkbenchModifier.INSTANCE;
        }
    }

    public static turniplabs.halplibe.helper.recipeBuilders.modifiers.FurnaceModifier modifyFurnaceSafe(
                    String name) {
        try {
            return turniplabs.halplibe.helper.RecipeBuilder.ModifyFurnace(name);
        } catch (Throwable t) {
            String alt = name.replace("_", "");
            if (!alt.equals(name)) {
                try {
                        return turniplabs.halplibe.helper.RecipeBuilder.ModifyFurnace(alt);
                } catch (Throwable ignored) {
                }
            }
            com.legacybridge.Logger.warn("[bta73] furnace recipe " + name
                            + " not found - modification skipped");
            return LbNoopFurnaceModifier.INSTANCE;
        }
    }

    public static turniplabs.halplibe.helper.recipeBuilders.modifiers.BlastFurnaceModifier modifyBlastFurnaceSafe(
                    String name) {
        try {
            return turniplabs.halplibe.helper.RecipeBuilder.ModifyBlastFurnace(name);
        } catch (Throwable t) {
            String alt = name.replace("_", "");
            if (!alt.equals(name)) {
                try {
                        return turniplabs.halplibe.helper.RecipeBuilder.ModifyBlastFurnace(alt);
                } catch (Throwable ignored) {
                }
            }
            com.legacybridge.Logger.warn("[bta73] blast furnace recipe " + name
                            + " not found - modification skipped");
            return LbNoopBlastFurnaceModifier.INSTANCE;
        }
    }

                                                                             
                                                                            
                                                                    
    private static final class LbNoopTrommelModifier
                    extends turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier {
        private LbNoopTrommelModifier(String anchor) {
            super("minecraft", anchor);
        }

        @Override
        public void deleteRecipe() {
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier addEntry(
                        net.minecraft.core.WeightedRandomLootObject entry, double weight) {
            return this;
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier removeEntries(
                        net.minecraft.core.item.ItemStack stack) {
            return this;
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier removeEntry(
                        net.minecraft.core.item.ItemStack stack, double weight) {
            return this;
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier setWeight(
                        net.minecraft.core.item.ItemStack stack, double weight, double newWeight) {
            return this;
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.TrommelModifier setWeights(
                        net.minecraft.core.item.ItemStack stack, double weight) {
            return this;
        }

        @Override
        public void recalculateWeights() {
        }
    }

    private static final class LbNoopWorkbenchModifier
                    extends turniplabs.halplibe.helper.recipeBuilders.modifiers.WorkbenchModifier {
        static final LbNoopWorkbenchModifier INSTANCE = new LbNoopWorkbenchModifier();

        private LbNoopWorkbenchModifier() {
            super("workbench/boat");
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.WorkbenchModifier removeRecipe(
                        String name) {
            return this;
        }
    }

    private static final class LbNoopFurnaceModifier
                    extends turniplabs.halplibe.helper.recipeBuilders.modifiers.FurnaceModifier {
        static final LbNoopFurnaceModifier INSTANCE = new LbNoopFurnaceModifier();

        private LbNoopFurnaceModifier() {
            super("furnace/coal_ores_to_coal");
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.FurnaceModifier removeRecipe(
                        String name) {
            return this;
        }
    }

    private static final class LbNoopBlastFurnaceModifier
                    extends turniplabs.halplibe.helper.recipeBuilders.modifiers.BlastFurnaceModifier {
        static final LbNoopBlastFurnaceModifier INSTANCE = new LbNoopBlastFurnaceModifier();

        private LbNoopBlastFurnaceModifier() {
            super("blast_furnace/coal_ores_to_coal");
        }

        @Override
        public turniplabs.halplibe.helper.recipeBuilders.modifiers.BlastFurnaceModifier removeRecipe(
                        String name) {
            return this;
        }
    }

                                                                           
                                                                        
    public static void createTileEntity2(Class<? extends net.minecraft.core.block.entity.TileEntity> teClass,
                    NamespaceID nsid) {
        try {
            TileEntityDispatcher.addMapping(teClass, nsid);
            com.legacybridge.Logger.info("[bta73] tile entity registered: " + nsid + " -> " + teClass.getName());
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] createTileEntity(" + nsid + ") failed: " + t);
        }
    }

                                                                                  
    public static void createTileEntity3(Class<? extends net.minecraft.core.block.entity.TileEntity> teClass,
                    NamespaceID nsid, String name) {
        createTileEntity2(teClass, nsid);
    }

                                                                                
      
                                                                       
                                                                            
                                                                            
                                                                             
                                                                          
                                            

    private static final java.util.List<Object[]> deferredModelRegs =
                    new java.util.concurrent.CopyOnWriteArrayList<Object[]>();

    public static void setBlockModel(net.minecraft.core.block.Block block, java.util.function.Supplier<?> supplier) {
        deferredModelRegs.add(new Object[] {"block", block, supplier});
    }

    public static void setBlockColor(net.minecraft.core.block.Block block, java.util.function.Supplier<?> supplier) {
        deferredModelRegs.add(new Object[] {"blockcolor", block, supplier});
    }

    public static void setItemModel(net.minecraft.core.item.Item item, java.util.function.Supplier<?> supplier) {
        deferredModelRegs.add(new Object[] {"item", item, supplier});
    }

    public static void setEntityModel(Class<?> entityClass, java.util.function.Supplier<?> rendererSupplier) {
        deferredModelRegs.add(new Object[] {"entity", entityClass, rendererSupplier});
    }

    public static void setTileEntityModel(Class<?> teClass, java.util.function.Supplier<?> rendererSupplier) {
        deferredModelRegs.add(new Object[] {"tileentity", teClass, rendererSupplier});
    }

                                                                     
                                                                           
                                                                          
                                                                           
                                                                           
                                             
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void flushDeferredModels(String kind, Object dispatcher) {
        if (dispatcher == null) return;
        java.util.List<Object[]> registered = new java.util.ArrayList<Object[]>();
        for (Object[] d : deferredModelRegs) {
            try {
                if (!kind.equals(d[0])) continue;
                Object target = d[1];
                if ("block".equals(kind)
                        && com.legacybridge.client.LegacyBlockModelReplay.alreadyInstalled(dispatcher, target)) continue;
                java.util.function.Supplier<?> s = (java.util.function.Supplier<?>) d[2];
                Object model = s == null ? null : s.get();
                if (model == null) continue;
                String op = "entity".equals(kind) || "tileentity".equals(kind)
                                ? "assignRenderer" : "addDispatch";
                for (Method mm : dispatcher.getClass().getMethods()) {
                    if (!mm.getName().equals(op)) continue;
                    Class<?>[] pp = mm.getParameterTypes();
                    if (pp.length != 2) continue;
                    boolean firstOk = pp[0] == Class.class
                                    ? target instanceof Class
                                    : pp[0].isInstance(target);
                    if (firstOk && pp[1].isInstance(model)) {
                        mm.invoke(dispatcher, target, model);
                        if ("block".equals(kind)) {
                            com.legacybridge.client.LegacyBlockModelReplay.installed(dispatcher, target, model);
                        }
                        registered.add(new Object[] {target, model});
                        break;
                    }
                }
            } catch (Throwable t) {
                com.legacybridge.Logger.warn("[bta73] deferred model flush(" + kind + ") failed: " + t);
                t.printStackTrace();
            }
        }
                                                                              
                                                                               
                                                                            
                                   
        if ("block".equals(kind)) {
            try {
                java.lang.reflect.Field df = null;
                for (Class<?> k = dispatcher.getClass(); k != null && df == null; k = k.getSuperclass()) {
                    try { df = k.getDeclaredField("dispatches"); } catch (NoSuchFieldException ignored) { }
                }
                if (df != null) {
                    df.setAccessible(true);
                    Object map = df.get(dispatcher);
                    if (map instanceof Map) {
                        for (Object ent : ((Map<?, ?>) map).entrySet()) {
                            try {
                                Object eb = ((Map.Entry<?, ?>) ent).getKey();
                                Object em = ((Map.Entry<?, ?>) ent).getValue();
                                if (eb != null && em != null) repairSlabParent(eb, em, dispatcher);
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
                                                                            
                                                                           
                                                                        
                                                                           
                                                                             
                                                                                
                                                                              
                                                                        
                                                                              
                                                                        
        }
        if ("item".equals(kind)) {
            upgradeBrokenItemBlockModels(dispatcher);
        }
    }

                                                                            
                                                                               
                                                                                
                                                                               
                                                                               
                                                                          
                                                                            
                                                                            
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    private static void upgradeBrokenItemBlockModels(Object itemDisp) {
        try {
            if (itemDisp == null) return;
            java.lang.reflect.Field dfm = null;
            for (Class<?> k = itemDisp.getClass(); k != null && dfm == null; k = k.getSuperclass()) {
                try { dfm = k.getDeclaredField("dispatches"); } catch (NoSuchFieldException ignored) { }
            }
            if (dfm != null) {
                dfm.setAccessible(true);
                Map<Object, Object> dmap = (dfm.get(itemDisp) instanceof Map)
                                ? (Map<Object, Object>) dfm.get(itemDisp) : null;
                if (dmap != null) {
                    Class<?> imb = Class.forName("net.minecraft.client.render.item.model.ItemModelBlock");
                    int upgraded = 0;
                    for (int ii = 0; ii < net.minecraft.core.item.Item.itemsList.length; ii++) {
                        Object it = net.minecraft.core.item.Item.itemsList[ii];
                        if (!(it instanceof net.minecraft.core.item.block.ItemBlock)) continue;
                        Object cur = dmap.get(it);
                        boolean broken = cur == null
                                        || (cur.getClass().getName().endsWith("ItemModelStandard")
                                                        && !itemHasAssignedIcon(cur));
                        if (!broken) continue;
                        try {
                            Object nm = imb.getConstructor(net.minecraft.core.item.block.ItemBlock.class)
                                            .newInstance((net.minecraft.core.item.block.ItemBlock) it);
                            dmap.put(it, nm);
                            upgraded++;
                        } catch (Throwable ignored) {
                        }
                    }
                    if (upgraded > 0) {
                        com.legacybridge.Logger.info("[bta73] item model upgraded to ItemModelBlock for "
                                        + upgraded + " block item(s)");
                    }
                }
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] item-model upgrade pass failed: " + t);
        }
    }

                                                                      
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    private static boolean itemHasAssignedIcon(Object model) {
        try {
            Object icon = model.getClass().getField("icon").get(model);
            Object unassigned = net.minecraft.client.render.item.model.ItemModelStandard.class
                            .getField("ITEM_TEXTURE_UNASSIGNED").get(null);
            return icon != null && !icon.equals(unassigned);
        } catch (Throwable t) {
            return true;                                
        }
    }

                                                                        
                                                       
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    private static void repairSlabParent(Object block, Object model, Object dispatcher) {
        try {
            Class<?> c = model.getClass();
            java.lang.reflect.Field pm = null;
            for (Class<?> k = c; k != null && pm == null; k = k.getSuperclass()) {
                try { pm = k.getDeclaredField("parentModel"); } catch (NoSuchFieldException ignored) { }
            }
            if (pm == null) return;
            pm.setAccessible(true);
            if (pm.get(model) != null) return;
            Object logic = block.getClass().getMethod("getLogic").invoke(block);
            java.lang.reflect.Field mb = null;
            for (Class<?> k = logic.getClass(); k != null && mb == null; k = k.getSuperclass()) {
                try { mb = k.getDeclaredField("modelBlock"); } catch (NoSuchFieldException ignored) { }
            }
            if (mb == null) return;
            mb.setAccessible(true);
            Object parentBlock = mb.get(logic);
            if (parentBlock == null) return;
            for (Method mm : dispatcher.getClass().getMethods()) {
                if (!mm.getName().equals("getDispatch")) continue;
                Class<?>[] pp = mm.getParameterTypes();
                if (pp.length == 1 && pp[0].isInstance(parentBlock)) {
                    Object parent = mm.invoke(dispatcher, parentBlock);
                    if (parent != null) pm.set(model, parent);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
    }

                                                                               
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void replayDeferredModels() {
        try {
            flushDeferredModels("block",
                            net.minecraft.client.render.block.model.BlockModelDispatcher.getInstance());
        } catch (Throwable ignored) { }
        try {
            flushDeferredModels("item",
                            net.minecraft.client.render.item.model.ItemModelDispatcher.getInstance());
        } catch (Throwable ignored) { }
        try {
            flushDeferredModels("blockcolor",
                            net.minecraft.client.render.block.color.BlockColorDispatcher.getInstance());
        } catch (Throwable ignored) { }
        try {
            flushDeferredModels("entity",
                            net.minecraft.client.render.EntityRendererDispatcher.instance);
        } catch (Throwable ignored) { }
        try {
            flushDeferredModels("tileentity",
                            net.minecraft.client.render.TileEntityRenderDispatcher.instance);
        } catch (Throwable ignored) { }
    }

                                                                       
                                                
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void initializeAllFiles(String namespace,
                    net.minecraft.client.render.texture.stitcher.AtlasStitcher stitcher, int flags) {
        try {
            Class<?> helper = Class.forName("turniplabs.halplibe.helper.TextureHelper");
            for (Method mm : helper.getMethods()) {
                if (!mm.getName().equals("initializeAllFiles")) continue;
                Class<?>[] p = mm.getParameterTypes();
                if (p.length == 3 && p[2] == boolean.class) {
                    invokeMaybeInstance(helper, mm, namespace, stitcher, Boolean.valueOf(flags != 0));
                    return;
                }
            }
            com.legacybridge.Logger.warn("[bta73] halplibe 6.x initializeAllFiles not found");
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] initializeAllFiles(" + namespace + ") failed: " + t);
        }
    }

                                                                         
                                                                       
                                                                          
                                                                         

                                                                        
                                                                          
                                                                       
                           
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void lightmapSet1i73(Object receiver, int coord) {
        try {
            net.minecraft.client.render.renderer.GLRenderer.setLightmapCoord1i(coord);
        } catch (Throwable ignored) {
        }
    }

                                                                                
                                                                        
                                                                       
                                                                             
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static boolean lightmapEnabled73() {
        return true;
    }

                                                                    
                                               
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void lightmapSetCoord73(int coord) {
        try {
            net.minecraft.client.render.renderer.GLRenderer.setLightmapCoord1i(coord);
        } catch (Throwable ignored) {
        }
    }

                                       
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static int lightmapMax73(int a, int b) {
        return Math.max(a, b);
    }

                                                                         
                                                                   
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static int lightmapCoord73(int i, int j) {
        int l = Math.max(i, 4);
        return (l << 20) + (l << 4) + (j << 16) + (j << 4);
    }

                                                                   
                                                    
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static int blockWorldColor73(Object target, net.minecraft.core.world.WorldSource src,
                    int x, int y, int z) {
        try {
            net.minecraft.client.render.block.color.BlockColor bc =
                            (net.minecraft.client.render.block.color.BlockColor) target;
            return bc.getWorldColor(src, x, y, z, 0);
        } catch (Throwable t) {
            return 0xFFFFFF;
        }
    }

                                                                          
                                                           
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static Object colorDispatch73(Object dispatcher, Object block) {
        try {
            Object d = net.minecraft.client.render.block.color.BlockColorDispatcher
                            .class.getMethod("getInstance").invoke(null);
            Object r = d.getClass().getMethod("getDispatch",
                            Class.forName("net.minecraft.core.block.Block"))
                            .invoke(d, block);
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                            
                                                                       
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static boolean shouldSideBeRendered73(Object target, net.minecraft.core.world.WorldSource src,
                    org.joml.primitives.AABBd aabb, int x, int y, int z, int sideId) {
        try {
            net.minecraft.client.render.block.model.BlockModelStandard m =
                            (net.minecraft.client.render.block.model.BlockModelStandard) target;
            org.joml.primitives.AABBdc box = aabb != null ? aabb : null;
            net.minecraft.core.util.helper.Side side =
                            net.minecraft.core.util.helper.Side.fromId(sideId & 7);
            return m.shouldSideBeRendered(src, box, x, y, z, side);
        } catch (Throwable t) {
            return false;
        }
    }

                                                                            
                                                                    
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static void legacySetupRotations73(Object renderer, net.minecraft.core.entity.Mob mob,
                    float yaw, float pitch, float extra) {
        try {
            org.joml.Matrix4f m = net.minecraft.client.render.renderer.GLRenderer.modelM4f();
            m.rotateY((float) org.joml.Math.toRadians(yaw));
            try {
                if (mob.isRemoved() || mob.getHealth() <= 0.0F) {
                    m.rotateZ((float) org.joml.Math.toRadians(90.0f));
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

                                                                           
                                                            
    public static void neighborChanged73(Object target, net.minecraft.core.world.World w,
                    int x, int y, int z, int legacyId) {
        try {
            net.minecraft.core.block.Block self = (net.minecraft.core.block.Block) target;
            Object handle = com.legacybridge.LegacyIdMap.blockHandleById(legacyId);
            net.minecraft.core.block.Block nb = handle instanceof net.minecraft.core.block.Block
                            ? (net.minecraft.core.block.Block) handle : null;
            self.onNeighborChanged(w, new net.minecraft.core.world.pos.TilePos(x, y, z), nb);
        } catch (Throwable ignored) {
        }
    }

                                                                            
                                           
    public static boolean isBuried73(Object target, net.minecraft.core.world.World w,
                    int x, int y, int z) {
        try {
            int above = w.getBlockId(x, y + 1, z);
            if (above == 0) return false;
            Object b = com.legacybridge.LegacyIdMap.blockHandleById(above);
            if (b == null) return false;
            Object logic = b.getClass().getMethod("getLogic").invoke(b);
            Object opaque = logic.getClass().getMethod("isOpaqueCube").invoke(logic);
            return Boolean.TRUE.equals(opaque);
        } catch (Throwable t) {
            return false;
        }
    }

                                                                              
                                                                   
    public static boolean useBucketCompat73(Object bucket, net.minecraft.core.entity.player.Player player,
                    net.minecraft.core.item.ItemStack stack) {
        return false;
    }

                                                                     
                                                                        
                                                                
    public static void fallingClickNoop73(Object target, net.minecraft.core.world.World world,
                    int x, int y, int z, net.minecraft.core.util.helper.Side side,
                    net.minecraft.core.entity.player.Player player, double d1, double d2) {
    }

    public static boolean fallingClickNoopZ73(Object target, net.minecraft.core.world.World world,
                    int x, int y, int z, net.minecraft.core.util.helper.Side side,
                    net.minecraft.core.entity.player.Player player, double d1, double d2) {
        return false;
    }

                                                                                 
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static String debugString73(Object mc) {
        return "";
    }

                                                                 
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static String worldName73(Object mc) {
        try {
            Object mci = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
            Object w = mci.getClass().getField("theWorld").get(mci);
            if (w == null) return "";
            Object s = w.getClass().getMethod("getSaveName").invoke(w);
            return s != null ? String.valueOf(s) : "";
        } catch (Throwable t) {
            try {
                Object mci = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
                Object w = mci.getClass().getField("theWorld").get(mci);
                if (w == null) return "";
                Object s = w.getClass().getMethod("getLevelName").invoke(w);
                return s != null ? String.valueOf(s) : "";
            } catch (Throwable t2) {
                return "";
            }
        }
    }

                                                            
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static String positionLine73(Object mc) {
        try {
            Object mci = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
            Object p = mci.getClass().getField("thePlayer").get(mci);
            if (p == null) return "P: n/a";
            double x = ((Number) p.getClass().getMethod("getX").invoke(p)).doubleValue();
            double y = ((Number) p.getClass().getMethod("getY").invoke(p)).doubleValue();
            double z = ((Number) p.getClass().getMethod("getZ").invoke(p)).doubleValue();
            return "P: " + x + "/" + y + " " + z;
        } catch (Throwable t) {
            return "P: n/a";
        }
    }

                                                                          
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public static boolean gameSettingsFlag73(Object mc) {
        try {
            Object mci = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
            Object gs = mci.getClass().getField("gameSettings").get(mci);
            if (gs == null) return false;
            java.lang.reflect.Method[] ms = gs.getClass().getMethods();
            for (java.lang.reflect.Method m : ms) {
                if (m.getName().equals("showFPS") && m.getParameterCount() == 0
                                && m.getReturnType() == boolean.class) {
                    return ((Boolean) m.invoke(gs)).booleanValue();
                }
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }
}
