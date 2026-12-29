package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.src.WorldProvider;


public final class LegacyNfcDimensionPredicate {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/events/init/ChunkListener";
    private static final String SELF="com/legacybridge/bridge/LegacyNfcDimensionPredicate";
    private LegacyNfcDimensionPredicate(){}
    private static Dimension dimension(Object value){
        if(value instanceof Dimension dim)return dim;
        if(value instanceof World world)return world.getDimension();
        if(value instanceof WorldProvider provider&&provider.worldObj!=null)return provider.worldObj.getDimension();
        return null;
    }
    public static boolean overworld(Object provider){return dimension(provider)==Dimension.OVERWORLD;}
    public static boolean nether(Object provider){return dimension(provider)==Dimension.NETHER;}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,0);int surface=0,hell=0;
        for(var method:node.methods)if(method.name.equals("populate")&&method.desc.equals("(Lnet/modificationstation/stationapi/api/event/world/gen/WorldGenEvent$ChunkDecoration;)V")){
            for(var i:method.instructions.toArray())if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF){
                String helper=null;
                if(type.desc.equals("net/minecraft/src/WorldProviderSurface")){helper="overworld";surface++;}
                if(type.desc.equals("net/minecraft/src/WorldProviderHell")){helper="nether";hell++;}
                if(helper!=null)method.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,"(Ljava/lang/Object;)Z",false));
            }
        }
        if(surface!=1||hell!=1)throw new IllegalStateException("Unreviewed source NFC ChunkListener dimension predicates: "+surface+"/"+hell);
        var writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
