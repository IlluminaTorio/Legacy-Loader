package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;

final class LegacyBeeMachineRecipes {
 record Row(ItemStack input,List<ItemStack> outputs){}
 record Presser(String owner,ItemStack station,List<Row> rows){}



 static void incubator(List<LegacyMachineRecipes.Source> all){
    var owner=BridgeRuntime.ownerOfClass("mod_beekeeping");if(owner==null||!owner.active())return;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"5f6edb0cb7bd89961c93fff79b42023d27dab15239f2692628522985a4943031".equals(hash))return;
       var mod=Class.forName("mod_beekeeping",true,owner.classLoader);var type=Class.forName("TileEntityIncubatorBee",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("Incubator").get(null),1,0).toCore();
       if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return;
       List<?> ids=(List<?>)mod.getField("IncubatorItems").get(null),out=(List<?>)mod.getField("IncubatorResult").get(null);
       if(ids.size()!=out.size())return;
       Method can=type.getMethod("canRun"),execute=type.getMethod("run"),set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);
       Field speed=type.getDeclaredField("speed");speed.setAccessible(true);
       var rows=new ArrayList<LegacyMachineRecipes.Recipe>();Set<String> seen=new HashSet<>();
       var blank=type.getDeclaredConstructor().newInstance();if(speed.getInt(blank)!=3000||Boolean.TRUE.equals(can.invoke(blank)))return;
       for(int n=0;n<ids.size();n++){
          if(!(ids.get(n) instanceof Number id)||!(out.get(n) instanceof net.minecraft.src.ItemStack expected))continue;
          var raw=new net.minecraft.src.ItemStack(id.intValue(),1,0);var input=raw.toCore();if(input==null)continue;
          Object tile=type.getDeclaredConstructor().newInstance();set.invoke(tile,0,raw.copy());if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
          execute.invoke(tile);if(get.invoke(tile,0)!=null||!(get.invoke(tile,1) instanceof net.minecraft.src.ItemStack made)||made.toCore()==null||expected.toCore()==null||made.stackSize!=expected.stackSize||!LegacyMachineRecipes.matches(expected.toCore(),made.toCore()))continue;
          String key=input.getItem().namespaceID.toString()+"/"+input.getMetadata();if(!seen.add(key))continue;
          rows.add(new LegacyMachineRecipes.Recipe(List.of(input),made.toCore(),List.of(),List.of(),"3000 active incubation ticks. Keep the output slot available. The original process increments independently of fuel/burn state.",3000,null,false));
       }
       if(!rows.isEmpty())all.add(new LegacyMachineRecipes.Source(owner.id,"incubator","Bee Incubator",station,3000,rows,true));
       Logger.info("[machine-recipes] Bee Incubator detached validated "+rows.size()+" of "+ids.size()+" rows");
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Bee Incubator unavailable: "+bad);}
    finally{BridgeRuntime.popOwner();}
 }
 static Presser presser(){
    var owner=BridgeRuntime.ownerOfClass("mod_beekeeping");if(owner==null||!owner.active())return null;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"5f6edb0cb7bd89961c93fff79b42023d27dab15239f2692628522985a4943031".equals(hash))return null;
       var mod=Class.forName("mod_beekeeping",true,owner.classLoader);var type=Class.forName("TileEntityCombPresserBee",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("CombPresser").get(null),1,0).toCore();
       if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
       List<?> ids=(List<?>)mod.getField("CombItems").get(null),damages=(List<?>)mod.getField("CombItemsDamage").get(null),out1=(List<?>)mod.getField("CombResult1").get(null),out2=(List<?>)mod.getField("CombResult2").get(null);
       if(ids.size()!=damages.size()||ids.size()!=out1.size()||ids.size()!=out2.size())return null;
       Method can=type.getDeclaredMethod("i",int.class),execute=type.getMethod("g",int.class),set=type.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=type.getMethod("getStackInSlot",int.class);can.setAccessible(true);
       Field meta=type.getDeclaredField("meta");meta.setAccessible(true);
       var rows=new ArrayList<Row>();var blank=type.getDeclaredConstructor().newInstance();if(Boolean.TRUE.equals(can.invoke(blank,0)))return null;
       for(int n=0;n<ids.size();n++){
          if(!(ids.get(n) instanceof Number id)||!(damages.get(n) instanceof Number damage))continue;
          var raw=new net.minecraft.src.ItemStack(id.intValue(),1,damage.intValue());var input=raw.toCore();if(input==null)continue;
          Object tile=type.getDeclaredConstructor().newInstance();set.invoke(tile,0,raw.copy());if(!Boolean.TRUE.equals(can.invoke(tile,0)))continue;
          execute.invoke(tile,meta.getInt(tile));if(get.invoke(tile,0)!=null)continue;
          List<ItemStack> results=new ArrayList<>();boolean exact=true;
          for(int k=1;k<=2;k++){
              Object expected=(k==1?out1:out2).get(n),actual=get.invoke(tile,k);
              if(expected==null){if(actual!=null)exact=false;continue;}
              if(!(expected instanceof net.minecraft.src.ItemStack e)||!(actual instanceof net.minecraft.src.ItemStack a)||e.toCore()==null||a.toCore()==null||e.stackSize!=a.stackSize||!LegacyMachineRecipes.matches(e.toCore(),a.toCore())){exact=false;continue;}
              results.add(a.toCore());
          }
          if(exact&&!results.isEmpty()){
              rows.add(new Row(input,List.copyOf(results)));
          }
       }
       Logger.info("[machine-recipes] Bee Comb Presser detached validated "+rows.size()+" of "+ids.size()+" rows");
       return rows.isEmpty()?null:new Presser(owner.id,station,rows);
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Bee Comb Presser unavailable: "+bad);return null;}
    finally{BridgeRuntime.popOwner();}
 }
}
