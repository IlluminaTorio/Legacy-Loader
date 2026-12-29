package com.legacybridge.bridge;
import java.lang.reflect.InvocationTargetException;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.src.Block;
import net.minecraft.src.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;

public final class LegacyStationPlacementCompat {
 private static final String API="net/modificationstation/stationapi/api/", CTX=API+"item/ItemPlacementContext", STATE=API+"block/BlockState", POS="net/minecraft/core/world/chunk/ChunkPosition", DIR=API+"util/math/Direction", WORLD="net/minecraft/core/world/World", BLOCK="net/minecraft/src/Block", SELF="com/legacybridge/bridge/LegacyStationPlacementCompat";
 private static String t(String n){return "L"+n+";";}
 private static boolean match(MethodInsnNode c,String owner,String name,String desc){return c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals(owner)&&c.name.equals(name)&&c.desc.equals(desc);}
 private static void staticCall(MethodInsnNode c,String owner,String name,String desc){c.setOpcode(Opcodes.INVOKESTATIC);c.owner=owner;c.name=name;c.desc=desc;c.itf=false;}
 public static byte[] transform(byte[] raw){
  ClassReader reader=new ClassReader(raw);String name=reader.getClassName();
  String placementImpl="net/modificationstation/stationapi/impl/block/PlacementStateImpl";
  if(!name.equals(CTX)&&!name.equals(API+"block/AbstractBlockState")&&!name.equals(API+"template/item/BlockStateItem")&&!name.equals(placementImpl))return raw;
  if(name.equals(placementImpl)){
    ClassNode node=new ClassNode();reader.accept(node,0);int count=0,setCount=0;
    for(MethodNode m:node.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
      if(m.name.equals("handleBlockPlacement")&&match(c,BLOCK,"getPlacementState","("+t(CTX)+")"+t(STATE))){
        staticCall(c,SELF,"placementState","("+t(BLOCK)+"Ljava/lang/Object;)Ljava/lang/Object;");m.instructions.insert(c,new TypeInsnNode(Opcodes.CHECKCAST,STATE));count++;
      }else if(m.name.equals("lambda$handleBlockPlacement$0")&&match(c,WORLD,"setBlock","(III"+t(STATE)+"I)"+t(STATE))){
        staticCall(c,"com/legacybridge/bridge/LegacyStationWorldState","setWithMeta","("+t(WORLD)+"IIILjava/lang/Object;I)Ljava/lang/Object;");setCount++;
      }
    }
    if(count!=1||setCount!=1)throw new IllegalStateException("Unexpected source PlacementStateImpl ABI "+count+"/"+setCount);
    ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }
  ClassNode n=new ClassNode();reader.accept(n,0);int off=0,coords=0,world=0,replace=0,collision=0,place=0;
  for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
   if(name.equals(CTX)){
    if(match(c,POS,"offset","("+t(DIR)+")"+t(POS))){staticCall(c,name,"lb$placementOffset","("+t(POS)+t(DIR)+")"+t(POS));off++;}
    else if(c.owner.equals(POS)&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.desc.equals("()I")&&(c.name.equals("getX")||c.name.equals("getY")||c.name.equals("getZ"))){m.instructions.set(c,new FieldInsnNode(Opcodes.GETFIELD,POS,c.name.substring(3).toLowerCase(java.util.Locale.ROOT),"I"));coords++;}
    else if(match(c,WORLD,"getBlockState","("+t(POS)+")"+t(STATE))){staticCall(c,name,"lb$placementState","("+t(WORLD)+t(POS)+")"+t(STATE));world++;}
   }else if(name.equals(API+"block/AbstractBlockState")&&m.name.equals("canReplace")&&match(c,BLOCK,"canReplace","("+t(STATE)+t(CTX)+")Z")){staticCall(c,SELF,"canReplace","("+t(BLOCK)+"Ljava/lang/Object;Ljava/lang/Object;)Z");replace++;}
   else if(name.equals(API+"template/item/BlockStateItem")&&m.name.equals("onItemUse")){
    if(match(c,WORLD,"checkIfAABBIsClear","(Lorg/joml/primitives/AABBd;)Z")){c.desc="(Lorg/joml/primitives/AABBdc;)Z";collision++;}
    else if(match(c,BLOCK,"canPlaceBlockOnSide","("+t(WORLD)+"IIII)Z")){staticCall(c,SELF,"canPlaceOnSide","("+t(BLOCK)+t(WORLD)+"IIII)Z");place++;}
   }
  }
  if(name.equals(CTX)){
   if(off!=1||coords!=6||world!=1)throw new IllegalStateException("Unexpected source ItemPlacementContext ABI "+off+"/"+coords+"/"+world);
   String offset="("+t(POS)+t(DIR)+")"+t(POS),state="("+t(WORLD)+t(POS)+")"+t(STATE);
   if(n.methods.stream().anyMatch(m->m.name.equals("lb$placementOffset")||m.name.equals("lb$placementState")))throw new IllegalStateException("Reserved placement helper collision");
   if(n.methods.stream().noneMatch(m->m.name.equals("lb$stationWorldGet")&&m.desc.equals("("+t(WORLD)+"III)"+t(STATE))))throw new IllegalStateException("Missing source world state bridge");
   MethodNode a=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,"lb$placementOffset",offset,null,null);InsnList p=a.instructions;p.add(new TypeInsnNode(Opcodes.NEW,POS));p.add(new InsnNode(Opcodes.DUP));
   for(String axis:new String[]{"X","Y","Z"}){p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new FieldInsnNode(Opcodes.GETFIELD,POS,axis.toLowerCase(java.util.Locale.ROOT),"I"));p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,DIR,"getOffset"+axis,"()I",false));p.add(new InsnNode(Opcodes.IADD));}
   p.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,POS,"<init>","(III)V",false));p.add(new InsnNode(Opcodes.ARETURN));n.methods.add(a);
   MethodNode b=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,"lb$placementState",state,null,null);p=b.instructions;p.add(new VarInsnNode(Opcodes.ALOAD,0));for(String f:new String[]{"x","y","z"}){p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new FieldInsnNode(Opcodes.GETFIELD,POS,f,"I"));}p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,name,"lb$stationWorldGet","("+t(WORLD)+"III)"+t(STATE),false));p.add(new InsnNode(Opcodes.ARETURN));n.methods.add(b);
  }else if(name.equals(API+"block/AbstractBlockState")){if(replace!=1)throw new IllegalStateException("Unexpected source canReplace calls "+replace);}
  else if(collision!=1||place!=1)throw new IllegalStateException("Unexpected source BlockStateItem calls "+collision+"/"+place);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);return writer.toByteArray();
 }
 public static Object placementState(Block block,Object context){
  if(block==null||context==null)return null;
  try{
   Class<?> ctx=Class.forName(CTX.replace('/','.'),false,context.getClass().getClassLoader());
   if(!ctx.isInstance(context))return null;
   java.lang.reflect.Method method=null;try{method=block.getClass().getMethod("getPlacementState",ctx);}catch(NoSuchMethodException absent){}
   if(method==null)return LegacyStationState.defaultState(block);
   if(!method.canAccess(block))method.setAccessible(true);
   return method.invoke(block,context);
  }catch(InvocationTargetException error){Throwable e=error.getCause();if(e instanceof RuntimeException r)throw r;if(e instanceof Error fatal)throw fatal;throw new IllegalStateException("Original placement state callback failed",e);}
  catch(ReflectiveOperationException error){throw new IllegalStateException("Original placement state unavailable",error);}
 }
 public static boolean canReplace(Block block,Object state,Object context){
  try {
   if(block==null||state==null||context==null)return false;
   ClassLoader loader=state.getClass().getClassLoader();Class<?> st=Class.forName(STATE.replace('/','.'),false,loader),ct=Class.forName(CTX.replace('/','.'),false,loader);
   if(!st.isInstance(state)||!ct.isInstance(context))return false;
   java.lang.reflect.Method method=null;try{method=block.getClass().getMethod("canReplace",st,ct);}catch(NoSuchMethodException absent){}
   if(method!=null){if(!method.canAccess(block))method.setAccessible(true);return Boolean.TRUE.equals(method.invoke(block,state,context));}
   if(block.blockMaterial==null||!block.blockMaterial.isReplaceable())return false;
   Object held=ct.getMethod("getStack").invoke(context);
   return held==null||(held instanceof ItemStack stack&&!stack.isOf(block.asItem()));
  }catch(InvocationTargetException error){Throwable e=error.getCause();if(e instanceof RuntimeException r)throw r;if(e instanceof Error fatal)throw fatal;throw new IllegalStateException("Original canReplace callback failed",e);}
  catch(ReflectiveOperationException error){throw new IllegalStateException("Original placement context unavailable",error);}
 }
 public static boolean canPlaceOnSide(Block block,World world,int x,int y,int z,int side){
  if(block==null||world==null||side<0||side>5)return false;
  var stock=LegacyStationNativeStates.nativeOf(block);if(stock!=null)return stock.getLogic().canPlaceOnSide(world,new TilePos(x,y,z),Side.fromId(side));
  return block.canPlaceBlockOnSide(world,x,y,z,side);
 }
 public static int nativePlacedData(Block block,net.minecraft.core.entity.player.Player player,net.minecraft.core.item.ItemStack stack,World world,net.minecraft.core.world.pos.TilePosc pos,Side side,double xOff,double yOff,int fallback){
  if(!LegacyStationContent.namedBlock(block)||player==null||stack==null||side==null||fallback<0||fallback>15||LegacyStationState.propertyless(block)||LegacyStationState.wideBlock(block))return fallback;
  try{
   ClassLoader loader=block.getClass().getClassLoader();Class<?> ct;
   try{ct=Class.forName(CTX.replace('/','.'),false,loader);}catch(ClassNotFoundException oldSource){return fallback;}


   if(java.util.Arrays.stream(ct.getDeclaredMethods()).noneMatch(m->m.getName().equals("lb$placementOffset")&&m.isSynthetic()))return fallback;
   java.lang.reflect.Method method;
   try{method=block.getClass().getMethod("getPlacementState",ct);}catch(NoSuchMethodException absent){return fallback;}
   var constructor=ct.getConstructor(net.minecraft.core.entity.player.Player.class,net.minecraft.src.ItemStack.class,net.minecraft.src.MovingObjectPosition.class);
   var clicked=new TilePos(pos).add(side.direction().opposite());
   var original=com.legacybridge.LegacyCompat.stackOf(stack);
   var state=constructor.newInstance(player,original,new net.minecraft.src.MovingObjectPosition(clicked.x(),clicked.y(),clicked.z(),side.id,new net.minecraft.src.Vec3D(pos.x(),pos.y(),pos.z())));
   var target=(net.minecraft.core.world.chunk.ChunkPosition)ct.getMethod("getBlockPos").invoke(state);
   if(target.x!=pos.x()||target.y!=pos.y()||target.z!=pos.z()){
    state=constructor.newInstance(player,original,new net.minecraft.src.MovingObjectPosition(pos.x(),pos.y(),pos.z(),side.id,new net.minecraft.src.Vec3D(pos.x(),pos.y(),pos.z())));
    target=(net.minecraft.core.world.chunk.ChunkPosition)ct.getMethod("getBlockPos").invoke(state);
    if(target.x!=pos.x()||target.y!=pos.y()||target.z!=pos.z())return fallback;
   }
   Object chosen=method.invoke(block,state);
   return chosen==null?fallback:LegacyStationState.dataForState(block,chosen,fallback);
  }catch(InvocationTargetException error){Throwable e=error.getCause();if(e instanceof RuntimeException r)throw r;if(e instanceof Error fatal)throw fatal;throw new IllegalStateException("Original native placement callback failed",e);}
  catch(ReflectiveOperationException error){throw new IllegalStateException("Original native placement context unavailable",error);}
 }
 private LegacyStationPlacementCompat(){}
}
