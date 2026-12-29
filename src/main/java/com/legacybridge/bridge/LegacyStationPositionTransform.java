package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyStationPositionTransform{
 private static final String API="net/modificationstation/stationapi/api/",POS="net/minecraft/core/world/chunk/ChunkPosition";
 private static final String MUTABLE=API+"util/math/MutableBlockPos", ACCESS="net/modificationstation/stationapi/mixin/maths/TilePosAccessor";
 private LegacyStationPositionTransform(){}
 public static byte[] transform(byte[] bytes,boolean exactStation,boolean reviewedStation){
  ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);boolean changed=false,worldGet=false;
  if(exactStation&&node.name.equals(MUTABLE)){replaceAccess(node);changed=true;}
  for(MethodNode m:node.methods)for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&(call.getOpcode()==Opcodes.INVOKEVIRTUAL||(node.name.equals(MUTABLE)&&call.getOpcode()==Opcodes.INVOKESPECIAL))){
   if(reviewedStation&&(call.owner.equals(POS)||call.owner.equals(MUTABLE))&&vertical(call))changed=true;
   else if(call.owner.equals(POS)&&map(call))changed=true;
   else if(call.owner.equals(MUTABLE)&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.desc.equals("()I")&&map(call))changed=true;
   else if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockState")&&call.desc.equals("(L"+POS+";)L"+API+"block/BlockState;")){
    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationWorldGetPosition";call.desc="(Lnet/minecraft/core/world/World;L"+POS+";)L"+API+"block/BlockState;";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;worldGet=changed=true;
   }
  }
  if(worldGet)addWorldGet(node);
  if(!changed)return bytes;ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
 }
 private static void replaceAccess(ClassNode node){
  if(!node.superName.equals(POS))throw new IllegalStateException("Unexpected source mutable position parent");
  int fields=0,ctor=0,sets=0;
  for(FieldNode field:node.fields)if(field.name.equals("_super")&&field.desc.equals("L"+ACCESS+";"))fields++;
  for(MethodNode method:node.methods)for(AbstractInsnNode i:method.instructions.toArray()){
   if(i instanceof FieldInsnNode field&&field.owner.equals(MUTABLE)&&field.name.equals("_super")&&field.desc.equals("L"+ACCESS+";")){
    if(field.getOpcode()==Opcodes.PUTFIELD&&method.name.equals("<init>")&&method.desc.equals("(III)V")){
     AbstractInsnNode cast=prior(field),target=prior(cast),receiver=prior(target);
     if(!(cast instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.CHECKCAST||!t.desc.equals(ACCESS)||!(target instanceof VarInsnNode a)||a.getOpcode()!=Opcodes.ALOAD||a.var!=0||!(receiver instanceof VarInsnNode b)||b.getOpcode()!=Opcodes.ALOAD||b.var!=0)throw new IllegalStateException("Unexpected source mutable constructor");
     for(AbstractInsnNode remove:new AbstractInsnNode[]{receiver,target,cast,field})method.instructions.remove(remove);ctor++;
    }else if(field.getOpcode()==Opcodes.GETFIELD&&method.name.matches("set[XYZ]")&&method.desc.equals("(I)L"+MUTABLE+";")){method.instructions.remove(field);}
    else throw new IllegalStateException("Unexpected source mutable accessor field usage");
   }else if(i instanceof MethodInsnNode call&&call.owner.equals(ACCESS)&&call.getOpcode()==Opcodes.INVOKEINTERFACE&&call.name.matches("stationapi_set[XYZ]")&&call.desc.equals("(I)V")){
    call.setOpcode(Opcodes.INVOKESTATIC);call.name=call.name.substring(11);call.owner="com/legacybridge/bridge/LegacyStationPositionMath";call.desc="(L"+POS+";I)V";call.itf=false;sets++;
   }
  }
  if(fields!=1||ctor!=1||sets!=3)throw new IllegalStateException("Unexpected source mutable accessor shape "+fields+"/"+ctor+"/"+sets);
  node.fields.removeIf(f->f.name.equals("_super")&&f.desc.equals("L"+ACCESS+";"));
 }
 private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
 private static void addWorldGet(ClassNode node){
  String world="Lnet/minecraft/core/world/World;",state=API+"block/BlockState",desc="("+world+"L"+POS+";)L"+state+";";
  for(MethodNode original:node.methods)if(original.name.equals("lb$stationWorldGetPosition")&&original.desc.equals(desc))throw new IllegalStateException("Reserved Station world position method collision");
  MethodNode m=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,"lb$stationWorldGetPosition",desc,null,null);
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
  for(String axis:new String[]{"x","y","z"}){m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,POS,axis,"I"));}
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState","get","("+world+"III)Ljava/lang/Object;",false));
  m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,state));m.instructions.add(new InsnNode(Opcodes.ARETURN));node.methods.add(m);
 }
 private static boolean vertical(MethodInsnNode call){
  String pos="L"+POS+";";
  if(!call.name.equals("up")&&!call.name.equals("down"))return false;
  if(!call.desc.equals("()"+pos)&&!call.desc.equals("(I)"+pos))return false;
  call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationPositionMath";call.desc="("+pos+call.desc.substring(1);call.itf=false;return true;
 }
 private static boolean map(MethodInsnNode call){
  String position="L"+POS+";",direction="L"+API+"util/math/Direction;",axis="L"+API+"util/math/Direction$Axis;";
  String name=null,desc=null;
  if(call.desc.equals("()I")){name=switch(call.name){case "getX"->"x";case "getY"->"y";case "getZ"->"z";default->null;};if(name!=null)desc="("+position+")I";}
  else if(call.name.equals("offset")&&call.desc.equals("("+direction+")"+position)){name="offset";desc="("+position+"Ljava/lang/Object;)"+position;}
  else if(call.name.equals("offset")&&call.desc.equals("("+direction+"I)"+position)){name="offset";desc="("+position+"Ljava/lang/Object;I)"+position;}
  else if(call.name.equals("offset")&&call.desc.equals("("+axis+"I)"+position)){name="offsetAxis";desc="("+position+"Ljava/lang/Object;I)"+position;}
  else if(call.name.equals("toImmutable")&&call.desc.equals("()"+position)){name="immutable";desc="("+position+")"+position;}
  else if(call.name.equals("add")&&(call.desc.equals("(III)"+position)||call.desc.equals("(DDD)"+position))){name="add";desc="("+position+call.desc.substring(1);}
  else if(call.name.equals("multiply")&&call.desc.equals("(I)"+position)){name="multiply";desc="("+position+"I)"+position;}
  else if(call.name.equals("withY")&&call.desc.equals("(I)"+position)){name="withY";desc="("+position+"I)"+position;}
  else if(call.name.equals("rotate")&&call.desc.equals("(L"+API+"util/BlockRotation;)"+position)){name="rotate";desc="("+position+"Ljava/lang/Object;)"+position;}
  if(name==null)return false;
  call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationPositionMath";call.name=name;call.desc=desc;call.itf=false;return true;
 }
}
