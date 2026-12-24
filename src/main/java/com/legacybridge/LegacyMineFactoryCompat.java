package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                              
                                                                              
                                                                           
                                                                      
public final class LegacyMineFactoryCompat {
    private LegacyMineFactoryCompat() {}
    public static boolean fertilizeWheat(int x, int y, int z, World world) {
        if (world == null || world.isClientSide) return false;
        TilePos pos = new TilePos(x,y,z);
        if (world.getBlockType(pos) != Blocks.CROPS_WHEAT || world.getBlockData(pos)>=7) return false;
        return world.setBlockDataNotify(pos,7);
    }
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r = new ClassReader(b);
        if (!r.getClassName().equals("FactoryFertilizableWheat")) return b;
        try {
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(!hash.equals("9db09c8c29b8ac4add0f6d5695565eb7601d805ad1cf7138cb9f91f38317082d")) return b;
            ClassNode c = new ClassNode();r.accept(c,0);
            for(MethodNode m:c.methods) if(m.name.equals("fertilize")&&m.desc.equals("(IIILfd;)Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMineFactoryCompat","fertilizeWheat","(IIILfd;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=4;m.maxLocals=5;
                ClassWriter w=new ClassWriter(0);c.accept(w);Logger.info("[MineFactory] original wheat fertilization uses native BTA crop");return w.toByteArray();
            }
        }catch(Exception e){Logger.warn("[MineFactory] exact wheat patch rejected: "+e);}
        return b;
    }
}
