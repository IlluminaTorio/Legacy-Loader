package com.legacybridge;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.LinkOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

   
                             
                                                                                
                                                                    
                                                                              
                                                         
  
                                                                             
                                                                       
                                                                
                                                                          
   
public class LegacyConfigManager {

    public static class EntryDef {
        public String type;                           
        public String legacyName;                                
        public String displayName = "";
        public String description = "";
        public List<String> tooltips = new ArrayList<String>();
                                                                          
        public String armorLine;
                                                                             
                                                                             
                                                                 
        public ArmorStats armorCustom;
                                                                            
                                                                               
                                                                            
                                                                            
                                                                             
        public String matchName = "";
        public int matchMeta = -1;
    }

                                                          
                                                                               
                                                                        
                                                                   
                                                               
                                                                            
                                         
    public static class ArmorStats {
        public int points;
        public float absorptionPercent;
        public int durability;
        public String material = "";
        public float combat = -1f;
        public float blast = -1f;
        public float fire = -1f;
        public float fall = -1f;
                                                                                                       
        public boolean directPiecePercent;
        public String toString() {
            return "points=" + points + " absorption%=" + absorptionPercent
                            + " durability=" + durability + " material=" + material
                            + " c/b/f/f=" + combat + "/" + blast + "/" + fire + "/" + fall;
        }
                                                                               
        public float pctFor(String damageType) {
            if (damageType != null) {
                if (damageType.contains("FALL")) return fall >= 0 ? fall / 100f : 0f;
                if (damageType.contains("BLAST")) return blast >= 0 ? blast / 100f
                                : (absorptionPercent > 0 ? absorptionPercent / 100f : 0f);
                if (damageType.contains("FIRE")) return fire >= 0 ? fire / 100f
                                : (absorptionPercent > 0 ? absorptionPercent / 100f : 0f);
            }
                                                                  
            return combat >= 0 ? combat / 100f
                            : (absorptionPercent > 0 ? absorptionPercent / 100f : 0f);
        }
        public boolean hasPerType() {
            return combat >= 0 || blast >= 0 || fire >= 0 || fall >= 0;
        }
    }

                                                                     
    public static class PatchMeta {
        public String id;
        public String name;
        public String version;
        public String description;
        public String icon;                                                                   
        public String authors;
        public String license;
        public String website;
                                                                                
                                                                                              
        public Boolean wearProtection;
    }

                                                                                
                                                             
    public static class PatchData {
        public final PatchMeta meta = new PatchMeta();
        public final Map<String, EntryDef> entries = new LinkedHashMap<String, EntryDef>();
        public String source;
        public boolean generatedScaffold;
        final Map<String,java.util.List<EntryDef>> descriptionIndex=new java.util.HashMap<>();
        final Map<Integer,java.util.List<EntryDef>> metadataDescriptionIndex=new java.util.HashMap<>();
    }

                                                                  
    public static final String EXTENSION = ".patch";

                                                                              
    private static final Map<String, PatchData> PATCH_INDEX = new java.util.HashMap<String, PatchData>();
    private static final Map<String, PatchData> BUILTIN_INDEX = new java.util.HashMap<>();
    private static PatchData builtinPatch(String modId){
        if(modId==null)return null;
        String id="trivia".equals(modId)&&BridgeRuntime.ownerOfClass("mod_Aether")!=null?"aether":modId;
        if(!id.matches("[a-z0-9_\\-]+"))return null;
        synchronized(BUILTIN_INDEX){
            if(BUILTIN_INDEX.containsKey(id))return BUILTIN_INDEX.get(id);
            PatchData result=null;
            try(var in=LegacyConfigManager.class.getResourceAsStream("/legacybridge/builtin-patches/"+id+".patch")){
                if(in!=null){result=parsePatch(new String(in.readAllBytes(),StandardCharsets.UTF_8));if(result!=null){result.source="builtin:"+id;
                    for(EntryDef d:result.entries.values()){
                        String name=normalizeMatchName(d.matchName);
                        if(!name.isEmpty())result.descriptionIndex.computeIfAbsent(name,k->new java.util.ArrayList<>()).add(d);
                        else result.metadataDescriptionIndex.computeIfAbsent(d.matchMeta,k->new java.util.ArrayList<>()).add(d);
                    }
                }}
            }catch(java.io.IOException failure){Logger.warn("[patch] builtin "+id+" "+failure);}
            BUILTIN_INDEX.put(id,result);return result;
        }
    }
                                                                       
                                                                       
                                                                                
