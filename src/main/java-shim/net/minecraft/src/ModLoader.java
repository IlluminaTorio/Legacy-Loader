package net.minecraft.src;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;

import java.lang.reflect.Field;

   
                                                                              
                                    
  
                                                                               
                                                                        
                                                                    
                                                                          
               
   
public final class ModLoader {

    public static final String VERSION = "ModLoader Beta 1.7.3";
    public static final java.util.Properties props = new java.util.Properties();
    public static java.util.logging.Level cfgLoggingLevel = java.util.logging.Level.FINER;

    public static void loadConfig() throws java.io.IOException {
        com.legacybridge.LegacyModProperties.loadConfig();
    }

    public static void saveConfig() throws java.io.IOException {
        com.legacybridge.LegacyModProperties.saveConfig();
    }

    private ModLoader() {
    }

                                                                                

    public static void AddName(Object instance, String name) {
        BridgeRuntime.shimAddName(ModLoader.class.getClassLoader(), instance, name);
    }

    public static void addName(Object instance, String name) {
        AddName(instance, name);
    }

    public static void RegisterBlock(net.minecraft.src.Block block) {
        BridgeRuntime.shimRegisterBlock(ModLoader.class.getClassLoader(), block);
        createDefaultItemBlock(block);
    }

    public static void registerBlock(net.minecraft.src.Block block) {
        RegisterBlock(block);
    }

                                                                        
                                                                        
                                                                            
                                                                           
                                                                            
                                                                            
                                                                          
                                                              
    private static void createDefaultItemBlock(net.minecraft.src.Block block) {
        try {
            if (block == null) return;
                                                                                 
                                                                                        
            if(com.legacybridge.LegacyLampCompat.kind(block)!=0)return;
            if(com.legacybridge.LegacyLightModCompat.exactBlock(block))return;
            if(com.legacybridge.LegacyLightSensorCompat.exactBlock(block))return;
            int blockId = block.blockID;
            if (blockId <= 0 || blockId >= Item.itemsList.length) return;
            if (Item.itemsList[blockId] != null) return;                             
            new ItemBlock(blockId - 256);
        } catch (Throwable ignored) {
        }
    }

    public static void RegisterBlock(net.minecraft.src.Block block, Class itemClass) {
                                                                               
        com.legacybridge.LegacyContentRegistry.noteBlockItemClass(block, itemClass);
        BridgeRuntime.shimRegisterBlock(ModLoader.class.getClassLoader(), block);
    }

    public static void registerBlock(net.minecraft.src.Block block, Class itemClass) {
        RegisterBlock(block, itemClass);
    }

                                                                             
                                                                                  
    public static void AddRenderer(Class entityClass, Object render) {
        BridgeRuntime.shimAddRenderer(ModLoader.class.getClassLoader(), entityClass, render);
    }

    public static void addRenderer(Class entityClass, Object render) {
        AddRenderer(entityClass, render);
    }

                                                                         
                                                                            
                                                               
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void AddRenderer(java.util.Map renderers) {
        if (renderers == null) return;
        for (Object eo : renderers.entrySet()) {
            java.util.Map.Entry e = (java.util.Map.Entry) eo;
            Object k = e.getKey(), v = e.getValue();
            if (k instanceof Class && v != null) {
                BridgeRuntime.shimAddRenderer(ModLoader.class.getClassLoader(), (Class) k, v);
            }
        }
    }

    @SuppressWarnings("rawtypes")
    public static void addRenderer(java.util.Map renderers) {
        AddRenderer(renderers);
    }

    public static void AddRecipe(ItemStack output, Object... params) {
        BridgeRuntime.shimAddRecipe(ModLoader.class.getClassLoader(), output, params);
    }

    public static void addRecipe(ItemStack output, Object... params) {
        AddRecipe(output, params);
    }

    public static void AddShapelessRecipe(ItemStack output, Object... params) {
        BridgeRuntime.shimAddShapelessRecipe(ModLoader.class.getClassLoader(), output, params);
    }

