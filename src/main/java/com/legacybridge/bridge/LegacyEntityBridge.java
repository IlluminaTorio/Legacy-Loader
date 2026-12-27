package com.legacybridge.bridge;

import net.minecraft.core.entity.Entity;
import org.joml.primitives.AABBd;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.EntityLightning;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.monster.MobMonster;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.IVehicle;
import net.minecraft.core.world.World;
import org.joml.Vector3d;
import org.joml.Vector3dc;






public final class LegacyEntityBridge {


        public static net.minecraft.src.MovingObjectPosition rayTrace(Mob mob,double distance,float partialTick) {
                if(mob==null)return null;
                return LegacyWorldBridge.toMop(mob.rayCast(distance,partialTick,false,false,false));
        }



        private static java.lang.reflect.Method playerSoundMethod(String name) {
            for (Class<?> c=Player.class;c!=null;c=c.getSuperclass()) try {
                var m=c.getDeclaredMethod(name);m.setAccessible(true);return m;
            } catch (NoSuchMethodException absent) { }
            throw new IllegalStateException("Missing native player sound method "+name);
        }
        private static final class PlayerSounds {
            static final java.lang.reflect.Method HURT=playerSoundMethod("getHurtSound"), VOLUME=playerSoundMethod("getSoundVolume");
        }
        public static String legacyPlayerHurtSound(Player p) {
            try { return (String)PlayerSounds.HURT.invoke(p); }
            catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        }
        public static float legacyPlayerSoundVolume(Player p) {
            try { return ((Number)PlayerSounds.VOLUME.invoke(p)).floatValue(); }
            catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        }




