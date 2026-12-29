package com.legacybridge.tools;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;


public final class RepairRin {
 static final String HASH="e5714d8787289d6a20f8d035a36b2d7a6d3b2830a5a84d040ec04f6ae896e37f", ID="shieldmod";
 static final Map<String,Object> RULE=Map.of("-depends",Map.of("minecraft","*"),"+depends",Map.of("minecraft","8.0.1"));
 static void require(boolean v,String msg)throws IOException{if(!v)throw new IOException(msg);}
 static String sha(Path p)throws Exception{var md=MessageDigest.getInstance("SHA-256");try(var in=Files.newInputStream(p)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}return HexFormat.of().formatHex(md.digest());}
 static String text(byte[] b)throws IOException{String s=new String(b,StandardCharsets.UTF_8);return s.startsWith("\ufeff")?s.substring(1):s;}
 @SuppressWarnings("unchecked") static Map<String,Object> map(Object o,String label)throws IOException{require(o instanceof Map<?,?>,label+" must be a JSON object");return (Map<String,Object>)o;}
 static Path root(Path requested)throws IOException{
  var p=requested.toAbsolutePath().normalize();require(Files.isDirectory(p),"Minecraft directory not found: "+p);require(p.toRealPath().equals(p),"Directory links are not supported");
  if(p.getFileName()!=null&&p.getFileName().toString().equalsIgnoreCase("mods"))p=p.getParent();
  else if(!Files.isDirectory(p.resolve("mods"))&&p.getParent()!=null&&Files.isDirectory(p.getParent().resolve("mods")))p=p.getParent();
  require(Files.isDirectory(p.resolve("mods")),"Select the instance minecraft directory (contains mods/)");return p;
 }
 static Path exact(Path r)throws Exception{
  Path mods=r.resolve("mods");require(mods.toRealPath().equals(mods),"Mods directory link is not supported");Path found=null;int ids=0;
  try(var list=Files.list(mods)){for(Path p:list.toList()){
   if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||!p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))continue;
   try(ZipFile z=new ZipFile(p.toFile())){var e=z.getEntry("fabric.mod.json");if(e==null)continue;require(e.getSize()>=0&&e.getSize()<2_000_000,"Oversized mod metadata: "+p.getFileName());Map<String,Object> m;
    try(var in=z.getInputStream(e)){m=map(Json.parse(text(in.readNBytes(2_000_001))),"mod metadata");}
    if(!ID.equals(m.get("id")))continue;ids++;if(HASH.equals(sha(p))&&"1.1.7".equals(m.get("version"))&&"~7.3".equals(map(m.get("depends"),"dependencies").get("minecraft")))found=p;
   }catch(ZipException e){throw new IOException("Unreadable root mod; refusing to change configuration: "+p.getFileName(),e);}
  }}
  require(ids==1&&found!=null,"Need exactly one original Rin's Fortress 1.1.7 JAR in root mods/ (matching SHA-256). No files changed.");return found;
 }
 public static void main(String[] args){try{require(args.length<=1,"Usage: java -jar Repair-Rin.jar [minecraft-directory]");Path r=root(Path.of(args.length==1?args[0]:"."));Path mod=exact(r);Path dir=r.resolve("config"),file=dir.resolve("fabric_loader_dependencies.json");
  require(!Files.isSymbolicLink(dir)&&!Files.isSymbolicLink(file),"Configuration links are not supported");if(Files.exists(dir))require(Files.isDirectory(dir)&&dir.toRealPath().equals(dir),"Invalid config directory");
  byte[] before=Files.exists(file)?Files.readAllBytes(file):null;Map<String,Object> root=before==null?new LinkedHashMap<>():map(Json.parse(text(before)),"existing root");Map<String,Object> overrides;
  if(before==null){root.put("version",1);overrides=new LinkedHashMap<>();root.put("overrides",overrides);}else{require(root.get("version") instanceof Number n&&n.doubleValue()==1.0,"Unsupported config version");overrides=map(root.get("overrides"),"existing overrides");}
  if(overrides.containsKey(ID)){require(RULE.equals(overrides.get(ID)),"Existing shieldmod override conflicts. No file changed; review that entry manually.");System.out.println("Already repaired. No files changed.");return;}
  overrides.put(ID,RULE);byte[] after=(Json.write(root)+"\n").getBytes(StandardCharsets.UTF_8);require(HASH.equals(sha(mod)),"Mod changed during repair");Files.createDirectories(dir);Path tmp=Files.createTempFile(dir,"ll-rin-",".tmp");Path backup=null;
  try{Files.write(tmp,after);require(!Files.isSymbolicLink(file)&&!Files.isSymbolicLink(dir)&&HASH.equals(sha(mod)),"Input changed during repair");require(before==null?!Files.exists(file):Files.exists(file)&&Arrays.equals(before,Files.readAllBytes(file)),"Config changed during repair");
   if(before!=null){backup=dir.resolve("fabric_loader_dependencies.json.ll-rin-backup-"+DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss").format(LocalDateTime.now())+"-"+UUID.randomUUID()+".bak");Files.write(backup,before,StandardOpenOption.CREATE_NEW);}
   require(before==null?!Files.exists(file):Arrays.equals(before,Files.readAllBytes(file)),"Config changed during backup");Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(tmp);}
  System.out.println("REPAIRED: "+file);if(backup!=null)System.out.println("Backup: "+backup);System.out.println("Only shieldmod's Minecraft dependency changed. Original JAR is untouched. Remove this override before replacing/upgrading Rin's Fortress.");
 }catch(Exception e){System.err.println("NOT CHANGED / repair refused: "+e.getMessage());System.exit(1);}}

 static final class Json {
  final String s;int p;Json(String s){this.s=s;}
  static Object parse(String s)throws IOException{Json j=new Json(s);Object o=j.value(0);j.ws();require(j.p==s.length(),"Trailing JSON data");return o;}
  void ws(){while(p<s.length()&&" \r\n\t".indexOf(s.charAt(p))>=0)p++;}
  boolean take(char c){ws();if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
  void expect(char c)throws IOException{require(take(c),"Expected JSON character "+c+" at "+p);}
  Object value(int d)throws IOException{require(d<64,"JSON nesting limit");ws();require(p<s.length(),"Unexpected end of JSON");char c=s.charAt(p);if(c=='{'){p++;var m=new LinkedHashMap<String,Object>();if(take('}'))return m;do{String k=str();require(!m.containsKey(k),"Duplicate JSON key: "+k);expect(':');m.put(k,value(d+1));}while(take(','));expect('}');return m;}if(c=='['){p++;var a=new ArrayList<>();if(take(']'))return a;do{a.add(value(d+1));}while(take(','));expect(']');return a;}if(c=='"')return str();for(String lit:new String[]{"true","false","null"})if(s.startsWith(lit,p)){p+=lit.length();return lit.equals("null")?null:Boolean.valueOf(lit);}int start=p;while(p<s.length()&&"0123456789-+.eE".indexOf(s.charAt(p))>=0)p++;String n=s.substring(start,p);require(n.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?"),"Invalid JSON number at "+start);try{return new java.math.BigDecimal(n);}catch(NumberFormatException e){throw new IOException("Invalid number",e);}}
  String str()throws IOException{expect('"');var b=new StringBuilder();while(p<s.length()){char c=s.charAt(p++);if(c=='"')return b.toString();require(c>=32,"Unescaped control character");if(c!='\\'){b.append(c);continue;}require(p<s.length(),"Incomplete JSON escape");c=s.charAt(p++);switch(c){case '"','\\','/'->b.append(c);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{require(p+4<=s.length(),"Incomplete unicode escape");try{b.append((char)Integer.parseInt(s.substring(p,p+4),16));}catch(NumberFormatException e){throw new IOException("Invalid unicode escape",e);}p+=4;}default->throw new IOException("Invalid escape");}}throw new IOException("Unclosed JSON string");}
  static String write(Object o){if(o==null)return "null";if(o instanceof String s)return quote(s);if(o instanceof Number||o instanceof Boolean)return o.toString();if(o instanceof Map<?,?> m){var j=new StringJoiner(",","{","}");for(var e:m.entrySet())j.add(quote((String)e.getKey())+":"+write(e.getValue()));return j.toString();}if(o instanceof List<?> a){var j=new StringJoiner(",","[","]");for(var v:a)j.add(write(v));return j.toString();}throw new IllegalArgumentException();}
  static String quote(String s){var b=new StringBuilder("\"");for(char c:s.toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}
 }
}
