package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;


final class LegacyAlchemyChestRecipes{
 record Spec(String method,boolean inputBlock,String input,int inputCount,int inputMeta,boolean outputBlock,String output,int outputCount,int outputMeta,int level,boolean overlayOnly){}
 record Row(String method,int charge,ItemStack input,ItemStack output,ItemStack gem,String note){}
 record Chest(String owner,ItemStack station,List<Row> rows){}
 private static final Spec[] SPECS={
    new Spec("TransmuteDirt",true,"dirt",32,0,true,"oreRedstone",8,0,0,false),
    new Spec("TransmuteDirt",true,"dirt",16,0,true,"cobblestone",4,0,0,false),
    new Spec("TransmuteDirt",true,"dirt",8,0,true,"cobblestone",2,0,0,false),
    new Spec("TransmuteDirt",true,"dirt",4,0,true,"cobblestone",1,0,0,false),
    new Spec("TransmuteDirt",true,"dirt",2,0,true,"blockClay",1,0,0,false),
    new Spec("TransmuteSandstone",true,"sandStone",32,0,true,"oreRedstone",4,0,1,false),
    new Spec("TransmuteSandstone",true,"sandStone",16,0,true,"oreRedstone",2,0,1,false),
    new Spec("TransmuteSandstone",true,"sandStone",8,0,true,"oreRedstone",1,0,1,false),
    new Spec("TransmuteSandstone",true,"sandStone",4,0,true,"cobblestone",4,0,1,false),
    new Spec("TransmuteSandstone",true,"sandStone",2,0,true,"cobblestone",2,0,1,false),
    new Spec("TransmuteSandstone",true,"sandStone",1,0,true,"cobblestone",1,0,1,false),
    new Spec("TransmuteFlint",false,"flint",32,0,true,"cobblestone",24,0,0,false),
    new Spec("TransmuteFlint",false,"flint",16,0,true,"cobblestone",12,0,0,false),
    new Spec("TransmuteFlint",false,"flint",8,0,true,"cobblestone",6,0,0,false),
    new Spec("TransmuteFlint",false,"flint",4,0,true,"cobblestone",3,0,0,false),
    new Spec("TransmuteFlint",false,"flint",2,0,true,"blockClay",3,0,0,false),
    new Spec("TransmuteFlint",false,"flint",1,0,true,"dirt",3,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",32,0,true,"cobblestone",16,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",16,0,true,"cobblestone",8,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",8,0,true,"cobblestone",4,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",4,0,true,"cobblestone",2,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",2,0,true,"cobblestone",1,0,0,false),
    new Spec("TransmuteGravel",true,"gravel",1,0,true,"blockClay",1,0,0,false),
    new Spec("TransmuteSand",true,"sand",32,0,true,"cobblestone",8,0,0,false),
    new Spec("TransmuteSand",true,"sand",16,0,true,"cobblestone",4,0,0,false),
    new Spec("TransmuteSand",true,"sand",8,0,true,"cobblestone",2,0,0,false),
    new Spec("TransmuteSand",true,"sand",4,0,true,"cobblestone",1,0,0,false),
    new Spec("TransmuteSand",true,"sand",2,0,true,"blockClay",1,0,0,false),
    new Spec("TransmuteSand",true,"sand",1,0,true,"dirt",1,0,0,false),
    new Spec("TransmuteClay",true,"blockClay",32,0,true,"cobblestone",16,0,0,false),
    new Spec("TransmuteClay",true,"blockClay",16,0,true,"cobblestone",8,0,0,false),
    new Spec("TransmuteClay",true,"blockClay",8,0,true,"cobblestone",4,0,0,false),
    new Spec("TransmuteClay",true,"blockClay",4,0,true,"cobblestone",2,0,0,false),
    new Spec("TransmuteClay",true,"blockClay",2,0,true,"cobblestone",1,0,0,false),
    new Spec("TransmuteCobblestone",true,"cobblestone",32,0,true,"oreRedstone",4,0,1,false),
    new Spec("TransmuteCobblestone",true,"cobblestone",16,0,true,"oreRedstone",2,0,1,false),
    new Spec("TransmuteCobblestone",true,"cobblestone",8,0,true,"oreRedstone",1,0,1,false),
    new Spec("TransmuteNetherrack",true,"netherrack",32,0,true,"oreRedstone",4,0,1,false),
    new Spec("TransmuteNetherrack",true,"netherrack",16,0,true,"oreRedstone",2,0,1,false),
    new Spec("TransmuteNetherrack",true,"netherrack",8,0,true,"oreRedstone",1,0,1,false),
    new Spec("TransmuteCoal",false,"coal",32,1,false,"lightStoneDust",8,0,1,false),
    new Spec("TransmuteCoal",false,"coal",16,1,false,"lightStoneDust",4,0,1,false),
    new Spec("TransmuteCoal",false,"coal",8,1,false,"lightStoneDust",2,0,1,false),
    new Spec("TransmuteCoal",false,"coal",4,1,false,"lightStoneDust",1,0,1,false),
    new Spec("TransmuteCoal",false,"coal",32,0,false,"lightStoneDust",8,0,1,false),
    new Spec("TransmuteCoal",false,"coal",16,0,false,"lightStoneDust",4,0,1,false),
    new Spec("TransmuteCoal",false,"coal",8,0,false,"lightStoneDust",2,0,1,false),
    new Spec("TransmuteCoal",false,"coal",4,0,false,"lightStoneDust",1,0,1,false),
    new Spec("TransmuteRedstoneOre",true,"oreRedstone",32,0,true,"oreIron",8,0,1,false),
    new Spec("TransmuteRedstoneOre",true,"oreRedstone",16,0,true,"oreIron",4,0,1,false),
    new Spec("TransmuteRedstoneOre",true,"oreRedstone",8,0,true,"oreIron",2,0,1,false),
    new Spec("TransmuteRedstoneOre",true,"oreRedstone",4,0,true,"oreIron",1,0,1,false),
    new Spec("TransmuteObsidian",true,"obsidian",32,0,true,"oreLapis",4,0,2,false),
    new Spec("TransmuteObsidian",true,"obsidian",16,0,true,"oreLapis",2,0,2,false),
    new Spec("TransmuteObsidian",true,"obsidian",8,0,true,"oreLapis",1,0,2,false),
    new Spec("TransmuteLapis",false,"dyePowder",32,4,true,"oreLapis",4,0,2,false),
    new Spec("TransmuteLapis",false,"dyePowder",16,4,true,"oreLapis",2,0,2,false),
    new Spec("TransmuteLapis",false,"dyePowder",8,4,true,"oreLapis",1,0,2,false),
    new Spec("TransmuteIronOre",true,"oreIron",16,0,true,"oreGold",4,0,2,false),
    new Spec("TransmuteIronOre",true,"oreIron",8,0,true,"oreGold",2,0,2,false),
    new Spec("TransmuteIronOre",true,"oreIron",4,0,true,"oreGold",1,0,2,false),
    new Spec("TransmuteLapisOre",true,"oreLapis",4,0,false,"diamond",1,0,3,false),
    new Spec("TransmuteGoldOre",true,"oreGold",4,0,true,"oreDiamond",1,0,3,false),
    new Spec("TransmuteGlowStone",true,"glowStone",16,0,true,"oreGold",2,0,2,true),
    new Spec("TransmuteGlowStone",true,"glowStone",8,0,true,"oreGold",1,0,2,true),
    new Spec("TransmuteGlowStone",true,"glowStone",4,0,true,"oreIron",2,0,2,true)
 };
 static Chest read(){
    var owner=BridgeRuntime.ownerOfClass("mod_EE");if(owner==null||!owner.active()||!"ee".equals(owner.id))return null;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=sha(owner.jar);if(!"a7dd97b2825851a9a2bce2310de217696d935e07b0b88019a253f705e4a77860".equals(hash))return null;
       var provider=BridgeRuntime.ownerOfClass("TileEntityAlchest");if(provider==null)return null;
       boolean overlay="ic2eqex".equals(provider.id)&&"98bb53f32197c51b21a5eb7aeac138c42be15f98436b930d2f2e8b9f21f81a28".equals(sha(provider.jar)),
         base=provider==owner&&hash.equals(sha(provider.jar));
       if(!overlay&&!base)return null;
       var mod=Class.forName("mod_EE",true,owner.classLoader);var type=Class.forName("TileEntityAlchest",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("alChest").get(null),1,0).toCore();
       var density=(net.minecraft.src.Item)mod.getField("eternalDensity").get(null);
       if(station==null||density==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
       var get=type.getMethod("getStackInSlot",int.class);var set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);var size=type.getMethod("getSizeInventory");
       List<Row> rows=new ArrayList<>();
       for(Spec spec:SPECS){
          if(spec.overlayOnly&&!overlay)continue;
          var in=raw(spec.inputBlock,spec.input,spec.inputCount,spec.inputMeta);var out=raw(spec.outputBlock,spec.output,spec.outputCount,spec.outputMeta);
          var gem=new net.minecraft.src.ItemStack(density,1,spec.level==0?0:46-15*spec.level).toCore();
          if(in==null||out==null||gem==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(gem.getItem())))continue;


          if(!spec.method.equals("TransmuteFlint")){
             Object tile=type.getDeclaredConstructor().newInstance();set.invoke(tile,0,net.minecraft.src.ItemStack.of(in.copy()));type.getMethod(spec.method).invoke(tile);
             int found=0,n=((Number)size.invoke(tile)).intValue();boolean others=false;
             for(int slot=0;slot<n;slot++)if(get.invoke(tile,slot) instanceof net.minecraft.src.ItemStack st){
                var actual=st.toCore();if(actual==null||!LegacyMachineRecipes.matches(out,actual))others=true;else found+=actual.stackSize;
             }
             if(others||found!=out.stackSize)continue;
          }
          String note="Alchemical Chest, Gem of Eternal Density reusable in inventory, minimum charge level "+spec.level+". Each source subdivision is an actual conversion. The chest applies multiple ordered conversions per tick, so outputs may be immediately condensed again when quantity and charge permit; this is not a guaranteed final chain result.";
          if(spec.method.equals("TransmuteFlint"))note+=" Requires at least 96 flint in the local player's inventory; they are checked, not consumed.";
          rows.add(new Row(spec.method,spec.level,in,out,gem,note));
       }
       return rows.isEmpty()?null:new Chest(owner.id,station,rows);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Alchemical Chest unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }
 private static String sha(java.io.File f)throws Exception{return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(f.toPath())));}
 private static ItemStack raw(boolean block,String field,int count,int meta)throws ReflectiveOperationException{
   if(block)return new net.minecraft.src.ItemStack((net.minecraft.src.Block)net.minecraft.src.Block.class.getField(field).get(null),count,meta).toCore();
   return new net.minecraft.src.ItemStack((net.minecraft.src.Item)net.minecraft.src.Item.class.getField(field).get(null),count,meta).toCore();
 }
}
