package net.minecraft.src;

   
                                                                             
                                                                          
                                                                   
   
public final class ModLoaderMp {

        private ModLoaderMp() {
        }

        private static boolean initialized;
                                                                      
                                                                      
                                                             
        public static synchronized void Init(){
                if(initialized)return;
                initialized=true;
                com.legacybridge.Logger.info("[ModLoaderMp] local compatibility initialised; original remote packet transport unavailable");
        }


        public static void sendPacketTo(net.minecraft.core.entity.player.Player player, Packet230ModLoader packet) {
                com.legacybridge.Logger.debug("[ModLoaderMp] sendPacketTo (no network route): " + packet);
        }

        public static void sendPacketToAll(Packet230ModLoader packet) {
                com.legacybridge.Logger.debug("[ModLoaderMp] sendPacketToAll (no network route): " + packet);
        }

        public static void sendTileEntityPacket(net.minecraft.core.block.entity.TileEntity te, Packet230ModLoader packet) {
                com.legacybridge.Logger.debug("[ModLoaderMp] sendTileEntityPacket (no network route): " + packet);
        }

        public static boolean isServer() {
                return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.SERVER;
        }

        public static boolean isClient() { return !isServer(); }

                                                                                           

                                                                                 
        public static BaseModMp GetModInstance(Class<?> modClass) {
                if (modClass == null) return null;
                for (Object mod : com.legacybridge.BridgeRuntime.REGISTERED_MODS)
                        if (mod instanceof BaseModMp mp && modClass.isInstance(mp)) return mp;
                return null;
        }

        public static BaseModMp getModInstance(Class<?> modClass) {
                return GetModInstance(modClass);
        }

                                          
        public static void RegisterGUI(BaseModMp mod, int guiId) {
                com.legacybridge.Logger.debug("[ModLoaderMp] RegisterGUI " + guiId);
        }

        public static void registerGUI(BaseModMp mod, int guiId) {
                RegisterGUI(mod, guiId);
        }

                                                         
        public static void RegisterNetClientHandlerEntity(Class<?> entityClass, int id) {
                com.legacybridge.Logger.debug("[ModLoaderMp] RegisterNetClientHandlerEntity " + entityClass.getName());
        }

                                                                                                      
        public static void RegisterNetClientHandlerEntity(Class<?> entityClass,boolean hasOwner,int id){
                RegisterNetClientHandlerEntity(entityClass,id);
        }

                                                        
        public static void SendPacket(BaseModMp mod, Packet230ModLoader packet) {
                sendPacketToAll(packet);
        }

        public static void sendPacket(BaseModMp mod, Packet230ModLoader packet) {
                SendPacket(mod, packet);
        }

                                                                                     
        public static void SendPacketTo(BaseModMp mod, net.minecraft.core.entity.player.Player player, Packet230ModLoader packet) {
                sendPacketTo(player, packet);
        }

                                                                          
        public static void SendPacketToAll(BaseModMp mod, Packet230ModLoader packet) {
                sendPacketToAll(packet);
        }

                                                     
        public static void RegisterEntityTracker(Class<?> entityClass, int viewDistance, int updateFreq) {
                com.legacybridge.Logger.debug("[ModLoaderMp] RegisterEntityTracker " + entityClass.getName());
        }

                                                              
        public static void RegisterEntityTrackerEntry(Class<?> entityClass, boolean sendVelocity, int id) {
                com.legacybridge.Logger.debug("[ModLoaderMp] RegisterEntityTrackerEntry " + entityClass.getName());
        }

                                                                                  
                                                                               
                                                                       
                                                                            
                                                                          

                                                                                 
        public static void SendKey(BaseModMp mod, int key) {
                if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) com.legacybridge.client.TrainControlClient.send(mod, key);
        }

        public static void sendKey(BaseModMp mod, int key) {
                SendKey(mod, key);
        }

                                                                                
                                                           
        public static NetClientHandlerEntity HandleNetClientHandlerEntities(int id) {
                return null;
        }

        public static NetClientHandlerEntity handleNetClientHandlerEntities(int id) {
                return HandleNetClientHandlerEntities(id);
        }

                                              
        public static void Log(String message) {
                com.legacybridge.Logger.info("[ModLoaderMp] " + message);
        }

        public static void log(String message) {
                Log(message);
        }

                                                                           
        public static void HandleGUI(net.minecraft.src.GuiScreen screen) {
                try {
                        com.legacybridge.LegacyGuiBridge.displayGuiScreen(screen);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[ModLoaderMp] HandleGUI failed: " + t);
                }
        }

        public static void handleGUI(net.minecraft.src.GuiScreen screen) {
                HandleGUI(screen);
        }
}
