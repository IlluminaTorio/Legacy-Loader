package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.List;

final class LegacyRecipeDisplayCopies {
    private static final String STACK="net/minecraft/src/ItemStack";
    private static final String SD="L"+STACK+";";
    private static final String RECIPE="net/minecraft/src/IRecipe";
    private static final String SHAPED="net/minecraft/src/ShapedRecipes";
    private static final String SHAPELESS="net/minecraft/src/ShapelessRecipes";

    static byte[] remap(byte[] bytes){
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int outputs=0,inputs=0;
        for(MethodNode m:node.methods){
            if(!"(I)V".equals(m.desc))continue;
            List<AbstractInsnNode> code=new ArrayList<>();
            boolean shaped=false,shapeless=false,result=false;
            for(AbstractInsnNode n:m.instructions){
                if(n.getOpcode()>=0)code.add(n);
                if(n instanceof TypeInsnNode t&&n.getOpcode()==Opcodes.INSTANCEOF){shaped|=SHAPED.equals(t.desc);shapeless|=SHAPELESS.equals(t.desc);}
                result|=output(n);
            }
            if(!shaped||!shapeless||!result)continue;
            for(int i=0;i<code.size();i++){
                if(!(code.get(i) instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW||!STACK.equals(t.desc))continue;
                if(i+8<code.size()&&code.get(i+1).getOpcode()==Opcodes.DUP&&local(code.get(i+2))>=0&&id(code.get(i+3))
                        &&code.get(i+4).getOpcode()==Opcodes.ICONST_1&&local(code.get(i+2))==local(code.get(i+5))
                        &&damage(code.get(i+6))&&constructor(code.get(i+7))&&code.get(i+8).getOpcode()==Opcodes.AASTORE
                        &&noBoundary(code.get(i),code.get(i+7))){
                    InsnList replacement=new InsnList();
                    replacement.add(new VarInsnNode(Opcodes.ALOAD,local(code.get(i+2))));
                    replacement.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,STACK,"copy","()"+SD,false));
                    replacement.add(new InsnNode(Opcodes.DUP));replacement.add(new InsnNode(Opcodes.ICONST_1));
                    replacement.add(new FieldInsnNode(Opcodes.PUTFIELD,STACK,"stackSize","I"));
                    replace(m,code,i,i+7,replacement);inputs++;i+=7;continue;
                }
                if(i+12<code.size()&&code.get(i+1).getOpcode()==Opcodes.DUP&&local(code.get(i+2))>=0&&output(code.get(i+3))&&id(code.get(i+4))
                        &&local(code.get(i+2))==local(code.get(i+5))&&output(code.get(i+6))&&count(code.get(i+7))
                        &&local(code.get(i+2))==local(code.get(i+8))&&output(code.get(i+9))&&damage(code.get(i+10))
                        &&constructor(code.get(i+11))&&code.get(i+12).getOpcode()==Opcodes.AASTORE&&noBoundary(code.get(i),code.get(i+11))){
                    InsnList replacement=new InsnList();
                    replacement.add(new VarInsnNode(Opcodes.ALOAD,local(code.get(i+2))));
                    replacement.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,RECIPE,"getRecipeOutput","()"+SD,true));
                    replacement.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,STACK,"copy","()"+SD,false));
                    replace(m,code,i,i+11,replacement);outputs++;i+=11;
                }
            }
        }
        if(outputs+inputs==0)return bytes;
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        Logger.info("[recipe-display-copy] "+node.name+" outputs="+outputs+" ingredients="+inputs);
        return writer.toByteArray();
    }
    private static boolean noBoundary(AbstractInsnNode first,AbstractInsnNode last){
        for(AbstractInsnNode n=first.getNext();n!=last;n=n.getNext())if(n==null||n instanceof LabelNode||n instanceof FrameNode)return false;
        return true;
    }
    private static void replace(MethodNode m,List<AbstractInsnNode> code,int first,int last,InsnList replacement){
        m.instructions.insertBefore(code.get(first),replacement);
        for(int i=first;i<=last;i++)m.instructions.remove(code.get(i));
    }
    private static int local(AbstractInsnNode n){return n instanceof VarInsnNode v&&n.getOpcode()==Opcodes.ALOAD?v.var:-1;}
    private static boolean id(AbstractInsnNode n){return field(n,"itemID");}
    private static boolean field(AbstractInsnNode n,String name){return n instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&STACK.equals(f.owner)&&name.equals(f.name)&&"I".equals(f.desc);}
    private static boolean count(AbstractInsnNode n){return field(n,"stackSize")||call(n,Opcodes.INVOKESTATIC,STACK,"legacyStackCount","("+SD+")I");}
    private static boolean output(AbstractInsnNode n){return call(n,Opcodes.INVOKEINTERFACE,RECIPE,"getRecipeOutput","()"+SD);}
    private static boolean damage(AbstractInsnNode n){return call(n,Opcodes.INVOKEVIRTUAL,STACK,"getItemDamage","()I");}
    private static boolean constructor(AbstractInsnNode n){return call(n,Opcodes.INVOKESPECIAL,STACK,"<init>","(III)V");}
    private static boolean call(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.getOpcode()==op&&owner.equals(m.owner)&&name.equals(m.name)&&desc.equals(m.desc);}
}
