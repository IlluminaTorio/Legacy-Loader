package com.legacybridge;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2StoragePhysicalCompat implements Opcodes {
    private static final String STORAGE="ic2/TileEntityElectricBlock",HASH="677d1b94e063ac75ebae08731f2499783979df8341667f0abacf4040a8077011";
    private static final String HELPER="com/legacybridge/LegacyIC2StoragePhysicalCompat",STACK="net/minecraft/src/ItemStack",ITEM="net/minecraft/src/Item",S="L"+STACK+";",I="L"+ITEM+";";
    private LegacyIC2StoragePhysicalCompat(){}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(STORAGE)&&LegacyPortalOriginCompat.sourceClass(bytes,HASH);}
    private static boolean field(AbstractInsnNode n,int op,String owner,String name,String desc){
        return n instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int reads=0,consumables=0;
        for(var m:node.methods)if(m.name.equals("tick")&&m.desc.equals("()V")){
            for(var n:m.instructions.toArray()){
                if(field(n,GETSTATIC,ITEM,"itemsList","["+I)){


                    var load=n.getNext();var inv=load==null?null:load.getNext();var slot=inv==null?null:inv.getNext();var stack=slot==null?null:slot.getNext();
                    var id=stack==null?null:stack.getNext();var read=id==null?null:id.getNext();
                    if(!(load instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=0||!field(inv,GETFIELD,STORAGE,"inventory","["+S)
                            ||slot==null||(slot.getOpcode()!=ICONST_0&&slot.getOpcode()!=ICONST_1)||stack==null||stack.getOpcode()!=AALOAD
                            ||!field(id,GETFIELD,STACK,"itemID","I")||read==null||read.getOpcode()!=AALOAD)
                        throw new IllegalStateException("IC2 storage slot lookup source shape");
                    m.instructions.remove(n);m.instructions.remove(id);
                    m.instructions.set(read,new MethodInsnNode(INVOKESTATIC,HELPER,"physicalItem","("+S+")"+I,false));
                    reads++;
                }else if(n instanceof FieldInsnNode token&&token.getOpcode()==GETSTATIC&&token.desc.equals(I)
                        &&(token.owner.equals(ITEM)&&token.name.equals("redstone")||token.owner.equals("mod_IC2")&&token.name.equals("itemBatSU"))
                        &&n.getPrevious() instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&v.var==2
                        &&field(n.getNext(),GETFIELD,ITEM,"shiftedIndex","I")&&n.getNext().getNext() instanceof JumpInsnNode jump&&jump.getOpcode()==IF_ICMPNE){


                    var pre=new InsnList();pre.add(new VarInsnNode(ALOAD,0));pre.add(new FieldInsnNode(GETFIELD,STORAGE,"inventory","["+S));pre.add(new InsnNode(ICONST_1));pre.add(new InsnNode(AALOAD));
                    m.instructions.insertBefore(v,pre);m.instructions.remove(v);m.instructions.remove(n.getNext());
                    m.instructions.insertBefore(jump,new MethodInsnNode(INVOKESTATIC,HELPER,"samePhysical","("+S+I+")Z",false));
                    m.instructions.set(jump,new JumpInsnNode(IFEQ,jump.label));consumables++;
                }
            }
        }
        if(reads!=4||consumables!=2)throw new IllegalStateException("IC2 storage source shape "+reads+"/"+consumables);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] exact storage physical charge/discharge and consumable dispatch");return writer.toByteArray();
    }
    private static net.minecraft.core.item.ItemStack physical(ItemStack stack){
        if(stack==null)return null;
        return stack.backing!=null?stack.backing:stack.toCore();
    }
    public static Item physicalItem(ItemStack stack){
        var core=physical(stack);


        return core!=null&&core.getItem() instanceof Item exact?exact:null;
    }
    public static boolean samePhysical(ItemStack stack,Item expected){
        var core=physical(stack);
        return core!=null&&expected!=null&&core.getItem()==expected.toCore();
    }
}
