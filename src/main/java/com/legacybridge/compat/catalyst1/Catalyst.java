package com.legacybridge.compat.catalyst1;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.data.registry.Registry;
import net.minecraft.core.entity.player.Player;
import com.legacybridge.compat.catalyst1.core.util.MpGuiEntry;

public final class Catalyst {
    public static final Registry<MpGuiEntry> GUIS=new Registry<>();
    public static void displayGui(Player player,TileEntity tile,String id){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER){TileGuiServer.open(player,tile,id);return;}
        com.legacybridge.client.LegacyCatalyst1Client.open(player,tile,GUIS.getItem(id));
    }
}
