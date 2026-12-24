package com.legacybridge.bridge;

import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IInventory;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyBuildCraftPipeCompat {
    private static final String BRIDGE = "com/legacybridge/bridge/LegacyEngineBridge";
    private static final String OWN = "com/legacybridge/bridge/LegacyBuildCraftPipeCompat";
    private static final String LOOKUP = "(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/TileEntity;";
    private static final String ACCESS = "Lnet/minecraft/src/IBlockAccess;";
    private static final String ID = "(Lnet/minecraft/core/world/World;III)I";
    private static final String POS = "Lbuildcraft/api/Position;";
    private static final String INV = "Lnet/minecraft/src/IInventory;";
    private static final String STACK = "Lnet/minecraft/src/ItemStack;";

    private LegacyBuildCraftPipeCompat() {}

    public static World sourceWorld(TileEntity tile) {return tile==null?null:tile.worldObj;}

                                                                              
                                                                            
                                                                 
    public interface RenderAccess {
        net.minecraft.core.block.entity.TileEntity buildCraftTile(int x,int y,int z);
        net.minecraft.core.block.Block<?> buildCraftBlock(int x,int y,int z);
    }

    private static TileEntity adaptPipeTile(net.minecraft.core.block.entity.TileEntity nativeTile) {
        if (nativeTile instanceof TileEntity) return (TileEntity) nativeTile;
        if (nativeTile instanceof TileEntityChest) return new Chest((TileEntityChest)nativeTile);
        return null;
    }

    public static TileEntity pipeTile(World world,int x,int y,int z) {
        return world==null?null:adaptPipeTile(world.getTileEntity(new TilePos(x,y,z)));
    }

    public static TileEntity pipeTileAccess(IBlockAccess access,int x,int y,int z) {
        if(access==null)return null;
        if(access instanceof World w)return pipeTile(w,x,y,z);
        if(access instanceof RenderAccess view)return adaptPipeTile(view.buildCraftTile(x,y,z));
        return access.getBlockTileEntity(x,y,z);
    }

    private static boolean nativeChest(net.minecraft.core.block.Block<?> block){
        return block!=null&&block.getLogic() instanceof net.minecraft.core.block.BlockLogicChest;
    }

    public static int pipeBlock(World world,int x,int y,int z) {
        if (world != null && nativeChest(world.getBlockType(new TilePos(x,y,z)))) {
            return net.minecraft.src.Block.chest.blockID;
        }
        return LegacyEngineBridge.getBlockId(world,x,y,z);
    }

    public static int pipeBlockAccess(IBlockAccess access,int x,int y,int z) {
        if(access instanceof World w)return pipeBlock(w,x,y,z);
        if(access instanceof RenderAccess view&&nativeChest(view.buildCraftBlock(x,y,z)))return net.minecraft.src.Block.chest.blockID;
        return LegacyEngineBridge.getBlockIdViaIBlockAccess(access,x,y,z);
    }

    private static final class Chest extends TileEntity implements IInventory {
        private final TileEntityChest chest;
        Chest(TileEntityChest chest) {
            this.chest = chest;
            worldObj = chest.worldObj;
            tilePos = chest.tilePos;
        }
        public int getSizeInventory() { return chest.getContainerSize(); }
        public ItemStack getStackInSlot(int slot) {
            net.minecraft.core.item.ItemStack stack = chest.getItem(slot);
            if(!canRepresent(stack))return null;
                                                                         
                                                                        
                                                                              
                                                                           
            var view=ItemStack.of(stack);if(view!=null)view.liveInventoryView=true;
            return view;
        }
        public ItemStack decrStackSize(int slot,int amount) {
            if (!canRepresent(chest.getItem(slot)) || amount <= 0) return null;
            return ItemStack.of(chest.removeItem(slot,amount));
        }
        public void setInventorySlotContents(int slot,ItemStack stack) {
            if (chest.getItem(slot)!=null) return;
            net.minecraft.core.item.ItemStack core = stack==null ? null : stack.toCore();
            if (canRepresent(core)) chest.setItem(slot,core);
        }
        public int getInventoryStackLimit() { return chest.getMaxStackSize(); }
        public String getInvName() { return chest.getNameTranslationKey(); }
        public void onInventoryChanged() { chest.setChanged(); }
        public boolean canInteractWith(Player player) { return chest.stillValid(player); }
        public boolean isUseableByPlayer(Player player) { return canInteractWith(player); }
    }

                                                                         
                                                                        
                                                                      
    private static int legacyId(net.minecraft.core.item.ItemStack stack){
        if(stack==null)return -1;
        var item=stack.getItem();
        int id=com.legacybridge.LegacyIdMap.legacyItemId(item);
        if(id<=0&&item instanceof net.minecraft.core.item.block.ItemBlock<?> blockItem)
            id=com.legacybridge.LegacyIdMap.legacyBlockId(blockItem.getBlock());
        return id;
    }

    private static boolean canRepresent(net.minecraft.core.item.ItemStack stack) {
        if (stack==null || stack.stackSize<=0 || stack.getData()!=null && !stack.getData().getValues().isEmpty()) return false;
        int legacy = legacyId(stack);
        if (legacy<=0) return false;
        net.minecraft.core.item.ItemStack mapped = new ItemStack(legacy,1,stack.getMetadata()).toCore();
        return mapped!=null && mapped.getItem()==stack.getItem() && mapped.getMetadata()==stack.getMetadata();
    }

    public static boolean canUseSlot(IInventory available,int slot,ItemStack incoming) {
        if (!(available instanceof Chest)) return true;
        if(incoming==null) return false;
        net.minecraft.core.item.ItemStack converted=incoming.toCore();
        if(!canRepresent(converted) || legacyId(converted)!=incoming.itemID) return false;
        net.minecraft.core.item.ItemStack nativeStack=((Chest)available).chest.getItem(slot);
        return nativeStack==null || canRepresent(nativeStack);
    }

    public static void setCount(ItemStack stack,int count,IInventory inventory,int slot) {
        ItemStack.legacyStackCount(stack,count);
        if (inventory instanceof Chest) {
            TileEntityChest chest = ((Chest)inventory).chest;
            net.minecraft.core.item.ItemStack existing = chest.getItem(slot);
            if (existing != null && canRepresent(existing)) {
                existing.stackSize=count;
                chest.setChanged();
            }
        }
    }

                                                                           
                                                                               
                                                                            
                                                                                 
    public static boolean nativeRawMining(TileEntity source,ItemStack stack){
        if(source==null||stack==null||stack.stackSize<=0)return false;
        String type=source.getClass().getName();
        if(!"buildcraft.factory.TileMiningWell".equals(type)&&!"buildcraft.factory.TileQuarry".equals(type))return false;
        var core=stack.toCore();
        return core!=null&&core.getMetadata()==0&&(core.getItem()==net.minecraft.core.item.Items.ORE_RAW_IRON||core.getItem()==net.minecraft.core.item.Items.ORE_RAW_GOLD)
                &&(core.getData()==null||core.getData().getValues().isEmpty());
    }

    public static boolean addNativeRawMiningToChest(TileEntity source,ItemStack stack){
        if(!nativeRawMining(source,stack)||source.worldObj==null)return false;
        var world=source.worldObj;var pos=source.tilePos;var core=stack.toCore();
        java.util.List<TileEntityChest> candidates=new java.util.ArrayList<>();
        for(int[] d:new int[][]{{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}}){
            var adjacent=world.getTileEntity(new TilePos(pos.x()+d[0],pos.y()+d[1],pos.z()+d[2]));
            if(adjacent instanceof TileEntityChest chest)candidates.add(chest);
        }
        java.util.Collections.shuffle(candidates,world.rand);
        int remain=stack.stackSize;
        for(var chest:candidates){
            int limit=Math.min(chest.getMaxStackSize(),core.getMaxStackSize());
            for(int pass=0;pass<2&&remain>0;pass++)for(int slot=0;slot<chest.getContainerSize()&&remain>0;slot++){
                var current=chest.getItem(slot);
                if(pass==0){
                    if(current==null||current.getItem()!=core.getItem()||current.getMetadata()!=core.getMetadata()||current.getData()!=null&&!current.getData().getValues().isEmpty())continue;
                    int count=Math.min(remain,Math.max(0,limit-current.stackSize));if(count==0)continue;
                    current.stackSize+=count;remain-=count;chest.setChanged();
                }else if(current==null){
                    int count=Math.min(remain,limit);if(count<=0)continue;
                    chest.setItem(slot,new net.minecraft.core.item.ItemStack(core.getItem(),count,core.getMetadata()));remain-=count;chest.setChanged();
                }
            }
        }
        ItemStack.legacyStackCount(stack,remain);
        return remain==0;
    }

    private static int guardRawMining(MethodNode m,boolean inventory){
        int tile=inventory?1:0;
        InsnList guard=new InsnList(); LabelNode original=new LabelNode();
        guard.add(new VarInsnNode(Opcodes.ALOAD,tile));
        if(inventory){guard.add(new VarInsnNode(Opcodes.ALOAD,0));guard.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/core/StackUtil","items",STACK));}
        else guard.add(new VarInsnNode(Opcodes.ALOAD,2));
        String sig="(Lnet/minecraft/src/TileEntity;"+STACK+")Z";
        guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"nativeRawMining",sig,false));
        guard.add(new JumpInsnNode(Opcodes.IFEQ,original));
        if(inventory){guard.add(new VarInsnNode(Opcodes.ALOAD,1));guard.add(new VarInsnNode(Opcodes.ALOAD,0));guard.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/core/StackUtil","items",STACK));guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"addNativeRawMiningToChest",sig,false));}
        else guard.add(new InsnNode(Opcodes.ICONST_0));
        guard.add(new InsnNode(Opcodes.IRETURN));guard.add(original);guard.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(guard);m.maxStack=Math.max(m.maxStack,2);
        return 1;
    }

    static byte[] remap(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        int count=0;
        for(MethodNode m:node.methods) {
            switch(node.name) {
                case "buildcraft/transport/TileWoodenPipe":
                    if (m.desc.equals("()V") && (m.name.equals("doWork") || m.name.equals("switchSource")
                            || m.name.equals("neighborChange"))) {
                        count+=lookups(m);
                        count+=redirect(m,BRIDGE,"getBlockId",ID,"pipeBlock",ID);
                    }
                    break;
                case "buildcraft/transport/TileIronPipe":
                    if (m.name.equals("switchPosition")&&m.desc.equals("()V")
                            ||m.name.equals("getPossibleMovements")&&m.desc.equals("("+POS+"Lbuildcraft/api/EntityPassiveItem;)Ljava/util/LinkedList;")) count+=lookups(m);
                    break;
                case "TileTeleportPipe":
                    if (m.name.equals("getPossibleMovements") && m.desc.equals("("+POS+"Lbuildcraft/api/EntityPassiveItem;)Ljava/util/LinkedList;")) count+=lookups(m);
                    break;
                case "buildcraft/transport/TilePipe":
                    if (m.name.equals("canReceivePipeObjects") && m.desc.equals("("+POS+"Lbuildcraft/api/EntityPassiveItem;)Z")
                            || m.name.equals("moveSolids") && m.desc.equals("()V")
                            || m.name.equals("getPossibleMovements") && m.desc.equals("("+POS+"Lbuildcraft/api/EntityPassiveItem;)Ljava/util/LinkedList;")) count+=lookups(m);
                    break;
                case "buildcraft/transport/BlockPipe":
                    if (m.name.equals("isPipeConnected") && m.desc.equals("("+ACCESS+"IIIIII)Z"))
                        count+=redirect(m,"net/minecraft/src/IBlockAccess","getBlockTileEntity",
                                "(III)Lnet/minecraft/src/TileEntity;","pipeTileAccess","("+ACCESS+"III)Lnet/minecraft/src/TileEntity;");
                    break;
                case "buildcraft/core/Utils":
                    if(m.name.equals("addToRandomPipeEntry")&&m.desc.equals("(Lnet/minecraft/src/TileEntity;Lbuildcraft/api/Orientations;"+STACK+")Z"))count+=guardRawMining(m,false);
                    if (m.name.equals("checkPipesConnections") && m.desc.equals("("+ACCESS+"IIIIII)Z"))
                        count+=redirect(m,"net/minecraft/src/IBlockAccess","getBlockId","(III)I","pipeBlockAccess","("+ACCESS+"III)I");
                    break;
                case "buildcraft/factory/TileAutoWorkbench":
                    if(m.name.equals("getNearbyItemFromOrientation")&&m.desc.equals("(IILbuildcraft/api/Orientations;)Lbuildcraft/factory/TileAutoWorkbench$StackPointer;"))count+=lookups(m);
                    break;
                case "buildcraft/core/StackUtil":
                    if (m.name.equals("tryAdding") && m.desc.equals("("+INV+"IZZ)Z")) count+=patchTryAdding(m);
                    if (m.name.equals("addToRandomInventory")&&m.desc.equals("(Lnet/minecraft/src/TileEntity;Lbuildcraft/api/Orientations;)Z")) {
                        count+=guardRawMining(m,true);
                        count+=lookups(m);
                        for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode call &&
                            call.getOpcode()==Opcodes.INVOKESTATIC&&"buildcraft/api/APIProxy".equals(call.owner)
                            &&"getWorld".equals(call.name)&&"()Lnet/minecraft/core/world/World;".equals(call.desc)) {
                            m.instructions.insertBefore(call,new VarInsnNode(Opcodes.ALOAD,1));
                            m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"sourceWorld","(Lnet/minecraft/src/TileEntity;)Lnet/minecraft/core/world/World;",false));
                            count++;
                        }
                    }
                    break;
                default:break;
            }
        }
        if(count==0) return bytes;
        ClassWriter writer = new ClassWriter(node.name.endsWith("/StackUtil") ? ClassWriter.COMPUTE_MAXS : 0);
        node.accept(writer);
        com.legacybridge.Logger.info("[buildcraft] scoped chest transport compatibility "+node.name);
        return writer.toByteArray();
    }

    private static int lookups(MethodNode m) {
        int count=0;
        for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode) {
            MethodInsnNode call=(MethodInsnNode)insn;
            if(call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals(BRIDGE)
                    && call.name.equals("getBlockTileEntity") && call.desc.equals(LOOKUP)) {
                call.owner=OWN;
                call.name="pipeTile";
                count++;
            }
        }
        return count;
    }

    private static int redirect(MethodNode method,String owner,String name,String desc,String target,String targetDesc) {
        int count=0;
        for (AbstractInsnNode insn : method.instructions.toArray()) if (insn instanceof MethodInsnNode) {
            MethodInsnNode call=(MethodInsnNode)insn;
            if (call.owner.equals(owner)&&call.name.equals(name)&&call.desc.equals(desc)) {
                method.instructions.set(insn,new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,target,targetDesc,false));
                count++;
            }
        }
        return count;
    }

    private static int patchTryAdding(MethodNode m) {
        AbstractInsnNode target=null;
        int count=0;
                                                                         
                                                                        
                                                                             
                                                                     
        for(AbstractInsnNode insn:m.instructions.toArray()) {
            boolean write=insn instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.PUTFIELD
                    &&field.owner.equals("net/minecraft/src/ItemStack")&&field.name.equals("stackSize")&&field.desc.equals("I");
            write|=insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC
                    &&call.owner.equals("net/minecraft/src/ItemStack")&&call.name.equals("legacyStackCount")&&call.desc.equals("(Lnet/minecraft/src/ItemStack;I)V");
            if(write){if(target==null)target=insn;count++;}
        }
        if(count!=3)return 0;
        InsnList guard = new InsnList();
        LabelNode allowed = new LabelNode();
        guard.add(new VarInsnNode(Opcodes.ALOAD,1));
        guard.add(new VarInsnNode(Opcodes.ILOAD,2));
        guard.add(new VarInsnNode(Opcodes.ALOAD,0));
        guard.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/core/StackUtil","items",STACK));
        guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"canUseSlot","("+INV+"I"+STACK+")Z",false));
        guard.add(new JumpInsnNode(Opcodes.IFNE,allowed));
        guard.add(new InsnNode(Opcodes.ICONST_0));
        guard.add(new InsnNode(Opcodes.IRETURN));
        guard.add(allowed);
        guard.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
        m.instructions.insert(guard);
        InsnList update = new InsnList();
        update.add(new VarInsnNode(Opcodes.ALOAD,1));
        update.add(new VarInsnNode(Opcodes.ILOAD,2));
        update.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWN,"setCount","("+STACK+"I"+INV+"I)V",false));
        m.instructions.insertBefore(target,update);
        m.instructions.remove(target);
        return 1;
    }
}
