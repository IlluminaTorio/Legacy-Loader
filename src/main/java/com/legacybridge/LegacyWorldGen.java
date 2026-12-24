package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

   
                                                                         
                                                                             
  
                               
  
                                                                            
                                                                            
                                                                             
                                                                             
                                                                         
                                                   
  
                                                                          
                                                                             
                                                                                
                                                                           
                                                                               
                                                                        
                                                                          
                                                                              
                                                                        
  
                                                                           
                                                            
  
                                                                           
                                                                             
                                                                          
                                                                     
  
                                                                     
                                                                        
                                          
   
public final class LegacyWorldGen {
    private static final Map<Object,Set<Long>> DECORATED_OVERWORLD=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final Map<Object,Set<Long>> DECORATED_NETHER=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

                                                                                             
    private record GeneratorKey(Class<?> type,boolean nether){}
    private static final Map<GeneratorKey, java.lang.invoke.MethodHandle> GEN_METHODS = new HashMap<>();

                                                                                   
    private static final java.util.concurrent.atomic.AtomicInteger genChunks =
                    new java.util.concurrent.atomic.AtomicInteger();

                                                                            
                                    
    private static final java.util.concurrent.atomic.AtomicInteger rngMinX =
                    new java.util.concurrent.atomic.AtomicInteger(Integer.MAX_VALUE);
    private static final java.util.concurrent.atomic.AtomicInteger rngMaxX =
                    new java.util.concurrent.atomic.AtomicInteger(Integer.MIN_VALUE);
    private static final java.util.concurrent.atomic.AtomicInteger rngMinZ =
                    new java.util.concurrent.atomic.AtomicInteger(Integer.MAX_VALUE);
    private static final java.util.concurrent.atomic.AtomicInteger rngMaxZ =
                    new java.util.concurrent.atomic.AtomicInteger(Integer.MIN_VALUE);

                                                                     
    private static final ThreadLocal<String> GENERATOR_OWNER = new ThreadLocal<String>();
    private static final Map<Class<?>,String> GENERATOR_NAMES = new java.util.concurrent.ConcurrentHashMap<Class<?>,String>();
    public static int resolveOreBlockId(int id) {
        String owner=GENERATOR_OWNER.get();
        if(owner==null){var c=BridgeRuntime.owner(LegacyWorldGen.class.getClassLoader());if(c!=null)owner=c.id;}
        return LegacyIdMap.blockBtaForOwner(owner,id);
    }

