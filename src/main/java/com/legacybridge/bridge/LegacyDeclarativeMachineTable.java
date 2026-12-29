package com.legacybridge.bridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.net.URL;
import java.util.*;

public final class LegacyDeclarativeMachineTable {
    private static final String ITEM="net/minecraft/core/item/Item", BLOCK="net/minecraft/core/block/Block", STACK="net/minecraft/core/item/ItemStack";
    public record Entry(Item input,ItemStack output,boolean special){}
    private LegacyDeclarativeMachineTable(){}
    public static List<Entry> read(Class<?> table,Class<?> sourceBlocks,Class<?> sourceItems,String countOutputField)throws Exception {
        URL code=table.getProtectionDomain().getCodeSource().getLocation();
        if(!code.equals(sourceBlocks.getProtectionDomain().getCodeSource().getLocation())||!code.equals(sourceItems.getProtectionDomain().getCodeSource().getLocation()))throw new IllegalStateException("Recipe provider ownership mismatch");
        String name=table.getName().replace('.','/');ClassNode cn=new ClassNode();
        try(var in=table.getResourceAsStream(table.getSimpleName()+".class")){if(in==null)throw new IllegalStateException("No mapped source recipe class");byte[] data=in.readNBytes(65537);if(data.length>65536)throw new IllegalStateException("Source table too large");new ClassReader(data).accept(cn,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
        if(!cn.name.equals(name)||!cn.superName.equals("java/lang/Object"))throw new IllegalStateException("Unexpected source table class");
        MethodNode ctor=cn.methods.stream().filter(m->m.name.equals("<init>")&&m.desc.equals("()V")).findFirst().orElseThrow();
        if(!ctor.tryCatchBlocks.isEmpty())throw new IllegalStateException("Non-declarative source table");
        var a=new ArrayList<AbstractInsnNode>();for(var n:ctor.instructions)if(n.getOpcode()>=0)a.add(n);
        if(a.size()<3||!(a.get(0) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==0)||!call(a.get(1),Opcodes.INVOKESPECIAL,"java/lang/Object","<init>","()V")||a.get(a.size()-1).getOpcode()!=Opcodes.RETURN)throw new IllegalStateException("Non-declarative constructor");
        Map<Item,Entry> entries=new LinkedHashMap<>();int p=2;
        while(p<a.size()-1){
            if(entries.size()>=256||!(a.get(p++) instanceof FieldInsnNode inputField&&inputField.getOpcode()==Opcodes.GETSTATIC))throw new IllegalStateException("Non-declarative source input");
            Object nativeInput=field(inputField,sourceBlocks,sourceItems);AbstractInsnNode id=a.get(p++);
            Item input;
            if(nativeInput instanceof Block<?> b&&call(id,Opcodes.INVOKEVIRTUAL,BLOCK,"id","()I")){input=b.asItem();if(Blocks.getBlock(b.id())!=b||input==null||input.id!=b.id())throw new IllegalStateException("Source physical block identity");}
            else if(nativeInput instanceof Item i&&id instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals(ITEM)&&f.name.equals("id")&&f.desc.equals("I"))input=i;
            else throw new IllegalStateException("Unexpected numeric source input producer");
            if(!registered(input))throw new IllegalStateException("Source input not registered");
            Item output;Integer amount;boolean special=false;
            if(countOutputField!=null&&(amount=constant(a.get(p)))!=null&&call(a.get(p+1),Opcodes.INVOKESTATIC,name,"addRecipe","(II)V")){
                output=(Item)sourceItems.getField(countOutputField).get(null);p+=2;
            }else{
                if(!(a.get(p++) instanceof TypeInsnNode n&&n.getOpcode()==Opcodes.NEW&&n.desc.equals(STACK))||a.get(p++).getOpcode()!=Opcodes.DUP||!(a.get(p++) instanceof FieldInsnNode resultField&&resultField.getOpcode()==Opcodes.GETSTATIC))throw new IllegalStateException("Non-declarative source output");
                Object result=field(resultField,sourceBlocks,sourceItems);if(!(result instanceof Item i))throw new IllegalStateException("Not a source item output");output=i;
                amount=constant(a.get(p++));if(amount==null||!call(a.get(p++),Opcodes.INVOKESPECIAL,STACK,"<init>","(L"+ITEM+";I)V"))throw new IllegalStateException("Non-declarative source output stack");
                AbstractInsnNode add=a.get(p++);special=countOutputField!=null&&call(add,Opcodes.INVOKESTATIC,name,"addSpecialRecipe","(IL"+STACK+";)V");
                if(!special&&!call(add,Opcodes.INVOKESTATIC,name,"addRecipe","(IL"+STACK+";)V"))throw new IllegalStateException("Source table registration not recognized");
            }
            if(!registered(output)||amount==null||amount<=0||amount>64)throw new IllegalStateException("Invalid source output count");
            entries.put(input,new Entry(input,new ItemStack(output,amount,0),special));
        }
        if(p!=a.size()-1||entries.isEmpty())throw new IllegalStateException("Source table incomplete");
        return List.copyOf(entries.values());
    }
    private static Object field(FieldInsnNode f,Class<?> sourceBlocks,Class<?> sourceItems)throws Exception{
        Class<?> c= switch(f.owner){case "net/minecraft/core/block/Blocks"->Blocks.class;case "net/minecraft/core/item/Items"->net.minecraft.core.item.Items.class;default->f.owner.equals(sourceBlocks.getName().replace('.','/'))?sourceBlocks:f.owner.equals(sourceItems.getName().replace('.','/'))?sourceItems:null;};
        if(c==null||!Set.of("L"+ITEM+";","L"+BLOCK+";").contains(f.desc))throw new IllegalStateException("Unapproved source field "+f.owner+"."+f.name);
        return c.getField(f.name).get(null);
    }
    public static boolean registered(Item i){return i!=null&&i.id>0&&Item.getItem(i.id)==i&&i.namespaceID!=null;}
    private static boolean call(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.getOpcode()==op&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static Integer constant(AbstractInsnNode n){if(n.getOpcode()>=Opcodes.ICONST_M1&&n.getOpcode()<=Opcodes.ICONST_5)return n.getOpcode()-Opcodes.ICONST_0;if(n instanceof IntInsnNode i&&(i.getOpcode()==Opcodes.BIPUSH||i.getOpcode()==Opcodes.SIPUSH))return i.operand;if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;return null;}
}
