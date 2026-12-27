package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




final class LegacyBTAEarlyStockMixins implements Opcodes {
    private static final String BLOCK="net/minecraft/core/block/Block",LOGIC="net/minecraft/core/block/BlockLogic",MATERIAL="net/minecraft/core/block/material/Material";
    private static final String WORLD="net/minecraft/core/world/World",POS="net/minecraft/core/world/pos/TilePosc",TILE_POS="net/minecraft/core/world/pos/TilePos";
    private static final String PLAYER="net/minecraft/core/entity/player/Player",SIDE="net/minecraft/core/util/helper/Side",ITEM="net/minecraft/core/item/Item",STACK="net/minecraft/core/item/ItemStack";
    private static final String CAUSE="net/minecraft/core/enums/EnumDropCause",TE="net/minecraft/core/block/entity/TileEntity",CIR="org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable";
    private static final String MIXIN="Lorg/spongepowered/asm/mixin/Mixin;",INJECT="Lorg/spongepowered/asm/mixin/injection/Inject;";
    private static final String OLD_DESTROY="(L"+WORLD+";IIIL"+SIDE+";IL"+PLAYER+";L"+ITEM+";)V";
    private static final String NEW_DESTROY="(L"+WORLD+";L"+POS+";L"+SIDE+";IL"+PLAYER+";L"+ITEM+";)V";
    private static final String OLD_BREAK_HANDLER="(L"+WORLD+";L"+CAUSE+";IIIIL"+TE+";L"+CIR+";)V";
    private static final String NEW_BREAK="(L"+WORLD+";L"+CAUSE+";L"+POS+";IL"+TE+";)[L"+STACK+";";


