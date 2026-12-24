package com.legacybridge;
import java.util.*;import java.security.MessageDigest;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                         
                                                                          
                                                                          
public final class LegacyNeonCompat{
 private static final Map<String,String> HASHES=Map.ofEntries(
 Map.entry("BlockBase","826a048c44b6916d3e3ca72e7cf5ec4c2a9779d42b35da5f358490a468223d02"),
 Map.entry("BlockBase1","2dbec90cdb453dc62b413ab0ae977461f16d06607cd53a8f69ce5878df9c1b08"),
 Map.entry("BlockBase2","747719b170cb979832058db58307ce5fc6742f1053518e37012f48ab8dc31565"),
 Map.entry("BlockBase3","338395f05939a9e8af9a67eca24ef35f899f6bda646be76c5ba8ae78baf77e62"),
 Map.entry("BlockBase4","0760a866aeb11ba8b0c5188b4c57b99ae5e7ea156c80c433c82f56d76e14a99d"),
 Map.entry("BlockBase5","376e54a8d37ad34dd4a9167a91dc831859093da136c45ae7571201f11307ed5e"),
 Map.entry("BlockBaselit","4ec9e6b4248bd777c2763ff81eb2347a865c1bb939032b2030bf57e115fb355e"),
 Map.entry("BlockBaselit1","5a5a8fc729c6809e21d393e87b80149a6ade0d92528429f8b58c50828657564c"),
 Map.entry("BlockBaselit2","3ac9e70cc53c1f2472dcfe457429acad840b712ab4f7f0c2e31aa26576a2c29c"),
 Map.entry("BlockBaselit3","c14366fdae18ca1e6c407b49cc1a85e92170d9e75be41159726d1c6458f44c26"),
 Map.entry("BlockBaselit4","251cb93c1764db3592822fee63ad13b82cf57dfaf0800964b1104cfb21a78026"),
 Map.entry("BlockBaselit5","4fa136d22c3a94dc9351fc312a5fa67545810be7755523217ba939adc199bee4"),
 Map.entry("BlockDisco","b9c720b4e8eb504c8ff4126114f72b0751b398b18a086a1222f29e6481d6954b"),
 Map.entry("BlockDisco2","5be43988d29cb01275ec4eed99b9d4dfe24c2c363c40ec264e91fe05d43acb0d"),
 Map.entry("BlockDisco3","0869f8592b435fae084a36a728fc67c82eb66e28ba777f38b7d36d5310e76088"),
 Map.entry("BlockDisco4","d130265b0c771e07531bfb959785a3c8506a752d09ab1917e3fd381c2a2556f8"),
 Map.entry("BlockDisco5","c5ca39f13b746058ab954ac1dd23e1778b515436cd3812c966083ec994f3b315"),
 Map.entry("BlockDisco6","4872f2e3ae5d6aef6e4c36f6f353c7e64831d790600f961cb9a5ea46e12ed6a9"));
 public static byte[] remapOriginal(byte[] b){try{
 var r=new ClassReader(b);String n=r.getClassName();if(!Objects.equals(HASHES.get(n),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
 var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods)if(m.name.equals("b")&&m.desc.equals("(Lfd;IIII)V")){
  m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,"uu","bn","I"));
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n,"e","()I",false));
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"fd","c","(IIIII)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
 }
 if(count!=1){Logger.warn("[Neon] missing original neighbor callback "+n);return b;}var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[Neon] source callback "+e);return b;}}
}
