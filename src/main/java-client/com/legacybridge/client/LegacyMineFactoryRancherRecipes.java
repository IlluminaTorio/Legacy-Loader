package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;



final class LegacyMineFactoryRancherRecipes{
 record Output(ItemStack stack,float chance){}
 record Row(String id,String label,List<ItemStack> inputs,List<Output> outputs,String note){}
 record Rancher(String owner,ItemStack station,List<Row> rows){}
 static Rancher data(){
   var owner=BridgeRuntime.ownerOfClass("mod_MineFactory");if(owner==null||!owner.active()||!"minefactory".equals(owner.id))return null;
   BridgeRuntime.pushOwner(owner);
   try{
      String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
      if(!"94b9307df00a1e1fd2cae8813d8febf7691bc1d995b4a0d5ebfcdd4484cbf773".equals(hash))return null;
      String pre="fizz.minefactoryreloaded.";var core=Class.forName(pre+"register.MineFactoryReloadedCore",true,owner.classLoader);var kind=Class.forName(pre+"register.MineFactoryReloadedCore$Machine",true,owner.classLoader);
      int meta=((Number)kind.getMethod("value").invoke(kind.getField("Rancher").get(null))).intValue();
      ItemStack station=new net.minecraft.src.ItemStack((net.minecraft.src.Block)core.getField("machineBlock").get(null),1,meta).toCore();
      if(station==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
      var rancher=Class.forName(pre+"tileentities.TileEntityRancher",true,owner.classLoader);var registry=rancher.getDeclaredField("ranchables");registry.setAccessible(true);
      var map=(Map<?,?>)registry.get(null);
      var utils=Class.forName(pre+"core.Utils",true,owner.classLoader);var bool=utils.getMethod("getBool",forge.Property.class);
      boolean food=Boolean.TRUE.equals(bool.invoke(null,core.getField("foodactive").get(null))),injury=Boolean.TRUE.equals(bool.invoke(null,core.getField("rancherInjuresAnimals").get(null)));
      List<Row> rows=new ArrayList<>();String common="Powered Rancher works on a nearby live creature of this exact registered type. Creature is not consumed as an item. Independently rolled item drops may occur together; no guaranteed drop except where stated. ";
      Set<String> seen=new HashSet<>();
      for(var entry:map.entrySet()){
         if(!(entry.getKey() instanceof Class<?> mob))continue;
         String name=mob.getSimpleName().replaceFirst("^Mob",""),id=name.toLowerCase(Locale.ROOT);Object handler=entry.getValue();String cls=handler.getClass().getName();
         if(cls.equals(pre+"register.FactoryRanchableStandard")&&Set.of("Pig","Sheep","Slime","Squid","Skeleton").contains(name)){
            Field drop=handler.getClass().getDeclaredField("dropStack"),chance=handler.getClass().getDeclaredField("dropChance"),damage=handler.getClass().getDeclaredField("damageChance"),amount=handler.getClass().getDeclaredField("entityDamage");
            for(Field f:List.of(drop,chance,damage,amount))f.setAccessible(true);
            var result=((net.minecraft.src.ItemStack)drop.get(handler)).toCore();int dc=chance.getInt(handler),hc=damage.getInt(handler),hp=amount.getInt(handler);
            if(result==null||dc<0||dc>100||hc<0||hc>100||hp<0)continue;
            rows.add(new Row(id,name,List.of(),List.of(new Output(result,dc/100f)),common+damageNote(injury,hc,hp)));seen.add(name);
         }else if(name.equals("Cow")&&cls.equals(pre+"register.FactoryRanchableCow")){
            List<Output> base=new ArrayList<>();base.add(new Output(item(net.minecraft.src.Item.leather),.4f));
            var beef=core.getField("beeffoodraw").get(null);if(food&&beef instanceof net.minecraft.src.Item b)base.add(new Output(item(b),.4f));
            var cowNote=common+damageNote(injury,10,2);
            rows.add(new Row("cow/no_bucket","Cow",List.of(),List.copyOf(base),cowNote+" No empty bucket supplied."));
            List<Output> with=new ArrayList<>(base);with.add(new Output(item(net.minecraft.src.Item.bucketMilk),.3f));
            rows.add(new Row("cow/bucket","Cow (empty bucket)",List.of(item(net.minecraft.src.Item.bucketEmpty)),List.copyOf(with),cowNote+" Empty bucket is consumed only if the independent 30% milk roll succeeds; otherwise it remains in the machine. Source handles the matching bucket slot."));
            seen.add(name);
         }else if(name.equals("Chicken")&&cls.equals(pre+"register.FactoryRanchableChicken")){
            List<Output> drops=new ArrayList<>(List.of(new Output(item(net.minecraft.src.Item.feather),.4f),new Output(item(net.minecraft.src.Item.egg),.3f)));

            Object raw=core.getField("chickenfoodraw").get(null);
            if(raw instanceof net.minecraft.src.Item item){var st=item(item);if(st!=null)drops.add(new Output(st,1f));}
            rows.add(new Row(id,name,List.of(),List.copyOf(drops),common+damageNote(injury,6,1)+" In this exact source, registered raw chicken is emitted on every attempt (the optional-food branch joins before the add)."));
            seen.add(name);
         }
      }
      if(seen.size()!=7||rows.size()!=8||rows.stream().flatMap(r->r.outputs.stream()).anyMatch(x->x.stack==null))return null;
      rows.sort(Comparator.comparing(Row::id));return new Rancher(owner.id,station,rows);
   }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] MineFactory Rancher unavailable: "+bad);return null;}
   finally{BridgeRuntime.popOwner();}
 }
 private static String damageNote(boolean enabled,int probability,int amount){return enabled?"Rancher injury enabled: independent "+probability+"% chance of "+amount+" damage to the creature per attempt. ":"Rancher injury disabled by current configuration. ";}
 private static ItemStack item(net.minecraft.src.Item item){return new net.minecraft.src.ItemStack(item,1,0).toCore();}
}
