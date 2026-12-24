package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                                        
                                                                                
public final class LegacyMakaqueItemIds {
    private LegacyMakaqueItemIds() {}
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);
        if(r.getClassName().equals("mod_burningMc"))return sealife(b,r);
        if(!r.getClassName().equals("mod_MakaqueMods"))return b;
        try {
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("f1e1ca3090a5033e4a6ac318c9e40ca79ecfe57eec0e066e164ff0bd2c82feeb"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);
            ArrayList<IntInsnNode> sites=new ArrayList<>();
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray()) {
                if(!(i instanceof IntInsnNode v)||v.operand<110||v.operand>131)continue;
                AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
                if(d==null||d.getOpcode()!=Opcodes.DUP)continue;
                AbstractInsnNode a=d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
                if(a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&java.util.Set.of("gm","ItemRunning","ItemSwordCreeperBane","ItemBowBetter","HammerOfThor").contains(t.desc))sites.add(v);
            }
            if(sites.size()!=18){Logger.warn("[Makaque] unexpected constructor count "+sites.size());return b;}
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(IntInsnNode v:sites)m.instructions.set(v,new IntInsnNode(Opcodes.SIPUSH,v.operand+256));
            ClassWriter w=new ClassWriter(0);n.accept(w);
            Logger.info("[Makaque] restored 18 original shifted item IDs");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Makaque] exact ID patch rejected "+e);return b;}
    }
                                                                   
                                             
    private static byte[] sealife(byte[] b,ClassReader r){
        try{
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("149227697f39a6b0620d05a1cc7b3a2b4a373137fdbbd42bdd51650112a479aa"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);ArrayList<IntInsnNode> sites=new ArrayList<>();
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof IntInsnNode v)||!java.util.Set.of(311,312,314,315,316,317,319).contains(v.operand))continue;
                AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
                AbstractInsnNode a=d==null?null:d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
                if(d!=null&&d.getOpcode()==Opcodes.DUP&&a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&java.util.Set.of("gm","yw","ItemJar","ItemJellyjar").contains(t.desc))sites.add(v);
            }
            if(sites.size()!=7){Logger.warn("[Sealife] unexpected raw constructor count "+sites.size());return b;}
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(IntInsnNode v:sites)m.instructions.set(v,new IntInsnNode(Opcodes.SIPUSH,v.operand+256));
            ClassWriter w=new ClassWriter(0);n.accept(w);
            Logger.info("[Sealife] seven original shifted item IDs restored");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Sealife] exact ID patch rejected "+e);return b;}
    }
}
