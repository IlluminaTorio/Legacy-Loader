package com.legacybridge.mixin;
import java.util.Properties;
import net.minecraft.core.lang.Language;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.legacybridge.bridge.Legacy73LocaleFallback;
import com.legacybridge.bridge.LegacyEarlyBlockApi;
@Mixin(value=Language.class,remap=false)
public abstract class Legacy73LanguageMixin {
    @Shadow @Final protected Properties entries;
    @Shadow public abstract String getId();
    @Inject(method="translateKey(Ljava/lang/String;)Ljava/lang/String;",at=@At("HEAD"),cancellable=true)
    private void legacy$sourceLocale(String key,CallbackInfoReturnable<String> ci){
        if(key!=null&&entries.getProperty(key)==null){String result=LegacyEarlyBlockApi.liveTranslationAlias(entries,key);if(result==null)result=Legacy73LocaleFallback.find(getId(),key);if(result!=null)ci.setReturnValue(result);}
    }
}
