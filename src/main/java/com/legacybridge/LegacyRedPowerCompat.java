package com.legacybridge;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;

public final class LegacyRedPowerCompat {
    private static final String ORIGINAL_CORE_PROXY =
            "5f9da34d45c87ce1891b4ba86a3cc566a2ea8496b2daec7800513d6ebd80e7b0";

    private LegacyRedPowerCompat() {}
                                                                         
    public static final String[][] RAW_SHEETS={
        {"redpowerarray","/eloraam/array/array1.png","legacy_render_array1_"},
        {"redpowerlogic","/eloraam/intred/intred1.png","legacy_render_intred1_"},
        {"redpowerwiring","/eloraam/wiring/redpower1.png","legacy_render_redpower1_"},
        {"redpowerlighting","/eloraam/lighting/lighting1.png","legacy_render_lighting1_"},
        {"redpowercore","/eloraam/core/items1.png","legacy_render_items1_"}
    };
    public static String rawTilePrefix(String path){
        if(path==null||path.equals("/terrain.png"))return "legacy_render_tile_";
        if(!path.startsWith("/"))path="/"+path;
        for(String[] sheet:RAW_SHEETS)if(sheet[1].equals(path))return sheet[2];
        return null;
    }


    static LegacyModContainer moduleOwner(LegacyModContainer current) {
        if (current == null || !current.id.startsWith("redpower")) return current;
        for (StackTraceElement caller : Thread.currentThread().getStackTrace()) {
            String name = caller.getClassName();
            if (!(name.startsWith("RedPower") || name.startsWith("mod_RedPower"))) continue;
            LegacyModContainer owner = BridgeRuntime.ownerOfClass(name);
            if (owner != null && owner.id.startsWith("redpower")) return owner;
        }
        return current;
    }

    static boolean sameFamily(String a, String b) {
        return redPowerModule(a) && redPowerModule(b);
    }

    private static boolean redPowerModule(String id) {
        return "redpowercore".equals(id) || "redpowerwiring".equals(id) || "redpowerlogic".equals(id)
                || "redpowerlighting".equals(id) || "redpowerarray".equals(id);
    }

    public static boolean normalBlock(World world, int x, int y, int z) {
        TilePos pos = new TilePos(x,y,z);
        Block<?> block = world.getBlockType(pos);
        return block != null && world.getBlockMaterial(pos).isSolid()
                && block.isSolidRender() && block.isCubeShaped();
    }

                                                                      
                                                                           
                                                                          
    public static boolean nativeRedstoneBlock(Object access,int x,int y,int z){
        return access instanceof net.minecraft.core.world.WorldSource source
                &&source.getBlockType(new TilePos(x,y,z))==net.minecraft.core.block.Blocks.BLOCK_REDSTONE;
    }

                                                                               
                                                                          
                                                                              
                                                                     
    public static boolean notifyNativeNeighbor(Object access,int x,int y,int z,int legacySource){
        if (!(access instanceof World world)) return false;
        TilePos pos=new TilePos(x,y,z);
        Block<?> target=world.getBlockType(pos);
        if (target==null || target.getLogic() instanceof net.minecraft.src.Block) return false;
        int sourceId=LegacyIdMap.blockBta(legacySource);
        Block<?>[] blocks=net.minecraft.core.block.Blocks.blocksList;
        Block<?> source=sourceId>=0&&sourceId<blocks.length?blocks[sourceId]:null;
        target.onNeighborChanged(world,pos,source==null?net.minecraft.core.block.Blocks.AIR:source);
        return true;
    }

