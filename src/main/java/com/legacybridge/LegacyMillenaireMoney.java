package com.legacybridge;

import net.minecraft.src.IInventory;
import net.minecraft.src.InventoryPlayer;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.lang.reflect.*;
import java.security.MessageDigest;
import java.util.HexFormat;






public final class LegacyMillenaireMoney implements Opcodes {
    private LegacyMillenaireMoney(){}
    private static final String INV="Lnet/minecraft/src/IInventory;";
    private static final String BRIDGE="com/legacybridge/LegacyMillenaireMoney";
    private static final Map<String,String> ORIGINAL=Map.of(
        "MLHelper","51a3ea4766e0df94fe0eb9fc0a015706a79c76b2ec3bb9e0e2e5916a9b324396",
        "MLGuiTrade","1f000108e7068dad860142b7ced6acdeaf3c054672bc6effe13c1bafe1dd07d2",
        "MLGuiVillageHead$ActionZone","e6a85c60ffb9e5883163532acf7114884fbcf6679bb82c599e7e86c9dfacd850");
    public static String source(byte[] bytes){
        String name=new ClassReader(bytes).getClassName(),expected=ORIGINAL.get(name);if(expected==null)return null;
        try{return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))?name:null;}catch(Exception failure){return null;}
    }
    private static final class Refusal extends RuntimeException {
        Refusal(String message){super(message);}
    }
    private static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
    private static int usable(IInventory inv){return inv.getSizeInventory()-(inv instanceof InventoryPlayer?4:0);}
    private static ItemStack[] snapshot(IInventory inv,int size){
        ItemStack[] out=new ItemStack[size];
        for(int i=0;i<size;i++){var s=inv.getStackInSlot(i);if(s==null)continue;ItemStack core=s.toCore();
            if(core==null)throw new Refusal("An inventory item cannot be represented safely.");out[i]=copy(core);}
        return out;
    }
    private static ItemStack[] duplicate(ItemStack[] a){return Arrays.stream(a).map(LegacyMillenaireMoney::copy).toArray(ItemStack[]::new);}
    private static boolean same(ItemStack a,ItemStack b){
        return a==b||a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&a.stackSize==b.stackSize&&
            Objects.equals(a.getData()==null?null:a.getData().getValue(),b.getData()==null?null:b.getData().getValue());
    }
    private static void write(IInventory inv,ItemStack[] from,ItemStack[] to){
        boolean changed=false;
        for(int i=0;i<to.length;i++)if(from==null||!same(from[i],to[i])){
            inv.setInventorySlotContents(i,to[i]==null?null:net.minecraft.src.ItemStack.of(copy(to[i])));changed=true;
        }
        if(changed)inv.onInventoryChanged();
    }
    private record InventoryReceipt(IInventory inventory,ItemStack[] slots){}
    private static final class Transaction {
        final IdentityHashMap<IInventory,InventoryReceipt> seen=new IdentityHashMap<>();
        final ArrayList<InventoryReceipt> order=new ArrayList<>();
        final ArrayList<Runnable> additional=new ArrayList<>();
        void touch(IInventory inv){
            if(inv==null||seen.containsKey(inv))return;
            InventoryReceipt r=new InventoryReceipt(inv,snapshot(inv,inv.getSizeInventory()));
            seen.put(inv,r);order.add(r);
        }
        void rollback(){
            for(int i=order.size()-1;i>=0;i--){
                InventoryReceipt r=order.get(i);ItemStack[] current=null;
                try{current=snapshot(r.inventory,r.slots.length);}catch(Refusal ignored){}
                write(r.inventory,current,r.slots);
            }
            for(int i=additional.size()-1;i>=0;i--)additional.get(i).run();
        }
    }
    private static final ThreadLocal<Transaction> TRANSACTION=new ThreadLocal<>();


    static void retainNativeRollback(Runnable rollback){
        Transaction t=TRANSACTION.get();if(t==null)throw new Refusal("Missing native village trade transaction.");t.additional.add(rollback);
    }
    static RuntimeException refuseNativeTrade(String reason){return new Refusal(reason);}

    public static void touch(IInventory inv){Transaction t=TRANSACTION.get();if(t!=null)t.touch(inv);}
    private static int denomination(ItemStack s,Item[] coins){
        if(s==null||s.getMetadata()!=0||s.stackSize<=0)return -1;
        for(int i=0;i<3;i++)if(s.getItem()==coins[i])return i;
        return -1;
    }
    private static boolean adjust(ItemStack[] slots,Item[] coins,int d,int difference){
        if(difference<0){
            int remaining=-difference;
            for(int i=slots.length-1;i>=0&&remaining>0;i--)if(denomination(slots[i],coins)==d){
                int removed=Math.min(remaining,slots[i].stackSize);remaining-=removed;slots[i].stackSize-=removed;
                if(slots[i].stackSize==0)slots[i]=null;
            }
            return remaining==0;
        }
        int remaining=difference;
        for(int i=0;i<slots.length&&remaining>0;i++)if(denomination(slots[i],coins)==d){
            int amount=Math.min(remaining,Math.max(0,slots[i].getMaxStackSize()-slots[i].stackSize));
            slots[i].stackSize+=amount;remaining-=amount;
        }
        for(int i=0;i<slots.length&&remaining>0;i++)if(slots[i]==null){
            ItemStack s=new ItemStack(coins[d],1,0);s.stackSize=Math.min(remaining,s.getMaxStackSize());
            slots[i]=s;remaining-=s.stackSize;
        }
        return remaining==0;
    }
    private static ItemStack[] plan(ItemStack[] original,Item[] coins,int[] changes,boolean withdrawFirst){
        ItemStack[] after=duplicate(original);
        if(withdrawFirst){for(int d=0;d<3;d++)if(changes[d]<0&&!adjust(after,coins,d,changes[d]))return null;
            for(int d=0;d<3;d++)if(changes[d]>0&&!adjust(after,coins,d,changes[d]))return null;}
        else for(int d=0;d<3;d++)if(!adjust(after,coins,d,changes[d]))return null;
        return after;
    }
    public static void changeMoney(IInventory inv,int delta,net.minecraft.src.Item copper,net.minecraft.src.Item silver,net.minecraft.src.Item gold){
        if(inv==null)throw new Refusal("Missing money inventory.");
        Item[] coins={copper.toCore(),silver.toCore(),gold.toCore()};
        if(coins[0]==null||coins[1]==null||coins[2]==null)throw new Refusal("Missing original currency.");
        ItemStack[] before=snapshot(inv,usable(inv));int[] counts=new int[3];
        for(ItemStack s:before){int d=denomination(s,coins);if(d>=0)counts[d]=Math.addExact(counts[d],s.stackSize);}
        long total=counts[0]+64L*counts[1]+4096L*counts[2]+delta;
        if(total<0)throw new Refusal("Not enough deniers.");
        if(total>Integer.MAX_VALUE)throw new Refusal("Too much currency to carry safely.");
        int[] target={(int)(total%64),(int)(total/64%64),(int)(total/4096)};
        int[] changes={target[0]-counts[0],target[1]-counts[1],target[2]-counts[2]};
        ItemStack[] after=plan(before,coins,changes,false);
        if(after==null)after=plan(before,coins,changes,true);
        if(after==null)throw new Refusal("Not enough inventory room for change.");
        touch(inv);
        try{write(inv,before,after);}
        catch(RuntimeException failure){write(inv,null,before);throw failure;}
    }
    private static Field field(Object o,String name)throws ReflectiveOperationException{
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(o.getClass().getName()+"."+name);
    }
    private static Object read(Object o,String name)throws ReflectiveOperationException{return field(o,name).get(o);}
    private static Object invoke(Object o,String name,Object... args)throws ReflectiveOperationException{
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)try{
            m.setAccessible(true);return m.invoke(o,args);
        }catch(IllegalArgumentException ignored){}
        throw new NoSuchMethodException(o.getClass().getName()+"."+name);
    }
    private static Throwable unwrap(Throwable failure){while(failure instanceof InvocationTargetException&&failure.getCause()!=null)failure=failure.getCause();return failure;}
    private static void error(Throwable failure){Throwable original=unwrap(failure);if(original instanceof RuntimeException r)throw r;if(original instanceof Error e)throw e;throw new IllegalStateException("Millenaire money transaction failed",original);}
    private static void reject(Player p,Refusal reason){
        Logger.info("[millenaire-money] Transaction refused: "+reason.getMessage());
        if(p!=null)try{p.sendMessage(false,net.minecraft.core.net.command.TextFormatting.Base.RED,reason.getMessage());}catch(RuntimeException ignored){}
    }
    private static void retainField(Transaction tx,Object o,String name)throws ReflectiveOperationException{
        Field f=field(o,name);Object old=f.get(o);
        tx.additional.add(()->{try{f.set(o,old);}catch(ReflectiveOperationException bad){throw new IllegalStateException(bad);}});
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void retainCollection(Transaction tx,Collection values){
        ArrayList copy=new ArrayList(values);tx.additional.add(()->{values.clear();values.addAll(copy);});
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void retainMap(Transaction tx,Map values){
        HashMap copy=new HashMap(values);tx.additional.add(()->{values.clear();values.putAll(copy);});
    }
    public static void tradeClick(Object gui,int x,int y,int button){
        Transaction tx=new Transaction();Player p=null;
        if(TRANSACTION.get()!=null){try{invoke(gui,"lb$moneyOriginalClick",x,y,button);return;}catch(Throwable bad){error(bad);return;}}
        try{
            p=(Player)read(gui,"player");Object building=read(gui,"building"),merchant=read(gui,"merchant");
            Object slot=invoke(gui,"getSlotAtPosition",x,y);
            boolean trade=slot!=null&&(slot.getClass().getName().equals("MLCraftingInventoryTrade$TradeSlot")||slot.getClass().getName().equals("MLCraftingInventoryTrade$MerchantSlot"));
            if(trade){
                if(building!=null){Object town=invoke(building,"getTownHall");if(town!=null)retainField(tx,town,"reputation");}
                if(merchant!=null)retainMap(tx,(Map<?,?>)read(merchant,"inventory"));
            }
            TRANSACTION.set(tx);
            invoke(gui,"lb$moneyOriginalClick",x,y,button);
        }catch(Throwable bad){
            tx.rollback();Throwable root=unwrap(bad);
            if(root instanceof Refusal r){reject(p,r);return;}
            error(root);
        }finally{TRANSACTION.remove();}
    }
    private static Object townOfChief(Object gui)throws ReflectiveOperationException{return invoke(read(gui,"chief"),"getTownHall");}
    public static void chiefAction(Object action,Object gui){
        Transaction tx=new Transaction();Player p=null;
        if(TRANSACTION.get()!=null)throw new Refusal("Another village transaction is still active.");
        try{
            p=(Player)read(gui,"player");Object town=townOfChief(gui);
            String key=(String)read(action,"key");
            if(town==null||key==null)throw new Refusal("Village request is no longer available.");
            if(key.equals("village_scroll")){
                if(((Number)read(town,"reputation")).intValue()<8192)throw new Refusal("Village reputation is too low.");
            }else{
                Collection<?> bought=(Collection<?>)read(town,"buildingsBought");
                if(bought.contains(key))throw new Refusal("Building already requested.");
                boolean offered=false;
                for(Object group:(Collection<?>)read(town,"buildingProjects"))
                    for(Object project:(Collection<?>)group)if(key.equals(read(project,"key"))&&read(project,"location")==null)offered=true;
                if(!offered)throw new Refusal("Building request is no longer available.");
                retainCollection(tx,bought);
            }
            TRANSACTION.set(tx);
            invoke(action,"lb$moneyOriginalAction",gui);
        }catch(Throwable bad){tx.rollback();Throwable root=unwrap(bad);
            if(root instanceof Refusal r){reject(p,r);return;}error(root);
        }finally{TRANSACTION.remove();}
    }
    public static void validateChiefPlan(Object plan,Object action,Object gui)throws ReflectiveOperationException{
        Object town=townOfChief(gui);
        if(plan==null||((Number)read(plan,"price")).intValue()<=0||
            ((Number)read(plan,"reputation")).intValue()>((Number)read(town,"reputation")).intValue())
            throw new Refusal("Building request is no longer available.");
    }


    public static int putScroll(IInventory inv,int id,int meta,int count,Object action)throws ReflectiveOperationException{
        Class<?> helper=Class.forName("MLHelper",true,action.getClass().getClassLoader());
        int stored=((Number)helper.getMethod("putItemsInChest",IInventory.class,int.class,int.class,int.class).invoke(null,inv,id,meta,count)).intValue();
        if(count!=1||stored!=1)throw new Refusal("Not enough inventory room for the village scroll.");
        return stored;
    }
    static byte[] mapped(byte[] bytes,String original){
        if(original==null)return bytes;ClassReader reader=new ClassReader(bytes);ClassNode node=new ClassNode();reader.accept(node,0);
        if(!original.equals(node.name))return bytes;
        int changed=0;
        if(original.equals("MLHelper")){
            for(MethodNode m:node.methods){
                if(m.name.equals("changeMoney")&&m.desc.equals("("+INV+"I)V")){
                    int calls=0;for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.owner.equals("MLHelper")&&(c.name.equals("putItemsInChest")||c.name.equals("getItemsFromChest")))calls++;
                    if(calls!=6)return bytes;
                    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                    m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ILOAD,1));
                    for(String f:new String[]{"denier","denier_argent","denier_or"})m.instructions.add(new FieldInsnNode(GETSTATIC,"mod_Millenaire",f,"Lnet/minecraft/src/Item;"));
                    m.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"changeMoney","("+INV+"ILnet/minecraft/src/Item;Lnet/minecraft/src/Item;Lnet/minecraft/src/Item;)V",false));m.instructions.add(new InsnNode(RETURN));changed++;
                }else if(Set.of("putItemsInChest","getItemsFromChest").contains(m.name)&&m.desc.equals("("+INV+"III)I")||m.name.equals("getItemsFromFurnace")&&m.desc.equals("("+INV+"II)I")){
                    InsnList touch=new InsnList();touch.add(new VarInsnNode(ALOAD,0));touch.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"touch","("+INV+")V",false));m.instructions.insert(touch);changed++;
                }
            }
            if(changed!=4)return bytes;
        }else if(original.equals("MLGuiTrade")){
            for(MethodNode m:new ArrayList<>(node.methods))if(m.name.equals("mouseClicked")&&m.desc.equals("(III)V")){
                int calls=0;for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.owner.equals("MLHelper")&&c.name.equals("changeMoney"))calls++;
                if(calls!=3)return bytes;
                int access=m.access;m.name="lb$moneyOriginalClick";m.access=(access&~(ACC_PUBLIC|ACC_PROTECTED))|ACC_PRIVATE;
                MethodNode wrapper=new MethodNode(access,"mouseClicked","(III)V",null,null);
                wrapper.instructions.add(new VarInsnNode(ALOAD,0));for(int i=1;i<=3;i++)wrapper.instructions.add(new VarInsnNode(ILOAD,i));
                wrapper.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"tradeClick","(Ljava/lang/Object;III)V",false));wrapper.instructions.add(new InsnNode(RETURN));node.methods.add(wrapper);changed++;
            }
        }else if(original.equals("MLGuiVillageHead$ActionZone")){
            String desc="(LMLGuiVillageHead;)V";
            for(MethodNode m:new ArrayList<>(node.methods))if(m.name.equals("performAction")&&m.desc.equals(desc)){
                int calls=0,scroll=0,plans=0;
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c){
                    if(c.owner.equals("MLHelper")&&c.name.equals("changeMoney"))calls++;
                    if(c.owner.equals("MLHelper")&&c.name.equals("putItemsInChest")&&c.desc.equals("("+INV+"III)I")){
                        m.instructions.insertBefore(c,new VarInsnNode(ALOAD,0));m.instructions.set(c,new MethodInsnNode(INVOKESTATIC,BRIDGE,"putScroll","("+INV+"IIILjava/lang/Object;)I",false));scroll++;
                    }
                    if(c.owner.equals("MLBuildingPlan$BuildingPlanSet")&&c.name.equals("getRandomStartingPlan")&&c.desc.equals("()LMLBuildingPlan;")){
                        InsnList check=new InsnList();check.add(new InsnNode(DUP));check.add(new VarInsnNode(ALOAD,0));check.add(new VarInsnNode(ALOAD,1));check.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"validateChiefPlan","(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",false));m.instructions.insert(c,check);plans++;
                    }
                }
                if(calls!=2||scroll!=1||plans!=1)return bytes;
                int access=m.access;m.name="lb$moneyOriginalAction";m.access=(access&~(ACC_PUBLIC|ACC_PROTECTED))|ACC_PRIVATE;
                MethodNode wrapper=new MethodNode(access,"performAction",desc,null,null);
                wrapper.instructions.add(new VarInsnNode(ALOAD,0));wrapper.instructions.add(new VarInsnNode(ALOAD,1));wrapper.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"chiefAction","(Ljava/lang/Object;Ljava/lang/Object;)V",false));wrapper.instructions.add(new InsnNode(RETURN));node.methods.add(wrapper);changed++;
            }
        }
        if(changed==0)return bytes;
        Logger.info("[millenaire-money] exact original "+original+" transaction hooks: "+changed);
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