        private static java.lang.reflect.Method mobSoundMethod(String name){try{var m=Mob.class.getDeclaredMethod(name);m.setAccessible(true);return m;}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        private static final class MobSounds {
            static final java.lang.reflect.Method HURT=mobSoundMethod("getHurtSound"), LIVING=mobSoundMethod("getLivingSound"), DEATH=mobSoundMethod("getDeathSound"), VOLUME=mobSoundMethod("getSoundVolume");
        }
        private static Object mobSound(java.lang.reflect.Method m,Mob mob){try{return m.invoke(mob);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        public static String legacyMobHurtSound(Mob mob){return (String)mobSound(MobSounds.HURT,mob);}
        public static String legacyMobLivingSound(Mob mob){return (String)mobSound(MobSounds.LIVING,mob);}
        public static String legacyMobDeathSound(Mob mob){return (String)mobSound(MobSounds.DEATH,mob);}
        public static float legacyMobSoundVolume(Mob mob){return ((Number)mobSound(MobSounds.VOLUME,mob)).floatValue();}
        private static final class MobLoot {static final java.lang.reflect.Method DROP=mobSoundMethod("dropDeathItems");}


        public static void legacyMobDropDeathItems(Mob mob){mobSound(MobLoot.DROP,mob);}



        private static final class EntityBurn {
            static final java.lang.reflect.Method METHOD = method();
            static java.lang.reflect.Method method() {
                try {var m=Entity.class.getDeclaredMethod("burn",int.class);m.setAccessible(true);return m;}
                catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
            }
        }
        public static void legacyBurn(Entity entity,int damage){
            try {EntityBurn.METHOD.invoke(entity,damage);}
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        }



        private static final float[][] LEGACY_FLEECE = {
            {1f,1f,1f},{.95f,.7f,.2f},{.9f,.5f,.85f},{.6f,.7f,.95f},
            {.9f,.9f,.2f},{.5f,.8f,.1f},{.95f,.7f,.8f},{.3f,.3f,.3f},
            {.6f,.6f,.6f},{.3f,.6f,.7f},{.7f,.4f,.9f},{.2f,.4f,.8f},
            {.5f,.4f,.3f},{.4f,.5f,.2f},{.8f,.3f,.3f},{.1f,.1f,.1f}
        };
        public static float[][] legacyFleeceColors(){return LEGACY_FLEECE;}


        private LegacyEntityBridge() {}




        private static final class MovementFields {
                static final java.lang.reflect.Field STRAFE=field("moveStrafing"), FORWARD=field("moveForward");
                static java.lang.reflect.Field field(String name) {
                        try { var f=Mob.class.getDeclaredField(name);f.setAccessible(true);return f; }
                        catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
                }
        }
        private static float readMove(Mob mob, java.lang.reflect.Field f) {
                try {return f.getFloat(mob);} catch(IllegalAccessException e){throw new IllegalStateException(e);}
        }
        private static void writeMove(Mob mob, java.lang.reflect.Field f,float value) {
                try {f.setFloat(mob,value);} catch(IllegalAccessException e){throw new IllegalStateException(e);}
        }
        private static boolean legacyMobRider(Entity entity) {
                return entity instanceof Player && entity.vehicle instanceof Mob &&
                        entity.vehicle.getClass().getClassLoader() instanceof com.legacybridge.LegacyClassLoader;
        }

        private static net.minecraft.src.MovementInput liveRiderInput(Entity entity) {
                if (!legacyMobRider(entity) || net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() != net.fabricmc.api.EnvType.CLIENT)
                        return null;
                return LegacyClientBridge.liveLocalMovementInput((Player) entity);
        }

        private static double legacyRiderMotion(Entity entity, boolean xAxis) {
                if (!legacyMobRider(entity) || Math.hypot(entity.xd, entity.zd) > 1E-4)
                        return xAxis ? entity.xd : entity.zd;
                net.minecraft.src.MovementInput local = liveRiderInput(entity);
                Mob rider = (Mob)entity;
                double strafe = local == null ? readMove(rider, MovementFields.STRAFE) : local.moveStrafe;
                double forward = local == null ? readMove(rider, MovementFields.FORWARD) : local.moveForward;
                if (Math.abs(strafe) + Math.abs(forward) < 1E-4) return xAxis ? entity.xd : entity.zd;
                double yaw = Math.toRadians(entity.yRot);
                double speed = 0.0182 / Math.max(1.0, Math.hypot(strafe, forward));
                return speed * (xAxis ? strafe * Math.cos(yaw) - forward * Math.sin(yaw) : forward * Math.cos(yaw) + strafe * Math.sin(yaw));
        }

        public static double legacyRiderMotionX(Entity entity) { return legacyRiderMotion(entity, true); }
        public static double legacyRiderMotionZ(Entity entity) { return legacyRiderMotion(entity, false); }
        public static boolean legacyRiderJumping(Mob mob) {
                net.minecraft.src.MovementInput local = liveRiderInput(mob);
                return local != null ? local.jump : mob.isJumping();
        }

        public static float moveStrafing(Mob mob){var local=liveRiderInput(mob);return local==null?readMove(mob,MovementFields.STRAFE):local.moveStrafe;}
        public static void moveStrafing(Mob mob,float value){writeMove(mob,MovementFields.STRAFE,value);}
        public static float moveForward(Mob mob){var local=liveRiderInput(mob);return local==null?readMove(mob,MovementFields.FORWARD):local.moveForward;}
        public static void moveForward(Mob mob,float value){writeMove(mob,MovementFields.FORWARD,value);}


        public static EntityItem dropLegacyStack(Entity entity,net.minecraft.src.ItemStack stack,float offset) {
                if(entity==null||stack==null)return null;
                ItemStack nativeStack=stack.toCore();
                return nativeStack==null||nativeStack.stackSize<=0?null:entity.dropItem(nativeStack,offset);
        }




        public static double legacyPlayerOriginY(Entity entity) {
                return entity instanceof Player p ? entity.y + p.getHeadHeight() - p.heightOffset : entity.y;
        }
        public static void setLegacyPlayerOriginPos(Entity entity,double x,double y,double z) {
                double offset=entity instanceof Player p ? p.getHeadHeight()-p.heightOffset : 0.0;
                entity.setPos(x,y-offset,z);
        }



        public static void legacySetSize(Entity entity,float width,float height){
                try{var method=Entity.class.getDeclaredMethod("setSize",float.class,float.class);method.setAccessible(true);method.invoke(entity,width,height);}
                catch(ReflectiveOperationException e){throw new IllegalStateException("native entity resize",e);}
        }

        public static boolean noClip(Entity e) { return e.hasNoPhysics(); }
        public static void setNoClip(Entity e, boolean value) { e.setNoPhysics(value); }


        public static boolean attackEntityFrom(Entity e, Entity source, int damage) {
                boolean result=e.hurt(source, damage, com.legacybridge.LegacyMobDamageDispatch.typeFor(e));
                com.legacybridge.LegacyMobDamageDispatch.recordNativeResult(e,result);
                return result;
        }


        public static void setVelocity(Entity e, double vx, double vy, double vz) {
                e.xd = vx;
                e.yd = vy;
                e.zd = vz;
        }


        public static net.minecraft.src.Vec3D getLookVec(Entity e) {
                if (e == null) return new net.minecraft.src.Vec3D(0, 0, 0);
                try {
                        org.joml.Vector3dc v = e.getViewVector(1.0F);
                        return new net.minecraft.src.Vec3D(v.x(), v.y(), v.z());
                } catch (Throwable t) {
                        return new net.minecraft.src.Vec3D(0, 0, 0);
                }
        }


        public static boolean handleWaterMovement(Entity e) {
                return e.checkAndHandleWater(true);
        }

        public static void mountEntity(Entity rider, Entity target) {
                if (rider == null || rider == target) return;
                rider.startRiding(target == rider.vehicle ? null : target);
        }

        public static boolean isUnderLegacyLiquid(Entity entity, net.minecraft.src.Material material) {
                if (entity == null || material == null) return false;
                net.minecraft.core.block.material.Material engineMaterial = material.coreMaterial();
                return entity.isUnderLiquid(engineMaterial == null ? material : engineMaterial);
        }


        public static void handleHealthUpdate(Entity e, byte state) {
                e.handleEntityEvent(state, 0.0F);
        }


        public static void setArrowHeading(Entity e, double vx, double vy, double vz, float speed, float spread) {


                if(e instanceof net.minecraft.core.entity.projectile.Projectile projectile){
                        projectile.setHeading(vx,vy,vz,speed,spread);
                        return;
                }
                e.fling(vx, vy, vz, speed);
        }


        public static void attackEntity(Mob mob, Entity target, float power) {
                if (target != null && mob != null) {
                        target.hurt(mob, (int) Math.max(1.0F, power * 4.0F), DamageType.COMBAT);
                }
        }

        private static final class TargetFields {
                static final java.lang.reflect.Field PATH = field(MobPathfinder.class, "target");
                static final java.lang.reflect.Field LOOK = field(Mob.class, "currentTarget");

                private static java.lang.reflect.Field field(Class<?> owner, String name) {
                        try {
                                java.lang.reflect.Field result = owner.getDeclaredField(name);
                                result.setAccessible(true);
                                return result;
                        } catch (ReflectiveOperationException e) {
                                throw new IllegalStateException("Unsupported BTA target layout: " + owner.getName() + "." + name, e);
                        }
                }
        }

        public static void setTarget(Mob mob, Entity target) {
                if (mob == null) return;
                if(mob instanceof net.minecraft.src.EntityCreature c){c.playerToAttack=target;return;}
                try {
                        java.lang.reflect.Field field = mob instanceof MobPathfinder ? TargetFields.PATH : TargetFields.LOOK;
                        field.set(mob, target);
                } catch (IllegalAccessException e) {
                        throw new IllegalStateException("Unable to set BTA mob target", e);
                }
        }


        public static void faceEntity(Mob mob, Entity target, float maxYaw, float maxPitch) {
                if (target == null || mob == null) return;
                double dx = target.x - mob.x;
                double dz = target.z - mob.z;
                double dy = target.y - mob.y;
                double dist = Math.sqrt(dx * dx + dz * dz);
                float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                float pitch = (float) (-(Math.atan2(dy, dist) * 180.0 / Math.PI));
                mob.yRot = interpolate(mob.yRot, yaw, maxYaw);
                mob.xRot = interpolate(mob.xRot, pitch, maxPitch);
        }

        private static float interpolate(float current, float target, float maxDelta) {
                return com.legacybridge.LegacyAngles.stepToward(current, target, maxDelta);
        }


        public static net.minecraft.src.Vec3D getLook(Mob mob, float partialTick) {
                if (mob == null) return new net.minecraft.src.Vec3D(0, 0, 0);
                try {
                        org.joml.Vector3dc v = mob.getViewVector(partialTick);
                        return new net.minecraft.src.Vec3D(v.x(), v.y(), v.z());
                } catch (Throwable t) {
                        return new net.minecraft.src.Vec3D(0, 0, 0);
                }
        }




        public static float getLimbSwing(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;
                return mob.walkAnimPos - mob.walkAnimSpeed * (1.0F - partialTick);
        }

        public static float getLimbYaw(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;
                return Math.min(1.0F, net.minecraft.core.util.helper.MathHelper.lerp(
                                mob.walkAnimSpeedO, mob.walkAnimSpeed, partialTick));
        }

        public static float getAge(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;
                return (float) mob.tickCount + partialTick;
        }

        public static float getBodyYaw(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;





                return wrapLerpDegrees(partialTick, mob.yBodyRotO, mob.yBodyRot);
        }

        public static float getHeadYaw(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;


                return wrapLerpDegrees(partialTick, mob.yRotO, mob.yRot);
        }





        public static float wrapLerpDegrees(float t, float from, float to) {
                return com.legacybridge.LegacyAngles.wrapLerp(t, from, to);
        }

        public static float getHeadPitch(Mob mob, float partialTick) {
                if (mob == null) return 0.0F;
                return net.minecraft.core.util.helper.MathHelper.lerp(mob.xRotO, mob.xRot, partialTick);
        }










        private static final java.util.Set<Class<?>> LEGACY_ENTITY_CLASSES =
                        java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Class<?>, Boolean>());

        public static void noteLegacyEntityClass(Class<?> c) {
                if (c != null && c != Object.class) LEGACY_ENTITY_CLASSES.add(c);
        }



        public static boolean isLegacyEntity(Object o) {
                if (o == null) return false;
                for (Class<?> k = o.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                        if (LEGACY_ENTITY_CLASSES.contains(k)) return true;
                }
                ClassLoader cl = o.getClass().getClassLoader();
                while (cl != null) {
                        if (cl instanceof com.legacybridge.LegacyClassLoader) return true;
                        if (cl instanceof LegacyBTA73Bridge.BridgeClassLoader) return true;
                        cl = cl.getParent();
                }
                return false;
        }

        public static boolean isRiding(Mob mob) {
                if (mob == null) return false;
                try {
                        return mob.vehicle != null;
                } catch (Throwable t) {
                        return false;
                }
        }





        public static net.minecraft.core.entity.Entity getRidingEntity(net.minecraft.core.entity.Entity e) {
                if (e == null) return null;
                try {
                        Object v = e.vehicle;
                        return v instanceof net.minecraft.core.entity.Entity
                                        ? (net.minecraft.core.entity.Entity) v : null;
                } catch (Throwable t) {
                        return null;
                }
        }




        public static net.minecraft.core.entity.Entity getPassenger(net.minecraft.core.entity.Entity e) {
                if (e == null) return null;
                try {
                        return e.passenger;
                } catch (Throwable t) {
                        return null;
                }
        }

        public static void setLegacyPassenger(Entity carrier,Entity rider){
                java.util.Objects.requireNonNull(carrier);
                Entity previous=carrier.getPassenger();
                if(previous!=null&&previous!=rider&&previous.vehicle==carrier)previous.vehicle=null;
                if(rider!=null){
                        var oldVehicle=rider.vehicle;
                        if(oldVehicle!=null&&oldVehicle!=carrier&&oldVehicle.getPassenger()==rider)oldVehicle.setPassenger(null);
                        rider.vehicle=carrier;
                }
                if(previous!=rider)carrier.setPassenger(rider);
        }
        public static void setLegacyRidingEntity(Entity rider,Entity carrier){
                java.util.Objects.requireNonNull(rider);
                var previous=rider.vehicle;
                if(carrier==null){
                        if(previous!=null&&previous.getPassenger()==rider)previous.setPassenger(null);
                        rider.vehicle=null;
                }else setLegacyPassenger(carrier,rider);
        }

        public static net.minecraft.src.DataWatcher legacyDataWatcher(Entity entity) {
                return entity instanceof com.legacybridge.LegacyEntityState state
                        ? state.lb$legacyDataWatcher() : new net.minecraft.src.DataWatcher(entity);
        }

        public static String legacyMobTexture(Mob mob){if(mob==null)return null;String assigned=com.legacybridge.NetherCraftRemap.selectTexture(null,mob);return assigned!=null?assigned:mob.getEntityTexture();}
        public static void legacyMobTexture(Mob mob,String path){com.legacybridge.NetherCraftRemap.setTexture(mob,path);}



        private static final class LegacyProtectedEntity {
            static final java.lang.reflect.Field DEAD;
            static final java.lang.reflect.Method FALL;
            static{
                try{
                    DEAD=Mob.class.getDeclaredField("dead");DEAD.setAccessible(true);
                    FALL=Entity.class.getDeclaredMethod("causeFallDamage",float.class);FALL.setAccessible(true);
                }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
            }
        }
        public static boolean legacyDead(Mob mob){try{return LegacyProtectedEntity.DEAD.getBoolean(mob);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
        public static void legacyDead(Mob mob,boolean value){try{LegacyProtectedEntity.DEAD.setBoolean(mob,value);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
        public static void legacyFall(Entity entity,float distance){
            try{LegacyProtectedEntity.FALL.invoke(entity,distance);}
            catch(java.lang.reflect.InvocationTargetException e){Throwable cause=e.getCause();if(cause instanceof RuntimeException err)throw err;if(cause instanceof Error err)throw err;throw new IllegalStateException(cause);}
            catch(IllegalAccessException e){throw new IllegalStateException(e);}
        }
        public static int legacyMobHealth(Mob mob){return mob.getHealth();}
        public static void legacyMobHealth(Mob mob,int hp){com.legacybridge.NetherCraftRemap.writeHealth(mob,hp);}

        public static String getEntityTexture(Mob mob) {
                if (mob == null) return null;
                String dynamic=com.legacybridge.LegacyEntityTextureSelector.select(mob);
                if(dynamic!=null)return dynamic;
                String assigned = com.legacybridge.NetherCraftRemap.selectTexture(null, mob);
                if (assigned != null) return assigned;
                if(com.legacybridge.LegacyEntityTextureSelector.inCallback(mob))return null;
                try {
                        return mob.getEntityTexture();
                } catch (Throwable t) {
                        return null;
                }
        }









        private static final java.util.Map<Class<?>, String> RENDERER_TEX =
                        new java.util.HashMap<Class<?>, String>();
        private static final java.util.Set<Class<?>> RENDERER_TEX_SCANNED =
                        new java.util.HashSet<Class<?>>();

        public static String modEntityTexture(Object renderer, Mob mob) {
                if(mob instanceof Player)return "/mob/char.png";
                String dynamic=com.legacybridge.LegacyEntityTextureSelector.select(mob);
                if(dynamic!=null)return dynamic;
                if (renderer == null) return com.legacybridge.NetherCraftRemap.selectTexture(getEntityTexture(mob), mob);
                Class<?> rc = renderer.getClass();
                String known = RENDERER_TEX.get(rc);
                if (known == null && !RENDERER_TEX_SCANNED.contains(rc)) {
                        RENDERER_TEX_SCANNED.add(rc);
                        known = scanRendererTexture(rc);
                        if (known != null) {
                                RENDERER_TEX.put(rc, known);
                                com.legacybridge.Logger.info("[entity] renderer texture " + rc.getSimpleName()
                                                + " -> " + known);
                        }
                }
                if (known != null) return com.legacybridge.NetherCraftRemap.selectTexture(known, mob);
                return com.legacybridge.NetherCraftRemap.selectTexture(getEntityTexture(mob), mob);
        }




        private static String scanRendererTexture(Class<?> rc) {
                try {
                        String res = rc.getName().replace('.', '/') + ".class";
                        java.io.InputStream in = rc.getClassLoader().getResourceAsStream(res);
                        if (in == null) return null;
                        byte[] bytes;
                        try {
                                java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                                byte[] buf = new byte[8192];
                                int n;
                                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                                bytes = bo.toByteArray();
                        } finally {
                                in.close();
                        }
                        final String[] found = {null};
                        org.objectweb.asm.ClassReader cr = new org.objectweb.asm.ClassReader(bytes);
                        cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                                @Override
                                public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d,
                                                String s, String[] ex) {
                                        return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9) {
                                                private Object lastLdc;
                                                @Override
                                                public void visitCode() {
                                                        lastLdc = null;
                                                }
                                                @Override
                                                public void visitLdcInsn(Object cst) {
                                                        lastLdc = cst;
                                                }
                                                @Override
                                                public void visitVarInsn(int opcode, int var) {
                                                        if (opcode != org.objectweb.asm.Opcodes.ALOAD) lastLdc = null;
                                                }
                                                @Override
                                                public void visitFieldInsn(int opcode, String owner, String name,
                                                                String desc) {
                                                        lastLdc = null;
                                                }
                                                @Override
                                                public void visitMethodInsn(int opcode, String owner, String name,
                                                                String desc, boolean itf) {
                                                        if (found[0] == null
                                                                        && desc.equals("(Ljava/lang/String;)V")
                                                                        && lastLdc instanceof String) {
                                                                String c = (String) lastLdc;
                                                                if (c.indexOf('/') >= 0 || c.endsWith(".png")) {
                                                                        found[0] = c.startsWith("/") ? c : "/" + c;
                                                                }
                                                        }
                                                        lastLdc = null;
                                                }
                                                @Override
                                                public void visitInsn(int opcode) {
                                                        if (opcode != org.objectweb.asm.Opcodes.DUP) lastLdc = null;
                                                }
                                        };
                                }
                        }, 0);
                        return found[0];
                } catch (Throwable t) {
                        return null;
                }
        }


        public static World renderWorld() {
                try {
                        Object mc = Class.forName("net.minecraft.client.Minecraft")
                                        .getMethod("getMinecraft").invoke(null);
                        java.lang.reflect.Field f = null;
                        for (java.lang.reflect.Field cand : mc.getClass().getFields()) {
                                if (World.class.isAssignableFrom(cand.getType())) {
                                        f = cand;
                                        break;
                                }
                        }
                        return f == null ? null : (World) f.get(mc);
                } catch (Throwable t) {
                        return null;
                }
        }


        public static net.minecraft.src.Render getRendererFor(Class<?> entityClass) {
                Object r = com.legacybridge.LegacyEntityRegistry.rendererFor(entityClass);
                return r instanceof net.minecraft.src.Render ? (net.minecraft.src.Render) r : null;
        }









        public static void bindLegacyPlayerSkin(Player player) { ClientTextures.bindLegacyPlayerSkin(player); }
        public static net.minecraft.client.render.texture.Texture resolveModTexture(String path) {
                return ClientTextures.resolveModTexture(path);
        }
        public static void bindModTexture(String path) { ClientTextures.bindModTexture(path); }
        public static void bindLegacyItemAtlas(){ClientTextures.bindLegacyItemAtlas();}
        public record TerrainFace(net.minecraft.client.render.texture.Texture previous,net.minecraft.client.render.texture.Texture wanted,boolean singleTile,boolean translucent){}
        public static TerrainFace terrainFace(net.minecraft.src.Block block,int tile,boolean forced){
                return ClientTextures.terrainFace(block,tile,forced);
        }
        public static void bindFaceTexture(net.minecraft.client.render.texture.Texture texture){
                ClientTextures.bindResolvedTexture(texture);
        }



        private static final java.util.Map<String, Object> TEXTURE_CACHE =
                        new java.util.LinkedHashMap<String, Object>();
        private static final class ClientTextures {

        private static final java.util.Set<String> TEXTURE_MISS =
                        new java.util.HashSet<String>();
        private static Object textureManager;
        private static final int HOT_TEXTURE_SLOTS=16;
        private record HotTexture(String owner,String path,net.minecraft.client.render.texture.Texture texture,int generation){}
        private static final HotTexture[] HOT_TEXTURES=new HotTexture[HOT_TEXTURE_SLOTS];
        private static volatile int hotTextureGeneration=-1;
        private static int hotTextureGeneration(){
                int generation=net.minecraft.client.render.texture.stitcher.TextureRegistry.reloadGeneration;
                if(generation!=hotTextureGeneration){
                        java.util.Arrays.fill(HOT_TEXTURES,null);
                        hotTextureGeneration=generation;
                }
                return generation;
        }
        private record TerrainStamp(long revision,int atlasGeneration){}
        private record TerrainTexture(net.minecraft.client.render.texture.Texture texture,TerrainStamp stamp,java.util.BitSet translucent){}
        private static final java.util.Map<String,TerrainTexture> TERRAIN_SHEETS=new java.util.LinkedHashMap<>(16,.75f,true);
        private static final java.util.Map<net.minecraft.client.render.texture.Texture,String> TERRAIN_OWNERS=new java.util.IdentityHashMap<>();
        private static final java.util.Map<String,TerrainTexture> TERRAIN_TILES=new java.util.LinkedHashMap<>(32,.75f,true);
        private static TerrainStamp terrainStamp(String owner){
                return new TerrainStamp(com.legacybridge.BridgeRuntime.textures().terrainRevision(owner),
                        net.minecraft.client.render.texture.stitcher.TextureRegistry.reloadGeneration);
        }
        private static net.minecraft.client.render.texture.Texture loadAtlasImage(java.awt.image.BufferedImage image){
                if(image==null)return null;
                return new net.minecraft.client.render.texture.TextureBuffered(image,false,false,false);
        }
        private static String terrainKey(String owner){return owner==null?"stock":owner;}
        private static java.util.BitSet alphaCells(java.awt.image.BufferedImage image,boolean atlas){
                java.util.BitSet cells=new java.util.BitSet(atlas?256:1);
                int w=atlas?image.getWidth()/16:image.getWidth(),h=atlas?image.getHeight()/16:image.getHeight();
                if(w<1||h<1)return cells;
                for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
                        int alpha=image.getRGB(x,y)>>>24;
                        if(alpha>0&&alpha<255)cells.set(atlas?(x/w)+(y/h)*16:0);
                }
                return cells;
        }

        private static net.minecraft.client.render.texture.Texture sheet(String owner){
                String key=terrainKey(owner);TerrainStamp stamp=terrainStamp(owner);
                TerrainTexture cached=TERRAIN_SHEETS.get(key);
                if(cached!=null&&stamp.equals(cached.stamp))return cached.texture;
                var image=com.legacybridge.BridgeRuntime.textures().composeTerrainSheet(owner);
                var texture=loadAtlasImage(uvGrid("/terrain.png",image));
                if(texture==null)return null;
                if(cached!=null){TERRAIN_OWNERS.remove(cached.texture);cached.texture.delete();}
                TERRAIN_SHEETS.put(key,new TerrainTexture(texture,stamp,alphaCells(image,true)));TERRAIN_OWNERS.put(texture,key);
                if(TERRAIN_SHEETS.size()>64){var it=TERRAIN_SHEETS.entrySet().iterator();var oldest=it.next();it.remove();TERRAIN_OWNERS.remove(oldest.getValue().texture);oldest.getValue().texture.delete();}
                com.legacybridge.Logger.info("[entity atlas] owner="+key+" composed terrain "+image.getWidth()+"x"+image.getHeight());
                return texture;
        }
        private record ItemAtlas(net.minecraft.client.render.texture.Texture texture,long revision,int generation){}
        private static final java.util.Map<String,ItemAtlas> ITEM_SHEETS=new java.util.LinkedHashMap<>(16,.75f,true);
        private static void bindLegacyItemAtlas(){
                if(!com.legacybridge.gl.LegacyGL11.glReady())return;
                try{
                        var owner=com.legacybridge.BridgeRuntime.owner(null);
                        String ownerId=owner==null?null:owner.id;
                        String key=terrainKey(ownerId);
                        long revision=com.legacybridge.BridgeRuntime.textures().itemRevision(ownerId);
                        int generation=net.minecraft.client.render.texture.stitcher.TextureRegistry.reloadGeneration;
                        ItemAtlas cache=ITEM_SHEETS.get(key);
                        if(cache==null||cache.revision!=revision||cache.generation!=generation){
                                var image=com.legacybridge.BridgeRuntime.textures().composeItemSheet(ownerId);
                                var tex=loadAtlasImage(image);
                                if(tex==null)return;
                                if(cache!=null)cache.texture.delete();
                                cache=new ItemAtlas(tex,revision,generation);ITEM_SHEETS.put(key,cache);
                                if(ITEM_SHEETS.size()>64){var it=ITEM_SHEETS.entrySet().iterator();var oldest=it.next();it.remove();oldest.getValue().texture.delete();}
                        }
                        bindResolvedTexture(cache.texture);
                }catch(RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[entity atlas] item binding failed: "+failure);}
        }
        private static net.minecraft.client.render.texture.Texture tile(String owner,int tile){
                String key=terrainKey(owner)+":"+tile;TerrainStamp stamp=terrainStamp(owner);
                TerrainTexture cached=TERRAIN_TILES.get(key);
                if(cached!=null&&stamp.equals(cached.stamp))return cached.texture;
                var image=com.legacybridge.BridgeRuntime.textures().terrainTile(owner,tile);
                var texture=loadAtlasImage(image);if(texture==null)return null;
                if(cached!=null)cached.texture.delete();
                TERRAIN_TILES.put(key,new TerrainTexture(texture,stamp,alphaCells(image,false)));
                if(TERRAIN_TILES.size()>64){var it=TERRAIN_TILES.entrySet().iterator();var oldest=it.next();it.remove();oldest.getValue().texture.delete();}
                return texture;
        }
        private static TerrainFace terrainFace(net.minecraft.src.Block block,int tile,boolean forced){
                if(!com.legacybridge.gl.LegacyGL11.canSwitchTerrainFace())return null;
                var previous=com.legacybridge.gl.LegacyGL11.currentExternalTexture();
                String current=TERRAIN_OWNERS.get(previous);if(current==null)return null;
                String owner="stock".equals(current)?null:current;
                if(!forced&&block!=null){
                    var registered=com.legacybridge.LegacyContentRegistry.blockOf(block);
                    if(registered!=null&&registered.registered)owner=registered.modId;
                }
                boolean extended=tile>=256;
                var wanted=extended?tile(owner,tile):terrainKey(owner).equals(current)?previous:sheet(owner);
                if(wanted==null)return null;
                TerrainTexture source=extended?TERRAIN_TILES.get(terrainKey(owner)+":"+tile):TERRAIN_SHEETS.get(terrainKey(owner));
                boolean translucent=source!=null&&source.translucent.get(extended?0:tile);
                return new TerrainFace(previous,wanted,extended,translucent);
        }
        private static void bindResolvedTexture(net.minecraft.client.render.texture.Texture texture){
                if(texture==null)return;
                net.minecraft.client.Minecraft.getMinecraft().textureManager.bindTexture(texture);
                com.legacybridge.gl.LegacyGL11.noteExternalTexture(texture);
        }


        private record PlayerSkin(java.awt.image.BufferedImage image,net.minecraft.client.render.texture.Texture texture,long pixels){}
        private static final java.util.LinkedHashMap<String,PlayerSkin> PLAYER_SKINS=new java.util.LinkedHashMap<>(16,.75f,true);
        private static final int MAX_LEGACY_SKINS=128;
        private static final long MAX_LEGACY_SKIN_PIXELS=8_388_608L;
        private static long playerSkinPixels;
        private static void forgetPlayerSkin(PlayerSkin skin){
                if(skin!=null){playerSkinPixels-=skin.pixels();skin.texture().delete();}
        }
        private static PlayerSkin resolvePlayerSkin(String url,java.awt.image.BufferedImage img){
                long size=(long)img.getWidth()*img.getHeight();
                if(size<=0||size>4_194_304L)return null;
                PlayerSkin cached=PLAYER_SKINS.get(url);
                if(cached!=null&&cached.image()==img&&cached.texture().isGenerated())return cached;
                forgetPlayerSkin(PLAYER_SKINS.remove(url));
                while(!PLAYER_SKINS.isEmpty()&&(PLAYER_SKINS.size()>=MAX_LEGACY_SKINS||playerSkinPixels+size>MAX_LEGACY_SKIN_PIXELS)){
                        var it=PLAYER_SKINS.entrySet().iterator();var old=it.next();forgetPlayerSkin(old.getValue());it.remove();
                }
                int h=Math.max(1,Math.min(img.getHeight(),img.getWidth()/2));
                var cropped=img.getSubimage(0,0,img.getWidth(),h);


                var texture=new net.minecraft.client.render.texture.TextureBuffered(cropped,false,false,false);
                cached=new PlayerSkin(img,texture,size);PLAYER_SKINS.put(url,cached);playerSkinPixels+=size;
                return cached;
        }



        public static void bindLegacyPlayerSkin(Player player){
                try {
                        var mc=net.minecraft.client.Minecraft.getMinecraft();
                        var manager=mc.textureManager;
                        var downloaded=player.skinURL==null?null:manager.downloadedTextures.get(player.skinURL);
                        if(downloaded!=null&&downloaded.image!=null){
                                PlayerSkin cached=resolvePlayerSkin(player.skinURL,downloaded.image);
                                if(cached!=null){manager.bindTexture(cached.texture());com.legacybridge.gl.LegacyGL11.noteExternalTexture(cached.texture());return;}
                        }
                }catch(Throwable ignored){}
                var texture=resolveModTexture("/mob/char.png",false);
                if(texture!=null)try{
                    var manager=net.minecraft.client.Minecraft.getMinecraft().textureManager;
                    manager.bindTexture(texture);com.legacybridge.gl.LegacyGL11.noteExternalTexture(texture);
                }catch(Throwable ignored){}
        }

        public static net.minecraft.client.render.texture.Texture resolveModTexture(String path) {
                return resolveModTexture(path,true);
        }
        private static net.minecraft.client.render.texture.Texture resolveModTexture(String path,boolean ownerScoped) {
                if (path == null || path.length() == 0) return null;
                try {
                        if (textureManager == null) {
                                Object mc = Class.forName("net.minecraft.client.Minecraft")
                                                .getMethod("getMinecraft").invoke(null);
                                textureManager = mc.getClass().getField("textureManager").get(mc);
                        }
                        var owner=ownerScoped?com.legacybridge.BridgeRuntime.owner(null):null;
                        String resource = com.legacybridge.LegacyGuiBridge.textureResourcePath(path);
                        if(com.legacybridge.LegacyTextureBridge.terrainSheet(resource))return sheet(owner==null?null:owner.id);
                        String ownerKey=owner==null?"stock":owner.id;
                        int hotGeneration=hotTextureGeneration();
                        int hotSlot=(31*ownerKey.hashCode()+path.hashCode())&(HOT_TEXTURE_SLOTS-1);
                        HotTexture hot=HOT_TEXTURES[hotSlot];
                        if(hot!=null&&hot.generation==hotGeneration&&ownerKey.equals(hot.owner)&&path.equals(hot.path))return hot.texture;
                        String cacheKey=ownerKey+"\t"+path;
                        Object texture = TEXTURE_CACHE.get(cacheKey);
                        if (texture == null) {
                                if (TEXTURE_MISS.contains(cacheKey)) return null;
                                java.awt.image.BufferedImage img = owner==null?null:com.legacybridge.BridgeRuntime.textures().loadImageForModStrict(owner.id,resource);
                                if(img==null)img=loadImageFromMods(resource);
                                if (img == null) {
                                        img = loadImageFromMods(resource.startsWith("/") ? resource.substring(1) : "/" + resource);
                                }
                                if (img == null) {
                                        TEXTURE_MISS.add(cacheKey);
                                        com.legacybridge.Logger.warn("[entity] texture not found in any mod: " + path);
                                        return null;
                                }

                                Class<?> tmClass = textureManager.getClass();
                                java.lang.reflect.Method load = null;
                                for (java.lang.reflect.Method m : tmClass.getMethods()) {
                                        if (m.getName().equals("loadBufferedTexture")
                                                        && m.getParameterCount() == 1) {
                                                load = m;
                                                break;
                                        }
                                }
                                if (load == null) {
                                        com.legacybridge.Logger.warn("[entity] loadBufferedTexture not found");
                                        return null;
                                }
                                texture = load.invoke(textureManager, uvGrid(path, img));
                                TEXTURE_CACHE.put(cacheKey, texture);
                                com.legacybridge.Logger.info("[entity] texture loaded: " + path
                                                + " (" + img.getWidth() + "x" + img.getHeight() + ")");
                        }
                        if(texture instanceof net.minecraft.client.render.texture.Texture t){
                                HOT_TEXTURES[hotSlot]=new HotTexture(ownerKey,path,t,hotGeneration);
                                return t;
                        }
                        return null;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[entity] resolveModTexture(" + path + ") failed: " + t);
                }
                return null;
        }

        public static void bindModTexture(String path) {
                net.minecraft.client.render.texture.Texture texture = resolveModTexture(path);
                if (texture == null) return;
                try {
                        ((net.minecraft.client.render.TextureManager) textureManager).bindTexture(texture);
                        com.legacybridge.gl.LegacyGL11.noteExternalTexture(texture);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[entity] bindModTexture(" + path + ") failed: " + t);
                }
        }

        }






        private static java.awt.image.BufferedImage uvGrid(String path, java.awt.image.BufferedImage img) {
                if (!Boolean.getBoolean("legacybridge.uvgrid")) return img;
                try {
                        int w = img.getWidth(), h = img.getHeight();
                        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
                                        w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                        java.awt.Graphics2D g = out.createGraphics();
                        g.drawImage(img, 0, 0, null);
                        g.setComposite(java.awt.AlphaComposite.getInstance(
                                        java.awt.AlphaComposite.SRC_OVER, 0.65F));
                        g.setColor(new java.awt.Color(255, 255, 0, 160));
                        for (int x = 0; x <= w; x += 16) g.drawLine(x, 0, x, h - 1);
                        for (int y = 0; y <= h; y += 16) g.drawLine(0, y, w - 1, y);

                        g.setColor(new java.awt.Color(255, 0, 255, 200));
                        for (int x = 0; x <= w; x += 64) g.drawLine(x, 0, x, h - 1);
                        for (int y = 0; y <= h; y += 64) g.drawLine(0, y, w - 1, y);
                        g.setFont(new java.awt.Font("Monospaced", java.awt.Font.BOLD, 9));
                        for (int cy = 0; cy * 16 < h; cy++) {
                                for (int cx = 0; cx * 16 < w; cx++) {

                                        g.setColor(new java.awt.Color(0, 0, 0, 220));
                                        g.drawString(cx * 16 + "," + cy * 16, cx * 16 + 2, cy * 16 + 10);
                                        g.setColor(new java.awt.Color(255, 255, 255, 220));
                                        g.drawString(cx * 16 + "," + cy * 16, cx * 16 + 1, cy * 16 + 9);
                                }
                        }
                        g.dispose();
                        com.legacybridge.Logger.info("[uvgrid] overlay applied to " + path + " " + w + "x" + h);
                        return out;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[uvgrid] failed for " + path + ": " + t);
                        return img;
                }
        }

        private static java.awt.image.BufferedImage loadImageFromMods(String path) {
                String p = path.startsWith("/") ? path.substring(1) : path;





                try {
                        java.io.InputStream in = com.legacybridge.LegacyBridge.class
                                        .getClassLoader().getResourceAsStream("b173assets/" + p);
                        if (in != null) {
                                try {
                                        return javax.imageio.ImageIO.read(in);
                                } finally {
                                        in.close();
                                }
                        }
                } catch (Throwable ignored) {
                }




                try {
                        ClassLoader modCl = com.legacybridge.LegacyClassLoader.sharedOrNull();
                        if (modCl != null) {
                                java.io.InputStream in = modCl.getResourceAsStream(p);
                                if (in != null) {
                                        try {
                                                return javax.imageio.ImageIO.read(in);
                                        } finally {
                                                in.close();
                                        }
                                }
                        }
                } catch (Throwable ignored) {
                }
                try {
                        ClassLoader cl = Thread.currentThread().getContextClassLoader();
                        if (cl != null) {
                                java.io.InputStream in = cl.getResourceAsStream(p);
                                if (in != null) {
                                        try {
                                                return javax.imageio.ImageIO.read(in);
                                        } finally {
                                                in.close();
                                        }
                                }
                        }
                } catch (Throwable ignored) {
                }
                try {
                        java.io.InputStream in = com.legacybridge.LegacyBridge.class
                                        .getClassLoader().getResourceAsStream(p);
                        if (in != null) {
                                try {
                                        return javax.imageio.ImageIO.read(in);
                                } finally {
                                        in.close();
                                }
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }


        public static net.minecraft.src.ItemStack getHeldItem(Mob mob) {
                if(mob!=null&&mob.getClass().getName().equals("EntityVillager")){
                        try{return (net.minecraft.src.ItemStack)mob.getClass().getField("heldItem").get(mob);}
                        catch(ReflectiveOperationException e){com.legacybridge.Logger.warn("[villagermob] held item "+e);}
                }
                return com.legacybridge.LegacyHeldItem.get(mob);
        }


        public static int getItemIcon(Mob mob, net.minecraft.src.ItemStack stack) {
                return 0;
        }






        private static Mob asMob(Object o) { return o instanceof Mob ? (Mob) o : null; }

        private static final class MotionFields {
                static final java.lang.reflect.Field SPEED = field("moveSpeed");
                static final java.lang.reflect.Field JUMP = field("isJumping");

                static java.lang.reflect.Field field(String name) {
                        try {
                                var field = Mob.class.getDeclaredField(name);
                                field.setAccessible(true);
                                return field;
                        } catch (ReflectiveOperationException e) {
                                throw new IllegalStateException("Missing Mob field " + name, e);
                        }
                }
        }

        public static float moveSpeed(Mob mob) throws IllegalAccessException {
                return MotionFields.SPEED.getFloat(mob);
        }

        public static void setMoveSpeed(Mob mob, float speed) throws IllegalAccessException {
                MotionFields.SPEED.setFloat(mob, speed);
        }

        public static boolean jumping(Mob mob) { return mob.isJumping(); }

        public static void setJumping(Mob mob, boolean jumping) throws IllegalAccessException {
                MotionFields.JUMP.setBoolean(mob, jumping);
        }

        public static int health(Mob mob) { return mob.getHealth(); }

        public static void setHealth(Mob mob, int value) { mob.setHealthRaw(value); }

        public static boolean isInsideOfMaterial(Entity self, net.minecraft.src.Material material) {
                return material != null && self.isUnderLiquid(net.minecraft.src.Material.engineMaterial(material));
        }

        public static Entity getTarget(Mob mob) { return getTarget((Object) mob); }

        public static void setLegacyPath(Mob mob, net.minecraft.src.PathEntity path) {
                setLegacyPath((Entity) mob, path);
        }

        private static Entity asEnt(Object o) { return o instanceof Entity ? (Entity) o : null; }



        public static Entity getTarget(Object mob) {
                Mob m = asMob(mob);
                if (m == null) return null;
                if(m instanceof net.minecraft.src.EntityCreature c)return c.playerToAttack;
                if (!(m instanceof MobPathfinder)) return m.getCurrentTarget();
                try {
                        return (Entity) TargetFields.PATH.get(m);
                } catch (IllegalAccessException e) {
                        throw new IllegalStateException("Unable to read BTA mob target", e);
                }
        }

        public static Player getClosestHostilePlayer(World world, Entity source, double radius) {
                return source == null ? null : getClosestHostilePlayer(world, source.x, source.y, source.z, radius);
        }

        public static Player getClosestHostilePlayer(World world, double x, double y, double z, double radius) {
                if (world == null) return null;
                double best = radius < 0 ? Double.POSITIVE_INFINITY : radius * radius;
                Player result = null;
                for (Player player : world.players) {
                        if (player == null || player.getHealth() <= 0 || !player.getGamemode().hasHostileMobs()) continue;
                        double distance = player.distanceToSqr(x, y, z);
                        if (distance < best) {
                                result = player;
                                best = distance;
                        }
                }
                return result;
        }

        public static Entity findPlayerToAttack(Object mob) {
                if (!(mob instanceof MobMonster)) return null;
                MobMonster monster = (MobMonster) mob;
                if (monster.world == null) return null;
                Player player = getClosestHostilePlayer(monster.world, monster, 16.0);
                return player != null && monster.canEntityBeSeen(player) && player.getGamemode().hasHostileMobs()
                        ? player : null;
        }



        public static boolean isInWater(Object e) {
                Entity en = asEnt(e);
                try {
                        return en != null && en.isInWater();
                } catch (Throwable t) {
                        return false;
                }
        }

        private static final class FireField {
                static final java.lang.reflect.Field VALUE=find();
                static java.lang.reflect.Field find(){try {var f=Entity.class.getDeclaredField("fireImmune");f.setAccessible(true);return f;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
        }
        public static boolean fireImmune(Entity e){try{return FireField.VALUE.getBoolean(e);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}}
        public static void fireImmune(Entity e,boolean v){try{FireField.VALUE.setBoolean(e,v);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}}
        public static boolean isImmuneToFire(Object e) {
                Entity en=asEnt(e);return en!=null && fireImmune(en);
        }

        public static int fireResistance(Object e) {
                Entity en = asEnt(e);
                try {
                        return en != null ? en.fireImmuneTicks : 0;
                } catch (Throwable t) {
                        return 0;
                }
        }




        private static final class AirFields {
                static final java.lang.reflect.Field MAX=airField("airMaxSupply"), AIR=airField("airSupply");
                private static java.lang.reflect.Field airField(String name){
                        try{var f=Entity.class.getDeclaredField(name);f.setAccessible(true);return f;}
                        catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
                }
        }
        public static int legacyMaxAir(Entity e){try{return AirFields.MAX.getInt(e);}catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}}
        public static void legacySetMaxAir(Entity e,int value){try{AirFields.MAX.setInt(e,value);}catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}}
        public static int legacyAir(Entity e){try{return AirFields.AIR.getInt(e);}catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}}
        public static void legacySetAir(Entity e,int value){try{AirFields.AIR.setInt(e,value);}catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}}

        public static int maxAir(Object e) {
                Entity en = asEnt(e);
                if (en == null) return 300;
                try {
                        return legacyMaxAir(en);
                } catch (Throwable t) {
                        return 300;
                }
        }

        public static String skinUrl(Object e) {
                if (e instanceof Player) {
                        try {
                                java.lang.reflect.Field f = Player.class.getField("skinURL");
                                return (String) f.get(e);
                        } catch (Throwable ignored) {
                        }
                }
                return null;
        }

        public static String cloakUrl(Object e) {
                if (e instanceof Player) {
                        try {
                                java.lang.reflect.Field f = Player.class.getField("capeURL");
                                return (String) f.get(e);
                        } catch (Throwable ignored) {
                        }
                }
                return null;
        }

        public static String playerCloakUrl(Object e) { return cloakUrl(e); }

        public static AABBd boundingBoxAABBd(Object e) {
                try {
                        Object v = e.getClass().getField("bb").get(e);
                        return v instanceof AABBd ? (AABBd) v : null;
                } catch (Throwable t) {
                        return null;
                }
        }

        public static net.minecraft.src.AxisAlignedBB boundingBox(Object e) {
                Entity en = asEnt(e);
                if (en == null) return null;
                try {
                        org.joml.primitives.AABBd bb = en.bb;
                        return net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                        bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ);
                } catch (Throwable t) {
                        return null;
                }
        }

        public static int health(Object e) {
                Mob m = asMob(e);
                try {
                        return m != null ? m.getHealth() : 0;
                } catch (Throwable t) {
                        return 0;
                }
        }

        private static final class EntityRandomAccess {
                static final java.lang.reflect.Field FIELD = find();
                private static java.lang.reflect.Field find() {
                        try {
                                java.lang.reflect.Field f=Entity.class.getDeclaredField("random");
                                f.setAccessible(true);return f;
                        }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
                }
        }
        public static java.util.Random entityRandom(Object e) {
                Entity en = asEnt(e);
                if (en == null) return new java.util.Random();
                try {return (java.util.Random)EntityRandomAccess.FIELD.get(en);}
                catch(IllegalAccessException ex){throw new IllegalStateException("Legacy entity random unavailable",ex);}
        }
        public static void setEntityRandom(Object e,java.util.Random random) {
                Entity en=asEnt(e);if(en==null)return;
                try{EntityRandomAccess.FIELD.set(en,random);}
                catch(IllegalAccessException ex){throw new IllegalStateException("Legacy entity random assignment unavailable",ex);}
        }



        public static float animField9365p(Object mob) { return 0.0f; }

        public static float animField9363r(Object mob) { return 0.0f; }

        public static float prevWalkAnimSpeed(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null ? m.walkAnimSpeedO : 0.0f;
                } catch (Throwable t) {
                        return 0.0f;
                }
        }

