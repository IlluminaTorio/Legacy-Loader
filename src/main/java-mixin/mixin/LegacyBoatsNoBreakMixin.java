package com.legacybridge.mixin;
import com.legacybridge.LegacyBoatsNoBreakCompat;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=EntityBoat.class,remap=false)
public abstract class LegacyBoatsNoBreakMixin {
 @Redirect(method="hurt",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/vehicle/EntityBoat;dropItem(IIF)Lnet/minecraft/core/entity/EntityItem;",ordinal=0),require=1)
 private EntityItem lb$sourcePlayerDrop(EntityBoat b,int id,int count,float offset){
  if(!LegacyBoatsNoBreakCompat.active()||b.getClass()!=EntityBoat.class)return b.dropItem(id,count,offset);
  EntityItem first=null;for(int i=0;i<5;i++){var e=b.dropItem(Blocks.PLANKS_OAK.id(),1,offset);if(i==0)first=e;}return first;
 }
 @ModifyConstant(method="hurt",constant=@Constant(intValue=3),require=1)
 private int lb$sourcePlankCount(int value){return LegacyBoatsNoBreakCompat.active()&&((EntityBoat)(Object)this).getClass()==EntityBoat.class?5:value;}
 @ModifyConstant(method="hurt",constant=@Constant(intValue=2),require=1)
 private int lb$sourceStickCount(int value){return LegacyBoatsNoBreakCompat.active()&&((EntityBoat)(Object)this).getClass()==EntityBoat.class?0:value;}
}
