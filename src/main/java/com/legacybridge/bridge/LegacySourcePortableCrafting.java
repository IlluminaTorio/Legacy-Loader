package com.legacybridge.bridge;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacySourcePortableCrafting {
    private static final String MENU="me/alphamode/portabletables/tables/menus/PortableCraftingMenu";
    private static final String PLAYER="Lnet/minecraft/core/entity/player/Player;";
    private LegacySourcePortableCrafting(){}
    public static byte[] transform(byte[] bytes){
        ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);
        if(n.name.equals("me/alphamode/portabletables/client/PortableTablesClient"))return keys(n,bytes);
        if(n.name.equals("me/alphamode/portabletables/tables/PortableFurnace")||n.name.equals("me/alphamode/portabletables/tables/menus/PortableFurnaceMenu"))return furnace(n,bytes);
        if(!n.name.equals(MENU))return bytes;
        MethodNode open=null,predicate=null;
        for(MethodNode m:n.methods){
            if(m.name.equals("openTable")&&m.desc.equals("("+PLAYER+"Ljava/lang/Void;)V")&&(m.access&Opcodes.ACC_STATIC)!=0)open=m;
            if(m.name.equals("isUsableByPlayer")&&m.desc.equals("("+PLAYER+")Z")&&(m.access&Opcodes.ACC_STATIC)==0)predicate=m;
            if(m.name.equals("lb$portableValid"))return bytes;
        }
        if(open==null||predicate==null)return bytes;
        List<AbstractInsnNode> code=new ArrayList<>();for(AbstractInsnNode i:open.instructions)if(i.getOpcode()>=0)code.add(i);
        if(code.size()!=5||!(code.get(0) instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ALOAD||v.var!=0||
           !(code.get(1) instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("me/alphamode/portabletables/tables/AllTables")||!f.name.equals("CRAFTING")||
           code.get(2).getOpcode()!=Opcodes.ACONST_NULL||!(code.get(3) instanceof MethodInsnNode c)||c.getOpcode()!=Opcodes.INVOKEVIRTUAL||!c.owner.equals("net/minecraft/core/entity/player/Player")||!c.name.equals("openPortableTable")||!c.desc.equals("(Lme/alphamode/portabletables/tables/AllTables;Ljava/lang/Object;)V")||code.get(4).getOpcode()!=Opcodes.RETURN)return bytes;
        for(AbstractInsnNode i:predicate.instructions)if(i instanceof VarInsnNode local&&local.var!=1||i instanceof IincInsnNode||i instanceof FrameNode frame&&frame.type!=Opcodes.F_SAME&&frame.type!=Opcodes.F_SAME1)return bytes;
        MethodNode valid=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$portableValid",predicate.desc,null,null);
        predicate.accept(valid);
        for(AbstractInsnNode i:valid.instructions)if(i instanceof VarInsnNode local)local.var=0;
        valid.localVariables=null;valid.maxLocals=1;n.methods.add(valid);
        open.instructions.clear();open.tryCatchBlocks.clear();open.localVariables=null;
        open.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));open.instructions.add(new LdcInsnNode(Type.getObjectType(n.name)));
        open.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPortableWorkbench","openSourceCrafting","("+PLAYER+"Ljava/lang/Class;)V",false));open.instructions.add(new InsnNode(Opcodes.RETURN));open.maxStack=2;
        ClassWriter writer=new ClassWriter(0);n.accept(writer);return writer.toByteArray();
    }
    private static byte[] keys(ClassNode n,byte[] original){
        final String tables="me/alphamode/portabletables/tables/AllTables",ext="me/alphamode/portabletables/ext/ItemInstanceExt";
        MethodNode target=null;
        for(MethodNode m:n.methods)if(m.name.equals("handleKeybinds")&&m.desc.equals("(Lnet/modificationstation/stationapi/api/client/event/keyboard/KeyStateChangedEvent;)V"))target=m;
        if(target==null)return original;
        List<AbstractInsnNode> code=new ArrayList<>();for(AbstractInsnNode insn:target.instructions)if(insn.getOpcode()>=0)code.add(insn);
        int craft=-1,furnace=-1;
        for(int i=0;i<code.size();i++)if(code.get(i) instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("net/minecraft/core/entity/player/Player")&&c.name.equals("openPortableTable")&&c.desc.equals("(L"+tables+";Ljava/lang/Object;)V")){
            if(i>=2&&code.get(i-2) instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(tables)&&f.name.equals("CRAFTING")&&f.desc.equals("L"+tables+";")&&code.get(i-1).getOpcode()==Opcodes.ACONST_NULL){if(craft>=0)return original;craft=i;}
            else if(i>=4&&code.get(i-4) instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(tables)&&f.name.equals("FURNACE")&&f.desc.equals("L"+tables+";")
                &&code.get(i-3) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==3
                &&code.get(i-2) instanceof TypeInsnNode cast&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals(ext)
                &&code.get(i-1) instanceof MethodInsnNode get&&get.getOpcode()==Opcodes.INVOKEINTERFACE&&get.owner.equals(ext)&&get.name.equals("pt$getFurnaceOrCreate")&&get.desc.equals("()Lnet/minecraft/core/block/entity/TileEntityFurnace;")){if(furnace>=0)return original;furnace=i;}
            else return original;
        }
        if(craft<0||furnace<0)return original;
        target.instructions.remove(code.get(craft-2));
        target.instructions.set(code.get(craft),new MethodInsnNode(Opcodes.INVOKESTATIC,"me/alphamode/portabletables/tables/menus/PortableCraftingMenu","openTable","("+PLAYER+"Ljava/lang/Void;)V",false));
        target.instructions.remove(code.get(furnace-4));target.instructions.remove(code.get(furnace-2));target.instructions.remove(code.get(furnace-1));
        target.instructions.set(code.get(furnace),new MethodInsnNode(Opcodes.INVOKESTATIC,"me/alphamode/portabletables/tables/menus/PortableFurnaceMenu","openTable","("+PLAYER+"Lnet/minecraft/src/ItemStack;)V",false));
        ClassWriter writer=new ClassWriter(0);n.accept(writer);return writer.toByteArray();
    }
    private static byte[] furnace(ClassNode n,byte[] original){
        final String stack="Lnet/minecraft/src/ItemStack;",world="Lnet/minecraft/core/world/World;",entity="Lnet/minecraft/core/entity/Entity;";
        boolean tick=n.name.endsWith("/PortableFurnace");String name=tick?"onUpdate":"openTable",desc=tick?"("+stack+world+entity+"IZ)V":"("+PLAYER+stack+")V";
        MethodNode target=null;for(MethodNode m:n.methods)if(m.name.equals(name)&&m.desc.equals(desc)){target=m;break;}
        if(target==null)return original;
        boolean sourceInterface=false,sourceEndpoint=false;
        for(AbstractInsnNode insn:target.instructions)if(insn instanceof MethodInsnNode call){
            if(call.getOpcode()==Opcodes.INVOKEINTERFACE&&call.owner.equals("me/alphamode/portabletables/ext/ItemInstanceExt")&&call.name.equals("pt$getFurnaceOrCreate")&&call.desc.equals("()Lnet/minecraft/core/block/entity/TileEntityFurnace;"))sourceInterface=true;
            if(tick&&call.owner.equals("net/minecraft/core/block/entity/TileEntityFurnace")&&call.name.equals("tick")&&call.desc.equals("()V")||!tick&&call.owner.equals("net/minecraft/core/entity/player/Player")&&call.name.equals("openPortableTable")&&call.desc.equals("(Lme/alphamode/portabletables/tables/AllTables;Ljava/lang/Object;)V"))sourceEndpoint=true;
        }
        if(!sourceInterface||!sourceEndpoint)return original;
        target.instructions.clear();target.tryCatchBlocks.clear();target.localVariables=null;
        if(tick){for(int i=1;i<=3;i++)target.instructions.add(new VarInsnNode(Opcodes.ALOAD,i));}
        else {target.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));target.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));}
        target.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyDetachedFurnace",tick?"tick":"open",tick?"("+stack+world+entity+")V":desc,false));
        target.instructions.add(new InsnNode(Opcodes.RETURN));target.maxStack=tick?3:2;
        ClassWriter writer=new ClassWriter(0);n.accept(writer);return writer.toByteArray();
    }
}
