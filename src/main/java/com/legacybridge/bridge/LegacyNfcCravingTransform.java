package com.legacybridge.bridge;
import java.util.Set;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyNfcCravingTransform {
    private static final String ROOT="net/newfrontiercraft/nfc/";
    private static final String CRAVING=ROOT+"utils/entity/CravingBeing";
    private static final String PLAYER="net/minecraft/core/entity/player/Player";
    private static final String HOLDER=ROOT+"mixin/PlayerEntityMixin",INVENTORY=ROOT+"mixin/PlayerInventoryMixin";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyNfcCraving";
    private static final Set<String> CALLERS=Set.of(ROOT+"block/PizzaBlock",ROOT+"item/CravedFoodItem",ROOT+"item/StrangeStewItem",ROOT+"item/HardeningFungusItem",ROOT+"item/CheeseResonatorItem",INVENTORY);
    private LegacyNfcCravingTransform(){}
    private static void strip(ClassNode n){
        n.visibleAnnotations=null;n.invisibleAnnotations=null;
        for(var f:n.fields){f.visibleAnnotations=null;f.invisibleAnnotations=null;}
        for(var m:n.methods){m.visibleAnnotations=null;m.invisibleAnnotations=null;}
    }
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);String name=reader.getClassName();if(!HOLDER.equals(name)&&!CALLERS.contains(name))return raw;
        var node=new ClassNode();reader.accept(node,0);
        if(HOLDER.equals(name)){
            strip(node);node.access&=~Opcodes.ACC_ABSTRACT;
            node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE,"ll$player","L"+PLAYER+";",null,null));
            var bind=new MethodNode(Opcodes.ACC_PUBLIC,"ll$bindPlayer","(L"+PLAYER+";)V",null,null);
            bind.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));bind.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
            bind.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD,name,"ll$player","L"+PLAYER+";"));bind.instructions.add(new InsnNode(Opcodes.RETURN));node.methods.add(bind);
            int messages=0,callbacks=0;
            for(var method:node.methods){
                if(method.name.equals("method_490")&&method.desc.equals("(Ljava/lang/String;)V")&&(method.access&Opcodes.ACC_ABSTRACT)!=0){
                    messages++;method.access&=~Opcodes.ACC_ABSTRACT;
                    method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));method.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,name,"ll$player","L"+PLAYER+";"));
                    method.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyNfcCravingMessages","send","(L"+PLAYER+";Ljava/lang/String;)V",false));method.instructions.add(new InsnNode(Opcodes.RETURN));
                }
                if(Set.of("craveTicking","readCraves","writeCraves").contains(method.name)){method.access=(method.access&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;callbacks++;}
            }
            if(messages!=1||callbacks!=3)throw new IllegalStateException("Unexpected NFC original player craving callbacks");
        }else{
            if(INVENTORY.equals(name))strip(node);
            int checks=0,casts=0,chat=0;
            for(var method:node.methods){
                if(INVENTORY.equals(name)&&method.name.equals("inspectForStrangeTraits"))method.access=(method.access&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;
                for(var i:method.instructions.toArray()){
                    if(i instanceof TypeInsnNode type&&type.desc.equals(CRAVING)){
                        if(i.getOpcode()==Opcodes.INSTANCEOF){
                            checks++;method.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"has","(Ljava/lang/Object;)Z",false));
                        }else if(i.getOpcode()==Opcodes.CHECKCAST){
                            casts++;method.instructions.insertBefore(i,new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"holder","(Ljava/lang/Object;)Ljava/lang/Object;",false));
                        }
                    }else if(i instanceof MethodInsnNode call&&call.owner.equals(PLAYER)&&call.name.equals("setNickname")&&call.desc.equals("(Ljava/lang/String;)V")){
                        chat++;method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyNfcCravingMessages","send","(L"+PLAYER+";Ljava/lang/String;)V",false));
                    }
                }
            }
            int expectedMessages=INVENTORY.equals(name)?2:(name.equals(ROOT+"item/HardeningFungusItem")||name.equals(ROOT+"item/CheeseResonatorItem"))?1:0;
            if(checks!=1||casts!=1||chat!=expectedMessages)throw new IllegalStateException("Unexpected NFC original craving caller "+name+" "+checks+"/"+casts+"/"+chat);
        }
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
