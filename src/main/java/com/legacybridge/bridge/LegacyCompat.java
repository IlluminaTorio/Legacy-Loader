package com.legacybridge.bridge;

import com.mojang.nbt.tags.CompoundTag;

   
                                                                      
  
                                                                
                                                                
                                                                         
                                                                           
                                                                       
                                                                     
                                                                         
                                                                        
  
                                                                        
                     
   
public final class LegacyCompat {

    private LegacyCompat() {}

                                                                              

    public static net.minecraft.src.Achievement setSpecial(net.minecraft.src.Achievement achievement) {
        return achievement == null ? null : achievement.setSpecial();
    }

                                               
    public static net.minecraft.core.achievement.Achievement setSpecial(
                    net.minecraft.core.achievement.Achievement achievement) {
        return com.legacybridge.LegacyCompat.setSpecial(achievement);
    }

                                                              
    public static net.minecraft.core.achievement.stat.Stat initIndependentStat(
                    net.minecraft.src.StatBasic stat) {
        return stat.setClientside();
    }

                                                                         
    public static net.minecraft.core.achievement.Achievement achievementC(
                    net.minecraft.core.achievement.Achievement achievement) {
        return com.legacybridge.LegacyCompat.achievementC(achievement);
    }

                                                                              

                                                            
    public static void usePortal(net.minecraft.src.DimensionBase dimensionBase, int dim,
                    net.minecraft.core.entity.player.Player player) {
                                                                     
    }

                                                  
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum addEnum(net.minecraft.src.DimensionBase.EnumHelper helper, Class enumClass,
                    String name, Class[] types, Object[] values) {
        return net.minecraft.src.DimensionBase.EnumHelper.addEnum(enumClass, name, types, values);
    }

                                                                             

                                                                                         
    public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.Entity entity) {
        return null;
    }

    public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.monster.MobCreeper e) {
        return null;
    }

    public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.player.Player p) {
        return null;
    }

    public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.EntityItem e) {
        return null;
    }

    public static org.bukkit.entity.Entity getBukkitEntity(net.minecraft.core.entity.Mob m) {
        return null;
    }

                                                                               
    public static org.bukkit.craftbukkit.CraftServer craftServerNull(
                    net.minecraft.core.world.World world) {
        return null;
    }

                                              
    public static org.bukkit.craftbukkit.CraftWorld craftWorldNull(
                    net.minecraft.core.world.World world) {
        return null;
    }

                                                                              

                                      
    public static boolean creatureD(net.minecraft.core.entity.animal.Creature creature) {
        return false;
    }

                                      
    public static void creatureV(net.minecraft.core.entity.animal.Creature creature) {
        com.legacybridge.LegacyCompat.creatureV(creature);
    }

                                                                                 
    public static void readEntityNbt(net.minecraft.core.entity.animal.MobAnimal e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.readEntityNbt(e, tag);
    }

    public static void writeEntityNbt(net.minecraft.core.entity.animal.MobAnimal e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.writeEntityNbt(e, tag);
    }

    public static void readEntityNbt(net.minecraft.core.entity.animal.Creature e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.readEntityNbt(e, tag);
    }

    public static void writeEntityNbt(net.minecraft.core.entity.animal.Creature e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.writeEntityNbt(e, tag);
    }

    public static void readEntityNbt(net.minecraft.core.entity.Mob e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.readEntityNbt(e, tag);
    }

    public static void writeEntityNbt(net.minecraft.core.entity.Mob e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.writeEntityNbt(e, tag);
    }

    public static void readEntityNbt(net.minecraft.core.entity.Entity e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.readEntityNbt(e, tag);
    }

    public static void writeEntityNbt(net.minecraft.core.entity.Entity e, CompoundTag tag) {
        com.legacybridge.LegacyCompat.writeEntityNbt(e, tag);
    }

                                                                               

                                                                                    
    public static void tileEntityChestSetItem(net.minecraft.core.block.entity.TileEntityChest chest,
                    int slot, net.minecraft.src.ItemStack stack) {
        com.legacybridge.LegacyCompat.tileEntityChestSetItem(chest, slot, stack);
    }

                                             
    public static int tileEntityChestGetSize(net.minecraft.core.block.entity.TileEntityChest chest) {
        return com.legacybridge.LegacyCompat.tileEntityChestGetSize(chest);
    }

                                                                              

                                                                                   
    public static void setGraphicsLevel(net.minecraft.src.Block block, boolean fancy) {
        com.legacybridge.LegacyCompat.setGraphicsLevel(block, fancy);
    }

                                                                                    
    public static net.minecraft.src.TileEntity blockContainerGetTE(
                    net.minecraft.src.BlockContainer block) {
        Object te = com.legacybridge.LegacyCompat.blockContainerGetTE(block);
        return te instanceof net.minecraft.src.TileEntity ? (net.minecraft.src.TileEntity) te : null;
    }

                                                                              
    public static void harvestBlockLeaves(net.minecraft.core.block.BlockLogicLeavesBase logic,
                    net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player,
                    int x, int y, int z, int meta) {
        com.legacybridge.LegacyCompat.harvestBlockLeaves(logic, world, player, x, y, z, meta);
    }

                                                                
    public static boolean blockCanPlace(net.minecraft.core.block.BlockLogicFire logic,
                    net.minecraft.core.world.World world, int x, int y, int z) {
        return com.legacybridge.LegacyCompat.blockCanPlace(logic, world, x, y, z);
    }

    public static boolean blockCanPlace(net.minecraft.core.block.BlockLogicFlower logic,
                    net.minecraft.core.world.World world, int x, int y, int z) {
        return com.legacybridge.LegacyCompat.blockCanPlace(logic, world, x, y, z);
    }

                                                                             

                                                                            
    public static void openContainerGuiServer(net.minecraft.src.ModLoader loader,
                    net.minecraft.core.entity.player.Player player, int guiId,
                    net.minecraft.src.IInventory inventory, net.minecraft.src.Container container) {
        com.legacybridge.LegacyCompat.openContainerGuiServer(player, guiId, inventory, container);
    }

                                                  
    public static void setPrivateValueSrv(net.minecraft.src.ModLoader loader, Class<?> clazz,
                    Object instance, String name, Object value) {
        com.legacybridge.LegacyCompat.setPrivateValueSrv(clazz, instance, name, value);
    }
}
