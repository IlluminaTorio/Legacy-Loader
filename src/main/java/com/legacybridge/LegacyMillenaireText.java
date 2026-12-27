package com.legacybridge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireText implements Opcodes {
    private static final String HELPER_SHA="51a3ea4766e0df94fe0eb9fc0a015706a79c76b2ec3bb9e0e2e5916a9b324396";
    private record Fix(int length,String sha,int[] offsets,int[] codepoints){}
    private static final Map<String,Fix> FILES=Map.of(
        "languages/dutch/norman_reputation.txt",new Fix(1045,"c61d8a7f2ec9025c324b522978281b95e529c337420538680709efba9417741f",new int[]{483},new int[]{0xeb}),
        "languages/italian/Italian - Readme.txt",new Fix(1071,"1d195d9374382f56665467124efa7c8fff45a878b89d146ab78a1f258d8bccfc",new int[]{25,61,307,327,580,587,653,693,853},new int[]{0xe9,0xf9,0xf9,0xe9,0xe9,0xe8,0xe8,0xe9,0xe9}),
        "languages/polish/strings.txt",new Fix(10470,"df29a85ff258d5b0c4adeeea2eff9bea17c4f39b91448c6771e48bd48f5801b8",new int[]{6049,8458,8514},new int[]{0xf6,0x142,0x142}),
        "languages/swedish/hindi_reputation.txt",new Fix(748,"eed8c791559c1d1567276d139996f0d99a2d8257ed5308b5def81e1b970b17aa",new int[]{650},new int[]{0xe4}),
        "languages/swedish/norman_buildings.txt",new Fix(1087,"4e4cafa45310f2c48c62b27410c08a6a7739b3cb42775525060d9da7e4b52948",new int[]{478,556,853},new int[]{0xe4,0xe5,0xe4}),
        "languages/swedish/norman_reputation.txt",new Fix(925,"8896fe49721d92603937065146f6f94df5c3ca2ecb2c4fb8566576ea3cdf2b61",new int[]{222,735,917},new int[]{0xe4,0xe4,0xe4}));
    private LegacyMillenaireText(){}
    private static String hash(byte[] bytes){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    public static BufferedReader open(File file)throws IOException{
        var path=file.toPath().toAbsolutePath().normalize();
        for(var e:FILES.entrySet()){
            if(!path.endsWith(java.nio.file.Path.of("millenaire",e.getKey())))continue;
            Fix fix=e.getValue();


            byte[] raw;
            try{if(Files.size(path)!=fix.length)break;raw=Files.readAllBytes(path);}
            catch(IOException unavailable){break;}
            if(raw.length!=fix.length||!hash(raw).equals(fix.sha))break;
            ByteArrayOutputStream text=new ByteArrayOutputStream(raw.length+fix.offsets.length*2);
            int start=0;
            for(int i=0;i<fix.offsets.length;i++){
                int pos=fix.offsets[i];text.write(raw,start,pos-start);
                text.writeBytes(new String(Character.toChars(fix.codepoints[i])).getBytes(StandardCharsets.UTF_8));
                start=pos+1;
            }
            text.write(raw,start,raw.length-start);
            return new BufferedReader(new InputStreamReader(new ByteArrayInputStream(text.toByteArray()),StandardCharsets.UTF_8));
        }
        return new BufferedReader(new InputStreamReader(new FileInputStream(file),"UTF8"));
    }
    static byte[] remapOriginal(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(!reader.getClassName().equals("MLHelper")||!hash(raw).equals(HELPER_SHA))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("getReader")&&m.desc.equals("(Ljava/io/File;)Ljava/io/BufferedReader;")){
            m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
            m.instructions.add(new VarInsnNode(ALOAD,0));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireText","open","(Ljava/io/File;)Ljava/io/BufferedReader;",false));
            m.instructions.add(new InsnNode(ARETURN));m.maxStack=1;m.maxLocals=1;
            ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
        }
        return raw;
    }
}
