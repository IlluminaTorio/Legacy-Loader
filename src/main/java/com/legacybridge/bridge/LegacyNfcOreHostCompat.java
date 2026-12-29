package com.legacybridge.bridge;

import com.legacybridge.*;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import net.minecraft.core.block.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcOreHostCompat {
    private static final String PREFIX="net/newfrontiercraft/nfc/world/gen/feature/";
    private static final String ENGINE="com/legacybridge/bridge/LegacyEngineBridge";
    private static final String SELF="com/legacybridge/bridge/LegacyNfcOreHostCompat";
    private static final String WORLD="Lnet/minecraft/core/world/World;";
    private LegacyNfcOreHostCompat(){}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);String clazz=reader.getClassName();
        if(!clazz.equals(PREFIX+"OreCloud")&&!clazz.equals(PREFIX+"UnrestrictedOreFeature"))return raw;
        boolean cloud=clazz.endsWith("OreCloud");String oreField=cloud?"oreID":"oreBlockId";
        ClassNode node=new ClassNode();reader.accept(node,0);int queries=0,writes=0;
        for(var method:node.methods)if(method.desc.equals("("+WORLD+"Ljava/util/Random;III)Z")){
            for(var i:method.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals(ENGINE)){
                if(call.name.equals("getBlockId")&&call.desc.equals("("+WORLD+"III)I")){
                    InsnList extra=new InsnList();extra.add(new VarInsnNode(Opcodes.ALOAD,0));extra.add(new FieldInsnNode(Opcodes.GETFIELD,clazz,"generateIn","I"));extra.add(new VarInsnNode(Opcodes.ALOAD,0));extra.add(new FieldInsnNode(Opcodes.GETFIELD,clazz,oreField,"I"));
                    method.instructions.insertBefore(call,extra);call.owner=SELF;call.name="hostId";call.desc="("+WORLD+"IIIII)I";queries++;
                }else if(call.name.equals(cloud?"setBlockWithNotify":"setBlock")&&call.desc.equals("("+WORLD+"IIII)Z")){
                    InsnList extra=new InsnList();extra.add(new VarInsnNode(Opcodes.ALOAD,0));extra.add(new FieldInsnNode(Opcodes.GETFIELD,clazz,"generateIn","I"));extra.add(new InsnNode(cloud?Opcodes.ICONST_1:Opcodes.ICONST_0));
                    method.instructions.insertBefore(call,extra);call.owner=SELF;call.name="placeOre";call.desc="("+WORLD+"IIIIIZ)Z";writes++;
                }
            }
        }
        if(queries!=1||writes!=1)throw new IllegalStateException("Unreviewed source ore feature ABI: "+clazz+" "+queries+"/"+writes);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static Int2IntArrayMap stockVariants(int ore){
        return switch(ore){case 14->BlockLogicOreGold.variantMap;case 15->BlockLogicOreIron.variantMap;case 16->BlockLogicOreCoal.variantMap;case 21->BlockLogicOreLapis.variantMap;case 56->BlockLogicOreDiamond.variantMap;case 73->BlockLogicOreRedstone.variantMap;default->null;};
    }
    private static Block<?> custom(int ore){
        Object target=LegacyIdMap.blockHandleById("nfc",ore);
        return target instanceof Block<?> b&&"nfc".equals(b.namespaceId().namespace())&&LegacyOreHostCompat.automatic(b)?b:null;
    }
    private static boolean host(Block<?> b){return b==Blocks.BASALT||b==Blocks.LIMESTONE||b==Blocks.GRANITE||b==Blocks.MARBLE||b==Blocks.PERMAFROST;}
    public static int hostId(World w,int x,int y,int z,int substrate,int ore){
        if(w!=null&&substrate==1&&LegacyNfcOreProgression.originalActive()&&w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))&&y>=0&&y<w.getHeightBlocks()){
            var b=w.getBlockType(new TilePos(x,y,z));
            if(host(b)){
                if(custom(ore)!=null)return 1;
                var variants=stockVariants(ore);if(variants!=null&&variants.containsKey(b.id()))return 1;
            }
        }
        return LegacyEngineBridge.getBlockId(w,x,y,z);
    }
    public static boolean placeOre(World w,int x,int y,int z,int ore,int substrate,boolean notify){
        if(w!=null&&substrate==1&&LegacyNfcOreProgression.originalActive()&&!LegacyWorldBridge.isRemote(w)&&w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))&&y>=0&&y<w.getHeightBlocks()){
            var p=new TilePos(x,y,z);var b=w.getBlockType(p);
            if(host(b)){
                Block<?> destination=custom(ore);int data=0;
                if(destination!=null)data=LegacyOreHostCompat.metadata(destination,b);
                else {var variants=stockVariants(ore);if(variants!=null&&variants.containsKey(b.id()))destination=Blocks.getBlock(variants.get(b.id()));}
                if(destination!=null&&w.getBlockType(p)==b){
                    boolean placed=notify?w.setBlockTypeDataNotify(p,destination,data):w.setBlockTypeData(p,destination,data);
                    if(placed){LegacyStationBiomeFeatures.recordPlacement(w,p,destination);if(!notify)w.markBlockNeedsUpdate(p);}
                    return placed;
                }
            }
        }
        return notify?LegacyEngineBridge.setBlockWithNotify(w,x,y,z,ore):LegacyEngineBridge.setBlock(w,x,y,z,ore);
    }
}
