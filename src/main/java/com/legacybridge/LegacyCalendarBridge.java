package com.legacybridge;

import java.util.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.season.*;

   
                                                                       
                                                                         
                                                                             
   
public final class LegacyCalendarBridge {
    public record Calendar(Season season, int day, int length) {
        public float progress(){return (float)day/length;}
    }
    public record CropPolicy(float summerFactor, int autumnBonus, boolean disableMatureSeeds){}
    private record Entry(String owner,Calendar calendar,CropPolicy cropPolicy){}
    private static final Map<World,Entry> calendars=Collections.synchronizedMap(new WeakHashMap<>());
    private static final List<Season> STOCK=List.of(Seasons.OVERWORLD_SPRING,Seasons.OVERWORLD_SUMMER,
        Seasons.OVERWORLD_FALL,Seasons.OVERWORLD_WINTER);
    private LegacyCalendarBridge(){}
    public static boolean supports(World world) {
        if(world==null||world.isClientSide||world.getDimension()==null||world.getDimension().id!=0)return false;
        if(!(world.getSeasonManager() instanceof SeasonManagerCycle cycle))return false;
        return cycle.getSeasons().equals(STOCK);
    }
    public static boolean publish(World world,String owner,Season season,int day,int length){
        return publish(world,owner,season,day,length,null);
    }
    public static boolean publish(World world,String owner,Season season,int day,int length,CropPolicy cropPolicy){
        if(!supports(world)||owner==null||owner.isBlank()||!STOCK.contains(season)||length<1||
           length>Integer.MAX_VALUE/96000||day<0||day>=length)return false;
        synchronized(calendars){
            Entry prev=calendars.get(world);
            if(prev!=null&&!prev.owner.equals(owner))return false;
            calendars.put(world,new Entry(owner,new Calendar(season,day,length),cropPolicy));
            return true;
        }
    }
    public static Calendar get(World world){
        Entry e=calendars.get(world);return e==null?null:e.calendar;
    }
    public static CropPolicy cropPolicy(World world){Entry e=calendars.get(world);return e==null?null:e.cropPolicy;}
    public static void clear(World world,String owner){
        synchronized(calendars){Entry e=calendars.get(world);if(e!=null&&e.owner.equals(owner))calendars.remove(world);}
    }
                                                                                   
    static void publishOriginal(Object mod,World world){
        if(!supports(world)||mod==null||!mod.getClass().getName().equals("mod_seasons"))return;
        try{
            Class<?> type=mod.getClass();
            Object directory=type.getField("worldname").get(mod);
            if(directory==null||!directory.equals(net.minecraft.src.MillenaireBlocks.saveDirectory(world.getLevelStorage())))return;
            Season season=switch((String)type.getField("currentSeason").get(null)){
                case "Spring" -> Seasons.OVERWORLD_SPRING;
                case "Summer" -> Seasons.OVERWORLD_SUMMER;
                case "Autumn" -> Seasons.OVERWORLD_FALL;
                case "Winter" -> Seasons.OVERWORLD_WINTER;
                default -> null;
            };
            var owner=BridgeRuntime.ownerOfClass(type.getName());
            if(owner!=null&&owner.active()&&season!=null)
                publish(world,owner.id,season,type.getField("seasonDay").getInt(null),type.getField("SeasonLength").getInt(null),
                    new CropPolicy(type.getField("SummerCropBuff").getFloat(null),type.getField("AutumnWheat").getInt(null),type.getField("DisableSeeds").getBoolean(null)));
        }catch(ReflectiveOperationException ignored){}
    }
}
