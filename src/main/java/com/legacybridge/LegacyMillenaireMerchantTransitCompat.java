package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.MillenaireBlocks.BuildingTile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyMillenaireMerchantTransitCompat implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireMerchantTransitCompat";
    private LegacyMillenaireMerchantTransitCompat(){}
    private record Slot(Container container,int index,ItemStack before){}
    private static final Class<?>[] EMPTY={};
    private static Object field(Object o,String name)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
    private static Object call(Object o,String name,Object... args)throws ReflectiveOperationException{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)try{m.setAccessible(true);return m.invoke(o,args);}catch(IllegalArgumentException ignored){}throw new NoSuchMethodException(name);}
    private static TilePos pos(Object p)throws ReflectiveOperationException{return new TilePos(((Number)call(p,"getiX")).intValue(),((Number)call(p,"getiY")).intValue(),((Number)call(p,"getiZ")).intValue());}
    private static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
    private static boolean sameKind(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData()==null?null:a.getData().getValue(),b.getData()==null?null:b.getData().getValue());}
    private static boolean same(ItemStack a,ItemStack b){return a==b||sameKind(a,b)&&a.stackSize==b.stackSize;}
    private static List<Slot> slots(BuildingTile town)throws ReflectiveOperationException{
        Set<Container> seen=Collections.newSetFromMap(new IdentityHashMap<>());List<Slot> out=new ArrayList<>();append(out,seen,town);
        if(town.worldObj!=null)for(Object p:(Collection<?>)field(town,"chests")){TileEntity te=town.worldObj.getTileEntity(pos(p));if(te instanceof Container c)append(out,seen,c);}
        return out;
    }
    private static void append(List<Slot> slots,Set<Container> seen,Container c){if(seen.add(c))for(int i=0;i<c.getContainerSize();i++)slots.add(new Slot(c,i,copy(c.getItem(i))));}
    private static ItemStack[] plan(List<Slot> slots){ItemStack[] out=new ItemStack[slots.size()];for(int i=0;i<out.length;i++)out[i]=copy(slots.get(i).before);return out;}


    private static List<ItemStack> takeAll(List<Slot> slots,ItemStack[] plan){List<ItemStack> out=new ArrayList<>();for(int i=0;i<plan.length;i++)if(LegacyMillenaireMaterials.mapped(plan[i])){
        Slot slot=slots.get(i);if(slot.container.locked(slot.index))return null;out.add(plan[i]);plan[i]=null;
    }return out;}
    private static int limit(Slot slot,ItemStack s){return Math.max(0,Math.min(slot.container.getMaxStackSize(),s.getMaxStackSize()));}
    private static boolean insertAll(List<Slot> slots,ItemStack[] plan,List<ItemStack> goods){for(ItemStack stock:goods){int remaining=stock.stackSize;
        for(int i=0;i<plan.length&&remaining>0;i++){Slot slot=slots.get(i);ItemStack old=plan[i];if(slot.container.locked(slot.index)||!sameKind(old,stock))continue;int n=Math.min(remaining,Math.max(0,limit(slot,old)-old.stackSize));old.stackSize+=n;remaining-=n;}
        for(int i=0;i<plan.length&&remaining>0;i++){Slot slot=slots.get(i);if(slot.container.locked(slot.index)||plan[i]!=null)continue;int n=Math.min(remaining,limit(slot,stock));if(n==0)continue;ItemStack part=copy(stock);part.stackSize=n;plan[i]=part;remaining-=n;}
        if(remaining>0)return false;
    }return true;}
    private static Map<Object,Integer> ledger(BuildingTile source,List<ItemStack> goods)throws ReflectiveOperationException{
        Map<Object,Integer> r=new HashMap<>();Class<?> key=Class.forName("MLEntityVillager$InvItem",true,source.getClass().getClassLoader());Constructor<?> c=key.getConstructor(int.class,int.class);
        for(ItemStack item:goods){net.minecraft.src.ItemStack legacy=net.minecraft.src.ItemStack.of(item);if(legacy==null)throw new IllegalStateException("Mapped merchant stock lost legacy identity");Object k=c.newInstance(legacy.itemID,Math.max(0,legacy.itemDamage));r.merge(k,item.stackSize,Math::addExact);}return r;
    }
    private static boolean unchanged(List<Slot> slots){for(Slot s:slots)if(!same(s.before,s.container.getItem(s.index)))return false;return true;}
    private static void write(List<Slot> slots,ItemStack[] plan){Set<Container> changed=Collections.newSetFromMap(new IdentityHashMap<>());for(int i=0;i<slots.size();i++){Slot s=slots.get(i);ItemStack target=plan==null?s.before:plan[i];if(same(s.container.getItem(s.index),target))continue;s.container.setItem(s.index,copy(target));changed.add(s.container);}for(Container c:changed)c.setChanged();}
    private static boolean matches(List<Slot> slots,ItemStack[] plan){for(int i=0;i<slots.size();i++){Slot s=slots.get(i);if(!same(s.container.getItem(s.index),plan[i]))return false;}return true;}
    @SuppressWarnings("unchecked") private static Map<Object,Integer> ledgerField(BuildingTile town,String name)throws ReflectiveOperationException{return (Map<Object,Integer>)field(town,name);}
    private static void report(BuildingTile from,BuildingTile to,Map<Object,Integer> goods)throws ReflectiveOperationException{for(var e:goods.entrySet()){call(to,"addToImports",e.getKey(),e.getValue());call(from,"addToExports",e.getKey(),e.getValue());}}



    public static boolean transit(Object from,Object to,boolean swap){
        if(!(from instanceof BuildingTile a)||!(to instanceof BuildingTile b)||a==b||a.worldObj==null||a.worldObj!=b.worldObj)return false;
        try{
            if(call(b,"getStandingPos")==null||call(b,"getTownHall")==null||swap&&(call(a,"getStandingPos")==null||call(a,"getTownHall")==null))return false;
            List<Slot> aa=slots(a),bb=slots(b);Set<Container> left=Collections.newSetFromMap(new IdentityHashMap<>());for(Slot s:aa)left.add(s.container);for(Slot s:bb)if(left.contains(s.container))return false;
            ItemStack[] pa=plan(aa),pb=plan(bb);List<ItemStack> outgoingA=takeAll(aa,pa),outgoingB=swap?takeAll(bb,pb):List.of();
            if(outgoingA==null||outgoingB==null||!insertAll(bb,pb,outgoingA)||swap&&!insertAll(aa,pa,outgoingB)){
                Logger.info("[millenaire] original Inn stock relocation deferred: complete native stock does not fit");return false;
            }
            Map<Object,Integer> ma=ledger(a,outgoingA),mb=ledger(b,outgoingB);
            if(!unchanged(aa)||!unchanged(bb))return false;
            Map<Object,Integer> ia=ledgerField(a,"imported"),ea=ledgerField(a,"exported"),ib=ledgerField(b,"imported"),eb=ledgerField(b,"exported");Map<Object,Integer> ia0=new HashMap<>(ia),ea0=new HashMap<>(ea),ib0=new HashMap<>(ib),eb0=new HashMap<>(eb);
            try{write(aa,pa);write(bb,pb);if(!matches(aa,pa)||!matches(bb,pb))throw new IllegalStateException("Native Inn storage rejected planned stock");report(a,b,ma);if(swap)report(b,a,mb);}
            catch(RuntimeException|ReflectiveOperationException failure){
                try{write(aa,null);write(bb,null);ia.clear();ia.putAll(ia0);ea.clear();ea.putAll(ea0);ib.clear();ib.putAll(ib0);eb.clear();eb.putAll(eb0);}catch(RuntimeException rollback){failure.addSuppressed(rollback);}
                throw failure;
            }
            return true;
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Exact Millenaire Inn stock transfer",failure);}
    }
    static String source(byte[] raw){String n=new ClassReader(raw).getClassName();boolean verified=switch(n){
        case "MLEntityVillager"->LegacyPortalOriginCompat.sourceClass(raw,"fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de");
        case "MLTileEntityBuilding"->LegacyPortalOriginCompat.sourceClass(raw,"f3598aac3343dbb9de155f66f77275351329e19cfb009fcd973479ac9d33eefb")||LegacyPortalOriginCompat.sourceClass(raw,"a265861932ed6235ba310e13d8664775391ae36e73d8fcd4f8cf003ec1dd79dc");
        default->false;};return verified?n:null;
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean aload(AbstractInsnNode i,int n){return i instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==n;}
    static byte[] remapVerified(byte[] raw,String source){if(source==null)return raw;ClassReader reader=new ClassReader(raw);if(!source.equals(reader.getClassName()))return raw;ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        if(source.equals("MLEntityVillager")){
            for(MethodNode m:node.methods)if(m.name.equals("foreignMerchantNightAction")&&m.desc.equals("()Z"))for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"java/util/HashMap","containsKey","(Ljava/lang/Object;)Z")){
                AbstractInsnNode key=prior(i),map=prior(key),actor=prior(map),branch=next(i);if(!aload(key,3)||!aload(actor,0)||!(map instanceof FieldInsnNode f)||!f.owner.equals(source)||!f.name.equals("inventory")||!(branch instanceof JumpInsnNode jump)||jump.getOpcode()!=IFEQ)return raw;
                InsnList check=new InsnList();check.add(new VarInsnNode(ALOAD,0));check.add(new VarInsnNode(ALOAD,3));check.add(new FieldInsnNode(GETFIELD,"MLEntityVillager$InvItem","id","I"));check.add(new VarInsnNode(ALOAD,3));check.add(new FieldInsnNode(GETFIELD,"MLEntityVillager$InvItem","meta","I"));check.add(new MethodInsnNode(INVOKEVIRTUAL,source,"countInv","(II)I",false));m.instructions.insertBefore(actor,check);m.instructions.remove(actor);m.instructions.remove(map);m.instructions.remove(key);m.instructions.remove(i);m.instructions.set(branch,new JumpInsnNode(IFLE,jump.label));modified++;
            }
            if(modified!=1)return raw;
        }else if(source.equals("MLTileEntityBuilding")){
            for(MethodNode m:node.methods)if((m.name.equals("moveMerchant")||m.name.equals("swapMerchants"))&&m.desc.equals("(LMLTileEntityBuilding;)V")){
                boolean swap=m.name.equals("swapMerchants");AbstractInsnNode first=null,end=null;int stores=0;
                for(AbstractInsnNode i:m.instructions.toArray()){
                    if(first==null&&call(i,"java/util/HashMap","keySet","()Ljava/util/Set;"))first=prior(i);
                    if(first!=null&&call(i,source,"storeGoods","(III)I"))stores++;
                    if(first!=null&&call(i,source,"transferVillager","(LMLEntityVillager;LMLTileEntityBuilding;)V")){end=prior(prior(prior(i)));break;}
                }
                if(first==null||end==null||!aload(first,swap?4:2)||!aload(end,0)||stores!=(swap?2:1)||!m.tryCatchBlocks.isEmpty())return raw;
                InsnList guard=new InsnList();LabelNode proceed=new LabelNode();guard.add(new VarInsnNode(ALOAD,0));guard.add(new VarInsnNode(ALOAD,1));guard.add(new InsnNode(swap?ICONST_1:ICONST_0));guard.add(new MethodInsnNode(INVOKESTATIC,SELF,"transit","(Ljava/lang/Object;Ljava/lang/Object;Z)Z",false));guard.add(new JumpInsnNode(IFNE,proceed));guard.add(new InsnNode(RETURN));guard.add(proceed);
                guard.add(swap?new FrameNode(F_APPEND,2,new Object[]{"java/util/HashMap","java/util/HashMap"},0,null):new FrameNode(F_SAME,0,null,0,null));m.instructions.insertBefore(first,guard);
                for(AbstractInsnNode i=first;i!=end;){AbstractInsnNode n=i.getNext();m.instructions.remove(i);i=n;}
                if(m.localVariables!=null)m.localVariables.clear();modified++;
            }
            if(modified!=2)return raw;
        }else return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+source+" merchant lifecycle/stock transport correction");return writer.toByteArray();
    }
}
