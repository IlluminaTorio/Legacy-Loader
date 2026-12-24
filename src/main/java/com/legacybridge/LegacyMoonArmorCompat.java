package com.legacybridge;
import java.util.*;import java.util.zip.ZipFile;import java.security.MessageDigest;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;
                                                                                          
public final class LegacyMoonArmorCompat {
 private LegacyMoonArmorCompat(){}
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final String[] NAMES={"mod_MoonArmor","MoonHelmet","MoonBody","MoonLegs","MoonBoots"};
 private static final String[] HASHES={"610b8c6af7fe34d65e69a7047d0f13ec06cce3ea55f0d37d5c8895ebe36a3271","e8b837557a57475cace8e2f33adccb83e76fbd01863e7b8663aa47a626c0319f","1a5fff4afcd45846405cc0f24b04dc6740c962aac9154a6f43f62cf171b7f3a8","8aefb96b5e1b90e4b8b3b439dec5752429664783d91ad943bc18fa82405fba0a","57b72c57ec056e50fcbd70767685a31f5801a36bb1eda181b079dcd428da1399"};
 public static boolean verified(ZipFile zip,String root){try{if(root==null)root="";var sha=MessageDigest.getInstance("SHA-256");for(int k=0;k<NAMES.length;k++){var e=zip.getEntry(root+NAMES[k]+".class");if(e==null||!HASHES[k].equals(HexFormat.of().formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,e)))))return false;}return true;}catch(Exception e){return false;}}
 public static synchronized boolean original(LegacyModContainer c){return c!=null&&"moonarmor".equals(c.id)&&c.jar!=null&&SOURCE.computeIfAbsent(c,m->{try(var zip=new ZipFile(m.jar)){return verified(zip,m.classRoot);}catch(Exception e){return false;}});}
 public static boolean includeClass(String name,String root){if(!name.endsWith(".class"))return true;if(root==null)root="";for(var n:NAMES)if(name.equals(root+n+".class"))return true;return false;}
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){if(item==null||!original(c))return false;int slot=item.getArmorPiece();return slot>=0&&slot<4&&item.getClass().getName().equals(NAMES[slot+1]);}
 private static ArmorMaterial material;
 public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer c){if(!directWeight(item,c))return null;synchronized(NAMES){if(material==null){var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","moonarmor_moon"),160);m.withProtectionPercentage(DamageType.COMBAT,40);m.withProtectionPercentage(DamageType.BLAST,35);m.withProtectionPercentage(DamageType.FIRE,30);m.withProtectionPercentage(DamageType.FALL,5);ArmorMaterial.register(m);material=m;}return material;}}
 public static String layerAlias(String file){return file.matches("Moon_[12]\\.png")?"moonarmor_moon"+file.substring(file.lastIndexOf('_')):null;}
 public static byte[] transform(byte[] raw){
  var r=new org.objectweb.asm.ClassReader(raw);if(!"mod_MoonArmor".equals(r.getClassName()))return raw;
  var c=new org.objectweb.asm.tree.ClassNode();r.accept(c,0);
  int changes=0;for(var m:c.methods){if(!m.name.equals("OnTickInGame")||!m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z"))continue;
   for(var n=m.instructions.getFirst();n!=null;n=n.getNext())if(n instanceof org.objectweb.asm.tree.FieldInsnNode f&&f.getOpcode()==org.objectweb.asm.Opcodes.GETFIELD&&f.owner.equals("dc")&&f.name.equals("a")&&f.desc.equals("Luo;")){
    var next=n.getNext();if(next instanceof org.objectweb.asm.tree.FieldInsnNode g&&g.owner.equals("uo")&&g.name.equals("d")&&g.desc.equals("Z")){
     m.instructions.remove(next);m.instructions.set(n,new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMoonArmorCompat","jumpHeld","(Ljava/lang/Object;)Z",false));changes++;break;
    }
   }
  }
  if(changes!=1)throw new IllegalStateException("Moon Armor exact jump input pattern: "+changes);
  var w=new org.objectweb.asm.ClassWriter(0);c.accept(w);return w.toByteArray();
 }
 public static boolean jumpHeld(Object player){if(player==null)return false;try{Object input=player.getClass().getField("input").get(player);return input!=null&&input.getClass().getField("jump").getBoolean(input);}catch(ReflectiveOperationException e){return false;}}
}
