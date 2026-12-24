package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                             
                                                                          
                                                         
public final class LegacyFireworksCompat {
 private static final String[] PRESETS={"Cyan Sphere.skyrocket","FireFlySplitter BlueGreen.skyrocket","FireFlySplitter PurpleRed.skyrocket","FireFlySplitter YellowRed.skyrocket","Green Circle.skyrocket","Purple Circle.skyrocket","Random Color.skyrocket","RedOrange Circle.skyrocket","Small Blue Circle.skyrocket","Small Purple Yellow.skyrocket","Small Red Circle.skyrocket","Small RedGreen.skyrocket","Small Sparkle OrangeGreen.skyrocket","Small Sparkle PurpleBlue.skyrocket","Small Yellow Circle.skyrocket","SmallBlue.skyrocket","SmallBlueSphere.skyrocket","SmallGreen.skyrocket","SmallGreenSphere.skyrocket","SmallPurple.skyrocket","SmallPurpleSphere.skyrocket","SmallRed.skyrocket","SmallRedSphere.skyrocket","SmallYellow.skyrocket","SmallYellowSphere.skyrocket","Splash BlueGreen.skyrocket","Splash PurpleRed.skyrocket","Splash YellowRed.skyrocket","_Example.skyrocket"};
 private LegacyFireworksCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("FireworksSkyrocketManager"))return b;
  try{if(!"fd8e028517d777bf52eab77fdd679666765d1c3507c32bac545a4638106ff36f".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int edits=0;
   for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.name.equals("skyrockets")&&f.desc.equals("[Ljava/lang/String;")){
    InsnList code=new InsnList();code.add(new InsnNode(Opcodes.POP));code.add(new LdcInsnNode(PRESETS.length));code.add(new TypeInsnNode(Opcodes.ANEWARRAY,"java/lang/String"));
    for(int i=0;i<PRESETS.length;i++){code.add(new InsnNode(Opcodes.DUP));code.add(new LdcInsnNode(i));code.add(new LdcInsnNode(PRESETS[i]));code.add(new InsnNode(Opcodes.AASTORE));}m.instructions.insertBefore(ins,code);edits++;
   }
   if(edits!=1)throw new IllegalStateException("unexpected source shape "+edits);ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[Fireworks] restored "+PRESETS.length+" original packaged presets");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Fireworks] source preset patch rejected: "+e);return b;}
 }
}
