package com.legacybridge;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;
import net.minecraft.src.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;
                                                                          
                                                                                  
public final class LegacyZLKFoodCompat {
 private static final String MOD="8c11eac395e3e4ddbc1a9c40cfae30f76b935aa19e33a9cbe083a0fb590266c2",CAKE="02d3b20ff23d59a91153eeb4e7daafa2c93b9018b59f8768f714703cc5476a8f";
 private static final String OUTER="b9ed00816a6b0f5d764bcb99214f8bc708516a5a57b83531f64668efedef303b",INNER="aabbf919c8077f1b5a94dd392239b8d4dcfa5689fbec7cb4822bc66aea57bac4",PROPS="5e079dfdd8029032f095ee495d6c7864226679621e286f47781c8baaa1bd8912";
 private static final String PATH="mods/ZLK/ZLKMoreFood_IDs.properties",H="com/legacybridge/LegacyZLKFoodCompat",B="net/minecraft/src/Block";
 private static final IdentityHashMap<Object,Boolean> originals=new IdentityHashMap<>();
 private LegacyZLKFoodCompat(){}
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static boolean source(LegacyModContainer c,ClassLoader loader){if(c==null||!"zlkmorefood".equals(c.id)||c.classLoader!=loader||c.jar==null)return false;try(var z=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;return hash(z,root+"mod_ZLKMoreFood.class",MOD)&&hash(z,root+"BlockCakeBlock.class",CAKE);}catch(Exception|LinkageError failure){return false;}}
 public static String match(byte[] b){try{String n=new ClassReader(b).getClassName(),expected=switch(n){case "mod_ZLKMoreFood"->MOD;case "BlockCakeBlock"->CAKE;default->"";};return !expected.isEmpty()&&expected.equals(hash(b))?n:null;}catch(Exception e){return null;}}
 public static void prepareConfig(Class<?> mod){try{var c=BridgeRuntime.owner(mod.getClassLoader());if(!source(c,mod.getClassLoader())||c.parentJar==null)return;
  Path file=FabricPaths.gameDir().resolve(PATH);if(Files.exists(file))return;
  if(!OUTER.equals(hash(Files.readAllBytes(c.parentJar.toPath())))||!INNER.equals(hash(Files.readAllBytes(c.jar.toPath()))))return;
  try(var z=new ZipFile(c.parentJar)){var e=z.getEntry(PATH);if(e==null)return;byte[] data;try(var in=z.getInputStream(e)){data=in.readAllBytes();}if(!PROPS.equals(hash(data)))return;Files.createDirectories(file.getParent());try{Files.write(file,data,StandardOpenOption.CREATE_NEW);Logger.info("[ZLKMoreFood] exact archive accompanying properties installed without overwrite");}catch(FileAlreadyExistsException ignored){}}
 }catch(Exception|LinkageError failure){Logger.warn("[ZLKMoreFood] exact archive config preparation failed: "+failure);}}
 public static synchronized boolean exactCake(Object shim){if(shim==null||!"BlockCakeBlock".equals(shim.getClass().getName()))return false;if(originals.containsKey(shim))return true;var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"zlkmorefood".equals(p.modId))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&source(c,shim.getClass().getClassLoader()))try{if(Class.forName("mod_ZLKMoreFood",false,c.classLoader).getField("pumpkinCake").get(null)==shim){originals.put(shim,true);return true;}}catch(Exception|LinkageError ignored){}
  return false;
 }
 public static Block resistance(Block shim,float value){shim.setResistance(value);if(value==10f&&shim.getClass().getName().equals("BlockCakeBlock")&&source(BridgeRuntime.owner(shim.getClass().getClassLoader()),shim.getClass().getClassLoader())){synchronized(LegacyZLKFoodCompat.class){originals.put(shim,true);}var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);Logger.info("[ZLKMoreFood] exact source cake resistance raw30");}return shim;}
 public static AABBdc selection(Block shim,WorldSource source,TilePosc pos){
  if(source instanceof World w)return shim.getSelectedBoundingBoxFromPool(w,pos.x(),pos.y(),pos.z());
  int data=source.getBlockData(pos);return new AABBd(pos.x()+(1+data*2)/16f,pos.y(),pos.z()+.0625,pos.x()+.9375,pos.y()+.5,pos.z()+.9375);
 }
 public static byte[] mapped(byte[] bytes,String original){if(original==null)return bytes;ClassReader r=new ClassReader(bytes);ClassNode c=new ClassNode();r.accept(c,0);if(!original.equals(c.name))return bytes;
  if(original.equals("mod_ZLKMoreFood")){int config=0,res=0;for(var m:c.methods){if(m.name.equals("getSettingsInt")&&m.desc.equals("(Ljava/lang/String;Ljava/lang/String;)I")){InsnList l=new InsnList();l.add(new LdcInsnNode(Type.getObjectType(c.name)));l.add(new MethodInsnNode(INVOKESTATIC,H,"prepareConfig","(Ljava/lang/Class;)V",false));m.instructions.insert(l);config++;}
    if(m.name.equals("<clinit>"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals(B)&&call.name.equals("setResistance")&&call.desc.equals("(F)L"+B+";")){var prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=10f)continue;call.setOpcode(INVOKESTATIC);call.owner=H;call.name="resistance";call.desc="(L"+B+";F)L"+B+";";call.itf=false;res++;}}
   if(config!=1||res!=1)return bytes;
  }else if(original.equals("BlockCakeBlock")){int ctor=0;for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(II)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.owner.equals(B)&&call.name.equals("<init>")){InsnList l=new InsnList();l.add(new VarInsnNode(ALOAD,0));l.add(new MethodInsnNode(INVOKEVIRTUAL,c.name,"setBlockBoundsForItemRender","()V",false));m.instructions.insert(call,l);ctor++;}if(ctor!=1)return bytes;
   String desc="(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)Lorg/joml/primitives/AABBdc;";for(var m:c.methods)if(m.name.equals("getSelectionAABB")&&m.desc.equals(desc))return bytes;MethodNode m=new MethodNode(ACC_PUBLIC,"getSelectionAABB",desc,null,null);m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ALOAD,2));m.instructions.add(new MethodInsnNode(INVOKESTATIC,H,"selection","(L"+B+";"+desc.substring(1),false));m.instructions.add(new InsnNode(ARETURN));c.methods.add(m);
  }else return bytes;
  ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[ZLKMoreFood] exact original compatibility "+original);return out.toByteArray();
 }
}
