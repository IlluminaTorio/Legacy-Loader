package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyEarlyElevatorCompat implements Opcodes {
    private static final String HASH="dfcd5455742f960f5d68ad75e2d5d838254a429ed3280acff2d2f01f6ad41fc1";
    private static final String MOD="watermelonmojito/elevatorsmod/ElevatorsMod",MOD_HASH="7ef1fcc2a88e11bb048edcd279143cc8a9a0296ad8e5636eba0beb6aeec027fc";
    private static final String BLOCK="watermelonmojito/elevatorsmod/server/ElevatorBlock",BLOCK_HASH="02def0fb1fa38b2563e71d9eac86321f891501413f8d9b9ab4607a3f60a05878";
    private static final String MIXIN="watermelonmojito/elevatorsmod/mixin/EntityPlayerMixin",MIXIN_HASH="a5b619c426dc39d0878720bd284bc9210d8735b02e03d7df12dfe6d98810e162";
    private static final String H="com/legacybridge/bridge/LegacyEarlyElevatorCompat", B="Lnet/minecraft/core/block/Block;", W="Lnet/minecraft/core/world/World;", P="Lnet/minecraft/core/entity/player/Player;", OLD_AABB="net/minecraft/core/util/phys/AABB", AABB="Lorg/joml/primitives/AABBd;";
    private LegacyEarlyElevatorCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==11534&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    private static void clearBody(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();}
    static byte[] rewrite(String n,byte[] raw){
        boolean mod=n.equals(MOD+".class")&&hash(raw).equals(MOD_HASH),block=n.equals(BLOCK+".class")&&hash(raw).equals(BLOCK_HASH),mixin=n.equals(MIXIN+".class")&&hash(raw).equals(MIXIN_HASH);
        if(!mod&&!block&&!mixin)return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);int configs=0,inits=0,ctors=0,teleports=0,predicates=0,ids=0,lookups=0,cubes=0,offsets=0;
        if(block)cn.superName="java/lang/Object";
        for(var m:cn.methods){
            if(mod&&m.name.equals("<clinit>"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.owner.equals("turniplabs/halplibe/util/TomlConfigHandler")&&call.name.equals("<init>")&&call.desc.equals("(Lturniplabs/halplibe/util/ConfigUpdater;Ljava/lang/String;Lturniplabs/halplibe/util/toml/Toml;)V")){
                var toml=i.getPrevious();var id=toml.getPrevious();var nil=id.getPrevious();
                if(!(toml instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||!(id instanceof LdcInsnNode constant)||!"elevatorsmod".equals(constant.cst)||nil.getOpcode()!=ACONST_NULL)throw new IllegalStateException("old exact Elevator config constructor shape");

                m.instructions.remove(nil);call.desc="(Ljava/lang/String;Lturniplabs/halplibe/util/toml/Toml;)V";configs++;
            }
            if(mod&&m.name.equals("onInitialize")&&m.desc.equals("()V")){
                clearBody(m);m.instructions.add(new FieldInsnNode(GETSTATIC,MOD,"LOGGER","Lorg/slf4j/Logger;"));
                m.instructions.add(new LdcInsnNode("ElevatorsMod initialized."));
                m.instructions.add(new MethodInsnNode(INVOKEINTERFACE,"org/slf4j/Logger","info","(Ljava/lang/String;)V",true));
                m.instructions.add(new FieldInsnNode(GETSTATIC,"net/minecraft/core/block/Blocks","BLOCK_STEEL",B));
                m.instructions.add(new FieldInsnNode(PUTSTATIC,MOD,"elevator",B));m.instructions.add(new InsnNode(RETURN));inits++;continue;
            }
            if(block&&m.name.equals("<init>")){


                clearBody(m);m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new MethodInsnNode(INVOKESPECIAL,"java/lang/Object","<init>","()V",false));m.instructions.add(new InsnNode(RETURN));ctors++;continue;
            }
            if(block&&m.name.equals("teleport")){
                clearBody(m);m.instructions.add(new VarInsnNode(DLOAD,0));m.instructions.add(new VarInsnNode(DLOAD,2));m.instructions.add(new VarInsnNode(DLOAD,4));m.instructions.add(new VarInsnNode(ALOAD,6));
                m.instructions.add(new MethodInsnNode(INVOKESTATIC,H,"teleport","(DDD"+P+")V",false));m.instructions.add(new InsnNode(RETURN));teleports++;continue;
            }
            if(block||mixin)for(var i:m.instructions.toArray()){
                if(i instanceof TypeInsnNode t&&t.getOpcode()==INSTANCEOF&&t.desc.equals(BLOCK)){
                    m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,H,"isSteel","("+B+")Z",false));predicates++;
                }else if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/core/block/Block")&&f.name.equals("blockSteel")&&f.desc.equals(B)&&i.getNext() instanceof FieldInsnNode index&&index.getOpcode()==GETFIELD&&index.owner.equals(f.owner)&&index.name.equals("id")&&index.desc.equals("I")){
                    m.instructions.remove(index);m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,H,"steelId","()I",false));ids++;
                }else if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL){
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlock")&&call.desc.equals("(III)"+B)){
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,H,"block","("+W+"III)"+B,false));lookups++;
                    }else if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockId")&&call.desc.equals("(III)I")){
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,H,"blockId","("+W+"III)I",false));lookups++;
                    }else if(mixin&&call.owner.equals(OLD_AABB)&&call.name.equals("getOffsetBoundingBox")&&call.desc.equals("(DDD)L"+OLD_AABB+";")){
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyAABBBridge","getOffsetBoundingBox","("+AABB+"DDD)"+AABB,false));offsets++;
                    }else if(mixin&&call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getCubes")&&call.desc.equals("(Lnet/minecraft/core/entity/Entity;L"+OLD_AABB+";)Ljava/util/List;")){
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","getCubes","("+W+"Lnet/minecraft/core/entity/Entity;"+AABB+")Ljava/util/List;",false));cubes++;
                    }
                }
            }
        }
        if(mod&&(configs!=1||inits!=1)||block&&(ctors!=1||teleports!=1||predicates!=2||ids!=2||lookups!=6)||mixin&&(predicates!=2||lookups!=2||cubes!=1||offsets!=1))throw new IllegalStateException("old exact Elevator source shape "+n+" "+configs+"/"+inits+"/"+ctors+"/"+teleports+"/"+predicates+"/"+ids+"/"+lookups+"/"+cubes+"/"+offsets);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta-early] exact Elevator source ABI "+n);return writer.toByteArray();
    }
    public static boolean isSteel(Block<?> b){return b==Blocks.BLOCK_STEEL;}
    public static int steelId(){return Blocks.BLOCK_STEEL.id();}
    public static Block<?> block(World w,int x,int y,int z){var b=w.getBlockType(new TilePos(x,y,z));return b==Blocks.AIR?null:b;}
    public static int blockId(World w,int x,int y,int z){var b=w.getBlockType(new TilePos(x,y,z));return b==null?0:b.id();}
    public static void teleport(double x,double y,double z,Player p){
        if(p==null||p.world==null||p.world.isClientSide)return;


        for(Class<?> type=p.getClass();type!=null;type=type.getSuperclass()){
            if(type.getName().equals("net.minecraft.server.entity.player.PlayerServer")){
                try{
                    Object handler=type.getField("playerNetServerHandler").get(p);
                    if(handler!=null){handler.getClass().getMethod("teleport",double.class,double.class,double.class).invoke(handler,x,y,z);return;}
                    p.moveTo(x,y,z,p.yRot,p.xRot);return;
                }catch(ReflectiveOperationException e){throw new IllegalStateException("old Elevator native server teleport",e);}
            }
            if(type.getName().equals("net.minecraft.client.entity.player.PlayerLocal")){


                p.moveTo(x,y,z,p.yRot,p.xRot);return;
            }
        }
    }
}
