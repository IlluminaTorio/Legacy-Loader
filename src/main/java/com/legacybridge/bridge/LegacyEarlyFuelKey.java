package com.legacybridge.bridge;

import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyEarlyFuelKey implements Opcodes {
    public static final int WATER_KEY=Integer.MIN_VALUE+1,LAVA_KEY=Integer.MIN_VALUE+2;
    private static final String STACK="net/minecraft/core/item/ItemStack", ITEM="net/minecraft/core/item/Item", SELF="com/legacybridge/bridge/LegacyEarlyFuelKey";
    private static final String SD="L"+STACK+";", ID="L"+ITEM+";";
    private LegacyEarlyFuelKey(){}
    public static int key(ItemStack stack){
        if(stack==null||stack.getItem()==null)return Integer.MIN_VALUE;
        if(stack.getItem() instanceof ItemBucket){
            int charges=ItemBucket.getCharges(stack);var state=ItemBucket.getState(stack);
            if(charges>0&&ItemBucket.STATE_WATER.equals(state))return WATER_KEY;
            if(charges>0&&ItemBucket.STATE_LAVA.equals(state))return LAVA_KEY;
            if(charges!=0||!ItemBucket.STATE_EMPTY.equals(state))return Integer.MIN_VALUE;
        }
        return stack.getItem().id;
    }
    public static boolean matches(ItemStack stack,int oldBucketKey){return key(stack)==oldBucketKey;}
    public static ItemStack consume(ItemStack stack){
        if(stack==null||!(stack.getItem() instanceof ItemBucket)||ItemBucket.getCharges(stack)<=0)throw new IllegalArgumentException("Invalid historical filled bucket fuel");

        ItemStack result=stack.copy();result.stackSize=1;int charges=ItemBucket.getCharges(result)-1;
        ItemBucket.setCharges(result,charges);if(charges==0)ItemBucket.setState(result,ItemBucket.STATE_EMPTY);return result;
    }
    static byte[] rewrite(byte[] bytes){
        ClassNode cn=new ClassNode();new ClassReader(bytes).accept(cn,0);boolean changed=false;
        boolean fuelMap=cn.methods.stream().anyMatch(m->m.name.equals("getFuelList")&&m.desc.equals("()Ljava/util/HashMap;"))
                &&cn.methods.stream().anyMatch(m->m.name.equals("addFuel")&&m.desc.equals("(II)V"))
                &&cn.methods.stream().anyMatch(m->m.name.equals("getYield")&&m.desc.equals("(I)I"));
        for(MethodNode m:cn.methods){
            if(fuelMap&&m.name.equals("<init>"))for(AbstractInsnNode n:m.instructions.toArray())if(bucketKey(n)!=0){
                AbstractInsnNode id=next(n),amount=next(id),add=next(amount);
                if(field(id,GETFIELD,ITEM,"id","I")&&amount!=null&&amount.getOpcode()>=0&&call(add,INVOKESTATIC,cn.name,"addFuel","(II)V")&&!targets(n,add)){
                    m.instructions.set(n,new LdcInsnNode(bucketKey(n)));m.instructions.remove(id);changed=true;
                }
            }
            boolean consumer=false;for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.name.equals("getFuelList")&&c.desc.equals("()Ljava/util/HashMap;")){consumer=true;break;}
            for(AbstractInsnNode n:m.instructions.toArray())if(call(n,INVOKEVIRTUAL,STACK,"getItem","()"+ID)){
                AbstractInsnNode id=next(n),use=next(id),last=next(use);
                boolean yield=(m.name.equals("getFuelFromItem")||m.name.equals("burnTimeForItem"))&&m.desc.equals("("+SD+")I")&&field(id,GETFIELD,ITEM,"id","I")&&use instanceof MethodInsnNode c&&c.name.equals("getYield")&&c.desc.equals("(I)I");
                boolean membership=consumer&&field(id,GETFIELD,ITEM,"id","I")&&call(use,INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;")&&call(last,INVOKEVIRTUAL,"java/util/HashMap","containsKey","(Ljava/lang/Object;)Z");
                if((yield||membership)&&!targets(n,id)){m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,SELF,"key","("+SD+")I",false));m.instructions.remove(id);changed=true;}
            }
            if(!consumer)continue;
            for(AbstractInsnNode n:m.instructions.toArray())if(call(n,INVOKEVIRTUAL,STACK,"getItem","()"+ID)){
                AbstractInsnNode bucket=next(n),jump=next(bucket);int key=bucketKey(bucket);if(key==0||jump==null||jump.getOpcode()!=IF_ACMPNE)continue;
                AbstractInsnNode load=prev(n),index=prev(load),array=prev(index),receiver=prev(array);
                if(load==null||load.getOpcode()!=AALOAD||!arrayLocation(receiver,array,index))continue;
                AbstractInsnNode r2=next(jump),a2=next(r2),i2=next(a2),make=next(i2),dup=next(make),empty=next(dup),init=next(empty),store=next(init);
                if(!sameLocation(receiver,array,index,r2,a2,i2)||!(make instanceof TypeInsnNode t)||t.getOpcode()!=NEW||!STACK.equals(t.desc)
                        ||dup==null||dup.getOpcode()!=DUP||!field(empty,GETSTATIC,ITEM,"bucket",ID)||!call(init,INVOKESPECIAL,STACK,"<init>","("+ID+")V")||store==null||store.getOpcode()!=AASTORE||targets(n,jump)||targets(make,store))continue;
                m.instructions.set(n,new LdcInsnNode(key));m.instructions.set(bucket,new MethodInsnNode(INVOKESTATIC,SELF,"matches","("+SD+"I)Z",false));((JumpInsnNode)jump).setOpcode(IFEQ);
                m.instructions.set(make,new InsnNode(DUP2));m.instructions.set(dup,new InsnNode(AALOAD));m.instructions.remove(empty);m.instructions.set(init,new MethodInsnNode(INVOKESTATIC,SELF,"consume","("+SD+")"+SD,false));changed=true;
            }
        }
        if(!changed)return bytes;ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(out);return out.toByteArray();
    }
    private static int bucketKey(AbstractInsnNode n){if(field(n,GETSTATIC,ITEM,"bucketWater",ID))return WATER_KEY;if(field(n,GETSTATIC,ITEM,"bucketLava",ID))return LAVA_KEY;return 0;}
    private static boolean field(AbstractInsnNode n,int op,String o,String name,String desc){return n instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(o)&&f.name.equals(name)&&f.desc.equals(desc);}
    private static boolean call(AbstractInsnNode n,int op,String o,String name,String desc){return n instanceof MethodInsnNode c&&c.getOpcode()==op&&c.owner.equals(o)&&c.name.equals(name)&&c.desc.equals(desc);}
    private static AbstractInsnNode next(AbstractInsnNode n){if(n==null)return null;do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode prev(AbstractInsnNode n){if(n==null)return null;do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static boolean targets(AbstractInsnNode a,AbstractInsnNode b){for(var n=a.getNext();n!=b;n=n.getNext())if(n==null||n instanceof LabelNode||n instanceof FrameNode)return true;return false;}
    private static boolean arrayLocation(AbstractInsnNode r,AbstractInsnNode a,AbstractInsnNode i){return r instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&a instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.desc.equals("["+SD)&&i!=null&&i.getOpcode()>=ICONST_0&&i.getOpcode()<=ICONST_5;}
    private static boolean sameLocation(AbstractInsnNode r,AbstractInsnNode a,AbstractInsnNode i,AbstractInsnNode r2,AbstractInsnNode a2,AbstractInsnNode i2){if(!arrayLocation(r,a,i)||!arrayLocation(r2,a2,i2))return false;var v=(VarInsnNode)r;var f=(FieldInsnNode)a;return v.var==((VarInsnNode)r2).var&&field(a2,GETFIELD,f.owner,f.name,f.desc)&&i.getOpcode()==i2.getOpcode();}
}
