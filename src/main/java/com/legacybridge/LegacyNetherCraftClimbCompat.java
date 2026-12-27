package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;




public final class LegacyNetherCraftClimbCompat {
    private static final String[][] SOURCES={
        {"3cebea8ff931798ad7f95b0366ec4df7d49826a12fdbfab4dfe17650f5e4f8a3","d7e70109ad549ab8c26fd8cb180b90dc4c06de279c1e04fdb042e7d5086fb9cc","0925e394da5caca8c785dbcbe9164a4f6450a30908044253303fc9b995b369fe"},
        {"4bdea31f2de2ccf623cf81e8af535579f2aff1a7ad6b74d60921830bcaa85871","06111e364bd507c981f331734ec41670b1ef69eb65230294e08045912cb7c5be","a132056c750e257c6b74b8dac88d8015ef1e8c18db80e658e6c5eff66c19ece2"}
    };
    private LegacyNetherCraftClimbCompat(){}
    private static final ClassValue<Block<?>> OWNED=new ClassValue<>(){
        @Override protected Block<?> computeValue(Class<?> type){
            if(!"BlockGloLadder".equals(type.getName()))return null;
            var owner=BridgeRuntime.ownerOfClass(type.getName());
            if(owner==null||!owner.active()||!"nether".equals(owner.id)||owner.classLoader!=type.getClassLoader()||!owner.entryClasses.contains("mod_Nether"))return null;
            try(ZipFile zip=new ZipFile(owner.jar)){
                String root=owner.classRoot==null?"":owner.classRoot;
                String ladder=hash(zip,root+"BlockGloLadder.class"),mod=hash(zip,root+"mod_Nether.class"),base=hash(zip,root+"ls.class");
                boolean exact=false;for(var source:SOURCES)if(source[0].equals(ladder)&&source[1].equals(mod)&&source[2].equals(base)){exact=true;break;}
                if(!exact)return null;
                Object registered=Class.forName("mod_Nether",false,owner.classLoader).getField("gloladder").get(null);
                for(var p:LegacyContentRegistry.blocks())if(p.registered&&"nether".equals(p.modId)&&p.shimBlock==registered&&registered!=null&&registered.getClass()==type&&p.btaBlock instanceof Block<?> b){
                    Logger.info("[NetherCraft] exact original glowood ladder climb predicate restored");return b;
                }
            }catch(Exception|LinkageError unavailable){return null;}
            return null;
        }
    };
    private static String hash(ZipFile zip,String path)throws Exception{
        var entry=zip.getEntry(path);if(entry==null)return "";
        try(var in=zip.getInputStream(entry)){return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()));}
    }
    public static boolean canClimb(BlockLogic logic,World world,TilePosc pos){
        if(logic==null||world==null||pos==null)return false;
        Object shim=logic instanceof net.minecraft.src.BlockLogicLegacy wrapped?wrapped.legacyBlock:logic;
        if(shim==null||!"BlockGloLadder".equals(shim.getClass().getName()))return false;
        Block<?> placed=world.getBlockType(pos);
        return placed!=null&&placed.id()==logic.id()&&placed==OWNED.get(shim.getClass());
    }
}
