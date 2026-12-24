package net.minecraft.src;

import java.lang.reflect.Method;

   
                                                                         
                                                                                                                      
   
public class WorldInfo {
        private java.lang.ref.WeakReference<net.minecraft.core.world.World> nativeWorld;
        public void bindWorld(net.minecraft.core.world.World world){
                nativeWorld=new java.lang.ref.WeakReference<>(world);bind(world.getLevelData());
        }
        private net.minecraft.core.world.weather.WeatherManager weather(){
                var w=nativeWorld==null?null:nativeWorld.get();return w==null?null:w.getWeatherManager();
        }
        private static boolean wet(net.minecraft.core.world.weather.Weather state){
                return state==net.minecraft.core.world.weather.Weathers.OVERWORLD_RAIN||
                    state==net.minecraft.core.world.weather.Weathers.OVERWORLD_STORM||
                    state==net.minecraft.core.world.weather.Weathers.OVERWORLD_SNOW||
                    state==net.minecraft.core.world.weather.Weathers.OVERWORLD_WINTER_SNOW||
                    state==net.minecraft.core.world.weather.Weathers.OVERWORLD_RAIN_BLOOD;
        }
        private void nativeDuration(int ticks){
                var m=weather();if(m!=null)m.overrideWeather(m.getCurrentWeather(),m.getNextWeather(),Math.max(0,ticks),m.getWeatherIntensity(),m.getWeatherPower());
        }

        private Object levelData;                                             
        private long randomSeed;
        private String worldName = "New World";
        private int spawnX, spawnY, spawnZ;
        private boolean raining, thundering;
        private int rainTime, thunderTime;

        public WorldInfo() {
        }

        public WorldInfo(Object levelData) {
                bind(levelData);
        }

                                                                                 
        public void bind(Object levelData) {
                this.levelData = levelData;
                if (levelData != null) {
                        this.randomSeed = callJ("getRandomSeed", 0L);
                        this.worldName = (String) call("getWorldName", "New World");
                        Object pos = call("getSpawnPos", null);
                        if (pos != null) {
                                this.spawnX = intOf(pos, "x");
                                this.spawnY = intOf(pos, "y");
                                this.spawnZ = intOf(pos, "z");
                        }
                }
        }

                                                                                   

                                       
        public long getRandomSeed() {
                return randomSeed;
        }

                                      
        public long getWorldTime() {
                var w=nativeWorld==null?null:nativeWorld.get();
                if(w!=null)return w.getWorldTime();
                Long t = (Long) call("getWorldTime", null);
                return t != null ? t : 0L;
        }

                                       
        public void setWorldTime(long t) {
                var w=nativeWorld==null?null:nativeWorld.get();
                if(w!=null){w.setWorldTime(t);return;}
                invoke("setWorldTime", t);
        }

                                                       
        public String getWorldName() {
                return worldName;
        }

                                                                                   

        public int getSpawnX() {
                return spawnX;
        }

        public int getSpawnY() {
                return spawnY;
        }

                                   
        public int getSpawnZ() {
                return spawnZ;
        }

                                                                                    

                                    
        public boolean getRaining() {
                var m=weather();return m==null?raining:wet(m.getCurrentWeather());
        }

                                     
        public void setRaining(boolean r) {
                this.raining=r;var m=weather();if(m!=null&&getRaining()!=r)
                    m.overrideWeather(r?net.minecraft.core.world.weather.Weathers.OVERWORLD_RAIN:net.minecraft.core.world.weather.Weathers.OVERWORLD_CLEAR,Math.max(1,m.getWeatherDuration()),1f);
        }

                                     
        public int getRainTime() {
                var m=weather();return m==null?rainTime:(int)Math.min(Integer.MAX_VALUE,m.getWeatherDuration());
        }

                                      
        public void setRainTime(int t) {
                this.rainTime=t;nativeDuration(t);
        }

                                       
        public boolean getThundering() {
                var m=weather();return m==null?thundering:m.getCurrentWeather()==net.minecraft.core.world.weather.Weathers.OVERWORLD_STORM;
        }

                                        
        public void setThundering(boolean t) {
                this.thundering=t;var m=weather();if(m!=null&&getThundering()!=t)
                    m.overrideWeather(t?net.minecraft.core.world.weather.Weathers.OVERWORLD_STORM:
                        getRaining()?net.minecraft.core.world.weather.Weathers.OVERWORLD_RAIN:net.minecraft.core.world.weather.Weathers.OVERWORLD_CLEAR,
                        Math.max(1,m.getWeatherDuration()),1f);
        }

                                        
        public int getThunderTime() {
                var m=weather();return m==null?thunderTime:(int)Math.min(Integer.MAX_VALUE,m.getWeatherDuration());
        }

                                         
        public void setThunderTime(int t) {
                this.thunderTime=t;nativeDuration(t);
        }

                                                                                   

        private Object call(String name, Object dflt) {
                if (levelData == null) return dflt;
                try {
                        Method m = levelData.getClass().getMethod(name);
                        return m.invoke(levelData);
                } catch (Throwable t) {
                        return dflt;
                }
        }

        private long callJ(String name, long dflt) {
                Object v = call(name, null);
                return v instanceof Long ? (Long) v : dflt;
        }

        private void invoke(String name, Object arg) {
                if (levelData == null) return;
                try {
                        Class<?> type=arg instanceof Long?long.class:arg instanceof Integer?int.class:arg instanceof Boolean?boolean.class:arg.getClass();
                        Method m = levelData.getClass().getMethod(name,type);
                        m.invoke(levelData, arg);
                } catch (Throwable ignored) {
                }
        }

        private static int intOf(Object pos, String field) {
                try {
                    return pos.getClass().getField(field).getInt(pos);
                } catch (Throwable t) {
                    return 0;
                }
        }
}
