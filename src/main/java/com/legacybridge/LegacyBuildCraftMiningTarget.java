package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyBuildCraftMiningTarget {
    private LegacyBuildCraftMiningTarget(){}
    private static final String WELL="a5fa9bc41fc15ef13f28227de24a92ad9357142b9445756e1286891258a0cd1b";
    private static final String QUARRY="b4d66d6700ae626fa9523e024e67752e9d25b3ecfdeb87f9dc7981823f3ef5b2";
    private static final String UTIL="9d2615a9e3e9bd5ddc2479a99cf137a18e88d0b19676c38e64f9b501a0106eae";
    private static final String SELF="com/legacybridge/LegacyBuildCraftMiningTarget";
    private static final String MATCH="(Lnet/minecraft/core/world/World;IIILnet/minecraft/src/Block;)Z";
    private static final String POS="(Lnet/minecraft/core/world/World;III)";
    public static boolean physicalMatches(World world,int x,int y,int z,Block pipe){
        return world!=null&&pipe!=null&&pipe.handle()!=null&&world.getBlockType(new TilePos(x,y,z))==pipe.handle();
    }
    private static Block contestedSource(World w,int x,int y,int z){
        if(w==null)return null;
        var nativeBlock=w.getBlockType(new TilePos(x,y,z));
        if(nativeBlock==null)return null;
        int id=LegacyIdMap.exactLegacyBlockId(nativeBlock);
        if(id<=0||!LegacyIdMap.blockIdConflicted(id))return null;
        var shim=Block.shimOf(nativeBlock);
        return shim!=null&&!shim.vanillaStatic&&shim.handle()==nativeBlock?shim:null;
    }
    public static boolean hasContestedSource(World w,int x,int y,int z){return contestedSource(w,x,y,z)!=null;}



    public static ItemStack contestedDrop(World w,int x,int y,int z){
        Block source=contestedSource(w,x,y,z);if(source==null)return null;
        int meta=w.getBlockData(new TilePos(x,y,z));
        var selected=LegacyDropProvenance.query(()->source.idDropped(meta,w.rand));
        int id=selected.id(),qty=source.quantityDropped(w.rand),damage=source.damageDropped(meta);
        if(id<=0||qty==0)return null;
        if(selected.exact())return ItemStack.of(selected.stack(qty,damage));
        var registration=LegacyContentRegistry.blockOf(source);
        String owner=registration==null?null:registration.modId;
        if(owner==null)return null;
        Object b=LegacyIdMap.blockHandleById(owner,id);
        if(b instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null)
            return ItemStack.of(new net.minecraft.core.item.ItemStack(actual,qty,damage));
        Object item=LegacyIdMap.itemById(owner,id);
        if(item==null&&id<256){
            Object stock=VanillaBlocks.byLegacyId(id);
            if(stock instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null){
                var variant=LegacyVanillaVariants.itemTarget(id,damage);
                if(variant!=null&&variant.asItem()!=null)return ItemStack.of(new net.minecraft.core.item.ItemStack(variant,qty,0));
                return ItemStack.of(new net.minecraft.core.item.ItemStack(actual,qty,damage));
            }
        }
        if(item==null)item=VanillaItems.byLegacyId(id);
        if(item==null&&!LegacyIdMap.itemIdConflicted(id)&&!LegacyIdMap.blockIdConflicted(id))return new ItemStack(id,qty,damage);
        if(item instanceof net.minecraft.src.Item shim)item=shim.toCore();
        if(item instanceof net.minecraft.core.item.Item nativeItem&&nativeItem.id>=0&&nativeItem.id<net.minecraft.core.item.Item.itemsList.length
                &&net.minecraft.core.item.Item.itemsList[nativeItem.id]==nativeItem)
            return ItemStack.of(new net.minecraft.core.item.ItemStack(nativeItem,qty,damage));
        return null;
    }





    public static boolean tryMiningChest(TileEntity source,ItemStack stack){
        return source!=null&&source.getClass().getName().equals("buildcraft.factory.TileMiningWell")&&tryContestedChest(source,stack);
    }



    public static boolean tryQuarryChest(TileEntity source,ItemStack stack){
        return source!=null&&source.getClass().getName().equals("buildcraft.factory.TileQuarry")&&tryContestedChest(source,stack);
    }
    private static boolean tryContestedChest(TileEntity source,ItemStack stack){
        if(stack==null||stack.stackSize<=0||source.worldObj==null)return false;
        var core=stack.toCore();
        if(core==null||core.getData()!=null&&!core.getData().getValues().isEmpty()
                ||!(core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> blockItem))return false;
        var block=blockItem.getBlock();int id=LegacyIdMap.exactLegacyBlockId(block);
        if(id<=0||id!=stack.itemID||!LegacyIdMap.blockIdConflicted(id))return false;
        var actual=Block.shimOf(block);
        if(actual==null||actual.vanillaStatic||actual.handle()!=block)return false;
        var w=source.worldObj;var pos=source.tilePos;
        java.util.List<TileEntityChest> candidates=new java.util.ArrayList<>();
        for(int[] d:new int[][]{{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}}){
            var adjacent=w.getTileEntity(new TilePos(pos.x()+d[0],pos.y()+d[1],pos.z()+d[2]));
            if(adjacent instanceof TileEntityChest chest)candidates.add(chest);
        }
        java.util.Collections.shuffle(candidates,w.rand);
        int remain=stack.stackSize;
        for(var chest:candidates){
            int limit=Math.min(chest.getMaxStackSize(),core.getMaxStackSize());
            for(int pass=0;pass<2&&remain>0;pass++)for(int slot=0;slot<chest.getContainerSize();slot++){
                var current=chest.getItem(slot);
                if(pass==0){
                    if(current==null||current.getItem()!=core.getItem()||current.getMetadata()!=core.getMetadata()
                            ||current.getData()!=null&&!current.getData().getValues().isEmpty())continue;
                    int count=Math.min(remain,Math.max(0,limit-current.stackSize));if(count==0)continue;
                    current.stackSize+=count;remain-=count;chest.setChanged();
                }else if(current==null){
                    int count=Math.min(remain,limit);if(count<=0)continue;
                    chest.setItem(slot,new net.minecraft.core.item.ItemStack(core.getItem(),count,core.getMetadata()));remain-=count;
                }
            }
        }
        ItemStack.legacyStackCount(stack,remain);
        return remain==0;
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);boolean well=r.getClassName().equals("buildcraft/factory/TileMiningWell");
        boolean quarry=r.getClassName().equals("buildcraft/factory/TileQuarry");
        String hash=well?WELL:quarry?QUARRY:r.getClassName().equals("BuildCraftBlockUtil")?UTIL:null;
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(bytes,hash))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int changes=0,sourceFlag=0,chest=0;
        for(var m:c.methods){
            if(well&&m.name.equals("doWork")&&m.desc.equals("()V")){
                for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("BuildCraftFactory")&&f.name.equals("plainPipeBlock")&&f.desc.equals("Lbuildcraft/factory/BlockPlainPipe;")){
                    var p=prior(i);var n=next(i);var j=next(n);
                    if(!(p instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("fd")||!call.name.equals("a")||!call.desc.equals("(III)I"))continue;
                    if(!(n instanceof FieldInsnNode id)||id.getOpcode()!=Opcodes.GETFIELD||!id.owner.equals("buildcraft/factory/BlockPlainPipe")||!id.name.equals("bn")||!id.desc.equals("I"))continue;
                    if(!(j instanceof JumpInsnNode jump)||jump.getOpcode()!=Opcodes.IF_ICMPNE)continue;
                    m.instructions.remove(call);m.instructions.remove(id);
                    m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"physicalMatches",MATCH,false));
                    m.instructions.set(jump,new JumpInsnNode(Opcodes.IFEQ,jump.label));changes++;
                }




                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call
                        &&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("BuildCraftBlockUtil")
                        &&call.name.equals("getItemStackFromBlock")&&call.desc.equals("(Lfd;III)Liz;")){
                    var store=next(i);
                    if(!(store instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ASTORE||v.var!=4)continue;
                    InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,1));
                    ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/factory/TileMiningWell","e","I"));
                    ins.add(new VarInsnNode(Opcodes.ILOAD,2));
                    ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/factory/TileMiningWell","g","I"));
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hasContestedSource",POS+"Z",false));
                    ins.add(new VarInsnNode(Opcodes.ISTORE,11));m.instructions.insert(store,ins);sourceFlag++;
                }
                for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.NEW&&type.desc.equals("buildcraft/core/StackUtil")){
                    InsnList ins=new InsnList();LabelNode original=new LabelNode();
                    ins.add(new VarInsnNode(Opcodes.ILOAD,11));ins.add(new JumpInsnNode(Opcodes.IFEQ,original));
                    ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new VarInsnNode(Opcodes.ALOAD,4));
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"tryMiningChest","(Lnet/minecraft/src/TileEntity;Lnet/minecraft/src/ItemStack;)Z",false));
                    ins.add(new JumpInsnNode(Opcodes.IFEQ,original));ins.add(new InsnNode(Opcodes.RETURN));ins.add(original);
                    m.instructions.insertBefore(i,ins);m.maxLocals=Math.max(m.maxLocals,12);chest++;
                }
            }
            if(quarry&&m.name.equals("positionReached")&&m.desc.equals("(Lbuildcraft/factory/EntityMechanicalArm;)V")){



                JumpInsnNode remove=null;
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call
                        &&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("BuildCraftBlockUtil")
                        &&call.name.equals("getItemStackFromBlock")&&call.desc.equals("(Lfd;III)Liz;")){
                    var store=next(i);var load=next(store);var branch=next(load);
                    if(store instanceof VarInsnNode a&&a.getOpcode()==Opcodes.ASTORE&&a.var==6
                            &&load instanceof VarInsnNode b&&b.getOpcode()==Opcodes.ALOAD&&b.var==6
                            &&branch instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.IFNULL)remove=jump;
                }
                if(remove!=null)for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.NEW&&type.desc.equals("buildcraft/core/StackUtil")){
                    InsnList ins=new InsnList();LabelNode original=new LabelNode();
                    ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/factory/TileQuarry","d","Lfd;"));
                    for(int j=2;j<=4;j++)ins.add(new VarInsnNode(Opcodes.ILOAD,j));
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hasContestedSource",POS+"Z",false));
                    ins.add(new JumpInsnNode(Opcodes.IFEQ,original));
                    ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new VarInsnNode(Opcodes.ALOAD,6));
                    ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"tryQuarryChest","(Lnet/minecraft/src/TileEntity;Lnet/minecraft/src/ItemStack;)Z",false));
                    ins.add(new JumpInsnNode(Opcodes.IFNE,remove.label));ins.add(original);
                    m.instructions.insertBefore(i,ins);changes++;
                }
            }
            if(!well&&!quarry&&m.name.equals("getItemStackFromBlock")&&m.desc.equals("(Lfd;III)Liz;")){




                InsnList ins=new InsnList();for(int i=0;i<4;i++)ins.add(new VarInsnNode(i==0?Opcodes.ALOAD:Opcodes.ILOAD,i));
                ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hasContestedSource",POS+"Z",false));
                LabelNode original=new LabelNode();ins.add(new JumpInsnNode(Opcodes.IFEQ,original));
                for(int i=0;i<4;i++)ins.add(new VarInsnNode(i==0?Opcodes.ALOAD:Opcodes.ILOAD,i));
                ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"contestedDrop",POS+"Lnet/minecraft/src/ItemStack;",false));ins.add(new InsnNode(Opcodes.ARETURN));
                ins.add(original);ins.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
                m.instructions.insert(ins);changes++;
            }
        }
        if(changes!=1||(well&&(sourceFlag!=1||chest!=1)))throw new IllegalStateException("Exact BuildCraft mining physical predicate mismatch "+r.getClassName()+": "+changes+"/"+sourceFlag+"/"+chest);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] "+r.getClassName()+" exact physical contested mining target");return writer.toByteArray();
    }
}
