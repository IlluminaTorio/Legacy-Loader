package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.item.ItemStack;
import net.minecraft.src.IInventory;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2PersonalSafeCompat implements Opcodes {
    private static final String BLOCK="ic2/BlockPersonal",TILE="ic2/TileEntityPersonalChest",HELPER="com/legacybridge/LegacyIC2PersonalSafeCompat";
    private static final String B_HASH="3b330821cf9cfebc57291371d4809571cd1e59cd60ab4e3b19c03a436d201848";
    private static final String T_HASH="d4dce7a84fbf08e58af8b9efbcaf9fc223dc87b0b61550111bc4747b060264fd";
    private static final String ACTIVATE="(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;)Z";
    private static final String PLAYER="Lnet/minecraft/core/entity/player/Player;";
    private LegacyIC2PersonalSafeCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return name.equals(BLOCK)&&LegacyPortalOriginCompat.sourceClass(bytes,B_HASH)
              ||name.equals(TILE)&&LegacyPortalOriginCompat.sourceClass(bytes,T_HASH);
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(node.name.equals(BLOCK)){
            int sites=0;
            for(var m:node.methods)if(m.name.equals("blockActivated")&&m.desc.equals(ACTIVATE)){m.name="lb$originalPersonalActivated";sites++;}
            if(sites!=1)throw new IllegalStateException("IC2 Personal Safe activation shape "+sites);
            var m=new MethodNode(ACC_PUBLIC,"blockActivated",ACTIVATE,null,null);
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));
            for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(ILOAD,i));
            m.instructions.add(new VarInsnNode(ALOAD,5));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"activate","(Ljava/lang/Object;"+ACTIVATE.substring(1),false));
            m.instructions.add(new InsnNode(IRETURN));m.maxLocals=6;node.methods.add(m);
        }else if(node.name.equals(TILE)){
            int sites=0;
            for(var m:node.methods)if(m.name.equals("canAccess")&&m.desc.equals("("+PLAYER+")Z")){
                for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==PUTFIELD&&f.owner.equals(TILE)&&f.name.equals("owner")&&f.desc.equals("Ljava/lang/String;")){
                    InsnList ins=new InsnList();ins.add(new VarInsnNode(ALOAD,0));
                    ins.add(new MethodInsnNode(INVOKESTATIC,HELPER,"claimed","(Lnet/minecraft/core/block/entity/TileEntity;)V",false));m.instructions.insert(i,ins);sites++;
                }
            }
            if(sites!=1)throw new IllegalStateException("IC2 Personal Safe claim shape "+sites);
        }else throw new IllegalStateException(node.name);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact Personal Safe native owned container");return writer.toByteArray();
    }
    public static void claimed(TileEntity tile){if(tile.worldObj!=null&&!tile.worldObj.isClientSide)tile.setChanged();}
    private static boolean near(Player p,World world,TilePos pos){
        if(p==null||p.world!=world||p.removed||!p.isAlive())return false;
        double dx=p.x-(pos.x()+.5),dy=p.y-(pos.y()+.5),dz=p.z-(pos.z()+.5);
        double d=dx*dx+dy*dy+dz*dz;return Double.isFinite(d)&&d<=64;
    }
    private static boolean live(TileEntity tile,World world,TilePos pos){
        return tile!=null&&tile.worldObj==world&&!tile.isInvalid()&&world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16))
                &&world.getTileEntity(pos)==tile&&world.getBlockData(pos)==0;
    }
    private static boolean owner(TileEntity tile,Player p){
        if(p==null||p.username==null||p.username.isBlank())return false;
        try{
            String name=(String)tile.getClass().getField("owner").get(tile);
            return name!=null&&!name.equals("null")&&name.equalsIgnoreCase(p.username);
        }catch(ReflectiveOperationException e){return false;}
    }
    private static boolean sourceAccess(TileEntity tile,Player p)throws ReflectiveOperationException{
        return Boolean.TRUE.equals(tile.getClass().getMethod("canAccess",Player.class).invoke(tile,p));
    }
    private static boolean playerCanOpen(Player p)throws ReflectiveOperationException{
        for(Class<?> type=p.getClass();type!=null;type=type.getSuperclass()){
            if(type.getName().equals("net.minecraft.server.entity.player.PlayerServer"))return type.getField("playerNetServerHandler").get(p)!=null;
            if(type.getName().equals("net.minecraft.client.entity.player.PlayerLocal"))return true;
        }
        return false;
    }
    public static boolean activate(Object block,World world,int x,int y,int z,Player p){
        var pos=new TilePos(x,y,z);
        try{
            if(world.getBlockData(pos)!=0)
                return Boolean.TRUE.equals(block.getClass().getMethod("lb$originalPersonalActivated",World.class,int.class,int.class,int.class,Player.class).invoke(block,world,x,y,z,p));
            if(world.isClientSide)return true;
            var tile=world.getTileEntity(pos);
            if(!live(tile,world,pos)||!"ic2.TileEntityPersonalChest".equals(tile.getClass().getName())||
                !(tile instanceof IInventory inv)||inv.getSizeInventory()!=54||!near(p,world,pos)||!playerCanOpen(p))return false;
            if(!sourceAccess(tile,p)||!owner(tile,p))return false;
            p.displayContainerScreen(new SafeInventory(inv,tile,world,pos,p));
            return true;
        }catch(ReflectiveOperationException|LinkageError failure){
            Logger.warn("[IC2] exact Personal Safe menu: "+failure);return false;
        }
    }



    private static final class SafeInventory implements Container{
        private final IInventory source;private final TileEntity tile;private final World world;private final TilePos pos;private final Player bound;
        SafeInventory(IInventory source,TileEntity tile,World world,TilePos pos,Player bound){
            this.source=source;this.tile=tile;this.world=world;this.pos=pos;this.bound=bound;
        }
        private boolean valid(int i){return i>=0&&i<54&&stillValid(bound);}
        private boolean mirror(int i){
            var s=source.getStackInSlot(i);if(s==null||s.backing==null)return false;
            if(s.backing.stackSize<=0){source.setInventorySlotContents(i,null);return true;}
            int count=s.backing.stackSize,damage=s.backing.getMetadata();
            if(s.stackSize==count&&s.itemDamage==damage)return false;
            s.stackSize=count;s.itemDamage=damage;return true;
        }
        public int getContainerSize(){return 54;}
        public boolean locked(int i){return !valid(i);}
        public ItemStack getItem(int i){
            if(!valid(i))return null;if(mirror(i))source.onInventoryChanged();
            var s=source.getStackInSlot(i);if(s==null)return null;
            if(s.backing==null)s.backing=s.toCore();return s.backing;
        }
        public ItemStack removeItem(int i,int amount){
            if(!valid(i)||amount<=0)return null;mirror(i);
            var old=source.decrStackSize(i,amount);var remain=source.getStackInSlot(i);
            if(remain!=null)remain.syncToBacking();source.onInventoryChanged();return old==null?null:old.toCore();
        }
        public void setItem(int i,ItemStack s){
            if(!valid(i))return;var view=s==null?null:net.minecraft.src.ItemStack.of(s);
            source.setInventorySlotContents(i,view);if(view!=null)view.syncToBacking();source.onInventoryChanged();
        }
        public String getNameTranslationKey(){return source.getInvName();}
        public int getMaxStackSize(){return source.getInventoryStackLimit();}
        public void setChanged(){if(!stillValid(bound))return;for(int i=0;i<54;i++)mirror(i);source.onInventoryChanged();}
        public boolean stillValid(Player p){return live(tile,world,pos)&&near(p,world,pos)&&owner(tile,p);}
        public void sort(){}
    }
}
