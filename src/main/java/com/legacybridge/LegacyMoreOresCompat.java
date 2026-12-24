package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
                                                                        
                                                                  
public final class LegacyMoreOresCompat{
                                                                  
 public interface BankOne {}
 private static final String[] BANK1_ITEMS={"nang","urag","ameg","tinn","copn","rubg","emeg","citg","semg","nemg","aqug","onyg","jadg","grad","sapg","cing"};
 public static net.minecraft.core.item.ItemStack[] bankOneDrops(Object block,int meta){
  if(!(block instanceof BankOne)||meta<0||meta>=BANK1_ITEMS.length)return null;
  try{
   Class<?> mod=Class.forName("mod_MoreOres",false,block.getClass().getClassLoader());
   Object original=mod.getField(BANK1_ITEMS[meta]).get(null);
   if(original instanceof net.minecraft.src.Item shim)original=shim.toCore();
   if(original instanceof net.minecraft.core.item.Item item && item.id>=0
         && item.id<net.minecraft.core.item.Item.itemsList.length
         && net.minecraft.core.item.Item.itemsList[item.id]==item)
     return new net.minecraft.core.item.ItemStack[]{new net.minecraft.core.item.ItemStack(item,1,0)};
  }catch(ReflectiveOperationException|LinkageError ignored){}
  return null;
 }
                                                                  
                                                                            
                                                                          
                                                                             
 static void restoreStockArt(java.util.Map<String,java.awt.image.BufferedImage> items,
                             java.util.Map<String,java.awt.image.BufferedImage> blocks){
  for(var container:LegacyModManager.loaded()){
   if(!container.active()||!container.entryClasses.contains("mod_MoreOres"))continue;
   try(var archive=LegacyArchiveLayout.open(container.jar)){
    String root=container.classRoot==null?"":container.classRoot;
    var e=archive.getEntry(root+"mod_MoreOres.class");
    if(e==null||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(archive,e)))
          .equals("5509c958072ca54fcac839ef29fef2f5131c4652736f234fb7abbc1e1afdef2b"))continue;
    Class<?> mod=Class.forName("mod_MoreOres",false,container.classLoader);
    var atlas=stockAtlas("gui/items.png");var terrain=stockAtlas("b173assets/terrain.png");
    if(atlas==null||terrain==null)continue;
    String[] fields={"ubro","silb","lpwo","lpst","lpir","lpgo","lpdi"};
    int[] tile={126,23,96,97,98,100,99};
    int count=0;
    for(int i=0;i<fields.length;i++){
     Object original=mod.getField(fields[i]).get(null);
     var pi=LegacyContentRegistry.itemOf(original);
     if(pi==null||!pi.registered||!container.id.equals(pi.modId))continue;
     items.put(pi.modId+":"+pi.slug,atlas.getSubimage((tile[i]%16)*16,(tile[i]/16)*16,16,16));
     if(original instanceof net.minecraft.src.Item shim)shim.iconIndex=tile[i];
     count++;
    }
    Object volatileMatter=mod.getField("vola").get(null);
    var pb=LegacyContentRegistry.blockOf(volatileMatter);
    if(pb!=null&&pb.registered&&container.id.equals(pb.modId)){
     var art=terrain.getSubimage(0,0,16,16);
     blocks.put(pb.modId+":"+pb.slug,art);
     for(var pi:LegacyContentRegistry.items())
      if(pi.registered&&pb.modId.equals(pi.modId)&&pi.shimItem instanceof net.minecraft.src.ItemBlock alias&&alias.getBlockID()==pb.legacyId)
       items.put(pi.modId+":"+pi.slug,art);
     count++;
    }
    Logger.info("[MoreOres] exact original stock atlas images restored="+count+"/8");
   }catch(Exception|LinkageError failure){Logger.warn("[MoreOres] stock art restoration failed: "+failure);}
  }
 }
 private static java.awt.image.BufferedImage stockAtlas(String file) throws java.io.IOException{
  var owner=LegacyMoreOresCompat.class.getProtectionDomain().getCodeSource().getLocation();
  var atlas=owner.toExternalForm().endsWith("/")?new java.net.URL(owner,file):new java.net.URL("jar:"+owner.toExternalForm()+"!/"+file);
  try(var in=atlas.openStream()){
   var image=javax.imageio.ImageIO.read(in);
   return image!=null&&image.getWidth()==256&&image.getHeight()==256?image:null;
  }
 }
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);
  String name=r.getClassName();
  if(!name.equals("ItemMoreOres")&&!name.equals("BlockNewOres")&&!name.equals("mod_MoreOres")&&!name.equals("EntityVolPrimed")&&!name.equals("EntityVolChanger"))return b;
  String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
  boolean primed=name.equals("EntityVolPrimed")&&hash.equals("764a5795cd1562051df4edd4d04f22594aa4e0628d39bdc82bdd9bf703a14de3");
  boolean changer=name.equals("EntityVolChanger")&&hash.equals("c762cd92a0d58b11a5f026debe9f1907e568f48ef0db56dbf6cfb2c135cf2c19");
  if(primed||changer){
   var c=new ClassNode();r.accept(c,0);int n=0;
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("fd")&&call.getOpcode()==Opcodes.INVOKEVIRTUAL){
    if(primed&&m.name.equals("explode")&&call.name.equals("a")&&call.desc.equals("(Lsn;DDDF)Lqx;")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMoreOresVolatileCompat","explode","(Lfd;Lsn;DDDF)Lqx;",false));n++;
    }else if(changer&&m.name.equals("w_")&&call.name.equals("b")&&call.desc.equals("(Lsn;)Z")){
     m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMoreOresVolatileCompat","spawn","(Lfd;Lsn;)Z",false));n++;
    }
   }
   if(n!=1)return b;var w=new ClassWriter(0);c.accept(w);
   Logger.info("[MoreOres] scoped original volatile terminal action to authoritative world "+name);
   return w.toByteArray();
  }
                                                                         
                                                                          
                                                                            
  if(name.equals("mod_MoreOres")&&hash.equals("5509c958072ca54fcac839ef29fef2f5131c4652736f234fb7abbc1e1afdef2b")){
   var c=new ClassNode();r.accept(c,0);int n=0,scarlet=0,onyx=0,lava=0;
   for(var m:c.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z"))
    for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("dc")&&
      ((f.name.equals("bC")&&f.desc.equals("Z"))||(f.name.equals("bz")&&f.desc.equals("I"))||(f.name.equals("bk")&&f.desc.equals("F")))){
       m.instructions.set(f,new InsnNode(Opcodes.POP2));n++;
    }else if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("dc")&&call.name.equals("d_")&&call.desc.equals("(I)V")){
       m.instructions.set(call,new InsnNode(Opcodes.POP2));scarlet++;
    }else if(i instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.PUTSTATIC&&field.owner.equals("mod_MoreOres")&&field.name.equals("onyxeq")&&field.desc.equals("Z")){
       m.instructions.set(field,new InsnNode(Opcodes.POP));onyx++;
    }else if(i instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.PUTSTATIC&&field.owner.equals("mod_MoreOres")&&field.desc.equals("I")&&(field.name.equals("titd")||field.name.equals("sild"))){
       m.instructions.set(field,new InsnNode(Opcodes.POP));lava++;
    }
   if(n!=4||scarlet!=1||onyx!=2||lava!=4)return b;
   var w=new ClassWriter(0);c.accept(w);
   Logger.info("[MoreOres] moved 11 original crown and silver/titanium client operations to per-player native hooks");
   return w.toByteArray();
  }
                                                                        
                                                                            
                                                                            
                                                          
  if(name.equals("BlockNewOres")&&hash.equals("38ebbdb63ce63609444c6de2bd645eab6eb3830dacf0ba5ee05139888d91169e")){
   var c=new ClassNode();r.accept(c,0);
   c.interfaces.add("com/legacybridge/LegacyMoreOresCompat$BankOne");
   var m=new MethodNode(Opcodes.ACC_PUBLIC,"b_","(I)I",null,null);
   m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new InsnNode(Opcodes.IRETURN));
   m.maxStack=1;m.maxLocals=2;c.methods.add(m);
   var w=new ClassWriter(0);c.accept(w);
   Logger.info("[MoreOres] preserved original bank1 gem/nugget drop damage=0");
   return w.toByteArray();
  }
  if(!name.equals("ItemMoreOres")||!hash.equals("5ac369d0ae513d1e5dde5d142b7250d58750d48e872b969001299e6e0418d79b"))return b;
  var c=new ClassNode();r.accept(c,0);int n=0;
  for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(I)V"))for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){
   var f=new InsnList();f.add(new VarInsnNode(Opcodes.ALOAD,0));f.add(new IntInsnNode(Opcodes.BIPUSH,10));f.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"gm","e","(I)Lgm;",false));f.add(new InsnNode(Opcodes.POP));m.instructions.insertBefore(i,f);m.maxStack=Math.max(m.maxStack,2);n++;
  }
  if(n!=1)return b;var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[MoreOres] original healer durability patch failed "+e);return b;}}
}
