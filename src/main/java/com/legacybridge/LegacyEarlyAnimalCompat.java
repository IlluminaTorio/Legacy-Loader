package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                         
                                                                           
                                                                            
                                                                          
                                                                           
public final class LegacyEarlyAnimalCompat {
    private LegacyEarlyAnimalCompat(){}
    private static final String FISH="b3cb568fbed32edda64adda9f15d04e3aaf79a9c9b9fa88a9da16851ffb4b3f5";
    private static final String AVP="6a8054224eceb82c01ed3252ecd8a8492a59f15e188b88c1e898a3dccae6c5a8";
    public static byte[] remapOriginal(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);String name=reader.getClassName();
        if(!name.equals("mod_Fish")&&!name.equals("mod_arrowAcid"))return bytes;
        try{
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            ClassNode n=new ClassNode();reader.accept(n,0);boolean changed=false;
            if(name.equals("mod_Fish")&&FISH.equals(hash)){
                for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions.toArray()){
                    if(i instanceof LdcInsnNode ldc&&Type.getObjectType("lx").equals(ldc.cst)&&i.getNext() instanceof LdcInsnNode next&&"Fish".equals(next.cst)){
                        ldc.cst=Type.getObjectType("EntityFishMob");changed=true;
                    }
                }
                if(changed)Logger.info("[Animals+] exact source Fish registration uses EntityFishMob, not vanilla fishing hook");
            }else if(name.equals("mod_arrowAcid")&&AVP.equals(hash)){
                for(MethodNode m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){
                    InsnList p=new InsnList();
                    p.add(new TypeInsnNode(Opcodes.NEW,"iz"));p.add(new InsnNode(Opcodes.DUP));p.add(new FieldInsnNode(Opcodes.GETSTATIC,"mod_arrowAcid","arrowAcid","Lgm;"));p.add(new InsnNode(Opcodes.ICONST_4));p.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"iz","<init>","(Lgm;I)V",false));
                    p.add(new IntInsnNode(Opcodes.BIPUSH,6));p.add(new TypeInsnNode(Opcodes.ANEWARRAY,"java/lang/Object"));
                                                                                            
                    for(int k=0;k<6;k++){
                        p.add(new InsnNode(Opcodes.DUP));p.add(new InsnNode(Opcodes.ICONST_0+k));
                        if(k==0||k==1)p.add(new LdcInsnNode(k==0?"#":"X"));
                        else if(k==2||k==4){p.add(new IntInsnNode(Opcodes.BIPUSH,k==2?'#':'X'));p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Character","valueOf","(C)Ljava/lang/Character;",false));}
                        else p.add(new FieldInsnNode(Opcodes.GETSTATIC,k==3?"mod_acidAlien":"gm",k==3?"acidAlien":"j","Lgm;"));
                        p.add(new InsnNode(Opcodes.AASTORE));
                    }
                    p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","AddRecipe","(Liz;[Ljava/lang/Object;)V",false));
                    m.instructions.insertBefore(i,p);changed=true;
                }
                if(changed)Logger.info("[AVP] transferred exact original hk acid-arrow recipe to ModLoader entrypoint");
            }
            if(!changed)return bytes;
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);return writer.toByteArray();
        }catch(Exception e){Logger.warn("[legacy animal compat] exact source patch rejected: "+e);return bytes;}
    }
}
