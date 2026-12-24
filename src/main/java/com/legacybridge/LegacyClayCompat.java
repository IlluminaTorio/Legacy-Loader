package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DyeColor;

                                                                              
                                                                                 
public final class LegacyClayCompat {
    private static final Set<String> SOURCES=Set.of("341f4121cf1b2eae34505e2d341c6af16209dbbefa282e7be6da62d69b72b04e","a4844449e97f392185fb726549f56ac72f00bd471d14f202f51666673bb42c42");
    private static final Map<String,String> EXACT=Map.of(
            "EntityClayMan","79a854a422199689201c0553b37ab44abcc0a8823c9d292f896f9e2a69599364",
            "EntityDirtHorse","6aa297fa62dac5cbc28ec09dfcdc531c5eaa1b732b7a343fa80a100435d45f0f",
            "mod_ClayMan","16ef660c5ee36bbb812ae4149f3ae8224ccaeba0eb8c99428a9694f943f71254");
    private LegacyClayCompat(){}
    static String match(byte[] bytes){
        String name=new ClassReader(bytes).getClassName(),expected=EXACT.get(name);
        if(expected==null)return null;
        try{return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?name:null;}
        catch(Exception ignored){return null;}
    }
    private static AbstractInsnNode next(AbstractInsnNode insn){if(insn==null)return null;insn=insn.getNext();while(insn!=null&&insn.getOpcode()<0)insn=insn.getNext();return insn;}
                                                                            
                                                                          
                                                                           
                                                                             
    private static byte[] serverParticles(byte[] bytes){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return bytes;
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);int skipped=0;
        for(MethodNode m:node.methods)for(AbstractInsnNode start:m.instructions.toArray()){
            if(!(start instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC||!call.owner.equals("ModLoader")||!call.name.equals("getMinecraftInstance"))continue;
            AbstractInsnNode following=next(start);
            if(!(following instanceof FieldInsnNode field)||!field.owner.equals("net/minecraft/client/Minecraft")||!field.name.equals("j")||!field.desc.equals("Ldn;"))continue;
            AbstractInsnNode end=null;
            for(AbstractInsnNode i=next(following);i!=null;i=next(i)){
                if(i instanceof JumpInsnNode||i.getOpcode()>=Opcodes.IRETURN&&i.getOpcode()<=Opcodes.RETURN)break;
                if(i instanceof MethodInsnNode f&&f.owner.equals("dn")&&f.name.equals("a")&&f.desc.equals("(Lxw;)V")){end=i;break;}
            }
            if(end==null)continue;
            for(AbstractInsnNode i=start;i!=null;){AbstractInsnNode after=i.getNext();boolean done=i==end;if(i.getOpcode()>=0)m.instructions.remove(i);if(done)break;i=after;}
            skipped++;
        }
        if(skipped==0)return bytes;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[clay] dedicated skipped "+skipped+" original client-only particle expressions in "+node.name);return writer.toByteArray();
    }
                                                                          
                                                                              
    public static net.minecraft.src.ItemStack liveDroppedItemStack(net.minecraft.core.entity.EntityItem entity){
        if(entity==null||entity.item==null)return null;
        var stack=net.minecraft.src.ItemStack.of(entity.item);
        if(stack!=null){stack.backing=entity.item;stack.liveInventoryView=true;}
        return stack;
    }
    static byte[] remapMapped(byte[] bytes,String original){
        if(!"EntityClayMan".equals(original)&&!"EntityDirtHorse".equals(original))return bytes;
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);int changed=0;
        for(MethodNode m:node.methods){
            if("EntityClayMan".equals(original)&&m.name.equals("gotcha")&&m.desc.equals("(Lnet/minecraft/core/entity/EntityItem;)V"))
                for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&call.name.equals("getEntityItemStack")){
                    call.owner="com/legacybridge/LegacyClayCompat";call.name="liveDroppedItemStack";
                }
            if(!"(Lcom/mojang/nbt/tags/CompoundTag;)V".equals(m.desc))continue;
            String name=switch(m.name){case "writeToNBT"->"addAdditionalSaveData";case "readFromNBT"->"readAdditionalSaveData";default->null;};
            if(name==null)continue;
            String old=m.name;m.name=name;changed++;
            for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.name.equals(old)&&call.desc.equals(m.desc))call.name=name;
        }
        if(changed!=2)Logger.warn("[clay] unexpected original entity NBT hook count "+changed+" for "+original);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static boolean tickResolved;
    private static Object tickOwner;
    private static java.lang.reflect.Method tickHook;
                                                                             
                                                                            
                                                                             
                                                                
    public static void serverTick(){
        try{
            if(!tickResolved){
                tickResolved=true;
                var owner=BridgeRuntime.ownerOfClass("mod_ClayMan");
                if(owner==null||!owner.active()||owner.jar==null)return;
                try(var zip=new java.util.zip.ZipFile(owner.jar)){
                    String root=owner.classRoot==null?"":owner.classRoot;if(!root.isEmpty()&&!root.endsWith("/"))root+="/";
                    var entry=zip.getEntry(root+"mod_ClayMan.class");if(entry==null)return;
                    try(var in=zip.getInputStream(entry)){if(!"mod_ClayMan".equals(match(in.readAllBytes())))return;}
                }
                for(Object mod:owner.baseMods)if(mod.getClass().getName().equals("mod_ClayMan"))
                    for(var m:mod.getClass().getMethods())if(m.getName().equals("OnTickInGame")&&m.getParameterCount()==1&&m.getReturnType()==boolean.class){tickOwner=mod;tickHook=m;break;}
            }
            if(tickHook!=null)tickHook.invoke(tickOwner,(Object)null);
        }catch(ReflectiveOperationException|java.io.IOException|LinkageError failure){Logger.warn("[clay] dedicated cooldown hook disabled: "+failure);tickHook=null;}
    }
    public static void flashCurrent(Player player,float time){player.portalColor=DyeColor.PURPLE;player.timeInPortal=time;}
    public static byte[] remapOriginal(byte[] b){
        String original=match(b);
        if("EntityClayMan".equals(original)||"EntityDirtHorse".equals(original))return serverParticles(b);
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("ItemClayDisruptor"))return b;
        try{if(!SOURCES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lgs;)Liz;"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("gs")&&f.name.equals("B")&&f.desc.equals("F")){m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyClayCompat","flashCurrent","(Lgs;F)V",false));count++;}
            if(count!=1)throw new IllegalStateException("expected one original Disruptor flash, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[clay] original shockwave flash assigned native purple overlay tint");return w.toByteArray();
        }catch(Exception e){Logger.warn("[clay] exact shockwave patch rejected: "+e);return b;}
    }
}
