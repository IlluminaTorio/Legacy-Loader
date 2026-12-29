package com.legacybridge;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMountedInputRemap {
    private LegacyMountedInputRemap(){}
    private static final Map<String,String> EXACT=Map.of("EntityMoa","8694a09dde78aedaeaee1ff0339fce21028dc5d13ffa373f565c7cae422e40e9","EntityFlyingCow","8910d6e4f53a1eaaabc075a993c6558b263ed033fedefaf406f3961e43028ece","EntityPhyg","d4eb3811a7d02b34d59cbd00ab08ff33fcb72c9a8019089493115169d5055328");
    static boolean names(String n){return EXACT.containsKey(n);}
    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);String hash=EXACT.get(r.getClassName());if(hash==null||!LegacyPortalOriginCompat.sourceClass(b,hash))return b;
        ClassNode c=new ClassNode();r.accept(c,0);int count=0;
        for(var m:c.methods)for(var ins:m.instructions.toArray())if(ins instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("ls")){
            String name=null;if(f.desc.equals("F")&&f.name.equals("ax"))name="forward";else if(f.desc.equals("F")&&f.name.equals("aw"))name="strafe";else if(f.desc.equals("Z")&&f.name.equals("az"))name="jump";
            if(name!=null){m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMountedInput",name,"(Lls;)"+f.desc,false));count++;}
        }
        if(count==0)return b;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Logger.info("[rider-input] original source input reads routed: "+r.getClassName()+" x"+count);return w.toByteArray();
    }
}
