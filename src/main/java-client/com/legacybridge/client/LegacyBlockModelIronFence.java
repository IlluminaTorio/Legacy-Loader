package com.legacybridge.client;
import java.util.*;
import net.minecraft.client.render.block.model.BlockModelFence;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.*;
import org.joml.primitives.AABBd;




@SuppressWarnings({"rawtypes","unchecked"})
public final class LegacyBlockModelIronFence extends BlockModelFence{
 private final com.legacybridge.FutureFenceRules.Fence sourceFence;
 public LegacyBlockModelIronFence(Block block){this(block,null);}
 public LegacyBlockModelIronFence(Block block,Object original){super(block);sourceFence=original instanceof com.legacybridge.FutureFenceRules.Fence f?f:null;}
 public static List<AABBd> boxes(boolean west,boolean east,boolean north,boolean south){
  List<AABBd> boxes=new ArrayList<>();boxes.add(new AABBd(.375,0,.375,.625,1,.625));
  boolean x=west||east,z=north||south;if(!x&&!z)x=true;
  double x0=west?0:.4375,x1=east?1:.5625,z0=north?0:.4375,z1=south?1:.5625;
  for(double y:new double[]{.75,.375}){
   if(x)boxes.add(new AABBd(x0,y,.4375,x1,y+.1875,.5625));
   if(z)boxes.add(new AABBd(.4375,y,z0,.5625,y+.1875,z1));
  }return boxes;
 }
 @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){
  var west=world.getBlockType(new TilePos(pos.x()-1,pos.y(),pos.z()))==block;
  var east=world.getBlockType(new TilePos(pos.x()+1,pos.y(),pos.z()))==block;
  var north=world.getBlockType(new TilePos(pos.x(),pos.y(),pos.z()-1))==block;
  var south=world.getBlockType(new TilePos(pos.x(),pos.y(),pos.z()+1))==block;
  if(sourceFence!=null){
   var access=com.legacybridge.FutureFenceRules.access(world,sourceFence);
   try{
    boolean w=sourceFence.ll$sourceFenceConnect(access,pos.x()-1,pos.y(),pos.z());
    boolean e=sourceFence.ll$sourceFenceConnect(access,pos.x()+1,pos.y(),pos.z());
    boolean n=sourceFence.ll$sourceFenceConnect(access,pos.x(),pos.y(),pos.z()-1);
    boolean s=sourceFence.ll$sourceFenceConnect(access,pos.x(),pos.y(),pos.z()+1);
    west=w;east=e;north=n;south=s;
   }catch(RuntimeException|LinkageError unavailable){ }
  }
  boolean rendered=false;for(var shape:boxes(west,east,north,south))rendered|=renderBlocks.renderStandardBlock(t,world,this,shape,pos);return rendered;
 }
}
