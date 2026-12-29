package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcPortalTransform {
    private static final String PORTAL="net/newfrontiercraft/nfc/block/CheesePortalBlock";
    private static final String FORCER="net/newfrontiercraft/nfc/world/gen/dimension/CheeselandPortalForcer";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyNfcCheeseland";
    private LegacyNfcPortalTransform(){}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);String name=reader.getClassName();if(!PORTAL.equals(name)&&!FORCER.equals(name))return raw;
        var node=new ClassNode();reader.accept(node,0);int changed=0;
        for(var m:node.methods){
            if(PORTAL.equals(name)&&m.name.equals("onEntityCollidedWithBlock")&&m.desc.equals("(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/Entity;)V")){
                int old=0;for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/entity/Entity")&&c.name.equals("S")&&c.desc.equals("()V"))old++;
                if(old!=1)throw new IllegalStateException("Unexpected NFC original cheese portal collision");
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.instructions.add(new InsnNode(Opcodes.RETURN));changed++;
            }
            if(FORCER.equals(name)&&m.name.equals("isInvalidBlock")&&m.desc.equals("(I)Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"invalidPortalSurface","(I)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));changed++;
            }
        }
        if(changed!=1)throw new IllegalStateException("Unexpected NFC original portal adapter "+name+" "+changed);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
