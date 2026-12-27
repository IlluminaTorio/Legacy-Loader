package forge;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;




public class Configuration {
    public static final int GENERAL_PROPERTY=0,BLOCK_PROPERTY=1,ITEM_PROPERTY=2;
    public static final int KIND_BOOLEAN=0,KIND_INT=1,KIND_STRING=2;
    public final File file;
    public TreeMap<String,Property> generalProperties=new TreeMap<>(),blockProperties=new TreeMap<>(),itemProperties=new TreeMap<>();
    public final Map<String,Property> properties=new HashMap<>();
    private final Map<String,TreeMap<String,Property>> extra=new HashMap<>();
    private boolean readAllowed=true;
    private Map<String,String> snapshot=Map.of();
    private final com.legacybridge.LegacyModContainer menuOwner;
    public Configuration(File file){this.file=file;menuOwner=com.legacybridge.BridgeRuntime.owner(null);menuObserved();}
    private void menuObserved(){com.legacybridge.LegacyForgeConfigMenu.observed(configPath(),menuOwner);}
    private void menuDeclared(String key,String category,String def,String kind){
        Path path=configPath();com.legacybridge.LegacyForgeConfigMenu.declared(path,menuOwner,category,key,def,kind);
        var caller=com.legacybridge.BridgeRuntime.owner(null);
        if(caller!=menuOwner)com.legacybridge.LegacyForgeConfigMenu.declared(path,caller,category,key,def,kind);
    }
    private TreeMap<String,Property> section(String category){
        if(category==null)return generalProperties;
        return switch(category){case "0","general"->generalProperties;case "1","block"->blockProperties;case "2","item"->itemProperties;default->extra.computeIfAbsent(category,k->new TreeMap<>());};
    }
    private Path configPath(){
        if(file==null)return null;
        Path root=com.legacybridge.FabricPaths.gameDir().toAbsolutePath().normalize(),base=root.resolve("config");
        Path requested=file.toPath();Path p=(requested.isAbsolute()?requested:root.resolve(requested)).normalize();


        boolean normal=p.startsWith(base)&&!p.equals(base);
        boolean originalBuildCraft=p.equals(root.resolve("buildcraft/config/buildcraft.cfg"));
        if(!normal&&!originalBuildCraft)return null;

        for(Path x=p;x!=null&&x.startsWith(root);x=x.getParent())if(Files.isSymbolicLink(x))return null;
        return p;
    }
    private Map<String,String> content(){
        Map<String,String> out=new TreeMap<>();for(String cat:new String[]{"general","block","item"})for(var e:section(cat).entrySet())out.put(cat+":"+e.getKey(),e.getValue().value);return out;
    }
    public void load(){
        Path p=configPath();if(p==null){readAllowed=false;return;}
        if(!Files.exists(p)){snapshot=content();return;}
        try{
            Map<String,TreeMap<String,Property>> parsed=new HashMap<>();for(String c:new String[]{"general","block","item"})parsed.put(c,new TreeMap<>());
            TreeMap<String,Property> map=null;String comment=null;
            if(Files.size(p)>8L*1024*1024)throw new IOException("Config exceeds 8 MiB");
            for(String raw:Files.readAllLines(p,StandardCharsets.ISO_8859_1)){
                String line=raw.trim();if(line.isEmpty())continue;
                if(line.startsWith("#")){comment=line.substring(1).trim();continue;}
                if(line.endsWith("{")){if(map!=null)throw new IOException("Nested section");map=parsed.get(line.substring(0,line.length()-1).trim());if(map==null)throw new IOException("Unknown section");comment=null;continue;}
                if(line.equals("}")){if(map==null)throw new IOException("Unexpected close");map=null;comment=null;continue;}
                int sep=raw.indexOf('=');if(map==null||sep<1)throw new IOException("Property outside section");String key=raw.substring(0,sep).trim();if(key.isEmpty()||!key.chars().allMatch(ch->Character.isLetterOrDigit(ch)||ch=='.'))throw new IOException("Invalid property name");
                Property prop=new Property(raw.substring(sep+1));prop.name=key;prop.comment=comment;map.put(key,prop);comment=null;
            }
            if(map!=null)throw new IOException("Unclosed section");
            generalProperties.clear();generalProperties.putAll(parsed.get("general"));blockProperties.clear();blockProperties.putAll(parsed.get("block"));itemProperties.clear();itemProperties.putAll(parsed.get("item"));properties.clear();for(String c:new String[]{"general","block","item"})properties.putAll(section(c));snapshot=content();
        }catch(IOException|RuntimeException ex){readAllowed=false;com.legacybridge.Logger.warn("[forge-config] Existing file not rewritten: "+file.getName()+" ("+ex.getMessage()+")");}
    }
    public void save(){
        Path p=configPath();if(p==null||!readAllowed)return;
        Map<String,String> now=content();if(Files.exists(p)&&now.equals(snapshot))return;



        for(String cat:new String[]{"general","block","item"})for(var e:section(cat).entrySet()){
            String key=e.getKey(),value=e.getValue()==null?null:e.getValue().value;
            if(key.isEmpty()||!key.chars().allMatch(ch->Character.isLetterOrDigit(ch)||ch=='.')||value==null||value.indexOf('\n')>=0||value.indexOf('\r')>=0){com.legacybridge.Logger.warn("[forge-config] Unsupported original property text; existing config retained: "+file.getName());return;}
        }
        Path tmp=null;try{
            Files.createDirectories(p.getParent());StringBuilder text=new StringBuilder("# Configuration file\r\n\r\n");
            for(String cat:new String[]{"general","block","item"}){text.append(cat).append(" {\r\n");for(var e:section(cat).entrySet()){Property prop=e.getValue();if(prop.comment!=null&&!prop.comment.isBlank())for(String line:prop.comment.split("\\R"))text.append("   # ").append(line).append("\r\n");text.append("   ").append(e.getKey()).append('=').append(prop.value).append("\r\n");}text.append("}\r\n\r\n");}
            tmp=Files.createTempFile(p.getParent(),".legacy-forge-",".tmp");Files.writeString(tmp,text,StandardCharsets.ISO_8859_1);try{Files.move(tmp,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ex){Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}snapshot=now;
        }catch(IOException|RuntimeException ex){com.legacybridge.Logger.warn("[forge-config] Could not save "+file.getName()+": "+ex.getMessage());}finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
    }
    public Property getOrCreateProperty(String key,int kind,String def){return getOrCreateProperty(key,String.valueOf(kind),def);}
    public Property getOrCreateProperty(String key,String category,String def){
        menuDeclared(key,category,def,null);var map=section(category);Property p=map.get(key);if(p==null&&def!=null){p=new Property(def);p.name=key;map.put(key,p);properties.put(key,p);}return p;
    }
    public Property getOrCreateIntProperty(String key,String cat,int def){Property p=getOrCreateProperty(key,cat,Integer.toString(def));menuDeclared(key,cat,Integer.toString(def),"int");try{Integer.parseInt(p.value);}catch(NumberFormatException ex){p.value=Integer.toString(def);}return p;}
    public Property getOrCreateBooleanProperty(String key,String cat,boolean def){Property p=getOrCreateProperty(key,cat,Boolean.toString(def));menuDeclared(key,cat,Boolean.toString(def),"boolean");if(!"true".equalsIgnoreCase(p.value)&&!"false".equalsIgnoreCase(p.value))p.value=Boolean.toString(def);return p;}
    public Property getOrCreateIntProperty(String key,int cat,int def){return getOrCreateIntProperty(key,String.valueOf(cat),def);}
    public Property getOrCreateBooleanProperty(String key,int cat,boolean def){return getOrCreateBooleanProperty(key,String.valueOf(cat),def);}
    public Property getOrCreateBlockIdProperty(String key,int defaultId){return getOrCreateIntProperty(key,BLOCK_PROPERTY,defaultId);}
    public Property get(String key,String cat){return section(cat).get(key);}
    public Property get(String key,String cat,String def){return getOrCreateProperty(key,cat,def);}
    public Property get(String key,String cat,int def){return getOrCreateIntProperty(key,cat,def);}
}
