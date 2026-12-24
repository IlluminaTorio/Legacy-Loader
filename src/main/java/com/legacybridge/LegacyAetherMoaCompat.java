package com.legacybridge;

import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                            
                                                                             
                                                                            
                                                                                  
public final class LegacyAetherMoaCompat {
    private static final String HASH="98367e481b53098b7d25b1033ce73389c818ae4fb075ec9e18ca76c5c59972c3";
    private LegacyAetherMoaCompat(){}
    private static Field field(Object o,String n)throws ReflectiveOperationException {
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try {Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(n);
    }
    private static boolean matches(Entity e,String saved) {
        return e!=null&&!e.isRemoved()&&e.getClass().getName().equals("EntityMoa")&&saved.equals(e.toString());
    }
    public static Entity resolve(Object base) {
        try {
            Player p=(Player)field(base,"player").get(base);
            String state=(String)field(base,"lastMoaRiddenString").get(base);
            Field remembered=field(base,"lastMoaRidden");
            if(p==null||p.world==null||state==null||state.isEmpty())return null;
            for(Entity e:p.world.getLoadedEntityList())if(matches(e,state)) {
                remembered.set(base,e);return e;
            }
                                                                                      
            Class<?> moaType=Class.forName("EntityMoa",false,base.getClass().getClassLoader());
            Entity entity=(Entity)moaType.getMethod("fromString",World.class,String.class).invoke(null,p.world,state);
            if(entity==null||!p.world.entityJoinedWorld(entity))return null;
            remembered.set(base,entity);return entity;
        }catch(ReflectiveOperationException|LinkageError bad){Logger.warn("[Aether Extended] Moa recall unavailable: "+bad);return null;}
    }
    public static boolean rejectDuplicate(Object base,Entity incoming) {
        try {
            Player player=(Player)field(base,"player").get(base);
            String state=(String)field(base,"lastMoaRiddenString").get(base);
            if(player==null||player.world==null||state==null||!matches(incoming,state))return false;
            for(Entity live:player.world.getLoadedEntityList())if(live!=incoming&&matches(live,state)) {
                field(base,"lastMoaRidden").set(base,live);return true;
            }
        }catch(ReflectiveOperationException|LinkageError bad){Logger.warn("[Aether Extended] Moa duplicate check unavailable: "+bad);}
        return false;
    }
    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader r=new ClassReader(bytes);if(!r.getClassName().equals("AetherExtendedPlayer"))return bytes;
        try {
            if(!HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
            ClassNode c=new ClassNode();r.accept(c,0);int changes=0;
            for(MethodNode m:c.methods){
                if(m.name.equals("getLastMoaRidden")&&m.desc.equals("()LEntityMoa;")){
                    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
                    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherMoaCompat","resolve","(Ljava/lang/Object;)Lnet/minecraft/core/entity/Entity;",false));
                    m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,"EntityMoa"));m.instructions.add(new InsnNode(Opcodes.ARETURN));changes++;
                }
                if(m.name.equals("moaLoaded")&&m.desc.equals("(LEntityMoa;)Z")){
                    InsnList p=new InsnList();LabelNode original=new LabelNode();
                    p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new VarInsnNode(Opcodes.ALOAD,1));
                    p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherMoaCompat","rejectDuplicate","(Ljava/lang/Object;Lnet/minecraft/core/entity/Entity;)Z",false));
                    p.add(new JumpInsnNode(Opcodes.IFEQ,original));p.add(new InsnNode(Opcodes.ICONST_1));p.add(new InsnNode(Opcodes.IRETURN));p.add(original);p.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(p);changes++;
                }
            }
            if(changes!=2)throw new IllegalStateException("unexpected source layout");
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Logger.info("[Aether Extended] exact original Moa recall resolves live save identity first");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Aether Extended] exact source patch rejected: "+e);return bytes;}
    }
}
