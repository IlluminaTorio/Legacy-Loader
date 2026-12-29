package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyStationCakeTemplateTransform {
    private static final String ORIGINAL="net/modificationstation/stationapi/api/template/block/TemplateCakeBlock",OLD="net/minecraft/src/Block",CAKE="net/minecraft/src/BlockCake";
    private LegacyStationCakeTemplateTransform(){}
    public static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;
        var node=new ClassNode();r.accept(node,0);if(!OLD.equals(node.superName))return raw;
        int found=0;for(var m:node.methods)if(m.name.equals("<init>"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESPECIAL&&c.owner.equals(OLD)&&c.name.equals("<init>")&&c.desc.equals("(II)V")){c.owner=CAKE;found++;}
        if(found!=1)throw new IllegalStateException("Expected exactly one original StationAPI cake constructor, got "+found);
        node.superName=CAKE;var writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
