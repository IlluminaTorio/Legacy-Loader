package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicSaplingBase;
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



    public static boolean fertilizeSapling(int x,int y,int z,World world){
        if(world==null||world.isClientSide)return false;
        TilePos pos=new TilePos(x,y,z);
        var sapling=world.getBlockType(pos);
        if(sapling!=Blocks.SAPLING_OAK&&sapling!=Blocks.SAPLING_PINE&&sapling!=Blocks.SAPLING_BIRCH)return false;
        if(!(sapling.getLogic() instanceof BlockLogicSaplingBase logic))return false;
        logic.growTree(world,pos,world.rand);
        return world.getBlockType(pos)!=sapling;
    }


    public static net.minecraft.src.TileEntity inventoryTile(World w,int x,int y,int z){
        if(w==null)return null;
        if(w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))){
            var adapted=com.legacybridge.bridge.LegacyBuildCraftPipeCompat.pipeTile(w,x,y,z);
            if(adapted!=null)return adapted;
        }
        return com.legacybridge.bridge.LegacyEngineBridge.getBlockTileEntity(w,x,y,z);
    }
    private static byte[] remapOriginalChest(byte[] b,ClassReader reader){
        try {
            var hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(!"799c330741b401f881e5b2d29bd8ddaf0885a24b37c28328693a96f4b594093b".equals(hash))return b;
            ClassNode type=new ClassNode();reader.accept(type,0);
            int hooks=0;
            for(MethodNode m:type.methods){
                if(!"findChest".equals(m.name)||!"(Lfd;IIILiz;)Llw;".equals(m.desc))continue;
                for(AbstractInsnNode insn:m.instructions.toArray()){
                    if(insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL
                            &&"fd".equals(call.owner)&&"b".equals(call.name)&&"(III)Low;".equals(call.desc)){
                        call.setOpcode(Opcodes.INVOKESTATIC);call.itf=false;
                        call.owner="com/legacybridge/LegacyMineFactoryCompat";
                        call.name="inventoryTile";
                        call.desc="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/TileEntity;";
                        hooks++;
                    }
                }
            }
            if(hooks==0)return b;
            ClassWriter w=new ClassWriter(0);type.accept(w);
            return w.toByteArray();
        }catch(Exception e){Logger.warn("[MineFactory] original chest hook rejected: "+e);return b;}
    }
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r = new ClassReader(b);
        String name=r.getClassName();
        if(name.equals("mod_MineFactory"))return remapOriginalChest(b,r);
        boolean wheat=name.equals("FactoryFertilizableWheat");
        if(!wheat&&!name.equals("FactoryFertilizableSapling"))return b;
        try {
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(!hash.equals(wheat?"9db09c8c29b8ac4add0f6d5695565eb7601d805ad1cf7138cb9f91f38317082d":"23ebcac68e19492b58625aef32b03af5f713ce2cee259457f753067963299211")) return b;
            ClassNode c = new ClassNode();r.accept(c,0);
            for(MethodNode m:c.methods) if(m.name.equals("fertilize")&&m.desc.equals("(IIILfd;)Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMineFactoryCompat",wheat?"fertilizeWheat":"fertilizeSapling","(IIILfd;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=4;m.maxLocals=5;
                ClassWriter w=new ClassWriter(0);c.accept(w);Logger.info("[MineFactory] original "+(wheat?"wheat":"sapling")+" fertilization uses native BTA logic");return w.toByteArray();
            }
        }catch(Exception e){Logger.warn("[MineFactory] exact "+name+" patch rejected: "+e);}
        return b;
    }
}
