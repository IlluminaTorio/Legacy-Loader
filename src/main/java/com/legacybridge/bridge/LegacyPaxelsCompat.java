package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyPaxelsCompat implements Opcodes {
    private static final String LISTENER="io/github/kaosreven/paxels/events/ItemListener", MATERIAL="net/minecraft/src/EnumToolMaterial";
    private LegacyPaxelsCompat(){}
    static boolean verified(java.io.File source){
        try{return source!=null&&source.length()==30702L&&"6e950869c16b06052edcae3595acd1766e2a31adffcf3b50c13c8665abb46098".equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(source.toPath()))));}
        catch(java.io.IOException|java.security.NoSuchAlgorithmException failure){return false;}
    }
    static String texturePath(String path){return switch(path){
        case "wood_paxel" -> "WoodPaxel"; case "stone_paxel" -> "StonePaxel";
        case "iron_paxel" -> "IronPaxel"; case "gold_paxel" -> "GoldPaxel";
        case "diamond_paxel" -> "DiamondPaxel"; default -> path;
    };}
    public static byte[] transform(byte[] raw) {
        ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);
        if(!c.name.equals(LISTENER))return raw;
        for(var m:c.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V")){
            for(var i:m.instructions.toArray())if(i instanceof LdcInsnNode ldc&&"soulforged_steel".equals(ldc.cst)){
                var start=i;var cursor=i;var values=new java.util.ArrayList<AbstractInsnNode>();
                while(cursor!=null&&values.size()<10){if(cursor.getOpcode()>=0)values.add(cursor);cursor=cursor.getNext();}
                if(values.size()!=10||values.get(1).getOpcode()!=ICONST_3||!(values.get(2) instanceof IntInsnNode uses)||uses.operand!=2250||!(values.get(3) instanceof LdcInsnNode speed)||!Float.valueOf(12f).equals(speed.cst)||!(values.get(4) instanceof IntInsnNode damage)||damage.operand!=8||!(values.get(5) instanceof MethodInsnNode factory)||!factory.owner.equals("net/modificationstation/stationapi/api/item/tool/ToolMaterialFactory")||!factory.name.equals("create")||!factory.desc.equals("(Ljava/lang/String;IIFI)L"+MATERIAL+";")||values.get(6).getOpcode()!=ICONST_3||!(values.get(7) instanceof MethodInsnNode level)||!level.owner.equals("net/modificationstation/stationapi/api/item/tool/ToolLevel")||!level.name.equals("getNumeric")||!(values.get(8) instanceof MethodInsnNode attach)||!attach.owner.equals(MATERIAL)||!attach.name.equals("toolLevel")||!(values.get(9) instanceof FieldInsnNode field)||!field.owner.equals(LISTENER)||!field.name.equals("soulforgedSteelMaterial"))throw new IllegalStateException("Exact Paxels material source shape changed");
                var replacement=new InsnList();replacement.add(new LdcInsnNode("soulforged_steel:5:3:2250:12.0:8"));replacement.add(new MethodInsnNode(INVOKESTATIC,MATERIAL,"fromLegacyDefinition","(Ljava/lang/String;)L"+MATERIAL+";",false));m.instructions.insertBefore(start,replacement);
                for(int n=0;n<9;n++)m.instructions.remove(values.get(n));
                var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
            }
        }
        throw new IllegalStateException("Exact Paxels material source missing");
    }
}
