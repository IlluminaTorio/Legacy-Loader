package com.legacybridge;

import net.minecraft.src.ItemStack;
import net.minecraft.src.IInventory;
import net.minecraft.src.TileEntity;
import net.minecraft.src.CraftingManager;
import net.minecraft.src.InventoryCrafting;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.core.data.registry.Registries;
import java.util.Objects;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyBuildCraftAutoWorkbench {
    private LegacyBuildCraftAutoWorkbench(){}
    private static final String HASH="f7cff7050b1bde4f2f90baf3200493b2c4f3d23b12f2b088547368509e8284f3";
    private static final String OWNER="buildcraft/factory/TileAutoWorkbench";
    private static final String POINTER=OWNER+"$StackPointer";
    private static final String SELF="com/legacybridge/LegacyBuildCraftAutoWorkbench";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private static final String OLD_SIDE="(IILbuildcraft/api/Orientations;)L"+POINTER+";";
    private static final String NEW_SIDE="(IILbuildcraft/api/Orientations;Liz;)L"+POINTER+";";
    private static final String OLD_FIND="(II)L"+POINTER+";";
    private static final String NEW_FIND="(IILiz;)L"+POINTER+";";
    private static final String FIND="lb$nativeNearbyItem",SIDE="lb$nativeNearbyItemFromOrientation";

    private static TileEntityChest chest(IInventory inventory){
        if(!(inventory instanceof TileEntity t)||t.worldObj==null||t.tilePos==null||
                !t.getClass().getName().equals("com.legacybridge.bridge.LegacyBuildCraftPipeCompat$Chest"))return null;
        var world=t.worldObj;var pos=t.tilePos;
        var actual=world.getTileEntity(pos);
        return actual instanceof TileEntityChest c&&c.worldObj==world&&c.tilePos.equals(pos)&&
                world.getBlockType(pos).getLogic() instanceof BlockLogicChest?c:null;
    }
    private static boolean tagged(net.minecraft.core.item.ItemStack s){return s.getData()!=null&&!s.getData().getValues().isEmpty();}
    private static boolean sameKind(net.minecraft.core.item.ItemStack a,net.minecraft.core.item.ItemStack b){
        return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&
                (!tagged(a)&&!tagged(b)||tagged(a)&&tagged(b)&&Objects.equals(a.getData().getValue(),b.getData().getValue()));
    }
    private static net.minecraft.core.item.ItemStack known(ItemStack s){
        if(s==null||s.stackSize<=0)return null;
        var core=s.toCore();if(core==null)return null;
        if(s.backing==null&&s.originalRecipeItem()==null&&s.originalNamedBlock()==null)return null;
        var round=ItemStack.of(core);
        return round!=null&&round.itemID==s.itemID&&round.getItemDamage()==s.getItemDamage()?core:null;
    }
    private static ItemStack view(TileEntityChest c,int slot){
        if(c==null||slot<0||slot>=c.getContainerSize())return null;
        var core=c.getItem(slot);if(core==null||core.stackSize<=0)return null;
        var s=ItemStack.of(core.copy());


        var round=known(s);
        return s!=null&&s.getItem()!=null&&sameKind(core,round)&&core.stackSize==round.stackSize?s:null;
    }
    public static ItemStack read(IInventory inventory,int slot){
        var s=view(chest(inventory),slot);
        return s!=null?s:inventory.getStackInSlot(slot);
    }
    public static boolean physicalMatch(IInventory inventory,ItemStack candidate,ItemStack ghost){
        if(chest(inventory)==null)return true;
        var wanted=known(ghost);
        if(wanted==null)return true;
        return sameKind(known(candidate),wanted);
    }


    public static ItemStack withdraw(IInventory inventory,int slot,int amount,ItemStack before){
        var chest=chest(inventory);var v=view(chest,slot);
        if(v==null){inventory.decrStackSize(slot,amount);return before;}
        if(amount!=1||!sameKind(known(v),known(before)))return null;
        var removed=chest.removeItem(slot,1);
        if(removed==null)return null;
        chest.setChanged();return ItemStack.of(removed);
    }


    public static boolean rollback(IInventory inventory,int slot,ItemStack unit){
        var chest=chest(inventory);var core=known(unit);
        if(chest==null||core==null||core.stackSize!=1||slot<0||slot>=chest.getContainerSize())return false;
        var old=chest.getItem(slot);
        if(old==null){chest.setItem(slot,core.copy());chest.setChanged();return true;}
        if(!sameKind(old,core)||old.stackSize>=Math.min(chest.getMaxStackSize(),old.getMaxStackSize()))
            return false;
        old.stackSize++;chest.setChanged();return true;
    }


    public static void container(IInventory inventory,int slot,ItemStack stack){
        var chest=chest(inventory);var core=known(stack);
        if(chest!=null&&core!=null&&core.stackSize==1&&slot>=0&&slot<chest.getContainerSize()&&chest.getItem(slot)==null){
            chest.setItem(slot,core.copy());chest.setChanged();
        }else inventory.setInventorySlotContents(slot,stack);
    }




    public static ItemStack recipe(CraftingManager manager,InventoryCrafting inventory){
        if(inventory==null)return null;
        int n=inventory.getWidth()*inventory.getHeight();boolean corrected=false;
        var slots=new net.minecraft.core.item.ItemStack[n];
        for(int i=0;i<n;i++){
            var stack=inventory.getStackInSlot(i);if(stack==null)continue;
            Object oldBlock=null;
            if(stack.itemID>=0&&stack.itemID<256){
                oldBlock=LegacyIdMap.blockHandleById(stack.itemID);
                if(oldBlock==null)oldBlock=VanillaBlocks.byLegacyId(stack.itemID);
            }
            if(oldBlock instanceof net.minecraft.core.block.Block<?> b){
                var old=new net.minecraft.core.item.ItemStack(b,stack.stackSize,stack.itemDamage);
                var actual=known(stack);
                if(actual!=null&&!sameKind(old,actual)){slots[i]=actual;corrected=true;}
                else slots[i]=old;
            }else slots[i]=stack.toCore();
            if(slots[i]==null)return null;
        }
        if(!corrected)return manager.findMatchingRecipe(inventory);
        try{
            var grid=new ContainerCrafting(null,inventory.getWidth(),inventory.getHeight());
            var field=grid.getClass().getDeclaredField("items");field.setAccessible(true);
            var items=(net.minecraft.core.item.ItemStack[])field.get(grid);
            System.arraycopy(slots,0,items,0,slots.length);
            var out=Registries.RECIPES.findMatchingRecipe(grid);
            return out==null?null:ItemStack.of(out);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Exact AutoWorkbench physical crafting grid",e);}
    }






    public static boolean inputMatches(ItemStack slot,ItemStack incoming){
        if(!LegacyBuildCraftDiamondFilter.matchesId(slot,incoming))return false;
        var a=slot.toCore();var b=incoming.toCore();
        boolean exactA=slot.backing!=null||slot.originalRecipeItem()!=null||slot.originalNamedBlock()!=null;
        boolean exactB=incoming.backing!=null||incoming.originalRecipeItem()!=null||incoming.originalNamedBlock()!=null;
        return !exactA&&!exactB||sameKind(a,b);
    }






    public static int inputAdd(IInventory inventory,int index,ItemStack incoming,boolean add){
        var slot=inventory.getStackInSlot(index);
        if(slot==null||slot.getItem()==incoming.getItem())return -1;
        var a=slot.toCore();var b=incoming.toCore();
        if((slot.backing==null&&slot.originalRecipeItem()==null&&slot.originalNamedBlock()==null)||
           (incoming.backing==null&&incoming.originalRecipeItem()==null&&incoming.originalNamedBlock()==null)||
           !inputMatches(slot,incoming)||slot.getItemDamage()!=incoming.getItemDamage()||!sameKind(a,b))return -1;
        int n=ItemStack.legacyStackCount(slot);
        if(n+1>slot.getMaxStackSize())return 0;
        if(add){ItemStack.legacyStackCount(slot,n+1);ItemStack.legacyStackCount(incoming,ItemStack.legacyStackCount(incoming)-1);}
        return 1;
    }

    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean local(AbstractInsnNode i,int opcode,int slot){return i instanceof VarInsnNode v&&v.getOpcode()==opcode&&v.var==slot;}
    private static boolean call(AbstractInsnNode i,int opcode,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.getOpcode()==opcode&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean field(AbstractInsnNode i,String owner,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);}
    private static MethodNode cloneWithGhost(MethodNode original,String name,String desc,int ghost){
        var m=new MethodNode(Opcodes.ASM9,Opcodes.ACC_PRIVATE,name,desc,null,original.exceptions.toArray(String[]::new));original.accept(m);
        for(var i:m.instructions.toArray()){
            if(i instanceof VarInsnNode v&&v.var>=ghost)v.var++;
            if(i instanceof IincInsnNode v&&v.var>=ghost)v.var++;
        }
        if(m.localVariables!=null)for(var v:m.localVariables)if(v.index>=ghost)v.index++;
        m.maxLocals++;
        return m;
    }
    private static void pointer(InsnList ins,int slot,String name,String desc){
        ins.add(new VarInsnNode(Opcodes.ALOAD,slot));ins.add(new FieldInsnNode(Opcodes.GETFIELD,POINTER,name,desc));
    }
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        if(!r.getClassName().equals(OWNER)||!LegacyPortalOriginCompat.sourceClass(bytes,HASH))return bytes;
        var c=new ClassNode();r.accept(c,0);
        MethodNode find=null,side=null;int lookup=0,recipe=0,returns=0,rollback=0,input=0,inputAdd=0;
        for(var m:c.methods){
            if(m.name.equals("getNearbyItem")&&m.desc.equals(OLD_FIND))find=cloneWithGhost(m,FIND,NEW_FIND,3);
            if(m.name.equals("getNearbyItemFromOrientation")&&m.desc.equals(OLD_SIDE))side=cloneWithGhost(m,SIDE,NEW_SIDE,4);
            if(m.name.equals("addItem")&&m.desc.equals("(Liz;ZLbuildcraft/api/Orientations;)Z"))
                for(var i:m.instructions.toArray()){
                    if(call(i,Opcodes.INVOKEVIRTUAL,"buildcraft/core/StackUtil","tryAdding","(Llw;IZZ)Z")){
                        var empty=prior(i);var add=prior(empty);var index=prior(add);var inv=prior(index);var util=prior(inv);
                        if(empty==null||empty.getOpcode()!=Opcodes.ICONST_0||!local(add,Opcodes.ILOAD,2)||!local(index,Opcodes.ILOAD,6)||
                           !local(inv,Opcodes.ALOAD,0)||!local(util,Opcodes.ALOAD,4))throw new IllegalStateException("Exact AutoWorkbench input source stack");
                        var fallback=new LabelNode();var after=new LabelNode();var ins=new InsnList();
                        ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new VarInsnNode(Opcodes.ILOAD,6));ins.add(new VarInsnNode(Opcodes.ALOAD,1));ins.add(new VarInsnNode(Opcodes.ILOAD,2));
                        ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"inputAdd","("+INV+"I"+STACK+"Z)I",false));
                        ins.add(new InsnNode(Opcodes.DUP));ins.add(new InsnNode(Opcodes.ICONST_M1));
                        ins.add(new JumpInsnNode(Opcodes.IF_ICMPEQ,fallback));ins.add(new JumpInsnNode(Opcodes.GOTO,after));ins.add(fallback);ins.add(new InsnNode(Opcodes.POP));
                        m.instructions.insertBefore(util,ins);m.instructions.insert(i,after);inputAdd++;
                    }
                    if(!local(i,Opcodes.ALOAD,8))continue;
                    var first=next(i);var load=next(first);var second=next(load);var branch=next(second);
                    if(!field(first,"iz","c","I")||!local(load,Opcodes.ALOAD,1)||!field(second,"iz","c","I")||
                            !(branch instanceof JumpInsnNode jump)||jump.getOpcode()!=Opcodes.IF_ICMPNE)continue;
                    m.instructions.remove(first);m.instructions.remove(second);
                    m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"inputMatches","("+STACK+STACK+")Z",false));
                    jump.setOpcode(Opcodes.IFEQ);input++;
                }
            if(m.name.equals("extractItem")&&m.desc.equals("(ZLbuildcraft/api/Orientations;)Liz;"))
                for(var i:m.instructions.toArray()){
                    if(call(i,Opcodes.INVOKEVIRTUAL,OWNER,"getNearbyItem",OLD_FIND)){
                        m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,6));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESPECIAL,OWNER,FIND,NEW_FIND,false));lookup++;
                    }
                    if(call(i,Opcodes.INVOKEVIRTUAL,"hk","a","(Lmq;)Liz;")){
                        m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"recipe","(Lnet/minecraft/src/CraftingManager;Lnet/minecraft/src/InventoryCrafting;)"+STACK,false));recipe++;
                    }
                    if(call(i,Opcodes.INVOKEINTERFACE,"lw","a","(ILiz;)V")){
                        m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"container","("+INV+"I"+STACK+")V",false));returns++;
                    }
                }
            if(m.name.equals("resetPointers")&&m.desc.equals("(Ljava/util/LinkedList;)V")){
                AbstractInsnNode start=null;LabelNode after=null;
                for(var i:m.instructions.toArray()){
                    if(start==null&&call(i,Opcodes.INVOKEINTERFACE,"lw","f_","(I)Liz;")){var b=prior(i);var a=prior(b);var f=prior(a);var begin=prior(f);
                        if(field(b,POINTER,"index","I")&&local(a,Opcodes.ALOAD,3)&&field(f,POINTER,"inventory","Llw;")&&local(begin,Opcodes.ALOAD,3))start=begin;}
                    if(call(i,Opcodes.INVOKEINTERFACE,"lw","a","(ILiz;)V")&&next(i) instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.GOTO)after=jump.label;
                }
                if(start!=null&&after!=null){var ins=new InsnList();pointer(ins,3,"inventory","Llw;");pointer(ins,3,"index","I");pointer(ins,3,"item","Liz;");
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"rollback","("+INV+"I"+STACK+")Z",false));
                    ins.add(new JumpInsnNode(Opcodes.IFNE,after));m.instructions.insertBefore(start,ins);rollback++;}
            }
        }
        if(find==null||side==null||lookup!=1||recipe!=1||returns!=1||rollback!=1||input!=1||inputAdd!=1)throw new IllegalStateException("Exact AutoWorkbench outer source mismatch "+lookup+"/"+recipe+"/"+returns+"/"+rollback+"/"+input+"/"+inputAdd);
        int directions=0,world=0,read=0,match=0,withdraw=0;
        for(var i:find.instructions.toArray())if(call(i,Opcodes.INVOKEVIRTUAL,OWNER,"getNearbyItemFromOrientation",OLD_SIDE)){
            find.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,3));find.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESPECIAL,OWNER,SIDE,NEW_SIDE,false));directions++;
        }
        LabelNode nextSlot=null;
        for(var i:side.instructions.toArray())if(call(i,Opcodes.INVOKEVIRTUAL,"iz","i","()I")){
            var expected=next(i);var jump=next(expected);
            if(local(expected,Opcodes.ILOAD,2)&&jump instanceof JumpInsnNode j&&j.getOpcode()==Opcodes.IF_ICMPNE){
                nextSlot=j.label;var ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,7));ins.add(new VarInsnNode(Opcodes.ALOAD,9));ins.add(new VarInsnNode(Opcodes.ALOAD,4));
                ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"physicalMatch","("+INV+STACK+STACK+")Z",false));ins.add(new JumpInsnNode(Opcodes.IFEQ,nextSlot));side.instructions.insert(jump,ins);match++;
            }
        }
        if(nextSlot==null)throw new IllegalStateException("Exact AutoWorkbench ingredient comparison not found");
        for(var i:side.instructions.toArray()){
            if(call(i,Opcodes.INVOKEVIRTUAL,"fd","b","(III)Low;")){
                side.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftPipeCompat","pipeTile","(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/TileEntity;",false));world++;
            }
            if(call(i,Opcodes.INVOKEINTERFACE,"lw","f_","(I)Liz;")){
                side.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"read","("+INV+"I)"+STACK,false));read++;
            }
            if(call(i,Opcodes.INVOKEINTERFACE,"lw","a","(II)Liz;")){
                var pop=next(i);if(pop==null||pop.getOpcode()!=Opcodes.POP)continue;
                side.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,9));side.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"withdraw","("+INV+"II"+STACK+")"+STACK,false));
                var store=new VarInsnNode(Opcodes.ASTORE,9);side.instructions.set(pop,store);
                var check=new InsnList();check.add(new VarInsnNode(Opcodes.ALOAD,9));check.add(new JumpInsnNode(Opcodes.IFNULL,nextSlot));side.instructions.insert(store,check);withdraw++;
            }
        }
        if(directions!=6||world!=1||read!=1||match!=1||withdraw!=1)throw new IllegalStateException("Exact AutoWorkbench physical ingredient loop mismatch "+directions+"/"+world+"/"+read+"/"+match+"/"+withdraw);
        c.methods.add(find);c.methods.add(side);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] exact original TileAutoWorkbench physical native ingredient selection and rollback");return writer.toByteArray();
    }
}
