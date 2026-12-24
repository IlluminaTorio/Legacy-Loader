package com.legacybridge;
import net.minecraft.core.entity.Entity;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                           
                                                                           
public final class LegacyLabyrinthArmorCompat {
    private LegacyLabyrinthArmorCompat(){}
    public static boolean jumpPressed(int originalKey){
        var gs=com.legacybridge.bridge.MinecraftFieldBridge.gameSettings(null);
        return gs!=null&&gs.keyBindJump!=null&&gs.keyBindJump.pressed;
    }
    public static void helmetAir(Entity player,int ignored){
        if(player!=null)com.legacybridge.bridge.LegacyEntityBridge.legacySetAir(player,com.legacybridge.bridge.LegacyEntityBridge.legacyMaxAir(player));
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader reader=new ClassReader(b);if(!"ItemDivineArmor".equals(reader.getClassName()))return b;
        ClassNode node=new ClassNode();reader.accept(node,0);int jumps=0,air=0,nativeJumps=0,arrows=0;
        for(var method:node.methods)if(method.name.equals("tick")&&method.desc.equals("(Ldc;)V"))for(var insn:method.instructions.toArray()){
            if(insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("org/lwjgl/input/Keyboard")&&call.name.equals("isKeyDown")&&call.desc.equals("(I)Z")){
                call.owner="com/legacybridge/LegacyLabyrinthArmorCompat";call.name="jumpPressed";jumps++;
            }
            if(insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("dc")&&call.name.equals("R")&&call.desc.equals("()V")){
                method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherCloudBottleCompat","jump","(Lnet/minecraft/core/entity/player/Player;)V",false));nativeJumps++;
            }
            if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("sl")&&f.name.equals("a")&&f.desc.equals("Z")){
                                                                                
                method.instructions.set(f,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/entity/projectile/ProjectileArrow","setDoesArrowBelongToPlayer","(Z)V",false));arrows++;
            }
            if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("dc")&&f.name.equals("bz")&&f.desc.equals("I")){
                method.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyLabyrinthArmorCompat","helmetAir","(Lnet/minecraft/core/entity/Entity;I)V",false));air++;
            }
        }
        if(jumps!=1||air!=1||nativeJumps!=1||arrows!=1)return b;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[Labyrinth] original armor jump, air counter and arrow pickup adapted");return writer.toByteArray();
    }
}
