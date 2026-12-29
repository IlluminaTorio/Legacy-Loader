package com.legacybridge.bootstrap;

import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.channels.FileChannel;
import java.nio.charset.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.security.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.jar.*;
import java.util.zip.ZipEntry;


public final class BabricLauncherConfig {
 private static final String STATUS="babric-launcher-status.txt", LOCK="babric-launcher-setup.lock";
 private static final int CAP=2*1024*1024;
 private static final String BOOT="com.legacybridge.bootstrap.BabricBootstrapAgent", MAIN="com.legacybridge.bootstrap.BabricLauncherConfig";
 private BabricLauncherConfig(){}
 private record Parent(ProcessHandle process,String family,String executable,long started){}
 private record Layout(Path game,Path instance,Path cfg,Path local,String family){}
 private record Snapshot(Ini instance,String effective,boolean localOverride,String digest){}
 private static boolean regular(Path p){return Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(p);}
 private static String launcherFamily(String command){
  try{String n=Path.of(command).getFileName().toString().toLowerCase(Locale.ROOT);return switch(n){case "prismlauncher","prismlauncher.exe"->"prism";case "multimc","multimc.exe"->"multimc";default->null;};}catch(RuntimeException invalid){return null;}
 }
 private static long born(ProcessHandle p){return p.info().startInstant().map(Instant::toEpochMilli).orElse(-1L);}
 private static Parent parent(ProcessHandle game){
  var current=game.parent().orElse(null);
  for(int n=0;n<6&&current!=null;n++,current=current.parent().orElse(null)){
   String c=current.info().command().orElse("");String family=launcherFamily(c);long start=born(current);
   if(family!=null&&start>=0&&current.isAlive())return new Parent(current,family,c,start);
  }return null;
 }
 private static Layout layout(Path game,String family)throws IOException{
  Path real=game.toRealPath();
  if(!Path.of(System.getProperty("user.dir")).toRealPath().equals(real))throw new IOException("working directory mismatch");
  String gd=System.getenv("INST_MC_DIR"),id=System.getenv("INST_ID"),inst=System.getenv("INST_DIR");
  if(gd==null||inst==null||id==null||!Path.of(gd).toRealPath().equals(real))throw new IOException("launcher instance environment unavailable");
  Path root=real.getParent();if(root==null||!Path.of(inst).toRealPath().equals(root)||!root.getFileName().toString().equals(id)||!(real.getFileName().toString().equals("minecraft")||real.getFileName().toString().equals(".minecraft")))throw new IOException("launcher instance mismatch");
  Path cfg=root.resolve("instance.cfg"),pack=root.resolve("mmc-pack.json");
  if(!regular(cfg)||!regular(pack))throw new IOException("instance files unavailable");
  Object data=new BabricBootstrapAgent.Json(utf(read(pack,CAP))).parse();
  if(!(data instanceof Map<?,?> m)||!(m.get("components") instanceof List<?> list)||list.isEmpty()||!list.stream().anyMatch(x->x instanceof Map<?,?> comp&&"net.minecraft".equals(comp.get("uid"))))throw new IOException("unrecognized instance pack");
  var ini=new Ini(read(cfg,CAP));if(!"OneSix".equals(ini.value("InstanceType")))throw new IOException("unsupported instance type");
  Path config=real.resolve("config"),local=config.resolve("legacybridge");
  ensureDirectory(config);ensureDirectory(local);
  return new Layout(real,root,cfg,local,family);
 }
 private static void ensureDirectory(Path p)throws IOException{
  if(!Files.exists(p,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(p);
  if(!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(p))throw new IOException("unsafe instance config directory");
 }
 private static byte[] read(Path p,int limit)throws IOException{
  if(!regular(p)||Files.size(p)>limit)throw new IOException("unsupported instance file");
  try(var in=Files.newInputStream(p)){byte[] b=in.readNBytes(limit+1);if(b.length>limit)throw new IOException("file too large");return b;}
 }
 private static String utf(byte[] bytes)throws IOException{
  try{return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(bytes)).toString();}
  catch(CharacterCodingException invalid){throw new IOException("unsupported instance text encoding");}
 }
 private static String sha(String text)throws IOException{try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));}catch(GeneralSecurityException impossible){throw new IOException(impossible);}}
 private static Snapshot snapshot(Layout l)throws IOException{
  Ini cfg=new Ini(read(l.cfg,CAP));
  String old=cfg.value("OverrideJava"),arg=cfg.value("OverrideJavaArgs"),local=cfg.value("JvmArgs");
  boolean override=bool(arg)||(l.family.equals("multimc")&&bool(old));
  String effective;
  if(override&&local!=null)effective=local;
  else{
   Path instances=l.instance.getParent(),root=instances==null?null:instances.getParent();
   if(root==null||!"instances".equalsIgnoreCase(instances.getFileName().toString()))throw new IOException("inherited Java args unavailable for custom instances directory");
   Path global=root.resolve(l.family.equals("prism")?"prismlauncher.cfg":"multimc.cfg");
   if(!regular(global))throw new IOException("inherited Java args file unavailable");
   var globalIni=new Ini(read(global,CAP));String v=globalIni.value("JvmArgs");effective=v==null?"":v;
  }
  split(effective);return new Snapshot(cfg,effective,override,sha(l.family+"\0"+override+"\0"+(local==null?"":local)+"\0"+effective));
 }
 private static boolean bool(String v)throws IOException{
  if(v==null||v.equalsIgnoreCase("false")||v.equals("0"))return false;
  if(v.equalsIgnoreCase("true")||v.equals("1"))return true;
  throw new IOException("unrecognized override value");
 }

 static List<String> split(String text)throws IOException{
  var args=new ArrayList<String>();var b=new StringBuilder();char quote=0;
  for(int i=0;i<text.length();i++){
   char c=text.charAt(i);
   if(c==0||c=='\n'||c=='\r')throw new IOException("multiline Java args unsupported");
   if(quote!=0){
    if(c=='\\'&&i+1<text.length()&&(text.charAt(i+1)==quote||text.charAt(i+1)=='\\'))b.append(text.charAt(++i));
    else if(c==quote)quote=0;else b.append(c);
   }else if(c=='"'||c=='\'')quote=c;
   else if(Character.isWhitespace(c)){if(!b.isEmpty()){args.add(b.toString());b.setLength(0);}}
   else b.append(c);
  }
  if(quote!=0)throw new IOException("unterminated Java argument quote");if(!b.isEmpty())args.add(b.toString());return args;
 }
 private static boolean llAgent(List<String> args){
  for(String arg:args)if(arg.startsWith("-javaagent:")){
   String lower=arg.toLowerCase(Locale.ROOT);
   if(lower.contains("legacybridge")||lower.contains("legacy-loader-bta")||lower.endsWith("=babric-drop-in")||lower.endsWith("=babric-drop-in-auto"))return true;
  }return false;
 }
 private static boolean explicitAgentFile(List<String> args,Path game,Path actualLL){
  for(String arg:args)if(arg.startsWith("-javaagent:"))try{
   String v=arg.substring("-javaagent:".length());int eq=v.indexOf('=');if(eq>=0)v=v.substring(0,eq);
   Path path=Path.of(v);if(!path.isAbsolute())path=game.resolve(path);
   if(Files.isSameFile(path,actualLL))return true;
  }catch(IOException|RuntimeException ignored){}
  return false;
 }

 private static boolean newLauncherActive(String command,long oldPid){
  try(var processes=ProcessHandle.allProcesses()){
   return processes.anyMatch(p->p.pid()!=oldPid&&p.isAlive()&&p.info().command().map(c->{
    if(!Objects.equals(launcherFamily(c),launcherFamily(command)))return false;
    try{return Files.isSameFile(Path.of(c),Path.of(command));}catch(IOException|RuntimeException failure){return c.equals(command);}
   }).orElse(false));
  }catch(RuntimeException failure){return true;}
 }

 private static boolean observed(List<String> effective,List<String> runtime){
  int cursor=0;for(String x:effective){while(cursor<runtime.size()&&!runtime.get(cursor).equals(x))cursor++;if(cursor==runtime.size())return false;cursor++;}return true;
 }
 private static void status(Layout l,String message){try{atomic(l.local.resolve(STATUS),(message+"\n").getBytes(StandardCharsets.UTF_8),null);}catch(IOException ignored){}}
 private static boolean disabled(Layout l){return Files.exists(l.local.resolve("babric-launcher-disabled"),LinkOption.NOFOLLOW_LINKS);}
 public static void prepare(Path game,Path actualLL,List<String> actualJvm)throws Exception{
  if(llAgent(actualJvm)||explicitAgentFile(actualJvm,game,actualLL)||Boolean.getBoolean("legacybridge.disableAutomaticBabricAgent"))return;
  Parent parent=parent(ProcessHandle.current());if(parent==null)return;
  Layout l=layout(game,parent.family);if(disabled(l))return;
  var selected=BabricBootstrapAgent.select(l.game);if(selected==null||!Files.isSameFile(selected,actualLL))throw new IOException("expected one actual enabled installed LL");
  Snapshot s=snapshot(l);var args=split(s.effective);
  if(llAgent(args)||explicitAgentFile(args,l.game,actualLL))return;
  if(!observed(args,actualJvm))throw new IOException("actual effective custom Java arguments not verified; preserved launcher settings");
  Path lock=l.local.resolve(LOCK);if(Files.isSymbolicLink(lock))return;
  Path bootstrap=l.game.resolve(BabricBootstrapAgent.RELATIVE);
  try(var channel=FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);var guard=channel.tryLock()){
   if(guard==null)return;installHelper(actualLL,bootstrap);
  }



  long gamePid=ProcessHandle.current().pid(),gameStart=born(ProcessHandle.current());if(gameStart<0)throw new IOException("game identity unavailable");
  Path java=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")?"java.exe":"java");
  if(!Files.isRegularFile(java))throw new IOException("instance Java executable unavailable");
  var pb=new ProcessBuilder(java.toString(),"-Xmx32m","-XX:ActiveProcessorCount=1","-jar",bootstrap.toString(),"setup",Long.toString(gamePid),Long.toString(gameStart),Long.toString(parent.process.pid()),Long.toString(parent.started),parent.family,parent.executable,s.digest);
  pb.directory(l.game.toFile());pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);pb.redirectError(ProcessBuilder.Redirect.DISCARD);
  pb.environment().remove("JAVA_TOOL_OPTIONS");pb.environment().remove("JDK_JAVA_OPTIONS");pb.environment().remove("_JAVA_OPTIONS");
  status(l,"WAITING_FOR_LAUNCHER_EXIT");var helper=pb.start();helper.getOutputStream().close();
  System.err.println("[LegacyBridge] Automatic Babric setup prepared. Close the game and Prism/MultiMC once within 30 minutes, then reopen after config/legacybridge/"+STATUS+" says READY. No JVM arguments to enter manually.");
 }
 private static void installHelper(Path ll,Path path)throws IOException{
  var entries=new TreeMap<String,byte[]>();try(var z=new JarFile(ll.toFile(),false)){
   var it=z.entries();while(it.hasMoreElements()){var e=it.nextElement();String n=e.getName();if(n.startsWith("com/legacybridge/bootstrap/")&&n.endsWith(".class")&&!e.isDirectory())entries.put(n,BabricBootstrapAgent.read(z,e,256*1024));}
  }
  if(!entries.containsKey(BOOT.replace('.','/')+".class")||!entries.containsKey(MAIN.replace('.','/')+".class"))throw new IOException("missing self-authored bootstrap classes");
  entries.put("META-INF/legacybridge-launcher-helper-v1",new byte[]{'1','\n'});
  var bytes=new ByteArrayOutputStream();try(var jar=new JarOutputStream(bytes)){
   var mf=new Manifest();mf.getMainAttributes().putValue("Manifest-Version","1.0");mf.getMainAttributes().putValue("Premain-Class",BOOT);mf.getMainAttributes().putValue("Main-Class",MAIN);
   var m=new ByteArrayOutputStream();mf.write(m);entries.put("META-INF/MANIFEST.MF",m.toByteArray());
   for(var e:entries.entrySet()){var ent=new JarEntry(e.getKey());ent.setTime(0L);jar.putNextEntry(ent);jar.write(e.getValue());jar.closeEntry();}
  }
  byte[] generated=bytes.toByteArray();
  if(Files.exists(path,LinkOption.NOFOLLOW_LINKS)){
   if(!regular(path))throw new IOException("existing unknown bootstrap helper preserved");
   byte[] previous=read(path,CAP);
   if(!Arrays.equals(previous,generated)){

    try(var old=new JarFile(path.toFile(),false)){
     var manifest=old.getManifest();
     if(manifest==null||!BOOT.equals(manifest.getMainAttributes().getValue("Premain-Class"))||!MAIN.equals(manifest.getMainAttributes().getValue("Main-Class")))throw new IOException("unknown existing bootstrap preserved");
     var marker=old.getJarEntry("META-INF/legacybridge-launcher-helper-v1");
     if(marker==null||!Arrays.equals(BabricBootstrapAgent.read(old,marker,8),new byte[]{'1','\n'}))throw new IOException("unknown existing helper marker");
     var it=old.entries();while(it.hasMoreElements()){
      String n=it.nextElement().getName();
      if(n.equals("META-INF/MANIFEST.MF")||n.equals("META-INF/legacybridge-launcher-helper-v1"))continue;
      if(!(n.startsWith("com/legacybridge/bootstrap/BabricBootstrapAgent")||n.startsWith("com/legacybridge/bootstrap/BabricLauncherConfig"))||!n.endsWith(".class"))throw new IOException("unknown helper entry");
     }
    }
    atomic(path,generated,path,previous);
   }
  }else atomic(path,generated,null);
 }
 public static void main(String[] args){
  Layout l=null;
  try{
   if(args.length!=8||!"setup".equals(args[0]))return;
   long gamePid=Long.parseLong(args[1]),gameStart=Long.parseLong(args[2]),pid=Long.parseLong(args[3]),start=Long.parseLong(args[4]);
   String family=args[5],command=args[6],expected=args[7];
   if(!family.equals(launcherFamily(command))||start<0||gameStart<0||!expected.matches("[0-9a-f]{64}"))return;
   ProcessHandle game=ProcessHandle.current().parent().orElse(null);
   if(game==null||game.pid()!=gamePid||born(game)!=gameStart)return;
   Parent launcher=parent(game);
   if(launcher==null||launcher.process.pid()!=pid||launcher.started!=start||!launcher.family.equals(family)||!launcher.executable.equals(command))return;
   l=layout(Path.of(System.getProperty("user.dir")),family);
   var own=BabricLauncherConfig.class.getProtectionDomain().getCodeSource();
   if(own==null||!Files.isSameFile(Path.of(own.getLocation().toURI()),l.game.resolve(BabricBootstrapAgent.RELATIVE))||disabled(l))return;
   Path lock=l.local.resolve(LOCK);if(Files.isSymbolicLink(lock))return;
   try(var channel=FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);var guard=channel.tryLock()){
    if(guard==null)return;
    try{launcher.process.onExit().get(30,TimeUnit.MINUTES);}catch(java.util.concurrent.TimeoutException timeout){status(l,"TIMEOUT_NO_CHANGE");return;}
    if(launcher.process.isAlive()||disabled(l)||BabricBootstrapAgent.select(l.game)==null){status(l,"SKIPPED_NO_CHANGE");return;}
    if(newLauncherActive(command,pid)){status(l,"LAUNCHER_REOPENED_TOO_SOON_NO_CHANGE");return;}
    var current=snapshot(l);
    if(!current.digest.equals(expected)||llAgent(split(current.effective))){status(l,"ARGUMENTS_CHANGED_NO_CHANGE");return;}
    byte[] before=current.instance.original,after=current.instance.patch(current.effective);
    if(Arrays.equals(before,after)){status(l,"READY");return;}
    Path backup=l.instance.resolve("instance.cfg.legacybridge-backup");
    if(Files.exists(backup,LinkOption.NOFOLLOW_LINKS)&&!regular(backup)){status(l,"UNSAFE_BACKUP_NO_CHANGE");return;}
    if(!Files.exists(backup,LinkOption.NOFOLLOW_LINKS)){

     if(Files.getFileAttributeView(l.instance,PosixFileAttributeView.class)!=null)Files.createFile(backup,PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
     else{
      Files.createFile(backup);
      var sourceAcl=Files.getFileAttributeView(l.cfg,AclFileAttributeView.class);var targetAcl=Files.getFileAttributeView(backup,AclFileAttributeView.class);
      if(sourceAcl!=null&&targetAcl!=null)targetAcl.setAcl(sourceAcl.getAcl());
     }
     try(var out=Files.newOutputStream(backup,StandardOpenOption.WRITE,StandardOpenOption.TRUNCATE_EXISTING)){out.write(before);}
    }else{
     var previous=new Ini(read(backup,CAP));if(!"OneSix".equals(previous.value("InstanceType"))){status(l,"UNVERIFIED_BACKUP_NO_CHANGE");return;}
    }
    if(newLauncherActive(command,pid)){status(l,"LAUNCHER_REOPENED_TOO_SOON_NO_CHANGE");return;}
    if(!Arrays.equals(before,read(l.cfg,CAP))){status(l,"CONCURRENT_CHANGE_NO_CHANGE");return;}
    atomic(l.cfg,after,l.cfg,before);
    if(!Arrays.equals(after,read(l.cfg,CAP))){status(l,"CONCURRENT_CHANGE_CHECK_LAUNCHER");return;}
    status(l,"READY");
   }
  }catch(Exception|LinkageError failure){if(l!=null)status(l,"FAILED_NO_CONFIRMED_CHANGE_"+failure.getClass().getSimpleName());}
 }
 private static void atomic(Path p,byte[] data,Path preserve)throws IOException{atomic(p,data,preserve,null);}
 private static void atomic(Path p,byte[] data,Path preserve,byte[] expected)throws IOException{
  if(Files.isSymbolicLink(p))throw new IOException("refuse linked destination");
  Path temp=Files.createTempFile(p.getParent(),".legacybridge-", ".tmp");
  try{
   Files.write(temp,data,StandardOpenOption.TRUNCATE_EXISTING);
   if(preserve!=null){
    var posix=Files.getFileAttributeView(preserve,PosixFileAttributeView.class,LinkOption.NOFOLLOW_LINKS);
    if(posix!=null)Files.setPosixFilePermissions(temp,posix.readAttributes().permissions());
    var acl=Files.getFileAttributeView(preserve,AclFileAttributeView.class,LinkOption.NOFOLLOW_LINKS);var target=Files.getFileAttributeView(temp,AclFileAttributeView.class);
    if(acl!=null&&target!=null)target.setAcl(acl.getAcl());
   }
   if(expected!=null&&!Arrays.equals(expected,read(p,CAP)))throw new IOException("concurrent launcher INI change");
   Files.move(temp,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(temp);}
 }
 static final class Ini {
  final byte[] original;final String bom;final List<String> lines=new ArrayList<>(),endings=new ArrayList<>();final Map<String,Integer> keys=new HashMap<>();
  final boolean modern;int insert;String newline="\n";
  Ini(byte[] bytes)throws IOException{
   original=bytes.clone();String text=utf(bytes);bom=text.startsWith("\uFEFF")?"\uFEFF":"";if(!bom.isEmpty())text=text.substring(1);
   int pos=0;while(pos<text.length()){int n=pos;while(n<text.length()&&text.charAt(n)!='\n'&&text.charAt(n)!='\r')n++;lines.add(text.substring(pos,n));int end=n;if(end<text.length()){end++;if(text.charAt(n)=='\r'&&end<text.length()&&text.charAt(end)=='\n')end++;}String sep=text.substring(n,end);if(!sep.isEmpty()&&endings.isEmpty())newline=sep;endings.add(sep);pos=end;}
   boolean section=lines.stream().anyMatch(x->x.trim().startsWith("["));
   modern=section;boolean general=!section,seen=!section;insert=lines.size();
   for(int i=0;i<lines.size();i++){String raw=lines.get(i),trim=raw.trim();if(trim.startsWith("[")){
    if(general)insert=i;general=trim.equals("[General]");if(general){if(seen)throw new IOException("duplicate General section");seen=true;insert=lines.size();}continue;}
    if(!general||trim.startsWith("#")||trim.startsWith(";"))continue;
    int eq=raw.indexOf('=');if(eq<0)continue;String key=raw.substring(0,eq).trim();
    if(Set.of("InstanceType","OverrideJava","OverrideJavaArgs","JvmArgs").contains(key)&&keys.putIfAbsent(key,i)!=null)throw new IOException("duplicate targeted INI key");
   }
   if(!seen)throw new IOException("unknown INI General section");
  }
  String value(String key)throws IOException{
   Integer n=keys.get(key);if(n==null)return null;String raw=lines.get(n);String v=raw.substring(raw.indexOf('=')+1).trim();
   if(v.startsWith("@"))throw new IOException("typed targeted INI value unsupported");
   if(!modern){
    var b=new StringBuilder();boolean esc=false;for(int i=0;i<v.length();i++){char c=v.charAt(i);if(esc){b.append(c=='n'?'\n':c=='t'?'\t':c);esc=false;}else if(c=='\\')esc=true;else if(c=='#')throw new IOException("inline legacy comment in targeted INI");else b.append(c);}if(esc)throw new IOException("bad legacy escape");
    v=b.toString();if(v.startsWith("\"")&&v.endsWith("\"")&&(v.contains("=")||v.contains(";")||v.contains(",")))v=v.substring(1,v.length()-1);return v;
   }
   if(v.startsWith("\"")){if(v.length()<2||!v.endsWith("\""))throw new IOException("bad quoted INI value");v=v.substring(1,v.length()-1);}
   var b=new StringBuilder();for(int i=0;i<v.length();i++){char c=v.charAt(i);
    if(c=='"')throw new IOException("unsupported unescaped target quote");
    if(c!='\\'){b.append(c);continue;}if(++i>=v.length())throw new IOException("bad INI escape");char e=v.charAt(i);
    switch(e){case '\\','"'->b.append(e);case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'x'->{int a=i+1,end=a;while(end<v.length()&&end-a<4&&Character.digit(v.charAt(end),16)>=0)end++;if(a==end)throw new IOException("bad hexadecimal INI escape");b.append((char)Integer.parseInt(v.substring(a,end),16));i=end-1;}default->throw new IOException("unsupported INI escape");}
   }return b.toString();
  }
  byte[] patch(String effective)throws IOException{
   String v=effective.isEmpty()?BabricBootstrapAgent.ARG:effective+" "+BabricBootstrapAgent.ARG;
   var encoded=new StringBuilder("\"");for(char c:v.toCharArray()){
    if(c=='\\'||c=='"'||(!modern&&c=='#'))encoded.append('\\');
    if(c=='\n'||c=='\r'||c==0)throw new IOException("multiline argument");encoded.append(c);
   }encoded.append('"');
   var replacement=new LinkedHashMap<String,String>();replacement.put("OverrideJavaArgs","true");replacement.put("JvmArgs",encoded.toString());
   var missing=new ArrayList<String>();for(var e:replacement.entrySet()){
    Integer at=keys.get(e.getKey());if(at==null)missing.add(e.getKey()+"="+e.getValue());else{String old=lines.get(at);lines.set(at,old.substring(0,old.indexOf('=')+1)+e.getValue());}
   }
   var result=new StringBuilder(bom);
   for(int i=0;i<=lines.size();i++){
    if(i==insert&&!missing.isEmpty()){
     if(i>0&&endings.get(i-1).isEmpty())result.append(newline);
     for(String m:missing)result.append(m).append(newline);
    }
    if(i<lines.size())result.append(lines.get(i)).append(endings.get(i));
   }return result.toString().getBytes(StandardCharsets.UTF_8);
  }
 }
}
