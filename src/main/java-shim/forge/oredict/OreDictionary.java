package forge.oredict;

import com.legacybridge.*;
import forge.IOreHandler;
import net.minecraft.src.*;
import java.util.*;

public final class OreDictionary {
    private static final Map<String,ArrayList<ItemStack>> entries=new LinkedHashMap<>();
    private static final List<String> names=new ArrayList<>();
    private record Listener(IOreHandler callback,LegacyModContainer owner){}
    private static final List<Listener> listeners=new ArrayList<>();
    private static boolean seeded;
    public static final int WILDCARD_VALUE=32767;
    private OreDictionary(){}

    private static void seed() {
        if(seeded)return;
        seeded=true;
        registerOre("ingotIron",Item.ingotIron);
        registerOre("ingotGold",Item.ingotGold);
        registerOre("gemDiamond",Item.diamond);
        registerOre("dustRedstone",Item.redstone);
        registerOre("dustGlowstone",Item.lightStoneDust);
        registerOre("stickWood",Item.stick);
        registerOre("logWood",Block.wood);
        registerOre("plankWood",Block.planks);
        registerOre("oreIron",Block.oreIron);
        registerOre("oreGold",Block.oreGold);
        registerOre("oreDiamond",Block.oreDiamond);
        registerOre("stone",Block.stone);
        registerOre("cobblestone",Block.cobblestone);
        registerOre("glass",Block.glass);
    }
    public static synchronized int getOreID(String name) {
        seed();
        if(!entries.containsKey(name)){names.add(name);entries.put(name,new ArrayList<>());}
        return names.indexOf(name);
    }
    public static synchronized String getOreName(int id) { seed();return id<0||id>=names.size()?"Unknown":names.get(id); }
    public static synchronized String[] getOreNames() { seed();return names.toArray(String[]::new); }
    public static synchronized ArrayList<ItemStack> getOres(String name) { getOreID(name);return entries.get(name); }
    public static synchronized ArrayList<ItemStack> findOres(String name) { seed();return entries.get(name); }
    public static ArrayList<ItemStack> getOres(int id) { return getOres(getOreName(id)); }
    public static void registerOre(String name,Item item) { registerOre(name,new ItemStack(item)); }
    public static void registerOre(String name,Block block) { registerOre(name,new ItemStack(block,1,-1)); }
    public static void registerOre(int id,ItemStack stack) { registerOre(getOreName(id),stack); }
    public static synchronized void registerOre(String name,ItemStack stack) {
        if(stack==null || name==null || name.isEmpty())return;
        var list=getOres(name);
        for(ItemStack item:list) if(item.itemID==stack.itemID && item.itemDamage==stack.itemDamage &&
            item.originalNamedBlock()==stack.originalNamedBlock() && item.originalRecipeItem()==stack.originalRecipeItem())return;
        list.add(stack.copy());
        for(var listener:List.copyOf(listeners))notify(listener,name,stack);
    }
    private static void notify(Listener listener,String name,ItemStack stack) {
        var owner=listener.owner;
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try {listener.callback.registerOre(name,stack.copy());}
        finally {if(owner!=null)BridgeRuntime.popOwner();}
    }
    public static synchronized void registerOreHandler(IOreHandler handler) {
        if(handler==null)return;
        seed();
        var listener=new Listener(handler,BridgeRuntime.owner(null));
        if(listeners.contains(listener))return;
        listeners.add(listener);
        for(String name:List.copyOf(names))for(var item:List.copyOf(entries.get(name)))notify(listener,name,item);
    }
}