    static ArmorStats builtinArmorFor(String modId,String className,String... names){
        PatchData pd=builtinPatch(modId);
        if(pd==null||className==null)return null;
        ArmorStats best=null;int score=-1;
        for(String name:names){
            String key=normalizeMatchName(name);if(key.isEmpty())continue;
            for(EntryDef d:pd.descriptionIndex.getOrDefault(key,java.util.List.of())){
                if(!"item".equals(d.type)||d.armorCustom==null||d.matchMeta>=0)continue;
                int next=className.equals(d.legacyName)?2:"*".equals(d.legacyName)?1:-1;
                if(next<=score||next<0)continue;
                ArmorStats a=d.armorCustom;
                if(!validPiecePct(a.combat)||!validPiecePct(a.blast)||!validPiecePct(a.fire)||!validPiecePct(a.fall))continue;
                best=a;score=next;
            }
        }
        return best;
    }
    private static boolean validPiecePct(float value){return Float.isFinite(value)&&value>=0&&value<=100;}
    public static boolean hasBuiltinDescriptions(String modId){return builtinPatch(modId)!=null;}
    public static String normalizeMatchName(String s){
        return s==null?"":s.replace("\u00c2","").replaceAll("§[0-9a-fk-orA-FK-OR]","").replace('\u00a0',' ').trim().toLowerCase(java.util.Locale.ROOT);
    }

                                                                            
                                                                             
                                                                    
                                                                           
                                                                           
                                                                                
                                                                             
                                                                        
    public static PatchData patchFor(String modId, File jar) {
        return patchFor(modId, jar, null);
    }

