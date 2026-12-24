package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;

                                                                                          
                                                                                     
public final class LegacyZiplineCompat {
 private static final Map<String,String> HASHES=Map.of(
    "mod_zipline","a78392f498014c7e75a7112eeecab68620e2d74647a420b7c6bca74ec4b66c7f",
    "BlockBetterFire","1f45df3cea9e21fa5fb840d3f00c2edcacb1dda7c92a18bc9fb73346eeb1ba2b",
    "ItemLeather","b1ad8ad42cf9c0c5b1e2fd17b4a62d5bbf6b5e535840994c5c37255f02d95b83",
    "ItemArrowRope","e6ddc743aaeb98c51966f1382d39901245e8263890d7e0ae18d4aa28238b8708",
    "ItemHandlebar","45527c8f029be14486dee3ed73f3fbf1590ea4647e7f4ce673eb3398ee05dc64",
    "BlockTensile","398597c397de636ba2aa9eeeafe48a832c92b21d1149b1f3959d63c2a8e52f16",
    "BlockRope","12dda8aaa48df569752cfa16307b4a4df033aa6cfd92e4bb7d87ce2d4356a9e4",
    "EntityHandlebar","22a1dbe4ded4fc9f49e09fc7badfc7146ec5d1602b3855a686b79f873294a262",
    "EntityArrowRope","bd9745686b05ab6e598411b36423dbc5dcb4cbb52a78ac5febbd03921950dce1",
    "ModModel","ff2f47c7b432c21336cacfb9a13d07618ed8ce24852eab5b569a3aba9dfa4a80");
 private static final String SELF="com/legacybridge/LegacyZiplineCompat";
 private static volatile boolean exact;
 private static final ThreadLocal<java.util.ArrayDeque<net.minecraft.core.entity.Entity>> MOVING=ThreadLocal.withInitial(java.util.ArrayDeque::new);
 private static final ThreadLocal<org.joml.Matrix4f> CAMERA=new ThreadLocal<>();
 public static void activate(){exact=true;}
 public static void enterMove(net.minecraft.core.entity.Entity e){if(exact)MOVING.get().push(e);}
 public static void leaveMove(){if(exact){var d=MOVING.get();if(!d.isEmpty())d.pop();if(d.isEmpty())MOVING.remove();}}
 public static net.minecraft.core.entity.Entity moving(){return exact?MOVING.get().peek():null;}
 public static java.util.List getCubes(net.minecraft.core.world.World world,net.minecraft.core.entity.Entity entity,net.minecraft.src.AxisAlignedBB aabb){
  enterMove(entity);try{return com.legacybridge.bridge.LegacyEngineBridge.getCubes(world,entity,aabb);}finally{leaveMove();}
 }
 public static java.util.List getCubes(net.minecraft.core.world.World world,net.minecraft.core.entity.Entity entity,org.joml.primitives.AABBd aabb){
  enterMove(entity);try{return com.legacybridge.bridge.LegacyEngineBridge.getCubes(world,entity,aabb);}finally{leaveMove();}
 }
 public static void camera(org.joml.Matrix4f matrix,float partialTick){
  if(!exact)return;var mod=owner();var p=LegacyClientHooks.currentPlayer();if(mod==null||p==null)return;
  CAMERA.set(matrix);
  try{var type=Class.forName("ModCamera",false,mod.classLoader);type.getMethod("modifyCamera",net.minecraft.core.entity.player.Player.class,float.class).invoke(null,p,partialTick);}
  catch(ReflectiveOperationException|LinkageError|RuntimeException e){Logger.warn("[Zipline] original camera hook "+e);}
  finally{CAMERA.remove();}
 }
 public static void cameraRotate(float degrees,float x,float y,float z){
  var m=CAMERA.get();float length=(float)Math.sqrt(x*x+y*y+z*z);
  if(m!=null&&length>0&&Float.isFinite(degrees))m.rotate((float)Math.toRadians(degrees),x/length,y/length,z/length);
 }
 private static final ClassValue<Boolean> TENSILE=new ClassValue<>(){
  @Override protected Boolean computeValue(Class<?> c){
   boolean known=switch(c.getName()){case "BlockRope","BlockRopeBridge","BlockTensile","BlockLeather"->true;default->false;};if(!known)return false;
   var mod=BridgeRuntime.ownerOfClass(c.getName());return mod!=null&&"zipline".equals(mod.id);
  }
 };
 public static boolean tensile(Object b){return exact&&b!=null&&TENSILE.get(b.getClass());}
 private static void resetMountedFall(net.minecraft.core.entity.Entity e){if(e instanceof net.minecraft.core.entity.player.Player p)p.fallDistance=0;}
 public static double riderX(net.minecraft.core.entity.Entity e){resetMountedFall(e);return e.xd;}
 public static double riderZ(net.minecraft.core.entity.Entity e){resetMountedFall(e);return e.zd;}
 public static void legacyTile(int id){net.minecraft.src.Tessellator.forceZiplineTile(id);}
 public static void terrainColor(net.minecraft.src.Tessellator tess,float r,float g,float b){
  if(net.minecraft.src.Tessellator.ziplineTerrain())tess.setColorOpaque_F(1,1,1);else tess.setColorOpaque_F(r,g,b);
 }
 public static String inventoryIcon(LegacyContentRegistry.PendingBlock p){
  if(!exact||p==null||!"zipline".equals(p.modId)||p.shimBlock==null)return null;
  return switch(p.shimBlock.getClass().getName()){case "BlockRope"->"rope_inventory";case "BlockRopeBridge"->"ropebridge_inventory";case "BlockTensile"->"clothsheet_inventory";case "BlockLeather"->"leather_inventory";default->null;};
 }
 public static java.awt.image.BufferedImage inventoryArt(LegacyContentRegistry.PendingBlock p){
  String key=inventoryIcon(p);if(key==null)return null;
  if(key.equals("clothsheet_inventory"))try(var in=LegacyZiplineCompat.class.getResourceAsStream("/b173assets/terrain.png")){
   if(in!=null)return javax.imageio.ImageIO.read(in).getSubimage(0,64,16,16);
  }catch(java.io.IOException e){Logger.warn("[Zipline] original cloth tile "+e);}
  String file=switch(key){case "rope_inventory"->"ropeitem";case "ropebridge_inventory"->"ropebridge";case "leather_inventory"->"leather";default->null;};
  return file==null?null:BridgeRuntime.textures().loadImageForModStrict(p.modId,"/zipline/"+file+".png");
 }
 public static boolean destroyAt(net.minecraft.client.player.controller.PlayerController controller,int x,int y,int z,int side){
  return controller.destroyBlock(new net.minecraft.core.world.pos.TilePos(x,y,z),net.minecraft.core.util.helper.Side.fromId(side));
 }
 public static void syncPosition(net.minecraft.core.entity.Entity e){e.setPos(e.x,e.y,e.z);}
 public static void awardUse(net.minecraft.core.entity.player.Player p,net.minecraft.core.achievement.stat.Stat stat){if(stat!=null)p.triggerAchievement(stat);}
 public static float previousWalk(net.minecraft.core.entity.Entity e){return e.walkDistO;}
 public static void nativeBurn(int legacy,int chance,int burn){
  for(var p:LegacyContentRegistry.blocks())if("zipline".equals(p.modId)&&p.legacyId==legacy&&p.registered&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b){
   net.minecraft.core.block.BlockLogicFire.setFlammable(b,chance,burn);
  }
 }
 public static LegacyModContainer owner(){
  if(!exact)return null;var mod=BridgeRuntime.ownerOfClass("mod_zipline");return mod!=null&&"zipline".equals(mod.id)&&mod.active()&&"1.7.3.1".equals(mod.version)?mod:null;
 }
 public static boolean leather(net.minecraft.core.item.ItemStack stack,net.minecraft.core.world.World world,net.minecraft.core.entity.player.Player player,net.minecraft.core.world.pos.TilePosc pos,net.minecraft.core.util.helper.Side side){
  LegacyModContainer mod=owner();if(mod==null||stack==null||stack.getItem()!=net.minecraft.core.item.Items.LEATHER)return false;
  var item=net.minecraft.src.Item.itemsList[334];if(item==null||!item.getClass().getName().equals("ItemLeather")||item.getClass().getClassLoader()!=mod.classLoader)return false;
  var view=LegacyCompat.stackOf(stack);int before=view.stackSize;
  boolean result=item.onItemUse(view,player,world,pos.x(),pos.y(),pos.z(),side.id);
  if(!player.getGamemode().hasBlockConsumption())view.stackSize=before;
  LegacyCompat.syncBack(view);return result;
 }
 public static boolean bow(net.minecraft.core.item.ItemStack bow,net.minecraft.core.world.World world,net.minecraft.core.entity.player.Player player){
  LegacyModContainer mod=owner();if(mod==null||world.isClientSide)return false;
  int ammoSlot=-1;net.minecraft.core.item.ItemStack saved=null;
  for(int i=0;i<36;i++){var stack=player.inventory.getItem(i);if(stack==null)continue;if(stack.getItem().getClass().getName().equals("ItemArrowRope")){ammoSlot=i;saved=stack.copy();break;}if(stack.getItem()==net.minecraft.core.item.Items.AMMO_ARROW)return false;}
  if(saved==null)return false;
  int originalProjectiles=0;for(var e:world.entities)if(!e.isRemoved()&&e.getClass().getName().equals("EntityArrowRope"))originalProjectiles++;
  BridgeRuntime.pushOwner(mod);
  try{
   var v=LegacyCompat.stackOf(bow);net.minecraft.src.ItemStack[] args={v};
   var type=Class.forName("ModBow",false,mod.classLoader);
   boolean fired=(Boolean)type.getMethod("onItemRightClick",net.minecraft.src.ItemStack[].class,net.minecraft.core.world.World.class,net.minecraft.core.entity.player.Player.class).invoke(null,args,world,player);
   if(fired){bow.damageItem(1,player);return true;}
  }catch(ReflectiveOperationException|LinkageError|RuntimeException e){
   Throwable cause=e instanceof java.lang.reflect.InvocationTargetException x&&x.getCause()!=null?x.getCause():e;
   Logger.warn("[Zipline] original bow hook "+cause);cause.printStackTrace();
   int now=0;for(var en:world.entities)if(!en.isRemoved()&&en.getClass().getName().equals("EntityArrowRope"))now++;
   if(now==originalProjectiles&&ammoSlot>=0)player.inventory.setItem(ammoSlot,saved);
   return true;
  }finally{BridgeRuntime.popOwner();}
  return false;
 }
 public static byte[] remapOriginal(byte[] b) {
  ClassReader r=new ClassReader(b);String hash="TensilePlacer".equals(r.getClassName())?"3015f624e42f6e50a7a3fe870c28f37eb2177b773f0666081120ff77aea59918":HASHES.get(r.getClassName());
  if(hash==null||!hash.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(b))))return b;
  ClassNode c=new ClassNode();r.accept(c,0);
  int changes=0;boolean dismountExit=false;
  for(MethodNode m:c.methods){
   if(c.name.equals("ModModel")&&m.name.equals("render")&&m.desc.equals("(ZZZ)V")){
    InsnList list=new InsnList();list.add(new VarInsnNode(Opcodes.ALOAD,0));list.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"texture","I"));list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"legacyTile","(I)V",false));m.instructions.insert(list);changes++;
   }
   if(c.name.equals("mod_zipline")&&m.name.equals("setFinalStatic")&&m.desc.equals("(Ljava/lang/reflect/Field;Ljava/lang/Object;)V")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new InsnNode(Opcodes.ICONST_1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/reflect/Field","setAccessible","(Z)V",false));
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new InsnNode(Opcodes.ACONST_NULL));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/reflect/Field","set","(Ljava/lang/Object;Ljava/lang/Object;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));changes++;
   }
   for(AbstractInsnNode ins:m.instructions.toArray()){
    if(c.name.equals("mod_zipline")&&m.name.equals("<init>")&&ins.getOpcode()==Opcodes.RETURN){m.instructions.insertBefore(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"activate","()V",false));changes++;}
    if(c.name.equals("mod_zipline")&&m.name.equals("OnTickInGame")&&ins instanceof FieldInsnNode f&&f.name.equals("bi")&&f.desc.equals("F")&&f.getOpcode()==Opcodes.GETFIELD){
     m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"previousWalk","(Lsn;)F",false));changes++;
    }
    if(c.name.equals("BlockBetterFire")&&m.name.equals("setBurnRate_obf")&&ins.getOpcode()==Opcodes.RETURN){
     InsnList list=new InsnList();for(int index=1;index<=3;index++)list.add(new VarInsnNode(Opcodes.ILOAD,index));
     list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"nativeBurn","(III)V",false));m.instructions.insertBefore(ins,list);changes++;
    }
    if(c.name.equals("BlockRope")&&ins instanceof FieldInsnNode f&&f.owner.equals("ModCollision")&&f.name.equals("updatingEntity")&&f.desc.equals("Lsn;")&&f.getOpcode()==Opcodes.GETSTATIC){
     m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"moving","()Lsn;",false));changes++;
    }
    if(c.name.equals("EntityHandlebar")&&m.name.equals("w_")&&ins instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.desc.equals("D")&&(f.name.equals("aP")||f.name.equals("aR"))){
     AbstractInsnNode prior=f.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
     if(prior instanceof FieldInsnNode passenger&&passenger.name.equals("aG")&&passenger.desc.equals("Lsn;")){
      m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,f.name.equals("aP")?"riderX":"riderZ","(Lsn;)D",false));changes++;
     }
    }
    if(c.name.equals("EntityArrowRope")&&ins instanceof FieldInsnNode f&&f.owner.equals("sl")&&f.name.equals("a")&&f.desc.equals("Z")&&f.getOpcode()==Opcodes.PUTFIELD){
     m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/entity/projectile/ProjectileArrow","setDoesArrowBelongToPlayer","(Z)V",false));changes++;
    }
    if(c.name.equals("BlockRope")&&m.name.equals("conformToZipline")&&ins.getOpcode()==Opcodes.RETURN){
     InsnList sync=new InsnList();sync.add(new VarInsnNode(Opcodes.ALOAD,1));sync.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"syncPosition","(Lsn;)V",false));m.instructions.insertBefore(ins,sync);changes++;
    }
    if(ins instanceof MethodInsnNode call){
    if((c.name.equals("EntityArrowRope")||c.name.equals("TensilePlacer"))&&call.owner.equals("ob")&&call.name.equals("b")&&call.desc.equals("(IIII)Z")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"destroyAt","(Lob;IIII)Z",false));changes++;
    }
    if(c.name.equals("EntityHandlebar")&&m.name.equals("w_")&&call.owner.equals(c.name)&&call.name.equals("dismount")&&call.desc.equals("()V")&&!dismountExit){
     m.instructions.insert(call,new InsnNode(Opcodes.RETURN));dismountExit=true;changes++;
    }
    if(c.name.equals("mod_zipline")&&m.name.equals("RenderWorldBlock")&&call.owner.equals("nw")&&call.name.equals("a")&&call.desc.equals("(FFF)V")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"terrainColor","(Lnw;FFF)V",false));changes++;
    }
    if(c.name.equals("EntityArrowRope")&&call.owner.equals("sl")&&call.name.equals("<init>")&&call.desc.equals("(Lfd;Lls;)V")){
     m.instructions.insertBefore(call,new InsnNode(Opcodes.ICONST_1));m.instructions.insertBefore(call,new InsnNode(Opcodes.ICONST_0));call.desc="(Lfd;Lls;ZI)V";changes++;
    }
    if(c.name.equals("EntityArrowRope")&&call.owner.equals("sl")&&call.name.equals("<init>")&&call.desc.equals("(Lfd;DDD)V")){
     m.instructions.insertBefore(call,new InsnNode(Opcodes.ICONST_0));call.desc="(Lfd;DDDI)V";changes++;
    }
    if(c.name.equals("mod_zipline")&&m.name.equals("onBowRightClick")&&call.owner.equals("gs")&&call.name.equals("a")&&call.desc.equals("(Lvr;)V")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"awardUse","(Lgs;Lvr;)V",false));changes++;
    }
    if(c.name.equals("BlockTensile")&&m.name.equals("modifyCamera")&&call.owner.equals("org/lwjgl/opengl/GL11")&&call.name.equals("glRotatef")&&call.desc.equals("(FFFF)V")){
     call.owner=SELF;call.name="cameraRotate";changes++;
    }
    if(c.name.equals("EntityHandlebar")&&call.owner.equals("fd")&&call.name.equals("a")&&call.desc.equals("(Lsn;Leq;)Ljava/util/List;")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"getCubes","(Lfd;Lsn;Leq;)Ljava/util/List;",false));changes++;
    }
    if(c.name.equals("BlockBetterFire")&&call.owner.equals("yq")&&call.name.equals("<init>")&&call.desc.equals("(II)V")){
     m.instructions.insertBefore(call,new InsnNode(Opcodes.ICONST_1));call.desc="(IIZ)V";changes++;
    }
    if(c.name.equals("ItemLeather")&&call.owner.equals("gm")&&call.name.equals("<init>")&&call.desc.equals("(I)V")){
     var prev=call.getPrevious();if(!(prev instanceof IntInsnNode ii)||ii.operand!=78)throw new IllegalStateException("Zipline leather constructor changed");
     m.instructions.set(prev,new IntInsnNode(Opcodes.SIPUSH,334));m.instructions.insertBefore(call,new InsnNode(Opcodes.ICONST_0));call.desc="(IZ)V";changes++;
    }
    if((c.name.equals("ItemArrowRope")||c.name.equals("ItemHandlebar"))&&call.owner.equals("gm")&&call.name.equals("<init>")&&call.desc.equals("(I)V")){
     m.instructions.insertBefore(call,new IntInsnNode(Opcodes.SIPUSH,256));m.instructions.insertBefore(call,new InsnNode(Opcodes.IADD));changes++;
    }
   }}
  }
  int expected=c.name.equals("mod_zipline")?5:c.name.equals("BlockBetterFire")?2:c.name.equals("BlockRope")?6:c.name.equals("EntityArrowRope")?5:c.name.equals("EntityHandlebar")?4:1;
  if(changes!=expected)throw new IllegalStateException("Unexpected Zipline hook count "+c.name+" "+changes);
  Logger.info("[Zipline] exact "+c.name+" compatibility "+changes);
  ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
 }
}
