package com.legacybridge;

import net.minecraft.core.item.ItemBucket;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2GeneratorBucketCompat implements Opcodes {
    private static final String GEO="ic2/TileEntityGeoGenerator",WATER="ic2/TileEntityWaterGenerator";
    private static final String G_HASH="c52a41acff5a8ac5a0d5b9d08e9feadbeb508546de134d3bf66136c30a7e2bee",W_HASH="4b0cc1529f51e9feaf6652fbc7bf09e8dd9bf8e2224a3fd1fab86ddd2c37390f";
    private static final String HELPER="com/legacybridge/LegacyIC2GeneratorBucketCompat",STACK="net/minecraft/src/ItemStack",ITEM="net/minecraft/src/Item",S="L"+STACK+";";
    private LegacyIC2GeneratorBucketCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(GEO)&&LegacyPortalOriginCompat.sourceClass(bytes,G_HASH)||name.equals(WATER)&&LegacyPortalOriginCompat.sourceClass(bytes,W_HASH);
    }
    private static boolean field(AbstractInsnNode i,int opcode,String owner,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==opcode&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        String fluid=node.name.equals(GEO)?"bucketLava":"bucketWater";int accepted=0,remainders=0;
        for(var m:node.methods)if(m.name.equals("gainFuel")&&m.desc.equals("()Z")){
            for(var i:m.instructions.toArray()){
                if(field(i,GETSTATIC,ITEM,fluid,"L"+ITEM+";")&&field(i.getPrevious(),GETFIELD,STACK,"itemID","I")&&field(i.getNext(),GETFIELD,ITEM,"shiftedIndex","I")&&i.getNext().getNext() instanceof JumpInsnNode jump&&jump.getOpcode()==IF_ICMPNE){
                    m.instructions.remove(i.getPrevious());
                    m.instructions.insertBefore(jump,new MethodInsnNode(INVOKESTATIC,HELPER,"hasCharge","("+S+"I)Z",false));
                    m.instructions.set(jump,new JumpInsnNode(IFEQ,jump.label));accepted++;
                }else if(field(i,GETSTATIC,ITEM,"bucketEmpty","L"+ITEM+";")&&i.getPrevious()!=null&&i.getPrevious().getOpcode()==AALOAD&&field(i.getNext(),GETFIELD,ITEM,"shiftedIndex","I")&&field(i.getNext().getNext(),PUTFIELD,STACK,"itemID","I")){


                    var arrayLoad=i.getPrevious();var id=i.getNext();var store=id.getNext();
                    m.instructions.insertBefore(arrayLoad,new InsnNode(DUP2));
                    m.instructions.remove(i);m.instructions.remove(id);
                    m.instructions.set(store,new MethodInsnNode(INVOKESTATIC,HELPER,"remainder","("+S+")"+S,false));

                    m.instructions.insert(arrayLoad.getNext(),new InsnNode(AASTORE));remainders++;
                }
            }
        }
        if(accepted!=1||remainders!=1)throw new IllegalStateException("IC2 generator bucket source shape "+node.name+" "+accepted+"/"+remainders);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] "+node.name+" exact native one-charge fuel remainder");return writer.toByteArray();
    }
    private static net.minecraft.core.item.ItemStack physical(ItemStack input){
        if(input==null)return null;



        return input.backing==null?input.toCore():input.backing;
    }
    public static boolean hasCharge(ItemStack input,int expectedId){
        if(input==null||input.itemID!=expectedId||input.stackSize!=1)return false;
        var nativeStack=physical(input);
        if(nativeStack==null||nativeStack.stackSize!=1||!(nativeStack.getItem() instanceof ItemBucket bucket)||ItemStack.legacyBucketId(nativeStack)!=expectedId)return false;
        int charges=ItemBucket.getCharges(nativeStack);
        return charges>0&&charges<=bucket.maxCharges;
    }
    public static ItemStack remainder(ItemStack input){
        var nativeStack=physical(input);
        if(nativeStack==null||!(nativeStack.getItem() instanceof ItemBucket bucket))throw new IllegalStateException("IC2 native fuel remainder without bucket");
        return ItemStack.of(bucket.getContainerItemStack(nativeStack));
    }
}
