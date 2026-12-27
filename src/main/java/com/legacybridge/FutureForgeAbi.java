package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class FutureForgeAbi {
    static byte[] remap(byte[] mapped){
        ClassReader r=new ClassReader(mapped);ClassNode c=new ClassNode();r.accept(c,0);
        boolean changed=false;
        for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call
          &&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("forge/MinecraftForge")
          &&call.name.equals("getOreClass")&&call.desc.equals("(Ljava/lang/String;)Ljava/util/List;")){
            call.name="getOreClassList";changed=true;
        }else if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC
          &&call.owner.equals("net/minecraft/src/Block")&&call.name.equals("setBurnProperties")&&call.desc.equals("(III)V")){
            call.owner="com/legacybridge/FutureForgeFire";call.name="set";changed=true;
        }else if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC
          &&call.owner.equals("net/minecraft/core/block/entity/TileEntityFurnace")&&call.name.equals("ll$futureBurnTime")
          &&call.desc.equals("(Lnet/minecraft/src/ItemStack;)I")){
            call.owner="com/legacybridge/FutureForgeFuel";call.name="furnaceBurn";changed=true;
        }else if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF
          &&type.desc.equals("legacybridge/unresolved/R125/yh")){
            AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
            if(prev instanceof MethodInsnNode provider&&provider.getOpcode()==Opcodes.INVOKESTATIC
              &&provider.owner.equals("com/legacybridge/bridge/LegacyWorldBridge")&&provider.name.equals("getChunkProvider")
              &&provider.desc.equals("(Lnet/minecraft/core/world/World;)Lnet/minecraft/src/IChunkProvider;")){
                m.instructions.set(provider,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/FutureTerrain","isFlatWorld","(Lnet/minecraft/core/world/World;)Z",false));
                m.instructions.remove(i);changed=true;
            }
        }
        if(!changed)return mapped;ClassWriter w=new ClassWriter(r,0);c.accept(w);return w.toByteArray();
    }
}
