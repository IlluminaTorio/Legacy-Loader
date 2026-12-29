package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyStationGrassTransform {
    private static final String ORIGINAL="net/modificationstation/stationapi/api/template/block/TemplateGrassBlock";
    private static final String BLOCK="net/minecraft/src/Block", GRASS="net/minecraft/src/LegacyStationGrassBlock";
    private LegacyStationGrassTransform(){}
    public static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;
        var n=new ClassNode();r.accept(n,0);if(!BLOCK.equals(n.superName))throw new IllegalStateException("Unsupported original Station grass superclass "+n.superName);n.superName=GRASS;int constructors=0;
        for(var m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("(I)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESPECIAL&&c.owner.equals(BLOCK)&&c.name.equals("<init>")&&c.desc.equals("(I)V")){c.owner=GRASS;constructors++;}
        if(constructors!=1)throw new IllegalStateException("Unreviewed source grass constructors: "+constructors);
        var w=new ClassWriter(0);n.accept(w);return w.toByteArray();
    }
}
