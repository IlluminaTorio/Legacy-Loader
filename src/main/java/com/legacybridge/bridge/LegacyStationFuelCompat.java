package com.legacybridge.bridge;

import java.lang.reflect.*;
import java.util.stream.Stream;
import net.minecraft.src.ItemStack;
import net.minecraft.core.crafting.LookupFuelFurnace;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyStationFuelCompat {
    private static final String FUEL="net/modificationstation/stationapi/api/recipe/FuelRegistry";
    private static final String REFERENCE="net/modificationstation/stationapi/api/registry/RegistryEntry$Reference";
    private static final String SELF="com/legacybridge/bridge/LegacyStationFuelCompat";
    private static final String P="net/newfrontiercraft/nfc/block/entity/";
    private static final java.util.Set<String> MACHINES=java.util.Set.of(P+"KilnBlockEntity",P+"BrickOvenBlockEntity",P+"CombustionHeaterBlockEntity");
    private LegacyStationFuelCompat(){}

    public static Stream<?> sourceTags(Object entry){
        if(entry==null)return Stream.empty();
        try{return (Stream<?>)entry.getClass().getMethod("streamTags").invoke(entry);}
        catch(ReflectiveOperationException e){Throwable reason=e instanceof InvocationTargetException&&e.getCause()!=null?e.getCause():e;if(reason instanceof VirtualMachineError v)throw v;if(reason instanceof ThreadDeath d)throw d;throw new IllegalStateException("Original source fuel tag lookup failed",reason);}
    }
    public static int sourceFuelTime(ItemStack stack,Class<?> sourceFuel){
        if(stack==null)return 0;
        if(sourceFuel==null||!FUEL.replace('/','.').equals(sourceFuel.getName())||!(sourceFuel.getClassLoader() instanceof com.legacybridge.LegacyClassLoader))throw new IllegalArgumentException("Expected original source StationAPI FuelRegistry");
        try{
            int source=((Number)sourceFuel.getMethod("getFuelTime",ItemStack.class).invoke(null,stack)).intValue();if(source>0)return source;
            var actual=stack.toCore();if(actual==null||actual.getItem()==null||actual.getItem().namespaceID==null||!"minecraft".equals(actual.getItem().namespaceID.namespace()))return 0;
            return LookupFuelFurnace.instance.getFuelYield(actual);
        }catch(ReflectiveOperationException e){Throwable reason=e instanceof InvocationTargetException&&e.getCause()!=null?e.getCause():e;if(reason instanceof VirtualMachineError v)throw v;if(reason instanceof ThreadDeath d)throw d;throw new IllegalStateException("Original source NFC fuel lookup failed",reason);}
    }
    public static byte[] transform(byte[] raw,boolean exactStation,boolean exactNfc){
        var r=new ClassReader(raw);String name=r.getClassName();if(!(exactStation&&name.equals(FUEL))&&!(exactNfc&&MACHINES.contains(name)))return raw;
        var n=new ClassNode();r.accept(n,0);int changes=0;
        for(var m:n.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
            if(name.equals(FUEL)&&m.name.equals("getFuelTime")&&c.owner.equals(REFERENCE)&&c.name.equals("streamTags")&&c.desc.equals("()Ljava/util/stream/Stream;")){
                m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"sourceTags","(Ljava/lang/Object;)Ljava/util/stream/Stream;",false));changes++;
            }else if(MACHINES.contains(name)&&c.owner.equals(FUEL)&&c.name.equals("getFuelTime")&&c.desc.equals("(Lnet/minecraft/src/ItemStack;)I")){
                m.instructions.insertBefore(c,new LdcInsnNode(org.objectweb.asm.Type.getObjectType(FUEL)));m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"sourceFuelTime","(Lnet/minecraft/src/ItemStack;Ljava/lang/Class;)I",false));changes++;
            }
        }
        if(changes!=1)throw new IllegalStateException("Unexpected source fuel callsites "+name+": "+changes);
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
    }
}
