package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.lang.reflect.Method;
import net.minecraft.core.entity.Entity;

                                                                         
                                                                          
public final class LegacyConveyorCompat {
    private LegacyConveyorCompat(){}
    private static final class FallAccess {
        static final Method METHOD=find();
        private static Method find(){try{Method m=Entity.class.getDeclaredMethod("checkFallDamage",double.class,boolean.class);m.setAccessible(true);return m;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
    }
    public static void checkFallDamage(Entity e,double velocity,boolean grounded){try{FallAccess.METHOD.invoke(e,velocity,grounded);}catch(ReflectiveOperationException ex){throw new IllegalStateException("native fall handler failed",ex);}}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("BlockConveyorItemElevator"))return b;
        try{if(!"f7832866881c066f858c4bb126bba46ee4a5fac70f2b51a2d41df6cc302a69f3".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Lfd;IIILsn;)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("sn")&&c.name.equals("a")&&c.desc.equals("(DZ)V")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyConveyorCompat","checkFallDamage","(Lsn;DZ)V",false));count++;}
            if(count!=1)throw new IllegalStateException("expected one elevator fall handler, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Conveyor] original elevator fall handler bound to real native entity");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Conveyor] exact elevator patch rejected: "+e);return b;}
    }
}
