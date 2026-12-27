package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;



final class LegacyBeehiveRecipes{
 record Outcome(ItemStack output,float chance){}
 record Hive(String owner,ItemStack station,ItemStack queen,List<Outcome> rows){}
 static Hive data(){
    var owner=BridgeRuntime.ownerOfClass("mod_beekeeping");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"5f6edb0cb7bd89961c93fff79b42023d27dab15239f2692628522985a4943031".equals(hash)||BridgeRuntime.ownerOfClass("TileEntityBeehiveBee")!=owner)return null;
       var mod=Class.forName("mod_beekeeping",true,owner.classLoader);var type=Class.forName("TileEntityBeehiveBee",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("Beehive").get(null),1,0).toCore();
       var queen=raw(mod,"QueenBee");if(station==null||queen==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(queen.getItem())))return null;
       var tile=type.getDeclaredConstructor().newInstance();Method set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),can=type.getDeclaredMethod("canRun");
       can.setAccessible(true);if(Boolean.TRUE.equals(can.invoke(tile)))return null;set.invoke(tile,18,net.minecraft.src.ItemStack.of(queen.copy()));if(!Boolean.TRUE.equals(can.invoke(tile)))return null;
       List<Outcome> rows=List.of(new Outcome(raw(mod,"Waxcomb"),.50f),new Outcome(raw(mod,"Honeycomb"),.40f),new Outcome(raw(mod,"Grubs1"),.05f),new Outcome(raw(mod,"Grubs3"),.05f));
       if(rows.stream().anyMatch(x->x.output==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(x.output.getItem()))))return null;
       return new Hive(owner.id,station,queen,rows);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Beehive unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }
 private static ItemStack raw(Class<?> mod,String name)throws ReflectiveOperationException{return new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField(name).get(null),1,0).toCore();}
}
