package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.ZipFile;




final class LegacyFillerPatterns {
    private LegacyFillerPatterns(){}
    record Pattern(String key,String title,String action,int sourceId,List<ItemStack> grid,List<ItemStack> templates){}
    record Data(ItemStack station,List<Pattern> patterns){}
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static boolean source(java.io.File archive,String path,String expected)throws Exception{
        if(archive==null)return false;
        try(ZipFile zip=new ZipFile(archive)){var entry=zip.getEntry(path);if(entry==null||entry.getSize()<0||entry.getSize()>1_000_000L)return false;
            try(var in=zip.getInputStream(entry)){return expected.equals(hash(in.readNBytes(1_000_001)));}}
    }
    private static Field field(Class<?> owner,String name)throws Exception{var f=owner.getDeclaredField(name);f.setAccessible(true);return f;}
    static Data read(){
        var owner=BridgeRuntime.ownerOfClass("BuildCraftBuilders");
        var apiOwner=BridgeRuntime.ownerOfClass("buildcraft.api.FillerRegistry");
        if(owner==null||!owner.active()||!"buildcraftbuilders".equals(owner.id)||apiOwner==null)return null;
        BridgeRuntime.pushOwner(owner);
        try{
            if(!"8414cc61c1db6cb1c439b0e5a1fef4c07a1de93f012f7b09e370ce7fc993e268".equals(hash(Files.readAllBytes(owner.jar.toPath()))))return null;


            if(!source(apiOwner.jar,"buildcraft/api/FillerRegistry.class","83e18bdf245dce7265a2434794106bf01168f9de7dc9ec0ace54de40d91ef9eb")
              ||!source(apiOwner.jar,"buildcraft/api/FillerRegistry$ShapedPatternRecipe.class","3ed45869a002fce44eff50346cc3cb2ec8b0e98abcbe6dbada75088d5ab61a05"))return null;
            var builder=Class.forName("BuildCraftBuilders",false,owner.classLoader);var block=(net.minecraft.src.Block)builder.getField("fillerBlock").get(null);
            ItemStack station=new net.minecraft.src.ItemStack(block,1,0).toCore();
            if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var registry=Class.forName("buildcraft.api.FillerRegistry",false,owner.classLoader);
            if(!(field(registry,"recipes").get(null) instanceof List<?> source))return null;
            List<Pattern> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(Object recipe:source){
                if(recipe==null||!recipe.getClass().getName().equals("buildcraft.api.FillerRegistry$ShapedPatternRecipe"))continue;
                var type=recipe.getClass();int w=field(type,"recipeWidth").getInt(recipe),h=field(type,"recipeHeight").getInt(recipe);
                if(w!=3||h!=3||!(field(type,"recipeItems").get(recipe) instanceof net.minecraft.src.ItemStack[] cells)||cells.length!=9)continue;
                Object pattern=field(type,"recipeOutput").get(recipe);if(pattern==null)continue;
                String[] info=switch(pattern.getClass().getName()){
                    case "buildcraft.builders.FillerFillAll"->new String[]{"fill","Fill","Fill box"};
                    case "buildcraft.builders.FillerFlattener"->new String[]{"flatten","Flatten","Flatten land"};
                    case "buildcraft.builders.FillerRemover"->new String[]{"clear","Clear","Clear box"};
                    case "buildcraft.builders.FillerFillWalls"->new String[]{"walls","Walls","Six-face shell"};
                    case "buildcraft.builders.FillerFillPyramid"->new String[]{"pyramid","Pyramid","Stepped pyramid"};
                    case "buildcraft.builders.FillerFillStairs"->new String[]{"stairs","Stairs","Staircase"};
                    default->null;
                };
                if(info==null||!seen.add(info[0]))continue;
                List<ItemStack> grid=new ArrayList<>(),templates=new ArrayList<>();boolean valid=true;
                for(var cell:cells){
                    if(cell==null){grid.add(null);continue;}
                    ItemStack actual=cell.toCore();
                    if(actual==null||actual.getItem()==null||actual.stackSize!=1||!(actual.getItem()==net.minecraft.core.block.Blocks.BRICK_CLAY.asItem()||actual.getItem()==net.minecraft.core.block.Blocks.GLASS.asItem())){valid=false;break;}





                    ItemStack display=actual.getMetadata()==-1?new ItemStack(actual.getItem(),1,0):actual.copy();
                    grid.add(display.copy());
                    var existing=templates.stream().filter(x->LegacyMachineRecipes.matches(x,display)).findFirst().orElse(null);
                    if(existing==null)templates.add(display.copy());else existing.stackSize++;
                }
                if(valid&&grid.size()==9){int id=pattern.getClass().getField("id").getInt(pattern);
                    rows.add(new Pattern(info[0],info[1],info[2],id,Collections.unmodifiableList(grid),List.copyOf(templates)));}
            }
            return rows.size()==6?new Data(station,List.copyOf(rows)):null;
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Filler patterns unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
}
