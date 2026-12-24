package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Set;

   
                                                                            
                                                                            
                                                                      
                                                        
   
public final class LegacyNativeChestRemap {
    private LegacyNativeChestRemap(){}
    private static final String WORLD="net/minecraft/core/world/World";
    private static final String ACCESS="net/minecraft/src/IBlockAccess";
    private static final String NATIVE="net/minecraft/core/block/entity/TileEntity";
    private static final String SHIM="net/minecraft/src/TileEntity";
    private static final Set<String> STOCK=Set.of(
      NATIVE+"Chest",NATIVE+"MobSpawner",NATIVE+"Furnace",NATIVE+"Dispenser",NATIVE+"Sign",NATIVE+"Jukebox");
    public static byte[] remap(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);
        ClassNode node=new ClassNode();reader.accept(node,0);
        boolean changed=false;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()){
            if(!(insn instanceof MethodInsnNode call)||!call.name.equals("getBlockTileEntity"))continue;
            boolean world=call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&
                    call.desc.equals("(L"+WORLD+";III)L"+SHIM+";");
            boolean iface=call.getOpcode()==Opcodes.INVOKEINTERFACE&&call.owner.equals(ACCESS)&&call.desc.equals("(III)L"+SHIM+";");
            if(!world&&!iface)continue;
            AbstractInsnNode next=insn.getNext();
            boolean frameBoundary=false;
            while(next!=null&&next.getOpcode()<0){if(next instanceof FrameNode)frameBoundary=true;next=next.getNext();}
            if(!(next instanceof TypeInsnNode cast)||(cast.getOpcode()!=Opcodes.CHECKCAST&&cast.getOpcode()!=Opcodes.INSTANCEOF))continue;
                                                                          
            boolean legacyDeathChest=world&&node.name.equals("mod_DeathChestRewrite$1")&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals("net/minecraft/src/IInventory");
            boolean oldChest=world&&cast.getOpcode()==Opcodes.CHECKCAST&&(cast.desc.equals(NATIVE+"Chest")||cast.desc.equals(NATIVE+"MobSpawner")||legacyDeathChest);
            if(!oldChest&&(!STOCK.contains(cast.desc)||frameBoundary))continue;
            if(oldChest){
                call.owner="com/legacybridge/bridge/LegacyNativeChestBridge";
                if(cast.desc.endsWith("TileEntityMobSpawner"))call.name="getNativeSpawner";
            }else{
                call.owner="com/legacybridge/bridge/LegacyNativeTileAccess";
                call.name=world?"getNative":"getNativeViaAccess";
                call.setOpcode(Opcodes.INVOKESTATIC);call.itf=false;
            }
            call.desc="(L"+(world?WORLD:ACCESS)+";III)L"+NATIVE+";";
            changed=true;
        }
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(reader,0);node.accept(writer);return writer.toByteArray();
    }
}
