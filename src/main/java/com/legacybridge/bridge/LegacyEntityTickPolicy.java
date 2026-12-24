package com.legacybridge.bridge;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;

                                                                                            
public final class LegacyEntityTickPolicy {
    private LegacyEntityTickPolicy() {}
    private static final Set<String> TICK_FAILURES =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<Entity> FAILED_ENTITIES=Collections.newSetFromMap(Collections.synchronizedMap(new java.util.WeakHashMap<>()));
                                                                                                 
    public static boolean failed(Entity entity){return entity!=null&&FAILED_ENTITIES.contains(entity);}


    private static final ClassValue<Optional<Field>> MUSKET_GROUND_FLAG =
            new ClassValue<Optional<Field>>() {
                @Override
                protected Optional<Field> computeValue(Class<?> type) {
                    for (Class<?> c = type; c != null; c = c.getSuperclass()) {
                        if (!c.getSimpleName().equals("EntityMusketBullet")) continue;
                        for (Class<?> owner = c; owner != null; owner = owner.getSuperclass()) {
                            try {
                                Field f = owner.getDeclaredField("inGround");
                                if (f.getType() != Boolean.TYPE) return Optional.empty();
                                f.setAccessible(true);
                                return Optional.of(f);
                            } catch (NoSuchFieldException notDeclared) {
                                                                                 
                            } catch (RuntimeException inaccessible) {
                                return Optional.empty();
                            }
                        }
                    }
                    return Optional.empty();
                }
            };

    public static void tick(Entity entity) {
        try {
            entity.tick();
        } catch (RuntimeException | LinkageError failure) {
            if (entity instanceof Player || !LegacyEntityBridge.isLegacyEntity(entity)) {
                throw failure;
            }
            String name = entity.getClass().getName();
            if (TICK_FAILURES.add(name)) {
                com.legacybridge.Logger.warn("[entity-guard] " + name
                        + ".tick() failed; this legacy entity is being removed: " + failure);
            }
            FAILED_ENTITIES.add(entity);
                                                                                                   
            entity.remove();
            return;
        }
        if (entity.isRemoved() || entity instanceof Player) return;
        Field flag = MUSKET_GROUND_FLAG.get(entity.getClass()).orElse(null);
        if (flag == null || !LegacyEntityBridge.isLegacyEntity(entity)) return;
        try {
            if (flag.getBoolean(entity)) entity.remove();
        } catch (IllegalAccessException incompatibleFlag) {
                                                                                                   
        }
    }
}
