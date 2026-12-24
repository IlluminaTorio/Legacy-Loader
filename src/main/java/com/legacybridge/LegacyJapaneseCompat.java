package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.enums.MobCategory;

                                                                         
                                                                         
                                                                             
                                                                         
                                                                                
public final class LegacyJapaneseCompat {
    private static final String ORIGINAL="364a43bb6bf10c3936c2ffd07b563af3aaf8a0e03cc9d4e828a8dbfb31613a57";
    private static final Set<String> MOBS=Set.of("EntityNinja","EntityGNinja","EntitySam","EntityGSam");
    private static final IdentityHashMap<LegacyModContainer,Boolean> CHECKED=new IdentityHashMap<>();
    private LegacyJapaneseCompat() {}
    public static synchronized boolean originalCreatureSpawn(Class<?> type, int weight, MobCategory category, Object biomes) {
        if(type==null || !MOBS.contains(type.getName()) || weight!=8 || category!=MobCategory.CREATURE || biomes!=null) return false;
        var c=BridgeRuntime.owner(type.getClassLoader());
        if(c==null || !"japanese".equals(c.id) || c.classLoader!=type.getClassLoader()) return false;
        if(CHECKED.containsKey(c)) return CHECKED.get(c);
        boolean exact=false;
        try {exact=ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath()))));} catch(Exception ignored){}
        CHECKED.put(c,exact);return exact;
    }
}
