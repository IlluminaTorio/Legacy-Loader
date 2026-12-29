package com.legacybridge.bridge;

import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.commons.*;

final class LegacyEarlyBlockRewrite implements Opcodes {
    private static final String B="net/minecraft/core/block/Block", BS="net/minecraft/core/block/Blocks", MAT="net/minecraft/core/block/material/Material";
    private static final String API="com/legacybridge/bridge/LegacyEarlyBlockApi", BUILDER="turniplabs/halplibe/helper/BlockBuilder", NEW_BUILDER=API+"$Builder", SPEC=API+"$Spec";
    private static final String CTOR="(Ljava/lang/String;IL"+MAT+";)V";
    private static final String CTOR2="(Ljava/lang/String;I)V",CTOR4="(Ljava/lang/String;IL"+MAT+";Z)V";
    private static final String MODEL="net/minecraft/client/render/block/model/BlockModelRenderBlocks",COLOR="net/minecraft/client/render/block/color/BlockColorLeaves",TEX="com/legacybridge/bridge/LegacyEarlyBlockTextures";
    private static final Map<String,String> BASES=Map.of(B,API+"$Logic","net/minecraft/core/block/BlockFluidFlowing",API+"$Flowing","net/minecraft/core/block/BlockFluidStill",API+"$Still","net/minecraft/core/block/BlockTileEntity",API+"$TileLogic","net/minecraft/core/block/BlockTileEntityRotatable",API+"$TileRotatable","net/minecraft/core/block/BlockRotatableHorizontal",API+"$Rotatable","net/minecraft/core/block/BlockLog",API+"$Log","net/minecraft/core/block/BlockLeavesBase",API+"$Leaves","net/minecraft/core/block/BlockSaplingBase",API+"$Sapling");
    private static final Map<String,String> STOCK=Map.ofEntries(
        Map.entry("workbench","WORKBENCH"),Map.entry("fluidWaterFlowing","FLUID_WATER_FLOWING"),Map.entry("fluidWaterStill","FLUID_WATER_STILL"),Map.entry("obsidian","OBSIDIAN"),Map.entry("cobbleGranite","COBBLE_GRANITE"),Map.entry("cobbleStone","COBBLE_STONE"),Map.entry("cobbleBasalt","COBBLE_BASALT"),Map.entry("cobbleLimestone","COBBLE_LIMESTONE"),Map.entry("sand","SAND"),Map.entry("dirtScorched","DIRT_SCORCHED"),Map.entry("dirt","DIRT"),Map.entry("mud","MUD"),Map.entry("blockClay","BLOCK_CLAY"),Map.entry("brickClay","BRICK_CLAY"),Map.entry("cobbleStoneMossy","COBBLE_STONE_MOSSY"),Map.entry("deadbush","DEADBUSH"),Map.entry("flowerLightBlue","FLOWER_LIGHT_BLUE"),Map.entry("flowerOrange","FLOWER_ORANGE"),Map.entry("flowerPurple","FLOWER_PURPLE"),Map.entry("flowerRed","FLOWER_RED"),Map.entry("flowerYellow","FLOWER_YELLOW"),Map.entry("fluidLavaFlowing","FLUID_LAVA_FLOWING"),Map.entry("fluidLavaStill","FLUID_LAVA_STILL"),Map.entry("grass","GRASS"),Map.entry("gravel","GRAVEL"),Map.entry("ice","ICE"),Map.entry("layerSnow","LAYER_SNOW"),Map.entry("leavesOak","LEAVES_OAK"),Map.entry("leavesOakRetro","LEAVES_OAK_RETRO"),Map.entry("logOak","LOG_OAK"),Map.entry("mossStone","MOSS_STONE"),Map.entry("mushroomBrown","MUSHROOM_BROWN"),Map.entry("mushroomRed","MUSHROOM_RED"),Map.entry("oreCoalStone","ORE_COAL_STONE"),Map.entry("oreDiamondStone","ORE_DIAMOND_STONE"),Map.entry("oreGoldStone","ORE_GOLD_STONE"),Map.entry("oreIronStone","ORE_IRON_STONE"),Map.entry("oreLapisStone","ORE_LAPIS_STONE"),Map.entry("oreNethercoalNetherrack","ORE_NETHERCOAL_NETHERRACK"),Map.entry("oreRedstoneStone","ORE_REDSTONE_STONE"),Map.entry("tallgrass","TALLGRASS"),Map.entry("tallgrassFern","TALLGRASS_FERN"));
    static boolean oldBlockType(String c,Map<String,String> ownSupers){Set<String> seen=new HashSet<>();while(c!=null&&seen.add(c)){if(BASES.containsKey(c))return true;c=ownSupers.get(c);}return false;}
    private static AbstractInsnNode prev(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] rewrite(byte[] raw,Map<String,String> supers){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        String oldBase=cn.superName;boolean direct=BASES.containsKey(oldBase)&&cn.methods.stream().anyMatch(m->{if(!m.name.equals("<init>"))return false;for(var i:m.instructions)if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.owner.equals(oldBase)&&call.name.equals("<init>")&&(call.desc.equals(CTOR)||call.desc.equals(CTOR2)||call.desc.equals(CTOR4)))return true;return false;});
        boolean block=direct||oldBlockType(cn.name,supers);
        if(direct){cn.superName=BASES.get(oldBase);cn.signature=null;}
        boolean changed=direct;
        for(MethodNode m:cn.methods){


            for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(B)&&f.name.equals("translucent")&&f.desc.equals("[Z")){
                AbstractInsnNode end=null,idx=next(f);
                if(idx instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&next(idx)!=null&&next(idx).getOpcode()==BALOAD)end=next(idx);
                else if(idx instanceof VarInsnNode v&&v.getOpcode()==ALOAD){
                    AbstractInsnNode a=next(idx),b=next(a),d=next(b),call=next(d);
                    if(a!=null&&a.getOpcode()==ILOAD&&b!=null&&b.getOpcode()==ILOAD&&d!=null&&d.getOpcode()==ILOAD&&call instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/world/World")&&c.name.equals("getBlockId")&&c.desc.equals("(III)I")&&next(call)!=null&&next(call).getOpcode()==BALOAD)end=next(call);
                }
                if(end!=null){m.instructions.remove(f);m.instructions.set(end,new MethodInsnNode(INVOKESTATIC,API,"oldTranslucent","(I)Z",false));changed=true;}
            }
            boolean oldBuilder=false;
            for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals(BUILDER)&&c.name.equals("build")&&c.desc.equals("(L"+B+";)L"+B+";"))oldBuilder=true;
            if(oldBuilder){
                for(var i:m.instructions.toArray()){
                    if(i instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals(BUILDER)){t.desc=NEW_BUILDER;changed=true;}
                    if(i instanceof MethodInsnNode c&&c.owner.equals(BUILDER)){
                        c.owner=NEW_BUILDER;c.desc=c.desc.replace("L"+BUILDER+";","L"+NEW_BUILDER+";");
                        if(c.name.equals("setBlockModel")&&c.desc.startsWith("(Lnet/minecraft/client/render/block/model/BlockModel;)"))c.desc=c.desc.replace("Lnet/minecraft/client/render/block/model/BlockModel;","L"+API+"$ModelSpec;");
                        if(c.name.equals("setBlockColor")&&c.desc.startsWith("(Lnet/minecraft/client/render/block/color/BlockColor;)"))c.desc=c.desc.replace("Lnet/minecraft/client/render/block/color/BlockColor;","L"+API+"$ColorSpec;");
                        if(c.name.equals("build"))c.desc="(L"+SPEC+";)L"+B+";";
                    }
                    if(i instanceof MethodInsnNode c&&c.name.equals("<init>")&&(c.desc.equals(CTOR)||c.desc.equals(CTOR2))&&oldBlockType(c.owner,supers)){
                        AbstractInsnNode p=prev(c);while(p!=null&&!(p instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals(c.owner)))p=prev(p);
                        if(p==null||next(p)==null||next(p).getOpcode()!=DUP)throw new IllegalStateException("Unsupported old builder allocation "+cn.name);
                        m.instructions.remove(next(p));m.instructions.set(p,new LdcInsnNode(Type.getObjectType(BASES.getOrDefault(c.owner,c.owner))));
                        boolean shortCtor=c.desc.equals(CTOR2);c.setOpcode(INVOKESTATIC);c.owner=API;c.name="spec";c.desc=shortCtor?"(Ljava/lang/Class;Ljava/lang/String;I)L"+SPEC+";":"(Ljava/lang/Class;Ljava/lang/String;IL"+MAT+";)L"+SPEC+";";c.itf=false;
                    }else if(i instanceof MethodInsnNode c&&c.name.equals("withLitInteriorSurface")&&c.desc.equals("(Z)L"+B+";")&&oldBlockType(c.owner,supers)){
                        c.owner=SPEC;c.desc="(Z)L"+SPEC+";";
                    }
                }
            }
            for(var i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(B)&&f.name.equals("lightBlock")&&f.desc.equals("[I")){
                    var b=next(f);var id=next(b);var value=next(id);var store=next(value);
                    if(b instanceof FieldInsnNode bf&&bf.getOpcode()==GETSTATIC&&bf.desc.equals("L"+B+";")&&id instanceof FieldInsnNode fi&&fi.name.equals("id")&&fi.desc.equals("I")&&store!=null&&store.getOpcode()==IASTORE){
                        m.instructions.remove(f);m.instructions.remove(id);m.instructions.set(store,new MethodInsnNode(INVOKESTATIC,API,"lightBlock","(L"+B+";I)V",false));changed=true;continue;
                    }
                }
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&(f.owner.equals(B)||block&&f.owner.equals(cn.name))){
                    if(f.desc.equals("L"+B+";")&&STOCK.containsKey(f.name)){f.owner=BS;f.name=STOCK.get(f.name);changed=true;}
                    else if(f.name.equals("blocksList")&&f.desc.equals("[L"+B+";")){f.owner=BS;changed=true;}
                }
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(MAT)&&f.desc.equals("L"+MAT+";")&&Set.of("water","lava","vegetable","metal","stone","wood","leaves","dirt","glass","cloth","sand","plant","fire","air").contains(f.name)){
                    f.owner="net/minecraft/core/block/material/Materials";f.name=f.name.toUpperCase(Locale.ROOT);changed=true;
                }
                if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals(B)&&c.name.equals("getBlock")&&c.desc.equals("(I)L"+B+";")){c.owner=API;c.name="oldLookup";changed=true;}
                if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals(B)&&c.name.equals("hasTag")&&c.desc.equals("(ILnet/minecraft/core/data/tag/Tag;)Z")){c.owner=API;c.name="oldHasTag";changed=true;}
                if(i instanceof MethodInsnNode c&&c.owner.equals(B)&&c.name.equals("setBlockBoundsBasedOnState")&&c.desc.equals("(Lnet/minecraft/core/world/WorldSource;III)V")){
                    c.setOpcode(INVOKESTATIC);c.owner="com/legacybridge/bridge/LegacyEarlyBuilderApi";c.name="refreshStockBounds";c.desc="(L"+B+";Lnet/minecraft/core/world/WorldSource;III)V";c.itf=false;changed=true;
                }
                if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals("turniplabs/halplibe/helper/TextureHelper")&&Set.of("getOrCreateBlockTexture","getOrCreateBlockTextureIndex").contains(c.name)){c.owner=TEX;changed=true;}
                if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.name.equals("texCoordToIndex")&&c.desc.equals("(II)I")&&oldBlockType(c.owner,supers)){c.owner=API;changed=true;}
                if(block&&i instanceof MethodInsnNode c){
                    if(direct&&c.owner.equals(oldBase)){c.owner=cn.superName;changed=true;}
                    if(c.owner.equals("net/minecraft/core/item/ItemStack")&&c.name.equals("<init>")&&c.desc.equals("(L"+B+";)V")&&prev(c) instanceof VarInsnNode v&&v.var==0&&v.getOpcode()==ALOAD){
                        m.instructions.insertBefore(c,new FieldInsnNode(GETFIELD,"net/minecraft/core/block/BlockLogic","block","L"+B+";"));
                        if(m.name.equals("getBreakResult"))m.instructions.insertBefore(c,new MethodInsnNode(INVOKESTATIC,API,"dropBlock","(L"+B+";)L"+B+";",false));changed=true;
                    }
                }
            }
        }
        String pool=new String(raw,java.nio.charset.StandardCharsets.ISO_8859_1);
        boolean model=pool.contains(MODEL)||pool.contains(COLOR)||pool.contains("net/minecraft/client/sound/block/");
        if(!changed&&!model)return raw;ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(new ClassRemapper(cw,new SimpleRemapper(Map.of(MODEL,API+"$ModelSpec",COLOR,API+"$ColorSpec","net/minecraft/client/sound/block/BlockSound","net/minecraft/core/sound/BlockSound","net/minecraft/client/sound/block/BlockSounds","net/minecraft/core/sound/BlockSounds"))));return cw.toByteArray();
    }
}
