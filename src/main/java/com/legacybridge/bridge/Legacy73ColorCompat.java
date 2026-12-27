package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class Legacy73ColorCompat implements Opcodes {
    private static final String HASH="43d395b339e03870f46fc7140422a9acf9cdeb590f905cb3aae5515689a86948";
    private static final String BASE="luke/color/block/BlockLogic";
    private static final String P="Lnet/minecraft/core/entity/player/Player;", I="Lnet/minecraft/core/item/ItemStack;",
            W="Lnet/minecraft/core/world/World;", POS="Lnet/minecraft/core/world/pos/TilePosc;",
            SIDE="Lnet/minecraft/core/util/helper/Side;", MOB="Lnet/minecraft/core/entity/Mob;";
    private Legacy73ColorCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==941938L&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] rewrite(String n,byte[] raw){
        boolean powder=n.equals(BASE+"Powder.class")&&hash(raw).equals("c342a25ecb10fafa81537dbac2f932f030d6e8d8778085943fe9a291b0f3b492");
        boolean solid=n.equals(BASE+"Concrete.class")&&hash(raw).equals("d664a67bb0280e716c3f776ae30a8492ad7ef19122b9013040eed1fba2af4c7e");
        boolean glazed=n.equals(BASE+"ConcreteGlazed.class")&&hash(raw).equals("2c29fe49b29df7d3ad8e1733b16e7652e06e1ad7115dc2db46b6c2c58c7569b8");
        if(!(powder||solid||glazed))return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        forward(cn,"getPlacedBlockMetadata","("+P+I+W+"III"+SIDE+"DD)I","getPlacedData","("+P+I+W+POS+SIDE+"DD)I");
        if(powder){
            forward(cn,"onBlockAdded","("+W+"III)V","onPlacedByWorld","("+W+POS+")V");
            powderTick(cn);
        }
        if(glazed){
            forward(cn,"onBlockPlacedByMob","("+W+"III"+SIDE+MOB+"DD)V","onPlacedByMob","("+W+POS+SIDE+MOB+"DD)V");
            forward(cn,"onBlockPlacedOnSide","("+W+"III"+SIDE+"DD)V","onPlacedOnSide","("+W+POS+SIDE+"DD)V");
        }
        var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(cw);
        return cw.toByteArray();
    }



    private static void powderTick(ClassNode cn){
        String dt="("+W+"IIILjava/util/Random;)V";
        var m=cn.methods.stream().filter(x->x.name.equals("updateTick")&&x.desc.equals(dt)).findFirst().orElseThrow();
        if(!"net/minecraft/core/block/BlockLogicSand".equals(cn.superName))throw new IllegalStateException("World of Color powder source superclass");
        m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
        var il=m.instructions;
        il.add(new VarInsnNode(ALOAD,1));for(int i=2;i<=4;i++)il.add(new VarInsnNode(ILOAD,i));
        il.add(new VarInsnNode(ALOAD,0));il.add(new FieldInsnNode(GETFIELD,cn.name,"block","Lnet/minecraft/core/block/Block;"));
        il.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/Legacy73ColorCompat","isLivePowder","("+W+"IIILnet/minecraft/core/block/Block;)Z",false));
        var end=new LabelNode();il.add(new JumpInsnNode(IFEQ,end));
        il.add(new VarInsnNode(ALOAD,0));il.add(new VarInsnNode(ALOAD,1));
        for(int i=2;i<=4;i++)il.add(new VarInsnNode(ILOAD,i));
        il.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,"onBlockAdded","("+W+"III)V",false));
        il.add(new VarInsnNode(ALOAD,1));for(int i=2;i<=4;i++)il.add(new VarInsnNode(ILOAD,i));
        il.add(new VarInsnNode(ALOAD,0));il.add(new FieldInsnNode(GETFIELD,cn.name,"block","Lnet/minecraft/core/block/Block;"));
        il.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/Legacy73ColorCompat","fallPowder","("+W+"IIILnet/minecraft/core/block/Block;)V",false));
        il.add(end);il.add(new FrameNode(F_SAME,0,null,0,null));il.add(new InsnNode(RETURN));
    }
    public static boolean isLivePowder(net.minecraft.core.world.World world,int x,int y,int z,net.minecraft.core.block.Block<?> expected){
        return !world.isClientSide && world.getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z))==expected;
    }
    private static boolean canFall(net.minecraft.core.world.World world, net.minecraft.core.world.pos.TilePosc pos){
        var b=world.getBlockType(pos);
        return b==net.minecraft.core.block.Blocks.AIR || b.hasTag(net.minecraft.core.block.tag.BlockTags.PLACE_OVERWRITES);
    }
    public static void fallPowder(net.minecraft.core.world.World world,int x,int y,int z,net.minecraft.core.block.Block<?> expected){
        var origin=new net.minecraft.core.world.pos.TilePos(x,y,z);
        if(world.isClientSide||y<0||world.getBlockType(origin)!=expected||
           !canFall(world,new net.minecraft.core.world.pos.TilePos(x,y-1,z)))return;
        int meta=world.getBlockData(origin);
        if(net.minecraft.core.block.BlockLogicFallingBlock.fallInstantly||
           !world.areBlocksLoaded(new net.minecraft.core.world.pos.TilePos(x-32,y-32,z-32),new net.minecraft.core.world.pos.TilePos(x+32,y+32,z+32))){
            int land=y;
            while(land>0&&canFall(world,new net.minecraft.core.world.pos.TilePos(x,land-1,z)))land--;
            if(world.setBlockTypeNotify(origin,net.minecraft.core.block.Blocks.AIR)&&land>0){
                world.setBlockTypeDataNotify(new net.minecraft.core.world.pos.TilePos(x,land,z),expected,meta);
            }
        }else{
            var e=new net.minecraft.core.entity.EntityFallingBlock(world,x+.5,y+.5,z+.5,expected.id(),meta,null);
            if(world.entityJoinedWorld(e)){
                if(world.setBlockTypeNotify(origin,net.minecraft.core.block.Blocks.AIR))e.hasRemovedBlock=true;
                else e.remove();
            }
        }
    }



    static void appendCreative(java.util.List<net.minecraft.core.item.ItemStack> contents){
        if(!LegacyBTA73Bridge.sourceArchiveMatches("color",HASH))return;
        for(var block:net.minecraft.core.block.Blocks.blocksList){
            if(block==null)continue;
            String key=block.namespaceId().toString();
            if(!key.startsWith("color:block/concrete")||block.getLogic()==null)continue;
            String type=block.getLogic().getClass().getName();
            int shift;
            if(key.equals("color:block/concrete")&&type.equals(BASE.replace('/','.')+"Concrete"))shift=0;
            else if(key.equals("color:block/concrete_powder")&&type.equals(BASE.replace('/','.')+"Powder"))shift=0;
            else if(key.equals("color:block/concrete_glazed")&&type.equals(BASE.replace('/','.')+"ConcreteGlazed"))shift=4;
            else continue;
            var item=block.asItem(); if(item==null)continue;
            int first=-1;java.util.Set<Integer> seen=new java.util.HashSet<>();
            for(int i=0;i<contents.size();i++){
                var stack=contents.get(i);
                if(stack!=null&&stack.getItem()==item){if(first<0)first=i;seen.add(stack.getMetadata());}
            }
            if(first<0)continue;
            int at=first+1;
            for(int i=0;i<16;i++){int meta=i<<shift;if(seen.add(meta))contents.add(at++,new net.minecraft.core.item.ItemStack(item,1,meta));}
        }
    }
    private static void forward(ClassNode cn,String old,String od,String name,String nd){
        if(cn.methods.stream().noneMatch(m->m.name.equals(old)&&m.desc.equals(od))||
           cn.methods.stream().anyMatch(m->m.name.equals(name)&&m.desc.equals(nd)))throw new IllegalStateException("World of Color source ABI changed "+cn.name+" "+name);
        var m=new MethodNode(ACC_PUBLIC,name,nd,null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));int local=1;
        for(Type t:Type.getArgumentTypes(nd)){
            if(t.getDescriptor().equals(POS)){
                for(String coord:new String[]{"x","y","z"}){
                    m.instructions.add(new VarInsnNode(ALOAD,local));
                    m.instructions.add(new MethodInsnNode(INVOKEINTERFACE,"net/minecraft/core/world/pos/TilePosc",coord,"()I",true));
                }
            }else m.instructions.add(new VarInsnNode(t.getOpcode(ILOAD),local));
            local+=t.getSize();
        }
        m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,old,od,false));
        m.instructions.add(new InsnNode(Type.getReturnType(nd).getOpcode(IRETURN)));
        cn.methods.add(m);
    }
}
