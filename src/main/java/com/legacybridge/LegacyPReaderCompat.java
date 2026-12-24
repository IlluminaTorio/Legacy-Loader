package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                                              
                                                                        
                                                                             
                                                                              
public final class LegacyPReaderCompat {
    private LegacyPReaderCompat(){}
    public static String gameDirectory(){return LegacyCompat.getMinecraftDir().getAbsolutePath();}
    public static void verifyVersion(int verbose,String version){if(!"1.7.3".equalsIgnoreCase(version))throw new IllegalArgumentException("PropertyReader v1.41 expects Beta 1.7.3, got "+version);if(verbose==1)Logger.info("[PropertyReader] original Beta 1.7.3 ABI matches");}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("PReader"))return b;
        try{String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));if(!java.util.Set.of("42b93e1a2b6b37a90716555b8a6068ec9009d6d65a96f0e285091ebc984f8ab9","42cf990e21ab51d914aaa3f010d7a510ea6d172896e1c1728d71c08ee533a217").contains(hash))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int mf=0,version=0,title=0;
            for(MethodNode m:n.methods){
                if(m.name.equals("MF")&&m.desc.equals("()Ljava/lang/String;")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPReaderCompat","gameDirectory","()Ljava/lang/String;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=1;m.maxLocals=0;mf++;}
                if(m.name.equals("version")&&m.desc.equals("(ILjava/lang/String;)V")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ILOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPReaderCompat","verifyVersion","(ILjava/lang/String;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));m.maxStack=2;m.maxLocals=2;version++;}
                if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("org/lwjgl/opengl/Display")&&c.name.equals("getTitle")&&c.desc.equals("()Ljava/lang/String;")){m.instructions.set(c,new LdcInsnNode("Minecraft Beta 1.7.3"));title++;}
            }
            if(mf!=1||version!=1||title!=1)throw new IllegalStateException("unexpected source shape "+mf+","+version+","+title);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[PropertyReader] source version wait removed, real game profile path bound");return w.toByteArray();
        }catch(Exception e){Logger.warn("[PropertyReader] exact patch rejected: "+e);return b;}
    }
}
