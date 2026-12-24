package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                        
                                                                         
                                
public final class LegacyRopePlusCompat {
 private static final Map<String,String> EXACT=Map.ofEntries(
  Map.entry("mod_Arrows303","db4e2fe0dd3ef56157311862e33476ff8ceb8913be8bdbc33086c13820beea1d"),
  Map.entry("EntityArrow303Warp","218961d5b9d58ae4512fb47111748e7fba2d5bb1766804425d609bfe3ecfbbb6"),
  Map.entry("EntityArrow303Ice","cfdb2bf2c74a41e4e0c3660aa57b6ffe65423290b643439554e552f3aaafc92c"),
  Map.entry("EntityArrow303Slime","6333c7c3293407ddafa12b184e7d83ba6b70e9076c12fe775e4c0b3554147f70"),
  Map.entry("EntityArrow303Ex","dd4179eac0c3ac1624f9308d47adba0d5b09d9c7e325ad5c7b67fe073e37a902"),
  Map.entry("EntityArrow303Torch","93e288fef52d5c30835fa1195279c1a84b9be8a3652b0a85cef286ed52d86a2a"),
  Map.entry("EntityArrow303Fire","175e9dc72dae50d39790933f3ac09d44e3054d174f67a72c9dbaf15d69a08737"),
  Map.entry("EntityArrow303Confusion","7a146044444f5ca86e3f17aa85319458c1260dd4ce379de9be06715541f29bba"),
  Map.entry("EntityArrow303Laser","ecf89c0bcbbf1b323470176ecc0affe4a1732a333c642ab56224ed2ed8b1cfc4"),
  Map.entry("EntityArrow303Grass","6560fcf4edf2aa79a1c39c6c29bfde1199299195d72742ddcead14c2e25f578f"),
  Map.entry("EntityArrow303Rope","3f18de61b7253c8b18571e756641d05062e12e75b7a55695da725b48f9ba9e1d"),
  Map.entry("EntityArrow303Dirt","b3366c988e7d39d4877f9417bff1380b51ca1ecedd0eb2a06fa3f53b113e3065") );
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();String sha=EXACT.get(name);if(sha==null)return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(sha))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")&&f.desc.equals("[Luu;")){
    AbstractInsnNode d=i.getNext();while(d!=null&&d.getOpcode()<0)d=d.getNext();
    if(d==null||d.getOpcode()!=Opcodes.ARRAYLENGTH)continue;
    int offset=name.equals("mod_Arrows303")&&!m.name.equals("<clinit>")?0:256;
    m.instructions.set(i,new IntInsnNode(Opcodes.SIPUSH,offset));m.instructions.remove(d);count++;
   }
   int expected=name.equals("mod_Arrows303")?4:1;
   if(count!=expected){Logger.warn("[RopePlus] unexpected exact ID sites "+name+" "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[RopePlus] original item ID offsets restored "+name+" "+count);return w.toByteArray();
  }catch(Exception e){Logger.warn("[RopePlus] exact source patch rejected "+e);return b;}
 }
}
