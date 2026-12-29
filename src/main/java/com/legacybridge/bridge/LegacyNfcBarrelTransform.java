package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcBarrelTransform {
    private static final String BARREL="net/newfrontiercraft/nfc/block/entity/BarrelBlockEntity";
    private static final String OUTPUT="Lnet/newfrontiercraft/nfc/registry/BarrelRecipeOutput;";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyNfcBarrelTransform";
    private static final String PRIOR="ll$priorRecipe";
    private static final String FLUID_HANDLER="net/danygames2014/nyalib/fluid/block/ManagedFluidHandler";
    private static final String INVENTORY="net/danygames2014/nyalib/item/block/ManagedItemHandlerWithInventory";
    private static final String ITEM_SET_DESC="(Lnet/minecraft/src/ItemStack;ILnet/modificationstation/stationapi/api/util/math/Direction;)Z";
    private static final String ITEM_EXTRACT_DESC="(IILnet/modificationstation/stationapi/api/util/math/Direction;)Lnet/minecraft/src/ItemStack;";
    private static final String EXTRACT_DESC="(IILnet/modificationstation/stationapi/api/util/math/Direction;)Lnet/danygames2014/nyalib/fluid/FluidStack;";
    private LegacyNfcBarrelTransform(){}
    public static int progress(Object prior,Object next,int ticks){return next==null||prior!=null&&next!=prior?0:ticks;}
    public static int duration(Object next,int ticks){return next==null?0:ticks;}
    public static boolean dirty(boolean prior,Object result){return prior||result!=null;}
    private static void self(InsnList list){list.add(new VarInsnNode(Opcodes.ALOAD,0));}
    private static void get(InsnList list,String name,String desc){self(list);list.add(new FieldInsnNode(Opcodes.GETFIELD,BARREL,name,desc));}
    private static void put(InsnList list,String name,String desc){list.add(new FieldInsnNode(Opcodes.PUTFIELD,BARREL,name,desc));}
    private static void clear(InsnList list,String name){self(list);list.add(new InsnNode(Opcodes.ACONST_NULL));put(list,name,OUTPUT);}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!BARREL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,0);
        if(node.fields.stream().noneMatch(f->f.name.equals("recipeCache")&&f.desc.equals(OUTPUT)))throw new IllegalStateException("Unexpected NFC barrel recipe cache");
        node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_TRANSIENT|Opcodes.ACC_SYNTHETIC,PRIOR,OUTPUT,null,null));
        int methods=0,returns=0;
        for(var m:node.methods){
            if(!m.name.equals("findAndVerifyRecipe")||!m.desc.equals("()V"))continue;
            methods++;
            var start=new InsnList();self(start);get(start,"recipeCache",OUTPUT);put(start,PRIOR,OUTPUT);clear(start,"recipeCache");m.instructions.insert(start);
            for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){
                var finish=new InsnList();self(finish);get(finish,PRIOR,OUTPUT);get(finish,"recipeCache",OUTPUT);get(finish,"craftTime","I");
                finish.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"progress","(Ljava/lang/Object;Ljava/lang/Object;I)I",false));put(finish,"craftTime","I");
                self(finish);get(finish,"recipeCache",OUTPUT);get(finish,"requiredTime","I");
                finish.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"duration","(Ljava/lang/Object;I)I",false));put(finish,"requiredTime","I");
                clear(finish,PRIOR);m.instructions.insertBefore(i,finish);returns++;
            }
        }
        if(methods!=1||returns!=4)throw new IllegalStateException("Unexpected original NFC barrel recipe verification "+methods+"/"+returns);
        if(!node.interfaces.contains(FLUID_HANDLER)||node.methods.stream().anyMatch(m->m.name.equals("extractFluid")&&m.desc.equals(EXTRACT_DESC)))throw new IllegalStateException("Unexpected NFC barrel fluid interface");
        var extraction=new MethodNode(Opcodes.ACC_PUBLIC,"extractFluid",EXTRACT_DESC,null,null);
        var code=extraction.instructions;self(code);code.add(new VarInsnNode(Opcodes.ILOAD,1));code.add(new VarInsnNode(Opcodes.ILOAD,2));code.add(new VarInsnNode(Opcodes.ALOAD,3));
        code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,FLUID_HANDLER,"extractFluid",EXTRACT_DESC,true));code.add(new VarInsnNode(Opcodes.ASTORE,4));
        self(code);get(code,"requiresUpdate","Z");code.add(new VarInsnNode(Opcodes.ALOAD,4));code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"dirty","(ZLjava/lang/Object;)Z",false));put(code,"requiresUpdate","Z");
        code.add(new VarInsnNode(Opcodes.ALOAD,4));code.add(new InsnNode(Opcodes.ARETURN));node.methods.add(extraction);
        if(!node.interfaces.contains(INVENTORY)||node.methods.stream().anyMatch(m->m.name.equals("setItem")&&m.desc.equals(ITEM_SET_DESC)))throw new IllegalStateException("Unexpected NFC barrel inventory interface");
        var setItem=new MethodNode(Opcodes.ACC_PUBLIC,"setItem",ITEM_SET_DESC,null,null);
        var itemCode=setItem.instructions;self(itemCode);itemCode.add(new VarInsnNode(Opcodes.ALOAD,1));itemCode.add(new VarInsnNode(Opcodes.ILOAD,2));itemCode.add(new VarInsnNode(Opcodes.ALOAD,3));
        itemCode.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,INVENTORY,"setItem",ITEM_SET_DESC,true));itemCode.add(new VarInsnNode(Opcodes.ISTORE,4));
        self(itemCode);get(itemCode,"requiresUpdate","Z");itemCode.add(new VarInsnNode(Opcodes.ILOAD,4));itemCode.add(new InsnNode(Opcodes.IOR));put(itemCode,"requiresUpdate","Z");
        itemCode.add(new VarInsnNode(Opcodes.ILOAD,4));itemCode.add(new InsnNode(Opcodes.IRETURN));node.methods.add(setItem);
        int itemReturns=0;
        for(var m:node.methods)if(m.name.equals("extractItem")&&m.desc.equals(ITEM_EXTRACT_DESC)){
            for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.ARETURN){
                var finish=new InsnList();int local=m.maxLocals;finish.add(new InsnNode(Opcodes.DUP));finish.add(new VarInsnNode(Opcodes.ASTORE,local));
                self(finish);get(finish,"requiresUpdate","Z");finish.add(new VarInsnNode(Opcodes.ALOAD,local));finish.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"dirty","(ZLjava/lang/Object;)Z",false));put(finish,"requiresUpdate","Z");m.instructions.insertBefore(i,finish);itemReturns++;
            }
        }
        if(itemReturns!=1)throw new IllegalStateException("Unexpected original NFC barrel extraction");
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
