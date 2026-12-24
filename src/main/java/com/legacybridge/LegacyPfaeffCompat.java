package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

                                                                              
                                                                                
public final class LegacyPfaeffCompat {
    private static final String ALLOC="fe5b20b7d8478270ac0d306c7b6678ea417c450b220cb9bb2c8026e44ed31596";
    private static final String FAN="9a6cf730c74cac2e2148168061031e46c0c4e1425c049061b17194d9e37e1e27";
    private static final String OUTPUTS="ddbda1bc642d33f1c2fe90fc15d3ecb713b329d65b926f02c7b58473831d69fb";
    private static final String STACK="Lnet/minecraft/src/ItemStack;", INV="Lnet/minecraft/src/IInventory;";
    private static final String SHIM="net/minecraft/src/TileEntity", CORE="net/minecraft/core/block/entity/TileEntity";
    private LegacyPfaeffCompat(){}
    static String match(byte[] bytes) {
        try {
            String name=new ClassReader(bytes).getClassName(), expected=switch(name) {
                case "BlockAllocator" -> ALLOC; case "BlockFan" -> FAN; case "AllocatorMachineOutputs" -> OUTPUTS; default -> null;
            };
            return expected!=null && expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?name:null;
        }catch(Exception e){return null;}
    }
    static byte[] remapMapped(byte[] bytes,String original) {
        if(original==null)return bytes;
        ClassReader r=new ClassReader(bytes); ClassNode n=new ClassNode();r.accept(n,0);
        if(!original.equals(n.name))return bytes;
        int count=0,cart=0,copy=0;
        for(MethodNode m:n.methods) {
            if(original.equals("AllocatorMachineOutputs") && m.name.equals("checkSlot") && m.desc.equals("("+INV+STACK+"I)Z")) {
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPfaeffCompat","tagSafeSlot",m.desc,false));
                m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
            } else if(original.equals("BlockAllocator")&&(m.name.equals("containerAtPos")||m.name.equals("getDoubleChest"))) {
                for(AbstractInsnNode ins:m.instructions.toArray()) {
                    if(ins instanceof MethodInsnNode c && c.getOpcode()==Opcodes.INVOKESTATIC &&
                        c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge") && c.name.equals("getBlockTileEntity") &&
                        c.desc.equals("(Lnet/minecraft/core/world/World;III)L"+SHIM+";")) {
                        c.owner="com/legacybridge/bridge/LegacyNativeChestBridge";
                        c.desc="(Lnet/minecraft/core/world/World;III)L"+CORE+";";count++;
                    }
                    if(ins instanceof FrameNode f) {
                        if(f.local!=null)for(int i=0;i<f.local.size();i++)if(SHIM.equals(f.local.get(i)))f.local.set(i,CORE);
                        if(f.stack!=null)for(int i=0;i<f.stack.size();i++)if(SHIM.equals(f.stack.get(i)))f.stack.set(i,CORE);
                    }
                }
                if(m.localVariables!=null)for(LocalVariableNode l:m.localVariables)if(l.desc.equals("L"+SHIM+";"))l.desc="L"+CORE+";";
            } else if(original.equals("BlockAllocator")&&(m.name.equals("outputItem")||m.name.equals("allocateItems"))) {
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&
                    f.owner.equals("net/minecraft/core/entity/vehicle/EntityMinecart")&&f.name.equals("minecartType")&&f.desc.equals("I")) {
                    m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,f.owner,"getType","()B",false));cart++;
                }
                            if(m.name.equals("allocateItems"))for(AbstractInsnNode ins:m.instructions.toArray()) {
                    if(!(ins instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW||!t.desc.equals("net/minecraft/src/ItemStack"))continue;
                    AbstractInsnNode d=next(t),a=next(d),i=next(a),get=next(i),item=next(get),one=next(item),meta=next(one),ctor=next(meta);
                    if(d==null||d.getOpcode()!=Opcodes.DUP||!(a instanceof VarInsnNode av)||av.getOpcode()!=Opcodes.ALOAD||
                        !(i instanceof VarInsnNode iv)||iv.getOpcode()!=Opcodes.ILOAD||!(get instanceof MethodInsnNode slot)||
                        !slot.owner.equals("net/minecraft/src/IInventory")||!slot.name.equals("getStackInSlot")||!slot.desc.equals("(I)"+STACK)||
                        !(item instanceof MethodInsnNode gi)||!gi.owner.equals("net/minecraft/src/ItemStack")||!gi.name.equals("getItem")||
                        one==null||one.getOpcode()!=Opcodes.ICONST_1||!(meta instanceof VarInsnNode mv)||mv.getOpcode()!=Opcodes.ILOAD||
                        !(ctor instanceof MethodInsnNode c)||c.getOpcode()!=Opcodes.INVOKESPECIAL||!c.owner.equals("net/minecraft/src/ItemStack")||!c.name.equals("<init>")||!c.desc.equals("(Lnet/minecraft/src/Item;II)V"))continue;
                    m.instructions.remove(t);m.instructions.remove(d);m.instructions.remove(item);m.instructions.remove(one);m.instructions.remove(meta);
                    m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPfaeffCompat","copyOne","("+STACK+")"+STACK,false));copy++;
                }
            } else if(original.equals("BlockFan")&&m.name.equals("onNeighborBlockChange")) {
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c &&
                    c.getOpcode()==Opcodes.INVOKESTATIC && c.owner.equals("com/legacybridge/bridge/LegacyWorldBridge") &&
                    c.name.equals("scheduleBlockUpdate") && c.desc.equals("(Lnet/minecraft/core/world/World;IIIII)V")) {
                    c.owner="com/legacybridge/LegacyPfaeffCompat";c.name="scheduleCurrentFan";count++;
                }
            }
        }
                                                                          
        if(count!=(original.equals("BlockAllocator")?7:1)||(original.equals("BlockAllocator")&&(cart!=2||copy!=1))) {
            Logger.warn("[Pfaeff] rejected "+original+" call count "+count+" cart "+cart+" copy "+copy);return bytes;
        }
        ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);n.accept(w);
        Logger.info("[Pfaeff] exact "+original+" native adapt "+count+" callsites");
        return w.toByteArray();
    }
    private static AbstractInsnNode next(AbstractInsnNode n){if(n==null)return null;n=n.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();return n;}
    public static net.minecraft.src.ItemStack copyOne(net.minecraft.src.ItemStack source){
        if(source==null)return null;var result=source.copy();result.stackSize=1;return result;
    }
    public static boolean tagSafeSlot(net.minecraft.src.IInventory inv,net.minecraft.src.ItemStack incoming,int slot){
        if(inv==null||incoming==null||slot<0||slot>=inv.getSizeInventory()||incoming.stackSize<=0)return false;
        var n=incoming.toCore();if(n==null||n.getItem()==null)return false;
        int limit=Math.min(inv.getInventoryStackLimit(),n.getMaxStackSize());if(n.stackSize>limit)return false;
        var old=inv.getStackInSlot(slot);if(old==null)return true;
        var o=old.toCore();return o!=null&&o.getItem()==n.getItem()&&o.getMetadata()==n.getMetadata()&&
            java.util.Objects.equals(o.getData().getValue(),n.getData().getValue())&&
            (long)o.stackSize+n.stackSize<=Math.min(limit,o.getMaxStackSize());
    }
                                                                             
                                                                         
    public static void scheduleCurrentFan(World w,int x,int y,int z,int previous,int delay) {
        if(w==null)return;
        var current=w.getBlockType(new TilePos(x,y,z));
        if(current!=null && current.getLogic()!=null && current.getLogic().getClass().getName().equals("BlockFan"))
            w.scheduleBlockUpdate(x,y,z,current.id(),(long)delay);
    }
}
