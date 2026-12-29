package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationOldBlockItemMap {
    private static final String OWNER="net/minecraft/src/ItemBlock";
    private static final String DESC="(Ljava/lang/Object;)Ljava/lang/Object;";
    private static final StackWalker CALLERS=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private LegacyStationOldBlockItemMap(){}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i!=null)i=i.getNext();while(i instanceof LineNumberNode)i=i.getNext();return i;}
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        for(MethodNode m:node.methods)for(AbstractInsnNode i:m.instructions.toArray()){
            if(!(i instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETSTATIC||!field.owner.equals(OWNER)||!field.name.equals("BLOCK_ITEMS")||!field.desc.equals("Ljava/util/Map;"))continue;
            var key=next(field);var op=next(key);
            if(!(key instanceof VarInsnNode local)||local.getOpcode()!=Opcodes.ALOAD||!(op instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEINTERFACE||!call.owner.equals("java/util/Map")||!call.desc.equals(DESC)||(!call.name.equals("get")&&!call.name.equals("remove")))continue;
            m.instructions.remove(field);m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationOldBlockItemMap",call.name,DESC,false));changed=true;
        }
        if(!changed)return raw;var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(w);return w.toByteArray();
    }
    private static Item physical(Block block){
        if(block==null||LegacyStationContent.isAutoItemRegistrationDisabled(block))return null;
        var token=block.asItem();if(token==null)return null;
        var nativeBlock=block.vanillaStatic?com.legacybridge.VanillaBlocks.byLegacyId(block.legacyId):block.handle();
        return nativeBlock instanceof net.minecraft.core.block.Block<?> actual&&token.toCore()!=null&&actual.asItem()==token.toCore()&&net.minecraft.core.item.Item.getItem(token.toCore().id)==token.toCore()?token:null;
    }
    public static Object get(Object key){return key instanceof Block block?physical(block):null;}
    public static Object remove(Object key){
        if(!(key instanceof Block block)||block.vanillaStatic)return null;
        Class<?> caller=CALLERS.getCallerClass();var source=LegacyClassLoader.sharedOrNull();
        if(source==null||caller.getClassLoader()!=source)return null;
        var owner=BridgeRuntime.ownerOfClass(caller.getName());
        if(owner==null||owner!=LegacyStationContent.namedBlockOwner(block)||!"babric".equals(owner.kind))return null;
        Item before=physical(block);LegacyStationContent.disableAutoItemRegistration(block);return before;
    }
}
