package com.legacybridge.bridge;

import com.legacybridge.Logger;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.server.entity.player.PlayerServer;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.WeakHashMap;

public final class Enchanting73Network {
    public static final String HELLO = "LB73:Enchant1";
    public static final String OPEN = "LB73:Table1";
    public static final String SELECT = "LB73:Apply1";
    public static final String SCORE = "LB73:Score1";
    public static final String TABLE = "googy.betterwithenchanting.block.entity.TileEntityEnchantmentTable";
    public static final String MENU = "googy.betterwithenchanting.inventory.ContainerEnchantmentTable";

    public interface Window {
        int legacybridge$nextEnchantWindow();
    }

    private static final class State {
        WeakReference<MenuAbstract> menu = new WeakReference<>(null);
        long visit;
    }

    private static final WeakHashMap<PlayerServer, State> READY = new WeakHashMap<>();

    private Enchanting73Network() {}

    public static void open(Object actor, Object table) {
        PlayerServer player = (PlayerServer) actor;
        if (table == null || !TABLE.equals(table.getClass().getName()) || !(table instanceof TileEntity)
                || player.playerNetServerHandler == null) return;
        State state = READY.get(player);
        if (state == null) {
            player.sendMessage("Install Legacy Loader 1.15.5 or later with Better With Enchanting to use this table online.");
            return;
        }
        try {
            Class<?> type = Class.forName(MENU, true, table.getClass().getClassLoader());
            MenuAbstract next = (MenuAbstract) type.getConstructor(ContainerInventory.class, table.getClass())
                    .newInstance(player.inventory, table);
            if (!next.stillValid(player)) return;
            player.containerMenu.onCraftGuiClosed(player);
            next.containerId = ((Window) player).legacybridge$nextEnchantWindow();
            player.containerMenu = next;
            state.menu = new WeakReference<>(next);
            state.visit++;
            player.playerNetServerHandler.sendPacket(new PacketCustomPayload(OPEN, ByteBuffer.allocate(16)
                    .putInt(next.containerId).putLong(state.visit).putInt(player.score).array()));
            next.addSlotListener(player);
        } catch (ReflectiveOperationException | LinkageError e) {
            Logger.warn("[bta73] Could not open network enchantment table: " + e);
        }
    }

    public static void teleport(Object actor, double x, double y, double z) {
        PlayerServer player = (PlayerServer) actor;
        if (player.playerNetServerHandler != null) {
            player.playerNetServerHandler.teleport(x, y, z);
        } else {
            player.moveTo(x, y, z, player.yRot, player.xRot);
        }
    }

    public static boolean receive(PlayerServer player, PacketCustomPayload packet) {
        if (HELLO.equals(packet.channel)) {
            if (packet.data != null && packet.data.length == 1 && packet.data[0] == 1) {
                if (!READY.containsKey(player)) READY.put(player, new State());
            }
            return true;
        }
        if (!SELECT.equals(packet.channel)) return false;
        if (packet.data == null || packet.data.length != 13) return true;
        State state = READY.get(player);
        MenuAbstract menu = player.containerMenu;
        if (state == null || state.menu.get() != menu || menu == null) return true;
        ByteBuffer data = ByteBuffer.wrap(packet.data);
        int id = data.getInt();
        long visit = data.getLong();
        int option = data.get();
        if (id != menu.containerId || visit != state.visit || option < 0 || option >= 3 || !menu.stillValid(player)) return true;
        try {
            Object table = menu.getClass().getField("enchantmentTable").get(menu);
            TileEntity tile = (TileEntity) table;
            if (tile.tilePos == null || player.world.getTileEntity(tile.tilePos.x(), tile.tilePos.y(), tile.tilePos.z()) != tile) return true;
            if (Boolean.TRUE.equals(menu.getClass().getMethod("enchantItem", Player.class, int.class).invoke(menu, player, option))) {
                player.playerNetServerHandler.sendPacket(new PacketCustomPayload(SCORE, ByteBuffer.allocate(16)
                        .putInt(id).putLong(visit).putInt(player.score).array()));
                menu.broadcastChanges();
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            Logger.warn("[bta73] Network enchantment failed: " + e);
        }
        return true;
    }
}
