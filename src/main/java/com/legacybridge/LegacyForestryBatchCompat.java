package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import java.io.File;
import java.lang.reflect.Field;
import java.util.List;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;










public final class LegacyForestryBatchCompat {
    private LegacyForestryBatchCompat(){}
    private static final String STILL="forestry.factory.MachineStill", FERMENTER="forestry.factory.MachineFermenter";
    private static final String CENTRIFUGE="forestry.factory.MachineCentrifuge";
    private static final String SQUEEZER="forestry.factory.MachineSqueezer", MOISTENER="forestry.factory.MachineMoistener";
    private static final String KEY="LegacyBridgeForestryBatch";
    private static final String SHA="4a99553fcf676c20a69be16f94e8f56ac4067ac1ba2de42d97c3e6e93d9e7585";
    private static final String TAG="Lcom/mojang/nbt/tags/CompoundTag;";
    static boolean verified(File source){
        if(source==null||source.length()!=1447550L)return false;
        try{return SHA.equals(LegacyArchiveCache.fingerprint(source.toPath()));}
        catch(java.io.IOException bad){return false;}
    }
    static byte[] remapMapped(byte[] bytes){
        ClassReader r=new ClassReader(bytes);
        String n=r.getClassName().replace('/','.');
        if(n.equals("forestry.mail.ProxyMail"))return repairMailbox(r);
        if(n.equals("forestry.core.items.ItemLiquidContainer"))return repairLiquidStorage(r);
        boolean progressOnly=n.equals(CENTRIFUGE)||n.equals(SQUEEZER)||n.equals(MOISTENER);
        if(!n.equals(STILL)&&!n.equals(FERMENTER)&&!progressOnly)return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int count=0;
        for(MethodNode m:c.methods){
            if(!m.desc.equals("("+TAG+")V"))continue;
            String name=m.name.equals("writeToNBT")?"write":m.name.equals("readFromNBT")?"read":null;
            if(name==null||(progressOnly&&name.equals("write")))continue;
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn.getOpcode()==Opcodes.RETURN){
                InsnList add=new InsnList();
                add.add(new VarInsnNode(Opcodes.ALOAD,0));add.add(new VarInsnNode(Opcodes.ALOAD,1));
                add.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyForestryBatchCompat",name,"(Ljava/lang/Object;"+TAG+")V",false));
                m.instructions.insertBefore(insn,add);count++;
            }
        }
        if(count!=(progressOnly?1:2))throw new IllegalStateException("Unexpected source Forestry batch NBT structure: "+n+" "+count);
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }



    private static byte[] repairLiquidStorage(ClassReader r){
        ClassNode c=new ClassNode();r.accept(c,0);
        int count=0;
        for(var m:c.methods)if(m.name.equals("getMatchingSlot")&&m.desc.equals("(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/src/ItemStack;)I"))
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call
                &&call.owner.equals("net/minecraft/src/InventoryPlayer")&&call.name.equals("getSizeInventory")&&call.desc.equals("()I")){
                call.name="ll$storageSize";count++;
            }
        if(count!=1)throw new IllegalStateException("Unexpected source Forestry liquid storage flow "+count);
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
    private static byte[] repairMailbox(ClassReader r){
        ClassNode c=new ClassNode();r.accept(c,0);
        String gui="forestry/mail/GuiMailboxInfo",desc="L"+gui+";";
        int count=0;
        for(var m:c.methods)if(m.name.equals("setPOBoxInfo"))for(var i:m.instructions.toArray())
            if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(gui)&&f.name.equals("instance")&&f.desc.equals(desc)){



                var done=new LabelNode();InsnList add=new InsnList();
                add.add(new InsnNode(Opcodes.DUP));add.add(new JumpInsnNode(Opcodes.IFNONNULL,done));
                add.add(new InsnNode(Opcodes.POP));add.add(new TypeInsnNode(Opcodes.NEW,gui));add.add(new InsnNode(Opcodes.DUP));
                add.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,gui,"<init>","()V",false));add.add(new InsnNode(Opcodes.DUP));
                add.add(new FieldInsnNode(Opcodes.PUTSTATIC,gui,"instance",desc));add.add(done);
                add.add(new FrameNode(Opcodes.F_SAME1,0,null,1,new Object[]{gui}));m.instructions.insert(i,add);count++;
            }
        if(count!=1)throw new IllegalStateException("Unexpected source Forestry mailbox flow "+count);
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
    private static Field f(Object o,String name)throws ReflectiveOperationException {
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f;
    }
    private static int i(Object o,String name)throws ReflectiveOperationException{return f(o,name).getInt(o);}
    private static CompoundTag liquidTag(Object o)throws ReflectiveOperationException{
        CompoundTag tag=new CompoundTag();o.getClass().getMethod("writeToNBT",CompoundTag.class).invoke(o,tag);return tag;
    }
    private static Object liquid(ClassLoader loader,CompoundTag tag)throws ReflectiveOperationException{
        return Class.forName("forestry.api.liquids.LiquidStack",false,loader).getMethod("loadLiquidStackFromNBT",CompoundTag.class).invoke(null,tag);
    }
    private static boolean sameLiquid(Object a,Object b)throws ReflectiveOperationException{
        if(a==null||b==null)return a==b;
        return i(a,"itemID")==i(b,"itemID")&&i(a,"itemMeta")==i(b,"itemMeta")&&i(a,"liquidAmount")==i(b,"liquidAmount")
            &&java.util.Objects.equals(f(a,"stackTagCompound").get(a),f(b,"stackTagCompound").get(b));
    }
    public static void write(Object machine,CompoundTag nbt){
        try{
            String cls=machine.getClass().getName();
            if(cls.equals(STILL)){
                int left=i(machine,"distillationTime");
                Object buffer=f(machine,"bufferedLiquid").get(machine);
                if(left<=0||buffer==null)return;
                CompoundTag saved=new CompoundTag();saved.putInt("Version",1);saved.put("Input",liquidTag(buffer));
                nbt.put(KEY,saved);
            }else if(cls.equals(FERMENTER)){
                int left=i(machine,"fermentationTime");Object recipe=f(machine,"currentRecipe").get(machine);
                if(left<=0||recipe==null)return;
                var resource=(net.minecraft.src.ItemStack)f(recipe,"resource").get(recipe);
                if(resource==null)return;
                CompoundTag saved=new CompoundTag();saved.putInt("Version",1);saved.put("Resource",resource.writeToNBT(new CompoundTag()));
                Object input=f(recipe,"liquid").get(recipe),output=f(recipe,"output").get(recipe);
                if(input!=null)saved.put("Input",liquidTag(input));
                if(output==null)return;
                saved.put("Output",liquidTag(output));
                saved.putInt("FermentationValue",i(recipe,"fermentationValue"));
                saved.putFloat("Modifier",f(recipe,"modifier").getFloat(recipe));
                nbt.put(KEY,saved);
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[forestry] Active source batch could not be saved: "+failure);
        }
    }
    private static void restoreProgress(Object machine,CompoundTag nbt,String cls)throws ReflectiveOperationException{
        int left=nbt.getInteger("ProductionTime"),total=i(machine,"timePerItem");
        if(left<=0||left>total||f(machine,"currentRecipe").get(machine)==null)return;
        if(cls.equals(CENTRIFUGE)||cls.equals(SQUEEZER)){
            if(nbt.getInteger("TimePerItem")!=total)return;
        }else{
            if(!nbt.containsKey("CurrentProduct"))return;
            var saved=net.minecraft.src.ItemStack.loadItemStackFromNBT(nbt.getCompound("CurrentProduct"));
            var product=(net.minecraft.src.ItemStack)f(machine,"currentProduct").get(machine);
            if(saved==null||product==null||saved.toCore()==null||product.toCore()==null
                ||saved.toCore().getItem()!=product.toCore().getItem()||saved.stackSize!=product.stackSize
                ||saved.getItemDamage()!=product.getItemDamage()
                ||!java.util.Objects.equals(saved.stackTagCompound,product.stackTagCompound))return;
        }
        f(machine,"productionTime").setInt(machine,left);
    }
    public static void read(Object machine,CompoundTag nbt){
        try{
            String cls=machine.getClass().getName();
            if(cls.equals(CENTRIFUGE)||cls.equals(SQUEEZER)||cls.equals(MOISTENER)){restoreProgress(machine,nbt,cls);return;}
            if(!nbt.containsKey(KEY))return;
            CompoundTag saved=nbt.getCompound(KEY);
            if(saved.getInteger("Version")!=1)return;
            ClassLoader loader=machine.getClass().getClassLoader();
            if(cls.equals(STILL)){
                int left=i(machine,"distillationTime"),total=i(machine,"distillationTotalTime");
                if(left<=0||left>total||!saved.containsKey("Input"))return;
                Object buffer=liquid(loader,saved.getCompound("Input"));
                if(buffer==null||i(buffer,"liquidAmount")!=total)return;
                Class<?> manager=Class.forName(STILL+"$RecipeManager",false,loader);
                Object recipe=manager.getMethod("findMatchingRecipe",buffer.getClass()).invoke(null,buffer);
                if(recipe==null)return;
                Object input=f(recipe,"input").get(recipe);
                if(input==null||(long)i(recipe,"timePerUnit")*i(input,"liquidAmount")!=total)return;
                f(machine,"bufferedLiquid").set(machine,buffer);


                machine.getClass().getMethod("checkRecipe").invoke(machine);
            }else if(cls.equals(FERMENTER)){
                int left=i(machine,"fermentationTime"),total=i(machine,"fermentationTotalTime");
                if(left<=0||left>total||!saved.containsKey("Resource")||!saved.containsKey("Output"))return;
                var resource=net.minecraft.src.ItemStack.loadItemStackFromNBT(saved.getCompound("Resource"));
                if(resource==null)return;
                Object input=saved.containsKey("Input")?liquid(loader,saved.getCompound("Input")):null;
                Object output=liquid(loader,saved.getCompound("Output"));
                if(output==null||saved.getInteger("FermentationValue")!=total)return;
                Class<?> manager=Class.forName(FERMENTER+"$RecipeManager",false,loader);
                var recipes=(List<?>)manager.getField("recipes").get(null);
                Class<?> liquidType=Class.forName("forestry.api.liquids.LiquidStack",false,loader);
                for(Object recipe:recipes){
                    if(i(recipe,"fermentationValue")!=total||Float.compare(f(recipe,"modifier").getFloat(recipe),saved.getFloat("Modifier"))!=0)continue;
                    if(!sameLiquid(f(recipe,"liquid").get(recipe),input)||!sameLiquid(f(recipe,"output").get(recipe),output))continue;
                    if(!Boolean.TRUE.equals(recipe.getClass().getMethod("matches",net.minecraft.src.ItemStack.class,liquidType).invoke(recipe,resource,input)))continue;
                    f(machine,"currentRecipe").set(machine,recipe);return;
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[forestry] Active source batch could not be restored: "+failure);
        }
    }
}
