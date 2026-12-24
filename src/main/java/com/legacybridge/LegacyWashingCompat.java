package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.lang.reflect.*;
import java.security.MessageDigest;
import com.mojang.nbt.tags.*;
import net.minecraft.src.ItemStack;

                                                                         
                                                                         
                                                               
public final class LegacyWashingCompat {
 private static final String SELF="com/legacybridge/LegacyWashingCompat",STACK="Lnet/minecraft/src/ItemStack;",TAG="Lcom/mojang/nbt/tags/CompoundTag;";
 private static final String NATIVE="llNativeStack",POWER="LLWashingPower",RECIPE="LLWashingRecipe";
 private static final Map<String,String> EXACT=Map.of("TileEntityWashingmachine","21f4a3ceaa9331bfb8e25c9fd16039e8da861b476d77f4ec7ec61c0b672abef0",
 "BlockWashingmachine","0e4db2e48e01b788539987feabac258b5c4647fae6bfffd8d8b9c24a9b82c39e",
 "ContainerWashingmachine","15da49065ce78153d46196bf687883f2fa9eb8b3599f1d64b5cf14e219a8765d",
 "GuiWashingmachine","a53f90adfd6fca88cb30194391ab81f6b3ed924099785da5e7dd7ed9a350533f");
 public static String match(byte[] bytes){
  try{String n=new ClassReader(bytes).getClassName(),h=EXACT.get(n);return h!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?n:null;}
  catch(Exception e){return null;}
 }
 public static boolean block(Object shim){
  if(shim==null||!shim.getClass().getName().equals("BlockWashingmachine"))return false;
  try{var owner=BridgeRuntime.ownerOfClass("BlockWashingmachine");if(owner==null)return false;
    try(var zip=new java.util.zip.ZipFile(owner.jar);var in=zip.getInputStream(zip.getEntry(owner.classRoot+"BlockWashingmachine.class"))){return "BlockWashingmachine".equals(match(in.readAllBytes()));}}
  catch(Exception e){return false;}
 }
 private static void wrapper(ClassNode n,MethodNode original,String helper,String extra){
  String old=original.name;original.name="ll$washing$"+old;
  var m=new MethodNode(Opcodes.ACC_PUBLIC,old,original.desc,null,null);
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));if(!extra.isEmpty())m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,"(Ljava/lang/Object;"+extra+")V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(m);
 }
 public static byte[] remapMapped(byte[] bytes,String name){
  try{
   ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);int count=0;
   for(MethodNode m:new ArrayList<>(n.methods)){
    if(name.equals("TileEntityWashingmachine")){
     if(m.name.equals("tick")&&m.desc.equals("()V")){
      int fuel=0,outputs=0;
      for(AbstractInsnNode ins:m.instructions.toArray()){
       if(ins instanceof FieldInsnNode f&&f.owner.equals("net/minecraft/src/ItemStack")&&f.name.equals("itemID")&&ins.getNext() instanceof FieldInsnNode next&&next.owner.equals("mod_Washingmachine")&&(next.name.equals("soapred")||next.name.equals("soapyellow"))){
        m.instructions.set(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"fuelId","("+STACK+")I",false));fuel++;
       }
       if(ins instanceof MethodInsnNode call&&call.owner.equals(n.name)&&call.name.equals("setInventorySlotContents")&&call.desc.equals("(I"+STACK+")V")){
        call.setOpcode(Opcodes.INVOKESTATIC);call.owner=SELF;call.name="storeRepair";call.desc="(Ljava/lang/Object;I"+STACK+")V";call.itf=false;outputs++;
       }
      }
      if(fuel!=2||outputs!=2)return bytes;wrapper(n,m,"tick","");count++;
     }else if(m.name.equals("readAdditionalData")&&m.desc.equals("("+TAG+")V")){wrapper(n,m,"read",TAG);count++;}
     else if(m.name.equals("writeAdditionalData")&&m.desc.equals("("+TAG+")V")){wrapper(n,m,"write",TAG);count++;}
     else if(m.name.equals("setInventorySlotContents")&&m.desc.equals("(I"+STACK+")V")||m.name.equals("decrStackSize")&&m.desc.equals("(II)"+STACK)){
      m.access|=Opcodes.ACC_SYNCHRONIZED;
      for(AbstractInsnNode ins:m.instructions.toArray())if(ins.getOpcode()==Opcodes.RETURN||ins.getOpcode()==Opcodes.ARETURN){
       m.instructions.insertBefore(ins,new VarInsnNode(Opcodes.ALOAD,0));m.instructions.insertBefore(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"inventoryChanged","(Ljava/lang/Object;)V",false));
      }
      count++;
     }
    }else if(name.equals("BlockWashingmachine")&&m.name.equals("onBlockRemoval")){
      for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode ctor&&ctor.owner.equals("net/minecraft/src/ItemStack")&&ctor.name.equals("<init>")&&ctor.desc.equals("(III)V")){
       AbstractInsnNode damage=ins.getPrevious(),src2=damage.getPrevious(),amount=src2.getPrevious(),id=amount.getPrevious(),src1=id.getPrevious(),dup=src1.getPrevious(),alloc=dup.getPrevious();
       if(!(damage instanceof MethodInsnNode d)||!d.name.equals("getItemDamage")||!(src1 instanceof VarInsnNode a)||!(src2 instanceof VarInsnNode b)||a.var!=b.var||!(amount instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ILOAD||!(id instanceof FieldInsnNode f)||!f.name.equals("itemID")||dup.getOpcode()!=Opcodes.DUP||!(alloc instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW)continue;
       m.instructions.insertBefore(alloc,new VarInsnNode(Opcodes.ALOAD,a.var));m.instructions.insertBefore(alloc,new VarInsnNode(Opcodes.ILOAD,v.var));
       m.instructions.insertBefore(alloc,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"copyDrop","("+STACK+"I)"+STACK,false));
       for(AbstractInsnNode x:new AbstractInsnNode[]{alloc,dup,src1,id,amount,src2,damage,ins})m.instructions.remove(x);count++;
      }
    }
   }
   if(name.equals("ContainerWashingmachine")){
    String d="(IIZLnet/minecraft/core/entity/player/Player;)"+STACK;
    var base=new MethodNode(Opcodes.ACC_PUBLIC,"ll$washBaseClick",d,null,null);
    base.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));base.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));base.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
    base.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,n.superName,"slotClick",d,false));base.instructions.add(new InsnNode(Opcodes.ARETURN));n.methods.add(base);
    var click=new MethodNode(Opcodes.ACC_PUBLIC,"slotClick",d,null,null);
    click.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));click.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));click.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
    click.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"menuClick","(Lnet/minecraft/src/Container;IIZLnet/minecraft/core/entity/player/Player;)"+STACK,false));click.instructions.add(new InsnNode(Opcodes.ARETURN));n.methods.add(click);count++;
   }
   if(name.equals("GuiWashingmachine")){
    var close=new MethodNode(Opcodes.ACC_PUBLIC,"onGuiClosed","()V",null,null);
    close.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));close.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"closeGui","(Ljava/lang/Object;)V",false));close.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(close);count++;
   }
   if(count!=(name.equals("TileEntityWashingmachine")?5:1)){Logger.warn("[Washing] exact hook sites rejected "+name+" "+count);return bytes;}
   ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[Washing] exact hook failed "+e);return bytes;}
 }
 private static Field field(Class<?> c,String name)throws ReflectiveOperationException{var f=c.getDeclaredField(name);f.setAccessible(true);return f;}
 private record Layout(Field recipes,Field current,Field progress,Field power,Field time,Method tick,Method read,Method write){}
 private static final ClassValue<Layout> LAYOUT=new ClassValue<>(){
  @Override protected Layout computeValue(Class<?> c){try{return new Layout(field(c,"washing"),field(c,"currentwashing"),field(c,"washingProgress"),field(c,"washingPowerRemaining"),field(c,"washingTimeForItem"),c.getMethod("ll$washing$tick"),c.getMethod("ll$washing$readAdditionalData",CompoundTag.class),c.getMethod("ll$washing$writeAdditionalData",CompoundTag.class));}catch(Exception e){throw new IllegalStateException(e);}}
 };
 private static ItemStack from(Object recipe)throws ReflectiveOperationException{return (ItemStack)recipe.getClass().getField("washingFrom").get(recipe);}
 private static ItemStack to(Object recipe)throws ReflectiveOperationException{return (ItemStack)recipe.getClass().getField("washingTo").get(recipe);}
 private static int needed(Object recipe)throws ReflectiveOperationException{return recipe.getClass().getField("washingPowerNeeded").getInt(recipe);}
 private static net.minecraft.core.item.ItemStack nativeOf(ItemStack s){return s==null?null:s.toCore();}
 private static boolean valid(Object recipe,ItemStack stack)throws ReflectiveOperationException{
  if(recipe==null||stack==null||stack.stackSize!=1)return false;
  var nativeStack=nativeOf(stack);var a=nativeOf(from(recipe));var b=nativeOf(to(recipe));
  return nativeStack!=null&&a!=null&&b!=null&&nativeStack.getItem()==a.getItem()&&a.getItem()==b.getItem()
      &&nativeStack.getItem() instanceof net.minecraft.core.item.ItemArmor;                                        
 }
 private static void clear(Object tile,Layout l)throws ReflectiveOperationException{l.current.set(tile,null);l.progress.setInt(tile,0);l.time.setInt(tile,0);}
 private static net.minecraft.src.IInventory inventory(Object tile){return (net.minecraft.src.IInventory)tile;}
 public static int fuelId(ItemStack s){
  try{var core=nativeOf(s);if(core==null||core.stackSize<=0||!core.getData().getValues().isEmpty())return -1;
   var c=Class.forName("mod_Washingmachine",false,LegacyClassLoader.sharedOrNull());
   return core.getItem()==c.getField("soapred").get(null)||core.getItem()==c.getField("soapyellow").get(null)?s.itemID:-1;
  }catch(Exception e){return -1;}
 }
 public static void storeRepair(Object tile,int slot,ItemStack ignored){
  try{
   Layout l=LAYOUT.get(tile.getClass());var inv=inventory(tile);Object recipe=l.current.get(tile);var input=inv.getStackInSlot(0);
   if(slot!=2||inv.getStackInSlot(2)!=null||!valid(recipe,input))throw new IllegalStateException("Unsafe original washing output");
   var core=nativeOf(input).copy();core.stackSize=1;core.setMetadata(to(recipe).getItemDamage());
   inv.setInventorySlotContents(slot,ItemStack.of(core));
  }catch(Exception e){throw new IllegalStateException("Original washing output rejected",e);}
 }
 private static boolean conflicting(ItemStack a,ItemStack b){
  if(a==null||b==null||!a.isItemEqual(b))return false;
  var x=nativeOf(a);var y=nativeOf(b);
  return x==null||y==null||x.getItem()!=y.getItem()||!Objects.equals(x.getData(),y.getData());
 }
 private static boolean playerMergeConflict(net.minecraft.src.InventoryPlayer inventory,ItemStack stack){
  if(inventory==null||stack==null||inventory.core()==null)return false;
  var offered=nativeOf(stack);if(offered==null||offered.getMaxStackSize()<=1)return false;
  for(var other:inventory.core().mainInventory)if(other!=null&&other.getItem()==offered.getItem()&&other.getMetadata()==offered.getMetadata()&&!Objects.equals(other.getData(),offered.getData()))return true;
  return false;
 }
 public static ItemStack menuClick(net.minecraft.src.Container menu,int index,int button,boolean shift,net.minecraft.core.entity.player.Player player){
  if(player==null)return null;
  try{
   Object tile=field(menu.getClass(),"Washingmachine").get(menu);
   synchronized(tile){
    var inv=menu.containerPlayerView();if(inv==null)inv=net.minecraft.src.InventoryPlayer.viewOf(player);
    var slot=menu.getSlot(index);var carried=inv==null?null:inv.getCarried();
    if(shift){if(slot!=null&&!(slot.inventory instanceof net.minecraft.src.InventoryPlayer)&&playerMergeConflict(inv,slot.getStack()))return null;}
    else if(button==0||button==1){
      if(slot!=null&&conflicting(carried,slot.getStack()))return null;
      if(slot==null&&carried!=null){returnCursor(inv);return null;}
    }
    return (ItemStack)menu.getClass().getMethod("ll$washBaseClick",int.class,int.class,boolean.class,net.minecraft.core.entity.player.Player.class).invoke(menu,index,button,shift,player);
   }
  }catch(ReflectiveOperationException e){Logger.warn("[Washing] menu click rejected "+e);return null;}
 }
                                                                          
                                                                                
                                                                                    
 public static void closeGui(Object gui){
  try{
   var container=(net.minecraft.src.Container)gui.getClass().getField("inventorySlots").get(gui);
   var view=container==null?null:container.containerPlayerView();if(view==null||view.core()==null)return;
   returnCursor(view);
  }catch(Exception e){Logger.warn("[Washing] close cursor retained "+e);}
 }
 private static void returnCursor(net.minecraft.src.InventoryPlayer view){
  if(view==null||view.core()==null)return;
  var held=view.getCarried();var core=nativeOf(held);if(core==null)return;
  var inventory=view.core();
  try{inventory.insertItem(core,false);}finally{
                                                                             
   view.setCarried(core.stackSize>0?ItemStack.of(core):null);
  }
  if(core.stackSize<=0)return;
  var player=inventory.player;if(player.world==null||player.world.isClientSide)return;
  var drop=new net.minecraft.core.entity.EntityItem(player.world,player.x,player.y+.5,player.z,core.copy());
  if(player.world.entityJoinedWorld(drop))view.setCarried(null);
 }
 public static void inventoryChanged(Object obj){
  if(obj instanceof net.minecraft.src.TileEntity tile&&tile.worldObj!=null&&!tile.worldObj.isClientSide)tile.setChanged();
 }
 private static int originalRawId(int id){return id==2222||id==2223||id==2224?id+256:id;}
 private static int llRawId(int id){return id==2478||id==2479||id==2480?id-256:id;}
 private static boolean ownItem(net.minecraft.core.item.Item item){
  try{var c=Class.forName("mod_Washingmachine",false,LegacyClassLoader.sharedOrNull());
   return item==c.getField("soapred").get(null)||item==c.getField("soapyellow").get(null)||item==c.getField("Barrel").get(null);
  }catch(Exception e){return false;}
 }
 public static ItemStack copyDrop(ItemStack stack,int count){var copy=stack.copy();copy.stackSize=count;return copy;}
 public static void tick(Object obj){
  if(!(obj instanceof net.minecraft.src.TileEntity tile)||tile.worldObj==null||tile.worldObj.isClientSide)return;
  synchronized(obj){try{
    var l=LAYOUT.get(obj.getClass());var inv=inventory(obj);Object recipe=l.current.get(obj);
    if(recipe!=null&&!valid(recipe,inv.getStackInSlot(0))){clear(obj,l);tile.setChanged();}
    else if(recipe!=null&&inv.getStackInSlot(2)!=null)return;                                                           
    int oldP=l.power.getInt(obj),oldT=l.progress.getInt(obj);Object old=l.current.get(obj);
    l.tick.invoke(obj);
    recipe=l.current.get(obj);if(recipe!=null&&!valid(recipe,inv.getStackInSlot(0)))clear(obj,l);
    if(oldP!=l.power.getInt(obj)||oldT!=l.progress.getInt(obj)||old!=l.current.get(obj))tile.setChanged();
  }catch(ReflectiveOperationException e){Logger.warn("[Washing] tick rejected "+e);}}
 }
 public static void write(Object obj,CompoundTag tag){
  synchronized(obj){try{
    var l=LAYOUT.get(obj.getClass());l.write.invoke(obj,tag);
    tag.putInt(POWER,l.power.getInt(obj));var recipes=(List<?>)l.recipes.get(null);tag.putInt(RECIPE,recipes.indexOf(l.current.get(obj)));
    var items=tag.getList("Items");var inv=inventory(obj);
    for(int i=0;i<items.tagCount();i++)if(items.tagAt(i) instanceof CompoundTag row){
     int slot=row.getByte("Slot")&255;var stack=slot<3?inv.getStackInSlot(slot):null;var core=nativeOf(stack);
     if(core!=null&&core.getItem()!=null&&core.stackSize>0){
      if(core.stackSize<=127)row.putByte("Count",(byte)core.stackSize);
      if(ownItem(core.getItem()))row.putShort("id",(short)originalRawId(stack.itemID));
                                                                                             
      row.putCompound(NATIVE,core.writeToNBT(new CompoundTag()));
     }
    }
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original washing save",e);}}
 }
 public static void read(Object obj,CompoundTag tag){
  synchronized(obj){try{
    var l=LAYOUT.get(obj.getClass());var copy=tag.clone();var items=copy.getList("Items");
    for(int i=0;i<items.tagCount();i++)if(items.tagAt(i) instanceof CompoundTag row&&row.getTagOrDefault("Count",null) instanceof ByteTag){
      row.putShort("Count",(short)row.getByte("Count"));
                                                                     
                                                                   
      row.putShort("id",(short)llRawId(row.getShort("id")));
    }
    l.read.invoke(obj,copy);var inv=inventory(obj);
    for(int i=0;i<items.tagCount();i++)if(items.tagAt(i) instanceof CompoundTag row){
     int slot=row.getByte("Slot")&255;
     if(slot<3&&row.getTagOrDefault(NATIVE,null) instanceof CompoundTag ext){
      var core=net.minecraft.core.item.ItemStack.readItemStackFromNbt(ext);
      if(core!=null&&core.getItem()!=null&&core.stackSize==row.getShort("Count")&&(short)core.getMetadata()==row.getShort("Damage"))inv.setInventorySlotContents(slot,ItemStack.of(core));
     }
    }
    int power=tag.getIntegerOrDefault(POWER,0);l.power.setInt(obj,power>=0&&power<=250?power:0);
    var recipes=(List<?>)l.recipes.get(null);Object selected=null;
    int index=tag.getIntegerOrDefault(RECIPE,-1),progress=l.progress.getInt(obj),time=l.time.getInt(obj);
    if(index>=0&&index<recipes.size())selected=recipes.get(index);
    else if(progress>0&&time>0)for(Object recipe:recipes)if(valid(recipe,inv.getStackInSlot(0))&&needed(recipe)==time){selected=recipe;break;}
    if(selected!=null&&valid(selected,inv.getStackInSlot(0))&&time==needed(selected)&&progress>=0&&progress<time)l.current.set(obj,selected);else clear(obj,l);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original washing load",e);}}
 }
}
