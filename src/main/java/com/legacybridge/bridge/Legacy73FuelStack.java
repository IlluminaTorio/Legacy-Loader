package com.legacybridge.bridge;

import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public final class Legacy73FuelStack implements Opcodes {
    private static final String STACK="net/minecraft/core/item/ItemStack";
    private static final String ITEM="net/minecraft/core/item/Item";
    private static final String ITEMS="net/minecraft/core/item/Items";
    private static final String FUEL="net/minecraft/core/crafting/LookupFuelFurnace";
    private static final String SELF="com/legacybridge/bridge/Legacy73FuelStack";
    private static final String STACK_DESC="L"+STACK+";";
    private static final String ITEM_DESC="L"+ITEM+";";
    private Legacy73FuelStack(){}

    static byte[] rewrite(byte[] bytes) {
        ClassNode cn=new ClassNode();
        new ClassReader(bytes).accept(cn,0);
        boolean changed=false;
        for(MethodNode m:cn.methods) {
            for(AbstractInsnNode n:m.instructions.toArray()) {
                if(call(n,INVOKEVIRTUAL,FUEL,"getFuelYield","(I)I")) {
                    AbstractInsnNode id=prev(n), get=prev(id);
                    if(field(id,GETFIELD,ITEM,"id","I")&&call(get,INVOKEVIRTUAL,STACK,"getItem","()"+ITEM_DESC)
                            &&!hasTargetBetween(get,n)) {
                        m.instructions.remove(get);m.instructions.remove(id);
                        ((MethodInsnNode)n).desc="("+STACK_DESC+")I";changed=true;
                    }
                }
            }
            for(AbstractInsnNode n:m.instructions.toArray()) {
                if(!call(n,INVOKEVIRTUAL,STACK,"getItem","()"+ITEM_DESC)) continue;
                AbstractInsnNode lava=next(n), jump=next(lava);
                if(!field(lava,GETSTATIC,ITEMS,"BUCKET_LAVA",ITEM_DESC)||jump==null||jump.getOpcode()!=IF_ACMPNE)continue;
                AbstractInsnNode load=prev(n), index=prev(load), array=prev(index), receiver=prev(array);
                if(load==null||load.getOpcode()!=AALOAD||!arrayLocation(receiver,array,index))continue;
                AbstractInsnNode r2=next(jump), a2=next(r2), i2=next(a2), make=next(i2), dup=next(make), empty=next(dup), init=next(empty), store=next(init);
                if(!sameLocation(receiver,array,index,r2,a2,i2)||!(make instanceof TypeInsnNode t)||t.getOpcode()!=NEW||!STACK.equals(t.desc)
                        ||dup==null||dup.getOpcode()!=DUP||!field(empty,GETSTATIC,ITEMS,"BUCKET",ITEM_DESC)
                        ||!call(init,INVOKESPECIAL,STACK,"<init>","("+ITEM_DESC+")V")||store==null||store.getOpcode()!=AASTORE)continue;
                if(hasTargetBetween(n,jump)||hasTargetBetween(make,store))continue;
                m.instructions.remove(n);
                m.instructions.set(lava,new MethodInsnNode(INVOKESTATIC,SELF,"isLava","("+STACK_DESC+")Z",false));
                ((JumpInsnNode)jump).setOpcode(IFEQ);
                m.instructions.set(make,new InsnNode(DUP2));
                m.instructions.set(dup,new InsnNode(AALOAD));
                m.instructions.remove(empty);
                m.instructions.set(init,new MethodInsnNode(INVOKESTATIC,SELF,"consumeLava","("+STACK_DESC+")"+STACK_DESC,false));
                changed=true;
            }
        }
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(0);
        cn.accept(writer);return writer.toByteArray();
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){if(n==null)return null;for(n=n.getPrevious();n!=null&&n.getOpcode()<0;n=n.getPrevious());return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){if(n==null)return null;for(n=n.getNext();n!=null&&n.getOpcode()<0;n=n.getNext());return n;}
    private static boolean call(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.getOpcode()==op&&owner.equals(m.owner)&&name.equals(m.name)&&desc.equals(m.desc);}
    private static boolean field(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof FieldInsnNode f&&f.getOpcode()==op&&owner.equals(f.owner)&&name.equals(f.name)&&desc.equals(f.desc);}
    private static boolean arrayLocation(AbstractInsnNode receiver,AbstractInsnNode array,AbstractInsnNode index){
        return receiver instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&array instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD
                &&("["+STACK_DESC).equals(f.desc)&&index!=null&&index.getOpcode()>=ICONST_0&&index.getOpcode()<=ICONST_5;
    }
    private static boolean sameLocation(AbstractInsnNode r,AbstractInsnNode a,AbstractInsnNode i,AbstractInsnNode r2,AbstractInsnNode a2,AbstractInsnNode i2){
        if(!arrayLocation(r2,a2,i2))return false;
        VarInsnNode v=(VarInsnNode)r;FieldInsnNode f=(FieldInsnNode)a;
        return v.var==((VarInsnNode)r2).var&&field(a2,GETFIELD,f.owner,f.name,f.desc)&&i.getOpcode()==i2.getOpcode();
    }
    private static boolean hasTargetBetween(AbstractInsnNode first,AbstractInsnNode last){
        for(AbstractInsnNode n=first.getNext();n!=last;n=n.getNext())if(n==null||n instanceof LabelNode||n instanceof FrameNode)return true;
        return false;
    }
    public static boolean isLava(ItemStack stack) {
        return stack!=null&&stack.getItem() instanceof ItemBucket&&ItemBucket.STATE_LAVA.equals(ItemBucket.getState(stack))&&ItemBucket.getCharges(stack)>0;
    }
    public static ItemStack consumeLava(ItemStack stack) {
        if(!isLava(stack))return stack;
        ItemStack result=stack.copy();
        int charges=ItemBucket.getCharges(result)-1;
        ItemBucket.setCharges(result,charges);
        if(charges<=0)ItemBucket.setState(result,ItemBucket.STATE_EMPTY);
        return result;
    }
}
