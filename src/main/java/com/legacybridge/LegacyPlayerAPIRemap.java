package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                             
                                                                              
                                                                    
public final class LegacyPlayerAPIRemap{
    private LegacyPlayerAPIRemap(){}
    public static byte[] remap(byte[] bytes){
        ClassReader r=new ClassReader(bytes);String cls=r.getClassName();
        if(!cls.equals("mod_Aether")&&!cls.equals("PlayerBaseAether")&&!cls.equals("AetherExtendedPlayer")&&!cls.equals("PlayerBaseKeepItems")&&!cls.equals("spc_PlayerBase"))return bytes;
        ClassNode node=new ClassNode();r.accept(node,0);
        String legacy="net/minecraft/src/SaveHandler",nativeStorage="net/minecraft/core/world/save/LevelStorage";
        for(MethodNode method:node.methods)for(AbstractInsnNode i:method.instructions.toArray()){
            if(cls.equals("mod_Aether")&&i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF&&type.desc.equals("net/minecraft/src/GuiContainer")){
                method.instructions.set(type,new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/client/LegacyAetherInventoryScreen","originalVanillaInventory","(Ljava/lang/Object;)Z",false));
            }else if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&
                    f.owner.equals("net/minecraft/core/entity/player/Player")&&f.name.equals("containerMenu")&&
                    f.desc.equals("Lnet/minecraft/core/player/inventory/menu/MenuAbstract;")){
                method.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/LegacyPlayerBases","setLegacyMenu","(Lnet/minecraft/core/entity/player/Player;Ljava/lang/Object;)V",false));
            }else if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.CHECKCAST&&type.desc.equals(legacy)){
                type.desc=nativeStorage;
            }else if(i instanceof MethodInsnNode call&&call.owner.equals(legacy)&&call.name.equals("getSaveDirectory")&&call.desc.equals("()Ljava/io/File;")){
                method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "net/minecraft/src/MillenaireBlocks","saveDirectory","(L"+nativeStorage+";)Ljava/io/File;",false));
            }else if(i instanceof FrameNode frame){
                if(frame.local!=null)java.util.Collections.replaceAll(frame.local,legacy,nativeStorage);
                if(frame.stack!=null)java.util.Collections.replaceAll(frame.stack,legacy,nativeStorage);
            }
        }
        ClassWriter writer=new ClassWriter(r,0);node.accept(writer);return writer.toByteArray();
    }
}