    public static void addShapelessRecipe(ItemStack output, Object... params) {
        AddShapelessRecipe(output, params);
    }

    public static void AddSmelting(int input, ItemStack output) {
        BridgeRuntime.shimAddSmelting(ModLoader.class.getClassLoader(), input, output);
    }

    public static void addSmelting(int input, ItemStack output) {
        AddSmelting(input, output);
    }

    public static void RegisterTileEntity(Class tileEntityClass, String id) {
        BridgeRuntime.shimRegisterTileEntity(ModLoader.class.getClassLoader(), tileEntityClass, id);
    }

    public static void registerTileEntity(Class tileEntityClass, String id) {
        RegisterTileEntity(tileEntityClass, id);
    }

    public static void RegisterEntityID(Class entityClass, String name, int id) {
        BridgeRuntime.shimRegisterEntityID(ModLoader.class.getClassLoader(), entityClass, name, id);
    }

    public static void registerEntityID(Class entityClass, String name, int id) {
        RegisterEntityID(entityClass, name, id);
    }

    public static void AddSpawn(Class entityClass, int weightedProb, int min, int max, EnumCreatureType type) {
        AddSpawn(entityClass, weightedProb, min, max, type, (BiomeGenBase[]) null);
    }

    public static void AddSpawn(Class entityClass, int weightedProb, int min, int max,
                                EnumCreatureType type, BiomeGenBase... biomes) {
        BridgeRuntime.shimAddSpawn(ModLoader.class.getClassLoader(), entityClass, weightedProb, min, max, type, biomes);
    }

    public static void addSpawn(Class entityClass, int weightedProb, int min, int max, EnumCreatureType type) {
        AddSpawn(entityClass, weightedProb, min, max, type);
    }

                                                                                

    public static int AddOverride(String file, String texture) {
        return BridgeRuntime.shimAddOverride(ModLoader.class.getClassLoader(), file, texture);
    }

    public static int addOverride(String file, String texture) {
        return AddOverride(file, texture);
    }

                                                                            
                                                                                              
    public static void addOverride(String file, String texture, int index) {
        BridgeRuntime.shimAddOverrideAt(ModLoader.class.getClassLoader(), file, texture, index);
    }

    public static int getUniqueSpriteIndex(String file) {
        return BridgeRuntime.shimGetUniqueSpriteIndex(ModLoader.class.getClassLoader(), file);
    }

    public static void addTextureOverride(String file, String texture, int index) {
        addOverride(file, texture, index);
    }

                                                                               

    private static final java.util.Map<String, String> LOCALIZATIONS =
            new java.util.HashMap<String, String>();
    private static int modelIdCounter = 4000;

    public static Minecraft getMinecraftInstance() {
        return (Minecraft) BridgeRuntime.shimGetMinecraftInstance();
    }

    public static void AddLocalization(String key, String value) {
        com.legacybridge.Logger.info("[AddLocalization] " + key + " = \"" + value + "\"");
        LOCALIZATIONS.put(key, value);
        StringTranslate.getInstance().put(key, value);
                                                                          
                                                                        
                                                                           
                                                   
        com.legacybridge.LegacyContentRegistry.addLocalization(key, value);
    }

    public static void addLocalization(String key, String value) {
        AddLocalization(key, value);
    }

    public static String getLocalization(String key) {
        return LOCALIZATIONS.get(key);
    }

                                                                              
    public static String getRawLocalization(String key) {
        return LOCALIZATIONS.get(key);
    }

    public static int AddAllFuel(int itemId) {
        return com.legacybridge.LegacyFuelCallbacks.burnTime(itemId);
    }

    public static int addAllFuel(int itemId) {
        return com.legacybridge.LegacyFuelCallbacks.burnTime(itemId);
    }

    public static int AddArmor(String texture) {
                                                                              
                                                                           
        return com.legacybridge.LegacyArmorBridge.addArmor(texture);
    }

    public static int addArmor(String texture) {
        return AddArmor(texture);
    }

