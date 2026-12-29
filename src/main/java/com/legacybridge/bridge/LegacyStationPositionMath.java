package com.legacybridge.bridge;
import com.legacybridge.LegacyClassLoader;
import net.minecraft.core.world.chunk.ChunkPosition;
import java.lang.reflect.Method;


public final class LegacyStationPositionMath{
 private static final String DIR="net.modificationstation.stationapi.api.util.math.Direction",AXIS=DIR+"$Axis";
 private record DirectionAccess(Method x,Method y,Method z){}
 private static final ClassValue<DirectionAccess> access=new ClassValue<>(){
  @Override protected DirectionAccess computeValue(Class<?> type){
   if(!type.getName().equals(DIR)||!(type.getClassLoader() instanceof LegacyClassLoader))throw new IllegalArgumentException("Expected original Station direction");
   try{return new DirectionAccess(type.getMethod("getOffsetX"),type.getMethod("getOffsetY"),type.getMethod("getOffsetZ"));}catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station direction unavailable",e);}
  }
 };
 private static final String MUTABLE="net.modificationstation.stationapi.api.util.math.MutableBlockPos";
 private static final String ROTATION="net.modificationstation.stationapi.api.util.BlockRotation";
 private static final ClassValue<Boolean> mutable=new ClassValue<>(){
  @Override protected Boolean computeValue(Class<?> type){
   for(Class<?> c=type;c!=null;c=c.getSuperclass())if(c.getName().equals(MUTABLE))return c.getClassLoader() instanceof LegacyClassLoader;
   return false;
  }
 };
 private LegacyStationPositionMath(){}
 public static boolean isSourceMutable(ChunkPosition p){return mutable.get(p.getClass());}
 public static void setX(ChunkPosition p,int v){((LegacyMutableStationPosition)p).legacybridge$setAxis(0,v);}
 public static void setY(ChunkPosition p,int v){((LegacyMutableStationPosition)p).legacybridge$setAxis(1,v);}
 public static void setZ(ChunkPosition p,int v){((LegacyMutableStationPosition)p).legacybridge$setAxis(2,v);}
 public static ChunkPosition immutable(ChunkPosition p){return isSourceMutable(p)?new ChunkPosition(p.x,p.y,p.z):p;}
 public static ChunkPosition add(ChunkPosition p,int x,int y,int z){return x==0&&y==0&&z==0?immutable(p):new ChunkPosition(p.x+x,p.y+y,p.z+z);}
 public static ChunkPosition add(ChunkPosition p,double x,double y,double z){return x==0d&&y==0d&&z==0d?immutable(p):new ChunkPosition(floor(p.x+x),floor(p.y+y),floor(p.z+z));}
 private static int floor(double x){int i=(int)x;return x<i?i-1:i;}
 public static ChunkPosition multiply(ChunkPosition p,int n){
  if(n==1)return immutable(p);
  if(n==0){var loader=LegacyClassLoader.sharedOrNull();if(loader!=null){try{return (ChunkPosition)Class.forName("net.modificationstation.stationapi.api.util.math.StationBlockPos",true,loader).getField("ORIGIN").get(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station origin unavailable",e);}}}
  return new ChunkPosition(p.x*n,p.y*n,p.z*n);
 }
 public static ChunkPosition rotate(ChunkPosition p,Object r){
  if(!(r instanceof Enum<?> rotation)||!rotation.getDeclaringClass().getName().equals(ROTATION)||!(rotation.getDeclaringClass().getClassLoader() instanceof LegacyClassLoader))throw new IllegalArgumentException("Expected original Station rotation");
  return switch(rotation.name()){case "NONE"->immutable(p);case "CLOCKWISE_90"->new ChunkPosition(-p.z,p.y,p.x);case "CLOCKWISE_180"->new ChunkPosition(-p.x,p.y,-p.z);case "COUNTERCLOCKWISE_90"->new ChunkPosition(p.z,p.y,-p.x);default->throw new IllegalArgumentException("Unknown source rotation");};
 }
 public static ChunkPosition withY(ChunkPosition p,int y){return new ChunkPosition(p.x,y,p.z);}


 public static ChunkPosition up(ChunkPosition p){return up(p,1);}
 public static ChunkPosition up(ChunkPosition p,int n){return new ChunkPosition(p.x,p.y+n,p.z);}
 public static ChunkPosition down(ChunkPosition p){return down(p,1);}
 public static ChunkPosition down(ChunkPosition p,int n){return new ChunkPosition(p.x,p.y-n,p.z);}


 public static int x(ChunkPosition p){return p.x;}
 public static int y(ChunkPosition p){return p.y;}
 public static int z(ChunkPosition p){return p.z;}
 public static ChunkPosition offset(ChunkPosition p,Object d){return offset0(p,d,1);}
 public static ChunkPosition offset(ChunkPosition p,Object d,int n){return n==0?immutable(p):offset0(p,d,n);}
 private static ChunkPosition offset0(ChunkPosition p,Object d,int n){
  DirectionAccess a=access.get(d.getClass());
  try{return new ChunkPosition(p.x+((Number)a.x.invoke(d)).intValue()*n,p.y+((Number)a.y.invoke(d)).intValue()*n,p.z+((Number)a.z.invoke(d)).intValue()*n);}
  catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station direction offset failed",e);}
 }
 public static ChunkPosition offsetAxis(ChunkPosition p,Object a,int n){
  if(n==0)return immutable(p);
  if(a==null)return new ChunkPosition(p.x,p.y,p.z);
  if(!(a instanceof Enum<?> axis)||!axis.getDeclaringClass().getName().equals(AXIS)||!(axis.getDeclaringClass().getClassLoader() instanceof LegacyClassLoader))throw new IllegalArgumentException("Expected original Station axis");
  return new ChunkPosition(p.x+(axis.name().equals("X")?n:0),p.y+(axis.name().equals("Y")?n:0),p.z+(axis.name().equals("Z")?n:0));
 }
}
