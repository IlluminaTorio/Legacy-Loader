package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;



public final class LegacyWailaData {
    private LegacyWailaData() {}
    public record Energy(int stored,int capacity) {}
    private record Reader(Field stored,Field capacity,int fixed) {}
    private record Villager(Method name,Method occupation) {}
    private static Class<?> base(Class<?> type,String name){
        for(Class<?> c=type;c!=null;c=c.getSuperclass())if(c.getName().equals(name))return c;
        return null;
    }
    private static final ClassValue<Villager> VILLAGER=new ClassValue<>(){
        protected Villager computeValue(Class<?> type){
            if(base(type,"MLEntityVillager")==null)return null;
            try{return new Villager(type.getMethod("getName"),type.getMethod("getNativeOccupationName"));}
            catch(ReflectiveOperationException|LinkageError absent){return null;}
        }
    };
    public static boolean villager(Entity actor){return actor!=null&&VILLAGER.get(actor.getClass())!=null;}
    private static String text(Method method,Object value){
        try{
            if(method.invoke(value) instanceof String s){
                s=s.strip();
                if(!s.isEmpty()&&!s.equals("null")&&!s.startsWith("null ")&&!s.endsWith(" null"))return s;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError unavailable){}
        return null;
    }
    public static String villagerLabel(Entity actor){
        if(!villager(actor))return null;
        var shape=VILLAGER.get(actor.getClass());
        String name=text(shape.name,actor),job=text(shape.occupation,actor);
        if(name==null)return job;
        return job==null?name:name+", "+job;
    }
    public static ItemStack villagerIcon(Entity actor){
        if(!villager(actor))return null;
        var denier=LegacyContentRegistry.itemByLegacyId("millenaire",1515);
        if(denier==null||!denier.registered||!"millenaire".equals(denier.modId)||!(denier.btaItem instanceof Item coin))return null;
        return coin.getDefaultStack();
    }
    private static final ClassValue<Reader> ENERGY=new ClassValue<>(){
        protected Reader computeValue(Class<?> type){
            try{
                if(base(type,"ic2.TileEntityTransformer")!=null||base(type,"ic2.TileEntityElectricBlock")!=null)
                    return new Reader(type.getField("energy"),type.getField("maxStorage"),0);
                if(base(type,"ic2.TileEntityBaseGenerator")!=null)
                    return new Reader(type.getField("storage"),type.getField("maxStorage"),0);
                if(base(type,"ic2.TileEntityElecMachine")!=null)
                    return new Reader(type.getField("energy"),type.getField("maxEnergy"),0);
                if(base(type,"ic2.TileEntityElectrolyzer")!=null)
                    return new Reader(type.getField("energy"),null,15000);
            }catch(ReflectiveOperationException|LinkageError absent){}
            return null;
        }
    };
    public static Energy energy(TileEntity tile){
        if(tile==null)return null;
        Reader r=ENERGY.get(tile.getClass());
        if(r==null)return null;
        try{
            int cap=r.capacity==null?r.fixed:r.capacity.getInt(tile), stored=r.stored.getInt(tile);
            return cap>0&&stored>=0?new Energy(stored,cap):null;
        }catch(ReflectiveOperationException|IllegalArgumentException|LinkageError unavailable){return null;}
    }
}
