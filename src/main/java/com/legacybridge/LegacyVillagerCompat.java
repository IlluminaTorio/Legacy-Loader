package com.legacybridge;
import java.io.IOException;
import java.nio.file.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                             
public final class LegacyVillagerCompat {
 static void install(LegacyModScanner.ScanResult source)throws IOException{
  if(source==null||!source.modClassNames.contains("mod_VillagerMob")||source.parentJar==null)return;
                                                                                        
  try(ZipFile verify=new ZipFile(source.jar)){
   var cls=verify.getEntry("mod_VillagerMob.class");if(cls==null)return;
   byte[] data;try(var in=verify.getInputStream(cls)){data=in.readNBytes(65536);}
   try{if(!"2b3f3865d4705a702afe5eeb0831aa42df2cb92088bbc3ecf58c096e88e62b2d".equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return;}catch(java.security.NoSuchAlgorithmException e){return;}
  }
  try(ZipFile zip=new ZipFile(source.parentJar)){
   Path root=FabricPaths.gameDir().resolve("config").resolve("villagers");
   requireDir(root.getParent());requireDir(root);
   for(String name:new String[]{"male.txt","female.txt"}){
    Path file=root.resolve(name);if(Files.exists(file,LinkOption.NOFOLLOW_LINKS))continue;
    var entry=zip.getEntry("config/villagers/"+name);if(entry==null||entry.isDirectory()||entry.getSize()<=0||entry.getSize()>65536)continue;
    byte[] data;try(var in=zip.getInputStream(entry)){data=in.readNBytes(65537);}
    if(data.length>65536)continue;
    try{Files.write(file,data,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);Logger.info("[villagermob] installed original missing names "+name);}catch(FileAlreadyExistsException ignored){}
   }
  }
 }
 private static void requireDir(Path path)throws IOException{
  try{Files.createDirectory(path);}catch(FileAlreadyExistsException ignored){if(!Files.isDirectory(path,LinkOption.NOFOLLOW_LINKS))throw new IOException("Villager name configuration location is not a directory");}
 }
 public static void greet(net.minecraft.core.entity.player.Player player,String message){
                                                                            
  if(player!=null)player.sendMessage(message);
 }
 public static void dropHeld(net.minecraft.core.entity.Entity entity){
  try{
   var field=entity.getClass().getField("heldItem");Object value=field.get(entity);
   if(value instanceof net.minecraft.src.ItemStack legacy){
    var stack=legacy.toCore();if(stack!=null&&stack.getItem()!=null&&stack.stackSize>0){entity.dropItem(stack.copy(),0f);field.set(entity,null);}
   }
  }catch(ReflectiveOperationException|RuntimeException failure){Logger.warn("[villagermob] item death drop "+failure);}
 }
 public static void waitStill(net.minecraft.core.entity.Mob mob){
  if(mob instanceof net.minecraft.core.entity.MobPathfinder path){path.setPathToEntity(null);path.setTarget(null);}
  com.legacybridge.bridge.LegacyEntityBridge.moveForward(mob,0f);
  com.legacybridge.bridge.LegacyEntityBridge.moveStrafing(mob,0f);
  try{com.legacybridge.bridge.LegacyEntityBridge.setJumping(mob,false);}catch(IllegalAccessException e){throw new IllegalStateException(e);}
 }
 public static void consume(net.minecraft.src.ItemStack stack,int remaining,net.minecraft.core.entity.player.Player player){
  if(player==null||player.getGamemode().hasBlockConsumption())stack.stackSize=remaining;
 }
 public static byte[] remapOriginal(byte[] data){
  ClassReader reader=new ClassReader(data);String type=reader.getClassName();
  String sha=switch(type){case "EntityVillager"->"2fb557e9a8ac01969cde0434a7cad9276f7b2ec18666168c67d8a91efa4549e9";case "ItemVillagerEgg"->"4213cbfd7c8b65834e79fed2ec078ee5e44bc039fc56966a749dbd3265f673bb";default->null;};
  if(sha==null)return data;
  try{if(!sha.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return data;}catch(Exception e){return data;}
  ClassNode c=new ClassNode();reader.accept(c,0);
  for(MethodNode m:c.methods){
   if(type.equals("ItemVillagerEgg")){
    if(m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lgs;)Liz;"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("iz")&&f.name.equals("a")&&f.desc.equals("I")){
     m.instructions.insertBefore(f,new VarInsnNode(Opcodes.ALOAD,3));m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyVillagerCompat","consume","(Liz;ILgs;)V",false));
    }
    continue;
   }
   if(m.name.equals("f_")&&m.desc.equals("()V")){
                                                                                       
                                                                                    
    LabelNode wander=new LabelNode();InsnList guard=new InsnList();
    guard.add(new VarInsnNode(Opcodes.ALOAD,0));guard.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"EntityVillager","isVillagerWaiting","()Z",false));
    guard.add(new JumpInsnNode(Opcodes.IFEQ,wander));guard.add(new VarInsnNode(Opcodes.ALOAD,0));
    guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyVillagerCompat","waitStill","(Lls;)V",false));guard.add(new InsnNode(Opcodes.RETURN));
    guard.add(wander);guard.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(guard);
   }
   if(m.name.equals("a")&&m.desc.equals("(Lgs;)Z"))for(AbstractInsnNode i:m.instructions.toArray()){
    if(i instanceof MethodInsnNode call&&call.owner.equals("gs")&&call.name.equals("b")&&call.desc.equals("(Ljava/lang/String;)V"))m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyVillagerCompat","greet","(Lgs;Ljava/lang/String;)V",false));
    if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("iz")&&f.name.equals("a")&&f.desc.equals("I")&&f.getPrevious()!=null&&f.getPrevious().getOpcode()==Opcodes.ISUB){
     m.instructions.insertBefore(f,new VarInsnNode(Opcodes.ALOAD,1));m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyVillagerCompat","consume","(Liz;ILgs;)V",false));
    }
   }
   if(m.name.equals("q")&&m.desc.equals("()V")){
    m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyVillagerCompat","dropHeld","(Lsn;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));
   }
  }
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
}
