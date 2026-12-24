package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.entity.EntityPainting;
import net.minecraft.core.enums.ArtType;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                        
                                                                         
                                                           
public final class LegacyEarlyUtilityCompat {
    private static final String FARM="7f24f1ff93ec2dffd2db29bc03a0b31f66eab76f16a3d09fbe4ec9a9ea2dbe29";
    private static final String PAINT="8c30f08d6ac52b02e18cb010378ea1c2e89e922f58c5f7bfdb5f7d1bf990d32f";
    private LegacyEarlyUtilityCompat(){}
    public static void setPaintingArt(EntityPainting p,Enum<?> old) {
        if(p==null||old==null)return;
        ArtType art=ArtType.map.get(old.name());if(art!=null){p.art=art;p.setDirection(p.direction);}
    }
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);String n=r.getClassName();
        if(!n.equals("mod_AutoFarmer")&&!n.equals("EntityEditablePainting"))return b;
        try {
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            ClassNode c=new ClassNode();r.accept(c,0);int changes=0;
            if(n.equals("EntityEditablePainting")&&PAINT.equals(hash)){
                for(MethodNode m:c.methods)for(AbstractInsnNode insn:m.instructions.toArray()){
                    if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.name.equals("e")&&f.desc.equals("Liq;")&&(f.owner.equals(n)||f.owner.equals("qv"))){
                        m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyEarlyUtilityCompat","setPaintingArt","(Lnet/minecraft/core/entity/EntityPainting;Ljava/lang/Enum;)V",false));changes++;
                    }
                }
            }else if(n.equals("mod_AutoFarmer")&&FARM.equals(hash)){
                                                                                  
                                                                                 
                for(MethodNode m:c.methods){
                    if(m.name.equals("<init>"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("java/lang/Thread")&&call.name.equals("start")&&call.desc.equals("()V")){m.instructions.set(call,new InsnNode(Opcodes.POP));changes++;}
                    if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                        InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new FieldInsnNode(Opcodes.PUTSTATIC,n,"mc","Lnet/minecraft/client/Minecraft;"));
                        p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new FieldInsnNode(Opcodes.GETFIELD,"net/minecraft/client/Minecraft","f","Lfd;"));p.add(new FieldInsnNode(Opcodes.PUTSTATIC,n,"worldRef","Lfd;"));
                        p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new FieldInsnNode(Opcodes.GETFIELD,"net/minecraft/client/Minecraft","h","Ldc;"));p.add(new FieldInsnNode(Opcodes.PUTSTATIC,n,"theplayer","Lgs;"));m.instructions.insert(p);changes++;
                    }
                    if(m.name.equals("OSDHook"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.name.equals("aN")&&f.desc.equals("D")){
                        InsnList p=new InsnList();p.add(new LdcInsnNode(1.62));p.add(new InsnNode(Opcodes.DADD));m.instructions.insert(f,p);changes++;
                    }
                }
            }
            if(changes==0)return b;
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Logger.info("[utility] exact source correction "+n+" edits="+changes);return w.toByteArray();
        }catch(Exception e){Logger.warn("[utility] source correction rejected: "+e);return b;}
    }
}
