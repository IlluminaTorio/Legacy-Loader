package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.lang.reflect.Method;
import net.minecraft.core.entity.player.Player;

                                                                     
                                                                       
                                                                            
public final class LegacyAetherCloudBottleCompat {
    private LegacyAetherCloudBottleCompat(){}
    private static final class JumpAccess {
        static final Method METHOD=find();
        private static Method find(){try{Method m=Player.class.getDeclaredMethod("jump");m.setAccessible(true);return m;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
    }
    public static void jump(Player p){try{JumpAccess.METHOD.invoke(p);}catch(ReflectiveOperationException e){throw new IllegalStateException("native jump invocation failed",e);}}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("AetherItems"))return b;
        try{if(!"3bc68c441287b09482419ac1fcdd9ba620a1796d2d917312ab103614d1443ae2".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("tick")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("dc")&&c.name.equals("R")&&c.desc.equals("()V")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherCloudBottleCompat","jump","(Ldc;)V",false));count++;}
            if(count!=1)throw new IllegalStateException("expected one original Cloudy Bottle jump, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Aether Cloudy Bottle] restored original native jump callback");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Aether Cloudy Bottle] exact patch rejected: "+e);return b;}
    }
}