    public static void OpenGUI(Player player, GuiScreen screen) {
        com.legacybridge.Logger.info("[gui] ModLoader.OpenGUI " + (screen == null ? "null" : screen.getClass().getName()));
        com.legacybridge.LegacyGuiBridge.openGui(player, null, screen);
    }

    public static void openGUI(Player player, GuiScreen screen) {
        OpenGUI(player, screen);
    }

                                                                                  
    public static void openGUI(Player player, int guiId, TileEntity tileEntity, GuiScreen screen) {
        com.legacybridge.LegacyGuiBridge.openGui(player, tileEntity, screen);
    }

    public static void OpenGUI(Player player, int guiId, TileEntity tileEntity, GuiScreen screen) {
        openGUI(player, guiId, tileEntity, screen);
    }

    public static void RegisterKey(BaseMod mod, KeyBinding binding, boolean allowRepeat) {
                                                                        
                                                                         
                                                       
        com.legacybridge.bridge.LegacyInputBridge.registerKey(mod, binding, allowRepeat);
    }

    public static void SetInGameHook(BaseMod mod, boolean enable, boolean useClock) {
        BridgeRuntime.shimSetInGameHook(mod, enable, useClock);
    }

    public static void setInGameHook(BaseMod mod, boolean enable, boolean useClock) {
        SetInGameHook(mod, enable, useClock);
    }

    public static int getUniqueBlockModelID(BaseMod mod, boolean full3D) {
        int id = modelIdCounter++;
                                                                             
                                                                            
                                                                       
                                                                            
        com.legacybridge.LegacyShapeRegistry.noteCustomModel(id, mod);
        return id;
    }

    public static int getUniqueBlockModelID(BaseMod mod, boolean full3D, boolean flag) {
        return getUniqueBlockModelID(mod, full3D);
    }

                                                                               
    private static int nextEntityId = 3000;

                                                                     
    private static final java.util.logging.Logger LEGACY_LOG =
            java.util.logging.Logger.getLogger("ModLoader");

    public static java.util.logging.Logger getLogger() {
        return LEGACY_LOG;
    }

    public static java.util.logging.Logger getLogger(String name) {
        return java.util.logging.Logger.getLogger(name);
    }

    public static int getUniqueEntityId() {
        return ++nextEntityId;
    }

    public static int GetUniqueEntityId() {
        return getUniqueEntityId();
    }

                                                                             
                                                                          
                                                                  
                                                                          
    public static boolean[] usedItemSprites = com.legacybridge.LegacyTextureBridge.originalSlots("/gui/items.png");
    public static boolean[] usedTerrainSprites = com.legacybridge.LegacyTextureBridge.originalSlots("/terrain.png");

                                                                                     
    public static Object getPrivateValue(Class<?> clazz, Object instance, int index) {
        if(clazz==net.minecraft.core.world.World.class&&(instance==null||instance instanceof net.minecraft.core.world.World)&&index==22)
            return com.legacybridge.bridge.LegacyWorldBridge.getAutosavePeriod((net.minecraft.core.world.World)instance);
                                                                          
                                                                                              
        if(clazz==CraftingManager.class&&instance==CraftingManager.getInstance()&&index==1)
            return CraftingManager.getInstance().getRecipeList();
        if(clazz==net.minecraft.src.SoundManager.class&&instance instanceof net.minecraft.src.SoundManager){
                                                                             
                                                                          
            if(index==0)try{return net.minecraft.client.sound.SoundEngine.class.getMethod("getSoundSystem").invoke(null);}catch(ReflectiveOperationException|LinkageError unavailable){return null;}
            if(index==1)return new net.minecraft.src.SoundPool();
        }
        if (index==3 && instance==null && clazz.getName().equals("net.minecraft.src.RenderPlayer"))
            return com.legacybridge.LegacyArmorBridge.legacyPrefixTable();
        try {
            Field f = com.legacybridge.LegacyMemberAccess.field(clazz, index);
            f.setAccessible(true);
            return f.get(instance);
        } catch (Throwable t) {
            Logger.warn("getPrivateValue failed for " + clazz.getName() + "#" + index + ": " + t);
            return null;
        }
    }

