package com.legacybridge;

import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.*;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                              
                                                                        
                                                                           
                                                             
public final class LegacyMagicChestQuantumCompat {
 private static final String SELF="com/legacybridge/LegacyMagicChestQuantumCompat";
 private static final String CHEST="EasyChest_TileEntityEasyChest";
 private static final String STACK="net/minecraft/src/ItemStack";
 private static final String QUANTUM="EasyChest_ItemQuantumSoftware";
 private static final Map<World,State> WORLDS=new WeakHashMap<>();
 private static final Map<Path,State> PATHS=new HashMap<>();
 private static final Map<TileEntity,Binding> BINDINGS=new WeakHashMap<>();
 private static final int COUNT=5;
 private static final String FILE="QuantumSoftwareData.dat",NATIVE="llNativeStack";
 private record State(Path path,Object[] channels,CompoundTag template){}
 private record Binding(State state,ItemStack[] personal){}
 private static boolean valid(TileEntity te){
  return te!=null&&te.getClass().getName().equals(CHEST)&&te.worldObj!=null&&te.tilePos!=null&&!te.worldObj.isClientSide&&te.worldObj.dimension==Dimension.OVERWORLD&&te.worldObj.getTileEntity(te.tilePos)==te;
 }
 private static Field field(Object o,String name)throws ReflectiveOperationException{
  for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{var f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
  throw new NoSuchFieldException(name);
 }
 private static ItemStack[] contents(TileEntity te)throws ReflectiveOperationException{return (ItemStack[])te.getClass().getMethod("getChestContents").invoke(te);}
 private static void setContents(TileEntity te,ItemStack[] stacks)throws ReflectiveOperationException{te.getClass().getMethod("setChestContents",ItemStack[].class).invoke(te,(Object)stacks);}
 private static ItemStack[] half(Object channel,int slot)throws ReflectiveOperationException{return (ItemStack[])field(channel,slot<27?"sharedInventoryContentsLeft":"sharedInventoryContentsRight").get(channel);}
 private static boolean safe(ItemStack stack){
  if(stack==null)return true;
  try{
   var nativeStack=stack.toCore();
   if(nativeStack==null||nativeStack.getItem()==null||stack.stackSize<=0||stack.stackSize>Byte.MAX_VALUE||stack.itemID<0||stack.itemID>Short.MAX_VALUE||stack.getItemDamage()<0||stack.getItemDamage()>Short.MAX_VALUE)return false;
   if(nativeStack.getData()!=null&&!nativeStack.getData().getValues().isEmpty())return false;
   var reconstructed=new ItemStack(stack.itemID,stack.stackSize,stack.getItemDamage()).toCore();
   return reconstructed!=null&&reconstructed.getItem()==nativeStack.getItem()&&reconstructed.getMetadata()==nativeStack.getMetadata()&&reconstructed.stackSize==nativeStack.stackSize;
  }catch(RuntimeException|LinkageError e){return false;}
 }
 private static boolean safeAll(ItemStack[] stacks){if(stacks==null)return false;for(var stack:stacks)if(!safe(stack))return false;return true;}
 private static Path directory(World w)throws IOException{
  File directory=LegacyBackpackCompat.worldDirectory(w);
  if(directory==null)throw new IOException("native persistent world directory unavailable");
  Path p=directory.toPath().toRealPath();if(!Files.isDirectory(p))throw new IOException("invalid native world directory");return p;
 }
 private static State state(Object software,TileEntity te)throws Exception{
  var existing=WORLDS.get(te.worldObj);if(existing!=null){if(PATHS.get(existing.path)!=existing)throw new IOException("retired native world generation");return existing;}
  Path file=directory(te.worldObj).resolve(FILE);
  if(Files.isSymbolicLink(file))throw new IOException("unexpected symbolic link in world file");
                                                                           
                                                                         
                                                                            
  var previous=PATHS.get(file);if(previous!=null)save(previous);
  CompoundTag template=new CompoundTag();
  Class<?> channelClass=Class.forName("EasyChest_QuantumChannel",true,software.getClass().getClassLoader());
  Object[] channels=(Object[])Array.newInstance(channelClass,COUNT);
  for(int i=0;i<COUNT;i++)channels[i]=channelClass.getConstructor(int.class).newInstance(i);
  if(Files.exists(file)){
   try(InputStream in=Files.newInputStream(file)){
    CompoundTag root=NbtIo.readCompressed(in);if(root==null||!root.containsKey("Channels"))throw new IOException("invalid original channel file");template=root.clone();
    if(!(root.getTagOrDefault("Channels",null) instanceof ListTag list)||list.tagCount()>COUNT)throw new IOException("invalid original channel list/count");
    for(int i=0;i<list.tagCount();i++){
     if(!(list.tagAt(i) instanceof ListTag entries))throw new IOException("invalid channel list");
     Set<Integer> seen=new HashSet<>();
     for(int j=0;j<entries.tagCount();j++){
      if(!(entries.tagAt(j) instanceof CompoundTag e))throw new IOException("invalid channel item");
      if(!(e.getTagOrDefault("slot",null) instanceof ByteTag)||!(e.getTagOrDefault("id",null) instanceof ShortTag)||!(e.getTagOrDefault("Damage",null) instanceof ShortTag)||
         !(e.getTagOrDefault("Count",null) instanceof ByteTag||e.getTagOrDefault("Count",null) instanceof ShortTag)||
         e.containsKey(NATIVE)&&!(e.getTagOrDefault(NATIVE,null) instanceof CompoundTag))throw new IOException("invalid channel item fields");
      int slot=e.getByte("slot")&255;if(slot>=54||!seen.add(slot))throw new IOException("invalid channel slot");
                                                                          
                                                                            
                                                                          
      if(e.getTagOrDefault("Count",null) instanceof ByteTag){int count=e.getByte("Count");if(count<=0&&!e.containsKey(NATIVE))throw new IOException("invalid original byte count");e.putShort("Count",(short)count);}
     }
     channelClass.getMethod("read",ListTag.class).invoke(channels[i],entries);
     for(int j=0;j<entries.tagCount();j++){
      CompoundTag e=(CompoundTag)entries.tagAt(j);int slot=e.getByte("slot")&255;var a=half(channels[i],slot);
      if(e.containsKey(NATIVE)){
       var core=net.minecraft.core.item.ItemStack.readItemStackFromNbt(e.getCompound(NATIVE));
       if(core==null||core.getItem()==null||core.stackSize<=0)throw new IOException("unavailable extended native item");
       a[slot%27]=ItemStack.of(core);
      }else if(!safe(a[slot%27]))throw new IOException("unavailable original item; original file retained");
     }
    }
   }
  }
  var loaded=new State(file,channels,template);
  if(previous!=null){
                                                                          
                                                                          
                                                                          
   for(var entry:new ArrayList<>(BINDINGS.entrySet()))if(entry.getValue().state==previous){
    setContents(entry.getKey(),entry.getValue().personal);BINDINGS.remove(entry.getKey());
   }
  }
  WORLDS.put(te.worldObj,loaded);PATHS.put(file,loaded);return loaded;
 }
 private static Binding binding(TileEntity te){
  var b=BINDINGS.get(te);return valid(te)&&b!=null&&WORLDS.get(te.worldObj)==b.state&&PATHS.get(b.state.path)==b.state?b:null;
 }
 private static void attach(Object software,TileEntity te,Binding b)throws Exception{
  int option=field(te,"majorSoftwareOptions").getInt(te);if(option<0||option>=COUNT)throw new IOException("invalid selected original channel");
  boolean left=Boolean.TRUE.equals(te.getClass().getMethod("isLeftChest").invoke(te));
  field(software,"channels").set(software,b.state.channels);
  field(software,"isSpaz").setBoolean(software,false);
  setContents(te,half(b.state.channels[option],left?0:27));
 }
 private static void save(State state)throws Exception{
  if(PATHS.get(state.path)!=state)return;
  CompoundTag root=state.template.clone();ListTag channels=new ListTag();
  for(Object channel:state.channels){
   ListTag entries=new ListTag();channel.getClass().getMethod("save",ListTag.class).invoke(channel,entries);
   for(int j=0;j<entries.tagCount();j++){
    CompoundTag e=(CompoundTag)entries.tagAt(j);int slot=e.getByte("slot")&255;var stack=half(channel,slot)[slot%27];
    if(stack==null||stack.stackSize<=0)throw new IOException("invalid channel item; previous file retained");
                                                                      
                                                                          
    if(stack.stackSize<=Byte.MAX_VALUE)e.putByte("Count",(byte)stack.stackSize);
    if(!safe(stack)){
     var core=stack.toCore();if(core==null||core.getItem()==null||core.stackSize<=0)throw new IOException("unavailable native item; previous file retained");
     e.putCompound(NATIVE,core.writeToNBT(new CompoundTag()));
    }
   }
   channels.addTag(entries);
  }
  root.putList("Channels",channels);
  Path temp=Files.createTempFile(state.path.getParent(),"QuantumSoftwareData-",".tmp");
  try{
   try(OutputStream out=Files.newOutputStream(temp)){NbtIo.writeCompressed(root,out);}
   Files.move(temp,state.path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(temp);}
 }
 private static void log(String operation,Throwable e){Logger.warn("[magicchest-quantum] "+operation+"; original storage retained: "+e);}
 public static synchronized void init(Object software,TileEntity te){
  if(!valid(te))return;
  try{
   Binding old=binding(te);if(old!=null){attach(software,te,old);return;}
   var personal=contents(te);if(!safeAll(personal)){Logger.warn("[magicchest-quantum] cannot activate while personal inventory contains non-legacy-native stack");return;}
   State loaded=state(software,te);Binding b=new Binding(loaded,personal);
   field(te,"majorSoftwareData").set(te,personal);attach(software,te,b);BINDINGS.put(te,b);
  }catch(Throwable failure){log("load/attach failed",failure);}
 }
 public static synchronized void select(Object software,TileEntity te){var b=binding(te);if(b==null)return;try{attach(software,te,b);}catch(Throwable e){log("channel selection failed",e);}}
 public static synchronized void writeStart(Object software,TileEntity te){}                                                                         
 public static synchronized void writeEnd(Object software,TileEntity te){var b=BINDINGS.get(te);if(b==null)return;try{save(b.state);}catch(Throwable e){log("channel save failed",e);}}
                                                                           
                                                                               
                                                                                    
 public static synchronized boolean writePersonalIfBound(TileEntity te,CompoundTag tag){
  var b=BINDINGS.get(te);if(b==null)return false;
  ListTag list=new ListTag();
  for(int i=0;i<b.personal.length;i++){var stack=b.personal[i];if(stack==null||stack.stackSize<=0)continue;
   if(!safe(stack))throw new IllegalStateException("non-legacy item in bound personal inventory");
   var e=new CompoundTag();e.putByte("Slot",(byte)i);stack.writeToNBT(e);list.addTag(e);
  }
  tag.putList("Items",list);return true;
 }
 public static synchronized void saveSoftware(Object software,TileEntity te){var b=BINDINGS.get(te);if(b!=null)try{save(b.state);}catch(Throwable e){log("channel save failed",e);}}
 public static synchronized void remove(Object software,TileEntity te){
  var b=BINDINGS.remove(te);if(b==null)return;
  try{save(b.state);}catch(Throwable e){log("channel unbind save failed",e);}
  try{setContents(te,b.personal);}catch(Throwable e){log("personal inventory restore failed",e);}
 }
 private static TileEntity[] halves(TileEntity te)throws ReflectiveOperationException{
  var l=field(te,"leftChest").get(te);var r=field(te,"rightChest").get(te);
  return new TileEntity[]{te,l instanceof TileEntity t?t:null,r instanceof TileEntity t?t:null};
 }
 private static boolean combinedAllows(TileEntity te,ItemStack incoming){
  try{
   var halves=halves(te);boolean quantum=false;
   for(var half:halves)if(binding(half)!=null)quantum=true;
   if(!quantum)return true;
   if(!safe(incoming))return false;
   for(var half:halves)if(half!=null&&!safeAll(contents(half)))return false;
   return true;
  }catch(Throwable failure){return false;}
 }
 public static synchronized boolean allowAutomatic(TileEntity te,ItemStack incoming){return combinedAllows(te,incoming);}
 public static synchronized boolean allowSort(TileEntity te){return combinedAllows(te,null);}
 private static TileEntity slotChest(Slot slot){
  if(slot==null)return null;Object inv=slot.inventory;
  if(inv instanceof TileEntity te)return te;
  if(inv!=null&&inv.getClass().getName().equals("net.minecraft.src.InventoryLargeChest"))try{
   var upper=(IInventory)field(inv,"upperChest").get(inv);var lower=(IInventory)field(inv,"lowerChest").get(inv);
   return (slot.slotIndex<upper.getSizeInventory()?upper:lower) instanceof TileEntity te?te:null;
  }catch(Throwable ignored){}
  return null;
 }
 public static synchronized boolean rejectMenuClick(Container menu,int slotIndex,boolean shift,Player p){
  if(p==null||shift||slotIndex<0||slotIndex>=menu.size())return false;
  var slot=menu.getSlot(slotIndex);var te=slotChest(slot);if(binding(te)==null)return false;
  var inv=menu.containerPlayerView();if(inv==null)inv=InventoryPlayer.viewOf(p);var carried=inv==null?null:inv.getCarried();
  return carried!=null&&(!safe(carried)||!safe(slot.getStack()));
 }
                                                                         
                                                                              
                                                                          
 private static final Map<Class<?>,Map<String,Method>> CALLS=new WeakHashMap<>();
 private static Object original(Object o,String name,Class<?>[] types,Object... args){
  try{var methods=CALLS.computeIfAbsent(o.getClass(),k->new HashMap<>());var m=methods.get(name);
   if(m==null){m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);methods.put(name,m);}return m.invoke(o,args);
  }catch(InvocationTargetException e){Throwable cause=e.getCause();if(cause instanceof RuntimeException r)throw r;if(cause instanceof Error error)throw error;throw new IllegalStateException(cause);}
  catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
 }
 public static synchronized void tickLocked(TileEntity te){original(te,"ll$quantumTick",new Class[0]);}
 public static synchronized void sortLocked(TileEntity te){original(te,"ll$quantumSort",new Class[0]);}
 public static synchronized void majorLocked(TileEntity te){original(te,"ll$quantumMajor",new Class[0]);}
 public static synchronized void writeLocked(TileEntity te,CompoundTag tag){original(te,"ll$quantumWrite",new Class[]{CompoundTag.class},tag);}
 public static synchronized void setSlotLocked(TileEntity te,int slot,ItemStack stack){original(te,"ll$quantumSetSlot",new Class[]{int.class,ItemStack.class},slot,stack);}
 public static synchronized void setContentLocked(TileEntity te,int slot,ItemStack stack){original(te,"ll$quantumSetContent",new Class[]{int.class,ItemStack.class},slot,stack);}
 public static synchronized ItemStack decrLocked(TileEntity te,int slot,int count){return (ItemStack)original(te,"ll$quantumDecr",new Class[]{int.class,int.class},slot,count);}
 public static synchronized ItemStack putLocked(TileEntity te,ItemStack stack,int start,int end,boolean filter){return (ItemStack)original(te,"ll$quantumPut",new Class[]{ItemStack.class,int.class,int.class,boolean.class},stack,start,end,filter);}
 public static synchronized ItemStack clickLocked(Container menu,int slot,int button,boolean shift,Player p){
  if(rejectMenuClick(menu,slot,shift,p))return null;
  return (ItemStack)original(menu,"ll$quantumBaseClick",new Class[]{int.class,int.class,boolean.class,Player.class},slot,button,shift,p);
 }
 public static synchronized void updateRepair(Object software,TileEntity te){
  if(binding(te)==null||!allowSort(te))return;
  try{
   Field count=field(te,"majorSoftwareCount");long ticks=count.getLong(te)-1;count.setLong(te,ticks);
   if(ticks%60==0){var mod=Class.forName("mod_EasyChest",true,software.getClass().getClassLoader());Object repair=mod.getField("repairSoftware").get(null);repair.getClass().getMethod("repairItems",te.getClass(),int.class,int.class).invoke(repair,te,3,4);}
  }catch(Throwable e){log("quantum repair update failed",e);}
 }
 public static String match(byte[] bytes){
  String name=new ClassReader(bytes).getClassName(),expected=switch(name){
   case QUANTUM -> "1375f1734b48480b49fae4bbdab263b7488d6841ac66383e355757ad0f3f6e95";
   case "EasyChest_ItemQuantumRepairSoftware" -> "b893ed06580594603eccaba371106aa65d4c53c95ae48021924fe8b166ebd2dc";
   case CHEST -> "d649c08f2746476aca1235aeaddddea1296ce5f60a8796980d606919aa13154e";
   case "EasyChest_ContainerSoftware" -> "5d780c61f8bd069fca5ef00b05d7aaf564be910bb43d50445f799a593046f2f9";
   default -> null;};
  if(expected==null)return null;
  try{return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?name:null;}catch(Exception e){return null;}
 }
 private static void replace(MethodNode m,String helper){
  m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();
  if(helper!=null){
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
   m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,"(Ljava/lang/Object;Lnet/minecraft/core/block/entity/TileEntity;)V",false));
  }
  m.instructions.add(new InsnNode(Opcodes.RETURN));m.maxStack=helper==null?0:2;m.maxLocals=m.desc.equals("()V")?1:2;
 }
 private static void wrapTileMethod(ClassNode node,MethodNode original,String renamed,String helper){
  String name=original.name,desc=original.desc;
  var wrapper=new MethodNode(original.access,name,desc,null,null);
  original.name=renamed;
  wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));int index=1;
  for(org.objectweb.asm.Type type:org.objectweb.asm.Type.getArgumentTypes(desc)){wrapper.instructions.add(new VarInsnNode(type.getOpcode(Opcodes.ILOAD),index));index+=type.getSize();}
  String helperDesc="(Lnet/minecraft/core/block/entity/TileEntity;"+desc.substring(1);
  wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,helperDesc,false));
  wrapper.instructions.add(new InsnNode(org.objectweb.asm.Type.getReturnType(desc).getOpcode(Opcodes.IRETURN)));
  wrapper.maxStack=index;wrapper.maxLocals=index;node.methods.add(wrapper);
 }
 public static byte[] remapMapped(byte[] bytes,String original){
  var cr=new ClassReader(bytes);var node=new ClassNode();cr.accept(node,0);
  for(var m:new ArrayList<MethodNode>(node.methods)){
   if(original.equals(QUANTUM)){
    if(m.desc.equals("(L"+CHEST+";)V")){
     String helper=switch(m.name){case "init"->"init";case "setContents"->"select";case "onSoftwareRemoved"->"remove";case "onWriteToNBTStart"->"writeStart";case "onWriteToNBTEnd"->"writeEnd";case "saveSoftware"->"saveSoftware";default->null;};
     if(helper!=null||Set.of("update","doInventorySpaz").contains(m.name))replace(m,helper);
    }else if(m.name.equals("loadFromFile")&&m.desc.equals("()V"))replace(m,null);                                                            
   }else if(original.equals("EasyChest_ItemQuantumRepairSoftware")&&m.name.equals("update")&&m.desc.equals("(L"+CHEST+";)V"))replace(m,"updateRepair");
   else if(original.equals(CHEST)){
    boolean put=m.name.equals("putItem")&&m.desc.equals("(L"+STACK+";IIZ)L"+STACK+";");
    boolean sort=m.name.equals("sortChestItems")&&m.desc.equals("()V");
    if(put||sort){var enter=new InsnList();var proceed=new LabelNode();enter.add(new VarInsnNode(Opcodes.ALOAD,0));
     if(put)enter.add(new VarInsnNode(Opcodes.ALOAD,1));
     enter.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,put?"allowAutomatic":"allowSort",put?"(Lnet/minecraft/core/block/entity/TileEntity;L"+STACK+";)Z":"(Lnet/minecraft/core/block/entity/TileEntity;)Z",false));
     enter.add(new JumpInsnNode(Opcodes.IFNE,proceed));if(put){enter.add(new VarInsnNode(Opcodes.ALOAD,1));enter.add(new InsnNode(Opcodes.ARETURN));}else enter.add(new InsnNode(Opcodes.RETURN));
     enter.add(proceed);enter.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(enter);m.maxStack=Math.max(m.maxStack,2);
    }
    if(m.name.equals("writeAdditionalData")&&m.desc.equals("(Lcom/mojang/nbt/tags/CompoundTag;)V")){
     for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESPECIAL&&c.owner.equals("net/minecraft/src/LegacyChestTile")&&c.name.equals("writeAdditionalData")){
      var arg=i.getPrevious();var self=arg==null?null:arg.getPrevious();
      if(!(arg instanceof VarInsnNode a&&a.var==1&&self instanceof VarInsnNode v&&v.var==0))throw new IllegalStateException("unexpected exact original chest parent write");
      var skip=new LabelNode();var test=new InsnList();test.add(new VarInsnNode(Opcodes.ALOAD,0));test.add(new VarInsnNode(Opcodes.ALOAD,1));
      test.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"writePersonalIfBound","(Lnet/minecraft/core/block/entity/TileEntity;Lcom/mojang/nbt/tags/CompoundTag;)Z",false));
      test.add(new JumpInsnNode(Opcodes.IFNE,skip));m.instructions.insertBefore(self,test);
      var after=new InsnList();after.add(skip);after.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(i,after);
     }
    }
    String key=m.name+m.desc;
    switch(key){
     case "tick()V" -> wrapTileMethod(node,m,"ll$quantumTick","tickLocked");
     case "sortChestItems()V" -> wrapTileMethod(node,m,"ll$quantumSort","sortLocked");
     case "onMajorSoftwareSlotChanged()V" -> wrapTileMethod(node,m,"ll$quantumMajor","majorLocked");
     case "writeAdditionalData(Lcom/mojang/nbt/tags/CompoundTag;)V" -> wrapTileMethod(node,m,"ll$quantumWrite","writeLocked");
     case "setInventorySlotContents(ILnet/minecraft/src/ItemStack;)V" -> wrapTileMethod(node,m,"ll$quantumSetSlot","setSlotLocked");
     case "setSlotContent(ILnet/minecraft/src/ItemStack;)V" -> wrapTileMethod(node,m,"ll$quantumSetContent","setContentLocked");
     case "decrStackSize(II)Lnet/minecraft/src/ItemStack;" -> wrapTileMethod(node,m,"ll$quantumDecr","decrLocked");
     case "putItem(Lnet/minecraft/src/ItemStack;IIZ)Lnet/minecraft/src/ItemStack;" -> wrapTileMethod(node,m,"ll$quantumPut","putLocked");
    }
   }
  }
  if(original.equals("EasyChest_ContainerSoftware")){
   String d="(IIZLnet/minecraft/core/entity/player/Player;)L"+STACK+";";
   var base=new MethodNode(Opcodes.ACC_PUBLIC,"ll$quantumBaseClick",d,null,null);
   base.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));base.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
   base.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,node.superName,"slotClick",d,false));base.instructions.add(new InsnNode(Opcodes.ARETURN));base.maxStack=5;base.maxLocals=5;node.methods.add(base);
   var m=new MethodNode(Opcodes.ACC_PUBLIC,"slotClick",d,null,null);
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
   m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"clickLocked","(Lnet/minecraft/src/Container;IIZLnet/minecraft/core/entity/player/Player;)L"+STACK+";",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=5;m.maxLocals=5;node.methods.add(m);
  }
  var cw=new ClassWriter(0);node.accept(cw);return cw.toByteArray();
 }
}
