package com.legacybridge;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                            
                                                                         
                                               
public final class LegacyFriendOffline {
 private LegacyFriendOffline(){}
 public static InputStream local(URL url)throws IOException{
  if(url==null)return InputStream.nullInputStream();String p=url.getPath();String name=p.endsWith("/motd.txt")?"motd.txt":p.endsWith("/bl.txt")?"bl.txt":null;
  if(name==null)return InputStream.nullInputStream();Path f=FabricPaths.gameDir().resolve("mod_Friend").resolve(name);return Files.isRegularFile(f)?Files.newInputStream(f):InputStream.nullInputStream();
 }
 public static String randomLine(java.util.List<String> lines,java.util.Random r){return lines==null||lines.isEmpty()?"":lines.get(r.nextInt(lines.size()));}
 public static byte[] remapOriginal(byte[] b){var r=new ClassReader(b);if(!r.getClassName().equals("oku_ReadLines"))return b;
  try{if(!"f97c878c1df7c0ecea69a72c5e67866e0d8121262f4bc67eae8c7872e0dcc082".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int url=0,random=0;
   for(MethodNode m:c.methods){if(m.name.equals("readUrl")&&m.desc.equals("(Ljava/net/URL;)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("java/net/URL")&&call.name.equals("openStream")&&call.desc.equals("()Ljava/io/InputStream;")){m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFriendOffline","local","(Ljava/net/URL;)Ljava/io/InputStream;",false));url++;}
    if(m.name.equals("getRandomLine")&&m.desc.equals("()Ljava/lang/String;")){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"lines","Ljava/util/List;"));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"rand","Ljava/util/Random;"));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFriendOffline","randomLine","(Ljava/util/List;Ljava/util/Random;)Ljava/lang/String;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));random++;}}
   if(url!=1||random!=1)throw new IllegalStateException("source shape "+url+","+random);ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(w);Logger.info("[Friend] optional historical HTTP reads disabled; local text supported");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Friend] exact offline patch rejected: "+e);return b;}}
}