    public static Object getPrivateValue(Class<?> clazz, Object instance, String field) {
        if(clazz==net.minecraft.core.world.World.class&&(instance==null||instance instanceof net.minecraft.core.world.World)&&("p".equals(field)||"autosavePeriod".equals(field)))
            return com.legacybridge.bridge.LegacyWorldBridge.getAutosavePeriod((net.minecraft.core.world.World)instance);
                                                                             
                                                                                          
        if(clazz==CraftingManager.class && instance==CraftingManager.getInstance() && ("b".equals(field)||"recipes".equals(field)))return CraftingManager.getInstance().getRecipeList();
        if(clazz==ModLoader.class&&instance==null){
            if("usedItemSprites".equals(field))return BridgeRuntime.textures().usedSlots(BridgeRuntime.owner(ModLoader.class.getClassLoader()),"/gui/items.png");
            if("usedTerrainSprites".equals(field))return BridgeRuntime.textures().usedSlots(BridgeRuntime.owner(ModLoader.class.getClassLoader()),"/terrain.png");
        }
        if(clazz!=null&&instance==null&&clazz.getName().equals("net.minecraft.core.entity.EntityDispatcher")&&
                java.util.Set.of("a","stringToClassMapping","field_1611_a").contains(field)){
                                                                                     
            return new java.util.AbstractMap<String,Class<?>>() {
                @Override public Class<?> get(Object key){
                    return key instanceof String name?com.legacybridge.LegacyEntityRegistry.byLegacyName(name):null;
                }
                @Override public java.util.Set<Entry<String,Class<?>>> entrySet(){
                    java.util.Map<String,Class<?>> result=new java.util.LinkedHashMap<>();
                    result.putAll(net.minecraft.core.entity.EntityDispatcher.Legacy.keyToClassMap);
                    for(var e:com.legacybridge.LegacyEntityRegistry.entities())if(e.registered)result.put(e.name,e.entityClass);
                    return java.util.Collections.unmodifiableMap(result).entrySet();
                }
            };
        }
        try {
            Field f = com.legacybridge.LegacyMemberAccess.field(clazz, field);
            f.setAccessible(true);
            return f.get(instance);
        } catch (Throwable t) {
            Logger.warn("getPrivateValue failed for " + clazz.getName() + "#" + field + ": " + t);
            return null;
        }
    }

                                                                        
                                                                              
    public static boolean DispenseEntity(net.minecraft.core.world.World world,
            double x, double y, double z, int xVel, int zVel, ItemStack item) {
        for (Object candidate : java.util.List.copyOf(BridgeRuntime.REGISTERED_MODS)) {
            if (!(candidate instanceof BaseMod mod)) continue;
            com.legacybridge.LegacyModContainer owner = BridgeRuntime.ownerOfClass(mod.getClass().getName());
            if (owner != null) BridgeRuntime.pushOwner(owner);
            try {
                if (mod.DispenseEntity(world, x, y, z, xVel, zVel, item)) return true;
            } finally {
                if (owner != null) BridgeRuntime.popOwner();
            }
        }
        return false;
    }

    public static boolean isModLoaded(String modName) {
        for (Object m : BridgeRuntime.REGISTERED_MODS) {
            if (m.getClass().getSimpleName().equals(modName) || m.getClass().getName().equals(modName)) return true;
        }
        return false;
    }

    public static java.util.List getLoadedMods() {
        return BridgeRuntime.REGISTERED_MODS;
    }

                                                         
    static void registerMod(BaseMod mod) {
        BridgeRuntime.registerMod(mod, ModLoader.class.getClassLoader());
    }

                                                                               

                                                                                      
    public static void AddAchievementDesc(net.minecraft.src.Achievement ach, String name, String desc) {
        if (ach != null) {
            ach.achievementDescription = desc != null ? desc : name;
            ach.setNameSafe(name);
            AddAchievementDesc((net.minecraft.core.achievement.Achievement)ach,name,desc);
        }
    }

