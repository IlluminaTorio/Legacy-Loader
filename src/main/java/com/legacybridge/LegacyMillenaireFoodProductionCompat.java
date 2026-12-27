package com.legacybridge;

import java.lang.reflect.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireFoodProductionCompat implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireFoodProductionCompat";
    private LegacyMillenaireFoodProductionCompat() {}
    private record Recipe(String sha,String inputOwner,String inputField,String outputOwner,String outputField,int ratio,int stockLimit,int carryLimit,boolean tavern,boolean house){}
    private static Recipe recipe(String name){return switch(name){
        case "MLGoalWifeMakeBread"->new Recipe("c925afc313919ef79f2824d04a268c2a6e589a6477d774a27aead49d79db63b4","gm","R","gm","S",3,256,Integer.MAX_VALUE,false,false);
        case "MLGoalWifeMakeCider"->new Recipe("0345752aedc5514778ce8baee2bfbe6bc8cb040b2c95114479760e42224354e5","mod_Millenaire","ciderapple","mod_Millenaire","cider",5,256,256,true,false);
        case "MLGoalCattleFarmerMakeBoudin"->new Recipe("2e119350be39784c0ac2f1bf6f4a09491a97869826916cf41bce4921b77310a5","gm","ao","mod_Millenaire","boudin",2,256,Integer.MAX_VALUE,false,true);
        case "MLGoalIndianWifeMakeRasgulla"->new Recipe("5b78e9204d388238a2791b43b3e8a270d621386c7be41a79ba4a5b3c49644074","gm","aH","mod_Millenaire","rasgulla",4,-1,Integer.MAX_VALUE,false,false);
        default->null;};}
    private static final Class<?>[] TWO={int.class,int.class},ONE={int.class},AVAILABLE={int.class,int.class,boolean.class};
    private static Object invoke(Object o,String name,Class<?>[] sig,Object... args){
        try{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name,sig);m.setAccessible(true);return m.invoke(o,args);}catch(NoSuchMethodException missing){}throw new NoSuchMethodException(name);}catch(ReflectiveOperationException e){throw new IllegalStateException("Exact Millenaire production API "+name,e);}
    }
    private static int quantity(Object o,String name,Class<?>[] sig,Object... args){return ((Number)invoke(o,name,sig,args)).intValue();}





    public static int[] produce(Object villager,Object shop,int input,int output,int ratio,int stockLimit,int carryLimit){
        if(shop==null)return new int[]{0,0};
        int cap=stockLimit<0?quantity(shop,"nbGoodAvailable",AVAILABLE,input,0,false):stockLimit;
        int stored=quantity(shop,"takeGoods",TWO,input,Math.max(0,cap));
        int carried=quantity(villager,"takeFromInv",TWO,input,carryLimit);
        int total=stored+carried,wanted=total/ratio;
        int made=wanted==0?0:quantity(shop,"storeGoods",TWO,output,wanted);
        int remaining=total-made*ratio;
        int returnToStock=made==wanted?remaining:Math.min(stored,remaining);
        int accepted=returnToStock==0?0:quantity(shop,"storeGoods",TWO,input,returnToStock);
        int returnToVillager=remaining-accepted;
        if(returnToVillager>0)invoke(villager,"addToInv",TWO,input,returnToVillager);
        return new int[]{total,made};
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode following(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean call(AbstractInsnNode n,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean var(AbstractInsnNode n,int op,int id){return n instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==id;}
    private static void item(InsnList list,String owner,String field){list.add(new FieldInsnNode(GETSTATIC,owner,field,"Lgm;"));list.add(new FieldInsnNode(GETFIELD,"gm","bf","I"));}
    static byte[] remapOriginal(byte[] raw){
        ClassReader reader=new ClassReader(raw);Recipe recipe=recipe(reader.getClassName());
        if(recipe==null||!LegacyPortalOriginCompat.sourceClass(raw,recipe.sha))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(recipe.stockLimit<0){





            int changed=0;
            for(MethodNode m:node.methods)if(m.name.equals("isPossible")&&m.desc.equals("(LMLEntityVillager;)Z"))for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"MLTileEntityBuilding","nbGoodAvailable","(IIZ)I")){
                InsnList carry=new InsnList();carry.add(new VarInsnNode(ALOAD,1));item(carry,recipe.inputOwner,recipe.inputField);carry.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","countInv","(I)I",false));carry.add(new InsnNode(IADD));m.instructions.insert(i,carry);changed++;
            }
            if(changed!=1)return raw;
        }
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
            AbstractInsnNode first=null,last=null;
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(first==null&&call(i,"MLTileEntityBuilding","takeGoods","(II)I")){


                    AbstractInsnNode p=i;int back=recipe.stockLimit<0?10:4;for(int z=0;z<back;z++)p=prior(p);
                    if(recipe.house||recipe.stockLimit<0)p=prior(p);
                    first=p;
                }
                if(first!=null&&recipe.tavern&&call(i,"MLTileEntityBuilding","storeGoods","(II)I")){


                    if(last==null)last=i;else{last=following(i);break;}
                }else if(first!=null&&!recipe.tavern&&call(i,"MLEntityVillager","setInv","(II)V")){last=i;break;}
            }
            if(first==null||last==null||!var(first,ALOAD,recipe.house||recipe.stockLimit<0?1:2))return raw;
            InsnList replacement=new InsnList();replacement.add(new VarInsnNode(ALOAD,1));
            if(recipe.house||recipe.stockLimit<0){replacement.add(new VarInsnNode(ALOAD,1));replacement.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager",recipe.house?"getHouse":"getTownHall","()LMLTileEntityBuilding;",false));}else replacement.add(new VarInsnNode(ALOAD,2));
            item(replacement,recipe.inputOwner,recipe.inputField);item(replacement,recipe.outputOwner,recipe.outputField);
            replacement.add(new LdcInsnNode(recipe.ratio));replacement.add(new LdcInsnNode(recipe.stockLimit));replacement.add(new LdcInsnNode(recipe.carryLimit));
            replacement.add(new MethodInsnNode(INVOKESTATIC,SELF,"produce","(Ljava/lang/Object;Ljava/lang/Object;IIIII)[I",false));
            if(recipe.tavern){replacement.add(new InsnNode(DUP));replacement.add(new InsnNode(ICONST_0));replacement.add(new InsnNode(IALOAD));replacement.add(new VarInsnNode(ISTORE,3));replacement.add(new InsnNode(ICONST_1));replacement.add(new InsnNode(IALOAD));replacement.add(new VarInsnNode(ISTORE,4));}else replacement.add(new InsnNode(POP));
            m.instructions.insertBefore(first,replacement);


            for(AbstractInsnNode i=first;i!=null;){AbstractInsnNode next=i.getNext();if(i.getOpcode()>=0)m.instructions.remove(i);if(i==last)break;i=next;}
            ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+node.name+" food batch consumes only accepted output and preserves remaining ingredients");return writer.toByteArray();
        }
        return raw;
    }
}
