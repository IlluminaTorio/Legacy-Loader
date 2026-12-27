package forge;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.src.Block;
import net.minecraft.src.Item;

public class MinecraftForge {


        private static final List<IBucketHandler> bucketHandlers = new ArrayList<IBucketHandler>();

        private static final java.util.List<forge.IPlayerDefense> defenseHandlers=new java.util.concurrent.CopyOnWriteArrayList<>();
        private static final java.util.List<forge.IGuiIngame> hudHandlers=new java.util.concurrent.CopyOnWriteArrayList<>();
        private static final java.util.Set<String> reportedErrors=java.util.concurrent.ConcurrentHashMap.newKeySet();
        public static void RegisterPlayerDefense(forge.IPlayerDefense h) {if(h!=null&&!defenseHandlers.contains(h))defenseHandlers.add(h);}
        public static void RegisterGuiIngame(forge.IGuiIngame h) {if(h!=null&&!hudHandlers.contains(h))hudHandlers.add(h);}
        public static boolean hasHudHandlers(){return !hudHandlers.isEmpty();}
        public static int OnPlayerAttacked(net.minecraft.core.entity.player.Player player,net.minecraft.core.entity.Entity attacker,int amount) {
            if(defenseHandlers.isEmpty())return amount;
            net.minecraft.src.InventoryPlayer inv=net.minecraft.src.InventoryPlayer.viewOf(player);inv.syncFromCore();
            for(var h:defenseHandlers) {
                var owner=com.legacybridge.BridgeRuntime.ownerOfClass(h.getClass().getName());
                if(owner!=null)com.legacybridge.BridgeRuntime.pushOwner(owner);
                try{amount=h.onPlayerAttacked(player,attacker,amount);}
                catch(RuntimeException|LinkageError t){reportCallback(h,t);}
                finally{if(owner!=null)com.legacybridge.BridgeRuntime.popOwner();}
            }
            inv.syncFromCore();return Math.max(0,amount);
        }
        public static void RenderGameOverlayPre(net.minecraft.src.GuiIngame gui,float f,boolean flag,int x,int y,int w,int h){renderOverlay(gui,f,flag,x,y,w,h,true);}
        public static void RenderGameOverlayPost(net.minecraft.src.GuiIngame gui,float f,boolean flag,int x,int y,int w,int h){renderOverlay(gui,f,flag,x,y,w,h,false);}
        private static void renderOverlay(net.minecraft.src.GuiIngame gui,float f,boolean flag,int x,int y,int w,int h,boolean pre){
            for(var callback:hudHandlers){
                var owner=com.legacybridge.BridgeRuntime.ownerOfClass(callback.getClass().getName());
                if(owner!=null)com.legacybridge.BridgeRuntime.pushOwner(owner);
                try{if(pre)callback.renderGameOverlayPre(gui,f,flag,x,y,w,h);else callback.renderGameOverlayPost(gui,f,flag,x,y,w,h);}
                catch(RuntimeException|LinkageError t){reportCallback(callback,t);}
                finally{if(owner!=null)com.legacybridge.BridgeRuntime.popOwner();}
            }
        }
        private static void reportCallback(Object h,Throwable t){String k=h.getClass().getName()+":"+t;if(reportedErrors.add(k))com.legacybridge.Logger.warn("[Forge custom] "+k);}




        public static void versionDetectStrict(String mod, int major, int minor, int patch) {
        }


        public static void versionDetect(String mod, int major, int minor, int patch) {
        }



        public static void addPickaxeBlockEffectiveAgainst(Block block) {
            setBlockHarvestLevel(block, "pickaxe", 0);
        }

        public static void setBlockHarvestLevel(Block block, String toolClass, int level) {
            com.legacybridge.LegacyToolTags.forgeHarvestLevel(block,toolClass,level);
        }

        public static void setBlockHarvestLevel(Block block,int meta,String toolClass,int level) {
            com.legacybridge.LegacyToolTags.forgeHarvestLevel(block,meta,toolClass,level);
        }
        public static void setToolClass(Item item, String toolClass, int level) {
                if(item!=null && toolClass!=null){TOOLS.put(item,toolClass);LEVELS.put(item,level);}
        }

        public static boolean isToolEffective(Item item, String toolClass) {
                return !TOOLS.containsKey(item) || TOOLS.get(item).equals(toolClass);
        }



        public static void registerCustomBucketHandler(IBucketHandler handler) {
                if (handler != null && !bucketHandlers.contains(handler)) {
                        bucketHandlers.add(handler);
                }
        }

        public static void registerCraftingHandler(ICraftingHandler handler) {
                ForgeHooks.registerCraftingHandler(handler);
        }

        public static void registerDestroyToolHandler(IDestroyToolHandler handler) {
                ForgeHooks.registerDestroyToolHandler(handler);
        }

        public static List<IBucketHandler> getCustomBucketHandlers() {
                return bucketHandlers;
        }


