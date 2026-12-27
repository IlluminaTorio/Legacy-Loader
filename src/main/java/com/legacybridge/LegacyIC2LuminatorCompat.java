package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.util.helper.LightIndexHelper;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2LuminatorCompat implements Opcodes {
    private static final String BLOCK="ic2/BlockLuminator",TILE="ic2/TileEntityLuminator",HELPER="com/legacybridge/LegacyIC2LuminatorCompat";
    private static final String B_HASH="ed56cee2e33b6024a2414875254d7738ba49479fbc3c1d07b9cfae28d5e9101a";
    private static final String T_HASH="407904bb5d4343d9fce370e448a78934bdae9092f116337e41e0e8231e538f22";
    private static final String SOURCE_POS="(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)";
    private static final String TAG="Lcom/mojang/nbt/tags/CompoundTag;";
    private LegacyIC2LuminatorCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(BLOCK)&&LegacyPortalOriginCompat.sourceClass(bytes,B_HASH)
              ||name.equals(TILE)&&LegacyPortalOriginCompat.sourceClass(bytes,T_HASH);
    }
    private static MethodInsnNode call(String name,String desc){return new MethodInsnNode(INVOKESTATIC,HELPER,name,desc,false);}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(node.name.equals(BLOCK)){
            for(String[] pair:new String[][]{{"getBrightness","F"},{"getLightIndex","B"}}){
                String desc=SOURCE_POS+pair[1];
                for(var m:node.methods)if(m.name.equals(pair[0])&&m.desc.equals(desc))throw new IllegalStateException("IC2 Luminator native brightness already exists");
                var m=new MethodNode(ACC_PUBLIC,pair[0],desc,null,null);
                m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ALOAD,2));
                m.instructions.add(call(pair[0],desc));m.instructions.add(new InsnNode(pair[1].equals("F")?FRETURN:IRETURN));m.maxLocals=3;node.methods.add(m);
            }
        }else if(node.name.equals(TILE)){
            int read=0,write=0;
            for(var m:node.methods){
                if(m.name.equals("readAdditionalData")&&m.desc.equals("("+TAG+")V")){
                    for(var i:m.instructions.toArray())if(i instanceof LdcInsnNode l&&"powered".equals(l.cst)&&i.getNext() instanceof MethodInsnNode x&&x.owner.equals("com/mojang/nbt/tags/CompoundTag")&&x.name.equals("getBoolean")&&x.desc.equals("(Ljava/lang/String;)Z")){
                        m.instructions.remove(l);m.instructions.set(x,call("readPowered","("+TAG+")Z"));read++;
                    }
                }else if(m.name.equals("writeAdditionalData")&&m.desc.equals("("+TAG+")V")){
                    for(var i:m.instructions.toArray())if(i instanceof LdcInsnNode l&&"poweredy".equals(l.cst)){l.cst="powered";write++;}
                }
            }
            if(read!=1||write!=1)throw new IllegalStateException("IC2 Luminator source NBT shape "+read+"/"+write);
        }else throw new IllegalStateException(node.name);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact Luminator native brightness/legacy powered NBT");return writer.toByteArray();
    }
    public static boolean readPowered(CompoundTag tag){
        return tag.containsKey("powered")?tag.getBoolean("powered"):tag.getBoolean("poweredy");
    }
    private static boolean sourceTile(WorldSource source,TilePosc pos){
        TileEntity tile=source.getTileEntity(pos);
        return tile!=null&&"ic2.TileEntityLuminator".equals(tile.getClass().getName());
    }
    public static float getBrightness(WorldSource source,TilePosc pos){
        return sourceTile(source,pos)?.9375f:source.getBrightness(pos,0);
    }
    public static byte getLightIndex(WorldSource source,TilePosc pos){


        return sourceTile(source,pos)?LightIndexHelper.lightIndex2f(0,.9375f):source.getLightIndex(pos,0);
    }
}
