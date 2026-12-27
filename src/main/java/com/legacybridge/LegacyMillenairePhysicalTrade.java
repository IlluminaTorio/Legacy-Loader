package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IInventory;
import net.minecraft.src.InventoryPlayer;
import net.minecraft.src.MillenaireBlocks.BuildingTile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenairePhysicalTrade implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenairePhysicalTrade";
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private LegacyMillenairePhysicalTrade(){}
    private record Slot(Container container,int index,ItemStack before){}
    private static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
    private static boolean kind(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData()==null?null:a.getData().getValue(),b.getData()==null?null:b.getData().getValue());}
    private static boolean same(ItemStack a,ItemStack b){return a==b||kind(a,b)&&a.stackSize==b.stackSize;}
    private static Object field(Object o,String name)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
    private static Object call(Object o,String name)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}catch(NoSuchMethodException ignored){}throw new NoSuchMethodException(name);}
    private static TilePos pos(Object p)throws ReflectiveOperationException{return new TilePos(((Number)call(p,"getiX")).intValue(),((Number)call(p,"getiY")).intValue(),((Number)call(p,"getiZ")).intValue());}
    private static List<Slot> player(Player p,boolean reverse){
        List<Slot> out=new ArrayList<>();Container c=p.inventory;int n=Math.min(36,c.getContainerSize());for(int j=0;j<n;j++){int i=reverse?n-j-1:j;out.add(new Slot(c,i,copy(c.getItem(i))));}return out;
    }
    private static void append(List<Slot> slots,Set<Container> seen,Container c,boolean reverse,boolean furnace){
        if(!seen.add(c))return;int n=c.getContainerSize();if(furnace){if(n>2)slots.add(new Slot(c,2,copy(c.getItem(2))));return;}
        for(int j=0;j<n;j++){int i=reverse?n-1-j:j;slots.add(new Slot(c,i,copy(c.getItem(i))));}
    }


    private static List<Slot> shop(BuildingTile town,boolean purchase)throws ReflectiveOperationException{
        List<Slot> slots=new ArrayList<>();Set<Container> seen=Collections.newSetFromMap(new IdentityHashMap<>());append(slots,seen,town,purchase,false);
        if(town.worldObj!=null)for(String list:purchase?List.of("chests","furnaces"):List.of("chests"))
            for(Object p:(Collection<?>)field(town,list)){TileEntity te=town.worldObj.getTileEntity(pos(p));if(te instanceof Container c)append(slots,seen,c,purchase,list.equals("furnaces"));}
        return slots;
    }
    private static boolean original(ItemStack s,int id,int meta){
        if(!LegacyMillenaireMaterials.mapped(s))return false;
        net.minecraft.src.ItemStack sh=net.minecraft.src.ItemStack.of(s);
        return sh!=null&&LegacyMillenaireMaterials.tradeId(sh)==id&&(meta==-1||sh.itemDamage==meta);
    }
    private static ItemStack[] plan(List<Slot> list){ItemStack[] a=new ItemStack[list.size()];for(int i=0;i<a.length;i++)a[i]=copy(list.get(i).before);return a;}
    private static int limit(Slot slot,ItemStack item){return Math.max(0,Math.min(slot.container.getMaxStackSize(),item.getMaxStackSize()));}


    private static int insert(List<Slot> slots,ItemStack[] plan,ItemStack incoming,int request){
        int left=request;
        for(int start=0;start<slots.size()&&left>0;){
            int end=start+1;while(end<slots.size()&&slots.get(end).container==slots.get(start).container)end++;
            for(int i=start;i<end&&left>0;i++){Slot s=slots.get(i);ItemStack old=plan[i];if(s.container.locked(s.index)||!kind(old,incoming))continue;int n=Math.min(left,Math.max(0,limit(s,old)-old.stackSize));old.stackSize+=n;left-=n;}
            for(int i=start;i<end&&left>0;i++){Slot s=slots.get(i);if(s.container.locked(s.index)||plan[i]!=null)continue;int n=Math.min(left,limit(s,incoming));if(n==0)continue;ItemStack part=copy(incoming);part.stackSize=n;plan[i]=part;left-=n;}
            start=end;
        }
        return request-left;
    }
    private static boolean unchanged(List<Slot> slots){for(Slot s:slots)if(!same(s.before,s.container.getItem(s.index)))return false;return true;}
    private static void write(List<Slot> slots,ItemStack[] plan){
        Set<Container> changed=Collections.newSetFromMap(new IdentityHashMap<>());
        for(int i=0;i<slots.size();i++){Slot s=slots.get(i);ItemStack item=plan==null?s.before:plan[i];if(same(s.container.getItem(s.index),item))continue;s.container.setItem(s.index,copy(item));changed.add(s.container);}
        for(Container c:changed)c.setChanged();
    }
    private static boolean matches(List<Slot> slots,ItemStack[] plan){for(int i=0;i<slots.size();i++){Slot s=slots.get(i);if(!same(s.container.getItem(s.index),plan[i]))return false;}return true;}
    private static int move(List<Slot> from,List<Slot> to,int id,int meta,int requested){
        if(requested<=0)throw LegacyMillenaireMoney.refuseNativeTrade("No goods are available for this trade.");
        ItemStack[] debit=plan(from),credit=plan(to);int moved=0;Set<Container> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        for(Slot s:from)seen.add(s.container);for(Slot s:to)if(seen.contains(s.container))throw LegacyMillenaireMoney.refuseNativeTrade("Invalid overlapping village trade storage.");
        for(int i=0;i<debit.length&&moved<requested;i++){Slot s=from.get(i);ItemStack st=debit[i];if(s.container.locked(s.index)||!original(st,id,meta))continue;
            int n=insert(to,credit,st,Math.min(requested-moved,st.stackSize));if(n<=0)continue;moved+=n;st.stackSize-=n;if(st.stackSize==0)debit[i]=null;
        }
        if(moved==0)throw LegacyMillenaireMoney.refuseNativeTrade("No room for the original goods or no matching goods remain.");
        if(!unchanged(from)||!unchanged(to))throw LegacyMillenaireMoney.refuseNativeTrade("Native village trade inventory changed.");
        LegacyMillenaireMoney.retainNativeRollback(()->{write(to,null);write(from,null);});
        write(from,debit);write(to,credit);
        if(!matches(from,debit)||!matches(to,credit))throw LegacyMillenaireMoney.refuseNativeTrade("Native inventory refused the original goods.");
        return moved;
    }
    private static Player owner(IInventory inv){
        if(inv instanceof InventoryPlayer p&&p.player!=null)return p.player;
        throw LegacyMillenaireMoney.refuseNativeTrade("Missing original player inventory.");
    }


    public static int canonical(IInventory inv,int id,int meta,int amount){
        Player p=owner(inv);ItemStack item=new net.minecraft.src.ItemStack(id,1,meta).toCore();
        if(amount<=0||item==null||!original(item,id,meta))throw LegacyMillenaireMoney.refuseNativeTrade("No original goods are available for this trade.");
        List<Slot> to=player(p,false);ItemStack[] credit=plan(to);int moved=insert(to,credit,item,amount);
        if(moved<=0)throw LegacyMillenaireMoney.refuseNativeTrade("No room for the original goods.");
        if(!unchanged(to))throw LegacyMillenaireMoney.refuseNativeTrade("Native player inventory changed.");
        LegacyMillenaireMoney.retainNativeRollback(()->write(to,null));write(to,credit);
        if(!matches(to,credit))throw LegacyMillenaireMoney.refuseNativeTrade("Native player inventory refused the original goods.");
        return moved;
    }
    public static int purchase(IInventory inv,int id,int meta,int amount,Object gui,Object good)throws ReflectiveOperationException{
        if(Boolean.TRUE.equals(field(good,"autoGenerate")))return canonical(inv,id,meta,amount);
        if(!(field(gui,"building") instanceof BuildingTile building))throw LegacyMillenaireMoney.refuseNativeTrade("Missing original village shop.");
        return move(shop(building,true),player(owner(inv),false),id,meta,amount);
    }
    public static int sale(Object b,int id,int meta,int amount,Object gui)throws ReflectiveOperationException{
        if(!(b instanceof BuildingTile building)||!(field(gui,"player") instanceof Player p))throw LegacyMillenaireMoney.refuseNativeTrade("Missing original village shop.");
        return move(player(p,true),shop(building,false),id,meta,amount);
    }


    public static int takenShop(Object building,int id,int meta,int amount){return amount;}
    public static int takenPlayer(IInventory inv,int id,int meta,int amount){return amount;}
    static byte[] mapped(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);if(!reader.getClassName().equals("MLGuiTrade"))return bytes;ClassNode node=new ClassNode();reader.accept(node,0);
        MethodNode target=null;List<MethodInsnNode> puts=new ArrayList<>(),takes=new ArrayList<>(),stores=new ArrayList<>(),withdraws=new ArrayList<>();
        for(MethodNode m:node.methods)if(m.name.equals("lb$moneyOriginalClick")&&m.desc.equals("(III)V")){
            target=m;for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c){
                if(c.owner.equals("MLHelper")&&c.name.equals("putItemsInChest")&&c.desc.equals("("+INV+"III)I"))puts.add(c);
                if(c.owner.equals("MLHelper")&&c.name.equals("getItemsFromChest")&&c.desc.equals("("+INV+"III)I"))withdraws.add(c);
                if(c.owner.equals("MLTileEntityBuilding")&&c.name.equals("takeGoods")&&c.desc.equals("(III)I"))takes.add(c);
                if(c.owner.equals("MLTileEntityBuilding")&&c.name.equals("storeGoods")&&c.desc.equals("(III)I"))stores.add(c);
            }
        }
        if(target==null||puts.size()!=2||takes.size()!=1||stores.size()!=1||withdraws.size()!=1)return bytes;
        InsnList purchaseArgs=new InsnList();purchaseArgs.add(new VarInsnNode(ALOAD,0));purchaseArgs.add(new VarInsnNode(ALOAD,6));
        target.instructions.insertBefore(puts.get(0),purchaseArgs);
        target.instructions.set(puts.get(0),new MethodInsnNode(INVOKESTATIC,SELF,"purchase","("+INV+"IIILjava/lang/Object;Ljava/lang/Object;)I",false));
        target.instructions.set(puts.get(1),new MethodInsnNode(INVOKESTATIC,SELF,"canonical","("+INV+"III)I",false));
        target.instructions.insertBefore(stores.get(0),new VarInsnNode(ALOAD,0));
        target.instructions.set(stores.get(0),new MethodInsnNode(INVOKESTATIC,SELF,"sale","(Ljava/lang/Object;IIILjava/lang/Object;)I",false));
        target.instructions.set(takes.get(0),new MethodInsnNode(INVOKESTATIC,SELF,"takenShop","(Ljava/lang/Object;III)I",false));
        target.instructions.set(withdraws.get(0),new MethodInsnNode(INVOKESTATIC,SELF,"takenPlayer","("+INV+"III)I",false));
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original native physical shop trade transfer retains stack identities");return writer.toByteArray();
    }
}
