package com.legacybridge;

import java.io.*;
import java.nio.file.*;
import java.util.*;




public final class LegacyMenuPreferences {
    public enum Option {
        CACHE("remapCache","Use remap cache","Reuse verified transformed archives to speed the next startup.","legacybridge.disableRemapCache",true,true,false),
        BATCHING("modelBatching","Batch model quads","Reduce legacy entity-model draw calls.","legacybridge.disableModelQuadBatching",true,true,true),
        DEBUG("verboseDiagnostics","Verbose diagnostics","Write extra bridge diagnostics for troubleshooting.","legacybridge.debug",false,false,false);
        public final String key,label,description,property;
        public final boolean defaultValue,invert,live;
        Option(String key,String label,String description,String property,boolean defaultValue,boolean invert,boolean live){this.key=key;this.label=label;this.description=description;this.property=property;this.defaultValue=defaultValue;this.invert=invert;this.live=live;}
        boolean effective(){boolean value=Boolean.getBoolean(property);return invert?!value:value;}
        void apply(boolean wanted){System.setProperty(property,Boolean.toString(invert?!wanted:wanted));}
    }
    private static final long LIMIT=64*1024;
    private static final EnumSet<Option> launcher=EnumSet.noneOf(Option.class);
    private static final EnumMap<Option,Boolean> chosen=new EnumMap<>(Option.class);
    private static boolean initialized;
    private static String failure="";
    private LegacyMenuPreferences(){}
    private static Path file(){return FabricPaths.gameDir().resolve("config/legacybridge/menu.properties");}
    private static Properties read() throws IOException {
        Path p=file();Properties out=new Properties();if(!Files.exists(p,LinkOption.NOFOLLOW_LINKS))return out;
        if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>LIMIT)throw new IOException("Invalid menu.properties (not a small regular file)");
        try(InputStream in=Files.newInputStream(p)){out.load(in);}catch(IllegalArgumentException ex){throw new IOException("Invalid menu.properties",ex);}return out;
    }
    public static synchronized void initialize(){
        if(initialized)return;initialized=true;
        for(Option o:Option.values())if(System.getProperty(o.property)!=null)launcher.add(o);
        try{Properties p=read();for(Option o:Option.values()){
            String raw=p.getProperty(o.key);if(raw==null)continue;
            if(!raw.equalsIgnoreCase("true")&&!raw.equalsIgnoreCase("false"))throw new IOException("Invalid boolean for "+o.key);
            chosen.put(o,Boolean.parseBoolean(raw));
        }for(Option o:Option.values())if(!launcher.contains(o)&&chosen.containsKey(o))o.apply(chosen.get(o));}
        catch(IOException|RuntimeException ex){chosen.clear();failure=ex.getMessage()==null?"Invalid menu settings":ex.getMessage();Logger.warn("[menu] "+ex);}
    }
    public static synchronized boolean current(Option o){return o.effective();}
    public static synchronized boolean wanted(Option o){return launcher.contains(o)?o.effective():chosen.getOrDefault(o,o.defaultValue);}
    public static synchronized boolean overridden(Option o){return launcher.contains(o);}
    public static synchronized boolean pending(Option o){return wanted(o)!=current(o);}
    public static synchronized String error(){return failure;}
    public static synchronized void set(Option o,boolean value)throws IOException {
        if(!initialized)initialize();if(launcher.contains(o))throw new IOException("Overridden by launcher; edit its JVM arguments.");
        if(!failure.isEmpty())throw new IOException("Fix menu.properties manually before editing.");
        Properties p=read();p.setProperty(o.key,Boolean.toString(value));
        Path target=file();Files.createDirectories(target.getParent());
        if(Files.isSymbolicLink(target.getParent()))throw new IOException("Configuration directory is a symbolic link");
        Path tmp=Files.createTempFile(target.getParent(),".menu-",".properties");
        try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();if(Files.exists(target,LinkOption.NOFOLLOW_LINKS)){Files.copy(target,bytes);bytes.write('\n');}Properties update=new Properties();update.setProperty(o.key,Boolean.toString(value));update.store(bytes,"Legacy Loader menu (last value wins)");if(bytes.size()>LIMIT)throw new IOException("menu.properties size limit");Files.write(tmp,bytes.toByteArray());LegacyArchiveCache.publish(tmp,target);}
        finally{Files.deleteIfExists(tmp);}
        chosen.put(o,value);if(o.live)o.apply(value);
    }
}