        private static final java.util.Map<net.minecraft.src.BaseMod,IGuiHandler> GUIS=new java.util.IdentityHashMap<>();
        private static final java.util.Map<Item,String> TOOLS=new java.util.IdentityHashMap<>();
        private static final java.util.Map<Item,Integer> LEVELS=new java.util.IdentityHashMap<>();
        private static final List<AchievementPage> PAGES=new ArrayList<>();
        private static final List<IBonemealHandler> BONEMEAL=new ArrayList<>();
        private static final List<IPickupHandler> PICKUP=new ArrayList<>();
        private static final List<IConnectionHandler> CONNECTIONS=new ArrayList<>();
        private static final List<ISaveEventHandler> SAVES=new ArrayList<>();
        private static final List<ISleepHandler> SLEEP=new ArrayList<>();
        public record Loot(net.minecraft.src.ItemStack item,float weight,int min,int max) {}
        private static final List<Loot> LOOT=new ArrayList<>();
        public static void registerAchievementPage(AchievementPage page) { if(page!=null && !PAGES.contains(page))PAGES.add(page); }
        public static AchievementPage getAchievementPage(int i) { return PAGES.get(i); }
        public static AchievementPage getAchievementPage(String name) { for(var p:PAGES)if(p.getName().equals(name))return p;return null; }
        public static java.util.Set<AchievementPage> getAchievementPages() { return new java.util.LinkedHashSet<>(PAGES); }
        public static void setGuiHandler(net.minecraft.src.BaseMod mod,IGuiHandler handler) { GUIS.put(mod,handler); }
        public static IGuiHandler getGuiHandler(net.minecraft.src.BaseMod mod) { return GUIS.get(mod); }
        public static void registerHoeHandler(IHoeHandler h){ForgeHooks.registerHoeHandler(h);}
        public static void registerBonemealHandler(IBonemealHandler h) { if(h!=null&&!BONEMEAL.contains(h))BONEMEAL.add(h); }
        public static boolean useBonemeal(net.minecraft.core.world.World w,int id,int x,int y,int z) {
            for(var h:BONEMEAL)if(h.onUseBonemeal(w,id,x,y,z))return true;
            return false;
        }
        public static void registerPickupHandler(IPickupHandler h) { if(h!=null&&!PICKUP.contains(h))PICKUP.add(h); }
        public static boolean onItemPickup(net.minecraft.core.entity.player.Player p,net.minecraft.core.entity.EntityItem entity) {
            for(var h:PICKUP)if(!h.onItemPickup(p,entity))return false;
            return true;
        }
        public static void registerFuelHandler(IFuelHandler h){com.legacybridge.FutureForgeFuel.register(h);}
        public static void registerEntityInteractHandler(forge.IEntityInteractHandler h){com.legacybridge.FutureForgeInteractions.register(h);}
        public static void registerSleepHandler(ISleepHandler h) { if(h!=null&&!SLEEP.contains(h))SLEEP.add(h); }
        public static void registerConnectionHandler(IConnectionHandler h) { if(h!=null&&!CONNECTIONS.contains(h))CONNECTIONS.add(h); }
        public static void registerSaveHandler(ISaveEventHandler h) { if(h!=null&&!SAVES.contains(h))SAVES.add(h); }
        public static void addDungeonLoot(net.minecraft.src.ItemStack item,float weight){addDungeonLoot(item,weight,1,1);}
        public static void addDungeonLoot(net.minecraft.src.ItemStack item,float weight,int min,int max){
            if(item!=null&&weight>0&&min>0&&min<=max)LOOT.add(new Loot(item.copy(),weight,min,max));
        }
        public static List<Loot> dungeonLoot(){return List.copyOf(LOOT);}
        public static void registerOre(String name,net.minecraft.src.ItemStack item) { forge.oredict.OreDictionary.registerOre(name,item); }
        public static void registerOreHandler(IOreHandler h) { forge.oredict.OreDictionary.registerOreHandler(h); }
        public static java.util.ArrayList<net.minecraft.src.ItemStack> getOreClass(String name) { return forge.oredict.OreDictionary.getOres(name); }


        public static java.util.List<net.minecraft.src.ItemStack> getOreClassList(String name) {
            return forge.oredict.OreDictionary.findOres(name);
        }
        public static OreQuery generateRecipes(Object... pattern){return new OreQuery(pattern);}


        public static final class OreQuery implements Iterable<Object[]> {
            private final Object[] pattern;
            OreQuery(Object[] pattern){this.pattern=pattern.clone();}
            public java.util.Iterator<Object[]> iterator(){
                var rows=new java.util.ArrayList<java.util.List<?>>(pattern.length);
                for(Object input:pattern) rows.add(input instanceof java.util.Collection<?> c
                    ? new java.util.ArrayList<>(c) : java.util.Collections.singletonList(input));
                return new java.util.Iterator<Object[]>(){
                    final int[] digits=new int[rows.size()];
                    boolean available=rows.stream().noneMatch(java.util.List::isEmpty);
                    public boolean hasNext(){return available;}
                    public Object[] next(){
                        if(!available)throw new java.util.NoSuchElementException();
                        Object[] result=new Object[digits.length];
                        for(int i=0;i<digits.length;i++)result[i]=rows.get(i).get(digits[i]);
                        for(int i=digits.length-1;i>=0;i--){
                            if(++digits[i]<rows.get(i).size())return result;
                            digits[i]=0;
                        }
                        available=false;return result;
                    }
                    public void remove(){}
                };
            }
        }
        public static boolean registerEntity(Class<?> type,NetworkMod mod,int id,int range,int frequency,boolean velocity) {
            return com.legacybridge.FutureForgeEntities.register(type,mod,id,range,frequency,velocity);
        }
        public static EntityTrackerInfo getEntityTrackerInfo(net.minecraft.core.entity.Entity entity,boolean supers) {
            return com.legacybridge.FutureForgeEntities.info(entity,supers);
        }
        public static String getToolClass(Item item){return TOOLS.get(item);}
        public static int getToolLevel(Item item){return LEVELS.getOrDefault(item,-1);}
}