    private static final Map<String,String> STOCK=Map.of("net/minecraft/core/block/BlockRope","net/minecraft/core/block/BlockLogicRope");
    private static AnnotationNode annotation(List<AnnotationNode> list,String name){if(list!=null)for(var a:list)if(a.desc.equals(name))return a;return null;}
    private static AnnotationNode annotation(MethodNode m,String name){var a=annotation(m.visibleAnnotations,name);return a==null?annotation(m.invisibleAnnotations,name):a;}
    private static Object value(AnnotationNode a,String name){if(a==null||a.values==null)return null;for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(name))return a.values.get(i+1);return null;}
    private static boolean exactHead(AnnotationNode a){
        Object methods=value(a,"method"),at=value(a,"at"),cancel=value(a,"cancellable");
        if(!(methods instanceof List<?> names)||!names.equals(List.of("getBreakResult"))||!(at instanceof List<?> ats)||ats.size()!=1||!(ats.get(0) instanceof AnnotationNode point)||!"HEAD".equals(value(point,"value"))||!Boolean.TRUE.equals(cancel))return false;
        if(point.values!=null)for(int i=0;i<point.values.size();i+=2)if(!point.values.get(i).equals("value"))return false;
        if(a.values!=null)for(int i=0;i<a.values.size();i+=2)if(!Set.of("method","at","cancellable").contains(a.values.get(i)))return false;
        return true;
    }
    private static boolean pureCtor(MethodNode ctor){
        if(!ctor.desc.equals("(Ljava/lang/String;IL"+MATERIAL+";)V"))return false;
        List<AbstractInsnNode> code=new ArrayList<>();for(var i:ctor.instructions)if(i.getOpcode()>=0)code.add(i);
        if(code.size()!=6)return false;int[] ops={ALOAD,ALOAD,ILOAD,ALOAD,INVOKESPECIAL,RETURN};for(int i=0;i<6;i++)if(code.get(i).getOpcode()!=ops[i])return false;
        for(int i=0;i<4;i++)if(!(code.get(i) instanceof VarInsnNode v)||v.var!=i)return false;
        return code.get(4) instanceof MethodInsnNode m&&m.owner.equals(BLOCK)&&m.name.equals("<init>")&&m.desc.equals(ctor.desc);
    }
    static byte[] rewrite(byte[] raw){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);if(!BLOCK.equals(cn.superName)||!cn.fields.isEmpty()||!cn.interfaces.isEmpty()||cn.signature!=null)return raw;
        AnnotationNode mixin=annotation(cn.visibleAnnotations,MIXIN);if(mixin==null)mixin=annotation(cn.invisibleAnnotations,MIXIN);
        Object target=value(mixin,"value");if(!(target instanceof List<?> targets)||targets.size()!=1||!(targets.get(0) instanceof Type oldType))return raw;
        String stock=STOCK.get(oldType.getInternalName());if(stock==null||value(mixin,"targets")!=null)return raw;
        MethodNode ctor=null,destroy=null,handler=null;
        for(MethodNode m:cn.methods){
            if(m.name.equals("<init>")){if(ctor!=null||!pureCtor(m))return raw;ctor=m;continue;}
            if(m.name.equals("onBlockDestroyedByPlayer")&&m.desc.equals(OLD_DESTROY)){if(destroy!=null||(m.access&(ACC_PRIVATE|ACC_STATIC|ACC_ABSTRACT))!=0)return raw;destroy=m;}
            else if(annotation(m,INJECT)!=null){if(handler!=null||!m.desc.equals(OLD_BREAK_HANDLER)||!exactHead(annotation(m,INJECT))||(m.access&ACC_PRIVATE)==0||(m.access&ACC_STATIC)!=0)return raw;handler=m;}
            else if((m.access&ACC_PRIVATE)==0||(m.access&(ACC_STATIC|ACC_ABSTRACT))!=0)return raw;


            for(List<AnnotationNode> list:Arrays.asList(m.visibleAnnotations,m.invisibleAnnotations))if(list!=null)for(var a:list){
                if(a.desc.startsWith("Lorg/spongepowered/asm/mixin/")&&!(m==handler&&a.desc.equals(INJECT)))return raw;
            }
            for(var insn:m.instructions){


                if(insn instanceof FieldInsnNode f){
                    if(f.owner.equals(oldType.getInternalName())||f.owner.equals(cn.name)&&(f.getOpcode()==GETFIELD||f.getOpcode()==PUTFIELD))return raw;
                    if(f.owner.equals(BLOCK)&&f.getOpcode()!=GETSTATIC){
                        if(f.getOpcode()!=GETFIELD||!f.name.equals("id")||!f.desc.equals("I"))return raw;
                        AbstractInsnNode prior=f.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
                        if(!(prior instanceof FieldInsnNode stockField)||stockField.getOpcode()!=GETSTATIC||!stockField.owner.equals(BLOCK)||!stockField.desc.equals("L"+BLOCK+";"))return raw;
                    }
                }
                if(insn instanceof TypeInsnNode ty&&ty.desc.equals(oldType.getInternalName()))return raw;
                if(insn instanceof MethodInsnNode call){if(call.owner.equals(oldType.getInternalName()))return raw;
                    if(call.owner.equals(BLOCK)&&!(m==destroy&&call.getOpcode()==INVOKESPECIAL&&call.name.equals("onBlockDestroyedByPlayer")&&call.desc.equals(OLD_DESTROY)))return raw;}
            }
        }
        if(ctor==null||destroy==null||handler==null)return raw;
        String helper="legacybridge$earlyDestroy$"+Integer.toHexString(cn.name.hashCode());
        if(cn.methods.stream().anyMatch(m->m.name.equals(helper)||m.name.equals("onDestroyedByPlayer")||m.name.equals("getBreakResult")))return raw;
        for(int i=0;i<mixin.values.size();i+=2)if(mixin.values.get(i).equals("value"))mixin.values.set(i+1,new ArrayList<>(List.of(Type.getObjectType(stock))));
        cn.superName=LOGIC;
        MethodNode replacement=new MethodNode(ACC_PUBLIC,"<init>","(L"+BLOCK+";L"+MATERIAL+";)V",null,null);
        replacement.instructions.add(new VarInsnNode(ALOAD,0));replacement.instructions.add(new VarInsnNode(ALOAD,1));replacement.instructions.add(new VarInsnNode(ALOAD,2));replacement.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOGIC,"<init>",replacement.desc,false));replacement.instructions.add(new InsnNode(RETURN));cn.methods.remove(ctor);cn.methods.add(replacement);
        destroy.name=helper;destroy.access=(destroy.access&~(ACC_PUBLIC|ACC_PROTECTED))|ACC_PRIVATE;
        for(var insn:destroy.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals(BLOCK)&&call.name.equals("onBlockDestroyedByPlayer")){
            Type[] args=Type.getArgumentTypes(call.desc);int[] slots=new int[args.length];for(int i=0;i<args.length;i++){slots[i]=destroy.maxLocals;destroy.maxLocals+=args[i].getSize();}
            InsnList fix=new InsnList();for(int i=args.length-1;i>=0;i--)fix.add(new VarInsnNode(args[i].getOpcode(ISTORE),slots[i]));
            fix.add(new VarInsnNode(ALOAD,slots[0]));fix.add(new TypeInsnNode(NEW,TILE_POS));fix.add(new InsnNode(DUP));for(int i=1;i<=3;i++)fix.add(new VarInsnNode(ILOAD,slots[i]));fix.add(new MethodInsnNode(INVOKESPECIAL,TILE_POS,"<init>","(III)V",false));for(int i=4;i<args.length;i++)fix.add(new VarInsnNode(args[i].getOpcode(ILOAD),slots[i]));destroy.instructions.insertBefore(call,fix);call.owner=LOGIC;call.name="onDestroyedByPlayer";call.desc=NEW_DESTROY;
        }
        MethodNode d=new MethodNode(ACC_PUBLIC,"onDestroyedByPlayer",NEW_DESTROY,null,null);
        d.instructions.add(new VarInsnNode(ALOAD,0));d.instructions.add(new VarInsnNode(ALOAD,1));coords(d.instructions,2);d.instructions.add(new VarInsnNode(ALOAD,3));d.instructions.add(new VarInsnNode(ILOAD,4));d.instructions.add(new VarInsnNode(ALOAD,5));d.instructions.add(new VarInsnNode(ALOAD,6));d.instructions.add(new MethodInsnNode(INVOKESPECIAL,cn.name,helper,OLD_DESTROY,false));d.instructions.add(new InsnNode(RETURN));cn.methods.add(d);
        if(handler.visibleAnnotations!=null)handler.visibleAnnotations.removeIf(a->a.desc.equals(INJECT));if(handler.invisibleAnnotations!=null)handler.invisibleAnnotations.removeIf(a->a.desc.equals(INJECT));
        MethodNode b=new MethodNode(ACC_PUBLIC,"getBreakResult",NEW_BREAK,null,null);InsnList x=b.instructions;LabelNode original=new LabelNode();
        x.add(new TypeInsnNode(NEW,CIR));x.add(new InsnNode(DUP));x.add(new LdcInsnNode("getBreakResult"));x.add(new InsnNode(ICONST_1));x.add(new MethodInsnNode(INVOKESPECIAL,CIR,"<init>","(Ljava/lang/String;Z)V",false));x.add(new VarInsnNode(ASTORE,6));
        x.add(new VarInsnNode(ALOAD,0));x.add(new VarInsnNode(ALOAD,1));x.add(new VarInsnNode(ALOAD,2));coords(x,3);x.add(new VarInsnNode(ILOAD,4));x.add(new VarInsnNode(ALOAD,5));x.add(new VarInsnNode(ALOAD,6));x.add(new MethodInsnNode(INVOKESPECIAL,cn.name,handler.name,OLD_BREAK_HANDLER,false));
        x.add(new VarInsnNode(ALOAD,6));x.add(new MethodInsnNode(INVOKEVIRTUAL,CIR,"isCancelled","()Z",false));x.add(new JumpInsnNode(IFEQ,original));x.add(new VarInsnNode(ALOAD,6));x.add(new MethodInsnNode(INVOKEVIRTUAL,CIR,"getReturnValue","()Ljava/lang/Object;",false));x.add(new TypeInsnNode(CHECKCAST,"[L"+STACK+";"));x.add(new InsnNode(ARETURN));
        x.add(original);x.add(new FrameNode(F_APPEND,1,new Object[]{CIR},0,null));x.add(new VarInsnNode(ALOAD,0));x.add(new VarInsnNode(ALOAD,1));x.add(new VarInsnNode(ALOAD,2));x.add(new VarInsnNode(ALOAD,3));x.add(new VarInsnNode(ILOAD,4));x.add(new VarInsnNode(ALOAD,5));x.add(new MethodInsnNode(INVOKESPECIAL,LOGIC,"getBreakResult",NEW_BREAK,false));x.add(new InsnNode(ARETURN));cn.methods.add(b);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta-early] stock inherited block callbacks adapted: "+cn.name+" -> "+stock);return writer.toByteArray();
    }
    private static void coords(InsnList out,int slot){for(String name:List.of("x","y","z")){out.add(new VarInsnNode(ALOAD,slot));out.add(new MethodInsnNode(INVOKEINTERFACE,POS,name,"()I",true));}}
}
