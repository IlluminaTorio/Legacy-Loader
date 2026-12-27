package com.legacybridge;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.MobChicken;
import net.minecraft.core.entity.animal.MobCow;
import net.minecraft.core.world.World;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyMillenaireAnimalGoodsCompat implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireAnimalGoodsCompat";
    private LegacyMillenaireAnimalGoodsCompat(){}
    private static final ReferenceQueue<Entity> QUEUE=new ReferenceQueue<>();


    private static final class Identity extends WeakReference<Entity>{
        final int hash;Identity(Entity e,ReferenceQueue<Entity> q){super(e,q);hash=System.identityHashCode(e);}
        public int hashCode(){return hash;}public boolean equals(Object x){return x==this||x instanceof Identity k&&get()!=null&&get()==k.get();}
    }
    private record Pending(WeakReference<Entity> target,int id,boolean cow){}
    private static final Map<Identity,Pending> PENDING=new HashMap<>();
    private static void expunge(){java.lang.ref.Reference<? extends Entity> gone;while((gone=QUEUE.poll())!=null)PENDING.remove(gone);}
    private static Identity key(Entity e){return new Identity(e,null);}
    public static synchronized void markChicken(Object worker,Object target,int id,int amount){
        if(!(worker instanceof Entity actor))return;expunge();PENDING.remove(key(actor));
        if(amount==1&&target instanceof MobChicken chicken&&!chicken.removed&&chicken.getHealth()>0)PENDING.put(new Identity(actor,QUEUE),new Pending(new WeakReference<>(chicken),id,false));
    }
    public static synchronized void markButcher(Object worker,Object target,int id){
        if(!(worker instanceof Entity actor))return;expunge();PENDING.remove(key(actor));
        if(target instanceof MobCow cow&&!cow.removed&&cow.getHealth()>0)PENDING.put(new Identity(actor,QUEUE),new Pending(new WeakReference<>(cow),id,true));
    }
    public static synchronized boolean beforeAttack(Object worker,Object target){
        if(!(worker instanceof Entity actor)||!(target instanceof Mob animal))return false;expunge();Pending p=PENDING.get(key(actor));return p!=null&&p.target.get()==animal&&!animal.removed&&animal.getHealth()>0;
    }
    public static void afterAttack(boolean originalResult,boolean wasLivingSelected,Object worker,Object target){
        if(!wasLivingSelected||!(worker instanceof Entity actor)||!(target instanceof Mob animal)||animal.getHealth()>0)return;
        Pending pending; synchronized(LegacyMillenaireAnimalGoodsCompat.class){expunge();pending=PENDING.get(key(actor));if(pending==null||pending.target.get()!=animal)return;PENDING.remove(key(actor));}


        if(pending.cow){



            if(!chance(actor,20)||!hasTripesTag(actor))return;
        }
        invoke(actor,"addToInv",new Class<?>[]{int.class,int.class},pending.id,1);
    }


    public static List<?> liveAnimals(List<?> animals){
        if(animals==null)return null;ArrayList<Object> live=null;int index=0;
        for(Object a:animals){boolean alive=a instanceof Mob mob&&!mob.removed&&mob.getHealth()>0;if(!alive&&live==null)live=new ArrayList<>(animals.subList(0,index));if(alive&&live!=null)live.add(a);index++;}
        return live==null?animals:live;
    }



    public static boolean allowButcherTarget(Object worker,Object target){
        if(!(target instanceof MobChicken)||!(worker instanceof Entity actor))return true;
        Object home=invoke(actor,"getHouse",new Class<?>[0]),point=invoke(home,"getPos",new Class<?>[0]);
        try{Class<?> helper=Class.forName("MLHelper",true,actor.getClass().getClassLoader());Method query=helper.getDeclaredMethod("getEntitiesWithinAABB",World.class,Class.class,point.getClass(),int.class,int.class);query.setAccessible(true);
            List<?> live=liveAnimals((List<?>)query.invoke(null,actor.world,MobChicken.class,point,30,10));return live!=null&&live.size()>2;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Exact Millenaire living flock query",e);}
    }
    private static Object invoke(Object o,String name,Class<?>[] sig,Object... args){try{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name,sig);m.setAccessible(true);return m.invoke(o,args);}catch(NoSuchMethodException missing){}throw new NoSuchMethodException(name);}catch(ReflectiveOperationException e){throw new IllegalStateException("Exact Millenaire livestock reward API "+name,e);}}
    private static Object field(Object o,String name){try{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException missing){}throw new NoSuchFieldException(name);}catch(ReflectiveOperationException e){throw new IllegalStateException("Exact Millenaire livestock tag field "+name,e);}}
    private static boolean chance(Entity actor,int n){try{Class<?> helper=Class.forName("MLHelper",true,actor.getClass().getClassLoader());Method m=helper.getDeclaredMethod("chanceOn",int.class);m.setAccessible(true);return Boolean.TRUE.equals(m.invoke(null,n));}catch(ReflectiveOperationException e){throw new IllegalStateException("Exact Millenaire original chanceOn",e);}}
    private static boolean hasTripesTag(Entity actor){Object culture=invoke(actor,"getCulture",new Class<?>[0]);Object good=((Map<?,?>)field(culture,"goods")).get("tripes");if(good==null)return false;Object tag=field(good,"requiredTag");if(tag==null)return true;Object home=invoke(actor,"getHouse",new Class<?>[0]);return ((Collection<?>)field(field(home,"location"),"tags")).contains(tag);}

    static String source(byte[] raw){String name=new ClassReader(raw).getClassName(),expected=switch(name){
        case "MLEntityVillager"->"fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de";
        case "MLGoalIndianSlaughterChicken"->"027a6103e843df2c3a6731df8ef989af900fa59c48148cb7159f7fd05409763a";
        case "MLGoalCattleFarmerTakeAnimalGoods"->"d35711a4785c2eb9c754dd69dc0e9116d8ae86e53dea5f9339362f450b1b1779";
        default->null;};return expected!=null&&LegacyPortalOriginCompat.sourceClass(raw,expected)?name:null;}
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean field(AbstractInsnNode i,int op,String owner,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);}
    private static boolean aload(AbstractInsnNode i,int n){return i instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==n;}
    static byte[] remapVerified(byte[] raw,String source){
        if(source==null)return raw;ClassReader reader=new ClassReader(raw);if(!source.equals(reader.getClassName()))return raw;ClassNode node=new ClassNode();reader.accept(node,0);int modified=0,also=0;
        if(!source.equals("MLEntityVillager")){
            int queried=0;
            for(MethodNode m:node.methods)if(m.name.equals("isPossible")||m.name.equals("getDestination")||m.name.equals("performAction"))for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"MLHelper","getEntitiesWithinAABB","(Lfd;Ljava/lang/Class;LMLPoint;II)Ljava/util/List;")){
                m.instructions.insert(i,new MethodInsnNode(INVOKESTATIC,SELF,"liveAnimals","(Ljava/util/List;)Ljava/util/List;",false));queried++;
            }
            if(queried!=3)return raw;



            int guarded=0;
            for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
                LabelNode continueAction=new LabelNode();InsnList check=new InsnList();check.add(new VarInsnNode(ALOAD,0));check.add(new VarInsnNode(ALOAD,1));check.add(new MethodInsnNode(INVOKEVIRTUAL,source,"isPossible","(LMLEntityVillager;)Z",false));check.add(new JumpInsnNode(IFNE,continueAction));check.add(new InsnNode(ICONST_1));check.add(new InsnNode(IRETURN));check.add(continueAction);check.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(check);guarded++;
            }
            if(guarded!=1)return raw;
        }
        if(source.equals("MLEntityVillager")){
            for(MethodNode m:node.methods)if(m.name.equals("a")&&m.desc.equals("(Lsn;F)V"))for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"sn","a","(Lsn;I)Z")){
                AbstractInsnNode start=prior(prior(prior(prior(i))));if(!aload(start,1)||next(i).getOpcode()!=POP)return raw;
                InsnList pre=new InsnList();pre.add(new VarInsnNode(ALOAD,0));pre.add(new VarInsnNode(ALOAD,1));pre.add(new MethodInsnNode(INVOKESTATIC,SELF,"beforeAttack","(Ljava/lang/Object;Ljava/lang/Object;)Z",false));pre.add(new VarInsnNode(ISTORE,3));m.instructions.insertBefore(start,pre);
                AbstractInsnNode pop=next(i);InsnList post=new InsnList();post.add(new VarInsnNode(ILOAD,3));post.add(new VarInsnNode(ALOAD,0));post.add(new VarInsnNode(ALOAD,1));post.add(new MethodInsnNode(INVOKESTATIC,SELF,"afterAttack","(ZZLjava/lang/Object;Ljava/lang/Object;)V",false));m.instructions.insertBefore(pop,post);m.instructions.remove(pop);m.maxLocals=Math.max(m.maxLocals,4);modified++;
            }
            if(modified!=1)return raw;
        }else if(source.equals("MLGoalIndianSlaughterChicken")){
            for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z"))for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"MLEntityVillager","addToInv","(II)V")){
                AbstractInsnNode one=prior(i),id=prior(one),entry=prior(id),actor=prior(entry);if(one.getOpcode()!=ICONST_1||!field(entry,GETSTATIC,"mod_Millenaire","chickenmeat","Lgm;")||!aload(actor,1))return raw;
                m.instructions.insertBefore(entry,new VarInsnNode(ALOAD,4));m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,SELF,"markChicken","(Ljava/lang/Object;Ljava/lang/Object;II)V",false));modified++;
            }
            if(modified!=1)return raw;
        }else if(source.equals("MLGoalCattleFarmerTakeAnimalGoods")){
            int mixed=0;
            for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z"))for(AbstractInsnNode i:m.instructions.toArray()){
                if(call(i,"MLHelper","chanceOn","(I)Z")){
                    AbstractInsnNode num=prior(i);if(!(num instanceof IntInsnNode value)||value.operand!=20)return raw;


                    m.instructions.set(num,new InsnNode(ICONST_0));m.instructions.remove(i);modified++;
                }else if(call(i,"MLEntityVillager","e","(Lsn;)Z")){
                    AbstractInsnNode actor=prior(prior(i)),target=prior(i),branch=next(i);if(!aload(actor,1)||!aload(target,5)||!(branch instanceof JumpInsnNode jump)||jump.getOpcode()!=IFEQ)return raw;
                    InsnList check=new InsnList();check.add(new VarInsnNode(ALOAD,1));check.add(new VarInsnNode(ALOAD,5));check.add(new MethodInsnNode(INVOKESTATIC,SELF,"allowButcherTarget","(Ljava/lang/Object;Ljava/lang/Object;)Z",false));check.add(new JumpInsnNode(IFEQ,jump.label));m.instructions.insertBefore(actor,check);mixed++;
                }else if(field(i,PUTFIELD,"MLEntityVillager","d","Lsn;")){
                    InsnList mark=new InsnList();mark.add(new VarInsnNode(ALOAD,1));mark.add(new VarInsnNode(ALOAD,5));mark.add(new FieldInsnNode(GETSTATIC,"mod_Millenaire","tripes","Lgm;"));mark.add(new FieldInsnNode(GETFIELD,"gm","bf","I"));mark.add(new MethodInsnNode(INVOKESTATIC,SELF,"markButcher","(Ljava/lang/Object;Ljava/lang/Object;I)V",false));m.instructions.insert(i,mark);also++;
                }
            }
            if(modified!=1||also!=1||mixed!=1)return raw;
        }else return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+source+" livestock reward only on actual selected target death");return writer.toByteArray();
    }
}
