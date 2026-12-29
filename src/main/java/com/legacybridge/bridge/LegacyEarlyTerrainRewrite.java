package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlyTerrainRewrite implements Opcodes {
    private static final String FEATURE="net/minecraft/core/world/generate/feature/WorldFeature", INT=FEATURE+"Interface", API="com/legacybridge/bridge/LegacyEarlyTerrain";
    static byte[] rewrite(byte[] raw){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);boolean changed=false;
        for(var m:cn.methods){
            if((FEATURE.equals(cn.superName)||"net/minecraft/core/world/generate/feature/tree/WorldFeatureTree".equals(cn.superName))&&m.name.equals("generate")&&m.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z")){m.name="place";changed=true;}




            if(!cn.name.startsWith("useless/terrainapi/"))for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals(FEATURE)&&c.name.equals("generate")&&c.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z")){
                c.setOpcode(INVOKESTATIC);c.owner=API;c.name="place";c.desc="(L"+INT+";"+c.desc.substring(1);c.itf=false;changed=true;
            }
            int sites=0;
            for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals("useless/terrainapi/generation/overworld/OverworldRandomFeatures")&&c.name.equals("addFeature")&&c.desc.equals("(L"+FEATURE+";IFI[Lnet/minecraft/core/world/biome/Biome;)V"))sites++;
            if(sites>0){
                int fields=0;for(var i:m.instructions)if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.name.equals("randomFeatures")&&f.owner.equals("useless/terrainapi/generation/overworld/api/ChunkDecoratorOverworldAPI"))fields++;
                if(fields==sites)for(var i:m.instructions.toArray()){
                    if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.name.equals("randomFeatures")&&f.owner.equals("useless/terrainapi/generation/overworld/api/ChunkDecoratorOverworldAPI"))m.instructions.set(f,new InsnNode(ACONST_NULL));
                    if(i instanceof MethodInsnNode c&&c.owner.equals("useless/terrainapi/generation/overworld/OverworldRandomFeatures")&&c.name.equals("addFeature")&&c.desc.equals("(L"+FEATURE+";IFI[Lnet/minecraft/core/world/biome/Biome;)V")){
                        c.setOpcode(INVOKESTATIC);c.owner=API;c.name="register";c.desc="(Ljava/lang/Object;L"+INT+";IFI[Lnet/minecraft/core/world/biome/Biome;)V";c.itf=false;
                    }
                    changed=true;
                }
            }
            for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==INSTANCEOF&&java.util.Set.of("net/minecraft/core/block/BlockLeavesBase","net/minecraft/core/block/BlockFluid","net/minecraft/core/block/BlockDoor").contains(t.desc)){
                String helper=t.desc.endsWith("BlockFluid")?"isFluid":t.desc.endsWith("BlockDoor")?"isDoor":"isLeaves";m.instructions.set(t,new MethodInsnNode(INVOKESTATIC,API,helper,"(Lnet/minecraft/core/block/Block;)Z",false));changed=true;
            }
        }


        boolean terrainLibrary=cn.name.startsWith("useless/terrainapi/")&&!FEATURE.equals(cn.superName);
        if(terrainLibrary){
            for(var m:cn.methods)for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals(FEATURE)){
                if(c.name.equals("generate")&&c.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z")){
                    c.setOpcode(INVOKESTATIC);c.owner=API;c.name="place";c.desc="(L"+INT+";"+c.desc.substring(1);c.itf=false;
                }else if(c.name.equals("func_517_a")&&c.desc.equals("(DDD)V")){
                    c.setOpcode(INVOKESTATIC);c.owner=API;c.name="scale";c.desc="(L"+INT+";DDD)V";c.itf=false;
                }
            }
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cn.accept(new org.objectweb.asm.commons.ClassRemapper(w,new org.objectweb.asm.commons.SimpleRemapper(java.util.Map.of(FEATURE,INT,"net/minecraft/core/world/generate/feature/WorldFeatureNetherLava","net/minecraft/core/world/generate/feature/WorldFeatureNetherSpring"))));return w.toByteArray();
        }
        if(!changed)return raw;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
    }
}
