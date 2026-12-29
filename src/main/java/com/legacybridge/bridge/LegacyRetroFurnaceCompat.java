package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.src.ItemStack;

public final class LegacyRetroFurnaceCompat {
 private static final String SELF="com/legacybridge/bridge/LegacyRetroFurnaceCompat", BLOCK="net/minecraft/src/Block", WORLD="net/minecraft/core/world/World", TILE="net/minecraft/core/block/entity/TileEntity", FURNACE=TILE+"Furnace", LEGACY_TILE="net/minecraft/src/TileEntity", STACK="net/minecraft/src/ItemStack", CORE_STACK="net/minecraft/core/item/ItemStack", BASE="io/github/comodo811/retroblocks/block/", TE=BASE+"RetroFurnaceBlockEntity", RB=BASE+"RetroFurnaceBlock", TEMPLATE="net/modificationstation/stationapi/api/template/block/TemplateFurnaceBlock", STORAGE="net/modificationstation/stationapi/api/template/block/TemplateOreStorageBlock", FUEL="net/modificationstation/stationapi/api/recipe/FuelRegistry", REF="net/modificationstation/stationapi/api/registry/RegistryEntry$Reference";
 private static final String RETRO_HASH="0bc2a610e7ad995f36bad88cf0d98f292b128d7f55dfd3972a08c55d87306704", STATION_HASH="2f398b25df588026bc9a53d3fcca7e55a449e5aeda670023f3ccd6acab2a1978";
 private static boolean verified(java.io.File source,long size,String hash){
  if(source==null||source.length()!=size)return false;
  try(var in=java.nio.file.Files.newInputStream(source.toPath())){var digest=java.security.MessageDigest.getInstance("SHA-256");byte[] buffer=new byte[65536];long seen=0;for(int n;(n=in.read(buffer))!=-1;){seen+=n;if(seen>size)return false;digest.update(buffer,0,n);}return seen==size&&hash.equals(java.util.HexFormat.of().formatHex(digest.digest()));}
  catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
 }
 public static boolean verifiedRetroPresent(){return BabricBridge.detect().stream().anyMatch(m->"retroblocks".equals(m.id)&&verified(m.jar,57080L,RETRO_HASH));}
 public static boolean verifiedStationPresent(){return BabricBridge.detect().stream().anyMatch(m->"stationapi".equals(m.id)&&verified(m.jar,32652740L,STATION_HASH));}
 private static String t(String n){return "L"+n+";";}
 private static void helper(MethodInsnNode c,String name,String desc){c.setOpcode(Opcodes.INVOKESTATIC);c.owner=SELF;c.name=name;c.desc=desc;c.itf=false;}
 private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
 public static byte[] transform(byte[] raw,boolean template,boolean source){
  ClassReader r=new ClassReader(raw);String name=r.getClassName();if(!(template&&(name.equals(TEMPLATE)||name.equals(STORAGE)||name.equals(FUEL)))&&!(source&&(name.equals(TE)||name.equals(RB))))return raw;
  ClassNode n=new ClassNode();r.accept(n,0);int changes=0;
  if(name.equals(TE)){if(!n.superName.equals("net/minecraft/src/hook/TileEntityHook"))throw new IllegalStateException("Unexpected source furnace base");n.superName=FURNACE;}
  for(MethodNode m:n.methods){
   if(name.equals(RB)&&m.name.equals("lb$getBlockEntityShim")){m.name="getBlockEntity";m.access=(m.access&~Opcodes.ACC_PROTECTED)|Opcodes.ACC_PUBLIC;changes++;}
   for(AbstractInsnNode i:m.instructions.toArray()){
    if(name.equals(RB)&&m.name.equals("updateLitState")){
     if(i instanceof FrameNode f){if(f.local!=null)f.local.replaceAll(x->LEGACY_TILE.equals(x)?TILE:x);if(f.stack!=null)f.stack.replaceAll(x->LEGACY_TILE.equals(x)?TILE:x);}
    }
    if(i instanceof FieldInsnNode f&&name.equals(TE)&&f.owner.equals(TE)&&f.desc.equals("I")){
      String mapped=switch(f.name){case "furnaceBurnTime"->"currentBurnTime";case "furnaceCookTime"->"currentCookTime";case "currentItemBurnTime"->"maxBurnTime";default->null;};if(mapped!=null){f.owner=FURNACE;f.name=mapped;changes++;}
    }
    if(!(i instanceof MethodInsnNode c))continue;
    if(name.equals(TEMPLATE)&&m.name.equals("<init>")&&c.owner.equals(BLOCK)&&c.name.equals("<init>")&&c.desc.equals("(IZ)V")){
      m.instructions.set(prior(c),new FieldInsnNode(Opcodes.GETSTATIC,"net/minecraft/src/Material","rock","Lnet/minecraft/src/Material;"));c.desc="(ILnet/minecraft/src/Material;)V";
      InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new InsnNode(Opcodes.ICONST_1));p.add(new FieldInsnNode(Opcodes.PUTFIELD,BLOCK,"blockIsContainer","Z"));p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new IntInsnNode(Opcodes.BIPUSH,45));p.add(new FieldInsnNode(Opcodes.PUTFIELD,BLOCK,"blockIndexInTexture","I"));m.instructions.insert(c,p);changes++;
    }else if(name.equals(STORAGE)&&m.name.equals("<init>")&&c.owner.equals(BLOCK)&&c.name.equals("<init>")&&c.desc.equals("(II)V")){
      m.instructions.insertBefore(c,new FieldInsnNode(Opcodes.GETSTATIC,"net/minecraft/src/Material","iron","Lnet/minecraft/src/Material;"));c.desc="(IILnet/minecraft/src/Material;)V";changes++;
    }else if(name.equals(FUEL)&&m.name.equals("getFuelTime")&&((c.owner.equals(STACK)&&c.name.equals("getRegistryEntry"))||(c.owner.equals(FUEL)&&c.name.equals("lb$stationItemRegistryEntry")&&c.desc.equals("(Ljava/lang/Object;)"+t(REF))))){
      boolean alreadyBridged=c.owner.equals(FUEL);
      if(!alreadyBridged){m.instructions.insertBefore(c,new LdcInsnNode(Type.getObjectType(FUEL)));helper(c,"sourceItemEntry","("+t(STACK)+"Ljava/lang/Class;)Ljava/lang/Object;");}
      InsnList guard=new InsnList();if(!alreadyBridged)guard.add(new TypeInsnNode(Opcodes.CHECKCAST,REF));LabelNode known=new LabelNode();guard.add(new InsnNode(Opcodes.DUP));guard.add(new JumpInsnNode(Opcodes.IFNONNULL,known));guard.add(new InsnNode(Opcodes.POP));guard.add(new InsnNode(Opcodes.ICONST_0));guard.add(new InsnNode(Opcodes.IRETURN));guard.add(known);guard.add(new FrameNode(Opcodes.F_SAME1,0,null,1,new Object[]{REF}));m.instructions.insert(c,guard);changes++;
    }else if(name.equals(TE)){
      if(c.owner.equals("net/minecraft/src/hook/TileEntityHook")&&c.name.equals("<init>")){c.owner=FURNACE;changes++;}
      else if(c.owner.equals(FUEL)&&c.name.equals("getFuelTime")){m.instructions.insertBefore(c,new LdcInsnNode(Type.getObjectType(FUEL)));helper(c,"fuelTime","("+t(STACK)+"Ljava/lang/Class;)I");changes++;}
      else if(c.owner.equals(TE)&&c.name.equals("getStackInSlot")&&c.desc.equals("(I)"+t(STACK))){helper(c,"stack","("+t(FURNACE)+"I)"+t(STACK));changes++;}
      else if(c.owner.equals(TE)&&c.name.equals("setInventorySlotContents")){helper(c,"setStack","("+t(FURNACE)+"I"+t(STACK)+")V");changes++;}
      else if(c.owner.equals(TE)&&c.name.equals("getInventoryStackLimit")){c.owner=FURNACE;c.name="getMaxStackSize";changes++;}
      else if(c.owner.equals(TE)&&c.name.equals("onInventoryChanged")){c.owner=TILE;c.name="setChanged";changes++;}
      else if(c.owner.equals("net/minecraft/src/FurnaceRecipes")&&c.name.equals("getSmeltingResult")&&c.desc.equals("(I)"+t(STACK))){AbstractInsnNode field=prior(c),get=prior(field);if(!(field instanceof FieldInsnNode f&&f.name.equals("shiftedIndex"))||!(get instanceof MethodInsnNode g&&g.name.equals("getItem")))throw new IllegalStateException("Unexpected source recipe expression");m.instructions.remove(field);m.instructions.remove(get);c.desc="("+t(STACK)+")"+t(STACK);changes++;}
    }else if(name.equals(RB)){
      if(m.name.equals("updateLitState")&&c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.name.equals("getBlockTileEntity")){c.owner="com/legacybridge/bridge/LegacyNativeTileAccess";c.name="getNative";c.desc="("+t(WORLD)+"III)"+t(TILE);changes++;}
      else if(m.name.equals("updateLitState")&&c.owner.equals(LEGACY_TILE)&&c.name.equals("validate")){c.owner=TILE;changes++;}
      else if(c.owner.equals(FURNACE)&&c.name.equals("getSizeInventory")){c.name="getContainerSize";changes++;}
      else if(c.owner.equals(FURNACE)&&c.name.equals("getStackInSlot")){helper(c,"stack","("+t(FURNACE)+"I)"+t(STACK));changes++;}
      else if(m.name.equals("onBlockRemoval")&&c.owner.equals(STACK)&&c.name.equals("<init>")&&c.desc.equals("(III)V")){
        AbstractInsnNode end=prior(c),load=prior(end),count=prior(load),field=prior(count),old=prior(field),dup=prior(old),start=prior(dup);
        if(!(start instanceof TypeInsnNode type&&type.desc.equals(STACK))||!(old instanceof VarInsnNode a&&a.var==7)||!(count instanceof VarInsnNode b&&b.var==11))throw new IllegalStateException("Unexpected source drop expression");
        InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,7));p.add(new VarInsnNode(Opcodes.ILOAD,11));p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"dropStack","("+t(STACK)+"I)"+t(CORE_STACK),false));m.instructions.insertBefore(start,p);
        for(AbstractInsnNode x=start;x!=c;){AbstractInsnNode next=x.getNext();if(x.getOpcode()>=0)m.instructions.remove(x);x=next;}m.instructions.remove(c);changes++;
      }else if(m.name.equals("onBlockRemoval")&&c.owner.equals("net/minecraft/core/entity/EntityItem")&&c.name.equals("<init>")&&c.desc.endsWith(t(STACK)+")V")){c.desc=c.desc.replace(t(STACK),t(CORE_STACK));changes++;}
    }
   }
   if(name.equals(RB)&&m.name.equals("updateLitState")&&m.localVariables!=null)for(var v:m.localVariables)if(v.desc.equals(t(LEGACY_TILE)))v.desc=t(TILE);
  }
  if(changes==0)throw new IllegalStateException("No exact source furnace changes "+name);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);return writer.toByteArray();
 }
 public static ItemStack stack(TileEntityFurnace tile,int slot){return ItemStack.ofLiveInventory(tile.getItem(slot),tile::setChanged);}
 public static void setStack(TileEntityFurnace tile,int slot,ItemStack stack){tile.setItem(slot,stack==null?null:stack.toCore());}
 public static net.minecraft.core.item.ItemStack dropStack(ItemStack stack,int count){var out=stack.toCore();out.stackSize=count;return out;}
 public static Object sourceItemEntry(ItemStack stack,Class<?> sourceFuel){
  if(stack==null||stack.getItem()==null)return null;
  try{
   ClassLoader loader=sourceFuel.getClassLoader();


   Class<?> registry=Class.forName("net.modificationstation.stationapi.api.registry.ItemRegistry",true,loader);
   return registry.getMethod("getEntry",Object.class).invoke(registry.getField("INSTANCE").get(null),stack.getItem());
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original source item registry unavailable",e);}
 }
 public static int fuelTime(ItemStack stack,Class<?> sourceFuel){
  if(stack==null)return 0;int source=0;ClassLoader old=Thread.currentThread().getContextClassLoader();
  try{Thread.currentThread().setContextClassLoader(sourceFuel.getClassLoader());
   source=(Integer)sourceFuel.getMethod("getFuelTime",ItemStack.class).invoke(null,stack);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original source fuel lookup failed",e);}finally{Thread.currentThread().setContextClassLoader(old);}
  if(source>0)return source;
  var physical=stack.toCore();return physical==null?0:net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(physical);
 }
 public static void registerSourceTile(ClassLoader shared,java.util.List<BabricBridge.BabricMod> ordered)throws ReflectiveOperationException,java.io.IOException{
  var retro=ordered.stream().filter(m->"retroblocks".equals(m.id)&&m.jar!=null&&m.jar.length()==57080L).findFirst().orElse(null);
  if(retro==null||!retro.successful.contains("stationapi:event_bus:io.github.comodo811.retroblocks.events.init.BlockEntityListener")||!verified(retro.jar,57080L,RETRO_HASH)||!verifiedStationPresent())return;
  Class<?> tile=Class.forName(TE.replace('/','.'),false,shared);if(!TileEntityFurnace.class.isAssignableFrom(tile))throw new IllegalStateException("Original RetroBlocks furnace not natively typed");
  Class<?> event=Class.forName("net.modificationstation.stationapi.api.event.block.entity.BlockEntityRegisterEvent",true,shared),listener=Class.forName("io.github.comodo811.retroblocks.events.init.BlockEntityListener",true,shared);
  var owner=com.legacybridge.BridgeRuntime.ownerOfClass(tile.getName());if(owner==null||!"retroblocks".equals(owner.id))throw new IllegalStateException("Source tile owner missing");
  java.util.concurrent.atomic.AtomicBoolean registered=new java.util.concurrent.atomic.AtomicBoolean();
  java.util.function.BiConsumer<Class<?>,String> register=(type,id)->{if(type!=tile||!"retroblocks:retro_furnace".equals(id)||!registered.compareAndSet(false,true))throw new IllegalStateException("Unexpected exact source tile registration "+id);com.legacybridge.BridgeRuntime.registry().registerTileEntity(owner,type,id);};
  var builderMethod=event.getMethod("builder");Object builder=builderMethod.invoke(null);Class<?> builderType=builderMethod.getReturnType();
  builderType.getMethod("register",java.util.function.BiConsumer.class).invoke(builder,register);Object sourceEvent=builderType.getMethod("build").invoke(builder);
  listener.getMethod("registerBlockEntity",event).invoke(listener.getConstructor().newInstance(),sourceEvent);
  if(!registered.get())throw new IllegalStateException("Exact source tile listener did not register");
 }

}
