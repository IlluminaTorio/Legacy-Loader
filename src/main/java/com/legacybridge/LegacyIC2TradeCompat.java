package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2TradeCompat implements Opcodes {
    private static final String TILE="ic2/TileEntityTradeOMat",HELPER="com/legacybridge/LegacyIC2TradeCompat";
    private static final String SHA="0edcb6afe8008bcca9f6377fffcda8433e5985427d517e9002b5170039cd77d1";
    private static final String NATIVE_TILE="Lnet/minecraft/core/block/entity/TileEntity;",INV="Lnet/minecraft/src/IInventory;",STACK="Lnet/minecraft/src/ItemStack;";
    private static final int[][] DIRECTIONS={{0,1,0},{0,-1,0},{1,0,0},{-1,0,0},{0,0,1},{0,0,-1}};
    private LegacyIC2TradeCompat(){}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(TILE)&&LegacyPortalOriginCompat.sourceClass(bytes,SHA);}
    private static MethodInsnNode call(String name,String desc){return new MethodInsnNode(INVOKESTATIC,HELPER,name,desc,false);}
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean field(AbstractInsnNode i,int op,String name,String desc){return i instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(TILE)&&f.name.equals(name)&&f.desc.equals(desc);}
    private static boolean load(AbstractInsnNode i,int op,int var){return i instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==var;}
    private static void body(MethodNode m,String helper,String desc,int opcode,int args){
        m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
        m.instructions.add(new VarInsnNode(ALOAD,0));
        for(int i=1;i<=args;i++)m.instructions.add(new VarInsnNode(ILOAD,i));
        m.instructions.add(call(helper,desc));m.instructions.add(new InsnNode(opcode));m.maxLocals=args+1;
    }
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int sites=0;
        for(var m:node.methods){
            if(m.name.equals("lookForChest")&&m.desc.equals("()"+INV)){body(m,"lookForChest","("+NATIVE_TILE+")"+INV,ARETURN,0);sites++;}
            else if(m.name.equals("isAccessibleChest")&&m.desc.equals("(III)Z")){body(m,"isAccessibleChest","("+NATIVE_TILE+"III)Z",IRETURN,3);sites++;}
            else if(m.name.equals("itemStackMatchs")&&m.desc.equals("("+STACK+STACK+")Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ALOAD,2));
                m.instructions.add(call("match","("+STACK+STACK+")Z"));m.instructions.add(new InsnNode(IRETURN));m.maxLocals=3;sites++;
            }else if(m.name.equals("itemStackToString")&&m.desc.equals("("+STACK+")Ljava/lang/String;")){
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(call("label","("+STACK+")Ljava/lang/String;"));m.instructions.add(new InsnNode(ARETURN));m.maxLocals=2;sites++;
            }else if(m.name.equals("attemptTrade")&&m.desc.equals("()Z")){
                m.name="lb$originalTrade";
                int stock=0,output=0;
                for(var i:m.instructions.toArray()){
                    if(field(i,GETFIELD,"chest",INV)&&load(next(i),ILOAD,2)&&load(prior(i),ALOAD,0)){

                        InsnList ins=new InsnList();ins.add(new VarInsnNode(ALOAD,0));ins.add(new FieldInsnNode(GETFIELD,TILE,"chest",INV));
                        ins.add(new VarInsnNode(ILOAD,1));ins.add(new MethodInsnNode(INVOKEINTERFACE,"net/minecraft/src/IInventory","getStackInSlot","(I)"+STACK,true));
                        ins.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/src/ItemStack","copy","()"+STACK,false));ins.add(new VarInsnNode(ASTORE,3));
                        m.instructions.insertBefore(prior(i),ins);stock++;
                    }else if(i instanceof MethodInsnNode x&&x.owner.equals("net/minecraft/src/ItemStack")&&x.name.equals("copy")&&x.desc.equals("()"+STACK)){
                        var a=prior(i);var index=prior(a);var inventory=prior(index);var self=prior(inventory);
                        if(a!=null&&a.getOpcode()==AALOAD&&index!=null&&index.getOpcode()==ICONST_1&&field(inventory,GETFIELD,"inventory","["+STACK)&&load(self,ALOAD,0)){
                            m.instructions.remove(self);m.instructions.remove(inventory);m.instructions.remove(index);m.instructions.remove(a);
                            m.instructions.set(i,new VarInsnNode(ALOAD,3));output++;
                        }
                    }
                }
                if(stock!=1||output!=1)throw new IllegalStateException("IC2 Trade-O-Mat actual stock shape "+stock+"/"+output);
                m.maxLocals=4;sites++;
            }else if(m.name.equals("canAccess")&&m.desc.equals("(Lnet/minecraft/core/entity/player/Player;)Z")){
                int changed=0;
                for(var i:m.instructions.toArray())if(field(i,PUTFIELD,"owner","Ljava/lang/String;")){
                    InsnList ins=new InsnList();ins.add(new VarInsnNode(ALOAD,0));ins.add(call("claimed","("+NATIVE_TILE+")V"));m.instructions.insert(i,ins);changed++;
                }
                if(changed!=1)throw new IllegalStateException("IC2 Trade-O-Mat owner claim shape "+changed);sites++;
            }
        }
        if(sites!=6)throw new IllegalStateException("IC2 Trade-O-Mat mapped source shape "+sites);
        var wrapper=new MethodNode(ACC_PUBLIC,"attemptTrade","()Z",null,null);
        wrapper.instructions.add(new VarInsnNode(ALOAD,0));wrapper.instructions.add(call("attempt","("+NATIVE_TILE+")Z"));
        wrapper.instructions.add(new InsnNode(IRETURN));wrapper.maxLocals=1;node.methods.add(wrapper);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact native trade stock/identity");return writer.toByteArray();
    }
    private static String owner(TileEntity tile){
        try{return (String)tile.getClass().getField("owner").get(tile);}
        catch(ReflectiveOperationException e){return null;}
    }
    public static void claimed(TileEntity tile){if(tile.worldObj!=null&&!tile.worldObj.isClientSide)tile.setChanged();}
    private static boolean live(TileEntity tile,World world,TilePos pos){
        return tile!=null&&tile.worldObj==world&&!tile.isInvalid()&&world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16))&&world.getTileEntity(pos)==tile;
    }
    private static boolean allowed(TileEntity source,TileEntity stock){
        if(source==null||stock==null||source.worldObj==null||source.tilePos==null||stock.tilePos==null)return false;
        var a=source.tilePos;var b=stock.tilePos;var w=source.worldObj;
        if(!live(source,w,new TilePos(a.x(),a.y(),a.z()))||!live(stock,w,new TilePos(b.x(),b.y(),b.z()))||
            Math.abs(a.x()-b.x())+Math.abs(a.y()-b.y())+Math.abs(a.z()-b.z())!=1)return false;
        if(stock instanceof TileEntityChest)return true;
        if(!(stock instanceof IInventory)||!stock.getClass().getName().equals("ic2.TileEntityPersonalChest"))return false;
        String s=owner(source),t=owner(stock);return s!=null&&s.equals(t);
    }
    private static TileEntity stockAt(TileEntity source,int x,int y,int z){
        if(source==null||source.worldObj==null)return null;
        var w=source.worldObj;
        if(!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))return null;
        return w.getTileEntity(new TilePos(x,y,z));
    }
    public static boolean isAccessibleChest(TileEntity source,int x,int y,int z){return allowed(source,stockAt(source,x,y,z));}
    public static IInventory lookForChest(TileEntity source){
        if(source==null||source.tilePos==null)return null;
        var p=source.tilePos;
        for(var d:DIRECTIONS){
            var stock=stockAt(source,p.x()+d[0],p.y()+d[1],p.z()+d[2]);
            if(allowed(source,stock))return stock instanceof TileEntityChest nativeChest?new NativeChest(nativeChest):(IInventory)stock;
        }
        return null;
    }



    public static boolean match(ItemStack a,ItemStack b){
        if(a==null||b==null||a.itemID!=b.itemID||a.getItemDamage()!=b.getItemDamage()||
            ItemStack.legacyStackCount(a)!=ItemStack.legacyStackCount(b))return false;
        var ac=a.toCore();var bc=b.toCore();
        return ac!=null&&bc!=null&&ac.getItem()==bc.getItem()&&ac.getMetadata()==bc.getMetadata()&&ac.stackSize==bc.stackSize;
    }


    public static String label(ItemStack stack){
        if(stack==null)return "";int count=ItemStack.legacyStackCount(stack);var actual=stack.toCore();
        if(actual==null)return count+" #"+stack.itemID;
        String name=actual.getItem().getTranslatedName(actual);
        if(name==null||name.isBlank())name=actual.getItem().namespaceID.toString();
        return count+" "+name;
    }
    private static TileEntity actual(IInventory source){
        return source instanceof NativeChest n?n.tile:source instanceof TileEntity t?t:null;
    }
    public static boolean attempt(TileEntity tile){
        if(tile==null||tile.worldObj==null||tile.worldObj.isClientSide)return false;
        try{
            var f=tile.getClass().getField("chest");var chest=(IInventory)f.get(tile);
            if(!allowed(tile,actual(chest))){f.set(tile,null);return false;}
            if(!(tile instanceof IInventory inv)||inv.getStackInSlot(3)!=null||!match(inv.getStackInSlot(0),inv.getStackInSlot(2))||
                inv.getStackInSlot(1)==null)return false;
            boolean ok=Boolean.TRUE.equals(tile.getClass().getMethod("lb$originalTrade").invoke(tile));
            if(ok)chest.onInventoryChanged();
            return ok;
        }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[IC2] exact Trade-O-Mat original transaction: "+failure);return false;}
    }
    private static final class NativeChest implements IInventory{
        final TileEntityChest tile;NativeChest(TileEntityChest tile){this.tile=tile;}
        public int getSizeInventory(){return tile.getContainerSize();}
        public ItemStack getStackInSlot(int i){return ItemStack.of(tile.getItem(i));}
        public ItemStack decrStackSize(int i,int amount){return ItemStack.of(tile.removeItem(i,amount));}
        public void setInventorySlotContents(int i,ItemStack s){tile.setItem(i,s==null?null:s.toCore());}
        public String getInvName(){return tile.getNameTranslationKey();}
        public int getInventoryStackLimit(){return tile.getMaxStackSize();}
        public void onInventoryChanged(){tile.setChanged();}
        public boolean canInteractWith(Player player){return tile.stillValid(player);}
        public boolean isUseableByPlayer(Player player){return canInteractWith(player);}
    }
}
