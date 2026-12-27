


package com.legacybridge.bridge;

import com.legacybridge.bridge.TrainStationaryRendererCompat;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class TrainDedicatedCompat {
    private TrainDedicatedCompat() {
    }

    public static byte[] classBytes(String string, byte[] byArray) {
        boolean bl;
        if ("RenderMinecartBis".equals(string) && FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            return TrainStationaryRendererCompat.patch(byArray);
        }
        if ("mod_Train".equals(string)) return defaultBuilderBlocks(byArray);
        if (!"EntityMinecartBis".equals(string)) {
            return byArray;
        }
        boolean bl2 = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
        ClassNode classNode = new ClassNode();
        new ClassReader(byArray).accept(classNode, 0);
        boolean bl3 = bl = classNode.fields.stream().anyMatch(fieldNode -> fieldNode.name.equals("minecartType") && fieldNode.desc.equals("I")) && classNode.methods.stream().anyMatch(methodNode -> methodNode.name.equals("pressKey") && methodNode.desc.equals("(I)V") && TrainDedicatedCompat.hasCall(methodNode, "mod_Train", "pressKey"));
        if (!bl) {
            return byArray;
        }
        boolean bl4 = false;
        for (MethodNode object2 : classNode.methods) {
            MethodInsnNode methodInsnNode;
            Object object;
            AbstractInsnNode[] abstractInsnNodeArray = object2.instructions.toArray();
            int n = abstractInsnNodeArray.length;
            int labelNode = 0;
            while (labelNode < n) {
                object = abstractInsnNodeArray[labelNode];
                if (object instanceof MethodInsnNode && (methodInsnNode = (MethodInsnNode)object).getOpcode() == 182 && methodInsnNode.owner.equals("net/minecraft/core/entity/player/Player") && methodInsnNode.name.equals("mountEntity") && methodInsnNode.desc.equals("(Lnet/minecraft/core/entity/Entity;)V")) {
                    object2.instructions.set((AbstractInsnNode)object, new MethodInsnNode(184, "com/legacybridge/bridge/LegacyEntityBridge", "mountEntity", "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/entity/Entity;)V", false));
                    bl4 = true;
                }
                ++labelNode;
            }
            if (!bl2) continue;
            if (object2.name.equals("<init>") && object2.desc.equals("(Lnet/minecraft/core/world/World;)V")) {
                abstractInsnNodeArray = object2.instructions.toArray();
                n = abstractInsnNodeArray.length;
                labelNode = 0;
                while (labelNode < n) {
                    object = abstractInsnNodeArray[labelNode];
                    if (object instanceof MethodInsnNode && (methodInsnNode = (MethodInsnNode)object).getOpcode() == 184 && methodInsnNode.owner.equals("org/lwjgl/input/Keyboard") && methodInsnNode.name.equals("getKeyIndex") && methodInsnNode.desc.equals("(Ljava/lang/String;)I")) {
                        object2.instructions.insertBefore((AbstractInsnNode)object, new InsnNode(87));
                        object2.instructions.set((AbstractInsnNode)object, new InsnNode(3));
                        bl4 = true;
                    }
                    ++labelNode;
                }
                continue;
            }
            if (object2.name.equals("interact") && object2.desc.equals("(Lnet/minecraft/core/entity/player/Player;)Z")) {
                object = new InsnList();
                LabelNode labelNode2 = new LabelNode();
                ((InsnList)object).add(new VarInsnNode(25, 0));
                ((InsnList)object).add(new VarInsnNode(25, 1));
                ((InsnList)object).add(new MethodInsnNode(184, "com/legacybridge/bridge/TrainFreightMenu", "open", "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/entity/player/Player;)Z", false));
                ((InsnList)object).add(new JumpInsnNode(153, labelNode2));
                ((InsnList)object).add(new InsnNode(4));
                ((InsnList)object).add(new InsnNode(172));
                ((InsnList)object).add(labelNode2);
                ((InsnList)object).add(new FrameNode(3, 0, null, 0, null));
                object2.instructions.insert((InsnList)object);
                object2.maxStack = Math.max(object2.maxStack, 2);
                bl4 = true;
                continue;
            }
            if (!object2.name.equals("tick") || !object2.desc.equals("()V")) continue;
            bl4 |= TrainDedicatedCompat.removeLocalInput(object2);
        }


        String coupler = "com/legacybridge/bridge/TrainCouplings";
        String entity = "Lnet/minecraft/core/entity/Entity;";
        String player = "Lnet/minecraft/core/entity/player/Player;";
        String tag = "Lcom/mojang/nbt/tags/CompoundTag;";
        for (MethodNode m : classNode.methods) {
            if (m.name.equals("interact") && m.desc.equals("(" + player + ")Z")) {
                InsnList add = new InsnList(); LabelNode original = new LabelNode();
                add.add(new VarInsnNode(25,0)); add.add(new VarInsnNode(25,1));
                add.add(new MethodInsnNode(184,coupler,"interact","("+entity+player+")Z",false));
                add.add(new JumpInsnNode(153,original)); add.add(new InsnNode(4)); add.add(new InsnNode(172));
                add.add(original); add.add(new FrameNode(3,0,null,0,null));
                m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,2);bl4=true;
            }
            if (m.name.equals("pressKey") && m.desc.equals("(I)V")) {



                JumpInsnNode skip=null;int matches=0;
                for(AbstractInsnNode insn:m.instructions.toArray()){
                    if(insn instanceof MethodInsnNode call&&call.owner.equals("java/util/Random")
                            &&call.name.equals("nextInt")&&call.desc.equals("(I)I")
                            &&insn.getPrevious()!=null&&insn.getPrevious().getOpcode()==7
                            &&insn.getNext() instanceof JumpInsnNode jump&&jump.getOpcode()==154){skip=jump;matches++;}
                }
                if(matches==1){
                    InsnList add=new InsnList();add.add(new VarInsnNode(25,0));add.add(new VarInsnNode(21,1));
                    add.add(new MethodInsnNode(184,coupler,"suppressThrottle","("+entity+"I)Z",false));
                    add.add(new JumpInsnNode(154,skip.label));m.instructions.insert(skip,add);
                    m.maxStack=Math.max(m.maxStack,2);bl4=true;
                }
            }
            if (m.name.equals("tick") && m.desc.equals("()V")) {
                InsnList add=new InsnList();add.add(new VarInsnNode(25,0));
                add.add(new MethodInsnNode(184,coupler,"beforeTick","("+entity+")V",false));
                m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,1);bl4=true;
            }
            if (m.name.equals("push") && m.desc.equals("("+entity+")V")) {
                InsnList add=new InsnList();LabelNode original=new LabelNode();
                add.add(new VarInsnNode(25,0));add.add(new VarInsnNode(25,1));
                add.add(new MethodInsnNode(184,coupler,"suppressPush","("+entity+entity+")Z",false));
                add.add(new JumpInsnNode(153,original));add.add(new InsnNode(177));
                add.add(original);add.add(new FrameNode(3,0,null,0,null));
                m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,2);bl4=true;
            }
            if ((m.name.equals("addAdditionalSaveData") || m.name.equals("readAdditionalSaveData")) && m.desc.equals("("+tag+")V")) {
                for (AbstractInsnNode insn : m.instructions.toArray()) if (insn.getOpcode()==177) {
                    InsnList add=new InsnList();add.add(new VarInsnNode(25,0));add.add(new VarInsnNode(25,1));
                    add.add(new MethodInsnNode(184,coupler,m.name.equals("addAdditionalSaveData")?"save":"load","("+entity+tag+")V",false));
                    m.instructions.insertBefore(insn,add);bl4=true;
                }
                m.maxStack=Math.max(m.maxStack,2);
            }
            if (m.name.equals("remove")&&m.desc.equals("()V")) {


                InsnList add=new InsnList();add.add(new VarInsnNode(25,0));
                add.add(new MethodInsnNode(184,coupler,"destroyed","("+entity+")V",false));
                m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,1);bl4=true;
            }
        }
        if (!bl4) {
            return byArray;
        }
        ClassWriter classWriter = new ClassWriter(0);
        classNode.accept(classWriter);
        return classWriter.toByteArray();
    }






    private static byte[] defaultBuilderBlocks(byte[] bytes) {
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(!node.fields.stream().anyMatch(f->f.name.equals("UnderBlock")&&f.desc.equals("I"))
                ||!node.fields.stream().anyMatch(f->f.name.equals("UnderBlock2")&&f.desc.equals("I"))
                ||!node.methods.stream().anyMatch(m->m.name.equals("getId")&&m.desc.equals("(Ljava/lang/String;I)I")))return bytes;
        for(MethodNode m:node.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V")){
            InsnList insn=new InsnList();insn.add(new InsnNode(8));
            insn.add(new org.objectweb.asm.tree.FieldInsnNode(179,node.name,"UnderBlock","I"));
            insn.add(new org.objectweb.asm.tree.IntInsnNode(16,89));
            insn.add(new org.objectweb.asm.tree.FieldInsnNode(179,node.name,"UnderBlock2","I"));
            m.instructions.insert(insn);m.maxStack=Math.max(1,m.maxStack);
            ClassWriter out=new ClassWriter(0);node.accept(out);return out.toByteArray();
        }
        return bytes;
    }

    private static boolean hasCall(MethodNode methodNode, String string, String string2) {
        for (AbstractInsnNode abstractInsnNode : methodNode.instructions) {
            if (!(abstractInsnNode instanceof MethodInsnNode)) continue;
            MethodInsnNode methodInsnNode = (MethodInsnNode)abstractInsnNode;
            if (!methodInsnNode.owner.equals(string) || !methodInsnNode.name.equals(string2)) continue;
            return true;
        }
        return false;
    }

    private static boolean removeLocalInput(MethodNode methodNode) {
        for (AbstractInsnNode abstractInsnNode : methodNode.instructions) {
            if (!(abstractInsnNode instanceof MethodInsnNode)) continue;
            MethodInsnNode methodInsnNode = (MethodInsnNode)abstractInsnNode;
            if (!methodInsnNode.owner.equals("net/minecraft/src/ModLoader") || !methodInsnNode.name.equals("getMinecraftInstance")) continue;
            AbstractInsnNode abstractInsnNode2 = abstractInsnNode.getNext();
            while (abstractInsnNode2 != null && abstractInsnNode2.getOpcode() < 0) {
                abstractInsnNode2 = abstractInsnNode2.getNext();
            }
            if (!(abstractInsnNode2 instanceof VarInsnNode) || abstractInsnNode2.getOpcode() != 58) continue;
            abstractInsnNode2 = abstractInsnNode2.getNext();
            while (abstractInsnNode2 != null && abstractInsnNode2.getOpcode() < 0) {
                abstractInsnNode2 = abstractInsnNode2.getNext();
            }
            if (abstractInsnNode2 == null || abstractInsnNode2.getOpcode() != 1) continue;
            abstractInsnNode2 = abstractInsnNode2.getNext();
            while (abstractInsnNode2 != null && abstractInsnNode2.getOpcode() < 0) {
                abstractInsnNode2 = abstractInsnNode2.getNext();
            }
            if (!(abstractInsnNode2 instanceof MethodInsnNode)) continue;
            MethodInsnNode methodInsnNode2 = (MethodInsnNode)abstractInsnNode2;
            if (!methodInsnNode2.owner.equals("net/minecraft/src/ModLoader") || !methodInsnNode2.name.equals("isGUIOpen")) continue;
            abstractInsnNode2 = abstractInsnNode2.getNext();
            while (abstractInsnNode2 != null && abstractInsnNode2.getOpcode() < 0) {
                abstractInsnNode2 = abstractInsnNode2.getNext();
            }
            if (!(abstractInsnNode2 instanceof JumpInsnNode) || abstractInsnNode2.getOpcode() != 153) continue;
            JumpInsnNode jumpInsnNode = (JumpInsnNode)abstractInsnNode2;
            int n = 0;
            AbstractInsnNode abstractInsnNode3 = abstractInsnNode2;
            while (abstractInsnNode3 != null && abstractInsnNode3 != jumpInsnNode.label) {
                if (abstractInsnNode3 instanceof MethodInsnNode) {
                    MethodInsnNode methodInsnNode3 = (MethodInsnNode)abstractInsnNode3;
                    if (methodInsnNode3.owner.equals("org/lwjgl/input/Keyboard") && methodInsnNode3.name.equals("isKeyDown")) {
                        ++n;
                    }
                }
                abstractInsnNode3 = abstractInsnNode3.getNext();
            }
            if (n != 6) continue;
            methodNode.instructions.set(abstractInsnNode, new InsnNode(1));
            methodNode.instructions.insertBefore((AbstractInsnNode)methodInsnNode2, new InsnNode(87));
            methodNode.instructions.set(methodInsnNode2, new InsnNode(3));
            return true;
        }
        return false;
    }
}

