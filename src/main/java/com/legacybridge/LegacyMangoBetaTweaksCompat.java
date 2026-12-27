package com.legacybridge;

import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import net.minecraft.core.block.*;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.animal.MobSheep;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.vehicle.*;
import net.minecraft.core.item.*;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;



public final class LegacyMangoBetaTweaksCompat {
 private static volatile Properties options;
 private static volatile int boosters=2;
 private static final String SOURCE="7ccf5d3b895bf390af54c918a8e2ae497828fd11eb2b813b7a241dfcdecaa3d2";
 private LegacyMangoBetaTweaksCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||c.jar==null||!"betatweaks".equals(c.id))return false;
  try(var z=new ZipFile(c.jar)){
   var e=z.getEntry("mod_BetaTweaks.class");if(e==null)return false;
   String h=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
   if(!SOURCE.equals(h))return false;
   var boost=z.getEntry("MangoBoosters.class");
   if(boost==null||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,boost))).equals("07fe7b033a530ed0c3d086e74227bdfdeb991a110d22008e40bbceda5f953fc7"))return false;
   var conf=new Properties();Path file=FabricPaths.gameDir().resolve("config/BetaTweaks.cfg");
   if(Files.isRegularFile(file))try(var in=Files.newBufferedReader(file)){conf.load(in);}
   options=conf;int old=flag("minecartBoosters")?0:2;
   try{boosters=Integer.parseInt(conf.getProperty("minecartBoosterMode",Integer.toString(old)).trim().split("\\s+")[0]);}catch(NumberFormatException ex){boosters=old;}
   if(boosters<0||boosters>2)boosters=old;
   c.version="1.2.2 (Mango native gameplay bridge)";
   c.skipped.put("old GUI/IDResolver","Superseded by native BTA GUI, registry and gameplay hooks; configuration retained");
   Logger.info("[Mango BetaTweaks] native gameplay settings active; cart mode="+boosters);
   return true;
  }catch(Exception|LinkageError err){return false;}
 }


 static boolean parseFlag(String value){
  int from=0,to=value.length();
  while(from<to&&value.charAt(from)<=0x20)from++;
  while(to>from&&value.charAt(to-1)<=0x20)to--;
  return to-from>=4&&value.regionMatches(true,from,"true",0,4)
      &&(to-from==4||value.charAt(from+4)==' '||(value.charAt(from+4)>='\t'&&value.charAt(from+4)<='\r'));
 }
 public static boolean flag(String key){var p=options;return p!=null&&parseFlag(p.getProperty(key,"false"));}
 public static boolean hidden(Block<?> b){return flag("hideLongGrass")&&(b==Blocks.TALLGRASS||b==Blocks.TALLGRASS_FERN)||flag("hideDeadBush")&&b==Blocks.DEADBUSH;}
 public static boolean ladder(Mob m){return flag("ladderGaps")&&m.world!=null&&m.bb!=null&&m.world.getBlock((int)Math.floor(m.x),(int)Math.floor(m.bb.minY)+1,(int)Math.floor(m.z))==Blocks.LADDER_OAK;}
 public static void sheep(Mob mob,Entity attacker){
  if(!flag("punchSheepForWool")||!(attacker instanceof Player p)||!(mob instanceof MobSheep sheep)||sheep.world.isClientSide||sheep.getSheared()||p.getGamemode()==Gamemodes.CREATIVE)return;
  sheep.setSheared(true);Random r=sheep.world.rand;
  int count=2+r.nextInt(3);
  for(int j=0;j<count;j++){
   var dropped=sheep.dropItem(new ItemStack(Blocks.WOOL.id(),1,sheep.getFleeceColor().blockMeta),1.0f);
   if(dropped!=null){dropped.yd+=r.nextFloat()*.05f;dropped.xd+=(r.nextFloat()-r.nextFloat())*.1f;dropped.zd+=(r.nextFloat()-r.nextFloat())*.1f;}
  }
 }
 public static boolean tnt(BlockLogicTNT logic,World w,TilePosc pos,Player p){
  if(!flag("lightTNTwithFist")||logic.block!=Blocks.TNT||p.getGamemode()==Gamemodes.CREATIVE||w.isClientSide||w.getBlockType(pos)!=Blocks.TNT)return false;
  logic.ignite(w,p,pos,true);return true;
 }

 public static boolean carts(){return options!=null&&boosters!=2;}
 public static void keepDirection(Entity e,double oldX,double oldZ,double minimum){
  if(!carts()||e.getPassenger()==null)return;
  double s=oldX*oldX+oldZ*oldZ;
  if(s<minimum*minimum||e.xd*oldX+e.zd*oldZ>=0)return;
  double f=Math.sqrt((e.xd*e.xd+e.zd*e.zd)/s);e.xd=oldX*f;e.zd=oldZ*f;
 }
 private static void pushCart(Entity a,Entity b){
  double dx=b.x-a.x,dz=b.z-a.z,d2=dx*dx+dz*dz;
  if(d2<9.999999747378752E-5)return;
  double d=(float)Math.sqrt(d2);dx/=d;dz/=d;
  double q=Math.min(1,1/d)*.10000000149011612*(1-a.pushthrough)*.5;dx*=q;dz*=q;
  double ox=a.xd,oz=a.zd;
  a.xd=a.xd*.20000000298023224+(b.xd-dx);a.zd=a.zd*.20000000298023224+(b.zd-dz);
  keepDirection(a,ox,oz,.05);
  b.xd*=.699999988079071;b.zd*=.699999988079071;
 }
 public static void worldTick(World w){
  if(options==null||w.isClientSide)return;
  Set<Long> pairs=new HashSet<>();
  for(var ent:List.copyOf(w.entities)){
   if(ent instanceof EntityMinecart a&&boosters==0&&!a.removed){
    var bb=a.bb;var area=new AABBd(bb.minX-.20000000298023224,bb.minY,bb.minZ-.20000000298023224,bb.maxX+.20000000298023224,bb.maxY,bb.maxZ+.20000000298023224);
    for(Entity b:w.getEntitiesWithinAABBExcludingEntity(a,area)){
     if(!(b instanceof EntityMinecart)||!b.isPushable()||b.removed||a==b)continue;
     int x=System.identityHashCode(a),z=System.identityHashCode(b);long key=((long)Math.min(x,z)<<32)|(Math.max(x,z)&0xffffffffL);if(!pairs.add(key))continue;
     double va=a.xd*a.xd+a.zd*a.zd,vb=b.xd*b.xd+b.zd*b.zd;
     Entity slow=va<=vb?a:b,fast=slow==a?b:a;pushCart(slow,fast);pushCart(fast,slow);
    }
   }
   if(ent instanceof EntityBoat boat&&flag("boatElevators")&&!boat.removed){
    var b=boat.bb;double submerged=0;
    for(int i=0;i<5;i++){
     double lo=b.minY+(b.maxY-b.minY)*i/5.0-.125,hi=b.minY+(b.maxY-b.minY)*(i+1)/5.0-.125;
     if(w.isAABBInMaterial(new AABBd(b.minX,lo,b.minZ,b.maxX,hi,b.maxZ),Materials.WATER))submerged+=.2;
    }
    if(submerged>=.9999)boat.move(0,.039999999105930328/2.5-.0070000002160668373,0);
   }
  }
 }
}
