package com.legacybridge.mixin;
import com.legacybridge.LegacyNumericalSync;
import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo
@Mixin(targets="gungun974.uselessnumerical.MinecraftIdsConfiguration",remap=false)
public abstract class LegacyNumericalConfigurationMixin {
    @Unique private byte[] ll$receivedManifest;
    @Inject(method="generateNumericalIdForBlock",at=@At("HEAD"),cancellable=true,require=1,remap=false)
    private void ll$blockHook(net.minecraft.core.util.collection.NamespaceID id,int preferred,CallbackInfoReturnable<Integer> cir){
        if(LegacyNumericalSync.claimHook(this,false,id,preferred))cir.setReturnValue(preferred);
    }
    @Inject(method="generateNumericalIdForItem",at=@At("HEAD"),cancellable=true,require=1,remap=false)
    private void ll$itemHook(net.minecraft.core.util.collection.NamespaceID id,int preferred,CallbackInfoReturnable<Integer> cir){
        if(LegacyNumericalSync.claimHook(this,true,id,preferred))cir.setReturnValue(preferred);
    }
    @Inject(method="loadNBTData",at=@At("TAIL"),require=1,remap=false)
    private void ll$readManifest(CompoundTag root,CallbackInfo ci){ll$receivedManifest=LegacyNumericalSync.readExtension(root);}
    @Inject(method="loadWorldConfiguration",at=@At("TAIL"),require=1,remap=false)
    private void ll$worldManifest(java.io.File directory,CallbackInfo ci){
        if(ll$receivedManifest==null)ll$receivedManifest=LegacyNumericalSync.worldManifest(directory.toPath());
    }
    @Inject(method="checkConflictWithInstance",at=@At("RETURN"),cancellable=true,require=1,remap=false)
    private void ll$checkManifest(boolean network,CallbackInfoReturnable<Object> cir){
        Object result=cir.getReturnValue();
        if(!(result instanceof Enum<?> state)||!"NONE".equals(state.name())||!LegacyNumericalSync.different(ll$receivedManifest))return;
        try{cir.setReturnValue(result.getClass().getField("NEED_RESTART").get(null));}catch(ReflectiveOperationException ignored){}
    }
    @Inject(method="createNBTData",at=@At("RETURN"),require=1,remap=false)
    private void ll$writeManifest(CallbackInfoReturnable<CompoundTag> cir){LegacyNumericalSync.writeExtension(this,cir.getReturnValue(),ll$receivedManifest);}
}
