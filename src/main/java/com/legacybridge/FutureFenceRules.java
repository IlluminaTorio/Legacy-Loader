package com.legacybridge;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IBlockAccess;




public final class FutureFenceRules {
    private FutureFenceRules(){}
    public interface Fence { boolean ll$sourceFenceConnect(IBlockAccess access,int x,int y,int z); }
    public static IBlockAccess access(WorldSource world,Object shim){


        var authored=LegacyContentRegistry.blockOf(shim);
        String ownerId=authored!=null&&authored.registered&&authored.shimBlock==shim?authored.modId:null;
        return new LegacyWorldSourceAccess(world){
            @Override public int getBlockId(int x,int y,int z){
                var actual=world.getBlockType(new TilePos(x,y,z));
                if(actual==Blocks.FENCE_GATE_PLANKS_OAK)return 107;
                Object source=LegacyContentRegistry.shimOf(actual);
                if(source==null&&actual!=null){
                    var logic=actual.getLogic();
                    if(logic instanceof net.minecraft.src.Block b)source=b;
                    else if(logic instanceof net.minecraft.src.BlockLogicLegacy wrapped)source=wrapped.legacyBlock;
                }
                var pending=LegacyContentRegistry.blockOf(source);
                if(pending!=null&&pending.registered&&pending.btaBlock==actual)
                    return ownerId!=null&&ownerId.equals(pending.modId)?pending.legacyId:-1;
                return super.getBlockId(x,y,z);
            }
        };
    }
}
