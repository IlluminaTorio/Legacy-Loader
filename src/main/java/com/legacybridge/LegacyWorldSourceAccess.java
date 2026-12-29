package com.legacybridge;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.*;
import com.legacybridge.LegacyIdMap;

public class LegacyWorldSourceAccess implements IBlockAccess, com.legacybridge.bridge.LegacyBuildCraftPipeCompat.RenderAccess {
    final WorldSource source;
    private final WorldChunkManager climate;
    public LegacyWorldSourceAccess(WorldSource source){this.source=source;this.climate=new WorldChunkManager(){
        @Override public BiomeGenBase getBiomeGenAt(int x,int z){return com.legacybridge.LegacyBiomeResolver.shimFor(source.getBlockBiome(x,64,z));}
        @Override public double getTemperature(int x,int z){return source.getBlockTemperature(x,z);}
        @Override public double getHumidity(int x,int z){return source.getBlockHumidity(x,z);}
    };}
    public WorldSource nativeSource(){return source;}
    public net.minecraft.core.block.entity.TileEntity buildCraftTile(int x,int y,int z){return source.getTileEntity(new TilePos(x,y,z));}
    public net.minecraft.core.block.Block<?> buildCraftBlock(int x,int y,int z){return source.getBlockType(new TilePos(x,y,z));}
    public float getBrightness(int x,int y,int z,int minimum){return source.getBrightness(new TilePos(x,y,z),minimum);}
    public int getBlockId(int x,int y,int z){var p=new TilePos(x,y,z);var b=source.getBlockType(p); int family=LegacyVanillaVariants.worldFamily(source,p,b);return family>0?family:LegacyIdMap.legacyBlockId(b);}
    public int rawBlockData(int x,int y,int z){return source.getBlockData(new TilePos(x,y,z));}
    public int getBlockMetadata(int x,int y,int z){var p=new TilePos(x,y,z);return LegacyVanillaVariants.worldMetadata(source,p);}
    public TileEntity getBlockTileEntity(int x,int y,int z){var t=source.getTileEntity(new TilePos(x,y,z));return t instanceof TileEntity te?te:null;}
    public Material getBlockMaterial(int x,int y,int z){
        var actual=source.getBlockType(new TilePos(x,y,z));
        if(actual!=null){
            var logic=actual.getLogic();
            if(logic instanceof Block b&&b.blockMaterial!=null)return b.blockMaterial;
            if(logic instanceof BlockLogicLegacy l&&l.legacyBlock instanceof Block b&&b.blockMaterial!=null)return b.blockMaterial;
        }
        int id=getBlockId(x,y,z);var b=id>=0&&id<Block.blocksList.length?Block.blocksList[id]:null;return b==null?Material.air:b.blockMaterial;}
    public boolean isBlockNormalCube(int x,int y,int z){return source.isBlockNormalCube(new TilePos(x,y,z));}
    public boolean isBlockOpaqueCube(int x,int y,int z){return source.isBlockOpaqueCube(new TilePos(x,y,z));}
    public float getLightBrightness(int x,int y,int z){return source.getLightBrightness(new TilePos(x,y,z));}
    public WorldChunkManager getWorldChunkManager(){return climate;}
}
