package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                                   
final class LegacyHelmetHoverCompat {
    static byte[] remapOriginal(byte[] raw) {
        try {
            ClassReader r=new ClassReader(raw);
            String n=r.getClassName();
            if(!n.equals("Hoverboat")&&!n.equals("mod_HelmetOverlay"))return raw;
            String h=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw));
            ClassNode cn=new ClassNode();r.accept(cn,0);
            if(n.equals("Hoverboat")&&h.equals("fb41516e784374ca91feee3f5a23f1156b637157b2599767735b60e95f3ffbb1")){
                                                                          
                                                                              
                                                                       
                int count=0;
                for(MethodNode m:cn.methods)if(m.name.equals("<init>"))
                    for(AbstractInsnNode i:m.instructions)if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&t.desc.equals("mm")){
                        t.desc="net/minecraft/client/world/WorldClientMP";count++;
                    }
                if(count!=1)throw new IllegalStateException("Hoverboat remote guard count "+count);
            } else if(n.equals("mod_HelmetOverlay")&&h.equals("168eb0c590fffa24f699eb824f31a8327a2852c1dc1e8f9a1fece06fddfb3985")){
                                                                         
                                                                          
                                                                        
                int count=0;
                for(MethodNode m:cn.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                    m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=1;count++;
                }
                if(count!=1)throw new IllegalStateException("Helmet overlay original render hook count "+count);
                MethodNode marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$nativeHelmetHud","()Z",null,null);
                marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));marker.maxStack=1;cn.methods.add(marker);
            } else return raw;
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
        }catch(Exception e){throw new IllegalStateException("Legacy helmet/hoverboat source patch",e);}
    }
}
