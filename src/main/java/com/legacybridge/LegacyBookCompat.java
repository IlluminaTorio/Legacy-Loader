package com.legacybridge;
import java.io.File;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.world.World;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                
                                                                                    
public final class LegacyBookCompat {
 private static final Map<String,String> HASHES=Map.of(
 "mod_wkBookmod","2b7e8033ecb0f4074cf3422d186e3e6f6a83daa5bb6fd3ac18a40b1f55fbbd87",
 "wkItemBook","a48aa8a71f8638fbcfb740b794ede7516aa57093ca8045f2c91fd64c129f49ce",
 "wkWriteBookGui","038669faa3394a938908561435f4a731cc7589e210ec6d73f833ff1b64f8e858",
 "wkContainerCopy","94f568178f87a4614af7dfd21b473fc1a32a95bbed8883ac841e689483757363",
 "wkBlockBookshelf","108be88c85b4c933659da2fb67ae6ab05f065c1321f3252a829ec66607dbd724",
 "wkBookPage","50be2806461c0015dab89f6a7af40fe8d0ecbce5d7813bb2419a2d11fdcc4d35");
 private static final Map<World,Map<Integer,Object>> books=new WeakHashMap<>();
 private static final String HELPER="com/legacybridge/LegacyBookCompat";
 private static World world(){var p=LegacyClientHooks.currentPlayer();return p==null?null:p.world;}
 public static File worldDirectory(){var w=world();if(w==null)throw new IllegalStateException("Bookmod no active world");return LegacyProps303Compat.worldDirectory(w);}
 public static synchronized Object get(ItemStack stack){
  if(stack==null)return null;int id=stack.lb$getWkBookId();if(id<=0)return null;
  var w=world();if(w==null)return null;
  var table=books.computeIfAbsent(w,k->new java.util.HashMap<>());var cached=table.get(id);if(cached!=null)return cached;
  try {var item=stack.getItem();if(item==null||!item.getClass().getName().equals("wkItemBook"))return null;
   var type=Class.forName("wkBookData",false,item.getClass().getClassLoader());
   var data=type.getConstructor(int.class).newInstance(id);table.put(id,data);return data;
  }catch(Exception e){Logger.warn("[Bookmod] original data restore "+e);return null;}
 }
 public static synchronized void set(ItemStack stack,Object data){
  if(stack==null||data==null||!data.getClass().getName().equals("wkBookData"))return;
  try{int id=data.getClass().getField("bookId").getInt(data);if(id<=0)return;stack.lb$setWkBookId(id);var w=world();if(w!=null)books.computeIfAbsent(w,k->new java.util.HashMap<>()).put(id,data);}
  catch(Exception e){Logger.warn("[Bookmod] original data bind "+e);}
 }
 public static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
 public static ItemStack shelfDrop(ItemStack source,int count,int metadata){var copy=source.copy();copy.stackSize=count;return copy;}
 public static boolean bookshelf(String id,Object shim){return "wkbookmod".equals(id)&&shim!=null&&"wkBlockBookshelf".equals(shim.getClass().getName());}
 public static void prepare(java.util.Map<String,java.awt.image.BufferedImage[]> sides,java.util.Map<String,java.awt.image.BufferedImage[][]> variants){
  for(var p:LegacyContentRegistry.blocks())if(p.registered&&bookshelf(p.modId,p.shimBlock)){
   String k=p.modId+":"+p.slug;
   try(var in=LegacyBookCompat.class.getResourceAsStream("/b173assets/terrain.png")){
    if(in==null)continue;var terrain=javax.imageio.ImageIO.read(in);var wood=terrain.getSubimage(64,0,16,16);
    var all=new java.awt.image.BufferedImage[16][];boolean valid=true;
    for(int stage=0;stage<6;stage++){
     var face=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/wk/bookshelf"+stage+".png");if(face==null){valid=false;break;}
     all[stage]=new java.awt.image.BufferedImage[]{wood,wood,face,face,face,face};
    }
    if(valid){sides.put(k,all[0]);variants.put(k,all);}
   }catch(Exception e){Logger.warn("[Bookmod] original shelf art "+e);}
  }
 }
 private static AbstractInsnNode prev(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}

 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String hash=HASHES.get(r.getClassName());if(hash==null||!hash.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(b))))return b;
  ClassNode c=new ClassNode();r.accept(c,0);int fields=0,copies=0,dirs=0,drops=0,clears=0;
  for(MethodNode m:c.methods){
   if(c.name.equals("mod_wkBookmod")&&m.name.equals("getWorldDir")&&m.desc.equals("()Ljava/io/File;")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"worldDirectory","()Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=1;dirs++;
   }
   if(c.name.equals("wkContainerCopy")&&m.name.equals("a")&&m.desc.equals("(Llw;)V")){
    InsnList clear=new InsnList();clear.add(new VarInsnNode(Opcodes.ALOAD,0));clear.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"ResultInv","Llw;"));clear.add(new InsnNode(Opcodes.ICONST_0));clear.add(new InsnNode(Opcodes.ACONST_NULL));clear.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,"lw","a","(ILiz;)V",true));m.instructions.insert(clear);clears++;
   }
   for(AbstractInsnNode ins:m.instructions.toArray()){
    if(ins instanceof FieldInsnNode f&&f.owner.equals("iz")&&f.name.equals("bookData")&&f.desc.equals("LwkBookData;")){
     if(f.getOpcode()==Opcodes.GETFIELD){var get=new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"get","(Liz;)Ljava/lang/Object;",false);m.instructions.set(f,get);m.instructions.insert(get,new TypeInsnNode(Opcodes.CHECKCAST,"wkBookData"));fields++;}
     else if(f.getOpcode()==Opcodes.PUTFIELD){m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"set","(Liz;Ljava/lang/Object;)V",false));fields++;}
    }else if(c.name.equals("wkBlockBookshelf")&&ins instanceof MethodInsnNode drop&&drop.owner.equals("iz")&&drop.name.equals("<init>")&&drop.desc.equals("(III)V")){
      AbstractInsnNode metadataCall=prev(drop),source2=prev(metadataCall),count=prev(source2),field=prev(count),source1=prev(field),dup=prev(source1),create=prev(dup);
      if(!(metadataCall instanceof MethodInsnNode mc)||!mc.owner.equals("iz")||!mc.name.equals("i")||!(field instanceof FieldInsnNode f)||!f.owner.equals("iz")||!f.name.equals("c")||dup==null||dup.getOpcode()!=Opcodes.DUP||!(create instanceof TypeInsnNode t)||!t.desc.equals("iz"))throw new IllegalStateException("unexpected shelf drop shape");
      m.instructions.remove(create);m.instructions.remove(dup);m.instructions.remove(field);
      m.instructions.set(drop,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"shelfDrop","(Liz;II)Liz;",false));drops++;
    }else if(ins instanceof MethodInsnNode call&&call.owner.equals("iz")&&call.name.equals("<init>")&&call.desc.equals("(Liz;)V")){
     AbstractInsnNode prev=call.getPrevious(),dup=prev==null?null:prev.getPrevious(),create=dup==null?null:dup.getPrevious();
     if(dup==null||dup.getOpcode()!=Opcodes.DUP||!(create instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW||!t.desc.equals("iz"))throw new IllegalStateException("unexpected book copy constructor shape");
     m.instructions.remove(create);m.instructions.remove(dup);m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"copy","(Liz;)Liz;",false));copies++;
    }
   }
  }
  Logger.info("[Bookmod] exact "+c.name+" data fields="+fields+" copies="+copies+" worldDir="+dirs+" drops="+drops+" clears="+clears);
  ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
 }
}
