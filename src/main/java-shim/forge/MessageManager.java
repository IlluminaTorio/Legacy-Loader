package forge;

import java.util.*;
import net.minecraft.core.net.NetworkManager;


public final class MessageManager {
    private static final MessageManager INSTANCE=new MessageManager();
    private final Map<NetworkManager,Map<String,List<IPacketHandler>>> channels=new WeakHashMap<>();
    public static MessageManager getInstance(){return INSTANCE;}
    public synchronized boolean registerChannel(NetworkManager network,IPacketHandler handler,String channel) {
        if(channel==null||channel.isEmpty()||handler==null)return false;
        var list=channels.computeIfAbsent(network,n->new HashMap<>()).computeIfAbsent(channel,k->new ArrayList<>());
        if(list.contains(handler)) return false;
        list.add(handler);
        return true;
    }
    public void dispatchIncomingMessage(NetworkManager network,String channel,byte[] data) {
        List<IPacketHandler> handlers;
        synchronized(this) { handlers=List.copyOf(channels.getOrDefault(network,Map.of()).getOrDefault(channel,List.of())); }
        for(var h:handlers)h.onPacketData(network,channel,data);
    }
}
