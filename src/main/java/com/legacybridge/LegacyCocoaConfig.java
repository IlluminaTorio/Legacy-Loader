package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;

                                                                              
                                                                                
                                                                                
                                                                 
public final class LegacyCocoaConfig {
    private LegacyCocoaConfig(){}
    public static final class Line {
        final String key;final int value;final boolean comment;
        public Line(String text){key=text;value=0;comment=true;}
        public Line(String property,int value){key=property;this.value=value;comment=false;}
        public int getEntryInt(){return value;}
    }
    public static final class Reader {
        private final Map<String,Line> entries=new LinkedHashMap<>();
        private final String version;
        public Reader(String version){this.version=version;}
        public Boolean LoadFile(String path,Line[] defaults){
                                                                                     
            if(!"/config/CocoaTree.properties".equals(path))return false;
            Path dir=FabricPaths.gameDir().resolve("config"), file=dir.resolve("CocoaTree.properties");
            entries.clear();for(Line l:defaults)if(!l.comment)entries.put(l.key,l);
            try{
                Files.createDirectories(dir);
                if(!Files.exists(file)){StringBuilder text=new StringBuilder("# ").append(version).append('\n');for(Line l:defaults)if(l.comment)text.append("# ").append(l.key).append('\n');else text.append(l.key).append('=').append(l.value).append('\n');try{Files.writeString(file,text.toString(),StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);}catch(FileAlreadyExistsException ignored){}}
                Properties props=new Properties();try(var in=Files.newBufferedReader(file,StandardCharsets.UTF_8)){props.load(in);}
                for(var entry:entries.entrySet()){String v=props.getProperty(entry.getKey());if(v!=null)try{entry.setValue(new Line(entry.getKey(),Integer.parseInt(v.trim())));}catch(NumberFormatException e){Logger.warn("[CocoaTrees] invalid integer setting "+entry.getKey()+", retaining source default");}}
                return true;
            }catch(IOException|IllegalArgumentException ex){Logger.warn("[CocoaTrees] configuration read failed: "+ex);return false;}
        }
        public Line getLineFromPropertyAndType(String property,String type){Line l=entries.get(property);if(l==null||!"INT".equals(type))throw new IllegalArgumentException("unknown CocoaTrees integer "+property);return l;}
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_CocoaTree"))return b;
        try{if(!"3ae0a5c106d954d5eb9ec836e742dca025930cde43dbc818b780040d584bb081".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassWriter w=new ClassWriter(0);r.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return switch(n){case "PropReader"->"com/legacybridge/LegacyCocoaConfig$Reader";case "Line"->"com/legacybridge/LegacyCocoaConfig$Line";default->n;};}}),0);Logger.info("[CocoaTrees] missing PropReader replaced with source-specific persistent config adapter");return w.toByteArray();
        }catch(Exception e){Logger.warn("[CocoaTrees] exact configuration remap rejected: "+e);return b;}
    }
}
