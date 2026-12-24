package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
import net.minecraft.core.block.*;import net.minecraft.core.entity.Entity;import net.minecraft.core.entity.EntityDispatcher;import net.minecraft.core.enums.EnumDropCause;import net.minecraft.core.item.*;import net.minecraft.core.world.World;
                                                                             
                                                                            
public final class LegacyMakeshiftCompat{
 private LegacyMakeshiftCompat(){}
 private static final String ORIGINAL="b32b6c15761fd7d60dea2a217f4d8bd1f22499eef4b87ffc819a392c431147dc";
 private static final String RENDER="45c9a8bf54806b9c5fe0b9d8d66e320c234750b8e8f5662078f842f7e7c4532d";
 private static volatile Item rock;
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);return e!=null&&expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))));}
 public static boolean verified(ZipFile zip,String root){try{if(root==null)root="";return hash(zip,root+"mod_rock.class","484425205a6059a894d1e155fe5d1e0237c6a30aeff4f6fa3bb9fa338990d0b9")&&hash(zip,root+"mod_slingShot.class","aa791b2ada73607c8474fa1297824d963623af359d51d6c9a94eff09f8d1d3d4")&&hash(zip,root+"ot.class","59c3971b94ecb05ec2b73ce620dcb771919c66fce24c7eac9b3f41fb20edb80d")&&hash(zip,root+"RenderRock.class",RENDER);}catch(Exception e){return false;}}
 public static void prepare(){rock=null;for(var c:LegacyModManager.loaded())if(c.active()&&c.jar!=null&&c.entryClasses.contains("mod_rock")&&c.entryClasses.contains("mod_slingShot"))try{
  if(!ORIGINAL.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
  var source=Class.forName("mod_rock",false,c.classLoader).getField("itemRock").get(null);var p=LegacyContentRegistry.itemOf(source);if(p==null||!p.registered||!c.id.equals(p.modId)||p.legacyId!=3500||!(p.btaItem instanceof Item it))continue;rock=it;
  String[] names={"EntityRock","EntitySlungRock"},stable={"MakeshiftRock","MakeshiftSlungRock"};for(int k=0;k<2;k++){
   var cls=Class.forName(names[k],false,c.classLoader).asSubclass(Entity.class);if(EntityDispatcher.getInstance().entryForClass(cls)==null)LegacyEntityRegistry.registerEntity(c.id,cls,stable[k],-1);
   if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT){Object renderer=Class.forName("RenderRock",true,c.classLoader).getConstructor(int.class).newInstance(0);LegacyEntityRegistry.addRenderer(cls,renderer);}
  }
  Logger.info("[makeshift] exact original dirt drops and projectiles restored");
 }catch(Exception|LinkageError failure){Logger.warn("[makeshift] original native entity registration: "+failure);}}
 public static ItemStack[] drops(BlockLogic logic,World w,EnumDropCause cause,ItemStack[] stock){var it=rock;
  if(it==null||w==null||logic==null||logic.id()!=Blocks.DIRT.id()||cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH||stock==null||stock.length!=1||stock[0]==null||stock[0].getItem()!=Blocks.DIRT.asItem()||stock[0].stackSize!=1||w.rand.nextInt(5)!=0)return null;
  return new ItemStack[]{new ItemStack(it,1,0)};
 }
                                                                            
                                                                             
                                                                               
 public static byte[] transform(byte[] raw){var reader=new org.objectweb.asm.ClassReader(raw);if(!"RenderRock".equals(reader.getClassName()))return raw;try{if(!RENDER.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw))))return raw;var node=new org.objectweb.asm.tree.ClassNode();reader.accept(node,0);int count=0;
  for(var m:node.methods)if("a".equals(m.name)&&"(Lsn;DDDFF)V".equals(m.desc))for(var ins:m.instructions.toArray())if(ins instanceof org.objectweb.asm.tree.LdcInsnNode value&&Float.valueOf(256f).equals(value.cst)){value.cst=16f;count++;}
  if(count!=4)throw new IllegalStateException("Makeshift renderer UV count "+count);var out=new org.objectweb.asm.ClassWriter(0);node.accept(out);return out.toByteArray();
 }catch(Exception e){throw new IllegalStateException("Makeshift exact original renderer",e);}}
}
