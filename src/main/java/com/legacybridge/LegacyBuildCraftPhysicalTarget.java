package com.legacybridge;

import com.legacybridge.bridge.LegacyBuildCraftPipeCompat;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyBuildCraftPhysicalTarget {
    private LegacyBuildCraftPhysicalTarget(){}
    private static final String UTILS="307eefd1baf635a0a8a19778acae96b126cd567b5344adbb265245dba45fb202";
    private static final String WOOD="296cf4a7fe8afbcecc4846b787c09b38c7ff2cddc63751d8ef01dd2544c7fdcf";
    private static final String SELF="com/legacybridge/LegacyBuildCraftPhysicalTarget";
    private static final String ACCESS="(Lnet/minecraft/src/IBlockAccess;III)Lnet/minecraft/src/Block;";
    private static final String WORLD="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/Block;";

    private static Block physical(net.minecraft.core.block.Block<?> actual){
        if(actual==null||actual==Blocks.AIR)return null;
        if(actual.getLogic() instanceof BlockLogicChest)return Block.chest;
        Block shim=Block.shimOf(actual);


        return shim!=null&&(shim.vanillaStatic||shim.handle()==actual)?shim:null;
    }
    public static Block physicalWorld(World world,int x,int y,int z){
        return world==null?null:physical(world.getBlockType(new TilePos(x,y,z)));
    }
    public static Block physicalAccess(IBlockAccess access,int x,int y,int z){
        if(access instanceof World w)return physicalWorld(w,x,y,z);
        if(access instanceof LegacyBuildCraftPipeCompat.RenderAccess view)return physical(view.buildCraftBlock(x,y,z));

        if(access==null)return null;
        int id=access.getBlockId(x,y,z);
        return id>=0&&id<Block.blocksList.length?Block.blocksList[id]:null;
    }
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean array(AbstractInsnNode i){return i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")&&f.desc.equals("[Luu;");}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean local(AbstractInsnNode i,int op,int slot){return i instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==slot;}
    private static boolean worldArray(MethodNode m,AbstractInsnNode array,String owner,String method,String desc){
        AbstractInsnNode cursor=next(array);
        for(int steps=0;cursor!=null&&steps<15;steps++,cursor=next(cursor))if(call(cursor,owner,"a","(III)I")){
            var load=next(cursor);if(load==null||load.getOpcode()!=Opcodes.AALOAD)return false;
            m.instructions.remove(array);m.instructions.set(cursor,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,method,desc,false));m.instructions.remove(load);return true;
        }return false;
    }
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);boolean utils=r.getClassName().equals("buildcraft/core/Utils");
        String hash=utils?UTILS:r.getClassName().equals("buildcraft/transport/TileWoodenPipe")?WOOD:null;
        if(hash==null||!LegacyPortalOriginCompat.sourceClass(bytes,hash))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int connections=0,work=0,source=0,pipeWorld=0;
        for(var m:c.methods){
            if(utils&&m.name.equals("checkPipesConnections")&&m.desc.equals("(Lxp;IIIIII)Z"))for(var i:m.instructions.toArray())if(array(i)&&worldArray(m,i,"xp","physicalAccess",ACCESS))connections++;



            if(utils&&m.name.equals("addToRandomPipeEntry")&&m.desc.equals("(Low;Lbuildcraft/api/Orientations;Liz;)Z"))
                for(var i:m.instructions.toArray())if(call(i,"buildcraft/api/APIProxy","getWorld","()Lfd;")&&i.getOpcode()==Opcodes.INVOKESTATIC){
                    m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ALOAD,0));
                    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyBuildCraftPipeCompat","sourceWorld","(Lnet/minecraft/src/TileEntity;)Lnet/minecraft/core/world/World;",false));pipeWorld++;
                }
            if(!utils&&m.name.equals("doWork")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(array(i)){
                var id=next(i);var load=next(id);var use=next(load);
                if(!local(id,Opcodes.ILOAD,4)||load==null||load.getOpcode()!=Opcodes.AALOAD||!call(use,"buildcraft/transport/BlockWoodenPipe","isExcludedFromExtraction","(Luu;)Z"))continue;
                InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,1));
                for(String f:new String[]{"x","y","z"}){ins.add(new VarInsnNode(Opcodes.ALOAD,3));ins.add(new FieldInsnNode(Opcodes.GETFIELD,"buildcraft/api/Position",f,"D"));ins.add(new InsnNode(Opcodes.D2I));}
                ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"physicalWorld",WORLD,false));
                m.instructions.insertBefore(i,ins);m.instructions.remove(i);m.instructions.remove(id);m.instructions.remove(load);work++;
            }
            if(!utils&&m.name.equals("switchSource")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(array(i)&&worldArray(m,i,"fd","physicalWorld",WORLD))source++;
        }
        if(utils?connections!=2||pipeWorld!=1:work!=1||source!=1)throw new IllegalStateException("Exact BuildCraft physical endpoint pattern mismatch "+r.getClassName()+": "+connections+"/"+work+"/"+source+"/"+pipeWorld);
        if(!utils)LegacyBuildCraftWoodenExtraction.patchVerified(c);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[BuildCraft] "+r.getClassName()+" exact physical pipe endpoint predicates");return writer.toByteArray();
    }
}
