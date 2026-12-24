package com.legacybridge;

import java.util.function.IntSupplier;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

   
                                                                          
                                                                             
                                                                             
                                                                              
   
public final class LegacyDropProvenance {
    private LegacyDropProvenance(){}
    private static final class Capture{Object value;int id;}
    private static final ThreadLocal<Capture> ACTIVE=new ThreadLocal<>();
    private static final Object STOCK_LITERAL=new Object();
    public record Choice(int id,Object source){
        public boolean exact(){return source!=null;}
        public ItemStack stack(int size,int meta){
            if(size<=0||id<=0||source==null)return null;
            if(source==STOCK_LITERAL)return new net.minecraft.src.ItemStack(id,size,meta).toCore();
            if(source instanceof net.minecraft.src.Item item){
                if(item.vanillaStatic)return new net.minecraft.src.ItemStack(item,size,meta).toCore();
                if(item instanceof net.minecraft.src.ItemBlock original){var block=LegacyContentRegistry.nativeBlockForOriginalItem(original);if(block instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null)return new ItemStack(actual,size,meta);}
                var nativeItem=item.toCore();
                if(nativeItem!=null&&nativeItem.id>=0&&nativeItem.id<net.minecraft.core.item.Item.itemsList.length
                        &&net.minecraft.core.item.Item.itemsList[nativeItem.id]==nativeItem)return new ItemStack(nativeItem,size,meta);
                return null;
            }
            if(source instanceof net.minecraft.src.Block block){
                if(block.vanillaStatic)return new net.minecraft.src.ItemStack(block,size,meta).toCore();
                Object h=block.handle();
                if(h instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null)return new ItemStack(actual,size,meta);
            }
            return null;
        }
    }
    public static Choice query(IntSupplier callback){
        Capture previous=ACTIVE.get(), current=new Capture();ACTIVE.set(current);
        try{int id=callback.getAsInt();return new Choice(id,current.id==id?current.value:null);}
        finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}
    }
    public static int itemId(net.minecraft.src.Item item){
        int id=item.shiftedIndex;Capture capture=ACTIVE.get();if(capture!=null){capture.id=id;capture.value=item;}return id;
    }
    public static int blockId(net.minecraft.src.Block block){
        int id=block.blockID;Capture capture=ACTIVE.get();if(capture!=null){capture.id=id;capture.value=block;}return id;
    }
                                                                              
                                                                            
                                                                                
    public static int literalId(int id){
        Capture capture=ACTIVE.get();
        if(capture!=null&&id>=256&&VanillaItems.isVanillaItem(id)){capture.id=id;capture.value=STOCK_LITERAL;}
        return id;
    }
    public static byte[] remap(byte[] bytes){
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);boolean changed=false;
        for(MethodNode m:node.methods){
            if(!("idDropped".equals(m.name)&&"(ILjava/util/Random;)I".equals(m.desc)
                    ||"getDropItemId".equals(m.name)&&"()I".equals(m.desc)))continue;
            for(AbstractInsnNode insn:m.instructions.toArray()){
                AbstractInsnNode next=insn.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(next==null||next.getOpcode()!=Opcodes.IRETURN)continue;
                int literal=insn instanceof IntInsnNode i&&(i.getOpcode()==Opcodes.SIPUSH||i.getOpcode()==Opcodes.BIPUSH)?i.operand:insn instanceof LdcInsnNode l&&l.cst instanceof Integer value?value:-1;
                if(literal>=256){m.instructions.insert(insn,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyDropProvenance","literalId","(I)I",false));changed=true;continue;}
                if(!(insn instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETFIELD||!"I".equals(field.desc))continue;
                String name=null;
                if(field.owner.equals("net/minecraft/src/Item")&&field.name.equals("shiftedIndex"))name="itemId";
                if(field.owner.equals("net/minecraft/src/Block")&&field.name.equals("blockID"))name="blockId";
                if(name==null)continue;
                m.instructions.set(insn,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyDropProvenance",name,"(L"+field.owner+";)I",false));
                changed=true;
            }
        }
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
