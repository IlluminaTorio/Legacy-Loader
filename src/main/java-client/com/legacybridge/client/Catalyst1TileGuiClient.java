package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.compat.catalyst1.Catalyst;
import com.legacybridge.compat.catalyst1.TileGuiProtocol;
import com.legacybridge.compat.catalyst1.energy.impl.ContainerEnergy;
import com.legacybridge.compat.catalyst1.energy.impl.TileEntityEnergyConductor;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketContainerClose;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntity;


public final class Catalyst1TileGuiClient {
    private Catalyst1TileGuiClient() {}
    private static final class Session {
        final WeakReference<PacketHandlerClient> handler;
        final WeakReference<World> world;
        final WeakReference<Player> player;
        final TileGuiProtocol.RegistryView registry;
        boolean ready;
        int attempts=0,ticks;
        long visit;
        WeakReference<MenuAbstract> menu=new WeakReference<>(null);
        WeakReference<TileEntity> tile=new WeakReference<>(null);
        Session(PacketHandlerClient h,Minecraft mc,TileGuiProtocol.RegistryView r){handler=new WeakReference<>(h);world=new WeakReference<>(mc.currentWorld);player=new WeakReference<>(mc.thePlayer);registry=r;}
    }
    private static Session active;
    public static void login(PacketHandlerClient handler,Minecraft mc){
        TileGuiProtocol.RegistryView r=TileGuiProtocol.registry();
        active=r==null?null:new Session(handler,mc,r);
        if(active!=null)hello(active,handler);
    }
    private static void hello(Session s,PacketHandlerClient h){s.attempts++;h.addToSendQueue(new PacketCustomPayload(TileGuiProtocol.HELLO,s.registry.digest()));}
    public static void tick(PacketHandlerClient handler,Minecraft mc){
        Session s=active;
        if(s==null||s.handler.get()!=handler||mc.getSendQueue()!=handler||mc.currentWorld==null||mc.thePlayer==null)return;
        if(s.world.get()!=mc.currentWorld||s.player.get()!=mc.thePlayer){login(handler,mc);return;}
        if(s.ready||s.attempts>=3)return;
        if(++s.ticks>=40){s.ticks=0;hello(s,handler);}
    }
    public static void disconnect(PacketHandlerClient h){if(active!=null&&active.handler.get()==h)active=null;}
    public static boolean receive(PacketHandlerClient handler,Minecraft mc,PacketCustomPayload packet){
        boolean ack=TileGuiProtocol.ACK.equals(packet.channel),open=TileGuiProtocol.OPEN.equals(packet.channel),data=TileGuiProtocol.DATA.equals(packet.channel),energy=TileGuiProtocol.ENERGY.equals(packet.channel);
        if(!ack&&!open&&!data&&!energy)return false;
        Session s=active;
        if(s==null||s.handler.get()!=handler||mc.getSendQueue()!=handler||s.world.get()!=mc.currentWorld||s.player.get()!=mc.thePlayer||packet.data==null)return true;
        if(ack){if(packet.data.length==32&&MessageDigest.isEqual(s.registry.digest(),packet.data))s.ready=true;return true;}
        if(!s.ready||mc.currentWorld==null||!mc.currentWorld.isClientSide||mc.thePlayer==null)return true;
        ByteBuffer b=ByteBuffer.wrap(packet.data);
        if(data||energy){
            if(packet.data.length!=(energy?TileGuiProtocol.ENERGY_SIZE:TileGuiProtocol.DATA_SIZE))return true;
            int window=b.getInt();long visit=b.getLong();
            MenuAbstract menu=s.menu.get();
            if(menu!=null&&menu==mc.thePlayer.containerMenu&&menu.containerId==window&&visit==s.visit&&mc.currentScreen instanceof ScreenContainerAbstract screen&&screen.inventorySlots==menu&&TileGuiProtocol.validTarget(mc.thePlayer,s.tile.get())){
                try{
                    if(energy){if(menu instanceof ContainerEnergy old&&old.tile instanceof TileEntityEnergyConductor)old.updateClientEnergy(b.getInt(),b.getInt(),b.getInt(),b.getInt());}
                    else{int id=b.getInt(),value=b.getInt();if(id>=0&&id<=65535)menu.setData(id,value);}
                }catch(RuntimeException|LinkageError e){Logger.warn("[catalyst1] Original progress update failed: "+e);mc.thePlayer.closeScreen();}
            }
            return true;
        }
        if(packet.data.length!=TileGuiProtocol.OPEN_SIZE)return true;
        int window=b.getInt();long visit=b.getLong();int ordinal=b.getInt();int x=b.getInt(),y=b.getInt(),z=b.getInt(),slots=b.getInt();
        if(window<1||window>100||visit<=s.visit)return true;
        if(ordinal<0||ordinal>=s.registry.keys().size()||slots<=0||slots>TileGuiProtocol.MAX_SLOTS){handler.addToSendQueue(new PacketContainerClose(window));return true;}
        s.visit=visit;
        try{
            var p=mc.thePlayer;var w=mc.currentWorld;
            if(y<w.getWorldType().getMinY(w)||y>w.getWorldType().getMaxY(w)||!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))throw new IllegalStateException("Original tile is not loaded");
            var tile=w.getTileEntity(new TilePos(x,y,z));var e=Catalyst.GUIS.getItem(s.registry.keys().get(ordinal));
            if(e==null||tile==null||!e.inventoryClass.isInstance(tile)||!TileGuiProtocol.validTarget(p,tile)||e.guiClass==null||!ScreenContainerAbstract.class.isAssignableFrom(e.guiClass))throw new IllegalStateException("Original client tile/screen mismatch");
            ScreenContainerAbstract screen=(ScreenContainerAbstract)TileGuiProtocol.construct(e.guiClass,p,tile);
            MenuAbstract menu=screen.inventorySlots;
            if(menu==null||!e.containerClass.isInstance(menu)||menu.slots.size()!=slots)throw new IllegalStateException("Original client menu shape mismatch");
            menu.containerId=window;mc.displayScreen(screen);p.containerMenu=menu;s.menu=new WeakReference<>(menu);s.tile=new WeakReference<>(tile);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[catalyst1] Original remote client screen could not open: "+e);handler.addToSendQueue(new PacketContainerClose(window));}
        return true;
    }
}
