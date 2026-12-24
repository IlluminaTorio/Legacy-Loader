package com.legacybridge.bridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.weather.IPrecipitation;
import net.minecraft.core.world.weather.Weather;
import net.minecraft.core.world.weather.WeatherStorm;
import net.minecraft.core.world.weather.Weathers;
import net.minecraft.core.world.season.Seasons;
import net.minecraft.src.Vec3D;

                                                                          
public final class LegacyWeatherBridge {
    private LegacyWeatherBridge(){}
    private static float clamp(float value){return Float.isFinite(value)?Math.max(0,Math.min(1,value)):0;}
    private static float strength(World w){var m=w.getWeatherManager();return clamp(m.getWeatherIntensity()*m.getWeatherPower());}
    public static float getRainStrength(World w,float tick){return w!=null&&w.getCurrentWeather() instanceof IPrecipitation?strength(w):0;}
    public static float getWeightedThunderStrength(World w,float tick){return w!=null&&w.getCurrentWeather() instanceof WeatherStorm?strength(w):0;}
    public static float rainField(World w){return getRainStrength(w,1);}
    public static float thunderField(World w){return getWeightedThunderStrength(w,1);}
    public static void rainField(World w,float value){setRainStrength(w,value);}
    public static void thunderField(World w,float value){setThunderStrength(w,value);}
    private static Weather allowedPrecipitation(World w,boolean storm) {
        if(w.getWorldType().hasCeiling())return null;
        var season=w.getSeasonManager().getCurrentSeason();
        if(season==null)return null;
        Weather fallback=null;
        for(var weather:season.allowedWeathers)if(weather instanceof IPrecipitation) {
            if(storm){if(weather instanceof WeatherStorm)return weather;}
            else if(!(weather instanceof WeatherStorm)){
                if(weather==Weathers.OVERWORLD_RAIN)return weather;
                if(fallback==null)fallback=weather;
            }
        }
        return fallback;
    }
    public static void setRainStrength(World w,float value){
        if(w==null||!Float.isFinite(value))return;
        var m=w.getWeatherManager();
        Weather current=m.getCurrentWeather();
        float desired=clamp(value);
        if(!(current instanceof IPrecipitation)){
            if(desired==0)return;
            current=allowedPrecipitation(w,false);
            if(current==null)return;
        }
                                                                             
                                                                              
        float power=Math.max(clamp(m.getWeatherPower()),desired);
        m.overrideWeather(current,m.getNextWeather(),m.getWeatherDuration(),power==0?0:desired/power,power);
    }
    public static void setThunderStrength(World w,float value){
        if(w==null||!Float.isFinite(value))return;
        var m=w.getWeatherManager(); Weather current=m.getCurrentWeather();float desired=clamp(value);
        if(!(current instanceof WeatherStorm)){
            if(desired==0)return;
            current=allowedPrecipitation(w,true);
            if(current==null)return;
        }
        float power=Math.max(clamp(m.getWeatherPower()),desired);
        m.overrideWeather(current,m.getNextWeather(),m.getWeatherDuration(),power==0?0:desired/power,power);
    }
    public static Vec3D sky(World w,Entity e,float p){
        if(w==null)return new Vec3D(0,0,0);
                                                                            
                                                                             
        try {
            Vec3D color=com.legacybridge.client.LegacySkyView.sky(w,e,p);
            if(color!=null)return color;
        }catch(LinkageError noClient){}
        TilePos pos=e==null?w.getSpawnPoint():new TilePos(e.x,e.y+(e instanceof Mob mob?mob.getHeadHeight():0),e.z);
        float temp=(float)w.getBlockTemperature(pos);
        var season=w.getSeasonManager().getCurrentSeason();
        if(season==Seasons.OVERWORLD_WINTER||season==Seasons.OVERWORLD_WINTER_ENDLESS||season==Seasons.OVERWORLD_FALL)temp-=1.25f;
        int rgb=w.getBiomeProvider().getBiome(pos.x(),pos.y(),pos.z()).getSkyColor(temp);
        float daylight=clamp((float)Math.cos(w.getCelestialAngle(p)*Math.PI*2)*2+.5f);
        float r=((rgb>>16)&255)/255f*daylight,g=((rgb>>8)&255)/255f*daylight,b=(rgb&255)/255f*daylight;
        float rain=getRainStrength(w,p);
        if(rain>0){float gray=(r*.3f+g*.59f+b*.11f)*.6f,mix=rain*.75f;r=r*(1-mix)+gray*mix;g=g*(1-mix)+gray*mix;b=b*(1-mix)+gray*mix;}
        if(w.getCurrentWeather()==Weathers.OVERWORLD_FOG){float gray=(r*.5f+g*.5f+b*.5f)*.6f,mix=strength(w)*.75f;r=r*(1-mix)+gray*mix;g=g*(1-mix)+gray*mix;b=b*(1-mix)+gray*mix;}
        return new Vec3D(r,g,b);
    }
}
