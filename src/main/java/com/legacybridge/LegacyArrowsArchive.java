package com.legacybridge;

import java.util.*;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

                                                                             
                                                                            
                                                                               
                                                                    
public final class LegacyArrowsArchive {
    private final String BOW,ARROW;
    private final boolean combat,plasma;
    private static final String PLAIN_RENDER="com/legacybridge/client/LegacyArrowsRenderer";
    private final Map<String,ClassNode> classes=new HashMap<>();
    private LegacyArrowsArchive(boolean combat,boolean plasma){this.combat=combat;this.plasma=plasma;BOW=plasma?"qz":combat?"LegacyCombatBow":"LegacyArrowsBow";ARROW=plasma?"LegacyPlasmaArrow":combat?"LegacyCombatArrow":"LegacyArrowsProjectile";}
    private static boolean same(ZipFile z,String n,String h)throws Exception{
        var e=z.getEntry(n);return e!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
    }
    public static LegacyArrowsArchive read(ZipFile z){
        try{
            boolean arrows=same(z,"qz.class","d01fdd339cd2fc9712dec786425cda3ecf9edbc34ba8271e9f8159d5a32f8ffc")&&
                same(z,"sl.class","13351a67c6d59bd21532058206724aa239251943cd92dcc57d5747a37d58660f")&&
                same(z,"mod_Arrows.class","437d78c769a007fe8dda1e47690866f8975b61b754245506928ea431b69a4790");
            boolean combat=same(z,"qz.class","ea9f002624a3d2adcce2fa732b51432db01a1ed47f198c34cfbaead4a4303d27")&&
                same(z,"sl.class","4b1350c18cdd8695c6f40de82e80122a12a4c427a8d91658316dac1c081b7c74")&&
                same(z,"mod_combat.class","7e0669a58ffbf30a2f58ff1084958aefa90a954bfb4d98e29cad6d394b79b0ce");
            boolean plasma=same(z,"sl.class","355d26a1d9f824cd0c78bcc28a7a26ff8e32c4906379928c1b3f4ab254edd9c5")&&same(z,"mod_Plasma.class","b2789e5261ead31e7f6af256936e96c104e1f02df1bb8abebac7ad42a98e91d7");
            if(!arrows&&!combat&&!plasma)return null;
            var a=new LegacyArrowsArchive(combat,plasma);var entries=z.entries();
            while(entries.hasMoreElements()) {var e=entries.nextElement();if(!e.getName().endsWith(".class"))continue;
                ClassNode cn=new ClassNode();new ClassReader(LegacyArchiveLayout.readClass(z,e)).accept(cn,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);a.classes.put(cn.name,cn);}
            return a;
        }catch(Exception e){Logger.warn("[Arrows] source archive inspection failed: "+e);return null;}
    }
    public String outputName(String raw){return raw.equals("qz.class")?BOW+".class":raw.equals("sl.class")?ARROW+".class":raw;}
    private String fieldOwner(String owner,String name,String desc){
        for(int i=0;i<32&&owner!=null;i++){
            ClassNode n=classes.get(owner);if(n==null)return null;
            for(FieldNode f:n.fields)if(f.name.equals(name)&&f.desc.equals(desc))return owner;
            owner=n.superName;
        }return null;
    }
    public byte[] transform(byte[] raw){
        ClassReader r=new ClassReader(raw);ClassNode node=new ClassNode();r.accept(node,0);
        if(node.name.equals("mod_Arrows")){
            int shifted=0;
            for(MethodNode m:node.methods)if(m.name.equals("<init>")){
                for(AbstractInsnNode x:m.instructions.toArray())if(x instanceof IntInsnNode v&&v.operand==256&&x.getNext()!=null&&x.getNext().getOpcode()==Opcodes.ISUB&&x.getPrevious() instanceof FieldInsnNode f&&f.owner.equals("mod_Arrows")&&f.name.endsWith("ID")){
                    v.operand=0;shifted++;
                }
                                                                            
                                                                                 
                for(AbstractInsnNode x:m.instructions.toArray())if(x.getOpcode()==Opcodes.RETURN){
                    InsnList p=new InsnList();p.add(new LdcInsnNode(Type.getObjectType("sl")));p.add(new LdcInsnNode("LegacyHomingArrow"));
                    p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","getUniqueEntityId","()I",false));
                    p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","RegisterEntityID","(Ljava/lang/Class;Ljava/lang/String;I)V",false));m.instructions.insertBefore(x,p);
                }
            }
            for(MethodNode m:node.methods)if(m.name.equals("AddRenderer"))for(AbstractInsnNode x:m.instructions.toArray())if(x.getOpcode()==Opcodes.RETURN){
                InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new LdcInsnNode(Type.getObjectType("sl")));p.add(new TypeInsnNode(Opcodes.NEW,"mc"));p.add(new InsnNode(Opcodes.DUP));p.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"mc","<init>","()V",false));p.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,"java/util/Map","put","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",true));p.add(new InsnNode(Opcodes.POP));m.instructions.insertBefore(x,p);
            }
            if(shifted!=6)throw new IllegalStateException("Unexpected Arrows item constructor source count "+shifted);
        }
        if(combat&&node.name.equals("mod_combat")||plasma&&node.name.equals("mod_Plasma")){
            int added=0;
            for(MethodNode m:node.methods)if(m.name.equals("<init>"))for(AbstractInsnNode x:m.instructions.toArray())if(x.getOpcode()==Opcodes.RETURN){
                InsnList p=new InsnList();p.add(new LdcInsnNode(Type.getObjectType("sl")));p.add(new LdcInsnNode(plasma?"LegacyPlasmaArrow":"LegacyCombatArrow"));p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","getUniqueEntityId","()I",false));p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","RegisterEntityID","(Ljava/lang/Class;Ljava/lang/String;I)V",false));m.instructions.insertBefore(x,p);added++;
            }
            if(added!=1)throw new IllegalStateException("unexpected original Combat constructor count "+added);
            MethodNode render=new MethodNode(Opcodes.ACC_PUBLIC,"AddRenderer","(Ljava/util/Map;)V",null,null);
            render.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));render.instructions.add(new LdcInsnNode(Type.getObjectType("sl")));render.instructions.add(new TypeInsnNode(Opcodes.NEW,PLAIN_RENDER));render.instructions.add(new InsnNode(Opcodes.DUP));render.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,PLAIN_RENDER,"<init>","()V",false));render.instructions.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,"java/util/Map","put","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",true));render.instructions.add(new InsnNode(Opcodes.POP));render.instructions.add(new InsnNode(Opcodes.RETURN));node.methods.add(render);
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(new ClassRemapper(writer,new Remapper(){
            @Override public String map(String n){return switch(n){case "qz"->BOW;case "sl"->ARROW;case "mc"->(combat||plasma)?n:PLAIN_RENDER;default->n;};}
            @Override public String mapFieldName(String owner,String name,String desc){String declared=fieldOwner(owner,name,desc);return "sl".equals(declared)?"lb$arrow$"+name: "qz".equals(declared)?"lb$bow$"+name:name;}
        }));return writer.toByteArray();
    }
}
