package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.chunk.provider.ChunkProviderThreaded;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.ChunkPosc;
import net.minecraft.core.world.pos.TilePosc;









public final class LegacyFarChunkAccess {
    private LegacyFarChunkAccess() {}
    private static boolean threaded(World w) {
        return w != null && !LegacyEngineBridge.spIsRemote(w)
            && w.getChunkProvider() instanceof ChunkProviderThreaded;
    }
    private static boolean actual(World w, TilePosc p) {
        return w.isChunkLoaded(Math.floorDiv(p.x(),16),Math.floorDiv(p.z(),16));
    }
    private static boolean valid(World w, TilePosc p) {
        return p != null && p.inBounds(w);
    }
    public static boolean restoreExisting(World w, TilePosc p) {
        if (!threaded(w) || !valid(w,p) || actual(w,p)) return false;
        return load(w,p,false);
    }
    public static boolean ensure(World w, TilePosc p, boolean mayCreate) {
        if (!threaded(w)) return true;
        if (!valid(w,p)) return false;
        if (actual(w,p)) return true;

        w.getChunk(p);
        if (actual(w,p)) return true;
        return load(w,p,mayCreate);
    }




    private record ForcedChunk(World world, int x, int z) {}
    private static final ThreadLocal<ForcedChunk> FORCED = new ThreadLocal<>();
    public static boolean forceExact(World w, ChunkPosc requested) {
        var scope=FORCED.get();
        return scope!=null && scope.world==w && requested!=null
            && scope.x==requested.x() && scope.z==requested.z();
    }
    private static boolean load(World w, TilePosc p, boolean mayCreate) {
        ChunkPos cp = new ChunkPos(Math.floorDiv(p.x(),16),Math.floorDiv(p.z(),16));
        if (!mayCreate && !w.getChunkProvider().chunkExists(cp)) return false;
        var old = FORCED.get();
        try {
            FORCED.set(new ForcedChunk(w,cp.x,cp.z));
            Chunk c = w.getChunk(cp);
            return c != null && c.pos.x == cp.x && c.pos.z == cp.z && actual(w,p);
        } finally {
            if(old==null)FORCED.remove();else FORCED.set(old);
        }
    }

    private static final Map<World,ArrayList<Pin>> PINS = new WeakHashMap<>();
    private record Pin(WeakReference<Player> player, WeakReference<Object> menu,
                       WeakReference<TileEntity> tile, int x, int z) {}
    public static void pinCurrentMenu(Player p, Object legacy, LegacyChestContainer adapter) {
        if (p==null || !(legacy instanceof TileEntity tile) || !threaded(p.world)
                || tile.worldObj != p.world || tile.isInvalid() || p.containerMenu==null
                || !p.containerMenu.slots.stream().anyMatch(s->s.getContainer()==adapter)) return;
        var pos=tile.tilePos;
        var world=p.world;var menu=p.containerMenu;


        if(pos==null || !actual(world,pos))return;
        synchronized(PINS) {
            ArrayList<Pin> pins=PINS.computeIfAbsent(world,k->new ArrayList<>());
            pins.removeIf(pin->pin.player.get()==null||pin.player.get()==p);
            pins.add(new Pin(new WeakReference<>(p),new WeakReference<>(menu),
                    new WeakReference<>(tile),Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16)));
        }
    }
    public static boolean isPinned(World w, int x,int z) {
        synchronized(PINS) {
            ArrayList<Pin> pins=PINS.get(w);if(pins==null)return false;
            pins.removeIf(pin->{
                var p=pin.player.get(); var m=pin.menu.get(); var t=pin.tile.get();
                return p==null||p.world!=w||m==null||p.containerMenu!=m||t==null||t.isInvalid()||t.worldObj!=w;
            });
            if(pins.isEmpty()){PINS.remove(w);return false;}
            return pins.stream().anyMatch(pin->pin.x==x&&pin.z==z);
        }
    }
}
