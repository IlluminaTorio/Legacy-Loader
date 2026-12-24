package com.legacybridge;

import com.mojang.nbt.tags.*;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.*;

                                                                           
                                                                            
                                                                       
public final class LegacyNbtFieldCompat{
    private LegacyNbtFieldCompat(){}
    public static double getDouble(DoubleTag t){return t.getValue();}
    public static void setDouble(DoubleTag t,double v){t.setValue(v);}
    public static float getFloat(FloatTag t){return t.getValue();}
    public static void setFloat(FloatTag t,float v){t.setValue(v);}
    public static long getLong(LongTag t){return t.getValue();}
    public static void setLong(LongTag t,long v){t.setValue(v);}
    public static int getInt(IntTag t){return t.getValue();}
    public static void setInt(IntTag t,int v){t.setValue(v);}
    public static short getShort(ShortTag t){return t.getValue();}
    public static void setShort(ShortTag t,short v){t.setValue(v);}
    public static byte getByte(ByteTag t){return t.getValue();}
    public static void setByte(ByteTag t,byte v){t.setValue(v);}
    public static String getString(StringTag t){return t.getValue();}
    public static void setString(StringTag t,String v){t.setValue(v);}
    public static byte[] getBytes(ByteArrayTag t){return t.getValue();}
    public static void setBytes(ByteArrayTag t,byte[] v){t.setValue(v);}
    public static List<?> getList(ListTag t){return t.getValue();}
    @SuppressWarnings({"unchecked","rawtypes"}) public static void setList(ListTag t,List v){t.setValue(v);}
    public static Map<?,?> getMap(CompoundTag t){return t.getValue();}
    @SuppressWarnings({"unchecked","rawtypes"}) public static void setMap(CompoundTag t,Map v){t.setValue(v);}
    private static String kind(String owner,String name,String desc){
        if(!owner.startsWith("com/mojang/nbt/tags/"))return null;
        return switch(owner.substring("com/mojang/nbt/tags/".length())){
            case "DoubleTag"->name.equals("doubleValue")&&desc.equals("D")?"Double":null;
            case "FloatTag"->name.equals("floatValue")&&desc.equals("F")?"Float":null;
            case "LongTag"->name.equals("longValue")&&desc.equals("J")?"Long":null;
            case "IntTag"->name.equals("intValue")&&desc.equals("I")?"Int":null;
            case "ShortTag"->name.equals("shortValue")&&desc.equals("S")?"Short":null;
            case "ByteTag"->name.equals("byteValue")&&desc.equals("B")?"Byte":null;
            case "StringTag"->name.equals("stringValue")&&desc.equals("Ljava/lang/String;")?"String":null;
            case "ByteArrayTag"->name.equals("byteArray")&&desc.equals("[B")?"Bytes":null;
            case "ListTag"->name.equals("tagList")&&desc.equals("Ljava/util/List;")?"List":null;
            case "CompoundTag"->name.equals("tagMap")&&desc.equals("Ljava/util/Map;")?"Map":null;
            default->null;
        };
    }
    public static byte[] remap(byte[] bytes){
        ClassReader r=new ClassReader(bytes);ClassWriter w=new ClassWriter(r,0);boolean[] edited={false};
        r.accept(new ClassVisitor(Opcodes.ASM9,w){
            @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] exc){
                MethodVisitor out=super.visitMethod(access,name,desc,sig,exc);
                return new MethodVisitor(Opcodes.ASM9,out){
                    @Override public void visitFieldInsn(int opcode,String owner,String name,String desc){
                        String k=kind(owner,name,desc);
                        if(k!=null&&(opcode==Opcodes.GETFIELD||opcode==Opcodes.PUTFIELD)){
                            boolean get=opcode==Opcodes.GETFIELD;
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyNbtFieldCompat",(get?"get":"set")+k,
                                "(L"+owner+";"+(get?")"+desc:desc+")V"),false);edited[0]=true;
                        }else super.visitFieldInsn(opcode,owner,name,desc);
                    }
                };
            }
        },0);
        return edited[0]?w.toByteArray():bytes;
    }
}
