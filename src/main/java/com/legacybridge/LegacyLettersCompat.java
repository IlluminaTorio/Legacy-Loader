package com.legacybridge;
import java.lang.invoke.MethodHandles;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                       
                                                                           
                                                                  
public final class LegacyLettersCompat {
 private static final String MOD_HASH="f7783f113d4b179840bd45d96e57dd525503cf5a66994ca1bcca46f58e805545";
 private static final Map<String,String> BLOCK_HASHES=Map.ofEntries(
  Map.entry("BlockA","ff03574ce1e858c5890d7391cbc2e4e81b673b587adfea4761692ee3760a3088"),
  Map.entry("BlockB","dc40f2ae1dbb064d91e42a52547184cf904f068127a549c60177247302d0d579"),
  Map.entry("BlockC","bbfb402aed12486957f56d09da4c88c4b7056bfee044ffdae8e61a8a742d825d"),
  Map.entry("BlockD","9b9c6cced83b590d7bcd92263b3fe37147a2d1d2f8b8eacf481c8dcec88fba61"),
  Map.entry("BlockE","56226a0f71043528f676d7db2a51226275431083db0a1e7d7e5301360155f311"),
  Map.entry("BlockF","b99083a2f782d692a89806c4d2d86ebf15cf0fe8f1745eff49c003da4f4c3bc9"),
  Map.entry("BlockG","0a6825e6e0fc17290a91040838c77a7c9a90cb6d2597e4a5e49f2c13f860e120"),
  Map.entry("BlockH","aeed684d7601292ff065cd04a68d1c0be276126b23978a7d5fb5205986579473"),
  Map.entry("BlockI","f64171f571aa353ca76592a29461f4d19f07054877edbca354ac23f21e9752d8"),
  Map.entry("BlockJ","9b270d3c6b729f1183cad7aec1564cdcb294cd1f7c56248b281c835f9433506e"),
  Map.entry("BlockK","bb288ed1a604e9efbf41e737880e0ba3744c6b074f29c9582ca0fbdae57610d0"),
  Map.entry("BlockL","157eb98b292c26c0b8597a02b763a170a19230c71b38e53bb32b5e2f990a3564"),
  Map.entry("BlockM","4f49325b9942e5e78edda100642f1ce549d2023013b28a8a9d83072bd3711316"),
  Map.entry("BlockN","2ae6a7b06d401937affcc1e84638e2531e72abb31f65a024eec40355fd0945cc"),
  Map.entry("BlockO","488959b020bd94cd6a19ea0d5a611cd90c8834e85e859ba8078691a265143c95"),
  Map.entry("BlockP","d7b06341a9e417195487b3963755796b844276afbb08e2e4ecd66f3ee3178205"),
  Map.entry("BlockQ","9f4fc63125370be0f990a19555ffdba3bdb85ebef7bc273513f7b44776baefb2"),
  Map.entry("BlockR","8d63efd98201283f94a87ec2dfffb3542805bfa51b3fe1e6a709bdde68915c65"),
  Map.entry("BlockS","0ae5365ee7dc6574891c6f709e2404e82430abe344e14ba16fedf2f32fcbba13"),
  Map.entry("BlockT","c2004ccd8cf61f7a5f83edee5e3e82f9b8c697c1bf85f02b0cfe4e6c302bd5fd"),
  Map.entry("BlockU","a1ce559728c8fdab0ce6500d7448d4dafe4190aecbfee038b97e879b9f5408d8"),
  Map.entry("BlockV","5a7fce2a9ffdeff2ec2eb4dbeb465196d13aed91383852ed860d786bbd6d22b3"),
  Map.entry("BlockW","02a6c94e8263886f54e5f12dc9123b81030e63c8663df9ce68aa4e1a89daa1c7"),
  Map.entry("BlockX","e4696425464eac715df3f36c1b2d8da9b0f9ca32e5fe313d4df05a8b13c388cf"),
  Map.entry("BlockY","33b72c2eef17cd6bc54f9615f02450207856e14fb6938a9805320afea831ea2a"),
  Map.entry("BlockZ","9abc7941c153003fb81556ab9335f59d793c53934d9496cf35e590737e7ce92a"));
 private static final IdentityHashMap<Object,Boolean> blocks=new IdentityHashMap<>();
 private static final IdentityHashMap<LegacyModContainer,Boolean> archives=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String root(LegacyModContainer c){return c.classRoot==null?"":c.classRoot;}
 private static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"letters".equals(c.id))return false;
  if(archives.containsKey(c))return true;
  try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+"mod_Letters.class",MOD_HASH))return false;archives.put(c,true);return true;}catch(Exception e){return false;}
 }
 public static synchronized boolean originalBlock(Object shim){
  if(shim==null||!BLOCK_HASHES.containsKey(shim.getClass().getName()))return false;
  if(blocks.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"letters".equals(p.modId))return false;
  String name=shim.getClass().getName();char l=name.charAt(5);if(p.legacyId!=101+l-'A')return false;
  for(var c:LegacyModManager.loaded())if(original(c)&&c.classLoader==shim.getClass().getClassLoader()){
   try(var zip=new ZipFile(c.jar)){
    if(!hash(zip,root(c)+name+".class",BLOCK_HASHES.get(name)))continue;
    Class<?> mod=Class.forName("mod_Letters",false,c.classLoader);
    if(MethodHandles.publicLookup().findStaticGetter(mod,"Letter"+l,net.minecraft.src.Block.class).invoke()!=shim)continue;
    blocks.put(shim,true);return true;
   }catch(Throwable ignored){}
  }
  return false;
 }
                                                                      
                                                                              
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);
  if(shim==null||value!=10f)return shim;
  String name=shim.getClass().getName();
  if(!BLOCK_HASHES.containsKey(name)||shim.legacyId!=101+name.charAt(5)-'A')return shim;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());
  if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return shim;
  try(var zip=new ZipFile(c.jar)){
   if(!hash(zip,root(c)+name+".class",BLOCK_HASHES.get(name)))return shim;
   synchronized(LegacyLettersCompat.class){blocks.put(shim,true);}
   var nativeBlock=shim.lb$handleBlock();
   if(nativeBlock!=null)nativeBlock.withBlastResistance(value);
  }catch(Exception|LinkageError ignored){}
  return shim;
 }
 public static boolean recipeWildcard(String id,Object input,net.minecraft.core.item.ItemStack stack){
  if(!"letters".equals(id)||!(input instanceof net.minecraft.src.Block b)||stack==null)return false;
  var exact=false;for(var c:LegacyModManager.loaded())if(c.active()&&c.entryClasses.contains("mod_Letters")&&original(c)){exact=true;break;}if(!exact)return false;
                                                                         
                                                        
  return b==net.minecraft.src.Block.stone||b==net.minecraft.src.Block.cobblestone||b==net.minecraft.src.Block.planks
      ||b==net.minecraft.src.Block.stairSingle||b==net.minecraft.src.Block.sand||b==net.minecraft.src.Block.gravel
      ||b==net.minecraft.src.Block.wood||b==net.minecraft.src.Block.netherrack||b==net.minecraft.src.Block.sponge
      ||b==net.minecraft.src.Block.glass||b==net.minecraft.src.Block.sandStone||b==net.minecraft.src.Block.cloth
      ||b==net.minecraft.src.Block.brick||b==net.minecraft.src.Block.tnt||b==net.minecraft.src.Block.bookShelf
      ||b==net.minecraft.src.Block.obsidian||b==net.minecraft.src.Block.chest||b==net.minecraft.src.Block.doorWood
      ||b==net.minecraft.src.Block.ladder||b==net.minecraft.src.Block.signWall||b==net.minecraft.src.Block.lever
      ||b==net.minecraft.src.Block.button||b==net.minecraft.src.Block.snow||b==net.minecraft.src.Block.cactus
      ||b==net.minecraft.src.Block.pumpkin||b==net.minecraft.src.Block.glowStone;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_Letters".equals(r.getClassName()))return b;
  try{if(!MOD_HASH.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
    if(!(ins instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("mod_Letters")||!f.name.equals("LetterA"))continue;
    AbstractInsnNode next=ins.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
    if(!(next instanceof LdcInsnNode l)||!"B Block".equals(l.cst))continue;
    AbstractInsnNode call=next.getNext();while(call!=null&&call.getOpcode()<0)call=call.getNext();
    if(!(call instanceof MethodInsnNode mcall)||!mcall.owner.equals("ModLoader")||!mcall.name.equals("AddName"))continue;
    f.name="LetterB";count++;
   }
   int resistanceCount=0;
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
    if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;
    AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
    if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=10f)continue;
    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyLettersCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;resistanceCount++;
   }
   if(count!=1||resistanceCount!=26)return b;ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Letters] exact-source name fix rejected: "+e);return b;}
 }
}
