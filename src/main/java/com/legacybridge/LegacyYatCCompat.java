package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.Entity;
import net.minecraft.src.IInventory;
import net.minecraft.src.KeyBinding;
import com.mojang.nbt.tags.*;

                                                                                                                
public final class LegacyYatCCompat {
 private static final String SELF="com/legacybridge/LegacyYatCCompat";
 private static final Map<String,String> HASHES=Map.of(
 "EntityHumanMobs","9b73e137b67d585bfa9dc8fd743090c9fbd3520b8cf13af27d2bd0ffb08037c4",
 "EntityHelpfulMobs","e0e839937aacbf3cd4e1ec75cf2c445a9535e663a793e6b452854587b66d0591",
 "mod_Creeper","974a3c6800725bbf7beec8889a3b02ea6c8394b86bb48a3b7f7485ff2f0727fa",
 "RenderPlayerYAtC","8911e7d950aed58c7704ae2b8b48afd25aac14d4cfd6338d9dfbc9f7ab2087f3",
 "EntityBabyCreeper","b96414f1a9193ac2e3edb4456585d4fd6172570ccf869e3ce6ddcd92a322a5f7",
 "EntityBuilderYAtC","132ac2dbc882f0872a59ffe989445e64abac6ba61c522beddf53c5013989eeba");
 private static boolean exact;
 private static final Map<Entity,Friend> FRIENDS=new WeakHashMap<>();
 private static final class Friend {int follow;int flower;boolean grown;}
 private static Friend friend(Entity e){return FRIENDS.computeIfAbsent(e,k->new Friend());}
 public static boolean nativeFriend(Entity e){if(mod()==null||e==null||e.world==null||e.world.isClientSide)return false;Class<?> c=e.getClass();return c==net.minecraft.core.entity.monster.MobCreeper.class||c==net.minecraft.core.entity.monster.MobSkeleton.class||c==net.minecraft.core.entity.monster.MobZombie.class||c==net.minecraft.core.entity.monster.MobSpider.class;}
 public static boolean helpful(Object e){if(e instanceof Entity n&&nativeFriend(n))return true;if(e==null)return false;for(Class<?> c=e.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals("EntityHelpfulMobs"))return true;return false;}
 public static void grown(net.minecraft.core.entity.monster.MobCreeper e,boolean v){friend(e).grown=v;}
 public static void follow(net.minecraft.core.entity.monster.MobCreeper e,int v){friend(e).follow=v;}
 public static boolean isGrown(Entity e){return nativeFriend(e)&&friend(e).grown;}
 public static float explosionPower(net.minecraft.core.entity.monster.MobCreeper e,float original){return isGrown(e)?(e.getPowered()?10:6):original;}
 public static void target(net.minecraft.core.entity.MobPathfinder e){
  if(!nativeFriend(e))return;Entity nearest=null;double dist=256.0;
  for(Object o:e.world.getEntitiesWithinAABBExcludingEntity(e,new org.joml.primitives.AABBd(e.bb.minX()-16,e.bb.minY()-16,e.bb.minZ()-16,e.bb.maxX()+16,e.bb.maxY()+16,e.bb.maxZ()+16))){
   if(!(o instanceof Mob m)||m instanceof Player||m instanceof net.minecraft.core.entity.animal.MobAnimal||m instanceof net.minecraft.core.entity.animal.MobSquid||helpful(m)||!m.isAlive()||m==e.vehicle||m==e.passenger)continue;
   double d=e.distanceToSqr(m.x,m.y,m.z);if(d<dist&&e.canEntityBeSeen(m)){nearest=m;dist=d;}
  }
  if(nearest==null&&friend(e).follow==1){Player p=e.world.getClosestPlayerToEntity(e,16.0);if(p!=null&&e.distanceToSqr(p.x,p.y,p.z)>5.0)nearest=p;}
  if(nearest!=e.getTarget()){e.setTarget(nearest);e.setPathToEntity(null);}
 }
 public static Boolean interact(Entity e,Player p){
  if(!nativeFriend(e)||!active(p))return null;
  var held=p.getHeldItem();var f=friend(e);
  if(held==null){if(f.flower!=0){p.dropPlayerItem(new net.minecraft.src.ItemStack(f.flower,1,0).toCore());f.flower=0;f.follow=0;return true;}return null;}
  var view=LegacyCompat.stackOf(held);if(view==null||(view.itemID!=37&&view.itemID!=38))return null;
  if(f.flower!=0)p.dropPlayerItem(new net.minecraft.src.ItemStack(f.flower,1,0).toCore());
  f.flower=view.itemID;f.follow=view.itemID==37?1:2;
  p.inventory.removeItem(p.inventory.getCurrentSlot(),1);return true;
 }
 public static void writeFriend(Entity e,CompoundTag n){if(nativeFriend(e)){Friend f=friend(e);n.putInt("LegacyYatCFollow",f.follow);n.putInt("LegacyYatCFlower",f.flower);n.putBoolean("LegacyYatCGrown",f.grown);}}
 public static void readFriend(Entity e,CompoundTag n){if(nativeFriend(e)){Friend f=friend(e);f.follow=n.getIntegerOrDefault("LegacyYatCFollow",0);f.flower=n.getIntegerOrDefault("LegacyYatCFlower",0);f.grown=n.getBoolean("LegacyYatCGrown");}}
 private static final Map<Player,State> STATES=new WeakHashMap<>();
 private static final class State {int charge;boolean powered,exploded,backpackKey,visionHeld;}
 private static State state(Player p){return STATES.computeIfAbsent(p,k->new State());}
 public static void activate(){exact=true;}
 public static Object mod(){
  if(!exact)return null;var owner=BridgeRuntime.ownerOfClass("mod_Creeper");
  if(owner==null||!owner.active()||!"creeper".equals(owner.id))return null;
  try{return Class.forName("mod_Creeper",false,owner.classLoader).getField("ref").get(null);}catch(ReflectiveOperationException|LinkageError e){return null;}
 }
 public static boolean active(Player p){return p!=null&&p.world!=null&&!p.world.isClientSide&&mod()!=null;}
 private static Object field(Object o,String name){if(o==null)return null;try{return o.getClass().getField(name).get(o);}catch(ReflectiveOperationException e){return null;}}
 private static void set(Object o,String name,Object v){if(o!=null)try{o.getClass().getField(name).set(o,v);}catch(ReflectiveOperationException e){Logger.warn("[YAtC] "+name+" "+e);}}
 private static boolean on(Object m,String n){return Boolean.TRUE.equals(field(m,n));}
 private static boolean down(Object m,String n){return m!=null&&com.legacybridge.client.LegacyYatCClient.down(m,n);}
 public static int score(){Object n=field(mod(),"kScore");return n instanceof Number a?a.intValue():0;}
 public static int addScore(Player p,int count){int n=score()+count;if(active(p))set(mod(),"kScore",n);return n;}
 public static boolean hasExploded(Player p){return active(p)&&state(p).exploded;}
 public static boolean powered(Player p){return active(p)&&state(p).powered;}
 public static void lightning(Player p){if(active(p))state(p).powered=true;}
 public static void key(Player p,Object m){                                                             }
 public static void snapBuilder(Entity e){if(e!=null&&e.getClass().getName().equals("EntityBuilderYAtC")){e.setPos(e.x+.5,e.y+1,e.z+.5);e.xd=e.yd=e.zd=0;e.fallDistance=0;}}
                                                                                                                                 
