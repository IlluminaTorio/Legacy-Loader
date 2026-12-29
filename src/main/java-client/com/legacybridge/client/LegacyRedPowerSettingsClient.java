package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.world.WorldClientMP;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;


public final class LegacyRedPowerSettingsClient {
    private LegacyRedPowerSettingsClient(){}
    private record Session(WeakReference<TileEntity> tile,WeakReference<PacketHandlerClient> handler,int mode,long token){}
    private static Session session;
    public static void openLocal(World world,Player p,TileEntity t,int mode)throws ReflectiveOperationException{
        if(world instanceof WorldClientMP)return;
        openScreen(p,t,mode);
    }
    private static void openScreen(Player p,TileEntity t,int mode)throws ReflectiveOperationException{
        Class<?> gui=Class.forName(mode==LegacyRedPowerSettings.TIMER?"eloraam.intred.GuiTimer":"eloraam.intred.GuiCounter",true,t.getClass().getClassLoader());
        java.lang.reflect.Constructor<?> match=null;
        for(var c:gui.getConstructors())if(c.getParameterCount()==1&&c.getParameterTypes()[0].isInstance(t)){if(match!=null)throw new NoSuchMethodException("ambiguous RP settings screen");match=c;}
        if(match==null)throw new NoSuchMethodException("source RP settings constructor");
        LegacyGuiBridge.openGui(p,t,(net.minecraft.src.GuiScreen)match.newInstance(t));
    }
    public static boolean receive(PacketHandlerClient handler,Minecraft mc,WorldClientMP world,PacketCustomPayload msg){
        if(!LegacyRedPowerSettings.OPEN.equals(msg.channel))return false;
        if(mc==null||mc.thePlayer==null||world==null||mc.currentWorld!=world||msg.data==null||msg.data.length!=46)return true;
        try{
            var b=ByteBuffer.wrap(msg.data);if((b.get()&255)!=1)return true;long token=b.getLong();var pos=new TilePos(b.getInt(),b.getInt(),b.getInt());int mode=b.get()&255;
            var v=new LegacyRedPowerSettings.Values(b.getLong(),b.getInt(),b.getInt(),b.getInt(),b.getInt());
            if(!world.isBlockLoaded(pos))return true;TileEntity tile=world.getTileEntity(pos);
            if(LegacyRedPowerSettings.mode(tile)!=mode||!LegacyRedPowerSettings.validTarget(mc.thePlayer,tile)||!LegacyRedPowerSettings.validEdit(mode,v))return true;
            LegacyRedPowerSettings.apply(tile,mode,v,true);
            session=new Session(new WeakReference<>(tile),new WeakReference<>(handler),mode,token);openScreen(mc.thePlayer,tile,mode);
        }catch(ReflectiveOperationException|RuntimeException bad){session=null;Logger.warn("[rp-settings] remote source screen failed: "+bad);}
        return true;
    }
    public static void submit(Packet packet)throws ReflectiveOperationException{
        Session s=session;if(s==null)return;var mc=Minecraft.getMinecraft();TileEntity tile=s.tile.get();PacketHandlerClient handler=s.handler.get();
        if(mc.thePlayer==null||!(mc.currentWorld instanceof WorldClientMP)||handler==null||!LegacyRedPowerSettings.validTarget(mc.thePlayer,tile)||LegacyRedPowerSettings.mode(tile)!=s.mode){session=null;return;}
        Class<?> type=packet.getClass();var pos=tile.tilePos;
        if(type.getField("xCoord").getInt(packet)!=pos.x()||type.getField("yCoord").getInt(packet)!=pos.y()||type.getField("zCoord").getInt(packet)!=pos.z())return;
        var v=LegacyRedPowerSettings.values(tile,s.mode);if(!LegacyRedPowerSettings.validEdit(s.mode,v))return;
        session=null;var b=ByteBuffer.allocate(30).put((byte)1).putLong(s.token).put((byte)s.mode).putLong(v.interval()).putInt(v.max()).putInt(v.inc()).putInt(v.dec());
        handler.addToSendQueue(new PacketCustomPayload(LegacyRedPowerSettings.EDIT,b.array()));
    }
}
