package com.legacybridge.mixin;
import java.util.Properties;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import com.legacybridge.bridge.Legacy73LocaleFallback;
import com.legacybridge.bridge.LegacyEarlyBlockApi;
@Mixin(targets="net.minecraft.core.lang.Language$Default",remap=false)
public abstract class Legacy73DefaultLanguageMixin {

    @Redirect(method="translateKey(Ljava/lang/String;)Ljava/lang/String;",at=@At(value="INVOKE",target="Ljava/util/Properties;getProperty(Ljava/lang/String;)Ljava/lang/String;"),require=1)
    private String legacy$sourceLocale(Properties entries,String key){
        String result=entries.getProperty(key);if(result!=null)return result;
        result=LegacyEarlyBlockApi.liveTranslationAlias(entries,key);if(result!=null)return result;
        return Legacy73LocaleFallback.find("en_US",key);
    }
}
