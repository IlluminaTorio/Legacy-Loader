package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyIdMap;
import com.legacybridge.VanillaBlocks;
import com.legacybridge.LegacyVanillaVariants;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityFallingBlock;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

                                                                             
public final class LegacyPhysicsBridge {
    private LegacyPhysicsBridge(){}
    public static boolean inWeb(Entity entity){return entity.stuckInCobweb;}
    public static void inWeb(Entity entity,boolean value){entity.stuckInCobweb=value;}
    private static TilePos pos(double x,double y,double z){return new TilePos((int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z));}
    private static Block<?> source(World w,double x,double y,double z,int id){
        if(w==null||id<=0)return null;
        Block<?> at=w.getBlockType(pos(x,y,z));
        return at!=null&&(LegacyVanillaVariants.family(at)==id||LegacyIdMap.legacyBlockId(at)==id||at.id()==id)?at:null;
    }
                                                                           
                                                                          
                                                                        
    public static int fallingNativeId(World w,double x,double y,double z,int id){
        if(id<=0)return 0;
        var at=source(w,x,y,z,id);if(at!=null)return at.id();
        var owner=BridgeRuntime.owner(null);
        if(owner!=null){Object own=LegacyIdMap.blockHandleById(owner.id,id);if(own instanceof Block<?> b)return b.id();}
        var stock=VanillaBlocks.byLegacyId(id);if(stock instanceof Block<?> b)return b.id();
        if(LegacyIdMap.blockIdConflicted(id))return 0;
        return LegacyIdMap.blockBta(id);
    }
    public static int fallingMeta(World w,double x,double y,double z,int id){
        return source(w,x,y,z,id)==null?0:w.getBlockData(pos(x,y,z));
    }
       
                                                                            
                                                                          
                                                                             
                                                                            
       
    public static void initializeFalling(EntityFallingBlock entity,World w,double x,double y,double z,int id){
        if(entity.carriedBlock.blockId>0&&source(w,x,y,z,id)==null)entity.hasRemovedBlock=true;
    }
    public static int fallingBlockId(EntityFallingBlock entity){
        if(entity.carriedBlock==null)return 0;
        int family=LegacyVanillaVariants.family(entity.carriedBlock.block());
        return family>0?family:LegacyIdMap.blockLegacy(entity.carriedBlock.blockId);
    }
    public static void fallingBlockId(EntityFallingBlock entity,int id){
        if(entity.carriedBlock==null)return;
        if(LegacyVanillaVariants.family(entity.carriedBlock.block())==id)return;
        int target=fallingNativeId(entity.world,entity.x,entity.y,entity.z,id);
        if(target!=entity.carriedBlock.blockId){
            entity.carriedBlock.blockId=target;entity.carriedBlock.metadata=0;
        }
    }
}
