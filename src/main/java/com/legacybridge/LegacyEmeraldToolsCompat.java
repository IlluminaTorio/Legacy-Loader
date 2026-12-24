package com.legacybridge;
import java.util.*;import java.util.zip.ZipFile;import java.security.MessageDigest;
import net.minecraft.core.item.Item;import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;import net.minecraft.core.util.helper.DamageType;
                                                                          
                                                                                
public final class LegacyEmeraldToolsCompat{
 private LegacyEmeraldToolsCompat(){}
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final Map<String,ArmorMaterial> MATERIALS=new HashMap<>();
 private static final String[] NAMES={"mod_Armour","mod_Tools","mod_Rubyshard","bu"};
 private static final String[] HASHES={"6d1bbdb4b15b34f9d94f04db28a6a7e4ce9c93c6cf30c40b029f7457f0aa315e","cf6a504632fa576257c4ce1abc0c42ad828f2faf07c700ec26552ae8689b0922","8e058f9b447d8339b50ba76df4030205852ad0c05409a111ba3aae487f044978","884bddaa074fa1c29ac3f3ab4dd54f59cec5d328e0bdaf24e0e6707070581e24"};
 public static boolean verified(ZipFile zip,String root){try{if(root==null)root="";var sha=MessageDigest.getInstance("SHA-256");for(int k=0;k<NAMES.length;k++){var e=zip.getEntry(root+NAMES[k]+".class");if(e==null||!HASHES[k].equals(HexFormat.of().formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,e)))))return false;}return true;}catch(Exception e){return false;}}
 public static synchronized boolean original(LegacyModContainer c){return c!=null&&"armour".equals(c.id)&&c.jar!=null&&SOURCE.computeIfAbsent(c,m->{try(var zip=new ZipFile(m.jar)){return verified(zip,m.classRoot);}catch(Exception e){return false;}});}
 private static final int[] IDS={3002,3000,3001,3003,3006,3004,3005,3007,3010,3008,3009,30011};
 private static String role(net.minecraft.src.ItemArmor item,LegacyModContainer c){if(item==null||item.getClass()!=net.minecraft.src.ItemArmor.class||!original(c))return null;int slot=item.getArmorPiece(),render=item.getRenderIndex();if(slot<0||slot>=4||render<15||render>17||item.legacyId!=IDS[(render-15)*4+slot])return null;return new String[]{"emerald","ruby","onyx"}[render-15];}
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){return role(item,c)!=null;}
 public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer c){String r=role(item,c);if(r==null)return null;synchronized(MATERIALS){return MATERIALS.computeIfAbsent(r,n->{var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","emeraldtools_"+n),160);m.withProtectionPercentage(DamageType.COMBAT,60);m.withProtectionPercentage(DamageType.BLAST,60);m.withProtectionPercentage(DamageType.FIRE,95);m.withProtectionPercentage(DamageType.FALL,60);ArmorMaterial.register(m);return m;});}}
 public static String layerAlias(String file){return file.matches("(emerald|ruby|onyx)_[12]\\.png")?"emeraldtools_"+file:null;}
 public static java.awt.image.BufferedImage layer(LegacyModContainer c,String file){if(!original(c)||layerAlias(file)==null)return null;try(var zip=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;var e=zip.getEntry(root+"Put In Armor Folder/"+file);if(e!=null)try(var in=zip.getInputStream(e)){return javax.imageio.ImageIO.read(in);}}catch(Exception ignored){}return null;}
                                                                           
                                                                       
                                                                             
 public static byte[] transform(byte[] raw){var reader=new org.objectweb.asm.ClassReader(raw);if(!"mod_Tools".equals(reader.getClassName()))return raw;var node=new org.objectweb.asm.tree.ClassNode();reader.accept(node,0);int count=0;
  for(var m:node.methods)if("<clinit>".equals(m.name))for(var n=m.instructions.getFirst();n!=null;n=n.getNext())if(n instanceof org.objectweb.asm.tree.IntInsnNode id&&id.operand==133&&id.getOpcode()==org.objectweb.asm.Opcodes.SIPUSH){
   var next=n.getNext();if(next instanceof org.objectweb.asm.tree.FieldInsnNode f&&f.owner.equals("bu")&&f.name.equals("ONYX")&&f.desc.equals("Lbu;")){id.operand=3014;count++;}
  }
  if(count!=1)throw new IllegalStateException("Emerald Tools exact Onyx Pick ID pattern "+count);var w=new org.objectweb.asm.ClassWriter(0);node.accept(w);return w.toByteArray();
 }
 public static void registerLegacyAlias(LegacyContentRegistry.PendingItem p){if(p==null||!"armour".equals(p.modId)||p.legacyId!=3014||!(p.shimItem instanceof net.minecraft.src.ItemPickaxe)||!(p.btaItem instanceof Item it)||!"onip_3014".equals(p.slug))return;
  LegacyModContainer c=BridgeRuntime.owner(null);if(!original(c))for(var m:LegacyModManager.loaded())if(original(m)){c=m;break;}
  if(!original(c))return;
  var key=new NamespaceID("armour","item/onip_133").makePermanent();Object old=Item.itemsMap.putIfAbsent(key,it);if(old==null||old==it)Item.nameToIdMap.putIfAbsent("item.armour.onip_133",it.id);else Logger.warn("[emeraldtools] old Onyx Pick key occupied, left untouched: "+key);
 }
                                                                            
                                                                          
                                                                         
                                                                        
                                                                           
 public static void registerOreAlias(LegacyContentRegistry.PendingBlock p){
  if(p==null||!"armour".equals(p.modId)||p.legacyId!=97||p.shimBlock==null||!"BlockEmerald".equals(p.shimBlock.getClass().getName())||!(p.btaBlock instanceof net.minecraft.core.block.Block<?> b))return;
  LegacyModContainer c=BridgeRuntime.owner(null);if(!original(c))for(var m:LegacyModManager.loaded())if(original(m)){c=m;break;}
  if(!original(c))return;var it=b.asItem();if(it==null)return;
  var key=new NamespaceID("armour","item/block_97").makePermanent();Object old=Item.itemsMap.putIfAbsent(key,it);if(old==null||old==it){
   Item.nameToIdMap.putIfAbsent("item.armour.block_97",it.id);
   Integer slot=LegacyIdMap.savedItemSlot("armour",97);
   if(slot!=null&&slot>0&&slot<Item.itemsList.length&&Item.itemsList[slot]==null){Item.itemsList[slot]=it;Logger.info("[emeraldtools] restored saved Emerald Ore inventory slot "+slot);}
  }
 }
}
