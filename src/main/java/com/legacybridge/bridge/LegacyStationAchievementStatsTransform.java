package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyStationAchievementStatsTransform implements Opcodes {
 private static final String P="net/modificationstation/stationapi/api/",SELF=P+"template/stat/StatTemplate",REG=P+"registry/StatRegistry",ENTRY=P+"registry/RegistryEntry$Reference$IntrusiveReserved";
 private static final String DESC="(Lnet/minecraft/core/achievement/stat/Stat;L"+P+"util/Identifier;)V";
 private LegacyStationAchievementStatsTransform(){}
 public static byte[] transform(byte[] raw){
  var cr=new ClassReader(raw);if(!SELF.equals(cr.getClassName()))return raw;
  var c=new ClassNode();cr.accept(c,0);int count=0;
  for(var m:c.methods){if(!m.name.equals("onConstructor")||!m.desc.equals(DESC)||(m.access&ACC_STATIC)==0)continue;
   MethodInsnNode helper=null,register=null;
   for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==INVOKESTATIC){
    if(x.owner.equals("com/legacybridge/LegacyCompat")&&x.name.equals("achievementStatId")&&x.desc.equals("(Ljava/lang/Object;)I"))helper=x;
    if(x.owner.equals(P+"registry/Registry")&&x.name.equals("register")&&x.desc.equals("(L"+P+"registry/Registry;IL"+P+"util/Identifier;Ljava/lang/Object;)Ljava/lang/Object;"))register=x;
   }
   if(helper==null||register==null)throw new IllegalStateException("Unsupported original Station StatTemplate registration ABI");
   var prior=helper.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
   if(!(prior instanceof VarInsnNode load)||load.getOpcode()!=ALOAD||load.var!=0)throw new IllegalStateException("Unsupported source StatTemplate raw ID argument");
   int local=m.maxLocals;m.maxLocals=local+1;
   var reserve=new InsnList();reserve.add(new FieldInsnNode(GETSTATIC,REG,"INSTANCE","L"+REG+";"));reserve.add(new VarInsnNode(ALOAD,0));
   reserve.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyStationAchievementStats","requestedRawId","(Ljava/lang/Object;)I",false));reserve.add(new VarInsnNode(ALOAD,0));
   reserve.add(new MethodInsnNode(INVOKEVIRTUAL,REG,"createReservedEntry","(ILjava/lang/Object;)L"+ENTRY+";",false));reserve.add(new MethodInsnNode(INVOKEVIRTUAL,ENTRY,"reservedRawId","()I",false));reserve.add(new VarInsnNode(ISTORE,local));
   m.instructions.insert(reserve);m.instructions.set(load,new VarInsnNode(ILOAD,local));m.instructions.remove(helper);



   InsnList nativeStat=new InsnList();nativeStat.add(new InsnNode(DUP));nativeStat.add(new VarInsnNode(ALOAD,0));nativeStat.add(new VarInsnNode(ILOAD,local));
   nativeStat.add(new FieldInsnNode(GETSTATIC,REG,"INSTANCE","L"+REG+";"));nativeStat.add(new VarInsnNode(ALOAD,0));nativeStat.add(new MethodInsnNode(INVOKEVIRTUAL,REG,"getRawId","(Ljava/lang/Object;)I",false));
   nativeStat.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyStationAchievementStats","registerNative","(Ljava/lang/Object;Ljava/lang/Object;II)V",false));m.instructions.insert(register,nativeStat);count++;
  }
  if(count!=1)throw new IllegalStateException("Unreviewed original Station StatTemplate registration count "+count);
  var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);return cw.toByteArray();
 }
}
