package com.legacybridge;

import java.io.File;
import java.util.Objects;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyPlasticExtractorCompat implements Opcodes {
    private static final String ARCHIVE="77fa2e90e435536f3506c3af8f6fad72c11969e54be5c0723a159676625f5c46";
    private static final String SOURCE="79334a1893e42dc33340668427a84650c95d0088eddc6b9126b60b2621e17ff5";
    private static final String TYPE="TileEntityExtract", S="Lnet/minecraft/src/ItemStack;";
    private LegacyPlasticExtractorCompat(){}
    static boolean verified(File jar){try{return jar.length()==325198L&&ARCHIVE.equals(LegacyArchiveCache.fingerprint(jar.toPath()));}catch(Exception ex){return false;}}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(TYPE)&&LegacyPortalOriginCompat.sourceClass(bytes,SOURCE);}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int count=0;
        for(var method:node.methods)if(method.name.equals("canSmelt")&&method.desc.equals("()Z")){


            AbstractInsnNode cut=null;
            for(var instruction:method.instructions.toArray())if(instruction instanceof MethodInsnNode call&&call.owner.equals("ExtractRecipes")&&call.name.equals("getExtractionResult")&&call.desc.equals("(I)"+S)
                &&instruction.getNext() instanceof VarInsnNode store&&store.getOpcode()==ASTORE&&store.var==2){cut=store;break;}
            if(cut==null)throw new IllegalStateException("PlasticCraft exact extractor source lookup not found");
            while(cut.getNext()!=null)method.instructions.remove(cut.getNext());
            method.localVariables=null;
            method.instructions.add(new VarInsnNode(ALOAD,0));
            method.instructions.add(new FieldInsnNode(GETFIELD,TYPE,"extractorItemStacks","["+S));
            method.instructions.add(new VarInsnNode(ALOAD,1));
            method.instructions.add(new VarInsnNode(ALOAD,2));
            method.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyPlasticExtractorCompat","outputsFit","(["+S+S+S+")Z",false));
            method.instructions.add(new InsnNode(IRETURN));count++;
        }
        if(count!=1)throw new IllegalStateException("PlasticCraft extractor exact source patch count "+count);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[plasticcraft] exact extractor dual-result capacity and physical identity admission");return writer.toByteArray();
    }
    public static boolean outputsFit(ItemStack[] slots,ItemStack main,ItemStack byproduct){
        return slots!=null&&slots.length==4&&slots[0]!=null&&slots[0].stackSize>0&&main!=null&&fits(slots[2],main)&&fits(slots[3],byproduct);
    }
    private static boolean fits(ItemStack current,ItemStack result){

        if(result==null)return true;
        var out=result.toCore();
        if(out==null||out.getItem()==null||out.stackSize<=0)return false;
        int limit=Math.min(64,out.getMaxStackSize());
        if(current==null)return out.stackSize<=limit;
        var in=current.toCore();


        return current.itemID==result.itemID&&in!=null&&in.stackSize>0&&in.getItem()==out.getItem()&&in.getMetadata()==out.getMetadata()&&Objects.equals(in.getData(),out.getData())
            &&(long)in.stackSize+out.stackSize<=Math.min(limit,in.getMaxStackSize());
    }
}
