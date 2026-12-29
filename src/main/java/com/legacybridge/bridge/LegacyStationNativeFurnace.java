package com.legacybridge.bridge;

import java.util.Objects;
import com.legacybridge.LegacyClassLoader;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.crafting.LookupFuelFurnace;
import net.minecraft.core.item.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IInventory;
import net.minecraft.src.TileEntity;
import net.minecraft.core.data.registry.Registries;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationNativeFurnace {
    private static final String SELF="com/legacybridge/bridge/LegacyStationNativeFurnace";
    private static final String DIRECTION="Lnet/modificationstation/stationapi/api/util/math/Direction;";
    private static final String INV="Lnet/minecraft/src/IInventory;", STACK="Lnet/minecraft/src/ItemStack;", ITEM="Lnet/minecraft/src/Item;";
    private static final String OBJ="Ljava/lang/Object;";
    private static final String STATION_DIRECTION="net.modificationstation.stationapi.api.util.math.Direction";
    private LegacyStationNativeFurnace(){}
    static TileEntity view(World world,TilePos pos,net.minecraft.core.block.entity.TileEntity raw){
        if(raw==null||raw.getClass()!=TileEntityFurnace.class||world==null||LegacyWorldBridge.isRemote(world)
            ||raw.worldObj!=world||!pos.equals(raw.tilePos))return null;
        var block=world.getBlockType(pos);
        if(block!=Blocks.FURNACE_STONE_IDLE&&block!=Blocks.FURNACE_STONE_ACTIVE)return null;
        return new FurnaceView((TileEntityFurnace)raw);
    }
    private static final class FurnaceView extends TileEntity implements IInventory {
        final TileEntityFurnace furnace;
        FurnaceView(TileEntityFurnace furnace){this.furnace=furnace;worldObj=furnace.worldObj;tilePos=furnace.tilePos;xCoord=tilePos.x();yCoord=tilePos.y();zCoord=tilePos.z();}
        boolean live(){
            if(worldObj==null||LegacyWorldBridge.isRemote(worldObj)||!worldObj.isBlockLoaded(tilePos)||worldObj.getTileEntity(tilePos)!=furnace||furnace.worldObj!=worldObj||!tilePos.equals(furnace.tilePos)
                    ||furnace.getContainerSize()!=3)return false;
            var block=worldObj.getBlockType(tilePos);return block==Blocks.FURNACE_STONE_IDLE||block==Blocks.FURNACE_STONE_ACTIVE;
        }

        public int getSizeInventory(){return 0;}
        public net.minecraft.src.ItemStack getStackInSlot(int slot){return null;}
        public net.minecraft.src.ItemStack decrStackSize(int slot,int amount){return null;}
        public void setInventorySlotContents(int slot,net.minecraft.src.ItemStack value){}
        public String getInvName(){return furnace.getNameTranslationKey();}
        public int getInventoryStackLimit(){return furnace.getMaxStackSize();}
        public void onInventoryChanged(){}
        public boolean isUseableByPlayer(Player p){return false;}
        public boolean canInteractWith(Player p){return false;}
    }
    public static boolean isFurnace(IInventory inv){return inv instanceof FurnaceView;}
    private static FurnaceView live(IInventory inv){return inv instanceof FurnaceView view&&view.live()?view:null;}
    private static final ClassValue<Boolean> STATION_SIDE=new ClassValue<>(){
        protected Boolean computeValue(Class<?> type){
            var source=type.getClassLoader();
            if(!STATION_DIRECTION.equals(type.getName())||!(source instanceof LegacyClassLoader)||source!=LegacyClassLoader.sharedOrNull())return false;
            return LegacyStationAfterContent.verifiedModule(source,STATION_DIRECTION,"station-maths-v0",303615L,"360f9269995e6f2a2960093bdc7a5c7e4baffbe6634640a617054ee180d4d5b2");
        }
    };
    private static int face(Object side){
        if(!(side instanceof Enum<?> e)||!STATION_SIDE.get(e.getDeclaringClass()))return -1;
        return switch(e.name()){case "UP"->0;case "DOWN"->2;case "NORTH","SOUTH","WEST","EAST"->1;default->-1;};
    }
    public static int slots(IInventory inv,Object side){return live(inv)!=null&&face(side)>=0?1:0;}
    public static boolean connect(IInventory inv,Object side){return slots(inv,side)==1;}
    public static boolean insertable(IInventory inv,Object side){int f=face(side);return live(inv)!=null&&(f==0||f==1);}
    public static boolean extractable(IInventory inv,Object side){return live(inv)!=null&&face(side)==2;}
    private static boolean registered(Item item){
        return item!=null&&item.namespaceID!=null&&item.id>=0&&item.id<Item.itemsList.length
                &&Item.itemsList[item.id]==item&&Item.itemsMap.get(item.namespaceID)==item;
    }
    private static boolean valid(ItemStack value){
        return value!=null&&value.stackSize>0&&value.getMetadata()>=0&&value.getMetadata()<=65535
                &&value.getData()!=null&&registered(value.getItem());
    }
    private static boolean match(ItemStack a,ItemStack b){return valid(a)&&valid(b)&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());}
    public static net.minecraft.src.ItemStack get(IInventory inv,int slot,Object side){
        var view=live(inv);int f=face(side);if(view==null||slot!=0||f<0)return null;
        var item=view.furnace.getItem(f);return valid(item)?net.minecraft.src.ItemStack.of(item.copy()):null;
    }
    public static net.minecraft.src.ItemStack[] inventory(IInventory inv,Object side){
        return slots(inv,side)==1?new net.minecraft.src.ItemStack[]{get(inv,0,side)}:new net.minecraft.src.ItemStack[0];
    }
    public static boolean set(IInventory inv,net.minecraft.src.ItemStack stack,int slot,Object side){return false;}
    public static net.minecraft.src.ItemStack insert(IInventory inv,net.minecraft.src.ItemStack stack,int slot,Object side){
        var v=live(inv);int f=face(side);if(v==null||slot!=0||f<0||f>1||stack==null)return stack;
        ItemStack offered=stack.toCore();if(!valid(offered))return stack;
        if(f==0){if(Registries.RECIPES==null||Registries.RECIPES.getAllFurnaceRecipes().stream().noneMatch(r->r.matches(offered)))return stack;}
        else if(LookupFuelFurnace.instance.getFuelYield(offered)<=0)return stack;
        var furnace=v.furnace;
        var old=furnace.getItem(f);if(old==offered||old!=null&&!match(old,offered))return stack;
        int n=Math.min(offered.stackSize,Math.max(0,Math.min(furnace.getMaxStackSize(),offered.getMaxStackSize())-(old==null?0:old.stackSize)));
        if(n==0)return stack;
        if(old==null){var copy=offered.copy();copy.stackSize=n;furnace.setItem(f,copy);}
        else {old.stackSize+=n;furnace.setChanged();}
        int remaining=offered.stackSize-n;if(remaining==0)return null;
        var ret=stack.copy();net.minecraft.src.ItemStack.legacyStackCount(ret,remaining);return ret;
    }
    public static net.minecraft.src.ItemStack insertAny(IInventory inv,net.minecraft.src.ItemStack stack,Object side){return insert(inv,stack,0,side);}
    public static net.minecraft.src.ItemStack extract(IInventory inv,int slot,int amount,Object side){
        var v=live(inv);if(v==null||slot!=0||amount<=0||face(side)!=2)return null;
        var old=v.furnace.getItem(2);if(!valid(old))return null;
        return net.minecraft.src.ItemStack.of(v.furnace.removeItem(2,Math.min(amount,old.stackSize)));
    }
    public static net.minecraft.src.ItemStack takeAny(IInventory inv,int amount,Object side){return extract(inv,0,amount,side);}
    public static net.minecraft.src.ItemStack takeAll(IInventory inv,Object side){return extract(inv,0,Integer.MAX_VALUE,side);}
    public static net.minecraft.src.ItemStack takeMatching(IInventory inv,net.minecraft.src.Item item,int meta,int amount,Object side){
        var v=live(inv);if(v==null||item==null||amount<=0||face(side)!=2)return null;
        var current=v.furnace.getItem(2);if(!valid(current))return null;
        var wrapped=net.minecraft.src.ItemStack.of(current.copy());
        if(wrapped==null||item.toCore()!=current.getItem()||!wrapped.isOf(item)||meta!=-1&&wrapped.getItemDamage()!=meta)return null;
        return extract(inv,0,amount,side);
    }
    public static net.minecraft.src.ItemStack takeItem(IInventory inv,net.minecraft.src.Item item,int amount,Object side){return takeMatching(inv,item,-1,amount,side);}
    static void patchCapability(ClassNode node){
        String cap=node.name;int changed=0;
        if(node.fields.stream().noneMatch(f->f.name.equals("inventory")&&f.desc.equals(INV)))throw new IllegalStateException("Original source inventory capability field unavailable");
        for(MethodNode m:node.methods){
            String key=m.name+m.desc;
            String helper=switch(key){
                case "canConnectItem("+DIRECTION+")Z"->"connect";
                case "canExtractItem("+DIRECTION+")Z"->"extractable";
                case "canInsertItem("+DIRECTION+")Z"->"insertable";
                case "getItemSlots("+DIRECTION+")I"->"slots";
                case "getItem(I"+DIRECTION+")"+STACK->"get";
                case "getInventory("+DIRECTION+")["+STACK->"inventory";
                case "setItem("+STACK+"I"+DIRECTION+")Z"->"set";
                case "insertItem("+STACK+"I"+DIRECTION+")"+STACK->"insert";
                case "insertItem("+STACK+DIRECTION+")"+STACK->"insertAny";
                case "extractItem(II"+DIRECTION+")"+STACK->"extract";
                case "extractItem(I"+DIRECTION+")"+STACK->"takeAny";
                case "extractItem("+DIRECTION+")"+STACK->"takeAll";
                case "extractItem("+ITEM+"II"+DIRECTION+")"+STACK->"takeMatching";
                case "extractItem("+ITEM+"I"+DIRECTION+")"+STACK->"takeItem";
                default->null;
            };
            if(helper==null)continue;
            InsnList insn=new InsnList();LabelNode original=new LabelNode();
            insn.add(new VarInsnNode(Opcodes.ALOAD,0));insn.add(new FieldInsnNode(Opcodes.GETFIELD,cap,"inventory",INV));
            insn.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"isFurnace","("+INV+")Z",false));
            insn.add(new JumpInsnNode(Opcodes.IFEQ,original));
            insn.add(new VarInsnNode(Opcodes.ALOAD,0));insn.add(new FieldInsnNode(Opcodes.GETFIELD,cap,"inventory",INV));
            int idx=1;for(Type arg:Type.getArgumentTypes(m.desc)){insn.add(new VarInsnNode(arg.getOpcode(Opcodes.ILOAD),idx));idx+=arg.getSize();}
            String desc="("+INV+m.desc.substring(1).replace(DIRECTION,OBJ);
            insn.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,desc,false));
            insn.add(new InsnNode(Type.getReturnType(m.desc).getOpcode(Opcodes.IRETURN)));
            insn.add(original);insn.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
            m.instructions.insert(insn);changed++;
        }
        if(changed!=14)throw new IllegalStateException("Expected 14 exact source furnace capability operations, found "+changed);
    }
}