        public static float walkAnimSpeed(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null ? m.walkAnimSpeed : 0.0f;
                } catch (Throwable t) {
                        return 0.0f;
                }
        }

        public static float walkAnimPos(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null ? m.walkAnimPos : 0.0f;
                } catch (Throwable t) {
                        return 0.0f;
                }
        }

        public static float prevWalkAnimPos(Object mob) { return walkAnimPos(mob); }

        public static boolean recentlyHurt(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null && m.hurtTime > 0;
                } catch (Throwable t) {
                        return false;
                }
        }

        public static boolean animField9355A(Object mob) { return false; }

        public static float unused180(Object mob) { return 180.0f; }

        public static String entityTypeName(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null ? String.valueOf(m.getDispatcherId()) : null;
                } catch (Throwable t) {
                        return null;
                }
        }

        public static float animField9349D(Object mob) { return 0.0f; }

        public static float animField9345F(Object mob) { return 0.0f; }

        public static boolean unusedFlag(Object mob) { return false; }

        public static int maxNoDamageTicks(Object mob) { return 20; }

        public static float animField9325U(Object mob) { return 0.0f; }

        public static float animField9348ae(Object mob) { return 0.0f; }

        public static int noDamageTicks(Object mob) { return 0; }

        public static float prevLegYaw(Object mob) { return prevWalkAnimSpeed(mob); }

        public static float legYaw(Object mob) { return walkAnimSpeed(mob); }

        public static float legSwing(Object mob) { return walkAnimPos(mob); }

        public static float renderYawOffset(Object mob) {
                Mob m = asMob(mob);
                try {
                        return m != null ? m.yBodyRot : 0.0f;
                } catch (Throwable t) {
                        return 0.0f;
                }
        }


        public static float t(Object mob) { return health(mob); }



        public static int sickness(Object mob) {
                return asEnt(mob) instanceof com.legacybridge.LegacyEntityState state ? state.lb$sickness() : 0;
        }

        public static int sicknessTimer(Object mob) {
                return asEnt(mob) instanceof com.legacybridge.LegacyEntityState state ? state.lb$sicknessTimer() : 0;
        }

        public static void setSickness(Object mob, int value) {
                if(asEnt(mob) instanceof com.legacybridge.LegacyEntityState state) state.lb$setSickness(value);
        }

        public static void setSicknessTimer(Object mob, int value) {
                if(asEnt(mob) instanceof com.legacybridge.LegacyEntityState state) state.lb$setSicknessTimer(value);
        }




        public static void mountEntity(Object rider, Object target) {
                if (target == null || target instanceof Entity) {
                        mountEntity(asEnt(rider), asEnt(target));
                }
        }


        public static void dropPlayerItemWithRandomChoice(Object player, Object stack, boolean around) {
                Player p = player instanceof Player ? (Player) player : null;
                if(p==null||stack==null)return;
                net.minecraft.core.item.ItemStack core=stack instanceof net.minecraft.src.ItemStack legacy?legacy.toCore():
                        stack instanceof net.minecraft.core.item.ItemStack nativeStack?nativeStack:null;
                if(core!=null&&core.stackSize>0)p.dropItem(core,around);
        }





        public static EntityItem dropLegacyNumeric(Entity e,int id,int count){
                return dropLegacyNumeric(e,id,count,0f);
        }
        public static EntityItem dropLegacyNumeric(Entity e,int id,int count,float offset){
                if(e==null||id<=0||count<=0)return null;
                if(e instanceof net.minecraft.src.hook.EntityHook hook)return hook.dropItem(id,count,offset);
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                if(owner==null)owner=com.legacybridge.BridgeRuntime.ownerOfClass(e.getClass().getName());
                if(owner!=null){
                    Object item=com.legacybridge.LegacyIdMap.itemById(owner.id,id);
                    if(item instanceof Item value)return e.dropItem(new ItemStack(value,count,0),offset);
                }
                ItemStack stack=new net.minecraft.src.ItemStack(id,count,0).toCore();
                return stack==null?null:e.dropItem(stack,offset);
        }






        public static EntityItem dropItemSafe(Entity entity, int id, int count) {
                return dropItemSafe(entity, id, count, 0.0F);
        }

        public static EntityItem dropItemSafe(Entity entity, int id, int count, float offset) {
                try {
                        Item item = resolveDropItem(id);
                        if (item == null) return null;
                        return entity.dropItem(new ItemStack(item, Math.max(1, count), 0), offset);
                } catch (Throwable t) {
                        return null;
                }
        }



        private static Item resolveDropItem(int id) {
                try {
                        Object[] itemsList = (Object[]) Item.class.getField("itemsList").get(null);
                        if (id >= 0 && id < itemsList.length && itemsList[id] instanceof Item) {
                                return (Item) itemsList[id];
                        }
                } catch (Throwable ignored) {
                }
                Object byLegacy = com.legacybridge.LegacyIdMap.itemById(id);
                if (byLegacy instanceof Item) return (Item) byLegacy;
                Object vanilla = com.legacybridge.VanillaItems.resolve(id);
                if (vanilla instanceof Item) return (Item) vanilla;
                Object block = com.legacybridge.LegacyIdMap.blockHandleById(id);
                if (block instanceof net.minecraft.core.block.Block) {
                        try {
                                Object asItem = ((net.minecraft.core.block.Block) block).asItem();
                                if (asItem instanceof Item) return (Item) asItem;
                        } catch (Throwable ignored) {
                        }
                }
                return null;
        }



        private static final class AttackStrengthField {
            static final java.lang.reflect.Field field=find();
            private static java.lang.reflect.Field find(){try{var f=MobMonster.class.getDeclaredField("attackStrength");f.setAccessible(true);return f;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
        }
        public static int legacyAttackStrength(MobMonster mob){try{return AttackStrengthField.field.getInt(mob);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        public static void legacyAttackStrength(MobMonster mob,int value){try{AttackStrengthField.field.setInt(mob,value);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}




        public static double legacySeatOffset(Entity rider){
                return rider instanceof Player?rider.heightOffset:rider.getRidingHeight();
        }


        public static int getFleeceColor(Object sheep) {
                if (sheep instanceof net.minecraft.core.entity.animal.MobSheep nativeSheep) {
                        return nativeSheep.getFleeceColor().blockMeta;
                }
                return 0;
        }


        public static int getDropItemId(Object mob) { return 0; }


        public static int getVerticalFaceSpeed(Object mob) { return 40; }


        public static String getEntityString(Entity entity) { return getEntityString((Object)entity); }
        public static String getEntityString(Object entity) {
                Entity en = asEnt(entity);
                try {
                        return en != null ? String.valueOf(en.getDispatcherId()) : null;
                } catch (Throwable t) {
                        return null;
                }
        }


        public static void addStat(Object player, net.minecraft.core.achievement.stat.Stat stat, int amount) {
                Player p = player instanceof Player ? (Player) player : null;
                if (p == null) return;
                try {
                        p.addStat(stat, amount);
                } catch (Throwable ignored) {
                }
        }


        public static double distanceToSq(Object player, double x, double y, double z) {
                Entity en = asEnt(player);
                if (en == null) return 0.0;
                double dx = en.x - x, dy = en.y - y, dz = en.z - z;
                return dx * dx + dy * dy + dz * dz;
        }


        public static void setPositionRotation(Object entity, double x, double y, double z, float yaw, float pitch) {
                Entity en = asEnt(entity);
                if (en == null) return;
                en.x = x;
                en.y = y;
                en.z = z;
                en.yRot = yaw;
                en.xRot = pitch;
        }


        public static void onStruckByLightning(Object entity, Object storm) {
                Entity en = asEnt(entity);
                if (en == null) return;
                try {
                        EntityLightning l = storm instanceof EntityLightning ? (EntityLightning) storm : null;
                        if (l != null) en.thunderHit(l);
                } catch (Throwable ignored) {
                }
        }


        public static Object currentItem(Object player) {
                return null;
        }





        public static boolean attackEntityFrom(Mob self, Entity source, int damage) {
                return attackEntityFrom((Entity) self, source, damage);
        }

        public static boolean attackEntityFrom(Player self, Entity source, int damage) {
                return attackEntityFrom((Entity) self, source, damage);
        }

        public static boolean attackEntityFrom(net.minecraft.core.entity.animal.Creature self, Entity source, int damage) {
                return attackEntityFrom((Entity) self, source, damage);
        }

        public static boolean attackEntityFrom(net.minecraft.src.EntityMonster self, Entity source, int damage) {
                return attackEntityFrom((Entity) self, source, damage);
        }


        public static void dropPlayerItemWithRandomChoice(Player self, net.minecraft.src.ItemStack stack, boolean around) {
                dropPlayerItemWithRandomChoice((Object) self, (Object) stack, around);
        }


        public static int getFleeceColor(net.minecraft.core.entity.animal.MobSheep sheep) {
                return getFleeceColor((Object) sheep);
        }


        public static Entity findPlayerToAttack(net.minecraft.core.entity.monster.MobMonster mob) {
                return findPlayerToAttack((Object) mob);
        }


        public static Entity getTarget(net.minecraft.src.EntityCreature mob) {
                return getTarget((Object) mob);
        }


        public static int getDropItemId(Mob mob) {
                return getDropItemId((Object) mob);
        }


        public static int getVerticalFaceSpeed(Mob mob) {
                return getVerticalFaceSpeed((Object) mob);
        }


        public static void onStruckByLightning(Entity self, net.minecraft.src.EntityWeatherStorm storm) {
                onStruckByLightning((Object) self, (Object) storm);
        }


        public static java.util.Random entityRandom(Player player) {
                return entityRandom((Object) player);
        }


        public static double distanceToSq(Player player, double x, double y, double z) {
                return distanceToSq((Object) player, x, y, z);
        }


        public static void setPositionRotation(net.minecraft.core.entity.monster.MobCreeper entity,
                        double x, double y, double z, float yaw, float pitch) {
                setPositionRotation((Object) entity, x, y, z, yaw, pitch);
        }


        public static float t(Mob mob) {
                return t((Object) mob);
        }


        public static String getEntityString(net.minecraft.core.entity.EntityDispatcher dispatcher, Entity entity) {
                return getEntityString((Object) entity);
        }

        public static String getEntityString(net.minecraft.src.EntityTypes types, Entity entity) {
                return getEntityString((Object) entity);
        }











        private static final ClassValue<java.util.Optional<java.lang.reflect.Field>> PATH_FIELD_CACHE =
                new ClassValue<>() {
                        @Override protected java.util.Optional<java.lang.reflect.Field> computeValue(Class<?> cls) {
                                try {
                                        java.lang.reflect.Field field=cls.getField("pathToEntity");
                                        return net.minecraft.src.PathEntity.class.isAssignableFrom(field.getType())
                                                ? java.util.Optional.of(field) : java.util.Optional.empty();
                                } catch (NoSuchFieldException ignored) {
                                        return java.util.Optional.empty();
                                }
                        }
                };

        private static java.lang.reflect.Field pathField(Class<?> cls) {
                return PATH_FIELD_CACHE.get(cls).orElse(null);
        }








        public static void setLegacyPath(Entity e, net.minecraft.src.PathEntity path) {
                try {
                        if (e == null) return;
                        if (e instanceof MobPathfinder) {
                                ((MobPathfinder) e).setPathToEntity(path == null ? null : path.corePath());
                                return;
                        }
                        java.lang.reflect.Field f = pathField(e.getClass());
                        if (f == null) return;
                        f.set(e, path);
                } catch (Throwable ignored) {
                }
        }


        public static Entity legacyTarget(Mob mob) {
                return getTarget((Object) mob);
        }

        public static void legacyTarget(Mob mob, Entity target) {
                setTarget(mob, target);
        }



        public static void legacyMobTick(Mob m) {
                try {
                        if (m.noAI || !m.isAlive()) return;
                        java.lang.reflect.Field f = pathField(m.getClass());
                        if (f == null) return;
                        Object raw = f.get(m);
                        if (!(raw instanceof net.minecraft.src.PathEntity)) return;
                        net.minecraft.src.PathEntity path = (net.minecraft.src.PathEntity) raw;
                        if (path.isFinished()) {
                                f.set(m, null);
                                return;
                        }
                        net.minecraft.src.Vec3D vec = path.getPosition(m);
                        if (vec == null) {
                                f.set(m, null);
                                return;
                        }
                        double dx = vec.xCoord - m.x;
                        double dz = vec.zCoord - m.z;
                        if (dx * dx + dz * dz < 1.0D) {

                                path.incrementPathIndex();
                                return;
                        }






                        float target = (float) ((Math.atan2(dz, dx) * 180.0D) / Math.PI) - 90.0F;
                        if (!Float.isFinite(target)) return;
                        m.yRot = com.legacybridge.LegacyAngles.stepToward(m.yRot, target, 0.0F);
                        float delta = com.legacybridge.LegacyAngles.shortestDelta(m.yRot, target);
                        if (Math.abs(delta) > 135.0F) {

                                path.incrementPathIndex();
                                return;
                        }
                        if (Math.abs(delta) < 5.0F) {
                                delta = 0.0F;
                        } else {
                                if (delta > 12.0F) delta = 12.0F;
                                if (delta < -12.0F) delta = -12.0F;
                        }
                        m.yRot += delta;
                        setMobFloat(m, "moveForward", mobFloat(m, "moveSpeed"));

                        if (m.horizontalCollision && m.onGround) {
                                setMobBool(m, "isJumping", true);
                        }
                } catch (Throwable ignored) {
                }
        }

        private static final java.util.Map<String, java.lang.reflect.Field> MOB_FLOAT_FIELDS =
                        new java.util.HashMap<String, java.lang.reflect.Field>();

        private static float mobFloat(Mob m, String field) {
                try {
                        java.lang.reflect.Field f = mobFloatField(m, field);
                        return f == null ? 0.0F : f.getFloat(m);
                } catch (Throwable t) {
                        return 0.0F;
                }
        }

        private static void setMobFloat(Mob m, String field, float value) {
                try {
                        java.lang.reflect.Field f = mobFloatField(m, field);
                        if (f != null) f.setFloat(m, value);
                } catch (Throwable ignored) {
                }
        }

        private static void setMobBool(Mob m, String field, boolean value) {
                try {
                        java.lang.reflect.Field f = mobFloatField(m, field);
                        if (f != null) f.setBoolean(m, value);
                } catch (Throwable ignored) {
                }
        }

        private static java.lang.reflect.Field mobFloatField(Mob m, String field) {
                java.lang.reflect.Field f = MOB_FLOAT_FIELDS.get(field);
                if (f != null) return f;
                try {
                        f = m.getClass().getField(field);
                } catch (Throwable t) {
                        try {
                            f = net.minecraft.core.entity.Mob.class.getDeclaredField(field);
                            f.setAccessible(true);
                        } catch (Throwable t2) {
                            f = null;
                        }
                }
                MOB_FLOAT_FIELDS.put(field, f);
                return f;
        }








        private static final java.util.Map<Class<?>, Object> TILE_SPECIAL_RENDERERS =
                        new java.util.LinkedHashMap<Class<?>, Object>();

        public static void noteTileSpecialRenderer(Class<?> tileClass, Object renderer) {
                if (tileClass == null || renderer == null) return;
                synchronized (TILE_SPECIAL_RENDERERS) {
                        TILE_SPECIAL_RENDERERS.put(tileClass, renderer);
                }
                com.legacybridge.Logger.info("[entity] tile special renderer recorded: " + tileClass.getName()
                                + " -> " + renderer.getClass().getName());
        }

        @SuppressWarnings("unchecked")
        public static java.util.Map.Entry<Class<?>, Object>[] tileSpecialRenderersSnapshot() {
                synchronized (TILE_SPECIAL_RENDERERS) {
                        return TILE_SPECIAL_RENDERERS.entrySet().toArray(
                                        new java.util.Map.Entry[TILE_SPECIAL_RENDERERS.size()]);
                }
        }
}
