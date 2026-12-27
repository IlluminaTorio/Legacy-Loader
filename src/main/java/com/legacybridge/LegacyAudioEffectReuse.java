package com.legacybridge;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;






final class LegacyAudioEffectReuse {
    private LegacyAudioEffectReuse(){}
    static Path preservedDirectory(Path assetRoot){return assetRoot.resolve("legacybridge/sounds/legacy_effect").toAbsolutePath().normalize();}
    static boolean writeExact(Path root,Path output,byte[] bytes)throws IOException{
        root=root.toAbsolutePath().normalize();output=output.toAbsolutePath().normalize();
        if(!output.startsWith(root)||output.equals(root))throw new IOException("Effect path escapes generated root");
        ensureParent(root,output.getParent());
        if(Files.isRegularFile(output,LinkOption.NOFOLLOW_LINKS)&&Files.size(output)==bytes.length){

            boolean same=true;
            try(InputStream in=Files.newInputStream(output,LinkOption.NOFOLLOW_LINKS)){
                byte[] chunk=new byte[16384];int offset=0;
                while(offset<bytes.length){int n=in.readNBytes(chunk,0,Math.min(chunk.length,bytes.length-offset));
                    if(n==0||Arrays.mismatch(chunk,0,n,bytes,offset,offset+n)>=0){same=false;break;}offset+=n;
                }
                if(offset!=bytes.length||in.read()!=-1)same=false;
            }
            if(same)return false;
        }
        Path temp=Files.createTempFile(output.getParent(),".legacy_effect-",".tmp");
        try{
            Files.write(temp,bytes);
            try{Files.move(temp,output,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException unavailable){Files.move(temp,output,StandardCopyOption.REPLACE_EXISTING);}
            return true;
        }finally{Files.deleteIfExists(temp);}
    }
    private static void ensureParent(Path root,Path dir)throws IOException{
        if(!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)){
            Files.createDirectories(root);
            if(!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS))throw new IOException("Generated sounds root is not a directory");
        }
        Path walk=root;
        for(Path segment:root.relativize(dir)){
            walk=walk.resolve(segment);
            if(!Files.exists(walk,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(walk);
            if(!Files.isDirectory(walk,LinkOption.NOFOLLOW_LINKS))throw new IOException("Non-directory or symlink in generated effects: "+walk.getFileName());
        }
    }
    static void prune(Path soundsRoot, Set<String> successful)throws IOException{
        Path effects=soundsRoot.resolve("legacy_effect");
        if(!Files.exists(effects,LinkOption.NOFOLLOW_LINKS))return;

        if(!Files.isDirectory(effects,LinkOption.NOFOLLOW_LINKS)){Files.delete(effects);return;}
        Files.walkFileTree(effects,new SimpleFileVisitor<>(){
            @Override public FileVisitResult visitFile(Path file,BasicFileAttributes attrs)throws IOException{
                String rel=soundsRoot.relativize(file).toString().replace('\\','/');
                if(!attrs.isRegularFile()||!successful.contains(rel))Files.delete(file);
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult postVisitDirectory(Path dir,IOException failure)throws IOException{
                if(failure!=null)throw failure;
                try(var children=Files.list(dir)){if(children.findAny().isPresent())return FileVisitResult.CONTINUE;}
                Files.delete(dir);return FileVisitResult.CONTINUE;
            }
        });
    }
}
