package com.legacybridge.bridge;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                              
                                                                              
                                                                               
                                                                        
public final class LegacyBeerCompat {
    private LegacyBeerCompat() {}
    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader=new ClassReader(bytes);
        if ("TileEntityTonneau".equals(reader.getClassName())) return remapTonneau(bytes,reader);
        if (!"mod_Beer".equals(reader.getClassName())) return bytes;
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        Set<Integer> ids=new HashSet<>();
        ArrayList<IntInsnNode> shifts=new ArrayList<>();
        for(MethodNode method:node.methods) {
            if (!"<init>".equals(method.name)||!"()V".equals(method.desc)) continue;
            for(AbstractInsnNode insn:method.instructions.toArray()) {
                if(insn.getOpcode()!=Opcodes.SIPUSH) continue;
                IntInsnNode value=(IntInsnNode)insn;
                if(value.operand<155||value.operand>175) continue;
                AbstractInsnNode prev=value.getPrevious();
                while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                if(prev==null||prev.getOpcode()!=Opcodes.DUP)continue;
                prev=prev.getPrevious();
                while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                if (!(prev instanceof TypeInsnNode)||prev.getOpcode()!=Opcodes.NEW)continue;
                String owner=((TypeInsnNode)prev).desc;
                if (!owner.equals("gm")&&!owner.equals("ItemSeedMalt")&&!owner.equals("ItemBeer")
                        &&!owner.equals("ItemVin")&&!owner.equals("ItemGrattoir")&&!owner.equals("ItemEngrais")
                        &&!owner.equals("ItemCisaille")&&!owner.equals("ItemBeche")&&!owner.equals("ItemRice")) continue;
                ids.add(value.operand);
                shifts.add(value);
            }
        }
        if(ids.size()!=21||shifts.size()!=21)return bytes;
        for(IntInsnNode value:shifts)value.operand+=256;
        ClassWriter writer=new ClassWriter(0);
        node.accept(writer);
        com.legacybridge.Logger.info("[beer] restored 21 Beta item constructor IDs, separate from block IDs");
        return writer.toByteArray();
    }
                                                                                
                                                                               
                                                         
    private static byte[] remapTonneau(byte[] bytes,ClassReader reader) {
        final String expected="268ed9defe0de872066866d1a06ca0cb451c0caf88ef021bdc36499315dfd9db";
        try {
            if(!expected.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
        }catch(java.security.NoSuchAlgorithmException e){return bytes;}
        ClassNode node=new ClassNode();reader.accept(node,0);
        MethodInsnNode read=null,write=null;AbstractInsnNode narrow=null;MethodNode readMethod=null,writeMethod=null;
        for(MethodNode m:node.methods){
            if(!m.desc.equals("(Lnu;)V"))continue;
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof LdcInsnNode key)||!"CookTime".equals(key.cst))continue;
                AbstractInsnNode a=next(i);
                if(m.name.equals("a")&&a instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("nu")&&call.name.equals("d")&&call.desc.equals("(Ljava/lang/String;)S")&&next(call) instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.PUTFIELD&&cookField(field)){
                    if(read!=null)return bytes;read=call;readMethod=m;
                }else if(m.name.equals("b")&&a!=null&&a.getOpcode()==Opcodes.ALOAD&&next(a) instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETFIELD&&cookField(field)){
                    AbstractInsnNode cast=next(field);AbstractInsnNode after=cast==null?null:next(cast);
                    if(cast!=null&&cast.getOpcode()==Opcodes.I2S&&after instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("nu")&&call.name.equals("a")&&call.desc.equals("(Ljava/lang/String;S)V")){
                        if(write!=null)return bytes;write=call;writeMethod=m;narrow=cast;
                    }
                }
            }
        }
        if(read==null||write==null)return bytes;
        readMethod.instructions.set(read,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBeerCompat","readCookTime","(Lcom/mojang/nbt/tags/CompoundTag;Ljava/lang/String;)I",false));
        writeMethod.instructions.remove(narrow);write.desc="(Ljava/lang/String;I)V";
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        com.legacybridge.Logger.info("[beer] exact TileEntityTonneau CookTime NBT widened to int; legacy short supported");
        return writer.toByteArray();
    }
    private static boolean cookField(FieldInsnNode f){return f.owner.equals("TileEntityTonneau")&&f.name.equals("furnaceCookTime")&&f.desc.equals("I");}
    private static AbstractInsnNode next(AbstractInsnNode a){do{a=a.getNext();}while(a!=null&&a.getOpcode()<0);return a;}
    public static int readCookTime(com.mojang.nbt.tags.CompoundTag tag,String key){
        var value=tag.getValue().get(key);
        if(value instanceof com.mojang.nbt.tags.IntTag i)return i.getValue();
        if(value instanceof com.mojang.nbt.tags.ShortTag s)return Short.toUnsignedInt(s.getValue());
        return 0;
    }

}
