package com.legacybridge;

import java.io.File;

   
                                                    
  
                                                              
                                                                  
                                                                               
                                                                          
                                                                  
   
public final class LegacyCompat {

        private LegacyCompat() {
        }

                                                             
                                                                                     
        public static File b(net.minecraft.client.Minecraft minecraftClient) {
                return b();
        }

                                                                                 
        public static File a(String path) {
                return new File(b(), path == null ? "" : path);
        }

                                                     
        public static File a(net.minecraft.client.Minecraft minecraftClient, String path) {
                return a(path);
        }

        public static File b() {
                return FabricPaths.gameDir().toFile();
        }

                                                                                
                                                                                  
        public static boolean isClientMultiplayer(net.minecraft.client.Minecraft mc) {
                return false;
        }

                                           
        public static File getMinecraftDir() {
                return b();
        }

                                                                                
                                                                               
        public static float bucketEyeCorrection(net.minecraft.core.entity.player.Player player) {
                return 1.62F - player.getHeadHeight();
        }

                                                                               
                                                                               
                                                                               

                                                                              
                                                                                  
        public static net.minecraft.src.ItemStack stackOf(net.minecraft.core.item.ItemStack bta) {
                                                                        
                                                                       
                try{return net.minecraft.src.ItemStack.of(bta);}
                catch(RuntimeException|LinkageError unavailable){return null;}
        }

                                                                                 
                                                                             
        public static void syncBack(net.minecraft.src.ItemStack legacyView) {
                if (legacyView != null) legacyView.syncToBacking();
        }

                                                                    
        public static net.minecraft.core.item.ItemStack btaStackOf(net.minecraft.src.ItemStack legacy) {
                if(legacy==null)return null;
                try{return legacy.toCore();}
                catch(RuntimeException|LinkageError unavailable){return null;}
        }

                                                                            
                                          
                                                                            

                                                                                                  
        public static net.minecraft.core.achievement.Achievement setSpecial(
                        net.minecraft.core.achievement.Achievement achievement) {
                try {
                        Object type = Class.forName("net.minecraft.core.achievement.AchievementType")
                                        .getField("TYPE_SPECIAL").get(null);
                        achievement.getClass().getMethod("setType",
                                        Class.forName("net.minecraft.core.achievement.AchievementType"))
                                        .invoke(achievement, type);
                } catch (Throwable ignored) {
                }
                return achievement;
        }

                                                       
        public static net.minecraft.core.achievement.stat.Stat initIndependentStat(
                        net.minecraft.core.achievement.stat.Stat stat) {
                return stat;
        }

                                                                  
        public static void usePortal(Object dimensionBase, int dim, Object player) {
                                                                             
        }

                                                        
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static Enum addEnum(Object helper, Class enumClass, String name, Class[] types, Object[] values) {
                return net.minecraft.src.DimensionBase.EnumHelper.addEnum(enumClass, name, types, values);
        }

                                                                                          
        public static void tileEntityChestSetItem(net.minecraft.core.block.entity.TileEntityChest chest,
                        int slot, net.minecraft.src.ItemStack stack) {
                try {
                        net.minecraft.core.item.ItemStack is = stack == null ? null : stack.toCore();
                        chest.setItem(slot, is);
                } catch (Throwable ignored) {
                }
        }

                                                                             
                                                                                 
                                                                                  
                                                                             
                                                                           

                                                                  
                                                                                
                                                                                
        public static net.minecraft.core.net.entity.EntityTracker getTracker(
                        net.minecraft.server.MinecraftServer server, int dimension) {
                try {
                        Object playerList = server.getClass().getField("playerList").get(server);
                        Object mgr = playerList.getClass().getMethod("getPlayerManager", int.class)
                                        .invoke(playerList, Integer.valueOf(dimension));
                        for (java.lang.reflect.Field f : mgr.getClass().getDeclaredFields()) {
                                if (net.minecraft.core.net.entity.EntityTracker.class.isAssignableFrom(f.getType())) {
                                        f.setAccessible(true);
                                        Object r = f.get(mgr);
                                        return r instanceof net.minecraft.core.net.entity.EntityTracker
                                                        ? (net.minecraft.core.net.entity.EntityTracker) r : null;
                                }
                        }
                } catch (Throwable t) {
                }
                return null;
        }

                                                                                        
        public static void entityTrackerSend(net.minecraft.core.net.entity.EntityTracker tracker,
                        net.minecraft.core.entity.Entity entity,
                        net.minecraft.core.net.packet.Packet packet) {
                try {
                        tracker.sendPacketToTrackedPlayers(entity, packet);
                } catch (Throwable ignored) {
                }
        }

                                                                                    
                                                
