package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                  
                                                                           
public final class LegacyBaconItemIds {
    private LegacyBaconItemIds() {}
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);
        if(!r.getClassName().equals("mod_BaconSandwichPack"))return b;
        try {
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("7c9e335ac0ab400bdc3662cc0ddb3c0d42c4257727c2ea5098e3cfaf82aca39c"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);
            ArrayList<IntInsnNode> sites=new ArrayList<>();
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray()) {
                if(!(i instanceof IntInsnNode v)||v.getOpcode()!=Opcodes.SIPUSH||v.operand<340||v.operand>357)continue;
                AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
                if(d==null||d.getOpcode()!=Opcodes.DUP)continue;
                AbstractInsnNode a=d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
                if(a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&java.util.Set.of("ItemKnife","ItemSlice","ItemSandwich","yw").contains(t.desc))sites.add(v);
            }
            if(sites.size()!=18){Logger.warn("[Bacon] unexpected constructor count "+sites.size());return b;}
            for(IntInsnNode v:sites)v.operand+=256;
            ClassWriter w=new ClassWriter(0);n.accept(w);
            Logger.info("[Bacon] restored 18 original shifted item IDs");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Bacon] exact ID patch rejected "+e);return b;}
    }
}
