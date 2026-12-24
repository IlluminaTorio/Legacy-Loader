package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

                                                                                    
public class LegacyTextureBridge {
    private final Map<String, List<OverrideEntry>> pending = new LinkedHashMap<>();
    private final Map<String, Integer> lastReserved = new LinkedHashMap<>();
    private final Map<String,boolean[]> slots=new LinkedHashMap<>();
    private final Map<String,java.util.Set<Integer>> ownedAnimationSlots=new LinkedHashMap<>();
    private static final String STOCK_ITEMS="1111111111111111111111111111111111111101111111011111111111111001111111111111111111111111111011111111100110000011111110000000001111111001100000110000000100000011000000010000001100000000000000110000000000000000000000000000000000000000000000001100000000000000";
    private static final String STOCK_TERRAIN="1111111111111111111111111111110111111111111111111111110111111111111111111111000111111011111111111111001111111110111111111111100011111111000010001111011110000000111111000000000011111100000000001111000000000111111000000000001101000000000001111111111111000011";
                                                                               
                                                                            
                                                          
    public static boolean[] originalSlots(String target){
        String mask="/terrain.png".equals(target)?STOCK_TERRAIN:"/gui/items.png".equals(target)?STOCK_ITEMS:null;
        boolean[] bits=new boolean[256];
        if(mask!=null)for(int i=0;i<256;i++)bits[i]=mask.charAt(i)=='1';
        return bits;
    }
    private static String key(LegacyModContainer mod,String target){return (mod==null?"?":mod.id)+"|"+target;}
    private synchronized void recordOwnedSlot(LegacyModContainer owner,String target,int index){
        if(owner==null||index<0)return;
        ownedAnimationSlots.computeIfAbsent(key(owner,target),k->new java.util.HashSet<>()).add(index);
    }
    public synchronized boolean ownsAnimationSlot(LegacyModContainer owner,String target,int index){
        if(owner==null||index<0)return false;
        return ownedAnimationSlots.getOrDefault(key(owner,target),java.util.Set.of()).contains(index);
    }
    public synchronized boolean[] usedSlots(LegacyModContainer mod,String target){return slots.computeIfAbsent(key(mod,target),k->originalSlots(target));}


    public int addOverride(LegacyModContainer mod, ClassLoader loader, String target, String texture) {
        int index = getUniqueSpriteIndex(mod,target);
        addOverrideAt(mod, loader, target, texture, index);
        return index;
    }

    public void addOverrideAt(LegacyModContainer mod, ClassLoader loader, String target, String texture, int index) {
        OverrideEntry entry = new OverrideEntry();
        entry.modId = mod == null ? "?" : mod.id;
        entry.targetFile = target;
        entry.texturePath = texture;
        entry.index = index;
        entry.image = loadImage(mod, loader, texture, false);
        if(entry.image==null)entry.image=LegacyToolsNStuffCompat.missingIcon(mod,target,texture);
        pending.computeIfAbsent(target, t -> new ArrayList<>()).add(entry);
        recordOwnedSlot(mod,target,index);
        if(index>=0&&index<256)usedSlots(mod,target)[index]=true;
        lastReserved.merge(key(mod,target), index, Math::max);
        String detail = target + " #" + index + " <- " + texture;
        BridgeRuntime.REGISTRY_LOG.add(new String[]{entry.modId, "texture",
                detail + (entry.image == null ? " (image missing)" : "")});
        Logger.info("addOverride[" + entry.modId + "] " + detail +
                (entry.image == null ? " (IMAGE NOT FOUND)" : " (" + entry.image.getWidth() + "x" + entry.image.getHeight() + ")"));
    }

    public synchronized int getUniqueSpriteIndex(LegacyModContainer mod,String target) {
        boolean[] used=usedSlots(mod,target);
                                                                    
        for(int i=0;i<used.length;i++)if(!used[i]){used[i]=true;recordOwnedSlot(mod,target,i);return i;}
                                                                        
                                                                             
        String key=key(mod,target);int next=Math.max(256,lastReserved.getOrDefault(key,255)+1);
        lastReserved.put(key,next);recordOwnedSlot(mod,target,next);return next;
    }

