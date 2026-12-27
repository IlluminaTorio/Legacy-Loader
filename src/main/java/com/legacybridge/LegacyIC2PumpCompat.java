package com.legacybridge;

import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2PumpCompat implements Opcodes {
    private static final String PUMP="ic2/TileEntityPump";
    private static final String HASH="eb6fde6ccb908118a7ac68293792e96213f446932c1724d2f38aa5f1dbb162db";
    private static final String HELPER="com/legacybridge/LegacyIC2PumpCompat",STACK="net/minecraft/src/ItemStack",ITEM="net/minecraft/src/Item",S="L"+STACK+";",TE="Lnet/minecraft/src/TileEntity;";
    private LegacyIC2PumpCompat(){}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(PUMP)&&LegacyPortalOriginCompat.sourceClass(bytes,HASH);}
    private static boolean field(AbstractInsnNode i,int opcode,String owner,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==opcode&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int check=0,write=0,chest=0,distribute=0,clear=0;
        for(var m:node.methods){
            if(m.name.equals("pumpThis")||m.name.equals("canHarvest")){
                for(var i:m.instructions.toArray()){
                    if(field(i,GETSTATIC,ITEM,"bucketEmpty","L"+ITEM+";")&&field(i.getPrevious(),GETFIELD,STACK,"itemID","I")&&field(i.getNext(),GETFIELD,ITEM,"shiftedIndex","I")&&i.getNext().getNext() instanceof JumpInsnNode jump&&(jump.getOpcode()==IF_ICMPNE||jump.getOpcode()==IF_ICMPEQ)){
                        m.instructions.remove(i.getPrevious());m.instructions.remove(i.getNext());m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,HELPER,"isEmpty","("+S+")Z",false));
                        m.instructions.set(jump,new JumpInsnNode(jump.getOpcode()==IF_ICMPNE?IFEQ:IFNE,jump.label));check++;
                    }else if(m.name.equals("pumpThis")&&field(i,PUTFIELD,STACK,"itemID","I")&&field(i.getPrevious(),GETFIELD,ITEM,"shiftedIndex","I")){


                        m.instructions.set(i,new InsnNode(POP2));write++;
                    }
                }
                if(m.name.equals("pumpThis")){
                    boolean found=false;
                    for(var i:m.instructions.toArray()){
                        if(!found&&i instanceof MethodInsnNode call&&call.owner.equals("ic2/TileEntityMiner")&&call.name.equals("distributeDrop")){
                            m.instructions.insertBefore(i,new VarInsnNode(ILOAD,1));
                            m.instructions.insertBefore(i,new MethodInsnNode(INVOKESTATIC,HELPER,"takeFilled","("+S+"I)"+S,false));
                            found=true;distribute++;
                        }else if(found&&i.getOpcode()==AASTORE){
                            m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,HELPER,"clearIfEmpty","(["+S+"I"+S+")V",false));clear++;break;
                        }
                    }
                }
            }
            boolean find=m.name.equals("isBucketInChestAvaible")&&m.desc.equals("(III)Z");
            boolean fill=m.name.equals("putInChestBucket")&&m.desc.equals("(IIII)Z");
            if(find||fill){
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                for(int n=0;n<=(fill?4:3);n++)m.instructions.add(new VarInsnNode(n==0?ALOAD:ILOAD,n));
                m.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,find?"hasChestBucket":"fillChestBucket","("+TE+(fill?"IIII":"III")+")Z",false));
                m.instructions.add(new InsnNode(IRETURN));chest++;
            }
        }
        if(check!=2||write!=2||chest!=2||distribute!=1||clear!=1)throw new IllegalStateException("IC2 pump source shape "+check+"/"+write+"/"+chest+"/"+distribute+"/"+clear);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] exact native pump fluid output and chest commit");return writer.toByteArray();
    }
    private static net.minecraft.core.item.ItemStack physical(ItemStack input){return input==null?null:input.backing!=null?input.backing:input.toCore();}
    private static boolean empty(net.minecraft.core.item.ItemStack s){return s!=null&&s.stackSize>0&&s.getItem() instanceof ItemBucket bucket&&s.stackSize<=bucket.getItemStackLimit(s)&&ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(s))&&ItemBucket.getCharges(s)==0;}
    public static boolean isEmpty(ItemStack s){return s!=null&&s.itemID==325&&empty(physical(s))&&s.stackSize==physical(s).stackSize;}
    private static boolean fill(net.minecraft.core.item.ItemStack s,int beta){
        if(!empty(s))return false;
        net.minecraft.core.util.collection.NamespaceID fluid=switch(beta){case 326,9->ItemBucket.STATE_WATER;case 327,11->ItemBucket.STATE_LAVA;default->null;};
        if(fluid==null)return false;
        ItemBucket.setState(s,fluid);ItemBucket.setCharges(s,1);return true;
    }
    public static ItemStack takeFilled(ItemStack s,int beta){
        if(!isEmpty(s))throw new IllegalStateException("IC2 pump fill without native empty bucket");
        var result=physical(s).copy();result.stackSize=1;
        if(!fill(result,beta))throw new IllegalStateException("IC2 pump unexpected original fluid");
        s.stackSize--;if(s.backing!=null)s.syncToBacking();
        return ItemStack.of(result);
    }
    public static void clearIfEmpty(ItemStack[] slots,int index,ItemStack ignored){
        if(slots[index]==null||slots[index].stackSize<=0)slots[index]=null;
    }
    private static TileEntityChest chest(TileEntity t,int x,int y,int z){
        if(t==null||t.getWorldObj()==null)return null;
        return t.getWorldObj().getTileEntity(new TilePos(x,y,z)) instanceof TileEntityChest chest?chest:null;
    }
    public static boolean hasChestBucket(TileEntity t,int x,int y,int z){
        var c=chest(t,x,y,z);if(c==null)return false;
        for(int i=0;i<c.getContainerSize();i++)if(empty(c.getItem(i)))return true;
        return false;
    }
    public static boolean fillChestBucket(TileEntity t,int x,int y,int z,int betaBlock){
        var c=chest(t,x,y,z);if(c==null)return false;
        for(int i=0;i<c.getContainerSize();i++){
            var stack=c.getItem(i);if(!empty(stack))continue;
            var result=stack.copy();result.stackSize=1;if(!fill(result,betaBlock))return false;
            if(stack.stackSize==1){c.setItem(i,result);c.setChanged();return true;}


            var remainder=stack.copy();remainder.stackSize--;
            c.setItem(i,remainder);
            for(int j=0;j<c.getContainerSize();j++)if(c.getItem(j)==null){c.setItem(j,result);c.setChanged();return true;}
            c.setChanged();
            distributeOriginal(t,ItemStack.of(result));return true;
        }
        return false;
    }
    private static void distributeOriginal(TileEntity t,ItemStack filled){


        try{
            var method=Class.forName("ic2.TileEntityMiner",false,t.getClass().getClassLoader()).getMethod("distributeDrop",net.minecraft.core.world.World.class,int.class,int.class,int.class,ItemStack.class);
            method.invoke(null,t.getWorldObj(),t.tilePos.x(),t.tilePos.y(),t.tilePos.z(),filled);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("IC2 pump original output route",e);}
    }
}
