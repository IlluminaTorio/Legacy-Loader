package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.MillenaireBlocks.BuildingTile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyMillenaireTapestryProduction implements Opcodes {
    private LegacyMillenaireTapestryProduction() {}
    private record Slot(Container container,int index,ItemStack before){}
    private static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
    private static boolean same(ItemStack a,ItemStack b){return a==b||a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&a.stackSize==b.stackSize&&Objects.equals(a.getData()==null?null:a.getData().getValue(),b.getData()==null?null:b.getData().getValue());}
    private static Object field(Object o,String name)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
    private static Object call(Object o,String name,Class<?>[] sig,Object... args)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name,sig);m.setAccessible(true);return m.invoke(o,args);}catch(NoSuchMethodException ignored){}throw new NoSuchMethodException(name);}
    private static TilePos pos(Object p)throws ReflectiveOperationException{return new TilePos(((Number)call(p,"getiX",new Class<?>[0])).intValue(),((Number)call(p,"getiY",new Class<?>[0])).intValue(),((Number)call(p,"getiZ",new Class<?>[0])).intValue());}
    private static void append(List<Slot> list,Set<Container> seen,Container c){if(seen.add(c))for(int j=0;j<c.getContainerSize();j++)list.add(new Slot(c,j,copy(c.getItem(j))));}
    private static List<Slot> snapshot(BuildingTile town)throws ReflectiveOperationException{
        List<Slot> list=new ArrayList<>();Set<Container> seen=Collections.newSetFromMap(new IdentityHashMap<>());append(list,seen,town);
        if(town.worldObj!=null)for(String collection:List.of("chests","furnaces"))for(Object p:(Collection<?>)field(town,collection)){TileEntity te=town.worldObj.getTileEntity(pos(p));if(te instanceof Container c)append(list,seen,c);}
        return list;
    }
    private static void restore(List<Slot> list){Set<Container> changed=Collections.newSetFromMap(new IdentityHashMap<>());for(Slot s:list)if(!same(s.before,s.container.getItem(s.index))){s.container.setItem(s.index,copy(s.before));changed.add(s.container);}for(Container c:changed)c.setChanged();for(Slot s:list)if(!same(s.before,s.container.getItem(s.index)))throw new IllegalStateException("Original workshop craft native storage refused rollback");}
    private static int quantity(Object o,String action,int id,int meta,int count)throws ReflectiveOperationException{return ((Number)call(o,action,new Class<?>[]{int.class,int.class,int.class},id,meta,count)).intValue();}
    public static void craft(Object house,int wool,int tapestry)throws ReflectiveOperationException{
        if(!(house instanceof BuildingTile building)||building.worldObj==null)return;
        List<Slot> original=snapshot(building);boolean committed=false;
        try{

            if(quantity(house,"takeGoods",wool,0,2)!=2||quantity(house,"takeGoods",wool,7,1)!=1||quantity(house,"takeGoods",wool,8,1)!=1||quantity(house,"takeGoods",wool,12,1)!=1||quantity(house,"takeGoods",wool,15,1)!=1)return;
            committed=quantity(house,"storeGoods",tapestry,0,1)==1;
        }finally{if(!committed)restore(original);}
    }


    private static int quantity(Object o,String action,int id,int count)throws ReflectiveOperationException{return ((Number)call(o,action,new Class<?>[]{int.class,int.class},id,count)).intValue();}
    public static void craftBooks(Object house,int leather,int logs,int bookshelf)throws ReflectiveOperationException{
        if(!(house instanceof BuildingTile building)||building.worldObj==null)return;
        List<Slot> original=snapshot(building);boolean committed=false;
        try{
            if(quantity(house,"takeGoods",leather,1)!=1||quantity(house,"takeGoods",logs,2)!=2)return;
            committed=quantity(house,"storeGoods",bookshelf,1)==1;
        }finally{if(!committed)restore(original);}
    }



    public static void craftFrames(Object house,int logs,int frame)throws ReflectiveOperationException{
        if(!(house instanceof BuildingTile building)||building.worldObj==null)return;
        List<Slot> original=snapshot(building);boolean committed=false;
        try{
            if(quantity(house,"takeGoods",logs,-1,1)!=1)return;
            if(quantity(house,"storeGoods",frame,0,3)!=3)return;
            committed=quantity(house,"storeGoods",frame,1,1)==1;
        }finally{if(!committed)restore(original);}
    }
    private static byte[] remapCarpenter(byte[] raw,ClassReader reader){
        if(!LegacyPortalOriginCompat.sourceClass(raw,"506fd7aa918ce0662295c800d93512949e2fc81ed957f8635ece24944308cd88"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
            AbstractInsnNode first=null,last=null;int takes=0,stores=0;
            for(AbstractInsnNode ins:m.instructions.toArray()){
                if(call(ins,"MLTileEntityBuilding","takeGoods","(III)I")){takes++;if(first==null){first=ins;for(int z=0;z<6;z++)first=prev(first);}}
                if(call(ins,"MLTileEntityBuilding","storeGoods","(III)I")){stores++;last=next(ins);}
            }
            if(takes!=1||stores!=2||!(first instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==1)||last==null||last.getOpcode()!=POP)return raw;
            InsnList i=new InsnList();i.add(new VarInsnNode(ALOAD,1));i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","getHouse","()LMLTileEntityBuilding;",false));
            i.add(new FieldInsnNode(GETSTATIC,"uu","K","Luu;"));i.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));
            i.add(new FieldInsnNode(GETSTATIC,"mod_Millenaire","wood_decoration","LMLBlockDecorative;"));i.add(new FieldInsnNode(GETFIELD,"MLBlockDecorative","bn","I"));
            i.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTapestryProduction","craftFrames","(Ljava/lang/Object;II)V",false));m.instructions.insertBefore(first,i);
            for(AbstractInsnNode x=first;x!=null;){AbstractInsnNode n=x.getNext();if(x.getOpcode()>=0)m.instructions.remove(x);if(x==last)break;x=n;}modified++;
        }
        if(modified!=1)return raw;ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original Carpenter complementary timber-frame batch conserves native physical stock");return writer.toByteArray();
    }
    private static byte[] remapMonk(byte[] raw,ClassReader reader){
        if(!LegacyPortalOriginCompat.sourceClass(raw,"4891b75725caea240b8ca11b2127ed44229d2606e9c6d0b1708143bd17a0a655"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
            AbstractInsnNode first=null,last=null;int takes=0,stores=0;
            for(AbstractInsnNode ins:m.instructions.toArray()){
                if(call(ins,"MLTileEntityBuilding","takeGoods","(II)I")){takes++;if(first==null){first=ins;for(int z=0;z<5;z++)first=prev(first);}}
                if(call(ins,"MLTileEntityBuilding","storeGoods","(II)I")){stores++;last=next(ins);}
            }
            if(takes!=2||stores!=1||!(first instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==1)||last==null||last.getOpcode()!=POP)return raw;
            InsnList i=new InsnList();i.add(new VarInsnNode(ALOAD,1));i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","getHouse","()LMLTileEntityBuilding;",false));i.add(new FieldInsnNode(GETSTATIC,"gm","aD","Lgm;"));i.add(new FieldInsnNode(GETFIELD,"gm","bf","I"));i.add(new FieldInsnNode(GETSTATIC,"uu","K","Luu;"));i.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));i.add(new FieldInsnNode(GETSTATIC,"uu","ao","Luu;"));i.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));i.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTapestryProduction","craftBooks","(Ljava/lang/Object;III)V",false));m.instructions.insertBefore(first,i);
            for(AbstractInsnNode x=first;x!=null;){AbstractInsnNode n=x.getNext();if(x.getOpcode()>=0)m.instructions.remove(x);if(x==last)break;x=n;}modified++;
        }
        if(modified!=1)return raw;ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original Monk bookshelf batch conserves native physical stock");return writer.toByteArray();
    }
    private static AbstractInsnNode prev(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    static byte[] remapOriginal(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(reader.getClassName().equals("MLGoalCarpenterMakeTimberFrame"))return remapCarpenter(raw,reader);if(reader.getClassName().equals("MLGoalMonkMakeBooks"))return remapMonk(raw,reader);if(!reader.getClassName().equals("MLGoalLadyMakeTapestry")||!LegacyPortalOriginCompat.sourceClass(raw,"22c764165649c318c11aa7cec7a411654798e384e315c9e154d40b4b2a2a6c1d"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
            AbstractInsnNode first=null,last=null;int takes=0,stores=0;
            for(AbstractInsnNode ins:m.instructions.toArray()){
                if(call(ins,"MLTileEntityBuilding","takeGoods","(III)I")){takes++;if(first==null){first=ins;for(int z=0;z<6;z++)first=prev(first);}}
                if(call(ins,"MLTileEntityBuilding","storeGoods","(III)I")){stores++;last=next(ins);}
            }
            if(takes!=5||stores!=1||!(first instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==1)||last==null||last.getOpcode()!=POP)return raw;
            InsnList i=new InsnList();i.add(new VarInsnNode(ALOAD,1));i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","getHouse","()LMLTileEntityBuilding;",false));i.add(new FieldInsnNode(GETSTATIC,"uu","ac","Luu;"));i.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));i.add(new FieldInsnNode(GETSTATIC,"mod_Millenaire","tapestry","Lgm;"));i.add(new FieldInsnNode(GETFIELD,"gm","bf","I"));i.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTapestryProduction","craft","(Ljava/lang/Object;II)V",false));m.instructions.insertBefore(first,i);
            for(AbstractInsnNode x=first;x!=null;){AbstractInsnNode n=x.getNext();if(x.getOpcode()>=0)m.instructions.remove(x);if(x==last)break;x=n;}modified++;
        }
        if(modified!=1)return raw;ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original Lady tapestry batch conserves native physical stock");return writer.toByteArray();
    }
}
