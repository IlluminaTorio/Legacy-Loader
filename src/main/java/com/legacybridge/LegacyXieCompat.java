package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;


public final class LegacyXieCompat {
 private static final Map<String,String> HASHES=Map.ofEntries(
 Map.entry("XieMod","c107cb19a5a4703851a6dcac54c6b254fa9316f29725c5449dda4a897a8d2c58"),
 Map.entry("XieTileEntityStove","0a33178c3acd6bc1a5ba6fe2d8d3d596067ac7c18f9e578a03e539dd84520ba0"),
 Map.entry("XieBlockCrop","c484edff5a74b95d07a720c95ae20ca5de0656d0c70ab74f65e90e1628625ca6"),
 Map.entry("XieBlockLog","e5ae34e9080b4c6dd5244e0e03da798c8f186a3e78b074834f05b3dd0dcd4758"),
 Map.entry("XieBlockLeaves","ae7153ab24f8ecea2defd296b69fab899143966c6d4eb0177bfd01462b41b411"),
 Map.entry("mod_XieFarming","5e523ad02a293d49b66841ca405bea330f64971dcf19cce3b4ab135e288185e7"),
 Map.entry("mod_XieCooking","586c21ec2736b320201cdb107db587aeff7d6befe09b06ed43c5fdd9182f014f"),
 Map.entry("XieItemAxe","d2e1e9746b78748e4aac3fe420d81b1b06d65c58b820cf4bfd693e1292b841a4"),
 Map.entry("XieItemHoe","8c20a817e1902189fbd4d7d9867337fe113c796bc259d48878f53a65e14b37a8"),
 Map.entry("XieItemFertiliser","1abfd4f34ec5e422e0b3f2d45b70953474b52b338e1bf8dc051c8146ba5ae798"),
 Map.entry("XieItem","34080b774ef9e9121b54e52894aadbbe7fe3b4e4eb87c7de3f228bd2034ba732"),
 Map.entry("XieItemBucket","d52444ec679e7b66e112d40d5e7dcde6a2a82294995b27cafadd3825fb6d973f"),
 Map.entry("XieItemContainedFood","4baeb7617272b4988ace273510dac3339fa306ed96c22fb13f4bf6f1a5b29633"),
 Map.entry("XieItemFood","3682c1b9c58a34e2e84b87d4e4b610038d4aaf846de0a18e3f9993ae7fef05d0"),
 Map.entry("XieItemSeeds","237ead0888f1d682e21d573f778fdbfb11640da241fe73a037a59487f5c257e5"),
 Map.entry("XieItemSoup","505f013b30eecffc98386a4d9553af3ea3711e0a17503be1d96a0cd668b4d162"),
 Map.entry("XieWatermelonPiece","1556e173b234b6d5d45a9a0c719474a4ff334395cde0918075513a6e14068e50"));
 public static boolean matchesFertiliser(String ownerId){
  var owner=BridgeRuntime.ownerOfClass("XieItemFertiliser");
  if(owner==null||!ownerId.equals(owner.id)||owner.jar==null)return false;
  try(var z=new java.util.zip.ZipFile(owner.jar)){
   var e=z.getEntry("XieItemFertiliser.class");if(e==null)return false;
   try(var in=z.getInputStream(e)){
    return HASHES.get("XieItemFertiliser").equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));
   }
  }catch(Exception ignored){return false;}
 }
 private static final String FARM_ARCHIVE="863d909831023e8ff67f12b18278a40c63aa9920951243ff96cfa92e3e24b0da";
 private static LegacyModContainer checkedFarm;
 private static boolean farmVerified;
 private static synchronized boolean standaloneFarm(LegacyModContainer owner){
  if(owner==null||!"xiefarming".equals(owner.id)||owner.jar==null)return false;
  if(owner==checkedFarm)return farmVerified;
  checkedFarm=owner;farmVerified=false;
  try{farmVerified=owner.jar.length()==151927&&FARM_ARCHIVE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()));}catch(Exception ignored){}
  return farmVerified;
 }
 private static LegacyModContainer entry(String name){
  var owner=BridgeRuntime.ownerOfClass(name);
  return owner!=null&&owner.active()&&owner.baseMods.stream().anyMatch(x->x.getClass().getName().equals(name))?owner:null;
 }



 private static final String FORGE_ARCHIVE="dc214dbf25ff4a798cf87450a8cedda9894275db848d226ecf65063c5efe1c21";
 private static LegacyModContainer checkedForge;
 private static boolean forgeVerified;
 private static synchronized boolean combinedForge(LegacyModContainer owner){
  if(owner==null||!owner.active()||!"xiecooking".equals(owner.id)||owner.jar==null)return false;
  if(owner==checkedForge)return forgeVerified;
  checkedForge=owner;forgeVerified=false;
  try{forgeVerified=owner.jar.length()==148814&&FORGE_ARCHIVE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()));}catch(Exception ignored){}
  return forgeVerified;
 }
 public static String standalonePlantIcon(net.minecraft.core.block.Block<?> block,int metadata){
  if(block==null||!standaloneFarm(BridgeRuntime.ownerOfClass("mod_XieFarming")))return null;
  return registeredPlantIcon(block,metadata,"xiefarming");
 }
 public static String combinedPlantIcon(net.minecraft.core.block.Block<?> block,int metadata){
  if(block==null||!combinedForge(BridgeRuntime.ownerOfClass("mod_XieFarming")))return null;
  return registeredPlantIcon(block,metadata,"xiecooking");
 }
 private static String registeredPlantIcon(net.minecraft.core.block.Block<?> block,int metadata,String ownerId){
  var shim=net.minecraft.src.Block.shimOf(block);
  var p=LegacyContentRegistry.blockOf(shim);
  if(p==null||!p.registered||p.btaBlock!=block||!ownerId.equals(p.modId))return null;
  String slug=p.slug;
  boolean known=slug.startsWith("pumpkin_vine_")||slug.startsWith("melon_vine_")||slug.startsWith("yellow_seedling_")||slug.startsWith("red_seedling_")||slug.startsWith("tomato_plant_")||slug.startsWith("cotton_plant_")||slug.startsWith("lettuce_plant_");
  if(!known)return null;
  String name=block.namespaceId().toString();
  return metadata<=0?name:name+"_m"+(metadata&15);
 }

 public static net.minecraft.core.item.Item nativeStock(net.minecraft.src.Item shim){
  if(shim==null||shim.vanillaStatic)return null;var pending=LegacyContentRegistry.itemOf(shim);
  if(pending==null)return null;
  boolean farm="xiefarming".equals(pending.modId)&&standaloneFarm(BridgeRuntime.ownerOfClass("mod_XieFarming"));
  if(!farm&&!"xiecooking".equals(pending.modId))return null;
  String n=shim.getClass().getName();int id=shim.legacyId;


  if(farm&&((n.equals("XieItemHoe")&&id>=34&&id<=38)||(n.equals("net.minecraft.src.ItemSeeds")&&id==39)))id+=256;
  boolean known=switch(n){case "XieItemAxe"->java.util.Set.of(258,271,275,279,286).contains(id);case "XieItemHoe"->id>=290&&id<=294;case "XieItemFertiliser"->id==351;case "net.minecraft.src.ItemSeeds"->id==295;default->false;};
  if(!known)return null;Object actual=VanillaItems.byLegacyId(id);return actual instanceof net.minecraft.core.item.Item it?it:null;
 }
 public static boolean hideAlias(LegacyContentRegistry.PendingItem p){return p!=null&&p.shimItem instanceof net.minecraft.src.Item shim&&nativeStock(shim)!=null;}
 public static boolean hiddenDebug(LegacyContentRegistry.PendingItem p){return p!=null&&"xiecooking".equals(p.modId)&&p.legacyId==566;}
 private static Object original(String n)throws ReflectiveOperationException{
  var owner=entry("mod_XieFarming");if(owner==null)owner=entry("mod_XieCooking");if(owner==null)return null;
  if("xiefarming".equals(owner.id)){
   if(!standaloneFarm(owner))return null;



   String type=switch(n){case "wheat"->"XieBlockCrop";case "log"->"XieBlockLog";default->null;};
   if(type==null)return null;
   try{return java.lang.invoke.MethodHandles.publicLookup().findStaticGetter(Class.forName("XieMod",false,owner.classLoader),n,Class.forName(type,false,owner.classLoader)).invoke();}
   catch(ReflectiveOperationException e){throw e;}catch(Throwable failure){throw new ReflectiveOperationException(failure);}
  }
  return Class.forName("XieMod",false,owner.classLoader).getField(n).get(null);
 }
 public static boolean fertilize(net.minecraft.core.item.ItemStack stack,net.minecraft.core.world.World w,net.minecraft.core.entity.player.Player player,net.minecraft.core.world.pos.TilePosc pos){
  var farming=entry("mod_XieFarming");if(farming==null||("xiefarming".equals(farming.id)&&!standaloneFarm(farming))||stack==null||stack.getMetadata()!=15||stack.stackSize<1)return false;
  var b=net.minecraft.src.Block.shimOf(w.getBlockType(pos));if(b==null)return false;
  String n=b.getClass().getName();if(!java.util.Set.of("XieBlockCrop","XieBlockBush","XieBlockSapling","XieBlockSeedling").contains(n))return false;
  try{
   if(n.equals("XieBlockSapling"))b.getClass().getMethod("growTree",net.minecraft.core.world.World.class,int.class,int.class,int.class,java.util.Random.class).invoke(b,w,pos.x(),pos.y(),pos.z(),w.rand);
   else b.getClass().getMethod("fertilize",net.minecraft.core.world.World.class,int.class,int.class,int.class).invoke(b,w,pos.x(),pos.y(),pos.z());
   stack.consumeItem(player);return true;
  }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[xie] native fertilizer "+failure);return false;}
 }
 public static net.minecraft.core.block.Block<?> wheatBlock(net.minecraft.core.block.Block<?> stock){
  try{Object x=original("wheat");var p=LegacyContentRegistry.blockOf(x);if(p!=null&&p.registered&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b)return b;}catch(ReflectiveOperationException ignored){}return stock;
 }
 public static void onHoe(net.minecraft.core.item.ItemStack stack,net.minecraft.core.world.World w,net.minecraft.core.entity.player.Player player,net.minecraft.core.world.pos.TilePosc pos,net.minecraft.core.util.helper.Side side,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
  if(w.isClientSide||player==null||entry("mod_XieCooking")==null&&entry("mod_XieFarming")==null)return;
  net.minecraft.src.Item hoe=null;
  for(var p:LegacyContentRegistry.items())if(p.registered&&p.shimItem instanceof net.minecraft.src.Item shim&&"XieItemHoe".equals(shim.getClass().getName())&&nativeStock(shim)==stack.getItem()){hoe=shim;break;}
  if(hoe==null)return;
  try{
   if(cir.getReturnValueZ()&&entry("mod_XieFarming")!=null){
    var method=hoe.getClass().getDeclaredMethod("getSeedDrop",net.minecraft.core.world.World.class,int.class,int.class,int.class);method.setAccessible(true);
    Object seed=method.invoke(hoe,w,pos.x(),pos.y(),pos.z());if(seed instanceof net.minecraft.src.Item item){var out=new net.minecraft.src.ItemStack(item).toCore();if(out!=null)w.dropItem(pos.up(new net.minecraft.core.world.pos.TilePos()),out);}
   }else if(!cir.getReturnValueZ()&&w.getBlockType(pos)==net.minecraft.core.block.Blocks.SAND){
    boolean used=hoe.onUseOnBlock(stack,w,player,pos,side,.5,.5);if(used)cir.setReturnValue(true);
   }
  }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[xie] native hoe "+failure);}
 }
 public static void feedCake(int amount){var owner=entry("mod_XieHunger");if(owner==null)return;try{var c=Class.forName("mod_XieHunger",false,owner.classLoader);c.getMethod("feed",int.class).invoke(null,amount);}catch(ReflectiveOperationException e){Logger.warn("[xie] cake "+e);}}
 public static boolean hungerActive(){return entry("mod_XieHunger")!=null;}
 public static boolean hungry(){
  var owner=entry("mod_XieHunger");if(owner==null)return false;
  try{var c=Class.forName("mod_XieHunger",false,owner.classLoader);return c.getField("hunger").getInt(null)>0||c.getField("thirst").getInt(null)>0;}catch(ReflectiveOperationException e){return false;}
 }
 public static void feed(int amount,net.minecraft.src.ItemFood item){
  var owner=entry("mod_XieHunger");if(owner==null||item==null)return;
  try{var c=Class.forName("mod_XieHunger",false,owner.classLoader);c.getMethod("feed",int.class,net.minecraft.src.ItemFood.class).invoke(null,amount,item);}
  catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[xie] original feed "+failure);}
 }
 public static boolean feedNative(net.minecraft.core.item.ItemStack stack,net.minecraft.core.world.World world,net.minecraft.core.entity.player.Player player,int amount){
  if(!hungerActive()||world.isClientSide||stack==null||stack.stackSize<=0)return false;
  var legacy=net.minecraft.src.ItemStack.of(stack).getItem();
  if(stack.consumeItem(player)){
   player.heal(amount);
   if(legacy instanceof net.minecraft.src.ItemFood food)feed(amount,food);
   else {


    var owner=entry("mod_XieHunger");
    if(owner!=null)try{
     var c=Class.forName("mod_XieHunger",false,owner.classLoader);var lists=Class.forName("XieFoodLists",false,owner.classLoader);
     int hunger=amount,thirst=0;
     if(((java.util.List<?>)lists.getField("juicyList").get(null)).contains(legacy))thirst=amount/2;
     else if(((java.util.List<?>)lists.getField("juiceList").get(null)).contains(legacy)){hunger=amount/2;thirst=amount;}
     else if(((java.util.List<?>)lists.getField("waterList").get(null)).contains(legacy)){hunger=0;thirst=amount;}
     var hf=c.getField("hunger");var tf=c.getField("thirst");hf.setInt(null,hf.getInt(null)-hunger);tf.setInt(null,tf.getInt(null)-thirst);
     var update=c.getDeclaredMethod("stateUpdate");update.setAccessible(true);update.invoke(null);
    }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[xie] native stock original hunger "+failure);}
   }
  }return true;
 }
 private static LegacyModContainer stackingOwner;
 public static void applyStacking(){
  var owner=entry("mod_XieFoodStacking");if(owner==null||owner==stackingOwner||!VanillaItems.ready())return;
  try{var instance=owner.baseMods.stream().filter(m->m.getClass().getName().equals("mod_XieFoodStacking")).findFirst().orElseThrow();
   int size=instance.getClass().getField("foodStackSize").getInt(instance);if(size<1||size>64)return;
   for(int id=256;id<360;id++){
    Object a=VanillaItems.byLegacyId(id);
    if(a instanceof net.minecraft.core.item.ItemFood food&&id!=357)food.setMaxStackSize(size);
   }
   for(var p:LegacyContentRegistry.items())if(p.registered&&"xiecooking".equals(p.modId)&&p.shimItem instanceof net.minecraft.src.ItemFood food&&!food.getClass().getName().equals("XieWatermelonPiece"))food.setMaxStackSize(size);
   stackingOwner=owner;
   try{var log=LegacyContentRegistry.blockOf(original("log"));if(log!=null&&log.btaBlock instanceof net.minecraft.core.block.Block<?> b)b.withTags(net.minecraft.core.block.tag.BlockTags.MINEABLE_BY_AXE);}catch(ReflectiveOperationException ignored){}
  }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[xie] native stack limits "+failure);}
 }
 public static boolean isFood(net.minecraft.src.Item item,java.util.List<?> originalCustom){return item!=null&&(item instanceof net.minecraft.src.ItemFood||item.toCore() instanceof net.minecraft.core.item.ItemFood||originalCustom.contains(item));}
 public static net.minecraft.src.Item ingredientFromId(int id){
  Object exact=LegacyIdMap.itemById("xiecooking",id);
  if(exact instanceof net.minecraft.src.Item i)return i;
  return net.minecraft.src.Item.byShiftedIndex(id);
 }
 public static byte[] remapOriginal(byte[] data){
  ClassReader r=new ClassReader(data);String n=r.getClassName();String sha=HASHES.get(n);
  String standalone=switch(n){
   case "XieBlockCrop"->"0c0d2c875a74fc702d11d8503c8fcac2b3534d5835adbacacf9b1f93f7cec3ca";
   case "XieBlockLeaves"->"2c22fcf399a84083a58416e9a986b3b6683cafc1a5de1023d6bcb2f7b942303e";
   case "mod_XieFarming"->"f87374998d0e9d7064595314c95d792f3ac86f0ac8a5915946e5c1db70541285";
   default->null;};
  if(sha==null&&standalone==null)return data;
  boolean farm;
  try{String actual=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data));farm=actual.equals(standalone);if(!farm&&!actual.equals(sha))return data;}catch(Exception e){return data;}
  ClassNode c=new ClassNode();r.accept(c,0);
  if(n.equals("XieBlockLog")){
   for(MethodNode m:c.methods){
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode g&&g.getOpcode()==Opcodes.INVOKESPECIAL&&g.owner.equals("vg")&&g.name.equals("<init>")&&g.desc.equals("(I)V")){
     m.instructions.insertBefore(g,new FieldInsnNode(Opcodes.GETSTATIC,"ln","d","Lln;"));g.owner="uu";g.desc="(ILln;)V";
    }
   }

   MethodNode drop=new MethodNode(Opcodes.ACC_PUBLIC,"a","(ILjava/util/Random;)I",null,null);
   drop.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC,"uu","K","Luu;"));
   drop.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,"uu","bn","I"));
   drop.instructions.add(new InsnNode(Opcodes.IRETURN));c.methods.add(drop);
  } else if(n.equals("XieMod")){
   for(MethodNode m:c.methods)if(m.name.equals("isFood")&&m.desc.equals("(Lgm;)Z")){
    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC,"XieMod","customFoodList","Ljava/util/List;"));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyXieCompat","isFood","(Lgm;Ljava/util/List;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));
   }
  } else if(n.equals("XieTileEntityStove")){


   for(MethodNode m:c.methods)if(m.name.equals("a")&&m.desc.equals("(Lnu;)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode g&&g.getOpcode()==Opcodes.INVOKESPECIAL&&g.owner.equals("gm")&&g.name.equals("<init>")&&g.desc.equals("(I)V")){
    AbstractInsnNode prev=g.getPrevious();while(prev!=null&&!(prev instanceof TypeInsnNode ty&&ty.getOpcode()==Opcodes.NEW&&ty.desc.equals("gm")))prev=prev.getPrevious();
    if(prev!=null){AbstractInsnNode dup=prev.getNext();while(dup!=null&&dup.getOpcode()<0)dup=dup.getNext();if(dup!=null&&dup.getOpcode()==Opcodes.DUP){m.instructions.remove(dup);m.instructions.remove(prev);m.instructions.set(g,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyXieCompat","ingredientFromId","(I)Lgm;",false));}}
   }
  } else if(n.equals("XieBlockCrop")){




   c.superName="wb";
   for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode g&&g.getOpcode()==Opcodes.INVOKESPECIAL&&g.owner.equals("ni")&&g.name.equals("<init>")&&g.desc.equals("(II)V")){
    g.owner="wb";
    InsnList bounds=new InsnList();bounds.add(new VarInsnNode(Opcodes.ALOAD,0));for(float f:new float[]{0,0,0,1,.25f,1})bounds.add(new LdcInsnNode(f));
    bounds.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"uu","a","(FFFFFF)V",false));m.instructions.insert(g,bounds);
   }
   if(farm){



    MethodNode harvest=new MethodNode(Opcodes.ACC_PUBLIC,"harvestBlock","(Lfd;Lgs;IIII)V",null,null);
    harvest.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));harvest.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    for(int var=3;var<=6;var++)harvest.instructions.add(new VarInsnNode(Opcodes.ILOAD,var));
    harvest.instructions.add(new InsnNode(Opcodes.FCONST_1));
    harvest.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"XieBlockCrop","a","(Lfd;IIIIF)V",false));
    harvest.instructions.add(new InsnNode(Opcodes.RETURN));c.methods.add(harvest);

    MethodNode damage=new MethodNode(Opcodes.ACC_PUBLIC,"damageDropped","(I)I",null,null);
    damage.instructions.add(new InsnNode(Opcodes.ICONST_0));damage.instructions.add(new InsnNode(Opcodes.IRETURN));c.methods.add(damage);
   }
  } else if(n.equals("XieBlockLeaves")){
   for(MethodNode m:c.methods){
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode g&&g.getOpcode()==Opcodes.INVOKESPECIAL&&g.owner.equals("bk")&&g.name.equals("<init>")&&g.desc.equals("(II)V")){
     m.instructions.insertBefore(g,new FieldInsnNode(Opcodes.GETSTATIC,"ln","i","Lln;"));g.owner="uu";g.desc="(IILln;)V";
    }
   }
  } else if(n.equals("mod_XieFarming")){
   for(MethodNode m:c.methods)if(m.name.equals("loadItems")&&!farm)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode t&&t.operand==39){
    AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
    if(prev!=null&&prev.getOpcode()==Opcodes.DUP){prev=prev.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();if(prev instanceof TypeInsnNode ty&&ty.desc.equals("rk"))m.instructions.set(t,new IntInsnNode(Opcodes.SIPUSH,295));}
   }

   for(MethodNode m:c.methods)if(m.name.equals("loadBlocks")){
    boolean hybrid=false;
    for(AbstractInsnNode i:m.instructions.toArray()){
     if(i instanceof FieldInsnNode g&&g.owner.equals("XieMod")&&g.getOpcode()==Opcodes.PUTSTATIC&&g.name.equals("hybridWheat"))hybrid=true;
     if(hybrid&&i instanceof FieldInsnNode g&&g.owner.equals("XieMod")&&g.getOpcode()==Opcodes.GETSTATIC&&g.name.equals("wheat"))g.name="hybridWheat";
     if(i instanceof LdcInsnNode l&&"yellowSeedling".equals(l.cst)){
      boolean red=false;for(AbstractInsnNode j=i.getNext();j!=null;j=j.getNext())if(j instanceof FieldInsnNode g&&g.getOpcode()==Opcodes.PUTSTATIC&&g.owner.equals("XieMod")){red=g.name.equals("redSeedling");break;}
      if(red)l.cst="redSeedling";
     }
    }
   }
  } else if(n.equals("mod_XieCooking")){

   for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())
    if(i instanceof IntInsnNode t&&t.getOpcode()==Opcodes.BIPUSH&&(t.operand==48||t.operand==49)){
     AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
     if(prev instanceof FieldInsnNode g&&g.owner.equals("XieMod$Cooking$BlockID")&&(g.name.equals("campfire")||g.name.equals("bonfire")))t.operand--;
    }
  } else {



   for(MethodNode m:c.methods)if(m.name.equals("<init>")&&m.desc.startsWith("(I"))
    m.instructions.insert(new IincInsnNode(1,256));
  }
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }
}
