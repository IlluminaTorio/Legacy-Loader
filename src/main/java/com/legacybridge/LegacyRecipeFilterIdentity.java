package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.List;

public final class LegacyRecipeFilterIdentity {
    private static final String STACK="net/minecraft/src/ItemStack";
    private static final String SD="L"+STACK+";";
    private static final String RECIPE="net/minecraft/src/IRecipe";
    private static final String CLASS="com/legacybridge/LegacyRecipeFilterIdentity";
    private LegacyRecipeFilterIdentity(){}

    public static boolean same(net.minecraft.src.ItemStack a,net.minecraft.src.ItemStack b){
        if(a==null||b==null||a.itemID!=b.itemID)return false;
        if(a.itemID<30000||a.itemID>=32000)return true;
        if(!provenance(a)||!provenance(b))return true;
        var x=a.toCore();var y=b.toCore();
        return x==null||y==null||x.getItem()==y.getItem();
    }
    private static boolean provenance(net.minecraft.src.ItemStack s){
        return s.originalRecipeItem()!=null||s.originalNamedBlock()!=null;
    }
    static byte[] remap(byte[] bytes){
        if(!contains(bytes,"net/minecraft/src/ShapedRecipes")||!contains(bytes,"net/minecraft/src/ShapelessRecipes"))return bytes;
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);int n=0;
        for(MethodNode m:node.methods){
            if(!("("+SD+")Ljava/util/List;").equals(m.desc)&&!("("+SD+")Ljava/util/ArrayList;").equals(m.desc))continue;
            List<AbstractInsnNode> code=new ArrayList<>();boolean shaped=false,shapeless=false,result=false;
            for(AbstractInsnNode insn:m.instructions){
                if(insn.getOpcode()>=0)code.add(insn);
                if(insn instanceof TypeInsnNode t&&insn.getOpcode()==Opcodes.INSTANCEOF){shaped|="net/minecraft/src/ShapedRecipes".equals(t.desc);shapeless|="net/minecraft/src/ShapelessRecipes".equals(t.desc);}
                result|=output(insn);
            }
            if(!shaped||!shapeless||!result)continue;
            int parameter=(m.access&Opcodes.ACC_STATIC)==0?1:0;
            for(int i=0;i+4<code.size();i++){
                if(local(code.get(i))!=parameter||!id(code.get(i+1))||local(code.get(i+2))<0)continue;
                int next=i+3;
                if(output(code.get(next)))next++;
                if(next+1>=code.size()||!id(code.get(next))||!(code.get(next+1) instanceof JumpInsnNode jump))continue;
                if(jump.getOpcode()!=Opcodes.IF_ICMPNE&&jump.getOpcode()!=Opcodes.IF_ICMPEQ)continue;
                if(!noBoundary(code.get(i),jump))continue;
                m.instructions.remove(code.get(i+1));m.instructions.remove(code.get(next));
                m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,CLASS,"same","("+SD+SD+")Z",false));
                m.instructions.set(jump,new JumpInsnNode(jump.getOpcode()==Opcodes.IF_ICMPNE?Opcodes.IFEQ:Opcodes.IFNE,jump.label));
                n++;i=next+1;
            }
        }
        if(n==0)return bytes;
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        Logger.info("[recipe-filter-identity] "+node.name+" comparisons="+n);
        return writer.toByteArray();
    }
    private static boolean contains(byte[] bytes,String value){
        outer:for(int i=0;i<=bytes.length-value.length();i++){
            for(int j=0;j<value.length();j++)if(bytes[i+j]!=(byte)value.charAt(j))continue outer;
            return true;
        }
        return false;
    }
    private static boolean noBoundary(AbstractInsnNode first,AbstractInsnNode last){
        for(AbstractInsnNode n=first.getNext();n!=last;n=n.getNext())if(n==null||n instanceof LabelNode||n instanceof FrameNode)return false;
        return true;
    }
    private static int local(AbstractInsnNode n){return n instanceof VarInsnNode v&&n.getOpcode()==Opcodes.ALOAD?v.var:-1;}
    private static boolean id(AbstractInsnNode n){return n instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&STACK.equals(f.owner)&&"itemID".equals(f.name)&&"I".equals(f.desc);}
    private static boolean output(AbstractInsnNode n){return n instanceof MethodInsnNode m&&m.getOpcode()==Opcodes.INVOKEINTERFACE&&RECIPE.equals(m.owner)&&"getRecipeOutput".equals(m.name)&&("()"+SD).equals(m.desc);}
}
