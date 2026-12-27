package com.legacybridge.mixin;

import com.legacybridge.client.LegacyEmiSearch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;




@Pseudo
@Mixin(targets="dev.emi.emi.search.EmiSearch",remap=false)
public abstract class LegacyEmiSearchMixin {
    @ModifyArgs(method="bake()V",at=@At(value="INVOKE",target="Lnet/minecraft/client/search/SuffixArray;add(Ljava/lang/Object;Ljava/lang/String;)V",ordinal=2),require=0,remap=false)
    private static void lb$legacyNamespace(Args args){
        args.set(1,LegacyEmiSearch.withNamespace(args.get(0),args.get(1)));
    }
}
