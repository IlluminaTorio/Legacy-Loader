package com.legacybridge;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

   
                                                                    
                                                                           
                                                                            
                                                         
  
                                                                           
                                                                             
                                                                          
  
                                                                       
                                                                    
                                                                        
                                                                          
                                                                          
                                                                         
                                                                     
                                                                           
                             
   
public final class LegacyEntityRegistry {

    public static class EntityEntry {
        public String modId;
        public Class<?> entityClass;
        public String name;
        public int legacyId;
        public boolean registered;
        public boolean failed;
    }

                                                                     
    private static final Map<Class<?>, Object> renderers = new LinkedHashMap<Class<?>, Object>();
                                                                          
    private static final List<Object[]> spawns = new ArrayList<Object[]>();
    private static final List<EntityEntry> entities = new ArrayList<EntityEntry>();

    private LegacyEntityRegistry() {
    }

                                                                             

    public static synchronized void registerEntity(String modId, Class<?> entityClass, String name, int legacyId) {
        EntityEntry e = new EntityEntry();
        e.modId = modId == null ? "unknown" : modId;
        e.entityClass = entityClass;
        e.name = name;
        e.legacyId = legacyId;
        entities.add(e);
                                                                         
                                  
        try {
            com.legacybridge.bridge.LegacyEntityBridge.noteLegacyEntityClass(entityClass);
        } catch (Throwable ignored) {
        }
        BridgeRuntime.REGISTRY_LOG.add(new String[]{e.modId, "entity",
                entityClass.getName() + " = " + name + ":" + legacyId});
        Logger.info("[entity] recorded " + entityClass.getName() + " (" + name + " id " + legacyId
                + ") from " + e.modId + " - applying");
        applyEntity(e);
    }

                                                                              
                                                                           
    public static synchronized Class<?> byLegacyName(String name) {
        if (name == null || name.isEmpty()) return null;
        for (int i = entities.size() - 1; i >= 0; i--) {
            EntityEntry e = entities.get(i);
            if (name.equals(e.name)) return e.entityClass;
        }
        return switch (name) {
            case "Cow" -> net.minecraft.core.entity.animal.MobCow.class;
            case "Pig" -> net.minecraft.core.entity.animal.MobPig.class;
            case "Chicken" -> net.minecraft.core.entity.animal.MobChicken.class;
            case "Sheep" -> net.minecraft.core.entity.animal.MobSheep.class;
            case "Squid" -> net.minecraft.core.entity.animal.MobSquid.class;
            case "Wolf" -> net.minecraft.core.entity.animal.MobWolf.class;
            case "Creeper" -> net.minecraft.core.entity.monster.MobCreeper.class;
            case "Giant" -> net.minecraft.core.entity.monster.MobGiant.class;
            case "Zombie" -> net.minecraft.core.entity.monster.MobZombie.class;
            case "PigZombie", "ZombiePig" -> net.minecraft.core.entity.monster.MobZombiePig.class;
            case "Skeleton" -> net.minecraft.core.entity.monster.MobSkeleton.class;
            case "Spider" -> net.minecraft.core.entity.monster.MobSpider.class;
            case "Slime" -> net.minecraft.core.entity.monster.MobSlime.class;
            case "Ghast" -> net.minecraft.core.entity.monster.MobGhast.class;
            default -> null;
        };
    }

    public static synchronized void addRenderer(Class<?> entityClass, Object render) {
        if (entityClass == null || render == null) return;
        renderers.put(entityClass, render);
        Logger.info("[entity] renderer recorded: " + entityClass.getName() + " -> "
                + render.getClass().getName());
    }

                                                                           
                                                                            
                                                                            
                                                                       
                                                                       
                                                                       
                                       
    private static final Map<Class<?>, Object> RESOLVED = new LinkedHashMap<Class<?>, Object>();
    private static final Object RESOLVE_MISS = new Object();

