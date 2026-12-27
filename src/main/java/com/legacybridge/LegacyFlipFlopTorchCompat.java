package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyFlipFlopTorchCompat {
    private static final String BLOCK="bcb7af9f806117060afb3a0ccaef88b99afaf09d60218a107fed153cca51fd35";
    private static final String MOD="a8a24b00b65ae2983155bed2890a751124606478ed02a158412acece4c06e28a";
    private LegacyFlipFlopTorchCompat(){}



    public static void checkSupport(net.minecraft.src.Block block,net.minecraft.core.world.World world,int x,int y,int z,int neighbor){
        var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
        if(world==null||world.getBlockType(pos)!=block.handle())return;
        int meta=com.legacybridge.bridge.LegacyEngineBridge.getBlockMetadata(world,x,y,z);
        boolean west=solid(world,x-1,y,z),east=solid(world,x+1,y,z),north=solid(world,x,y,z-1),south=solid(world,x,y,z+1);
        boolean below=solid(world,x,y-1,z)||com.legacybridge.bridge.LegacyEngineBridge.getBlockId(world,x,y-1,z)==85;
        boolean any=west||east||north||south||below;
        boolean supported=switch(meta){case 1->west;case 2->east;case 3->north;case 4->south;case 5->below;default->any;};
        if(!any||!supported){
            if(!world.isClientSide)block.dropBlockAsItem(world,x,y,z,meta);
            com.legacybridge.bridge.LegacyEngineBridge.setBlockWithNotify(world,x,y,z,0);
        }
    }
    private static boolean solid(net.minecraft.core.world.World w,int x,int y,int z){
        return com.legacybridge.bridge.LegacyEngineBridge.isBlockNormalCube(w,x,y,z);
    }
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);
        if("BlockFFTorch".equals(r.getClassName())&&LegacyPortalOriginCompat.sourceClass(bytes,BLOCK)){
            ClassNode c=new ClassNode();r.accept(c,0);
            for(var m:c.methods)if(m.name.equals("b_")&&m.desc.equals("(I)I"))throw new IllegalStateException("Unexpected original FFTorch damage method");
            var m=new MethodNode(Opcodes.ACC_PUBLIC,"b_","(I)I",null,null);
            m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=1;m.maxLocals=2;c.methods.add(m);
            int support=0;
            for(var method:c.methods)if(method.name.equals("b")&&method.desc.equals("(Lfd;IIII)V"))
                for(var ins:method.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals("vm")&&call.name.equals("b")&&call.desc.equals("(Lfd;IIII)V")){
                    method.instructions.set(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFlipFlopTorchCompat","checkSupport","(Lnet/minecraft/src/Block;Lnet/minecraft/core/world/World;IIII)V",false));support++;
                }
            if(support!=1)throw new IllegalStateException("Exact FFTorch superclass support mismatch: "+support);
            ClassWriter out=new ClassWriter(0);c.accept(out);return out.toByteArray();
        }
        if(!"mod_FFTorch".equals(r.getClassName())||!LegacyPortalOriginCompat.sourceClass(bytes,MOD))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int edits=0;
        for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("ModLoader")&&call.name.equals("AddName")&&call.desc.equals("(Ljava/lang/Object;Ljava/lang/String;)V")){
            var name=previous(i);var block=previous(name);
            if(!(name instanceof LdcInsnNode l)||!"Flip Flop Torch".equals(l.cst)||!(block instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("mod_FFTorch")||!f.name.equals("fft_i_nr")||!f.desc.equals("Luu;"))continue;
            var extra=new InsnList();for(String state:new String[]{"fft_a_nr","fft_i_yr","fft_a_yr"}){
                extra.add(new FieldInsnNode(Opcodes.GETSTATIC,"mod_FFTorch",state,"Luu;"));
                extra.add(new LdcInsnNode(l.cst));
                extra.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","AddName","(Ljava/lang/Object;Ljava/lang/String;)V",false));}
            m.instructions.insert(i,extra);edits++;
        }
        if(edits!=1)throw new IllegalStateException("Exact FFTorch common name registration mismatch: "+edits);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
    private static AbstractInsnNode previous(AbstractInsnNode n){if(n==null)return null;do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
}
