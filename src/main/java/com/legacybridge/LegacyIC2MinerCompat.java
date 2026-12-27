package com.legacybridge;

import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2MinerCompat {
    private static final String ORIGINAL="92373b7ab04a772a2e480536ea82da655eb0219351a388409ad4efc0f617719b";
    private LegacyIC2MinerCompat(){}
    public static Boolean putNativeChest(World world,int x,int y,int z,ItemStack source){
        if(world==null)return null;
        var tile=world.getTileEntity(new TilePos(x,y,z));
        if(!(tile instanceof TileEntityChest chest))return null;
        if(source==null||source.stackSize<=0)return false;
        var incoming=source.toCore();
        if(incoming==null||incoming.getItem()==null)return false;
        int n=incoming.stackSize;
        for(int i=0;i<chest.getContainerSize();i++){
            var old=chest.getItem(i);
            int cap=Math.min(chest.getMaxStackSize(),incoming.getMaxStackSize());
            if(old==null&&n<=cap){chest.setItem(i,incoming.copy());chest.setChanged();return true;}
            if(old!=null&&old.getItem()==incoming.getItem()&&old.getMetadata()==incoming.getMetadata()
                    &&java.util.Objects.equals(old.getData(),incoming.getData())
                    &&old.stackSize>=0&&old.stackSize<=cap-n){
                old.stackSize+=n;chest.setChanged();return true;
            }
        }
        return false;
    }
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        if(!"ic2/TileEntityMiner".equals(r.getClassName())||!LegacyPortalOriginCompat.sourceClass(bytes,ORIGINAL))return bytes;
        ClassNode node=new ClassNode();r.accept(node,0);
        int edits=0;
        for(MethodNode m:node.methods)if(m.name.equals("putIntoChest")&&m.desc.equals("(Lfd;IIILiz;)Z")){


            var pre=new InsnList();var fallback=new LabelNode();
            pre.add(new VarInsnNode(Opcodes.ALOAD,0));for(int i=1;i<=3;i++)pre.add(new VarInsnNode(Opcodes.ILOAD,i));
            pre.add(new VarInsnNode(Opcodes.ALOAD,4));pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "com/legacybridge/LegacyIC2MinerCompat","putNativeChest","(Lnet/minecraft/core/world/World;IIILnet/minecraft/src/ItemStack;)Ljava/lang/Boolean;",false));
            pre.add(new InsnNode(Opcodes.DUP));pre.add(new JumpInsnNode(Opcodes.IFNULL,fallback));
            pre.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/Boolean","booleanValue","()Z",false));
            pre.add(new InsnNode(Opcodes.IRETURN));pre.add(fallback);
            pre.add(new FrameNode(Opcodes.F_SAME1,0,null,1,new Object[]{"java/lang/Boolean"}));pre.add(new InsnNode(Opcodes.POP));
            m.instructions.insert(pre);edits++;
        }
        if(edits!=1)throw new IllegalStateException("Exact IC2 Miner chest method mismatch: "+edits);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
