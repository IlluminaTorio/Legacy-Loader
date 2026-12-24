package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                                                                
public final class LegacyBuildCraftFactoryCompat {
    private static final String NATIVE_DROP_DESC="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/ItemStack;";
    private static final String NATIVE_DROP_TEST="(Lnet/minecraft/core/world/World;III)Z";

                                                                           
                                                                                    
    public static boolean scopedNativeMiningBlock(net.minecraft.core.world.World world,int x,int y,int z) {
        if(world==null)return false;
        var block=world.getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z));
        if(block==null||!"minecraft".equals(block.namespaceId().namespace()))return false;
        for(int id:new int[]{1,3,4,12,13,14,15,16,17,21,56,73,82,89})
            if(block==com.legacybridge.VanillaBlocks.byLegacyId(id))return true;
                                                                            
                                                                                
                                                                                 
        if (
            block==net.minecraft.core.block.Blocks.ORE_COAL_BASALT||block==net.minecraft.core.block.Blocks.ORE_COAL_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_COAL_GRANITE||block==net.minecraft.core.block.Blocks.ORE_COAL_PERMAFROST
            ||            block==net.minecraft.core.block.Blocks.ORE_IRON_BASALT||block==net.minecraft.core.block.Blocks.ORE_IRON_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_IRON_GRANITE||block==net.minecraft.core.block.Blocks.ORE_IRON_PERMAFROST
            ||            block==net.minecraft.core.block.Blocks.ORE_GOLD_BASALT||block==net.minecraft.core.block.Blocks.ORE_GOLD_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_GOLD_GRANITE||block==net.minecraft.core.block.Blocks.ORE_GOLD_PERMAFROST
            ||            block==net.minecraft.core.block.Blocks.ORE_LAPIS_BASALT||block==net.minecraft.core.block.Blocks.ORE_LAPIS_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_LAPIS_GRANITE||block==net.minecraft.core.block.Blocks.ORE_LAPIS_PERMAFROST
            ||            block==net.minecraft.core.block.Blocks.ORE_DIAMOND_BASALT||block==net.minecraft.core.block.Blocks.ORE_DIAMOND_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_DIAMOND_GRANITE||block==net.minecraft.core.block.Blocks.ORE_DIAMOND_PERMAFROST
            ||            block==net.minecraft.core.block.Blocks.ORE_REDSTONE_BASALT||block==net.minecraft.core.block.Blocks.ORE_REDSTONE_LIMESTONE||block==net.minecraft.core.block.Blocks.ORE_REDSTONE_GRANITE||block==net.minecraft.core.block.Blocks.ORE_REDSTONE_PERMAFROST)return true;
        return false;
    }

    public static net.minecraft.src.ItemStack scopedNativeMiningDrop(net.minecraft.core.world.World world,int x,int y,int z) {
        var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
        var block=world.getBlockType(pos);
        var drops=block.getBreakResult(world,net.minecraft.core.enums.EnumDropCause.PROPER_TOOL,pos,world.getBlockData(pos),world.getTileEntity(pos));
        if(drops==null||drops.length==0)return null;
                                                                       
                                                                      
        if(drops.length!=1) {
            com.legacybridge.Logger.warn("[buildcraft] unexpected native mining drop count "+drops.length+" for "+block.namespaceId());
            return null;
        }
        return net.minecraft.src.ItemStack.of(drops[0]);
    }

    static byte[] remapBlockDrops(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods) {
            if(!"getItemStackFromBlock".equals(m.name)||!NATIVE_DROP_DESC.equals(m.desc)
                    ||(m.access&Opcodes.ACC_STATIC)==0||!m.tryCatchBlocks.isEmpty())continue;
            int constructions=0;
            for(AbstractInsnNode insn:m.instructions)if(insn instanceof MethodInsnNode call &&
                call.getOpcode()==Opcodes.INVOKESPECIAL && "net/minecraft/src/ItemStack".equals(call.owner)
                &&"<init>".equals(call.name)&&"(III)V".equals(call.desc)) constructions++;
            if(constructions!=1)return bytes;
            String fallback="legacybridge$originalGetItemStackFromBlock";
            m.name=fallback;
            MethodNode wrapper=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"getItemStackFromBlock",NATIVE_DROP_DESC,null,null);
            InsnList ins=wrapper.instructions;
            for(int i=0;i<4;i++)ins.add(new VarInsnNode(i==0?Opcodes.ALOAD:Opcodes.ILOAD,i));
            ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftFactoryCompat","scopedNativeMiningBlock",NATIVE_DROP_TEST,false));
            LabelNode stock=new LabelNode();ins.add(new JumpInsnNode(Opcodes.IFEQ,stock));
            for(int i=0;i<4;i++)ins.add(new VarInsnNode(i==0?Opcodes.ALOAD:Opcodes.ILOAD,i));
            ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftFactoryCompat","scopedNativeMiningDrop",NATIVE_DROP_DESC,false));
            ins.add(new InsnNode(Opcodes.ARETURN));
            ins.add(stock);ins.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
            for(int i=0;i<4;i++)ins.add(new VarInsnNode(i==0?Opcodes.ALOAD:Opcodes.ILOAD,i));
            ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,node.name,fallback,NATIVE_DROP_DESC,false));
            ins.add(new InsnNode(Opcodes.ARETURN));wrapper.maxStack=4;wrapper.maxLocals=4;
            node.methods.add(wrapper);ClassWriter writer=new ClassWriter(0);node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] Mining drops for exact tested native stock block identities use BTA break result");
            return writer.toByteArray();
        }
        return bytes;
    }

                                                                               
                                                                       
                                                                          
    static byte[] remapQuarrySpeed(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();reader.accept(node,0);
        java.util.List<FieldInsnNode> sites=new java.util.ArrayList<>();
        int reads=0,writes=0;
        for(MethodNode m:node.methods)for(AbstractInsnNode insn:m.instructions)if(insn instanceof FieldInsnNode f
            &&"buildcraft/factory/EntityMechanicalArm".equals(f.owner)&&"speed".equals(f.name)&&"F".equals(f.desc)) {
            if(f.getOpcode()==Opcodes.GETFIELD)reads++;
            else if(f.getOpcode()==Opcodes.PUTFIELD)writes++;
            else return bytes;
            sites.add(f);
        }
        if(reads!=1||writes!=2)return bytes;
        for(FieldInsnNode f:sites)f.desc="D";
        patchEntityNbt(node,"buildcraft/factory/EntityMechanicalArm",1,1);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        com.legacybridge.Logger.info("[buildcraft] Quarry keeps three original arm.speed double references");
        return writer.toByteArray();
    }

                                                                       
                                                                            
                                                                 
    static byte[] remapArmSave(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(!patchEntityNbt(node,"buildcraft/core/EntityBlock",4,4))return bytes;
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    private static boolean patchEntityNbt(ClassNode node,String owner,int expectedRead,int expectedWrite) {
        java.util.List<MethodInsnNode> reads=new java.util.ArrayList<>(),writes=new java.util.ArrayList<>();
        for(MethodNode m:node.methods)for(AbstractInsnNode insn:m.instructions)if(insn instanceof MethodInsnNode call &&
            call.getOpcode()==Opcodes.INVOKEVIRTUAL&&owner.equals(call.owner)
            &&"(Lcom/mojang/nbt/tags/CompoundTag;)V".equals(call.desc)) {
            if("readFromNBT".equals(call.name))reads.add(call);
            if("writeToNBT".equals(call.name))writes.add(call);
        }
        if(reads.size()!=expectedRead||writes.size()!=expectedWrite)return false;
        for(MethodInsnNode call:reads)call.name="load";
        for(MethodInsnNode call:writes)call.name="saveWithoutId";
        com.legacybridge.Logger.info("[buildcraft] "+node.name+" preserves nested Entity NBT ("+reads.size()+"/"+writes.size()+")");
        return true;
    }

    private static final String PUMP = "buildcraft/factory/TilePump";
    private static final String PIPE = "buildcraft/transport/TilePipe";
    private static final String SIDE = "buildcraft/api/Orientations";
    private static final String SOURCE_FILL = "(L"+SIDE+";I)I";
    private static final String BRIDGE_FILL = "(L"+PIPE+";L"+SIDE+";I)I";
    private static final String HELPER = "legacybridge$fillWholePumpQuanta";
    private LegacyBuildCraftFactoryCompat() {}

    public static int wholePumpAmount(int available,int flowRate,int fromSide,int toSide) {
                                                                             
                                                                           
                                                                             
        if (flowRate<=0 || (1000 % flowRate)!=0 || available % flowRate != 0
                || fromSide % flowRate != 0 || toSide % flowRate != 0) return available;
        long room=250L-fromSide-toSide+flowRate;
        long capped=Math.max(0L,Math.min((long)available,room));
        return (int)(capped/flowRate*flowRate);
    }

    static byte[] remap(byte[] bytes,ClassReader reader) {
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        MethodNode target=null;
        MethodInsnNode fill=null;
        for(MethodNode m:node.methods) {
            if(HELPER.equals(m.name)) return bytes;
            if(!"tick".equals(m.name)||!"()V".equals(m.desc))continue;
            for(AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode) {
                MethodInsnNode call=(MethodInsnNode)insn;
                if(call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!PIPE.equals(call.owner)
                        ||!"fill".equals(call.name)||!SOURCE_FILL.equals(call.desc))continue;
                if(fill!=null)return bytes;
                fill=call;target=m;
            }
        }
        if(fill==null)return bytes;
        target.instructions.set(fill,new MethodInsnNode(Opcodes.INVOKESTATIC,PUMP,HELPER,BRIDGE_FILL,false));
        MethodNode helper=new MethodNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,HELPER,BRIDGE_FILL,null,null);
        InsnList ins=helper.instructions;
        ins.add(new VarInsnNode(Opcodes.ALOAD,0)); ins.add(new VarInsnNode(Opcodes.ALOAD,1));
        ins.add(new VarInsnNode(Opcodes.ILOAD,2)); ins.add(new FieldInsnNode(Opcodes.GETSTATIC,PIPE,"flowRate","I"));
        readSide(ins,"sideToCenter"); readSide(ins,"centerToSide");
        ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftFactoryCompat",
                "wholePumpAmount","(IIII)I",false));
        ins.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,PIPE,"fill",SOURCE_FILL,false));
        ins.add(new InsnNode(Opcodes.IRETURN));
        helper.maxStack=7; helper.maxLocals=3;
        node.methods.add(helper);
        ClassWriter writer=new ClassWriter(0);
        node.accept(writer);
        com.legacybridge.Logger.info("[buildcraft] Factory pump uses whole original fluid-pipe quanta");
        return writer.toByteArray();
    }

    static byte[] remapIdlePipe(byte[] bytes) {
        ClassReader reader=new ClassReader(bytes);
        if (!PIPE.equals(reader.getClassName())) return bytes;
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        for (MethodNode m:node.methods) {
            if (!"moveLiquids".equals(m.name)||!"()V".equals(m.desc))continue;
            MethodInsnNode last=null;
            int predicates=0;
            for (AbstractInsnNode insn:m.instructions.toArray()) if(insn instanceof MethodInsnNode) {
                MethodInsnNode call=(MethodInsnNode)insn;
                if (call.getOpcode()==Opcodes.INVOKEVIRTUAL&&PIPE.equals(call.owner)
                        && "canReceiveLiquid".equals(call.name)&&"(Lbuildcraft/api/Position;)Z".equals(call.desc)) {
                    predicates++; last=call;
                }
            }
            if (predicates!=2||last==null)return bytes;
            AbstractInsnNode branch=nextCode(last), stop=branch==null?null:nextCode(branch);
            if (!(branch instanceof JumpInsnNode)||branch.getOpcode()!=Opcodes.IFEQ
                    || stop==null || stop.getOpcode()!=Opcodes.RETURN) return bytes;
                                                                               
                                                                             
            InsnList epilogue=new InsnList();
            epilogue.add(new VarInsnNode(Opcodes.ALOAD,0));
            epilogue.add(new VarInsnNode(Opcodes.ILOAD,3));
            epilogue.add(new FieldInsnNode(Opcodes.GETSTATIC,PIPE,"flowRate","I"));
            epilogue.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftFactoryCompat",
                    "reclassifyStalledWholeBatch","(Ljava/lang/Object;II)V",false));
            m.instructions.insertBefore(stop,epilogue);
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] wake a stalled aligned fluid batch only at the original idle receiver return");
            return writer.toByteArray();
        }
        return bytes;
    }

    private static AbstractInsnNode nextCode(AbstractInsnNode insn) {
        for(AbstractInsnNode n=insn.getNext();n!=null;n=n.getNext())if(n.getOpcode()>=0)return n;
        return null;
    }

    private static final ClassValue<java.lang.reflect.Field[]> BUFFERS=new ClassValue<java.lang.reflect.Field[]>() {
        @Override protected java.lang.reflect.Field[] computeValue(Class<?> type) {
            try {
                return new java.lang.reflect.Field[]{ type.getField("sideToCenter"),type.getField("centerToSide"),
                        type.getField("isInput"),type.getField("centerIn"),type.getField("centerOut") };
            } catch(ReflectiveOperationException missing) { return new java.lang.reflect.Field[0]; }
        }
    };

    public static void reclassifyStalledWholeBatch(Object pipe,int destination,int rate) {
        if (rate!=20||destination<0||destination>=6)return;
        try {
            java.lang.reflect.Field[] fields=BUFFERS.get(pipe.getClass());
            if(fields.length!=5)return;
            int[] inbound=(int[])fields[0].get(pipe), outward=(int[])fields[1].get(pipe);
            boolean[] isInput=(boolean[])fields[2].get(pipe);
            int centerIn=fields[3].getInt(pipe),centerOut=fields[4].getInt(pipe);
            if(inbound.length!=6||outward.length!=6||isInput.length!=6||isInput[destination]
                    ||!aligned(centerIn,rate)||!aligned(centerOut,rate))return;
            for(int i=0;i<6;i++)if(!aligned(inbound[i],rate)||!aligned(outward[i],rate))return;

                                                                               
                                                                              
            if(centerIn>0&&centerOut==0) {
                fields[4].setInt(pipe,centerIn);
                fields[3].setInt(pipe,0);
            }
            for(int i=0;i<6;i++)if(isInput[i]&&inbound[i]>0&&outward[i]==0) {
                outward[i]=inbound[i];inbound[i]=0;
            }
            if(outward[destination]>0&&inbound[destination]==0) {
                inbound[destination]=outward[destination];outward[destination]=0;
            }
        } catch(IllegalAccessException missing) {
                                                                                  
        }
    }

    private static boolean aligned(int units,int rate) { return units>=0&&units % rate==0; }

    private static void readSide(InsnList ins,String field) {
                                                                          
                                                                             
        ins.add(new VarInsnNode(Opcodes.ALOAD,0));
        ins.add(new FieldInsnNode(Opcodes.GETFIELD,PIPE,field,"[I"));
        ins.add(new VarInsnNode(Opcodes.ALOAD,1));
        ins.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,SIDE,"ordinal","()I",false));
        ins.add(new InsnNode(Opcodes.IALOAD));
    }
}
