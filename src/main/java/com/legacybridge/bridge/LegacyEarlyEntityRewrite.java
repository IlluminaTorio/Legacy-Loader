package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyEarlyEntityRewrite implements Opcodes {
    private static final String API="com/legacybridge/bridge/LegacyEarlyEntityApi", BIOME="net/minecraft/core/world/biome/Biome";
    static byte[] rewrite(byte[] raw){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);boolean changed=false;
        for(var m:cn.methods){


            List<AbstractInsnNode> code=new ArrayList<>();for(var i:m.instructions)if(i.getOpcode()>=0)code.add(i);
            for(int j=0;j+13<code.size();j++){
                var a=code.subList(j,j+14);
                if(a.get(0) instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/core/achievement/stat/StatList")&&f.name.equals("mobEncounterStats")
                  &&a.get(1) instanceof LdcInsnNode name&&name.cst instanceof String
                  &&a.get(2) instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals("net/minecraft/core/achievement/stat/StatMob")
                  &&a.get(3).getOpcode()==DUP&&a.get(4) instanceof LdcInsnNode num&&Integer.valueOf(17104896).equals(num.cst)
                  &&a.get(5) instanceof LdcInsnNode clazz&&clazz.cst instanceof Type
                  &&a.get(6) instanceof MethodInsnNode id&&id.name.equals("getEntityID")&&id.owner.equals("net/minecraft/core/entity/EntityDispatcher")
                  &&a.get(7).getOpcode()==IADD&&a.get(8) instanceof LdcInsnNode key&&"stat.encounterMob".equals(key.cst)
                  &&a.get(9) instanceof LdcInsnNode again&&name.cst.equals(again.cst)
                  &&a.get(10) instanceof MethodInsnNode ctor&&ctor.name.equals("<init>")&&ctor.desc.equals("(ILjava/lang/String;Ljava/lang/String;)V")
                  &&a.get(11) instanceof MethodInsnNode reg&&reg.name.equals("registerStat")
                  &&a.get(12) instanceof MethodInsnNode put&&put.owner.equals("java/util/Map")&&put.name.equals("put")&&a.get(13).getOpcode()==POP){


                    m.instructions.insertBefore(a.get(0),new LdcInsnNode(clazz.cst));
                    m.instructions.insertBefore(a.get(0),new MethodInsnNode(INVOKESTATIC,API,"getEntityID","(Ljava/lang/Class;)I",false));
                    m.instructions.insertBefore(a.get(0),new InsnNode(POP));
                    for(var ins:a)m.instructions.remove(ins);
                    changed=true;j+=13;
                }
            }
            for(var i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/core/world/biome/Biomes")&&f.desc.equals("L"+BIOME+";")&&Set.of("NETHER_NETHER","OVERWORLD_SWAMPLAND","OVERWORLD_SWAMPLAND_MUDDY","OVERWORLD_RAINFOREST").contains(f.name)){
                    AbstractInsnNode n=f.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();
                    if(n instanceof JumpInsnNode jump&&(jump.getOpcode()==IF_ACMPEQ||jump.getOpcode()==IF_ACMPNE)){
                        m.instructions.insertBefore(f,new LdcInsnNode(f.name));
                        m.instructions.set(f,new MethodInsnNode(INVOKESTATIC,API,"biomeMatches","(L"+BIOME+";Ljava/lang/String;)Z",false));
                        jump.setOpcode(jump.getOpcode()==IF_ACMPEQ?IFNE:IFEQ);changed=true;
                    }
                }
                if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals("net/minecraft/core/entity/EntityDispatcher")&&c.name.equals("getEntityID")&&c.desc.equals("(Ljava/lang/Class;)I")){c.owner=API;changed=true;}
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/core/item/Item")&&f.desc.equals("Lnet/minecraft/core/item/Item;")&&Set.of("foodFishRaw","foodFishCooked","cloth").contains(f.name)){
                    f.owner="net/minecraft/core/item/Items";f.name=switch(f.name){case "foodFishRaw"->"FOOD_FISH_RAW";case "foodFishCooked"->"FOOD_FISH_COOKED";default->"CLOTH";};changed=true;
                }
            }
        }
        if(!changed)return raw;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(w);return w.toByteArray();
    }
}
