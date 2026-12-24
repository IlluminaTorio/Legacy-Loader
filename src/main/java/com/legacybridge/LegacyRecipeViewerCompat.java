package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                                
                                                                                                   
final class LegacyRecipeViewerCompat {
    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("GuiRecipeViewer")&&!r.getClassName().equals("mod_RecipeViewer"))return b;
        try{
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(r.getClassName().equals("mod_RecipeViewer")){
                if(!hash.equals("56cbd755861fc9bab760d912f8575088848c75aa4d1c01f2a614ed4689fbdc4b"))return b;
                ClassNode root=new ClassNode();r.accept(root,0);int num=0;
                for(MethodNode m:root.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("r")&&f.desc.equals("Lda;")){
                    m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyInvTweaksViews","screen","(Lnet/minecraft/client/Minecraft;)Lnet/minecraft/src/GuiScreen;",false));num++;
                }
                if(num==0)return b;ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);root.accept(writer);return writer.toByteArray();
            }
            if(!hash.equals("a9935566b3538d5bffd12ba30566a5852824a436b3abf3982354c58359a21434"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("displayParent")&&m.desc.equals("()V")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
                m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,n.name,"parent","Lda;"));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyGuiBridge","restoreRecipeViewerParent","(Lda;)V",false));
                m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
            }
            if(count!=1)throw new IllegalStateException("RecipeViewer source method count "+count);
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
        }catch(Exception e){Logger.warn("[RecipeViewer] source patch "+e);return b;}
    }
}
