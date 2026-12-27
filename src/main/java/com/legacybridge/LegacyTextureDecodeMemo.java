package com.legacybridge;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.function.Supplier;






final class LegacyTextureDecodeMemo implements AutoCloseable {
    private static final long MAX_BYTES = 16L * 1024 * 1024;
    private static final ThreadLocal<LegacyTextureDecodeMemo> ACTIVE = new ThreadLocal<>();
    private final LegacyTextureDecodeMemo previous;
    private final LinkedHashMap<Key,BufferedImage> cache = new LinkedHashMap<>(32,.75f,true);
    private long bytes;
    private int hits, decodes;
    private record Key(LegacyModContainer owner, ClassLoader loader, ClassLoader context, String path, boolean strict) {}

    private LegacyTextureDecodeMemo() {
        previous=ACTIVE.get();
        ACTIVE.set(this);
    }
    static LegacyTextureDecodeMemo begin(){return new LegacyTextureDecodeMemo();}
    static BufferedImage decode(LegacyModContainer owner, ClassLoader loader,String path,boolean strict,
                                Supplier<BufferedImage> source){
        var memo=ACTIVE.get();
        if(memo==null)return source.get();
        var key=new Key(owner,loader,Thread.currentThread().getContextClassLoader(),path,strict);
        var image=memo.cache.get(key);
        if(image!=null){memo.hits++;return copy(image);}
        memo.decodes++;
        image=source.get();
        if(image==null)return null;
        long n=estimatedBytes(image);
        if(n<=MAX_BYTES){
            var iter=memo.cache.entrySet().iterator();
            while(memo.bytes+n>MAX_BYTES&&iter.hasNext()){
                memo.bytes-=estimatedBytes(iter.next().getValue());iter.remove();
            }
            memo.cache.put(key,copy(image));memo.bytes+=n;
        }
        return image;
    }
    private static long estimatedBytes(BufferedImage image){

        var data=image.getRaster().getDataBuffer();
        return Math.max(4L*image.getWidth()*image.getHeight(),
                (long)data.getSize()*data.getNumBanks()*Math.max(1,java.awt.image.DataBuffer.getDataTypeSize(data.getDataType())/8));
    }
    private static BufferedImage copy(BufferedImage image){
        return new BufferedImage(image.getColorModel(),image.copyData(null),image.isAlphaPremultiplied(),null);
    }
    int hits(){return hits;}
    int decodes(){return decodes;}
    @Override public void close(){
        cache.clear();bytes=0;
        if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);
    }
}
