package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.List;





public final class LegacyFoodiesLootTransform {
    private static final String P="io/github/sayuzaur/foodies/mixin/";
    private static final String MOB="net/minecraft/core/entity/Mob";
    private static final String CALLBACK="org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
    private static final String BRIDGE="com/legacybridge/LegacyFoodiesLoot";
    private LegacyFoodiesLootTransform(){}
    public static byte[] transform(byte[] bytes){
        ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);
        int expectedRandom,expectedCancel,expectedShadow;
        switch(c.name){
            case P+"LivingEntityMixin"->{expectedRandom=10;expectedCancel=3;expectedShadow=0;}
            case P+"SheepEntityMixin"->{expectedRandom=1;expectedCancel=1;expectedShadow=1;}
            case P+"SquidEntityMixin"->{expectedRandom=3;expectedCancel=1;expectedShadow=0;}
            default->{return bytes;}
        }
        MethodNode target=null;for(MethodNode m:c.methods)if(m.name.equals("dropItems")&&m.desc.equals("(L"+CALLBACK+";)V")){
            if(target!=null||m.access!=Opcodes.ACC_PRIVATE)throw new IllegalStateException("Unexpected original Foodies loot signature "+c.name);target=m;
        }
        if(target==null)throw new IllegalStateException("Original Foodies loot callback missing "+c.name);
        int random=0,cancels=0,shadow=0;
        for(AbstractInsnNode insn:target.instructions.toArray()){
            if(insn instanceof FieldInsnNode f&&f.owner.equals(c.name)){
                if(f.getOpcode()!=Opcodes.GETFIELD||!f.name.equals("random")||!f.desc.equals("Ljava/util/Random;"))throw new IllegalStateException("Unexpected source mixin field "+f.name);
                target.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"random","(L"+MOB+";)Ljava/util/Random;",false));random++;
            }else if(insn instanceof MethodInsnNode m){
                if(m.owner.equals(c.name)){
                    if(m.getOpcode()!=Opcodes.INVOKEVIRTUAL||!m.name.equals("method_2047")||!m.desc.equals("()I"))throw new IllegalStateException("Unexpected source mixin shadow "+m.name);
                    target.instructions.set(m,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","getFleeceColor","(Ljava/lang/Object;)I",false));shadow++;
                }else if(m.owner.equals(CALLBACK)&&m.name.equals("cancel")&&m.desc.equals("()V"))cancels++;
            }else if(insn instanceof FrameNode frame){replace(frame.local,c.name);replace(frame.stack,c.name);}
        }
        if(random!=expectedRandom||cancels!=expectedCancel||shadow!=expectedShadow)throw new IllegalStateException("Unexpected exact Foodies loot callback shape "+c.name+" RNG="+random+" cancel="+cancels+" shadow="+shadow);
        target.access=Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC;target.name="lb$nativeDropItems";target.desc="(L"+MOB+";L"+CALLBACK+";)V";
        target.signature=null;target.parameters=null;target.visibleAnnotations=null;target.invisibleAnnotations=null;
        target.visibleParameterAnnotations=null;target.invisibleParameterAnnotations=null;target.visibleAnnotableParameterCount=0;target.invisibleAnnotableParameterCount=0;
        if(target.localVariables!=null)for(var v:target.localVariables)if(v.index==0&&v.desc.equals("L"+c.name+";")){v.name="mob";v.desc="L"+MOB+";";v.signature=null;}
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
    private static void replace(List<Object> values,String source){if(values!=null)for(int i=0;i<values.size();i++)if(source.equals(values.get(i)))values.set(i,MOB);}
}
