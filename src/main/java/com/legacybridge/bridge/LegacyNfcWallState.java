package com.legacybridge.bridge;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcWallState {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/block/WallBlock",SELF="com/legacybridge/bridge/LegacyNfcWallState",ACCESS="net/minecraft/src/IBlockAccess";
    private static final Map<Block,Integer> WRENCHED=new WeakHashMap<>();
    private LegacyNfcWallState(){}
    private static synchronized int ordinal(Block block){return WRENCHED.computeIfAbsent(block,b->{var states=LegacyStationState.modelStates(b);for(int i=0;i<states.size();i++)if("true".equals(states.get(i).get("wrenched")))return i;return -1;});}
    public static boolean wrenched(Block block,IBlockAccess source,int x,int y,int z){
        int raw; if(source instanceof WorldSource world)raw=world.getBlockData(new TilePos(x,y,z));else if(source instanceof com.legacybridge.LegacyWorldSourceAccess view)raw=view.rawBlockData(x,y,z);else{int m=source.getBlockMetadata(x,y,z);return m==2||m==4;}
        int ordinal=ordinal(block);if(ordinal<0){int m=source.getBlockMetadata(x,y,z);return m==2||m==4;}
        return raw>>>4==ordinal;
    }
    public static byte[] transform(byte[] raw){var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;var node=new ClassNode();reader.accept(node,0);int count=0;
        for(var m:node.methods)if(m.name.equals("setBlockBoundsBasedOnState")&&m.desc.equals("(L"+ACCESS+";III)V")){
            int comparisons=0;boolean two=false,four=false;VarInsnNode target=null;
            for(var i:m.instructions.toArray()){
                if(i instanceof MethodInsnNode c&&c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.name.equals("getBlockMetadataViaIBlockAccess"))comparisons++;
                if(i.getOpcode()==Opcodes.ICONST_2)two=true;if(i.getOpcode()==Opcodes.ICONST_4)four=true;
                if(i instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ISTORE&&v.var==5){target=v;break;}
            }
            if(target==null||comparisons!=2||!two||!four)throw new IllegalStateException("Original NFC wall material/state predicate changed");
            InsnList patch=new InsnList();patch.add(new VarInsnNode(Opcodes.ALOAD,0));patch.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=4;i++)patch.add(new VarInsnNode(Opcodes.ILOAD,i));patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"wrenched","(Lnet/minecraft/src/Block;L"+ACCESS+";III)Z",false));patch.add(new VarInsnNode(Opcodes.ISTORE,5));m.instructions.insert(target,patch);count++;
        }
        if(count!=1)throw new IllegalStateException("Expected one original NFC wall bounds callback");var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
