package net.minecraft.src;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import com.legacybridge.bridge.LegacyEngineBridge;

                                                                                
public class ItemHoe extends Item {
    public ItemHoe(int legacyId, EnumToolMaterial material) {
        super(legacyId, 1);
        setMaxDamage(material.getMaxUses());
    }

    @Override public boolean isFull3D() { return true; }

    @Override public boolean onItemUse(ItemStack stack, Player player, World world,
                                       int x,int y,int z,int side) {
        if (world == null || stack == null || player == null) return false;
        TilePos pos = new TilePos(x,y,z);
        var soil = world.getBlockType(pos);
        int legacy = com.legacybridge.LegacyIdMap.legacyBlockId(soil);
                                                                      
        if (!(side != 0 && world.getBlockType(new TilePos(x,y+1,z)) == Blocks.AIR && legacy == 2 || legacy == 3))
            return false;
        Object target = com.legacybridge.VanillaBlocks.byLegacyId(60);
        if (!(target instanceof net.minecraft.core.block.Block<?> farmland)) return false;
        var sound = farmland.getSound();
        if (sound != null) world.playSoundEffect(null, net.minecraft.core.sound.SoundCategory.WORLD_SOUNDS,
                x+.5,y+.5,z+.5,sound.getStepSoundName(),(sound.getVolume()+1f)/2f,sound.getPitch()*.8f);
        if (LegacyEngineBridge.spIsRemote(world)) return true;
        if (!world.setBlockTypeNotify(pos,farmland)) return false;
        if (player.getGamemode().hasBlockConsumption()) stack.damageItem(1,player);
        return true;
    }
}
