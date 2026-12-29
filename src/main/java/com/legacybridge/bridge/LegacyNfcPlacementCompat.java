package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcPlacementCompat {
    private static final String PREFIX="net/newfrontiercraft/nfc/utils/block/";
    private static final String SELF="com/legacybridge/bridge/LegacyNfcPlacementCompat";
    private static final ThreadLocal<Boolean> NATIVE_CLICK=new ThreadLocal<>();
    private LegacyNfcPlacementCompat(){}
    static boolean authoredClass(Class<?> clazz,com.legacybridge.LegacyModContainer owner){
        if(clazz==null||owner==null||!"nfc".equals(owner.id)||clazz.getClassLoader()!=owner.classLoader)return false;
        String name=clazz.getName();return (name.equals("net.newfrontiercraft.nfc.block.item.SlabBlockItem")||name.equals("net.newfrontiercraft.nfc.block.item.StairBlockItem"))&&LegacyNfcMaterialCompat.verified(owner.jar);
    }
    public static boolean skipDedicated(){return FabricLoader.getInstance().getEnvironmentType()==EnvType.SERVER&&!Boolean.TRUE.equals(NATIVE_CLICK.get());}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);String name=reader.getClassName();
        if(!name.equals(PREFIX+"SlabPlacer")&&!name.equals(PREFIX+"StairPlacer"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int replaced=0,offsets=0,coords=0,collision=0,states=0,air=0;
        for(MethodNode m:node.methods)if(m.name.equals("useOnBlock")&&m.desc.endsWith("IIII)Z")){
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("net/fabricmc/loader/api/FabricLoader")&&call.name.equals("getInstance")){
                AbstractInsnNode next=following(call),constant=following(next),jump=following(constant);
                if(!(next instanceof MethodInsnNode method)||!method.owner.equals("net/fabricmc/loader/api/FabricLoader")||!method.name.equals("getEnvironmentType")||!(constant instanceof FieldInsnNode field)||!field.owner.equals("net/fabricmc/api/EnvType")||!field.name.equals("SERVER")||!(jump instanceof JumpInsnNode cond)||cond.getOpcode()!=Opcodes.IF_ACMPNE)continue;
                m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"skipDedicated","()Z",false));
                m.instructions.remove(next);m.instructions.remove(constant);m.instructions.set(cond,new JumpInsnNode(Opcodes.IFEQ,cond.label));replaced++;
            }
        }
        for(MethodNode m:node.methods)if(m.name.equals("useOnBlock"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&(c.owner.equals("net/modificationstation/stationapi/api/util/math/StationBlockPos")||c.owner.equals("net/minecraft/core/world/chunk/ChunkPosition"))){
            if(c.name.equals("offset")&&c.desc.equals("(Lnet/modificationstation/stationapi/api/util/math/Direction;)Lnet/minecraft/core/world/chunk/ChunkPosition;")){
                m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"offset","(Ljava/lang/Object;Ljava/lang/Object;)Lnet/minecraft/core/world/chunk/ChunkPosition;",false));offsets++;
            }else if(c.desc.equals("()I")&&(c.name.equals("getX")||c.name.equals("getY")||c.name.equals("getZ"))){
                m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"pos"+c.name.substring(3),"(Ljava/lang/Object;)I",false));coords++;
            }
        }
        for(MethodNode m:node.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/world/World")){
            if(c.name.equals("checkIfAABBIsClear")&&c.desc.equals("(Lorg/joml/primitives/AABBd;)Z")){c.desc="(Lorg/joml/primitives/AABBdc;)Z";collision++;}
            else if(c.name.equals("setBlockState")&&c.desc.equals("(IIILnet/modificationstation/stationapi/api/block/BlockState;I)Lnet/modificationstation/stationapi/api/block/BlockState;")){
                var call=new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState","setWithMeta","(Lnet/minecraft/core/world/World;IIILjava/lang/Object;I)Ljava/lang/Object;",false);
                m.instructions.set(c,call);m.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,"net/modificationstation/stationapi/api/block/BlockState"));states++;
            }
        }
        for(MethodNode m:node.methods)if(m.name.equals("canPlace"))for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETFIELD&&field.owner.equals("net/minecraft/src/Block")&&field.name.equals("blockMaterial")){
            var next=following(field);if(next instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/src/Material")&&c.name.equals("getIsGroundCover")&&c.desc.equals("()Z")){
                InsnList context=new InsnList();context.add(new VarInsnNode(Opcodes.ALOAD,1));context.add(new VarInsnNode(Opcodes.ILOAD,3));context.add(new VarInsnNode(Opcodes.ILOAD,4));context.add(new VarInsnNode(Opcodes.ILOAD,5));m.instructions.insertBefore(field,context);
                m.instructions.set(field,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"isReplaceableOrAir","(Lnet/minecraft/src/Block;Lnet/minecraft/core/world/World;III)Z",false));m.instructions.remove(c);air++;
            }
        }
        if(replaced!=1||offsets!=1||coords!=6||collision!=1||states!=1||air!=1)throw new IllegalStateException("Exact original NFC placement ABI not found: "+name+" "+replaced+"/"+offsets+"/"+coords+"/"+collision+"/"+states+"/"+air);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    private static final class InvalidDestination extends RuntimeException{}
    public static boolean isReplaceableOrAir(net.minecraft.src.Block block,World world,int x,int y,int z){
        if(block!=null&&block.blockMaterial!=null)return block.blockMaterial.getIsGroundCover();
        var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
        if(!pos.inBounds(world))throw new InvalidDestination();
        var actual=world.getBlockType(pos);
        if(actual==net.minecraft.core.block.Blocks.AIR||actual!=null&&actual.getMaterial().isReplaceable())return true;

        throw new InvalidDestination();
    }
    private static int authoredVariants(String id){return switch(id){
        case "nfc:block/vanilla_slabs"->4;
        case "nfc:block/stone_vanilla_stairs"->2;
        case "nfc:block/wooden_vanilla_stairs"->1;
        case "nfc:block/non_dyed_slabs","nfc:block/non_dyed_stairs"->7;
        case "nfc:block/stained_planks_slabs","nfc:block/stained_planks_stairs","nfc:block/wool_slabs","nfc:block/wool_stairs"->16;
        default->0;
    };}
    public static net.minecraft.core.world.chunk.ChunkPosition offset(Object pos,Object direction){
        if(!(pos instanceof net.minecraft.core.world.chunk.ChunkPosition p)||direction==null||!direction.getClass().getName().equals("net.modificationstation.stationapi.api.util.math.Direction"))throw new IllegalArgumentException("Invalid original NFC placement position");
        try{return new net.minecraft.core.world.chunk.ChunkPosition(p.x+((Number)direction.getClass().getMethod("getOffsetX").invoke(direction)).intValue(),p.y+((Number)direction.getClass().getMethod("getOffsetY").invoke(direction)).intValue(),p.z+((Number)direction.getClass().getMethod("getOffsetZ").invoke(direction)).intValue());}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station direction unavailable",e);}
    }
    public static int posX(Object pos){return ((net.minecraft.core.world.chunk.ChunkPosition)pos).x;}
    public static int posY(Object pos){return ((net.minecraft.core.world.chunk.ChunkPosition)pos).y;}
    public static int posZ(Object pos){return ((net.minecraft.core.world.chunk.ChunkPosition)pos).z;}
    private static AbstractInsnNode following(AbstractInsnNode node){if(node==null)return null;do{node=node.getNext();}while(node!=null&&node.getOpcode()<0);return node;}
    public static Boolean place(ItemBlock<?> nativeItem,ItemStack stack,World world,Player player,TilePosc pos,Side side,double hx,double hy){
        if(nativeItem==null||stack==null||stack.getItem()!=nativeItem||world==null||player==null||pos==null||side==null)return null;
        Block<?> placed=nativeItem.getBlock();var source=LegacyStationAnnotatedBlockItems.token(nativeItem);
        if(source==null||source.ll$stationFactoryBlock()==null||source.ll$stationFactoryBlock().handle()!=placed)return null;
        var owner=BridgeRuntime.ownerOfClass(source.getClass().getName());if(!authoredClass(source.getClass(),owner))return null;
        int variants=authoredVariants(placed.namespaceId().toString());
        if(!player.getGamemode().canInteract()||stack.stackSize<1||stack.getMetadata()<0||stack.getMetadata()>=variants||side==Side.NONE||!new net.minecraft.core.world.pos.TilePos(pos).inBounds(world))return false;

        if(LegacyWorldBridge.isRemote(world))return true;
        double dx=player.x-(pos.x()+.5),dy=player.y-(pos.y()+.5),dz=player.z-(pos.z()+.5);
        if(dx*dx+dy*dy+dz*dz>49||Boolean.TRUE.equals(NATIVE_CLICK.get()))return false;
        NATIVE_CLICK.set(Boolean.TRUE);
        try{return source.onUseOnBlock(stack,world,player,pos,side,hx,hy);}
        catch(InvalidDestination unavailable){return false;}
        finally{NATIVE_CLICK.remove();}
    }
}
