package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
                                                                           
                                                                        
                                                                       
                                                                
public final class LegacyMoreThanEnoughCompat{
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);if(!r.getClassName().equals("mod_MoreThanEnough")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("498957fe01786573ae22334ed7de7636c9735558064ba0fc6378ddabf8694878"))return b;
  var c=new ClassNode();r.accept(c,0);int ids=0,limit=0,ingredients=0;
  for(var m:c.methods){
   if(m.name.equals("<clinit>"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.operand>=240&&v.operand<=264){
    var d=prev(i);var a=prev(d);if(d!=null&&d.getOpcode()==Opcodes.DUP&&a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&Set.of("yw","gm","ItemEnchantedPickaxe","ItemEnchantedAxe").contains(t.desc)){
     m.instructions.set(i,new IntInsnNode(Opcodes.SIPUSH,v.operand+256));ids++;
    }
   }
   if(m.name.equals("<init>")&&m.desc.equals("()V")){
    for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.operand==2077){
     var next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
     if(next instanceof JumpInsnNode&&next.getOpcode()==Opcodes.IF_ICMPGT){m.instructions.set(i,new InsnNode(Opcodes.ICONST_0));limit++;}
    }
    for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("iz")&&call.name.equals("<init>")&&call.desc.equals("(Lgm;II)V")){
     var damage=prev(i);if(damage instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD){m.instructions.set(damage,new InsnNode(Opcodes.ICONST_M1));ingredients++;}
    }
   }
  }
  if(ids!=25||limit!=1||ingredients!=21){Logger.warn("[MoreThanEnough] exact source patch rejected counts "+ids+"/"+limit+"/"+ingredients);return b;}
  var w=new ClassWriter(0);c.accept(w);Logger.info("[MoreThanEnough] 25 original shifted items; 21 exact native wildcard upgrades replace 43638 redundant original damage recipes");return w.toByteArray();
 }catch(Exception e){Logger.warn("[MoreThanEnough] exact source patch failed "+e);return b;}}
 private static AbstractInsnNode prev(AbstractInsnNode i){if(i==null)return null;i=i.getPrevious();while(i!=null&&i.getOpcode()<0)i=i.getPrevious();return i;}
}