 public static boolean builderDoor(net.minecraft.core.world.World w,int x,int y,int z,int id,int meta){
  if(id!=64)return com.legacybridge.bridge.LegacyEngineBridge.setBlockAndMetadataWithNotify(w,x,y,z,id,meta);
  var bottom=net.minecraft.core.block.Blocks.DOOR_PLANKS_OAK_BOTTOM;var top=net.minecraft.core.block.Blocks.DOOR_PLANKS_OAK_TOP;
  var a=new net.minecraft.core.world.pos.TilePos(x,y-(meta>>3&1),z);var b=new net.minecraft.core.world.pos.TilePos(x,a.y()+1,z);int data=meta&7;
  if((meta&8)!=0&&w.getBlockType(a)==bottom&&w.getBlockType(b)==top)return true;
  var prevA=w.getBlockType(a);var prevB=w.getBlockType(b);int oldA=w.getBlockData(a),oldB=w.getBlockData(b);
  w.setBlockTypeDataRaw(a,bottom,data);w.setBlockTypeDataRaw(b,top,data);
  w.markBlockNeedsUpdate(a);w.markBlockNeedsUpdate(b);
  if(prevA!=bottom)prevA.onRemoved(w,a,oldA);if(prevB!=top)prevB.onRemoved(w,b,oldB);
  bottom.onPlacedByWorld(w,a);top.onPlacedByWorld(w,b);
  w.notifyBlocksOfNeighborChanges(new net.minecraft.core.world.pos.TilePosc[]{a,b},null);
  return w.getBlockType(a)==bottom&&w.getBlockType(b)==top;
 }
 public static String texture(Mob m){return "/mob/creeper.png";}
 private static void achievement(Object m,String a){Object h=field(m,"handler");if(h!=null)try{h.getClass().getMethod("addAchievement",String.class).invoke(h,a);}catch(ReflectiveOperationException e){Logger.warn("[YAtC] achievement "+e);}}
 public static boolean backpack(IInventory inv){return inv!=null&&field(mod(),"backpack")==inv&&inv.getSizeInventory()==10;}
 public static int timer(){Object n=field(mod(),"creeperVisionTimer");return n instanceof Number a?a.intValue():0;}
 public static boolean vision(){Player p=LegacyClientHooks.currentPlayer();return active(p)&&state(p).visionHeld&&timer()>0;}
 public static byte light(Entity e,byte old){
  if(!vision()||e==null)return old;Class<?> c=e.getClass();
  boolean human=false;while(c!=null){if(c.getName().equals("EntityHumanMobs")||c.getName().equals("EntityHelpfulMobs")){human=true;break;}c=c.getSuperclass();}
  if(!human)return old;int v=old&255;int plus=Math.max(1,(int)Math.ceil(16.0/timer()*15.0));return (byte)((v&240)|Math.min(15,(v&15)+plus));
 }
 public static void tick(Player p){
  if(!active(p))return;Object m=mod();State s=state(p);
  if(p.getHealth()<=0){s.visionHeld=false;return;}achievement(m,"startGame");
  if(on(m,"canExplode")&&com.legacybridge.client.LegacyYatCClient.gameplay()&&down(m,"KeyHandler")){
   if(s.charge++==0)com.legacybridge.bridge.LegacyEngineBridge.playSoundAtEntity(p.world,p,"random.fuse",1f,.5f);
   if(s.charge>=30&&!s.exploded){s.exploded=true;achievement(m,"boom");p.world.createExplosion(p,p.x,p.y,p.z,s.powered?8f:4f);if(p.getHealth()>0){p.setHealthRaw(0);p.onDeath(p);}}
  }else s.charge=0;
  if(s.powered&&com.legacybridge.bridge.LegacyEntityBridge.entityRandom(p).nextInt(500)==42)s.powered=false;
  s.visionHeld=on(m,"Cvision")&&com.legacybridge.client.LegacyYatCClient.gameplay()&&down(m,"KeyHandler1");
  int t=timer();if(t<0)t++;else if(s.visionHeld){if(++t>160)t=-160;}else if(t>0)t--;
  set(m,"creeperVisionTimer",t);
 }
 public static boolean clientTick(Object m,Object ignored){
  Player p=LegacyClientHooks.currentPlayer();if(!active(p))return true;
  com.legacybridge.client.LegacyYatCClient.register(m);if(p.getHealth()<=0)return true;if(com.legacybridge.client.LegacyYatCClient.thirdPerson())achievement(m,"noHands");
  State s=state(p);boolean b=on(m,"use_backpack")&&down(m,"KeyHandlerBackpack");
  if(b&&!s.backpackKey&&com.legacybridge.client.LegacyYatCClient.gameplay()&&field(m,"backpack") instanceof IInventory inv)LegacyGuiBridge.displayGUIChest(p,inv);
  s.backpackKey=b;return true;
 }
 public static void write(Player p,CompoundTag tag){
  if(!active(p))return;Object m=mod();tag.putInt("kscore",score());tag.putBoolean("yatcpowered",state(p).powered);
  ListTag slots=new ListTag();if(field(m,"backpack") instanceof IInventory inv)for(int i=0;i<inv.getSizeInventory();i++){
   var st=inv.getStackInSlot(i);if(st==null)continue;var n=new CompoundTag();n.putInt("Slot",i);st.writeToNBT(n);var core=st.toCore();if(core!=null&&core.stackSize>0)n.putCompound("NativeStack",core.writeToNBT(new CompoundTag()));slots.addTag(n);
  }tag.putList("LegacyYatCBackpack",slots);
  ListTag houses=new ListTag();if(field(m,"registeredHouses") instanceof List<?> list)for(Object x:list)if(x instanceof int[] a&&a.length>=3){var n=new CompoundTag();n.putInt("X",a[0]);n.putInt("Y",a[1]);n.putInt("Z",a[2]);houses.addTag(n);}tag.putList("LegacyYatCHouses",houses);
 }
 public static void read(Player p,CompoundTag tag){
  if(!active(p))return;Object m=mod();set(m,"kScore",tag.getIntegerOrDefault("kscore",0));state(p).powered=tag.getBoolean("yatcpowered");
  if(field(m,"backpack") instanceof IInventory inv){for(int i=0;i<inv.getSizeInventory();i++)inv.setInventorySlotContents(i,null);ListTag l=tag.getList("LegacyYatCBackpack");for(int i=0;i<l.tagCount();i++)if(l.tagAt(i) instanceof CompoundTag n){int j=n.getIntegerOrDefault("Slot",-1);if(j>=0&&j<inv.getSizeInventory()){var core=n.containsKey("NativeStack")?net.minecraft.core.item.ItemStack.readItemStackFromNbt(n.getCompound("NativeStack")):null;inv.setInventorySlotContents(j,core!=null?net.minecraft.src.ItemStack.of(core):net.minecraft.src.ItemStack.loadItemStackFromNBT(n));}}}
  if(field(m,"registeredHouses") instanceof List list){list.clear();ListTag l=tag.getList("LegacyYatCHouses");for(int i=0;i<l.tagCount();i++)if(l.tagAt(i) instanceof CompoundTag n)list.add(new int[]{n.getIntegerOrDefault("X",0),n.getIntegerOrDefault("Y",0),n.getIntegerOrDefault("Z",0)});}
 }
 public static byte[] remapOriginal(byte[] data){
  ClassReader r=new ClassReader(data);String name=r.getClassName();String expected=HASHES.get(name);if(expected==null)return data;
  try{if(!expected.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return data;}catch(Exception e){return data;}
  ClassNode c=new ClassNode();r.accept(c,0);
  if(name.equals("EntityHumanMobs")||name.equals("EntityHelpfulMobs"))for(FieldNode f:c.fields)if((f.access&Opcodes.ACC_PRIVATE)!=0&&f.desc.equals("D")&&(f.name.equals("x")||f.name.equals("z")))f.name="lb$yatc$local$"+f.name;
  for(MethodNode m:c.methods){
   if(name.equals("mod_Creeper")&&m.name.equals("OnTickInGame")){m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"clientTick","(Ljava/lang/Object;Ljava/lang/Object;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));continue;}
   for(AbstractInsnNode i:m.instructions.toArray()){
    if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&t.desc.equals("EntityHelpfulMobs")&&name.equals("EntityHelpfulMobs"))m.instructions.set(t,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"helpful","(Ljava/lang/Object;)Z",false));
    if(i instanceof FieldInsnNode f){
     if(name.equals("EntityBuilderYAtC")&&m.name.equals("w_")&&m.desc.equals("()V")&&f.getOpcode()==Opcodes.PUTFIELD&&f.name.equals("aO")&&f.desc.equals("D")){
       InsnList snap=new InsnList();snap.add(new VarInsnNode(Opcodes.ALOAD,0));snap.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"snapBuilder","(Lsn;)V",false));m.instructions.insert(f,snap);
     }
     if(name.equals("EntityBabyCreeper")&&f.owner.equals("gb")&&f.getOpcode()==Opcodes.PUTFIELD&&f.name.equals("onroids"))m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"grown","(Lgb;Z)V",false));
     if(name.equals("EntityBabyCreeper")&&f.owner.equals("gb")&&f.getOpcode()==Opcodes.PUTFIELD&&f.name.equals("followlevel"))m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"follow","(Lgb;I)V",false));
     if(f.owner.equals(name)&&(name.equals("EntityHumanMobs")||name.equals("EntityHelpfulMobs"))&&f.desc.equals("D")&&(f.name.equals("x")||f.name.equals("z")))f.name="lb$yatc$local$"+f.name;
     if(f.owner.equals("gs")&&f.name.equals("hasexploded")&&f.desc.equals("Z"))m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hasExploded","(Lgs;)Z",false));
     if(f.owner.equals("gs")&&f.name.equals("powered")&&f.desc.equals("Z"))m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"powered","(Lgs;)Z",false));
     if(name.equals("RenderPlayerYAtC")&&m.name.equals("doRenderLivingCopy")&&f.name.equals("bA")&&f.desc.equals("Ljava/lang/String;")){m.instructions.insertBefore(f,new InsnNode(Opcodes.POP));m.instructions.set(f,new InsnNode(Opcodes.ACONST_NULL));}
    }
    if(i instanceof MethodInsnNode a){
     if(name.equals("EntityBuilderYAtC")&&m.name.equals("placeBlockInPlan")&&a.owner.equals("fd")&&a.name.equals("b")&&a.desc.equals("(IIIII)Z"))m.instructions.set(a,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"builderDoor","(Lfd;IIIII)Z",false));
     if(a.owner.equals("gs")&&a.name.equals("addkScore"))m.instructions.set(a,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"addScore","(Lgs;I)I",false));
     if(a.owner.equals("gs")&&a.name.equals("explodekey"))m.instructions.set(a,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"key","(Lgs;Ljava/lang/Object;)V",false));
     if(name.equals("RenderPlayerYAtC")&&m.name.equals("doRenderLivingCopy")&&a.name.equals("q_")&&a.desc.equals("()Ljava/lang/String;"))m.instructions.set(a,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"texture","(Lls;)Ljava/lang/String;",false));
    }
    if(name.equals("mod_Creeper")&&m.name.equals("<init>")&&i.getOpcode()==Opcodes.RETURN)m.instructions.insertBefore(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"activate","()V",false));
   }
  }
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }
}
