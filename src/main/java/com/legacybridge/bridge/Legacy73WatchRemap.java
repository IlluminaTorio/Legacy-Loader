package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import com.legacybridge.Logger;




final class Legacy73WatchRemap {
    private static final String WATCH="net/minecraft/core/world/data/SynchedEntityData";
    private static final String BRIDGE="com/legacybridge/bridge/Legacy73WatchSync";
    private static final String DEFINE="(ILjava/lang/Object;Ljava/lang/Class;)V";
    private static final String SET="(ILjava/lang/Object;)V";
    private static final String GET="(I)I";
    private record Use(MethodNode method,MethodInsnNode call,Integer id,boolean ownIntegerDefine,boolean supported){}
    private record Info(ClassNode node,boolean entityMixin,Set<Integer> constants,List<Use> uses,boolean uncertain){
        Set<Integer> definitions(){
            Set<Integer> out=new HashSet<>();
            for(Use u:uses)if(u.ownIntegerDefine&&u.id!=null)out.add(u.id);
            return out;
        }
    }

    private static Integer literal(AbstractInsnNode insn){
        int op=insn.getOpcode();
        if(op>=Opcodes.ICONST_M1&&op<=Opcodes.ICONST_5)return op-Opcodes.ICONST_0;
        if(insn instanceof IntInsnNode i&&(op==Opcodes.BIPUSH||op==Opcodes.SIPUSH))return i.operand;
        if(insn instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;
        return null;
    }
    private static AbstractInsnNode one(SourceValue v){return v!=null&&v.insns.size()==1?v.insns.iterator().next():null;}
    private static boolean ownsSlotField(FieldNode f){
        int mask=Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_FINAL;
        return (f.access&mask)==mask&&f.name.startsWith("DATA_")&&"I".equals(f.desc)&&f.value instanceof Integer;
    }
    private static boolean watcherCall(MethodInsnNode m){
        return WATCH.equals(m.owner)&&m.getOpcode()==Opcodes.INVOKEVIRTUAL
                &&(m.name.equals("define")||m.name.equals("set")||m.name.startsWith("get")&&m.desc.startsWith("(I)"));
    }
    private static Info inspect(byte[] bytes){
        ClassNode cn=new ClassNode();new ClassReader(bytes).accept(cn,0);
        List<String> targets=MixinRemap73.mixinTargets(cn);
        boolean entityMixin=!targets.isEmpty()&&targets.stream().allMatch(t->t.startsWith("net/minecraft/core/entity/"));
        Set<Integer> constants=new HashSet<>();
        for(FieldNode f:cn.fields)if(ownsSlotField(f))constants.add((Integer)f.value);
        List<Use> uses=new ArrayList<>();boolean uncertain=false;
        for(MethodNode mn:cn.methods){
            boolean any=false;
            for(AbstractInsnNode in:mn.instructions)if(in instanceof MethodInsnNode m&&watcherCall(m)){any=true;break;}
            if(!any)continue;
            try{
                Frame<SourceValue>[] frames=new Analyzer<>(new SourceInterpreter()).analyze(cn.name,mn);
                for(int i=0;i<mn.instructions.size();i++){
                    AbstractInsnNode in=mn.instructions.get(i);
                    if(!(in instanceof MethodInsnNode m)||!watcherCall(m))continue;
                    Frame<SourceValue> frame=frames[i];int count=Type.getArgumentTypes(m.desc).length;
                    if(frame==null||count==0||frame.getStackSize()<count){uncertain=true;continue;}
                    AbstractInsnNode producer=one(frame.getStack(frame.getStackSize()-count));
                    Integer id=producer==null?null:literal(producer);
                    boolean define=m.name.equals("define")&&m.desc.equals(DEFINE);
                    boolean supported=define||m.name.equals("set")&&m.desc.equals(SET)||m.name.equals("getInt")&&m.desc.equals(GET);
                    boolean own=false;
                    if(define){
                        AbstractInsnNode type=one(frame.getStack(frame.getStackSize()-1));
                        own=type instanceof LdcInsnNode l&&Type.getObjectType("java/lang/Integer").equals(l.cst);
                    }
                    if(id==null)uncertain=true;
                    uses.add(new Use(mn,m,id,own,supported));
                }
            }catch(AnalyzerException|RuntimeException ex){uncertain=true;}
        }
        return new Info(cn,entityMixin,constants,uses,uncertain);
    }
    private static String token(String mod,String owner,int slot){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest((mod+"\0"+owner+"\0"+slot).getBytes(StandardCharsets.UTF_8)));}
        catch(Exception impossible){throw new IllegalStateException(impossible);}
    }
    static void apply(String mod,Map<String,byte[]> classes){
        Map<String,Info> infos=new LinkedHashMap<>();
        boolean uncertainExternal=false;
        for(var e:classes.entrySet()){
            try{Info info=inspect(e.getValue());infos.put(e.getKey(),info);if(info.uncertain)uncertainExternal=true;}
            catch(RuntimeException bad){uncertainExternal=true;}
        }
        for(var entry:infos.entrySet()){
            Info info=entry.getValue();Set<Integer> ids=info.definitions();



            if(uncertainExternal||!info.entityMixin||ids.isEmpty()||!info.constants.containsAll(ids))continue;
            boolean safe=true;
            Map<Integer,Integer> defined=new HashMap<>();
            for(Use u:info.uses)if(ids.contains(u.id)){
                if(!u.supported||u.call.name.equals("define")&&!u.ownIntegerDefine){safe=false;break;}
                if(u.ownIntegerDefine)defined.merge(u.id,1,Integer::sum);
            }
            if(defined.values().stream().anyMatch(n->n!=1))safe=false;
            for(Info other:infos.values())if(other!=info){
                Set<Integer> otherDefs=other.definitions();
                for(Use u:other.uses)if(ids.contains(u.id)&&(!otherDefs.contains(u.id)||!other.entityMixin||!other.constants.contains(u.id))){
                    safe=false;break;
                }
                if(!safe)break;
            }
            if(!safe)continue;
            for(Use u:info.uses)if(ids.contains(u.id)){
                u.method.instructions.insertBefore(u.call,new LdcInsnNode(token(mod,info.node.name,u.id)));
                String old=u.call.desc;int end=old.indexOf(')');
                u.call.desc="(L"+WATCH+";"+old.substring(1,end)+"Ljava/lang/String;"+old.substring(end);
                u.call.setOpcode(Opcodes.INVOKESTATIC);u.call.owner=BRIDGE;u.call.itf=false;
            }
            ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            info.node.accept(out);classes.put(entry.getKey(),out.toByteArray());
            Logger.info("[bta73] "+mod+" virtual synchronized integer declarations "+info.node.name+" "+new TreeSet<>(ids));
        }
    }
}
