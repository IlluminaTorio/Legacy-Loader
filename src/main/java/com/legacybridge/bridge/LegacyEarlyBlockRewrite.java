package com.legacybridge.bridge;

import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class LegacyEarlyBlockRewrite implements Opcodes {
    private static final String B="net/minecraft/core/block/Block", BS="net/minecraft/core/block/Blocks", MAT="net/minecraft/core/block/material/Material";
    private static final String API="com/legacybridge/bridge/LegacyEarlyBlockApi", BUILDER="turniplabs/halplibe/helper/BlockBuilder", NEW_BUILDER=API+"$Builder", SPEC=API+"$Spec";
    private static final String CTOR="(Ljava/lang/String;IL"+MAT+";)V";
    private static final Map<String,String> BASES=Map.of(B,API+"$Logic","net/minecraft/core/block/BlockFluidFlowing",API+"$Flowing","net/minecraft/core/block/BlockFluidStill",API+"$Still");
    private static final Map<String,String> STOCK=Map.ofEntries(
        Map.entry("workbench","WORKBENCH"),Map.entry("fluidWaterFlowing","FLUID_WATER_FLOWING"),Map.entry("fluidWaterStill","FLUID_WATER_STILL"),Map.entry("obsidian","OBSIDIAN"),Map.entry("cobbleGranite","COBBLE_GRANITE"),Map.entry("cobbleStone","COBBLE_STONE"),Map.entry("cobbleBasalt","COBBLE_BASALT"),Map.entry("cobbleLimestone","COBBLE_LIMESTONE"),Map.entry("sand","SAND"),Map.entry("dirtScorched","DIRT_SCORCHED"),Map.entry("dirt","DIRT"),Map.entry("mud","MUD"),Map.entry("blockClay","BLOCK_CLAY"),Map.entry("brickClay","BRICK_CLAY"),Map.entry("cobbleStoneMossy","COBBLE_STONE_MOSSY"),Map.entry("deadbush","DEADBUSH"),Map.entry("flowerLightBlue","FLOWER_LIGHT_BLUE"),Map.entry("flowerOrange","FLOWER_ORANGE"),Map.entry("flowerPurple","FLOWER_PURPLE"),Map.entry("flowerRed","FLOWER_RED"),Map.entry("flowerYellow","FLOWER_YELLOW"),Map.entry("fluidLavaFlowing","FLUID_LAVA_FLOWING"),Map.entry("fluidLavaStill","FLUID_LAVA_STILL"),Map.entry("grass","GRASS"),Map.entry("gravel","GRAVEL"),Map.entry("ice","ICE"),Map.entry("layerSnow","LAYER_SNOW"),Map.entry("leavesOak","LEAVES_OAK"),Map.entry("leavesOakRetro","LEAVES_OAK_RETRO"),Map.entry("logOak","LOG_OAK"),Map.entry("mossStone","MOSS_STONE"),Map.entry("mushroomBrown","MUSHROOM_BROWN"),Map.entry("mushroomRed","MUSHROOM_RED"),Map.entry("oreCoalStone","ORE_COAL_STONE"),Map.entry("oreDiamondStone","ORE_DIAMOND_STONE"),Map.entry("oreGoldStone","ORE_GOLD_STONE"),Map.entry("oreIronStone","ORE_IRON_STONE"),Map.entry("oreLapisStone","ORE_LAPIS_STONE"),Map.entry("oreNethercoalNetherrack","ORE_NETHERCOAL_NETHERRACK"),Map.entry("oreRedstoneStone","ORE_REDSTONE_STONE"),Map.entry("tallgrass","TALLGRASS"),Map.entry("tallgrassFern","TALLGRASS_FERN"));
    static boolean oldBlockType(String c,Map<String,String> ownSupers){return BASES.containsKey(c)||(ownSupers.get(c)!=null&&BASES.containsKey(ownSupers.get(c)));}
    private static AbstractInsnNode prev(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] rewrite(byte[] raw,Map<String,String> supers){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        String oldBase=cn.superName;boolean block=BASES.containsKey(oldBase)&&cn.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals(CTOR));
        if(block){cn.superName=BASES.get(oldBase);cn.signature=null;}
        boolean changed=block;
        for(MethodNode m:cn.methods){
            boolean oldBuilder=false;
            for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals(BUILDER)&&c.name.equals("build")&&c.desc.equals("(L"+B+";)L"+B+";"))oldBuilder=true;
            if(oldBuilder){
                for(var i:m.instructions.toArray()){
                    if(i instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals(BUILDER)){t.desc=NEW_BUILDER;changed=true;}
                    if(i instanceof MethodInsnNode c&&c.owner.equals(BUILDER)){
                        c.owner=NEW_BUILDER;c.desc=c.desc.replace("L"+BUILDER+";","L"+NEW_BUILDER+";");
                        if(c.name.equals("build"))c.desc="(L"+SPEC+";)L"+B+";";
                    }
                    if(i instanceof MethodInsnNode c&&c.name.equals("<init>")&&c.desc.equals(CTOR)&&oldBlockType(c.owner,supers)){
                        AbstractInsnNode p=prev(c);while(p!=null&&!(p instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals(c.owner)))p=prev(p);
                        if(p==null||next(p)==null||next(p).getOpcode()!=DUP)throw new IllegalStateException("Unsupported old builder allocation "+cn.name);
                        m.instructions.remove(next(p));m.instructions.set(p,new LdcInsnNode(Type.getObjectType(BASES.getOrDefault(c.owner,c.owner))));
                        c.setOpcode(INVOKESTATIC);c.owner=API;c.name="spec";c.desc="(Ljava/lang/Class;Ljava/lang/String;IL"+MAT+";)L"+SPEC+";";c.itf=false;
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
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(MAT)&&f.desc.equals("L"+MAT+";")&&Set.of("water","lava","vegetable","metal").contains(f.name)){
                    f.owner="net/minecraft/core/block/material/Materials";f.name=f.name.toUpperCase(Locale.ROOT);changed=true;
                }
                if(i instanceof MethodInsnNode c&&c.owner.equals(B)&&c.name.equals("setBlockBoundsBasedOnState")&&c.desc.equals("(Lnet/minecraft/core/world/WorldSource;III)V")){
                    c.setOpcode(INVOKESTATIC);c.owner="com/legacybridge/bridge/LegacyEarlyBuilderApi";c.name="refreshStockBounds";c.desc="(L"+B+";Lnet/minecraft/core/world/WorldSource;III)V";c.itf=false;changed=true;
                }
                if(block&&i instanceof MethodInsnNode c){
                    if(c.owner.equals(oldBase)){c.owner=cn.superName;changed=true;}
                    if(c.owner.equals("net/minecraft/core/item/ItemStack")&&c.name.equals("<init>")&&c.desc.equals("(L"+B+";)V")&&prev(c) instanceof VarInsnNode v&&v.var==0&&v.getOpcode()==ALOAD){
                        m.instructions.insertBefore(c,new FieldInsnNode(GETFIELD,"net/minecraft/core/block/BlockLogic","block","L"+B+";"));
                        if(m.name.equals("getBreakResult"))m.instructions.insertBefore(c,new MethodInsnNode(INVOKESTATIC,API,"dropBlock","(L"+B+";)L"+B+";",false));changed=true;
                    }
                }
            }
        }
        if(!changed)return raw;ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(cw);return cw.toByteArray();
    }
}
