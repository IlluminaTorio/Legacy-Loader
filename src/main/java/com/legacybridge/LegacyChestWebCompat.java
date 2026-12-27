package com.legacybridge;
import java.io.*;import java.nio.file.*;import java.security.MessageDigest;import java.util.*;import java.lang.ref.WeakReference;
import com.mojang.nbt.NbtIo;import com.mojang.nbt.tags.*;
import net.minecraft.core.world.World;import net.minecraft.core.world.pos.TilePos;import net.minecraft.core.world.Dimension;import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;import net.minecraft.src.TileEntity;import net.minecraft.src.Container;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;




public final class LegacyChestWebCompat {
 private static final String SELF="com/legacybridge/LegacyChestWebCompat",W="Lnet/minecraft/core/world/World;",P="Lnet/minecraft/core/entity/player/Player;",S="Lnet/minecraft/src/ItemStack;",T="Lnet/minecraft/src/TileEntity;";
 private static final String EXT="llNativeStack",FILE="ChestWeb.dat";
 private static final Map<String,String> EXACT=Map.of(
 "bChestWeb","85e9a5ae22376b2f1980e7774abeb31c399ee3930fcf47686a9fe350f188fab6",
 "guiChestWeb","1724eaee0f2fffacaa4da32716d8ce221f4312a6fea84c23ae2ba555961d6a69",
 "guiServerChestWeb","d214db18da66632343fb63d65f9f362006383b7cba0288406777492d5f741219",
 "mod_ChestWeb","d199e7a69ae0eecf8da0e47bb351067dc5c4e3e03cb78cf9c774f6bf0c27bcb7",
 "teChestWeb","a232d5b80a8122af0cae6a0a8c15212bd6f4106812d2278b6c736f66fa0e4eb3");
 private static final Map<Class<?>,Boolean> VERIFIED=new WeakHashMap<>();
 private static synchronized boolean original(Object o){if(o==null||!EXACT.containsKey(o.getClass().getName()))return false;return VERIFIED.computeIfAbsent(o.getClass(),c->{try{var owner=BridgeRuntime.ownerOfClass(c.getName());if(owner==null)return false;try(var zip=new java.util.zip.ZipFile(owner.jar);var in=zip.getInputStream(zip.getEntry(owner.classRoot+c.getName()+".class"))){return EXACT.get(c.getName()).equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}catch(Exception e){return false;}});}
 public static boolean block(Object o){return o!=null&&"bChestWeb".equals(o.getClass().getName())&&original(o);}
 public static String match(byte[] bytes){try{String n=new ClassReader(bytes).getClassName(),h=EXACT.get(n);return h!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?n:null;}catch(Exception e){return null;}}
 private static void replace(MethodNode m,String helper,String desc,boolean self){
  m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
  int local=(m.access&Opcodes.ACC_STATIC)!=0?0:1;if(self)m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));for(Type t:Type.getArgumentTypes(m.desc)){m.instructions.add(new VarInsnNode(t.getOpcode(Opcodes.ILOAD),local));local+=t.getSize();}
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,desc,false));m.instructions.add(new InsnNode(Type.getReturnType(m.desc).getOpcode(Opcodes.IRETURN)));
 }
 public static byte[] remapMapped(byte[] bytes,String n){
  try{ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);int count=0;
   for(MethodNode m:new ArrayList<>(c.methods)){
    if(n.equals("teChestWeb")){
     if(m.name.equals("getStackInSlot")&&m.desc.equals("(I)"+S)){replace(m,"get","("+T+"I)"+S,true);count++;}
     else if(m.name.equals("setInventorySlotContents")&&m.desc.equals("(I"+S+")V")){replace(m,"set","("+T+"I"+S+")V",true);count++;}
     else if(m.name.equals("decrStackSize")&&m.desc.equals("(II)"+S)){replace(m,"take","("+T+"II)"+S,true);count++;}
     else if(Set.of("tick","update","webGet","webSet").contains(m.name)&&m.desc.equals("()V")){replace(m,"touch","("+T+")V",true);count++;}
     else if(m.name.equals("onInventoryChanged")&&m.desc.equals("()V")){replace(m,"changed","("+T+")V",true);count++;}
     else if(m.name.equals("canInteractWith")&&m.desc.equals("("+P+")Z")){replace(m,"usable","("+T+P+")Z",true);count++;}
    }else if(n.equals("mod_ChestWeb")){
     if(Set.of("saveNBT","loadNBT").contains(m.name)&&m.desc.equals("("+W+")V")){replace(m,m.name.equals("saveNBT")?"saveWorld":"loadWorld",m.desc,false);count++;}
     else if(m.name.equals("GetWorldSaveLocation")&&m.desc.equals("("+W+")Ljava/io/File;")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","worldDirectory",m.desc,false));m.instructions.add(new InsnNode(Opcodes.ARETURN));count++;}



     else if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;}
    }else if(n.equals("bChestWeb")&&m.name.equals("blockActivated")&&m.desc.equals("("+W+"III"+P+")Z")){replace(m,"open",m.desc,false);count++;}
   }
   if(n.equals("teChestWeb")){
    var m=new MethodNode(Opcodes.ACC_PUBLIC,"writeAdditionalData","(Lcom/mojang/nbt/tags/CompoundTag;)V",null,null);m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"flushTile","("+T+")V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));c.methods.add(m);count++;
   }
   if(n.equals("guiServerChestWeb")){
    String d="(IIZ"+P+")"+S;
    var b=new MethodNode(Opcodes.ACC_PUBLIC,"ll$webBaseClick",d,null,null);b.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));b.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));b.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));b.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));b.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));b.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,c.superName,"slotClick",d,false));b.instructions.add(new InsnNode(Opcodes.ARETURN));c.methods.add(b);
    var m=new MethodNode(Opcodes.ACC_PUBLIC,"slotClick",d,null,null);m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"click","(Lnet/minecraft/src/Container;IIZ"+P+")"+S,false));m.instructions.add(new InsnNode(Opcodes.ARETURN));c.methods.add(m);count++;
   }
   if(n.equals("guiChestWeb")){var m=new MethodNode(Opcodes.ACC_PUBLIC,"onGuiClosed","()V",null,null);m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"close","(Ljava/lang/Object;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));c.methods.add(m);count++;}
   int expected=n.equals("teChestWeb")?10:n.equals("mod_ChestWeb")?4:1;
   if(count!=expected){Logger.warn("[ChestWeb] exact hook sites rejected "+n+" "+count);return bytes;}
   ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[ChestWeb] exact mapped hooks failed "+e);return bytes;}
 }
 private record State(Path path,CompoundTag template,ItemStack[] items,Map<Dimension,WeakReference<World>> dimensions){}
 private static final Map<Path,State> PATHS=new HashMap<>();
 private static final Map<World,State> WORLDS=new WeakHashMap<>();
 private static final Map<World,String> FAILURES=new WeakHashMap<>();
 private static boolean auth(World w){return w!=null&&!w.isClientSide;}
 private static boolean tileValid(TileEntity t){return t!=null&&"teChestWeb".equals(t.getClass().getName())&&auth(t.worldObj)&&!LegacyWorldLifecycle.isClosed(t.worldObj)&&t.tilePos!=null&&t.worldObj.getTileEntity(t.tilePos)==t;}
 private static boolean valid(ItemStack stack){if(stack==null)return false;var s=stack.toCore();return s!=null&&s.getItem()!=null&&s.stackSize>0&&s.stackSize<=Math.min(64,s.getMaxStackSize());}
 private static boolean oldSafe(ItemStack stack){try{if(!valid(stack))return false;var a=stack.toCore();var b=new ItemStack(stack.itemID,stack.stackSize,stack.getItemDamage()).toCore();return b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&a.stackSize==b.stackSize&&a.getData().getValues().isEmpty();}catch(RuntimeException e){return false;}}
 private static State state(World w)throws Exception{
  if(!auth(w)||LegacyWorldLifecycle.isClosed(w))throw new IOException("not live local authoritative world");
  var existing=WORLDS.get(w);if(existing!=null){if(PATHS.get(existing.path)!=existing)throw new IOException("retired world generation");return existing;}
  File dir=LegacyBackpackCompat.worldDirectory(w);if(dir==null)throw new IOException("no persistent world directory");
  Path path=dir.toPath().toRealPath().resolve(FILE);if(Files.isSymbolicLink(path))throw new IOException("symbolic link refused");
  var previous=PATHS.get(path);if(previous!=null){
   var ref=previous.dimensions.get(w.dimension);var old=ref==null?null:ref.get();
   if(!previous.dimensions.isEmpty()&&(ref==null||old==w)){previous.dimensions.put(w.dimension,new WeakReference<>(w));WORLDS.put(w,previous);return previous;}


   save(previous);
  }
  CompoundTag template=new CompoundTag();var items=new ItemStack[27];
  if(Files.exists(path)){
   try(var input=Files.newInputStream(path)){var root=NbtIo.readCompressed(input);if(root==null||!(root.getTagOrDefault("Items",null) instanceof ListTag list))throw new IOException("invalid original ChestWeb file");
    if(list.tagCount()>27)throw new IOException("too many original slots");template=root.clone();Set<Integer> seen=new HashSet<>();
    for(int i=0;i<list.tagCount();i++){if(!(list.tagAt(i) instanceof CompoundTag row))throw new IOException("invalid original row");if(!(row.getTagOrDefault("Slot",null) instanceof ByteTag)||!(row.getTagOrDefault("id",null) instanceof ShortTag)||!(row.getTagOrDefault("Damage",null) instanceof ShortTag)||!(row.getTagOrDefault("Count",null) instanceof ByteTag||row.getTagOrDefault("Count",null) instanceof ShortTag))throw new IOException("invalid original row types");
     int slot=row.getByte("Slot")&255,count=row.getTagOrDefault("Count",null) instanceof ByteTag?row.getByte("Count"):row.getShort("Count");if(slot>=27||!seen.add(slot)||count<1||count>64)throw new IOException("invalid original slot/count");
     ItemStack stack;if(row.containsKey(EXT)){if(!(row.getTagOrDefault(EXT,null) instanceof CompoundTag n))throw new IOException("invalid native extension");var item=net.minecraft.core.item.ItemStack.readItemStackFromNbt(n);stack=ItemStack.of(item);if(!valid(stack)||stack.stackSize!=count)throw new IOException("invalid native item");}
     else{stack=new ItemStack(row.getShort("id"),count,row.getShort("Damage"));if(!oldSafe(stack))throw new IOException("unavailable original item");}
     items[slot]=stack;
    }
   }
  }
  var dims=new HashMap<Dimension,WeakReference<World>>();dims.put(w.dimension,new WeakReference<>(w));var result=new State(path,template,items,dims);PATHS.put(path,result);WORLDS.put(w,result);return result;
 }
 private static void save(State state)throws Exception{
  if(PATHS.get(state.path)!=state)return;
  var root=state.template.clone();var list=new ListTag();
  for(int i=0;i<27;i++){var stack=state.items[i];if(stack==null)continue;if(!valid(stack))throw new IOException("invalid live item; previous file retained");
   var row=new CompoundTag();row.putByte("Slot",(byte)i);stack.writeToNBT(row);row.putByte("Count",(byte)stack.stackSize);
   if(!oldSafe(stack))row.putCompound(EXT,stack.toCore().writeToNBT(new CompoundTag()));list.addTag(row);
  }
  root.putList("Items",list);Path tmp=Files.createTempFile(state.path.getParent(),"ChestWeb-",".tmp");
  try{try(OutputStream out=Files.newOutputStream(tmp)){NbtIo.writeCompressed(root,out);}Files.move(tmp,state.path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
 }
 public static synchronized void releaseWorld(World world){
  var state=WORLDS.remove(world);FAILURES.remove(world);
  if(state==null||PATHS.get(state.path)!=state)return;
  var ref=state.dimensions.get(world.dimension);
  if(ref==null||ref.get()!=world)return;
  state.dimensions.remove(world.dimension);
  state.dimensions.values().removeIf(r->r.get()==null);
  if(!state.dimensions.isEmpty())return;
  try{save(state);PATHS.remove(state.path,state);}
  catch(Exception e){Logger.warn("[ChestWeb] world close retained unsaved data: "+e);}
 }
 private static State bound(TileEntity tile){if(!tileValid(tile))return null;try{var value=state(tile.worldObj);FAILURES.remove(tile.worldObj);return value;}catch(Exception e){String msg=e.toString();if(!Objects.equals(FAILURES.put(tile.worldObj,msg),msg))Logger.warn("[ChestWeb] native shared data refused; original file retained: "+e);return null;}}
 public static synchronized ItemStack get(TileEntity t,int slot){var state=bound(t);return state==null||slot<0||slot>=27?null:state.items[slot];}
 public static synchronized void set(TileEntity t,int slot,ItemStack item){var state=bound(t);if(state==null||slot<0||slot>=27||item!=null&&!valid(item))return;state.items[slot]=item;changed(t);}
 public static synchronized ItemStack take(TileEntity t,int slot,int amount){var state=bound(t);if(state==null||slot<0||slot>=27||amount<=0)return null;var item=state.items[slot];if(item==null)return null;
  if(item.stackSize<=amount){state.items[slot]=null;changed(t);return item;}var copy=item.splitStack(amount);changed(t);return copy;
 }
 public static synchronized void touch(TileEntity t){bound(t);}
 public static synchronized void changed(TileEntity t){var s=bound(t);if(s==null)return;t.setChanged();try{save(s);}catch(Exception e){Logger.warn("[ChestWeb] live data retained, save failed: "+e);}}
 public static synchronized void flushTile(TileEntity t){if(t==null||!auth(t.worldObj)||LegacyWorldLifecycle.isClosed(t.worldObj))return;var s=WORLDS.get(t.worldObj);if(s!=null)try{save(s);}catch(Exception e){Logger.warn("[ChestWeb] flush retained: "+e);}}
 public static synchronized void loadWorld(World w){if(!auth(w)||LegacyWorldLifecycle.isClosed(w))return;try{state(w);}catch(Exception e){Logger.warn("[ChestWeb] original file retained: "+e);}}
 public static synchronized void saveWorld(World w){if(!auth(w)||LegacyWorldLifecycle.isClosed(w))return;try{save(state(w));}catch(Exception e){Logger.warn("[ChestWeb] save retained: "+e);}}
 public static synchronized boolean usable(TileEntity t,Player p){return p!=null&&t!=null&&p.world==t.worldObj&&bound(t)!=null&&p.distanceToSqr(t.tilePos.x()+.5,t.tilePos.y()+.5,t.tilePos.z()+.5)<=64;}
 public static boolean open(World w,int x,int y,int z,Player p){if(!auth(w)||p==null||p.world!=w||net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT||LegacyClientHooks.currentPlayer()!=p)return false;
  try{if(!(w.getTileEntity(new TilePos(x,y,z)) instanceof TileEntity t)||!tileValid(t)||bound(t)==null)return false;
   var cls=Class.forName("guiChestWeb",true,LegacyClassLoader.sharedOrNull());var gui=(net.minecraft.src.GuiScreen)cls.getConstructor(t.getClass(),net.minecraft.src.IInventory.class).newInstance(t,net.minecraft.src.InventoryPlayer.viewOf(p));LegacyGuiBridge.openGui(p,t,gui);return true;
  }catch(Throwable failure){Logger.warn("[ChestWeb] local open refused "+failure);return false;}
 }
 private static TileEntity menuTile(Container menu)throws Exception{var f=menu.getClass().getDeclaredField("chestWeb");f.setAccessible(true);return (TileEntity)f.get(menu);}
 private static boolean conflict(ItemStack a,ItemStack b){if(a==null||b==null||!a.isItemEqual(b))return false;var x=a.toCore();var y=b.toCore();return x==null||y==null||x.getItem()!=y.getItem()||!Objects.equals(x.getData(),y.getData());}
 private static void returnCursor(net.minecraft.src.InventoryPlayer view){if(view==null||view.core()==null||view.getCarried()==null)return;var actual=view.getCarried().toCore();if(actual==null)return;var inv=view.core();try{inv.insertItem(actual,false);}finally{view.setCarried(actual.stackSize>0?ItemStack.of(actual):null);}if(actual.stackSize<=0)return;var p=inv.player;if(!auth(p.world))return;var drop=new net.minecraft.core.entity.EntityItem(p.world,p.x,p.y+.5,p.z,actual.copy());if(p.world.entityJoinedWorld(drop))view.setCarried(null);}
 public static synchronized ItemStack click(Container menu,int slot,int button,boolean shift,Player p){try{var tile=menuTile(menu);if(!usable(tile,p))return null;var view=menu.containerPlayerView();if(view==null)view=net.minecraft.src.InventoryPlayer.viewOf(p);var target=menu.getSlot(slot);var carried=view==null?null:view.getCarried();
  if(shift&&target!=null&&target.getStack()!=null){for(var other:menu.slots)if(conflict(target.getStack(),other.getStack()))return null;}
  else if((button==0||button==1)&&target!=null&&conflict(carried,target.getStack()))return null;
  if(target==null&&carried!=null){returnCursor(view);return null;}
  var result=(ItemStack)menu.getClass().getMethod("ll$webBaseClick",int.class,int.class,boolean.class,Player.class).invoke(menu,slot,button,shift,p);changed(tile);return result;
 }catch(Throwable e){Logger.warn("[ChestWeb] menu click refused "+e);return null;}}
 public static synchronized void close(Object gui){try{var menu=(Container)gui.getClass().getField("inventorySlots").get(gui);if(menu==null)return;returnCursor(menu.containerPlayerView());flushTile(menuTile(menu));}catch(Exception e){Logger.warn("[ChestWeb] menu close retained "+e);}}
}
