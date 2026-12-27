package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlyPostRewrite implements Opcodes {
    private static final String WORLD="net/minecraft/core/world/World",MOB="net/minecraft/core/entity/Mob";
    private static final Map<String,String> LIMB=Map.of("limbYaw","walkAnimSpeed","limbSwing","walkAnimPos","prevLimbYaw","walkAnimSpeedO");
    static boolean mob(String name,Map<String,String> supers){
        for(int i=0;i<32&&name!=null;i++){
            if(name.equals(MOB)||name.equals("net/minecraft/core/entity/MobPathfinder")||name.startsWith("net/minecraft/core/entity/animal/Mob")||name.startsWith("net/minecraft/core/entity/monster/Mob")||name.equals("net/minecraft/core/entity/player/Player"))return true;
            name=supers.get(name);
        }return false;
    }
    static byte[] rewrite(byte[] raw,Map<String,String> supers){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);boolean changed=false;
        for(var m:cn.methods)for(var i:m.instructions.toArray()){
            if(i instanceof MethodInsnNode c&&c.owner.equals(WORLD)){
                if((c.name.equals("handleMaterialAcceleration")||c.name.equals("isMaterialInBB"))&&c.desc.startsWith("(Lorg/joml/primitives/AABBd;")){
                    c.desc=c.desc.replace("AABBd;","AABBdc;");changed=true;
                }
                if(c.name.equals("scheduleBlockUpdate")&&c.desc.equals("(IIIII)V")){
                    m.instructions.insertBefore(c,new InsnNode(I2L));c.desc="(IIIIJ)V";changed=true;
                }
            }
            if(i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("net/minecraft/core/block/Block")&&f.name.equals("blockMaterial")&&f.desc.equals("Lnet/minecraft/core/block/material/Material;")){
                m.instructions.set(f,new MethodInsnNode(INVOKEVIRTUAL,f.owner,"getMaterial","()"+f.desc,false));changed=true;
            }
            if(i instanceof FieldInsnNode f&&cn.name.startsWith("org/useless/dragonfly/model/entity/")&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/client/render/tessellator/TessellatorBase")&&f.name.equals("instance")){
                m.instructions.set(f,new MethodInsnNode(INVOKESTATIC,"net/minecraft/client/render/renderer/GLRenderer","getTessellator","()Lnet/minecraft/client/render/tessellator/TessellatorShader;",false));changed=true;
            }
            if(i instanceof FieldInsnNode f&&f.owner.equals(WORLD)&&f.name.equals("editingBlocks")&&f.desc.equals("Z")){
                f.name="noNeighborUpdate";changed=true;
            }
            if(i instanceof FieldInsnNode f&&f.desc.equals("F")&&LIMB.containsKey(f.name)&&mob(f.owner,supers)&&!(f.owner.equals(cn.name)&&cn.fields.stream().anyMatch(x->x.name.equals(f.name)))){
                f.owner=MOB;f.name=LIMB.get(f.name);changed=true;
            }
            if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/world/generate/feature/WorldFeatureFlowers")&&c.name.equals("<init>")&&c.desc.equals("(I)V")){
                m.instructions.insertBefore(c,new IntInsnNode(BIPUSH,64));m.instructions.insertBefore(c,new InsnNode(ICONST_0));c.desc="(IIZ)V";changed=true;
            }
        }
        final String vec="com/legacybridge/bridge/LegacyEarlyVec3",path="net/minecraft/core/world/pathfinder/Path",entity="net/minecraft/core/entity/Entity";
        String oldPos="(L"+entity+";)L"+vec+";",newPos="(L"+entity+";)Lorg/joml/Vector3dc;";
        if(path.equals(cn.superName)&&cn.methods.stream().anyMatch(m->m.name.equals("getPos")&&m.desc.equals(oldPos))&&cn.methods.stream().noneMatch(m->m.name.equals("getPos")&&m.desc.equals(newPos))){
            MethodNode n=new MethodNode(ACC_PUBLIC|ACC_SYNTHETIC,"getPos",newPos,null,null);
            n.instructions.add(new VarInsnNode(ALOAD,0));n.instructions.add(new VarInsnNode(ALOAD,1));n.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,"getPos",oldPos,false));
            n.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,vec,"nativeVector","()Lorg/joml/Vector3dc;",false));n.instructions.add(new InsnNode(ARETURN));cn.methods.add(n);changed=true;
        }
        for(var m:cn.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
            if(c.getOpcode()==INVOKESTATIC&&c.owner.equals("org/lwjgl/opengl/GL11")&&Set.of("glNewList","glEndList","glCallList","glGenLists","glDeleteLists","glPushMatrix","glPopMatrix","glTranslatef","glRotatef","glScalef","glColor4f","glEnable","glDisable","glBlendFunc","glFrontFace").contains(c.name)){c.owner="com/legacybridge/gl/LegacyGL11";changed=true;}
            if(cn.name.startsWith("org/useless/dragonfly/model/entity/")&&c.owner.equals("net/minecraft/client/render/tessellator/TessellatorGeneral")){
                String method=switch(c.name){case "startDrawingQuads"->c.desc.equals("()V")?"begin":null;case "setNormal"->c.desc.equals("(FFF)V")?"normal":null;case "addVertexWithUV"->c.desc.equals("(DDDDD)V")?"vertex":null;case "draw"->c.desc.equals("()V")?"draw":null;default->null;};
                if(method!=null){c.setOpcode(INVOKESTATIC);c.owner="com/legacybridge/client/LegacyEarlyDisplayListTess";c.name=method;c.desc="(Ljava/lang/Object;"+c.desc.substring(1);c.itf=false;changed=true;}
            }
            if(c.owner.equals("net/minecraft/core/block/Block")&&c.name.equals("canBlockStay")&&c.desc.equals("(Lnet/minecraft/core/world/World;III)Z")){c.setOpcode(INVOKESTATIC);c.owner="com/legacybridge/bridge/LegacyEarlyBlockApi";c.name="canStay";c.desc="(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/world/World;III)Z";c.itf=false;changed=true;}
            if(c.owner.equals("net/minecraft/client/GLAllocation")&&c.name.equals("generateDisplayLists")&&c.desc.equals("(I)I")&&c.getOpcode()==INVOKESTATIC){c.owner="com/legacybridge/gl/LegacyGL11";c.name="glGenLists";changed=true;}
            if(c.owner.equals("net/minecraft/core/util/helper/MathHelper")&&c.getOpcode()==INVOKESTATIC){
                if(c.name.equals("sqrt_double")&&c.desc.equals("(D)F")){c.name="sqrt";changed=true;}
                if(c.name.equals("floor_double")&&c.desc.equals("(D)I")){c.name="floor";changed=true;}
            }
            if(c.name.equals("getLookAngle")&&c.desc.equals("()L"+vec+";")){c.setOpcode(INVOKESTATIC);c.owner=vec;c.name="look";c.desc="(L"+entity+";)L"+vec+";";c.itf=false;changed=true;}
            if(c.owner.equals(path)&&c.name.equals("getPos")&&c.desc.equals(oldPos)){
                c.setOpcode(INVOKESTATIC);c.owner=vec;c.name="pathPos";c.desc="(L"+path+";L"+entity+";)L"+vec+";";c.itf=false;changed=true;
            }
        }
        if(!changed)return raw;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
    }
}
