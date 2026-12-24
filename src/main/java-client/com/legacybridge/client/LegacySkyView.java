package com.legacybridge.client;

import net.minecraft.client.render.camera.ICamera;
import net.minecraft.client.render.culling.CameraFrustum;
import net.minecraft.client.world.WorldClient;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.world.World;
import net.minecraft.src.Vec3D;

                                                                           
public final class LegacySkyView {
    private LegacySkyView(){}
    public static Vec3D sky(World world, Entity entity, float partialTick) {
        if(!(world instanceof WorldClient client))return null;
        ICamera camera=new PositionCamera(world,entity);
        var color=client.getSkyColor(camera,partialTick);
        return new Vec3D(color.x(),color.y(),color.z());
    }
                                                                              
    private static final class PositionCamera implements ICamera {
        private final World world;
        private final Entity entity;
        private CameraFrustum frustum;
        PositionCamera(World world,Entity entity){this.world=world;this.entity=entity;}
        public void tick(){}
        public void applyGlTransformations(){}
        public boolean showPlayer(){return false;}
        public double getX(float p){return entity==null?world.getSpawnPoint().x()+.5:entity.xo+(entity.x-entity.xo)*p;}
        public double getY(float p){return entity==null?world.getSpawnPoint().y()+1:entity.yo+(entity.y-entity.yo)*p+(entity instanceof Mob mob?mob.getHeadHeight():0);}
        public double getZ(float p){return entity==null?world.getSpawnPoint().z()+.5:entity.zo+(entity.z-entity.zo)*p;}
        public double getXRot(float p){return entity==null?0:entity.xRotO+(entity.xRot-entity.xRotO)*p;}
        public double getYRot(float p){return entity==null?0:entity.yRotO+(entity.yRot-entity.yRotO)*p;}
        public double getFov(){return 70;}
        public CameraFrustum getFrustum(){if(frustum==null)frustum=new CameraFrustum(this);return frustum;}
    }
}
