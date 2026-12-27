package forge;

public interface IPacketHandler {
    void onPacketData(net.minecraft.core.net.NetworkManager manager,String channel,byte[] data);
}
