package com.legacybridge;
import java.security.MessageDigest;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;
import net.minecraft.src.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.*;
                                                                             
                                                                            
                                                                                  
public final class LegacyCocoaTreesCompat {
 private static final String H="com/legacybridge/LegacyCocoaTreesCompat", B="net/minecraft/src/Block";
 private static final String W="Lnet/minecraft/core/world/World;", P="Lnet/minecraft/core/world/pos/TilePosc;", C="Lnet/minecraft/core/enums/EnumDropCause;", T="Lnet/minecraft/core/block/entity/TileEntity;", U="Lnet/minecraft/core/entity/player/Player;", I="[Lnet/minecraft/core/item/ItemStack;";
 private LegacyCocoaTreesCompat(){}
 public static String match(byte[] bytes){try{String n=new ClassReader(bytes).getClassName(),expected=switch(n){
 case "mod_CocoaTree"->"3ae0a5c106d954d5eb9ec836e742dca025930cde43dbc818b780040d584bb081";
 case "WorldGenCocoaTrees"->"f7da73a33d67a3cbc146e1078329327fdbc53a5941e37377f0c63662492a5a9d";
 case "BlockCocoaWood"->"ec5ee21f5fe25c4f70df94b275fffe44408dfa9fa0f277ea37bca08d2e503478";
 case "BlockCocoaSapling"->"729a91d128ae94564a8bd6972d6b028dd7cc9486ffcd07158a8f1bce2020a570";
 case "BlockCocoaLeaves"->"c99b68c4221dc8212e3e48c15ec4324a1d1d0acbe20d251fff6decc46a8b89c9";
 case "ItemCocoaSapling"->"9972d5e04cf8dfe41c1266b622ea87476a6ecd777419ba7c994851d28e96abc2";
 default->"";};return !expected.isEmpty()&&expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?n:null;}catch(Exception e){return null;}}
 public static boolean forestBiome(net.minecraft.src.BiomeGenBase b){return b!=null&&(b==net.minecraft.src.BiomeGenBase.forest||b==net.minecraft.src.BiomeGenBase.rainforest||b instanceof net.minecraft.src.BiomeGenForest||b instanceof net.minecraft.src.BiomeGenRainforest);}
 public static boolean canPlaceSapling(World w,int id,int x,int y,int z,boolean ignore,int side,net.minecraft.src.Item item){
  try{var sap=(Block)Class.forName("mod_CocoaTree",false,item.getClass().getClassLoader()).getField("CBsapling").get(null);return sap.blockID==id&&sap.canPlaceBlockOnSide(w,x,y,z,side)&&com.legacybridge.bridge.LegacyEngineBridge.canBlockBePlacedAt(w,id,x,y,z,ignore);}
  catch(ReflectiveOperationException|LinkageError failure){return false;}
 }
 public static void markLeaf(Block b){if(b.handle()!=null)b.handle().withTags(net.minecraft.core.block.tag.BlockTags.MINEABLE_BY_SHEARS);}
 private static ItemStack one(Block b,int id,int meta){
  if(id==351)return new ItemStack(Items.DYE,1,meta);
  try{var item=(net.minecraft.src.Item)Class.forName("mod_CocoaTree",false,b.getClass().getClassLoader()).getField("CISapling").get(null);if(id==item.shiftedIndex)return new ItemStack(item.toCore(),1,meta);}catch(ReflectiveOperationException|LinkageError ignored){}
  return null;
 }
 private static void sourceDrop(Block b,World w,int x,int y,int z,int meta,float chance,boolean spawn,List<ItemStack> out){
  if(w.isClientSide&&spawn)return;int n=b.quantityDropped(w.rand);
  for(int i=0;i<n;i++){if(w.rand.nextFloat()>chance)continue;int id=b.idDropped(meta,w.rand);if(id<=0)continue;ItemStack st=one(b,id,b.damageDropped(meta));if(st==null)continue;emit(w,x,y,z,st,spawn,out);}
 }
 private static void emit(World w,int x,int y,int z,ItemStack st,boolean spawn,List<ItemStack> out){
  double dx=(double)(w.rand.nextFloat()*.7f)+(double)(1f-.7f)*.5,dy=(double)(w.rand.nextFloat()*.7f)+(double)(1f-.7f)*.5,dz=(double)(w.rand.nextFloat()*.7f)+(double)(1f-.7f)*.5;
  if(spawn){var e=new EntityItem(w,x+dx,y+dy,z+dz,st);e.pickupDelay=10;w.entityJoinedWorld(e);}else out.add(st);
 }
 public static ItemStack[] breakResult(Block b,World w,EnumDropCause cause,TilePosc p,int meta,TileEntity t){
  if(cause==EnumDropCause.PICK_BLOCK)return new ItemStack[]{b.handle().getDefaultStack()};
  if(cause==EnumDropCause.SILK_TOUCH)return new ItemStack[]{new ItemStack(b.handle(),1,meta&3)};
  var out=new ArrayList<ItemStack>();sourceDrop(b,w,p.x(),p.y(),p.z(),meta,1,false,out);return out.toArray(ItemStack[]::new);
 }
 public static void nativeDrop(Block b,World w,EnumDropCause cause,TilePosc p,int meta,TileEntity t,Player player){
  if(w.isClientSide)return;if(cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH){emit(w,p.x(),p.y(),p.z(),new ItemStack(b.handle(),1,cause==EnumDropCause.SILK_TOUCH?meta&3:0),true,null);return;}
  sourceDrop(b,w,p.x(),p.y(),p.z(),meta,1,true,null);
 }
 public static void directDrop(Block b,World w,int x,int y,int z,int meta,float chance){sourceDrop(b,w,x,y,z,meta,chance,true,null);}
 private static boolean forward(ClassNode c,String name,String desc,String target){for(var m:c.methods)if(m.name.equals(name)&&m.desc.equals(desc))return false;
  MethodNode m=new MethodNode(ACC_PUBLIC,name,desc,null,null);m.instructions.add(new VarInsnNode(ALOAD,0));int pos=1;for(var t:Type.getArgumentTypes(desc)){m.instructions.add(new VarInsnNode(t.getOpcode(ILOAD),pos));pos+=t.getSize();}
  m.instructions.add(new MethodInsnNode(INVOKESTATIC,H,target,"(L"+B+";"+desc.substring(1),false));m.instructions.add(new InsnNode(Type.getReturnType(desc).getOpcode(IRETURN)));c.methods.add(m);return true;}
 public static byte[] mapped(byte[] bytes,String original){if(original==null)return bytes;ClassReader r=new ClassReader(bytes);ClassNode c=new ClassNode();r.accept(c,0);if(!original.equals(c.name))return bytes;
  if(original.equals("WorldGenCocoaTrees")){int count=0;for(var m:c.methods)if(m.name.equals("generate")&&m.desc.equals("("+W+"Ljava/util/Random;III)Z"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode t&&t.getOpcode()==SIPUSH&&t.operand==128){InsnList l=new InsnList();l.add(new VarInsnNode(ALOAD,1));l.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(t,l);m.instructions.remove(t);count++;}if(count!=3)return bytes;
  }else if(original.equals("mod_CocoaTree")){int count=0;for(var m:c.methods)if(m.name.equals("GenerateSurface"))for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==INSTANCEOF&&(t.desc.equals("net/minecraft/src/BiomeGenForest")||t.desc.equals("net/minecraft/src/BiomeGenRainforest"))){m.instructions.set(t,new MethodInsnNode(INVOKESTATIC,H,"forestBiome","(Lnet/minecraft/src/BiomeGenBase;)Z",false));count++;}if(count!=2)return bytes;
  }else if(original.equals("ItemCocoaSapling")){int count=0;for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("canBlockBePlacedAt")&&call.desc.equals("(IIIIZI)Z")){m.instructions.insertBefore(call,new VarInsnNode(ALOAD,0));call.setOpcode(INVOKESTATIC);call.owner=H;call.name="canPlaceSapling";call.desc="("+W+"IIIIZILnet/minecraft/src/Item;)Z";call.itf=false;count++;}if(count!=1)return bytes;
  }else if(original.equals("BlockCocoaLeaves")){int count=0;for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(II)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.name.equals("<init>")&&call.owner.equals(B)){InsnList l=new InsnList();l.add(new VarInsnNode(ALOAD,0));l.add(new MethodInsnNode(INVOKESTATIC,H,"markLeaf","(L"+B+";)V",false));m.instructions.insert(call,l);count++;}if(count!=1)return bytes;
   if(!forward(c,"getBreakResult","("+W+C+P+"I"+T+")"+I,"breakResult")||!forward(c,"dropWithCause","("+W+C+P+"I"+T+U+")V","nativeDrop")||!forward(c,"dropBlockAsItemWithChance","("+W+"IIIIF)V","directDrop"))return bytes;
  }else if(original.equals("BlockCocoaWood")||original.equals("BlockCocoaSapling")){for(var m:c.methods)if(m.name.equals("damageDropped")&&m.desc.equals("(I)I"))return bytes;MethodNode m=new MethodNode(ACC_PUBLIC,"damageDropped","(I)I",null,null);m.instructions.add(new InsnNode(ICONST_0));m.instructions.add(new InsnNode(IRETURN));c.methods.add(m);
  }else return bytes;
  ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[CocoaTrees] exact original native compatibility "+original);return out.toByteArray();
 }
}
