package com.legacybridge;

import java.io.*;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.*;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.src.GuiContainer;



public final class LegacyBetaGuiServer {

    private record Context(Player player,TileEntity tile){}
    private static final ThreadLocal<Context> CONTEXT=new ThreadLocal<>();
    private static final WeakHashMap<PlayerServer,Peer> PEERS=new WeakHashMap<>();
    private static final class Peer { final WeakReference<Object> handler;long visit;int sequence,lastWindow,wheelProcess=-1;WeakReference<LegacyBetaMenu> menu=new WeakReference<>(null);Peer(PlayerServer p){handler=new WeakReference<>(p.playerNetServerHandler);} }
    public static Object begin(Player p,TileEntity t){Context old=CONTEXT.get();CONTEXT.set(new Context(p,t));return old;}
    public static void end(Object old){if(old==null)CONTEXT.remove();else CONTEXT.set((Context)old);}
    public static boolean open(Object obj){
        Context c=CONTEXT.get();if(c==null||!(c.player instanceof PlayerServer p))return false;
        if(!(obj instanceof GuiContainer gui)||!LegacyBetaGuiProtocol.allowed(gui.getClass(),c.tile)||!com.legacybridge.compat.catalyst1.TileGuiProtocol.validTarget(p,c.tile))return true;
        Peer peer=PEERS.get(p);if(peer==null||peer.handler.get()!=p.playerNetServerHandler){p.sendMessage("Matching Legacy Loader client required to open this legacy machine.");return true;}
        try{return openPrepared(p,c.tile,gui.container(),gui.getClass().getName(),LegacyBetaGuiProtocol.fingerprint(gui.getClass()));}
        catch(java.io.IOException e){Logger.warn("[beta-gui] source fingerprint unavailable: "+e);return true;}
    }
    public static boolean openWheel(Player p,TileEntity tile){
        if(!(p instanceof PlayerServer server)||!LegacyBetaGuiProtocol.namedWheel(LegacyBetaGuiProtocol.BNB_WHEEL_SCREEN,tile)||!com.legacybridge.compat.catalyst1.TileGuiProtocol.validTarget(p,tile))return false;
        try{return openPrepared(server,tile,LegacyBetaGuiProtocol.wheelContainer(p,tile),LegacyBetaGuiProtocol.BNB_WHEEL_SCREEN,LegacyBetaGuiProtocol.wheelFingerprint(tile));}
        catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError failure){Logger.warn("[beta-gui] original BNB wheel open failed: "+failure);return true;}
    }
    private static boolean openPrepared(PlayerServer p,TileEntity tile,net.minecraft.src.Container legacy,String guiName,String sourceHash){
        Peer peer=PEERS.get(p);if(peer==null||peer.handler.get()!=p.playerNetServerHandler){p.sendMessage("Matching Legacy Loader client required to open this legacy machine.");return true;}
        if(legacy==null||legacy.size()<1||legacy.size()>256||legacy.containerPlayerView()==null)return true;
        try{
            LegacyBetaMenu menu=new LegacyBetaMenu(p,tile,legacy);
            p.containerMenu.onCraftGuiClosed(p);
            menu.containerId=((com.legacybridge.compat.catalyst1.TileGuiServer.Window)p).legacybridge$nextCatalystWindow();
            peer.menu=new WeakReference<>(menu);peer.lastWindow=menu.containerId;peer.visit++;peer.sequence=0;peer.wheelProcess=-1;p.containerMenu=menu;
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(DataOutputStream out=new DataOutputStream(bytes)){var pos=tile.tilePos;out.writeInt(menu.containerId);out.writeLong(peer.visit);out.writeInt(pos.x());out.writeInt(pos.y());out.writeInt(pos.z());out.writeInt(menu.slots.size());out.writeUTF(guiName);out.writeUTF(sourceHash);}
            p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyBetaGuiProtocol.OPEN,bytes.toByteArray()));
            final long visit=peer.visit;legacy.crafters.add(new net.minecraft.src.ICrafting(){
                public void updateCraftingInventoryInfo(net.minecraft.src.Container c,int id,int value){if(c==legacy&&p.containerMenu==menu&&menu.stillValid(p)&&id>=0&&id<65536)p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyBetaGuiProtocol.DATA,java.nio.ByteBuffer.allocate(20).putInt(menu.containerId).putLong(visit).putInt(id).putInt(value).array()));}
                public void sendProgressBarUpdate(int containerId,int id,int value){updateCraftingInventoryInfo(legacy,id,value);}
                public void sendSlotContents(Object c,int slot,net.minecraft.src.ItemStack stack){}
            });
            menu.addSlotListener(p);
            Logger.info("[beta-gui] authoritative original menu open "+guiName+" slots="+menu.slots.size());
        }catch(Exception|LinkageError e){Logger.warn("[beta-gui] open failed: "+e);if(p.containerMenu instanceof LegacyBetaMenu)p.usePersonalCraftingInventory();}
        return true;
    }
    public static void wheelProgress(LegacyBetaMenu menu){
        if(!(menu.owner instanceof PlayerServer p)||!LegacyBetaGuiProtocol.namedWheel(LegacyBetaGuiProtocol.BNB_WHEEL_SCREEN,menu.tile)||p.containerMenu!=menu||!menu.stillValid(p))return;
        Peer peer=PEERS.get(p);if(peer==null||peer.menu.get()!=menu)return;
        try{int process=LegacyBetaGuiProtocol.wheelProcess(menu.tile);if(process>=0&&process<=200&&process!=peer.wheelProcess){peer.wheelProcess=process;p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyBetaGuiProtocol.DATA,java.nio.ByteBuffer.allocate(20).putInt(menu.containerId).putLong(peer.visit).putInt(LegacyBetaGuiProtocol.BNB_WHEEL_PROGRESS).putInt(process).array()));}}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[beta-gui] BNB source wheel progress failed: "+e);}
    }
    public static boolean staleClose(PlayerServer p,int id){Peer peer=PEERS.get(p);return peer!=null&&peer.handler.get()==p.playerNetServerHandler&&p.containerMenu!=null&&id!=p.containerMenu.containerId&&(p.containerMenu instanceof LegacyBetaMenu||peer.lastWindow==id&&id>0);}
    public static boolean receive(PlayerServer p,PacketCustomPayload packet){
        if(!LegacyBetaGuiProtocol.HELLO.equals(packet.channel)&&!LegacyBetaGuiProtocol.CLICK.equals(packet.channel))return false;
        if(p==null||p.playerNetServerHandler==null||packet.data==null)return true;
        if(LegacyBetaGuiProtocol.HELLO.equals(packet.channel)){if(packet.data.length==1&&packet.data[0]==1){Peer old=PEERS.get(p);if(old==null||old.handler.get()!=p.playerNetServerHandler)PEERS.put(p,new Peer(p));}return true;}
        if(packet.data.length!=22)return true;
        Peer peer=PEERS.get(p);if(peer==null||peer.handler.get()!=p.playerNetServerHandler||!(p.containerMenu instanceof LegacyBetaMenu menu)||peer.menu.get()!=menu)return true;
        try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(packet.data))){
            int window=d.readInt();long visit=d.readLong();int sequence=d.readInt(),slot=d.readInt(),button=d.readUnsignedByte(),shift=d.readUnsignedByte();
            if(window!=menu.containerId||visit!=peer.visit||sequence!=peer.sequence+1||button>1||shift>1||slot<0&&slot!=-999||slot>=menu.slots.size())return true;
            if(!menu.stillValid(p)){p.usePersonalCraftingInventory();return true;}
            peer.sequence=sequence;menu.legacy.slotClick(slot,button,shift!=0,p);p.inventory.setHeldItemStack(menu.cursor==null||menu.cursor.stackSize<=0?null:menu.cursor.toCore());menu.broadcastChanges();
            p.playerNetServerHandler.sendPacket(new PacketContainerSetSlot(-1,menu.getStateId(),-1,p.inventory.getHeldItemStack()));
        }catch(Exception|LinkageError e){Logger.warn("[beta-gui] rejected source click: "+e);p.usePersonalCraftingInventory();}
        return true;
    }
}
