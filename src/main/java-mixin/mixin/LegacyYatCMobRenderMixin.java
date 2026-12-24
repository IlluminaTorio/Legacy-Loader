package com.legacybridge.mixin;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.legacybridge.*;
import com.legacybridge.client.LegacyEntityRendererAdapter;
@Mixin(MobRenderer.class)
public abstract class LegacyYatCMobRenderMixin {
 @Inject(method="render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;DDDFF)V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$yatcRender(TessellatorGeneral tess,Mob mob,double x,double y,double z,float yaw,float pt,CallbackInfo ci){
  if(!(mob instanceof Player p)||!((Object)this instanceof MobRendererPlayer)||!LegacyYatCCompat.active(p))return;
  Object r=LegacyEntityRegistry.rendererFor(p.getClass());if(r==null||!r.getClass().getName().equals("RenderPlayerYAtC"))return;
  var a=LegacyEntityRendererAdapter.create(p.getClass(),r);if(a!=null){a.render(tess,p,x,y,z,yaw,pt);ci.cancel();}
 }
}
