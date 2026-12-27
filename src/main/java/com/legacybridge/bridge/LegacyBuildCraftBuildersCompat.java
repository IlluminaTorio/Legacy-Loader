package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.src.Item;
import net.minecraft.src.ItemBlock;
import net.minecraft.src.ItemStack;
import net.minecraft.src.IInventory;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;


public final class LegacyBuildCraftBuildersCompat {
    private static final String DESCRIPTOR="(Lnet/minecraft/core/world/World;III)V";
    private static final String POST_TILE="(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/Mob;)V";
    private LegacyBuildCraftBuildersCompat() {}

    static byte[] remap(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        if ("buildcraft/builders/TileBuilder".equals(node.name)) return remapBuilder(bytes,node);
        if ("buildcraft/builders/TileFiller".equals(node.name)) return remapFillerSelect(bytes,node);
        if ("buildcraft/api/FillerPattern".equals(node.name)) return remapFillerPlacement(bytes,node);
        if ("buildcraft/builders/FillerFlattener".equals(node.name)) return remapFlattener(bytes,node);





        boolean markerShapePatched=false;
        for(MethodNode m:node.methods) if("isOpaqueCube".equals(m.name)&&"()Z".equals(m.desc)) {
            boolean delegatesTorch=false;
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&"net/minecraft/src/Block".equals(f.owner)&&"torchWood".equals(f.name))delegatesTorch=true;
            if(delegatesTorch){m.instructions.clear();m.localVariables=null;m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=1;m.maxLocals=1;markerShapePatched=true;}
        }
        if(markerShapePatched&&node.methods.stream().noneMatch(m->"isCubeShaped".equals(m.name)&&"()Z".equals(m.desc))){
            MethodNode cube=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"isCubeShaped","()Z",null,null);
            cube.instructions.add(new InsnNode(Opcodes.ICONST_0));cube.instructions.add(new InsnNode(Opcodes.IRETURN));cube.maxStack=1;cube.maxLocals=1;node.methods.add(cube);
        }
        boolean original=false;
        for(MethodNode m:node.methods) {
            if("onBlockPlacedBy".equals(m.name)&&POST_TILE.equals(m.desc))return markerShapePatched?markerShape(node):bytes;
            if(!DESCRIPTOR.equals(m.desc))continue;
            if(!"onBlockAdded".equals(m.name))continue;
            boolean support=false,facing=false;
            for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode) {
                MethodInsnNode call=(MethodInsnNode)insn;
                if("buildcraft/builders/BuildersProxy".equals(call.owner)&&"canPlaceTorch".equals(call.name))support=true;
                if("net/minecraft/core/world/World".equals(call.owner)&&"setBlockMetadataWithNotify".equals(call.name))facing=true;
            }
            original=support&&facing;
        }
        if(!original)return markerShapePatched?markerShape(node):bytes;



        MethodNode hook=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"onBlockPlacedBy",POST_TILE,null,null);
        hook.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
        hook.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
        for(int i=2;i<=4;i++)hook.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
        hook.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,node.name,"onBlockAdded",DESCRIPTOR,false));
        hook.instructions.add(new InsnNode(Opcodes.RETURN));
        hook.maxStack=5;
        hook.maxLocals=6;
        node.methods.add(hook);
        ClassWriter writer=new ClassWriter(0);
        node.accept(writer);
        com.legacybridge.Logger.info("[buildcraft] preserve original marker support callback during ordinary placement");
        return writer.toByteArray();
    }
    private static byte[] markerShape(ClassNode node){
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        com.legacybridge.Logger.info("[buildcraft] restore original transparent noncube landmark shape");
        return writer.toByteArray();
    }
    private static final String OWN="com/legacybridge/bridge/LegacyBuildCraftBuildersCompat";
    private static final String ITEM="net/minecraft/src/Item";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private static final String SINK="(L"+ITEM+";"+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII"+INV+"I)Z";

    private static byte[] remapBuilder(byte[] bytes,ClassNode node) {
        for(MethodNode m:node.methods) {
            if(!"doWork".equals(m.name)||!"()V".equals(m.desc))continue;
            MethodInsnNode get=null,take=null,place=null;
            TypeInsnNode isBlock=null;
            for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode) {
                MethodInsnNode call=(MethodInsnNode)insn;
                if(call.getOpcode()!=Opcodes.INVOKEVIRTUAL)continue;
                if("net/minecraft/src/ItemStack".equals(call.owner)&&"getItem".equals(call.name)
                        &&("()L"+ITEM+";").equals(call.desc)) {
                    AbstractInsnNode n=call.getNext();
                    while(n!=null&&n.getOpcode()<0)n=n.getNext();
                    if(n instanceof TypeInsnNode&&n.getOpcode()==Opcodes.INSTANCEOF
                            &&"net/minecraft/src/ItemBlock".equals(((TypeInsnNode)n).desc)) {
                        if(get!=null)return bytes;
                        get=call; isBlock=(TypeInsnNode)n;
                    }
                }
                if(node.name.equals(call.owner)&&"decrStackSize".equals(call.name)&&("(II)"+STACK).equals(call.desc)) {
                    if(take!=null)return bytes;take=call;
                }
                if(ITEM.equals(call.owner)&&"onItemUse".equals(call.name)
                        &&("("+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z").equals(call.desc)) {
                    if(place!=null)return bytes;place=call;
                }
            }
            if(get==null||take==null||place==null||isBlock==null)return bytes;
            m.instructions.set(get,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"canBuild","("+STACK+")Z",false));
            m.instructions.remove(isBlock);
            m.instructions.set(take,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"select",
                    "("+INV+"II)"+STACK,false));
            InsnList owner=new InsnList();
            owner.add(new VarInsnNode(Opcodes.ALOAD,0));owner.add(new VarInsnNode(Opcodes.ILOAD,2));
            m.instructions.insertBefore(place,owner);
            m.instructions.set(place,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"place",SINK,false));
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] Builder can spend exact mapped vanilla block materials");
            return writer.toByteArray();
        }
        return bytes;
    }



    private static byte[] remapFillerSelect(byte[] bytes,ClassNode node) {
        for(MethodNode m:node.methods) {
            if(!"doWork".equals(m.name)||!"()V".equals(m.desc))continue;
            MethodInsnNode get=null;TypeInsnNode type=null;
            for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode call &&
                call.getOpcode()==Opcodes.INVOKEVIRTUAL && "net/minecraft/src/ItemStack".equals(call.owner)
                && "getItem".equals(call.name) && ("()L"+ITEM+";").equals(call.desc)) {
                AbstractInsnNode n=call.getNext();
                while(n!=null&&n.getOpcode()<0)n=n.getNext();
                if(n instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&"net/minecraft/src/ItemBlock".equals(t.desc)) {
                    if(get!=null)return bytes;get=call;type=t;
                }
            }
            if(get==null||type==null)return bytes;
            m.instructions.set(get,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"canFill","("+STACK+")Z",false));
            m.instructions.remove(type);
            ClassWriter writer=new ClassWriter(0);node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] Filler accepts exact native vanilla block stacks");
            return writer.toByteArray();
        }
        return bytes;
    }

    private static byte[] remapFillerPlacement(byte[] bytes,ClassNode node) {
        for(MethodNode m:node.methods) {
            if(!"fill".equals(m.name)||!("(IIIIII"+STACK+"Lnet/minecraft/core/world/World;)Z").equals(m.desc))continue;
            MethodInsnNode place=null;
            for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode call &&
                call.getOpcode()==Opcodes.INVOKEVIRTUAL&&ITEM.equals(call.owner)&&"onItemUse".equals(call.name)
                && ("("+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z").equals(call.desc)) {
                if(place!=null)return bytes;place=call;
            }
            if(place==null)return bytes;
            m.instructions.set(place,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"fillPlace","(L"+ITEM+";"+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z",false));
            ClassWriter writer=new ClassWriter(0);node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] original Filler pattern places and spends mapped native blocks");
            return writer.toByteArray();
        }
        return bytes;
    }



    private static byte[] remapFlattener(byte[] bytes,ClassNode node) {
        for(MethodNode m:node.methods) {
            if(!"iteratePattern".equals(m.name)||!("(Lnet/minecraft/src/TileEntity;Lbuildcraft/api/IBox;"+STACK+")Z").equals(m.desc))continue;
            MethodInsnNode place=null,empty=null;IntInsnNode ceiling=null;
            for(AbstractInsnNode insn:m.instructions.toArray()) {
                if(insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL) {
                    if(ITEM.equals(call.owner)&&"onItemUse".equals(call.name)&&("("+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z").equals(call.desc)) {
                        if(place!=null)return bytes;place=call;
                    }
                    if(node.name.equals(call.owner)&&"empty".equals(call.name)&&"(IIIIIILnet/minecraft/core/world/World;)Z".equals(call.desc)) {
                        if(empty!=null)return bytes;empty=call;
                    }
                }
                if(insn instanceof IntInsnNode value&&value.getOpcode()==Opcodes.SIPUSH&&value.operand==128) {
                    if(ceiling!=null)return bytes;ceiling=value;
                }
            }
            if(place==null||empty==null||ceiling==null)return bytes;
            m.instructions.set(place,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"fillPlace","(L"+ITEM+";"+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z",false));
            InsnList height=new InsnList();
            height.add(new VarInsnNode(Opcodes.ALOAD,1));
            height.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","getTEWorld","(Lnet/minecraft/core/block/entity/TileEntity;)Lnet/minecraft/core/world/World;",false));
            height.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));
            height.add(new InsnNode(Opcodes.ICONST_1));height.add(new InsnNode(Opcodes.ISUB));
            m.instructions.insertBefore(ceiling,height);m.instructions.remove(ceiling);
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] Flattener native fill path and real world ceiling");
            return writer.toByteArray();
        }
        return bytes;
    }

    private static net.minecraft.core.block.Block<?> exactFillBlock(ItemStack stack) {
        if(stack==null||stack.stackSize<=0)return null;
        var block=mappedVanilla(stack);
        if(block==null)return null;
        var nativeStack=stack.toCore();
        if(nativeStack==null||nativeStack.getItem()!=block.asItem()||nativeStack.getMetadata()!=0
                ||nativeStack.getData()!=null&&!nativeStack.getData().getValues().isEmpty())return null;
        return block;
    }
    public static boolean canFill(ItemStack stack) {
        return stack!=null&&stack.stackSize>0&&(stack.getItem() instanceof ItemBlock||exactFillBlock(stack)!=null);
    }
    public static boolean fillPlace(Item item,ItemStack material,Player player,World world,int x,int y,int z,int side) {
        if(item instanceof ItemBlock)return item.onItemUse(material,player,world,x,y,z,side);
        var block=exactFillBlock(material);
        if(block==null||side!=0||world==null||LegacyBuildCraftCompat.worldIsRemote(world))return false;
        int targetY=y-1;
        if(!world.canBlockBePlacedAt(block.id(),x,targetY,z,false,Side.BOTTOM))return false;
        if(!world.setBlockTypeDataNotify(new TilePos(x,targetY,z),block,0))return false;
        ItemStack.legacyStackCount(material,material.stackSize-1);
        return true;
    }

    private static net.minecraft.core.block.Block<?> mappedVanilla(ItemStack stack) {
        if(stack==null||stack.itemID<=0||stack.itemID>=256)return null;
        Object core=com.legacybridge.VanillaBlocks.byLegacyId(stack.itemID);
        if(!(core instanceof net.minecraft.core.block.Block))return null;
        net.minecraft.core.block.Block<?> block=(net.minecraft.core.block.Block<?>)core;
        Object other=com.legacybridge.LegacyIdMap.blockHandleById(stack.itemID);
        if((other!=null&&other!=block)||!"minecraft".equals(block.namespaceId().namespace())
                ||block.isEntityTile||!block.getLogic().isSolidRender()||stack.getItemDamage()!=0)return null;
        return block;
    }

    public static boolean canBuild(ItemStack stack) {
        return stack!=null && (stack.getItem() instanceof ItemBlock || mappedVanilla(stack)!=null);
    }

    public static ItemStack select(IInventory builder,int slot,int amount) {
        ItemStack existing=builder.getStackInSlot(slot);


        return existing!=null&&existing.getItem() instanceof ItemBlock ? builder.decrStackSize(slot,amount) : existing;
    }

    public static boolean place(Item item,ItemStack material,Player player,World world,int x,int y,int z,int side,
                                IInventory builder,int slot) {
        if(item instanceof ItemBlock)return item.onItemUse(material,player,world,x,y,z,side);
        net.minecraft.core.block.Block<?> block=mappedVanilla(material);
        if(block==null||side!=0||world==null||world.isClientSide)return false;
        int targetY=y-1;
        TilePos pos=new TilePos(x,targetY,z);
        if(!world.canBlockBePlacedAt(block.id(),x,targetY,z,false,Side.BOTTOM))return false;
        if(!world.setBlockTypeDataNotify(pos,block,0))return false;
        builder.decrStackSize(slot,1);
        builder.onInventoryChanged();
        return true;
    }

}
