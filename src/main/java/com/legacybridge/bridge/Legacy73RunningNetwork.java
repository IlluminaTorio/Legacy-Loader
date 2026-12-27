package com.legacybridge.bridge;
import java.io.*;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.entity.player.Player;
import turniplabs.halplibe.helper.network.NetworkHandler;
import turniplabs.halplibe.helper.network.NetworkMessage;
import turniplabs.halplibe.helper.network.UniversalPacket;

public final class Legacy73RunningNetwork {
 private static final String STATE="jamdoggie.staminamod.network.PacketSendStamina", DELTA="jamdoggie.staminamod.network.PacketAddStamina";
 private static int size(Packet source){String n=source.getClass().getName();if(n.equals(STATE))return 5;if(n.equals(DELTA))return 4;throw new IllegalArgumentException("Foreign stamina packet "+n);}
 public static void register(Class<?> type,boolean toServer,boolean toClient){String n=type.getName();if(!NetworkMessage.class.isAssignableFrom(type)||!(n.equals(STATE)&&toServer&&toClient||n.equals(DELTA)&&!toServer&&toClient))throw new IllegalArgumentException("Unexpected source stamina registration "+n);NetworkHandler.registerNetworkMessage(()->{try{return (NetworkMessage)type.getConstructor().newInstance();}catch(ReflectiveOperationException e){throw new IllegalStateException("Original source packet factory failed",e);}});}
 public static void encode(Packet source,UniversalPacket out){try{var bytes=new ByteArrayOutputStream();source.write(new DataOutputStream(bytes));byte[] payload=bytes.toByteArray();if(payload.length!=size(source))throw new IllegalStateException("Unexpected original stamina packet size");out.writeBytes(payload);}catch(IOException e){throw new IllegalStateException("Original stamina packet encode failed",e);}}
 public static boolean decode(Packet source,UniversalPacket in){try{byte[] bytes=new byte[size(source)];in.readBytes(bytes,bytes.length);float value=new DataInputStream(new ByteArrayInputStream(bytes)).readFloat();if(!Float.isFinite(value)||bytes.length==5&&(value<0||value>100||(bytes[4]&255)>1))return false;source.read(new DataInputStream(new ByteArrayInputStream(bytes)));return true;}catch(IOException|RuntimeException bad){return false;}}
 public static void serverReceive(Packet source,NetworkMessage.NetworkContext context,boolean valid){if(!valid||!source.getClass().getName().equals(STATE)||context.player==null)return;Server.accept(source,context.player);}
 public static void clientReceive(Packet source,NetworkMessage.NetworkContext context,boolean valid){if(!valid||context.player==null)return;Client.accept(source,context.player);}
 public static void sendPlayer(Player player,NetworkMessage message){if(player!=null)NetworkHandler.sendToPlayer(player,message);}
 public static void sendServer(NetworkMessage message){NetworkHandler.sendToServer(message);}
 private static final class Server {static void accept(Packet packet,Player player){if(player instanceof net.minecraft.server.entity.player.PlayerServer p&&p.playerNetServerHandler!=null)packet.handlePacket(p.playerNetServerHandler);}}
 private static final class Client {static void accept(Packet packet,Player player){var mc=net.minecraft.client.Minecraft.getMinecraft();if(mc!=null&&mc.thePlayer==player)try{var handler=mc.getClass().getMethod("getSendQueue").invoke(mc);if(handler instanceof net.minecraft.core.net.handler.PacketHandler nativeHandler)packet.handlePacket(nativeHandler);}catch(ReflectiveOperationException e){throw new IllegalStateException("Current client source connection unavailable",e);}}}
}
