package com.legacybridge.client;
import com.legacybridge.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.*;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.GuiContainer;


public final class LegacyBetaGuiClient {
    private static PacketHandlerClient handler;
    private static long visit;
    private static int sequence;
    private static LegacyBetaMenu menu;
    private static net.minecraft.core.entity.player.Player lastPlayer;
    public static void login(PacketHandlerClient h,Minecraft mc){handler=h;visit=0;menu=null;lastPlayer=mc.thePlayer;if(LegacyModManager.loaded().isEmpty())return;h.addToSendQueue(new PacketCustomPayload(LegacyBetaGuiProtocol.HELLO,new byte[]{1}));}
    public static void disconnect(PacketHandlerClient h){if(handler==h){handler=null;menu=null;lastPlayer=null;}}
    public static void tick(PacketHandlerClient h,Minecraft mc){if(h==handler&&mc.thePlayer!=null&&mc.thePlayer!=lastPlayer){lastPlayer=mc.thePlayer;menu=null;visit=0;sequence=0;if(!LegacyModManager.loaded().isEmpty())h.addToSendQueue(new PacketCustomPayload(LegacyBetaGuiProtocol.HELLO,new byte[]{1}));}}
    public static boolean receive(PacketHandlerClient h,Minecraft mc,PacketCustomPayload packet){
        if(LegacyBetaGuiProtocol.DATA.equals(packet.channel)){if(h==handler&&menu!=null&&menu.owner.containerMenu==menu&&packet.data!=null&&packet.data.length==20){var b=java.nio.ByteBuffer.wrap(packet.data);int id=b.getInt();long v=b.getLong();int key=b.getInt(),value=b.getInt();if(id==menu.containerId&&v==visit&&key>=0&&key<65536)try{if(key==LegacyBetaGuiProtocol.BNB_WHEEL_PROGRESS&&LegacyBetaGuiProtocol.namedWheel(LegacyBetaGuiProtocol.BNB_WHEEL_SCREEN,menu.tile))LegacyBetaGuiProtocol.wheelProgress(menu.tile,value);else menu.legacy.updateProgressBar(key,value);}catch(ReflectiveOperationException|RuntimeException|LinkageError e){Logger.warn("[beta-gui] source progress failed: "+e);}}return true;}
        if(!LegacyBetaGuiProtocol.OPEN.equals(packet.channel))return false;
        if(h!=handler||packet.data==null||packet.data.length>512||packet.data.length<30)return true;
        int window=0;
        try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(packet.data))){
            window=d.readInt();long next=d.readLong();int x=d.readInt(),y=d.readInt(),z=d.readInt(),slots=d.readInt();String name=d.readUTF();String sourceHash=d.readUTF();
            if(window<1||window>100||next<=visit||slots<1||slots>256||d.available()!=0)throw new IllegalArgumentException("Invalid source GUI metadata");
            var p=mc.thePlayer;var w=mc.currentWorld;if(p==null||w==null||!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))throw new IllegalStateException("No source chunk");
            var tile=w.getTileEntity(new TilePos(x,y,z));if(!com.legacybridge.compat.catalyst1.TileGuiProtocol.validTarget(p,tile))throw new IllegalArgumentException("Invalid source tile");
            String pkg=tile.getClass().getPackageName();if((!name.startsWith(pkg.isEmpty()?"Gui":pkg+".Gui")&&!LegacyBetaGuiProtocol.namedWheel(name,tile))||name.length()>240)throw new IllegalArgumentException("Unrelated source GUI");
            Class<?> type=Class.forName(name,false,tile.getClass().getClassLoader());if(!LegacyBetaGuiProtocol.allowed(type,tile)||!sourceHash.equals(LegacyBetaGuiProtocol.fingerprint(type)))throw new IllegalArgumentException("Unverified source GUI");
            var gui=LegacyBetaGuiProtocol.construct(type,p,tile);
            if(gui.container()==null||gui.container().size()!=slots)throw new IllegalStateException("Source slot shape mismatch");
            var nextMenu=new LegacyBetaMenu(p,tile,gui.container());nextMenu.containerId=window;
            LegacyGuiBridge.openGui(p,tile,gui);p.containerMenu=nextMenu;menu=nextMenu;visit=next;sequence=0;
        }catch(Exception|LinkageError e){Logger.warn("[beta-gui] remote open refused: "+e);if(window>0)h.addToSendQueue(new PacketContainerClose(window));}
        return true;
    }
    public static boolean click(net.minecraft.src.Container c,int slot,int button,boolean shift){
        var m=menu;if(m==null||m.legacy!=c)return false;
        if(handler==null||m.owner.containerMenu!=m)return true;
        if(button<0||button>1)return true;
        try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(DataOutputStream d=new DataOutputStream(bytes)){d.writeInt(m.containerId);d.writeLong(visit);d.writeInt(++sequence);d.writeInt(slot);d.writeByte(button);d.writeByte(shift?1:0);}handler.addToSendQueue(new PacketCustomPayload(LegacyBetaGuiProtocol.CLICK,bytes.toByteArray()));}catch(IOException ignored){}
        return true;
    }
    public static boolean close(net.minecraft.src.Container c){
        var m=menu;if(m==null||m.legacy!=c)return false;menu=null;
        if(handler!=null&&m.owner.containerMenu==m){handler.addToSendQueue(new PacketContainerClose(m.containerId));m.owner.containerMenu=m.owner.inventoryMenu;}
        return true;
    }
}
