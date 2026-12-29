package com.legacybridge.compat.catalyst1;

import com.legacybridge.compat.catalyst1.core.util.MpGuiEntry;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.menu.MenuAbstract;


public final class TileGuiProtocol {
    private TileGuiProtocol() {}
    public static final String HELLO="LL:CatalystTile1Hello", ACK="LL:CatalystTile1Ack", OPEN="LL:CatalystTile1Open", DATA="LL:CatalystTile1Data", ENERGY="LL:CatalystTile1Energy";
    public static final int OPEN_SIZE=32, DATA_SIZE=20, ENERGY_SIZE=28, MAX_SLOTS=1024, MAX_ENTRIES=1024;
    public record RegistryView(List<String> keys,byte[] digest) {}
    public static RegistryView registry() {
        if(Catalyst.GUIS.size()==0||Catalyst.GUIS.size()>MAX_ENTRIES)return null;
        ArrayList<String> keys=new ArrayList<>();
        for(String k:Catalyst.GUIS.keySet()){
            MpGuiEntry e=Catalyst.GUIS.getItem(k);
            if(e!=null&&e.inventoryClass!=null&&e.containerClass!=null&&TileEntity.class.isAssignableFrom(e.inventoryClass)&&MenuAbstract.class.isAssignableFrom(e.containerClass))keys.add(k);
        }
        if(keys.isEmpty())return null;keys.sort(String::compareTo);
        try {
            MessageDigest d=MessageDigest.getInstance("SHA-256");
            add(d,"LL Catalyst tile GUI protocol 1");
            for(String key:keys){
                MpGuiEntry e=Catalyst.GUIS.getItem(key);
                if(e==null||e.inventoryClass==null||e.containerClass==null||!TileEntity.class.isAssignableFrom(e.inventoryClass)||!MenuAbstract.class.isAssignableFrom(e.containerClass))return null;
                add(d,key);add(d,e.inventoryClass.getName());add(d,e.containerClass.getName());
            }
            return new RegistryView(List.copyOf(keys),d.digest());
        } catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    private static void add(MessageDigest d,String text){byte[] b=text.getBytes(StandardCharsets.UTF_8);d.update(ByteBuffer.allocate(4).putInt(b.length).array());d.update(b);}
    public static boolean validTarget(Player p,TileEntity t){
        if(p==null||t==null||p.world==null||t.worldObj!=p.world||t.tilePos==null||t.isInvalid())return false;
        var pos=t.tilePos;
        return pos.y()>=p.world.getWorldType().getMinY(p.world)&&pos.y()<=p.world.getWorldType().getMaxY(p.world)&&p.distanceToSqr(pos.x()+0.5,pos.y()+0.5,pos.z()+0.5)<=64.0
                &&p.world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16))&&p.world.getTileEntity(pos)==t;
    }
    public static Object construct(Class<?> type,Player p,TileEntity t)throws ReflectiveOperationException {
        if(type==null)throw new NoSuchMethodException("Missing registered source class");
        java.lang.reflect.Constructor<?> match=null;
        for(var c:type.getConstructors()){
            var args=c.getParameterTypes();
            if(args.length==2&&args[0].isInstance(p.inventory)&&args[1].isInstance(t)){
                if(match!=null)throw new NoSuchMethodException("Ambiguous registered source constructor: "+type.getName());
                match=c;
            }
        }
        if(match==null)throw new NoSuchMethodException("No registered source constructor: "+type.getName());
        return match.newInstance(p.inventory,t);
    }
}
