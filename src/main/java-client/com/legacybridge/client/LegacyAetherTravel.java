package com.legacybridge.client;

import com.legacybridge.LegacyAetherDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.core.world.pos.TilePos;


public final class LegacyAetherTravel {
    private static Object player;
    private static Object world;
    private static int dwell,cooldown;
    private static Object remoteConnection,remotePlayer,remoteWorld;
    private static int remoteDwell,remoteCooldown,remoteDim;
    private static boolean fxRegistered,biosphereFx,flatLandFx,pagamosFx,moonFx,namekFx,twilightFx,cheeselandFx;
    private LegacyAetherTravel(){}
    public static void tick(Minecraft m){
        LegacyAetherDimension.clearStaleBoss(m.currentWorld);
        if(com.legacybridge.bridge.LegacyNfcCheeseland.active()&&!cheeselandFx){
            var type=com.legacybridge.bridge.LegacyNfcCheeseland.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type).setHasAurora(false));
            cheeselandFx=true;
        }
        if(com.legacybridge.LegacyBiosphereDimension.active()&&!biosphereFx){
            var type=com.legacybridge.LegacyBiosphereDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type).setHasAurora(false).setHasGround(false));
            biosphereFx=true;
        }
        if(com.legacybridge.LegacyFlatLandDimension.active()&&!flatLandFx){
            var type=com.legacybridge.LegacyFlatLandDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type).setHasAurora(false));
            flatLandFx=true;
        }
        if(com.legacybridge.LegacyPagamosDimension.active()&&!pagamosFx){
            var type=com.legacybridge.LegacyPagamosDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXNether(type){
                @Override public org.joml.Vector3fc getFogColor(net.minecraft.core.world.World w,double x,double y,double z,float angle,float tick){return new org.joml.Vector3f(.03f,.03f,.09f);}
                @Override public void playerAnimationTick(net.minecraft.core.world.World w,net.minecraft.core.entity.player.Player p){}
            });pagamosFx=true;
        }
        if(com.legacybridge.LegacyMoonDimension.active()&&!moonFx){
            var type=com.legacybridge.LegacyMoonDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type){
                @Override public org.joml.Vector3fc getFogColor(net.minecraft.core.world.World w,double x,double y,double z,float angle,float tick){return new org.joml.Vector3f(0,0,0);}
            }.setHasAurora(false).setHasGround(false).setHasClouds(false));
            moonFx=true;
        }
        if(com.legacybridge.LegacyNamekDimension.active()&&!namekFx){
            for(var dim:com.legacybridge.LegacyNamekDimension.dimensions()){var type=dim.defaultWorldType;if(dim.id==109)net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXNether(type));else net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type).setHasAurora(false));}namekFx=true;
        }
        if(com.legacybridge.LegacyMangoTwilightDimension.active()&&!twilightFx){
            var type=com.legacybridge.LegacyMangoTwilightDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type).setHasAurora(false));
            twilightFx=true;
        }
        if(LegacyAetherDimension.active()&&!fxRegistered){
            var type=LegacyAetherDimension.registeredDimension().defaultWorldType;
            net.minecraft.client.render.worldtype.WorldTypeFXDispatcher.getInstance().addDispatch(new net.minecraft.client.render.worldtype.WorldTypeFXOverworld(type){
                @Override public org.joml.Vector3fc getFogColor(net.minecraft.core.world.World w,double x,double y,double z,float angle,float tick){

                    float d=Math.max(0f,Math.min(1f,(float)Math.cos(angle*Math.PI*2)*2f+.5f));
                    return new org.joml.Vector3f(128/255f*(d*.94f+.06f),128/255f*(d*.94f+.06f),160/255f*(d*.91f+.09f));
                }
            }.setHasAurora(false).setCloudHeight(8f).setHasGround(false));
            fxRegistered=true;
        }
        if(m.isMultiplayerWorld()){player=world=null;dwell=0;remoteAetherVisual(m);return;}
        resetRemote();
        if((!LegacyAetherDimension.active()&&!com.legacybridge.LegacyPagamosDimension.active()&&!com.legacybridge.LegacyMoonDimension.active()&&!com.legacybridge.LegacyNamekDimension.active()&&!com.legacybridge.LegacyMangoTwilightDimension.active())||m.currentWorld==null||m.thePlayer==null||!m.thePlayer.isAlive()||m.isMultiplayerWorld()) {player=null;world=null;dwell=0;return;}
        com.legacybridge.LegacyMoonDimension.playerTick(m.thePlayer);
        if(world!=m.currentWorld||player!=m.thePlayer){world=m.currentWorld;player=m.thePlayer;dwell=0;cooldown=10;}
        var p=m.thePlayer;
        boolean touching=false,aether=false,ice=false,moon=false,twilight=false;int namek=0;

        for(int x=(int)Math.floor(p.bb.minX+1e-5);x<=(int)Math.floor(p.bb.maxX-1e-5);x++)
        for(int y=(int)Math.floor(p.bb.minY+1e-5);y<=(int)Math.floor(p.bb.maxY-1e-5);y++)
        for(int z=(int)Math.floor(p.bb.minZ+1e-5);z<=(int)Math.floor(p.bb.maxZ-1e-5);z++) {
            var block=m.currentWorld.getBlockType(new TilePos(x,y,z));
            aether|=LegacyAetherDimension.isPortal(block);
            twilight|=com.legacybridge.LegacyMangoTwilightDimension.isPortal(block);
            ice|=com.legacybridge.LegacyPagamosDimension.isPortal(block);
            moon|=com.legacybridge.LegacyMoonDimension.isPortal(block);int realm=com.legacybridge.LegacyNamekDimension.portalId(block);if(realm!=0)namek=realm;
        }
        if(p.vehicle!=null||p.passenger!=null){ice=false;moon=false;twilight=false;namek=0;}
        touching|=aether||ice||moon||twilight||namek!=0;
        if(Boolean.getBoolean("legacybridge.aether.trace")&&touching&&(dwell==0||dwell%20==0))System.out.println("[Aether travel] touching at "+p.x+","+p.y+","+p.z+" dwell="+dwell);


        if(cooldown>0){if(touching)cooldown=10;else cooldown--;dwell=0;return;}
        if(!touching){dwell=Math.max(0,dwell-4);return;}






        int before=dwell;
        ++dwell;
        if(aether)publishAetherVisual(p,before,dwell);
        if(dwell<80)return;
        dwell=0;cooldown=10;
        if(twilight){com.legacybridge.client.LegacyMangoTwilightTravel.use(m,p.dimension==7?0:7);}else if(namek!=0){m.usePortal(p.dimension==namek?0:namek,null);}else if(moon){int id=com.legacybridge.LegacyMoonDimension.ID;m.usePortal(p.dimension==id?0:id,null);}else usePortal(ice?-2:3);
        if(aether&&m.thePlayer!=null&&m.thePlayer!=p)publishAetherVisual(m.thePlayer,79,80);
    }
    private static void resetRemote(){remoteConnection=remotePlayer=remoteWorld=null;remoteDwell=remoteCooldown=remoteDim=0;}

    private static void remoteAetherVisual(Minecraft m){
        var p=m.thePlayer;var connection=m.getSendQueue();
        if(!LegacyAetherDimension.active()||!(m.currentWorld instanceof net.minecraft.client.world.WorldClientMP)||p==null||!p.isAlive()||p.world!=m.currentWorld||connection==null){resetRemote();return;}
        if(connection!=remoteConnection){resetRemote();remoteConnection=connection;}
        if(remotePlayer!=p||remoteWorld!=m.currentWorld||remoteDim!=p.dimension){
            boolean changed=remotePlayer!=null&&remoteDim!=p.dimension;
            boolean arrival=changed&&remoteDwell>0&&(remoteDim==LegacyAetherDimension.ID||p.dimension==LegacyAetherDimension.ID);
            remotePlayer=p;remoteWorld=m.currentWorld;remoteDim=p.dimension;remoteDwell=0;remoteCooldown=changed?10:0;
            if(arrival)publishAetherVisual(p,79,80);
            return;
        }
        boolean touch=LegacyAetherDimension.touchingPortal(p);
        if(remoteCooldown>0){remoteCooldown=touch?10:remoteCooldown-1;remoteDwell=0;return;}
        if(!touch){remoteDwell=Math.max(0,remoteDwell-4);return;}
        int before=remoteDwell;remoteDwell=Math.min(80,remoteDwell+1);publishAetherVisual(p,before,remoteDwell);
    }
    private static void publishAetherVisual(net.minecraft.core.entity.player.Player p,int before,int after){
        p.portalID=net.minecraft.core.block.Blocks.PORTAL_NETHER.id();
        p.portalColor=net.minecraft.core.util.helper.DyeColor.PURPLE;
        p.prevTimeInPortal=before/80f;
        p.timeInPortal=after/80f;

    }
    public static boolean allowOriginalVoidReturn(Minecraft m){return m!=null&&!m.isMultiplayerWorld();}
    public static double voidReturnY(){
        Minecraft m=Minecraft.getMinecraft();
        if(m==null||m.currentWorld==null||m.thePlayer==null||m.thePlayer.dimension!=0)return 127d;
        return LegacyAetherDimension.safeFallArrivalY(m.currentWorld,m.thePlayer.x,m.thePlayer.z);
    }

    public static void usePortal(int dimension){
        Minecraft m=Minecraft.getMinecraft();
        if(m==null||m.currentWorld==null||m.thePlayer==null||!m.thePlayer.isAlive()||m.isMultiplayerWorld())return;
        if(dimension==2&&com.legacybridge.LegacyBiosphereDimension.active()){int id=com.legacybridge.LegacyBiosphereDimension.ID;m.usePortal(m.thePlayer.dimension==id?0:id,null);return;}
        if(dimension==105&&com.legacybridge.LegacyFlatLandDimension.active()){m.usePortal(m.thePlayer.dimension==105?0:105,null);return;}
        if(dimension==-2&&com.legacybridge.LegacyPagamosDimension.active()){int id=com.legacybridge.LegacyPagamosDimension.ID;m.usePortal(m.thePlayer.dimension==id?0:id,null);return;}
        if(dimension==com.legacybridge.LegacyLabyrinthDimension.ID&&com.legacybridge.LegacyLabyrinthDimension.active()){m.usePortal(m.thePlayer.dimension==dimension?0:dimension,null);return;}
        if(!LegacyAetherDimension.active()||dimension!=3)return;
        int target=m.thePlayer.dimension==3?0:3;
        if(target==0&&m.thePlayer.y< -2d){



            var p=m.thePlayer;
            LegacyAetherDimension.beginVoidReturn();
            try {
                p.moveTo(p.x,127d,p.z,p.yRot,0f);
                m.usePortal(target,null);
                if(m.thePlayer!=null&&m.currentWorld!=null&&m.thePlayer.dimension==0){
                    var arrival=m.thePlayer;
                    arrival.moveTo(arrival.x,LegacyAetherDimension.safeFallArrivalY(m.currentWorld,arrival.x,arrival.z),arrival.z,arrival.yRot,0f);
                }
            } finally {LegacyAetherDimension.endVoidReturn();}
            return;
        }
        m.usePortal(target,null);
    }
}
