package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                             
                                                                             
                                                                              
public final class LegacySpongesCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String hash=switch(r.getClassName()){
   case "BlockLavaSponge"->"b324133f3b7615873e4183fcc52d44e41b20cce38801e6e6b60cbfced8236db6";
   case "BlockSuperSponge"->"e5346378fe55d06235dee15daa36c5402f9ba965b7fef307121daa40be6eb334";
   default->null;};if(hash==null)return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(hash))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("onNotifyOfBlockChange")&&m.desc.equals("(Lfd;IIII)V")){m.name="b";count++;}
   if(count!=1){Logger.warn("[Sponges] unexpected source neighbor site "+count);return b;}
   ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Sponges] source patch rejected "+e);return b;}
 }
}