    public static Object resolveRendererFor(Class<?> entityClass) {
        if (entityClass == null) return null;
        if (entityClass.getName().startsWith("net.minecraft.")) return null;                 
                                                                       
                                                                              
                                                                             
                                                                             
        if (net.minecraft.core.entity.player.Player.class.isAssignableFrom(entityClass)) return null;
        Object cached;
        synchronized (RESOLVED) {
            cached = RESOLVED.get(entityClass);
        }
        if (cached != null) return cached == RESOLVE_MISS ? null : cached;
        for (Class<?> c = entityClass; c != null && c != Object.class
                        && !c.getName().startsWith("net.minecraft."); c = c.getSuperclass()) {
            Object render = renderers.get(c);
            if (render == null) continue;
            Object adapter = com.legacybridge.client.LegacyEntityRendererAdapter
                            .create(entityClass, render);
            if (adapter == null) break;
            synchronized (RESOLVED) {
                RESOLVED.put(entityClass, adapter);
            }
            Logger.info("[entity] dynamic renderer: " + entityClass.getName()
                            + " -> " + render.getClass().getName());
            return adapter;
        }
                                                                  
                                                                        
                                                                             
        if(java.util.Set.of("EntityM4DWalkingDead","EntityM4DCorruptedCorpse","EntityM4DDarkZombie","EntityM4DBuster","EntitySkeleton1").contains(entityClass.getName())){
            var owner=BridgeRuntime.ownerOfClass(entityClass.getName());
            if(owner!=null&&("mine4dead".equals(owner.id)||("skeleton1".equals(owner.id)&&"EntitySkeleton1".equals(entityClass.getName())))){
                Object adapter=com.legacybridge.client.LegacyEntityRendererAdapter.create(entityClass,new net.minecraft.src.RenderLiving(new net.minecraft.src.ModelBiped(),.5f));
                if(adapter!=null){synchronized(RESOLVED){RESOLVED.put(entityClass,adapter);}return adapter;}
            }
        }
        synchronized (RESOLVED) {
            RESOLVED.put(entityClass, RESOLVE_MISS);
        }
        return null;
    }

                                                                          
                                                                              
                                                                              
                                                  
    private static final java.util.Set<Object> INITED =
                    java.util.Collections.synchronizedSet(new java.util.HashSet<Object>());

    public static void ensureInited(Object adapter, Class<?> entityClass, Object dispatcher) {
        if (adapter == null || dispatcher == null) return;
        if (INITED.contains(adapter)) return;
        try {
            Class<?> dispCls = Class.forName("net.minecraft.client.render.EntityRendererDispatcher");
            java.lang.reflect.Method m = adapter.getClass()
                            .getMethod("init", Class.class, dispCls);
            m.invoke(adapter, entityClass, dispatcher);
        } catch (Throwable t) {
            Logger.debug("[entity] ensureInited failed for " + entityClass.getName() + ": " + t);
        }
        INITED.add(adapter);
    }

