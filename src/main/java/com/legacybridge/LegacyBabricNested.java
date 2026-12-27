package com.legacybridge;

import com.legacybridge.bridge.BabricBridge;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class LegacyBabricNested {
    private static final int MAX_DEPTH=4,MAX_FILES=128;
    private static final long MAX_BYTES=512L<<20,MAX_FILE=256L<<20;
    private int count;
    private long bytes;
    private final Map<String,BabricBridge.BabricMod> ids=new HashMap<>();
    private final Map<String,String> digests=new HashMap<>();

    static List<BabricBridge.BabricMod> expand(List<BabricBridge.BabricMod> roots) {
        LegacyBabricNested scan=new LegacyBabricNested();
        List<BabricBridge.BabricMod> result=new ArrayList<>(roots);
        for(var root:roots) if(root.inbox) scan.ids.putIfAbsent(root.id,root);
        for(var root:roots) if(root.inbox&&root.applies()) scan.visit(root,0,result);
        return result;
    }

    private void visit(BabricBridge.BabricMod parent,int depth,List<BabricBridge.BabricMod> result) {
        if(parent.declaredJars.isEmpty()) return;
        if(depth>=MAX_DEPTH) { parent.unsupported.put("nestedJars","Nested dependency depth exceeds limit"); return; }
        Set<String> names=new HashSet<>();
        try(ZipFile zip=LegacyArchiveLayout.open(parent.jar)) {
            Set<String> duplicates=new HashSet<>(), observed=new HashSet<>();
            var listed=zip.entries();
            while(listed.hasMoreElements()) {String path=listed.nextElement().getName(); if(!observed.add(path)) duplicates.add(path);}
            for(String name:parent.declaredJars) {
                try {
                    if(!safe(name)||!names.add(name)||duplicates.contains(name)) throw new IOException("Invalid or ambiguous declared nested path");
                    ZipEntry entry=zip.getEntry(name);
                    if(entry==null||entry.isDirectory()) throw new IOException("Declared archive missing");
                    long size=entry.getSize();
                    if(size<0||size>MAX_FILE||count>=MAX_FILES||size>MAX_BYTES-bytes) throw new IOException("Nested dependency limit exceeded");
                    count++;bytes+=size;
                    File raw=LegacyArchiveCache.extractNested(parent.jar,zip,entry);
                    File distribution=parent.distribution==null?parent.jar:parent.distribution;
                    String logical=parent.nestedPath==null?name:parent.nestedPath+"!/"+name;
                    var mod=BabricBridge.inspectNested(raw,distribution,logical);
                    if(mod==null) throw new IOException("No compatible Fabric module metadata");
                    var existing=ids.get(mod.id);
                    if(existing!=null) {
                        String digest=LegacyArchiveCache.fingerprint(raw.toPath());
                        String previous=digests.get(mod.id);
                        if(previous==null) {previous=LegacyArchiveCache.fingerprint(existing.jar.toPath());digests.put(mod.id,previous);}
                        if(!digest.equals(previous)||!mod.version.equals(existing.version)) throw new IOException("Conflicting nested dependency ID "+mod.id);
                        if(existing==parent) throw new IOException("Self-referencing nested dependency");
                        parent.children.add(existing);
                        continue;
                    }
                    mod.parentId=parent.id; mod.parentLocation=name;
                    ids.put(mod.id,mod);parent.children.add(mod);result.add(mod);
                    if(mod.applies()) visit(mod,depth+1,result);
                } catch(Exception|LinkageError failure) {
                    parent.unsupported.put("nested:"+name,String.valueOf(failure));
                }
            }
        } catch(Exception|LinkageError failure) {parent.unsupported.put("nestedJars",String.valueOf(failure));}
    }

    private static boolean safe(String name) {
        if(name==null||name.isEmpty()||!name.endsWith(".jar")||name.startsWith("/")||name.indexOf('\\')>=0||name.indexOf(':')>=0||name.indexOf('\0')>=0) return false;
        for(String p:name.split("/",-1)) if(p.isEmpty()||p.equals(".")||p.equals("..")) return false;
        return true;
    }
}
