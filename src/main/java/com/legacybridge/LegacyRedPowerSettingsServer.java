package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.WeakHashMap;


public final class LegacyRedPowerSettingsServer {
    private LegacyRedPowerSettingsServer(){}
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final WeakHashMap<PlayerServer,Session> sessions=new WeakHashMap<>();
    private record Session(WeakReference<TileEntity> tile,WeakReference<Object> handler,int mode,long token,long expires){}
    public static synchronized void open(Player actor,TileEntity tile,int mode){
        if(!(actor instanceof PlayerServer p)||p.playerNetServerHandler==null||!LegacyRedPowerSettings.validTarget(p,tile)||LegacyRedPowerSettings.mode(tile)!=mode)return;
        try{
            var v=LegacyRedPowerSettings.values(tile,mode);long token=RANDOM.nextLong();var pos=tile.tilePos;
            sessions.put(p,new Session(new WeakReference<>(tile),new WeakReference<>(p.playerNetServerHandler),mode,token,System.nanoTime()+600_000_000_000L));
            var buffer=ByteBuffer.allocate(46).put((byte)1).putLong(token).putInt(pos.x()).putInt(pos.y()).putInt(pos.z()).put((byte)mode).putLong(v.interval()).putInt(v.max()).putInt(v.inc()).putInt(v.dec()).putInt(v.count());
            p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyRedPowerSettings.OPEN,buffer.array()));
        }catch(ReflectiveOperationException|RuntimeException bad){sessions.remove(p);Logger.warn("[rp-settings] source session failed: "+bad);}
    }
    public static synchronized boolean receive(PlayerServer p,PacketCustomPayload packet){
        if(!LegacyRedPowerSettings.EDIT.equals(packet.channel))return false;
        if(p==null||packet.data==null||packet.data.length!=30)return true;
        Session s=sessions.get(p);if(s==null)return true;
        TileEntity tile=s.tile.get();if(s.handler.get()!=p.playerNetServerHandler||System.nanoTime()>s.expires||!LegacyRedPowerSettings.validTarget(p,tile)){sessions.remove(p);return true;}
        var b=ByteBuffer.wrap(packet.data);int version=b.get()&255;long token=b.getLong();int mode=b.get()&255;
        var v=new LegacyRedPowerSettings.Values(b.getLong(),b.getInt(),b.getInt(),b.getInt(),0);
        if(version!=1||token!=s.token||mode!=s.mode||LegacyRedPowerSettings.mode(tile)!=mode||!LegacyRedPowerSettings.validEdit(mode,v))return true;
        sessions.remove(p);
        try{
            LegacyRedPowerSettings.apply(tile,mode,v,false);
            if(mode==LegacyRedPowerSettings.COUNTER)tile.getClass().getMethod("updateBlockChange").invoke(tile);
            tile.setChanged();tile.worldObj.updateTileEntityChunkAndSendToPlayer(tile.tilePos,tile);
        }catch(ReflectiveOperationException|RuntimeException bad){Logger.warn("[rp-settings] source edit rejected: "+bad);}
        return true;
    }
}
