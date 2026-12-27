


package com.legacybridge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.Difficulty;
import net.minecraft.core.world.World;
import net.minecraft.core.world.data.SynchedEntityData;
import net.minecraft.core.world.pathfinder.Path;
import net.minecraft.core.world.pathfinder.PathFinder;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.ItemStack;
import net.minecraft.src.PathEntity;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

public final class LegacyFossilCompat {
    private static final String WATCHER = "net/minecraft/src/DataWatcher";
    private static final String NATIVE_WATCHER = "net/minecraft/core/world/data/SynchedEntityData";
    private static final String ENGINE_ENTITY = "net/minecraft/core/entity/Entity";
    private static final String SCALER = "lb$fossil$applySize";
    private static final int TEXTURE = 19;
    private static final String OLD_TILE = "net/minecraft/src/TileEntity";
    private static final String NATIVE_TILE = "net/minecraft/core/block/entity/TileEntity";

    private static String expectedDigest(String string) {
        switch (string) {
            case "EntityRaptor": {
                return "51138d89cfc38d081724e642e47dfd64d8b48e9c1d0e1319168871db1682cc9f";
            }
            case "EntityTRex": {
                return "95f8b8cff4db1fae4d0c39a60b9dd232f2b0a4db579182502a8816eb984ada72";
            }
            case "EntityTriceratops": {
                return "665f7b129ec7ad79d18a87126169aaff12c78a6466e3d5bbbdfe5a7a4920f3d0";
            }
            case "ItemAncientEgg": {
                return "6b8ee5c53d27188df96217a2d4c0b2d318f4dd3c0e97995cdcd77a7345483e02";
            }
            case "ItemAncientsword": {
                return "eb1c94b15e5be80a4fc25ce43ddb23ea1132a0e38e523a4a97a0dff998809001";
            }
            case "RenderTRex": {
                return "8b8e27cf8ea2f6f719a6bd34bfd6fcd10134a35eee897b5e77949e149a79dd0c";
            }
            case "RenderTriceratops": {
                return "520f60b0a8d06811d5204213f0eced0538bf0d7d0c77b498248d3b2d98ef4da0";
            }
            case "EntityFriendlyPigZombie": {
                return "73b624734fbf01763c3eb069025fbd27a249c9cf75ecd183329a4158289bbc57";
            }
            case "RenderRaptor": {
                return "57317e29d16ee6cace278ef6a66b89b04ab588ba9817ceff73b439432cca63ac";
            }
        }
        return null;
    }

    private static String hex(byte[] byArray) {
        StringBuilder stringBuilder = new StringBuilder(byArray.length * 2);
        byte[] byArray2 = byArray;
        int n = byArray.length;
        int n2 = 0;
        while (n2 < n) {
            byte by = byArray2[n2];
            stringBuilder.append(Character.forDigit((by & 0xFF) >>> 4, 16));
            stringBuilder.append(Character.forDigit(by & 0xF, 16));
            ++n2;
        }
        return stringBuilder.toString();
    }

    static String match(byte[] byArray) {
        ClassReader classReader = new ClassReader(byArray);
        String string = classReader.getClassName();
        String string2 = LegacyFossilCompat.expectedDigest(string);

        try {
            String actual=LegacyFossilCompat.hex(MessageDigest.getInstance("SHA-256").digest(byArray));
            if(actual.equals(string2))return string;


            String mango=switch(string){
                case "EntityRaptor" -> "371fdc824fec2c37371d3085fb980f59c9932ae29fbc1e3d247b2eb9d8a47b96";
                case "EntityTRex" -> "9d31941fd09e9ec6b9cbf400a1e5e8e9a0d99cd7141e68a74fcd437251491ca6";
                case "EntityTriceratops" -> "50aedf827339d0bbcb9f1e449c3849d1fa9120a57022114bb99c8396f1caf800";
                case "EntityPterosaur" -> "2dc65e5ba909bba2444e5d558bda96a0926da796c9c1a109eff24cbd2d522666";
                case "EntityMosasaurus" -> "ad304a63881c9c98164d77f517d997ab37a37ad549b0d07a949f8bc3826b98c0";
                case "EntityPlesiosaur" -> "3da94ceeee89176175152103466e849954b02630eee4db8724dd50c27bb6ef7b";
                default -> null;
            };
            return actual.equals(mango)?string:null;
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            return null;
        }
    }

