package com.legacybridge.bridge;
import java.util.List;
import net.minecraft.core.world.World;
import net.minecraft.src.EntityFX;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcCreativeParticle {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/block/CreativeBlock",SELF="com/legacybridge/bridge/LegacyNfcCreativeParticle";
    private LegacyNfcCreativeParticle(){}
    public static int floor(double coordinate){return (int)Math.floor(coordinate);}
    public static void discardOld(List<?> particles,World world){particles.removeIf(p->p instanceof EntityFX effect&&(effect.particleDead||effect.particleWorld!=world));}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,0);int floors=0,methods=0;
        for(var m:node.methods)if(m.name.equals("randomDisplayTick")&&m.desc.equals("(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V")){
            methods++;
            for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.D2I){
                m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"floor","(D)I",false));floors++;
            }
            InsnList pre=new InsnList();
            pre.add(new FieldInsnNode(Opcodes.GETSTATIC,ORIGINAL,"creativeBlockParticles","Ljava/util/List;"));
            pre.add(new VarInsnNode(Opcodes.ALOAD,1));
            pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"discardOld","(Ljava/util/List;Lnet/minecraft/core/world/World;)V",false));
            m.instructions.insert(pre);
        }
        if(floors!=3||methods!=1)throw new IllegalStateException("Unexpected NFC original creative marker coordinate loop: "+floors+"/"+methods);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
