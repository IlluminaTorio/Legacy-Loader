package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.enums.EnumDropCause;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2MiningCompat implements Opcodes {
    private static final String TOOL="ic2/ItemToolMiningLaser",ENTITY="ic2/EntityMiningLaser",RUBBER_WOOD="ic2/BlockRubWood";
    private static final String T_HASH="0fd4c28cfa0be7c512edf6e45feade1a69ba6e1e0a640f497ae45319af417f10";
    private static final String R_HASH="fda256b0fa95c269fa886596070d7b207cb844e6ad6b87776eb741dc1846b4bf";
    private static final String E_HASH="ffe25dbc7cf9e477d560b51012b9d7d6753fc67dcf2639b2f135265a8f2947c1";
    private static final String HELPER="com/legacybridge/LegacyIC2MiningCompat",WORLD="Lnet/minecraft/core/world/World;";
    private LegacyIC2MiningCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(TOOL)&&LegacyPortalOriginCompat.sourceClass(bytes,T_HASH)||
               name.equals(ENTITY)&&LegacyPortalOriginCompat.sourceClass(bytes,E_HASH)||
               name.equals(RUBBER_WOOD)&&LegacyPortalOriginCompat.sourceClass(bytes,R_HASH);
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,ClassReader.EXPAND_FRAMES);
        int changes=0;
        if(node.name.equals(TOOL)){
            for(var m:node.methods)if(m.name.equals("onItemRightClick")){
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("org/lwjgl/input/Keyboard")&&x.name.equals("isKeyDown")&&x.desc.equals("(I)Z")){
                    m.instructions.insertBefore(x,new VarInsnNode(ALOAD,2));
                    m.instructions.set(x,new MethodInsnNode(INVOKESTATIC,HELPER,"keyDown","(I"+WORLD+")Z",false));changes++;
                }
            }
        }else if(node.name.equals(ENTITY)){
            for(var m:node.methods)if(m.name.equals("tick")){
                int snapshot=0,reads=0,frames=0;
                for(var i:m.instructions.toArray()){
                    if(i instanceof MethodInsnNode x&&x.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&x.name.equals("getBlockId")&&x.desc.equals("("+WORLD+"III)I")&&x.getNext() instanceof VarInsnNode st&&st.getOpcode()==ISTORE&&st.var==11){
                        m.instructions.set(x,new MethodInsnNode(INVOKESTATIC,HELPER,"physicalBlock","("+WORLD+"III)Lnet/minecraft/src/Block;",false));
                        m.instructions.set(st,new VarInsnNode(ASTORE,11));snapshot++;
                    }else if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/src/Block")&&f.name.equals("blocksList")&&f.getNext() instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&v.var==11&&v.getNext().getOpcode()==AALOAD){
                        var arrayRead=v.getNext();m.instructions.set(f,new VarInsnNode(ALOAD,11));m.instructions.remove(v);m.instructions.remove(arrayRead);reads++;
                    }else if(i instanceof FrameNode frame&&frame.local!=null){
                        int slot=0;for(int j=0;j<frame.local.size();j++){
                            var val=frame.local.get(j);if(slot==11&&INTEGER.equals(val)){frame.local.set(j,"net/minecraft/src/Block");frames++;break;}
                            slot+=LONG.equals(val)||DOUBLE.equals(val)?2:1;
                        }
                    }else if(i instanceof MethodInsnNode x&&x.owner.equals("net/minecraft/src/Block")&&x.name.equals("dropBlockAsItemWithChance")&&x.desc.equals("("+WORLD+"IIIIF)V")){
                        m.instructions.set(x,new MethodInsnNode(INVOKESTATIC,HELPER,"drop","(Lnet/minecraft/src/Block;"+WORLD+"IIIIF)V",false));changes++;
                    }
                }
                for(var local:m.localVariables)if(local.index==11&&local.desc.equals("I")){local.name="physicalBlock";local.desc="Lnet/minecraft/src/Block;";}
                if(snapshot!=1||reads!=7||frames==0)throw new IllegalStateException("IC2 physical block source shape "+snapshot+"/"+reads+"/"+frames);
            }
        }else if(node.name.equals(RUBBER_WOOD)){




            for(var m:node.methods)if(m.name.equals("dropBlockAsItemWithChance")&&m.desc.equals("("+WORLD+"IIIIF)V")){
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==INVOKESPECIAL&&x.owner.equals("net/minecraft/src/ItemStack")&&x.name.equals("<init>")&&x.desc.equals("(III)V")&&x.getPrevious().getOpcode()==ICONST_0&&x.getPrevious().getPrevious().getOpcode()==ICONST_1&&x.getPrevious().getPrevious().getPrevious() instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&v.var==9){
                    m.instructions.set(v,new VarInsnNode(ALOAD,0));x.desc="(Lnet/minecraft/src/Block;II)V";changes++;
                }
            }
        }else throw new IllegalStateException(node.name);
        if(changes!=1)throw new IllegalStateException("IC2 mining tool source shape "+node.name+" "+changes);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact game mining keyboard/stock drop path");return writer.toByteArray();
    }
    public static boolean keyDown(int key,World world){
        if(world==null)return false;



        boolean client=false;
        for(Class<?> type=world.getClass();type!=null;type=type.getSuperclass())
            if(type.getName().equals("net.minecraft.client.world.WorldClient")){client=true;break;}
        if(!client)return false;
        try{
            Class<?> keyboard=Class.forName("org.lwjgl.input.Keyboard",false,LegacyIC2MiningCompat.class.getClassLoader());
            return Boolean.TRUE.equals(keyboard.getMethod("isKeyDown",int.class).invoke(null,key));
        }catch(ReflectiveOperationException|LinkageError failure){return false;}
    }


    public static net.minecraft.src.Block physicalBlock(World world,int x,int y,int z){
        int oldId=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(world,x,y,z);
        var actual=world.getBlockType(new TilePos(x,y,z));
        var exact=net.minecraft.src.Block.shimOf(actual);
        if(exact!=null&&!exact.vanillaStatic&&exact.handle()==actual)return exact;
        return net.minecraft.src.Block.blocksList[oldId];
    }
    private static boolean audited(int id){
        return switch(id){case 1,2,3,4,5,7,12,13,14,15,16,21,22,24,45,48,56,73,74,78,80,82->true;default->false;};
    }
    private static ItemStack stockStack(int id,int damage){
        if(id<=0)return null;
        if(id<256&&VanillaBlocks.byLegacyId(id) instanceof Block<?> b&&b.asItem()!=null)
            return new ItemStack(b,1,damage);
        if(VanillaItems.byLegacyId(id) instanceof Item item)return new ItemStack(item,1,damage);
        return LegacyCompat.btaStackOf(new net.minecraft.src.ItemStack(id,1,damage));
    }
    public static void drop(net.minecraft.src.Block shim,World world,int x,int y,int z,int meta,float chance){
        if(shim==null||world==null||world.isClientSide)return;


        if(!shim.vanillaStatic){


            var record=LegacyContentRegistry.blockOf(shim);
            LegacyModContainer owner=null;
            if(record!=null&&record.registered&&record.btaBlock==shim.handle())
                for(var mod:LegacyBridge.get().getModManager().getLoaded())if(record.modId.equals(mod.id)){owner=mod;break;}
            if(owner!=null)BridgeRuntime.pushOwner(owner);
            try{shim.dropBlockAsItemWithChance(world,x,y,z,meta,chance);}finally{if(owner!=null)BridgeRuntime.popOwner();}
            return;
        }
        var p=new TilePos(x,y,z);var actual=world.getBlockType(p);
        if(actual==null||actual==net.minecraft.core.block.Blocks.AIR)return;
        if(audited(shim.legacyId)&&actual==VanillaBlocks.byLegacyId(shim.legacyId)){


            int count=shim.quantityDropped(world.rand);
            for(int i=0;i<count;i++){
                if(!(world.rand.nextFloat()<=chance))continue;
                int id=shim.idDropped(meta,world.rand);
                var stack=stockStack(id,shim.damageDropped(meta));
                if(stack!=null)LegacyDirectDropCompat.spawn(world,x,y,z,stack);
            }
            return;
        }



        var drops=actual.getBreakResult(world,EnumDropCause.EXPLOSION,p,world.getBlockData(p),null);
        if(drops==null)return;
        for(var stack:drops)if(stack!=null)for(int i=0;i<stack.stackSize;i++){
            if(!(world.rand.nextFloat()<=chance))continue;
            var unit=stack.copy();unit.stackSize=1;LegacyDirectDropCompat.spawn(world,x,y,z,unit);
        }
    }
}
