package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import java.util.Objects;
import java.io.File;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyNetherFurnaceCompat implements Opcodes {
    private static final String TYPE="TileEntityNFurnace",S="Lnet/minecraft/src/ItemStack;",TAG="Lcom/mojang/nbt/tags/CompoundTag;";
    private static final String SOURCE="ae344c8816343cc43fefcba966f0a792805d117df95a8964743b462181e7f776";
    private static final String ALTERNATE_SOURCE="beb2e5eefeb35f68d6dc6e4dc417155f02ae59a90c377482b8f881a3fab1406a";
    private static final String MANGO_SOURCE="017a3f1218229375f30ef2f85e35d2fbf007fb80b7814661c93744067f05d771";
    private static final String HELPER="com/legacybridge/LegacyNetherFurnaceCompat",CAPACITY="LLNetherFurnaceBurnCapacity";
    private LegacyNetherFurnaceCompat(){}
    public static boolean verified(File jar){try{
        long length=jar.length();
        if(length!=398317L&&length!=515907L&&length!=398420L)return false;
        String hash=LegacyArchiveCache.fingerprint(jar.toPath());
        if(length==398420L)return "15487dcbc0c4f35fc5566261330da4a130b1143f0ef9b3eeddbe0b01e1cbd26f".equals(hash);
        return length==398317L?"b3096478e1596bb8c8e2088a6ffefca9a772cd1fd195a98349d7ceb940c322f8".equals(hash)
            :"0f9e2c59d9438b7bdfb64592df348bd2e17786ad4bcd87f0107e89be34ce43ba".equals(hash);
    }catch(Exception failure){return false;}}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(TYPE)
        &&(LegacyPortalOriginCompat.sourceClass(bytes,SOURCE)||LegacyPortalOriginCompat.sourceClass(bytes,ALTERNATE_SOURCE)||LegacyPortalOriginCompat.sourceClass(bytes,MANGO_SOURCE));}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int check=0,read=0,write=0,gauge=0;
        for(var method:node.methods){
            if(method.name.equals("canSmelt")&&method.desc.equals("()Z")){


                AbstractInsnNode cut=null;
                for(var instruction:method.instructions.toArray())if(instruction instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/src/FurnaceRecipes")&&call.name.equals("getSmeltingResult")&&call.desc.equals("("+S+")"+S)
                    &&instruction.getNext() instanceof VarInsnNode store&&store.getOpcode()==ASTORE&&store.var==1){cut=store;break;}
                if(cut==null)throw new IllegalStateException("NetherCraft Netherrack Furnace physical source lookup not found");
                while(cut.getNext()!=null)method.instructions.remove(cut.getNext());
                method.localVariables=null;
                method.instructions.add(new VarInsnNode(ALOAD,0));
                method.instructions.add(new FieldInsnNode(GETFIELD,TYPE,"furnaceItemStacks","["+S));
                method.instructions.add(new VarInsnNode(ALOAD,1));
                method.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"outputFits","(["+S+S+")Z",false));
                method.instructions.add(new InsnNode(IRETURN));check++;
            }else if(method.name.equals("readAdditionalData")&&method.desc.equals("("+TAG+")V")){
                for(var ins:method.instructions.toArray())if(ins.getOpcode()==RETURN){
                    InsnList add=new InsnList();add.add(new VarInsnNode(ALOAD,0));add.add(new VarInsnNode(ALOAD,1));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TYPE,"furnaceBurnTime","I"));
                    add.add(new MethodInsnNode(INVOKESTATIC,HELPER,"loadGaugeCapacity","("+TAG+"I)I",false));add.add(new FieldInsnNode(PUTFIELD,TYPE,"currentItemBurnTime","I"));method.instructions.insertBefore(ins,add);read++;
                }
            }else if(method.name.equals("writeAdditionalData")&&method.desc.equals("("+TAG+")V")){
                for(var ins:method.instructions.toArray())if(ins.getOpcode()==RETURN){
                    InsnList add=new InsnList();add.add(new VarInsnNode(ALOAD,1));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TYPE,"furnaceBurnTime","I"));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TYPE,"currentItemBurnTime","I"));
                    add.add(new MethodInsnNode(INVOKESTATIC,HELPER,"saveGaugeCapacity","("+TAG+"II)V",false));method.instructions.insertBefore(ins,add);write++;
                }
            }else if(method.name.equals("getBurnTimeRemainingScaled")&&method.desc.equals("(I)I")){
                method.instructions.clear();method.tryCatchBlocks.clear();method.localVariables=null;
                method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,TYPE,"furnaceBurnTime","I"));method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,TYPE,"currentItemBurnTime","I"));method.instructions.add(new VarInsnNode(ILOAD,1));
                method.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"scaledCharge","(III)I",false));method.instructions.add(new InsnNode(IRETURN));gauge++;
            }
        }
        if(check!=1||read!=1||write!=1||gauge!=1)throw new IllegalStateException("NetherCraft Netherrack Furnace exact source shape "+check+"/"+read+"/"+write+"/"+gauge);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[nethercraft] exact Netherrack Furnace physical output admission and persistent bounded burn gauge");return writer.toByteArray();
    }
    public static boolean outputFits(ItemStack[] slots,ItemStack result){
        if(slots==null||slots.length!=3||slots[0]==null||slots[0].stackSize<=0||result==null)return false;
        var out=result.toCore();if(out==null||out.getItem()==null||out.stackSize<=0)return false;
        int limit=Math.min(64,out.getMaxStackSize());ItemStack current=slots[2];if(current==null)return out.stackSize<=limit;
        var in=current.toCore();
        return current.itemID==result.itemID&&in!=null&&in.stackSize>0&&in.getItem()==out.getItem()&&in.getMetadata()==out.getMetadata()&&Objects.equals(in.getData(),out.getData())
            &&(long)in.stackSize+out.stackSize<=Math.min(limit,in.getMaxStackSize());
    }





    public static int loadGaugeCapacity(CompoundTag tag,int burn){
        if(burn<=0)return 0;
        int stored;try{stored=tag.getInteger(CAPACITY);}catch(RuntimeException malformed){stored=0;}
        return stored>=burn?stored:burn;
    }
    public static void saveGaugeCapacity(CompoundTag tag,int burn,int capacity){
        if(burn<=0){tag.putInt(CAPACITY,0);return;}
        tag.putInt(CAPACITY,capacity>=burn?capacity:burn);
    }
    public static int scaledCharge(int burn,int capacity,int scale){
        if(burn<=0||scale<=0)return 0;
        long denom=Math.max(burn,capacity);
        return (int)Math.min(scale,((long)burn*scale)/denom);
    }
}