        public static net.minecraft.core.entity.player.Player getPlayerByName(
                        net.minecraft.server.net.PlayerList playerList, String name) {
                try {
                        Object p = playerList.getClass().getMethod("getPlayerEntity", String.class)
                                        .invoke(playerList, name);
                        return p instanceof net.minecraft.core.entity.player.Player
                                        ? (net.minecraft.core.entity.player.Player) p : null;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                           
        public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.Entity entity) {
                return null;
        }

                                                                      
        public static java.util.logging.Logger serverLog(net.minecraft.server.MinecraftServer server) {
                return java.util.logging.Logger.getLogger("LegacyBridge");
        }

                                                                                   
        public static org.bukkit.craftbukkit.CraftServer craftServer(net.minecraft.server.MinecraftServer server) {
                return null;
        }

                                                                              
                                                                                    
                                                                                   
                                                                         
        public static net.minecraft.server.MinecraftServer worldServerServer(
                        net.minecraft.server.world.WorldServer worldServer) {
                return null;
        }

                                                      
        public static java.util.List<Object> worldServerEntityList(Object worldServer) {
                return new java.util.ArrayList<Object>();
        }

                                                                                    
        public static Object itemInWorldManager(net.minecraft.core.entity.player.Player player) {
                return null;
        }

                                                                                       
        public static Object netServerHandler(net.minecraft.core.entity.player.Player player) {
                try {
                        Class<?> ps = Class.forName("net.minecraft.server.entity.player.PlayerServer");
                        if (!ps.isInstance(player)) return null;
                        for (Class<?> c = ps; c != null; c = c.getSuperclass()) {
                                try {
                                        java.lang.reflect.Field f = c.getDeclaredField("playerNetServerHandler");
                                        f.setAccessible(true);
                                        return f.get(player);
                                } catch (NoSuchFieldException ignore) {
                                }
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

                                                                            
                                                                             
        public static net.minecraft.server.MinecraftServer playerMcServer(
                        net.minecraft.core.entity.player.Player player) {
                return null;
        }

                                                                                      
        public static net.minecraft.src.Container defaultContainer(
                        net.minecraft.core.entity.player.Player player) {
                                                                                
                                                                            
                return null;
        }

                                                                        
        public static float playerBs(Object player) { return 0.0f; }

        public static java.util.List<Object> playerBases(Object player) {
                return new java.util.ArrayList<Object>();
        }

                                                                                                     
        public static int maxNoDamageTicks(Object player) { return 20; }

        public static int noDamageTicks(Object player) { return 0; }

        public static int ticksLived(Object player) {
                try {
                        return player.getClass().getField("tickCount").getInt(player);
                } catch (Throwable t) {
                        return 0;
                }
        }

        public static int airTicks(Object player) {
                try {
                        return player.getClass().getField("airSupply").getInt(player);
                } catch (Throwable t) {
                        return 300;
                }
        }

                                                                                           
        public static int fireTicks(Object entity) {
                try {
                        return entity.getClass().getField("remainingFireTicks").getInt(entity);
                } catch (Throwable t) {
                        return 0;
                }
        }

        public static void setFireTicks(Object entity, int value) {
                try {
                        entity.getClass().getField("remainingFireTicks").setInt(entity, value);
                } catch (Throwable ignored) {
                }
        }

        public static boolean velocityChanged(Object entity) {
                try {
                        return entity.getClass().getField("hurtMarked").getBoolean(entity);
                } catch (Throwable t) {
                        return false;
                }
        }

        public static void setVelocityChanged(Object entity, boolean value) {
                try {
                        entity.getClass().getField("hurtMarked").setBoolean(entity, value);
                } catch (Throwable ignored) {
                }
        }

        public static int deathTicks(Object mob) {
                try {
                        return mob.getClass().getField("deathTime").getInt(mob);
                } catch (Throwable t) {
                        return 0;
                }
        }

        public static int hurtTicks(Object mob) {
                try {
                        return mob.getClass().getField("hurtTime").getInt(mob);
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                            
        public static int achievementE(net.minecraft.core.achievement.Achievement achievement) {
                return 0;
        }

                                                     
        public static net.minecraft.core.achievement.Achievement achievementC(
                        net.minecraft.core.achievement.Achievement achievement) {
                return achievement;
        }

                                                                
        public static boolean creatureD(Object creature) { return false; }

                                                                  
        public static void creatureV(Object creature) {
                try {
                        net.minecraft.core.entity.Entity e = (net.minecraft.core.entity.Entity) creature;
                        e.tick();
                } catch (Throwable ignored) {
                }
        }

                                                                            
        public static void readEntityNbt(Object entity, com.mojang.nbt.tags.CompoundTag tag) {
                try {
                        ((net.minecraft.core.entity.Entity) entity).readAdditionalSaveData(tag);
                } catch (Throwable ignored) {
                }
        }

        public static void writeEntityNbt(Object entity, com.mojang.nbt.tags.CompoundTag tag) {
                try {
                        ((net.minecraft.core.entity.Entity) entity).addAdditionalSaveData(tag);
                } catch (Throwable ignored) {
                }
        }

                                                                     
        public static double nbtDoubleValue(Object tag) {
                try {
                        Object v = tag.getClass().getField("value").get(tag);
                        if (v instanceof Number) return ((Number) v).doubleValue();
                } catch (Throwable ignored) {
                }
                return 0.0;
        }

        public static float nbtFloatValue(Object tag) {
                try {
                        Object v = tag.getClass().getField("value").get(tag);
                        if (v instanceof Number) return ((Number) v).floatValue();
                } catch (Throwable ignored) {
                }
                return 0.0f;
        }

                                                                  
        public static void setGraphicsLevel(Object leaves, boolean fancy) {
                                                                    
        }

                                                                                    
        public static void harvestBlockLeaves(Object logic, Object world, Object player,
                        int x, int y, int z, int meta) {
                                                                                   
        }

                                                                      
        public static int blockLogicId(Object logic) {
                try {
                        return logic.getClass().getMethod("id").invoke(logic) instanceof Integer
                                        ? (Integer) logic.getClass().getMethod("id").invoke(logic) : 0;
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                          

                                                                               
        public static net.minecraft.server.MinecraftServer shimMinecraftServerTyped() {
                return null;
        }

                                                  
        public static Object distanceStatType(Object stat) {
                try {
                        return stat.getClass().getField("statTypeDistance").get(stat);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                    
        public static int arrowShake(Object arrow) {
                try {
                        return arrow.getClass().getField("shake").getInt(arrow);
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                     
        public static int minecartType(Object minecart) {
                try {
                        Object t = minecart.getClass().getMethod("getType").invoke(minecart);
                        return t instanceof Byte ? (Byte) t : 0;
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                                  
        public static Object serverConfigurationManager(Object server) {
                try {
                        return server.getClass().getField("playerList").get(server);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                               
        public static Object worldServerServerField(Object worldServer) {
                return worldServerServerTyped(worldServer);
        }

        private static Object worldServerServerTyped(Object ws) {
                try {
                        return ws.getClass().getField("server").get(ws);
                } catch (Throwable t) {
                        return null;
                }
        }

        public static java.util.logging.Logger serverLogField(Object server) {
                return java.util.logging.Logger.getLogger("LegacyBridge");
        }

        public static Object craftServerField(Object server) { return null; }

                                                   
        public static int tileEntityChestGetSize(Object chest) {
                try {
                        return (Integer) chest.getClass().getMethod("getContainerSize").invoke(chest);
                } catch (Throwable t) {
                        try {
                                return (Integer) chest.getClass().getMethod("getSizeInventory").invoke(chest);
                        } catch (Throwable t2) {
                                return 27;
                        }
                }
        }

                                      
        public static boolean blockCanPlace(Object logic, Object world, int x, int y, int z) {
                return true;
        }

                                                                    
                                                                         
                                                                    
        public static void openContainerGuiServer(net.minecraft.core.entity.player.Player player, int guiId,
                        Object inventory, Object container) {
                                                                               
                                                                  
        }

                                                                 
        public static void setPrivateValueSrv(Class<?> clazz, Object instance, String name, Object value) {
                try {
                        java.lang.reflect.Field f = null;
                        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
                                try {
                                        f = c.getDeclaredField(name);
                                        break;
                                } catch (NoSuchFieldException ignore) {
                                }
                        }
                        if (f != null) {
                                f.setAccessible(true);
                                f.set(instance, value);
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                     
                                                                        
                                                         

           
                                                                                   
                                                                            
                                                                            
                                                                              
                                                                           
                                                                            
                                                
           
        public static void nbtPutString(com.mojang.nbt.tags.CompoundTag tag, String key, String value) {
                if (tag == null || key == null || value == null) return;
                tag.putString(key, value);
        }

           
                                                                     
                                                                           
                                                                             
                                                                          
                                                                          
                                                
           
        public static int achievementStatId(Object achievement) {
                if (achievement == null) return 0;
                try {
                        java.lang.reflect.Field f = achievement.getClass().getField("statId");
                        Object id = f.get(achievement);
                        return id == null ? System.identityHashCode(achievement)
                                        : System.identityHashCode(id);
                } catch (Throwable t) {
                        return System.identityHashCode(achievement);
                }
        }

                                                                            

        private static net.minecraft.core.achievement.stat.Stat[] MINE_BLOCK_STATS;

                                                                           
                                                                                
                                                                                 
                                                                               
                                                                             
                                                                                 
        public static net.minecraft.core.achievement.stat.Stat[] mineBlockStatArray() {
                if (MINE_BLOCK_STATS == null) {
                        net.minecraft.core.achievement.stat.Stat[] arr =
                                        new net.minecraft.core.achievement.stat.Stat[4096];
                        int found = 0;
                        try {
                                                                                       
                                for (int legacyId = 0; legacyId < arr.length; legacyId++) {
                                        Object v = VanillaBlocks.byLegacyId(legacyId);
                                        if (v instanceof net.minecraft.core.block.Block) {
                                                arr[legacyId] = statOf((net.minecraft.core.block.Block) v);
                                                if (arr[legacyId] != null) found++;
                                        }
                                }
                                                                                                    
                                for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                                        if (p.legacyId >= 0 && p.legacyId < arr.length
                                                        && p.btaBlock instanceof net.minecraft.core.block.Block) {
                                                arr[p.legacyId] = statOf((net.minecraft.core.block.Block) p.btaBlock);
                                                if (arr[p.legacyId] != null) found++;
                                        }
                                }
                        } catch (Throwable t) {
                                Logger.warn("[stats] mineBlockStatArray build failed: " + t);
                        }
                        MINE_BLOCK_STATS = arr;
                        Logger.info("[stats] mineBlockStatArray bridged (" + found + " block stats)");
                }
                return MINE_BLOCK_STATS;
        }

        public static net.minecraft.core.achievement.stat.Stat[] objectCraftStats(){return itemStats("stat_crafted");}
        public static net.minecraft.core.achievement.stat.Stat[] objectUseStats(){return itemStats("stat_used");}
        public static net.minecraft.core.achievement.stat.Stat[] objectBreakStats(){return itemStats("stat_broken");}
        private static net.minecraft.core.achievement.stat.Stat[] itemStats(String kind) {
            var arr=new net.minecraft.core.achievement.stat.Stat[32768];
            var owner=BridgeRuntime.owner(null);
            for(int id=0;id<512;id++){
                Object o=id<256?VanillaBlocks.byLegacyId(id):VanillaItems.byLegacyId(id);
                if(o instanceof net.minecraft.core.block.Block<?> b)arr[id]=b.getStat(kind);
                else if(o instanceof net.minecraft.core.item.Item i)arr[id]=i.getStat(kind);
            }
            if(owner!=null){
                for(var p:LegacyContentRegistry.blocks())if(owner.id.equals(p.modId)&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b&&p.legacyId>=0&&p.legacyId<arr.length)arr[p.legacyId]=b.getStat(kind);
                for(var p:LegacyContentRegistry.items())if(owner.id.equals(p.modId)&&p.btaItem instanceof net.minecraft.core.item.Item i&&p.legacyId>=0&&p.legacyId<arr.length)arr[p.legacyId]=i.getStat(kind);
            }
            return arr;
        }

        private static net.minecraft.core.achievement.stat.Stat statOf(net.minecraft.core.block.Block block) {
                try {
                        return block.getStat("stat_mined");
                } catch (Throwable t) {
                        return null;
                }
        }

        public static Object blockContainerGetTE(Object block) {
                if (block instanceof net.minecraft.src.BlockContainer) {
                        net.minecraft.core.block.entity.TileEntity te =
                                        ((net.minecraft.src.BlockContainer) block).createNewBlockEntity();
                        return te instanceof net.minecraft.src.TileEntity ? te : null;
                }
                return null;
        }

                                                                       
        public static org.bukkit.craftbukkit.CraftServer craftServerNull(Object world) { return null; }

        public static org.bukkit.craftbukkit.CraftWorld craftWorldNull(Object world) { return null; }
}
