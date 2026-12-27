package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import com.mojang.nbt.tags.CompoundTag;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireHouseholdDeficit implements Opcodes {
    private LegacyMillenaireHouseholdDeficit() {}
    private static final String PENDING="lb$householdDeliveryKeys", SAVE_KEY="LegacyBridgeMillenaireHouseholdDeliveryKeys", SELF="com/legacybridge/LegacyMillenaireHouseholdDeficit", TAG="Lcom/mojang/nbt/tags/CompoundTag;";
    private static Field field(Object actor,String name)throws ReflectiveOperationException{for(Class<?> c=actor.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
    private static Object invoke(Object actor,String name,Class<?>[] sig,Object... args)throws ReflectiveOperationException{for(Class<?> c=actor.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name,sig);m.setAccessible(true);return m.invoke(actor,args);}catch(NoSuchMethodException ignored){}throw new NoSuchMethodException(name);}
    private static Set<String> keys(String s){Set<String> out=new LinkedHashSet<>();if(s!=null&&!s.isEmpty())for(String k:s.split(","))if(k.matches("[0-9]+:[0-9]+"))out.add(k);return out;}
    private static String homePrefix(String raw){if(raw==null)return "";int split=raw.indexOf('|');return split<=0?"":raw.substring(0,split);}
    private static Set<String> carriedKeys(String raw){return keys(homePrefix(raw).isEmpty()?"":raw.substring(raw.indexOf('|')+1));}
    private static String encoded(String home,Set<String> k){return home.isEmpty()||k.isEmpty()?"":home+"|"+String.join(",",k);}
    public static String readPending(CompoundTag n){String raw=n.getString(SAVE_KEY);return encoded(homePrefix(raw),carriedKeys(raw));}
    public static void writePending(CompoundTag n,String raw){n.putString(SAVE_KEY,encoded(homePrefix(raw),carriedKeys(raw)));}



    public static void markPickup(int accepted,Object actor,int id,int meta){if(accepted<=0||id<0||meta<0)return;try{Field f=field(actor,PENDING);Object house=invoke(actor,"getHouse",new Class<?>[0]);if(house==null)return;String home=String.valueOf(invoke(house,"getPos",new Class<?>[0]));String raw=(String)f.get(actor);Set<String> k=home.equals(homePrefix(raw))?carriedKeys(raw):new LinkedHashSet<>();k.add(id+":"+meta);f.set(actor,encoded(home,k));}catch(NoSuchFieldException ignored){}catch(ReflectiveOperationException e){throw new IllegalStateException("Original household delivery provenance",e);}}


    public static boolean pending(Object actor){try{
        Field f=field(actor,PENDING);String raw=(String)f.get(actor),home=homePrefix(raw);Set<String> k=carriedKeys(raw);if(k.isEmpty())return false;
        Object house=invoke(actor,"getHouse",new Class<?>[0]);if(house==null||invoke(house,"getSellingPos",new Class<?>[0])==null)return false;
        if(!home.equals(String.valueOf(invoke(house,"getPos",new Class<?>[0])))){f.set(actor,"");return false;}
        Set<String> held=new LinkedHashSet<>();for(String key:k){String[] ab=key.split(":");try{int id=Integer.parseInt(ab[0]),meta=Integer.parseInt(ab[1]);if(((Number)invoke(actor,"countInv",new Class<?>[]{int.class,int.class},id,meta)).intValue()>0)held.add(key);}catch(NumberFormatException ignored){}}
        f.set(actor,encoded(home,held));if(held.isEmpty())return false;


        Object occupants=field(house,"villagers").get(house);if(!(occupants instanceof Collection<?> residents)||residents.isEmpty())return false;
        for(Object resident:residents){Object demand=invoke(resident,"requiresGoods",new Class<?>[0]);if(!(demand instanceof Map<?,?> goods))continue;for(Object key:goods.keySet()){int id=field(key,"id").getInt(key),meta=field(key,"meta").getInt(key);if(held.contains(id+":"+meta))return true;}}
        return false;
    }catch(NoSuchFieldException ignored){return false;}catch(ReflectiveOperationException e){throw new IllegalStateException("Original household delivery continuation",e);}}


    public static void clearPending(Object actor){try{field(actor,PENDING).set(actor,"");}catch(NoSuchFieldException ignored){}catch(ReflectiveOperationException e){throw new IllegalStateException("Original household delivery completion",e);}}
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static byte[] remapDelivery(byte[] raw,ClassReader reader){
        if(!LegacyPortalOriginCompat.sourceClass(raw,"790cddddf9e0cb21eb74324ab2ff0107b620eac936e2764dac05a564005dd1a3"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==IRETURN&&prior(i).getOpcode()==ICONST_1){InsnList c=new InsnList();load(c,1);c.add(new MethodInsnNode(INVOKESTATIC,SELF,"clearPending","(Ljava/lang/Object;)V",false));m.instructions.insertBefore(prior(i),c);modified++;}
        if(modified!=1)return raw;ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }



    static byte[] mappedActor(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);String owner=reader.getClassName();if(!owner.equals("MLEntityVillager"))return bytes;ClassNode node=new ClassNode();reader.accept(node,0);
        if(node.fields.stream().anyMatch(f->f.name.equals(PENDING)))return bytes;
        MethodNode read=null,write=null,schedule=null;for(MethodNode m:node.methods){if(m.desc.equals("("+TAG+")V")){if(m.name.equals("readAdditionalSaveData"))read=m;if(m.name.equals("addAdditionalSaveData"))write=m;}if(m.name.equals("setNextGoal")&&m.desc.equals("()V"))schedule=m;}
        if(read==null||write==null||schedule==null)return bytes;int reads=0,writes=0;
        for(AbstractInsnNode i:read.instructions.toArray())if(i.getOpcode()==RETURN){InsnList a=new InsnList();load(a,0);load(a,1);a.add(new MethodInsnNode(INVOKESTATIC,SELF,"readPending","("+TAG+")Ljava/lang/String;",false));a.add(new FieldInsnNode(PUTFIELD,owner,PENDING,"Ljava/lang/String;"));read.instructions.insertBefore(i,a);reads++;}
        for(AbstractInsnNode i:write.instructions.toArray())if(i.getOpcode()==RETURN){InsnList a=new InsnList();load(a,1);load(a,0);a.add(new FieldInsnNode(GETFIELD,owner,PENDING,"Ljava/lang/String;"));a.add(new MethodInsnNode(INVOKESTATIC,SELF,"writePending","("+TAG+"Ljava/lang/String;)V",false));write.instructions.insertBefore(i,a);writes++;}
        if(reads==0||writes==0)return bytes;
        InsnList a=new InsnList();LabelNode ordinary=new LabelNode();load(a,0);a.add(new MethodInsnNode(INVOKESTATIC,SELF,"pending","(Ljava/lang/Object;)Z",false));a.add(new JumpInsnNode(IFEQ,ordinary));
        load(a,0);a.add(new FieldInsnNode(GETSTATIC,"MLGoal","deliverGoodsHousehold","LMLGoalDeliverGoodsHousehold;"));a.add(new FieldInsnNode(GETFIELD,"MLGoalDeliverGoodsHousehold","key","Ljava/lang/String;"));a.add(new FieldInsnNode(PUTFIELD,owner,"goalKey","Ljava/lang/String;"));
        load(a,0);a.add(new InsnNode(ACONST_NULL));a.add(new FieldInsnNode(PUTFIELD,owner,"destPoint","LMLPoint;"));load(a,0);a.add(new InsnNode(LCONST_0));a.add(new FieldInsnNode(PUTFIELD,owner,"actionStart","J"));load(a,0);a.add(new MethodInsnNode(INVOKESTATIC,"java/lang/System","currentTimeMillis","()J",false));a.add(new FieldInsnNode(PUTFIELD,owner,"goalStarted","J"));a.add(new InsnNode(RETURN));a.add(ordinary);a.add(new FrameNode(F_SAME,0,null,0,null));schedule.instructions.insert(a);
        node.fields.add(new FieldNode(ACC_PRIVATE|ACC_SYNTHETIC,PENDING,"Ljava/lang/String;",null,null));ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original interrupted household follow-on provenance persisted");return writer.toByteArray();
    }
    private static void load(InsnList i,int n){i.add(new VarInsnNode(ALOAD,n));}
    private static void item(InsnList i){load(i,7);i.add(new FieldInsnNode(GETFIELD,"MLEntityVillager$InvItem","id","I"));load(i,7);i.add(new FieldInsnNode(GETFIELD,"MLEntityVillager$InvItem","meta","I"));}
    private static void call(InsnList i,String owner,String name,String desc){i.add(new MethodInsnNode(INVOKEVIRTUAL,owner,name,desc,false));}
    static byte[] remapOriginal(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(reader.getClassName().equals("MLGoalDeliverGoodsHousehold"))return remapDelivery(raw,reader);
        if(!reader.getClassName().equals("MLGoalGetGoodsForHousehold")||!LegacyPortalOriginCompat.sourceClass(raw,"9ffb8209d5180b824c925193e568c2471a25c41cd7d3ccbf74fc9b376d123110"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
            for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode min&&min.getOpcode()==INVOKESTATIC&&min.owner.equals("java/lang/Math")&&min.name.equals("min")&&min.desc.equals("(II)I")){
                AbstractInsnNode before=ins.getPrevious();while(before!=null&&before.getOpcode()<0)before=before.getPrevious();
                if(!(before instanceof MethodInsnNode target&&target.owner.equals("java/lang/Integer")&&target.name.equals("intValue")&&target.desc.equals("()I")))return raw;


                InsnList i=new InsnList();load(i,1);call(i,"MLEntityVillager","getHouse","()LMLTileEntityBuilding;");item(i);call(i,"MLTileEntityBuilding","countGoods","(II)I");i.add(new InsnNode(ISUB));
                load(i,1);item(i);call(i,"MLEntityVillager","countInv","(II)I");i.add(new InsnNode(ISUB));i.add(new InsnNode(ICONST_0));i.add(new MethodInsnNode(INVOKESTATIC,"java/lang/Math","max","(II)I",false));
                m.instructions.insertBefore(ins,i);modified++;
            }
        }
        if(modified!=1)return raw;
        int marked=0;for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z"))for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode take&&take.owner.equals("MLEntityVillager")&&take.name.equals("takeFromBuilding")&&take.desc.equals("(LMLTileEntityBuilding;III)I")){
            AbstractInsnNode pop=next(ins);if(pop!=null&&pop.getOpcode()==POP){InsnList a=new InsnList();load(a,1);item(a);a.add(new MethodInsnNode(INVOKESTATIC,SELF,"markPickup","(ILjava/lang/Object;II)V",false));m.instructions.insertBefore(pop,a);m.instructions.remove(pop);marked++;}
        }
        if(marked==1)Logger.info("[millenaire] exact original household successful pickup provenance retained");
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original household procurement fills only missing source goods");return writer.toByteArray();
    }
}
