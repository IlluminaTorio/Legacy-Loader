package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyStationChestTransform {
    private static final String ORIGINAL="net/modificationstation/stationapi/api/template/block/TemplateChestBlock";
    private static final String BLOCK="net/minecraft/src/Block", CHEST="net/minecraft/src/LegacyStationChestBlock";
    private LegacyStationChestTransform(){}
    public static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;
        var n=new ClassNode();r.accept(n,0);if(!BLOCK.equals(n.superName))throw new IllegalStateException("Unsupported original Station chest superclass "+n.superName);



        int constructors=0,identifier=0;
        for(var m:n.methods)if(m.name.equals("<init>")){
            if(m.desc.equals("(Lnet/modificationstation/stationapi/api/util/Identifier;)V")){identifier++;continue;}
            if(!m.desc.equals("(I)V"))throw new IllegalStateException("Unreviewed source chest constructor "+m.desc);
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESPECIAL&&c.owner.equals(BLOCK)&&c.name.equals("<init>")&&c.desc.equals("(I)V")){c.owner=CHEST;constructors++;}
        }
        if(constructors!=1||identifier!=1)throw new IllegalStateException("Unreviewed source chest constructors "+constructors+"/"+identifier);
        n.superName=CHEST;
        var w=new ClassWriter(0);n.accept(w);return w.toByteArray();
    }
}
