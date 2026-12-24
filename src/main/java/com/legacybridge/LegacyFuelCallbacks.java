package com.legacybridge;
                                                                                          
public final class LegacyFuelCallbacks {
 public static int burnTimeNative(net.minecraft.core.item.ItemStack stack){
  if(stack==null||stack.getItem()==null)return 0;var item=stack.getItem();
  String ns=null;int id=-1;
  for(var p:LegacyContentRegistry.items())if(p.registered&&p.btaItem==item){ns=p.modId;id=p.legacyId;break;}
  if(ns==null)for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b&&b.asItem()==item){ns=p.modId;id=p.legacyId;break;}
  if(ns==null){id=VanillaItems.legacyIdOf(item);if(id<0&&item instanceof net.minecraft.core.item.block.ItemBlock<?> b)id=VanillaBlocks.legacyIdOf(b.getBlock());if(id<0)return 0;return burnTime(id);}
  int out=0;for(var c:LegacyModManager.loaded())if(ns.equals(c.id)){
   BridgeRuntime.pushOwner(c);try{for(var m:c.baseMods)try{var method=m.getClass().getMethod("AddFuel",int.class);Object v=method.invoke(m,id);if(v instanceof Number n)out=Math.max(out,n.intValue());}catch(NoSuchMethodException ignored){}catch(Throwable e){Logger.warn("[fuel] source callback "+m.getClass().getName()+": "+e);}}finally{BridgeRuntime.popOwner();}
  }return out;
 }
 public static int burnTime(int legacyId){
  int result=0;
  for(Object mod: new java.util.ArrayList<>(BridgeRuntime.REGISTERED_MODS)){
   if(mod==null)continue;
   try{
    java.lang.reflect.Method method=mod.getClass().getMethod("AddFuel",int.class);
    Object value=method.invoke(mod,legacyId);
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
