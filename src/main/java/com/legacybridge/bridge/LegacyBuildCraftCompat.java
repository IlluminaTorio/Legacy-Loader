package com.legacybridge.bridge;

import net.minecraft.core.world.World;
import net.minecraft.core.entity.Entity;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.ArrayList;
import java.util.List;

                                                                                                   
public final class LegacyBuildCraftCompat {
    private static final String WORLD_TEST = "(Lnet/minecraft/core/world/World;)Z";
    private LegacyBuildCraftCompat() {}

                                                                                                          
    public static void realizePlacedEngine(World world, net.minecraft.core.world.pos.TilePosc pos,
                                            net.minecraft.core.block.Block<?> placed) {
        if (world == null || world.isClientSide || placed == null || !placed.isEntityTile) return;
        Object legacy = com.legacybridge.LegacyContentRegistry.shimOf(placed);
        if (legacy == null || !"buildcraft.energy.BlockEngine".equals(legacy.getClass().getName())) return;
                                                                                     
                                                                                                              
        world.getTileEntity(pos);
    }

    public static boolean worldIsRemote(World world) {
        if (world == null) return false;
        for (Class<?> c=world.getClass();c!=null;c=c.getSuperclass()) {
            if ("net.minecraft.client.world.WorldClientMP".equals(c.getName())) return true;
            if ("net.minecraft.client.world.WorldClient".equals(c.getName())) return false;
        }
        return world.isClientSide;
    }

                                                                           
    private static Object remoteEntityCall(World world,String name,Class<?>[] types,Object... args) {
        try { return world.getClass().getMethod(name,types).invoke(world,args); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("BuildCraft remote entity operation "+name,e); }
    }
    public static Entity getProxyEntity(World world,int id) {
        return worldIsRemote(world) ? (Entity)remoteEntityCall(world,"getEntityFromId",new Class<?>[]{int.class},id) : null;
    }
    public static void storeProxyEntity(World world,Entity entity) {
        if (worldIsRemote(world)) remoteEntityCall(world,"addEntityToWorld",new Class<?>[]{int.class,Entity.class},entity.id,entity);
        else world.entityJoinedWorld(entity);
    }
    public static void removeProxyEntity(Entity entity) {
        entity.remove();
        if (worldIsRemote(entity.world)) remoteEntityCall(entity.world,"removeEntityFromWorld",new Class<?>[]{int.class},entity.id);
    }

    private static void patchProxyEntityMethods(ClassNode node) {
        String w="Lnet/minecraft/core/world/World;", e="Lnet/minecraft/core/entity/Entity;";
        for(MethodNode m:node.methods) {
            String helper=null; int args=0,ret=Opcodes.RETURN;
            if (m.name.equals("getEntity")&&m.desc.equals("("+w+"I)"+e)) {helper="getProxyEntity";args=2;ret=Opcodes.ARETURN;}
            if (m.name.equals("storeEntity")&&m.desc.equals("("+w+e+")V")) {helper="storeProxyEntity";args=2;}
            if (m.name.equals("removeEntity")&&m.desc.equals("("+e+")V")) {helper="removeProxyEntity";args=1;}
            if (helper==null||(m.access&Opcodes.ACC_STATIC)==0||!m.tryCatchBlocks.isEmpty()) continue;
            int checks=0,casts=0;
            for (AbstractInsnNode i:m.instructions) if(i instanceof TypeInsnNode t && t.desc.equals("net/minecraft/client/world/WorldClient")) {
                if(t.getOpcode()==Opcodes.INSTANCEOF)checks++;
                if(t.getOpcode()==Opcodes.CHECKCAST)casts++;
            }
            if(checks!=1||casts!=1)continue;
            m.instructions.clear(); m.localVariables=null;
            m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
            if(args==2)m.instructions.add(new VarInsnNode(ret==Opcodes.ARETURN?Opcodes.ILOAD:Opcodes.ALOAD,1));
            m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftCompat",helper,m.desc,false));
            m.instructions.add(new org.objectweb.asm.tree.InsnNode(ret));m.maxStack=args;m.maxLocals=args;
            com.legacybridge.Logger.info("[buildcraft] isolated original APIProxy."+m.name+" remote-only entity operation");
        }
    }