    public static void AddAchievementDesc(net.minecraft.core.achievement.Achievement ach, String name, String desc) {
        if(ach==null)return;
        String key=ach.getStatKey();
        if(name!=null)AddLocalization(key,name);
        if(desc!=null)AddLocalization(key+".desc",desc);
    }

    public static void addAchievementDesc(net.minecraft.core.achievement.Achievement ach, String name, String desc) {
        AddAchievementDesc(ach, name, desc);
    }

    public static void AddSpawn(String name, int weight, EnumCreatureType type) {
        AddSpawn(name, weight, type, (BiomeGenBase[]) null);
    }

    public static void AddSpawn(String name, int weight, EnumCreatureType type, BiomeGenBase... biomes) {
        Class<?> entity = com.legacybridge.LegacyEntityRegistry.byLegacyName(name);
        if (entity != null) AddSpawn(entity, weight, type, biomes);
    }

    public static void RemoveSpawn(String name, EnumCreatureType type) {
        RemoveSpawn(name, type, (BiomeGenBase[]) null);
    }

    public static void RemoveSpawn(String name, EnumCreatureType type, BiomeGenBase... biomes) {
        Class<?> entity = com.legacybridge.LegacyEntityRegistry.byLegacyName(name);
        if (entity != null) RemoveSpawn(entity, type, biomes);
    }

    public static void addSpawn(String name, int weight, EnumCreatureType type) { AddSpawn(name, weight, type); }
    public static void addSpawn(String name, int weight, EnumCreatureType type, BiomeGenBase... biomes) {
        AddSpawn(name, weight, type, biomes);
    }
    public static void removeSpawn(String name, EnumCreatureType type) { RemoveSpawn(name, type); }
    public static void removeSpawn(String name, EnumCreatureType type, BiomeGenBase... biomes) {
        RemoveSpawn(name, type, biomes);
    }

                                                                                       
    public static void AddSpawn(Class entityClass, int weightedProb, EnumCreatureType type) {
        BridgeRuntime.shimAddSpawn(ModLoader.class.getClassLoader(), entityClass, weightedProb,
                        1, 4, type, null);
    }

    public static void addSpawn(Class entityClass, int weightedProb, EnumCreatureType type) {
        AddSpawn(entityClass, weightedProb, type);
    }

                                                                           
    public static void AddSpawn(Class entityClass, int weightedProb, EnumCreatureType type, BiomeGenBase... biomes) {
        BridgeRuntime.shimAddSpawnBiomes(ModLoader.class.getClassLoader(), entityClass, weightedProb, type, biomes);
    }

    public static void addSpawn(Class entityClass, int weightedProb, EnumCreatureType type, BiomeGenBase... biomes) {
        AddSpawn(entityClass, weightedProb, type, biomes);
    }

                                                         
    public static void RemoveSpawn(Class entityClass, EnumCreatureType type) {
        BridgeRuntime.shimRemoveSpawn(ModLoader.class.getClassLoader(), entityClass, type, null);
    }

    public static void removeSpawn(Class entityClass, EnumCreatureType type) {
        RemoveSpawn(entityClass, type);
    }


                                                             
    public static void RemoveSpawn(Class entityClass, EnumCreatureType type, BiomeGenBase... biomes) {
        BridgeRuntime.shimRemoveSpawn(ModLoader.class.getClassLoader(), entityClass, type, biomes);
    }

    public static void removeSpawn(Class entityClass, EnumCreatureType type, BiomeGenBase... biomes) {
        RemoveSpawn(entityClass, type, biomes);
    }

                                                                                        
    public static void SetInGUIHook(BaseMod mod, boolean enable, boolean clock) {
        BridgeRuntime.shimSetHook(ModLoader.class.getClassLoader(), mod, enable, false);
    }

    public static void setInGUIHook(BaseMod mod, boolean enable, boolean clock) {
        SetInGUIHook(mod, enable, clock);
    }

                                                      
    public static void ThrowException(String message, Throwable t) {
        Logger.error(message, t);
        throw new RuntimeException(message, t);
    }

