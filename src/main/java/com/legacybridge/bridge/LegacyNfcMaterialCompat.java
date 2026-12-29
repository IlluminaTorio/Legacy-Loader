package com.legacybridge.bridge;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.HexFormat;
import net.minecraft.src.Material;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcMaterialCompat {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/events/init/Materials";
    private static final String ACCESSOR="net/newfrontiercraft/nfc/mixin/MaterialInvoker";
    private static final String MATERIAL="net/minecraft/src/Material";
    private static final String SELF="com/legacybridge/bridge/LegacyNfcMaterialCompat";
    private LegacyNfcMaterialCompat(){}
    public static boolean verified(File sourceDistribution){
        if(sourceDistribution==null)return false;
        long len=sourceDistribution.length();String expected,algorithm;
        if(len==60230477L){algorithm="SHA-512";expected="aa06387bf81e46a1ec293dbc8785fe02b20573712be9ef2c471a8ed037d6369540449412b95a8ec4083396b7ecb701169cb421603caa7de9012213663951d62d";}
        else if(len==1887036L){algorithm="SHA-256";expected="bdcdbd2d022a625e7719a69593a032c5e20ce79de69c5d134b7685d57e786158";}
        else return canonicalSource(sourceDistribution);
        Path p=sourceDistribution.toPath();
        if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))return false;
        try(var in=Files.newInputStream(p,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
            var digest=MessageDigest.getInstance(algorithm);byte[] b=new byte[65536];long seen=0;
            for(int n;(n=in.read(b))!=-1;){seen+=n;if(seen>len)return false;digest.update(b,0,n);}
            return seen==len&&expected.equals(HexFormat.of().formatHex(digest.digest()))||canonicalSource(sourceDistribution);
        }catch(IOException|GeneralSecurityException failure){return false;}
    }
    private static final java.util.Set<String> SOURCE_AUDIO=java.util.Set.of(
        "assets/nfc/stationapi/sounds/music/fiasco1.ogg","assets/nfc/stationapi/sounds/music/fiasco2.ogg","assets/nfc/stationapi/sounds/music/nuance3.ogg","assets/nfc/stationapi/sounds/music/snupp1.ogg","assets/nfc/stationapi/sounds/music/zowja1.ogg",
        "assets/nfc/stationapi/sounds/sound/nfc/sound/random/telescope_extend.ogg","assets/nfc/stationapi/sounds/sound/nfc/sound/random/telescope_retract.ogg","assets/nfc/stationapi/sounds/sound/nfc/sound/random/wrench.ogg",
        "assets/nfc/stationapi/sounds/streaming/18.ogg","assets/nfc/stationapi/sounds/streaming/nostalgia.ogg","assets/nfc/stationapi/sounds/streaming/seaweed.ogg");
    private static boolean canonicalSource(File file){
        if(file==null||file.length()<1||file.length()>64L*1024*1024||!Files.isRegularFile(file.toPath(),LinkOption.NOFOLLOW_LINKS))return false;
        try(var zip=new java.util.zip.ZipFile(file)){
            java.util.TreeMap<String,java.util.zip.ZipEntry> entries=new java.util.TreeMap<>();java.util.HashSet<String> seen=new java.util.HashSet<>();
            for(var e:java.util.Collections.list(zip.entries())){
                String name=e.getName();if(!seen.add(name)||seen.size()>4096)return false;
                if(!e.isDirectory()&&!SOURCE_AUDIO.contains(name))entries.put(name,e);
            }
            if(entries.size()!=1520)return false;var digest=MessageDigest.getInstance("SHA-256");long total=0;
            for(var row:entries.entrySet()){
                var e=row.getValue();long size=e.getSize();if(size<0||size>(8L<<20)||(total+=size)>(16L<<20))return false;
                byte[] name=row.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8);digest.update(java.nio.ByteBuffer.allocate(4).putInt(name.length).array());digest.update(name);digest.update(java.nio.ByteBuffer.allocate(8).putLong(size).array());
                try(var in=zip.getInputStream(e)){byte[] b=new byte[65536];long read=0;for(int n;(n=in.read(b))!=-1;){read+=n;if(read>size)return false;digest.update(b,0,n);}if(read!=size)return false;}
            }
            return total==2707563L&&"701cc570fb74f35996c65e448f7d80cb164d42557da091483fdd589301bde92f".equals(HexFormat.of().formatHex(digest.digest()));
        }catch(IOException|GeneralSecurityException|RuntimeException failure){return false;}
    }
    private static final java.util.Map<com.legacybridge.LegacyModContainer,Boolean> OWNER_CACHE=new java.util.WeakHashMap<>();
    static synchronized boolean verifiedOwner(com.legacybridge.LegacyModContainer owner){
        return owner!=null&&"nfc".equals(owner.id)&&"babric".equals(owner.kind)&&OWNER_CACHE.computeIfAbsent(owner,c->verified(c.jar));
    }
    public static synchronized boolean preserveSteel(com.legacybridge.LegacyContentRegistry.PendingItem item,com.legacybridge.LegacyContentRegistry.PendingBlock block){
        boolean ingot=item!=null&&item.stationNamed&&item.registered&&"nfc".equals(item.modId)&&"steel_ingot".equals(item.slug);
        boolean storage=block!=null&&block.stationNamed&&block.registered&&"nfc".equals(block.modId)&&"steel_block".equals(block.slug);
        if(!ingot&&!storage)return false;
        for(var owner:com.legacybridge.LegacyModManager.loaded())if(owner.active()&&"nfc".equals(owner.id)&&"babric".equals(owner.kind)){
            if(verifiedOwner(owner))return true;
        }
        return false;
    }
    public static Material requireTool(Material authored){



        if(authored==null||authored.coreMaterial()!=null||authored.getClass()!=Material.class)throw new IllegalArgumentException("Expected unwrapped original NFC copper material");
        authored.notAlwaysDestroyable();
        return authored;
    }
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int changed=0;
        for(MethodNode m:node.methods)if(m.name.equals("<init>")&&m.desc.equals("()V")){
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEINTERFACE&&c.owner.equals(ACCESSOR)&&c.name.equals("invokeSetRequiresTool")&&c.desc.equals("()L"+MATERIAL+";")){
                var prev=c.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                if(!(prev instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST||!cast.desc.equals(ACCESSOR))throw new IllegalStateException("Unexpected NFC original MaterialInvoker cast");
                m.instructions.remove(cast);m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"requireTool","(L"+MATERIAL+";)L"+MATERIAL+";",false));changed++;
            }
        }
        if(changed!=1)throw new IllegalStateException("Expected one exact original NFC copper MaterialInvoker call, got "+changed);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