    public static synchronized void addSpawn(Class<?> entityClass, int weight, int min, int max,
                                             Object creatureType, Object biomes) {
        spawns.add(new Object[]{entityClass, Integer.valueOf(weight), Integer.valueOf(min),
                Integer.valueOf(max), creatureType, biomes});
        BridgeRuntime.REGISTRY_LOG.add(new String[]{"?", "spawn",
                entityClass.getName() + " w=" + weight + " " + min + "-" + max});
    }

                                                                             

                                                                         
    private static void applyEntity(EntityEntry e) {
        try {
            Class<?> dispatcherClass = Class.forName("net.minecraft.core.entity.EntityDispatcher");
            Object dispatcher = dispatcherClass.getMethod("getInstance").invoke(null);
            Class<?> nsidClass = Class.forName("net.minecraft.core.util.collection.NamespaceID");
            Class<?> factoryClass = Class.forName("net.minecraft.core.entity.factories.EntityFactory");
                                                
            try {
                Object classMap = dispatcherClass.getField("classToEntryMap").get(dispatcher);
                if (classMap instanceof Map && ((Map<?, ?>) classMap).containsKey(e.entityClass)) {
                    e.registered = true;
                    return;
                }
            } catch (Throwable ignored) {
            }
            String ns = e.modId;
            String path = LegacyContentRegistry.slugify(e.name == null ? e.entityClass.getSimpleName() : e.name);
            Object nsid = nsidClass.getMethod("fromPool", String.class, String.class)
                    .invoke(null, ns, "entity/" + path);
                                                                             
            final Class<?> entityClass = e.entityClass;
            Object factory = java.lang.reflect.Proxy.newProxyInstance(
                    LegacyEntityRegistry.class.getClassLoader(),
                    new Class<?>[]{factoryClass},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            if (method.getName().equals("createEntity") && args != null && args.length == 1) {
                                for (java.lang.reflect.Constructor<?> c : entityClass.getDeclaredConstructors()) {
                                    Class<?>[] pt = c.getParameterTypes();
                                    if (pt.length == 1 && pt[0].isInstance(args[0])) {
                                        c.setAccessible(true);
                                        return c.newInstance(args[0]);
                                    }
                                }
                                Logger.warn("[entity] no (World) ctor on " + entityClass.getName());
                            }
                            return null;
                        }
                    });
            String nameKey = "entity." + ns + "." + path + ".name";
                                                                          
            Method add4 = null;
            for (Method m : dispatcherClass.getMethods()) {
                if (m.getName().equals("addMapping") && m.getParameterCount() == 4) {
                    add4 = m;
                    break;
                }
            }
            if (add4 == null) {
                Method add3 = dispatcherClass.getMethod("addMapping", Class.class, nsidClass, factoryClass);
                add3.invoke(dispatcher, entityClass, nsid, factory);
            } else {
                add4.invoke(dispatcher, entityClass, nsid, factory, nameKey);
            }
            LegacyContentRegistry.putTranslation(nameKey,
                    LegacyContentRegistry.prettify(e.name == null ? entityClass.getSimpleName() : e.name));
            e.registered = true;
            Logger.info("[entity] dispatcher mapping: " + entityClass.getName() + " -> " + ns + ":entity/" + path);
                                                                 
