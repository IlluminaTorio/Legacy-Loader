package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyRetroConsole;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(value=CommandManager.class,remap=false)
public abstract class LegacyRetroConsoleMixin {
    @Shadow @Final private boolean isServer;
    @Shadow public abstract CommandDispatcher<CommandSource> getDispatcher();
    @Inject(method="init()V",at=@At("RETURN"),require=1)
    private void lb$retroConsole(CallbackInfo ci){if(isServer)LegacyRetroConsole.register(getDispatcher());}
}
