package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
import net.minecraft.core.block.*;import net.minecraft.core.block.material.Materials;import net.minecraft.core.world.World;import net.minecraft.core.world.pos.*;
                                                                       
                                                                      
                                                                             
public final class LegacySpongesBaseCompat {
 private static volatile boolean active;
 private LegacySpongesBaseCompat(){}
 private static boolean hash(ZipFile z,String n,String expected)throws Exception{var e=z.getEntry(n);return e!=null&&expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));}
 public static void activate(LegacyModContainer c){
  if(c==null||!c.active()||!"sponges".equals(c.id)||!c.entryClasses.contains("mod_Sponges"))return;
  try(var z=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;
   if(hash(z,root+"mod_Sponges.class","91f1e5da896519cd764719ec86e2af4e414d1888feef02e3f267ad6da51dda4d")&&hash(z,root+"xf.class","c7334e9a67b1493589fcfe9cc6764c484615f9064909b71eb2a564996bfe1337")){
    active=true;Logger.info("[Sponges] exact stock xf source edit active: unlimited dry water sponge radius3");
   }
  }catch(Exception|LinkageError ignored){}
 }
 public static boolean exactContent(String owner){
  if(!"sponges".equals(owner))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&owner.equals(c.id)&&c.entryClasses.contains("mod_Sponges"))try(var zip=new ZipFile(c.jar)){
   String root=c.classRoot==null?"":c.classRoot;
   if(hash(zip,root+"mod_Sponges.class","91f1e5da896519cd764719ec86e2af4e414d1888feef02e3f267ad6da51dda4d")&&
      hash(zip,root+"BlockLavaSponge.class","b324133f3b7615873e4183fcc52d44e41b20cce38801e6e6b60cbfced8236db6")&&
      hash(zip,root+"BlockSuperSponge.class","e5346378fe55d06235dee15daa36c5402f9ba965b7fef307121daa40be6eb334"))return true;
  }catch(Exception|LinkageError ignored){}
  return false;
 }
 public static boolean redundantAlias(LegacyContentRegistry.PendingItem item){
  if(item==null||!exactContent(item.modId)||!(item.shimItem instanceof net.minecraft.src.ItemBlock old))return false;
  for(var b:LegacyContentRegistry.blocks())if(b.registered&&item.modId.equals(b.modId)&&old.getBlockID()==b.legacyId&&b.shimBlock!=null
       &&java.util.Set.of("BlockLavaSponge","BlockSuperSponge").contains(b.shimBlock.getClass().getName()))return true;
  return false;
 }
 public static boolean exactDry(BlockLogic logic){return active&&logic!=null&&logic.id()==Blocks.SPONGE_DRY.id();}
 public static void absorb(World w,TilePosc pos){
  if(w==null||pos==null||w.isClientSide||w.getBlockType(pos)!=Blocks.SPONGE_DRY)return;
  for(int x=pos.x()-3;x<=pos.x()+3;x++)for(int y=Math.max(0,pos.y()-3);y<=Math.min(w.getHeightBlocks()-1,pos.y()+3);y++)for(int z=pos.z()-3;z<=pos.z()+3;z++){
   var at=new TilePos(x,y,z);var material=w.getBlockMaterial(at);
   if(material==Materials.WATER||(material instanceof net.minecraft.src.Material m&&m.coreMaterial()==Materials.WATER))w.setBlockTypeDataRaw(at,Blocks.AIR,0);
  }
 }
}
