package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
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
        ClassNode node=new ClassNode();reader.accept(node,ClassReader.EXPAND_FRAMES);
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
        changed |= widenLoadedTileScans(node);
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(reader,0);node.accept(writer);return writer.toByteArray();
    }





    private static boolean widenLoadedTileScans(ClassNode owner){
        boolean changed=false;
        for(MethodNode method:owner.methods){
            if(method.instructions.size()==0)continue;
            boolean candidate=false;
            for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode c && loadedTiles(c))candidate=true;
            if(!candidate)continue;
            Frame<SourceValue>[] analysis;
            try{analysis=new Analyzer<>(new SourceInterpreter()).analyze(owner.name,method);}catch(AnalyzerException ex){continue;}
            AbstractInsnNode[] insns=method.instructions.toArray();
            for(int i=0;i<insns.length;i++){
                if(!(insns[i] instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST||!cast.desc.equals(SHIM))continue;
                AbstractInsnNode prev=previous(cast),next=following(cast);
                if(!(prev instanceof MethodInsnNode read)||!read.owner.equals("java/util/List")||!read.name.equals("get")||!read.desc.equals("(I)Ljava/lang/Object;"))continue;
                if(!(next instanceof VarInsnNode store)||store.getOpcode()!=Opcodes.ASTORE)continue;
                Frame<SourceValue> f=analysis[method.instructions.indexOf(read)];
                if(f==null||f.getStackSize()<2)continue;
                SourceValue receiver=f.getStack(f.getStackSize()-2);
                if(receiver.insns.size()!=1||!(receiver.insns.iterator().next() instanceof MethodInsnNode source)||!loadedTiles(source))continue;
                int slot=store.var;boolean safe=true,used=false;
                java.util.List<FrameNode> frames=new java.util.ArrayList<>();
                for(int j=0;j<insns.length;j++){
                    Frame<SourceValue> at=analysis[j];if(at==null||slot>=at.getLocals())continue;
                    SourceValue v=at.getLocal(slot);if(v==null||!v.insns.contains(store))continue;
                    if(insns[j] instanceof VarInsnNode load&&load.var==slot&&load.getOpcode()==Opcodes.ALOAD){
                        if(v.insns.size()!=1){safe=false;break;}
                        AbstractInsnNode use=following(load);
                        if(!(use instanceof TypeInsnNode type)||(type.getOpcode()!=Opcodes.INSTANCEOF&&type.getOpcode()!=Opcodes.CHECKCAST)||type.desc.equals(SHIM)){safe=false;break;}
                        used=true;
                    } else if(insns[j] instanceof FrameNode frame){
                        int idx=frameIndex(frame,slot);
                        if(idx>=0&&SHIM.equals(frame.local.get(idx))){if(v.insns.size()!=1){safe=false;break;}frames.add(frame);}
                        else if(idx>=0&&!Opcodes.TOP.equals(frame.local.get(idx))){safe=false;break;}
                    }
                }
                if(!safe||!used)continue;
                cast.desc=NATIVE;
                for(FrameNode frame:frames)frame.local.set(frameIndex(frame,slot),NATIVE);
                if(method.localVariables!=null)for(LocalVariableNode var:method.localVariables)if(var.index==slot&&var.desc.equals("L"+SHIM+";")&&method.instructions.indexOf(var.start)<=i+2&&method.instructions.indexOf(var.end)>i)var.desc="L"+NATIVE+";";
                changed=true;
            }
        }
        return changed;
    }
    private static boolean loadedTiles(MethodInsnNode c){
        return c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.name.equals("getLoadedTileEntityList")&&c.desc.equals("(L"+WORLD+";)Ljava/util/List;");
    }
    private static AbstractInsnNode previous(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode following(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static int frameIndex(FrameNode f,int slot){
        if(f.local==null)return -1;
        int n=0;for(int i=0;i<f.local.size();i++){if(n==slot)return i;Object value=f.local.get(i);n+=(value==Opcodes.LONG||value==Opcodes.DOUBLE)?2:1;}
        return -1;
    }
}
