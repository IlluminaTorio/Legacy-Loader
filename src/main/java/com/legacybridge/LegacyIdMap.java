package com.legacybridge;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.BitSet;
import java.util.TreeMap;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;






















public final class LegacyIdMap {
        private static final int BLOCK_ID_CAP = 16384;
        private static final int ITEM_ID_CAP = 32768;
        private static final int[] legacyToBta = new int[65536];







        private static final java.util.Map<Integer, Integer> btaToLegacy = new java.util.concurrent.ConcurrentHashMap<Integer, Integer>();
        private static final java.util.Map<Integer, Object> legacyItems = new java.util.concurrent.ConcurrentHashMap<Integer, Object>();
        private static volatile java.util.Map<Object,Integer> reverseLegacyItems;
        private static final java.util.Map<Integer, Object> legacyBlocks = new java.util.concurrent.ConcurrentHashMap<Integer, Object>();




        private static final Map<String, Map<Integer, Object>> nsItems = new java.util.concurrent.ConcurrentHashMap<String, Map<Integer, Object>>();
        private static final Map<String, Map<Integer, Object>> nsBlocks = new java.util.concurrent.ConcurrentHashMap<String, Map<Integer, Object>>();

        private static final Set<Integer> conflictedItems = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Integer, Boolean>());
        private static final Set<Integer> conflictedBlocks = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Integer, Boolean>());












        private static final Map<String, Map<Integer, Integer>> nsAllocBlocks = new java.util.concurrent.ConcurrentHashMap<String, Map<Integer, Integer>>();
        private static final Map<String, Map<Integer, Integer>> nsAllocItems = new java.util.concurrent.ConcurrentHashMap<String, Map<Integer, Integer>>();

        private static int nextBta = 0;
        private static int nextItemSlot = 0;
        private static final BitSet consumedBlockSlots = new BitSet(BLOCK_ID_CAP);
        private static final BitSet consumedItemSlots = new BitSet(ITEM_ID_CAP);
        private static final int[] legacyToItemSlot = new int[65536];





        private static volatile Object[] cachedBlockArray;
        private static volatile Object[] cachedItemArray;

        private LegacyIdMap() {}



        private static Object[] blockArray() {
                Object[] arr = cachedBlockArray;
                if (arr != null) return arr;
                try {
                        Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
                        java.lang.reflect.Field f = blocks.getField("blocksList");
                        arr = (Object[]) f.get(null);
                        cachedBlockArray = arr;
                        return arr;
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object[] itemArray() {
                Object[] arr = cachedItemArray;
                if (arr != null) return arr;
                try {
                        Class<?> items = Class.forName("net.minecraft.core.item.Item");
                        java.lang.reflect.Field f = items.getField("itemsList");
                        arr = (Object[]) f.get(null);
                        cachedItemArray = arr;
                        return arr;
                } catch (Throwable t) {
                        return null;
                }
        }



        public static synchronized int allocBlock(int legacyId) {
                return allocBlock(null, legacyId);
        }






        public static synchronized int allocBlock(String modId, int legacyId) {
                if (modId == null || legacyId <= 0 || legacyId >= legacyToBta.length) {
                        return allocBlockGlobal(legacyId);
                }
                Map<Integer, Integer> m = nsAllocBlocks.get(modId);
                if (m == null) { m = new HashMap<Integer, Integer>(); nsAllocBlocks.put(modId, m); }
                Integer mine = m.get(legacyId);
                if (mine != null) return mine.intValue();
                Integer persisted = replay(false, modId, legacyId);
                int fresh = persisted != null ? persisted : freshBlockSlot();
                consumedBlockSlots.set(fresh);
                if (persisted == null) remember(false, modId, legacyId, fresh);
                m.put(legacyId, fresh);
                btaToLegacy.put(fresh, legacyId);
                if (legacyToBta[legacyId] == 0) {
                        legacyToBta[legacyId] = fresh;
                } else if (!conflictedBlocks.contains(legacyId)) {
                        conflictedBlocks.add(legacyId);
                        Logger.warn("[idmap] block id " + legacyId + " contested: " + modId
                                        + " gets engine id " + fresh
                                        + "; raw-id setBlock(" + legacyId
                                        + ") resolves to the first mod's block");
                }
                return fresh;
        }


        private static int allocBlockGlobal(int legacyId) {
                loadPersistence();
                if (legacyId >= 0 && legacyId < legacyToBta.length) {
                        int mapped = legacyToBta[legacyId];
                        if (mapped != 0) return mapped;
                }
                int id = freshBlockSlot();
                if (legacyId >= 0 && legacyId < legacyToBta.length) {
                        legacyToBta[legacyId] = id;
                }
                btaToLegacy.put(id, legacyId);
                return id;
        }


        private static int freshBlockSlot() {
                int id = freshSlot(false, nextBta, blockArray(), 4096);
                nextBta = id - 1;
                return id;
        }

        public static synchronized void registerBlock(int legacyId, Object handle) {
                legacyBlocks.put(legacyId, handle);
        }




        public static synchronized void registerBlock(String modId, int legacyId, Object handle) {
                registerBlock(legacyId, handle);
                if (modId == null) return;
                Map<Integer, Object> m = nsBlocks.get(modId);
                if (m == null) { m = new HashMap<Integer, Object>(); nsBlocks.put(modId, m); }
                Object prev = m.put(legacyId, handle);
                if (prev != null && prev != handle) {
                        conflictedBlocks.add(legacyId);
                        Logger.warn("[idmap] block id conflict inside " + modId + ": " + legacyId
                                        + " -> " + handle.getClass().getName() + " (was " + prev.getClass().getName() + ")");
                }
        }



        public static Object blockHandleById(String modId, int legacyId) {
                if (modId != null) {
                        Map<Integer, Object> m = nsBlocks.get(modId);
                        if (m != null) {
                                Object h = m.get(legacyId);
                                if (h != null) return h;
                        }
                        return null;
                }
                return legacyBlocks.get(legacyId);
        }


        public static boolean blockIdConflicted(int legacyId) {
                return conflictedBlocks.contains(legacyId);
        }

        static int blockBtaForOwner(String owner, int id) {
            if (owner != null && !owner.isEmpty()) {
                Map<Integer,Integer> map = nsAllocBlocks.get(owner);
                Integer mapped = map == null ? null : map.get(id);
                if (mapped != null) return mapped;
            }
            return blockBta(id);
        }

        public static int blockBta(int legacyId) {
                if (legacyId < 0 || legacyId >= legacyToBta.length) {







                        if (legacyId > 0 && engineHasBlock(legacyId)) {
                                return legacyId;
                        }


                        warnOnce("bta-range-" + legacyId, "[idmap] legacy block id out of range: " + legacyId + " -> air");
                        return 0;
                }
                if (legacyId == 0) return 0;
                int b = legacyToBta[legacyId];
                if (b != 0) return b;



                int vb = VanillaBlocks.btaIdOf(legacyId);
                if (vb > 0) return vb;









                if (legacyId > 0 && engineHasBlock(legacyId)) {
                        return legacyId;
                }
                warnOnce("bta-unmapped-" + legacyId, "[idmap] unmapped legacy block id " + legacyId
                                + " -> air (registered mods did not claim it; check multi-mod id conflicts)");
                return 0;
        }

        public static int blockLegacy(int btaId) {
                if (btaId < 0 || btaId > 65535) return 0;
                Integer l = btaToLegacy.get(btaId);
                if (l != null) return l.intValue();
                int vb = VanillaBlocks.legacyIdByBtaId(btaId);
                if (vb > 0) return vb;
                return btaId;
        }



        public static synchronized void registerItem(int legacyId, Object handle) {
                Object previous = legacyItems.put(legacyId, handle);
                if (previous != handle) reverseLegacyItems = null;
        }

        public static synchronized void restoreItemIfCurrent(int id,Object exactReplacement,Object stock) {
                if(stock!=null&&legacyItems.replace(id,exactReplacement,stock))reverseLegacyItems=null;
        }


        public static synchronized void registerItem(String modId, int legacyId, Object handle) {
                registerItem(legacyId, handle);
                if (modId == null) return;
                Map<Integer, Object> m = nsItems.get(modId);
                if (m == null) { m = new HashMap<Integer, Object>(); nsItems.put(modId, m); }
                Object prev = m.put(legacyId, handle);
                if (prev != null && prev != handle) {
                        conflictedItems.add(legacyId);
                        Logger.warn("[idmap] item id conflict inside " + modId + ": " + legacyId
                                        + " -> " + handle.getClass().getName() + " (was " + prev.getClass().getName() + ")");
                }
        }


        public static Object itemById(String modId, int legacyId) {
                if (modId != null) {
                        Map<Integer, Object> m = nsItems.get(modId);
                        if (m != null) {
                                Object h = m.get(legacyId);
                                if (h != null) return h;
                        }
                        return null;
                }
                return legacyItems.get(legacyId);
        }


        public static boolean itemIdConflicted(int legacyId) {
                return conflictedItems.contains(legacyId);
        }

        public static synchronized int allocItem(int legacyId) {
                return allocItem(null, legacyId);
        }



        public static synchronized int allocItem(String modId, int legacyId) {
                if (legacyId < 0) legacyId += 256;
                if (modId == null || legacyId <= 0 || legacyId >= legacyToItemSlot.length) {
                        return allocItemGlobal(legacyId);
                }
                Map<Integer, Integer> m = nsAllocItems.get(modId);
                if (m == null) { m = new HashMap<Integer, Integer>(); nsAllocItems.put(modId, m); }
                Integer mine = m.get(legacyId);
                if (mine != null) return verifyFree(mine.intValue());
                Integer persisted = replay(true, modId, legacyId);
                int fresh = persisted != null ? persisted : freshItemSlot();
                consumedItemSlots.set(fresh);
                if (persisted == null) remember(true, modId, legacyId, fresh);
                m.put(legacyId, fresh);
                if (legacyToItemSlot[legacyId] == 0) {
                        legacyToItemSlot[legacyId] = fresh;
                } else if (!conflictedItems.contains(legacyId)) {
                        conflictedItems.add(legacyId);
                        Logger.warn("[idmap] item id " + legacyId + " contested: " + modId
                                        + " gets engine slot " + fresh
                                        + "; raw-id lookups resolve to the first mod's item");
                }
                return fresh;
        }


        private static int allocItemGlobal(int legacyId) {
                loadPersistence();
                if (legacyId < 0) legacyId += 256;
                if (legacyId >= 0 && legacyId < legacyToItemSlot.length) {
                        int slot = legacyToItemSlot[legacyId];
                        if (slot != 0) return verifyFree(slot);
                }
                int slot = freshItemSlot();
                if (legacyId >= 0 && legacyId < legacyToItemSlot.length) {
                        legacyToItemSlot[legacyId] = slot;
                }
                return slot;
        }











        public static synchronized int verifyItemSlotFree(int slot) {
                Object[] arr = itemArray();
                if (slot > 0 && slot < ITEM_ID_CAP
                                && (arr == null || (slot < arr.length && arr[slot] == null))) {
                        return slot;
                }
                int fresh = freshItemSlot();
                Logger.warn("[idmap] engine item slot " + slot + " already occupied - reallocating to " + fresh);
                return fresh;
        }

        private static int verifyFree(int slot) {
                return verifyItemSlotFree(slot);
        }

        private static int freshItemSlot() {
                int slot = freshSlot(true, nextItemSlot, itemArray(), 32000);
                nextItemSlot = slot - 1;
                return slot;
        }

        private static int freshSlot(boolean item, int cursor, Object[] engine, int fallback) {
                loadPersistence();
                if (!persistenceWritable) {
                        throw conflict("cannot allocate a new " + kind(item)
                                        + " slot while the existing manifest is unreadable or ambiguous");
                }
                int cap = item ? ITEM_ID_CAP : BLOCK_ID_CAP;
                int top = engine == null ? fallback : Math.min(cap, engine.length) - 1;
                BitSet reserved = item ? reservedItemSlots : reservedBlockSlots;
                BitSet consumed = item ? consumedItemSlots : consumedBlockSlots;
                for (int id = cursor > 0 ? Math.min(cursor, top) : top; id > 0; id--) {
                        if (reserved.get(id) || consumed.get(id) || (engine != null && engine[id] != null)) continue;
                        consumed.set(id);
                        return id;
                }
                throw conflict("no free " + kind(item) + " slots remain");
        }

        public static Object itemById(int legacyId) {
                return legacyItems.get(legacyId);
        }

        public static Object blockHandleById(int legacyId) {
                return legacyBlocks.get(legacyId);
        }



        public static java.util.List<Object> blocksOfOwner(String modId) {
                java.util.List<Object> out = new java.util.ArrayList<Object>();
                Map<Integer, Object> m = nsBlocks.get(modId);
                if (m != null) out.addAll(m.values());
                return out;
        }

        public static int count() {
                return btaToLegacy.size();
        }











        private static boolean persistenceLoaded;
        private static boolean persistenceWritable = true;
        private static boolean manifestDirty;
        private static boolean worldAdmitted;
        private static String fatalManifest;
        private static final String RECOVERY = "Restore the last working mod set and its config/legacybridge/id-map.json from backup; do not delete the save or regenerate the ID map.";
        private static final Map<String, Integer> PERSIST_BLOCKS = new TreeMap<String, Integer>();
        private static final Map<String, Integer> PERSIST_ITEMS = new TreeMap<String, Integer>();
        private record StationStateLayout(int count,String fingerprint) {}
        private static final Map<String,StationStateLayout> PERSIST_STATION_STATES=new TreeMap<>();
        private static final BitSet reservedBlockSlots = new BitSet(BLOCK_ID_CAP);
        private static final BitSet reservedItemSlots = new BitSet(ITEM_ID_CAP);
        private static final Set<String> ambiguousBlocks = new HashSet<String>();
        private static final Set<String> ambiguousItems = new HashSet<String>();

        private static String persistKey(String modId, int legacyId) {
                return modId + "#" + legacyId;
        }

        private static String kind(boolean item) { return item ? "item" : "block"; }

        private static IllegalStateException conflict(String detail) {
                String message = "[idmap] " + detail + "; original manifest preserved when present. "
                                + "Do not open a saved world with this mod set until the conflict is resolved.";
                Logger.warn(message);
                return new IllegalStateException(message);
        }


        private static synchronized void loadPersistence() {
                if (persistenceLoaded) return;
                persistenceLoaded = true;
                Path p = persistenceFile();
                LegacyNumericalSync.adoptAccepted(p);
                try {
                        if (Files.notExists(p)) return;
                        Map<Integer, String> occupiedBlocks = new HashMap<Integer, String>();
                        Map<Integer, String> occupiedItems = new HashMap<Integer, String>();
                        int lineNumber = 0;
                        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                                lineNumber++;
                                String lineText = line.trim();
                                if (lineText.isEmpty() || lineText.startsWith("#")) continue;
                                String[] t = lineText.split("\\s+");
                                if(t.length==4&&t[0].equals("s")){
                                        try{
                                                int count=Integer.parseInt(t[2]);
                                                if(!t[1].matches("stationapi/[a-z0-9_.-]+:[a-z0-9_./-]+")||count<2||count>4096||!t[3].matches("[a-f0-9]{64}")){
                                                        invalidRow(lineNumber,"invalid StationAPI property state layout");continue;
                                                }
                                                var value=new StationStateLayout(count,t[3]);var prior=PERSIST_STATION_STATES.putIfAbsent(t[1],value);
                                                if(prior!=null&&!prior.equals(value))invalidRow(lineNumber,"conflicting StationAPI property state layout "+t[1]);
                                        }catch(NumberFormatException ex){invalidRow(lineNumber,"invalid StationAPI state count");}
                                        continue;
                                }
                                if (t.length != 4 || (!t[0].equals("b") && !t[0].equals("i"))) {
                                        invalidRow(lineNumber, "unknown or incomplete row");
                                        continue;
                                }
                                boolean item = t[0].equals("i");
                                Set<String> bad = item ? ambiguousItems : ambiguousBlocks;
                                Map<String, Integer> map = item ? PERSIST_ITEMS : PERSIST_BLOCKS;
                                BitSet reserved = item ? reservedItemSlots : reservedBlockSlots;
                                Map<Integer, String> occupied = item ? occupiedItems : occupiedBlocks;
                                int legacy;
                                int slot;
                                try {
                                        legacy = Integer.parseInt(t[2]);
                                        slot = Integer.parseInt(t[3]);
                                } catch (NumberFormatException e) {
                                        invalidRow(lineNumber, "non-integer slot or legacy id");
                                        continue;
                                }
                                String key = persistKey(t[1], legacy);
                                if (legacy <= 0 || legacy >= 65536 || slot <= 0 || slot >= (item ? ITEM_ID_CAP : BLOCK_ID_CAP)) {
                                        bad.add(key);
                                        invalidRow(lineNumber, kind(item) + " id out of range for " + key);
                                        continue;
                                }
                                reserved.set(slot);
                                Integer previous = map.putIfAbsent(key, slot);
                                if (previous != null && previous != slot) {
                                        bad.add(key);
                                        invalidRow(lineNumber, "multiple saved " + kind(item) + " slots for " + key);
                                }
                                String owner = occupied.putIfAbsent(slot, key);
                                if (owner != null && !owner.equals(key)) {
                                        bad.add(owner);
                                        bad.add(key);
                                        invalidRow(lineNumber, "saved " + kind(item) + " slot " + slot
                                                        + " claimed by " + owner + " and " + key);
                                }
                        }
                        Logger.info("[idmap] reserved " + reservedBlockSlots.cardinality() + " block slot(s) and "
                                        + reservedItemSlots.cardinality() + " item slot(s) from " + p.getFileName());
                } catch (java.io.IOException | SecurityException t) {
                        blockManifest("cannot read persistence manifest: " + t.getClass().getSimpleName());
                        Logger.warn("[idmap] cannot read persistence manifest; new mappings disabled: " + t);
                }
        }

        private static void blockManifest(String reason) {
                persistenceWritable = false;
                if (fatalManifest == null) fatalManifest = reason;
        }

        private static void invalidRow(int lineNumber, String message) {
                blockManifest("saved manifest line " + lineNumber + ": " + message);
                Logger.warn("[idmap] saved manifest line " + lineNumber + ": " + message
                                + "; refusing to overwrite the original file");
        }

        private static Path persistenceFile() {
                try {
                        return com.legacybridge.FabricPaths.gameDir()
                                        .resolve("config/legacybridge/id-map.json");
                } catch (Throwable t) {
                        return new java.io.File("config/legacybridge/id-map.json").toPath();
                }
        }









        static synchronized boolean blockContaminatedAdvancedMachinesManifest(){
                loadPersistence();
                if(fatalManifest!=null)return true;
                int[] baseDefaults={29999,29998,29997,29996,30000,29993,29992,29991,29962,29970,29968,29989};
                java.util.List<Integer> stranded=new java.util.ArrayList<>();
                for(int id:baseDefaults){
                        String wrong=persistKey("ic2_advmachine",id),correct=persistKey("ic2",id);
                        if(PERSIST_ITEMS.containsKey(wrong)&&!PERSIST_ITEMS.containsKey(correct)
                                &&!ambiguousItems.contains(wrong))stranded.add(id);
                }
                if(stranded.size()>=3){
                        blockManifest("Saved exact IC2 + Advanced Machines profile contains original IC2 base item IDs under the wrong Advanced Machines owner ("+stranded+"). No automatic save migration or ID-map rewrite was attempted. Use a clean instance or restore the last working instance backup before opening that world");
                        Logger.warn("[idmap] exact IC2 Advanced Machines contaminated owner manifest detected; refusing world load or manifest rewrite: "+stranded);
                        return true;
                }
                boolean unexpected=PERSIST_ITEMS.keySet().stream().filter(key->key.startsWith("ic2_advmachine#")).anyMatch(key->{
                        try{return Integer.parseInt(key.substring(key.lastIndexOf('#')+1))>=256;}catch(NumberFormatException ignored){return false;}
                });
                if(unexpected)Logger.warn("[idmap] historic Advanced Machines standalone-item assignments detected, but the exact stranded IC2 default-item signature is inconclusive; back up this instance before loading a saved world");
                return false;
        }


        static synchronized Integer savedItemSlot(String owner, int legacyId) {
                loadPersistence();
                String key = persistKey(owner, legacyId);
                if (fatalManifest != null || ambiguousItems.contains(key)) return null;
                return PERSIST_ITEMS.get(key);
        }

        private static Integer replay(boolean item, String modId, int legacyId) {
                loadPersistence();
                String key = persistKey(modId, legacyId);
                if ((item ? ambiguousItems : ambiguousBlocks).contains(key)) {
                        throw conflict("ambiguous saved " + kind(item) + " key " + key);
                }
                Integer slot = (item ? PERSIST_ITEMS : PERSIST_BLOCKS).get(key);
                if (slot == null) return null;
                Object[] arr = item ? itemArray() : blockArray();
                BitSet consumed = item ? consumedItemSlots : consumedBlockSlots;
                if (consumed.get(slot) || (arr != null && (slot >= arr.length || arr[slot] != null))) {
                        String problem = "saved " + kind(item) + " slot " + slot + " for " + key
                                        + " is unavailable in the runtime registry";
                        blockManifest(problem);
                        throw conflict(problem);
                }
                return slot;
        }

        private static void remember(boolean item, String modId, int legacyId, int slot) {
                (item ? PERSIST_ITEMS : PERSIST_BLOCKS).put(persistKey(modId, legacyId), slot);
                (item ? reservedItemSlots : reservedBlockSlots).set(slot);
                manifestDirty = true;


                if (worldAdmitted) {
                        savePersistence();
                        if (manifestDirty) {
                                String problem = "could not save the new " + kind(item) + " assignment " + persistKey(modId, legacyId);
                                blockManifest(problem);
                                throw conflict(problem);
                        }
                }
        }

        public static synchronized boolean hasStationStateLayout(String identifier){
                loadPersistence();return PERSIST_STATION_STATES.containsKey("stationapi/"+identifier);
        }
        public static synchronized void verifyStationStateLayout(String identifier,int count,String fingerprint){
                loadPersistence();
                String key="stationapi/"+identifier;
                if(!key.matches("stationapi/[a-z0-9_.-]+:[a-z0-9_./-]+")||count<1||count>4096||!fingerprint.matches("[a-f0-9]{64}"))throw new IllegalArgumentException("Invalid StationAPI property state layout");
                StationStateLayout old=PERSIST_STATION_STATES.get(key),current=new StationStateLayout(count,fingerprint);
                if(old!=null&&!old.equals(current)){
                        blockManifest("Original StationAPI property-state layout changed for "+identifier+" (saved "+old.count+", current "+count+"); no state migration attempted");
                        throw conflict(fatalManifest);
                }
                if(count<2)return;
                if(old==null){
                        if(!persistenceWritable||fatalManifest!=null)throw conflict("cannot persist StationAPI property-state layout "+identifier);
                        PERSIST_STATION_STATES.put(key,current);manifestDirty=true;
                        if(worldAdmitted){savePersistence();if(manifestDirty){blockManifest("cannot save StationAPI property-state layout "+identifier);throw conflict(fatalManifest);}}
                }
        }


        public static synchronized int allocEarlyNativeContent(boolean item,String owner,String key,int requested) {
                if(owner==null||!owner.matches("[a-z0-9_-]+")||key==null||!key.matches("[a-zA-Z0-9_./-]+")||key.contains(".."))throw new IllegalArgumentException("Invalid early native content key");
                String identity="early-bta/"+owner+":"+key;
                Integer saved=replay(item,identity,1);
                Object[] own=item?itemArray():blockArray(),other=item?blockArray():itemArray();
                BitSet reserved=item?reservedItemSlots:reservedBlockSlots,consumed=item?consumedItemSlots:consumedBlockSlots;
                BitSet otherReserved=item?reservedBlockSlots:reservedItemSlots,otherConsumed=item?consumedBlockSlots:consumedItemSlots;
                int cap=item?ITEM_ID_CAP:BLOCK_ID_CAP;
                if(saved!=null){int id=saved;if(id<256||id>=cap||(own!=null&&(id>=own.length||own[id]!=null))||consumed.get(id))throw conflict("saved early native slot already occupied: "+identity+" "+id);if(otherReserved.get(id)||otherConsumed.get(id)||(other!=null&&id<other.length&&other[id]!=null))throw conflict("saved early native slot overlaps other content: "+identity+" "+id);consumed.set(id);return id;}
                if(!persistenceWritable)throw conflict("cannot persist early native content "+identity);
                int top=own==null?cap-1:Math.min(cap,own.length)-1;
                int slot=-1;
                if(requested>=256&&requested<=top&&!reserved.get(requested)&&!consumed.get(requested)&&!otherReserved.get(requested)&&!otherConsumed.get(requested)&&(own==null||own[requested]==null)&&(other==null||requested>=other.length||other[requested]==null))slot=requested;
                if(slot<0)for(int i=top;i>=256;i--)if(!reserved.get(i)&&!consumed.get(i)&&!otherReserved.get(i)&&!otherConsumed.get(i)&&(own==null||own[i]==null)&&(other==null||i>=other.length||other[i]==null)){slot=i;break;}
                if(slot<0)throw conflict("no free early native content IDs remain");
                consumed.set(slot);remember(item,identity,1,slot);if(slot!=requested)Logger.info("[bta-early] persistent native id "+identity+" "+requested+" -> "+slot);return slot;
        }

        public static synchronized int allocStationContent(boolean item,String owner,String identifier) {
                String namedOwner="stationapi/"+identifier;
                Integer saved=replay(item,namedOwner,1);
                Object[] own=item?itemArray():blockArray(),other=item?blockArray():itemArray();
                BitSet reserved=item?reservedItemSlots:reservedBlockSlots,consumed=item?consumedItemSlots:consumedBlockSlots;
                BitSet otherReserved=item?reservedBlockSlots:reservedItemSlots,otherConsumed=item?consumedBlockSlots:consumedItemSlots;
                int cap=item?ITEM_ID_CAP:BLOCK_ID_CAP;
                int slot=-1;
                if(saved!=null) {
                    slot=saved;
                    if(otherReserved.get(slot)||otherConsumed.get(slot)||(other!=null&&slot<other.length&&other[slot]!=null))
                        throw conflict("saved StationAPI slot overlaps other content: "+identifier+" "+slot);
                } else {
                    if(!persistenceWritable)throw conflict("cannot persist named StationAPI content "+identifier);
                    int top=own==null?cap-1:Math.min(cap,own.length)-1;
                    for(int i=top;i>=256;i--) {
                        if(reserved.get(i)||consumed.get(i)||otherReserved.get(i)||otherConsumed.get(i)||(own!=null&&own[i]!=null)||(other!=null&&i<other.length&&other[i]!=null))continue;
                        slot=i;break;
                    }
                    if(slot<0)throw conflict("no free StationAPI content IDs remain");
                }
                Map<String,Map<Integer,Integer>> maps=item?nsAllocItems:nsAllocBlocks;
                Map<Integer,Integer> ownerMap=maps.computeIfAbsent(owner,k->new HashMap<>());
                if(ownerMap.containsKey(slot))throw conflict("named StationAPI content ID overlaps an existing source ID: "+identifier);
                consumed.set(slot);
                if(saved==null)remember(item,namedOwner,1,slot);
                ownerMap.put(slot,slot);
                int[] global=item?legacyToItemSlot:legacyToBta;
                if(global[slot]==0)global[slot]=slot;
                else if(global[slot]!=slot)(item?conflictedItems:conflictedBlocks).add(slot);
                if(!item)btaToLegacy.put(slot,slot);
                return slot;
        }


        static synchronized void logInitializationBlocker() {
                loadPersistence();
                if (fatalManifest != null) Logger.warn("[idmap] world loading will be blocked: " + fatalManifest + ". " + RECOVERY);
        }


        public static synchronized String worldLoadBlocker() {
                loadPersistence();
                if (fatalManifest != null) return fatalManifest + ". " + RECOVERY;
                if (manifestDirty) savePersistence();
                if (manifestDirty) {
                        return "New legacy IDs could not be saved atomically. Check that the instance config folder is writable and on a filesystem that supports atomic replacement, then retry. Do not delete the ID map.";
                }
                worldAdmitted = true;
                return null;
        }

        private static void appendRows(StringBuilder sb, char kind, Map<String, Integer> values) {
                for (Map.Entry<String, Integer> entry : values.entrySet()) {
                        String key = entry.getKey();
                        int divider = key.lastIndexOf('#');
                        sb.append(kind).append(' ').append(key, 0, divider).append(' ')
                           .append(key.substring(divider + 1)).append(' ').append(entry.getValue()).append('\n');
                }
        }


        static synchronized byte[] exportNumericalManifest(){
                if(!persistenceLoaded||!persistenceWritable||fatalManifest!=null)return null;
                StringBuilder sb=new StringBuilder("# LegacyBridge persistent id map - DO NOT EDIT WHILE THE GAME RUNS\n# stable (mod, legacyId) -> engine id assignments across mod-set changes\n");
                appendRows(sb,'b',PERSIST_BLOCKS);appendRows(sb,'i',PERSIST_ITEMS);
                for(var state:PERSIST_STATION_STATES.entrySet())sb.append("s ").append(state.getKey()).append(' ').append(state.getValue().count).append(' ').append(state.getValue().fingerprint).append('\n');
                return sb.toString().getBytes(StandardCharsets.UTF_8);
        }


        public static synchronized void savePersistence() {
                loadPersistence();
                if (!persistenceWritable) {
                        Logger.warn("[idmap] write skipped; existing manifest is unreadable or ambiguous");
                        return;
                }
                if (!manifestDirty) return;
                Path temp = null;
                try {
                        Path p = persistenceFile();
                        Path dir = p.getParent();
                        Files.createDirectories(dir);
                        StringBuilder sb = new StringBuilder(
                                "# LegacyBridge persistent id map - DO NOT EDIT WHILE THE GAME RUNS\n"
                                + "# stable (mod, legacyId) -> engine id assignments across mod-set changes\n");
                        appendRows(sb, 'b', PERSIST_BLOCKS);
                        appendRows(sb, 'i', PERSIST_ITEMS);
                        for(var state:PERSIST_STATION_STATES.entrySet())sb.append("s ").append(state.getKey()).append(' ').append(state.getValue().count).append(' ').append(state.getValue().fingerprint).append('\n');
                        temp = Files.createTempFile(dir, ".id-map-", ".tmp");
                        try (FileChannel out = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                                ByteBuffer bytes = ByteBuffer.wrap(sb.toString().getBytes(StandardCharsets.UTF_8));
                                while (bytes.hasRemaining()) out.write(bytes);
                                out.force(true);
                        }

                        Files.move(temp, p, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                        manifestDirty = false;
                        try (FileChannel parent = FileChannel.open(dir, StandardOpenOption.READ)) {
                                parent.force(true);
                        } catch (java.io.IOException | UnsupportedOperationException | SecurityException ignored) {

                        }
                        Logger.info("[idmap] persisted " + PERSIST_BLOCKS.size() + " block mapping(s) and "
                                        + PERSIST_ITEMS.size() + " item mapping(s), including absent mods");
                } catch (java.io.IOException | UnsupportedOperationException | SecurityException t) {
                        Logger.warn("[idmap] atomic persistence save failed; existing manifest untouched: " + t);
                } finally {
                        if (temp != null) {
                                try { Files.deleteIfExists(temp); }
                                catch (java.io.IOException | SecurityException ignored) { }
                        }
                }
        }


        private static boolean engineHasBlock(int id) {
                Object[] arr = blockArray();
                return arr != null && id >= 0 && id < arr.length && arr[id] != null;
        }

        private static final Set<String> warned = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());

        private static void warnOnce(String key, String message) {
                if (warned.add(key)) Logger.warn(message);
        }


        private static synchronized java.util.Map<Object,Integer> reverseLegacyItems() {
                var index = reverseLegacyItems;
                if (index != null) return index;
                java.util.IdentityHashMap<Object,Integer> next = new java.util.IdentityHashMap<>();
                for (java.util.Map.Entry<Integer,Object> e : legacyItems.entrySet())
                        next.putIfAbsent(e.getValue(), e.getKey());
                return reverseLegacyItems = java.util.Collections.unmodifiableMap(next);
        }

        public static int legacyItemId(Object btaItem) {
                if (btaItem == null) return -1;
                var index = reverseLegacyItems;
                if (index == null) index = reverseLegacyItems();
                Integer legacyId = index.get(btaItem);
                return legacyId == null ? VanillaItems.legacyIdOf(btaItem) : legacyId;
        }




        public static int exactLegacyBlockId(Object btaBlock) {
                if (!(btaBlock instanceof net.minecraft.core.block.Block<?> actual)) return -1;
                int stock = VanillaBlocks.legacyIdOf(actual);
                if (stock > 0) return stock;
                if (net.minecraft.core.block.Blocks.getBlock(actual.id()) != actual) return -1;
                Integer legacy = btaToLegacy.get(actual.id());
                return legacy == null ? -1 : legacy;
        }




        public static int legacyBlockId(Object btaBlock) {
                if (btaBlock == null) return -1;
                int vb = VanillaBlocks.legacyIdOf(btaBlock);
                if (vb > 0) return vb;
                try {
                        java.lang.reflect.Method id = btaBlock.getClass().getMethod("id");
                        int btaId = ((Number) id.invoke(btaBlock)).intValue();
                        return blockLegacy(btaId);
                } catch (Throwable t) {
                        return -1;
                }
        }
}
