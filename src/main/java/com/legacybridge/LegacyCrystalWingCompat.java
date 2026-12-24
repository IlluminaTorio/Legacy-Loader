package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;

                                                              
public final class LegacyCrystalWingCompat {
    private static final String ORIGINAL="ad1db7026bb5034c41d8320b158713dc7c95be2c5d585ed756770c4c1cfa0594";
    private static final String OWNER="com/legacybridge/LegacyCrystalWingCompat";
    private static final String PLAYER="Lnet/minecraft/core/entity/player/Player;", WORLD="Lnet/minecraft/core/world/World;";
    private LegacyCrystalWingCompat(){}
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);if(!r.getClassName().equals("ItemWingCrystal"))return bytes;
        try{if(!ORIGINAL.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;}catch(java.security.NoSuchAlgorithmException e){return bytes;}
        ClassNode n=new ClassNode();r.accept(n,0);MethodNode use=null,tick=null;FieldInsnNode dimension=null;java.util.List<MethodInsnNode> messages=new java.util.ArrayList<>();IincInsnNode east=null;VarInsnNode yStore=null,yStart=null;int clientLookup=0;
        for(MethodNode m:n.methods){
            if(m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lgs;)Liz;")){use=m;for(AbstractInsnNode i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("gs")&&f.name.equals("m")&&f.desc.equals("I"))dimension=f;
                else if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("gs")&&c.name.equals("b")&&c.desc.equals("(Ljava/lang/String;)V"))messages.add(c);
                else if(i instanceof IincInsnNode inc&&inc.var==5&&inc.incr==1)east=inc;
                else if(i instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ISTORE&&v.var==6&&prev(v)!=null){if(prev(v).getOpcode()==Opcodes.D2I)yStore=v;else if(prev(v) instanceof FieldInsnNode f&&f.owner.equals("br")&&f.name.equals("b")&&f.desc.equals("I"))yStart=v;}
            }}else if(m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lsn;IZ)V")){tick=m;for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("ModLoader")&&c.name.equals("getMinecraftInstance"))clientLookup++;}
        }
        if(use==null||tick==null||dimension==null||messages.size()!=2||east==null||yStore==null||yStart==null||clientLookup!=1)return bytes;
        use.instructions.set(dimension,call("legacyDimension","("+PLAYER+")I"));
        for(MethodInsnNode c:messages)use.instructions.set(c,call("message","("+PLAYER+"Ljava/lang/String;)V"));
                                                                                                     
        InsnList e=new InsnList();LabelNode keepEast=new LabelNode();e.add(new VarInsnNode(Opcodes.ALOAD,3));e.add(new VarInsnNode(Opcodes.ILOAD,5));e.add(call("withinLavaSearch","("+PLAYER+"I)Z"));e.add(new JumpInsnNode(Opcodes.IFNE,keepEast));abort(e,"No still lava nearby.");e.add(keepEast);e.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));use.instructions.insert(east,e);
                                                                                                        
        InsnList y=new InsnList();LabelNode keepY=new LabelNode();y.add(new VarInsnNode(Opcodes.ALOAD,2));y.add(new VarInsnNode(Opcodes.ILOAD,6));y.add(call("validSpawnY","("+WORLD+"I)Z"));y.add(new JumpInsnNode(Opcodes.IFNE,keepY));abort(y,"No room to teleport home.");y.add(keepY);y.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));AbstractInsnNode loop=yStart.getNext();while(loop!=null&&loop.getOpcode()<0)loop=loop.getNext();if(loop==null)return bytes;use.instructions.insertBefore(loop,y);
                                                                                                           
        InsnList t=new InsnList();LabelNode client=new LabelNode();t.add(new VarInsnNode(Opcodes.ALOAD,2));t.add(call("clientReady","("+WORLD+")Z"));t.add(new JumpInsnNode(Opcodes.IFNE,client));t.add(new InsnNode(Opcodes.RETURN));t.add(client);t.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));tick.instructions.insert(t);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);Logger.info("[crystalwing] exact item: chat, BTA Nether, bounded searches and client-only note tick");return writer.toByteArray();
    }
    private static MethodInsnNode call(String name,String desc){return new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,name,desc,false);}
    private static AbstractInsnNode prev(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static void abort(InsnList i,String msg){i.add(new VarInsnNode(Opcodes.ALOAD,3));i.add(new LdcInsnNode(msg));i.add(call("message","("+PLAYER+"Ljava/lang/String;)V"));i.add(new VarInsnNode(Opcodes.ALOAD,1));i.add(new InsnNode(Opcodes.ARETURN));}
    public static void message(Player p,String s){p.sendMessage(s);}
    public static int legacyDimension(Player p){return p.dimension==Dimension.NETHER.id?-1:p.dimension;}
    public static boolean withinLavaSearch(Player p,int x){return (long)x-(int)p.x<256L;}
    public static boolean validSpawnY(World w,int y){return y>=0&&y<(w.getHeightBlocks()-1);}
    public static boolean clientReady(World w){return w.isClientSide&&com.legacybridge.bridge.LegacyEngineBridge.getClientPlayer(net.minecraft.src.ModLoader.getMinecraftInstance())!=null;}
}
