package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.*;
import net.minecraft.core.block.entity.*;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.data.registry.Registries;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntArrayList;

                                                                            
                                                                                
                                                                                   
public final class LegacyConveyorAutomationCompat {
 private static final String SELF="com/legacybridge/LegacyConveyorAutomationCompat",W="Lnet/minecraft/core/world/World;",S="Lnet/minecraft/src/ItemStack;",E="Lnet/minecraft/core/entity/Entity;";
 private static final String TAG="Lcom/mojang/nbt/tags/CompoundTag;",NATIVE="llNativeStack";
 private static final Map<String,String> EXACT=Map.ofEntries(
 Map.entry("BlockConveyor","5b60686a2b5946e68328a6555b9b85cdaff2fc1a4a5118c4d7c6f0ff735d9b9b"),
 Map.entry("BlockConveyorACT","6cfdaf2bb8e5923dc1c3529cce1e204c4d4f63672dcc9089c7ce6bf489f8a692"),
 Map.entry("BlockConveyorFilter","d48f7a54a00df8762d18047a046283d6c3f43d4aaa962bc871410a64a885808b"),
 Map.entry("BlockConveyorItemElevator","f7832866881c066f858c4bb126bba46ee4a5fac70f2b51a2d41df6cc302a69f3"),
 Map.entry("BlockFlipFlop","cdaa1654e6902cc5795d77569d68ae5e7e95a33dbd5d7001308595d94b05b08f"),
 Map.entry("mod_Conveyor","d73a331be61216e9cc1320ca5dce75a8e301f566a8d27e0c66efdb4f9a7da61f"),
 Map.entry("mod_FlipFlop","a4cc81a83dc0b6e37c9ea4b11cb186f5a17f7d03da92a1311d55c2a3e63fb8b4"),
 Map.entry("ContainerConveyorACT","e2caf24a1106b638049846eb2187553fddaf8811ca56ab083502ad54afdd4031"),
 Map.entry("ContainerConveyorFilter","f1f0b3347e402e0b7b68420560463275bcbb6b2dc9bf3c8c0b0f76df1596040c"),
 Map.entry("GuiConveyorACT","9dc6e55d2b37084b5ecf36312508fdd3bfa7ae0f7c167c7242166c8882bf0fdb"),
 Map.entry("GuiConveyorFilter","f6de107400c086b227a07be243dd2090fecd4f8049b74223e0fa6ec6d2d48fd2"),
 Map.entry("TileEntityConveyorACT","f5718d258d6c5cc6710e7b23115541138a5b7147d62997accfc898f89c2a1aa1"),
 Map.entry("TileEntityConveyorFilter","721b6961b00b1e0e89c2f78c5f0199f121472a2b077b60c4200106fae2d63d73"));
 private static final Map<String,String> EXACT37=Map.of(
 "BlockConveyor","f3c37ad5685eef1c4da02fa7878bf8aefa5ad95b81d058a64359877d77e44aad",
 "BlockConveyorACT","f2a99cb63687a992036794d9bd8a6b7570321bd1188f3be0962a61ef73739962",
 "mod_Conveyor","9219ca93bfc3ec7610b5da021901ba6fe1e1244d6f8f71d5fd31d50f3675c72a");
 private static boolean exact(String name,String hash){return Objects.equals(EXACT.get(name),hash)||Objects.equals(EXACT37.get(name),hash);}
 private static final Map<Class<?>,Boolean> VERIFIED=new WeakHashMap<>();
 private static synchronized boolean original(Object obj){
  if(obj==null||!EXACT.containsKey(obj.getClass().getName()))return false;
  return VERIFIED.computeIfAbsent(obj.getClass(),c->{
   try{var owner=BridgeRuntime.ownerOfClass(c.getName());if(owner==null)return false;
    try(var zip=new java.util.zip.ZipFile(owner.jar);var in=zip.getInputStream(zip.getEntry(owner.classRoot+c.getName()+".class"))){return exact(c.getName(),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
   }catch(Exception e){return false;}
  });
 }
 public static boolean renderer(Object obj){return obj!=null&&(obj.getClass().getName().equals("mod_Conveyor")||obj.getClass().getName().equals("mod_FlipFlop"))&&original(obj);}
 public static boolean block(Object obj){return obj!=null&&obj.getClass().getName().startsWith("Block")&&original(obj);}

 public static String match(byte[] bytes){
  try{String n=new ClassReader(bytes).getClassName(),h=EXACT.get(n);return h!=null&&Set.of("BlockConveyor","BlockConveyorACT","BlockConveyorFilter","TileEntityConveyorACT","TileEntityConveyorFilter","ContainerConveyorACT","ContainerConveyorFilter","GuiConveyorACT","GuiConveyorFilter").contains(n)&&exact(n,HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?n:null;}
  catch(Exception e){return null;}
 }
 private static void replace(MethodNode m,String helper,String desc,boolean instance){
  m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
  Type[] args=Type.getArgumentTypes(m.desc);int slot=instance?1:0;
  for(Type type:args){m.instructions.add(new VarInsnNode(type.getOpcode(Opcodes.ILOAD),slot));slot+=type.getSize();}
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,desc,false));
  m.instructions.add(new InsnNode(Type.getReturnType(m.desc).getOpcode(Opcodes.IRETURN)));
 }
 public static byte[] remapMapped(byte[] bytes,String name){
  try{
   ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);int count=0;
   for(MethodNode m:new ArrayList<>(n.methods)){
    String key=m.name+m.desc;
    if(name.equals("BlockConveyor")){
     if(Set.of("isStorageAt","isFurnaceAt","isChestOrDispenserAt").contains(m.name)&&m.desc.equals("("+W+"III)Z")){replace(m,m.name,m.desc,false);count++;}
     else if(Set.of("storeItem","dirtyCheckCanStore","insertStackIntoACT").contains(m.name)&&m.desc.equals("("+W+"III"+S+")Z")){replace(m,m.name,m.desc,false);count++;}
     else if(m.name.equals("storeIfEntityItem")&&m.desc.equals("("+W+"III"+E+")Z")){replace(m,m.name,m.desc,false);count++;}
     else if(Set.of("dispenseItemFromFurnace","dispenseItemFromChestOrDispenser").contains(m.name)&&m.desc.equals("("+W+"IIIIII)V")){replace(m,m.name,m.desc,true);count++;}
     else if(m.name.equals("reorderACT")&&m.desc.equals("("+W+"III)V")){replace(m,m.name,m.desc,false);count++;}
    }else if((name.equals("BlockConveyorACT")||name.equals("BlockConveyorFilter"))&&m.name.equals("blockActivated")&&m.desc.equals("("+W+"IIILnet/minecraft/core/entity/player/Player;)Z")){replace(m,name.equals("BlockConveyorACT")?"openACT":"openFilter",m.desc,true);count++;}
    else if(name.equals("ContainerConveyorACT")&&(m.name.equals("onCraftMatrixChanged")||m.name.equals("onCraftGuiClosed"))){
      m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,m.name.equals("onCraftMatrixChanged")?"matrixChanged":"closeACT","(Ljava/lang/Object;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
    }else if(name.equals("GuiConveyorACT")&&m.name.equals("onGuiClosed")&&m.desc.equals("()V")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"closeGui","(Ljava/lang/Object;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;}
    else if(name.equals("BlockConveyorACT")&&m.name.equals("doCrafting")&&m.desc.equals("("+W+"III)V")){replace(m,m.name,m.desc,false);count++;}
    else if((name.equals("BlockConveyorACT")||name.equals("BlockConveyorFilter"))&&m.name.equals("onBlockRemoval")){
      for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode ctor&&ctor.owner.equals("net/minecraft/src/ItemStack")&&ctor.name.equals("<init>")&&ctor.desc.equals("(III)V")){
       AbstractInsnNode damage=ins.getPrevious(),src2=damage.getPrevious(),amount=src2.getPrevious(),id=amount.getPrevious(),src1=id.getPrevious(),dup=src1.getPrevious(),alloc=dup.getPrevious();
       if(!(damage instanceof MethodInsnNode d)||!d.name.equals("getItemDamage")||!(src1 instanceof VarInsnNode a)||!(src2 instanceof VarInsnNode z)||a.var!=z.var||!(amount instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ILOAD||!(id instanceof FieldInsnNode f)||!f.name.equals("itemID")||dup.getOpcode()!=Opcodes.DUP||!(alloc instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW)continue;
       m.instructions.insertBefore(alloc,new VarInsnNode(Opcodes.ALOAD,a.var));m.instructions.insertBefore(alloc,new VarInsnNode(Opcodes.ILOAD,v.var));
       m.instructions.insertBefore(alloc,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"copyDrop","("+S+"I)"+S,false));
       for(AbstractInsnNode x:new AbstractInsnNode[]{alloc,dup,src1,id,amount,src2,damage,ins})m.instructions.remove(x);count++;
      }
    }else if(name.startsWith("TileEntityConveyor")){
      if(Set.of("readAdditionalData","writeAdditionalData").contains(m.name)&&m.desc.equals("("+TAG+")V")){
       String old=m.name;m.name="ll$conveyor$"+old;
       var wrapper=new MethodNode(Opcodes.ACC_PUBLIC,old,m.desc,null,null);
       wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
       wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,old.equals("readAdditionalData")?"readTile":"writeTile","(Ljava/lang/Object;"+TAG+")V",false));wrapper.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(wrapper);count++;
      }else if(m.name.equals("decrStackSize")&&m.desc.equals("(II)"+S)){
       m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
       m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
       m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"takeRaw","(Ljava/lang/Object;II)"+S,false));m.instructions.add(new InsnNode(Opcodes.ARETURN));count++;
      }else if(name.equals("TileEntityConveyorFilter")&&m.name.equals("newDirection")&&m.desc.equals("("+S+")I")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"filterDirection","(Ljava/lang/Object;"+S+")I",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;}else if(m.name.equals("setInventorySlotContents")&&m.desc.equals("(I"+S+")V")){m.access|=Opcodes.ACC_SYNCHRONIZED;count++;}
    }
   }
   if(name.startsWith("ContainerConveyor")){
    String d="(IIZLnet/minecraft/core/entity/player/Player;)"+S;
    var base=new MethodNode(Opcodes.ACC_PUBLIC,"ll$conveyorBaseClick",d,null,null);
    base.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));base.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));base.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,n.superName,"slotClick",d,false));base.instructions.add(new InsnNode(Opcodes.ARETURN));n.methods.add(base);
    var click=new MethodNode(Opcodes.ACC_PUBLIC,"slotClick",d,null,null);
    click.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));click.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));click.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"menuClick","(Lnet/minecraft/src/Container;IIZLnet/minecraft/core/entity/player/Player;)"+S,false));click.instructions.add(new InsnNode(Opcodes.ARETURN));n.methods.add(click);count++;
   }
   if(name.equals("GuiConveyorFilter")){var close=new MethodNode(Opcodes.ACC_PUBLIC,"onGuiClosed","()V",null,null);close.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));close.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"closeGui","(Ljava/lang/Object;)V",false));close.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(close);count++;}
   int expected=name.equals("BlockConveyor")?10:name.equals("BlockConveyorACT")?3:name.equals("BlockConveyorFilter")?2:name.equals("ContainerConveyorACT")?3:name.equals("TileEntityConveyorFilter")?5:name.startsWith("TileEntityConveyor")?4:1;
   if(count!=expected){Logger.warn("[Conveyor] exact sites rejected "+name+" "+count);return bytes;}
   ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[Conveyor] exact remap failed "+e);return bytes;}
 }
 private record Session(World world,TilePos pos,net.minecraft.src.IInventory tile,Player player){}
 private static final Map<Object,Session> MENUS=Collections.synchronizedMap(new WeakHashMap<>());
 private static boolean current(Session s){return s!=null&&auth(s.world)&&s.player.world==s.world&&s.world.isBlockLoaded(s.pos)&&s.world.getTileEntity(s.pos)==s.tile;}
 private static boolean busy(net.minecraft.src.IInventory tile){synchronized(MENUS){return MENUS.values().stream().anyMatch(s->s.tile==tile&&current(s));}}
 private static java.lang.reflect.Field field(Class<?> c,String name)throws ReflectiveOperationException{var f=c.getDeclaredField(name);f.setAccessible(true);return f;}
 private static net.minecraft.src.IInventory matrix(Object menu,String fieldName)throws ReflectiveOperationException{return (net.minecraft.src.IInventory)field(menu.getClass(),fieldName).get(menu);}
 private static boolean local(World world,Player player){return auth(world)&&player!=null&&player.world==world&&net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT&&LegacyClientHooks.currentPlayer()==player;}
 public static boolean openACT(World w,int x,int y,int z,Player player){
  if(!local(w,player))return false;Object menu=null;
  try{
   var tile=act(w,x,y,z);if(tile==null||busy(tile))return false;
   var c=Class.forName("ContainerConveyorACT",true,LegacyClassLoader.sharedOrNull());
   menu=c.getConstructor(net.minecraft.src.InventoryPlayer.class,World.class,int.class,int.class,int.class).newInstance(net.minecraft.src.InventoryPlayer.viewOf(player),w,x,y,z);
   bindACT(menu,w,x,y,z,player);
   var gui=(net.minecraft.src.GuiScreen)Class.forName("GuiConveyorACT",true,LegacyClassLoader.sharedOrNull()).getConstructor(c).newInstance(menu);
   LegacyGuiBridge.openGui(player,tile,gui);return true;
  }catch(Throwable failure){if(menu!=null)MENUS.remove(menu);Logger.warn("[Conveyor] local ACT open refused "+failure);return false;}
 }
 public static void bindACT(Object menu,World w,int x,int y,int z,Player player)throws ReflectiveOperationException{
  var tile=act(w,x,y,z);if(tile==null||!auth(w)||player==null||player.world!=w||busy(tile)||!original(menu))throw new IllegalStateException("Invalid ACT session");
  var store=matrix(menu,"storageMatrix");var recipe=matrix(menu,"recipeMatrix");
  for(int i=0;i<9;i++){var a=tile.getStackInSlot(i);var b=tile.getStackInSlot(i+9);store.setInventorySlotContents(i,a==null?null:a.copy());recipe.setInventorySlotContents(i,b==null?null:b.copy());}
  MENUS.put(menu,new Session(w,pos(x,y,z),tile,player));field(menu.getClass(),"rCheckEn").setBoolean(menu,true);matrixChanged(menu);
 }
 public static boolean openFilter(World w,int x,int y,int z,Player player){
  if(!local(w,player))return false;
  try{var tile=te(w,x,y,z);if(!original(tile)||!tile.getClass().getName().equals("TileEntityConveyorFilter"))return false;
   var gui=(net.minecraft.src.GuiScreen)Class.forName("GuiConveyorFilter",true,LegacyClassLoader.sharedOrNull()).getConstructor(net.minecraft.src.InventoryPlayer.class,tile.getClass()).newInstance(net.minecraft.src.InventoryPlayer.viewOf(player),tile);
   var menu=gui.getClass().getField("inventorySlots").get(gui);MENUS.put(menu,new Session(w,pos(x,y,z),(net.minecraft.src.IInventory)tile,player));LegacyGuiBridge.openGui(player,tile,gui);return true;
  }catch(Throwable failure){Logger.warn("[Conveyor] local filter open refused "+failure);return false;}
 }
 private static void syncACT(Object menu,Session s)throws ReflectiveOperationException{
  if(!current(s))return;var store=matrix(menu,"storageMatrix");var recipe=matrix(menu,"recipeMatrix");
  for(int i=0;i<9;i++){var a=store.getStackInSlot(i);var b=recipe.getStackInSlot(i);s.tile.setInventorySlotContents(i,a==null?null:a.copy());s.tile.setInventorySlotContents(i+9,b==null?null:b.copy());}
  if(s.tile instanceof net.minecraft.src.TileEntity tile)tile.setChanged();
 }
 public static void matrixChanged(Object menu){
  try{var store=matrix(menu,"storageMatrix");var recipe=matrix(menu,"recipeMatrix");var result=matrix(menu,"craftResult");
   var craft=Registries.RECIPES==null?null:Registries.RECIPES.findMatchingCraftingRecipe(grid(snapshot(recipe,0,9)));
   result.setInventorySlotContents(0,craft==null?null:net.minecraft.src.ItemStack.of(craft.getCraftingResult(grid(snapshot(recipe,0,9)))));
   var session=MENUS.get(menu);if(!current(session))return;
   var p=session.pos;int meta=session.world.getBlockData(p);int dx=meta==1?-1:meta==3?1:0,dz=meta==0?1:meta==2?-1:0;
   for(int i=0;i<9;i++){var a=core(store.getStackInSlot(i));var b=core(recipe.getStackInSlot(i));if(a==null||sameType(a,b))continue;
    var entity=new EntityItem(session.world,p.x()+.5+dx,p.y()+.5,p.z()+.5+dz,a.copy());if(session.world.entityJoinedWorld(entity))store.setInventorySlotContents(i,null);
   }
   syncACT(menu,session);
  }catch(Exception e){Logger.warn("[Conveyor] local matrix retained "+e);}
 }
 private static void returnCursor(net.minecraft.src.InventoryPlayer view){
  if(view==null||view.core()==null)return;var held=core(view.getCarried());if(held==null)return;var inventory=view.core();
  try{inventory.insertItem(held,false);}finally{view.setCarried(held.stackSize>0?net.minecraft.src.ItemStack.of(held):null);}
  if(held.stackSize<=0)return;var player=inventory.player;if(!auth(player.world))return;
  var drop=new EntityItem(player.world,player.x,player.y+.5,player.z,held.copy());if(player.world.entityJoinedWorld(drop))view.setCarried(null);
 }
 public static net.minecraft.src.ItemStack menuClick(net.minecraft.src.Container menu,int index,int button,boolean shift,Player player){
  var session=MENUS.get(menu);if(!current(session)||session.player!=player)return null;
  try{synchronized(session.tile){
   var view=menu.containerPlayerView();if(view==null)view=net.minecraft.src.InventoryPlayer.viewOf(player);
   var slot=menu.getSlot(index);var held=view==null?null:view.getCarried();
   if(shift){if(slot!=null&&slot.getStack()!=null){var offered=slot.getStack();
    for(var other:menu.slots)if(other!=null&&other.getStack()!=null&&offered.isItemEqual(other.getStack())&&!sameType(core(offered),core(other.getStack())))return null;}}
   else if(button==0||button==1){if(slot!=null&&held!=null&&slot.getStack()!=null&&held.isItemEqual(slot.getStack())&&!sameType(core(held),core(slot.getStack())))return null;
    if(slot==null&&held!=null){returnCursor(view);return null;}}
   var result=(net.minecraft.src.ItemStack)menu.getClass().getMethod("ll$conveyorBaseClick",int.class,int.class,boolean.class,Player.class).invoke(menu,index,button,shift,player);
   if(menu.getClass().getName().equals("ContainerConveyorACT"))matrixChanged(menu);
   else if(session.tile instanceof net.minecraft.src.TileEntity tile)tile.setChanged();
   return result;
  }}catch(Exception e){Logger.warn("[Conveyor] native menu click rejected "+e);return null;}
 }
 public static void closeACT(Object menu){
  var session=MENUS.get(menu);
  if(!current(session)){MENUS.remove(menu);return;}
  synchronized(session.tile){try{syncACT(menu,session);}catch(Exception e){Logger.warn("[Conveyor] native menu close retained "+e);return;}finally{MENUS.remove(menu);}
   var p=session.pos;reorderACT(session.world,p.x(),p.y(),p.z());doCrafting(session.world,p.x(),p.y(),p.z());}
 }
 public static void closeGui(Object gui){
  try{var menu=(net.minecraft.src.Container)gui.getClass().getField("inventorySlots").get(gui);if(menu==null)return;returnCursor(menu.containerPlayerView());if(menu.getClass().getName().equals("ContainerConveyorACT"))closeACT(menu);else MENUS.remove(menu);}
  catch(Exception e){Logger.warn("[Conveyor] native cursor close retained "+e);}
 }
 public static int filterDirection(Object obj,net.minecraft.src.ItemStack offered){
  var nativeOffered=core(offered);if(!valid(nativeOffered))return 0;
  var inv=(net.minecraft.src.IInventory)obj;
  var logs=Registries.ITEM_GROUPS.getItem("minecraft:logs");
  boolean isLog=logs!=null&&logs.stream().anyMatch(a->a.getItem()==nativeOffered.getItem());
  for(int i=0;i<inv.getSizeInventory();i++){
   var old=inv.getStackInSlot(i);var nativeOld=core(old);if(!valid(nativeOld))continue;
   boolean log=isLog&&logs.stream().anyMatch(a->a.getItem()==nativeOld.getItem());
   if(log||nativeOld.getItem()==nativeOffered.getItem()&&(!old.getHasSubtypes()||nativeOld.getMetadata()==nativeOffered.getMetadata()))return i%6<3?1:-1;
  }
  return 0;
 }
 public static net.minecraft.src.ItemStack copyDrop(net.minecraft.src.ItemStack stack,int count){var copy=stack.copy();copy.stackSize=count;return copy;}
 public static net.minecraft.src.ItemStack takeRaw(Object obj,int slot,int amount){
  synchronized(obj){var inv=(net.minecraft.src.IInventory)obj;
   if(slot<0||slot>=inv.getSizeInventory()||amount<=0)return null;var stack=inv.getStackInSlot(slot);if(stack==null)return null;
                                                                                                 
   if(stack.stackSize<=amount){inv.setInventorySlotContents(slot,null);return stack;}
   var taken=stack.splitStack(amount);inv.setInventorySlotContents(slot,stack);return taken;
  }
 }
 public static void writeTile(Object obj,com.mojang.nbt.tags.CompoundTag tag){
  synchronized(obj){try{
   obj.getClass().getMethod("ll$conveyor$writeAdditionalData",com.mojang.nbt.tags.CompoundTag.class).invoke(obj,tag);
   var inv=(net.minecraft.src.IInventory)obj;var list=tag.getList("Items");
   for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof com.mojang.nbt.tags.CompoundTag row){
    int slot=row.getByte("Slot")&255;var stack=slot<inv.getSizeInventory()?core(inv.getStackInSlot(slot)):null;
    if(valid(stack)){if(stack.stackSize<=127)row.putByte("Count",(byte)stack.stackSize);row.putCompound(NATIVE,stack.writeToNBT(new com.mojang.nbt.tags.CompoundTag()));}
   }
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Conveyor original save",e);}}
 }
 public static void readTile(Object obj,com.mojang.nbt.tags.CompoundTag tag){
  synchronized(obj){try{
   var copy=tag.clone();var list=copy.getList("Items");
   for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof com.mojang.nbt.tags.CompoundTag row&&row.getTagOrDefault("Count",null) instanceof com.mojang.nbt.tags.ByteTag)row.putShort("Count",(short)row.getByte("Count"));
   obj.getClass().getMethod("ll$conveyor$readAdditionalData",com.mojang.nbt.tags.CompoundTag.class).invoke(obj,copy);
   var inv=(net.minecraft.src.IInventory)obj;
   for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof com.mojang.nbt.tags.CompoundTag row){
    int slot=row.getByte("Slot")&255;if(slot<inv.getSizeInventory()&&row.getTagOrDefault(NATIVE,null) instanceof com.mojang.nbt.tags.CompoundTag ext){
     var stack=ItemStack.readItemStackFromNbt(ext);if(valid(stack)&&stack.stackSize==row.getShort("Count")&&(short)stack.getMetadata()==row.getShort("Damage"))inv.setInventorySlotContents(slot,net.minecraft.src.ItemStack.of(stack));
    }
   }
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Conveyor original load",e);}}
 }
 private static TilePos pos(int x,int y,int z){return new TilePos(x,y,z);}
 private static TileEntity te(World world,int x,int y,int z){if(world==null)return null;var p=pos(x,y,z);return world.isBlockLoaded(p)?world.getTileEntity(p):null;}
 private static boolean auth(World w){return w!=null&&!w.isClientSide;}
 public static boolean isFurnaceAt(World w,int x,int y,int z){if(!(te(w,x,y,z) instanceof TileEntityFurnace))return false;var b=w.getBlockType(pos(x,y,z));return b==Blocks.FURNACE_STONE_IDLE||b==Blocks.FURNACE_STONE_ACTIVE;}
 public static boolean isChestOrDispenserAt(World w,int x,int y,int z){
  var tile=te(w,x,y,z);if(tile==null)return false;var b=w.getBlockType(pos(x,y,z));
  return tile instanceof TileEntityChest&&(b==Blocks.CHEST_LEGACY||b==Blocks.CHEST_PLANKS_OAK||b==Blocks.CHEST_PLANKS_OAK_PAINTED)||tile instanceof TileEntityDispenser&&b==Blocks.DISPENSER_COBBLE_STONE;
 }
 private static net.minecraft.src.IInventory act(World w,int x,int y,int z){var tile=te(w,x,y,z);return tile!=null&&tile.getClass().getName().equals("TileEntityConveyorACT")&&tile instanceof net.minecraft.src.IInventory i?i:null;}
 public static boolean isStorageAt(World w,int x,int y,int z){return isFurnaceAt(w,x,y,z)||isChestOrDispenserAt(w,x,y,z)||act(w,x,y,z)!=null;}
 private static Container stock(World w,int x,int y,int z){var tile=te(w,x,y,z);return tile instanceof Container c&&(isFurnaceAt(w,x,y,z)||isChestOrDispenserAt(w,x,y,z))?c:null;}
 private static ItemStack core(net.minecraft.src.ItemStack s){return s==null?null:s.toCore();}
 private static boolean valid(ItemStack stack){return stack!=null&&stack.getItem()!=null&&stack.stackSize>0;}
 private static boolean plain(ItemStack stack){return stack==null||valid(stack)&&stack.getData().getValues().isEmpty();}
 private static boolean sameType(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());}
 private static boolean smeltable(ItemStack s){return valid(s)&&Registries.RECIPES!=null&&Registries.RECIPES.getAllFurnaceRecipes().stream().anyMatch(recipe->recipe.matches(s));}
 private static boolean fuel(ItemStack s){return valid(s)&&net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(s)>0;}
 private static int[] slots(Container container,ItemStack offered,boolean preview){
  if(container instanceof TileEntityFurnace){
   boolean sm=smeltable(offered),fu=fuel(offered);if(preview)return sm?new int[]{0}:fu?new int[]{1}:new int[0];
   return sm&&fu?new int[]{0,1}:sm?new int[]{0}:fu?new int[]{1}:new int[0];
  }
  int[] all=new int[container.getContainerSize()];for(int i=0;i<all.length;i++)all[i]=i;return all;
 }
 private static int capacity(Container container,ItemStack current,ItemStack offered){
  int lim=Math.min(container.getMaxStackSize(),offered.getMaxStackSize());if(current==null)return lim;
  return current.canStackWith(offered)?Math.max(0,lim-current.stackSize):0;
 }
 private static boolean canACT(net.minecraft.src.IInventory inv){if(inv==null)return false;for(int i=0;i<18;i++){var old=inv.getStackInSlot(i);if(old!=null&&!valid(core(old)))return false;}return true;}
 private static boolean fits(ItemStack template,ItemStack offered){return sameType(template,offered);}
 public static boolean dirtyCheckCanStore(World w,int x,int y,int z,net.minecraft.src.ItemStack old){
  ItemStack offered=core(old);if(!auth(w)||!valid(offered))return false;
  var c=stock(w,x,y,z);if(c!=null){for(int slot:slots(c,offered,true))if(capacity(c,c.getItem(slot),offered)>0)return true;return false;}
  var act=act(w,x,y,z);if(!canACT(act)||busy(act))return false;
  for(int i=0;i<9;i++){var existing=core(act.getStackInSlot(i));var template=core(act.getStackInSlot(i+9));if(fits(template,offered)&&(existing==null||sameType(existing,offered)&&existing.stackSize<Math.min(64,offered.getMaxStackSize())))return true;}
  return false;
 }
 public static boolean storeItem(World w,int x,int y,int z,net.minecraft.src.ItemStack old){
  ItemStack offered=core(old);if(!auth(w)||!valid(offered))return false;
  Container c=stock(w,x,y,z);
  if(c==null){
   if(act(w,x,y,z)==null)return false;
   int before=old.stackSize;boolean done=insertStackIntoACT(w,x,y,z,old);
   if(old.stackSize<before){reorderACT(w,x,y,z);doCrafting(w,x,y,z);}return done;
  }
  synchronized(c){
   int[] slots=slots(c,offered,false);int remaining=offered.stackSize;
   for(int pass=0;pass<2&&remaining>0;pass++)for(int slot:slots){
    ItemStack existing=c.getItem(slot);if((pass==0)!=(existing!=null))continue;
    int move=Math.min(remaining,capacity(c,existing,offered));if(move<=0)continue;
    if(existing==null){var copy=offered.copy();copy.stackSize=move;c.setItem(slot,copy);}else{existing.stackSize+=move;c.setItem(slot,existing);}
    remaining-=move;if(remaining==0)break;
   }
   net.minecraft.src.ItemStack.legacyStackCount(old,remaining);return remaining==0;
  }
 }
 public static boolean storeIfEntityItem(World w,int x,int y,int z,Entity entity){
  if(!auth(w)||!(entity instanceof EntityItem drop)||entity.removed||!valid(drop.item)||!isStorageAt(w,x,y,z))return false;
  var old=net.minecraft.src.ItemStack.of(drop.item);if(!dirtyCheckCanStore(w,x,y,z,old))return false;
  int before=old.stackSize;boolean full=storeItem(w,x,y,z,old);
  if(old.stackSize<before)drop.item.stackSize=old.stackSize;                                            
  if(full&&drop.item.stackSize==0){drop.remove();try{Class.forName("BlockConveyor",false,LegacyClassLoader.sharedOrNull()).getMethod("soundEffectChest",World.class,int.class,int.class,int.class).invoke(null,w,x,y,z);}catch(ReflectiveOperationException ignored){}return true;}return false;
 }
 public static void dispenseItemFromFurnace(World w,int x,int y,int z,int tx,int ty,int tz){if(isFurnaceAt(w,x,y,z))eject(w,stock(w,x,y,z),2,tx,ty,tz);}
 public static void dispenseItemFromChestOrDispenser(World w,int x,int y,int z,int tx,int ty,int tz){if(!isChestOrDispenserAt(w,x,y,z))return;var c=stock(w,x,y,z);if(c==null)return;for(int slot=0;slot<c.getContainerSize();slot++)if(valid(c.getItem(slot))){eject(w,c,slot,tx,ty,tz);return;}}
 private static void eject(World w,Container c,int slot,int x,int y,int z){
  if(!auth(w)||c==null)return;
  synchronized(c){var s=c.getItem(slot);if(!valid(s))return;var entity=new EntityItem(w,x+.5,y+.5,z+.5,s.copy());entity.xd=entity.yd=entity.zd=0;
   if(w.entityJoinedWorld(entity))c.setItem(slot,null);}
 }
 private static ItemStack[] snapshot(net.minecraft.src.IInventory inv,int start,int count){var out=new ItemStack[count];for(int i=0;i<count;i++){var s=core(inv.getStackInSlot(i+start));out[i]=s==null?null:s.copy();}return out;}
 private static void commit(net.minecraft.src.IInventory inv,ItemStack[] a){for(int i=0;i<a.length;i++)inv.setInventorySlotContents(i,a[i]==null?null:net.minecraft.src.ItemStack.of(a[i]));}
 private static int distribute(ItemStack[] working,ItemStack[] templates,ItemStack offered){
  int remaining=offered.stackSize;
  while(remaining>0){int selected=-1,lowest=Integer.MAX_VALUE;
   for(int i=0;i<9;i++){var template=templates[i];var old=working[i];if(!fits(template,offered))continue;
    int amount=old==null?0:old.stackSize;
    if((old==null||sameType(old,offered))&&amount<Math.min(64,offered.getMaxStackSize())&&amount<lowest){lowest=amount;selected=i;}
   }
   if(selected<0)break;
   var old=working[selected];if(old==null){working[selected]=offered.copy();working[selected].stackSize=1;}else old.stackSize++;
   remaining--;
  }return remaining;
 }
 public static boolean insertStackIntoACT(World w,int x,int y,int z,net.minecraft.src.ItemStack input){
  if(!auth(w))return false;var inv=act(w,x,y,z);var offered=core(input);if(!canACT(inv)||busy(inv)||!valid(offered))return false;
  synchronized(inv){var working=snapshot(inv,0,9);var template=snapshot(inv,9,9);int rem=distribute(working,template,offered);if(rem<offered.stackSize){commit(inv,working);net.minecraft.src.ItemStack.legacyStackCount(input,rem);}return rem==0;}
 }
 public static void reorderACT(World w,int x,int y,int z){
  if(!auth(w))return;var inv=act(w,x,y,z);if(!canACT(inv)||busy(inv))return;
  synchronized(inv){var original=snapshot(inv,0,9);var template=snapshot(inv,9,9);var working=new ItemStack[9];
   for(var s:original)if(s!=null&&distribute(working,template,s)!=0)return;                                                                      
   commit(inv,working);
  }
 }
 private static final class DummyMenu extends MenuAbstract{
  public IntList getMoveSlots(InventoryAction action,Slot slot,int index,Player player){return new IntArrayList();}
  public IntList getTargetSlots(InventoryAction action,Slot slot,int index,Player player){return new IntArrayList();}
  public boolean stillValid(Player player){return false;}
  public void slotsChanged(Container container){}
 }
 private static ContainerCrafting grid(ItemStack[] source){var grid=new ContainerCrafting(new DummyMenu(),3,3);for(int i=0;i<9;i++)grid.setItem(i,source[i]==null?null:source[i].copy());return grid;}
 private static ItemStack[] gridItems(ContainerCrafting grid){var a=new ItemStack[9];for(int i=0;i<9;i++){var s=grid.getItem(i);a[i]=s==null?null:s.copy();}return a;}
 private static boolean sameGrid(ItemStack[] a,ItemStack[] b){for(int i=0;i<a.length;i++)if(a[i]==null?b[i]!=null:b[i]==null||!sameType(a[i],b[i])||a[i].stackSize!=b[i].stackSize)return false;return true;}
 public static void doCrafting(World w,int x,int y,int z){
  if(!auth(w)||Registries.RECIPES==null)return;var inv=act(w,x,y,z);if(!canACT(inv)||busy(inv))return;
  synchronized(inv){try{
    var template=grid(snapshot(inv,9,9));var recipe=Registries.RECIPES.findMatchingCraftingRecipe(template);if(recipe==null)return;
    var target=recipe.getCraftingResult(template);if(!valid(target))return;
                                                                             
                                                                             
    for(int batch=0;batch<576;batch++){
     var original=snapshot(inv,0,9);var working=grid(original);int total=0;
     for(int i=0;i<64;i++){
      var selected=Registries.RECIPES.findMatchingCraftingRecipe(working);if(selected==null)break;
      var result=selected.getCraftingResult(working);if(!valid(result)||!sameType(result,target)||result.stackSize!=target.stackSize||total+result.stackSize>target.getMaxStackSize())break;
      var before=gridItems(working);selected.onCraftResult(working);var after=gridItems(working);if(sameGrid(before,after))return;
      for(var s:after)if(s!=null&&(!valid(s)||s.stackSize>Math.min(64,s.getMaxStackSize())))return;
      total+=result.stackSize;
     }
     if(total<=0)return;
     var out=target.copy();out.stackSize=total;int meta=w.getBlockData(pos(x,y,z));int dx=meta==1?-1:meta==3?1:0,dz=meta==0?1:meta==2?-1:0;double speed=.05+w.rand.nextDouble()*.02;
     var entity=new EntityItem(w,x+dx*.6+.5,y+.2,z+dz*.6+.5,out);entity.xd=dx*speed;entity.yd=.05;entity.zd=dz*speed;
     if(!w.entityJoinedWorld(entity))return;
     try{commit(inv,gridItems(working));}catch(RuntimeException e){entity.remove();commit(inv,original);throw e;}
    }
  }catch(RuntimeException|LinkageError failure){Logger.warn("[Conveyor] native ACT refused "+failure);}}
 }
}
