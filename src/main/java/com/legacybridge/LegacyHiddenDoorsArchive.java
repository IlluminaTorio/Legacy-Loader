package com.legacybridge;

import java.util.HexFormat;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                                 
final class LegacyHiddenDoorsArchive {
    private static boolean same(ZipFile z,String n,String h)throws Exception{
        var e=z.getEntry(n);
        return e!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
    }
    static LegacyHiddenDoorsArchive read(ZipFile z){
        try {
            if(same(z,"le.class","cddda74bf8edb0c58aab9018be1ec507966c98b52a372cec165d4aa5adfdaeea")
                &&same(z,"hu.class","89abfd8527993f951bf4b365620d31a92ce4f42b12e803098b93028718be6ba9")
                &&same(z,"mod_door.class","8df66eccb2bfc1a1f6d68631474998c77ced0cd5695767114951f467f21cbb09"))
                return new LegacyHiddenDoorsArchive();
        }catch(Exception e){Logger.warn("[HiddenDoors] archive inspection: "+e);}
        return null;
    }
    String outputName(String raw){return switch(raw){case "le.class"->"LegacyHiddenDoorBlock.class";case "hu.class"->"LegacyHiddenDoorItem.class";default->raw;};}
    byte[] transform(byte[] raw){
        ClassNode n=new ClassNode();new ClassReader(raw).accept(n,0);
                                                                             
                                                                            
        if(n.name.equals("le")){
            n.superName="net/minecraft/src/BlockDoor";
            for(MethodNode m:n.methods)if(m.name.equals("<init>"))
                for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode x&&x.getOpcode()==Opcodes.INVOKESPECIAL&&x.owner.equals("uu")&&x.name.equals("<init>"))
                    x.owner=n.superName;
        }
                                                                             
        if(n.name.equals("mod_door"))for(MethodNode m:n.methods)if(m.name.equals("<init>"))
            for(AbstractInsnNode i:m.instructions)if(i instanceof LdcInsnNode x&&"sanddoor".equals(x.cst)&&i.getPrevious() instanceof FieldInsnNode f&&f.owner.equals("mod_door")&&f.name.equals("stonedoor"))f.name="sanddoor";
        ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        n.accept(new ClassRemapper(w,new Remapper(){
            @Override public String map(String n){return switch(n){case "le"->"LegacyHiddenDoorBlock";case "hu"->"LegacyHiddenDoorItem";default->n;};}
            @Override public String mapFieldName(String owner,String name,String desc){
                if(owner.equals("hu")&&name.equals("a")&&desc.equals("Lln;"))return "lb$hiddenDoorMaterial";
                return name;
            }
        }));
        return w.toByteArray();
    }
}
