package com.legacybridge.bridge;
import com.legacybridge.Logger;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;




final class Legacy73UnusedCapture {
    private static final String INJECT="Lorg/spongepowered/asm/mixin/injection/Inject;";
    private static final String CALLBACK="Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;";
    private record Ref(String owner,String name,String desc){}
    private static List<AnnotationNode> annos(MethodNode m){
        List<AnnotationNode> out=new ArrayList<>();
        if(m.visibleAnnotations!=null)out.addAll(m.visibleAnnotations);
        if(m.invisibleAnnotations!=null)out.addAll(m.invisibleAnnotations);
        return out;
    }
    private static Object value(AnnotationNode a,String key){
        if(a.values!=null)for(int i=0;i<a.values.size();i+=2)
            if(key.equals(a.values.get(i)))return a.values.get(i+1);
        return null;
    }
    private static Object only(Object value){return value instanceof List<?> list?list.size()==1?list.get(0):null:value;}
    private static boolean constructorTail(MethodNode m){
        if((m.access&(Opcodes.ACC_STATIC|Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))!=0
                ||m.visibleParameterAnnotations!=null||m.invisibleParameterAnnotations!=null
                ||m.visibleTypeAnnotations!=null||m.invisibleTypeAnnotations!=null
                ||m.visibleLocalVariableAnnotations!=null||m.invisibleLocalVariableAnnotations!=null
                ||!m.tryCatchBlocks.isEmpty())return false;
        for(AnnotationNode a:annos(m))if(INJECT.equals(a.desc)){
            if(!"<init>".equals(only(value(a,"method"))))return false;
            if(value(a,"locals")!=null||Boolean.TRUE.equals(value(a,"cancellable"))||value(a,"slice")!=null)return false;
            Object at=only(value(a,"at"));
            return at instanceof AnnotationNode n&&"TAIL".equals(value(n,"value"));
        }
        return false;
    }
    private static String nativeOnlyConstructor(String owner){
        try{
            byte[] raw=LegacyBTA73Bridge.readEngineClass(owner);
            if(raw==null)return null;
            ClassNode target=new ClassNode();new ClassReader(raw).accept(target,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            String desc=null;
            for(MethodNode m:target.methods)if(m.name.equals("<init>")){
                if(desc!=null)return null;
                desc=m.desc;
            }
            return desc;
        }catch(Exception|LinkageError failure){return null;}
    }
    private static void references(Object value,Set<Ref> refs){
        if(value instanceof Handle h&&h.getTag()>=Opcodes.H_INVOKEVIRTUAL)refs.add(new Ref(h.getOwner(),h.getName(),h.getDesc()));
        else if(value instanceof ConstantDynamic c){
            references(c.getBootstrapMethod(),refs);
            for(int i=0;i<c.getBootstrapMethodArgumentCount();i++)references(c.getBootstrapMethodArgument(i),refs);
        }
    }
    static final class Scan {
        private final Map<String,ClassNode> nodes=new LinkedHashMap<>();
        private final Set<Ref> refs=new HashSet<>();
        private boolean complete=true;
        void invalidate(){complete=false;}
        void accept(ClassNode cn){
            if(!complete)return;
            try{
                if(cn.methods.stream().anyMatch(Legacy73UnusedCapture::constructorTail))nodes.put(cn.name,cn);
                for(MethodNode m:cn.methods)for(AbstractInsnNode in:m.instructions){
                    if(in instanceof MethodInsnNode call)refs.add(new Ref(call.owner,call.name,call.desc));
                    else if(in instanceof LdcInsnNode ld)references(ld.cst,refs);
                    else if(in instanceof InvokeDynamicInsnNode indy){
                        references(indy.bsm,refs);for(Object a:indy.bsmArgs)references(a,refs);
                    }
                }
            }catch(RuntimeException malformed){complete=false;}
        }
        Map<String,byte[]> finish(String mod){
            Map<String,byte[]> changed=new HashMap<>();
            if(complete)apply(mod,nodes,refs,changed);
            nodes.clear();refs.clear();
            return changed;
        }
    }
    private static void apply(String mod,Map<String,ClassNode> nodes,Set<Ref> refs,Map<String,byte[]> classes){
        for(var e:nodes.entrySet()){
            ClassNode cn=e.getValue();List<String> targets=MixinRemap73.mixinTargets(cn);
            if(targets.size()!=1||!targets.get(0).startsWith("net/minecraft/"))continue;
            String targetDesc=nativeOnlyConstructor(targets.get(0));if(targetDesc==null)continue;
            Type[] targetArgs=Type.getArgumentTypes(targetDesc);
            boolean changed=false;
            for(MethodNode m:cn.methods){
                if(!constructorTail(m)||refs.contains(new Ref(cn.name,m.name,m.desc)))continue;
                Type[] args=Type.getArgumentTypes(m.desc);
                if(args.length<2||!CALLBACK.equals(args[args.length-1].getDescriptor())||Type.getReturnType(m.desc).getSort()!=Type.VOID)continue;
                boolean prefix=args.length-1<=targetArgs.length;
                for(int i=0;prefix&&i<args.length-1;i++)prefix=args[i].equals(targetArgs[i]);
                if(prefix)continue;
                int cbSlot=1;for(int i=0;i<args.length-1;i++)cbSlot+=args[i].getSize();
                final int captured=cbSlot-1;String newDesc="("+CALLBACK+")V";
                if(cn.methods.stream().anyMatch(x->x!=m&&x.name.equals(m.name)&&x.desc.equals(newDesc)))continue;
                boolean used=false;
                for(AbstractInsnNode in:m.instructions){
                    if(in instanceof FrameNode||in instanceof JumpInsnNode||in instanceof TableSwitchInsnNode||in instanceof LookupSwitchInsnNode){used=true;break;}
                    int slot=in instanceof VarInsnNode v?v.var:in instanceof IincInsnNode v?v.var:-1;
                    if(slot>=1&&slot<cbSlot){used=true;break;}
                }
                if(used)continue;
                for(AbstractInsnNode in:m.instructions){
                    if(in instanceof VarInsnNode v&&v.var>=cbSlot)v.var-=captured;
                    else if(in instanceof IincInsnNode v&&v.var>=cbSlot)v.var-=captured;
                }
                String old=m.desc;m.desc=newDesc;m.signature=null;m.parameters=null;m.localVariables=null;
                m.visibleAnnotableParameterCount=0;m.invisibleAnnotableParameterCount=0;
                m.maxLocals=Math.max(2,m.maxLocals-captured);changed=true;
                Logger.info("[bta73] "+mod+" removed proven unused changed constructor capture "+cn.name+"."+m.name+old+" -> "+newDesc);
            }
            if(changed){ClassWriter cw=new ClassWriter(0);cn.accept(cw);classes.put(e.getKey(),cw.toByteArray());}
        }
    }
}
