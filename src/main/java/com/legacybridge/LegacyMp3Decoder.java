package com.legacybridge;

import java.io.*;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.lang.reflect.*;

                                                                   
                                                                       
                                                                       
final class LegacyMp3Decoder {
    private static volatile URLClassLoader library;
    private static final int LIMIT=32*1024*1024;
    private LegacyMp3Decoder(){}
    static boolean hasMp3Header(byte[] b){
        return b.length>4&&((b[0]=='I'&&b[1]=='D'&&b[2]=='3')||
                ((b[0]&255)==255&&(b[1]&0xe0)==0xe0&&(b[1]&0x06)!=0));
    }
    private static synchronized URLClassLoader library()throws IOException{
        if(library!=null)return library;
        String override=System.getProperty("legacybridge.jlayer.jar");
        Path jar;
        if(override!=null&&!override.isBlank())jar=Path.of(override);
        else{
            try(InputStream in=LegacyMp3Decoder.class.getResourceAsStream("/META-INF/legacybridge-libs/jlayer-1.0.1.jar")){
                if(in==null)throw new IOException("Bundled JLayer not present");
                jar=Files.createTempFile("legacybridge-jlayer-",".jar");jar.toFile().deleteOnExit();
                Files.copy(in,jar,StandardCopyOption.REPLACE_EXISTING);
            }
        }
        library=new URLClassLoader(new java.net.URL[]{jar.toUri().toURL()},ClassLoader.getPlatformClassLoader());
        return library;
    }
    private static void le16(ByteArrayOutputStream out,int v){out.write(v);out.write(v>>>8);}
    private static void le32(ByteArrayOutputStream out,int v){le16(out,v);le16(out,v>>>16);}
    static byte[] toWav(byte[] source)throws IOException{
        Object stream=null;Method close=null;
        try{
            var l=library();Class<?> bs=l.loadClass("javazoom.jl.decoder.Bitstream"),header=l.loadClass("javazoom.jl.decoder.Header"),dec=l.loadClass("javazoom.jl.decoder.Decoder"),sample=l.loadClass("javazoom.jl.decoder.SampleBuffer");
            stream=bs.getConstructor(InputStream.class).newInstance(new ByteArrayInputStream(source));close=bs.getMethod("close");
            Object decoder=dec.getConstructor().newInstance();Method read=bs.getMethod("readFrame"),frameClose=bs.getMethod("closeFrame"),decode=dec.getMethod("decodeFrame",header,bs);
            Method buf=sample.getMethod("getBuffer"),length=sample.getMethod("getBufferLength"),rate=sample.getMethod("getSampleFrequency"),channels=sample.getMethod("getChannelCount");
            ByteArrayOutputStream pcm=new ByteArrayOutputStream();int hz=0,ch=0;
            for(Object h;(h=read.invoke(stream))!=null;){
                Object block=decode.invoke(decoder,h,stream);int curHz=(Integer)rate.invoke(block),curCh=(Integer)channels.invoke(block);
                if(hz==0){hz=curHz;ch=curCh;}
                if(hz!=curHz||ch!=curCh||ch<1||ch>2||hz<=0)throw new IOException("Unsupported varying MP3 sample format");
                short[] samples=(short[])buf.invoke(block);int count=(Integer)length.invoke(block);
                if(count<0||count>samples.length||pcm.size()+count*2L>LIMIT)throw new IOException("Decoded legacy sound too large");
                for(int i=0;i<count;i++)le16(pcm,samples[i]);
                frameClose.invoke(stream);
            }
            if(hz==0||pcm.size()==0)throw new IOException("No PCM frames");
            ByteArrayOutputStream out=new ByteArrayOutputStream(pcm.size()+44);
            out.writeBytes(new byte[]{'R','I','F','F'});le32(out,36+pcm.size());out.writeBytes(new byte[]{'W','A','V','E','f','m','t',' '});
            le32(out,16);le16(out,1);le16(out,ch);le32(out,hz);le32(out,hz*ch*2);le16(out,ch*2);le16(out,16);out.writeBytes(new byte[]{'d','a','t','a'});le32(out,pcm.size());pcm.writeTo(out);
            return out.toByteArray();
        }catch(ReflectiveOperationException|LinkageError failure){throw new IOException("Legacy MP3 decoder failed",failure);}
        finally{if(close!=null&&stream!=null)try{close.invoke(stream);}catch(ReflectiveOperationException ignored){}}
    }
}
