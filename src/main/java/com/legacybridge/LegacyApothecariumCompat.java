package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                              
                                                                           
                                                                             
                                                               
public final class LegacyApothecariumCompat implements Opcodes {
 private LegacyApothecariumCompat(){}
 private static long serverTime;
 public static boolean dedicated(){return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER;}
 public static double dedicatedElapsed(){if(serverTime==0)serverTime=System.currentTimeMillis();double elapsed=System.currentTimeMillis()-serverTime;serverTime=System.currentTimeMillis();return Math.min(elapsed,1000.0);}
                                                                                                                                                                                                                                                                                           
 private static void addDedicatedTick(ClassNode c){
  for(MethodNode old:c.methods)if(old.name.equals("tickServer"))throw new IllegalStateException("unexpected preexisting tickServer");
  MethodNode m=new MethodNode(ACC_PUBLIC|ACC_STATIC,"tickServer","()V",null,null);InsnList a=m.instructions;String compat="com/legacybridge/LegacyApothecariumCompat", effects="java/util/ArrayList";
  LabelNode start=new LabelNode(),loop=new LabelNode(),next=new LabelNode(),done=new LabelNode();
  a.add(new MethodInsnNode(INVOKESTATIC,compat,"dedicated","()Z",false));a.add(new JumpInsnNode(IFNE,start));a.add(new InsnNode(RETURN));
  a.add(start);a.add(new FrameNode(F_SAME,0,null,0,null));a.add(new MethodInsnNode(INVOKESTATIC,compat,"dedicatedElapsed","()D",false));a.add(new VarInsnNode(DSTORE,0));a.add(new InsnNode(ICONST_0));a.add(new VarInsnNode(ISTORE,2));
  a.add(loop);a.add(new FrameNode(F_APPEND,2,new Object[]{DOUBLE,INTEGER},0,null));a.add(new VarInsnNode(ILOAD,2));a.add(new FieldInsnNode(GETSTATIC,c.name,"effects","Ljava/util/ArrayList;"));a.add(new MethodInsnNode(INVOKEVIRTUAL,effects,"size","()I",false));a.add(new JumpInsnNode(IF_ICMPGE,done));
  a.add(new FieldInsnNode(GETSTATIC,c.name,"effects","Ljava/util/ArrayList;"));a.add(new VarInsnNode(ILOAD,2));a.add(new MethodInsnNode(INVOKEVIRTUAL,effects,"get","(I)Ljava/lang/Object;",false));a.add(new TypeInsnNode(CHECKCAST,"Alchemy_PotionEffect"));a.add(new VarInsnNode(DLOAD,0));a.add(new MethodInsnNode(INVOKEVIRTUAL,"Alchemy_PotionEffect","update","(D)Z",false));a.add(new JumpInsnNode(IFEQ,next));
  a.add(new FieldInsnNode(GETSTATIC,c.name,"effects","Ljava/util/ArrayList;"));a.add(new VarInsnNode(ILOAD,2));a.add(new IincInsnNode(2,-1));a.add(new MethodInsnNode(INVOKEVIRTUAL,effects,"remove","(I)Ljava/lang/Object;",false));a.add(new InsnNode(POP));
  a.add(next);a.add(new FrameNode(F_SAME,0,null,0,null));a.add(new IincInsnNode(2,1));a.add(new JumpInsnNode(GOTO,loop));
  a.add(done);a.add(new FrameNode(F_SAME,0,null,0,null));a.add(new InsnNode(RETURN));c.methods.add(m);
 }
                                                                                
                                                                              
 public static boolean dispenserProvider(net.minecraft.core.world.World world,int x,int y,int z,int id){
  if(id<=0||world==null)return false;
  for(int[] d:new int[][]{{0,-1,0},{0,1,0},{-1,0,0},{1,0,0},{0,0,-1},{0,0,1}}){
   var b=world.getBlockType(new net.minecraft.core.world.pos.TilePos(x+d[0],y+d[1],z+d[2]));
   if(b==null||!b.isSignalSource())continue;
   int legacy=LegacyIdMap.legacyBlockId(b);
   if((legacy<0?b.id():legacy)==id)return true;
  }
  var list=net.minecraft.src.Block.blocksList;
  return id<list.length&&list[id]!=null&&list[id].canProvidePower();
 }
 private static byte[] remapDispenser(ClassReader r,byte[] b){
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("e1f1da6b8b427fa5246582e7bf8124bdbd721b78dd309440c05fc048286c0b5b"))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int n=0;
   for(MethodNode m:c.methods)if(m.name.equals("b")&&m.desc.equals("(Lfd;IIII)V")){
    for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")&&f.desc.equals("[Luu;")){
     AbstractInsnNode a=ins.getNext(),h=a.getNext(),i=h.getNext();
     if(!(a instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&v.var==5&&h.getOpcode()==AALOAD&&i instanceof MethodInsnNode l&&l.owner.equals("uu")&&l.name.equals("f")&&l.desc.equals("()Z")))return b;
     InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,1));q.add(new VarInsnNode(ILOAD,2));q.add(new VarInsnNode(ILOAD,3));q.add(new VarInsnNode(ILOAD,4));q.add(new VarInsnNode(ILOAD,5));q.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyApothecariumCompat","dispenserProvider","(Lnet/minecraft/core/world/World;IIII)Z",false));
     m.instructions.insertBefore(ins,q);m.instructions.remove(ins);m.instructions.remove(a);m.instructions.remove(h);m.instructions.remove(i);n++;
    }
   }
   if(n!=1)return b;ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[Apothecarium] restored original vial dispenser native signal provider check");return out.toByteArray();
  }catch(Exception e){Logger.warn("[Apothecarium] exact vial dispenser rejected: "+e);return b;}
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(r.getClassName().equals("Alchemy_BlockVialDispenser"))return remapDispenser(r,b);if(!r.getClassName().equals("mod_Apothecarium"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("b398667fd327d9bdfeafbd44af86a9f605585419cd5bf4907752f7929d7341ff"))return b;
   ClassNode cn=new ClassNode();r.accept(cn,0);int total=0;
   for(MethodNode m:cn.methods)if((m.name.equals("isReagent")&&m.desc.equals("(Liz;)Z"))||(m.name.equals("getPotency")&&m.desc.equals("(Liz;)I"))){
    int n=0;
    for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof TypeInsnNode t&&t.getOpcode()==INSTANCEOF&&t.desc.equals("km")){
     InsnList a=new InsnList();a.add(new InsnNode(DUP));a.add(new FieldInsnNode(GETSTATIC,"gm","aU","Lgm;"));a.add(new MethodInsnNode(INVOKESTATIC,"java/util/Objects","equals","(Ljava/lang/Object;Ljava/lang/Object;)Z",false));a.add(new InsnNode(SWAP));a.add(new TypeInsnNode(INSTANCEOF,t.desc));a.add(new InsnNode(IOR));m.instructions.insertBefore(ins,a);m.instructions.remove(ins);n++;
    }
    if(n!=1)return b;total+=n;
   }
   if(total!=2)return b;
   addDedicatedTick(cn);
   ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);cn.accept(out);
   Logger.info("[Apothecarium] restored original dye identity and dedicated effect tick");return out.toByteArray();
  }catch(Exception e){Logger.warn("[Apothecarium] exact dye compatibility rejected: "+e);return b;}
 }
}
