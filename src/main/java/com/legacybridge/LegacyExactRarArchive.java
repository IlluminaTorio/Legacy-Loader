package com.legacybridge;

import com.github.junrar.Archive;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

                                                                                
                                                                             
                                                                        
                                                                                
public final class LegacyExactRarArchive {
    private static final String ORIGINAL="f217fea781bb78e4ee7207d3296b143e7de975b1fdcbed2a4d8a5eec38f1569a";
    private static final long SOURCE_BYTES=21123;
    private static final int ENTRY_COUNT=26, MAX_TOTAL=128*1024;
    private LegacyExactRarArchive(){}
    static File maybeWrap(File source) throws IOException {
        if(source==null || Files.isSymbolicLink(source.toPath()) || Files.size(source.toPath())!=SOURCE_BYTES) return source;
        byte[] raw=Files.readAllBytes(source.toPath());
        if(!ORIGINAL.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(raw))))return source;
        Map<String,byte[]> entries=new TreeMap<>(); int total=0;
        try(var rar=new Archive(new ByteArrayInputStream(raw))) {
            for(var h:rar.getFileHeaders()) {
                if(h.isDirectory())continue;
                String name=LegacyArchiveLayout.normalize(h.getFileName());
                long size=h.getUnpSize();
                if(LegacyArchiveLayout.ignored(name)||name.contains(":")||name.contains("//")||name.contains("/./")||name.endsWith("/.")||name.endsWith("/")||h.getHostOS()!=com.github.junrar.rarfile.HostSystem.win32||(h.getFileAttr()&0x410)!=0||h.isEncrypted()||h.isSplitBefore()||h.isSplitAfter()||size<0||size>MAX_TOTAL-total||entries.containsKey(name)||entries.size()>=ENTRY_COUNT)throw new IOException("Exact RAR unexpected entry: "+name);
                var out=new ByteArrayOutputStream((int)size){@Override public synchronized void write(int b){if(count>=size)throw new IllegalStateException("RAR entry exceeded declared size");super.write(b);}@Override public synchronized void write(byte[] b,int off,int len){if(len>size-count)throw new IllegalStateException("RAR entry exceeded declared size");super.write(b,off,len);}};
                rar.extractFile(h,out);byte[] bytes=out.toByteArray();if(bytes.length!=size)throw new IOException("Exact RAR entry size mismatch: "+name);
                total+=bytes.length;entries.put(name,bytes);
            }
        }catch(Exception e){throw new IOException("Exact IronCraft RAR decompression failed",e);}
        if(entries.size()!=ENTRY_COUNT||!entries.containsKey("mod_IronBars.class"))throw new IOException("Exact RAR unexpected entries");
        var converted=new ByteArrayOutputStream();try(var zip=new ZipOutputStream(converted)){
            for(var e:entries.entrySet()){byte[] bytes=e.getValue();var crc=new CRC32();crc.update(bytes);var header=new ZipEntry(e.getKey());header.setTimeLocal(java.time.LocalDateTime.of(1980,1,1,0,0));header.setMethod(ZipEntry.STORED);header.setSize(bytes.length);header.setCompressedSize(bytes.length);header.setCrc(crc.getValue());zip.putNextEntry(header);zip.write(bytes);zip.closeEntry();}
        }
        byte[] data=converted.toByteArray();Path base=FabricPaths.gameDir();for(String segment:new String[]{"config","legacybridge","cache","rar","v1",ORIGINAL}){base=base.resolve(segment);if(Files.isSymbolicLink(base))throw new IOException("Exact RAR cache symlink rejected");Files.createDirectories(base);if(Files.isSymbolicLink(base))throw new IOException("Exact RAR cache symlink rejected");}Path target=base.resolve("IronCraft_b173.zip");if(Files.isSymbolicLink(target))throw new IOException("Exact RAR cache symlink rejected");
        if(!Files.isRegularFile(target)||Files.size(target)!=data.length||!Arrays.equals(data,Files.readAllBytes(target))){Path incoming=Files.createTempFile(base,"ironcraft-",".tmp");try{Files.write(incoming,data);try{Files.move(incoming,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException unsupported){Files.move(incoming,target,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(incoming);}}
        Logger.info("[scan] Original IronCraft RAR4 normalized without modifying source: SHA="+ORIGINAL+" entries="+entries.size());return target.toFile();
    }
}
