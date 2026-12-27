package com.legacybridge.experimental;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyModContainer;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemBlock;


public final class Beta181ItemBlockBridge {
    private Beta181ItemBlockBridge() {}
    private static final java.util.Map<net.minecraft.core.item.Item,Integer> INVALID_CATALOG=java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
    private static LegacyContentRegistry.PendingBlock requireOwnedBlock(Block block, LegacyModContainer owner) {
        var pending=LegacyContentRegistry.blockOf(block);
        if(owner==null||owner.future==null||block==null||pending==null||pending.shimBlock!=block||!owner.id.equals(pending.modId)
                ||pending.legacyId<=0||pending.legacyId>=256||block.blockID!=pending.legacyId
                ||block.getClass().getClassLoader()!=owner.classLoader)
            throw new IllegalStateException("Unowned or out-of-domain experimental Beta block");
        return pending;
    }
    public static int registerAndGetConstructorId(Block block) {
        var owner=BridgeRuntime.owner(null);
        var pending=requireOwnedBlock(block,owner);
        BridgeRuntime.shimRegisterBlock(owner.classLoader,block);
        return pending.legacyId-256;
    }
    public static void verifyTypedReplacement(Block block,Item item,Class<?> sourceAtlasClass,int variantCount) {
        var owner=BridgeRuntime.owner(null);
        var pending=requireOwnedBlock(block,owner);
        var registered=LegacyContentRegistry.itemOf(item);
        if(!(item instanceof ItemBlock original)||registered==null||registered.shimItem!=item
                ||!owner.id.equals(registered.modId)||registered.legacyId!=pending.legacyId
                ||original.blockLegacyId!=pending.legacyId||item.getClass().getClassLoader()!=owner.classLoader
                ||item.getClass()==ItemBlock.class)
            throw new IllegalStateException("Experimental typed replacement did not establish exact owner identity");
        LegacyContentRegistry.bindExistingExperimentalItemBlock(block,original,owner);
        validateFiniteCatalogDomain(block,original,sourceAtlasClass,variantCount);

    }
    private static void validateFiniteCatalogDomain(Block block,ItemBlock original,Class<?> sourceAtlasClass,int count){
        if(sourceAtlasClass==null||block.getClass()!=sourceAtlasClass||count<2||count>=16||!original.getHasSubtypes())return;
        String base=original.getItemName();if(base==null||base.isBlank())return;
        java.util.Set<String> names=new java.util.HashSet<>();
        try{
            for(int damage=0;damage<16;damage++){
                String name=original.getItemNameIS(new net.minecraft.src.ItemStack(original,1,damage));
                int placed=original.getPlacedBlockMetadata(damage);
                if(damage<count){if(name==null||name.isBlank()||name.equals(base)||!names.add(name)||placed!=damage)return;}
                else if(name==null||!name.equals(base)||placed<0||placed>=count)return;
            }
        }catch(RuntimeException|LinkageError incompatible){return;}
        int mask=((1<<16)-1)&~((1<<count)-1);
        INVALID_CATALOG.put(original,mask);
        com.legacybridge.Logger.info("[experimental] exact clamped source catalog domain "+original.namespaceID+" valid="+count);
    }
    public static boolean invalidCatalogVariant(net.minecraft.core.item.ItemStack stack){
        if(stack==null||stack.getItem()==null||stack.getMetadata()<0||stack.getMetadata()>=16)return false;
        Integer mask=INVALID_CATALOG.get(stack.getItem());return mask!=null&&(mask&(1<<stack.getMetadata()))!=0;
    }
    public static Object recipeStoneBrick() {
        var owner=BridgeRuntime.owner(null);if(owner==null||owner.future==null)throw new IllegalStateException("No explicit future source provenance");


        var regular=net.minecraft.core.block.Blocks.BRICK_STONE_POLISHED;
        var mossy=net.minecraft.core.block.Blocks.BRICK_STONE_POLISHED_MOSSY;
        if(!regular.namespaceId().toString().equals("minecraft:block/brick_stone_polished")
                ||!mossy.namespaceId().toString().equals("minecraft:block/brick_stone_polished_mossy")||regular==mossy)
            throw new IllegalStateException("Exact native stone brick recipe symbols unavailable");



        return java.util.List.of(regular,mossy);
    }
    private static net.minecraft.core.block.Block<?> at(net.minecraft.core.world.World world,int x,int y,int z){
        return java.util.Objects.requireNonNull(world).getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z));
    }
    public static boolean sourceAir(net.minecraft.core.world.World world,int x,int y,int z){return at(world,x,y,z)==net.minecraft.core.block.Blocks.AIR;}
    public static boolean sourceFire(net.minecraft.core.world.World world,int x,int y,int z){return at(world,x,y,z)==net.minecraft.core.block.Blocks.FIRE;}
    public static boolean sourceIdleFurnace(net.minecraft.core.world.World world,int x,int y,int z){return at(world,x,y,z)==net.minecraft.core.block.Blocks.FURNACE_STONE_IDLE;}
    public static boolean sourceLitFurnace(net.minecraft.core.world.World world,int x,int y,int z){return at(world,x,y,z)==net.minecraft.core.block.Blocks.FURNACE_STONE_ACTIVE;}
    public static boolean sourceFurnaceEither(Object caller,net.minecraft.core.world.World world,int x,int y,int z){
        var block=at(world,x,y,z);return block==net.minecraft.core.block.Blocks.FURNACE_STONE_IDLE||block==net.minecraft.core.block.Blocks.FURNACE_STONE_ACTIVE;
    }
    public static boolean sourceLitFurnaceCaller(Object caller,net.minecraft.core.world.World world,int x,int y,int z){return sourceLitFurnace(world,x,y,z);}
    public static boolean ownedSourceBlockAt(Object caller,net.minecraft.core.world.World world,int x,int y,int z,Class<?> sourceClass){
        if(caller==null||sourceClass==null||!Block.class.isAssignableFrom(sourceClass))return false;
        var owner=BridgeRuntime.ownerOfClass(caller.getClass().getName());
        var expected=BridgeRuntime.ownerOfClass(sourceClass.getName());
        if(owner==null||owner.future==null||expected!=owner)return false;
        var actual=at(world,x,y,z);var shim=LegacyContentRegistry.shimOf(actual);
        if(!sourceClass.isInstance(shim))return false;
        var pending=LegacyContentRegistry.blockOf(shim);
        return pending!=null&&pending.shimBlock==shim&&pending.btaBlock==actual&&owner.id.equals(pending.modId);
    }
    private static LegacyModContainer requireFuture181(){
        var owner=BridgeRuntime.owner(null);if(owner==null||owner.future==null||owner.future.generation()!=FutureLegacyNormalization.Generation.B181)throw new IllegalStateException("No explicit Beta1.8.1 source context");return owner;
    }
    public static boolean sourceStackMatches(net.minecraft.src.ItemStack stack,Item expected){
        var owner=requireFuture181();if(stack==null||expected==null)return false;
        net.minecraft.core.item.Item target;
        if(expected.vanillaStatic){target=expected.toCore();if(target==expected||target==null)return false;}
        else{var p=LegacyContentRegistry.itemOf(expected);if(p==null||!p.registered||!com.legacybridge.FutureContent.accepts(owner,p.modId)||p.shimItem!=expected||!(p.btaItem instanceof net.minecraft.core.item.Item actual))return false;target=actual;}
        var core=stack.toCore();return core!=null&&core.getItem()==target;
    }
    private static net.minecraft.core.block.Block<?> exactFutureBlock(Block source){
        var owner=requireFuture181();var p=requireOwnedBlock(source,owner);
        if(!p.registered||!(p.btaBlock instanceof net.minecraft.core.block.Block<?> actual)||actual.id()!=p.btaId||net.minecraft.core.block.Blocks.getBlock(actual.id())!=actual)throw new IllegalStateException("Source block has no exact physical registration");return actual;
    }
    public static void sourceNotifyOwnedBlock(net.minecraft.core.world.World world,int x,int y,int z,Block source){var actual=exactFutureBlock(source);world.notifyBlocksOfNeighborChange(x,y,z,actual.id());}
    public static void sourceScheduleOwnedBlock(net.minecraft.core.world.World world,int x,int y,int z,Block source,int delay){var actual=exactFutureBlock(source);world.scheduleBlockUpdate(new net.minecraft.core.world.pos.TilePos(x,y,z),actual,(long)delay);}
    public static boolean sourceB181BlockSlotFree(int id){
        var owner=requireFuture181();if(id<0||id>=256)throw new ArrayIndexOutOfBoundsException(id);
        if(id<=96&&Block.ll$betaStock(id)!=null||id>=97&&id<=109)return false;
        return LegacyContentRegistry.blocks().stream().noneMatch(p->owner.id.equals(p.modId)&&p.legacyId==id);
    }
    public static void sourcePlayerChat(net.minecraft.core.entity.player.Player player,String message){requireFuture181();if(player!=null&&message!=null)player.sendMessage(message);}
    public static void sourceClearChat(net.minecraft.src.GuiIngame ignored){requireFuture181();if(ignored==null)return;
        try{var type=Class.forName("net.minecraft.client.gui.hud.component.HudComponents");var component=type.getField("CHAT").get(null);component.getClass().getMethod("clearChatMessages").invoke(component);}
        catch(ReflectiveOperationException|LinkageError failure){throw new IllegalStateException("Exact native source chat clear unavailable",failure);}
    }
}