    public Map<String, List<OverrideEntry>> getPending() { return pending; }

    private static LegacyModContainer container(String modId) {
        if (modId == null) return null;
        LegacyBridge bridge = LegacyBridge.get();
        if (bridge == null || bridge.getModManager() == null) return null;
        LegacyModContainer library = null;
        for (LegacyModContainer c : bridge.getModManager().getLoaded()) {
            if (!modId.equals(c.id)) continue;
            if (c.active()) return c;
            if (library == null) library = c;
        }
        return library;
    }

    public BufferedImage loadImageForMod(String modId, String name) {
        return loadImage(container(modId), null, name, false);
    }

    public BufferedImage loadImageForModStrict(String modId, String name) {
        return loadImage(container(modId), null, name, true);
    }

                                                                           
                                                                                 
    public static BufferedImage legacyPixelImage(LegacyModContainer owner,String request){
        BufferedImage image=owner==null?null:loadImage(owner,owner.classLoader,request,true);
        if(image!=null)return image;
        String path=LegacyResources.normalize(request);
        if(path==null)return null;
        String alias=switch(path){
            case "misc/grasscolor.png" -> "assets/legacybridge/colormaps/grasscolor.png";
            case "misc/foliagecolor.png" -> "assets/legacybridge/colormaps/foliagecolor.png";
            case "terrain.png" -> "b173assets/terrain.png";
            default -> null;
        };
        if(alias!=null){try(var in=LegacyTextureBridge.class.getClassLoader().getResourceAsStream(alias)){
            if(in!=null)return ImageIO.read(in);
        }catch(IOException|RuntimeException ex){return null;}}
        return loadImage(owner,owner==null?null:owner.classLoader,request,false);
    }

    static BufferedImage loadImage(LegacyModContainer mod, ClassLoader loader, String request, boolean strict) {
        String path = LegacyResources.normalize(request);
        if (path == null) return null;
        try (InputStream source = open(mod, loader, path, strict)) {
            if (source == null) return null;
                                                                              
                                                                                 
            try (var data = new MemoryCacheImageInputStream(source)) {
                var readers = ImageIO.getImageReaders(data);
                if (!readers.hasNext()) return null;
                var reader = readers.next();
                try {
                    reader.setInput(data, true, true);
                    long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                    if (pixels <= 0 || pixels > 16777216) throw new IOException("invalid texture size: " + pixels);
                    return reader.read(0);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | RuntimeException e) {
            Logger.warn("Texture load failed for " + path + ": " + e);
            return null;
        }
    }

    private static InputStream open(LegacyModContainer mod, ClassLoader loader,
                                    String path, boolean strict) throws IOException {
        if (mod != null && mod.classLoader instanceof LegacyClassLoader legacy) {
            var url = legacy.resourceFrom(mod.loadedJar, path);
            if (url != null) return LegacyResources.open(url);
                                                                               
            loader = legacy;
        }
        if (strict) return null;
        if (loader == null) loader = Thread.currentThread().getContextClassLoader();
        InputStream in = loader == null ? null : loader.getResourceAsStream(path);
        if (in == null) in = LegacyBridge.class.getClassLoader().getResourceAsStream(path);
        if (in != null) return in;
                                                                     
        var base = FabricPaths.gameDir().toAbsolutePath().normalize();
        var file = base.resolve(path).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) return null;
        return file.toRealPath().startsWith(base.toRealPath()) ? Files.newInputStream(file) : null;
    }

    public File modJarOf(String modId) {
        LegacyModContainer c = container(modId);
        return c == null ? null : c.jar;
    }

    public void replayOverrides(Object object) {
                                                                     
    }

    public static class OverrideEntry {
        public String modId;
        public String targetFile;
        public String texturePath;
        public int index;
        public BufferedImage image;
    }
}
