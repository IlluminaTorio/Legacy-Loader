package com.legacybridge;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Set;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.tool.ItemToolPickaxe;

                                                                            
                                                                               
                                                                               
public final class LegacyScotToolsCompat {
    private static final String ORIGINAL="18c215c710fe281553725fb198ea44c44a75f6ebf32da7f3fb82b0241a5d449f";
    private static final Set<Integer> SOURCE_SPECIAL=Set.of(49,56,57,14,41,15,42,21,22,73,74);
    private static final Set<Integer> SOURCE_EFFECTIVE=Set.of(4,43,44,1,24,48,15,42,16,41,14,56,57,79,87,21,22);
    private static LegacyModContainer cached;
    private static Method declared, level;
    private LegacyScotToolsCompat(){}
    private static synchronized boolean originalApi() {
        if(cached!=null&&LegacyModManager.loaded().contains(cached))return declared!=null&&level!=null;
        if(LegacyModManager.loaded().stream().noneMatch(m->"scottoolsv10".equals(m.id)))return false;
        var c=BridgeRuntime.ownerOfClass("CanHarvest");
        if(c==null || !"scottoolsv10".equals(c.id))return false;
        if(c==cached)return declared!=null&&level!=null;
        cached=c;declared=null;level=null;
        try {
            if(Files.isSymbolicLink(c.jar.toPath())||Files.size(c.jar.toPath())!=17526||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return false;
            Class<?> type=Class.forName("CanHarvest",false,c.classLoader);
            if(type.getClassLoader()!=c.classLoader)return false;
            declared=type.getMethod("isDeclared",net.minecraft.src.Block.class);
            level=type.getMethod("getBlockLevel",net.minecraft.src.Block.class);
            return true;
        } catch(Throwable ignored){declared=null;level=null;return false;}
    }
    private static boolean stock(ItemToolPickaxe tool){return tool==Items.TOOL_PICKAXE_WOOD||tool==Items.TOOL_PICKAXE_STONE||tool==Items.TOOL_PICKAXE_IRON||tool==Items.TOOL_PICKAXE_GOLD||tool==Items.TOOL_PICKAXE_DIAMOND;}
    private static Integer declaredLevel(ItemToolPickaxe tool,Block<?> block){
        if(!stock(tool)||block==null||!originalApi())return null;
        int id=LegacyIdMap.legacyBlockId(block);
        if(SOURCE_SPECIAL.contains(id))return null;
        try{var shim=net.minecraft.src.Block.shimOf(block);if(shim==null||!Boolean.TRUE.equals(declared.invoke(null,shim)))return null;int required=((Number)level.invoke(null,shim)).intValue();return required>=0&&required<=5?required:null;}catch(Throwable ignored){return null;}
    }
    public static Boolean harvestDeclared(ItemToolPickaxe tool, Block<?> block){Integer required=declaredLevel(tool,block);return required==null?null:tool.getMaterial().getMiningLevel()>=required;}
    public static Float speedDeclared(ItemToolPickaxe tool,Block<?> block){Integer required=declaredLevel(tool,block);if(required==null)return null;if(tool.getMaterial().getMiningLevel()<required)return 1f;try{var shim=net.minecraft.src.Block.shimOf(block);int id=LegacyIdMap.legacyBlockId(block);boolean effective=SOURCE_EFFECTIVE.contains(id)||shim.blockMaterial==net.minecraft.src.Material.rock||shim.blockMaterial==net.minecraft.src.Material.iron;return effective?tool.getMaterial().getEfficiency(false):1f;}catch(Throwable ignored){return null;}}
}
