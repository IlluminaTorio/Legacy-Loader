package com.legacybridge.bridge;

import java.lang.reflect.Field;
import net.minecraft.core.item.Item;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.util.helper.Side;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public final class LegacyItemDirectionAbi73 {
    private static final String DIR="net/minecraft/core/util/helper/Direction";
    private static final String SIDE="net/minecraft/core/util/helper/Side";
    private static final String ITEM="net/minecraft/core/item/Item";
    private static final String NS="Lnet/minecraft/core/util/collection/NamespaceID;";
    private static final String OWNER="com/legacybridge/bridge/LegacyItemDirectionAbi73";
    private static final Field KEY=keyField();
    private LegacyItemDirectionAbi73() {}
    private static Field keyField() {
        try { Field f=Item.class.getDeclaredField("key"); f.setAccessible(true); return f; }
        catch(ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
    }
    public static String initialKey(NamespaceID id) { return id.namespace()+"."+id.value(); }
    public static Item setKey(Item item,String name) {
        String old=item.getKey(), key="item."+name;
        try { KEY.set(item,key); } catch(IllegalAccessException e) { throw new IllegalStateException(e); }
        if(old!=null && item.namespaceID!=null && old.equals("item."+initialKey(item.namespaceID)) && Item.nameToIdMap.containsKey(old) && Item.nameToIdMap.getInt(old)==item.id)
            Item.nameToIdMap.removeInt(old);
        Item.nameToIdMap.put(key,item.id);
        return item;
    }
    public static int directionId(Direction direction) { return direction==Direction.NONE?-1:direction.id; }
    public static Direction directionById(int id) { return id>=0&&id<Direction.all.length?Direction.all[id]:Direction.NONE; }
    public static int sideId(Side side) { return side==Side.NONE?-1:side.id; }
    static boolean adapt(MethodNode mn, AbstractInsnNode insn) {
        if(insn instanceof FieldInsnNode f && f.getOpcode()==Opcodes.GETSTATIC && f.owner.equals(DIR) && f.desc.equals("[L"+DIR+";")) {
            if(f.name.equals("directions")) { f.name="all"; return true; }
            if(f.name.equals("horizontalDirections")) { f.name="horizontal"; return true; }
        }
        if(!(insn instanceof MethodInsnNode m)) return false;
        if(m.owner.equals(ITEM)&&m.name.equals("<init>")&&m.getOpcode()==Opcodes.INVOKESPECIAL&&m.desc.equals("("+NS+"I)V")) {
            int id=mn.maxLocals++;
            InsnList pre=new InsnList();
            pre.add(new VarInsnNode(Opcodes.ISTORE,id));
            pre.add(new InsnNode(Opcodes.DUP));
            pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"initialKey","("+NS+")Ljava/lang/String;",false));
            pre.add(new VarInsnNode(Opcodes.ILOAD,id));
            mn.instructions.insertBefore(m,pre); m.desc="("+NS+"Ljava/lang/String;I)V"; return true;
        }
        if(m.owner.equals(ITEM)&&m.name.equals("setKey")&&m.desc.equals("(Ljava/lang/String;)L"+ITEM+";")&&m.getOpcode()==Opcodes.INVOKEVIRTUAL) {
            m.setOpcode(Opcodes.INVOKESTATIC); m.owner=OWNER; m.desc="(L"+ITEM+";Ljava/lang/String;)L"+ITEM+";"; m.itf=false; return true;
        }
        if(m.owner.equals(DIR)&&m.name.equals("getId")&&m.desc.equals("()I")) {
            m.setOpcode(Opcodes.INVOKESTATIC); m.owner=OWNER; m.name="directionId"; m.desc="(L"+DIR+";)I";m.itf=false;return true;
        }
        if(m.owner.equals(DIR)&&m.name.equals("getDirectionById")&&m.desc.equals("(I)L"+DIR+";")) {
            m.owner=OWNER; m.name="directionById";return true;
        }
        if(m.owner.equals(SIDE)&&m.name.equals("getId")&&m.desc.equals("()I")) {
            m.setOpcode(Opcodes.INVOKESTATIC);m.owner=OWNER;m.name="sideId";m.desc="(L"+SIDE+";)I";m.itf=false;return true;
        }
        return false;
    }
}
