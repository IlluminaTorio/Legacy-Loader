package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                          
                                                                                 
public final class LegacyDwarfCraftCompat {
 private static final String SOURCE="e0bcd8e1fe57defaa0e7d11fdd90296f667d503674c3d5be014f7541acb52a03";
 private LegacyDwarfCraftCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_DwarfCraft"))return b;
  try{
   if(!SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods){
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode result&&result.getOpcode()==Opcodes.GETSTATIC&&result.owner.equals(n.name)&&result.name.equals("ReinforcedStonePickaxe")&&result.desc.equals("Lgm;")){
     boolean single=false,handle=false;FieldInsnNode ingredient=null;int rows=0;boolean began=false;
     for(AbstractInsnNode j=i.getNext();j!=null;j=j.getNext()){
      if(j instanceof LdcInsnNode l&&l.cst instanceof String str){if(!began){single=str.equals("#");began=true;}if(str.equals("#")||str.equals("X")||str.equals("###")||str.equals(" X "))rows++;}
      if(j instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(n.name)){if(f.name.equals("ReinforcedStone"))ingredient=f;if(f.name.equals("StoneHandle"))handle=true;}
      if(j instanceof MethodInsnNode call&&call.owner.equals("ModLoader")&&call.name.equals("AddRecipe")){if(single&&rows==2&&handle&&ingredient!=null){ingredient.name="ReinforcedStonePickaxeHead";count++;}break;}
      if(j instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("gm"))break;
     }
    }
   }
   if(count!=1)throw new IllegalStateException("expected one exact pickaxe/shovel collision, got "+count);
   ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[DwarfCraft] restored original pickaxe-head handle recipe");return w.toByteArray();
  }catch(Exception e){Logger.warn("[DwarfCraft] exact recipe patch rejected: "+e);return b;}
 }
}
