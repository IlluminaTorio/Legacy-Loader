package com.legacybridge.mixin;
import com.legacybridge.LegacyRecordBridge;
import net.minecraft.client.render.RenderGlobal;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.src.ItemRecord;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
                                                                                     
@Mixin(RenderGlobal.class)
public abstract class LegacyRecordEventMixin {
    @Inject(method="levelEvent",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$record(Player player,int event,int x,int y,int z,int data,CallbackInfo ci){
        if(event!=1005||data<=0||data>=Item.itemsList.length)return;
        Item item=Item.itemsList[data];
        if(!(item instanceof ItemRecord))return;
        ((RenderGlobal)(Object)this).playStreamingMusic(LegacyRecordBridge.soundKey(item),"ItemAetherRecord".equals(item.getClass().getName())?"Noisestorm":null,x,y,z);
        ci.cancel();
    }
}
