package com.legacybridge;

import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import com.legacybridge.bridge.LegacyEntityBridge;

                                                                                      
                                                                       
public final class LegacySpecialArmorCompat {
 private LegacySpecialArmorCompat() {}
 private static final String HASH="9b8ae40eac822280b1e3201291681ec7ebc68b2a0a124e20562c9c199555e74c";
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final Map<Player,Boolean> priorFire=new WeakHashMap<>();
 private static final Map<String,ArmorMaterial> MATERIALS=new HashMap<>();
 private record Role(String name,String source,int slot,int combat,int blast,int fire,int fall){}
 private static final Role[] ROLES={
  new Role("cape","specialarmor",1,10,10,5,30),new Role("speedlegs","specialarmor",2,45,45,45,45),
  new Role("divinghelmet","specialarmor",0,45,45,45,45),new Role("fireplate","specialarmor2",1,45,45,45,45),
  new Role("heavyboots","specialarmor",3,45,45,45,25),new Role("jumpboots","specialarmor2",3,45,45,45,45),
  new Role("magicboots","specialarmor3",3,25,25,25,45),new Role("hoverboots","specialarmor4",3,45,45,45,45),
  new Role("obsidianplate","specialarmor3",1,50,80,70,45),new Role("slimehelmet","specialarmor2",0,35,35,20,60),
  new Role("tntplate","specialarmor4",1,15,10,5,15)
 };
 public static synchronized boolean original(LegacyModContainer owner){
  if(owner==null||!"specialarmor".equals(owner.id)||owner.jar==null)return false;
  return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
   String base=c.classRoot==null?"":c.classRoot;String[] classes={"mod_specialarmor", "EntityTNTPrimedPlayer", "ExplosionSpecialarmor", "RenderTNTPrimedPlayer"};
   String[] hashes={HASH,"ca2857904adc4762802528298aff57c5ae226ee9746848c0cee173edc463eeed","bff0f5c81f7d27632148a20d38c6f1bed80cb0e6849045f2212de809dc0c83a2","504d77d6060e257ceb95d9c532103dca21b978750056330767648b42e98592a2"};
   var sha=MessageDigest.getInstance("SHA-256");var hex=HexFormat.of();for(int i=0;i<classes.length;i++){var e=zip.getEntry(base+classes[i]+".class");if(e==null||!hashes[i].equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,e)))))return false;}return true;
  }catch(Exception e){return false;}});
 }
 private static Role role(net.minecraft.src.ItemArmor item,LegacyModContainer owner){
  if(item==null||!original(owner))return null;String prefix=LegacyArmorBridge.prefixForIndexPublic(item.getRenderIndex());for(Role r:ROLES)if(r.slot==item.getArmorPiece()&&r.source.equals(prefix))return r;return null;
 }
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return role(item,owner)!=null;}
 public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer owner){
  Role r=role(item,owner);if(r==null)return null;synchronized(MATERIALS){return MATERIALS.computeIfAbsent(r.name,n->{var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","specialarmor_"+n),160);m.withProtectionPercentage(DamageType.COMBAT,r.combat);m.withProtectionPercentage(DamageType.BLAST,r.blast);m.withProtectionPercentage(DamageType.FIRE,r.fire);m.withProtectionPercentage(DamageType.FALL,r.fall);ArmorMaterial.register(m);return m;});}
 }
 public static List<String> aliases(String file){List<String> out=new ArrayList<>();for(Role r:ROLES)if(file.equals(r.source+"_1.png")||file.equals(r.source+"_2.png"))out.add("specialarmor_"+r.name+file.substring(file.lastIndexOf('_')));return out;}
 public static void fireLifecycle(Player p){
  if(p==null)return;var st=p.getItemInArmorSlot(HumanArmorShape.CHEST);boolean worn=false;
  if(st!=null&&st.getItem() instanceof net.minecraft.src.ItemArmor a){var owner=LegacyModManager.loaded().stream().filter(c->original(c)).findFirst().orElse(null);if(owner!=null&&"specialarmor".equals(LegacyContentRegistry.ownerOfItem(a))){Role r=role(a,owner);worn=r!=null&&r.name.equals("fireplate");}}
  synchronized(priorFire){if(worn)priorFire.putIfAbsent(p,LegacyEntityBridge.fireImmune(p));else{Boolean previous=priorFire.remove(p);if(previous!=null)LegacyEntityBridge.fireImmune(p,previous);}}
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_specialarmor"))return b;
  try{if(!HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int eyes=0,msg=0,hooks=0;
   for(MethodNode m:c.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
    InsnList start=new InsnList();start.add(new VarInsnNode(Opcodes.ALOAD,1));start.add(new FieldInsnNode(Opcodes.GETFIELD,"net/minecraft/client/Minecraft","h","Ldc;"));start.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySpecialArmorCompat","fireLifecycle","(Lnet/minecraft/core/entity/player/Player;)V",false));m.instructions.insert(start);hooks++;
    for(AbstractInsnNode insn:m.instructions.toArray()){
     if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("dc")&&f.name.equals("aN")&&f.desc.equals("D")){InsnList add=new InsnList();add.add(new LdcInsnNode(1.62));add.add(new InsnNode(Opcodes.DADD));m.instructions.insert(f,add);eyes++;}
     if(insn instanceof MethodInsnNode call&&call.owner.equals("dc")&&call.name.equals("b")&&call.desc.equals("(Ljava/lang/String;)V")){call.owner="net/minecraft/core/entity/player/Player";call.name="sendMessage";msg++;}
    }
   }
   if(eyes!=6||msg!=4||hooks!=1)return b;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Logger.info("[SpecialArmor] exact original eye-coordinate, chat and fire equipment lifecycle compatibility");return w.toByteArray();
  }catch(Exception e){Logger.warn("[SpecialArmor] exact source patch rejected: "+e);return b;}
 }
}
