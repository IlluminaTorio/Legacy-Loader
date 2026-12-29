package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;





public final class LegacyAetherPortalHeightCompat {
    private static final String ORIGINAL="189777345da0d78119c68019c76f7dc26009d29ab00efb45787711a8f23494f3";

    public static int top(World w) {
        if(w==null||w.getDimension()!=Dimension.OVERWORLD)return 127;


        return Math.max(0,Math.min(w.getHeightBlocks()-1,w.getWorldType().getMaxPortalY()));
    }
    public static int bottom(World w) {
        if(w==null||w.getDimension()!=Dimension.OVERWORLD)return 0;
        return Math.max(0,Math.min(top(w),w.getWorldType().getMinPortalY()));
    }





    public static int searchTop(World w,int x,int z) {
        final int topY=top(w),lowY=bottom(w);
        if(w==null||!LegacyAetherDimension.active())return topY;
        var provider=w.getChunkProvider();
        boolean threaded=provider instanceof net.minecraft.core.world.chunk.provider.ChunkProviderThreaded;
        boolean dedicated=provider.getClass().getName().equals("net.minecraft.server.world.chunk.provider.ChunkProviderServer");
        if(!threaded&&!dedicated)return topY;
        var p=new net.minecraft.core.world.pos.TilePos(x,lowY,z);
        if(!p.inBounds(w))return lowY-1;


        if(dedicated&&!provider.chunkExists(new net.minecraft.core.world.pos.ChunkPos(Math.floorDiv(x,16),Math.floorDiv(z,16))))return lowY-1;
        var c=w.getChunk(p);
        if(threaded&&!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))) {
            if(!com.legacybridge.bridge.LegacyFarChunkAccess.restoreExisting(w,p))return lowY-1;
            c=w.getChunk(p);
        }
        if(c==null||c.pos.x!=Math.floorDiv(x,16)||c.pos.z!=Math.floorDiv(z,16))return topY;
        var local=new net.minecraft.core.world.pos.ChunkTilePos(Math.floorMod(x,16),topY,Math.floorMod(z,16));
        for(int y=topY;y>=lowY;y--){
            local.y=y;
            if(LegacyAetherDimension.isPortal(c.getBlock(local)))return y;
        }
        return lowY-1;
    }
    public static int creationTop(World w) {
        int upper=top(w);


        if(w==null||w.getDimension()!=Dimension.OVERWORLD||upper==127)return upper;
        return Math.max(bottom(w),upper-3);
    }
    public static int fallbackTop(World w) {
        return Math.max(bottom(w),top(w)-9);
    }
    public static int fallbackBottom(World w) {
        return Math.min(fallbackTop(w),Math.max(70,bottom(w)));
    }
    private static InsnList bound(String method) {
        InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,1));
        p.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherPortalHeightCompat",method,"(Lfd;)I",false));
        return p;
    }
    private static AbstractInsnNode previous(AbstractInsnNode i) {
        for(i=i.getPrevious();i!=null&&i.getOpcode()<0;i=i.getPrevious()){}
        return i;
    }
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);if(!"TeleporterAether".equals(r.getClassName()))return b;
        try {
            if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            var n=new ClassNode();r.accept(n,0);
            int search=0,create=0,upper=0,lower=0,scanLow=0,descendLow=0,existingLow=0;
            for(var m:n.methods)if("(Lfd;Lsn;)Z".equals(m.desc)&&(m.name.equals("b")||m.name.equals("c"))) {
                boolean find=m.name.equals("b");int y=find?17:20;
                for(var i:m.instructions.toArray()) {
                    if(i instanceof IntInsnNode t&&t.getOpcode()==Opcodes.BIPUSH) {
                        String helper=null;
                        if(t.operand==127){helper=find?"top":"creationTop";if(find)search++;else create++;}
                        else if(!find&&t.operand==118){helper="fallbackTop";upper++;}
                        else if(!find&&t.operand==70){helper="fallbackBottom";lower++;}
                        if(helper!=null){
                            if(find&&"top".equals(helper)) {
                                InsnList fast=new InsnList();fast.add(new VarInsnNode(Opcodes.ALOAD,1));
                                fast.add(new VarInsnNode(Opcodes.ILOAD,11));fast.add(new VarInsnNode(Opcodes.ILOAD,14));
                                fast.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAetherPortalHeightCompat","searchTop","(Lfd;II)I",false));
                                m.instructions.insertBefore(i,fast);
                            }else m.instructions.insertBefore(i,bound(helper));
                            m.instructions.remove(i);
                        }
                    }else if(i instanceof JumpInsnNode j&&previous(j) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&v.var==y) {
                        if(j.getOpcode()==Opcodes.IFLT){m.instructions.insertBefore(j,bound("bottom"));m.instructions.set(j,new JumpInsnNode(Opcodes.IF_ICMPLT,j.label));scanLow++;}
                        else if(!find&&j.getOpcode()==Opcodes.IFLE){m.instructions.insertBefore(j,bound("bottom"));m.instructions.set(j,new JumpInsnNode(Opcodes.IF_ICMPLE,j.label));descendLow++;}
                    }else if(find&&i instanceof IincInsnNode dec&&dec.var==17&&dec.incr==-1&&previous(dec) instanceof JumpInsnNode exit&&exit.getOpcode()==Opcodes.IF_ICMPNE) {
                        InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ILOAD,17));p.add(bound("bottom"));p.add(new JumpInsnNode(Opcodes.IF_ICMPLE,exit.label));m.instructions.insertBefore(dec,p);existingLow++;
                    }
                }
            }
            if(search!=1||create!=2||upper!=2||lower!=2||scanLow!=3||descendLow!=2||existingLow!=1)throw new IllegalStateException("unexpected exact source bounds "+search+"/"+create+"/"+upper+"/"+lower+"/"+scanLow+"/"+descendLow+"/"+existingLow);
            var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(cw);Logger.info("[Aether] exact original portal native bounds (1.01/1.02)");return cw.toByteArray();
        }catch(Exception e){Logger.warn("[Aether] exact portal height patch rejected: "+e);return b;}
    }
}
