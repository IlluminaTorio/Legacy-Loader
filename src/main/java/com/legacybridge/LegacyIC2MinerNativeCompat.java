package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2MinerNativeCompat implements Opcodes {
    private static final String MINER="ic2/TileEntityMiner",HASH="92373b7ab04a772a2e480536ea82da655eb0219351a388409ad4efc0f617719b";
    private static final String HELPER="com/legacybridge/LegacyIC2MinerNativeCompat",TE="Lnet/minecraft/src/TileEntity;",ARR="[Lnet/minecraft/src/ItemStack;",FIELD="lb$nativeHostDrops";
    private LegacyIC2MinerNativeCompat(){}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(MINER)&&LegacyPortalOriginCompat.sourceClass(bytes,HASH);}
    private static void target(InsnList out){
        for(String name:new String[]{"targetX","targetY","targetZ"}){out.add(new VarInsnNode(ALOAD,0));out.add(new FieldInsnNode(GETFIELD,MINER,name,"I"));}
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,ClassReader.EXPAND_FRAMES);
        int captures=0,outputs=0,checks=0;
        node.fields.add(new FieldNode(ACC_PRIVATE|ACC_TRANSIENT|ACC_SYNTHETIC,FIELD,ARR,null,null));
        for(var m:node.methods){
            if(m.name.equals("mine")&&m.desc.equals("()Z")){
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals(MINER)&&call.name.equals("canMine")&&call.desc.equals("(I)Z")){
                    var pre=new InsnList();pre.add(new VarInsnNode(ALOAD,0));target(pre);
                    pre.add(new MethodInsnNode(INVOKESTATIC,HELPER,"physicalMineId","(I"+TE+"III)I",false));
                    m.instructions.insertBefore(i,pre);checks++;
                }
            }else if(m.name.equals("mineBlock")&&m.desc.equals("()V")){
                for(var i:m.instructions.toArray())if(i instanceof VarInsnNode store&&store.getOpcode()==ISTORE&&store.var==3){
                    var pre=new InsnList();pre.add(new VarInsnNode(ALOAD,0));pre.add(new VarInsnNode(ALOAD,0));target(pre);pre.add(new VarInsnNode(ILOAD,3));
                    pre.add(new MethodInsnNode(INVOKESTATIC,HELPER,"capture","("+TE+"IIII)"+ARR,false));
                    pre.add(new FieldInsnNode(PUTFIELD,MINER,FIELD,ARR));m.instructions.insert(i,pre);captures++;
                }else if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/src/Block")&&f.name.equals("blocksList")){



                    LabelNode done=null;for(AbstractInsnNode next=i;next!=null;next=next.getNext())if(next instanceof JumpInsnNode jump&&jump.getOpcode()==GOTO){done=jump.label;break;}
                    if(done==null)throw new IllegalStateException("IC2 Miner original drop exit");
                    FrameNode context=null;for(AbstractInsnNode prev=i;prev!=null;prev=prev.getPrevious())if(prev instanceof FrameNode frame){context=frame;break;}
                    if(context==null||context.stack!=null&&!context.stack.isEmpty())throw new IllegalStateException("IC2 Miner original drop frame");
                    var legacy=new LabelNode();var pre=new InsnList();
                    pre.add(new VarInsnNode(ALOAD,0));pre.add(new FieldInsnNode(GETFIELD,MINER,FIELD,ARR));pre.add(new JumpInsnNode(IFNULL,legacy));
                    pre.add(new VarInsnNode(ALOAD,0));pre.add(new VarInsnNode(ALOAD,0));pre.add(new FieldInsnNode(GETFIELD,MINER,FIELD,ARR));
                    pre.add(new MethodInsnNode(INVOKESTATIC,HELPER,"distribute","("+TE+ARR+")V",false));
                    pre.add(new VarInsnNode(ALOAD,0));pre.add(new InsnNode(ACONST_NULL));pre.add(new FieldInsnNode(PUTFIELD,MINER,FIELD,ARR));pre.add(new JumpInsnNode(GOTO,done));
                    pre.add(legacy);pre.add(new FrameNode(F_NEW,context.local.size(),context.local.toArray(),0,new Object[0]));
                    m.instructions.insertBefore(i,pre);outputs++;
                }
            }
        }
        if(captures!=1||outputs!=1||checks!=1)throw new IllegalStateException("IC2 Miner native alternate source shape "+captures+"/"+outputs+"/"+checks);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[IC2] exact Miner native alternate rock host output");return writer.toByteArray();
    }
    public static int physicalMineId(int original,TileEntity t,int x,int y,int z){
        if(t!=null&&t.getWorldObj()!=null&&t.getWorldObj().getBlockType(new TilePos(x,y,z))==Blocks.MARBLE)
            return 1;
        return original;
    }
    private static boolean host(Block<?> b){
        return b==Blocks.BASALT||b==Blocks.LIMESTONE||b==Blocks.GRANITE||b==Blocks.MARBLE||b==Blocks.PERMAFROST
            ||b==Blocks.ORE_IRON_BASALT||b==Blocks.ORE_IRON_LIMESTONE||b==Blocks.ORE_IRON_GRANITE||b==Blocks.ORE_IRON_PERMAFROST
            ||b==Blocks.ORE_GOLD_BASALT||b==Blocks.ORE_GOLD_LIMESTONE||b==Blocks.ORE_GOLD_GRANITE||b==Blocks.ORE_GOLD_PERMAFROST;
    }
    public static ItemStack[] capture(TileEntity t,int x,int y,int z,int meta){
        if(t==null||t.getWorldObj()==null)return null;
        var world=t.getWorldObj();var pos=new TilePos(x,y,z);var actual=world.getBlockType(pos);
        if(!host(actual))return null;
        var drops=actual.getBreakResult(world,EnumDropCause.PROPER_TOOL,pos,world.getBlockData(pos),world.getTileEntity(pos));
        if(drops==null)return new ItemStack[0];
        var result=new ItemStack[drops.length];for(int i=0;i<drops.length;i++)result[i]=ItemStack.of(drops[i]);return result;
    }
    public static void distribute(TileEntity t,ItemStack[] drops){


        try{
            var output=Class.forName("ic2.TileEntityMiner",false,t.getClass().getClassLoader()).getMethod("distributeDrop",net.minecraft.core.world.World.class,int.class,int.class,int.class,ItemStack.class);
            for(var stack:drops)if(stack!=null&&stack.stackSize>0)output.invoke(null,t.getWorldObj(),t.tilePos.x(),t.tilePos.y(),t.tilePos.z(),stack);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("IC2 Miner original output route",e);}
    }
}
