package com.legacybridge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;















@Mixin(PlayerController.class)
public class PlayerControllerMixin {
        @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final protected Minecraft mc;

        @Inject(method="destroyBlock",at=@At(value="INVOKE",target="Lnet/minecraft/client/player/controller/PlayerController;setMineBlock(Lnet/minecraft/core/world/pos/TilePosc;)V"),cancellable=true,require=1)
        private void ll$futureBreakTool(TilePosc pos,Side side,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
            if(com.legacybridge.FutureGameplay.handledBreak(mc.currentWorld,mc.thePlayer,pos))cir.setReturnValue(false);
        }

        @org.spongepowered.asm.mixin.injection.Redirect(method="destroyBlock",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;setBlockTypeNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)Z"),require=1)
        private boolean ll$futureRemoval(World world,TilePosc pos,net.minecraft.core.block.Block<?> replacement){
            return com.legacybridge.FutureGameplay.remove(world,pos,replacement,mc.thePlayer);
        }

        @Inject(method="useItemStackOnNothing",at=@At("RETURN"),cancellable=true,require=1)
        private void ll$futureUseAccepted(Player player,World world,net.minecraft.core.item.ItemStack stack,
           org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
            if(com.legacybridge.FutureItemUse.consumeStarted(player,stack))cir.setReturnValue(true);
        }

        @Inject(method="createPlayer",at=@At("HEAD"),cancellable=true,require=1)
        private void aether101$nativePlayer(World world,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Player> cir) {
                if (!((Object)this instanceof net.minecraft.client.player.controller.PlayerControllerSP)) return;
                Player p=com.legacybridge.client.LegacyAether101Factory.create(Minecraft.getMinecraft(),world);
                if(p!=null)cir.setReturnValue(p);
        }


        public boolean shouldDrawHUD() {
                Minecraft mc=Minecraft.getMinecraft();
                return mc != null && mc.thePlayer != null && !mc.thePlayer.getGamemode().hasInvulnerablePlayer();
        }


        @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable=true)
        private void legacybridge$legacyBlockClicked(TilePosc tilePos, Side side,
                        double xHit, double yHit, boolean repeat, CallbackInfo ci) {
                try {
                        Minecraft mc=Minecraft.getMinecraft();
                        if(mc==null||mc.currentWorld==null||mc.thePlayer==null||tilePos==null||repeat)return;
                        Player player=mc.thePlayer;
                        if(!player.getGamemode().canInteract()||player.getHeldObject()!=null)return;
                        World world=mc.currentWorld;
                        var block=world.getBlockType(tilePos);
                        if(!block.canCollideCheck(world.getBlockData(tilePos),false))return;
                        Object logic=block.getLogic();
                        if(logic instanceof net.minecraft.src.BlockLogicLegacy wrapped)logic=wrapped.legacyBlock;
                        if(!(logic instanceof net.minecraft.src.Block shim)||!shim.lb$legacyClickOverridden())return;
                        shim.lb$dispatchBlockClicked(world,tilePos.x(),tilePos.y(),tilePos.z(),player);


                        if(world.getBlockType(tilePos)!=block)ci.cancel();
                } catch (Throwable ignored) {

                }
        }
}
