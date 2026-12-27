package com.legacybridge;

import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.entity.TileEntityChest;
import java.util.Objects;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyBuildCraftPipeChest {
    private LegacyBuildCraftPipeChest(){}
    private static final String HASH="c912e24ef319bf01b67118476cc52fa158f5eda2c90cc311c7036e43202b84c1";
    private static final String SELF="com/legacybridge/LegacyBuildCraftPipeChest";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";
    private static final String TILE="Lnet/minecraft/src/TileEntity;";
    private static TileEntityChest chest(TileEntity t){
        if(t==null||t.worldObj==null||t.tilePos==null||
                !t.getClass().getName().equals("com.legacybridge.bridge.LegacyBuildCraftPipeCompat$Chest"))return null;
        var world=t.worldObj;var pos=t.tilePos;
        var actual=world.getTileEntity(pos);
        return actual instanceof TileEntityChest c&&c.worldObj==world&&c.tilePos.equals(pos)&&
                world.getBlockType(pos).getLogic() instanceof BlockLogicChest?c:null;
    }
    private static boolean tagged(net.minecraft.core.item.ItemStack s){
        return s.getData()!=null&&!s.getData().getValues().isEmpty();
    }
    private static net.minecraft.core.item.ItemStack exact(ItemStack s){
        if(s==null||s.stackSize<=0)return null;
        var core=s.toCore();if(core==null)return null;



        if(s.backing==null&&s.originalRecipeItem()==null&&s.originalNamedBlock()==null)return null;
        var round=ItemStack.of(core);
        if(round==null||round.getItemDamage()!=s.getItemDamage())return null;
        int id=s.itemID;









        boolean painted=core.getItem()==net.minecraft.core.block.Blocks.PLANKS_OAK_PAINTED.asItem()
                &&s.originalRecipeItem()==core.getItem()
                &&core.getMetadata()>=0&&core.getMetadata()<16
                &&LegacyIdMap.legacyItemId(core.getItem())<0
                &&LegacyIdMap.exactLegacyBlockId(net.minecraft.core.block.Blocks.PLANKS_OAK_PAINTED)<0
                &&id>=30000&&id<32000&&round.itemID>=30000&&round.itemID<32000;
        if(round.itemID!=id&&!painted)return null;
        boolean contested=LegacyIdMap.itemIdConflicted(id)||(id>0&&id<256&&LegacyIdMap.blockIdConflicted(id));
        boolean stockVariant=LegacyVanillaVariants.itemFamily(core.getItem())>0&&round.getItemDamage()!=core.getMetadata();
        return contested||stockVariant||tagged(core)||painted?core:null;
    }
    public static boolean canHandle(TileEntity target,ItemStack stack){
        return chest(target)!=null&&exact(stack)!=null;
    }
    private static boolean same(net.minecraft.core.item.ItemStack a,net.minecraft.core.item.ItemStack b){
        return a!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&
                (!tagged(a)&&!tagged(b)||tagged(a)&&tagged(b)&&Objects.equals(a.getData().getValue(),b.getData().getValue()));
    }



    public static boolean transfer(TileEntity target,ItemStack stack,boolean add){
        var chest=chest(target);var core=exact(stack);
        if(chest==null||core==null)return false;
        int remain=stack.stackSize,initial=remain;
        for(int pass=0;pass<2&&remain>0;pass++)for(int slot=0;slot<chest.getContainerSize()&&remain>0;slot++){
            var present=chest.getItem(slot);
            int limit=Math.min(chest.getMaxStackSize(),core.getMaxStackSize());
            if(pass==0){
                if(!same(present,core))continue;
                limit=Math.min(limit,present.getMaxStackSize());
                int put=Math.min(remain,Math.max(0,limit-present.stackSize));
                if(put<=0)continue;
                if(!add)return true;
                present.stackSize+=put;remain-=put;
            }else if(present==null){
                int put=Math.min(remain,limit);if(put<=0)continue;
                if(!add)return true;
                var copy=core.copy();copy.stackSize=put;
                chest.setItem(slot,copy);remain-=put;
            }
        }
        if(remain!=initial){ItemStack.legacyStackCount(stack,remain);chest.setChanged();}
        return remain!=initial;
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean local(AbstractInsnNode i,int slot){return i instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==slot;}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.getOpcode()==Opcodes.INVOKEVIRTUAL&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean field(AbstractInsnNode i,String owner,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);}
    private static void targetStack(InsnList ins,int target,int entity,boolean nested){
        ins.add(new VarInsnNode(Opcodes.ALOAD,target));ins.add(new VarInsnNode(Opcodes.ALOAD,entity));
        if(nested)ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/transport/TilePipe$EntityData","item","Lbuildcraft/api/EntityPassiveItem;"));
        ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/api/EntityPassiveItem","item","Liz;"));
    }
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        if(!r.getClassName().equals("buildcraft/transport/TilePipe")||!LegacyPortalOriginCompat.sourceClass(bytes,HASH))return bytes;
        var c=new ClassNode();r.accept(c,0);int dry=0,live=0;
        for(var m:c.methods){
            if(m.name.equals("canReceivePipeObjects")&&m.desc.equals("(Lbuildcraft/api/Position;Lbuildcraft/api/EntityPassiveItem;)Z"))
                for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.NEW&&type.desc.equals("buildcraft/core/StackUtil")){
                    var jump=prior(i);if(!(jump instanceof JumpInsnNode j)||j.getOpcode()!=Opcodes.IFEQ)continue;
                    var check=prior(jump);if(!(check instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.INSTANCEOF||!t.desc.equals("lw")||!local(prior(check),3))continue;
                    var original=new LabelNode();var ins=new InsnList();targetStack(ins,3,2,false);
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"canHandle","("+TILE+STACK+")Z",false));
                    ins.add(new JumpInsnNode(Opcodes.IFEQ,original));targetStack(ins,3,2,false);
                    ins.add(new InsnNode(Opcodes.ICONST_0));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"transfer","("+TILE+STACK+"Z)Z",false));ins.add(new InsnNode(Opcodes.IRETURN));ins.add(original);
                    m.instructions.insertBefore(i,ins);dry++;
                }
            if(m.name.equals("moveSolids")&&m.desc.equals("()V"))
                for(var i:m.instructions.toArray())if(call(i,"buildcraft/core/StackUtil","checkAvailableSlot","(Llw;ZLbuildcraft/api/Orientations;)Z")){
                    var reverse=prior(i);var orientation=prior(reverse);var pos=prior(orientation);var flag=prior(pos);var cast=prior(flag);var target=prior(cast);var start=prior(target);var next=next(i);
                    if(!call(reverse,"buildcraft/api/Orientations","reverse","()Lbuildcraft/api/Orientations;")||!field(orientation,"buildcraft/api/Position","orientation","Lbuildcraft/api/Orientations;")||!local(pos,5)||flag==null||flag.getOpcode()!=Opcodes.ICONST_1||!(cast instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.CHECKCAST||!t.desc.equals("lw")||!local(target,6)||!local(start,7)||!(next instanceof JumpInsnNode j)||j.getOpcode()!=Opcodes.IFEQ)continue;
                    var original=new LabelNode();var result=new LabelNode();var ins=new InsnList();targetStack(ins,6,3,true);
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"canHandle","("+TILE+STACK+")Z",false));ins.add(new JumpInsnNode(Opcodes.IFEQ,original));
                    targetStack(ins,6,3,true);ins.add(new InsnNode(Opcodes.ICONST_1));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"transfer","("+TILE+STACK+"Z)Z",false));
                    ins.add(new JumpInsnNode(Opcodes.GOTO,result));ins.add(original);m.instructions.insertBefore(start,ins);m.instructions.insert(i,result);live++;
                }
        }
        if(dry!=1||live!=1)throw new IllegalStateException("Exact BuildCraft TilePipe chest endpoint pattern mismatch "+dry+"/"+live);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] exact original TilePipe physical native chest endpoint");return writer.toByteArray();
    }
}
