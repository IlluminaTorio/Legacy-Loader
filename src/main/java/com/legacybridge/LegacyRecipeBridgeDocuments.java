package com.legacybridge;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;



final class LegacyRecipeBridgeDocuments {
    static final String FILE="recipe-bridges.json", DIRECTORY="recipe-bridges.d";
    static final int MAX_FILE_BYTES=64*1024,MAX_FILES=16,MAX_TOTAL_BYTES=256*1024;
    static final int MAX_FILE_RULES=128,MAX_TOTAL_RULES=256;
    private static final Set<String> HEADER=Set.of("format","enabled","rules");
    private LegacyRecipeBridgeDocuments() {}

    static List<JsonElement> read(Path folder)throws IOException {
        List<Path> documents=new ArrayList<>();
        Path base=folder.resolve(FILE),split=folder.resolve(DIRECTORY);

        if(!Files.notExists(base,LinkOption.NOFOLLOW_LINKS))documents.add(base);
        if(!Files.notExists(split,LinkOption.NOFOLLOW_LINKS)) {
            if(!Files.isDirectory(split,LinkOption.NOFOLLOW_LINKS))throw new IOException("recipe split path must be a regular directory");
            List<Path> extras=new ArrayList<>();
            try(var entries=Files.newDirectoryStream(split)){
                for(Path candidate:entries){
                    if(!candidate.getFileName().toString().endsWith(".json"))continue;
                    if(documents.size()+extras.size()>=MAX_FILES)throw new IllegalArgumentException("too many recipe bridge files");
                    extras.add(candidate);
                }
            }
            extras.sort(Comparator.comparing(p->p.getFileName().toString()));
            documents.addAll(extras);
        }
        List<JsonElement> rows=new ArrayList<>();Set<String> ids=new HashSet<>();
        long totalBytes=0;
        for(Path path:documents){
            String name=path.getFileName().toString();
            BasicFileAttributes stat=Files.readAttributes(path,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if(!stat.isRegularFile())throw new IOException("not a regular recipe bridge file: "+name);
            if(stat.size()>MAX_FILE_BYTES)throw new IllegalArgumentException("oversized recipe patch file: "+name);
            byte[] bytes;

            try(InputStream in=Files.newInputStream(path,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
                bytes=in.readNBytes(MAX_FILE_BYTES+1);
            }
            if(bytes.length>MAX_FILE_BYTES)throw new IllegalArgumentException("oversized recipe patch file: "+name);
            totalBytes+=bytes.length;
            if(totalBytes>MAX_TOTAL_BYTES)throw new IllegalArgumentException("recipe bridge files exceed aggregate byte limit");
            try{
                JsonObject root=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
                if(!root.keySet().equals(HEADER))throw new IllegalArgumentException("invalid recipe patch header");
                JsonElement format=root.get("format");
                if(!format.isJsonPrimitive()||!format.getAsJsonPrimitive().isNumber()||format.getAsBigDecimal().intValueExact()!=1)
                    throw new IllegalArgumentException("unknown recipe patch format");
                JsonElement enabled=root.get("enabled");
                if(!enabled.isJsonPrimitive()||!enabled.getAsJsonPrimitive().isBoolean())throw new IllegalArgumentException("enabled must be boolean");


                if(!enabled.getAsBoolean())continue;
                JsonArray rules=root.getAsJsonArray("rules");
                if(rules.size()>MAX_FILE_RULES)throw new IllegalArgumentException("too many recipe bridge rules in one file");
                if(rows.size()+rules.size()>MAX_TOTAL_RULES)throw new IllegalArgumentException("recipe bridge rules exceed aggregate limit");
                for(JsonElement rule:rules){
                    JsonElement value=rule.getAsJsonObject().get("id");
                    if(value==null||!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("rule id must be a string");
                    String id=value.getAsString();
                    if(!id.matches("[a-z0-9_.-]{1,64}")||id.contains(".."))throw new IllegalArgumentException("invalid rule id");
                    if(!ids.add(id))throw new IllegalArgumentException("duplicate rule "+id);
                    rows.add(rule);
                }
            }catch(RuntimeException malformed){throw new IllegalArgumentException(name+": "+malformed.getMessage(),malformed);}
        }

        return List.copyOf(rows);
    }
}
