package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.IdentityHashMap;import java.util.Map;import java.util.zip.ZipFile;
import java.lang.invoke.MethodHandles;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
import net.minecraft.core.block.Block;import net.minecraft.core.item.ItemBucket;import net.minecraft.core.util.collection.NamespaceID;
                                                                         
                                                                             
                                                                     
public final class LegacyLiquidTankCompat {
 private static final Map<Block<?>,NamespaceID> states=new IdentityHashMap<>();
 private LegacyLiquidTankCompat(){}
 public static boolean active(){return !states.isEmpty();}
 public static NamespaceID stateFor(Block<?> block){return states.get(block);}
 public static void register(){states.clear();for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_LiquidTank"))try(ZipFile zip=new ZipFile(c.jar)){
  String root=c.classRoot==null?"":c.classRoot;if(!root.isEmpty()&&!root.endsWith("/"))root+="/";var e=zip.getEntry(root+"bc.class");if(e==null)continue;byte[] b;try(var in=zip.getInputStream(e)){b=in.readAllBytes();}
  if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("9f215b6e13478f9c4e6ac91dd2c43460c0cb7cbd6eeb11eda6a88323cbf61c3e"))continue;
  String[] keys={"WaterTankBlock","LavaTankBlock","MilkTankBlock"};NamespaceID[] liquids={ItemBucket.STATE_WATER,ItemBucket.STATE_LAVA,ItemBucket.STATE_MILK};for(int i=0;i<keys.length;i++){Object original=m.getClass().getField(keys[i]).get(null);for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.shimBlock==original&&p.btaBlock instanceof Block<?> block)states.put(block,liquids[i]);}
  if(states.size()!=3)throw new IllegalStateException("Original LiquidTank identities incomplete "+states.size());Logger.info("[LiquidTank] three original exact bucket branches linked to native tank blocks");
 }catch(Exception e){Logger.warn("[LiquidTank] original bucket base edit unavailable: "+e);states.clear();}}

 private static final String MOD_HASH="bec90cd1d92ee156fdeb09c1ab52b626fa6eb3103823cb2387bb6e3a11724514";
 private static final Map<String,String> TANK_HASHES=Map.of("BlockWaterTank","c9fa6e1e2db66efd9b046a12d8856afcb81bd74c141315dc672aa2969e5623ae","BlockLavaTank","e29a77ef11dd57569bbbb6cde27bb9461366248faff71c451ba990908f3ca796","BlockMilkTank","be7912b35b1a9ad84d721f8aa28d836de0755ba0626445ed704ee20d0ac7d5ef");
 private static final Map<String,String> TANK_FIELDS=Map.of("BlockWaterTank","WaterTankBlock","BlockLavaTank","LavaTankBlock","BlockMilkTank","MilkTankBlock");
 private static final IdentityHashMap<LegacyModContainer,Boolean> exactArchives=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Boolean> exactTanks=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String root(LegacyModContainer c){return c.classRoot==null?"":c.classRoot;}
 private static synchronized boolean original(LegacyModContainer c){if(c==null||!"liquidtank".equals(c.id))return false;if(exactArchives.containsKey(c))return true;try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+"mod_LiquidTank.class",MOD_HASH))return false;exactArchives.put(c,true);return true;}catch(Exception e){return false;}}
 public static synchronized boolean exactTank(Object shim){if(shim==null||!TANK_HASHES.containsKey(shim.getClass().getName()))return false;if(exactTanks.containsKey(shim))return true;var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"liquidtank".equals(p.modId))return false;for(var c:LegacyModManager.loaded())if(c.active()&&original(c)&&c.entryClasses.contains("mod_LiquidTank")&&c.classLoader==shim.getClass().getClassLoader())try(var zip=new ZipFile(c.jar)){String name=shim.getClass().getName();if(!hash(zip,root(c)+name+".class",TANK_HASHES.get(name)))continue;Class<?> mod=Class.forName("mod_LiquidTank",false,c.classLoader);if(MethodHandles.publicLookup().findStaticGetter(mod,TANK_FIELDS.get(name),net.minecraft.src.Block.class).invoke()!=shim)continue;exactTanks.put(shim,true);return true;}catch(Throwable ignored){}return false;}
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){shim.setResistance(value);String name=shim.getClass().getName();if(!TANK_HASHES.containsKey(name)||value!=5f)return shim;var c=BridgeRuntime.owner(shim.getClass().getClassLoader());if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return shim;try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+name+".class",TANK_HASHES.get(name)))return shim;synchronized(LegacyLiquidTankCompat.class){exactTanks.put(shim,true);}var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);}catch(Exception ignored){}return shim;}
 public static byte[] remapOriginal(byte[] b){ClassReader r=new ClassReader(b);if(!"mod_LiquidTank".equals(r.getClassName()))return b;try{if(!MOD_HASH.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;for(var m:n.methods)if("<clinit>".equals(m.name))for(var ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=5f)continue;call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyLiquidTankCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;}if(count!=3)return b;ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();}catch(Exception e){Logger.warn("[LiquidTank] exact resistance patch rejected: "+e);return b;}}
}
