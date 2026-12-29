package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlyPostRewrite implements Opcodes {
    private static final String WORLD="net/minecraft/core/world/World",MOB="net/minecraft/core/entity/Mob";
    private static final Map<String,String> LIMB=Map.of("limbYaw","walkAnimSpeed","limbSwing","walkAnimPos","prevLimbYaw","walkAnimSpeedO");
    static boolean mob(String name,Map<String,String> supers){
        for(int i=0;i<32&&name!=null;i++){
            if(name.equals(MOB)||name.equals("net/minecraft/core/entity/EntityLiving")||name.equals("net/minecraft/core/entity/EntityPathfinder")||name.equals("net/minecraft/core/entity/MobPathfinder")||name.startsWith("net/minecraft/core/entity/animal/Mob")||name.startsWith("net/minecraft/core/entity/animal/Entity")||name.startsWith("net/minecraft/core/entity/monster/Mob")||name.startsWith("net/minecraft/core/entity/monster/Entity")||name.equals("net/minecraft/core/entity/player/Player"))return true;
            name=supers.get(name);
        }return false;
    }
    private static final String PATHFINDER="net/minecraft/core/entity/MobPathfinder";
    private static final Set<String> PATHFINDER_BASES=Set.of(PATHFINDER,"net/minecraft/core/entity/EntityPathfinder",
        "net/minecraft/core/entity/animal/MobWaterAnimal","net/minecraft/core/entity/animal/EntityWaterAnimal",
        "net/minecraft/core/entity/animal/MobAnimal","net/minecraft/core/entity/animal/EntityAnimal",
        "net/minecraft/core/entity/monster/MobMonster","net/minecraft/core/entity/monster/EntityMonster",
        "net/minecraft/core/entity/monster/MobZombie","net/minecraft/core/entity/monster/EntityZombie",
        "net/minecraft/core/entity/monster/MobSkeleton","net/minecraft/core/entity/monster/EntitySkeleton");
    private static boolean pathfinder(String name,Map<String,String> supers){
        for(int i=0;i<32&&name!=null;i++){if(PATHFINDER_BASES.contains(name))return true;name=supers.get(name);}return false;
    }
    private static boolean entityItem(String name,Map<String,String> supers){
        for(int i=0;i<32&&name!=null;i++){if(name.equals("net/minecraft/core/entity/EntityItem"))return true;name=supers.get(name);}return false;
    }
    static byte[] rewrite(byte[] raw,Map<String,String> supers){return rewrite(raw,supers,Set.of());}
    private static boolean authoredField(String owner,String name,String desc,Map<String,String> supers,Set<String> fields,ClassNode cn){
        for(int i=0;i<32&&owner!=null;i++){
            if(fields.contains(owner+"\t"+name+"\t"+desc)||(owner.equals(cn.name)&&cn.fields.stream().anyMatch(x->x.name.equals(name)&&x.desc.equals(desc))))return true;
            owner=supers.get(owner);
        }return false;
    }
    static byte[] rewrite(byte[] raw,Map<String,String> supers,Set<String> ownFields){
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


            if(i instanceof FieldInsnNode f&&(f.getOpcode()==GETFIELD||f.getOpcode()==PUTFIELD)&&f.name.equals("delayBeforeCanPickup")&&f.desc.equals("I")&&entityItem(f.owner,supers)&&!authoredField(f.owner,f.name,f.desc,supers,ownFields,cn)){
                f.owner="net/minecraft/core/entity/EntityItem";f.name="pickupDelay";changed=true;
            }


            if(i instanceof FieldInsnNode f&&(f.getOpcode()==GETFIELD||f.getOpcode()==PUTFIELD)&&f.name.equals("entityToAttack")&&f.desc.equals("Lnet/minecraft/core/entity/Entity;")&&pathfinder(f.owner,supers)&&!authoredField(f.owner,f.name,f.desc,supers,ownFields,cn)){
                f.owner=PATHFINDER;f.name="target";changed=true;
            }
            if(i instanceof FieldInsnNode f&&f.desc.equals("F")&&LIMB.containsKey(f.name)&&mob(f.owner,supers)&&!(f.owner.equals(cn.name)&&cn.fields.stream().anyMatch(x->x.name.equals(f.name)))){
                f.owner=MOB;f.name=LIMB.get(f.name);changed=true;
            }
            if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/world/generate/feature/WorldFeatureFlowers")&&c.name.equals("<init>")&&c.desc.equals("(I)V")){
                m.instructions.insertBefore(c,new IntInsnNode(BIPUSH,64));m.instructions.insertBefore(c,new InsnNode(ICONST_0));c.desc="(IIZ)V";changed=true;
            }
        }

        for(var m:cn.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/client/render/model/Cube")&&c.name.equals("addBox")&&Set.of("(FFFIII)V","(FFFIIIF)V","(FFFIIIFZ)V").contains(c.desc)){c.name="addBoxEarly";changed=true;}


        if(mob(cn.superName,supers)&&cn.methods.stream().noneMatch(m->m.name.equals("canSpawnHere")&&m.desc.equals("()Z"))){
            for(var m:cn.methods)if(m.name.equals("getCanSpawnHere")&&m.desc.equals("()Z")&&(m.access&(ACC_PRIVATE|ACC_STATIC))==0){m.name="canSpawnHere";changed=true;}
        }
        for(var m:cn.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.name.equals("getCanSpawnHere")&&c.desc.equals("()Z")&&mob(c.owner,supers)){c.name="canSpawnHere";changed=true;}


        if(mob(cn.superName,supers)&&cn.methods.stream().noneMatch(m->m.name.equals("dropDeathItems")&&m.desc.equals("()V"))) {
            for(var m:cn.methods)if(m.name.equals("dropFewItems")&&m.desc.equals("()V")&&(m.access&(ACC_STATIC|ACC_PRIVATE))==0){m.name="dropDeathItems";changed=true;}
        }
        for(var m:cn.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()!=INVOKESTATIC&&mob(c.owner,supers)){
            if(c.name.equals("dropFewItems")&&c.desc.equals("()V")){c.name="dropDeathItems";changed=true;}
            if(c.name.equals("spawnAtLocation")&&c.desc.equals("(Lnet/minecraft/core/item/ItemStack;F)Lnet/minecraft/core/entity/EntityItem;")){c.name="dropItem";changed=true;}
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
        if(cn.name.equals("baguchan/better_with_aquatic/entity/EntityAnglerFish"))changed|=adaptAngler(cn);
        if(cn.name.equals("baguchan/better_with_aquatic/BetterWithAquatic"))changed|=fixAnglerFactory(cn);
        if(!changed)return raw;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
    }



    private static boolean fixAnglerFactory(ClassNode cn){
        final String prefix="baguchan/better_with_aquatic/entity/render/",fish=prefix+"FishModel",angler=prefix+"AnglerFishModel",renderer=prefix+"RenderAnglerFish";
        for(var m:cn.methods)if(m.name.equals("lambda$beforeGameStart$1")&&m.desc.equals("()Lnet/minecraft/client/render/entity/EntityRenderer;")){
            var code=new ArrayList<AbstractInsnNode>();for(var n:m.instructions)if(n.getOpcode()>=0)code.add(n);
            if(code.size()==8&&code.get(0) instanceof TypeInsnNode r&&r.getOpcode()==NEW&&r.desc.equals(renderer)&&code.get(1).getOpcode()==DUP&&
                code.get(2) instanceof TypeInsnNode f&&f.getOpcode()==NEW&&f.desc.equals(fish)&&code.get(3).getOpcode()==DUP&&
                code.get(4) instanceof MethodInsnNode c&&c.getOpcode()==INVOKESPECIAL&&c.owner.equals(fish)&&c.name.equals("<init>")&&c.desc.equals("()V")&&
                code.get(5) instanceof LdcInsnNode num&&Float.valueOf(.4F).equals(num.cst)&&code.get(6) instanceof MethodInsnNode rc&&rc.getOpcode()==INVOKESPECIAL&&rc.owner.equals(renderer)&&rc.name.equals("<init>")&&rc.desc.equals("(Lnet/minecraft/client/render/model/ModelBase;F)V")&&code.get(7).getOpcode()==ARETURN){
                f.desc=angler;c.owner=angler;return true;
            }
        }return false;
    }
    private static boolean adaptAngler(ClassNode cn){
        final String API="com/legacybridge/bridge/LegacyEarlyAquaticBehavior",E="Lnet/minecraft/core/entity/Entity;",P="L"+PATHFINDER+";";
        if(cn.methods.stream().noneMatch(m->m.name.equals("findPlayerToAttack")&&m.desc.equals("()"+E))||cn.methods.stream().noneMatch(m->m.name.equals("attackEntity")&&m.desc.equals("("+E+"F)V")))return false;
        for(var m:cn.methods){
            if(m.name.equals("findPlayerToAttack"))for(var i:m.instructions.toArray())if(i.getOpcode()==ARETURN){var in=new InsnList();in.add(new VarInsnNode(ALOAD,0));in.add(new MethodInsnNode(INVOKESTATIC,API,"filterTarget","("+E+P+")"+E,false));m.instructions.insertBefore(i,in);}
            if(m.name.equals("hurt"))for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==PUTFIELD&&f.name.equals("target")&&f.owner.equals(PATHFINDER)){var in=new InsnList();in.add(new VarInsnNode(ALOAD,0));in.add(new MethodInsnNode(INVOKESTATIC,API,"filterTarget","("+E+P+")"+E,false));m.instructions.insertBefore(i,in);}
            if(m.name.equals("attackEntity")&&m.desc.equals("("+E+"F)V")){LabelNode ok=new LabelNode();InsnList in=new InsnList();in.add(new VarInsnNode(ALOAD,0));in.add(new VarInsnNode(ALOAD,1));in.add(new MethodInsnNode(INVOKESTATIC,API,"validTarget","("+P+E+")Z",false));in.add(new JumpInsnNode(IFNE,ok));in.add(new InsnNode(RETURN));in.add(ok);in.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(in);}
            if(m.name.equals("canSpawnHere")&&m.desc.equals("()Z")){LabelNode ok=new LabelNode();InsnList in=new InsnList();in.add(new VarInsnNode(ALOAD,0));in.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,"isInWater","()Z",false));in.add(new JumpInsnNode(IFNE,ok));in.add(new InsnNode(ICONST_0));in.add(new InsnNode(IRETURN));in.add(ok);in.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(in);}
        }
        if(cn.methods.stream().noneMatch(m->m.name.equals("updateAI")&&m.desc.equals("()V"))){
            MethodNode n=new MethodNode(ACC_PROTECTED,"updateAI","()V",null,null);InsnList in=n.instructions;LabelNode dry=new LabelNode(),done=new LabelNode();
            in.add(new VarInsnNode(ALOAD,0));in.add(new MethodInsnNode(INVOKESTATIC,API,"beforeAI","("+P+")Z",false));in.add(new JumpInsnNode(IFEQ,dry));
            in.add(new VarInsnNode(ALOAD,0));in.add(new MethodInsnNode(INVOKESPECIAL,cn.superName,"updateAI","()V",false));
            in.add(new VarInsnNode(ALOAD,0));in.add(new VarInsnNode(ALOAD,0));in.add(new FieldInsnNode(GETFIELD,MOB,"moveStrafing","F"));in.add(new VarInsnNode(ALOAD,0));in.add(new FieldInsnNode(GETFIELD,MOB,"moveForward","F"));in.add(new MethodInsnNode(INVOKESTATIC,API,"allowMotion","("+P+"FF)Z",false));in.add(new JumpInsnNode(IFNE,done));
            in.add(dry);in.add(new FrameNode(F_SAME,0,null,0,null));for(String f:List.of("moveForward","moveStrafing")){in.add(new VarInsnNode(ALOAD,0));in.add(new InsnNode(FCONST_0));in.add(new FieldInsnNode(PUTFIELD,MOB,f,"F"));}in.add(new VarInsnNode(ALOAD,0));in.add(new InsnNode(ICONST_0));in.add(new FieldInsnNode(PUTFIELD,MOB,"isJumping","Z"));
            in.add(done);in.add(new FrameNode(F_SAME,0,null,0,null));in.add(new InsnNode(RETURN));cn.methods.add(n);
        }
        return true;
    }
}
