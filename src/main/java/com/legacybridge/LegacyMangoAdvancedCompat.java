package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.lang.reflect.*;
import java.io.File;
import java.nio.file.Files;
import net.minecraft.src.ItemStack;



public final class LegacyMangoAdvancedCompat {
    private static final String SELF="com/legacybridge/LegacyMangoAdvancedCompat";
    private static final String BASE_SHA="2e1a6263bbb85842674ac2d2366dc6667516c8b128bb4daa86c29b4e1f9139d0";
    private static final String ADDON_SHA="ab3d5ded6855478b78e4baad0192f835ff0477bd9b9c948ec09ce89addeebecf";
    private LegacyMangoAdvancedCompat(){}
    private static boolean sha(File f,String expected)throws Exception{return f!=null&&expected.equals(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f.toPath()))));}
    public static boolean exactArchives(File base,File addon)throws Exception{return sha(base,BASE_SHA)&&sha(addon,ADDON_SHA);}
    public static byte[] remapOriginal(byte[] bytes){
        String name=new ClassReader(bytes).getClassName(),lookup;
        boolean centrifugal=false;
        if(name.equals("meefy/advancedmachines/TileEntityRotary")&&LegacyPortalOriginCompat.sourceClass(bytes,"9e2825cb1558c247e898e4f1171910988b3038a26386da45a96d799dc78e6501")) lookup="lookupMaceratorId";
        else if(name.equals("meefy/advancedmachines/TileEntityCentrifuge")&&LegacyPortalOriginCompat.sourceClass(bytes,"e0af3cb4909b1a2ac3fa0e9b05773ec10973aa4ff568eee4d5f08f57fa2d79a5")){lookup="lookupExtractorId";centrifugal=true;}
        else if(name.equals("ic2/TileEntityExtractor")&&LegacyPortalOriginCompat.sourceClass(bytes,"21e731fc4a76fd44c76cac3a57a1a6464fe74291c9cc9312f0afbbcd4508faf7"))lookup="lookupExtractorId";
        else return bytes;
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int rewrites=0,slotMethods=0;
        for(var method:node.methods){
            if(method.name.equals("getResultFor")&&method.desc.equals("(Liz;)Liz;")){
                for(var insn:method.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("iz")&&f.name.equals("c")&&f.desc.equals("I")){
                    String target=lookup.equals("lookupMaceratorId")?"com/legacybridge/LegacyRecipeInputs":SELF;
                    method.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,target,lookup,"(Liz;)I",false));rewrites++;
                }
            }
            if(centrifugal&&((method.name.equals("canOperate")&&method.desc.equals("()Z"))||(method.name.equals("operate")&&method.desc.equals("()V")))){
                boolean can=method.name.equals("canOperate");
                method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
                method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,can?"canExtract":"extract",can?"(Ljava/lang/Object;)Z":"(Ljava/lang/Object;)V",false));method.instructions.add(new InsnNode(can?Opcodes.IRETURN:Opcodes.RETURN));slotMethods++;
            }
        }
        if(rewrites!=1||centrifugal&&slotMethods!=2)return bytes;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[mango-advanced] exact source "+name+" physical lookup and output routing="+slotMethods);
        return writer.toByteArray();
    }
    private record Key(int raw,net.minecraft.core.item.Item physical){}
    private record Keys(LegacyModContainer owner,List<Key> entries){}
    private static volatile Keys cached;
    private static Keys keys(){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");if(owner==null||!owner.active())return null;
        var old=cached;if(old!=null&&old.owner==owner)return old;
        synchronized(LegacyMangoAdvancedCompat.class){
            old=cached;if(old!=null&&old.owner==owner)return old;
            List<Key> result=new ArrayList<>();
            try{
                if(sha(owner.jar,BASE_SHA)){
                    var mod=Class.forName("mod_IC2",false,owner.classLoader);var machine=Class.forName("ic2.TileEntityExtractor",false,owner.classLoader);
                    var table=(Map<?,?>)machine.getField("recipes").get(null);var rubber=(net.minecraft.src.Item)mod.getField("itemRubber").get(null);
                    for(String field:List.of("blockRubWood","blockRubSapling")){
                        var block=(net.minecraft.src.Block)mod.getField(field).get(null);var p=LegacyContentRegistry.blockOf(block);
                        if(p==null||!p.registered||!owner.id.equals(p.modId)||!(p.btaBlock instanceof net.minecraft.core.block.Block<?> actual))continue;
                        for(int key:new int[]{p.legacyId,block.blockID}){
                            if(table.get(key) instanceof ItemStack output&&output.stackSize==1&&output.toCore()!=null&&output.toCore().getItem()==rubber.toCore()){
                                result.add(new Key(key,actual.asItem()));break;
                            }
                        }
                    }
                }
            }catch(Exception|LinkageError failure){Logger.warn("[mango-advanced] extractor source identity unavailable: "+failure);}
            return cached=new Keys(owner,List.copyOf(result));
        }
    }
    public static int lookupExtractorId(ItemStack stack){
        if(stack==null)return -1;
        int raw=LegacyRecipeInputs.lookupId(stack);var verified=keys();if(verified==null||verified.entries.isEmpty())return raw;
        var physical=stack.originalRecipeItem();if(physical==null){var value=stack.toCore();if(value!=null)physical=value.getItem();}
        for(var key:verified.entries)if(key.physical==physical)return key.raw;
        for(var key:verified.entries)if(key.raw==raw)return -1;
        return raw;
    }
    public static net.minecraft.core.item.ItemStack extractorInput(int raw){
        var verified=keys();if(verified!=null)for(var key:verified.entries)if(key.raw==raw)return new net.minecraft.core.item.ItemStack(key.physical,1,0);
        return null;
    }
    private record Access(Field inventory,Method query){}
    private static final ClassValue<Access> ACCESS=new ClassValue<>(){
        protected Access computeValue(Class<?> type){
            try{
                Field field=null;for(Class<?> c=type;c!=null;c=c.getSuperclass())try{field=c.getDeclaredField("inventory");break;}catch(NoSuchFieldException ignored){}
                if(field==null)throw new NoSuchFieldException("inventory");
                field.setAccessible(true);var query=type.getMethod("getResultFor",ItemStack.class);
                return new Access(field,query);
            }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        }
    };
    private record Plan(ItemStack[] inv,ItemStack input,ItemStack result,int slot,ItemStack remainder){}
    private static Plan plan(Object machine)throws ReflectiveOperationException{
        var access=ACCESS.get(machine.getClass());var inv=(ItemStack[])access.inventory.get(machine);if(inv==null||inv.length!=5)return null;
        var input=inv[0];if(input==null||input.stackSize<=0)return null;
        var result=(ItemStack)access.query.invoke(machine,input);if(result==null||result.stackSize<=0||result.stackSize>result.getMaxStackSize())return null;
        var physically=result.toCore();if(physically==null)return null;
        ItemStack remainder=null;
        if(LegacyRecipeInputs.hasContainerItem(input)){
            if(input.stackSize!=1||input.getItem()==null||input.getItem().getContainerItem()==null)return null;
            remainder=new ItemStack(input.getItem().getContainerItem());
        }
        for(int s=2;s<5;s++){
            var stack=inv[s];
            if(stack==null)return new Plan(inv,input,result,s,remainder);
            var physical=stack.toCore();
            if(physical!=null&&physical.getItem()==physically.getItem()&&physical.getMetadata()==physically.getMetadata()&&Objects.equals(physical.getData(),physically.getData())&&stack.stackSize>=0&&stack.stackSize+result.stackSize<=stack.getMaxStackSize())
                return new Plan(inv,input,result,s,remainder);
        }
        return null;
    }
    public static boolean canExtract(Object machine){
        try{return plan(machine)!=null;}catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[mango-advanced] centrifuge query failed: "+e);return false;}
    }
    public static void extract(Object machine){
        try{
            var plan=plan(machine);if(plan==null)return;
            var old=plan.inv[plan.slot];
            if(old==null)plan.inv[plan.slot]=plan.result.copy();else old.stackSize+=plan.result.stackSize;
            if(plan.remainder!=null)plan.inv[0]=plan.remainder;else if(--plan.input.stackSize<=0)plan.inv[0]=null;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[mango-advanced] centrifuge operation failed: "+e);}
    }
}
