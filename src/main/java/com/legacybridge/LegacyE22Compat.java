package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.InventoryPlayer;
import net.minecraft.src.ItemStack;

                                                                        
                                                                             
public final class LegacyE22Compat {
    private LegacyE22Compat() {}
    public static boolean workbenchDrop(Player player){
        if(!active()||player==null)return true;
        try{var type=Class.forName("mod_2by2",false,LegacyClassLoader.sharedOrNull());if(!type.getField("EXTRAS_WORKBENCH_REQAXE").getBoolean(null))return true;
            var stack=player.inventory.getCurrentItem();if(stack==null)return false;
            if(stack.getItem() instanceof net.minecraft.core.item.tool.ItemToolAxe)return true;
            var legacy=net.minecraft.src.ItemStack.of(stack).getItem();return legacy instanceof net.minecraft.src.ItemAxe||legacy!=null&&legacy.getClass().getName().equals("E22_ItemHatchet");
        }catch(ReflectiveOperationException|LinkageError failure){return true;}
    }
                                                                        
                                                                             
    public static Object liveGrenade(Player player,int slot,net.minecraft.src.ItemStack stack){
        if(!active()||player==null||stack==null||stack.getItem()==null||!stack.getItem().getClass().getName().equals("E22_ItemGrenadeLit"))return null;
        try{var type=Class.forName("E22_ItemGrenadeLit",false,LegacyClassLoader.sharedOrNull());var list=(java.util.List<?>)type.getField("liveGrenadeList").get(null);for(Object live:list){var c=live.getClass();var owner=c.getField("player");var index=c.getField("slot");var stored=c.getField("stack");owner.setAccessible(true);index.setAccessible(true);stored.setAccessible(true);
            if(owner.get(live)==player&&index.getInt(live)==slot){stored.set(live,stack);return live;}}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[E22] original live-item link "+failure);}
        return null;
    }
    public static boolean spear(net.minecraft.core.item.ItemStack stack){
        if(!active()||stack==null)return false;
        var item=net.minecraft.src.ItemStack.of(stack).getItem();return item!=null&&item.getClass().getName().equals("RC_ItemSpear")&&BridgeRuntime.ownerOfClass("RC_ItemSpear")==BridgeRuntime.ownerOfClass("mod_Rangecraft");
    }
    public static int spearDamage(Player p,net.minecraft.core.item.ItemStack stack,net.minecraft.core.entity.Entity target){
        if(!spear(stack))return stack.getDamageVsEntity(target);
        double range=p.distanceTo(target);
        double reach=Math.max(p.getGamemode().getEntityReachDistance(),3.5);
                                                                        
                                                                   
        if(range>reach+Math.max(target.bbWidth,.5f)+.5)return 0;
        try{Object item=net.minecraft.src.ItemStack.of(stack).getItem();return ((Number)item.getClass().getMethod("getDamageVsEntityWithRange",net.minecraft.core.entity.Entity.class,double.class).invoke(item,target,range)).intValue();}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[E22] original spear damage "+failure);return 0;}
    }
    public interface AttackAccess{boolean lb$e22Attack(net.minecraft.core.entity.Entity attacker,int damage,float power,boolean timeout);}
    public static boolean attack(net.minecraft.core.entity.Entity attacker,net.minecraft.core.entity.Mob mob,int damage,float power,boolean timeout){
        return mob instanceof AttackAccess access&&access.lb$e22Attack(attacker,damage,power,timeout);
    }
    public interface Access { InventoryPlayer lb$e22Inventory(); void lb$e22Inventory(InventoryPlayer inventory); net.minecraft.src.Container lb$e22Container(); void lb$e22Container(net.minecraft.src.Container container); }
                                                                           
                                                                                
    public static net.minecraft.core.item.Item nativeStock(net.minecraft.src.Item shim){
        if(shim==null||!active())return null;
        int id=shim.legacyId;
        String c=shim.getClass().getName();
        boolean exact=switch(c){
            case "E22_ItemArmorHS"->id>=298&&id<=317;
            case "E22_ItemArrow"->id==262;
            case "E22_ItemAmmo"->id==339;
            case "RC_ItemBow"->id==261;
            case "RC_ItemBrick"->id==336;
            case "RC_ItemSnowball"->id==332;
            case "RC_ItemEgg"->id==344;
            case "RC_ItemSlimeBall"->id==341;
            case "RC_ItemFlint"->id==318;
            case "RC_ItemClay"->id==337;
            default->false;
        };
        if(!exact||BridgeRuntime.ownerOfClass(c)!=BridgeRuntime.ownerOfClass("mod_ExpandInv"))return null;
        Object actual=VanillaItems.byLegacyId(id);
        return actual instanceof net.minecraft.core.item.Item item?item:null;
    }
    public static net.minecraft.src.Item stockCallback(net.minecraft.core.item.Item target){
        if(target==null||!active())return null;int id=VanillaItems.legacyIdOf(target);if(id<0)return null;
        Object candidate=LegacyIdMap.itemById("2by2",id);
        if(candidate==null)candidate=LegacyIdMap.itemById(id);
        if(candidate instanceof net.minecraft.src.Item shim&&nativeStock(shim)==target){
            net.minecraft.src.Item.itemsList[id]=shim;return shim;
        }
        return null;
    }
    public static void closeGrillScreen(Player player){
        if(player==null)return;
                                                                        
                                                                              
        LegacyGuiBridge.displayGuiScreen(null);
        player.containerMenu=player.inventoryMenu;
    }
    public static boolean isFood(Object item){
        if(item instanceof net.minecraft.src.Item shim){var nativeItem=shim.toCore();return shim instanceof net.minecraft.src.ItemFood||nativeItem instanceof net.minecraft.core.item.ItemFood;}
        return item instanceof net.minecraft.core.item.ItemFood;
    }
    public static boolean active() { return BridgeRuntime.ownerOfClass("mod_ExpandInv")!=null; }
    public static net.minecraft.src.Container container(Player p){
        if(!active()||!(p instanceof Access a))return null;
        if(a.lb$e22Container()!=null)return a.lb$e22Container();
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");if(owner==null)return null;
        BridgeRuntime.pushOwner(owner);
        try{
            ClassLoader l=LegacyClassLoader.sharedOrNull();
            var c=(net.minecraft.src.Container)Class.forName("LegacyE22ContainerPlayer",true,l).getConstructor(InventoryPlayer.class).newInstance(InventoryPlayer.viewOf(p));
            a.lb$e22Container(c);
            Class.forName("EI_ItemPack",true,l).getMethod("OnPackChange",Player.class).invoke(null,p);
            c.getClass().getField("needsPackUpdate").setBoolean(c,false);
            return c;
        }catch(ReflectiveOperationException|LinkageError e){a.lb$e22Container(null);throw new IllegalStateException("Original E22 inventory",e);}
        finally{BridgeRuntime.popOwner();}
    }
    public static void tick(Player p){
                                                                         
                                                                        
                                                                           
                                                         
        initializeOnPickup(p);
        if(!active()||!(p instanceof Access a)||a.lb$e22Container()==null)return;
        try{a.lb$e22Container().getClass().getMethod("onUpdate",Player.class).invoke(a.lb$e22Container(),p);}
        catch(ReflectiveOperationException e){if(p.tickCount%100==0)Logger.warn("[E22] original pack update "+e);}
    }
    private static boolean reportedInit;
    public static int enabledSlots(Player p){
        if(p==null||!active()||p.getGamemode()==net.minecraft.core.player.gamemode.Gamemodes.CREATIVE||!(p instanceof Access a)||a.lb$e22Inventory()==null)return 36;
        return Math.max(9,Math.min(36,a.lb$e22Inventory().enabledInventory));
    }
    public static void initializeOnPickup(Player p){
        if(p==null||p.world==null||p.world.isClientSide||!active()||p.getGamemode()==net.minecraft.core.player.gamemode.Gamemodes.CREATIVE||!(p instanceof Access a)||a.lb$e22Container()!=null)return;
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");
        if(owner==null||owner.baseMods.stream().noneMatch(o->o.getClass().getName().equals("mod_ExpandInv")))return;
        try{container(p);}catch(RuntimeException|LinkageError failure){if(!reportedInit){reportedInit=true;Logger.warn("[E22] original inventory first use: "+failure);}}
    }
                                                                                     
    public static void onPickup(Player p,net.minecraft.core.item.ItemStack incoming){
        initializeOnPickup(p);
        if(p==null||p.world==null||p.world.isClientSide||!active()||!(p instanceof Access a)||a.lb$e22Container()==null||incoming==null||incoming.stackSize<=0)return;
        try{
            var c=a.lb$e22Container();c.getClass().getMethod("onItemPickUp",Player.class).invoke(c,p);
            var view=ItemStack.of(incoming);var item=view.getItem();
            var ammoClass=Class.forName("E22_ItemAmmo",false,LegacyClassLoader.sharedOrNull());
            if(!ammoClass.isInstance(item)||!ammoClass.getField("canAutoLoad").getBoolean(item))return;
            var inv=InventoryPlayer.viewOf(p);var old=inv.specialInventory[InventoryPlayer.AMMOPOS];
            if(old!=null&&(old.getItem()!=item||old.getItemDamage()!=view.getItemDamage()))return;
            int can=Math.min(incoming.stackSize,incoming.getMaxStackSize()-(old==null?0:old.stackSize));
            if(can<=0)return;
            if(old==null){var copy=view.copy();copy.stackSize=can;inv.specialInventory[InventoryPlayer.AMMOPOS]=copy;}
            else old.stackSize+=can;
            incoming.stackSize-=can;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(!reportedInit){reportedInit=true;Logger.warn("[E22] original pickup callback "+failure);}}
    }
    public static boolean isTrunk(net.minecraft.core.block.Block<?> b){
        if(b==null||!active())return false;
        int id=LegacyIdMap.legacyBlockId(b);
        return id!=17&&id>=0&&net.minecraft.src.Block.trunkList.contains(id);
    }
    public static void markAdjacentLeaves(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos){
        if(world.isClientSide)return;
        var a=new net.minecraft.core.world.pos.TilePos(pos.x()-2,pos.y()-2,pos.z()-2);
        var b=new net.minecraft.core.world.pos.TilePos(pos.x()+2,pos.y()+2,pos.z()+2);
        if(!world.areBlocksLoaded(a,b))return;
        for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){
            var p=new net.minecraft.core.world.pos.TilePos(pos.x()+x,pos.y()+y,pos.z()+z);
            var leaf=world.getBlockType(p);if(leaf==null||!(leaf.getLogic() instanceof net.minecraft.core.block.BlockLogicLeavesBase))continue;
            int data=world.getBlockData(p);if(!net.minecraft.core.block.BlockLogicLeavesBase.isPermanent(data))world.setBlockData(p,net.minecraft.core.block.BlockLogicLeavesBase.setDecaying(data,true));
        }
    }
    public static void write(Player player,CompoundTag nbt) {
        if(!active() || !(player instanceof Access a) || a.lb$e22Inventory()==null)return;
        ListTag extras=new ListTag();
        InventoryPlayer inv=a.lb$e22Inventory();
        for(int i=0;i<5;i++) {
            ItemStack stack=inv.specialInventory[i]; if(stack==null||stack.stackSize<=0)continue;
            CompoundTag e=new CompoundTag(); e.putByte("Slot",(byte)(200+i)); stack.writeToNBT(e); extras.addTag(e);
        }
        nbt.putList("LegacyE22Equipment",extras);
        nbt.putInt("LegacyE22EnabledSlots",inv.enabledInventory);
        if(a.lb$e22Container()!=null)try{nbt.putList("LegacyE22Pack",(ListTag)a.lb$e22Container().getClass().getMethod("writeToNBT",ListTag.class).invoke(a.lb$e22Container(),new ListTag()));}catch(ReflectiveOperationException e){Logger.warn("[E22] pack write "+e);}
    }
    public static void read(Player player,CompoundTag nbt) {
        if(!active()||!nbt.containsKey("LegacyE22Equipment"))return;
        InventoryPlayer inv=InventoryPlayer.viewOf(player);
        java.util.Arrays.fill(inv.specialInventory,null);
        ListTag entries=nbt.getList("LegacyE22Equipment");
        for(int i=0;i<entries.tagCount();i++) if(entries.tagAt(i) instanceof CompoundTag e) {
            int slot=(e.getByte("Slot")&255)-200;
            if(slot>=0&&slot<5) {ItemStack st=new ItemStack(e);if(st.stackSize>0&&st.getItem()!=null)inv.specialInventory[slot]=st;}
        }
        inv.enabledInventory=Math.max(9,Math.min(36,nbt.getIntegerOrDefault("LegacyE22EnabledSlots",36)));
        if(nbt.containsKey("LegacyE22Pack"))try{var c=container(player);if(c!=null)c.getClass().getMethod("readFromNBT",ListTag.class).invoke(c,nbt.getList("LegacyE22Pack"));}catch(ReflectiveOperationException|RuntimeException e){Logger.warn("[E22] pack read "+e);}
    }
    public static void drop(Player player) {
        if(!active()||player.world.isClientSide||!(player instanceof Access a)||a.lb$e22Inventory()==null)return;
        InventoryPlayer inv=a.lb$e22Inventory();
        if(a.lb$e22Container()!=null)try{
            var c=a.lb$e22Container();
            c.getClass().getMethod("onPlayerDead",Player.class).invoke(c,player);
            Object pack=c.getClass().getField("currentContPack").get(c);
            if(pack!=null)pack.getClass().getMethod("dropItems",Player.class).invoke(pack,player);
            c.onCraftGuiClosed(player);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[E22] original pack death "+e);}
        for(int i=0;i<5;i++) {
            ItemStack s=inv.specialInventory[i];inv.specialInventory[i]=null;
            if(s!=null&&s.stackSize>0&&s.toCore()!=null)player.dropItem(s.toCore(),true);
        }
    }
}
