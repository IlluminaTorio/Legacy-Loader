package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                     
                                                                      
                                                                    
public final class LegacyBetterBoatCompat {
    private LegacyBetterBoatCompat(){}
    public static void registerRenderer(Class<?> entity){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return;
        try{
            Object renderer=Class.forName("RenderBoatLog",true,entity.getClassLoader()).getConstructor().newInstance();
            BridgeRuntime.shimAddRenderer(entity.getClassLoader(),entity,renderer);
        }catch(ReflectiveOperationException|LinkageError err){Logger.warn("[BetterBoat] original client renderer registration failed: "+err);}
    }
    private static byte[] exactHurtMarker(byte[] b,ClassReader r){
        try{
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("6879dbf28c9120e5ecd1441b520319209488dcc2cc57a6f7b975cfdd5811974b"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Lsn;I)Z"))for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.owner.equals("EntityBoatLog")&&call.name.equals("ai")&&call.desc.equals("()V")){
                                                                                    
                                                                              
                call.owner="net/minecraft/core/entity/Entity";call.name="markHurt";count++;
            }
            if(count!=1)return b;ClassWriter out=new ClassWriter(0);n.accept(out);return out.toByteArray();
        }catch(Exception err){Logger.warn("[BetterBoat] exact hurt marker rejected: "+err);return b;}
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);
        if(r.getClassName().equals("EntityBoatLog"))return exactHurtMarker(b,r);
        if(!r.getClassName().equals("mod_BetterBoat"))return b;
        try{
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("4bdb75624b73bc6c1e22c4b788a647186812bc112096c565d7b6da4bd9e38fd5"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){
                InsnList p=new InsnList();
                p.add(new LdcInsnNode(Type.getObjectType("EntityBoatLog")));p.add(new LdcInsnNode("LogBoat"));
                p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","getUniqueEntityId","()I",false));
                p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","RegisterEntityID","(Ljava/lang/Class;Ljava/lang/String;I)V",false));
                p.add(new LdcInsnNode(Type.getObjectType("EntityBoatLog")));
                p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBetterBoatCompat","registerRenderer","(Ljava/lang/Class;)V",false));
                m.instructions.insertBefore(i,p);count++;
            }
            if(count!=1)throw new IllegalStateException("constructor count "+count);
                                                                           
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.operand==244)v.operand=500;
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
            Logger.info("[BetterBoat] restored original renderer registration and persistent native entity");return w.toByteArray();
        }catch(Exception e){Logger.warn("[BetterBoat] exact patch rejected "+e);return b;}
    }
}
