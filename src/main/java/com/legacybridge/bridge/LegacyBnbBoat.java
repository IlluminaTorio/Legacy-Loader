package com.legacybridge.bridge;
import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.item.Item;


public final class LegacyBnbBoat {
 private LegacyBnbBoat(){}
 private static final ClassValue<Boolean> VALID=new ClassValue<>(){
  @Override protected Boolean computeValue(Class<?> c){
   if(!c.getName().equals("paulevs.bnb.entity.ObsidianBoatEntity")||!EntityBoat.class.isAssignableFrom(c))return false;
   var owner=BridgeRuntime.ownerOfClass(c.getName());
   return owner!=null&&owner.classLoader==c.getClassLoader()&&"bnb".equals(owner.id)&&"babric".equals(owner.kind)&&LegacyBnbTerrain.verified(owner.jar);
  }
 };
 public static boolean is(Object e){return e!=null&&e instanceof EntityBoat&&VALID.get(e.getClass());}
 public static boolean rider(Entity e){return e instanceof Mob&&is(e.vehicle);}
 public static Item item(){for(var p:LegacyContentRegistry.items())if(p.registered&&"bnb".equals(p.modId)&&"obsidian_boat".equals(p.slug)&&p.btaItem instanceof Item i)return i;return null;}
}
