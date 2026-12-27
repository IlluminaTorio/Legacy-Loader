package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;



final class LegacyFossilRandomRecipes{
 record Outcome(ItemStack input,ItemStack output,float chance,String note){}
 record Fuel(ItemStack item,int burn){}
 record Machine(String owner,String name,ItemStack station,int ticks,List<Fuel> fuels,List<Outcome> rows){}
 static List<Machine> all(){
    var owner=BridgeRuntime.ownerOfClass("mod_Fossil");if(owner==null||!owner.active()||!"fossil".equals(owner.id))return List.of();
    BridgeRuntime.pushOwner(owner);
    try{
       String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
       if(!"f0c8410964b8028be1c800fa30f440223f2d8349e12d0b83a73b2151a0465aa6".equals(hash)||BridgeRuntime.ownerOfClass("TileEntityAnalyzer")!=owner||BridgeRuntime.ownerOfClass("TileEntityCultivate")!=owner||BridgeRuntime.ownerOfClass("BlockCultivate")!=owner)return List.of();
       Class<?> mod=Class.forName("mod_Fossil",true,owner.classLoader),analyzer=Class.forName("TileEntityAnalyzer",true,owner.classLoader),cultivate=Class.forName("TileEntityCultivate",true,owner.classLoader);
       Class<?> rawItem=net.minecraft.src.Item.class,rawBlock=net.minecraft.src.Block.class;
       var as=block(mod,"blockanalyzerIdle",1,0);var cs=block(mod,"blockcultivateIdle",1,0);var fossil=item(mod,"biofossil",1,0);var relic=item(mod,"relic",1,0);
       if(as==null||cs==null||fossil==null||relic==null||!owner.id.equals(LegacyContentRegistry.ownerOfItem(as.getItem()))||!owner.id.equals(LegacyContentRegistry.ownerOfItem(cs.getItem())))return List.of();
       Method setA=analyzer.getMethod("setInventorySlotContents",int.class,net.minecraft.src.ItemStack.class),canA=analyzer.getDeclaredMethod("canSmelt");canA.setAccessible(true);
       for(ItemStack input:List.of(fossil,relic)){var tile=analyzer.getDeclaredConstructor().newInstance();setA.invoke(tile,0,net.minecraft.src.ItemStack.of(input.copy()));if(!Boolean.TRUE.equals(canA.invoke(tile)))return List.of();}
       var note="200 active analyzer ticks, no fuel. Exactly one mutually exclusive random result per input with an empty output slot.";
       List<Outcome> ar=new ArrayList<>();

       ar.add(new Outcome(fossil,item(rawItem,"dyePowder",3,15),.61f,note));
       ar.add(new Outcome(fossil,item(mod,"FernSeed",3,0),.20f,note));
       Class<?> dino=Class.forName("EnumDinoType",true,owner.classLoader);var constants=dino.getEnumConstants();if(constants==null||constants.length!=7)return List.of();
       for(int i=0;i<constants.length;i++)ar.add(new Outcome(fossil,item(mod,"DNA",1,i),.19f/7f,note+" 19% total chance for DNA, uniformly distributed among seven species."));
       ar.add(new Outcome(relic,block(rawBlock,"gravel",6,0),.41f,note));
       ar.add(new Outcome(relic,item(mod,"stoneboard",1,0),.30f,note));
       ar.add(new Outcome(relic,item(rawItem,"flint",2,0),.20f,note));
       ar.add(new Outcome(relic,item(mod,"BrokenSword",1,0),.09f,note));
       Method burn=cultivate.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class),check=cultivate.getDeclaredMethod("CheckSmelt",net.minecraft.src.ItemStack.class);
       burn.setAccessible(true);check.setAccessible(true);Object tile=cultivate.getDeclaredConstructor().newInstance();List<Fuel> fuels=new ArrayList<>();
       List<ItemStack> options=new ArrayList<>(List.of(fossil,item(rawItem,"porkRaw",1,0),item(rawItem,"fishRaw",1,0),item(rawItem,"egg",1,0),item(rawItem,"slimeBall",1,0),item(rawItem,"bucketMilk",1,0)));
       for(int i=0;i<constants.length;i++)options.add(item(mod,"Ancientegg",1,i));
       for(ItemStack st:options){
          int ticks=((Number)burn.invoke(tile,net.minecraft.src.ItemStack.of(st.copy()))).intValue();if(ticks<=0)return List.of();fuels.add(new Fuel(st,ticks));
       }
       String cnote="6000 uninterrupted active ticks. At 3000 ticks a 21% failure chance destroys the cultivator, replaces it with flowing water and spawns a creature. 79% success on an uninterrupted cycle. Variable fuel, existing charge can be reused; fuel values are burn ticks per item.";
       List<Outcome> cr=new ArrayList<>();
       for(int i=0;i<constants.length;i++){
          var input=item(mod,"DNA",1,i);var expected=item(mod,"Ancientegg",1,i);var made=(net.minecraft.src.ItemStack)check.invoke(tile,net.minecraft.src.ItemStack.of(input.copy()));
          if(made==null||made.toCore()==null||!LegacyMachineRecipes.matches(expected,made.toCore())||made.stackSize!=1)return List.of();
          cr.add(new Outcome(input,expected,.79f,cnote));
       }
       if(ar.stream().anyMatch(x->x.input==null||x.output==null)||cr.size()!=7||ar.size()!=13)return List.of();
       return List.of(new Machine(owner.id,"analyzer",as,200,List.of(),ar),new Machine(owner.id,"cultivate",cs,6000,fuels,cr));
    }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Fossils random tables unavailable: "+bad);return List.of();}
    finally{BridgeRuntime.popOwner();}
 }
 static ItemStack item(Class<?> type,String field,int count,int meta)throws ReflectiveOperationException{return new net.minecraft.src.ItemStack((net.minecraft.src.Item)type.getField(field).get(null),count,meta).toCore();}
 static ItemStack block(Class<?> type,String field,int count,int meta)throws ReflectiveOperationException{return new net.minecraft.src.ItemStack((net.minecraft.src.Block)type.getField(field).get(null),count,meta).toCore();}
}