    public static PatchData patchFor(String modId, File jar, File parentJar) {
        synchronized (PATCH_INDEX) {
            PatchData d = PATCH_INDEX.get(modId);
            if (d != null) return d;
            d = new PatchData();
            PatchData embedded = readEmbeddedPatch(jar);
            if (embedded == null && parentJar != null && !parentJar.equals(jar)) {
                embedded = readEmbeddedPatch(parentJar);
                if (embedded != null) {
                    Logger.info("[patch] " + modId + ": embedded patch found in PARENT jar "
                                    + parentJar.getName() + " (nested-zip mod)");
                }
            }
            PatchData folder = readFolderPatch(modId);
            PatchData eff = embedded != null ? embedded : folder;
            if (eff != null) {
                d.meta.id = eff.meta.id;
                d.meta.name = eff.meta.name;
                d.meta.version = eff.meta.version;
                d.meta.description = eff.meta.description;
                d.meta.icon = eff.meta.icon;
                d.meta.authors = eff.meta.authors;
                d.meta.license = eff.meta.license;
                d.meta.website = eff.meta.website;
                d.meta.wearProtection = eff.meta.wearProtection;
                d.entries.putAll(eff.entries);
                d.source = eff.source;
                d.generatedScaffold=eff.generatedScaffold;
            }
            PATCH_INDEX.put(modId, d);
            if (embedded != null) {
                Logger.info("[patch] " + modId + ": embedded " + embedded.source
                                + " wins (folder file ignored)");
            }
            return d;
        }
    }

                                                                   
    private static PatchData readEmbeddedPatch(File jar) {
        if (jar == null || !jar.isFile()) return null;
        java.util.zip.ZipFile zf = null;
        try {
            zf = new java.util.zip.ZipFile(jar);
            String base = LegacyModManager.sanitize(jar.getName());
            String[] names = {"legacybridge.patch", "legacybridge.patch.toml",
                            base + ".patch", base + ".toml"};
            for (String n : names) {
                java.util.zip.ZipEntry e = zf.getEntry(n);
                if (e == null) continue;
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                java.io.InputStream in = zf.getInputStream(e);
                try {
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
                } finally {
                    in.close();
                }
                PatchData d = parsePatch(new String(bos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
                if (d != null) {
                    d.source = jar.getName() + "!" + n;
                    return d;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            try { if (zf != null) zf.close(); } catch (Throwable ignored) { }
        }
        return null;
    }

    private static PatchData readFolderPatch(String modId) {
        try {
            Path dir = FabricPaths.gameDir().resolve("config/legacybridge");
            Path file = dir.resolve(modId + EXTENSION);
            if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) file = dir.resolve(modId + ".toml");
            if (!Files.isRegularFile(file)) return null;
            PatchData d = parsePatch(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            if (d != null) d.source = file.getFileName().toString();
            return d;
        } catch (Throwable t) {
            return null;
        }
    }

    public void generateFor(LegacyModContainer c) {
        try {
            Path dir = FabricPaths.gameDir().resolve("config/legacybridge");
            Files.createDirectories(dir);
            Path file = dir.resolve(c.id + EXTENSION);
            Path legacyToml = dir.resolve(c.id + ".toml");                  

                                                                                              
            if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)
                    || Files.exists(legacyToml, LinkOption.NOFOLLOW_LINKS)) return;

            StringBuilder sb = new StringBuilder();
            sb.append("# LegacyBridge config for \"").append(escape(c.jarName)).append("\"\n");
            sb.append("# description/tooltips values are read back on next launch.\n");
            sb.append("# armor = b1.7.3 -> BTA conversion of the armor indicators\n");
            sb.append("#   (points: b1.7.3 damageReduceAmount; absorption: every point = 4%,\n");
            sb.append("#    material protects 100% COMBAT/BLAST/FIRE, 0% FALL like b1.7.3)\n\n");
            sb.append("[meta]\n");
            sb.append("id = \"").append(escape(c.id)).append("\"\n");
            sb.append("jar = \"").append(escape(c.jarName)).append("\"\n");
            sb.append("kind = \"").append(escape(c.kind)).append("\"\n");
            sb.append("version = \"").append(escape(c.version)).append("\"\n");
            sb.append("status = \"").append(c.status).append("\"\n");
            if (c.error != null) sb.append("error = \"").append(escape(c.error)).append("\"\n");
            sb.append("\n");

            List<EntryDef> defs = new ArrayList<EntryDef>();
            for (String b : c.registeredBlocks) {
                defs.add(defaultDef("block", b));
            }
            for (String it : c.registeredItems) {
                EntryDef d = defaultDef("item", it);
                d.armorLine = armorLineFor(c.id, it);
                defs.add(d);
            }

            for (EntryDef d : defs) {
                sb.append("[[").append(d.type).append("s]]\n");
                sb.append("legacyName = \"").append(escape(d.legacyName)).append("\"\n");
                sb.append("displayName = \"").append(escape(d.displayName)).append("\"\n");
                sb.append("description = \"").append(escape(d.description)).append("\"\n");
                if (d.armorLine != null) {
                    sb.append("# ").append(d.armorLine).append("\n");
                }
                sb.append("tooltips = [");
                for (int i = 0; i < d.tooltips.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append('"').append(escape(d.tooltips.get(i))).append('"');
                }
                sb.append("]\n\n");
            }

            if (writeNewPatch(file, sb.toString().getBytes(StandardCharsets.UTF_8)))
                Logger.info("Config scaffold created: " + file + " (" + defs.size() + " entries)");
        } catch (Throwable t) {
            Logger.error("config generation failed for " + c.id, t);
        }
    }

       
                                                                           
                                                                             
                                                                            
                                                          
       
    private String armorLineFor(String modId, String itemClassLabel) {
        try {
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.modId == null || !p.modId.equals(modId)) continue;
                Object shim = p.shimItem;
                if (shim == null || shim.getClass().getName() == null) continue;
                if (!itemClassLabel.startsWith(shim.getClass().getName())) continue;
                if (!(shim instanceof net.minecraft.src.ItemArmor)) continue;
                net.minecraft.src.ItemArmor armor = (net.minecraft.src.ItemArmor) shim;
                int points = armor.armorPieceProtection();
                float absorption = points * 4.0F;
                int durability = armor.getMaxDamage();
                String material = "n/a";
                try {
                    Object mat = armor.getArmorMaterial();
                    if (mat != null) material = String.valueOf(mat);
                } catch (Throwable ignored) {
                }
                return "armor = { points = " + points
                        + ", absorptionPercent = " + String.format("%.0f", absorption)
                        + ", durability = " + durability
                        + ", material = \"" + escape(material) + "\" }";
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

       
                                                                            
                                                                               
                                                                 
                                                                            
                                                                           
       
    public static String descriptionFor(String modId, String kind, String slug) {
        return descriptionFor(modId, kind, slug, null);
    }

    public static String descriptionFor(String modId, String kind, String slug, String className) {
        return descriptionFor(modId, kind, slug, className, null);
    }

                                                                         
                                                                         
                                                                           
    public static String descriptionFor(String modId, String kind, String slug, String className, String displayName) {
        return descriptionFor(modId,kind,slug,className,displayName,-1);
    }
                                                                         
                                                                         
                                                                              
    public static String descriptionFor(String modId,String kind,String slug,String className,String displayName,int meta){
        return descriptionFor(modId,kind,slug,className,displayName,meta,displayName);
    }
                                                                                          
    public static String descriptionFor(String modId,String kind,String slug,String className,String displayName,int meta,String sourceDisplay){
        try{
            EntryDef custom=descriptionEntry(patchFor(modId,null),kind,slug,className,displayName,meta,false);
            EntryDef defaults=descriptionEntry(builtinPatch(modId),kind,slug,className,displayName,meta,true);
            EntryDef external=LegacyExternalPatches.descriptionFor(modId,kind,slug,className,displayName,meta,sourceDisplay);
            String desc=custom!=null&&custom.description!=null&&!custom.description.isBlank()?custom.description:
                external!=null&&external.description!=null?external.description:defaults==null?"":defaults.description;
            StringBuilder sb=new StringBuilder(desc==null?"":desc);
            java.util.List<String> tips=custom!=null&&!custom.tooltips.isEmpty()?custom.tooltips:
                external!=null&&!external.tooltips.isEmpty()?external.tooltips:defaults==null?java.util.List.of():defaults.tooltips;
            for(String tip:tips){if(tip==null||tip.isBlank())continue;if(sb.length()>0)sb.append('\n');sb.append(tip);}
            return sb.length()==0?null:sb.toString();
        }catch(Throwable ignored){return null;}
    }
    private static EntryDef descriptionEntry(PatchData pd,String kind,String slug,String className,String displayName,int meta,boolean builtin){
        if(pd==null)return null;
        String dn=normalizeMatchName(displayName),s=slug==null?"":slug.toLowerCase(java.util.Locale.ROOT),cn=className==null?"":className;
        EntryDef best=null;int bestScore=-1;
        java.util.Collection<EntryDef> entries=pd.entries.values();
        if(builtin){java.util.List<EntryDef> matches=new java.util.ArrayList<>(pd.descriptionIndex.getOrDefault(dn,java.util.List.of()));
            matches.addAll(pd.metadataDescriptionIndex.getOrDefault(meta,java.util.List.of()));
            if(meta!=-1)matches.addAll(pd.metadataDescriptionIndex.getOrDefault(-1,java.util.List.of()));
            entries=matches;
        }
        for(EntryDef d:entries){
            if(!kind.equals(d.type))continue;
            if((d.description==null||d.description.isBlank())&&(d.tooltips==null||d.tooltips.isEmpty()))continue;
            if(d.matchMeta>=0&&d.matchMeta!=meta)continue;
            String ln=d.legacyName==null?"":d.legacyName,mn=normalizeMatchName(d.matchName);
            if(!mn.isEmpty()&&!mn.equals(dn))continue;
            boolean bySlug=!s.isEmpty()&&ln.toLowerCase(java.util.Locale.ROOT).contains(s);
            boolean byClass=!cn.isEmpty()&&!ln.isEmpty()&&cn.startsWith(ln);
                                                                           
                                                                             
            boolean byName="*".equals(ln)&&!mn.isEmpty()&&mn.equals(dn);
            if(!(bySlug||byClass||byName))continue;
            int score=(d.matchMeta>=0?8:0)+(!mn.isEmpty()?4:0)+(byClass||bySlug?2:0);
            if(score>bestScore){best=d;bestScore=score;}
        }
        return best;
    }

    private static boolean writeNewPatch(Path file, byte[] contents) throws java.io.IOException {
        Path staged = Files.createTempFile(file.getParent(), ".legacy-patch-", ".tmp");
        try {
            Files.write(staged, contents);
            try {
                                                                                           
                Files.createLink(file, staged);
                return true;
            } catch (FileAlreadyExistsException occupied) {
                return false;
            } catch (UnsupportedOperationException | java.nio.file.FileSystemException noLink) {
                                                                                   
                try {
                    Files.write(file, contents, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                    return true;
                } catch (FileAlreadyExistsException occupied) {
                    return false;
                }
            }
        } finally {
            Files.deleteIfExists(staged);
        }
    }

    private static EntryDef defaultDef(String type, String legacyName) {
        EntryDef d = new EntryDef();
        d.type = type;
        d.legacyName = legacyName;
        return d;
    }

                                                                  
                                                                       
    private static PatchData parsePatch(String text) {
        if (text == null || text.length() == 0) return null;
        PatchData d = new PatchData();
        d.generatedScaffold=text.startsWith("# LegacyBridge config for ");
        Map<String, EntryDef> out = d.entries;
        Scanner sc = new Scanner(new java.io.StringReader(text));
        String currentSection = null;
        EntryDef current = null;
        try {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (line.startsWith("[[") && line.endsWith("]]")) {
                    String section = line.substring(2, line.length() - 2);
                    if (section.equals("blocks")) {
                        current = new EntryDef();
                        current.type = "block";
                    } else if (section.equals("items")) {
                        current = new EntryDef();
                        current.type = "item";
                    } else {
                        current = null;
                    }
                    currentSection = current != null ? current.type : currentSection;
                    continue;
                }
                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1);
                    current = null;
                    continue;
                }
                if ("meta".equals(currentSection)) {
                    int eq = line.indexOf('=');
                    if (eq < 0) continue;
                    String key = line.substring(0, eq).trim();
                    String val = unquote(line.substring(eq + 1).trim());
                    if (key.equals("id")) d.meta.id = val;
                    else if (key.equals("name")) d.meta.name = val;
                    else if (key.equals("version")) d.meta.version = val;
                    else if (key.equals("description")) d.meta.description = val;
                    else if (key.equals("icon")) d.meta.icon = val;
                    else if (key.equals("authors")) d.meta.authors = val;
                    else if (key.equals("license")) d.meta.license = val;
                    else if (key.equals("website")) d.meta.website = val;
                    else if (key.equals("armorWearProtection")) d.meta.wearProtection = Boolean.valueOf(
                                    val.equalsIgnoreCase("true") || val.equals("1") || val.equalsIgnoreCase("yes"));
                    continue;
                }
                if (current == null) continue;
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                if (key.equals("legacyName")) {
                    current.legacyName = unquote(val);
                                                                               
                                                                   
                                                                              
                                                         
                    out.put(current.type + ":" + current.legacyName + ":" + out.size(), current);
                } else if (key.equals("matchName")) {
                    current.matchName = unquote(val);
                } else if (key.equals("matchMeta")) {
                    try{current.matchMeta=Integer.parseInt(val);}catch(NumberFormatException ignored){}
                } else if (key.equals("displayName")) {
                    current.displayName = unquote(val);
                } else if (key.equals("description")) {
                    current.description = unquote(val);
                } else if (key.startsWith("armor")) {
                                                                                 
                                                                            
                    current.armorCustom = parseArmorStats(val);
                } else if (key.equals("tooltips")) {
                    val = val.replace("[", "").replace("]", "");
                    for (String part : val.split(",")) {
                        String t = unquote(part.trim());
                        if (!t.isEmpty()) current.tooltips.add(t);
                    }
                }
            }
        } finally {
            sc.close();
        }
        return d;
    }

                                                                       
                                                                               
    private static ArmorStats parseArmorStats(String val) {
        if (val == null) return null;
        int ob = val.indexOf('{');
        if (ob < 0) return null;
        int cb = val.lastIndexOf('}');
        String body = cb > ob ? val.substring(ob + 1, cb) : val.substring(ob + 1);
        ArmorStats s = new ArmorStats();
        boolean any = false;
        for (String part : body.split(",")) {
            int eq = part.indexOf('=');
            if (eq < 0) continue;
            String k = part.substring(0, eq).trim();
            String v = unquote(part.substring(eq + 1).trim());
            try {
                if (k.equals("points")) { s.points = Integer.parseInt(v); any = true; }
                else if (k.equals("absorptionPercent")) { s.absorptionPercent = Float.parseFloat(v); any = true; }
                else if (k.equals("durability")) { s.durability = Integer.parseInt(v); any = true; }
                else if (k.equals("material")) { s.material = v; any = true; }
                                                            
                else if (k.equals("combat")) { s.combat = Float.parseFloat(v); any = true; }
                else if (k.equals("blast")) { s.blast = Float.parseFloat(v); any = true; }
                else if (k.equals("fire")) { s.fire = Float.parseFloat(v); any = true; }
                else if (k.equals("fall")) { s.fall = Float.parseFloat(v); any = true; }
            } catch (NumberFormatException ignored) {
            }
        }
        return any ? s : null;
    }

    static String unquote(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return s;
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
