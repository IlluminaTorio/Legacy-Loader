package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.MillenaireBlocks.BuildingTile;
import java.lang.reflect.*;
import java.util.*;




public final class LegacyMillenaireMaterials {
 private static final String NBT="LegacyBridgeMillenaireConstructionMaterials";
 private static final int LIMIT=4096;
 private record Demand(int id,int meta) implements Comparable<Demand>{
  @Override public int compareTo(Demand d){int a=Boolean.compare(meta<0,d.meta<0);if(a!=0)return a;a=Integer.compare(id,d.id);return a!=0?a:Integer.compare(meta,d.meta);}
 }
 public static final class Receipt {final Demand demand;final ItemStack stack;Receipt(Demand d,ItemStack s){demand=d;stack=s;}}
 public static final class Reservation {final String location;final String costs;final List<Receipt> receipts;Reservation(String l,String c,List<Receipt> r){location=l;costs=c;receipts=r;}}
 private record Slot(Container container,int index,ItemStack stack){}
 private record Portion(Slot slot,Demand demand,int amount){}
 private record Allocation(List<Portion> portions,boolean usedAlias){}
 private LegacyMillenaireMaterials(){}
 private static Object field(Object o,String n)throws ReflectiveOperationException {for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(n);}
 private static Object call(Object o,String n,Object... args)throws ReflectiveOperationException {for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods()){if(!m.getName().equals(n)||m.getParameterCount()!=args.length)continue;try{m.setAccessible(true);return m.invoke(o,args);}catch(IllegalArgumentException ignored){}}throw new NoSuchMethodException(o.getClass().getName()+"."+n);}
 private static int integer(Object o,String n)throws ReflectiveOperationException{return ((Number)field(o,n)).intValue();}
 private static final Set<String> LOGS=Set.of("LOG_CHERRY","LOG_EUCALYPTUS","LOG_PALM");
 private static final Set<String> COBBLES=Set.of("COBBLE_BASALT","COBBLE_GRANITE","COBBLE_LIMESTONE");
 private static final Set<String> STONES=Set.of("BASALT","GRANITE","LIMESTONE");
 private static Set<Block<?>> blocks(Set<String> names){Set<Block<?>> out=Collections.newSetFromMap(new IdentityHashMap<>());for(String n:names)try{Object b=Blocks.class.getField(n).get(null);if(b instanceof Block<?> block)out.add(block);}catch(ReflectiveOperationException ignored){}return out;}
 private static final class NativeBlocks {static final Set<Block<?>> LOG=blocks(LOGS),COBBLE=blocks(COBBLES),STONE=blocks(STONES);}
 private static boolean alias(ItemStack s,Demand d){
  if(s==null||s.stackSize<=0||s.getMetadata()!=0||!(s.getItem() instanceof ItemBlock<?> i))return false;
  var b=i.getBlock();
  return d.id==17&&d.meta==-1&&NativeBlocks.LOG.contains(b)||d.id==4&&d.meta==0&&NativeBlocks.COBBLE.contains(b)||d.id==1&&d.meta==0&&NativeBlocks.STONE.contains(b);
 }


 public static int tradeId(net.minecraft.src.ItemStack legacy){
  if(legacy==null)return -1;var core=legacy.toCore();
  if(core!=null&&core.getItem() instanceof ItemBlock<?> item){var b=item.getBlock();if(NativeBlocks.LOG.contains(b)||NativeBlocks.STONE.contains(b)||NativeBlocks.COBBLE.contains(b))return -1;}
  return legacy.itemID;
 }
 static boolean mapped(ItemStack s){
  if(s==null||s.stackSize<=0)return false;var item=s.getItem();
  if(LegacyVanillaVariants.itemFamily(item)>0||LegacyIdMap.legacyItemId(item)>=0)return true;
  if(item instanceof ItemBlock<?> b){var block=b.getBlock();int id=LegacyIdMap.legacyBlockId(block);return VanillaBlocks.legacyIdOf(block)>0||LegacyIdMap.blockHandleById(id)==block;}
  return false;
 }
 private static boolean exact(ItemStack s,Demand d){if(!mapped(s))return false;var o=net.minecraft.src.ItemStack.of(s);return o!=null&&o.itemID==d.id&&(d.meta==-1||o.itemDamage==d.meta);}
 private static TreeMap<Demand,Integer> costs(Object plan)throws ReflectiveOperationException {TreeMap<Demand,Integer> out=new TreeMap<>();if(plan==null)return out;for(var e:((Map<?,?>)field(plan,"resCost")).entrySet()){int q=((Number)e.getValue()).intValue();if(q>0)out.merge(new Demand(integer(e.getKey(),"id"),integer(e.getKey(),"meta")),q,Math::addExact);}return out;}
 private static String key(TreeMap<Demand,Integer> d){return d.toString();}
 private static String location(BuildingTile town)throws ReflectiveOperationException{Object l=field(town,"buildingLocationIP");return l==null?null:String.valueOf(l);}
 private static TilePos pos(Object o)throws ReflectiveOperationException{return new TilePos(((Number)call(o,"getiX")).intValue(),((Number)call(o,"getiY")).intValue(),((Number)call(o,"getiZ")).intValue());}
 private static List<Slot> slots(BuildingTile town,boolean furnaces)throws ReflectiveOperationException {
  List<Slot> out=new ArrayList<>();Set<Container> seen=Collections.newSetFromMap(new IdentityHashMap<>());append(out,seen,town,false);
  if(town.worldObj==null)return out;
  for(Object point:(Collection<?>)field(town,"chests")){TileEntity te=town.worldObj.getTileEntity(pos(point));if(te instanceof Container c)append(out,seen,c,false);}
  if(furnaces)for(Object point:(Collection<?>)field(town,"furnaces")){TileEntity te=town.worldObj.getTileEntity(pos(point));if(te instanceof Container c)append(out,seen,c,true);}
  return out;
 }
 private static void append(List<Slot> out,Set<Container> seen,Container c,boolean furnace){if(!seen.add(c))return;int n=c.getContainerSize();if(furnace){if(n>2)out.add(new Slot(c,2,c.getItem(2)));return;}for(int i=0;i<n;i++)out.add(new Slot(c,i,c.getItem(i)));}
 private static boolean same(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData()==null?null:a.getData().getValue(),b.getData()==null?null:b.getData().getValue());}

 private static Allocation allocate(BuildingTile town,TreeMap<Demand,Integer> wants)throws ReflectiveOperationException {
  var stock=slots(town,true);int[] remaining=new int[stock.size()];for(int i=0;i<remaining.length;i++)remaining[i]=stock.get(i).stack==null?0:Math.max(0,stock.get(i).stack.stackSize);
  List<Portion> portions=new ArrayList<>();boolean aliased=false;
  for(var d:wants.entrySet()){
   int left=d.getValue();for(int phase=0;phase<2&&left>0;phase++)for(int i=0;i<remaining.length&&left>0;i++){
    Slot s=stock.get(i);if(remaining[i]<=0||!(phase==0?exact(s.stack,d.getKey()):!exact(s.stack,d.getKey())&&alias(s.stack,d.getKey())))continue;
    int n=Math.min(left,remaining[i]);portions.add(new Portion(s,d.getKey(),n));remaining[i]-=n;left-=n;if(phase==1)aliased=true;
   }
   if(left>0)return null;
  }
  return new Allocation(portions,aliased);
 }
 private static boolean reservationFor(BuildingTile town,TreeMap<Demand,Integer> costs)throws ReflectiveOperationException{var r=town.lb$constructionReservation;return r!=null&&Objects.equals(r.location,location(town))&&r.costs.equals(key(costs));}
 public static boolean canAfford(Object object,Object plan,boolean afterGoal)throws ReflectiveOperationException {
  BuildingTile town=(BuildingTile)object;var demands=costs(plan);synchronized(town){
   if(!afterGoal&&reservationFor(town,demands))return true;
   if(afterGoal){var prior=costs(call(town,"getCurrentGoalBuildingPlan"));if(!reservationFor(town,prior))prior.forEach((k,v)->demands.merge(k,v,Math::addExact));}
   return allocate(town,demands)!=null;
  }
 }

 public static int takeOriginal(Object worker,Object building,int id,int meta,int count)throws ReflectiveOperationException {
  int total=0;
  if(id==17&&meta==-1){for(int species=0;species<3&&total<count;species++){int n=((Number)call(building,"takeGoods",17,species,count-total)).intValue();if(n>0){call(worker,"addToInv",17,species,n);total+=n;}}return total;}
  int n=((Number)call(building,"takeGoods",id,meta,count)).intValue();if(n>0)call(worker,"addToInv",id,meta,n);return n;
 }


 public static boolean reserve(Object worker)throws ReflectiveOperationException {return reserve(worker,false);}


 public static boolean reserveExactProject(Object worker)throws ReflectiveOperationException{return reserve(worker,true);}
 private static boolean reserve(Object worker,boolean exactProject)throws ReflectiveOperationException {
  Object o=call(worker,"getTownHall");if(!(o instanceof BuildingTile town))return true;Object plan=call(town,"getCurrentBuildingPlan");if(plan==null)return true;
  synchronized(town){var wants=costs(plan);String loc=location(town);if(loc==null)return true;
   if(reservationFor(town,wants))return true;
   if(town.lb$constructionReservation!=null){refund(town);if(town.lb$constructionReservation!=null)return false;}
   Allocation a=allocate(town,wants);boolean wildcard=wants.keySet().stream().anyMatch(d->d.id==17&&d.meta==-1);
   if(a==null)return exactProject&&!wildcard&&resumeLegacyCarried(worker,town,wants,loc);
   if(!exactProject&&!wildcard&&!a.usedAlias){for(var e:wants.entrySet())takeOriginal(worker,town,e.getKey().id,e.getKey().meta,e.getValue());return true;}
   List<Receipt> received=new ArrayList<>();town.lb$constructionReservation=new Reservation(loc,key(wants),received);
   try{
    for(Portion part:a.portions){Slot s=part.slot;ItemStack now=s.container.getItem(s.index);if(!same(now,s.stack)||now.stackSize<part.amount)throw new IllegalStateException("Construction input changed during reservation");
     ItemStack removed=s.container.removeItem(s.index,part.amount);if(removed!=null&&removed.stackSize>0)received.add(new Receipt(part.demand,removed));
     if(removed==null||removed.stackSize!=part.amount||!same(removed,s.stack))throw new IllegalStateException("Native construction inventory removal mismatch");
     if(s.container instanceof TileEntity tile)tile.setChanged();
    }
    town.setChanged();Logger.info("[millenaire-materials] reserved actual native stacks for "+loc+": "+received.size()+" portions");return true;
   }catch(RuntimeException failure){Logger.warn("[millenaire-materials] Reservation interrupted; refunding actual native stack identities: "+failure);refund(town);return false;}
  }
 }



 private static boolean resumeLegacyCarried(Object worker,BuildingTile town,TreeMap<Demand,Integer> wants,String loc)throws ReflectiveOperationException {
  List<Receipt> prepared=new ArrayList<>();
  for(var e:wants.entrySet()){
   Demand d=e.getKey();if(d.meta<0||((Number)call(worker,"countInv",d.id,d.meta)).intValue()<e.getValue())return false;
   int remaining=e.getValue();while(remaining>0){
    var stack=new net.minecraft.src.ItemStack(d.id,1,d.meta).toCore();if(stack==null||!exact(stack,d))return false;
    int amount=Math.min(remaining,stack.getMaxStackSize());if(amount<=0)return false;stack.stackSize=amount;prepared.add(new Receipt(d,stack));remaining-=amount;
   }
  }
  TreeMap<Demand,Integer> debited=new TreeMap<>();
  try{
   for(var e:wants.entrySet()){Demand d=e.getKey();int quantity=((Number)call(worker,"takeFromInv",d.id,d.meta,e.getValue())).intValue();if(quantity>0)debited.put(d,quantity);if(quantity!=e.getValue())throw new IllegalStateException("Legacy builder inventory changed during exact project migration");}
   town.lb$constructionReservation=new Reservation(loc,key(wants),prepared);town.setChanged();Logger.info("[millenaire-materials] migrated already-paid exact source builder inventory to its current project");return true;
  }catch(ReflectiveOperationException|RuntimeException failure){
   for(var e:debited.entrySet()){Demand d=e.getKey();call(worker,"addToInv",d.id,d.meta,e.getValue());}
   town.lb$constructionReservation=null;Logger.warn("[millenaire-materials] Legacy builder migration refunded after interruption: "+failure);return false;
  }
 }

 public static int consume(Object worker,int id,int meta,int amount)throws ReflectiveOperationException {
  Object o=call(worker,"getTownHall");if(!(o instanceof BuildingTile town))return ((Number)call(worker,"takeFromInv",id,meta,amount)).intValue();
  synchronized(town){var r=town.lb$constructionReservation;if(r==null||!Objects.equals(r.location,location(town)))return ((Number)call(worker,"takeFromInv",id,meta,amount)).intValue();
   int left=amount;Demand demand=new Demand(id,meta);for(Receipt e:r.receipts){if(left==0)break;if(!demand.equals(e.demand)||e.stack.stackSize<=0)continue;int n=Math.min(left,e.stack.stackSize);e.stack.stackSize-=n;left-=n;}
   town.setChanged();if(left!=0)Logger.warn("[millenaire-materials] Incomplete native construction receipt "+demand+" missing "+left);
   return amount-left;
  }
 }
 public static void finish(Object worker){try{Object o=call(worker,"getTownHall");if(o instanceof BuildingTile town&&field(town,"bblocks")==null){synchronized(town){var r=town.lb$constructionReservation;if(r==null)return;if(r.receipts.stream().anyMatch(e->e.stack.stackSize>0)){Logger.warn("[millenaire-materials] Unused native construction receipts returned");refund(town);}else{town.lb$constructionReservation=null;town.setChanged();}}}}catch(ReflectiveOperationException e){Logger.warn("[millenaire-materials] Finish reservation lookup failed: "+e);}}

 public static void tick(Object o){if(!(o instanceof BuildingTile town)||town.lb$constructionReservation==null)return;try{synchronized(town){var r=town.lb$constructionReservation;if(r!=null&&!Objects.equals(r.location,location(town)))refund(town);}}catch(ReflectiveOperationException e){Logger.warn("[millenaire-materials] Refund lookup failed: "+e);}}
 private static void refund(BuildingTile town)throws ReflectiveOperationException {
  var r=town.lb$constructionReservation;if(r==null)return;
  for(Receipt receipt:r.receipts){ItemStack st=receipt.stack;if(st.stackSize<=0)continue;
   for(int phase=0;phase<2&&st.stackSize>0;phase++)for(Slot target:slots(town,false)){
    if(st.stackSize<=0)break;ItemStack old=target.container.getItem(target.index);
    if(phase==0&&same(st,old)){int n=Math.min(st.stackSize,Math.max(0,old.getMaxStackSize()-old.stackSize));if(n==0)continue;old.stackSize+=n;st.stackSize-=n;target.container.setItem(target.index,old);}
    else if(phase==1&&old==null){int n=Math.min(st.stackSize,st.getMaxStackSize());ItemStack value=st.copy();value.stackSize=n;target.container.setItem(target.index,value);st.stackSize-=n;}
    else continue;if(target.container instanceof TileEntity tile)tile.setChanged();
   }
  }
  if(r.receipts.stream().noneMatch(e->e.stack.stackSize>0)){town.lb$constructionReservation=null;Logger.info("[millenaire-materials] Returned exact cancelled construction materials");}
  town.setChanged();
 }

 public static int countForBuild(Object object,int id,int meta)throws ReflectiveOperationException {
  BuildingTile town=(BuildingTile)object;Demand d=new Demand(id,meta);int n=0;synchronized(town){for(Slot s:slots(town,true)){if(exact(s.stack,d)||alias(s.stack,d))n+=s.stack.stackSize;}
   var r=town.lb$constructionReservation;if(r!=null&&Objects.equals(r.location,location(town)))for(Receipt e:r.receipts)if(e.demand.equals(d))n+=e.stack.stackSize;
  }return n;
 }

 public static HashMap<Object,Integer> exactChestContents(Object object)throws ReflectiveOperationException {
  BuildingTile town=(BuildingTile)object;HashMap<Object,Integer> out=new HashMap<>();Class<?> inv=Class.forName("MLEntityVillager$InvItem",true,town.getClass().getClassLoader());Constructor<?> c=inv.getConstructor(int.class,int.class);
  for(Slot slot:slots(town,false)){ItemStack s=slot.stack;if(s==null||s.stackSize<=0)continue;if(!mapped(s))continue;
   var old=net.minecraft.src.ItemStack.of(s);if(old==null)continue;Object k=c.newInstance(old.itemID,Math.max(0,old.itemDamage));out.merge(k,s.stackSize,Integer::sum);
  }return out;
 }


 public record Offer(Block<?> block,int id,int meta,int price,int owned,int needed){}
 private static TreeMap<Demand,Integer> unmet(BuildingTile town)throws ReflectiveOperationException {
  Object active=call(town,"getCurrentBuildingPlan"),goal=call(town,"getCurrentGoalBuildingPlan");var wants=costs(active);
  if(reservationFor(town,wants))wants.clear();
  if(goal!=null&&goal!=active)costs(goal).forEach((k,v)->wants.merge(k,v,Math::addExact));
  var stock=slots(town,true);int[] remaining=new int[stock.size()];for(int i=0;i<remaining.length;i++)remaining[i]=stock.get(i).stack==null?0:Math.max(0,stock.get(i).stack.stackSize);
  TreeMap<Demand,Integer> out=new TreeMap<>();for(var d:wants.entrySet()){
   int left=d.getValue();for(int phase=0;phase<2&&left>0;phase++)for(int i=0;i<remaining.length&&left>0;i++){
    Slot slot=stock.get(i);if(remaining[i]<=0||!(phase==0?exact(slot.stack,d.getKey()):!exact(slot.stack,d.getKey())&&alias(slot.stack,d.getKey())))continue;
    int n=Math.min(left,remaining[i]);remaining[i]-=n;left-=n;
   }if(left>0)out.put(d.getKey(),left);
  }return out;
 }
 private static int owned(net.minecraft.core.entity.player.Player player,Block<?> block){int n=0;for(ItemStack s:player.inventory.mainInventory)if(s!=null&&s.getItem()==block.asItem()&&s.getMetadata()==0)n+=s.stackSize;return n;}
 private static void addOffers(List<Offer> out,net.minecraft.core.entity.player.Player player,Map<Demand,Integer> needed,Map<Demand,Integer> prices,Set<Block<?>> blocks,Demand demand){
  int price=prices.getOrDefault(new Demand(demand.id,0),0);if(price<=0)return;
  blocks.stream().sorted(Comparator.comparing(b->b.asItem().namespaceID.toString())).forEach(b->out.add(new Offer(b,demand.id,demand.meta,price,owned(player,b),needed.getOrDefault(demand,0))));
 }
 public static List<Offer> offers(Object building,net.minecraft.core.entity.player.Player player)throws ReflectiveOperationException {
  if(!(building instanceof BuildingTile town)||player==null||call(town,"getTownHall")!=town||!Boolean.TRUE.equals(field(town,"isTownhall")))return List.of();
  Object goods=call(town,"getBuyingGoods");if(!(goods instanceof Collection<?> list))return List.of();Map<Demand,Integer> prices=new HashMap<>();
  for(Object good:list){Object item=field(good,"item");int id=integer(item,"id"),meta=integer(item,"meta");if(meta==0&&(id==17||id==4||id==1)){int price=((Number)call(good,"getBuyingPrice",town)).intValue();if(price>0)prices.put(new Demand(id,0),price);}}
  synchronized(town){var needed=unmet(town);List<Offer> out=new ArrayList<>();addOffers(out,player,needed,prices,NativeBlocks.LOG,new Demand(17,-1));addOffers(out,player,needed,prices,NativeBlocks.COBBLE,new Demand(4,0));addOffers(out,player,needed,prices,NativeBlocks.STONE,new Demand(1,0));return out;}
 }
 private static Object callStatic(Class<?> c,String n,Object... args)throws ReflectiveOperationException {for(Method m:c.getDeclaredMethods()){if(!m.getName().equals(n)||!Modifier.isStatic(m.getModifiers())||m.getParameterCount()!=args.length)continue;try{m.setAccessible(true);return m.invoke(null,args);}catch(IllegalArgumentException ignored){}}throw new NoSuchMethodException(c.getName()+"."+n);}
 private static ItemStack copy(ItemStack s){return s==null?null:s.copy();}
 private static void dirty(Container c){if(c instanceof TileEntity tile)tile.setChanged();}



 public static int sellNative(Object building,net.minecraft.core.entity.player.Player player,Block<?> block,int requested)throws ReflectiveOperationException {
  if(!(building instanceof BuildingTile town)||player==null||block==null||requested<=0)return 0;
  synchronized(town){Offer offer=offers(town,player).stream().filter(x->x.block==block).findFirst().orElse(null);if(offer==null)return 0;
   int wanted=Math.min(64,Math.min(requested,Math.min(offer.owned,offer.needed)));if(wanted<=0)return 0;
   var inv=player.inventory;var legacy=new net.minecraft.src.InventoryPlayer(player);Class<?> helper=Class.forName("MLHelper",true,town.getClass().getClassLoader());
   int money=((Number)callStatic(helper,"countMoney",legacy)).intValue();int reputation=integer(town,"reputation");Field rep=null;for(Class<?> c=town.getClass();c!=null;c=c.getSuperclass())try{rep=c.getDeclaredField("reputation");rep.setAccessible(true);break;}catch(NoSuchFieldException ignored){}if(rep==null)throw new NoSuchFieldException("reputation");
   ItemStack[] original=Arrays.stream(inv.mainInventory).map(LegacyMillenaireMaterials::copy).toArray(ItemStack[]::new);
   List<Slot> village=slots(town,false);Map<Slot,ItemStack> backup=new LinkedHashMap<>();int moved=0;boolean success=false;
   try{
    for(int i=0;i<inv.mainInventory.length&&moved<wanted;i++){
     ItemStack source=inv.mainInventory[i];if(source==null||source.getItem()!=block.asItem()||source.getMetadata()!=0||source.stackSize<=0)continue;
     int left=Math.min(source.stackSize,wanted-moved),start=left;
     for(int phase=0;phase<2&&left>0;phase++)for(Slot target:village){
      if(left<=0)break;ItemStack existing=target.container.getItem(target.index);int n=0;
      if(phase==0&&same(existing,source))n=Math.min(left,Math.max(0,Math.min(existing.getMaxStackSize(),target.container.getMaxStackSize())-existing.stackSize));
      else if(phase==1&&existing==null)n=Math.min(left,Math.min(source.getMaxStackSize(),target.container.getMaxStackSize()));
      if(n<=0)continue;if(!backup.containsKey(target))backup.put(target,copy(existing));
      ItemStack value=copy(existing==null?source:existing);value.stackSize=(existing==null?0:existing.stackSize)+n;target.container.setItem(target.index,value);dirty(target.container);left-=n;
     }
     int taken=start-left;if(taken>0){ItemStack value=copy(source);value.stackSize-=taken;inv.setItem(i,value.stackSize<=0?null:value);moved+=taken;}
    }
    if(moved<=0)return 0;int payout=Math.multiplyExact(moved,offer.price),nextMoney=Math.addExact(money,payout),nextRep=Math.addExact(reputation,payout);
    callStatic(helper,"changeMoney",legacy,payout);
    if(((Number)callStatic(helper,"countMoney",legacy)).intValue()!=nextMoney)throw new IllegalStateException("No room for complete original-price payment");
    rep.setInt(town,nextRep);town.setChanged();inv.setChanged();success=true;Logger.info("[millenaire-materials] Native construction sale "+block.asItem().namespaceID+" x"+moved+" for "+payout+" deniers");return moved;
   }catch(RuntimeException|ReflectiveOperationException failure){Logger.warn("[millenaire-materials] Native sale rolled back: "+failure);return 0;}
   finally{if(!success){for(var e:backup.entrySet()){e.getKey().container.setItem(e.getKey().index,copy(e.getValue()));dirty(e.getKey().container);}for(int i=0;i<original.length;i++)inv.setItem(i,copy(original[i]));rep.setInt(town,reputation);town.setChanged();inv.setChanged();}}
  }
 }

 public static void write(BuildingTile town,CompoundTag tag){synchronized(town){var r=town.lb$constructionReservation;if(r==null)return;CompoundTag data=new CompoundTag();data.putString("Location",r.location);data.putString("Costs",r.costs);ListTag list=new ListTag();for(Receipt e:r.receipts){if(e.stack.stackSize<=0)continue;CompoundTag row=new CompoundTag();row.putInt("Id",e.demand.id);row.putInt("Meta",e.demand.meta);row.putCompound("Native",net.minecraft.src.ItemStack.of(e.stack).writeToNBT(new CompoundTag()));list.addTag(row);}data.putList("Stacks",list);tag.putCompound(NBT,data);}}
 public static void read(BuildingTile town,CompoundTag tag){synchronized(town){town.lb$constructionReservation=null;if(!tag.containsKey(NBT))return;CompoundTag data=tag.getCompound(NBT);ListTag list=data.getList("Stacks");if(list.tagCount()>LIMIT)throw new IllegalStateException("Oversized Millenaire construction reservation");List<Receipt> out=new ArrayList<>();for(int i=0;i<list.tagCount();i++){if(!(list.tagAt(i) instanceof CompoundTag row))throw new IllegalStateException("Invalid construction receipt");var sh=net.minecraft.src.ItemStack.loadItemStackFromNBT(row.getCompound("Native"));ItemStack s=sh==null?null:sh.toCore();if(s==null||s.stackSize<=0)throw new IllegalStateException("Cannot restore native construction stack");out.add(new Receipt(new Demand(row.getInteger("Id"),row.getInteger("Meta")),s));}town.lb$constructionReservation=new Reservation(data.getString("Location"),data.getString("Costs"),out);}}
}
