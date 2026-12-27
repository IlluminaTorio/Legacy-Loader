package forge;

public interface IConnectionHandler {
    void onDisconnect(net.minecraft.core.net.NetworkManager manager,String message,Object[] args);
}
