package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                          
                                                                            
                                                
public final class LegacyCustomPaintingCompat {
    private static final String SOURCE="4f64cab5b80e198a1b3620456303952d737c9f2d9d1cafb0d0651b7b1be0c792";
    private LegacyCustomPaintingCompat(){}
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("RenderCustomPainting"))return b;
        try {
            if(!SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("func_27662_setupTextureFromImage")&&m.desc.equals("(Ljava/lang/String;Ljava/awt/image/BufferedImage;)Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                InsnList ins=m.instructions;
                ins.add(new VarInsnNode(Opcodes.ALOAD,2));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyDynamicTextures","allocate","(Ljava/awt/image/BufferedImage;)I",false));
                ins.add(new VarInsnNode(Opcodes.ISTORE,3));
                ins.add(new FieldInsnNode(Opcodes.GETSTATIC,n.name,"field_27669_nameToIdMap","Ljava/util/Map;"));
                ins.add(new VarInsnNode(Opcodes.ALOAD,1));ins.add(new VarInsnNode(Opcodes.ILOAD,3));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;",false));
                ins.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,"java/util/Map","put","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",true));ins.add(new InsnNode(Opcodes.POP));
                ins.add(new InsnNode(Opcodes.ICONST_1));ins.add(new InsnNode(Opcodes.IRETURN));m.maxLocals=4;count++;
            }
            if(count!=1)throw new IllegalStateException("expected exact setup method");
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[CustomPainting] source local image upload routed to native texture cache");return w.toByteArray();
        }catch(Exception e){Logger.warn("[CustomPainting] source patch rejected: "+e);return b;}
    }
}
