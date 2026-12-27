package com.legacybridge.bridge;
import com.legacybridge.Logger;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;



final class Legacy73UnusedShadow {
    private static final String SHADOW="Lorg/spongepowered/asm/mixin/Shadow;";
    private record Sig(String name,String desc){}
    private record Actual(Set<Sig> methods,boolean complete){}
    private static List<AnnotationNode> annos(MethodNode m){
        List<AnnotationNode> a=new ArrayList<>();
        if(m.visibleAnnotations!=null)a.addAll(m.visibleAnnotations);
        if(m.invisibleAnnotations!=null)a.addAll(m.invisibleAnnotations);
        return a;
    }
    private static boolean eligible(MethodNode m){
        if((m.access&Opcodes.ACC_ABSTRACT)==0||m.instructions.size()!=0||m.name.startsWith("<"))return false;
        boolean shadow=false;
        for(AnnotationNode a:annos(m)){
            if(a.desc.equals(SHADOW)){
                shadow=true;
                if(a.values!=null)for(int i=0;i<a.values.size();i+=2)
                    if(!"remap".equals(a.values.get(i)))return false;
            }else if(a.desc.startsWith("Lorg/spongepowered/asm/mixin/"))return false;
        }
        return shadow;
    }
    private static void references(Object value,Set<Sig> used,Map<String,Set<Sig>> refsByOwner){
        if(value instanceof Handle h&&h.getTag()>=Opcodes.H_INVOKEVIRTUAL){
            Sig sig=new Sig(h.getName(),h.getDesc());used.add(sig);refsByOwner.computeIfAbsent(h.getOwner(),k->new HashSet<>()).add(sig);
        }
        else if(value instanceof ConstantDynamic c){
            references(c.getBootstrapMethod(),used,refsByOwner);
            for(int i=0;i<c.getBootstrapMethodArgumentCount();i++)references(c.getBootstrapMethodArgument(i),used,refsByOwner);
        }
    }
    private static Actual actual(String root){
        Set<Sig> methods=new HashSet<>();Set<String> seen=new HashSet<>();Deque<String> pending=new ArrayDeque<>();pending.add(root);
        try{
            while(!pending.isEmpty()){
                String name=pending.removeFirst();
                if(!seen.add(name))continue;
                if(seen.size()>64)return new Actual(methods,false);
                byte[] raw=LegacyBTA73Bridge.readEngineClass(name);
                if(raw==null)return new Actual(methods,false);
                ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                for(MethodNode m:cn.methods)methods.add(new Sig(m.name,m.desc));
                if(cn.superName!=null)pending.add(cn.superName);
                pending.addAll(cn.interfaces);
            }
            return new Actual(methods,true);
        }catch(Exception|LinkageError failure){return new Actual(methods,false);}
    }
    static void apply(String mod,Map<String,byte[]> classes){
        Map<String,ClassNode> nodes=new LinkedHashMap<>();Map<String,Set<Sig>> localRefs=new HashMap<>(),refsByOwner=new HashMap<>();
        try{
            for(var e:classes.entrySet()){
                ClassNode cn=new ClassNode();new ClassReader(e.getValue()).accept(cn,0);nodes.put(e.getKey(),cn);
                Set<Sig> used=localRefs.computeIfAbsent(cn.name,k->new HashSet<>());
                for(MethodNode m:cn.methods)for(AbstractInsnNode in:m.instructions){
                    if(in instanceof MethodInsnNode call){
                        Sig sig=new Sig(call.name,call.desc);used.add(sig);refsByOwner.computeIfAbsent(call.owner,k->new HashSet<>()).add(sig);
                    }
                    else if(in instanceof LdcInsnNode ld)references(ld.cst,used,refsByOwner);
                    else if(in instanceof InvokeDynamicInsnNode indy){
                        references(indy.bsm,used,refsByOwner);
                        for(Object a:indy.bsmArgs)references(a,used,refsByOwner);
                    }
                }
            }
        }catch(RuntimeException invalid){return;}
        Map<String,Actual> hierarchy=new HashMap<>();
        for(var e:nodes.entrySet()){
            ClassNode cn=e.getValue();List<String> targets=MixinRemap73.mixinTargets(cn);
            if(targets.isEmpty()||targets.stream().anyMatch(t->!t.startsWith("net/minecraft/")))continue;
            List<Actual> all=new ArrayList<>();
            for(String target:targets)all.add(hierarchy.computeIfAbsent(target,Legacy73UnusedShadow::actual));
            if(all.stream().anyMatch(a->!a.complete))continue;
            List<MethodNode> drop=new ArrayList<>();
            for(MethodNode m:cn.methods){
                if(!eligible(m))continue;
                Sig sig=new Sig(m.name,m.desc);
                String actualName=m.name.startsWith("shadow$")?m.name.substring(7):m.name;
                Sig nativeSig=new Sig(actualName,m.desc);
                Set<Sig> local=localRefs.getOrDefault(cn.name,Set.of());
                if(local.contains(sig)||local.contains(nativeSig))continue;
                boolean external=false;
                for(var ref:refsByOwner.entrySet()){
                    String current=ref.getKey();Set<String> seen=new HashSet<>();
                    while(current!=null&&seen.add(current)){
                        if(current.equals(cn.name)){
                            if(ref.getValue().contains(sig)||ref.getValue().contains(nativeSig))external=true;
                            break;
                        }
                        ClassNode owner=nodes.get(current);current=owner==null?null:owner.superName;
                    }
                    if(external)break;
                }
                if(external)continue;
                if(all.stream().anyMatch(a->a.methods.contains(nativeSig)))continue;
                drop.add(m);
            }
            if(drop.isEmpty())continue;
            cn.methods.removeAll(drop);
            ClassWriter cw=new ClassWriter(0);cn.accept(cw);classes.put(e.getKey(),cw.toByteArray());
            Logger.info("[bta73] "+mod+" removed proven unused missing abstract shadows "+cn.name+" "+drop.stream().map(m->m.name+m.desc).toList());
        }
    }
}
