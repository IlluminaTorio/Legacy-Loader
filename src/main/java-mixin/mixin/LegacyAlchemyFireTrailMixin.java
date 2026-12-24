package com.legacybridge.mixin;

import com.legacybridge.LegacyAlchemyArmorCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.pos.TilePos;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                   
                                                                       
                                                                          
@Mixin(value=Player.class, remap=false)
public abstract class LegacyAlchemyFireTrailMixin {
    @Unique private int lb$alchemyLastX, lb$alchemyLastZ, lb$alchemyFireX, lb$alchemyFireZ;

    @Inject(method="moveEntityWithHeading", at=@At("HEAD"), require=1)
    private void lb$alchemyFireTrail(float strafe, float forward, CallbackInfo ci) {
        Player p=(Player)(Object)this;
        Minecraft mc=Minecraft.getMinecraft();
        if (!LegacyAlchemyArmorCompat.authoritative(p) || !p.isAlive()
                || mc==null || mc.thePlayer!=p || mc.currentScreen!=null || mc.gameWindow==null
                || !LegacyAlchemyArmorCompat.fireTrailBoots(p)) return;
        long handle=mc.gameWindow.getHandle();
        if (handle==0L || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL)!=GLFW.GLFW_PRESS) return;
        int x=(int)p.x, y=(int)p.y-1, z=(int)p.z;
        if (lb$alchemyLastX==x && lb$alchemyLastZ==z) return;
        if ((lb$alchemyLastX!=lb$alchemyFireX || lb$alchemyLastZ!=lb$alchemyFireZ)
                && lb$alchemyLastX!=0 && lb$alchemyLastZ!=0) {
            if (lb$alchemyFireX!=0 && lb$alchemyFireZ!=0) {
                var place = new TilePos(lb$alchemyFireX,y,lb$alchemyFireZ);
                if (p.world.getBlockType(place)==Blocks.AIR) p.world.setBlockTypeNotify(place,Blocks.FIRE);
            }
            lb$alchemyFireX=lb$alchemyLastX;
            lb$alchemyFireZ=lb$alchemyLastZ;
        }
        lb$alchemyLastX=x;lb$alchemyLastZ=z;
    }
}
