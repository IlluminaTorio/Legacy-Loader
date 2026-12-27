package forge;


public abstract class NetworkMod extends net.minecraft.src.BaseModMp {
    public boolean clientSideRequired() { return false; }
    public boolean serverSideRequired() { return false; }
}
