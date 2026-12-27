package com.legacybridge.experimental;
import com.legacybridge.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
public final class FutureLegacyInteraction {
 private FutureLegacyInteraction(){}
 public static boolean allowSneakHeld(Player player,World world,ItemStack held,TilePosc pos){
    if(!FutureLegacyInbox.hasAdmitted()||player==null||world==null||pos==null||held==null||held.stackSize<=0||!player.isSneaking()||player.getHeldObject()!=null||!player.getGamemode().canInteract())return false;
    var actual=world.getBlockType(pos);var shim=LegacyContentRegistry.shimOf(actual);if(shim==null)return false;
    var owner=BridgeRuntime.ownerOfClass(shim.getClass().getName());if(owner==null||owner.future==null||!owner.future.usesSneakHeldActivation(shim.getClass().getName()))return false;
    var p=LegacyContentRegistry.blockOf(shim);return p!=null&&p.registered&&p.btaBlock==actual&&p.shimBlock==shim&&owner.id.equals(p.modId);
 }
}
