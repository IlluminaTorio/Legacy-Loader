package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;

                                                                       
                                                                          
                             
final class LegacyHaloVisualCompat {
 private static final java.util.Map<java.io.File,Boolean> ARMOR_SOURCE=new java.util.concurrent.ConcurrentHashMap<>();
 static boolean spartanArchive(LegacyModContainer owner){
  if(owner==null||!"bullet".equals(owner.id)||owner.jar==null)return false;
  return ARMOR_SOURCE.computeIfAbsent(owner.jar,LegacyHaloVisualCompat::spartanJar);
 }
 private static boolean spartanJar(java.io.File file){
  try(ZipFile z=new ZipFile(file)){
   var e=z.getEntry("Put in the minecraftjar/mod_SpartanArmor.class");
   return e!=null&&"941dca532f3edc1b7c2270f59dfede4d33c7ae25725ac40709b2ca861da1ff25".equals(hash(LegacyArchiveLayout.readClass(z,e)));
  }catch(Exception e){return false;}
 }
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);String name=r.getClassName();
   if(!name.equals("mod_Bullet")&&!name.equals("mod_FragGran")&&!name.equals("RenderFragGran"))return b;
   String h=hash(b);ClassNode n=new ClassNode();r.accept(n,0);
   boolean bullet=name.equals("mod_Bullet")&&h.equals("35d65a0a276cbfe2319048a7c2a541c131116169cdef471620502a8d65f3e7cb");
   boolean frag=name.equals("mod_FragGran")&&h.equals("cdadc345ce1e560e3c2e5c763bfebedd6df91ddf06d021e4d42d84cdf3a5fa99");
   if(bullet||frag){
    MethodNode render=new MethodNode(Opcodes.ACC_PUBLIC,"AddRenderer","(Ljava/util/Map;)V",null,null);
    String type=bullet?"EntityBullet":"EntityFragGran",renderer=bullet?"RenderBullet":"RenderFragGran";
    render.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));render.instructions.add(new LdcInsnNode(Type.getObjectType(type)));
    render.instructions.add(new TypeInsnNode(Opcodes.NEW,renderer));render.instructions.add(new InsnNode(Opcodes.DUP));
    if(frag)render.instructions.add(new InsnNode(Opcodes.ICONST_0));
    render.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,renderer,"<init>",bullet?"()V":"(I)V",false));
    render.instructions.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,"java/util/Map","put","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",true));
    render.instructions.add(new InsnNode(Opcodes.POP));render.instructions.add(new InsnNode(Opcodes.RETURN));
    n.methods.add(render);
   }else if(name.equals("RenderFragGran")&&h.equals("fc54b8fccfc7221c9e648a3144b83ded22681b68c0e137d2ddf05d12d5f53361")){
                                                                         
                                                                      
    int count=0;for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Lsn;DDDFF)V"))
     for(AbstractInsnNode i:m.instructions)if(i instanceof LdcInsnNode x&&Float.valueOf(256f).equals(x.cst)){x.cst=1f;count++;}
    if(count!=4)throw new IllegalStateException("Halo original sprite UV count "+count);
   }else return b;
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Halo visual source patch",e);}
 }
}
