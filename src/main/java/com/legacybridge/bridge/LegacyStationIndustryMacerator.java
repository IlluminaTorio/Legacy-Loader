package com.legacybridge.bridge;

import com.legacybridge.FabricPaths;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.compat.catalyst1.core.util.Connection;
import com.legacybridge.compat.catalyst1.core.util.Direction;
import com.legacybridge.compat.catalyst1.core.util.IItemIO;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IInventory;
import net.minecraft.src.TileEntity;
import java.io.IOException;
import java.nio.file.*;
import java.util.Objects;
import java.util.IdentityHashMap;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyStationIndustryMacerator {
    private static final String SELF="com/legacybridge/bridge/LegacyStationIndustryMacerator",
        DIRECTION="Lnet/modificationstation/stationapi/api/util/math/Direction;",
        INV="Lnet/minecraft/src/IInventory;",STACK="Lnet/minecraft/src/ItemStack;",ITEM="Lnet/minecraft/src/Item;",OBJ="Ljava/lang/Object;",
        INDUSTRY_SHA="a8a665db681ae591faa8dd309a84d73d93420e07c7c93c8982694a597ef79f85",
        SOURCE_TILE="baboon.industry.block.machines.basic.entity.TileEntityMachineMacerator",
        SOURCE_BASE="baboon.industry.block.machines.basic.entity.TileEntityMachineBase",
        STATION_DIRECTION="net.modificationstation.stationapi.api.util.math.Direction";
    private static volatile Boolean enabled;
    private static volatile Proof proof;
    private static volatile boolean proofChecked;



    private static final IdentityHashMap<Item,net.minecraft.src.Item> NATIVE_TOKENS=new IdentityHashMap<>();
    private static final int MAX_NATIVE_TOKENS=256;
    private record Proof(Block<?> block,Class<?> tile){}
    private LegacyStationIndustryMacerator(){}
    private static boolean locallyEnabled(){
        Boolean value=enabled;if(value!=null)return value;
        synchronized(LegacyStationIndustryMacerator.class){
            if(enabled!=null)return enabled;
            Path path=FabricPaths.gameDir().resolve("config/legacybridge/industry-item-pipes.properties");
            try{
                if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))return enabled=false;
                try(var in=Files.newInputStream(path,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
                    byte[] data=in.readNBytes(257);
                    return enabled=data.length<=256&&"babric-buildcraft-to-industry=true".equals(new String(data,java.nio.charset.StandardCharsets.UTF_8).trim());
                }
            }catch(IOException failure){return enabled=false;}
        }
    }
    private static boolean registered(Item item){
        return item!=null&&item.namespaceID!=null&&item.id>=0&&item.id<Item.itemsList.length
                &&Item.itemsList[item.id]==item&&Item.itemsMap.get(item.namespaceID)==item;
    }
    private static Proof sources(){
        if(proofChecked)return proof;
        synchronized(LegacyStationIndustryMacerator.class){
            if(proofChecked)return proof;
            try{
                if(!LegacyBTA73Bridge.sourceArchiveMatches("industry",INDUSTRY_SHA))return null;
                Class<?> blocks=Class.forName("baboon.industry.block.IndustryBlocks");
                Class<?> base=Class.forName(SOURCE_BASE),tile=Class.forName(SOURCE_TILE);
                Object field=blocks.getField("machineMacerator").get(null);
                if(!(field instanceof Block<?> block)||Blocks.getBlock(block.id())!=block
                    ||block.namespaceId()==null||!"industry".equals(block.namespaceId().namespace())
                    ||!registered(block.asItem())||!base.isAssignableFrom(tile)
                    ||!Container.class.isAssignableFrom(tile)||!IItemIO.class.isAssignableFrom(tile)
                    ||tile.getMethod("getActiveItemSlotForSide",Direction.class).getDeclaringClass()!=base
                    ||tile.getMethod("getItemIOForSide",Direction.class).getDeclaringClass()!=base
                    ||tile.getMethod("getItem",int.class).getDeclaringClass()!=base
                    ||tile.getMethod("setItem",int.class,ItemStack.class).getDeclaringClass()!=base
                    ||tile.getMethod("removeItem",int.class,int.class).getDeclaringClass()!=base)return null;
                return proof=new Proof(block,tile);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return null;}
            finally{proofChecked=true;}
        }
    }
    static TileEntity view(World world,TilePos pos,net.minecraft.core.block.entity.TileEntity raw){

        if(world==null||raw==null||LegacyWorldBridge.isRemote(world)||!SOURCE_TILE.equals(raw.getClass().getName())
                ||!(raw instanceof Container container)||!(raw instanceof IItemIO io)||!locallyEnabled())return null;
        Proof verified=sources();
        if(verified==null||raw.getClass()!=verified.tile||world.getBlockType(pos)!=verified.block
                ||raw.worldObj!=world||!pos.equals(raw.tilePos))return null;
        return new MaceratorView(raw,container,io,verified.block);
    }
    private static final class MaceratorView extends TileEntity implements IInventory {
        final net.minecraft.core.block.entity.TileEntity machine;
        final Container inventory;
        final IItemIO io;
        final Block<?> block;
        MaceratorView(net.minecraft.core.block.entity.TileEntity machine,Container inventory,IItemIO io,Block<?> block){
            this.machine=machine;this.inventory=inventory;this.io=io;this.block=block;
            worldObj=machine.worldObj;tilePos=machine.tilePos;xCoord=tilePos.x();yCoord=tilePos.y();zCoord=tilePos.z();
        }
        boolean live(){
            return worldObj!=null&&!LegacyWorldBridge.isRemote(worldObj)&&worldObj.isBlockLoaded(tilePos)
                &&worldObj.getTileEntity(tilePos)==machine&&worldObj.getBlockType(tilePos)==block
                &&machine.worldObj==worldObj&&tilePos.equals(machine.tilePos)&&inventory.getContainerSize()==8;
        }

        public int getSizeInventory(){return 0;}
        public net.minecraft.src.ItemStack getStackInSlot(int slot){return null;}
        public net.minecraft.src.ItemStack decrStackSize(int slot,int amount){return null;}
        public void setInventorySlotContents(int slot,net.minecraft.src.ItemStack value){}
        public String getInvName(){return inventory.getNameTranslationKey();}
        public int getInventoryStackLimit(){return inventory.getMaxStackSize();}
        public void onInventoryChanged(){}
        public boolean isUseableByPlayer(Player p){return false;}
        public boolean canInteractWith(Player p){return false;}
    }
    private static final ClassValue<Boolean> STATION_SIDE=new ClassValue<>(){
        protected Boolean computeValue(Class<?> type){
            var source=type.getClassLoader();
            if(!STATION_DIRECTION.equals(type.getName())||!(source instanceof LegacyClassLoader)||source!=LegacyClassLoader.sharedOrNull())return false;
            return LegacyStationAfterContent.verifiedModule(source,STATION_DIRECTION,"station-maths-v0",303615L,"360f9269995e6f2a2960093bdc7a5c7e4baffbe6634640a617054ee180d4d5b2");
        }
    };
    private static Direction face(Object side){
        if(!(side instanceof Enum<?> e)||!STATION_SIDE.get(e.getDeclaringClass()))return null;
        return switch(e.name()){
            case "UP"->Direction.Y_POS;case "DOWN"->Direction.Y_NEG;
            case "NORTH"->Direction.Z_NEG;case "SOUTH"->Direction.Z_POS;
            case "WEST"->Direction.X_NEG;case "EAST"->Direction.X_POS;default->null;
        };
    }
    private record Port(MaceratorView machine,int slot,Connection connection){}
    public static boolean isIndustryMacerator(IInventory inv){return inv instanceof MaceratorView;}
    private static Port port(IInventory inv,Object side){
        if(!(inv instanceof MaceratorView v)||!v.live())return null;
        Direction dir=face(side);if(dir==null)return null;
        try{




            Connection connection=v.io.getItemIOForSide(dir);
            if(connection!=Connection.INPUT&&connection!=Connection.OUTPUT)return null;
            int slot=v.io.getActiveItemSlotForSide(dir);
            if(slot!=(connection==Connection.INPUT?2:3)||slot>=v.inventory.getContainerSize()||v.inventory.locked(slot))return null;
            return new Port(v,slot,connection);
        }catch(RuntimeException|LinkageError failure){return null;}
    }
    public static int slots(IInventory inv,Object side){return port(inv,side)!=null?1:0;}
    public static boolean connect(IInventory inv,Object side){return slots(inv,side)==1;}
    public static boolean insertable(IInventory inv,Object side){Port p=port(inv,side);return p!=null&&p.connection==Connection.INPUT;}
    public static boolean extractable(IInventory inv,Object side){Port p=port(inv,side);return p!=null&&p.connection==Connection.OUTPUT;}
    private static boolean valid(ItemStack stack){
        return stack!=null&&stack.stackSize>0&&stack.getMetadata()>=0&&stack.getMetadata()<=65535&&stack.getData()!=null&&registered(stack.getItem());
    }
    private static boolean same(ItemStack a,ItemStack b){
        return valid(a)&&valid(b)&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());
    }
    private static synchronized net.minecraft.src.Item token(Item physical){
        if(!registered(physical)||!"industry".equals(physical.namespaceID.namespace()))return null;
        var found=NATIVE_TOKENS.get(physical);if(found!=null)return found;
        if(NATIVE_TOKENS.size()>=MAX_NATIVE_TOKENS)return null;
        try{


            var result=net.minecraft.src.Item.ll$nativeStock(physical.id,physical);
            if(result.toCore()!=physical)return null;
            NATIVE_TOKENS.put(physical,result);return result;
        }catch(RuntimeException|LinkageError failure){return null;}
    }
    private static net.minecraft.src.ItemStack snapshot(ItemStack physical){
        if(!valid(physical))return null;
        var copy=physical.copy();
        var identity=token(copy.getItem());
        if(identity==null)return net.minecraft.src.ItemStack.of(copy);
        var result=new net.minecraft.src.ItemStack(identity,copy.stackSize,copy.getMetadata());
        result.stackTagCompound=copy.getData().getValue().isEmpty()?null:copy.getData().clone();
        return result;
    }
    public static net.minecraft.src.ItemStack get(IInventory inv,int slot,Object side){
        Port p=port(inv,side);if(p==null||slot!=0)return null;
        var current=p.machine.inventory.getItem(p.slot);
        return snapshot(current);
    }
    public static net.minecraft.src.ItemStack[] inventory(IInventory inv,Object side){
        return slots(inv,side)==1?new net.minecraft.src.ItemStack[]{get(inv,0,side)}:new net.minecraft.src.ItemStack[0];
    }
    public static boolean set(IInventory inv,net.minecraft.src.ItemStack stack,int slot,Object side){return false;}
    public static net.minecraft.src.ItemStack insert(IInventory inv,net.minecraft.src.ItemStack stack,int slot,Object side){
        Port p=port(inv,side);if(p==null||slot!=0||p.connection!=Connection.INPUT||stack==null)return stack;
        ItemStack offered=stack.toCore();if(!valid(offered))return stack;
        Container target=p.machine.inventory;
        ItemStack old=target.getItem(p.slot);
        if(old==offered||old!=null&&!same(old,offered))return stack;
        int available=Math.max(0,Math.min(target.getMaxStackSize(),offered.getMaxStackSize())-(old==null?0:old.stackSize));
        int accepted=Math.min(offered.stackSize,available);if(accepted<=0)return stack;


        var next=(old==null?offered:old).copy();next.stackSize=(old==null?0:old.stackSize)+accepted;
        target.setItem(p.slot,next);
        int remainder=offered.stackSize-accepted;
        if(remainder<=0)return null;
        var returned=stack.copy();net.minecraft.src.ItemStack.legacyStackCount(returned,remainder);return returned;
    }
    public static net.minecraft.src.ItemStack insertAny(IInventory inv,net.minecraft.src.ItemStack stack,Object side){return insert(inv,stack,0,side);}
    public static net.minecraft.src.ItemStack extract(IInventory inv,int slot,int amount,Object side){
        Port p=port(inv,side);if(p==null||slot!=0||amount<=0||p.connection!=Connection.OUTPUT)return null;
        var old=p.machine.inventory.getItem(p.slot);if(!valid(old))return null;
        var removed=p.machine.inventory.removeItem(p.slot,Math.min(amount,old.stackSize));
        if(!valid(removed))return null;
        p.machine.inventory.setChanged();
        return snapshot(removed);
    }
    public static net.minecraft.src.ItemStack takeAny(IInventory inv,int amount,Object side){return extract(inv,0,amount,side);}
    public static net.minecraft.src.ItemStack takeAll(IInventory inv,Object side){return extract(inv,0,Integer.MAX_VALUE,side);}
    public static net.minecraft.src.ItemStack takeMatching(IInventory inv,net.minecraft.src.Item item,int meta,int amount,Object side){
        Port p=port(inv,side);
        if(p==null||p.connection!=Connection.OUTPUT||item==null||amount<=0)return null;
        var current=p.machine.inventory.getItem(p.slot);if(!valid(current))return null;
        var wrapped=snapshot(current);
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
            insn.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"isIndustryMacerator","("+INV+")Z",false));
            insn.add(new JumpInsnNode(Opcodes.IFEQ,original));
            insn.add(new VarInsnNode(Opcodes.ALOAD,0));insn.add(new FieldInsnNode(Opcodes.GETFIELD,cap,"inventory",INV));
            int idx=1;for(Type arg:Type.getArgumentTypes(m.desc)){insn.add(new VarInsnNode(arg.getOpcode(Opcodes.ILOAD),idx));idx+=arg.getSize();}
            String desc="("+INV+m.desc.substring(1).replace(DIRECTION,OBJ);
            insn.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,helper,desc,false));
            insn.add(new InsnNode(Type.getReturnType(m.desc).getOpcode(Opcodes.IRETURN)));
            insn.add(original);insn.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(insn);changed++;
        }
        if(changed!=14)throw new IllegalStateException("Expected 14 exact source Industry capability operations, found "+changed);
    }
}
