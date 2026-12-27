package com.legacybridge.client;
import com.legacybridge.*;
import com.legacybridge.client.LegacyMachineRecipes.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;




final class LegacyBtwMachineRecipes{
 static void millstone(List<Source> all){
    var owner=BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");
    var provider=BridgeRuntime.ownerOfClass("FCTileEntityMillStone");
    if(owner==null||!owner.active()||provider==null||!provider.active())return;
    BridgeRuntime.pushOwner(owner);
    try{
       String base=sha(owner.jar),source=sha(provider.jar);
       if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(base))return;
       boolean peaceful="b6c3f5e68067be86f011f1180459be55033cf3d60992bb2c632577df4fe44041".equals(source);
       if(!peaceful&&!base.equals(source))return;
       var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);var type=Class.forName("FCTileEntityMillStone",true,owner.classLoader);
       ItemStack station=raw(mod,"fcMillStone",1,0).toCore();
       if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return;
       Method find=type.getMethod("GetUnmilledItemInventoryIndex"),set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class);
       var blank=type.getDeclaredConstructor().newInstance();if(((Number)find.invoke(blank)).intValue()!=-1)return;


       Class<?> item=net.minecraft.src.Item.class,block=net.minecraft.src.Block.class;
       Class<?>[] inputTypes={item,item,mod,item,mod,block,item,item,block,block,item};
       String[] inputNames={"wheat","leather","fcHemp","reed","fcCompanionCube","netherrack","bone","coal","plantRed","plantYellow","porkRaw"};
       Class<?>[] outputTypes={mod,mod,mod,item,mod,mod,item,mod,item,item,item};
       String[] outputNames={"fcFlour","fcScouredLeather","fcHempFibers","sugar","fcWolfRaw","fcGroundNetherrack","dyePowder","fcCoalDust","dyePowder","dyePowder","dyePowder"};
       int[] count={1,1,4,1,1,1,3,1,2,2,5},meta={0,0,0,0,0,0,15,0,1,11,15};
       var rows=new ArrayList<Recipe>();
       for(int n=0;n<inputNames.length-(peaceful?0:1);n++)try{
           List<ItemStack> alternatives=new ArrayList<>();
           for(int wear=0;wear<("coal".equals(inputNames[n])?2:1);wear++){
              var in=raw(inputTypes[n],inputNames[n],1,wear);var display=in.toCore();if(display==null)continue;
              Object tile=type.getDeclaredConstructor().newInstance();
              if(n==4){



                  var contents=type.getDeclaredField("millStoneContents");contents.setAccessible(true);
                  ((net.minecraft.src.ItemStack[])contents.get(tile))[0]=in.copy();
              }else set.invoke(tile,0,in.copy());
              if(((Number)find.invoke(tile)).intValue()==0)alternatives.add(display);
           }
           var output=raw(outputTypes[n],outputNames[n],count[n],meta[n]).toCore();if(output==null||alternatives.isEmpty())continue;
           var note="200 mechanically powered grind ticks. Output is ejected into the world; provide room for drops or a hopper."
               +(n==4?" Companion Cube processing can also eject random side products during grinding; the displayed raw wolfchop is the guaranteed final result.":"");
           rows.add(new Recipe(List.copyOf(alternatives),output,List.of(),List.of(),note,200,null,false));
       }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Millstone source "+inputNames[n]+" skipped: "+(bad.getCause()!=null?bad.getCause():bad));}
       if(!rows.isEmpty())all.add(new Source(owner.id,"millstone","Millstone",station,200,List.copyOf(rows),false));
       Logger.info("[machine-recipes] BTW source Millstone "+rows.size()+" rows, effective archive "+provider.jarName);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] BTW Millstone unavailable: "+(bad.getCause()!=null?bad.getCause():bad));}
    finally{BridgeRuntime.popOwner();}
 }




 static void crucible(List<Source> all){
    var owner=BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");if(owner==null||!owner.active())return;
    BridgeRuntime.pushOwner(owner);
    try{
       if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(sha(owner.jar)))return;
       var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);var type=Class.forName("FCTileEntityCrucible",true,owner.classLoader);
       var station=raw(mod,"fcCrucible",1,0).toCore();if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return;
       Method melt=type.getDeclaredMethod("GetMeltingResult",net.minecraft.src.Item.class),has=type.getMethod("DoesCrucibleContainUncookedItems"),forgeReady=type.getMethod("DoesCrucibleContainIngrediantsToForgeSteel");
       melt.setAccessible(true);
       Field contents=type.getDeclaredField("crucibleContents");contents.setAccessible(true);
       Object blank=type.getDeclaredConstructor().newInstance();if(Boolean.TRUE.equals(has.invoke(blank)))return;
       Class<?> item=net.minecraft.src.Item.class,block=net.minecraft.src.Block.class;
       Map<Class<?>,String[]> sourced=new LinkedHashMap<>();
       sourced.put(item,new String[]{"bucketEmpty","bucketLava","bucketWater","bucketMilk","pickaxeSteel","axeSteel","swordSteel","hoeSteel","shovelSteel","helmetSteel","plateSteel","legsSteel","bootsSteel","compass","flintAndSteel","doorSteel","mapItem","shears","minecartEmpty","minecartCrate","minecartPowered","pickaxeGold","axeGold","swordGold","hoeGold","shovelGold","helmetGold","plateGold","legsGold","bootsGold","pocketSundial"});
       sourced.put(block,new String[]{"railDetector","blockSteel","railPowered","blockGold"});
       sourced.put(mod,new String[]{"fcBucketCement","fcDetectorRailWood","fcDetectorRailObsidian","fcRefinedPickAxe","fcRefinedAxe","fcRefinedSword","fcRefinedHoe","fcRefinedShovel","fcAnvil","fcArmorPlate","fcPlateHelm","fcPlateBreastPlate","fcPlateLeggings","fcPlateBoots"});
       var extra=BridgeRuntime.ownerOfClass("mod_R2BTWExtras");
       if(extra!=null&&extra.active())sourced.put(Class.forName("mod_R2BTWExtras",true,extra.classLoader),new String[]{"r2RefinedAxe","r2RefinedMattock"});
       List<Recipe> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
       String note="1950 stoked-heat progress units. Central stoked fire is required (5 units/tick, 390 ticks); each of eight surrounding stoked fires adds one per tick (all nine = 150 ticks). Ordinary furnace recipes are not executed by this Mango Crucible source.";
       for(var entry:sourced.entrySet())for(String field:entry.getValue())try{
          var original=raw(entry.getKey(),field,1,0);var input=original.toCore();if(input==null)continue;
          if(input.getItem().isDamagable()){original.setItemDamage(1);input=original.toCore();}
          if(input==null||original.getItem()==null)continue;
          Object tile=type.getDeclaredConstructor().newInstance();
          var expected=melt.invoke(tile,original.getItem());
          if(!(expected instanceof net.minecraft.src.ItemStack out)||out.toCore()==null)continue;




          ((net.minecraft.src.ItemStack[])contents.get(tile))[0]=original.copy();
          if(!Boolean.TRUE.equals(has.invoke(tile)))continue;
          String signature=input.getItem().namespaceID.toString()+"/"+input.getMetadata()+"/"+input.getData();
          if(!seen.add(signature))continue;
          rows.add(new Recipe(List.of(input),out.toCore(),List.of(),List.of(),note,150,null,false));
       }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Crucible source "+field+" skipped: "+(bad.getCause()!=null?bad.getCause():bad));}


       var dust=raw(mod,"fcCoalDust",1,0);var hellfire=raw(mod,"fcConcentratedHellfire",1,0);var iron=raw(item,"ingotIron",3,0);
       var steel=raw(mod,"fcSteel",4,0).toCore();
       Object forge=type.getDeclaredConstructor().newInstance();
       var slots=(net.minecraft.src.ItemStack[])contents.get(forge);slots[0]=dust.copy();slots[1]=hellfire.copy();slots[2]=iron.copy();
       if(Boolean.TRUE.equals(has.invoke(forge))&&Boolean.TRUE.equals(forgeReady.invoke(forge))){
          rows.add(new Recipe(List.of(dust.toCore()),steel,List.of(),List.of(List.of(hellfire.toCore()),List.of(iron.toCore())),note+" Steel forging takes all three ingredient stacks together.",150,null,false));
       }
       if(!rows.isEmpty())all.add(new Source(owner.id,"crucible","Crucible",station,150,rows,false));
       Logger.info("[machine-recipes] BTW Crucible source-validated "+rows.size()+" melting/steel rows");
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] BTW Crucible unavailable: "+(bad.getCause()!=null?bad.getCause():bad));}
    finally{BridgeRuntime.popOwner();}
 }
 record SawRow(List<ItemStack> inputs,List<ItemStack> outputs,String note){}
 record Saw(String owner,ItemStack station,List<SawRow> rows){}



 static Saw saw(){
    var owner=BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(sha(owner.jar)))return null;
       var provider=BridgeRuntime.ownerOfClass("FCBlockSaw");if(provider!=owner)return null;
       var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);var station=raw(mod,"fcSaw",1,0).toCore();
       if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
       String note="Place the input block against the mechanically powered Saw. The original processes a cut when its 10-tick update runs; outputs are dropped into the world.";
       Class<?> b=net.minecraft.src.Block.class;
       var logs=new ArrayList<ItemStack>();for(int metadata=0;metadata<3;metadata++){var in=raw(b,"wood",1,metadata).toCore();if(in!=null&&logs.stream().noneMatch(st->LegacyMachineRecipes.matches(st,in)))logs.add(in);}
       var planks=raw(b,"planks",4,0).toCore();
       var slab=raw(mod,"fcOmniSlab",1,1).toCore();var mould=raw(mod,"fcMoulding",1,0).toCore();
       List<SawRow> rows=new ArrayList<>();
       rows.add(new SawRow(logs,List.of(planks),note));
       rows.add(new SawRow(List.of(raw(b,"planks",1,0).toCore()),List.of(raw(mod,"fcOmniSlab",2,1).toCore()),note));
       rows.add(new SawRow(List.of(raw(b,"stairCompactPlanks",1,0).toCore()),List.of(slab,raw(mod,"fcMoulding",1,1).toCore()),note));
       rows.add(new SawRow(List.of(slab.copy()),List.of(raw(mod,"fcMoulding",2,0).toCore()),note+" Only the wood slab (not stone) is accepted."));
       rows.add(new SawRow(List.of(mould),List.of(raw(mod,"fcCorner",2,0).toCore()),note));
       rows.add(new SawRow(List.of(raw(mod,"fcCorner",1,0).toCore()),List.of(raw(mod,"fcGear",2,0).toCore()),note));
       rows.add(new SawRow(List.of(raw(mod,"fcCompanionCube",1,0).toCore()),List.of(raw(mod,"fcCompanionCube",2,1).toCore()),note+" Vertical cut: two half cubes drop. A horizontal cut instead drops one half and leaves the other half block in place."));
       return new Saw(owner.id,station,rows);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] BTW Saw unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }


 static Saw turntable(){
    var owner=BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(sha(owner.jar)))return null;
       var provider=BridgeRuntime.ownerOfClass("FCTileEntityTurntable");if(provider!=owner)return null;
       var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);var station=raw(mod,"fcTurntable",1,0).toCore();
       if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
       var note="Place the clay or unfired pottery block directly on a mechanically powered Turntable. Each shaping stage takes 8 rotations; speed depends on the Turntable setting. The pottery is transformed in place; any clay balls shown are ejected.";
       var p0=raw(mod,"fcUnfiredPottery",1,0).toCore();var p1=raw(mod,"fcUnfiredPottery",1,1).toCore();var p2=raw(mod,"fcUnfiredPottery",1,2).toCore();
       var clay=raw(net.minecraft.src.Item.class,"clay",1,0).toCore();
       return new Saw(owner.id,station,List.of(
           new SawRow(List.of(raw(net.minecraft.src.Block.class,"blockClay",1,0).toCore()),List.of(p0,clay),note),
           new SawRow(List.of(p0.copy()),List.of(p1),note),
           new SawRow(List.of(p1.copy()),List.of(p2,clay.copy()),note),
           new SawRow(List.of(p2.copy()),List.of(raw(net.minecraft.src.Item.class,"clay",2,0).toCore()),note+" Over-rotation destroys the final unfired pot, leaving two clay balls.")
       ));
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] BTW Turntable unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }



 static Saw kiln(){
    var owner=BridgeRuntime.ownerOfClass("mod_FCBetterThanWolves");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       if(!"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(sha(owner.jar)))return null;
       if(BridgeRuntime.ownerOfClass("FCTileEntityUnfiredPottery")!=owner||BridgeRuntime.ownerOfClass("FCBlockUnfiredPottery")!=owner)return null;
       var mod=Class.forName("mod_FCBetterThanWolves",true,owner.classLoader);var bricks=raw(net.minecraft.src.Block.class,"brick",1,0).toCore();
       String note="Construct a fired kiln: brick directly beneath the unfired pottery with at least four of the other five adjacent faces enclosed by brick. Stoked fire must be two blocks beneath the pottery. Requires 130 heat units, sampled once every 20 ticks; central fire supplies 5 units (520 ticks), surrounding fires add one each (all nine = 200 ticks). Finished pottery is ejected into the world.";
       List<SawRow> rows=new ArrayList<>();
       String[] outputs={"fcCrucible","fcPlanter","fcVase"};
       for(int stage=0;stage<3;stage++)rows.add(new SawRow(List.of(raw(mod,"fcUnfiredPottery",1,stage).toCore()),List.of(raw(mod,outputs[stage],1,0).toCore()),note));
       return new Saw(owner.id,bricks,rows);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] BTW kiln unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }
 private static String sha(java.io.File f)throws Exception{return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(f.toPath())));}
 private static net.minecraft.src.ItemStack raw(Class<?> type,String field,int count,int meta)throws ReflectiveOperationException{
    Object value=type.getField(field).get(null);
    if(value instanceof net.minecraft.src.Block block)return new net.minecraft.src.ItemStack(block,count,meta);
    if(value instanceof net.minecraft.src.Item item)return new net.minecraft.src.ItemStack(item,count,meta);
    throw new IllegalArgumentException("source item "+field);
 }
}
