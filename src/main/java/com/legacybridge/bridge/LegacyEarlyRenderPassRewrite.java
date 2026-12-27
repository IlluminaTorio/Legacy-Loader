package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlyRenderPassRewrite implements Opcodes {
    private static final String API="com/legacybridge/bridge/LegacyBTA73Bridge$ClientRendering";
    static byte[] rewrite(byte[] bytes){
        ClassNode cn=new ClassNode();new ClassReader(bytes).accept(cn,0);boolean changed=false;
        if(!cn.superName.equals("net/minecraft/client/render/entity/MobRenderer"))return bytes;
        boolean pass=cn.methods.stream().anyMatch(m->m.name.equals("shouldRenderPass")&&m.desc.equals("(Lnet/minecraft/core/entity/Mob;IF)Z"));
        if(!pass)return bytes;
        for(var m:cn.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
            if(c.owner.equals(cn.name)&&c.name.equals("setRenderPassModel")&&c.desc.equals("(Lnet/minecraft/client/render/model/ModelBase;)V")){
                c.setOpcode(INVOKESTATIC);c.owner=API;c.name="bindPassModel";c.desc="(Ljava/lang/Object;Lnet/minecraft/client/render/model/ModelBase;)V";c.itf=false;changed=true;
            }
            if(c.owner.equals(cn.name)&&c.name.equals("loadTexture")&&c.desc.equals("(Ljava/lang/String;)V")){
                c.setOpcode(INVOKESTATIC);c.owner=API;c.name="passTexture";c.desc="(Ljava/lang/Object;Ljava/lang/String;)V";c.itf=false;
            }
        }
        if(!changed)return bytes;
        String d="(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;F)V";
        if(cn.methods.stream().noneMatch(m->m.name.equals("renderAdditional")&&m.desc.equals(d))){
            MethodNode n=new MethodNode(ACC_PUBLIC,"renderAdditional",d,null,null);
            n.instructions.add(new VarInsnNode(ALOAD,0));n.instructions.add(new VarInsnNode(ALOAD,2));n.instructions.add(new VarInsnNode(FLOAD,3));
            n.instructions.add(new MethodInsnNode(INVOKESTATIC,API,"renderPass","(Ljava/lang/Object;Lnet/minecraft/core/entity/Mob;F)V",false));n.instructions.add(new InsnNode(RETURN));cn.methods.add(n);
        }
        ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
    }
}
