package com.legacybridge.bridge;
import java.util.*;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.item.IItemConvertible;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.collection.NamespaceID;
public final class LegacyEarlyAchievementApi {
    public record Position(int x,int y){}
    private static final Map<Achievement,Position> positions=new IdentityHashMap<>();
    private static final List<LegacyEarlyAchievementPage> pages=new ArrayList<>();
    private static final List<Class<? extends LegacyEarlyAchievementPage>> PENDING=new ArrayList<>();
    public static synchronized void deferPage(Class<? extends LegacyEarlyAchievementPage> source){if(!PENDING.contains(source))PENDING.add(source);}
    public static synchronized void flushPages(){var copy=List.copyOf(PENDING);PENDING.clear();for(var type:copy)try{addPage(type.getConstructor().newInstance());}catch(ReflectiveOperationException|LinkageError failure){com.legacybridge.Logger.warn("[bta-early-achievement] original deferred page failed: "+type.getName()+": "+failure);}}

    private LegacyEarlyAchievementApi(){}
    public static Achievement create(int ignoredNumericId,String name,int x,int y,Object icon,Achievement parent,String owner){
        NamespaceID id=NamespaceID.getPermanent(owner,name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_./-]","_"));
        ItemStack stack=icon instanceof ItemStack s?s:((IItemConvertible)icon).getDefaultStack();
        Achievement a=new Achievement(id,name,stack,parent).registerAchievement();positions.put(a,new Position(x,y));return a;
    }
    public static synchronized void addPage(LegacyEarlyAchievementPage page){if(page!=null&&!pages.contains(page))pages.add(page);}
    public static synchronized List<LegacyEarlyAchievementPage> pages(){return List.copyOf(pages);}
    public static Position position(Achievement a){return positions.get(a);}
}
