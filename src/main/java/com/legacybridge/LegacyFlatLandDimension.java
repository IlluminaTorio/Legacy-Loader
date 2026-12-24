package com.legacybridge;
import java.lang.reflect.Method;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.type.*;
                                                                            
                                                                          
public final class LegacyFlatLandDimension {
 public static final int ID=105;
 private static Dimension dimension;private static LegacyModContainer owner;private static ClassLoader loader;
 private LegacyFlatLandDimension(){}
 public static boolean originalPortalItem(byte[] b){try{return "5714d72e560f3d9093a309a23b627d76c52fef523ed184e7e8b603f346bd4738".equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(b)));}catch(Exception e){return false;}}
 public static boolean active(){return dimension!=null;}
 public static Dimension registeredDimension(){return dimension;}
 public static void register(){if(active())return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_FlatLand")){owner=c;loader=m.getClass().getClassLoader();break;}
  if(loader==null)return;try{
   Class.forName("ChunkProviderFlatLand",true,loader);
   if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Acid Land dimension ID occupied");
   var type=WorldTypes.register("legacybridge:flatland",new Type());var d=new Dimension("flatland",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
   LegacyContentRegistry.putTranslation("dimension.flatland.name","Acid Land");Logger.info("[FlatLand] registered original native dimension 105");
  }catch(ReflectiveOperationException e){throw new IllegalStateException("original FlatLand provider unavailable",e);}
 }
 public static boolean teleport(World w,Entity e,Dimension old,Dimension target){if(!active()||(old!=dimension&&target!=dimension))return false;
                                                                               
                                                                             
  e.moveTo(e.x,w.getHeightValue((int)Math.floor(e.x),(int)Math.floor(e.z))+2,e.z,e.yRot,0);return true;
 }
 private static final class Type extends WorldTypeEmpty{
  Type(){super(WorldType.Properties.of("flatland").bounds(0,127,0).portalBounds(0,127).withNoFloor().withNoAurora().brightnessRamp(createLightRamp()));}
  @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w);}
 }
 private static final class Generator extends ChunkGenerator{
  private final Object original;private final Method generate;
  Generator(World w){super(w,c->{});try{var cls=Class.forName("ChunkProviderFlatLand",true,loader);original=cls.getConstructor(World.class).newInstance(w);generate=cls.getDeclaredMethod("generateTerrain",int.class,int.class,byte[].class);generate.setAccessible(true);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
  @Override protected synchronized ChunkGeneratorResult doBlockGeneration(Chunk c){var result=new ChunkGeneratorResult();BridgeRuntime.pushOwner(owner);try{byte[] data=new byte[32768];generate.invoke(original,c.pos.x(),c.pos.z(),data);for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++){int legacy=data[(x*16+z)*128+y]&255;if(legacy==0)continue;int id=LegacyIdMap.blockBtaForOwner(owner.id,legacy);if(id==0||Blocks.getBlock(id)==null)throw new IllegalStateException("Unmapped FlatLand block "+legacy);result.setBlock(x,y,z,id);}return result;}catch(ReflectiveOperationException e){throw new IllegalStateException("Original FlatLand terrain failed",e);}finally{BridgeRuntime.popOwner();}}
 }
}
