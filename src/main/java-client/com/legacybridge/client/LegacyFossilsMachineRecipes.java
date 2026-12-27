package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.client.LegacyMachineRecipes.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Method;
import java.util.*;





final class LegacyFossilsMachineRecipes{
 static void append(List<Source> all){
    var owner=BridgeRuntime.ownerOfClass("mod_Fossil");if(owner==null||!owner.active()||!"fossil".equals(owner.id))return;
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"f0c8410964b8028be1c800fa30f440223f2d8349e12d0b83a73b2151a0465aa6".equals(hash))return;
       Class<?> mod=Class.forName("mod_Fossil",true,owner.classLoader),tile=Class.forName("TileEntityWorktable",true,owner.classLoader);
       var station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)mod.getField("blockworktableIdle").get(null),1,0).toCore();
       var relic=raw(mod,"relic",0);var fuel=relic.toCore();
       if(station==null||fuel==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(fuel.getItem())))return;
       Method can=tile.getDeclaredMethod("canSmelt"),burn=tile.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class),smelt=tile.getDeclaredMethod("smeltItem");
       can.setAccessible(true);burn.setAccessible(true);smelt.setAccessible(true);
       Method set=tile.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),get=tile.getMethod("getStackInSlot",int.class);
       var blank=tile.getDeclaredConstructor().newInstance();if(((Number)burn.invoke(blank,relic)).intValue()!=300||((Number)burn.invoke(blank,new net.minecraft.src.ItemStack(263,1,0))).intValue()!=0||Boolean.TRUE.equals(can.invoke(blank)))return;
       String[] ins={"BrokenSword","Brokenhelmet","GenAxe","GenPickaxe","GenSword","GenHoe","GenShovel"};
       String[] outs={"AncientSword","Ancienthelmet","GenAxe","GenPickaxe","GenSword","GenHoe","GenShovel"};
       List<Recipe> rows=new ArrayList<>();
       for(int i=0;i<ins.length;i++){
          boolean repair=i>=2;
          var in=raw(mod,ins[i],0);var nativeIn=in.toCore();
          if(nativeIn==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(nativeIn.getItem())))continue;
          if(repair){if(nativeIn.getItem().getMaxDamage()<2)continue;in.setItemDamage(1);nativeIn=in.toCore();}
          var expected=raw(mod,outs[i],0).toCore();if(expected==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(expected.getItem())))continue;
          Object machine=tile.getDeclaredConstructor().newInstance();set.invoke(machine,0,in.copy());
          if(!Boolean.TRUE.equals(can.invoke(machine)))continue;
          smelt.invoke(machine);var consumed=get.invoke(machine,0);var result=get.invoke(machine,2);
          if(consumed!=null||!(result instanceof net.minecraft.src.ItemStack made)||made.toCore()==null||!LegacyMachineRecipes.matches(expected,made.toCore())||made.stackSize!=1)continue;
          String note="3000 active restoration ticks. Ancient Relics supply 300 burn ticks each; 10 relics for a fresh uninterrupted batch, unused charge carries across work."
             +(repair?" Restores any wear on the same ancient tool; output is pristine.":" Repairs the broken ancient artifact.");
          rows.add(new Recipe(List.of(nativeIn),expected,List.of(new Fuel(fuel,300)),List.of(),note,3000,null,repair));
       }
       if(rows.size()==7)all.add(new Source(owner.id,"worktable","Archaeology Worktable",station,3000,rows,false));
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Fossils Worktable unavailable: "+bad);}
    finally{BridgeRuntime.popOwner();}
 }
 private static net.minecraft.src.ItemStack raw(Class<?> mod,String name,int damage)throws ReflectiveOperationException{return new net.minecraft.src.ItemStack((net.minecraft.src.Item)mod.getField(name).get(null),1,damage);}
}
