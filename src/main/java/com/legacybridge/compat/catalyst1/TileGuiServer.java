package com.legacybridge.compat.catalyst1;

import com.legacybridge.Logger;
import com.legacybridge.compat.catalyst1.energy.impl.ContainerEnergy;
import com.legacybridge.compat.catalyst1.energy.impl.TileEntityEnergyConductor;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;


public final class TileGuiServer {
    private TileGuiServer() {}
    public interface Window {int legacybridge$nextCatalystWindow();}
    private static final class State {
        final TileGuiProtocol.RegistryView registry;
        final WeakReference<PacketHandlerServer> handler;
        final WeakReference<PlayerServer> owner;
        final WeakReference<World> world;
        long lastAckTick=Long.MIN_VALUE;
        long visit;int lastWindowId;
        boolean energySent;int energy,capacity,receive,provide;
        WeakReference<MenuAbstract> menu=new WeakReference<>(null);
        WeakReference<TileEntity> tile=new WeakReference<>(null);
        State(TileGuiProtocol.RegistryView r,PlayerServer p){registry=r;owner=new WeakReference<>(p);handler=new WeakReference<>(p.playerNetServerHandler);world=new WeakReference<>(p.world);}
    }

    private static final Map<PlayerServer,State> SESSIONS=new WeakHashMap<>();
    private static State session(PlayerServer p){State s=SESSIONS.get(p);return p!=null&&s!=null&&s.owner.get()==p&&s.handler.get()==p.playerNetServerHandler&&s.world.get()==p.world&&p.playerNetServerHandler!=null?s:null;}
    private static State current(PlayerServer p){State s=session(p);return s!=null&&p.containerMenu!=null&&s.menu.get()==p.containerMenu?s:null;}
    public static boolean receive(PlayerServer p,PacketCustomPayload packet){
        if(!TileGuiProtocol.HELLO.equals(packet.channel))return TileGuiProtocol.ACK.equals(packet.channel)||TileGuiProtocol.OPEN.equals(packet.channel)||TileGuiProtocol.DATA.equals(packet.channel)||TileGuiProtocol.ENERGY.equals(packet.channel);
        if(p==null||p.playerNetServerHandler==null||packet.data==null||packet.data.length!=32)return true;
        State prior=session(p);
        TileGuiProtocol.RegistryView r=prior==null?TileGuiProtocol.registry():prior.registry;
        if(r==null||!MessageDigest.isEqual(r.digest(),packet.data))return true;
        if(prior==null){clearOldWorld(p);SESSIONS.remove(p);prior=new State(r,p);SESSIONS.put(p,prior);}
        if(prior.lastAckTick!=Long.MIN_VALUE&&p.tickCount>=prior.lastAckTick&&p.tickCount-prior.lastAckTick<10)return true;
        prior.lastAckTick=p.tickCount;
        p.playerNetServerHandler.sendPacket(new PacketCustomPayload(TileGuiProtocol.ACK,r.digest()));
        return true;
    }
    public static void open(Player actor,TileEntity tile,String key){
        if(!(actor instanceof PlayerServer p)||p.playerNetServerHandler==null||!TileGuiProtocol.validTarget(p,tile))return;
        State s=session(p);
        if(s==null){p.sendMessage("Install matching Legacy Loader and original Catalyst mods on both sides to use this machine online.");return;}
        int ordinal=s.registry.keys().indexOf(key);
        if(ordinal<0)return;
        var entry=Catalyst.GUIS.getItem(key);
        if(entry==null||!entry.inventoryClass.isInstance(tile))return;
        boolean installed=false;
        try{
            MenuAbstract next=(MenuAbstract)TileGuiProtocol.construct(entry.containerClass,p,tile);
            if(next.slots.isEmpty()||next.slots.size()>TileGuiProtocol.MAX_SLOTS||!next.stillValid(p))return;
            p.containerMenu.onCraftGuiClosed(p);
            next.containerId=((Window)p).legacybridge$nextCatalystWindow();
            p.containerMenu=next;s.lastWindowId=next.containerId;s.menu=new WeakReference<>(next);s.tile=new WeakReference<>(tile);s.visit++;s.energySent=false;installed=true;
            var pos=tile.tilePos;
            p.playerNetServerHandler.sendPacket(new PacketCustomPayload(TileGuiProtocol.OPEN,ByteBuffer.allocate(TileGuiProtocol.OPEN_SIZE)
                    .putInt(next.containerId).putLong(s.visit).putInt(ordinal).putInt(pos.x()).putInt(pos.y()).putInt(pos.z()).putInt(next.slots.size()).array()));
            next.addSlotListener(p);sendEnergy(p,s);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[catalyst1] Original remote tile screen could not open: "+e);if(installed&&current(p)!=null)close(p);}
    }
    public static boolean progress(PlayerServer p,MenuAbstract menu,int id,int value){
        State s=current(p);
        if(s==null||menu!=p.containerMenu)return false;
        if(TileGuiProtocol.validTarget(p,s.tile.get())&&id>=0&&id<=65535)p.playerNetServerHandler.sendPacket(new PacketCustomPayload(TileGuiProtocol.DATA,ByteBuffer.allocate(TileGuiProtocol.DATA_SIZE)
                .putInt(menu.containerId).putLong(s.visit).putInt(id).putInt(value).array()));
        return true;
    }
    public static boolean rejectClick(PlayerServer p){
        State s=current(p);
        if(s==null)return false;
        if(valid(p,s))return false;
        close(p);return true;
    }
    public static boolean staleClose(PlayerServer p,int id){
        State s=session(p);
        return s!=null&&p.containerMenu!=null&&id!=p.containerMenu.containerId&&(s.menu.get()==p.containerMenu||(s.lastWindowId>0&&id==s.lastWindowId));
    }
    public static void validate(PlayerServer p){clearOldWorld(p);State s=current(p);if(s!=null&&!valid(p,s))close(p);}
    public static void tick(PlayerServer p){validate(p);State s=current(p);if(s!=null)sendEnergy(p,s);}

    public static boolean closeNativeInvalid(PlayerServer p){if(current(p)==null)return false;close(p);return true;}
    private static void clearOldWorld(PlayerServer p){
        State s=SESSIONS.get(p);
        if(s!=null&&s.owner.get()==p&&s.handler.get()==p.playerNetServerHandler&&s.world.get()!=p.world){

            if(p.playerNetServerHandler!=null&&p.containerMenu!=null&&s.menu.get()==p.containerMenu)close(p);
            SESSIONS.remove(p);
        }
    }

    private static void sendEnergy(PlayerServer p,State s){
        if(!(p.containerMenu instanceof ContainerEnergy menu)||!(s.tile.get() instanceof TileEntityEnergyConductor t)||menu.tile!=t)return;
        int e=t.energy,c=t.capacity,r=t.maxReceive,v=t.maxProvide;
        if(s.energySent&&s.energy==e&&s.capacity==c&&s.receive==r&&s.provide==v)return;
        s.energySent=true;s.energy=e;s.capacity=c;s.receive=r;s.provide=v;
        p.playerNetServerHandler.sendPacket(new PacketCustomPayload(TileGuiProtocol.ENERGY,ByteBuffer.allocate(TileGuiProtocol.ENERGY_SIZE)
                .putInt(menu.containerId).putLong(s.visit).putInt(e).putInt(c).putInt(r).putInt(v).array()));
    }
    private static boolean valid(PlayerServer p,State s){
        try{return TileGuiProtocol.validTarget(p,s.tile.get())&&p.containerMenu.stillValid(p);}
        catch(RuntimeException|LinkageError e){Logger.warn("[catalyst1] Original menu validity callback failed: "+e);return false;}
    }
    private static void close(PlayerServer p){
        if(p.playerNetServerHandler!=null)p.usePersonalCraftingInventory();
    }
}
