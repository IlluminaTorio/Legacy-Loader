package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.bridge.Enchanting73Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.core.entity.player.Player;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import java.nio.ByteBuffer;

public final class Enchanting73Client {
    private static final String SCREEN = "googy.betterwithenchanting.gui.GuiEnchantmentTable";
    private static PacketHandlerClient active;
    private static long visit;
    private static int window;

    private Enchanting73Client() {}

    public static void login(PacketHandlerClient handler) {
        active = null;
        visit = 0;
        window = 0;
        try {
            Class.forName(SCREEN, false, Enchanting73Client.class.getClassLoader());
            handler.addToSendQueue(new PacketCustomPayload(Enchanting73Network.HELLO, new byte[] {1}));
        } catch (ClassNotFoundException | LinkageError ignored) {}
    }

    public static boolean receive(PacketHandlerClient handler, Minecraft mc, PacketCustomPayload packet) {
        boolean open = Enchanting73Network.OPEN.equals(packet.channel);
        if (!open && !Enchanting73Network.SCORE.equals(packet.channel)) return false;
        if (packet.data == null || packet.data.length != 16) return true;
        ByteBuffer data = ByteBuffer.wrap(packet.data);
        int id = data.getInt();
        long fresh = data.getLong();
        int score = data.getInt();
        if (id < 1 || id > 100 || fresh <= 0) return true;
        try {
            Class<?> mcType = Minecraft.class;
            Player player = (Player) mcType.getField("thePlayer").get(mc);
            if (player == null || mcType.getMethod("getSendQueue").invoke(mc) != handler) return true;
            if (!open) {
                if (handler == active && fresh == visit && id == window && player.containerMenu.containerId == id) player.score = score;
                return true;
            }
            ClassLoader loader = Enchanting73Client.class.getClassLoader();
            Class<?> tile = Class.forName(Enchanting73Network.TABLE, true, loader);
            Class<?> screenType = Class.forName(SCREEN, true, loader);
            ScreenContainerAbstract screen = (ScreenContainerAbstract) screenType.getConstructor(ContainerInventory.class, tile)
                    .newInstance(player.inventory, tile.getConstructor().newInstance());
            mcType.getMethod("displayScreen", Screen.class).invoke(mc, screen);
            player.containerMenu = screen.inventorySlots;
            screen.inventorySlots.containerId = id;
            player.score = score;
            active = handler;
            visit = fresh;
            window = id;
        } catch (ReflectiveOperationException | LinkageError e) {
            Logger.warn("[bta73] Could not display network enchantment table: " + e);
        }
        return true;
    }

    public static Packet select(int id, int option) {
        if (active == null || id != window || visit <= 0 || option < 0 || option >= 3) {
            return new PacketCustomPayload(Enchanting73Network.SELECT, new byte[0]);
        }
        return new PacketCustomPayload(Enchanting73Network.SELECT, ByteBuffer.allocate(13)
                .putInt(id).putLong(visit).put((byte) option).array());
    }
}
