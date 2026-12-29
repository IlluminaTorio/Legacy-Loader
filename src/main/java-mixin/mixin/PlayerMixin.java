package com.legacybridge.mixin;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;











@Mixin(Player.class)
public class PlayerMixin implements com.legacybridge.LegacySkillsState.Access, com.legacybridge.LegacyPainState.PlayerAccess, com.legacybridge.LegacyE22Compat.Access {


        @ModifyVariable(method="attackTargetEntityWithCurrentItem(Lnet/minecraft/core/entity/Entity;)V",at=@At(value="STORE",ordinal=1),index=3,require=1)
        private int lb$e22SpearDamage(int normal,Entity target){
                Player p=(Player)(Object)this;
                return com.legacybridge.LegacyE22Compat.spearDamage(p,p.inventory.getCurrentItem(),target,normal);
        }
        @Unique private net.minecraft.src.Container lb$e22Container;
        public net.minecraft.src.Container lb$e22Container(){return lb$e22Container;}
        public void lb$e22Container(net.minecraft.src.Container c){lb$e22Container=c;}
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$legacyArmorTick(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
                com.legacybridge.bridge.LegacyInputBridge.armorTick((Player)(Object)this);
                com.legacybridge.LegacyIC2NanoSaberCompat.serverTick((Player)(Object)this);
        }
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$e22PackTick(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyE22Compat.tick((Player)(Object)this);}
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$yatcTick(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyYatCCompat.tick((Player)(Object)this);}
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$labyrinthTick(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyLabyrinthDimension.tickPlayer((Player)(Object)this);}
        @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
        private void lb$yatcRead(com.mojang.nbt.tags.CompoundTag tag,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyYatCCompat.read((Player)(Object)this,tag);}
        @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
        private void lb$yatcWrite(com.mojang.nbt.tags.CompoundTag tag,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyYatCCompat.write((Player)(Object)this,tag);}
        @Unique private net.minecraft.src.InventoryPlayer lb$e22Inventory;
        public net.minecraft.src.InventoryPlayer lb$e22Inventory(){return lb$e22Inventory;}
        public void lb$e22Inventory(net.minecraft.src.InventoryPlayer inv){lb$e22Inventory=inv;}
        @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
        private void lb$readE22(com.mojang.nbt.tags.CompoundTag tag,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyE22Compat.read((Player)(Object)this,tag);}
        @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
        private void lb$writeE22(com.mojang.nbt.tags.CompoundTag tag,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyE22Compat.write((Player)(Object)this,tag);}
        @Inject(method="onDeath",at=@At(value="INVOKE",target="Lnet/minecraft/core/player/inventory/container/ContainerInventory;dropAllItems()V"),require=1)
        private void lb$dropE22(Entity killer,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.legacybridge.LegacyE22Compat.drop((Player)(Object)this);}


        @org.spongepowered.asm.mixin.injection.ModifyVariable(method="hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",at=@At(value="LOAD",ordinal=2),index=2,argsOnly=true,require=1)
        private int lb$forgeDefense(int damage,Entity attacker,int unusedDamage,DamageType type){return forge.MinecraftForge.OnPlayerAttacked((Player)(Object)this,attacker,damage);}

