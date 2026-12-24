package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.Map;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                                
                                                                         
final class LegacyMAtmosCompat {
 private static final Map<String,String> HASHES=Map.of("mod_MAtmosphere","0398153017dd7479a3783d476b393a71f69f5f7d1857015765687701a6fc4ef9","MAtSoundManagerDefault","8bae6906d1a2fce25147900c0d484eb0512257efbd3b28d14863047ceaf37f29","MAtSoundManager","6db4da9619624eacfae22772fb2c53f5b75b0f8ec89e10bbc96ce99028d4dce2");
 static byte[] remapOriginal(byte[] b){try{var r=new ClassReader(b);String hash=HASHES.get(r.getClassName());if(hash==null||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(hash))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods){AbstractInsnNode allocation=null;for(var i:m.instructions.toArray()){
   if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&t.desc.equals("cz")){allocation=i;continue;}
   if(i instanceof MethodInsnNode x&&x.owner.equals("cz")&&x.name.equals("<init>")&&x.desc.equals("(Ljava/io/File;Lnet/minecraft/client/Minecraft;)V")){
    if(allocation==null)throw new IllegalStateException("missing original resource constructor NEW");var dup=next(allocation);var reload=next(i);if(dup==null||dup.getOpcode()!=Opcodes.DUP||!(reload instanceof MethodInsnNode a)||!a.owner.equals("cz")||!a.name.equals("a")||!a.desc.equals("()V"))throw new IllegalStateException("original resource reload shape changed");
    m.instructions.remove(dup);m.instructions.remove(allocation);m.instructions.remove(reload);m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyMAtmosAudio","reloadOriginalResources","(Ljava/io/File;Lnet/minecraft/client/Minecraft;)V",false));allocation=null;count++;
   }
  }}if(count!=1)throw new IllegalStateException("MAtmos exact resource reload count "+count);var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){throw new IllegalStateException("MAtmos source audio reload",e);}}
 private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
}
