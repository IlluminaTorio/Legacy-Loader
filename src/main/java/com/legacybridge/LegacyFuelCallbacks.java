package com.legacybridge;

public final class LegacyFuelCallbacks {
 public static int burnTimeNative(net.minecraft.core.item.ItemStack stack){
  if(stack==null||stack.getItem()==null)return 0;int forge=FutureForgeFuel.nativeBurn(stack);if(forge>0)return forge;var item=stack.getItem();
  String ns=null;int id=-1;
  for(var p:LegacyContentRegistry.items())if(p.registered&&p.btaItem==item){ns=p.modId;id=p.legacyId;break;}
  if(ns==null)for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b&&b.asItem()==item){ns=p.modId;id=p.legacyId;break;}
  if(ns==null){id=VanillaItems.legacyIdOf(item);if(id<0&&item instanceof net.minecraft.core.item.block.ItemBlock<?> b)id=VanillaBlocks.legacyIdOf(b.getBlock());if(id<0)return 0;return burnTime(id,stack.getMetadata());}
  int out=0;for(var c:LegacyModManager.loaded())if(ns.equals(c.id)){
   BridgeRuntime.pushOwner(c);try{for(var m:c.baseMods)try{Object v=call(m,id,stack.getMetadata());if(v instanceof Number n)out=Math.max(out,n.intValue());}catch(NoSuchMethodException ignored){}catch(Throwable e){Logger.warn("[fuel] source callback "+m.getClass().getName()+": "+e);}}finally{BridgeRuntime.popOwner();}
  }return out;
 }
 private static Object call(Object mod,int id,int damage) throws ReflectiveOperationException {
  for(String name:new String[]{"addFuel","AddFuel"}) {
   try{return mod.getClass().getMethod(name,int.class,int.class).invoke(mod,id,damage);}
   catch(NoSuchMethodException absent){}
  }
  return mod.getClass().getMethod("AddFuel",int.class).invoke(mod,id);
 }
 public static int burnTime(int legacyId){return burnTime(legacyId,0);}
 public static int burnTime(int legacyId,int damage){
  int result=0;
  for(Object mod: new java.util.ArrayList<>(BridgeRuntime.REGISTERED_MODS)){
   if(mod==null)continue;
   try{
    Object value=call(mod,legacyId,damage);
    if(value instanceof Number n)result=Math.max(result,n.intValue());
   }catch(NoSuchMethodException ignored){}
   catch(Throwable failure){Logger.warn("[fuel] "+mod.getClass().getName()+": "+failure);}
  }
  return result;
 }



 public static void retainNativeFuels(java.util.List<?> fuels){
  if(fuels==null)return;
  fuels.removeIf(value->{if(!(value instanceof net.minecraft.src.ItemStack legacy))return true;
   var nativeStack=legacy.toCore();return nativeStack==null||net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(nativeStack)<=0;});
 }
}
