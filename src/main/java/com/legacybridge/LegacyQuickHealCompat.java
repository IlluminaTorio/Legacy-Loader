package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                                
                                                                                               
final class LegacyQuickHealCompat {
    static boolean skipOnDedicated(LegacyModContainer c){
        if(c==null||!"quickheal".equals(c.id)||net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return false;
        try(var z=new java.util.zip.ZipFile(c.jar)){
            String root=c.classRoot==null?"":c.classRoot;var e=z.getEntry(root+"mod_QuickHeal.class");
            return e!=null&&"a1c518b356920ad3eb613f7b5ba544fc863040b31bfb6c520bd3b7be4598953a".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
        }catch(Exception|LinkageError err){return false;}
    }
    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_QuickHeal"))return b;
        try{
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("a1c518b356920ad3eb613f7b5ba544fc863040b31bfb6c520bd3b7be4598953a"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("Heal")&&m.desc.equals("()V")){
                LabelNode original=new LabelNode();InsnList l=new InsnList();
                l.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyQuickHeal","healLocal","()Z",false));
                l.add(new JumpInsnNode(Opcodes.IFEQ,original));l.add(new InsnNode(Opcodes.RETURN));l.add(original);
                l.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(l);count++;
            }
            if(count!=1)throw new IllegalStateException("QuickHeal source method count "+count);
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
        }catch(Exception e){Logger.warn("[QuickHeal] source patch "+e);return b;}
    }
}