    private static final ThreadLocal<Integer> DECOR_DEPTH = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return Integer.valueOf(0);
        }
    };

                                                                             
                                                                        
                                                
    public static boolean isDecorating() {
        return DECOR_DEPTH.get().intValue() > 0;
    }

    private LegacyWorldGen() {}

                                                                             

    public static void onDecorateOverworld(Object chunk) {
        decorate(chunk, false);
    }

    public static void onDecorateNether(Object chunk) {
        decorate(chunk, true);
    }

    private static void decorate(Object chunk, boolean nether) {
                                                                               
        if (DECOR_DEPTH.get().intValue() > 0) return;
        try {
            Object world = worldOf(chunk);
            if (world == null) return;
            long key = coordsKey(chunk, world);
            Set<Long> seen = (nether?DECORATED_NETHER:DECORATED_OVERWORLD).computeIfAbsent(world,k->ConcurrentHashMap.newKeySet());
            if (!seen.add(key)) return;
            long cx = (key >> 32);
            long cz = (key & 0xFFFFFFFFL);
            Random rand = new Random(key ^ seedOf(world));
            DECOR_DEPTH.set(Integer.valueOf(1));
            long started = System.currentTimeMillis();
            int modCount = 0;
                                                                                 
                                                                             
                                                                            
                                                                     
                                                                            
                                                                              
                                                                            
                                                                              
                                                                            
                                                                            
                                                                            
            boolean prevFinding = setFindingSpawnPoint(world, true);
            try {
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                    if (mod == null) continue;
                    try {
                        java.lang.invoke.MethodHandle m = genMethodOf(mod, nether);
                        if (m == null) continue;
                        modCount++;
                                                                          
                                                                            
                                                                         
                                                                           
                                                                           
                                                                                
                        int bx = ((int) cx) << 4;
                        int bz = ((int) cz) << 4;
                        String previousOwner = GENERATOR_OWNER.get();
                        String owner = GENERATOR_NAMES.computeIfAbsent(mod.getClass(), type -> {
                            LegacyModContainer container = BridgeRuntime.ownerOfClass(type.getName());
                            return container == null ? "" : container.id;
                        });
                        GENERATOR_OWNER.set(owner);
                        try { m.invoke(mod, world, rand, bx, bz); }
                        finally { if (previousOwner == null) GENERATOR_OWNER.remove(); else GENERATOR_OWNER.set(previousOwner); }
                    } catch (Throwable t) {
                        Throwable cause = (t instanceof java.lang.reflect.InvocationTargetException
                                        && t.getCause() != null) ? t.getCause() : t;
                        Logger.warn("worldgen hook failed on " + mod.getClass().getSimpleName()
                                + ": " + cause);
                    }
                }
            } finally {
                setFindingSpawnPoint(world, prevFinding);
                DECOR_DEPTH.set(Integer.valueOf(0));
            }
            long took = System.currentTimeMillis() - started;
                                                                           
                                                                    
                                                                          
            int chunkNo = genChunks.incrementAndGet();
            int icx = (int) cx, icz = (int) cz;
            int cur = rngMinX.get();
            while (icx < cur && !rngMinX.compareAndSet(cur, icx)) cur = rngMinX.get();
            cur = rngMaxX.get();
            while (icx > cur && !rngMaxX.compareAndSet(cur, icx)) cur = rngMaxX.get();
            cur = rngMinZ.get();
            while (icz < cur && !rngMinZ.compareAndSet(cur, icz)) cur = rngMinZ.get();
            cur = rngMaxZ.get();
            while (icz > cur && !rngMaxZ.compareAndSet(cur, icz)) cur = rngMaxZ.get();
            boolean verbose = Boolean.getBoolean("legacybridge.probe10");
            if (chunkNo == 1 || (chunkNo % 200) == 0 || (verbose && chunkNo <= 90)) {
                Logger.info("[worldgen] decorated chunk (" + icx + "," + icz + ") nether=" + nether
                                + " mods=" + modCount + " took=" + took + "ms (chunk #"
                                + chunkNo + "; range so far x=" + rngMinX.get() + ".." + rngMaxX.get()
                                + " z=" + rngMinZ.get() + ".." + rngMaxZ.get() + ")");
            }
            if (took > 10_000L) {
                Logger.warn("[worldgen] chunk (" + cx + "," + cz + ") decoration took " + took
                        + " ms with " + modCount + " mod hook(s) - see stack below; "
                        + "if this repeats, the culprit mod's generator is stuck");
                dumpStack("[worldgen] slow decorate stack");
            }
        } catch (Throwable t) {
            Logger.warn("decorate failed: " + root(t));
        }
    }

                                                                         
    private static java.lang.invoke.MethodHandle genMethodOf(Object mod, boolean nether) {
        GeneratorKey key=new GeneratorKey(mod.getClass(),nether);
        synchronized(GEN_METHODS){
            if(GEN_METHODS.containsKey(key))return GEN_METHODS.get(key);
            String name=nether?"GenerateNether":"GenerateSurface";
            java.lang.invoke.MethodHandle handle=null;
            try {
                for(Method m:mod.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==4){
                    m.setAccessible(true);handle=java.lang.invoke.MethodHandles.lookup().unreflect(m);break;
                }
            }catch(LinkageError optional){
                var hook=LegacyExactHook.find(mod.getClass(),new String[]{name},new String[]{"(Lnet/minecraft/core/world/World;Ljava/util/Random;II)V"},optional);handle=hook==null?null:hook.handle();
            }catch(IllegalAccessException failed){throw new IllegalStateException("Legacy worldgen hook not accessible",failed);}
            GEN_METHODS.put(key,handle);return handle;
        }
    }

                                                                             
                                                                             
                                                                              
                                                                               
                                                                            

                                                                                 
    public static int guardedGetBlockId(net.minecraft.core.world.World w, int x, int y, int z) {
        if (DECOR_DEPTH.get().intValue() > 0 && !loaded(w, x, y, z)) {
            return 0;
        }
        try {
            net.minecraft.core.block.Block b = w.getBlockType(
                    new net.minecraft.core.world.pos.TilePos(x, y, z));
            return b == null ? 0 : LegacyIdMap.blockLegacy(b.id());
        } catch (Throwable t) {
            return 0;
        }
    }

                                                                         
                                                                           
                                                                            
                                                                             
                                                                          
                                                                            
                                   
    public static boolean guardedSetBlock(net.minecraft.core.world.World w, int x, int y, int z, int legacyId) {
        if (DECOR_DEPTH.get().intValue() > 0 && !loaded(w, x, y, z)) {
            return false;                                                           
        }
        try {
            return w.setBlockRaw(x, y, z, legacyId);
        } catch (Throwable t) {
            return false;
        }
    }

                                                                         
                                                                                
                                                                           
                                                                            
                                                                             
                                                            
    public static boolean guardedSetBlockAndMetadata(net.minecraft.core.world.World w,
                                                     int x, int y, int z, int legacyId, int meta) {
        int btaId = LegacyIdMap.blockBta(legacyId);
        if (btaId == 0) return false;
        if (DECOR_DEPTH.get().intValue() > 0 && !loaded(w, x, y, z)) {
            return false;
        }
        try {
            return w.setBlockAndMetadataRaw(x, y, z, btaId, meta);
        } catch (Throwable t) {
            return false;
        }
    }

                                                                     
    public static boolean guardedNormalCube(net.minecraft.core.world.World w, int x, int y, int z) {
        if (DECOR_DEPTH.get().intValue() > 0 && !loaded(w, x, y, z)) {
            return false;
        }
        try {
            net.minecraft.core.block.material.Material m = w.getBlockMaterial(
                    new net.minecraft.core.world.pos.TilePos(x, y, z));
            return m != null && m.isSolid();
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean loaded(net.minecraft.core.world.World w, int x, int y, int z) {
        try {
            return w.isBlockLoaded(x, y, z);
        } catch (Throwable t) {
            return true;                                                
        }
    }

                                                                            

                                                                          
                                                                            
                                                                              
                                                                          
                                                               
    private static final java.util.Map<Class<?>, Field> FSP_FIELDS =
                    new java.util.concurrent.ConcurrentHashMap<Class<?>, Field>();

    private static boolean setFindingSpawnPoint(Object world, boolean value) {
        if (world == null) return false;
        try {
            Class<?> wc = world.getClass();
            Field f = FSP_FIELDS.get(wc);
            if (f == null && !FSP_FIELDS.containsKey(wc)) {
                for (Class<?> c = wc; c != null && f == null; c = c.getSuperclass()) {
                    try {
                        f = c.getDeclaredField("findingSpawnPoint");
                        f.setAccessible(true);
                    } catch (NoSuchFieldException ignored) {
                    }
                }
                FSP_FIELDS.put(wc, f);
            }
            if (f == null) return false;
            boolean prev = f.getBoolean(world);
            f.setBoolean(world, value);
            return prev;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object worldOf(Object chunk) throws Exception {
        for (Field f : chunk.getClass().getFields()) {
            if (f.getType().getSimpleName().equals("World")) {
                return f.get(chunk);
            }
        }
        return null;
    }

    private static long seedOf(Object world) throws Exception {
        for (Field f : world.getClass().getFields()) {
            if (f.getType() == long.class && f.getName().toLowerCase().contains("seed")) {
                return f.getLong(world);
            }
        }
                                                                          
                                                                           
        try {
            Method m = world.getClass().getMethod("getRandomSeed");
            return ((Number) m.invoke(world)).longValue();
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static String coordStrategy;

       
                                                                              
                                                                               
                                                                         
                                                       
                                                                    
                                       
                                                            
       
    private static long coordsKey(Object chunk, Object world) {
        int x = 0, z = 0;
        boolean found = false;
                                                                              
                                                                              
                                                                           
                                                                                
                                                                              
                                                                               
        try {
            Field posField = null;
            for (Field f : chunk.getClass().getFields()) {
                String n = f.getName().toLowerCase();
                if (n.equals("pos") || n.equals("chunkpos")) {
                    posField = f;
                    break;
                }
            }
            if (posField != null) {
                Object pos = posField.get(chunk);
                if (pos != null) {
                    x = intAt(pos, new String[0], new String[]{"x", "chunkCoordX"});
                    z = intAt(pos, new String[0], new String[]{"z", "chunkCoordZ"});
                    if (x != 0 || z != 0) {
                        noteStrategy("pos field " + posField.getName() + " -> " + pos.getClass().getName());
                        return ((long) x << 32) | (z & 0xFFFFFFFFL);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
                                                                          
        try {
            for (Field f : chunk.getClass().getFields()) {
                if (f.getType() != int.class) continue;
                String n = f.getName().toLowerCase();
                if (n.contains("xpos") || n.equals("x") || n.contains("chunkx")) {
                    int v = f.getInt(chunk);
                    if (v != 0) { x = v; found = true; }
                } else if (n.contains("zpos") || n.equals("z") || n.contains("chunkz")) {
                    int v = f.getInt(chunk);
                    if (v != 0) { z = v; found = true; }
                }
            }
        } catch (Throwable ignored) {
        }
        if (!found) {
            try {
                x = intAt(chunk, new String[0], new String[]{"xPos", "x", "chunkX"});
                z = intAt(chunk, new String[0], new String[]{"zPos", "z", "chunkZ"});
                found = true;
                noteStrategy("chunk methods");
            } catch (Throwable ignored) {
            }
        }
        if (!found) {
            noteStrategy("NONE - worldgen disabled (could not read chunk coordinates)");
        }
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

                                                                           
    private static int intAt(Object target, String[] fields, String[] methods) {
        for (String fn : fields) {
            try {
                Field f = target.getClass().getField(fn);
                if (f.getType() == int.class) return f.getInt(target);
            } catch (Throwable ignored) {
            }
        }
        for (String mn : methods) {
            try {
                Method m = target.getClass().getMethod(mn);
                if (m.getReturnType() == int.class) {
                    return ((Number) m.invoke(target)).intValue();
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static void noteStrategy(String s) {
        if (coordStrategy == null) {
            coordStrategy = s;
            Logger.info("[worldgen] chunk coordinate strategy: " + s);
        } else if (!coordStrategy.equals(s)) {
            coordStrategy = s;
            Logger.warn("[worldgen] chunk coordinate strategy changed: " + s);
        }
    }

    private static void dumpStack(String prefix) {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 2; i < Math.min(stack.length, 30); i++) {
            sb.append("\n    at ").append(stack[i]);
        }
        Logger.warn(sb.toString());
    }

    private static String root(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.toString();
    }
}
