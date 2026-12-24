package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.lang.ref.WeakReference;
import java.security.MessageDigest;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.container.ContainerCompound;

                                                                      
                                                                                 
                                                                                  
public final class LegacySavePointChestCompat {
 private static final String ORIGINAL="c6f81b971596f35944949d401f6ce8d809c47b9f2ff862a978be0bb3fbf5dc9a";
 private static final String OWNER="com/legacybridge/LegacySavePointChestCompat";
 private static final String WORLD="Lnet/minecraft/core/world/World;";
 private static final String PLAYER="Lnet/minecraft/core/entity/player/Player;";
 private static final String SHIM="Lnet/minecraft/src/Block;";
 private static final Map<World,Map<Object,Selection>> selected=new WeakHashMap<>();
 private record Half(TilePos pos,WeakReference<TileEntityChest> ref){}
 private record Selection(Block<?> block,List<Half> halves){}
 private static final int[][] NEIGHBORS={{-1,0},{1,0},{0,-1},{0,1}};
 private LegacySavePointChestCompat(){}
 public static byte[] remapOriginal(byte[] src){
  ClassReader r=new ClassReader(src);if(!"SavePointChest".equals(r.getClassName()))return src;
  try{if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(src))))return src;}catch(Exception e){return src;}
  ClassNode c=new ClassNode();r.accept(c,0);
  MethodNode activate=null,remove=null;
  for(MethodNode m:c.methods){if(m.name.equals("a")&&m.desc.equals("(Lfd;IIILgs;)Z"))activate=m;
   if(m.name.equals("b")&&m.desc.equals("(Lfd;III)V"))remove=m;}
  if(activate==null||remove==null)return src;
  reset(activate);for(int i=0;i<6;i++)activate.instructions.add(new VarInsnNode(i==0||i==1||i==5?Opcodes.ALOAD:Opcodes.ILOAD,i));
  activate.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"activate","("+SHIM+WORLD+"III"+PLAYER+")Z",false));
  activate.instructions.add(new InsnNode(Opcodes.IRETURN));activate.maxLocals=6;activate.maxStack=6;
  reset(remove);for(int i=0;i<5;i++)remove.instructions.add(new VarInsnNode(i<=1?Opcodes.ALOAD:Opcodes.ILOAD,i));
  remove.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"removed","("+SHIM+WORLD+"III)V",false));
  for(int i=0;i<5;i++)remove.instructions.add(new VarInsnNode(i<=1?Opcodes.ALOAD:Opcodes.ILOAD,i));
  remove.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"rw","b","(Lfd;III)V",false));remove.instructions.add(new InsnNode(Opcodes.RETURN));remove.maxLocals=5;remove.maxStack=5;
  ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);Logger.info("[savepointchest] exact 1.0.0 native opening, selection and safe removal");return cw.toByteArray();
 }
 private static void reset(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;}
 private static Object playerKey(Player p){return p.uuid!=null?p.uuid:p.username!=null?p.username:p;}
 private static TilePos at(TilePos p,int dx,int dy,int dz){return new TilePos(p.x()+dx,p.y()+dy,p.z()+dz);}
 private static boolean blocked(World w,TilePos p){return w.isBlockNormalCube(at(p,0,1,0));}
 private static boolean loaded(World w,TilePos p){return w.isChunkLoaded(Math.floorDiv(p.x(),16),Math.floorDiv(p.z(),16));}
 private static TileEntityChest tile(World w,TilePos p){return w.getTileEntity(p) instanceof TileEntityChest c?c:null;}
 public static boolean activate(net.minecraft.src.Block shim,World w,int x,int y,int z,Player p){
  if(w==null||p==null)return false;if(w.isClientSide)return true;
  TilePos pos=new TilePos(x,y,z);Block<?> b=shim.handle();
  if(w.getBlockType(pos)!=b)return false;
  TileEntityChest center=tile(w,pos);if(center==null)return false;
  if(blocked(w,pos))return true;
  List<Half> halves=new ArrayList<>();halves.add(new Half(pos,new WeakReference<>(center)));
  for(int i=0;i<NEIGHBORS.length;i++){int[] d=NEIGHBORS[i];TilePos other=at(pos,d[0],0,d[1]);if(w.getBlockType(other)!=b)continue;
   if(blocked(w,other))return true;TileEntityChest t=tile(w,other);if(t==null)return false;
                                                                                           
   halves.add(i%2==0?0:halves.size(),new Half(other,new WeakReference<>(t)));
  }
  if(halves.size()>2)return false;
  Container[] cs=halves.stream().map(h->(Container)h.ref.get()).toArray(Container[]::new);
  Container menu=cs.length==1?cs[0]:new ContainerCompound("Save Point Chest",cs);
  if(!menu.stillValid(p))return false;
  selected.computeIfAbsent(w,k->new HashMap<>()).put(playerKey(p),new Selection(b,List.copyOf(halves)));
  p.displayContainerScreen(menu);return true;
 }
 public static void beforeDrop(Player p){
  if(p==null||p.world==null||p.world.isClientSide)return;
  World w=p.world;Map<Object,Selection> m=selected.get(w);if(m==null)return;
  Object key=playerKey(p);Selection s=m.get(key);if(s==null)return;
  List<TileEntityChest> tiles=new ArrayList<>();
  for(Half h:s.halves){if(!loaded(w,h.pos)||w.getBlockType(h.pos)!=s.block){m.remove(key);return;}
   TileEntityChest t=tile(w,h.pos);if(t==null||t!=h.ref.get()){m.remove(key);return;}tiles.add(t);}
  Container dest=tiles.size()==1?tiles.get(0):new ContainerCompound("Save Point Chest",tiles.toArray(Container[]::new));
                                                                              
                                                                               
  for(ItemStack[] inv:new ItemStack[][]{p.inventory.mainInventory,p.inventory.armorInventory})for(int i=0;i<inv.length;i++){
   ItemStack source=inv[i];if(source==null||source.stackSize<=0)continue;
   for(int j=0;j<dest.getContainerSize()&&source.stackSize>0;j++){ItemStack target=dest.getItem(j);
    if(target==null||target==source||!target.canStackWith(source))continue;
    int n=Math.min(source.stackSize,Math.min(target.getMaxStackSize(),dest.getMaxStackSize())-target.stackSize);if(n<=0)continue;
    target.stackSize+=n;source.stackSize-=n;
   }
   for(int j=0;j<dest.getContainerSize()&&source.stackSize>0;j++){if(dest.getItem(j)!=null)continue;
    int n=Math.min(source.stackSize,Math.min(source.getMaxStackSize(),dest.getMaxStackSize()));if(n<=0)continue;
    ItemStack copy=source.copy();copy.stackSize=n;dest.setItem(j,copy);source.stackSize-=n;
   }
   if(source.stackSize<=0)inv[i]=null;
  }
  dest.setChanged();
 }
 public static void removed(net.minecraft.src.Block shim,World w,int x,int y,int z){
  if(w==null||w.isClientSide)return;
  TilePos pos=new TilePos(x,y,z);Map<Object,Selection> m=selected.get(w);if(m!=null)m.entrySet().removeIf(e->e.getValue().halves.stream().anyMatch(h->h.pos.equals(pos)));
  TileEntityChest t=tile(w,pos);if(t==null)return;
                                                                         
                                                                            
  for(int i=0;i<t.getContainerSize();i++){ItemStack stack=t.getItem(i);if(stack==null||stack.stackSize<=0)continue;
   w.dropItem(x,y,z,stack.copy());t.setItem(i,null);
  }
  t.setChanged();
 }
}
