package com.legacybridge;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyBuildCraftDiamondFilter {
    private LegacyBuildCraftDiamondFilter(){}
    private static final String HASH="bfd5c5e00c43e0691bb1486ae32a88b87f27dd6869a4c1a4f07f98ea9f4d2490";
    private static final String SELF="com/legacybridge/LegacyBuildCraftDiamondFilter";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";

    private static boolean contested(int id){
        return LegacyIdMap.itemIdConflicted(id)||(id>0&&id<256&&LegacyIdMap.blockIdConflicted(id));
    }
    private static net.minecraft.core.item.ItemStack painted(ItemStack s){
        if(s==null||s.itemID<30000||s.itemID>=32000)return null;
        var core=s.toCore();





        if(core==null||core.getItem()!=net.minecraft.core.block.Blocks.PLANKS_OAK_PAINTED.asItem()
                ||s.originalRecipeItem()!=core.getItem()||core.getMetadata()<0||core.getMetadata()>=16
                ||LegacyIdMap.legacyItemId(core.getItem())>=0
                ||LegacyIdMap.exactLegacyBlockId(net.minecraft.core.block.Blocks.PLANKS_OAK_PAINTED)>=0)return null;
        var round=ItemStack.of(core);
        return round!=null&&round.itemID>=30000&&round.itemID<32000&&round.getItemDamage()==s.getItemDamage()?core:null;
    }
    public static boolean matchesId(ItemStack filter,ItemStack moving){
        var paintedFilter=painted(filter);var paintedMoving=painted(moving);



        if(paintedFilter!=null||paintedMoving!=null)
            return paintedFilter!=null&&paintedMoving!=null;
        if(filter.itemID!=moving.itemID)return false;
        if(!contested(filter.itemID))return true;
        var a=filter.toCore();var b=moving.toCore();
        return a!=null&&b!=null&&a.getItem()==b.getItem();
    }
    public static boolean damageable(ItemStack moving){
        var painted=painted(moving);
        if(painted!=null)return painted.getItem().getMaxDamage()>0;





        int id=moving.itemID;
        if(!contested(id)&&id>=0&&id<Item.itemsList.length){
            Item legacy=Item.itemsList[id];
            if(legacy!=null)return legacy.isDamagable();
        }
        var stack=moving.toCore();
        return stack!=null&&(stack.getItem() instanceof Item exact?exact.isDamagable():stack.getItem().getMaxDamage()>0);
    }

    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean field(AbstractInsnNode n,int op,String owner,String name,String desc){
        return n instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);
    }
    private static boolean local(AbstractInsnNode n,int op,int slot){return n instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==slot;}
    private static boolean id(AbstractInsnNode n){return field(n,Opcodes.GETFIELD,"iz","c","I");}
    private static boolean moving(AbstractInsnNode n){return field(n,Opcodes.GETFIELD,"buildcraft/api/EntityPassiveItem","item","Liz;");}
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        if(!r.getClassName().equals("buildcraft/transport/TileDiamondPipe")||!LegacyPortalOriginCompat.sourceClass(bytes,HASH))return bytes;
        var c=new ClassNode();r.accept(c,0);int pair=0,damage=0;
        for(var m:c.methods)if(m.name.equals("getPossibleMovements")&&m.desc.equals("(Lbuildcraft/api/Position;Lbuildcraft/api/EntityPassiveItem;)Ljava/util/LinkedList;"))
            for(var i:m.instructions.toArray()){
                if(local(i,Opcodes.ALOAD,10)&&id(next(i))){
                    var first=next(i);var load=next(first);var item=next(load);var second=next(item);var jump=next(second);
                    if(!local(load,Opcodes.ALOAD,2)||!moving(item)||!id(second)||!(jump instanceof JumpInsnNode j)||j.getOpcode()!=Opcodes.IF_ICMPNE)continue;
                    m.instructions.remove(first);m.instructions.remove(second);
                    m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"matchesId","("+STACK+STACK+")Z",false));
                    j.setOpcode(Opcodes.IFEQ);pair++;
                }
                if(field(i,Opcodes.GETSTATIC,"gm","c","[Lgm;")){
                    var load=next(i);var item=next(load);var id=next(item);var arr=next(id);var call=next(arr);
                    if(!local(load,Opcodes.ALOAD,2)||!moving(item)||!id(id)||arr==null||arr.getOpcode()!=Opcodes.AALOAD
                      ||!(call instanceof MethodInsnNode method)||!method.owner.equals("buildcraft/core/CoreProxy")||!method.name.equals("isDamageable")||!method.desc.equals("(Lgm;)Z"))continue;
                    m.instructions.remove(i);m.instructions.remove(id);m.instructions.remove(arr);
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"damageable","("+STACK+")Z",false));damage++;
                }
            }
        if(pair!=1||damage!=1)throw new IllegalStateException("Exact BuildCraft Diamond Pipe predicate mismatch "+pair+"/"+damage);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] exact original TileDiamondPipe physical item filter");return writer.toByteArray();
    }
}
