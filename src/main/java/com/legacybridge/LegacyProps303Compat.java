package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.io.File;
import net.minecraft.core.world.World;

                                                                           
                                                                            
                                                                          
public final class LegacyProps303Compat {
    private LegacyProps303Compat(){}
    public static File worldDirectory(World world){return net.minecraft.src.MillenaireBlocks.saveDirectory(world.getLevelStorage());}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("Props303"))return b;
        try{
            if(!"ca43fb3ffaf32327c365a214d4a153cdc237a0faf268c8a61d1717d3468a5283".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("getWorldDir")&&m.desc.equals("(Lfd;)Ljava/io/File;")&&(m.access&Opcodes.ACC_STATIC)!=0){
                                                                                                     
                boolean cast=false,call=false;for(AbstractInsnNode i:m.instructions){if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("fm"))cast=true;if(i instanceof MethodInsnNode c&&c.owner.equals("fm")&&c.name.equals("a")&&c.desc.equals("()Ljava/io/File;"))call=true;}
                if(!cast||!call)throw new IllegalStateException("unexpected save handler shape");
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyProps303Compat","worldDirectory","(Lfd;)Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=1;m.maxLocals=1;count++;
            }
            if(count!=1)throw new IllegalStateException("expected one Props303 world-directory method, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Props303] original companion save bound to native world directory");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Props303] exact world directory patch rejected: "+e);return b;}
    }
}
