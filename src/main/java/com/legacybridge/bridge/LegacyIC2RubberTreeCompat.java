package com.legacybridge.bridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class LegacyIC2RubberTreeCompat {
    private static final String ORIGINAL =
            "7c2993c828e4abfeb1674b537019d54a1909d325c2c9b041f85cc242933f1871";

    private LegacyIC2RubberTreeCompat() {}

    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        if ("ic2/BlockRubLeaves".equals(reader.getClassName())
                && "6973752076c138af81f7e9f2f817b25ec8842e367c7d6f85e6910bed6723d9cf".equals(digest(bytes))) {
            return originalLeafDrop(bytes,reader);
        }
        if (!"ic2/WorldGenRubTree".equals(reader.getClassName()) || !ORIGINAL.equals(digest(bytes))) {
            return bytes;
        }

        ClassNode type = new ClassNode();
        reader.accept(type, 0);
        for (MethodNode method : type.methods) {
            if (!"a".equals(method.name) || !"(Lfd;Ljava/util/Random;III)Z".equals(method.desc)) continue;
            IntInsnNode betaCeiling = null;
            JumpInsnNode scanBack = null;
            JumpInsnNode growSuccess = null;
            for (AbstractInsnNode insn : method.instructions) {
                AbstractInsnNode next = insn.getNext();
                if(insn instanceof IntInsnNode value&&value.getOpcode()==Opcodes.SIPUSH&&value.operand==128
                        &&next instanceof VarInsnNode store&&store.getOpcode()==Opcodes.ISTORE&&store.var==6)betaCeiling=value;
                if (insn instanceof IincInsnNode && ((IincInsnNode) insn).var == 6
                        && ((IincInsnNode) insn).incr == -1 && next instanceof JumpInsnNode
                        && next.getOpcode() == Opcodes.GOTO) {
                    scanBack = (JumpInsnNode) next;
                }
                if (insn instanceof MethodInsnNode && "grow".equals(((MethodInsnNode) insn).name)
                        && next instanceof JumpInsnNode && next.getOpcode() == Opcodes.IFNE) {
                    growSuccess = (JumpInsnNode) next;
                }
            }

            if (betaCeiling == null || scanBack == null || growSuccess == null) return bytes;
            AbstractInsnNode firstRead = scanBack.label.getNext();
            while (firstRead != null && firstRead.getOpcode() < 0) firstRead = firstRead.getNext();
            if (!(firstRead instanceof VarInsnNode) || firstRead.getOpcode() != Opcodes.ALOAD
                    || ((VarInsnNode) firstRead).var != 1) {
                return bytes;
            }



            InsnList guard = new InsnList();
            guard.add(new VarInsnNode(Opcodes.ILOAD, 6));
            guard.add(new VarInsnNode(Opcodes.ALOAD, 1));
            guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/bridge/LegacyIC2RubberTreeCompat", "minY",
                    "(Lnet/minecraft/core/world/World;)I", false));
            guard.add(new JumpInsnNode(Opcodes.IF_ICMPLE, growSuccess.label));
            method.instructions.insertBefore(firstRead, guard);


            InsnList ceiling=new InsnList();
            ceiling.add(new VarInsnNode(Opcodes.ALOAD,1));
            ceiling.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyIC2RubberTreeCompat","exclusiveMaxY","(Lnet/minecraft/core/world/World;)I",false));
            method.instructions.insertBefore(betaCeiling,ceiling);method.instructions.remove(betaCeiling);
            ClassWriter writer = new ClassWriter(0);
            type.accept(writer);
            return writer.toByteArray();
        }
        return bytes;
    }





    private static byte[] originalLeafDrop(byte[] bytes,ClassReader reader) {
        ClassNode type=new ClassNode();reader.accept(type,0);
        for(MethodNode m:type.methods)if("a".equals(m.name)&&"(Lfd;IIIIF)V".equals(m.desc))return bytes;
        MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"a","(Lfd;IIIIF)V",null,null);
        m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
        m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
        for(int i=2;i<=5;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
        m.instructions.add(new VarInsnNode(Opcodes.FLOAD,6));
        m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyIC2RubberTreeCompat","dropLeafOnce",
                "(Lnet/minecraft/src/Block;Lnet/minecraft/core/world/World;IIIIF)V",false));
        m.instructions.add(new InsnNode(Opcodes.RETURN));
        m.maxStack=7;m.maxLocals=7;type.methods.add(m);
        ClassWriter writer=new ClassWriter(0);type.accept(writer);return writer.toByteArray();
    }

    public static void dropLeafOnce(net.minecraft.src.Block source,World world,int x,int y,int z,int meta,float chance) {
        if(world.isClientSide)return;
        int quantity=source.quantityDropped(world.rand);
        for(int i=0;i<quantity;i++){
            if(world.rand.nextFloat()>chance)continue;
            var selected=com.legacybridge.LegacyDropProvenance.query(()->source.idDropped(meta,world.rand));
            if(selected.id()<=0)continue;
            var stack=selected.exact()?selected.stack(1,source.damageDropped(meta))
                    :com.legacybridge.LegacyCompat.btaStackOf(new net.minecraft.src.ItemStack(selected.id(),1,source.damageDropped(meta)));

            if(stack!=null)com.legacybridge.LegacyDirectDropCompat.spawn(world,x,y,z,stack);
        }
    }

    public static int exclusiveMaxY(World world) {
        return world.getWorldType().getMaxY((WorldSource)world)+1;
    }

    public static int minY(World world) {
        return world.getWorldType().getMinY((WorldSource) world);
    }

    private static String digest(byte[] bytes) {
        try {
            StringBuilder hex = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
                hex.append(Character.forDigit((b & 0xF0) >>> 4, 16));
                hex.append(Character.forDigit(b & 0x0F, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