        @org.spongepowered.asm.mixin.injection.ModifyArg(method="dropItem(Lnet/minecraft/core/item/ItemStack;Z)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/player/Player;joinEntityItemWithWorld(Lnet/minecraft/core/entity/EntityItem;)V"),index=0,require=1)
        private net.minecraft.core.entity.EntityItem ll$futureCaptureDrop(net.minecraft.core.entity.EntityItem entity){
            return com.legacybridge.FuturePlayerActions.capture((Player)(Object)this,entity);
        }
        @Unique private net.minecraft.src.FoodStats ll$sourceFoodStats;
        @Unique public void ll$futureChat(String key){
                if(key!=null)((Player)(Object)this).sendTranslatedChatMessage(key);
        }
        @Unique public net.minecraft.src.FoodStats ll$futureFoodStats(){
            if(ll$sourceFoodStats==null)ll$sourceFoodStats=new net.minecraft.src.FoodStats((Player)(Object)this);
            return ll$sourceFoodStats;
        }
        @Unique public boolean ll$futureCanEdit(int x,int y,int z){
            Player p=(Player)(Object)this;
            return p.world!=null&&p.getGamemode().canInteract()&&p.world.canMineBlock(p,new net.minecraft.core.world.pos.TilePos(x,y,z));
        }
        @Unique public boolean ll$futureCanEat(boolean always){
            Player p=(Player)(Object)this;
            return !p.getGamemode().hasInvulnerablePlayer()&&(always||p.getHealth()<p.getMaxHealth());
        }
        @Unique public void ll$futureSetItemInUse(net.minecraft.src.ItemStack stack,int count){com.legacybridge.FutureItemUse.start((Player)(Object)this,stack,count);}
        @Unique public net.minecraft.src.ItemStack ll$futureGetItemInUse(){return com.legacybridge.FutureItemUse.current((Player)(Object)this);}
        @Unique public int ll$futureItemUseCount(){return com.legacybridge.FutureItemUse.remaining((Player)(Object)this);}
        @Unique public boolean ll$futureIsUsingItem(){return com.legacybridge.FutureItemUse.active((Player)(Object)this);}
        @Unique public int ll$futureItemUseDuration(){return com.legacybridge.FutureItemUse.elapsed((Player)(Object)this);}
        @Unique public void ll$futureStopUsingItem(){com.legacybridge.FutureItemUse.stop((Player)(Object)this);}
        @Unique public void ll$futureClearItemInUse(){com.legacybridge.FutureItemUse.clear((Player)(Object)this);}
        @Unique public boolean ll$futureIsBlocking(){return com.legacybridge.FutureItemUse.blocking((Player)(Object)this);}
        @Redirect(method="hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",
                at=@At(value="INVOKE",target="Lnet/minecraft/core/player/gamemode/Gamemode;hasInvulnerablePlayer()Z"),require=1)
        private boolean lb$futureCreativeDamage(net.minecraft.core.player.gamemode.Gamemode mode){
            return mode.hasInvulnerablePlayer()&&!com.legacybridge.FutureDamage.allowsCreative((Player)(Object)this);
        }

        @Inject(method="getCurrentPlayerStrVsBlock(Lnet/minecraft/core/block/Block;)F",at=@At("RETURN"),cancellable=true,require=1)
        private void ll$futureMining(net.minecraft.core.block.Block<?> block,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir){
            float factor=com.legacybridge.FuturePotions.digFactor((Player)(Object)this);
            if(factor!=1)cir.setReturnValue(cir.getReturnValue()*factor);
        }
        @org.spongepowered.asm.mixin.injection.ModifyVariable(method="attackTargetEntityWithCurrentItem",
            at=@At(value="LOAD",ordinal=0),index=3,require=1)
        private int ll$futureMelee(int damage){return com.legacybridge.FuturePotions.melee((Player)(Object)this,damage);}

        @Inject(method="jump",at=@At("TAIL"),require=1)
        private void lb$slimeBootsJump(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            com.legacybridge.LegacySlimeBootsCompat.jump((Player)(Object)this);
        }
        @org.spongepowered.asm.mixin.injection.ModifyArg(method="causeFallDamage",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/Mob;causeFallDamage(F)V"),index=0,require=1)
        private float lb$slimeBootsFall(float distance){
            return com.legacybridge.LegacySlimeBootsCompat.fall((Player)(Object)this,distance);
        }

        @Inject(method="awardKillScore",at=@At("HEAD"),require=1)
        private void lb$legacyScore(Entity killed,int score,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            com.legacybridge.LegacyScoreCompat.award((Player)(Object)this,killed,score);
        }

        @Inject(method="onDeath",at=@At(value="INVOKE",target="Lnet/minecraft/core/player/inventory/container/ContainerInventory;dropAllItems()V"),require=1)
        private void lb$inventoryWatchDeath(net.minecraft.core.entity.Entity killer,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            com.legacybridge.LegacyInventoryWatchCompat.beforeNativeDrop((Player)(Object)this);
            com.legacybridge.LegacySdkCompat.beforeDrop((Player)(Object)this);
        }
        @Inject(method="causeFallDamage",at=@At("HEAD"),cancellable=true,require=1)
        private void lb$lunarFall(float distance,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            Player p=(Player)(Object)this;
            if(com.legacybridge.LegacySpringBootsCompat.noFall(p)){ci.cancel();return;}
            if(!com.legacybridge.LegacyMoonDimension.lunar(p))return;
            if(distance>8f)p.hurt(null,1,DamageType.GENERIC);
            ci.cancel();
        }



        @Unique public double adreneline;
        @Unique public int adrenelineDelay;
        @Unique public boolean adrRush;
        public double lb$adrenaline(){return adreneline;}
        public boolean lb$adrenalineRush(){return adrRush;}
        public void lb$addAdrenaline(int amount){if(!adrRush){adreneline+=amount;adrenelineDelay=100;}}
        @Inject(method="tick",at=@At("HEAD"))
        private void lb$originalPainRush(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            if(!com.legacybridge.LegacyPainState.active())return;
            if(adrenelineDelay>0)adrenelineDelay--;
            if(adreneline>=120&&!adrRush){adrRush=true;adrenelineDelay=0;}
            if(adreneline>0&&adrenelineDelay==0){adreneline-=adrRush?.65:.15;if(adreneline<0){adreneline=0;adrRush=false;}}
            if(adrRush&&((Object)this instanceof com.legacybridge.LegacyPainState.MobAccess a))a.lb$clearPain();
        }

        @Unique public Object skillInv;
        @Unique public Object skillSlots;
        public Object lb$skillInventory(){return skillInv;}
        public void lb$skills(Object inventory,Object slots){skillInv=inventory;skillSlots=slots;}
        public void lb$skillRestore(int amount){rest(amount);}
        @Unique public int energy=20;
        @Unique public int prevEnergy;
        @Unique public int field_28024_y;
        @Unique public void expendEntity(int i) { energy-=i; }
        @Unique public void rest(int i) {
            if (((Player)(Object)this).getHealth()>0) energy=Math.min(20,energy+i);
        }















        public float getTotalProtectionAmount(DamageType damageType) {
                Player self=(Player)(Object)this;
                if(com.legacybridge.FutureDamage.bypassArmor(self))return 0.0f;
                Float v=com.legacybridge.LegacyInventoryWatchCompat.legacyProtection(self,damageType);
                if(v==null)v=com.legacybridge.LegacyArmorBridge.computeWearProtection(self,damageType);


                float protectionPercentage=v==null?0.0f:v;
                try {
                        for (int i = 0; i < ((Player) (Object) this).getNumArmorSlots(); ++i) {
                                net.minecraft.core.item.IArmorItem armor;
                                net.minecraft.core.item.material.ArmorMaterial material;
                                net.minecraft.core.item.Item item;
                                net.minecraft.core.item.ItemStack armorItem =
                                                ((Player) (Object) this).getItemInArmorSlot(
                                                                ((Player) (Object) this).getArmorSlotByIndex(i));
                                if (armorItem == null || !((item = armorItem.getItem())
                                                instanceof net.minecraft.core.item.IArmorItem)
                                                || (material = (armor = (net.minecraft.core.item.IArmorItem)
                                                                item).getArmorMaterial()) == null) continue;
                                if(v!=null&&item instanceof net.minecraft.src.ItemArmor)continue;
                                protectionPercentage += material.getProtection(damageType)
                                                * armor.getArmorPieceProtectionPercentage();
                        }
                } catch (Throwable t) {
                }
                return v==null||com.legacybridge.LegacyBuiltinArmor.hasDirect(self)?protectionPercentage:Math.min(.95f,protectionPercentage);
        }





        @Redirect(method = "damageEntity", at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/core/entity/player/Player;damageArmor(I)V"))
        private void lb$minArmorDamage(Player self, int damage,int incoming,DamageType type) {
            if(com.legacybridge.FutureDamage.bypassArmor(self))return;
            com.legacybridge.LegacyInventoryWatchCompat.onNativeArmourDamaged(self,incoming);
            if (damage <= 0 && com.legacybridge.LegacyArmorBridge.wearsLegacyArmor(self)) {
                damage = 1;
            }
            if(com.legacybridge.LegacyBuiltinArmor.handleChargeDamage(self,damage,incoming))return;
            if (damage > 0) {
                self.damageArmor(damage);
            }
        }
        @Unique
        private String lb$nickname;




        @Redirect(method="sleepInBedAt",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;isDaytime()Z"),require=1)
        private boolean lb$aetherBedsDaytime(net.minecraft.core.world.World world) {
                Player self=(Player)(Object)this;
                if(com.legacybridge.LegacyAetherDimension.isAether(world.getDimension())
                   && world.getWorldType().mayRespawn()
                   && self.getClass().getName().equals("EntityPlayerAether"))return false;
                return world.isDaytime();
        }
        @Unique
        public net.minecraft.src.EnumStatus lb$sleepLegacy(int x, int y, int z) {
                var nativeStatus=((Player)(Object)this).sleepInBedAt(x,y,z);
                return switch(nativeStatus.name()){
                    case "OK" -> net.minecraft.src.EnumStatus.OK;
                    case "NOT_POSSIBLE_HERE" -> net.minecraft.src.EnumStatus.NOT_POSSIBLE_HERE;
                    case "NOT_POSSIBLE_NOW", "DISABLED_BY_GAMERULE" -> net.minecraft.src.EnumStatus.NOT_POSSIBLE_NOW;
                    case "TOO_FAR_AWAY" -> net.minecraft.src.EnumStatus.TOO_FAR_AWAY;
                    case "NOT_SAFE" -> net.minecraft.src.EnumStatus.NOT_SAFE;
                    default -> net.minecraft.src.EnumStatus.OTHER_PROBLEM;
                };
        }


        @Unique
        public void setNickname(String nickname) {
                this.lb$nickname = nickname;
        }



        @Unique
        public void burn(int ticks) {

        }


        @Unique
        public void onItemPickup(Entity itemEntity, int itemId) {

        }

        @Unique
        public String lb$getNickname() {
                return this.lb$nickname;
        }






        @Unique
        public net.minecraft.src.ItemStack lb$getCurrentEquippedItem() {
                net.minecraft.core.item.ItemStack core = ((Player) (Object) this).getCurrentEquippedItem();
                return core == null ? null : net.minecraft.src.ItemStack.of(core);
        }


        @Unique
        public void dropPlayerItem(net.minecraft.src.ItemStack stack) {
                if (stack != null && stack.toCore() != null) {
                        ((Player) (Object) this).dropPlayerItem(stack.toCore());
                }
        }


        @Unique
        public float getCurrentPlayerStrVsBlock(net.minecraft.src.Block block) {
                return 1.0F;
        }
}
