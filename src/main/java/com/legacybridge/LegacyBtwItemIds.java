package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.ArrayList;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                           
                                                                             
public final class LegacyBtwItemIds {
    private static final Map<String,Integer> COUNTS=Map.of(
        "1464cbcee1115b3e6dc356f587199085761c3fe30b94845f21089c302a813e3c",24,
        "dcb0700d2a27113a4800f10dc4f0ac852ea36fa345b7b7e6b865584eab00d056",28,
        "74b2e2d8a915374b3840100248665fc4b22b5afea2a573cca3da14d3628b47b5",28,
        "f0d8fe5391810bc772aed976a1bd535adb14752710b01c78ba49508a2c848bf9",28,
        "8b1f9a8d8665addbb3d38a09c639a1d690e6fd89edf00c154d09be8c797e3e3c",34,
        "2af8fee05a52a11f2faed40f0f9592efc95eb5103fc5ba69669f860a314dbae1",46,
        "cf3bd8fb8bc005d8b8e7ea26bd03f89040144725f93da68308b1280422f0e0e4",24);
    private LegacyBtwItemIds(){}
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_FCBetterThanWolves"))return b;
        try{
            Integer expected=COUNTS.get(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)));if(expected==null)return b;
            ClassNode n=new ClassNode();r.accept(n,0);ArrayList<FieldInsnNode> sites=new ArrayList<>();
            for(MethodNode m:n.methods)for(AbstractInsnNode insn:m.instructions.toArray()){
                if(!(insn instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals(n.name)||!f.desc.equals("I")||!f.name.endsWith("ID"))continue;
                AbstractInsnNodedup: {
                    var dup=prior(f);if(dup==null||dup.getOpcode()!=Opcodes.DUP)break AbstractInsnNodedup;
                    var alloc=prior(dup);if(!(alloc instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW)break AbstractInsnNodedup;
                    if(!(t.desc.startsWith("FCItem")||t.desc.equals("gm")||t.desc.equals("yw")||t.desc.equals("rk")||t.desc.equals("lv")))break AbstractInsnNodedup;
                    sites.add(f);
                }
            }
            if(sites.size()!=expected){Logger.warn("[BTW] exact item constructor source count mismatch "+sites.size()+" / "+expected);return b;}
            for(MethodNode m:n.methods)for(AbstractInsnNode insn:m.instructions.toArray())if(sites.contains(insn)){
                InsnList p=new InsnList();p.add(new IntInsnNode(Opcodes.SIPUSH,256));p.add(new InsnNode(Opcodes.IADD));m.instructions.insert(insn,p);
            }
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[BTW] restored "+sites.size()+" exact original shifted item IDs separate from blocks");return w.toByteArray();
        }catch(Exception e){Logger.warn("[BTW] exact ID patch rejected: "+e);return b;}
    }
}
