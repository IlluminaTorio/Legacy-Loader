package com.legacybridge;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Block;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyStackBlockDiscrimination implements Opcodes {
    private LegacyStackBlockDiscrimination(){}
    public static boolean isBlockStack(ItemStack stack){
        if(stack==null||stack.itemID<=0||stack.itemID>=Block.blocksList.length||Block.blocksList[stack.itemID]==null)return false;
        if(stack.originalNamedBlock()!=null)return true;
        var item=stack.originalRecipeItem();
        if(item!=null)return item instanceof net.minecraft.src.ItemBlock||item instanceof net.minecraft.core.item.block.ItemBlock;
        var nativeStack=stack.toCore();
        return nativeStack!=null&&nativeStack.getItem() instanceof net.minecraft.core.item.block.ItemBlock;
    }
    static byte[] transform(byte[] bytes){

        var symbols=new String(bytes,java.nio.charset.StandardCharsets.ISO_8859_1);
        if(!symbols.contains("blocksList")||!symbols.contains("itemID"))return bytes;
        ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);
        int changes=0;
        for(MethodNode m:c.methods)for(AbstractInsnNode ins:m.instructions.toArray()){
            if(!(ins instanceof JumpInsnNode jump)||(ins.getOpcode()!=IF_ICMPGE&&ins.getOpcode()!=IF_ICMPLT))continue;
            var len=ins.getPrevious();if(len==null||len.getOpcode()!=ARRAYLENGTH)continue;
            var table=len.getPrevious();if(!(table instanceof FieldInsnNode b)||b.getOpcode()!=GETSTATIC||!b.owner.equals("net/minecraft/src/Block")||!b.name.equals("blocksList")||!b.desc.equals("[Lnet/minecraft/src/Block;"))continue;
            var id=table.getPrevious();if(!(id instanceof FieldInsnNode f)||f.getOpcode()!=GETFIELD||!f.owner.equals("net/minecraft/src/ItemStack")||!f.name.equals("itemID")||!f.desc.equals("I"))continue;
            m.instructions.set(id,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyStackBlockDiscrimination","isBlockStack","(Lnet/minecraft/src/ItemStack;)Z",false));
            m.instructions.remove(table);m.instructions.remove(len);
            jump.setOpcode(jump.getOpcode()==IF_ICMPGE?IFEQ:IFNE);changes++;
        }
        if(changes==0)return bytes;
        Logger.info("[legacy block stack] physical classifier "+c.name+" branches="+changes);
        ClassWriter writer=new ClassWriter(0);c.accept(writer);return writer.toByteArray();
    }
}