    public static byte[] remap(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        if ("buildcraft/factory/EntityMechanicalArm".equals(reader.getClassName())) return LegacyBuildCraftFactoryCompat.remapArmSave(bytes,reader);
        if ("buildcraft/factory/TileQuarry".equals(reader.getClassName())) return LegacyBuildCraftFactoryCompat.remapQuarrySpeed(bytes,reader);
        if ("BuildCraftBlockUtil".equals(reader.getClassName())) return LegacyBuildCraftFactoryCompat.remapBlockDrops(bytes,reader);
        if ("BuildCraftBuilders".equals(reader.getClassName())) return remapBlueprintDirectory(bytes, reader);
        if ("buildcraft/builders/BlockMarker".equals(reader.getClassName())
                || "buildcraft/builders/TileBuilder".equals(reader.getClassName())
                || "buildcraft/builders/TileFiller".equals(reader.getClassName())
                || "buildcraft/api/FillerPattern".equals(reader.getClassName())
                || "buildcraft/builders/FillerFlattener".equals(reader.getClassName())) return LegacyBuildCraftBuildersCompat.remap(bytes,reader);
        if ("buildcraft/core/EntityBlock".equals(reader.getClassName())) return remapEntityBlockPhysics(bytes, reader);
        if ("buildcraft/factory/TilePump".equals(reader.getClassName())) return LegacyBuildCraftFactoryCompat.remap(bytes,reader);
        if ("buildcraft/transport/TileWoodenPipe".equals(reader.getClassName())
                || "buildcraft/transport/TilePipe".equals(reader.getClassName())
                || "buildcraft/transport/TileIronPipe".equals(reader.getClassName())
                || "buildcraft/factory/TileAutoWorkbench".equals(reader.getClassName())
                || "buildcraft/core/StackUtil".equals(reader.getClassName())
                || "buildcraft/core/Utils".equals(reader.getClassName())
                || "buildcraft/transport/BlockPipe".equals(reader.getClassName())
                || "TileTeleportPipe".equals(reader.getClassName())) {
            byte[] transport = LegacyBuildCraftPipeCompat.remap(bytes, reader);
            return "buildcraft/transport/TilePipe".equals(reader.getClassName())
                    ? LegacyBuildCraftFactoryCompat.remapIdlePipe(transport) : transport;
        }
        if (!"buildcraft/api/APIProxy".equals(reader.getClassName())) return bytes;
        ClassNode node = new ClassNode();
        reader.accept(node, 0);
        for (MethodNode m : node.methods) {
            if (!"isClient".equals(m.name) || !WORLD_TEST.equals(m.desc)
                    || (m.access & Opcodes.ACC_STATIC) == 0 || !m.tryCatchBlocks.isEmpty()) continue;
            List<AbstractInsnNode> code = new ArrayList<AbstractInsnNode>();
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn.getOpcode() >= 0) code.add(insn);
            if (code.size() != 3 || !(code.get(0) instanceof VarInsnNode) || code.get(0).getOpcode() != Opcodes.ALOAD
                    || ((VarInsnNode) code.get(0)).var != 0 || !(code.get(1) instanceof TypeInsnNode)
                    || code.get(1).getOpcode() != Opcodes.INSTANCEOF
                    || !"net/minecraft/client/world/WorldClient".equals(((TypeInsnNode) code.get(1)).desc)
                    || code.get(2).getOpcode() != Opcodes.IRETURN) continue;
                                                                       
            m.instructions.set(code.get(1), new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/bridge/LegacyBuildCraftCompat", "worldIsRemote", WORLD_TEST, false));
            patchProxyEntityMethods(node);
            ClassWriter out = new ClassWriter(0);
            node.accept(out);
            com.legacybridge.Logger.info("[buildcraft] remapped APIProxy.isClient to BTA world's actual remote flag");
            return out.toByteArray();
        }
                                                                           
        return bytes;
    }
    private static byte[] remapEntityBlockPhysics(byte[] bytes, ClassReader reader) {
        ClassNode node = new ClassNode();
        reader.accept(node,0);
        for (MethodNode m : node.methods) {
            if (!"<init>".equals(m.name) || !"(Lnet/minecraft/core/world/World;)V".equals(m.desc)) continue;
            org.objectweb.asm.tree.FieldInsnNode target = null;
            boolean foundPhysicsContext = false;
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn instanceof org.objectweb.asm.tree.FieldInsnNode) {
                org.objectweb.asm.tree.FieldInsnNode field = (org.objectweb.asm.tree.FieldInsnNode) insn;
                if (field.getOpcode()!=Opcodes.PUTFIELD || !node.name.equals(field.owner) || !"Z".equals(field.desc)) continue;
                if ("blocksBuilding".equals(field.name)) foundPhysicsContext = true;
                if ("noClip".equals(field.name)) {
                    if (target!=null) return bytes;
                    target=field;
                }
            }
            if (target==null || !foundPhysicsContext) continue;
            m.instructions.set(target,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                    "net/minecraft/core/entity/Entity","setNoPhysics","(Z)V",false));
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            com.legacybridge.Logger.info("[buildcraft] preserve original EntityBlock no-clip with native no-physics flag");
            return writer.toByteArray();
        }
        return bytes;
    }

    private static byte[] remapBlueprintDirectory(byte[] bytes, ClassReader reader) {
        ClassNode node = new ClassNode();
        reader.accept(node, 0);
        for (MethodNode m : node.methods) {
            if (!"loadBluePrints".equals(m.name) || !"()V".equals(m.desc) || (m.access & Opcodes.ACC_STATIC)==0) continue;
            boolean foundDirectory = false;
            boolean readsList = false;
            MethodInsnNode mkdir = null;
            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn instanceof LdcInsnNode && "blueprints/".equals(((LdcInsnNode)insn).cst)) foundDirectory=true;
                if (!(insn instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) insn;
                if (!"java/io/File".equals(call.owner) || call.getOpcode()!=Opcodes.INVOKEVIRTUAL) continue;
                if ("mkdir".equals(call.name) && "()Z".equals(call.desc)) {
                    if (mkdir != null) return bytes;                                             
                    mkdir = call;
                }
                if ("list".equals(call.name) && "()[Ljava/lang/String;".equals(call.desc)) readsList = true;
            }
            if (!foundDirectory || !readsList || mkdir==null) continue;
            mkdir.name = "mkdirs";
            ClassWriter out = new ClassWriter(0);
            node.accept(out);
            com.legacybridge.Logger.info("[buildcraft] create parent directories for Builders' blueprint storage");
            return out.toByteArray();
        }
        return bytes;
    }
}
