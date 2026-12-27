package com.legacybridge;

import com.legacybridge.bridge.LegacyBuildCraftBuildersCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.src.Block;
import net.minecraft.src.IInventory;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ItemBlock;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.Blocks;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyBuildCraftBuilderMaterial {
    private LegacyBuildCraftBuilderMaterial(){}
    private static final String HASH="729539a2552a30b4fdd67eca45a3e9c025746287df2166f53cece3dd9c9ecd16";
    private static final String SELF="com/legacybridge/LegacyBuildCraftBuilderMaterial";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private static final String PLACE="(Lnet/minecraft/src/Item;"+STACK+"Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII"+INV+"I)Z";




    private static boolean ordinaryCollision(ItemStack stack){
        if(stack==null||stack.stackSize<=0)return false;var core=stack.toCore();
        if(core==null||!(core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> item))return false;
        var block=item.getBlock();int id=LegacyIdMap.exactLegacyBlockId(block);
        if(id<=0||!LegacyIdMap.blockIdConflicted(id)||LegacyContentRegistry.originalBlockItem(block)!=null)return false;
        var shim=Block.shimOf(block);
        return shim!=null&&!shim.vanillaStatic&&shim.handle()==block;
    }




    private static net.minecraft.core.block.Block<?> exactMacerator(ItemStack stack){
        if(stack==null||stack.stackSize<=0||stack.getItemDamage()!=3)return null;
        var core=stack.toCore();if(core==null||core.getMetadata()!=3)return null;
        Object actual=core.getItem() instanceof ItemBlock original?LegacyContentRegistry.nativeBlockForOriginalItem(original)
                :core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem?nativeItem.getBlock():null;
        if(!(actual instanceof net.minecraft.core.block.Block<?> block))return null;
        int id=LegacyIdMap.exactLegacyBlockId(block);
        if(id<=0||id!=stack.itemID||!LegacyIdMap.blockIdConflicted(id))return null;
        var shim=Block.shimOf(block);var original=LegacyContentRegistry.originalBlockItem(block);
        if(shim==null||shim.vanillaStatic||shim.handle()!=block||!shim.getClass().getName().equals("ic2.BlockMachine")
                ||original==null||!original.getClass().getName().equals("ic2.ItemMachine")
                ||LegacyContentRegistry.nativeBlockForOriginalItem(original)!=block)return null;
        var row=LegacyContentRegistry.blockOf(shim);var owner=BridgeRuntime.ownerOfClass("ic2.BlockMachine");
        if(row==null||!row.registered||!"ic2".equals(row.modId)||owner==null||!owner.active()
                ||!LegacyIc2ContentCompat.original(owner)||owner.classLoader!=shim.getClass().getClassLoader()
                ||original.getClass().getClassLoader()!=owner.classLoader)return null;
        return block;
    }
    private static boolean scoped(ItemStack stack){return ordinaryCollision(stack)||exactMacerator(stack)!=null;}
    private static void realizeFreshMacerator(World world,TilePos pos,net.minecraft.core.block.Block<?> block){
        if(world.getBlockType(pos)!=block||world.getBlockData(pos)!=3)return;
        var shim=Block.shimOf(block);var current=world.getTileEntity(pos);


        if(shim==null||current==null||!current.getClass().getName().equals("ic2.TileEntityBlock")
                ||current.getClass().getClassLoader()!=shim.getClass().getClassLoader())return;
        Object fromSource=LegacyContentRegistry.createTileEntity(block,3);
        if(!(fromSource instanceof net.minecraft.core.block.entity.TileEntity exact)
                ||!exact.getClass().getName().equals("ic2.TileEntityMacerator")
                ||exact.getClass().getClassLoader()!=shim.getClass().getClassLoader())return;
        world.setTileEntity(pos,exact);world.markBlockNeedsUpdate(pos);
    }
    public static boolean canBuild(ItemStack stack){
        return scoped(stack)?LegacyBuildCraftFillerMaterial.canSelect(stack):LegacyBuildCraftBuildersCompat.canBuild(stack);
    }
    public static ItemStack select(IInventory builder,int slot,int amount){
        ItemStack existing=builder.getStackInSlot(slot);



        return scoped(existing)?existing:LegacyBuildCraftBuildersCompat.select(builder,slot,amount);
    }
    public static boolean place(Item legacy,ItemStack material,Player player,World world,int x,int y,int z,int side,IInventory builder,int slot){
        var machine=exactMacerator(material);
        if(!ordinaryCollision(material)&&machine==null)return LegacyBuildCraftBuildersCompat.place(legacy,material,player,world,x,y,z,side,builder,slot);
        if(!LegacyBuildCraftFillerMaterial.canSelect(material)||builder.getStackInSlot(slot)!=material)return false;
        TilePos machinePos=machine!=null&&world!=null&&player==null&&side==0?new TilePos(x,y-1,z):null;
        boolean fresh=machinePos!=null&&world.getBlockType(machinePos)==Blocks.AIR&&world.getTileEntity(machinePos)==null;



        ItemStack one=material.copy();ItemStack.legacyStackCount(one,1);
        boolean placed=LegacyBuildCraftFillerMaterial.place(legacy,one,player,world,x,y,z,side);
        if(placed){
            if(fresh)realizeFreshMacerator(world,machinePos,machine);
            builder.decrStackSize(slot,1);builder.onInventoryChanged();
        }
        return placed;
    }
    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);
        if(!r.getClassName().equals("buildcraft/builders/TileBuilder")||!LegacyPortalOriginCompat.sourceClass(b,HASH))return b;
        ClassNode c=new ClassNode();r.accept(c,0);int select=0,take=0,place=0;
        for(var m:c.methods)if(m.name.equals("doWork")&&m.desc.equals("()V")){
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL){
                if(call.owner.equals("iz")&&call.name.equals("a")&&call.desc.equals("()Lgm;")){
                    var next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                    if(next instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF&&type.desc.equals("ck")){
                        m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"canBuild","("+STACK+")Z",false));
                        m.instructions.remove(type);select++;
                    }
                }
                if(call.owner.equals("buildcraft/builders/TileBuilder")&&call.name.equals("a")&&call.desc.equals("(II)Liz;")){
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"select","("+INV+"II)"+STACK,false));take++;
                }
                if(call.owner.equals("gm")&&call.name.equals("a")&&call.desc.equals("(Liz;Lgs;Lfd;IIII)Z")){



                    InsnList owner=new InsnList();
                    owner.add(new VarInsnNode(Opcodes.ALOAD,0));owner.add(new VarInsnNode(Opcodes.ILOAD,2));
                    m.instructions.insertBefore(call,owner);
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"place",PLACE,false));place++;
                }
            }
        }
        if(select!=1||take!=1||place!=1)throw new IllegalStateException("Exact original Template Builder material pattern mismatch "+select+"/"+take+"/"+place);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] exact original TileBuilder physical source material and original fresh IC2 Macerator factory");
        return writer.toByteArray();
    }
}
