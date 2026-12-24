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

        public static void setBlockHarvestLevel(Block block, String toolClass, int level) {
            com.legacybridge.LegacyToolTags.forgeHarvestLevel(block,toolClass,level);
        }

        public static void setToolClass(Item item, String toolClass, int level) {
        }

        public static boolean isToolEffective(Item item, String toolClass) {
                return true;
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
}
