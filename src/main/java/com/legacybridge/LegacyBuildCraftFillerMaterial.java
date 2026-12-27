package com.legacybridge;

import com.legacybridge.bridge.LegacyBuildCraftBuildersCompat;
import com.legacybridge.bridge.LegacyBuildCraftCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemBlock;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyBuildCraftFillerMaterial {
    private LegacyBuildCraftFillerMaterial(){}
    private static final String HASH="bd264a47dfad4bbeccb06811fb087089b084bed409ef6998902d6eecba3a4dba";
    private static final String TILE="0130cda417eca5276454e6e4185c8584c5e58787639b3f64dd2e7dfbeaf48877";
    private static final String SELF="com/legacybridge/LegacyBuildCraftFillerMaterial";
    private static final String DESC="(Lnet/minecraft/src/Item;Lnet/minecraft/src/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIII)Z";

    private static Object physicalBlock(net.minecraft.core.item.ItemStack core){
        return core==null?null:core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> b?b.getBlock()
                :core.getItem() instanceof ItemBlock original?LegacyContentRegistry.nativeBlockForOriginalItem(original):null;
    }



    public static boolean canSelect(ItemStack material){
        if(material==null||material.stackSize<=0)return false;
        var core=material.toCore();
        Object handle=physicalBlock(core);
        if(!(handle instanceof net.minecraft.core.block.Block<?> actual))return LegacyBuildCraftBuildersCompat.canFill(material);
        int id=LegacyIdMap.exactLegacyBlockId(actual);
        if(id<=0||!LegacyIdMap.blockIdConflicted(id))return LegacyBuildCraftBuildersCompat.canFill(material);
        var shim=Block.shimOf(actual);
        if(shim==null||shim.vanillaStatic||shim.handle()!=actual||id!=material.itemID)return false;
        var original=LegacyContentRegistry.originalBlockItem(actual);
        if(original!=null&&LegacyContentRegistry.nativeBlockForOriginalItem(original)==actual)return true;
        int meta=material.getItemDamage();
        return core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem&&nativeItem.getBlock()==actual
                &&actual.asItem()==nativeItem&&meta>=0&&meta<=15&&core.getMetadata()==meta
                &&(core.getData()==null||core.getData().getValues().isEmpty());
    }

    public static boolean place(Item legacy,ItemStack material,Player player,World world,int x,int y,int z,int side){
        if(material==null||material.stackSize<=0)return false;
        var core=material.toCore();
        Object handle=physicalBlock(core);
        if(!(handle instanceof net.minecraft.core.block.Block<?> actual))return LegacyBuildCraftBuildersCompat.fillPlace(legacy,material,player,world,x,y,z,side);
        int id=LegacyIdMap.exactLegacyBlockId(actual);
        if(id<=0||!LegacyIdMap.blockIdConflicted(id))return LegacyBuildCraftBuildersCompat.fillPlace(legacy,material,player,world,x,y,z,side);
        var shim=Block.shimOf(actual);



        if(shim==null||shim.vanillaStatic||shim.handle()!=actual||id!=material.itemID
                ||world==null||LegacyBuildCraftCompat.worldIsRemote(world)||side!=0)return false;
        var original=LegacyContentRegistry.originalBlockItem(actual);
        if(original!=null&&LegacyContentRegistry.nativeBlockForOriginalItem(original)==actual)
            return original.onItemUse(material,player,world,x,y,z,side);
        if(!(core.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)||nativeItem.getBlock()!=actual
                ||actual.asItem()!=nativeItem||core.getData()!=null&&!core.getData().getValues().isEmpty())return false;




        int meta=material.getItemDamage();
        if(meta<0||meta>15||core.getMetadata()!=meta)return false;
        TilePos pos=new TilePos(x,y-1,z);
        if(!nativeItem.canPlaceDirectlyAtPosition(core,world,player,pos,Side.BOTTOM,.5,.5))return false;
        boolean placed=nativeItem.placeDirectly(core,world,player,pos,meta,Side.BOTTOM,.5,.5);
        if(placed)ItemStack.legacyStackCount(material,core.stackSize);
        return placed;
    }

    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);boolean tile=r.getClassName().equals("buildcraft/builders/TileFiller");
        String hash=tile?TILE:r.getClassName().equals("buildcraft/api/FillerPattern")?HASH:null;
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(b,hash))return b;
        ClassNode c=new ClassNode();r.accept(c,0);int replaced=0;
        for(var m:c.methods)if(!tile&&m.name.equals("fill")&&m.desc.equals("(IIIIIILiz;Lfd;)Z"))
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL
                    &&call.owner.equals("gm")&&call.name.equals("a")&&call.desc.equals("(Liz;Lgs;Lfd;IIII)Z")){


                m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"place",DESC,false));replaced++;
            }
        if(tile)for(var m:c.methods)if(m.name.equals("doWork")&&m.desc.equals("()V"))
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("iz")&&call.name.equals("a")&&call.desc.equals("()Lgm;")){
                var next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(next instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF&&type.desc.equals("ck")){
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"canSelect","(Lnet/minecraft/src/ItemStack;)Z",false));
                    m.instructions.remove(type);replaced++;
                }
            }
        if(replaced!=1)throw new IllegalStateException("Exact Filler material source pattern mismatch "+replaced);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] exact original "+r.getClassName()+" physical material "+(tile?"selection":"placement"));return writer.toByteArray();
    }
}