    static byte[] remapOriginal(byte[] original) {
        ClassReader reader = new ClassReader(original);
        boolean powerLib = "eloraam/core/RedPowerLib".equals(reader.getClassName());
        boolean extended = "eloraam/core/BlockExtended".equals(reader.getClassName());
        if (!powerLib && !extended && !"eloraam/core/CoreProxy".equals(reader.getClassName())) return original;
        String expected = powerLib ? "18323c79c55184bdaa307756c8d6729c9ef444254eac8dd564fd1830afc851c9"
                : extended ? "cf5118c88ea8c9ad4a98681d04949142bd6c0267c03381e960f305aa41ab8eca" : ORIGINAL_CORE_PROXY;
        try {
            StringBuilder hex = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(original)) {
                hex.append(Character.forDigit((b >>> 4) & 15,16));
                hex.append(Character.forDigit(b & 15,16));
            }
            if (!expected.contentEquals(hex)) return original;
        } catch(NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
        ClassWriter writer = new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9,writer) {
            @Override public void visitEnd(){
                if(extended){
                                                                           
                                                                             
                                                                         
                                                                           
                    MethodVisitor mv=super.visitMethod(Opcodes.ACC_PUBLIC,"isCubeShaped","()Z",null,null);
                    mv.visitCode();mv.visitInsn(Opcodes.ICONST_0);mv.visitInsn(Opcodes.IRETURN);mv.visitMaxs(1,1);mv.visitEnd();
                }
                super.visitEnd();
            }
            @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] exceptions) {
                MethodVisitor mv=super.visitMethod(access,name,desc,sig,exceptions);
                if (powerLib) {
                    if("notifyBlock".equals(name)&&"(Lfd;IIII)V".equals(desc))return new MethodVisitor(Opcodes.ASM9,mv){
                        @Override public void visitCode(){
                            super.visitCode();
                            Label legacy=new Label();
                            visitVarInsn(Opcodes.ALOAD,0);
                            for(int i=1;i<=4;i++)visitVarInsn(Opcodes.ILOAD,i);
                            visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRedPowerCompat","notifyNativeNeighbor","(Ljava/lang/Object;IIII)Z",false);
                            visitJumpInsn(Opcodes.IFEQ,legacy);
                            visitInsn(Opcodes.RETURN);
                            visitLabel(legacy);visitFrame(Opcodes.F_SAME,0,null,0,null);
                        }
                    };
                    if("getConSides".equals(name)&&"(Lxp;IIIII)I".equals(desc))return new MethodVisitor(Opcodes.ASM9,mv){
                        @Override public void visitCode(){
                            super.visitCode();
                            Label original=new Label(),incompatible=new Label();
                            visitVarInsn(Opcodes.ALOAD,0);
                            for(int i=1;i<=3;i++)visitVarInsn(Opcodes.ILOAD,i);
                            visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRedPowerCompat","nativeRedstoneBlock","(Ljava/lang/Object;III)Z",false);
                            visitJumpInsn(Opcodes.IFEQ,original);
                            visitInsn(Opcodes.ICONST_0);visitVarInsn(Opcodes.ILOAD,5);
                            visitMethodInsn(Opcodes.INVOKESTATIC,"eloraam/core/RedPowerLib","isCompatible","(II)Z",false);
                            visitJumpInsn(Opcodes.IFEQ,incompatible);
                            visitLdcInsn(1073741823);visitInsn(Opcodes.IRETURN);
                            visitLabel(incompatible);visitFrame(Opcodes.F_SAME,0,null,0,null);visitInsn(Opcodes.ICONST_0);visitInsn(Opcodes.IRETURN);
                            visitLabel(original);visitFrame(Opcodes.F_SAME,0,null,0,null);
                        }
                    };
                                                                            
                                                                              
                                                                                
                    if("getTileOrRedstoneCurrentStrength".equals(name)&&"(Lfd;IIIII)I".equals(desc))return new MethodVisitor(Opcodes.ASM9,mv){
                        @Override public void visitMethodInsn(int opcode,String owner,String method,String descriptor,boolean itf){
                            super.visitMethodInsn(opcode,owner,method,descriptor,itf);
                            if(opcode==Opcodes.INVOKEVIRTUAL&&"fd".equals(owner)&&"e".equals(method)&&"(III)I".equals(descriptor)){
                                visitIntInsn(Opcodes.BIPUSH,15);visitInsn(Opcodes.IAND);
                            }
                        }
                    };
                    if (!"updateCurrent".equals(name) || !"(Lfd;III)V".equals(desc)) return mv;
                    return new MethodVisitor(Opcodes.ASM9,mv) {
                        @Override public void visitMethodInsn(int opcode,String owner,String method,String descriptor,boolean itf) {
                            if (opcode==Opcodes.INVOKEINTERFACE && "java/util/List".equals(owner)
                                    && "toArray".equals(method) && "()[Ljava/lang/Object;".equals(descriptor)) {
                                visitInsn(Opcodes.ICONST_0);
                                visitTypeInsn(Opcodes.ANEWARRAY,"java/lang/Integer");
                                descriptor="([Ljava/lang/Object;)[Ljava/lang/Object;";
                            }
                            super.visitMethodInsn(opcode,owner,method,descriptor,itf);
                        }
                    };
                }
                if (!"isNormalBlock".equals(name)||!"(Lxp;III)Z".equals(desc)) return mv;
                return new MethodVisitor(Opcodes.ASM9,mv) {
                    @Override public void visitCode() {
                        super.visitCode();
                        Label legacy = new Label();
                        String world="net/minecraft/core/world/World";
                        visitVarInsn(Opcodes.ALOAD,0);
                        visitTypeInsn(Opcodes.INSTANCEOF,world);
                        visitJumpInsn(Opcodes.IFEQ,legacy);
                        visitVarInsn(Opcodes.ALOAD,0);
                        visitTypeInsn(Opcodes.CHECKCAST,world);
                        for (int i=1;i<=3;i++) visitVarInsn(Opcodes.ILOAD,i);
                        visitMethodInsn(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRedPowerCompat",
                                "normalBlock","(L"+world+";III)Z",false);
                        visitInsn(Opcodes.IRETURN);
                        visitLabel(legacy);
                        visitFrame(Opcodes.F_SAME,0,null,0,null);
                    }
                };
            }
        },0);
        return writer.toByteArray();
    }
}
