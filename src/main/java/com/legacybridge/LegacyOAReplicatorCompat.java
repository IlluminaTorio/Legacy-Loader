package com.legacybridge;

import java.security.MessageDigest;
import java.util.*;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ByteTag;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                             
                                                                       
public final class LegacyOAReplicatorCompat {
 private static final String HASH="4e2fb7940901acb6ec5ae92ae23ae5cf80d8d7d1397826b98bf908ab1099b185";
 private static final String TILE="ReplicatorMachineParts/TileEntityreplicatorMachine",SELF="com/legacybridge/LegacyOAReplicatorCompat",STACK="Lnet/minecraft/src/ItemStack;";
 public static boolean match(byte[] bytes){try{return TILE.equals(new ClassReader(bytes).getClassName())&&"22a4a0aec95542caab0ef50a39403b6eee353689c025f1eb25959bcbb19fc5ca".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));}catch(Exception e){return false;}}
 public static boolean verified(java.io.File archive){try{return archive!=null&&HASH.equals(LegacyArchiveCache.fingerprint(archive.toPath()));}catch(Exception e){return false;}}
 public static boolean original(){try{for(var c:LegacyModManager.loaded())if(c.id.equals("oacore")&&c.jar!=null&&verified(c.jar))return true;}catch(Exception ignored){}return false;}
 public static boolean block(Object shim){return shim!=null&&"ReplicatorMachineParts.BlockReplicatorMachine".equals(shim.getClass().getName())&&original();}
 public static boolean active(Object shim){try{var f=shim.getClass().getDeclaredField("isActive");f.setAccessible(true);return f.getBoolean(shim);}catch(Exception e){return false;}}
 public static byte[] remapMapped(byte[] bytes){
  try{var c=new ClassNode();new ClassReader(bytes).accept(c,0);int can=0,limit=0,add=0,save=0,load=0;
   for(var m:c.methods){
    if(m.name.equals("canReplicate")&&m.desc.equals("()Z")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"canReplicate","(Ljava/lang/Object;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));can++;
    }else if(m.name.equals("replicateItem")&&m.desc.equals("(Z)V"))for(var i:m.instructions.toArray()){
     if(i instanceof IntInsnNode v&&v.getOpcode()==Opcodes.BIPUSH&&v.operand==64){m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,0));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"outputLimit","(Ljava/lang/Object;)I",false));limit++;}
    }else if(m.name.equals("addItemHelper")&&m.desc.equals("("+STACK+"ZII)Z")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));for(int a=2;a<=4;a++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,a));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"addPipe","(Ljava/lang/Object;"+STACK+"ZII)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));add++;
    }else if(m.name.equals("writeAdditionalData")&&m.desc.equals("(Lcom/mojang/nbt/tags/CompoundTag;)V")){
     for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){var in=new InsnList();in.add(new VarInsnNode(Opcodes.ALOAD,0));in.add(new VarInsnNode(Opcodes.ALOAD,1));in.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"saveNative","(Ljava/lang/Object;Lcom/mojang/nbt/tags/CompoundTag;)V",false));m.instructions.insertBefore(i,in);save++;}
    }else if(m.name.equals("readAdditionalData")&&m.desc.equals("(Lcom/mojang/nbt/tags/CompoundTag;)V")){
     var first=new InsnList();first.add(new VarInsnNode(Opcodes.ALOAD,1));first.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"normalizeLegacy","(Lcom/mojang/nbt/tags/CompoundTag;)Lcom/mojang/nbt/tags/CompoundTag;",false));first.add(new VarInsnNode(Opcodes.ASTORE,1));m.instructions.insert(first);
     for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){var in=new InsnList();in.add(new VarInsnNode(Opcodes.ALOAD,0));in.add(new VarInsnNode(Opcodes.ALOAD,1));in.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"loadNative","(Ljava/lang/Object;Lcom/mojang/nbt/tags/CompoundTag;)V",false));m.instructions.insertBefore(i,in);load++;}
    }
   }
   if(can!=1||limit!=2||add!=1||save!=1||load!=1){Logger.warn("[OAReplicator] exact sites rejected "+can+"/"+limit+"/"+add+"/"+save+"/"+load);return bytes;}
   var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[OAReplicator] exact remap failed "+e);return bytes;}
 }
 private record Api(Object recipes,java.lang.reflect.Method result){}
 private static final ClassValue<Api> API=new ClassValue<>(){protected Api computeValue(Class<?> tile){try{
  var cls=Class.forName("ReplicatorMachineParts.ReplicatingMachineRecipes",true,tile.getClassLoader());return new Api(cls.getMethod("Replicating").invoke(null),cls.getMethod("getReplicatingResult",ItemStack.class));
 }catch(Exception e){throw new IllegalStateException(e);}}};
 private static boolean valid(net.minecraft.core.item.ItemStack s){return s!=null&&s.getItem()!=null&&s.stackSize>0;}
 private static boolean same(net.minecraft.core.item.ItemStack a,net.minecraft.core.item.ItemStack b){return valid(a)&&valid(b)&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData().getValue(),b.getData().getValue());}
 private static int limit(net.minecraft.core.item.ItemStack s){return valid(s)?Math.min(64,s.getMaxStackSize()):0;}
 public static int outputLimit(Object tile){if(!(tile instanceof IInventory inv))return 0;var s=inv.getStackInSlot(2);return s==null?0:limit(s.toCore());}
 public static boolean canReplicate(Object tile){if(!(tile instanceof IInventory inv))return false;
  try{var input=inv.getStackInSlot(0);if(input==null||!valid(input.toCore()))return false;var api=API.get(tile.getClass());var result=(ItemStack)api.result().invoke(api.recipes(),input);
   if(result==null)return false;var nativeResult=result.toCore();if(!valid(nativeResult)||nativeResult.stackSize>limit(nativeResult))return false;
   var output=inv.getStackInSlot(2);if(output==null)return true;var n=output.toCore();return same(n,nativeResult)&&(long)n.stackSize+nativeResult.stackSize<=limit(n);
  }catch(Exception e){return false;}
 }
 public static boolean addPipe(Object tile,ItemStack input,boolean actual,int first,int second){
  if(!(tile instanceof IInventory inv)||input==null||first<0||first>4)return false;
  if(tile instanceof net.minecraft.core.block.entity.TileEntity t){var w=com.legacybridge.bridge.LegacyEngineBridge.getTEWorld(t);if(w==null||w.isClientSide)return false;}
  var incoming=input.toCore();if(!valid(incoming))return false;boolean accepted=false;int[] slots=second>=0&&second<5&&second!=first?new int[]{first,second}:new int[]{first};
  for(int slot:slots){var old=inv.getStackInSlot(slot);if(old==input)continue;var n=old==null?null:old.toCore();if(n!=null&&!same(n,incoming))continue;
   int remaining=ItemStack.legacyStackCount(input);int room=limit(incoming)-(n==null?0:n.stackSize);int count=Math.min(remaining,room);if(count<=0)continue;if(!actual)return true;
   var copy=(n==null?incoming:n).copy();copy.stackSize=(n==null?0:n.stackSize)+count;inv.setInventorySlotContents(slot,ItemStack.of(copy));ItemStack.legacyStackCount(input,remaining-count);accepted=true;if(remaining==count)break;
  }if(accepted)inv.onInventoryChanged();return accepted;
 }
 private static final String NATIVE="LLReplicatorNative";
 public static CompoundTag normalizeLegacy(CompoundTag original){
  var tag=original.clone();var list=tag.getList("Items");
  for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof CompoundTag row&&row.getTagOrDefault("Count",null) instanceof ByteTag)row.putShort("Count",(short)row.getByte("Count"));
  return tag;
 }
 public static void saveNative(Object tile,CompoundTag tag){
  if(!(tile instanceof IInventory inv))return;
  var list=tag.getList("Items");for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof CompoundTag row){
   int slot=row.getByte("Slot")&255;var s=slot<5?inv.getStackInSlot(slot):null;var core=s==null?null:s.toCore();
   if(valid(core))row.putCompound(NATIVE,core.writeToNBT(new CompoundTag()));
  }
 }
 public static void loadNative(Object tile,CompoundTag tag){
  if(!(tile instanceof IInventory inv))return;
  var list=tag.getList("Items");for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof CompoundTag row){
   int slot=row.getByte("Slot")&255;if(slot<5&&row.getTagOrDefault(NATIVE,null) instanceof CompoundTag ext){
    var s=net.minecraft.core.item.ItemStack.readItemStackFromNbt(ext);
    if(valid(s)&&s.stackSize==row.getShort("Count")&&(short)s.getMetadata()==row.getShort("Damage"))inv.setInventorySlotContents(slot,ItemStack.of(s));
   }
  }
                                                                            
                                                                         
  if(tag.getShort("AmtLeft")>0&&tag.getShort("lastCAmt")>0)try{
   var f=tile.getClass().getDeclaredField("currentItemBurnTime");f.setAccessible(true);f.setInt(tile,tag.getShort("lastCAmt"));
  }catch(ReflectiveOperationException e){throw new IllegalStateException("OA Replicator current circuit",e);}
 }

}
