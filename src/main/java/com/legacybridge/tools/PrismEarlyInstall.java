package com.legacybridge.tools;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import net.fabricmc.loader.api.FabricLoader;

public final class PrismEarlyInstall {
    private static final String[] COMMAND_KEYS={"PreLoadCommand","PreLoadCmd","PreLaunchCommand","PreLaunchCmd","PostExitCommand","PostExitCmd","WrapperCommand"};
    private static final String CLASS="com.legacybridge.tools.EarlyDependencyBootstrap";
    private PrismEarlyInstall(){}

    private static Map<String,String> values(String text) throws IOException {
        Map<String,String> values=new HashMap<>();
        boolean general=true;
        for(String line:text.split("\\R",-1)){
            String s=line.strip();
            if(s.startsWith("[")&&s.endsWith("]")){general=s.equalsIgnoreCase("[General]");continue;}
            if(!general||s.isEmpty()||s.startsWith("#")||s.startsWith(";"))continue;
            int eq=s.indexOf('=');
            if(eq<0)continue;
            String k=s.substring(0,eq).strip();
            String v=s.substring(eq+1).strip();
            if(values.putIfAbsent(k,v)!=null&&(k.equals("OverrideCommands")||k.equals("OverrideLaunchCmd")||Arrays.asList(COMMAND_KEYS).contains(k)))
                throw new IOException("Duplicate launcher command key");
        }
        return values;
    }
    private static boolean empty(String value){return value==null||value.isBlank()||value.equals("\"\"")||value.equals("@Invalid()");}
    private static boolean hasCommands(Map<String,String> values,String except){
        for(String key:COMMAND_KEYS)if(!key.equals(except)&&!empty(values.get(key)))return true;
        return false;
    }
    private static byte[] edit(String text, String command) throws IOException {
        String nl=text.contains("\r\n")?"\r\n":"\n";
        String[] lines=text.split("\\r?\\n",-1);
        ArrayList<String> result=new ArrayList<>();
        boolean general=true, wroteOverride=false,wroteCommand=false;
        for(String line:lines){
            String s=line.strip();
            if(s.startsWith("[")&&s.endsWith("]")){
                if(general&&!s.equalsIgnoreCase("[General]")){
                    if(!wroteOverride){result.add("OverrideCommands=true");wroteOverride=true;}
                    if(!wroteCommand){result.add("PreLaunchCommand="+command);wroteCommand=true;}
                }
                general=s.equalsIgnoreCase("[General]");
            }
            int eq=s.indexOf('=');
            String key=eq<0?"":s.substring(0,eq).strip();
            if(general&&(key.equals("OverrideCommands")||key.equals("OverrideLaunchCmd"))){
                if(!wroteOverride){result.add("OverrideCommands=true");wroteOverride=true;}
                continue;
            }
            if(general&&(key.equals("PreLaunchCommand")||key.equals("PreLaunchCmd"))){
                if(!wroteCommand){result.add("PreLaunchCommand="+command);wroteCommand=true;}
                continue;
            }
            result.add(line);
        }
        if(!wroteOverride)result.add("OverrideCommands=true");
        if(!wroteCommand)result.add("PreLaunchCommand="+command);
        return (String.join(nl,result)+nl).getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] helper() throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ZipOutputStream zip=new ZipOutputStream(bytes)){
            for(String name:List.of("EarlyDependencyBootstrap","PrismEarlyInstall","RepairRin","RepairRin$Json")){
                String resource="com/legacybridge/tools/"+name+".class";
                try(InputStream in=PrismEarlyInstall.class.getClassLoader().getResourceAsStream(resource)){
                    if(in==null)throw new IOException("Missing preflight class "+resource);
                    ZipEntry e=new ZipEntry(resource);e.setTime(0);zip.putNextEntry(e);
                    in.transferTo(zip);zip.closeEntry();
                }
            }
        }
        return bytes.toByteArray();
    }
    private static void installHelper(Path internal) throws Exception {
        Path helper=internal.resolve("early-compat.jar");
        byte[] content=helper();
        EarlyDependencyBootstrap.write(helper,EarlyDependencyBootstrap.read(helper),content);
        Path runtime=internal.resolve("early-fabric-version.jar");
        Path real=Path.of(FabricLoader.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if(!Files.isRegularFile(real))throw new IOException("Fabric loader artifact not available");
        if(Files.size(real)>32_000_000)throw new IOException("Unexpected Fabric loader size");
        EarlyDependencyBootstrap.write(runtime,EarlyDependencyBootstrap.read(runtime),Files.readAllBytes(real));
    }

    private static String command(){
        String sep=File.pathSeparator;
        return "\"$INST_JAVA\" -cp \"$INST_MC_DIR/config/legacybridge/early-compat.jar"+sep+
                "$INST_MC_DIR/config/legacybridge/early-fabric-version.jar\" "+CLASS+" \"$INST_MC_DIR\"";
    }
    private static boolean prismProcess(ProcessHandle process) {
        return process.info().command().map(s->{
            String name=Path.of(s).getFileName().toString().toLowerCase(Locale.ROOT);
            return name.equals("prismlauncher")||name.equals("prismlauncher.exe");
        }).orElse(false);
    }
    private static Optional<ProcessHandle> prismAncestor(){
        Optional<ProcessHandle> parent=ProcessHandle.current().parent();
        for(int i=0;i<8&&parent.isPresent();i++){
            ProcessHandle p=parent.get();
            if(prismProcess(p))return parent;
            parent=p.parent();
        }
        return Optional.empty();
    }
    public static void waitAndConfigure(Path game,long pid)throws Exception{
        Path internal=game.resolve("config/legacybridge").toAbsolutePath().normalize();
        EarlyDependencyBootstrap.directory(internal);
        Path lock=internal.resolve("prism-setup.lock");
        if(Files.isSymbolicLink(lock))throw new IOException("Linked setup lock");
        try(var channel=java.nio.channels.FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);
            var held=channel.tryLock()){
            if(held==null)return;
            var launcher=ProcessHandle.of(pid);
            if(launcher.isPresent()&&launcher.get().isAlive()){
                if(!prismProcess(launcher.get()))throw new IOException("Launcher process mismatch");
                launcher.get().onExit().get(15,java.util.concurrent.TimeUnit.MINUTES);
            }
            configure(game,false);
        }
    }

    public static boolean install(Path game)throws Exception{
        return configure(game,true);
    }
    private static boolean configure(Path game,boolean fromGame) throws Exception {
        game=game.toAbsolutePath().normalize();
        if(!game.toRealPath().equals(game))return false;
        Path instance=game.getParent();
        if(instance==null||!Files.isRegularFile(instance.resolve("mmc-pack.json"),LinkOption.NOFOLLOW_LINKS))return false;
        Path cfg=instance.resolve("instance.cfg");
        byte[] original=EarlyDependencyBootstrap.read(cfg);
        if(original==null)return false;
        String old=RepairRin.text(original);
        Map<String,String> local=values(old);
        String command=command();
        boolean ours=command.equals(local.get("PreLaunchCommand"));
        boolean overrides="true".equalsIgnoreCase(local.getOrDefault("OverrideCommands",local.get("OverrideLaunchCmd")));
        if(!ours && hasCommands(local,null))return false;
        if(!overrides){
            Path instances=instance.getParent(), root=instances==null?null:instances.getParent();
            if(root==null)return false;
            byte[] global=EarlyDependencyBootstrap.read(root.resolve("prismlauncher.cfg"));
            if(global==null||hasCommands(values(RepairRin.text(global)),null))return false;
        }
        Path config=game.resolve("config"), internal=config.resolve("legacybridge");
        EarlyDependencyBootstrap.directory(config);EarlyDependencyBootstrap.directory(internal);
        if(fromGame)installHelper(internal);
        if(!ours||!overrides){
            if(fromGame){
                var prism=prismAncestor();
                if(prism.isPresent()){
                    Path java=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")?"java.exe":"java");
                    String cp=internal.resolve("early-compat.jar")+File.pathSeparator+internal.resolve("early-fabric-version.jar");
                    Path log=internal.resolve("prism-setup.log");
                    if(Files.isSymbolicLink(log))throw new IOException("Linked setup log");
                    new ProcessBuilder(java.toString(),"-cp",cp,CLASS,"--install-prism",game.toString(),Long.toString(prism.get().pid()))
                            .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile())).start();
                    System.out.println("[LL preflight] First-time setup prepared. Close Minecraft and restart Prism within 15 minutes.");
                    return true;
                }
            }
            Path backup=internal.resolve("prism-instance-before-early-compat.cfg");
            if(!Files.exists(backup))EarlyDependencyBootstrap.write(backup,null,original);
            EarlyDependencyBootstrap.write(cfg,original,edit(old,command));
        }
        System.out.println("[LL preflight] Prism instance preparation installed. Restart Prism after first installation.");
        return true;
    }
}
