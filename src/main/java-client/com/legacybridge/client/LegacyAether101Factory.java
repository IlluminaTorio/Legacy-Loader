package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.Session;
import net.minecraft.core.world.World;

                                                                             
                                                                             
public final class LegacyAether101Factory {
    private LegacyAether101Factory(){}
    public static Player create(Minecraft mc,World world){
        if(mc==null||world==null||mc.session==null)return null;
        LegacyClassLoader loader=LegacyClassLoader.sharedOrNull();
        if(loader==null||loader.jarOfClass("EntityPlayerAether")==null||loader.jarOfClass("mod_Aether")==null
                ||loader.jarOfClass("InventoryPlayerMoreSlots")==null)return null;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("EntityPlayerAether");
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try{
            Class<?> type=Class.forName("EntityPlayerAether",true,loader);
            if(!PlayerLocal.class.isAssignableFrom(type)||!LegacyAether101State.Access.class.isAssignableFrom(type))
                throw new IllegalStateException("Missing scoped Aether 1.01 player remap");
            PlayerLocal p=(PlayerLocal)type.getConstructor(Minecraft.class,World.class,Session.class,int.class)
                    .newInstance(mc,world,mc.session,world.dimension.id);
            LegacyAether101State.Access access=(LegacyAether101State.Access)p;
            if(access.lb$aetherInventory()==null||access.lb$aetherInventory().armorInventory.length!=12)
                throw new IllegalStateException("Original Aether 1.01 inventory was not created");
            if(mc.thePlayer!=null) LegacyAether101State.copyDuringRespawn(mc.thePlayer,p);
            LegacyAether101State.clearConsumedKeepItems(access.lb$aetherInventory());
            Logger.info("[Aether101] native local player: "+p.getClass().getName()+", original 12-slot inventory");
            return p;
        }catch(Throwable failure){
            Logger.warn("[Aether101] cannot create original local player safely: "+failure);
            failure.printStackTrace();
            return null;
        }finally{if(owner!=null)BridgeRuntime.popOwner();}
    }
}
