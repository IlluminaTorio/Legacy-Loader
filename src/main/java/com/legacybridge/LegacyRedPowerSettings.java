package com.legacybridge;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.world.World;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.Packet;




public final class LegacyRedPowerSettings {
    private LegacyRedPowerSettings(){}
    public static final String OPEN="LL:RPSettings", EDIT="LL:RPEdit";
    public static final int TIMER=1, COUNTER=2;
    public record Values(long interval,int max,int inc,int dec,int count){}
    public static int mode(TileEntity tile){
        if(!LegacyTileDescriptions.sourceTile(tile))return 0;
        return switch(tile.getClass().getName()){
            case "eloraam.intred.TileTimer","eloraam.intred.TileSequencer" -> TIMER;
            case "eloraam.intred.TileCounter" -> COUNTER;
            default -> 0;
        };
    }
    public static Values values(TileEntity t,int mode)throws ReflectiveOperationException{
        Class<?> c=t.getClass();
        return mode==TIMER?new Values(((Number)c.getMethod("GetInterval").invoke(t)).longValue(),0,0,0,0):
            new Values(0,c.getField("CountMax").getInt(t),c.getField("Inc").getInt(t),c.getField("Dec").getInt(t),c.getField("Count").getInt(t));
    }
    public static boolean validEdit(int mode,Values v){
        if(mode==TIMER)return v.interval>=4L&&v.interval<=Integer.MAX_VALUE&&v.max==0&&v.inc==0&&v.dec==0;


        return mode==COUNTER&&v.interval==0&&v.max>=1&&v.max<=Integer.MAX_VALUE/2&&v.inc>=1&&v.inc<=v.max&&v.dec>=1&&v.dec<=v.max;
    }
    public static void apply(TileEntity tile,int mode,Values edit,boolean includeCount)throws ReflectiveOperationException{
        Class<?> c=tile.getClass();
        if(mode==TIMER){c.getMethod("SetInterval",long.class).invoke(tile,edit.interval);return;}
        c.getField("CountMax").setInt(tile,edit.max);c.getField("Inc").setInt(tile,Math.min(edit.inc,edit.max));c.getField("Dec").setInt(tile,Math.min(edit.dec,edit.max));
        int count=includeCount?edit.count:c.getField("Count").getInt(tile);
        c.getField("Count").setInt(tile,Math.max(0,Math.min(count,edit.max)));
    }
    public static boolean validTarget(Player p,TileEntity t){
        if(p==null||t==null||p.world==null||t.worldObj!=p.world||t.tilePos==null||t.isInvalid()||!p.isAlive()||p.hasNoPhysics())return false;
        var pos=t.tilePos;
        return p.world.isBlockLoaded(pos)&&p.distanceToSqr(pos.x()+.5,pos.y()+.5,pos.z()+.5)<=64.0&&p.world.getTileEntity(pos)==t;
    }
    public static void open(World world,Player player,TileEntity tile,int mode){
        if(world==null||player==null||tile==null||mode(tile)!=mode)return;
        if(FabricLoader.getInstance().getEnvironmentType()==EnvType.SERVER){LegacyRedPowerSettingsServer.open(player,tile,mode);return;}
        try{Class.forName("com.legacybridge.client.LegacyRedPowerSettingsClient").getMethod("openLocal",World.class,Player.class,TileEntity.class,int.class).invoke(null,world,player,tile,mode);}
        catch(ReflectiveOperationException|LinkageError bad){Logger.warn("[rp-settings] local source screen failed: "+bad);}
    }


    public static void submitLegacy(Packet packet){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT||!LegacyTileDescriptions.sourcePacket(packet))return;
        try{Class.forName("com.legacybridge.client.LegacyRedPowerSettingsClient").getMethod("submit",Packet.class).invoke(null,packet);}
        catch(ReflectiveOperationException|LinkageError bad){Logger.warn("[rp-settings] source edit failed: "+bad);}
    }
}
