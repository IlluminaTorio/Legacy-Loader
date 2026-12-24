package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                                                                   
public final class LegacyDiscoTorchCompat {
 private static final String SOURCE="43da8fa0220f3aea8b59e0c015e11466eeef0cc95954d23ac703027069f896fa";
 private LegacyDiscoTorchCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Coloredtorches"))return b;
  try{
   if(!SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("addRecipes")){boolean cyan=false;
    for(AbstractInsnNode i:m.instructions.toArray()){
     if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(n.name)&&f.desc.equals("Luu;"))cyan=f.name.equals("cyantorches");
     if(cyan&&i instanceof IntInsnNode v&&v.getOpcode()==Opcodes.BIPUSH&&v.operand==12){v.operand=6;count++;cyan=false;}
    }
   }
   if(count!=1)throw new IllegalStateException("cyan dye patch expected one exact source operand, got "+count);
   ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[DiscoTorches] restored distinct cyan dye (6) vs light blue (12)");return w.toByteArray();
  }catch(Exception e){Logger.warn("[DiscoTorches] exact source patch rejected: "+e);return b;}
 }
                                                                                
                                                                               
 private static final String ARCHIVE="3b1e524b8652b60ae2f21fef995d73ac2654b414411fbbc84dadf4b1cb669ceb";
 private static final String COALGEL="bbaba786c28f432738b64ab8dd292ad9aaf1f12ceddbe4cdeb7cc60396d95bbf";
 private static final String[] FIELDS={"Blacktorches","redtorches","bluetorches","greentorches","whitetorches","browntorches","orangetorches","cyantorches","purpletorches","graytorches","lightbluetorches","pinktorches","lightgreentorches","magentatorches","yellowtorches"};
 private static final java.util.Map<LegacyModContainer,Boolean> verified=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
 private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 private static boolean original(LegacyModContainer c){if(c==null||!"coalgel".equals(c.id))return false;Boolean prior=verified.get(c);if(prior!=null)return prior;boolean ok=false;try(var z=new java.util.zip.ZipFile(c.jar)){if(java.nio.file.Files.size(c.jar.toPath())==59241&&ARCHIVE.equals(hash(java.nio.file.Files.readAllBytes(c.jar.toPath())))){ok=true;for(var e:java.util.Map.of("mod_Coloredtorches",SOURCE,"mod_Coalgel",COALGEL).entrySet()){var ent=z.getEntry(c.classRoot+e.getKey()+".class");if(ent==null){ok=false;break;}try(var in=z.getInputStream(ent)){if(!e.getValue().equals(hash(in.readAllBytes()))){ok=false;break;}}}}}catch(Exception ignored){}verified.put(c,ok);return ok;}
 public static net.minecraft.core.item.ItemStack exactDrop(net.minecraft.src.Block shim){if(shim==null||shim.getClass()!=net.minecraft.src.BlockLegacyTorch.class)return null;int at=shim.blockID-200;if(at<0||at>=FIELDS.length)return null;var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"coalgel".equals(p.modId)||!(p.btaBlock instanceof net.minecraft.core.block.Block<?> b)||b.asItem()==null)return null;var c=LegacyModManager.loaded().stream().filter(m->"coalgel".equals(m.id)&&m.entryClasses.contains("mod_Coloredtorches")&&m.entryClasses.contains("mod_Coalgel")).findFirst().orElse(null);if(!original(c))return null;try{if(Class.forName("mod_Coloredtorches",false,c.classLoader).getField(FIELDS[at]).get(null)!=shim)return null;return new net.minecraft.core.item.ItemStack(b.asItem(),1,0);}catch(Throwable ignored){return null;}}
}
