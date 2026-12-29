package com.legacybridge.bridge;
import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.Files;
import java.security.MessageDigest;





public final class LegacyNyaFluidLifecycle{
 private static final String P="net.danygames2014.nyalib.",REG=P+"fluid.FluidRegistry",FLUID=P+"fluid.Fluid",MANAGER=P+"block.FluidBlockManager",ITEM_LISTENER=P+"init.fluid.ItemListener";
 private static final String SHA="13e91fa44700a88c6322c393b414932c1d1919c0ab77ca647af6955e8b01fc55";
 private static final StackWalker STACK=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
 private static final Set<ClassLoader> posted=Collections.newSetFromMap(new WeakHashMap<>());
 private static final Set<ClassLoader> blockReady=Collections.newSetFromMap(new WeakHashMap<>());
 private record Scope(ClassLoader source,Set<String> ids,boolean items){}
 private static final ThreadLocal<Scope> delegation=new ThreadLocal<>();
 private LegacyNyaFluidLifecycle(){}
 static boolean verified(ClassLoader source){
  if(!(source instanceof LegacyClassLoader))return false;
  var owner=BridgeRuntime.ownerOfClass(P+"event.FluidRegistryEvent");
  if(owner==null||owner.classLoader!=source||!"babric".equals(owner.kind)||!"nyalib-fluid".equals(owner.id)||owner.jar==null||owner.jar.length()!=271147)return false;
  try{byte[] bytes=Files.readAllBytes(owner.jar.toPath());return bytes.length==271147&&SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));}catch(java.io.IOException|java.security.GeneralSecurityException e){return false;}
 }
 private static Map<?,?> registry(ClassLoader source)throws ReflectiveOperationException{
  Class<?> registry=Class.forName(REG,true,source);if(registry.getClassLoader()!=source)throw new IllegalStateException("Foreign NyaLib source fluid registry");
  return (Map<?,?>)registry.getMethod("getRegistry").invoke(null);
 }
 private static String ownId(ClassLoader source,Object fluid)throws ReflectiveOperationException{
  Class<?> type=Class.forName(FLUID,false,source);if(!type.isInstance(fluid)||fluid.getClass().getClassLoader()!=source)throw new IllegalStateException("Foreign NyaLib fluid");
  Object identifier=type.getMethod("getIdentifier").invoke(fluid);
  if(identifier==null||registry(source).get(identifier)!=fluid)throw new IllegalStateException("Unregistered source NyaLib fluid");
  String id=identifier.toString();if(!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||id.length()>176||id.contains(".."))throw new IllegalStateException("Invalid original source fluid ID");
  String namespace=id.substring(0,id.indexOf(':'));var provider=FabricLoader.getInstance().getModContainer(namespace).orElse(null);
  if("minecraft:milk".equals(id)&&type.getClassLoader()==source&&Class.forName(P+"fluid.Fluids",true,source).getField("MILK").get(null)==fluid&&!Boolean.TRUE.equals(type.getMethod("automaticBucketRegistrationEnabled").invoke(fluid))&&verified(source))return id;
  if(!(provider instanceof LegacyBabricFabricContainer exact)||exact.legacyContainer().classLoader!=source)throw new IllegalStateException("No original fluid namespace owner "+id);
  return id;
 }
 static boolean allows(String id,boolean item,Class<?> constructor){
  Scope scope=delegation.get();if(scope==null||scope.items!=item||!scope.ids.contains(id)||constructor==null||constructor.getClassLoader()!=scope.source)return false;
  String caller=item?ITEM_LISTENER:MANAGER,method=item?"registerBuckets":"registerBlocks";
  return STACK.walk(frames->frames.limit(40).anyMatch(f->f.getDeclaringClass().getClassLoader()==scope.source&&f.getClassName().equals(caller)&&f.getMethodName().equals(method)));
 }
 static LegacyBabricFabricContainer stockMilkOwner(String id,boolean item,Class<?> constructor){
  if(item||!("minecraft:milk_still".equals(id)||"minecraft:milk_flowing".equals(id))||!allows(id,false,constructor))return null;
  Scope scope=delegation.get();var module=FabricLoader.getInstance().getModContainer("nyalib-fluid").orElse(null);
  if(!(module instanceof LegacyBabricFabricContainer provider)||provider.legacyContainer().classLoader!=scope.source||!verified(scope.source))return null;
  var key=new net.minecraft.core.util.collection.NamespaceID("minecraft","block/"+id.substring(id.indexOf(':')+1));
  if(net.minecraft.core.block.Blocks.blockMap.get(key)!=null)throw new IllegalStateException("Original NyaLib milk auxiliary block conflicts with native identity "+key);
  return provider;
 }
 public static synchronized void dispatch(ClassLoader shared,Object bus,Class<?> busType,Class<?> eventBase)throws ReflectiveOperationException{
  if(!verified(shared)||!posted.add(shared))return;
  Class<?> event=Class.forName(P+"event.FluidRegistryEvent",true,shared),manager=Class.forName(MANAGER,true,shared);
  if(event.getClassLoader()!=shared||manager.getClassLoader()!=shared)throw new IllegalStateException("Foreign source NyaLib fluid lifecycle");
  var post=busType.getMethod("post",eventBase);Object first=event.getConstructor().newInstance();
  if(post.invoke(bus,first)!=first)throw new IllegalStateException("Original fluid registry event result mismatch");
  var field=manager.getDeclaredField("fluidBlocks");field.setAccessible(true);var entries=(Map<?,?>)field.get(null);
  if(entries.size()>64)throw new IllegalStateException("Too many original NyaLib fluid block registrations");
  Set<String> names=new LinkedHashSet<>();for(Object fluid:entries.keySet()){String id=ownId(shared,fluid);names.add(id+"_still");names.add(id+"_flowing");}
  if(delegation.get()!=null)throw new IllegalStateException("Nested source delegate registration");
  delegation.set(new Scope(shared,Set.copyOf(names),false));
  try{manager.getMethod("registerBlocks").invoke(null);}finally{delegation.remove();}
  blockReady.add(shared);
  try{LegacyNyaFluidPairs.register(shared,registry(shared));}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Throwable reason=failure;while(reason instanceof java.lang.reflect.InvocationTargetException&&reason.getCause()!=null&&reason.getCause()!=reason)reason=reason.getCause();if(reason instanceof VirtualMachineError v)throw v;if(reason instanceof ThreadDeath d)throw d;Logger.error("[stationapi] Original NyaLib native fluid pair binding incomplete; original fluid registry remains",reason);}
  Object after=Class.forName(P+"event.AfterFluidRegistryEvent",true,shared).getConstructor().newInstance();
  if(post.invoke(bus,after)!=after)throw new IllegalStateException("Original after-fluid registry event result mismatch");
  Logger.info("[stationapi] Original NyaLib fluid lifecycle dispatched: "+registry(shared).size()+" fluids, "+names.size()+" authored named fluid blocks");
 }
 static synchronized void beginBuckets(ClassLoader shared)throws ReflectiveOperationException{
  bucketFailure.remove();if(!verified(shared)||!blockReady.contains(shared))return;
  Class<?> type=Class.forName(FLUID,false,shared);Method automatic=type.getMethod("automaticBucketRegistrationEnabled"),bucketFluid=type.getMethod("getBucketFluid");
  Set<String> names=new LinkedHashSet<>();Map<?,?> actual=registry(shared);if(actual.size()>128)throw new IllegalStateException("Too many source fluid types");
  for(Object fluid:actual.values())if(Boolean.TRUE.equals(automatic.invoke(fluid))){
   if(bucketFluid.invoke(fluid)==null)throw new IllegalStateException("Original source bucket fluid not registered");
   names.add(ownId(shared,fluid)+"_bucket");
  }
  if(delegation.get()!=null)throw new IllegalStateException("Nested source fluid bucket registration");
  delegation.set(new Scope(shared,Set.copyOf(names),true));
 }
 private static final ThreadLocal<Throwable> bucketFailure=new ThreadLocal<>();
 public static boolean bucketRegistrationReady(Class<?> caller){
  Scope scope=delegation.get();return scope!=null&&scope.items&&caller!=null&&caller.getClassLoader()==scope.source&&ITEM_LISTENER.equals(caller.getName());
 }
 public static void bucketRegistrationFailed(Throwable failure,Class<?> caller){
  if(!bucketRegistrationReady(caller)){if(failure instanceof RuntimeException runtime)throw runtime;if(failure instanceof LinkageError linkage)throw linkage;throw new IllegalStateException(failure);}
  Throwable cause=failure;while((cause instanceof java.lang.reflect.InvocationTargetException||cause instanceof ExceptionInInitializerError)&&cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
  if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;if(cause instanceof InterruptedException)Thread.currentThread().interrupt();
  bucketFailure.set(cause);Logger.error("[stationapi] Original NyaLib automatic bucket callback incomplete; unrelated source ItemRegistryEvent retained",cause);
 }
 static Throwable endBuckets(){Throwable failure=bucketFailure.get();bucketFailure.remove();delegation.remove();return failure;}
}
