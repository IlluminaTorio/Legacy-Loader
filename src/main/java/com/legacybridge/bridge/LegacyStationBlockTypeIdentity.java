package com.legacybridge.bridge;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluid;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyStationBlockTypeIdentity implements Opcodes {
    private static final String SELF="com/legacybridge/bridge/LegacyStationBlockTypeIdentity";
    private LegacyStationBlockTypeIdentity(){}
    public static boolean liquid(Object value){
        if(!(value instanceof net.minecraft.src.Block shim))return false;
        Object physical=shim.lb$nativeFacade()!=null?shim.lb$nativeFacade():shim.vanillaStatic?com.legacybridge.VanillaBlocks.byLegacyId(shim.legacyId):shim.handle();
        return physical instanceof Block<?> b&&b.getLogic() instanceof BlockLogicFluid;
    }
    public static boolean plant(Object value){return com.legacybridge.LegacyIsolatedGridWorld.isLegacyFlower(value);}
    public static int worldHeight(net.minecraft.core.world.World world){return world.getWorldType().getMaxY(world)-world.getWorldType().getMinY(world)+1;}
    public static int worldBottom(net.minecraft.core.world.World world){return world.getWorldType().getMinY(world);}
    public static byte[] heightAbi(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals("net/minecraft/core/world/World")&&call.desc.equals("()I")&&(call.name.equals("getHeight")||call.name.equals("getBottomY"))){
            method.instructions.set(call,new MethodInsnNode(INVOKESTATIC,SELF,call.name.equals("getHeight")?"worldHeight":"worldBottom","(Lnet/minecraft/core/world/World;)I",false));changed=true;
        }
        if(!changed)return raw;ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof TypeInsnNode type&&type.getOpcode()==INSTANCEOF&&(type.desc.equals("rp")||type.desc.equals("wb"))){
            method.instructions.set(type,new MethodInsnNode(INVOKESTATIC,SELF,type.desc.equals("rp")?"liquid":"plant","(Ljava/lang/Object;)Z",false));changed=true;
        }
        if(!changed)return raw;ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
