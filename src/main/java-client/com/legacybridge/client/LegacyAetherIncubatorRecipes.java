package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;




final class LegacyAetherIncubatorRecipes {
 record Hatch(ItemStack egg,String name,int jumps){}
 record Incubator(String owner,ItemStack station,ItemStack fuel,List<Hatch> rows){}
 static Incubator rows(){
    var owner=BridgeRuntime.ownerOfClass("mod_Aether");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9".equals(hash)||BridgeRuntime.ownerOfClass("TileEntityIncubator")!=owner||BridgeRuntime.ownerOfClass("MoaColour")!=owner)return null;
       var blocks=Class.forName("AetherBlocks",true,owner.classLoader);var items=Class.forName("AetherItems",true,owner.classLoader);var colour=Class.forName("MoaColour",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)blocks.getField("Incubator").get(null),1,0).toCore();
       var fuel=new net.minecraft.src.ItemStack((net.minecraft.src.Block)blocks.getField("AmbrosiumTorch").get(null),6,0).toCore();
       var egg=(net.minecraft.src.Item)items.getField("MoaEgg").get(null);
       if(station==null||fuel==null||egg==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(fuel.getItem())))return null;
       Field list=colour.getDeclaredField("colours"),id=colour.getDeclaredField("ID"),name=colour.getDeclaredField("name"),jumps=colour.getDeclaredField("jumps");for(Field f:List.of(list,id,name,jumps))f.setAccessible(true);
       Method get=colour.getMethod("getColour",int.class);List<Hatch> rows=new ArrayList<>();
       for(Object variant:(List<?>)list.get(null)){
           int meta=id.getInt(variant);if(get.invoke(null,meta)!=variant)continue;
           var input=new net.minecraft.src.ItemStack(egg,1,meta).toCore();if(input==null||input.getMetadata()!=meta||!owner.id.equals(LegacyContentRegistry.ownerOfItem(input.getItem())))continue;
           rows.add(new Hatch(input,(String)name.get(variant),jumps.getInt(variant)));
       }
       return rows.size()==3?new Incubator(owner.id,station,fuel,rows):null;
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Aether Incubator unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }
}
