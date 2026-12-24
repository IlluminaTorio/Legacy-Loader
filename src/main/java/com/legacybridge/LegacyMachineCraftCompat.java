package com.legacybridge;
import java.security.MessageDigest;import java.util.*;
import net.minecraft.core.world.World;import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.entity.Mob;import net.minecraft.core.entity.EntityItem;import net.minecraft.core.block.Block;import net.minecraft.core.block.Blocks;import net.minecraft.core.entity.animal.MobSheep;import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;

                                                                          
                                                                              
                                                                             
                                                          
public final class LegacyMachineCraftCompat {
 private static final String SELF="com/legacybridge/LegacyMachineCraftCompat",W="Lnet/minecraft/core/world/World;",P="Lnet/minecraft/core/entity/player/Player;",M="Lnet/minecraft/core/entity/Mob;",S="Lnet/minecraft/src/ItemStack;";
 private static final String ARCHIVE="b07156eba4d1a4c214fbbaf41b62987b8d5b37ddc639215eba3b9b553ed64e98";
 private static final Map<String,String> EXACT=Map.ofEntries(
 Map.entry("xItemWoolColor","e843ba049e55b54efdb90b8ea9e3f0cc8c5d327c3b7fbbf23c76155599955ddd"),
 Map.entry("xItemCloner","34d4f3174443a68134ea3360e6847514a04eb0a2e280a1c3f46c8a29fd7e4c3c"),
 Map.entry("xBlockTimerBlock","6e2868b2db1e07b9a52a9dcc5fa21ef162f14f5d322d65cad72307cc62a2dc3e"),
 Map.entry("xBlockHeater","12828d9eaf9dab8e9eb34731cc4488747a45558c88374e8ecfa8a8c7e24414f5"),
 Map.entry("xBlockOreCollector","0444f735e6a820fa5bcb05e8be2f0d68c3a1ed236e648c89a11fdc4e47f82ae8"),
 Map.entry("xBlockGroundPull","bb8e012ee4029a1efa4f7071302743b1eef82bb7a82c3926fa1dc1de6eb5cc74"),
 Map.entry("mod_MachineCraft","e39da0a14f6af20bb0bdeaa1bf41785ac297a167fa8aaf504983d5b22cd264ca"),
 Map.entry("xBlockHarvester","84aacbdf0f03bb8a9ecc58fe1e4c1e1bd4123cfc1657bc7374f845bc1e0f896d"),
 Map.entry("xBlockReceiver","12006f66753e8178ad218516c542de74a7da6ef33e59b00135fb55e9561b2040"),
 Map.entry("xItemRemote","9e2596ac2d8b9cf50ba6abcc9e8fefe257c85dfe7fce30d7553c42cb495c5162"),
 Map.entry("xBlockFireFence","8267e7ae4ac918302a754c83cccb107780f5aae4fb5d55a65f3ed242126abdbd"),
 Map.entry("xBlockLightningFence","d892f689f380715cb9e85d5daf8374e20d0e1b27eb988cfe84ab02306410825d"),
 Map.entry("xBlockWeatherMachine","99bbac81e8bba2ce6d6634f118fce2c64aa913915ab4fb85732bc9822767554e"));
 private static final Map<World,Boolean> TIMER=new WeakHashMap<>();
 private static final Map<World,Boolean> RECEIVER=new WeakHashMap<>();
 private static final Map<World,Set<TilePos>> RECEIVER_POSITIONS=new WeakHashMap<>();
 private static final Map<Mob,Integer> CLONE_COOLDOWN=new WeakHashMap<>();
 public static String match(byte[] bytes){try{String n=new ClassReader(bytes).getClassName(),h=EXACT.get(n);return h!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?n:null;}catch(Exception e){return null;}}
 public static boolean original(){try{for(var c:LegacyModManager.loaded())if(c.id.equals("machinecraft")&&c.jar!=null&&ARCHIVE.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))return true;}catch(Exception e){}return false;}
 public static boolean exactFence(Object shim){return shim!=null&&Set.of("xBlockFireFence","xBlockLightningFence").contains(shim.getClass().getName())&&original();}
 public static boolean exactPadRecipe(String modId,Object output,int width,int height){if(!"machinecraft".equals(modId)||width!=3||height!=3||!(output instanceof ItemStack legacy))return false;
  try{var row=LegacyContentRegistry.blockByLegacyId(modId,legacy.itemID);if(row==null||row.shimBlock==null||!"xBlockMovePad".equals(row.shimBlock.getClass().getName()))return false;
   for(var c:LegacyModManager.loaded())if(c.id.equals(modId)&&c.jar!=null&&ARCHIVE.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))return true;
  }catch(Exception e){}return false;
 }
 private static void replace(MethodNode m,String helper,String desc){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();int local=1;for(Type t:Type.getArgumentTypes(m.desc)){m.instructions.add(new VarInsnNode(t.getOpcode(Opcodes.ILOAD),local));local+=t.getSize();}m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,desc,false));m.instructions.add(new InsnNode(Type.getReturnType(m.desc).getOpcode(Opcodes.IRETURN)));}
 public static byte[] remapMapped(byte[] bytes,String n){
  try{var c=new ClassNode();new ClassReader(bytes).accept(c,0);int count=0;
   for(MethodNode m:c.methods){
    if(n.equals("xItemWoolColor")&&m.name.equals("saddleEntity")&&m.desc.equals("("+S+M+")V")){replace(m,"dyeSheep",m.desc);count++;}
    else if(n.equals("xItemCloner")&&m.name.equals("hitEntity")&&m.desc.equals("("+S+M+M+")Z")){replace(m,"cloneMob",m.desc);count++;}
    else if(n.equals("xBlockTimerBlock")&&m.name.equals("blockActivated")&&m.desc.equals("("+W+"III"+P+")Z")){replace(m,"timer",m.desc);count++;}
    else if(n.equals("xBlockWeatherMachine")&&m.name.equals("onBlockClicked")&&m.desc.equals("("+W+"III"+P+")V")){replace(m,"weatherClick",m.desc);count++;}
    else if(n.equals("xBlockWeatherMachine")&&m.name.equals("updateTick")&&m.desc.equals("("+W+"IIILjava/util/Random;)V")){replace(m,"weatherTick",m.desc);count++;}
    else if(n.equals("xBlockWeatherMachine")&&m.name.equals("onNeighborBlockChange")&&m.desc.equals("("+W+"IIII)V")){replace(m,"weatherNeighbor",m.desc);count++;}
    else if(n.equals("xBlockGroundPull")&&m.name.equals("pullUp")&&m.desc.equals("("+W+"IIII)V")){replace(m,"pull",m.desc);count++;}
    else if(n.equals("xBlockHarvester")&&m.name.equals("onNeighborBlockChange")&&m.desc.equals("("+W+"IIII)V")){replace(m,"harvest",m.desc);count++;}
    else if(n.equals("xItemRemote")&&m.name.equals("onItemRightClick")&&m.desc.equals("("+S+W+P+")"+S)){replace(m,"remote",m.desc);count++;}
    else if(n.equals("xBlockFireFence")||n.equals("xBlockLightningFence")){
     if(m.name.equals("onEntityCollidedWithBlock"))for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.name.equals("countTime")&&f.owner.equals(n)&&f.desc.equals("I")){
      var args=new InsnList();args.add(new VarInsnNode(Opcodes.ALOAD,1));args.add(new VarInsnNode(Opcodes.ALOAD,5));args.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"fenceTick","(I"+W+"Lnet/minecraft/core/entity/Entity;)I",false));m.instructions.insert(i,args);count++;
     }
    }
    else if(n.equals("xBlockReceiver")){
     for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.name.equals("powering")&&f.owner.equals(n)&&f.desc.equals("Z")){
      if(m.name.equals("getRenderColor")){m.instructions.insertBefore(i,new InsnNode(Opcodes.ACONST_NULL));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"receiver","(Ljava/lang/Object;)Z",false));}
      else {m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,1));for(int a=2;a<=4;a++)m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ILOAD,a));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"receiverAt","(Ljava/lang/Object;III)Z",false));}count++;
     }
    }
    else if(n.equals("mod_MachineCraft")&&m.name.equals("OnTickInGame")){
      for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(n)&&f.desc.equals("Z")){
       if(f.name.equals("timeStart")){m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,1));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"timerClient","(Ljava/lang/Object;)Z",false));count++;}
       else if(f.name.equals("cloning")){m.instructions.set(i,new InsnNode(Opcodes.ICONST_0));count++;}
      }
    }else if(n.startsWith("xBlock")&&m.desc.startsWith("("+W+"III")){
                                                                             
                                                                          
                                                                         
      for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals(n)&&f.name.equals("powered")&&f.desc.equals("Z")&&i.getPrevious() instanceof VarInsnNode recv&&recv.getOpcode()==Opcodes.ALOAD&&recv.var==0){
        m.instructions.insertBefore(recv,new VarInsnNode(Opcodes.ALOAD,1));for(int a=2;a<=4;a++)m.instructions.insertBefore(recv,new VarInsnNode(Opcodes.ILOAD,a));m.instructions.remove(recv);m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"powered","("+W+"III)Z",false));count++;
      }
    }
   }
   int expected=switch(n){case "xBlockHeater","xBlockWeatherMachine"->3;case "mod_MachineCraft","xBlockGroundPull"->2;case "xBlockReceiver"->5;default->1;};if(count!=expected){Logger.warn("[MachineCraft] exact sites rejected "+n+" "+count);return bytes;}
   var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[MachineCraft] exact hooks refused "+e);return bytes;}
 }
 public static void weatherClick(World w,int x,int y,int z,Player p){if(!auth(w)||p==null||p.world!=w)return;var stack=p.inventory.getCurrentItem();if(stack==null||!(stack.getItem() instanceof net.minecraft.core.item.ItemBucket))return;
  var state=net.minecraft.core.item.ItemBucket.getState(stack);var info=com.legacybridge.bridge.LegacyWorldBridge.getWorldInfo(w);
  if(net.minecraft.core.item.ItemBucket.STATE_WATER.equals(state))info.setRaining(true);
  else if(net.minecraft.core.item.ItemBucket.STATE_EMPTY.equals(state))info.setRaining(false);
 }
 public static void weatherTick(World w,int x,int y,int z,Random r){if(auth(w)&&com.legacybridge.bridge.LegacyWorldBridge.getWorldInfo(w).getRaining())weatherNeighbor(w,x,y,z,0);}
 public static void weatherNeighbor(World w,int x,int y,int z,int changed){if(auth(w)&&w.getBlockType(new TilePos(x,y+1,z))==Blocks.BLOCK_IRON)w.entityJoinedWorld(new net.minecraft.core.entity.EntityLightning(w,x,y+2,z));}
 public static int fenceTick(int original,World w,net.minecraft.core.entity.Entity e){if(!auth(w)||e==null||e.world!=w)return 1;
  try{var p=LegacyClientHooks.currentPlayer();if(p!=null&&p.world==w)return original;}catch(Throwable ignored){}return e.tickCount;
 }
 public static synchronized ItemStack remote(ItemStack s,World w,Player p){if(!auth(w)||p==null||p.world!=w)return s;
  boolean on=!Boolean.TRUE.equals(RECEIVER.get(w));RECEIVER.put(w,on);
  var known=RECEIVER_POSITIONS.get(w);if(known!=null)for(var pos:new ArrayList<>(known)){
   if(!w.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16))){known.remove(pos);continue;}
   var b=w.getBlockType(pos);boolean exact=LegacyContentRegistry.blocks().stream().anyMatch(r->r.registered&&r.modId.equals("machinecraft")&&r.btaBlock==b&&"xBlockReceiver".equals(r.shimBlock.getClass().getName()));
   if(!exact){known.remove(pos);continue;}
   w.markBlockNeedsUpdate(pos);com.legacybridge.bridge.LegacyEngineBridge.notifyBlocksOfNeighborChange(w,pos.x(),pos.y(),pos.z(),com.legacybridge.bridge.LegacyEngineBridge.getBlockId(w,pos.x(),pos.y(),pos.z()));
  }
  p.sendMessage(on?"Powering on all receivers....":"Powering off all receivers....");return s;
 }
 public static synchronized boolean receiverAt(Object access,int x,int y,int z){if(access instanceof World w&&auth(w)&&w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))RECEIVER_POSITIONS.computeIfAbsent(w,key->new HashSet<>()).add(new TilePos(x,y,z));return receiver(access);}
 public static synchronized boolean receiver(Object access){if(access instanceof World w)return auth(w)&&Boolean.TRUE.equals(RECEIVER.get(w));
  try{var p=LegacyClientHooks.currentPlayer();return p!=null&&auth(p.world)&&Boolean.TRUE.equals(RECEIVER.get(p.world));}catch(Throwable e){return false;}
 }
 private record State(Block<?> block,int data){}
 public static void pull(World w,int x,int y,int z,int height){
  if(!auth(w)||height<1||height>127)return;
  int start=90,bed=0;for(int a=127;a>=2;a--){var p=new TilePos(x,a,z);var b=w.getBlockType(p);if(b!=Blocks.AIR&&w.canBlockSeeTheSky(x,a,z))start=a;if(b==Blocks.BEDROCK){bed=a;break;}}
  if(start<=bed)return;var states=new HashMap<Integer,State>();
  for(int a=bed+1;a<=start+height;a++){var p=new TilePos(x,a,z);var b=w.getBlockType(p);if(w.getTileEntity(p)!=null||b==Blocks.BEDROCK||a>start&&b!=Blocks.AIR)return;states.put(a,new State(b,w.getBlockData(p)));}
                                                                              
                                                             
  for(int a=start+height;a>bed;a--){var p=new TilePos(x,a,z);var old=states.get(a-height);w.setBlockTypeDataRaw(p,old==null?Blocks.AIR:old.block(),old==null?0:old.data());}
  for(int a=bed+1;a<=start+height;a++){var p=new TilePos(x,a,z);var old=states.get(a-height);if(w.getBlockType(p)!=(old==null?Blocks.AIR:old.block())||w.getBlockData(p)!=(old==null?0:old.data())){
   for(var e:states.entrySet())w.setBlockTypeDataRaw(new TilePos(x,e.getKey(),z),e.getValue().block(),e.getValue().data());return;}}
  for(int a=bed+1;a<=start+height;a++){w.markBlockNeedsUpdate(new TilePos(x,a,z));com.legacybridge.bridge.LegacyEngineBridge.notifyBlocksOfNeighborChange(w,x,a,z,com.legacybridge.bridge.LegacyEngineBridge.getBlockId(w,x,a,z));}
 }
 public static void harvest(World w,int x,int y,int z,int changed){if(!auth(w))return;
  for(int side:new int[]{1,-1})if(com.legacybridge.bridge.LegacyWorldBridge.isBlockProvidingPowerTo(w,x,y+side,z,1)){
   var p=new TilePos(x,y-side,z);var b=w.getBlockType(p);int id=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(w,x,y-side,z);
   if(b==Blocks.AIR||b==Blocks.BEDROCK||id>=8&&id<=11||w.getTileEntity(p)!=null||b.asItem()==null)continue;
   int data=w.getBlockData(p);var drop=new EntityItem(w,x+.5,y+.5,z+.5,new net.minecraft.core.item.ItemStack(b.asItem(),1,data));
   if(!w.setBlockTypeDataRaw(p,Blocks.AIR,0))continue;
   if(!w.entityJoinedWorld(drop)){w.setBlockTypeDataRaw(p,b,data);continue;}
   w.markBlockNeedsUpdate(p);com.legacybridge.bridge.LegacyEngineBridge.notifyBlocksOfNeighborChange(w,x,y-side,z,0);
  }
 }
 private static boolean auth(World w){return w!=null&&!w.isClientSide;}
 public static boolean powered(World w,int x,int y,int z){return auth(w)&&(com.legacybridge.bridge.LegacyWorldBridge.isBlockIndirectlyGettingPowered(w,x,y,z)||com.legacybridge.bridge.LegacyEngineBridge.isBlockGettingPowered(w,x,y,z));}
 public static synchronized boolean timer(World w,int x,int y,int z,Player p){if(!auth(w)||p==null||p.world!=w)return false;
  if(!powered(w,x,y,z))w.setWorldTime(w.getWorldTime()+1800L);
  else TIMER.put(w,!Boolean.TRUE.equals(TIMER.get(w)));return true;}
 public static synchronized boolean timerClient(Object minecraft){try{Object value=minecraft.getClass().getField("currentWorld").get(minecraft);return value instanceof World w&&auth(w)&&Boolean.TRUE.equals(TIMER.get(w))&&LegacyClientHooks.currentPlayer()!=null&&LegacyClientHooks.currentPlayer().world==w;}catch(Exception e){return false;}}
 public static void dyeSheep(ItemStack stack,Mob mob){if(stack==null||!(mob instanceof MobSheep sheep)||!auth(sheep.world)||sheep.isRemoved()||sheep.getSheared())return;
  int color=sheep.getFleeceColor().blockMeta;sheep.setFleeceColor(DyeColor.colorFromBlockMeta((color+1)&15));stack.damageItem(1,sheep);}
 public static synchronized boolean cloneMob(ItemStack stack,Mob target,Mob attacker){
  if(stack==null||target==null||attacker==null||target instanceof Player||!auth(target.world)||attacker.world!=target.world||target.isRemoved()||target.getHealth()<=0)return false;
  Integer before=CLONE_COOLDOWN.get(attacker);int tick=attacker.tickCount;if(before!=null&&tick>=before&&tick-before<100)return false;
  try{
                                                                          
                                                              
   var ctor=target.getClass().getConstructor(World.class);var clone=(Mob)ctor.newInstance(target.world);if(clone==target||clone.isRemoved())return false;
   clone.moveTo(target.x,target.y,target.z,target.yRot,target.xRot);clone.setHealthRaw(Math.min(clone.getMaxHealth(),target.getHealth()));
   if(clone instanceof MobSheep a&&target instanceof MobSheep b){a.setFleeceColor(b.getFleeceColor());a.setSheared(b.getSheared());}
   if(!target.world.entityJoinedWorld(clone))return false;
   CLONE_COOLDOWN.put(attacker,tick);stack.damageItem(1,attacker);return false;
  }catch(ReflectiveOperationException|RuntimeException e){Logger.warn("[MachineCraft] native clone refused "+e);return false;}
 }
}