    public static void throwException(String message, Throwable t) {
        ThrowException(message, t);
    }

                                            
    public static void addAnimation(net.minecraft.src.TextureFX anim) {
        BridgeRuntime.shimAddAnimation(ModLoader.class.getClassLoader(), anim);
    }

                                     
    public static boolean isGUIOpen(Class screenClass) {
        return BridgeRuntime.shimIsGuiOpen(ModLoader.class.getClassLoader(), screenClass);
    }

                                                                              
                                                                        
                                                                   
                                                                                 
    public static void setPrivateValue(Class clazz, Object instance, int index, Object value) {
        if(clazz==net.minecraft.core.world.World.class&&(instance==null||instance instanceof net.minecraft.core.world.World)&&index==22&&value instanceof Number n){
            com.legacybridge.bridge.LegacyWorldBridge.setAutosavePeriod((net.minecraft.core.world.World)instance,n.intValue());return;
        }
        try {
            Field f = com.legacybridge.LegacyMemberAccess.field(clazz, index);
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                if (instance != null) {
                                                                            
                                                                        
                }
                f.setAccessible(true);
                f.set(null, value);
                return;
            }
            if (instance == null) {
                Logger.warn("[ModLoader] setPrivateValue(int) instance field "
                                + clazz.getName() + "#" + index + " with null instance");
                return;
            }
            f.setAccessible(true);
            f.set(instance, value);
        } catch (Throwable t) {
            Logger.warn("[ModLoader] setPrivateValue(int) failed: " + t);
        }
    }

                                                                                  
    public static void setPrivateValue(Class clazz, Object instance, String name, Object value) {
        if(clazz==net.minecraft.core.world.World.class&&(instance==null||instance instanceof net.minecraft.core.world.World)&&("p".equals(name)||"autosavePeriod".equals(name))&&value instanceof Number n){
            com.legacybridge.bridge.LegacyWorldBridge.setAutosavePeriod((net.minecraft.core.world.World)instance,n.intValue());return;
        }
        if (com.legacybridge.LegacyMobCaps.captureLegacyFieldWrite(clazz, instance, name, value)) return;
        try {
            Field f = com.legacybridge.LegacyMemberAccess.field(clazz, name);
            f.setAccessible(true);
            f.set(instance, value);
        } catch (Throwable t) {
            Logger.warn("[ModLoader] setPrivateValue(String) failed: " + t);
        }
    }

                                                                                 
    public static void RegisterTileEntity(Class tileEntityClass, String id,
                    net.minecraft.src.TileEntitySpecialRenderer renderer) {
        RegisterTileEntity(tileEntityClass, id);
        if (renderer != null) {
            BridgeRuntime.shimAddTileRenderer(ModLoader.class.getClassLoader(), tileEntityClass, renderer);
        }
    }

    public static void registerTileEntity(Class tileEntityClass, String id,
                    net.minecraft.src.TileEntitySpecialRenderer renderer) {
        RegisterTileEntity(tileEntityClass, id, renderer);
    }

                                                              
    public static void RegisterAllTextureOverrides(RenderEngine engine) {
        BridgeRuntime.shimRegisterAllTextureOverrides(ModLoader.class.getClassLoader(), engine);
    }

    public static void registerAllTextureOverrides(RenderEngine engine) {
        RegisterAllTextureOverrides(engine);
    }

                                                                        
    public static void OpenGUI(net.minecraft.core.entity.player.Player player, int guiId,
                    IInventory inventory, Container container) {
        if (container != null) {
            com.legacybridge.LegacyCompat.openContainerGuiServer(player, 0, null, container);
        }
    }

                                                                
    public static boolean SetInGameHook2(BaseMod mod, boolean enable, boolean clock) {
        SetInGameHook(mod, enable, clock);
        return true;
    }

                                                              
    public static Object getMinecraftServerInstance() {
        return BridgeRuntime.shimMinecraftServer();
    }

                                                                                
    public static void setPrivateValue2(Class clazz, Object instance, String name, Object value) {
        setPrivateValue(clazz, instance, name, value);
    }
}
