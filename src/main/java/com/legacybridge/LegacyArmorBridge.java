package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;

   
                             
  
                                                                              
                                                                                         
                                                                               
                         
  
                                                                             
                                                                                             
  
                                                                                
                                                                           
                                                                           
                                                                              
                                                                            
                                                        
   
public final class LegacyArmorBridge {

                                                                                     
    private static final String[] VANILLA_PREFIX = {"cloth", "chain", "iron", "diamond", "gold"};

                                                          
    private static final Map<Integer, String> prefixByIndex = new HashMap<Integer, String>();
                                                  
    private static final Map<String, ArmorMaterial> materialByName = new LinkedHashMap<String, ArmorMaterial>();
                                                                             
    private static final Map<String, Boolean> exported = new HashMap<String, Boolean>();
                                                                  
    private static int nextIndex = 5;

    private LegacyArmorBridge() {}

                                                                            
                                                       
    public static synchronized int addArmor(String prefix) {
        if (prefix == null) prefix = "missing";
                                                                              
        StringBuilder sb = new StringBuilder();
        for (char c : prefix.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '_' || c == '-') sb.append(c);
        }
        if (sb.length() == 0) sb.append("armor").append(nextIndex);
        String name = sb.toString();
        int idx = nextIndex++;
        prefixByIndex.put(idx, name);
        Logger.info("[armor] AddArmor('" + prefix + "') -> index " + idx + " (material legacybridge:" + name + ")");
        return idx;
    }

                                                                             
                                                                             
    public static String prefixForIndexPublic(int renderIndex) {
        return prefixForIndex(renderIndex);
    }

                                                                                      
    public static synchronized String[] legacyPrefixTable() {
        String[] result=java.util.Arrays.copyOf(VANILLA_PREFIX,nextIndex);
        for (var entry:prefixByIndex.entrySet()) result[entry.getKey()]=entry.getValue();
        return result;
    }

                                                              
    public static synchronized String prefixForIndex(int renderIndex) {
        if (renderIndex >= 0 && renderIndex < VANILLA_PREFIX.length) return VANILLA_PREFIX[renderIndex];
        String custom = prefixByIndex.get(renderIndex);
        return custom != null ? custom : null;
    }

                                                                             
                                                                             
                                                                              
    public static synchronized ArmorMaterial materialFor(int renderIndex, LegacyModContainer owner) {
        return materialFor(renderIndex, -1, owner);
    }

                                                                    
                                                                      
                                                                            
                                                                           
                                                        
    public static synchronized ArmorMaterial materialFor(int renderIndex, int points, LegacyModContainer owner) {
                                                                       
                                                                              
                                                                              
        if (renderIndex == 5 && owner != null && "cobblearmour".equals(owner.id)) {
            return LegacyCobbleArmorCompat.original(owner)?cobbleSourceMaterial():materialByName("cobble", points);
        }
        if(renderIndex==5&&LegacyDirtArmorCompat.original(owner))return dirtSourceMaterial();
        if(renderIndex==5&&LegacyRedsArmorCompat.original(owner))return redsSourceMaterial();
        if(renderIndex==5&&swatArchive(owner))return LegacySwatArmorCompat.original(owner)?swatSourceMaterial():materialByName("swat",points);
                                                                                 
                                                                            
                                                                               
        if(owner!=null&&"blackarmor".equals(owner.id)&&renderIndex>=5&&renderIndex<=13){
            String[] original={"red","dkgreenarmor","blackarmor","dkbluearmor","purple","orange","ltblue","ltgreen","pink"};
            return LegacyDyedArmorCompat.original(owner)?dyedSourceMaterial(original[renderIndex-5]):materialByName(original[renderIndex-5],points);
        }
                                                                     
                                                           
        if(renderIndex>=5&&renderIndex<=7&&LegacyNamekCompat.isArchive(owner))return materialByName(new String[]{"gru","lia","ora"}[renderIndex-5],points);
        if(renderIndex==5&&LegacyHaloVisualCompat.spartanArchive(owner))return materialByName("spartan",points);
                                                                           
                                                                         
                                                                      
        if(owner!=null&&"adamantite".equals(owner.id)&&owner.jarName.startsWith("RuneCraft_Pack1_v1813")&&renderIndex>=5&&renderIndex<=11){
            String[] original={"steel","mithril","adamantite","runite","dragon","bronze","granite"};
            return materialByName(original[renderIndex-5],points);
        }
        if(LegacyWoolArmorCompat.original(owner)&&LegacyWoolArmorCompat.prefix(renderIndex)!=null)return woolSourceMaterial(LegacyWoolArmorCompat.prefix(renderIndex));
        String name = prefixForIndex(renderIndex);
        if(LegacyCamoArmorCompat.original(owner)&&LegacyCamoArmorCompat.prefix(name))return camoSourceMaterial(name);
                                                                             
                                                                            
                                                                             
                                                                              
        if(LegacyBirthstonesCompat.isArchive(owner)&&("emerald".equals(name)||"ruby".equals(name)))
            return birthstoneMaterial(name);

        if (name == null && owner != null) {
            name = guessPrefixFromJar(owner);
            if (name != null) prefixByIndex.put(renderIndex, name);
        }
        if (name == null) name = "iron";
        return materialByName(name, points);
    }

                                                                                   

                                                                
    private static final String[] PROFILE_NAMES =
                    {"leather", "chain", "iron", "gold", "diamond", "steel", "nano"};
                                                                           
                                                                     
                                                                          
                                               
    private static final float[][] PROFILE_VALUES = {
                    {20.0F, 20.0F, 20.0F, 120.0F},             
                    {120.0F, 35.0F, 35.0F, 35.0F},           
                    {45.0F, 45.0F, 45.0F, 45.0F},           
                    {70.0F, 70.0F, 70.0F, 70.0F},           
                    {66.0F, 66.0F, 124.0F, 66.0F},             
                    {55.0F, 150.0F, 55.0F, 55.0F},           
                    {85.0F, 85.0F, 85.0F, 85.0F},           
    };
                                                                    
    private static final Map<String, Integer> bestPointsByPrefix = new HashMap<String, Integer>();

                                                                  
    private static int profileForPrefix(String prefix) {
        if ("cloth".equals(prefix) || "leather".equals(prefix)) return 0;
        if ("chain".equals(prefix)) return 1;
        if ("iron".equals(prefix)) return 2;
        if ("gold".equals(prefix)) return 3;
        if ("diamond".equals(prefix)) return 4;
        if ("steel".equals(prefix)) return 5;
        return -1;
    }

                                                                    
    private static int profileForPoints(int points) {
        if (points <= 3) return 0;
        if (points <= 5) return 1;
        if (points <= 6) return 2;
        if (points <= 7) return 3;
        if (points <= 9) return 4;
        if (points <= 11) return 5;
        return 6;
    }

                                                                       
    private static void applyProfile(ArmorMaterial mat, int profile) {
        float[] v = PROFILE_VALUES[profile];
        try {
            java.lang.reflect.Field f = ArmorMaterial.class.getDeclaredField("protection");
            f.setAccessible(true);
            @SuppressWarnings("rawtypes")
            Map rawMap = (Map) f.get(mat);
            if (rawMap != null) {
                rawMap.put(DamageType.COMBAT, Float.valueOf(v[0] / 100.0F));
                rawMap.put(DamageType.BLAST, Float.valueOf(v[1] / 100.0F));
                rawMap.put(DamageType.FIRE, Float.valueOf(v[2] / 100.0F));
                rawMap.put(DamageType.FALL, Float.valueOf(v[3] / 100.0F));
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            mat.withProtectionPercentage(DamageType.COMBAT, v[0]);
            mat.withProtectionPercentage(DamageType.BLAST, v[1]);
            mat.withProtectionPercentage(DamageType.FIRE, v[2]);
            mat.withProtectionPercentage(DamageType.FALL, v[3]);
        } catch (Throwable ignored) {
        }
    }

                                                                        
    public static synchronized ArmorMaterial materialByName(String name) {
        return materialByName(name, -1);
    }

                                                                          
                                                                        
    public static synchronized ArmorMaterial materialByName(String name, int points) {
        ArmorMaterial existing = materialByName.get(name);
        if (existing != null) {
            if (points > 0) {
                Integer best = bestPointsByPrefix.get(name);
                if (best == null || points > best) {
                    bestPointsByPrefix.put(name, points);
                    if (profileForPrefix(name) < 0) {
                                                                          
                        applyProfile(existing, profileForPoints(points));
                    }
                }
            }
            return existing;
        }
        try {
            NamespaceID nsid = NamespaceID.fromPool("legacybridge", name);
            ArmorMaterial mat = new ArmorMaterial(nsid, 160);
            int profile = profileForPrefix(name);
            if (profile < 0) profile = points > 0 ? profileForPoints(points) : 2;
            applyProfile(mat, profile);
            if (points > 0) bestPointsByPrefix.put(name, points);
            ArmorMaterial.register(mat);
            materialByName.put(name, mat);
            Logger.info("[armor] material registered: legacybridge:" + name + " profile="
                            + PROFILE_NAMES[profile] + " (combat/blast/fire/fall = "
                            + PROFILE_VALUES[profile][0] + "/" + PROFILE_VALUES[profile][1]
                            + "/" + PROFILE_VALUES[profile][2] + "/" + PROFILE_VALUES[profile][3] + ")");
            return mat;
        } catch (Throwable t) {
            Logger.warn("[armor] material creation failed for " + name + " (" + t + ")");
            return ArmorMaterial.IRON;
        }
    }

    private static ArmorMaterial cobbleSourceMaterial(){
        String key="cobblearmour_cobble";var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        LegacyCobbleArmorCompat.balance(material);
        ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

    private static ArmorMaterial birthstoneMaterial(String name){
        String key="birthstones_"+name;var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        applyProfile(material,"emerald".equals(name)?2:4);
        ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

    private static ArmorMaterial dirtSourceMaterial(){
        String key="dirtarmor_dirt";var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);LegacyDirtArmorCompat.balance(material);ArmorMaterial.register(material);materialByName.put(key,material);return material;
    }

    private static ArmorMaterial dyedSourceMaterial(String name){
        String key="dyedarmor_"+name;var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        applyProfile(material,2);ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

    private static ArmorMaterial camoSourceMaterial(String name){
        String key="camoarmor_"+name;var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        applyProfile(material,2);ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

    private static ArmorMaterial redsSourceMaterial(){
        String key="redsarmor_redstone";var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);LegacyRedsArmorCompat.balance(material);ArmorMaterial.register(material);materialByName.put(key,material);return material;
    }

    private static ArmorMaterial woolSourceMaterial(String name){
        String key="woolarmor_"+name;var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        LegacyWoolArmorCompat.balance(material);ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

    private static ArmorMaterial swatSourceMaterial(){
        String key="swatarmor_swat";var existing=materialByName.get(key);if(existing!=null)return existing;
        var material=new ArmorMaterial(NamespaceID.fromPool("legacybridge",key),160);
        LegacySwatArmorCompat.balance(material);ArmorMaterial.register(material);materialByName.put(key,material);
        return material;
    }

                                                                                  
                                                                   
    private static String guessPrefixFromJar(LegacyModContainer owner) {
        try {
            String best = null;
            for (String res : armorEntries(owner)) {
                if (res.endsWith("_1.png") && res.length() > "_1.png".length()) {
                    String base = res.substring(0, res.length() - "_1.png".length());
                    if (best == null || base.compareTo(best) < 0) best = base;
                }
            }
            return best;
        } catch (Throwable t) {
            return null;
        }
    }

    private static final java.util.Map<LegacyModContainer,Boolean> SWAT_SOURCE=new java.util.WeakHashMap<>();
    private static synchronized boolean swatArchive(LegacyModContainer owner){
        if(owner==null||!"swat".equals(owner.id)||owner.jar==null)return false;
        return SWAT_SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
            var e=zip.getEntry((c.classRoot==null?"":c.classRoot)+"mod_Swat.class");if(e==null)e=zip.getEntry("mod_Swat.class");
            return e!=null&&java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))).equals("973b02c6a911b91347dc19944b5342a0d31c6253df41155f49f73154323d384d");
        }catch(Exception e){return false;}});
    }
                                                                  
    private static java.util.List<String> armorEntries(LegacyModContainer mod) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        if (mod.jar == null || !mod.jar.isFile()) return out;
        java.util.zip.ZipFile zf = null;
        try {
            zf = new java.util.zip.ZipFile(mod.jar);
            java.util.Enumeration<? extends java.util.zip.ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                String n = en.nextElement().getName().replace('\\','/');
                String root = mod.classRoot == null ? "" : mod.classRoot;
                if (!root.isEmpty() && n.startsWith(root + "armor/")) n = n.substring(root.length());
                if(LegacyNamekCompat.isArchive(mod)){
                    String q=!root.isEmpty()&&n.startsWith(root)?n.substring(root.length()):n;
                    if(q.matches("Namek/(gru|lia|ora)_[12]\\.png"))n="armor/"+q.substring(6);
                }
                if(n.startsWith("Put in armor/")&&LegacyHaloVisualCompat.spartanArchive(mod))n="armor/"+n.substring("Put in armor/".length());
                if(n.startsWith("PUT IN ARMOR FOLDER/")&&swatArchive(mod))n="armor/"+n.substring("PUT IN ARMOR FOLDER/".length());
                if(LegacyEmeraldToolsCompat.original(mod)&&n.startsWith(root+"Put In Armor Folder/")){
                    String q=n.substring((root+"Put In Armor Folder/").length());if(LegacyEmeraldToolsCompat.layerAlias(q)!=null)n="armor/"+q;
                }
                if (n.startsWith("armor/") && n.endsWith(".png")) {
                    String file=n.substring("armor/".length());
                    if (file.matches("[A-Za-z0-9_.-]+\\.png") && !out.contains(file)) out.add(file);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            try { if (zf != null) zf.close(); } catch (Exception ignored) {}
        }
        return out;
    }

                                                                           
                                                                            
                                                                       
                                                                       
    public static synchronized int exportArmorTextures(File assetsRoot) {
        if (exported.containsKey("*")) return 0;
        int n = 0;
        File armorDir = new File(assetsRoot, "legacybridge/textures/armor");
        armorDir.mkdirs();
        try {
            for (LegacyModContainer mod : LegacyBridge.get().getModManager().getLoaded()) {
                if(LegacyRedsArmorCompat.original(mod))for(String file:new String[]{"redstone_1.png","redstone_2.png"}){
                    String alias="redsarmor_"+file;
                    if(!exported.containsKey(alias)){
                        var art=LegacyTextureBridge.loadImage(mod,null,file,true);
                        if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                    }
                }
                if(LegacyDirtArmorCompat.original(mod))for(String file:new String[]{"dirt_1.png","dirt_2.png"}){
                    String alias="dirtarmor_"+file;
                    if(!exported.containsKey(alias)){
                        var art=LegacyTextureBridge.loadImage(mod,null,file,true);
                        if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                    }
                }
                for (String file : armorEntries(mod)) {
                    if(LegacyCobbleArmorCompat.original(mod)&&(file.equals("cobble_1.png")||file.equals("cobble_2.png"))){
                        String alias="cobblearmour_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyBirthstonesCompat.isArchive(mod)&&file.matches("(emerald|ruby)_[12]\\.png")){
                        String alias="birthstones_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyDyedArmorCompat.original(mod)&&LegacyDyedArmorCompat.sourceLayer(file)){
                        String alias="dyedarmor_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyCamoArmorCompat.original(mod)&&LegacyCamoArmorCompat.sourceLayer(file)){
                        String alias="camoarmor_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyWoolArmorCompat.original(mod)&&LegacyWoolArmorCompat.sourceLayer(file)){
                        String alias="woolarmor_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacySpecialArmorCompat.original(mod))for(String alias:LegacySpecialArmorCompat.aliases(file)){
                        if(!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyPowerArmorCompat.original(mod)){
                        String alias=LegacyPowerArmorCompat.layerAlias(file);
                        if(alias!=null&&!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacySwatArmorCompat.original(mod)&&(file.equals("swat_1.png")||file.equals("swat_2.png"))){
                        String alias="swatarmor_"+file;
                        if(!exported.containsKey(alias)){
                            var art=LegacySwatArmorCompat.layer(mod,file);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyMoonArmorCompat.original(mod)){
                        String alias=LegacyMoonArmorCompat.layerAlias(file);
                        if(alias!=null&&!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyNewFoodArmorCompat.original(mod)){
                        String alias=LegacyNewFoodArmorCompat.layerAlias(file);
                        if(alias!=null&&!exported.containsKey(alias)){
                            var art=LegacyTextureBridge.loadImage(mod,null,"armor/"+file,true);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if(LegacyEmeraldToolsCompat.original(mod)){
                        String alias=LegacyEmeraldToolsCompat.layerAlias(file);
                        if(alias!=null&&!exported.containsKey(alias)){
                            var art=LegacyEmeraldToolsCompat.layer(mod,file);
                            if(art!=null&&writePng(new File(armorDir,alias),art)){exported.put(alias,Boolean.TRUE);n++;}
                        }
                    }
                    if (exported.containsKey(file)) continue;
                    BufferedImage img = LegacyTextureBridge.loadImage(mod, null, "armor/" + file, true);
                    if(img==null&&file.matches("(gru|lia|ora)_[12]\\.png")&&LegacyNamekCompat.isArchive(mod))
                        img=LegacyTextureBridge.loadImage(mod,null,"Namek/"+file,true);
                    if(img==null&&file.matches("spartan_[12]\\.png")&&LegacyHaloVisualCompat.spartanArchive(mod)){
                        try(var zip=new java.util.zip.ZipFile(mod.jar)){
                            var e=zip.getEntry("Put in armor/"+file);
                            if(e!=null)try(var in=zip.getInputStream(e)){img=javax.imageio.ImageIO.read(in);}
                        }
                    }
                    if(img==null&&swatArchive(mod)&&(file.equals("swat_1.png")||file.equals("swat_2.png"))){
                        try(var zip=new java.util.zip.ZipFile(mod.jar)){
                            var e=zip.getEntry("PUT IN ARMOR FOLDER/"+file);
                            if(e!=null)try(var in=zip.getInputStream(e)){img=javax.imageio.ImageIO.read(in);}
                        }
                    }
                    if(img==null&&LegacyEmeraldToolsCompat.original(mod))img=LegacyEmeraldToolsCompat.layer(mod,file);
                    if (img == null) continue;
                    if (writePng(new File(armorDir, file), img)) {
                        exported.put(file, Boolean.TRUE);
                        n++;
                    }
                }
            }
                                                                           
                                                                            
            for (String vanilla : VANILLA_PREFIX) {
                for (int layer = 1; layer <= 2; layer++) {
                    String file = vanilla + "_" + layer + ".png";
                    if (exported.containsKey(file)) continue;
                    BufferedImage img = readImage(LegacyArmorBridge.class.getClassLoader(),
                            "assets/minecraft/textures/armor/" + file);
                    if (img == null) img = readImage(null, "/assets/minecraft/textures/armor/" + file);
                    if (img != null && writePng(new File(armorDir, file), img)) {
                        exported.put(file, Boolean.TRUE);
                        n++;
                    }
                }
            }
            exported.put("*", Boolean.TRUE);
            Logger.info("[armor] armor layer textures exported: " + n);
        } catch (Throwable t) {
            Logger.warn("[armor] armor texture export failed: " + t);
        }
        return n;
    }

    private static BufferedImage readImage(ClassLoader cl, String path) {
        String p = path.startsWith("/") ? path.substring(1) : path;
        InputStream in = null;
        try {
            if (cl != null) in = cl.getResourceAsStream(p);
            LegacyClassLoader shared = LegacyClassLoader.sharedOrNull();
            if (in == null && shared != null) in = shared.getResourceAsStream(p);
            if (in == null) {
                ClassLoader tc = Thread.currentThread().getContextClassLoader();
                if (tc != null) in = tc.getResourceAsStream(p);
            }
            if (in == null) in = LegacyBridge.class.getClassLoader().getResourceAsStream(p);
            if (in == null) return null;
            return javax.imageio.ImageIO.read(in);
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
        }
    }

    private static boolean writePng(File out, BufferedImage img) {
        try {
            out.getParentFile().mkdirs();
            if (out.isFile()) return true;
            javax.imageio.ImageIO.write(img, "png", out);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

                                                                   
                                                                   
                                                                     
                                                                  
                                                                   

                                                                          
                                         
    public static boolean wearsLegacyArmor(Object player) {
        try {
            return forEachArmorSlot(player, new SlotVisitor() {
                public Boolean visit(Object item, Object stack, String modId) {
                    return Boolean.TRUE;
                }
            }) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private interface SlotVisitor {
        Boolean visit(Object item, Object stack, String modId);
    }

                                                                          
                                                                              
    private static Boolean forEachArmorSlot(Object player, SlotVisitor v) {
        try {
            Class<?> wearing = Class.forName("net.minecraft.core.entity.IArmorWearing");
            Object p = player;
            int n = ((Integer) p.getClass().getMethod("getNumArmorSlots").invoke(p)).intValue();
            for (int i = 0; i < n; i++) {
                Object slot;
                try {
                    slot = p.getClass().getMethod("getArmorSlotByIndex", int.class).invoke(p, i);
                } catch (Throwable t) {
                    wearDiag("getArmorSlotByIndex failed: " + t);
                    continue;
                }
                if (slot == null) continue;
                Object stack;
                try {
                    stack = p.getClass().getMethod("getItemInArmorSlot",
                                    Class.forName("net.minecraft.core.enums.IArmorShape")).invoke(p, slot);
                } catch (Throwable t) {
                    wearDiag("getItemInArmorSlot failed: " + t);
                    continue;
                }
                if (stack == null) continue;
                Object item;
                try {
                    item = stack.getClass().getMethod("getItem").invoke(stack);
                } catch (Throwable t) {
                    wearDiag("stack.getItem failed: " + t);
                    continue;
                }
                if (!(item instanceof net.minecraft.src.ItemArmor)) continue;
                String modId = owningModId(item);
                Boolean r = v.visit(item, stack, modId);
                if (r != null) return r;
            }
        } catch (Throwable t) {
            wearDiag("armor slot walk failed (" + t + ") - wear protection stays off");
        }
        return null;
    }

                                                                         
                                        
    static String owningModId(Object item) {
        try {
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.btaItem == item) return p.modId;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                                           
                                                                               
    private static boolean wearEnabled(String modId, Object item) {
        if (item == null) return false;
        try {
            LegacyConfigManager.PatchData pd = LegacyConfigManager.patchFor(modId, null);
            if (pd != null && pd.meta.wearProtection != null && !pd.meta.wearProtection.booleanValue()) {
                return false;
            }
            if (pd != null && hasCustomArmorStats(modId, item)) return false;
        } catch (Throwable ignored) {
        }
        return true;
    }

                                                                            
                                                                              
    private static final java.util.Set<String> WEAR_DIAG = java.util.Collections.synchronizedSet(
                    new java.util.HashSet<String>());

    static void wearDiag(String reason) {
        if (WEAR_DIAG.add(reason)) {
            Logger.warn("[armor] " + reason);
        }
    }

    private static boolean hasCustomArmorStats(String modId, Object item) {
        return patchedStatsFor(modId, item) != null;
    }

                                                                       
                                                                         
                    
                                                                        
                                                                           
                                                                           
                                                                             
                                                                             
    public static LegacyConfigManager.ArmorStats patchedStatsFor(String modId, Object item) {
        if (item == null) return null;
        try {
            LegacyConfigManager.PatchData pd = LegacyConfigManager.patchFor(modId, null);
            if (pd == null) return null;
            String cls = item.getClass().getName();
            String dn = displayNameOf(item);
            LegacyConfigManager.ArmorStats classWide = null;
            for (LegacyConfigManager.EntryDef d : pd.entries.values()) {
                if (!"item".equals(d.type) || d.armorCustom == null) continue;
                                                                             
                                                                         
                if(pd.generatedScaffold&&item instanceof net.minecraft.src.ItemArmor original&&
                    !d.armorCustom.hasPerType()&&(d.matchName==null||d.matchName.isBlank())&&
                    d.armorCustom.points==original.damageReduceAmount&&
                    Math.abs(d.armorCustom.absorptionPercent-original.damageReduceAmount*4f)<.001f&&
                    d.armorCustom.durability==original.legacyUnpatchedMaxDamage())continue;
                if (d.legacyName == null || d.legacyName.length() == 0) continue;
                if (!cls.startsWith(d.legacyName)) continue;
                String mn = d.matchName == null ? "" : d.matchName.trim().toLowerCase();
                if (mn.length() > 0) {
                    if (mn.equals(dn)) return d.armorCustom;                       
                } else if (classWide == null) {
                    classWide = d.armorCustom;                                          
                }
            }
            if(classWide!=null)return classWide;
            return LegacyExternalPatches.armorFor(modId,item);
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                                      
                                        
    private static String displayNameOf(Object item) {
        try {
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.btaItem == item || p.shimItem == item) {
                    return p.display == null ? "" : p.display.trim().toLowerCase();
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

                                                                             
                                                                            
    static String damageTypeName(Object damageType) {
        if (damageType == null) return "";
        try {
            Class<?> c = damageType.getClass();
            for (java.lang.reflect.Field f : c.getFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                try {
                    if (f.get(null) == damageType) return f.getName().toUpperCase();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
                                                                        
        try {
            String s = String.valueOf(damageType.getClass().getMethod("getLanguageKey").invoke(damageType));
            int dot = s.lastIndexOf('.');
            return dot < 0 ? s.toUpperCase() : s.substring(dot + 1).toUpperCase();
        } catch (Throwable ignored) {
        }
        return "";
    }

       
                                                                      
                                                                         
                                                                         
                                                                          
                                                                   
                                                                       
                          
       
    public static Float computeWearProtection(Object player, Object damageType) {
        try {
            final java.util.List<Object> stacks = new java.util.ArrayList<Object>();
            final java.util.List<Object> items = new java.util.ArrayList<Object>();
            final java.util.List<String> modIds = new java.util.ArrayList<String>();
            Boolean any = forEachArmorSlot(player, new SlotVisitor() {
                public Boolean visit(Object item, Object stack, String modId) {
                    stacks.add(stack); items.add(item); modIds.add(modId);
                    return null;
                }
            });
            if (items.isEmpty()) {
                wearDiag("wear skipped: no legacy pieces after slot walk (forEach returned no visit)");
                return null;
            }
            float total = 0.0F;
            boolean direct=false;
            java.lang.reflect.Method getProt = null;
            boolean dbg = Boolean.getBoolean("legacybridge.debug");
                                                                         
                                                                          
                                                                 
            String dtName = damageTypeName(damageType);
            for (int i = 0; i < items.size(); i++) {
                Object item = items.get(i);
                Object stack = stacks.get(i);
                String modId = modIds.get(i);
                if("FALL".equals(dtName)&&LegacySlimeBootsCompat.item(item))continue;
                net.minecraft.core.item.material.ArmorMaterial mat =
                                (net.minecraft.core.item.material.ArmorMaterial)
                                item.getClass().getMethod("getArmorMaterial").invoke(item);
                                                                          
                                                                              
                                                                           
                                                                     
                LegacyConfigManager.ArmorStats pst = patchedStatsFor(modId, item);
                if(pst!=null&&pst.directPiecePercent&&damageType instanceof DamageType dt){
                    if(LegacyBuiltinArmor.damageType(dt))total+=pst.pctFor(dtName);
                    direct=true;
                    continue;
                }
                LegacyBuiltinArmor.Profile builtin=pst==null?LegacyBuiltinArmor.profile(modId,item):null;
                if(builtin!=null&&stack instanceof net.minecraft.core.item.ItemStack live&&damageType instanceof DamageType dt){
                    total+=LegacyBuiltinArmor.direct(builtin,live,dt,wearEnabled(modId,item));
                    direct=true;
                    continue;
                }
                float basePct;
                try {
                    if (pst != null && pst.hasPerType()) {
                        basePct = pst.pctFor(dtName);
                    } else {
                        basePct = (Float) item.getClass().getMethod("getArmorPieceProtectionPercentage").invoke(item);
                    }
                } catch (Throwable t) {
                    basePct = 0.0F;
                }
                float piecePct;
                if (wearEnabled(modId, item)) {
                                                      
                    int max;
                    try {
                        max = ((Integer) stack.getClass().getMethod("getMaxDamage").invoke(stack)).intValue();
                    } catch (Throwable t) {
                        max = 0;
                    }
                                                                              
                                                                      
                                                                              
                                                                     
                    int dmg;
                    try {
                        dmg = ((Integer) stack.getClass().getMethod("getItemDamageForDisplay").invoke(stack)).intValue();
                    } catch (Throwable t) {
                        try {
                            dmg = ((Integer) stack.getClass().getMethod("getDamage").invoke(stack)).intValue();
                        } catch (Throwable t2) {
                            dmg = 0;
                        }
                    }
                    float ratio = max > 0 ? Math.max(0.0F, (float) (max - dmg) / (float) max) : 1.0F;
                    if (ratio < 0.05F) ratio = 0.05F;                                   
                    piecePct = basePct * ratio;
                    if (dbg) Logger.info("[armor] wear " + item.getClass().getSimpleName()
                            + " mod=" + modId + " max=" + max + " dmg=" + dmg
                            + " ratio=" + ratio + " type=" + dtName + " -> piecePct=" + piecePct);
                } else {
                    piecePct = basePct;
                    if (dbg) Logger.info("[armor] wear OFF " + item.getClass().getSimpleName()
                            + " mod=" + modId + " type=" + dtName + " -> piecePct=" + piecePct);
                }
                if (getProt == null) {
                    getProt = net.minecraft.core.item.material.ArmorMaterial.class
                                    .getMethod("getProtection", Class.forName("net.minecraft.core.util.helper.DamageType"));
                }
                float matPct = mat != null ? ((Float) getProt.invoke(mat, damageType)).floatValue() : 0.0F;
                total += matPct * piecePct;
            }
            if (dbg) Logger.info("[armor] wear total=" + Math.min(total, 0.95F) + " (type=" + damageType + ")");
            return Float.valueOf(direct?total:Math.min(total, 0.95F));
        } catch (Throwable t) {
            return null;
        }
    }
}
