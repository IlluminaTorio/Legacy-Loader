package com.legacybridge.bridge;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class TrainStationaryRendererCompat {
    private static final String ORIGINAL =
            "e94113776f2208df93426e9e0b5d2a3300130c096a53cc0da4b2b4517e11b884";

    private TrainStationaryRendererCompat() {}

    private static AbstractInsnNode nextReal(AbstractInsnNode n) {
        if (n==null) return null;
        do { n=n.getNext(); } while (n!=null && n.getOpcode()<0);
        return n;
    }

    static byte[] patch(byte[] bytes) {
        try {
            if (!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))) {
                return bytes;
            }
        } catch (NoSuchAlgorithmException ignored) {
            return bytes;
        }
        var reader = new ClassReader(bytes);
        var node = new ClassNode();
        reader.accept(node,0);
        for (MethodNode m : node.methods) {
            if (!m.name.equals("func_152_a") || !m.desc.equals("(LEntityMinecartBis;DDDFF)V")) continue;
            MethodInsnNode translate = null, modelTurn = null;
            for (var n : m.instructions.toArray()) {
                if (!(n instanceof MethodInsnNode call) || call.getOpcode() != Opcodes.INVOKESTATIC
                        || !call.owner.equals("com/legacybridge/gl/LegacyGL11")) continue;
                if (translate == null && call.name.equals("glTranslatef") && call.desc.equals("(FFF)V")) {
                    translate=call;
                }
                if (!call.name.equals("glRotatef") || !call.desc.equals("(FFFF)V")) continue;
                AbstractInsnNode load = nextReal(call);
                AbstractInsnNode model = nextReal(load);
                if (load instanceof VarInsnNode self && self.getOpcode()==Opcodes.ALOAD && self.var==0
                        && model instanceof FieldInsnNode field && field.name.equals("modelLoco")) {
                    if (modelTurn!=null) return bytes;
                    modelTurn=call;
                }
            }
            if (translate==null || modelTurn==null) return bytes;
            var pose = new InsnList();
            pose.add(new VarInsnNode(Opcodes.ALOAD, 1));
            pose.add(new VarInsnNode(Opcodes.ILOAD, 10));
            pose.add(new VarInsnNode(Opcodes.DLOAD, 11));
            pose.add(new VarInsnNode(Opcodes.DLOAD, 13));
            pose.add(new VarInsnNode(Opcodes.DLOAD, 15));
            pose.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/client/TrainStationaryPose", "orient",
                    "(Lnet/minecraft/core/entity/Entity;IDDD)V", false));
            m.instructions.insert(translate,pose);
            m.instructions.set(modelTurn,new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/client/TrainStationaryPose","rotateEngine","(FFFF)V",false));
            var out = new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
            node.accept(out);
            return out.toByteArray();
        }
        return bytes;
    }
}
