package com.legacybridge;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.BlockDoor;
import net.minecraft.src.IBlockAccess;
import org.joml.primitives.AABBd;







public final class LegacyMultiuseDoorGeometryCompat {
    private static final String ORIGINAL="c8c5346f2e107e2b5b11f62486286df002554d4f9ae1d00438c44b23899c4714";
    private record GateMethod(Method method){}
    private static final GateMethod NO_GATE=new GateMethod(null);
    private static final ClassValue<GateMethod> gates=new ClassValue<>(){
        @Override protected GateMethod computeValue(Class<?> type){
            if(!"MUDoorB".equals(type.getName()))return NO_GATE;
            var owner=BridgeRuntime.ownerOfClass("mod_MultiuseDoors");
            if(owner==null||!"multiusedoors".equals(owner.id)||owner.jar==null||owner.classLoader!=type.getClassLoader())return NO_GATE;
            try{
                String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(owner.jar.toPath())));
                if(!ORIGINAL.equals(hash))return NO_GATE;
                return new GateMethod(type.getMethod("getDoorType",IBlockAccess.class,int.class,int.class,int.class));
            }catch(Exception|LinkageError failure){return NO_GATE;}
        }
    };
    private LegacyMultiuseDoorGeometryCompat(){}
    public static AABBd gateBounds(BlockDoor door,WorldSource source,TilePosc pos){
        if(source==null||pos==null||door.vanillaStatic)return null;
        var method=gates.get(door.getClass()).method();if(method==null)return null;
        try{
            IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyWorldSourceAccess(source);
            int type=(int)method.invoke(door,access,pos.x(),pos.y(),pos.z());
            if(type>=16&&type<20)return door.lb$originalStateBounds(source,pos);
            if(type>=4&&type%8>3){







                if(source instanceof net.minecraft.core.world.World){
                    var original=BlockDoor.lb$selectionLocal(door.lb$originalSelection(source,pos),pos);
                    if(original!=null)return original;
                }
                return new AABBd(0,0,0,1,1,1);
            }
            return null;
        }catch(Exception|LinkageError failure){return null;}
    }
}
