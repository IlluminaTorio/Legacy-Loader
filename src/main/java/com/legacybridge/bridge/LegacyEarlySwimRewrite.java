package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
final class LegacyEarlySwimRewrite implements Opcodes {
    private static final String P="net/minecraft/core/entity/player/Player",API="com/legacybridge/bridge/LegacyEarlySwim";
    private static final String ROOT="baguchan/better_with_aquatic/";
    static byte[] rewrite(byte[] raw){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(!cn.name.equals(ROOT+"BetterWithAquatic"))return raw;



        for(var m:cn.methods)if(m.name.equals("onInitialize")&&m.desc.equals("()V")){
            List<AbstractInsnNode> code=new ArrayList<>();for(var i:m.instructions)if(i.getOpcode()>=0)code.add(i);
            if(code.size()==5&&code.get(0) instanceof LdcInsnNode l&&Type.getObjectType(ROOT+"packet/SwimPacket").equals(l.cst)
                    &&code.get(1).getOpcode()==ICONST_1&&code.get(2).getOpcode()==ICONST_0
                    &&code.get(3) instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals("turniplabs/halplibe/helper/NetworkHelper")
                    &&c.name.equals("register")&&c.desc.equals("(Ljava/lang/Class;ZZ)V")&&code.get(4).getOpcode()==RETURN){
                for(int i=0;i<4;i++)m.instructions.remove(code.get(i));
                ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
            }
        }
        return raw;
    }
    static byte[] pose(byte[] raw){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(!cn.name.equals(ROOT+"mixin/client/ModelPlayerMixin")||!cn.interfaces.contains(ROOT+"api/ISwimModel"))return null;
        String old=cn.name,rename=ROOT+"client/LegacyBridgeSwimPose";
        cn.visibleAnnotations=null;cn.invisibleAnnotations=null;
        Map<String,String> parts=Map.of("bipedLeftArm","armLeft","bipedRightArm","armRight","bipedLeftLeg","legLeft","bipedRightLeg","legRight","bipedBody","body");
        for(var f:cn.fields){f.visibleAnnotations=null;f.invisibleAnnotations=null;}
        for(var m:cn.methods){
            m.visibleAnnotations=null;m.invisibleAnnotations=null;
            for(var i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.owner.equals(old)&&parts.containsKey(f.name))f.name=parts.get(f.name);
                if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/client/render/model/ModelPlayer")&&c.name.equals("func_178685_a")&&c.desc.equals("(Lnet/minecraft/client/render/model/Cube;Lnet/minecraft/client/render/model/Cube;)V")){


                    m.instructions.set(c,new InsnNode(POP2));
                }
            }
        }
        ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(new org.objectweb.asm.commons.ClassRemapper(w,new org.objectweb.asm.commons.SimpleRemapper(Map.of(old,rename))));return w.toByteArray();
    }
    static byte[] config(byte[] raw){
        var json=com.google.gson.JsonParser.parseString(new String(raw,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        var omit=Set.of("EntityPlayerMixin","client.PlayerInputMixin","client.ModelPlayerMixin","client.PlayerRendererMixin","NetHandlerMixin","NetServerHandlerMixin","client.EntityClientPlayerMPMixin");
        for(String k:List.of("mixins","client"))if(json.has(k)){
            var out=new com.google.gson.JsonArray();for(var v:json.getAsJsonArray(k))if(!omit.contains(v.getAsString()))out.add(v);
            json.add(k,out);
        }
        return json.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }
}
