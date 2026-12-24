package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
public final class LegacyMoreItemsRocksCompat{
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);String n=r.getClassName();if(!n.equals("mod_MoreItems")&&!n.equals("mod_MoreRocks"))return b;
  String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
  if(!sha.equals(n.equals("mod_MoreItems")?"0afbd143f8521fdf77c35235e8b1d203ee2e4ac0c36ddb8995aabba874c866dc":"3851ca0c197592b6b2072f6ed1b2cc24b5334104b7e81fb5f87c5b9b529890b2"))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;
  if(n.equals("mod_MoreRocks")){
   for(var m:c.methods)if(m.name.equals("<clinit>"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.operand>=340&&v.operand<=368){
    var d=prev(i);var a=prev(d);if(d!=null&&d.getOpcode()==Opcodes.DUP&&a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&Set.of("ItemTin","ItemCopper","ItemBronzeunf","ItemBronze","au","ta","wc","la","qd","ItemEmerald","wa").contains(t.desc)){
     m.instructions.set(i,new IntInsnNode(Opcodes.SIPUSH,v.operand+256));count++;
    }
   }
   if(count!=23){Logger.warn("[MoreRocks] unexpected original constructor sites "+count);return b;}
  }else{
                                                                       
                                                                        
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(n)&&f.name.equals("blackshears")){
    for(AbstractInsnNode a=i.getNext();a!=null;a=a.getNext()){
     if(a instanceof MethodInsnNode call&&call.owner.equals("ModLoader")&&call.name.equals("AddShapelessRecipe"))break;
     if(a instanceof FieldInsnNode dye&&dye.getOpcode()==Opcodes.GETSTATIC&&dye.owner.equals("gm")&&dye.name.equals("aU")){
      AbstractInsnNode one=next(dye),meta=next(one),ctor=next(meta);
      if(one!=null&&one.getOpcode()==Opcodes.ICONST_1&&meta!=null&&meta.getOpcode()==Opcodes.ICONST_1&&ctor instanceof MethodInsnNode q&&q.owner.equals("iz")&&q.desc.equals("(Lgm;II)V")){
       m.instructions.set(meta,new InsnNode(Opcodes.ICONST_0));count++;
      }
      break;
     }
     if(a instanceof FieldInsnNode other&&other.owner.equals(n)&&!other.name.equals("blackshears"))break;
     if(a.getOpcode()==Opcodes.RETURN)break;
    }
   }
   if(count!=1){Logger.warn("[MoreItems] expected one black dye typo, actual "+count);return b;}
  }
  var w=new ClassWriter(0);c.accept(w);Logger.info("["+n+"] exact original compatibility sites "+count);return w.toByteArray();
 }catch(Exception e){Logger.warn("[MoreItems/Rocks] exact patch failed "+e);return b;}}
 private static AbstractInsnNode prev(AbstractInsnNode i){if(i==null)return null;i=i.getPrevious();while(i!=null&&i.getOpcode()<0)i=i.getPrevious();return i;}
 private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;i=i.getNext();while(i!=null&&i.getOpcode()<0)i=i.getNext();return i;}
}
