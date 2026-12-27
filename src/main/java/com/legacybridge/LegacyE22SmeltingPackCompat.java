package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import net.minecraft.src.TileEntity;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Objects;




public final class LegacyE22SmeltingPackCompat implements Opcodes {
    private static final String TILE="EI_TileEntitySmelt",CONT="EI_ContainerFurnace",SUPER="EI_ContainerPack";
    private static final String SOURCE_TILE="528fec6ccb2dc26b27bc5de6baf7935282d8c971d897b2d33bf543d9561fba86",SOURCE_CONT="568898c11ea3e902b777c314a542083ed7198a33a62b1800fd050fac0c043797";
    private static final String S="Lnet/minecraft/src/ItemStack;",TAG="Lcom/mojang/nbt/tags/CompoundTag;",LIST="Lcom/mojang/nbt/tags/ListTag;",PLAYER="Lnet/minecraft/core/entity/player/Player;",BASE_TILE="Lnet/minecraft/src/TileEntity;";
    private static final String HELPER="com/legacybridge/LegacyE22SmeltingPackCompat",STATE="LLE22SmeltingPack",CAPACITY="LLE22SmeltingPackBurnCapacity",FULL_BURN="LLE22SmeltingPackFullBurn";
    private LegacyE22SmeltingPackCompat(){}
    static boolean matches(byte[] bytes){String name=new ClassReader(bytes).getClassName();return (name.equals(TILE)&&LegacyPortalOriginCompat.sourceClass(bytes,SOURCE_TILE))||(name.equals(CONT)&&LegacyPortalOriginCompat.sourceClass(bytes,SOURCE_CONT));}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(node.name.equals(TILE))patchTile(node);else if(node.name.equals(CONT))patchContainer(node);else throw new IllegalStateException("E22 Smelting Pack source class shape");
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static void patchTile(ClassNode node){
        int check=0,read=0,write=0,gauge=0;
        for(var method:node.methods){
            if(method.name.equals("canSmelt")&&method.desc.equals("()Z")){
                AbstractInsnNode cut=null;
                for(var instruction:method.instructions.toArray())if(instruction instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/src/FurnaceRecipes")&&call.name.equals("getSmeltingResult")&&call.desc.equals("("+S+")"+S)&&instruction.getNext() instanceof VarInsnNode store&&store.getOpcode()==ASTORE&&store.var==1){cut=store;break;}
                if(cut==null)throw new IllegalStateException("E22 original Smelting Pack physical source lookup not found");
                while(cut.getNext()!=null)method.instructions.remove(cut.getNext());method.localVariables=null;
                method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,TILE,"furnaceItemStacks","["+S));method.instructions.add(new VarInsnNode(ALOAD,1));
                method.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"outputFits","(["+S+S+")Z",false));method.instructions.add(new InsnNode(IRETURN));check++;
            }else if(method.name.equals("readAdditionalData")&&method.desc.equals("("+TAG+")V")){
                for(var ins:method.instructions.toArray())if(ins.getOpcode()==RETURN){
                    InsnList add=new InsnList();add.add(new VarInsnNode(ALOAD,0));add.add(new VarInsnNode(ALOAD,1));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TILE,"furnaceBurnTime","I"));
                    add.add(new MethodInsnNode(INVOKESTATIC,HELPER,"loadBurn","("+TAG+"I)I",false));add.add(new FieldInsnNode(PUTFIELD,TILE,"furnaceBurnTime","I"));
                    add.add(new VarInsnNode(ALOAD,0));add.add(new VarInsnNode(ALOAD,1));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TILE,"furnaceBurnTime","I"));
                    add.add(new MethodInsnNode(INVOKESTATIC,HELPER,"loadGaugeCapacity","("+TAG+"I)I",false));add.add(new FieldInsnNode(PUTFIELD,TILE,"currentItemBurnTime","I"));method.instructions.insertBefore(ins,add);read++;
                }
            }else if(method.name.equals("writeAdditionalData")&&method.desc.equals("("+TAG+")V")){
                for(var ins:method.instructions.toArray())if(ins.getOpcode()==RETURN){
                    InsnList add=new InsnList();add.add(new VarInsnNode(ALOAD,1));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TILE,"furnaceBurnTime","I"));add.add(new VarInsnNode(ALOAD,0));add.add(new FieldInsnNode(GETFIELD,TILE,"currentItemBurnTime","I"));
                    add.add(new MethodInsnNode(INVOKESTATIC,HELPER,"saveBurnAndGauge","("+TAG+"II)V",false));method.instructions.insertBefore(ins,add);write++;
                }
            }else if(method.name.equals("getBurnTimeRemainingScaled")&&method.desc.equals("(I)I")){
                method.instructions.clear();method.tryCatchBlocks.clear();method.localVariables=null;
                method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,TILE,"furnaceBurnTime","I"));method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,TILE,"currentItemBurnTime","I"));method.instructions.add(new VarInsnNode(ILOAD,1));
                method.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"scaledCharge","(III)I",false));method.instructions.add(new InsnNode(IRETURN));gauge++;
            }
        }
        if(check!=1||read!=1||write!=1||gauge!=1)throw new IllegalStateException("E22 Smelting Pack exact source tile shape "+check+"/"+read+"/"+write+"/"+gauge);
        Logger.info("[E22] exact Smelting Pack complete native output admission and persistent bounded burn gauge");
    }
    private static void tile(InsnList ins){ins.add(new VarInsnNode(ALOAD,0));ins.add(new FieldInsnNode(GETFIELD,CONT,"furnace","L"+TILE+";"));}
    private static MethodNode override(ClassNode node,String name,String desc){
        if(node.methods.stream().anyMatch(m->m.name.equals(name)&&m.desc.equals(desc)))throw new IllegalStateException("E22 Smelting Pack unexpected original container override "+name);
        MethodNode result=new MethodNode(ACC_PUBLIC,name,desc,null,null);node.methods.add(result);return result;
    }
    private static void patchContainer(ClassNode node){
        if(!SUPER.equals(node.superName)||node.fields.stream().noneMatch(f->f.name.equals("furnace")&&f.desc.equals("L"+TILE+";")))throw new IllegalStateException("E22 Smelting Pack original container shape");
        var save=override(node,"writeToNBT","("+LIST+")"+LIST).instructions;
        save.add(new VarInsnNode(ALOAD,0));save.add(new VarInsnNode(ALOAD,1));save.add(new MethodInsnNode(INVOKESPECIAL,SUPER,"writeToNBT","("+LIST+")"+LIST,false));save.add(new VarInsnNode(ASTORE,2));
        tile(save);save.add(new VarInsnNode(ALOAD,2));save.add(new MethodInsnNode(INVOKESTATIC,HELPER,"writeActual","("+BASE_TILE+LIST+")V",false));save.add(new VarInsnNode(ALOAD,2));save.add(new InsnNode(ARETURN));
        var load=override(node,"readFromNBT","("+LIST+")V").instructions;
        load.add(new VarInsnNode(ALOAD,0));load.add(new VarInsnNode(ALOAD,1));load.add(new MethodInsnNode(INVOKESTATIC,HELPER,"ordinaryEntries","("+LIST+")"+LIST,false));load.add(new MethodInsnNode(INVOKESPECIAL,SUPER,"readFromNBT","("+LIST+")V",false));
        tile(load);load.add(new VarInsnNode(ALOAD,1));load.add(new MethodInsnNode(INVOKESTATIC,HELPER,"readActual","("+BASE_TILE+LIST+")V",false));load.add(new InsnNode(RETURN));
        var drop=override(node,"dropItems","("+PLAYER+")V").instructions;
        drop.add(new VarInsnNode(ALOAD,0));drop.add(new VarInsnNode(ALOAD,1));drop.add(new MethodInsnNode(INVOKESPECIAL,SUPER,"dropItems","("+PLAYER+")V",false));
        for(int i=0;i<3;i++){
            drop.add(new VarInsnNode(ALOAD,0));drop.add(new VarInsnNode(ALOAD,1));tile(drop);drop.add(new InsnNode(ICONST_0+i));drop.add(new MethodInsnNode(INVOKEVIRTUAL,TILE,"getStackInSlot","(I)"+S,false));
            drop.add(new MethodInsnNode(INVOKEVIRTUAL,CONT,"dropItemStack","("+PLAYER+S+")V",false));
            tile(drop);drop.add(new InsnNode(ICONST_0+i));drop.add(new InsnNode(ACONST_NULL));drop.add(new MethodInsnNode(INVOKEVIRTUAL,TILE,"setInventorySlotContents","(I"+S+")V",false));
        }
        for(String field:new String[]{"furnaceBurnTime","currentItemBurnTime","furnaceCookTime"}){tile(drop);drop.add(new InsnNode(ICONST_0));drop.add(new FieldInsnNode(PUTFIELD,TILE,field,"I"));}
        drop.add(new InsnNode(RETURN));Logger.info("[E22] exact Smelting Pack source container saves/restores/drops its real three furnace slots");
    }
    public static boolean outputFits(ItemStack[] slots,ItemStack result){
        if(slots==null||slots.length!=3||slots[0]==null||slots[0].stackSize<=0||result==null)return false;
        var out=result.toCore();if(out==null||out.getItem()==null||out.stackSize<=0)return false;
        int limit=Math.min(64,out.getMaxStackSize());ItemStack current=slots[2];if(current==null)return out.stackSize<=limit;
        var in=current.toCore();return current.itemID==result.itemID&&in!=null&&in.stackSize>0&&in.getItem()==out.getItem()&&in.getMetadata()==out.getMetadata()&&Objects.equals(in.getData(),out.getData())&&(long)in.stackSize+out.stackSize<=Math.min(limit,in.getMaxStackSize());
    }
    public static void writeActual(TileEntity tile,ListTag list){CompoundTag state=new CompoundTag();tile.writeAdditionalData(state);CompoundTag entry=new CompoundTag();entry.putByte("Slot",(byte)-1);entry.putCompound(STATE,state);list.addTag(entry);}
    public static ListTag ordinaryEntries(ListTag list){ListTag out=new ListTag();for(int i=0;i<list.tagCount();i++){var tag=list.tagAt(i);if(!(tag instanceof CompoundTag e)||!e.containsKey(STATE))out.addTag(tag);}return out;}
    public static void readActual(TileEntity tile,ListTag list){for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof CompoundTag e&&e.containsKey(STATE)){tile.readAdditionalData(e.getCompound(STATE));return;}}
    public static void saveBurnAndGauge(CompoundTag tag,int burn,int capacity){tag.putInt(FULL_BURN,Math.max(0,burn));tag.putInt(CAPACITY,burn>0?Math.max(burn,capacity):0);}
    public static int loadBurn(CompoundTag tag,int source){int saved=tag.getIntegerOrDefault(FULL_BURN,-1);return saved>=0&&(short)saved==source?saved:Math.max(0,source);}
    public static int loadGaugeCapacity(CompoundTag tag,int burn){return burn<=0?0:Math.max(burn,tag.getIntegerOrDefault(CAPACITY,0));}
    public static int scaledCharge(int burn,int capacity,int scale){if(burn<=0||scale<=0)return 0;return (int)Math.min(scale,((long)burn*scale)/Math.max(burn,capacity));}
}
