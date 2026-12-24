package com.legacybridge;

import java.io.File;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.zip.ZipFile;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.SpawnListEntry;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.World;
import net.minecraft.src.BiomeGenBase;

                                                                              
                                                                       
                                                                          
public final class LegacyAetherSpawn {
    private static final String NOTIFY_CQ_SHA = "c869d76edfd11a404afe90c37f8e73865237b75100fd3ed3ab086ae5f50f213a";
    private static final String NO_NOTIFY_CQ_SHA = "b2557478fc6b1e518f41df8f75bb98d4f110265f1b9866b570a2090c9cdbefc1";
    private static final Map<Class<?>, Integer> patchKinds = new WeakHashMap<>();
    private static final Map<World,Integer> chunkCapDenials = new WeakHashMap<>();
    private static final Map<World,Map<String,Integer>> naturalCounts = new WeakHashMap<>();
                                                                            
                                                                              
    public static synchronized Map<String,Integer> snapshotNaturalCounts(World world) {
        return Map.copyOf(naturalCounts.getOrDefault(world,Map.of()));
    }
    private static synchronized void rememberNatural(World world,Entity entity) {
        naturalCounts.computeIfAbsent(world,k->new java.util.HashMap<>()).merge(entity.getClass().getSimpleName(),1,Integer::sum);
    }
    private LegacyAetherSpawn() {}

    private static BiomeGenBase biome(World world) {
        var manager = LegacyAetherDimension.originalBiomes(world);
                                                                                           
                                                                                      
        return manager == null ? null : manager.getBiomeGenAt(0, 0);
    }

                                                                                       
    public static List<SpawnListEntry> spawnList(World world, MobCategory category) {
        if (!LegacyAetherDimension.isAether(world.getDimension())) return null;
        BiomeGenBase biome = biome(world);
        if (biome == null) return List.of();
        List<?> source = switch(category) {
            case MONSTER -> biome.spawnableMonsterList;
            case CREATURE -> biome.spawnableCreatureList;
            case WATER_CREATURE -> biome.spawnableWaterCreatureList;
            case AMBIENT -> List.of();
        };
                                                                                        
                                                                                
        List<SpawnListEntry> out = new ArrayList<>();
        if(source != null) for(Object raw : source) {
            if (!(raw instanceof SpawnListEntry entry) || entry.spawnFrequency <= 0 ||
                    entry.entityClass == null || !Mob.class.isAssignableFrom(entry.entityClass)) continue;
                                                                                      
                                                                                        
            if (EntityDispatcher.getInstance().entryForClass(entry.entityClass) != null) out.add(entry);
        }
        return out;
    }

    private static synchronized int spawnPatchKind(BiomeGenBase biome) {
        Class<?> type = biome.getClass();
        Integer cached = patchKinds.get(type);
        if (cached != null) return cached;
        int kind = 0;
        try {
                                                                                    
                                                                                          
            var source = type.getProtectionDomain().getCodeSource();
            File loaded = source == null ? null : new File(source.getLocation().toURI()).getCanonicalFile();
            if (loaded != null) for (LegacyModContainer c : LegacyModManager.loaded()) {
                if (c.loadedJar == null || !c.loadedJar.getCanonicalFile().equals(loaded)) continue;
                try (ZipFile zip = new ZipFile(c.jar)) {
                    String root = c.classRoot == null ? "" : c.classRoot;
                    var entry = zip.getEntry(root + "cq.class");
                    if (entry == null) break;
                    byte[] data;
                    try (var in = zip.getInputStream(entry)) { data = in.readAllBytes(); }
                    String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
                    kind = NOTIFY_CQ_SHA.equals(sha) ? 1 : NO_NOTIFY_CQ_SHA.equals(sha) ? 2 : 0;
                    if (kind!=0) Logger.info("Aether original optional natural-spawn patch: chat notification=" + (kind==1) + " cq SHA-256=" + sha);
                }
                break;
            }
        } catch (Exception e) {
            Logger.debug("Aether optional spawn notification source unavailable: " + e);
        }
        patchKinds.put(type, kind);
        return kind;
    }

    private static boolean optionalSpawnPatch(World world) {
        if (!LegacyAetherDimension.isAether(world.getDimension())) return false;
        BiomeGenBase original=biome(world);return original!=null&&spawnPatchKind(original)!=0;
    }
    private static boolean member(Entity entity,Class<?> nativeBase,List<SpawnListEntry> source){
        if(nativeBase.isInstance(entity))return true;
        if(source!=null)for(var entry:source)if(entry.entityClass.isInstance(entity))return true;
        return false;
    }
                                                                           
                                                                               
                                                                                 
    public static int categoryCount(World world,Class<?> nativeBase){
        if(!optionalSpawnPatch(world))return world.countEntities(nativeBase);
        for(MobCategory category:MobCategory.values())if(category.getBaseClass()==nativeBase){
            var source=spawnList(world,category);int count=0;
            for(Entity e:world.entities)if(!e.isRemoved()&&member(e,nativeBase,source))count++;
            return count;
        }
        return world.countEntities(nativeBase);
    }
                                                                           
                                                                           
                                                                            
                                                           
    public static int chunkBudget(Mob candidate,int originalMax){
        if(candidate==null||candidate.world==null||!optionalSpawnPatch(candidate.world))return originalMax;
        World world=candidate.world;
        for(MobCategory category:MobCategory.values()){
            var source=spawnList(world,category);
            if(source==null||source.stream().noneMatch(entry->entry.entityClass.isInstance(candidate)))continue;
            int x=(int)Math.floor(candidate.x/16.0),z=(int)Math.floor(candidate.z/16.0),count=0;
            for(Entity e:world.entities)if(e!=candidate&&!e.isRemoved()&&(int)Math.floor(e.x/16.0)==x&&(int)Math.floor(e.z/16.0)==z&&member(e,category.getBaseClass(),source))count++;
            if(count>=originalMax){synchronized(LegacyAetherSpawn.class){chunkCapDenials.merge(world,1,Integer::sum);}return 0;}
            return originalMax;
        }
        return originalMax;
    }
    public static synchronized int snapshotChunkCapDenials(World world){return chunkCapDenials.getOrDefault(world,0);}

                                                                                               
                                                                                   
    public static void afterNativeNaturalSpawn(World world, Entity entity) {
        if (!LegacyAetherDimension.isAether(world.getDimension())) return;
        rememberNatural(world,entity);
        if (!entity.getClass().getName().equals("EntityAechorPlant")) return;
        BiomeGenBase original = biome(world);
        if (original != null && spawnPatchKind(original)==1) {
            BridgeRuntime.shimAddChatMessage("Aechor Plant spawned at [" +
                    (float)entity.x + ", " + (float)entity.y + ", " + (float)entity.z + "]!");
        }
    }
}
