package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class LegacyScopedPresentationTransform {
    private static final String RUNTIME="com/legacybridge/bridge/LegacyScopedPresentationText";
    private record Rule(String sha,String owner,String method,String desc,String kind,String literal,String key,String english,String mode,int count){}
    private static final Map<String,List<Rule>> RULES=load();
    private LegacyScopedPresentationTransform(){}
    private static String decode(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
    private static Map<String,List<Rule>> load(){
        Map<String,List<Rule>> m=new HashMap<>();
        try(var in=LegacyScopedPresentationTransform.class.getResourceAsStream("/legacybridge/scoped-presentation.tsv")){
            if(in==null)return Map.of();
            try(var r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
                for(String l;(l=r.readLine())!=null;){
                    String[] a=l.split("\t",-1);if(a.length!=10)throw new IOException("Malformed scoped presentation rule");
                    Rule rule=new Rule(a[0],a[1],a[2],a[3],a[4],decode(a[5]),a[6],decode(a[7]),a[8],Integer.parseInt(a[9]));
                    m.computeIfAbsent(rule.owner,k->new ArrayList<>()).add(rule);
                }
            }
        }catch(IOException|RuntimeException failure){return Map.of();}
        return Map.copyOf(m);
    }
    private static String sha(byte[] b){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
        catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    static boolean verifiedTooltipOwner(String owner,File jar){
        if(jar==null)return false;
        String internal=owner.replace('.','/');
        List<Rule> rules=RULES.get(internal);if(rules==null)return false;
        boolean eligible=rules.stream().anyMatch(r->r.method.equals("getTooltip")&&(r.mode.equals("literal")||r.mode.equals("dynamic")||r.mode.equals("tooltip")));
        if(!eligible)return false;
        try(ZipFile z=new ZipFile(jar)){
            ZipEntry e=z.getEntry(internal+".class");if(e==null||e.getSize()<0||e.getSize()>1024*1024)return false;
            try(var in=z.getInputStream(e)){return rules.get(0).sha.equals(sha(in.readAllBytes()));}
        }catch(IOException|RuntimeException ex){return false;}
    }
    private static boolean matches(AbstractInsnNode n,Rule r){
        if(r.mode.equals("literal"))return n instanceof LdcInsnNode x&&r.literal.equals(x.cst);
        if(r.mode.equals("dynamic")&&n instanceof InvokeDynamicInsnNode x){
            String kind="indy:"+x.bsm.getName()+":"+x.desc;
            return r.kind.equals(kind)&&x.bsmArgs.length>0&&r.literal.equals(x.bsmArgs[0]);
        }
        if(r.mode.equals("tooltip"))return n.getOpcode()==Opcodes.ARETURN;
        if(r.mode.equals("bnbclient"))return n instanceof MethodInsnNode x&&x.getOpcode()==Opcodes.INVOKEVIRTUAL&&
            x.owner.equals("net/minecraft/class_54")&&x.name.equals("method_490")&&x.desc.equals("(Ljava/lang/String;)V");
        return false;
    }
    private static MethodInsnNode call(String name,String desc){return new MethodInsnNode(Opcodes.INVOKESTATIC,RUNTIME,name,desc,false);}
    public static byte[] transform(byte[] raw,boolean client){
        if(!client)return raw;
        try{
            ClassReader cr=new ClassReader(raw);List<Rule> rules=RULES.get(cr.getClassName());
            if(rules==null||rules.isEmpty()||!rules.get(0).sha.equals(sha(raw)))return raw;
            ClassNode c=new ClassNode();cr.accept(c,0);
            Map<MethodNode,Map<AbstractInsnNode,List<Rule>>> changes=new LinkedHashMap<>();

            for(Rule r:rules){
                var matching=c.methods.stream().filter(m->m.name.equals(r.method)&&m.desc.equals(r.desc)).toList();
                if(matching.size()!=1)return raw;MethodNode m=matching.get(0);
                if(r.mode.equals("bnbclient")&&(m.access&Opcodes.ACC_STATIC)==0)return raw;
                List<AbstractInsnNode> nodes=Arrays.stream(m.instructions.toArray()).filter(n->matches(n,r)).toList();
                if(nodes.size()!=r.count)return raw;
                for(var n:nodes)changes.computeIfAbsent(m,k->new LinkedHashMap<>()).computeIfAbsent(n,k->new ArrayList<>()).add(r);
            }
            for(var item:changes.entrySet())for(var site:item.getValue().entrySet()){
                AbstractInsnNode n=site.getKey();List<Rule> rs=site.getValue();Rule r=rs.get(0);InsnList ins=new InsnList();
                switch(r.mode){
                    case "literal" -> {if(rs.size()!=1)return raw;ins.add(new LdcInsnNode(r.key));ins.add(call("literal","(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"));item.getKey().instructions.insert(n,ins);}
                    case "dynamic" -> {
                        String[] segments=r.literal.split("\u0001",-1);
                        String[] keys=new String[segments.length];Arrays.fill(keys,"");
                        for(Rule x:rs){boolean found=false;for(int j=0;j<segments.length;j++)if(segments[j].equals(x.english)){
                            if(!keys[j].isEmpty()&&!keys[j].equals(x.key))return raw;keys[j]=x.key;found=true;
                        }if(!found)return raw;}
                        ins.add(new LdcInsnNode(r.literal));ins.add(new LdcInsnNode(String.join("\u0000",keys)));ins.add(call("concat","(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"));item.getKey().instructions.insert(n,ins);
                    }
                    case "bnbclient" -> {if(rs.size()!=1)return raw;item.getKey().instructions.set(n,call("bnbClientSend","(Ljava/lang/Object;Ljava/lang/String;)V"));}
                    case "tooltip" -> {if(rs.size()!=1)return raw;ins.add(new LdcInsnNode(r.owner));ins.add(call("tooltip","([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;"));item.getKey().instructions.insertBefore(n,ins);}
                    default -> {return raw;}
                }
            }
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
        }catch(RuntimeException|LinkageError failure){return raw;}
    }
}
