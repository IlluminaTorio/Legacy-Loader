package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import java.util.Random;
import net.minecraft.core.world.World;


public class LegacyStationGrassBlock extends Block {
    public LegacyStationGrassBlock(int id){super(id,3,Material.grass);setTickOnLoad(true);}
    @Override public int getBlockTextureFromSide(int side){return side==1?0:side==0?2:3;}
    @Override public int getBlockTexture(IBlockAccess world,int x,int y,int z,int side){
        if(side<=1)return getBlockTextureFromSide(side);
        Material above=world.getBlockMaterial(x,y+1,z);return above==Material.snow||above==Material.snowLayer?68:3;
    }
    @Override public int colorMultiplier(IBlockAccess world,int x,int y,int z){
        WorldChunkManager mgr=world.getWorldChunkManager();mgr.loadBlockGeneratorData(null,x,z,1,1);
        return ColorizerGrass.getGrassColor(mgr.temperature[0],mgr.humidity[0]);
    }
    private static int opacity(World world,int x,int y,int z){int id=LegacyEngineBridge.getBlockId(world,x,y,z);return id>=0&&id<lightOpacity.length?lightOpacity[id]:0;}
    @Override public void updateTick(World world,int x,int y,int z,Random random){
        if(world==null||world.isClientSide)return;
        int light=world.getBlockLightValue(x,y+1,z);
        if(light<4&&opacity(world,x,y+1,z)>2){if(random.nextInt(4)==0)LegacyEngineBridge.setBlockWithNotify(world,x,y,z,dirt.blockID);return;}
        if(light<9)return;
        int nx=x+random.nextInt(3)-1,ny=y+random.nextInt(5)-3,nz=z+random.nextInt(3)-1;
        if(LegacyEngineBridge.getBlockId(world,nx,ny,nz)==dirt.blockID&&world.getBlockLightValue(nx,ny+1,nz)>=4&&opacity(world,nx,ny+1,nz)<=2)LegacyEngineBridge.setBlockWithNotify(world,nx,ny,nz,grass.blockID);
    }
    @Override public int idDropped(int meta,Random random){return dirt.idDropped(0,random);}
    @Override public int idDropped(int meta,Random random,int fortune){return dirt.idDropped(0,random,fortune);}
}