            registerNetEntry(entityClass);
        } catch (Throwable t) {
            e.failed = true;
            Logger.error("[entity] dispatcher mapping FAILED for " + e.entityClass.getName(), t);
        }
    }

                                                                                     

                                                                               
    private static final java.util.concurrent.atomic.AtomicInteger NEXT_NET_TYPE =
                    new java.util.concurrent.atomic.AtomicInteger(100);
                                                        
    private static final java.util.Set<Class<?>> netEntered = java.util.Collections.newSetFromMap(
                    new java.util.IdentityHashMap<Class<?>, Boolean>());
    private static volatile boolean netEntryUnsupported;

                                                                           
                                                                             
                                                                             
                                                                          
    public static void registerNetEntry(Class<?> entityClass) {
        if (entityClass == null || netEntryUnsupported) return;
        synchronized (netEntered) {
            if (!netEntered.add(entityClass)) return;
        }
        try {
            Class<?> vehicleEntryIface = Class.forName("net.minecraft.core.net.entity.IVehicleEntry");
            Class<?> trackedEntryIface = Class.forName("net.minecraft.core.net.entity.ITrackedEntry");
            Class<?> netEntityHandler = Class.forName("net.minecraft.core.net.entity.NetEntityHandler");
                                                                               
                                                                            
            int type = NEXT_NET_TYPE.getAndIncrement();
            Object entry = java.lang.reflect.Proxy.newProxyInstance(
                            LegacyEntityRegistry.class.getClassLoader(),
                            new Class<?>[]{vehicleEntryIface, trackedEntryIface},
                            new LegacyNetEntryHandler(entityClass, type));
                                                            
            Method register = null;
            for (Method m : netEntityHandler.getMethods()) {
                if (m.getName().equals("registerNetworkEntry") && m.getParameterCount() == 2) {
                    register = m;
                    break;
                }
            }
            if (register == null) {
                netEntryUnsupported = true;
                Logger.warn("[entity] NetEntityHandler.registerNetworkEntry(entry,type) not found - "
                                + "legacy entities will NOT sync to the client");
                return;
            }
            register.setAccessible(true);
            register.invoke(null, entry, type);
            Logger.info("[entity] net entry registered: " + entityClass.getName()
                            + " (vehicle type " + type + ")");
        } catch (Throwable t) {
            netEntryUnsupported = true;
            Logger.warn("[entity] net entry registration failed for " + entityClass.getName() + ": " + t);
        }
    }

                                                               
      
                              
                                                                      
                                                               
                                                                           
                                                                               
                                                                
                                                                                         
                                                             
                                                                                
                                                  
                                                                               
    private static final class LegacyNetEntryHandler implements java.lang.reflect.InvocationHandler {
        private final Class<?> entityClass;
        private final int type;
        private final java.lang.reflect.Field trainVariant;
        private final java.lang.reflect.Field volatileFuse;

        LegacyNetEntryHandler(Class<?> entityClass, int type) {
            this.entityClass = entityClass;
            this.type = type;
            java.lang.reflect.Field variant = null;
            boolean originalTrain = entityClass.getName().equals("EntityMinecartBis")
                    && entities.stream().anyMatch(entry -> entry.entityClass == entityClass
                    && "train".equals(entry.modId));
            if (originalTrain) {
                try {
                    java.lang.reflect.Field field = entityClass.getField("minecartType");
                    if (field.getType() == int.class) variant = field;
                } catch (NoSuchFieldException ignored) {
                }
            }
            this.trainVariant = variant;
            java.lang.reflect.Field fuse=null;
            boolean originalMoreOres=(entityClass.getName().equals("EntityVolPrimed")||entityClass.getName().equals("EntityVolChanger"))
                    && entities.stream().anyMatch(entry->entry.entityClass==entityClass&&"moreores".equals(entry.modId));
            if(originalMoreOres)try{
                var field=entityClass.getField("fuse");if(field.getType()==int.class)fuse=field;
            }catch(NoSuchFieldException ignored){}
            this.volatileFuse=fuse;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                if ("toString".equals(name)) return "LegacyNetEntry[" + entityClass.getName() + "]";
                if ("hashCode".equals(name)) return Integer.valueOf(System.identityHashCode(entityClass));
                if ("equals".equals(name)) return proxy == args[0];
                return null;
            }
            if ("getAppliedClass".equals(name)) return entityClass;
            if ("getTrackingDistance".equals(name)) return Integer.valueOf(160);
            if ("getMovementPacketDelay".equals(name)) return Integer.valueOf(2);
            if ("sendMotionUpdates".equals(name)) return Boolean.TRUE;
            if ("onEntityTracked".equals(name)) return null;
            if ("getSpawnPacket".equals(name)) {
                                           
                try {
                    Object entity = args[1];
                    Class<?> packetCls = Class.forName("net.minecraft.core.net.packet.PacketAddEntity");
                                                                         
                                                                                        
                    java.lang.reflect.Constructor<?> c = null;
                    for (java.lang.reflect.Constructor<?> cc : packetCls.getConstructors()) {
                        Class<?>[] pt = cc.getParameterTypes();
                        if (pt.length == 7 && pt[0].getName().endsWith("Entity")) {
                            c = cc;
                            break;
                        }
                    }
                    if (c != null) {
                        Double vx = entityClass.getField("xd").getDouble(entity);
                        Double vy = entityClass.getField("yd").getDouble(entity);
                        Double vz = entityClass.getField("zd").getDouble(entity);
                        int metadata = -1;
                        if (trainVariant != null) metadata = trainVariant.getInt(entity);
                        if (volatileFuse != null) metadata = volatileFuse.getInt(entity);
                        return c.newInstance(entity, Integer.valueOf(metadata), Integer.valueOf(-1), vx, vy, vz, null);
                    }
                                                              
                    return packetCls.getConstructor(
                                    Class.forName("net.minecraft.core.entity.Entity")).newInstance(entity);
                } catch (Throwable t) {
                    Logger.warn("[entity] getSpawnPacket failed for " + entityClass.getName() + ": " + t);
                    return null;
                }
            }
            if ("getEntity".equals(name)) {
                                                                                        
                try {
                    Object world = args[0];
                    double x = (Double) args[1], y = (Double) args[2], z = (Double) args[3];
                    int meta = args[4] instanceof Integer ? (Integer) args[4] : 0;
                    if (trainVariant != null && (meta < 0 || meta > 15)) meta = 0;
                    double xd = args[6] instanceof Double ? (Double) args[6] : 0.0;
                    double yd = args[7] instanceof Double ? (Double) args[7] : 0.0;
                    double zd = args[8] instanceof Double ? (Double) args[8] : 0.0;
                    Object out = null;
                    boolean positionedByCtor = false;
                                                                                     
                    for (java.lang.reflect.Constructor<?> cc : entityClass.getDeclaredConstructors()) {
                        Class<?>[] pt = cc.getParameterTypes();
                        if (pt.length == 5 && pt[0].isInstance(world)
                                        && pt[1] == double.class && pt[2] == double.class
                                        && pt[3] == double.class && pt[4] == int.class) {
                            cc.setAccessible(true);
                            out = cc.newInstance(world, x, y, z, meta);
                            positionedByCtor = true;
                            break;
                        }
                    }
                                                                             
                                                                  
                    if (out == null) {
                        for (java.lang.reflect.Constructor<?> cc : entityClass.getDeclaredConstructors()) {
                            Class<?>[] pt = cc.getParameterTypes();
                            if (pt.length == 5 && pt[0].isInstance(world)
                                            && pt[1] == double.class && pt[2] == double.class
                                            && pt[3] == double.class && pt[4] == boolean.class) {
                                cc.setAccessible(true);
                                out = cc.newInstance(world, x, y, z, Boolean.FALSE);
                                positionedByCtor = true;
                                break;
                            }
                        }
                    }
                                                         
                    if (out == null) {
                        for (java.lang.reflect.Constructor<?> cc : entityClass.getDeclaredConstructors()) {
                            Class<?>[] pt = cc.getParameterTypes();
                            if (pt.length == 4 && pt[0].isInstance(world)
                                            && pt[1] == double.class && pt[2] == double.class
                                            && pt[3] == double.class) {
                                cc.setAccessible(true);
                                out = cc.newInstance(world, x, y, z);
                                positionedByCtor = true;
                                break;
                            }
                        }
                    }
                                                   
                    if (out == null) {
                        for (java.lang.reflect.Constructor<?> cc : entityClass.getDeclaredConstructors()) {
                            Class<?>[] pt = cc.getParameterTypes();
                            if (pt.length == 1 && pt[0].isInstance(world)) {
                                cc.setAccessible(true);
                                out = cc.newInstance(world);
                                break;
                            }
                        }
                    }
                    if (out == null) {
                        Logger.warn("[entity] client factory: no usable ctor on " + entityClass.getName());
                        return null;
                    }
                    if (!positionedByCtor) {
                                                                               
                                                                                
                                                                     
                        try {
                            entityClass.getField("x").setDouble(out, x);
                            entityClass.getField("y").setDouble(out, y);
                            entityClass.getField("z").setDouble(out, z);
                        } catch (Throwable ignored) {
                        }
                    }
                    try {
                        entityClass.getField("xd").setDouble(out, xd);
                        entityClass.getField("yd").setDouble(out, yd);
                        entityClass.getField("zd").setDouble(out, zd);
                    } catch (Throwable ignored) {
                    }
                    if (volatileFuse != null && meta >= 0) volatileFuse.setInt(out,meta);
                    return out;
                } catch (Throwable t) {
                    Logger.warn("[entity] client factory failed for " + entityClass.getName() + ": " + t);
                    return null;
                }
            }
            return null;
        }
    }

                                                                   
    public static void applyRenderers() {
        if (renderers.isEmpty()) return;
        int ok = 0;
        try {
            Class<?> dispatcherCls = Class.forName("net.minecraft.client.render.EntityRendererDispatcher");
            Object dispatcher = null;
                                                                              
                                                                             
            try {
                dispatcher = dispatcherCls.getField("instance").get(null);
            } catch (Throwable tryMethod) {
                dispatcher = dispatcherCls.getMethod("getInstance").invoke(null);
            }
            if (dispatcher == null) {
                Logger.warn("[entity] EntityRendererDispatcher.instance is null");
                return;
            }
            Method assign = null;
            for (Method m : dispatcherCls.getMethods()) {
                if (m.getName().equals("assignRenderer") && m.getParameterCount() == 2) {
                    assign = m;
                    break;
                }
            }
            if (assign == null) {
                Logger.warn("[entity] assignRenderer(Class, EntityRenderer) not found");
                return;
            }
            Class<?> rendererCls = Class.forName("net.minecraft.client.render.entity.EntityRenderer");
            Class<?> playerCls = Class.forName("net.minecraft.core.entity.player.Player");
            boolean firstDiag = true;
            for (Map.Entry<Class<?>, Object> en : renderers.entrySet()) {
                try {
                    if (firstDiag) {
                        firstDiag = false;
                        Logger.info("[entity] diag first renderer " + en.getKey().getName()
                                + " value=" + en.getValue().getClass().getName()
                                + " cl=" + en.getValue().getClass().getClassLoader()
                                + " shimRenderCl=" + net.minecraft.src.Render.class.getClassLoader()
                                + " isRender=" + (en.getValue() instanceof net.minecraft.src.Render));
                    }
                    if (playerCls.isAssignableFrom(en.getKey())) {
                                                                                  
                                                                                   
                                                                                
                                                                                   
                        Logger.warn("[entity] refusing player renderer override for "
                                + en.getKey().getName() + " (" + en.getValue().getClass().getName() + ")");
                        continue;
                    }
                    Object adapter = com.legacybridge.client.LegacyEntityRendererAdapter
                            .create(en.getKey(), en.getValue());
                    if (adapter != null && rendererCls.isInstance(adapter)) {
                        assign.invoke(dispatcher, en.getKey(), adapter);
                                                                                  
                                                                              
                                                                           
                                                 
                        synchronized (RESOLVED) {
                            RESOLVED.put(en.getKey(), adapter);
                        }
                        ok++;
                        Logger.info("[entity] renderer assigned: " + en.getKey().getName()
                                + " -> " + adapter.getClass().getName());
                    } else if (firstDiag || ok == 0) {
                        Logger.warn("[entity] adapter rejected for " + en.getKey().getName()
                                + ": adapter=" + adapter);
                    }
                } catch (Throwable t) {
                    Logger.warn("[entity] renderer assign failed for " + en.getKey().getName() + ": " + t);
                }
            }
                                                                               
                                                                             
                                                                                   
                                                                     
                                                                              
                                                                           
                                                                              
                                                                     
            try {
                java.util.List<Class<?>> loaded =
                                com.legacybridge.LegacyClassLoader.allLoadedClasses();
                java.util.Map<Class<?>, Object> toAssign =
                                new java.util.LinkedHashMap<Class<?>, Object>();
                for (Map.Entry<Class<?>, Object> en : renderers.entrySet()) {
                    Class<?> base = en.getKey();
                    if (playerCls.isAssignableFrom(base)) continue;
                    Object adapter = com.legacybridge.client.LegacyEntityRendererAdapter
                                    .create(base, en.getValue());
                    if (adapter == null || !rendererCls.isInstance(adapter)) continue;
                    for (Class<?> cand : loaded) {
                        if (cand == base || renderers.containsKey(cand)
                                        || toAssign.containsKey(cand)) continue;
                        if (base.isAssignableFrom(cand) && !playerCls.isAssignableFrom(cand)) {
                            toAssign.put(cand, adapter);
                        }
                    }
                }
                for (Map.Entry<Class<?>, Object> e2 : toAssign.entrySet()) {
                    try {
                        assign.invoke(dispatcher, e2.getKey(), e2.getValue());
                        synchronized (RESOLVED) {
                            RESOLVED.put(e2.getKey(), e2.getValue());
                        }
                        ok++;
                        Logger.info("[entity] renderer expanded: " + e2.getKey().getName()
                                        + " -> (inherited adapter) " + e2.getValue().getClass().getName());
                    } catch (Throwable t) {
                        Logger.warn("[entity] renderer expand failed for "
                                        + e2.getKey().getName() + ": " + t);
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[entity] subclass renderer expansion failed: " + t);
            }
                                                   
            try {
                net.minecraft.src.RenderManager.instance.renderPosX = getDoubleField(dispatcher, "xOld");
                net.minecraft.src.RenderManager.instance.renderPosY = getDoubleField(dispatcher, "yOld");
                net.minecraft.src.RenderManager.instance.renderPosZ = getDoubleField(dispatcher, "zOld");
            } catch (Throwable ignored) {
            }
        } catch (ClassNotFoundException notClient) {
                                               
        } catch (Throwable t) {
            Logger.warn("[entity] renderer application failed: " + t);
        }
        Logger.info("[entity] renderers assigned: " + ok + "/" + renderers.size());
    }

    private static double getDoubleField(Object o, String name) {
        try {
            java.lang.reflect.Field f = null;
            for (Class<?> c = o.getClass(); c != null && f == null; c = c.getSuperclass()) {
                try {
                    f = c.getDeclaredField(name);
                    f.setAccessible(true);
                } catch (NoSuchFieldException ignored) {
                }
            }
            return f == null ? 0.0 : f.getDouble(o);
        } catch (Throwable t) {
            return 0.0;
        }
    }

                                                                    
    public static Object rendererFor(Class<?> entityClass) {
        synchronized (LegacyEntityRegistry.class) {
            if (entityClass == null) return null;
            Object direct = renderers.get(entityClass);
            if (direct != null) return direct;
            for (Map.Entry<Class<?>, Object> en : renderers.entrySet()) {
                if (en.getKey().isAssignableFrom(entityClass)) return en.getValue();
            }
        }
        return null;
    }

    public static List<EntityEntry> entities() {
        synchronized (LegacyEntityRegistry.class) {
            return new ArrayList<EntityEntry>(entities);
        }
    }

    public static int rendererCount() {
        synchronized (LegacyEntityRegistry.class) {
            return renderers.size();
        }
    }

    public static int entityCount() {
        synchronized (LegacyEntityRegistry.class) {
            return entities.size();
        }
    }

                                                                                         
        public static synchronized void registerTileRenderer(Class<?> tileClass, Object renderer) {
                TILE_RENDERERS.put(tileClass, renderer);
        }

        private static final java.util.Map<Class<?>, Object> TILE_RENDERERS =
                        new java.util.concurrent.ConcurrentHashMap<Class<?>, Object>();

        public static Object tileRendererFor(Class<?> tileClass) {
                return TILE_RENDERERS.get(tileClass);
        }
}
