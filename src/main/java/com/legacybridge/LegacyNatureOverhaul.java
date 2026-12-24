package com.legacybridge;
import java.util.*;
import net.minecraft.core.block.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.*;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import net.minecraft.core.item.tool.ItemToolAxe;
                                                                         
                                                                        
                                                                             
public final class LegacyNatureOverhaul{
 private static Class<?> mod;
 private static LegacyModContainer owner;
 public static void register(){
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_AutoForest"))try{
   if(c.jar==null||!LegacyArchiveCache.fingerprint(c.jar.toPath()).equals("bccf4ad15cf9b838c9137494a6abf5c317e79d98c27119607b6e1633ad8f77e9"))continue;
   owner=c;mod=m.getClass();if(VanillaBlocks.byLegacyId(48) instanceof Block<?> b)b.setTicking(true);
   Logger.info("[NatureOverhaul] native stock moss, flower and lumberjack hooks");return;
  }catch(Exception e){Logger.warn("[NatureOverhaul] setup "+e);}
 }
 private static Object field(String n)throws ReflectiveOperationException{return mod.getField(n).get(null);}
 private static Object value(Object o)throws ReflectiveOperationException{return o.getClass().getMethod("getValue").invoke(o);}
 private static Object option(String menu,String key)throws ReflectiveOperationException{var o=field(menu);return o.getClass().getMethod("getOption",String.class).invoke(o,key);}
 private static boolean is(World w,TilePosc p,int id){return w.getBlockType(p)==VanillaBlocks.byLegacyId(id);}
 private static boolean is(World w,int x,int y,int z,int id){return is(w,new TilePos(x,y,z),id);}
 private static boolean log(World w,int x,int y,int z){return w.getBlockType(new TilePos(x,y,z)).getLogic() instanceof BlockLogicLog;}
 private static boolean leaves(World w,int x,int y,int z){return w.getBlockType(new TilePos(x,y,z)).getLogic() instanceof BlockLogicLeavesBase;}
 private static boolean moss(World w,TilePosc p){if(!(VanillaBlocks.byLegacyId(48) instanceof Block<?> moss))return false;
  for(int x=p.x()-1;x<=p.x()+1;x++)for(int y=Math.max(1,p.y()-1);y<=p.y()+1;y++)for(int z=p.z()-1;z<=p.z()+1;z++)if(is(w,x,y,z,4)){w.setBlockTypeNotify(new TilePos(x,y,z),moss);return true;}
  return false;
 }
 public static void tick(World w,TilePosc p,Random random){
  if(mod==null||w.isClientSide||!is(w,p,48))return;
  try{if(!Boolean.TRUE.equals(value(field("mossGrows"))))return;double chance=1d/((Number)value(field("mossGrowthRate"))).doubleValue();
   BridgeRuntime.pushOwner(owner);try{chance=((Number)mod.getMethod("applyBiomeModifier",double.class,String.class,World.class,int.class,int.class).invoke(null,chance,"MossGrowth",w,p.x(),p.z())).doubleValue();}finally{BridgeRuntime.popOwner();}
   if(random.nextDouble()<chance)moss(w,p);
  }catch(Exception e){Logger.warn("[NatureOverhaul] source moss option "+e);}
 }
 public static boolean boneMeal(World w,TilePosc p,Player player,ItemStack stack){
  if(mod==null||stack==null||stack.getMetadata()!=15||stack.getItem()!=VanillaItems.byLegacyId(351))return false;
  boolean isMoss=is(w,p,48), flower=is(w,p,37)||is(w,p,38);if(!isMoss&&!flower)return false;
  if(w.isClientSide)return true;
  if(isMoss)moss(w,p);else{var b=w.getBlockType(p);w.entityJoinedWorld(new EntityItem(w,p.x()+.5,p.y()+.5,p.z()+.5,new ItemStack(b,1,w.getBlockData(p))));}
  if(player==null||player.getGamemode().hasItemDrops())stack.stackSize--;return true;
 }
 private static boolean tree(World w,int x,int y,int z,boolean ignoreSelf){
  int cur=y-1,checked=0;boolean ground=false;
  while(checked++<=16&&cur>=1){if(log(w,x,cur,z)){cur--;continue;}if(is(w,x,cur,z,2)||is(w,x,cur,z,3)){cur++;ground=true;}break;}
  if(!ground)return false;int layers=0;
  for(checked=0;checked<=16&&cur<w.getHeightBlocks()-1;checked++,cur++){
   if(log(w,x,cur,z)||cur==y&&ignoreSelf){if(leaves(w,x+1,cur,z)&&leaves(w,x-1,cur,z)&&leaves(w,x,cur,z+1)&&leaves(w,x,cur,z-1))layers++;continue;}
   return leaves(w,x,cur,z)&&layers>0;
  }return false;
 }
 public static void harvested(World w,TilePosc p,Player player){
  if(mod==null||w.isClientSide||player==null||!player.getGamemode().hasItemDrops()||!player.getClass().getName().contains("Player"))return;
  var held=player.inventory.getCurrentItem();if(held==null||!(held.getItem() instanceof ItemToolAxe))return;
  try{if(!Boolean.TRUE.equals(value(option("tree","Lumberjack"))))return;}catch(Exception e){Logger.warn("[NatureOverhaul] source lumberjack option "+e);return;}
  if(!tree(w,p.x(),p.y(),p.z(),true))return;
  int height=1;for(int y=p.y()-1;y>=1&&log(w,p.x(),y,p.z());y--)height++;for(int y=p.y()+1;y<w.getHeightBlocks()&&log(w,p.x(),y,p.z());y++)height++;
  final int maxY=Math.min(w.getHeightBlocks()-1,p.y()+height+5);var queue=new ArrayDeque<TilePos>();var seen=new HashSet<TilePos>();var drop=new ArrayList<TilePos>();
  queue.add(new TilePos(p.x(),p.y()+1,p.z()));
  int[][] dirs={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
  while(!queue.isEmpty()){
   var q=queue.removeFirst();if(!seen.add(q)||q.x()==p.x()&&q.y()==p.y()&&q.z()==p.z()||Math.abs(q.x()-p.x())>6||Math.abs(q.z()-p.z())>6||q.y()<p.y()||q.y()>maxY)continue;
   boolean l=log(w,q.x(),q.y(),q.z());if(!l&&!leaves(w,q.x(),q.y(),q.z()))continue;
   if(l&&(!tree(w,q.x(),q.y(),q.z(),false)||q.x()==p.x()&&q.z()==p.z()))drop.add(q);
   for(var d:dirs)queue.addLast(new TilePos(q.x()+d[0],q.y()+d[1],q.z()+d[2]));
  }
  for(var q:drop){var b=w.getBlockType(q);int meta=w.getBlockData(q);w.setBlockTypeNotify(q,Blocks.AIR);w.entityJoinedWorld(new EntityItem(w,q.x()+.5,q.y()+.5,q.z()+.5,new ItemStack(b,1,meta)));}
  if(!drop.isEmpty())held.damageItem(drop.size(),player);
 }
}
