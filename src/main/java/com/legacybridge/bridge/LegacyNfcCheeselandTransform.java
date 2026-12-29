package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcCheeselandTransform {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/world/gen/dimension/CheeselandChunkSource";
    private static final String FLAT="net/modificationstation/stationapi/impl/world/chunk/FlattenedChunk";
    private static final String CHUNK="net/minecraft/core/world/chunk/Chunk";
    private static final String WORLD="net/minecraft/core/world/World";
    private static final String STATE="net/modificationstation/stationapi/api/block/BlockState";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyNfcCheeseland";
    private LegacyNfcCheeselandTransform(){}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    private static void replaceFrame(java.util.List<Object> values){if(values!=null)for(int i=0;i<values.size();i++)if(FLAT.equals(values.get(i)))values.set(i,CHUNK);}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,ClassReader.EXPAND_FRAMES);int allocations=0,light=0,stores=0,callbacks=0;
        String oldDesc="(L"+FLAT+";IIIL"+STATE+";)V",desc="(L"+CHUNK+";IIIL"+STATE+";)V";
        for(var m:node.methods){
            if(m.name.equals("setChunkState")&&m.desc.equals(oldDesc)){
                callbacks++;m.desc=desc;m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,5));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"store","(L"+CHUNK+";IIILjava/lang/Object;)V",false));
                m.instructions.add(new InsnNode(Opcodes.RETURN));
                continue;
            }
            if(!m.name.equals("provideChunk")||!m.desc.equals("(II)L"+CHUNK+";"))continue;
            for(var i:m.instructions.toArray()){
                if(i instanceof TypeInsnNode t&&i.getOpcode()==Opcodes.NEW&&t.desc.equals(FLAT)){
                    var dup=next(t);if(dup==null||dup.getOpcode()!=Opcodes.DUP)throw new IllegalStateException("Unexpected NFC source chunk allocation");
                    m.instructions.remove(dup);m.instructions.remove(t);
                }else if(i instanceof MethodInsnNode c){
                    if(c.owner.equals(FLAT)&&c.name.equals("<init>")&&c.desc.equals("(L"+WORLD+";II)V")){
                        allocations++;m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"chunk","(L"+WORLD+";II)L"+CHUNK+";",false));
                    }else if(c.owner.equals(ORIGINAL)&&c.name.equals("setChunkState")&&c.desc.equals(oldDesc)){stores++;c.desc=desc;}
                    else if(c.owner.equals(FLAT)&&c.desc.equals("()V")&&(c.name.equals("recalcHeightmapAndLightmap")||c.name.equals("func_4143_d"))){
                        light++;m.instructions.set(c,new InsnNode(Opcodes.POP));
                    }
                }else if(i instanceof FrameNode frame){replaceFrame(frame.local);replaceFrame(frame.stack);}
            }
            if(m.localVariables!=null)for(var v:m.localVariables)if(v.desc.equals("L"+FLAT+";"))v.desc="L"+CHUNK+";";
        }
        if(allocations!=1||light!=2||stores!=2||callbacks!=1)throw new IllegalStateException("Unreviewed source Cheeseland generator "+allocations+"/"+light+"/"+stores+"/"+callbacks);
        var marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"ll$nativeCheeselandAdapter","()Z",null,null);
        marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));node.methods.add(marker);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
