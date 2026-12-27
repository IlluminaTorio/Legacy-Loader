package com.legacybridge.client;
import com.legacybridge.VanillaBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;


public final class LegacyMagicMiningClient{
 public static void effect(World world,int x,int y,int z,int id,int data,boolean destroy){
  Minecraft mc=Minecraft.getMinecraft();if(mc==null||mc.currentWorld!=world||mc.particleEngine==null)return;
  var pos=new TilePos(x,y,z);
  if(destroy){if(VanillaBlocks.byLegacyId(id) instanceof Block<?> b)mc.particleEngine.destroy(pos,b.id(),data);}
  else if(id>=0&&id<6)mc.particleEngine.crack(pos,Side.fromId(id));
 }
}
