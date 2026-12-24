package com.legacybridge.mixin;

import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                                
                                                                              
                                                          
  
                                                                             
                                                                           
                                                                            
                                                                      
                                                                        
                                                                          
   
@Mixin(Entity.class)
public class EntityMixin {

    @Inject(method="thunderHit",at=@At("TAIL"),require=1)
    private void lb$yatcLightning(net.minecraft.core.entity.EntityLightning bolt,CallbackInfo ci){if((Object)this instanceof net.minecraft.core.entity.player.Player p)com.legacybridge.LegacyYatCCompat.lightning(p);}
    @org.spongepowered.asm.mixin.Shadow protected java.util.Random random;
                                                                        
                                                                      
    @Unique
    public boolean pushOutOfBlocks(double x,double y,double z){
        Entity e=(Entity)(Object)this;
        int a=(int)Math.floor(x),b=(int)Math.floor(y),c=(int)Math.floor(z);
        if(!legacybridge$opaque(e,a,b,c))return false;
        int[][] off={{-1,0,0},{1,0,0},{0,-1,0},{0,1,0},{0,0,-1},{0,0,1}};
        double[] dist={x-a,1-(x-a),y-b,1-(y-b),z-c,1-(z-c)};
        int best=-1;double shortest=9999;
        for(int i=0;i<6;i++)if(!legacybridge$opaque(e,a+off[i][0],b+off[i][1],c+off[i][2])&&dist[i]<shortest){best=i;shortest=dist[i];}
        float force=random.nextFloat()*.2f+.1f;
        switch(best){case 0:e.xd=-force;break;case 1:e.xd=force;break;case 2:e.yd=-force;break;case 3:e.yd=force;break;case 4:e.zd=-force;break;case 5:e.zd=force;break;}
        return false;
    }
    @Unique private static boolean legacybridge$opaque(Entity e,int x,int y,int z){
        var block=e.world.getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z));
        return block!=null&&block.isSolidRender();
    }

                                                                          
    @org.spongepowered.asm.mixin.Unique
    public float getCollisionBorderSize(){return ((net.minecraft.core.entity.Entity)(Object)this).getPickRadius();}


                                                                                       
        @Unique
        public net.minecraft.core.entity.EntityItem dropItem(net.minecraft.src.ItemStack stack, float offset) {
                if (stack == null || stack.toCore() == null) return null;
                Entity self = (Entity) (Object) this;
                return self.dropItem(stack.toCore(), offset);
        }

                                                                          
                                                                       
                                                                        
                                                                         
                                                                         
                                                                        
                                                                         
                                                                         
                                                                              
        @Inject(method = "tick", at = @At("HEAD"), require = 0)
        private void legacybridge$syncPrevForLegacyTick(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
                Entity self = (Entity) (Object) this;
                Class<?> cls = self.getClass();
                if (cls.getName().startsWith("net.minecraft.")) return;
                try {
                        self.xo = self.x;
                        self.yo = self.y;
                        self.zo = self.z;
                        self.yRotO = self.yRot;
                        self.xRotO = self.xRot;
                } catch (Throwable ignored) {
                }
        }

           
                                                                           
                                                                              
                                                                          
                                                                              
                                                                             
                                                                               
          
                                                                         
                                                                              
                                                                             
                                                                            
           
        @Inject(method = "positionRider", at = @At("HEAD"), cancellable = true)
        private void legacybridge$positionMoCFurniture(CallbackInfo ci) {
                Entity carrier = (Entity) (Object) this;
                Entity passenger = carrier.getPassenger();
                if (passenger == null || passenger.vehicle != carrier) return;
                if (carrier instanceof net.minecraft.core.entity.player.Player player
                        && legacybridge$isMoCFurniture(passenger)) {
                        if (player.isSneaking()) {
                                passenger.startRiding(null);
                        } else {
                                double correction = player.getHeadHeight() - player.heightOffset;
                                double carriedOffset = player.getRideHeight()
                                        + passenger.getRidingHeight() + correction;
                                passenger.setPos(player.x, player.y + carriedOffset, player.z);
                                                                              
                                                                                
                                                                            
                                                                             
                                passenger.xo = player.xo;
                                passenger.yo = player.yo + carriedOffset;
                                passenger.zo = player.zo;
                        }
                        ci.cancel();
                } else if (passenger instanceof net.minecraft.core.entity.player.Player
                        && legacybridge$isMoCFurniture(carrier)) {
                                                                            
                                                                               
                                                                                
                        passenger.startRiding(null);
                        ci.cancel();
                }
        }

        @Unique
        private static boolean legacybridge$isMoCFurniture(Entity entity) {
                if (!(entity.getClass().getClassLoader() instanceof com.legacybridge.LegacyClassLoader)) return false;
                String name = entity.getClass().getName();
                return name.equals("EntityLitterBox") || name.equals("EntityKittyBed");
        }

        @Unique
        public void mountEntity(Entity vehicle) {
                com.legacybridge.bridge.LegacyEntityBridge.mountEntity((Entity) (Object) this, vehicle);
        }

        @Unique
        public boolean isUnderLiquid(net.minecraft.src.Material material) {
                return com.legacybridge.bridge.LegacyEntityBridge.isUnderLegacyLiquid((Entity) (Object) this, material);
        }

                                                                          
        @Unique
        public void entityInit() {
        }

                                                                           
                                                                             
                                                       
        @Unique
        public void onUpdate() {
        }

                                                                               

           
                                                                       
                                                                          
                                                                        
                                                                           
                                                                           
                                                                    
          
                                                                         
                                                                      
           
        @Inject(method = "dropItem(II)Lnet/minecraft/core/entity/EntityItem;",
                        at = @At("HEAD"), cancellable = true, require = 0)
        private void legacybridge$guardDropItemII(int id, int count,
                        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.core.entity.EntityItem> cir) {
                                                                              
                                                                              
                                                                               
                                                                            
                                                                        
                int scoped = com.legacybridge.bridge.LegacyDropBridge.translateCallerScoped(id);
                if (scoped > 0 && scoped != id && legacybridge$itemSlotLive(scoped)) {
                        cir.setReturnValue(((Entity) (Object) this).dropItem(scoped, count));
                        return;
                }
                if (legacybridge$itemSlotLive(id)) return;
                int mapped = com.legacybridge.bridge.LegacyDropBridge.translate(id);
                if (mapped > 0 && legacybridge$itemSlotLive(mapped)) {
                        cir.setReturnValue(((Entity) (Object) this).dropItem(mapped, count));
                        return;
                }
                com.legacybridge.Logger.warn("[drop-guard] item id " + id
                                + " has no engine item - drop suppressed (crash prevented) on "
                                + ((Object) this).getClass().getName());
                cir.setReturnValue(null);
        }

        @Inject(method = "dropItem(IIF)Lnet/minecraft/core/entity/EntityItem;",
                        at = @At("HEAD"), cancellable = true, require = 0)
        private void legacybridge$guardDropItemIIF(int id, int count, float offset,
                        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.core.entity.EntityItem> cir) {
                                                                           
                int scoped = com.legacybridge.bridge.LegacyDropBridge.translateCallerScoped(id);
                if (scoped > 0 && scoped != id && legacybridge$itemSlotLive(scoped)) {
                        cir.setReturnValue(((Entity) (Object) this).dropItem(scoped, count, offset));
                        return;
                }
                if (legacybridge$itemSlotLive(id)) return;
                int mapped = com.legacybridge.bridge.LegacyDropBridge.translate(id);
                if (mapped > 0 && legacybridge$itemSlotLive(mapped)) {
                        cir.setReturnValue(((Entity) (Object) this).dropItem(mapped, count, offset));
                        return;
                }
                com.legacybridge.Logger.warn("[drop-guard] item id " + id
                                + " has no engine item - drop suppressed (crash prevented) on "
                                + ((Object) this).getClass().getName());
                cir.setReturnValue(null);
        }

        @Unique
        private static boolean legacybridge$itemSlotLive(int id) {
                try {
                        net.minecraft.core.item.Item[] arr = net.minecraft.core.item.Item.itemsList;
                        return arr != null && id >= 0 && id < arr.length && arr[id] != null;
                } catch (Throwable t) {
                        return true;                                             
                }
        }

                                                                                
                                                                             
                                                                              
                                                                               
        @Inject(method = "<init>", at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/core/entity/Entity;defineSynchedData()V"))
        private void legacybridge$initLegacyDataWatcher(CallbackInfo ci) {
                try {
                        java.lang.reflect.Field f = findField(getClass(), "dataWatcher");
                        if (f != null && f.get(this) == null) {
                                f.set(this, new net.minecraft.src.DataWatcher((Entity) (Object) this));
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                                 
                                                                                
                                                                               
                                                                               
                                                                               
                                                                            
                                                                            
                                                                            
                                                                            
                                                 

        private static java.lang.reflect.Field findField(Class<?> c, String name) {
                for (; c != null; c = c.getSuperclass()) {
                        try {
                                java.lang.reflect.Field f = c.getDeclaredField(name);
                                f.setAccessible(true);
                                return f;
                        } catch (NoSuchFieldException ignored) {
                        }
                }
                return null;
        }
}
