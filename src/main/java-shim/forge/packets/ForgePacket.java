package forge.packets;

public abstract class ForgePacket {
    public abstract int getID();
    public abstract void writeData(java.io.DataOutputStream out) throws java.io.IOException;
    public abstract void readData(java.io.DataInputStream in) throws java.io.IOException;
}
