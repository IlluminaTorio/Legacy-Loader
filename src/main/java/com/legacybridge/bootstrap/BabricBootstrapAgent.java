package com.legacybridge.bootstrap;

import java.io.*;
import java.lang.instrument.Instrumentation;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.CodeSource;
import java.util.*;
import java.util.jar.*;
import java.util.zip.ZipEntry;


public final class BabricBootstrapAgent {
 public static final String RELATIVE="config/legacybridge/babric-launcher-bootstrap.jar";
 public static final String ARG="-javaagent:"+RELATIVE+"=babric-drop-in";
 public static final String MARKER="META-INF/legacybridge-babric-bootstrap-v1";
 private static final String MAGIC="legacybridge-babric-bootstrap-v1\n";
 private static final String AGENT="com.legacybridge.agent.LegacyAgent";
 private static final String DROP="com.legacybridge.agent.BabricDropInAgent";
 private static volatile JarFile retained;
 private BabricBootstrapAgent(){}
 public static void premain(String args,Instrumentation instrumentation){
  if(!"babric-drop-in".equals(args)||instrumentation==null)return;
  try{
   Path game=Path.of(System.getProperty("user.dir")).toRealPath();
   var source=BabricBootstrapAgent.class.getProtectionDomain().getCodeSource();
   if(source==null||!Files.isSameFile(Path.of(source.getLocation().toURI()),game.resolve(RELATIVE)))throw new IOException("bootstrap is not the actual instance-local helper");
   String env=System.getenv("INST_MC_DIR");if(env!=null&&!Path.of(env).toRealPath().equals(game))throw new IOException("launcher game directory mismatch");
   Path selected=select(game);
   if(selected==null){System.err.println("[LegacyBridge bootstrap] No unique enabled compatible Legacy Loader in this instance; no agent installed.");return;}

   for(var c:instrumentation.getAllLoadedClasses())if(c.getName().equals(AGENT)||c.getName().equals(DROP))throw new IOException("LL agent already loaded; preserved existing agent");
   JarFile jar=new JarFile(selected.toFile(),false);retained=jar;
   instrumentation.appendToSystemClassLoaderSearch(jar);
   Class<?> actual=Class.forName(AGENT,true,ClassLoader.getSystemClassLoader());
   Class<?> drop=Class.forName(DROP,false,ClassLoader.getSystemClassLoader());
   if(!sameCodeSource(actual,selected)||!sameCodeSource(drop,selected))throw new IOException("actual selected installed LL agent code source mismatch");
   actual.getMethod("premain",String.class,Instrumentation.class).invoke(null,"babric-drop-in-auto",instrumentation);
  }catch(Exception|LinkageError failure){System.err.println("[LegacyBridge bootstrap] Auto-agent inactive; no deliberate native mod omission: "+failure.getClass().getSimpleName());}
 }
 private static boolean sameCodeSource(Class<?> c,Path p)throws Exception{
  CodeSource s=c.getProtectionDomain().getCodeSource();return c.getClassLoader()==ClassLoader.getSystemClassLoader()&&s!=null&&s.getLocation()!=null&&Files.isSameFile(Path.of(s.getLocation().toURI()),p);
 }
 public static Path select(Path game)throws IOException{
  Path mods=game.resolve("mods");if(!Files.isDirectory(mods,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(mods)||!mods.toRealPath().getParent().equals(game.toRealPath()))return null;
  Path chosen=null;int scanned=0,identified=0;boolean ambiguous=false;
  try(var stream=Files.newDirectoryStream(mods)){
   for(Path p:stream){
    if(++scanned>1024)return null;
    String n=p.getFileName().toString();
    if(!n.endsWith(".jar")||n.startsWith(".")||Files.isHidden(p)||!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(p))continue;
    if(Files.size(p)>64L*1024*1024||Files.size(p)<22)continue;
    try(var z=new JarFile(p.toFile(),false)){
     if(z.size()>32768)continue;
     var meta=z.getJarEntry("fabric.mod.json");if(meta==null)continue;
     Object obj=new Json(new String(read(z,meta,1024*1024),StandardCharsets.UTF_8)).parse();
     if(!(obj instanceof Map<?,?> m)||!"legacybridge".equals(m.get("id")))continue;
     identified++;
     if(!validLL(z,m)){ambiguous=true;continue;}
     chosen=p.toRealPath();
    }catch(IOException|RuntimeException invalid){if(n.toLowerCase(Locale.ROOT).startsWith("legacy-loader-bta")||n.toLowerCase(Locale.ROOT).startsWith("legacybridge"))ambiguous=true;}
   }
  }
  return !ambiguous&&identified==1?chosen:null;
 }
 private static boolean validLL(JarFile z,Map<?,?> metadata)throws IOException{
  if(!(metadata.get("version") instanceof String v)||!v.matches("alpha-0\\.0\\.1-build[0-9]{1,9}"))return false;
  var marker=z.getJarEntry(MARKER);if(marker==null||!MAGIC.equals(new String(read(z,marker,128),StandardCharsets.UTF_8)))return false;
  var mf=z.getJarEntry("META-INF/MANIFEST.MF");if(mf==null||mf.getSize()<0||mf.getSize()>65536)return false;
  var manifest=new Manifest(new ByteArrayInputStream(read(z,mf,65536)));
  return AGENT.equals(manifest.getMainAttributes().getValue("Premain-Class"))&&z.getJarEntry(AGENT.replace('.','/')+".class")!=null&&z.getJarEntry(DROP.replace('.','/')+".class")!=null;
 }
 static byte[] read(JarFile z,ZipEntry e,int cap)throws IOException{
  if(e==null||e.isDirectory()||e.getSize()<0||e.getSize()>cap)throw new IOException("unexpected bounded entry");
  try(var in=z.getInputStream(e)){byte[] b=in.readNBytes(cap+1);if(b.length>cap||b.length!=e.getSize())throw new IOException("entry size invalid");return b;}
 }

 static final class Json {
  final String s; int i,values;
  Json(String s){this.s=s;}
  Object parse()throws IOException{Object v=value(0);ws();if(i!=s.length())throw err();return v;}
  void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
  IOException err(){return new IOException("invalid bounded metadata");}
  boolean eat(char c){ws();if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}
  Object value(int depth)throws IOException{
   if(depth>32||++values>65536)throw err();ws();if(i>=s.length())throw err();char c=s.charAt(i);
   if(c=='{'){i++;var m=new LinkedHashMap<String,Object>();if(eat('}'))return m;do{ws();String k=string();if(!eat(':')||m.containsKey(k))throw err();m.put(k,value(depth+1));}while(eat(','));if(!eat('}'))throw err();return m;}
   if(c=='['){i++;var a=new ArrayList<>();if(eat(']'))return a;do{a.add(value(depth+1));}while(eat(','));if(!eat(']'))throw err();return a;}
   if(c=='"')return string();
   int start=i;while(i<s.length()&&!Character.isWhitespace(s.charAt(i))&&",]}".indexOf(s.charAt(i))<0)i++;
   String token=s.substring(start,i);
   if(token.equals("true"))return Boolean.TRUE;if(token.equals("false"))return Boolean.FALSE;if(token.equals("null"))return null;
   if(!token.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([Ee][+-]?[0-9]+)?"))throw err();return token;
  }
  String string()throws IOException{
   if(i>=s.length()||s.charAt(i++)!='"')throw err();var b=new StringBuilder();
   while(i<s.length()){char c=s.charAt(i++);if(c=='"')return b.toString();if(c<32)throw err();
    if(c!='\\'){b.append(c);continue;}if(i>=s.length())throw err();char e=s.charAt(i++);
    switch(e){case '"','\\','/'->b.append(e);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{if(i+4>s.length())throw err();try{b.append((char)Integer.parseInt(s.substring(i,i+4),16));}catch(NumberFormatException invalid){throw err();}i+=4;}default->throw err();}
   }throw err();
  }
 }
}
