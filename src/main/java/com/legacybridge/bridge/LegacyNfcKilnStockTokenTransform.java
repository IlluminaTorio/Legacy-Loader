package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcKilnStockTokenTransform implements Opcodes {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/registry/KilnRecipeRegistry";
    private static final String META="net/newfrontiercraft/nfc/utils/data/recipe/ItemMeta",RESULT="net/newfrontiercraft/nfc/utils/data/recipe/KilnResult",ITEM="net/minecraft/src/Item",STACK="net/minecraft/src/ItemStack";
    private static final String INPUT="(L"+STACK+";)L"+RESULT+";",LOOKUP="(L"+META+";)L"+RESULT+";";
    private LegacyNfcKilnStockTokenTransform(){}
    public static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;
        var n=new ClassNode();r.accept(n,0);MethodNode target=null;int lookup=0;
        for(var m:n.methods)if(m.name.equals("getResult")){if(m.desc.equals(INPUT))target=m;else if(m.desc.equals(LOOKUP))lookup++;}
        if(target==null||lookup!=1||target.maxLocals!=2||!target.tryCatchBlocks.isEmpty())throw new IllegalStateException("Unverified original NFC kiln registry shape");
        AbstractInsnNode exit=null;int normal=0;
        for(var insn:target.instructions){
            if(insn instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals(ORIGINAL)&&c.name.equals("getResult")&&c.desc.equals(LOOKUP))normal++;
            if(insn instanceof FrameNode)throw new IllegalStateException("Unverified original NFC kiln branch");
            if(insn.getOpcode()==ARETURN){if(exit!=null)throw new IllegalStateException("Ambiguous NFC kiln result");exit=insn;}
        }
        if(exit==null||normal!=1)throw new IllegalStateException("Expected exactly one genuine NFC kiln lookup");



        var code=new InsnList();LabelNode missing=new LabelNode(),alternate=new LabelNode();
        code.add(new VarInsnNode(ASTORE,2));code.add(new VarInsnNode(ALOAD,2));code.add(new JumpInsnNode(IFNULL,missing));code.add(new VarInsnNode(ALOAD,2));code.add(new InsnNode(ARETURN));
        code.add(missing);code.add(new FrameNode(F_APPEND,1,new Object[]{RESULT},0,null));
        code.add(new VarInsnNode(ALOAD,1));code.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyNfcWoodRecipeToken","alternate","(L"+STACK+";)L"+ITEM+";",false));
        code.add(new VarInsnNode(ASTORE,3));code.add(new VarInsnNode(ALOAD,3));code.add(new JumpInsnNode(IFNONNULL,alternate));code.add(new InsnNode(ACONST_NULL));code.add(new InsnNode(ARETURN));
        code.add(alternate);code.add(new FrameNode(F_APPEND,1,new Object[]{ITEM},0,null));
        code.add(new VarInsnNode(ALOAD,0));code.add(new TypeInsnNode(NEW,META));code.add(new InsnNode(DUP));code.add(new VarInsnNode(ALOAD,3));code.add(new VarInsnNode(ALOAD,1));code.add(new MethodInsnNode(INVOKEVIRTUAL,STACK,"getItemDamage","()I",false));
        code.add(new MethodInsnNode(INVOKESPECIAL,META,"<init>","(L"+ITEM+";I)V",false));code.add(new MethodInsnNode(INVOKEVIRTUAL,ORIGINAL,"getResult",LOOKUP,false));code.add(new InsnNode(ARETURN));
        target.instructions.insertBefore(exit,code);target.instructions.remove(exit);
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
    }
}
