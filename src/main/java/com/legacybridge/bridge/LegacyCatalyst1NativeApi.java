package com.legacybridge.bridge;
import net.minecraft.core.block.entity.TileEntity;
public final class LegacyCatalyst1NativeApi {
    public static boolean translucent(int id){if(id==0)return true;var b=net.minecraft.core.block.Blocks.getBlock(id);return b!=null&&b.translucent();}
    public static void setTile(net.minecraft.core.world.World world,int x,int y,int z,TileEntity tile){var pos=new net.minecraft.core.world.pos.TilePos(x,y,z); if(world.getTileEntity(pos)==tile){if(tile!=null)tile.validate();return;} if(tile==null)world.removeTileEntity(pos);else world.setTileEntity(pos,tile);}
    public static net.minecraft.core.block.material.Material material(net.minecraft.core.world.World world,int x,int y,int z){return world.getBlockMaterial(new net.minecraft.core.world.pos.TilePos(x,y,z));}
    public static net.minecraft.core.player.inventory.container.Container chest(net.minecraft.core.world.World world,int x,int y,int z){return net.minecraft.core.block.BlockLogicChest.getInventory(world,new net.minecraft.core.world.pos.TilePos(x,y,z));}
    public static void damageArmor(net.minecraft.core.player.inventory.container.ContainerInventory inv,int damage,int slot){if(slot<0||slot>3||inv.armorInventory.length<4)throw new IllegalArgumentException("Invalid old armor inventory slot");slot=3-slot;var stack=inv.armorInventory[slot];if(stack!=null){stack.damageItem(damage,inv.player);if(stack.stackSize<=0)inv.armorInventory[slot]=null;}}
    public static net.minecraft.core.item.material.ArmorMaterial armor(String name,int durability,float combat,float blast,float fire,float fall,String owner){return turniplabs.halplibe.helper.ArmorHelper.createArmorMaterial(owner,name,durability,combat,blast,fire,fall);}
    public static net.minecraft.core.enums.IArmorShape oldArmorShape(int shape){return switch(shape){case 0->net.minecraft.core.enums.HumanArmorShape.HEAD;case 1->net.minecraft.core.enums.HumanArmorShape.CHEST;case 2->net.minecraft.core.enums.HumanArmorShape.LEGS;case 3->net.minecraft.core.enums.HumanArmorShape.BOOTS;default->throw new IllegalArgumentException("Unknown BTA7.1 armor piece "+shape);};}
    public static org.joml.primitives.AABBd oldBox(double minx,double miny,double minz,double maxx,double maxy,double maxz){return new org.joml.primitives.AABBd(minx,miny,minz,maxx,maxy,maxz);}
    public static org.joml.primitives.AABBd oldSetBounds(org.joml.primitives.AABBd box,double minx,double miny,double minz,double maxx,double maxy,double maxz){box.minX=minx;box.minY=miny;box.minZ=minz;box.maxX=maxx;box.maxY=maxy;box.maxZ=maxz;return box;}
    public static boolean isChest(net.minecraft.core.block.Block<?> b){return b!=null&&b.getLogic() instanceof net.minecraft.core.block.BlockLogicChest;}
    public static void registerTile(Class<? extends TileEntity> type,String name,String owner){
        if(name==null||!name.matches("[A-Za-z0-9_.-]+"))throw new IllegalArgumentException("Invalid old tile entity key");
        var key=net.minecraft.core.util.collection.NamespaceID.getPermanent(owner,name.toLowerCase(java.util.Locale.ROOT));
        Class<?> found=net.minecraft.core.block.entity.TileEntityDispatcher.getClassFromID(key);
        if(found!=null&&found!=type)throw new IllegalStateException("Conflicting historical tile key "+key);
        if(found==null)net.minecraft.core.block.entity.TileEntityDispatcher.addMapping(type,key);
        Class<?> legacy=net.minecraft.core.block.entity.TileEntityDispatcher.Legacy.getClassFromID(name);
        if(legacy==null)net.minecraft.core.block.entity.TileEntityDispatcher.Legacy.addMapping(type,name);
    }
    public static void playSound(net.minecraft.core.world.World world,net.minecraft.core.sound.SoundCategory category,double x,double y,double z,String key,float volume,float pitch){world.playSoundEffect(null,category,x,y,z,key,volume,pitch);}
    public static void playAtEntity(net.minecraft.core.world.World world,net.minecraft.core.entity.Entity entity,String key,float volume,float pitch){world.playSoundAtEntity(null,entity,key,volume,pitch);}
private LegacyCatalyst1NativeApi(){}public static int x(TileEntity t){return t.tilePos.x();}public static int y(TileEntity t){return t.tilePos.y();}public static int z(TileEntity t){return t.tilePos.z();}}