    private static boolean dinosaur(String string) {
        return "EntityRaptor".equals(string) || "EntityTriceratops".equals(string) || "EntityTRex".equals(string);
    }

    private static boolean watcherDinosaur(String string){
        return dinosaur(string)||"EntityPterosaur".equals(string)||"EntityMosasaurus".equals(string)||"EntityPlesiosaur".equals(string);
    }
    static byte[] remapOriginal(byte[] byArray, final String string) {
        boolean scaleOnly = "EntityPterosaur".equals(string) || "EntityMosasaurus".equals(string) || "EntityPlesiosaur".equals(string);
        if (!scaleOnly && !LegacyFossilCompat.dinosaur(string)) {
            return byArray;
        }
        ClassReader classReader = new ClassReader(byArray);
        ClassWriter classWriter = new ClassWriter(classReader, 0);
        classReader.accept(new ClassVisitor(589824, classWriter){

            @Override
            public MethodVisitor visitMethod(int n, String string5, String string2, String string3, String[] stringArray) {
                String string4 = "b".equals(string5) && "(FF)V".equals(string2) ? LegacyFossilCompat.SCALER : string5;
                MethodVisitor methodVisitor = super.visitMethod(n, string4, string2, string3, stringArray);
                if (!scaleOnly && "q_".equals(string5) && "()Ljava/lang/String;".equals(string2)) {
                    methodVisitor.visitCode();
                    methodVisitor.visitVarInsn(25, 0);
                    methodVisitor.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "getTexture", "(Lnet/minecraft/core/entity/Entity;)Ljava/lang/String;", false);
                    methodVisitor.visitInsn(176);
                    methodVisitor.visitMaxs(1, 1);
                    methodVisitor.visitEnd();
                    return null;
                }
                return new MethodVisitor(589824, methodVisitor){

                    @Override
                    public void visitFieldInsn(int n, String string4, String string2, String string3) {
                        if (!scaleOnly && n == 181 && string.equals(string4) && "Y".equals(string2) && "I".equals(string3)) {
                            super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "updateHealth", "(Lnet/minecraft/core/entity/Mob;I)V", false);
                            return;
                        }
                        if (!scaleOnly && string.equals(string4) && "O".equals(string2) && "Ljava/lang/String;".equals(string3)) {
                            if (n == 181) {
                                super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "setTexture", "(Lnet/minecraft/core/entity/Entity;Ljava/lang/String;)V", false);
                                return;
                            }
                            if (n == 180) {
                                super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "getTexture", "(Lnet/minecraft/core/entity/Entity;)Ljava/lang/String;", false);
                                return;
                            }
                        }
                        super.visitFieldInsn(n, string4, string2, string3);
                    }

                    @Override
                    public void visitMethodInsn(int n, String string4, String string2, String string3, boolean bl) {
                        if (n == 182 && string.equals(string4) && "b".equals(string2) && "(FF)V".equals(string3)) {
                            string2 = LegacyFossilCompat.SCALER;
                        }
                        super.visitMethodInsn(n, string4, string2, string3, bl);
                    }
                };
            }
        }, 0);
        return classWriter.toByteArray();
    }

    public static void updateHealth(Mob mob, int n) {
        mob.setHealthRaw(n);
    }

    public static void updateHeldCount(ItemStack itemStack, int n, Player player) {
        itemStack.stackSize = n;
        itemStack.syncToBacking();
        if (n <= 0 && itemStack.backing != null && player.inventory.getCurrentItem() == itemStack.backing) {
            player.inventory.setItem(player.inventory.getCurrentSlot(), null);
        }
    }

    public static void defineWatcher(SynchedEntityData synchedEntityData, int n, Object object) {
        switch (n) {
            case 16: {
                synchedEntityData.define(n, (Byte)object, Byte.class);
                break;
            }
            case 17: {
                synchedEntityData.define(n, (String)object, String.class);
                break;
            }
            case 18: {
                synchedEntityData.define(n, (Integer)object, Integer.class);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unrecognized Fossil entity watcher key " + n);
            }
        }
    }

    public static void passengerFall(Entity entity, float f) {
        try {
            NativeFall.METHOD.invoke((Object)entity, Float.valueOf(f));
        }
        catch (InvocationTargetException invocationTargetException) {
            Throwable throwable = invocationTargetException.getCause();
            if (throwable instanceof RuntimeException) {
                throw (RuntimeException)throwable;
            }
            if (throwable instanceof Error) {
                throw (Error)throwable;
            }
            throw new IllegalStateException("Could not apply original Fossil passenger fall damage", throwable);
        }
        catch (IllegalAccessException illegalAccessException) {
            throw new IllegalStateException("Could not access original Fossil passenger fall damage", illegalAccessException);
        }
    }

    public static void defineTexture(Entity entity) {
        entity.getEntityData().define(19, "", String.class);
    }

    public static String getTexture(Entity entity) {
        return entity.getEntityData().getString(19);
    }

    public static void setTexture(Entity entity, String string) {
        entity.getEntityData().set(19, string);
    }

    public static TileEntity findTile(World world, int n, int n2, int n3) {
        return world.getTileEntity(new TilePos(n, n2, n3));
    }

    public static boolean takeFromChest(TileEntityChest tileEntityChest, int n) {
        int n2 = 0;
        while (n2 < tileEntityChest.getContainerSize()) {
            ItemStack itemStack = ItemStack.of(tileEntityChest.getItem(n2));
            if (itemStack != null && itemStack.stackSize > 0 && itemStack.itemID == n) {
                return tileEntityChest.removeItem(n2, 1) != null;
            }
            ++n2;
        }
        return false;
    }

    public static int swordEffectDifficulty(World world) {
        return world == null || world.isClientSide || world.getDifficulty() == Difficulty.PEACEFUL ? 0 : 1;
    }

    public static PathEntity findFollowerPath(World world, Entity entity, Entity entity2, float f) {
        Path path = new PathFinder(world).findPath(entity, entity2, f);
        return path == null ? null : new PathEntity(path);
    }

    static byte[] remapMapped(byte[] byArray, final String string) {
        if (string == null) {
            return byArray;
        }
        ClassReader classReader = new ClassReader(byArray);
        ClassWriter classWriter = new ClassWriter(classReader, 1);
        classReader.accept(new ClassVisitor(589824, classWriter){

            @Override
            public void visitEnd() {
                Object object;
                if (LegacyFossilCompat.dinosaur(string)) {
                    object = super.visitMethod(1, "getMaxHealth", "()I", null, null);
                    ((MethodVisitor)object).visitCode();
                    ((MethodVisitor)object).visitIntInsn(17, "EntityTRex".equals(string) ? 200 : 20);
                    ((MethodVisitor)object).visitInsn(172);
                    ((MethodVisitor)object).visitMaxs(1, 1);
                    ((MethodVisitor)object).visitEnd();
                }
                if ("ItemAncientsword".equals(string)) {
                    object = "(Lnet/minecraft/core/entity/Entity;)I";
                    String string2 = "(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/Entity;)I";
                    MethodVisitor methodVisitor = super.visitMethod(1, "getDamageVsEntity", string2, null, null);
                    methodVisitor.visitCode();
                    methodVisitor.visitVarInsn(25, 0);
                    methodVisitor.visitVarInsn(25, 2);
                    methodVisitor.visitMethodInsn(182, string, "getDamageVsEntity", (String)object, false);
                    methodVisitor.visitInsn(172);
                    methodVisitor.visitMaxs(2, 3);
                    methodVisitor.visitEnd();
                }
                super.visitEnd();
            }

            @Override
            public MethodVisitor visitMethod(int n, final String string4, String string2, String string3, String[] stringArray) {
                final boolean bl = "EntityRaptor".equals(string);
                if (bl && ("GetNearestTileEntity".equals(string4) || "GetDistanceWithTileEntity".equals(string4))) {
                    string2 = string2.replace(LegacyFossilCompat.OLD_TILE, LegacyFossilCompat.NATIVE_TILE);
                }
                MethodVisitor methodVisitor = super.visitMethod(n, string4, string2, string3, stringArray);
                if (bl && "TakeItemFromChest".equals(string4)) {
                    methodVisitor.visitCode();
                    methodVisitor.visitVarInsn(25, 1);
                    methodVisitor.visitVarInsn(21, 2);
                    methodVisitor.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "takeFromChest", string2, false);
                    methodVisitor.visitInsn(172);
                    methodVisitor.visitMaxs(2, 3);
                    methodVisitor.visitEnd();
                    return null;
                }
                return new MethodVisitor(589824, methodVisitor){

                    @Override
                    public void visitCode() {
                        super.visitCode();
                        if (LegacyFossilCompat.dinosaur(string) && "defineSynchedData".equals(string4)) {
                            super.visitVarInsn(25, 0);
                            super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "defineTexture", "(Lnet/minecraft/core/entity/Entity;)V", false);
                        }
                    }

                    @Override
                    public void visitFrame(int n, int n2, Object[] objectArray, int n3, Object[] objectArray2) {
                        if (bl) {
                            int n4;
                            if (objectArray != null) {
                                n4 = 0;
                                while (n4 < n2) {
                                    if (LegacyFossilCompat.OLD_TILE.equals(objectArray[n4])) {
                                        objectArray[n4] = LegacyFossilCompat.NATIVE_TILE;
                                    }
                                    ++n4;
                                }
                            }
                            if (objectArray2 != null) {
                                n4 = 0;
                                while (n4 < n3) {
                                    if (LegacyFossilCompat.OLD_TILE.equals(objectArray2[n4])) {
                                        objectArray2[n4] = LegacyFossilCompat.NATIVE_TILE;
                                    }
                                    ++n4;
                                }
                            }
                        }
                        super.visitFrame(n, n2, objectArray, n3, objectArray2);
                    }

                    @Override
                    public void visitFieldInsn(int n, String string5, String string2, String string3) {
                        if (n == 180 && string.startsWith("Render") && LegacyFossilCompat.dinosaur(string5) && ("F".equals(string3) && ("prevLegYaw".equals(string2) || "legYaw".equals(string2) || "legSwing".equals(string2)) || "Ljava/lang/String;".equals(string3) && "skinUrl".equals(string2))) {
                            super.visitMethodInsn(184, "com/legacybridge/bridge/LegacyEntityBridge", string2, "(Ljava/lang/Object;)" + string3, false);
                            return;
                        }
                        if (n == 181 && "interact".equals(string4) && ("EntityTriceratops".equals(string) || "EntityTRex".equals(string)) && "net/minecraft/src/ItemStack".equals(string5) && "stackSize".equals(string2) && "I".equals(string3)) {
                            super.visitVarInsn(25, 1);
                            super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "updateHeldCount", "(Lnet/minecraft/src/ItemStack;ILnet/minecraft/core/entity/player/Player;)V", false);
                            return;
                        }
                        if (n == 180 && string5.equals(string) && "dataWatcher".equals(string2) && "Lnet/minecraft/src/DataWatcher;".equals(string3)) {
                            super.visitMethodInsn(182, LegacyFossilCompat.ENGINE_ENTITY, "getEntityData", "()Lnet/minecraft/core/world/data/SynchedEntityData;", false);
                            return;
                        }
                        super.visitFieldInsn(n, string5, string2, string3);
                    }

                    @Override
                    public void visitMethodInsn(int n, String string5, String string2, String string3, boolean bl2) {



                        if (LegacyFossilCompat.watcherDinosaur(string) && n == 184 &&
                            "com/legacybridge/bridge/LegacyEntityBridge".equals(string5) && "legacyDataWatcher".equals(string2) &&
                            "(Lnet/minecraft/core/entity/Entity;)Lnet/minecraft/src/DataWatcher;".equals(string3)) {
                            super.visitMethodInsn(182, LegacyFossilCompat.ENGINE_ENTITY, "getEntityData", "()Lnet/minecraft/core/world/data/SynchedEntityData;", false);
                            return;
                        }



                        if (LegacyFossilCompat.watcherDinosaur(string) && "defineSynchedData".equals(string4) && n == 184 &&
                            "com/legacybridge/bridge/LegacyEntityBridge".equals(string5) && "legacyMobHealth".equals(string2) &&
                            "(Lnet/minecraft/core/entity/Mob;)I".equals(string3)) {
                            super.visitMethodInsn(182, "net/minecraft/core/entity/Mob", "getMaxHealth", "()I", false);
                            return;
                        }
                        block30: {
                            block28: {
                                if ("EntityFriendlyPigZombie".equals(string) && "net/minecraft/core/world/World".equals(string5) && "getPathToEntity".equals(string2) && "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/entity/Entity;F)Lnet/minecraft/src/PathEntity;".equals(string3)) {
                                    super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "findFollowerPath", "(Lnet/minecraft/core/world/World;" + string3.substring(1), false);
                                    return;
                                }
                                if ("ItemAncientsword".equals(string) && "getDamageVsEntity".equals(string4)) {
                                    if ("net/minecraft/src/ModLoader".equals(string5) && "getMinecraftInstance".equals(string2)) {
                                        super.visitVarInsn(25, 1);
                                        super.visitFieldInsn(180, LegacyFossilCompat.ENGINE_ENTITY, "world", "Lnet/minecraft/core/world/World;");
                                        return;
                                    }
                                    if ("com/legacybridge/bridge/LegacyEngineBridge".equals(string5) && "getClientWorld".equals(string2)) {
                                        return;
                                    }
                                    if ("com/legacybridge/bridge/LegacyWorldBridge".equals(string5) && "getDifficulty".equals(string2)) {
                                        string5 = "com/legacybridge/LegacyFossilCompat";
                                        string2 = "swordEffectDifficulty";
                                    }
                                }
                                if ("defineSynchedData".equals(string4) && string.equals(string5) && "getHealth".equals(string2) && "()I".equals(string3)) {
                                    string2 = "getMaxHealth";
                                }
                                if (LegacyFossilCompat.watcherDinosaur(string) && LegacyFossilCompat.ENGINE_ENTITY.equals(string5) && "causeFallDamage".equals(string2) && "(F)V".equals(string3) && n == 182) {
                                    super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "passengerFall", "(Lnet/minecraft/core/entity/Entity;F)V", false);
                                    return;
                                }
                                if (bl && string.equals(string5) && ("GetNearestTileEntity".equals(string2) || "GetDistanceWithTileEntity".equals(string2))) {
                                    string3 = string3.replace(LegacyFossilCompat.OLD_TILE, LegacyFossilCompat.NATIVE_TILE);
                                }
                                if (bl && "GetNearestTileEntity".equals(string4) && "getBlockTileEntity".equals(string2) && "com/legacybridge/bridge/LegacyEngineBridge".equals(string5)) {
                                    string5 = "com/legacybridge/LegacyFossilCompat";
                                    string2 = "findTile";
                                    string3 = string3.replace(LegacyFossilCompat.OLD_TILE, LegacyFossilCompat.NATIVE_TILE);
                                }
                                if (!LegacyFossilCompat.WATCHER.equals(string5)) break block28;
                                switch (string2) {
                                    case "addObject": {
                                        super.visitMethodInsn(184, "com/legacybridge/LegacyFossilCompat", "defineWatcher", "(Lnet/minecraft/core/world/data/SynchedEntityData;ILjava/lang/Object;)V", false);
                                        return;
                                    }
                                    case "getWatchableObjectByte": {
                                        string2 = "getByte";
                                        break;
                                    }
                                    case "getWatchableObjectString": {
                                        string2 = "getString";
                                        break;
                                    }
                                    case "updateObject": {
                                        string2 = "set";
                                        break;
                                    }
                                    default: {
                                        throw new IllegalStateException("Unhandled Fossil DataWatcher operation " + string2 + string3);
                                    }
                                }
                                string5 = LegacyFossilCompat.NATIVE_WATCHER;
                                break block30;
                            }
                            if ("com/legacybridge/bridge/LegacyEntityBridge".equals(string5) && "getTarget".equals(string2) && "(Lnet/minecraft/src/EntityCreature;)Lnet/minecraft/core/entity/Entity;".equals(string3)) {
                                string3 = "(Ljava/lang/Object;)Lnet/minecraft/core/entity/Entity;";
                            } else if (("ItemAncientEgg".equals(string) || "EntityFriendlyPigZombie".equals(string)) && "net/minecraft/core/world/World".equals(string5) && ("checkIfAABBIsClear".equals(string2) || "getIsAnyLiquid".equals(string2)) && "(Lorg/joml/primitives/AABBd;)Z".equals(string3)) {
                                string3 = "(Lorg/joml/primitives/AABBdc;)Z";
                            }
                        }
                        super.visitMethodInsn(n, string5, string2, string3, bl2);
                    }
                };
            }
        }, 0);
        return classWriter.toByteArray();
    }

    private static final class NativeFall {
        static final Method METHOD = NativeFall.find();

        private NativeFall() {
        }

        private static Method find() {
            try {
                Method method = Entity.class.getDeclaredMethod("causeFallDamage", Float.TYPE);
                method.setAccessible(true);
                return method;
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                throw new ExceptionInInitializerError(reflectiveOperationException);
            }
        }
    }
}

