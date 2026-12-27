package com.legacybridge;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;







public final class LegacyExternalPatches {
    public static final String MANIFEST = "META-INF/legacybridge-patch.json";
    public static final int FORMAT = 1;
    public static final String EMBEDDED_ROOT = "/legacybridge/standalone-patches/";
    private static final long MAX_JAR = 48L << 20;
    private static final long MAX_EXPANDED = 32L << 20;
    private static final int MAX_FILE = 8 << 20;
    private static final int MAX_MANIFEST = 512 << 10;
    private static final int MAX_PATCHES = 256;
    private static final int MAX_ENTRIES = 512;
    private static final String IDENTIFIER = "[a-z0-9][a-z0-9_.-]{0,63}";
    private static final String MOD_ID = "[a-z0-9][a-z0-9_-]{0,63}";
    private static final String SHA256 = "[a-fA-F0-9]{64}";
    private static final String LOCALE = "[a-zA-Z]{2,3}(?:[_-][a-zA-Z0-9]{2,8}){0,2}";
    private static volatile State state = new State(Map.of(),Map.of(),"");
    public record PatchStatus(String id,String version,String target,String file,String origin,String status,String reason,int rules,int replacements){}
    private static volatile List<PatchStatus> menuStatuses=List.of();
    public static List<PatchStatus> menuStatuses(){return menuStatuses;}
    private static PatchStatus status(Patch p,String state,String reason){return new PatchStatus(p.id,p.version,p.target,p.file,p.embedded?"Built-in":"External",state,reason,p.rules.size(),p.replacements.size());}
    private static PatchStatus invalid(String file,String origin,String reason){return new PatchStatus(file,"","",file,origin,"Rejected",reason,0,0);}
    private record State(Map<String,List<Patch>> owners, Map<String,Map<String,byte[]>> replacements,String signature){}
    private record Armor(float combat,float blast,float fire,float fall,Integer points,Float absorption,Integer durability,String material){}
    private record Rule(String kind,String className,String slug,String name,int meta,Map<String,String> descriptions,Map<String,List<String>> tips,Armor armor){
        int score(String type,String cls,String actualSlug,String display,int data){
            if(!kind.equals(type)|| (className!=null&&!className.equals(cls)) || (slug!=null&&!slug.equals(actualSlug)))return -1;
            if(name!=null&&!LegacyConfigManager.normalizeMatchName(name).equals(LegacyConfigManager.normalizeMatchName(display)))return -1;
            if(meta>=0&&meta!=data)return -1;
            return (meta>=0?8:0)+(name!=null?4:0)+(slug!=null?2:0)+(className!=null?1:0);
        }
    }
    private record Replacement(String path,String originalSha,byte[] bytes){}
    private record Patch(String id,String version,String target,String targetSha,int priority,String file,boolean embedded,String fingerprint,List<Rule> rules,List<Replacement> replacements){}
    private record Target(LegacyModScanner.ScanResult scan,String id){}
    private static final Comparator<Patch> ORDER=Comparator.<Patch,Boolean>comparing(p->!p.embedded).thenComparingInt(Patch::priority).thenComparing(Patch::id);
    private LegacyExternalPatches(){}


    static synchronized void discover(Path gameDir,List<LegacyModScanner.ScanResult> candidates){
        state=new State(Map.of(),Map.of(),"");
        List<PatchStatus> outcome=new ArrayList<>();menuStatuses=List.of();
        Path directory=gameDir.resolve("patches");
        List<Patch> archives=new ArrayList<>();
        readEmbedded(archives,outcome);
        try{
            if(!Files.exists(directory,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(directory);
            if(!Files.isDirectory(directory,LinkOption.NOFOLLOW_LINKS)){
                throw new IOException("patches is not a real directory");
            }
            List<Path> jars;
            try(var stream=Files.list(directory)){
                jars=stream.filter(p->p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .sorted(Comparator.comparing(p->p.getFileName().toString())).limit(MAX_PATCHES+1L).toList();
            }
            if(jars.size()>MAX_PATCHES){Logger.warn("[external-patch] too many JARs; only first "+MAX_PATCHES+" sorted names considered");jars=jars.subList(0,MAX_PATCHES);}
            for(Path file:jars){
                try{archives.add(read(file,file.getFileName().toString(),false));}
                catch(Exception|LinkageError bad){Logger.warn("[external-patch] rejected "+file.getFileName()+": "+bad.getMessage());outcome.add(invalid(file.getFileName().toString(),"External",bad.getMessage()));}
            }
        }catch(IOException bad){Logger.warn("[external-patch] cannot read patches directory: "+bad);outcome.add(invalid("patches/","External","Cannot read patches directory"));}
        if(archives.isEmpty()){menuStatuses=List.copyOf(outcome);return;}
        Map<String,Integer> counts=new HashMap<>();
        for(Patch p:archives)counts.merge(p.embedded+":"+p.id,1,Integer::sum);
        Map<String,List<Target>> targets=new HashMap<>();
        for(var c:candidates){
            if(c.modClassNames.isEmpty())continue;
            String id=c.modId==null?LegacyModManager.sanitize(c.jar.getName()):c.modId;
            var config=LegacyConfigManager.patchFor(id,c.jar,c.parentJar);
            String candidate=config.meta.id==null?null:config.meta.id.trim().toLowerCase(Locale.ROOT);
            if(candidate!=null&&candidate.length()>=2&&candidate.length()<=32&&candidate.matches("[a-z0-9_-]+"))id=candidate;
            targets.computeIfAbsent(id,k->new ArrayList<>()).add(new Target(c,id));
        }
        archives.sort(ORDER);
        Map<String,List<Patch>> owners=new HashMap<>();
        Map<String,Map<String,byte[]>> bytes=new HashMap<>();
        StringBuilder fingerprints=new StringBuilder();
        LegacyRemapper.TinyMappings mappings=null;
        for(Patch p:archives){
            if(counts.get(p.embedded+":"+p.id)>1){Logger.warn("[external-patch] rejected duplicate id "+p.id+" ("+p.file+")");outcome.add(status(p,"Rejected","Duplicate patch ID"));continue;}
            List<Target> found=targets.getOrDefault(p.target,List.of());
            if(found.isEmpty()){Logger.info("[external-patch] "+p.id+" inactive: target "+p.target+" not installed");outcome.add(status(p,"Inactive","Target not installed"));continue;}
            if(found.size()!=1){Logger.warn("[external-patch] "+p.id+" inactive: ambiguous target "+p.target);outcome.add(status(p,"Inactive","Ambiguous target"));continue;}
            Target t=found.get(0);
            try{
                if(p.targetSha!=null&&!p.targetSha.equalsIgnoreCase(LegacyArchiveCache.fingerprint(t.scan.jar.toPath())))
                    throw new IOException("target SHA-256 mismatch (use the exact target archive)");
                if(!p.replacements.isEmpty()&&mappings==null)mappings=LegacyRemapper.TinyMappings.loadFromOwnJar();
                Map<String,byte[]> prepared=validateReplacements(p,t,mappings);

                String archive=t.scan.jar.getCanonicalPath();
                if(!prepared.isEmpty()){
                    Map<String,byte[]> existing=bytes.computeIfAbsent(archive,k->new LinkedHashMap<>());
                    for(var e:prepared.entrySet()){
                        if(existing.containsKey(e.getKey()))Logger.warn("[external-patch] "+p.id+" supersedes earlier replacement "+e.getKey()+" on "+t.id);
                        existing.put(e.getKey(),e.getValue());
                    }
                    fingerprints.append(p.embedded).append(':').append(p.id).append(':').append(p.fingerprint).append('\n');
                }
                owners.computeIfAbsent(t.id,k->new ArrayList<>()).add(p);
                outcome.add(status(p,"Active","Verified and applied"));
                Logger.info("[external-patch] active "+(p.embedded?"embedded ":"external ")+p.id+" "+p.version+" -> "+t.id+" ("+p.rules.size()+" content rules, "+prepared.size()+" replacements)");
            }catch(Exception|LinkageError bad){Logger.warn("[external-patch] rejected "+p.id+": "+bad.getMessage());outcome.add(status(p,"Rejected",bad.getMessage()));}
        }
        Map<String,List<Patch>> immutableOwners=new HashMap<>();
        owners.forEach((id,patches)->immutableOwners.put(id,List.copyOf(patches)));
        Map<String,Map<String,byte[]>> immutableBytes=new HashMap<>();
        bytes.forEach((path,items)->immutableBytes.put(path,Map.copyOf(items)));
        state=new State(Map.copyOf(immutableOwners),Map.copyOf(immutableBytes),fingerprints.toString());
        menuStatuses=List.copyOf(outcome);
    }



    static String remapSignature(){return state.signature;}
    static byte[] replacement(File archive,String entry){
        if(state.replacements.isEmpty())return null;
        try{
            byte[] result=state.replacements.getOrDefault(archive.getCanonicalPath(),Map.of()).get(entry);
            return result==null?null:result.clone();
        }catch(IOException ignored){return null;}
    }
    static byte[] classBytes(File archive,ZipFile zip,ZipEntry e)throws IOException{
        byte[] replacement=replacement(archive,e.getName());
        return replacement!=null?replacement:LegacyArchiveLayout.readClass(zip,e);
    }

    public static List<String> activePatchIds(String target){
        if(target==null)return List.of();
        return state.owners.getOrDefault(target,List.of()).stream().map(Patch::id).distinct().toList();
    }

    static LegacyConfigManager.EntryDef descriptionFor(String modId,String kind,String slug,String className,String display,int meta,String sourceDisplay){
        if(modId==null)return null;
        String locale=currentLocale();
        String desc=null;
        List<String> tips=null;
        List<Patch> patches=state.owners.getOrDefault(modId,List.of());

        for(int i=patches.size()-1;i>=0&&(desc==null||tips==null);i--){
            Rule bestDesc=null,bestTips=null;int scoreDesc=-1,scoreTips=-1;
            for(Rule r:patches.get(i).rules){
                int score=r.score(kind,className,slug,display,meta);if(score<0)score=r.score(kind,className,slug,sourceDisplay,meta);if(score<0)continue;
                if(desc==null&&score>scoreDesc&&text(r.descriptions,locale)!=null){bestDesc=r;scoreDesc=score;}
                if(tips==null&&score>scoreTips&&text(r.tips,locale)!=null){bestTips=r;scoreTips=score;}
            }
            if(bestDesc!=null)desc=text(bestDesc.descriptions,locale);
            if(bestTips!=null)tips=text(bestTips.tips,locale);
        }
        if(desc==null&&tips==null)return null;
        LegacyConfigManager.EntryDef result=new LegacyConfigManager.EntryDef();
        result.description=desc;
        if(tips!=null)result.tooltips=tips;
        return result;
    }

    static LegacyConfigManager.ArmorStats armorFor(String modId,Object item){
        if(modId==null||!(item instanceof net.minecraft.src.ItemArmor original))return null;
        List<Patch> patches=state.owners.getOrDefault(modId,List.of());
        if(patches.isEmpty())return null;
        String slug=null,name=null;
        for(var p:LegacyContentRegistry.items())if(modId.equals(p.modId)&&(p.btaItem==item||p.shimItem==item)){
            slug=p.slug;name=p.display;break;
        }
        String cls=item.getClass().getName();
        for(int i=patches.size()-1;i>=0;i--){
            Rule best=null;int bestScore=-1;
            for(Rule r:patches.get(i).rules){
                if(r.armor==null)continue;
                int score=r.score("item",cls,slug,name,-1);

                if(score<0&&original.itemName!=null)score=r.score("item",cls,slug,original.itemName,-1);
                if(score>bestScore){best=r;bestScore=score;}
            }
            if(best==null)continue;
            Armor a=best.armor;LegacyConfigManager.ArmorStats out=new LegacyConfigManager.ArmorStats();
            out.points=a.points==null?original.damageReduceAmount:a.points;
            out.absorptionPercent=a.absorption==null?out.points*4f:a.absorption;

            out.durability=a.durability==null?0:a.durability;
            out.material=a.material==null?"":a.material;
            out.combat=a.combat;out.blast=a.blast;out.fire=a.fire;out.fall=a.fall;
            out.directPiecePercent=true;
            return out;
        }
        return null;
    }

    private static <T> T text(Map<String,T> translations,String locale){
        T value=translations.get(locale);
        if(value==null&&locale.contains("_"))value=translations.get(locale.substring(0,locale.indexOf('_')));
        if(value==null)value=translations.get("en_us");
        if(value==null)value=translations.get("en");
        return value;
    }
    private static String currentLocale(){
        try{
            var i=net.minecraft.core.lang.I18n.getInstance();
            if(i!=null&&i.getCurrentLanguage()!=null)return locale(i.getCurrentLanguage().getId());
        }catch(RuntimeException|LinkageError|AssertionError ignored){}
        return "en_us";
    }
    private static String locale(String s){return s.replace('-','_').toLowerCase(Locale.ROOT);}



    private static void readEmbedded(List<Patch> archives,List<PatchStatus> outcome){
        try(InputStream index=LegacyExternalPatches.class.getResourceAsStream(EMBEDDED_ROOT+"index.txt")){
            if(index==null)return;
            byte[] data=index.readNBytes(65537);if(data.length>65536)throw new IOException("embedded patch index too large");
            Set<String> names=new TreeSet<>();
            for(String raw:new String(data,StandardCharsets.UTF_8).split("\\R")){
                String name=raw.trim();if(name.isEmpty()||name.startsWith("#"))continue;
                if(!name.matches("[a-zA-Z0-9][a-zA-Z0-9_.-]{0,127}\\.jar")||!names.add(name))throw new IOException("invalid/duplicate embedded patch name "+name);
                if(names.size()>MAX_PATCHES)throw new IOException("too many embedded patches");
            }
            for(String name:names){
                Path temporary=null;
                try(InputStream in=LegacyExternalPatches.class.getResourceAsStream(EMBEDDED_ROOT+name)){
                    if(in==null)throw new IOException("missing embedded JAR");
                    temporary=Files.createTempFile("legacybridge-embedded-patch-",".jar");
                    try(OutputStream out=Files.newOutputStream(temporary)){
                        byte[] buffer=new byte[16384];long total=0;for(int n;(n=in.read(buffer))!=-1;){
                            if((total+=n)>MAX_JAR)throw new IOException("embedded JAR size limit");out.write(buffer,0,n);
                        }
                    }
                    archives.add(read(temporary,name,true));
                }catch(Exception|LinkageError bad){Logger.warn("[external-patch] rejected embedded "+name+": "+bad.getMessage());outcome.add(invalid(name,"Built-in",bad.getMessage()));}
                finally{if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(IOException ignored){}}
            }
        }catch(IOException bad){Logger.warn("[external-patch] invalid embedded index: "+bad.getMessage());outcome.add(invalid("Embedded patch index","Built-in",bad.getMessage()));}
    }
    private static Patch read(Path jar,String displayFile,boolean embedded)throws Exception{
        if(!Files.isRegularFile(jar,LinkOption.NOFOLLOW_LINKS)||Files.size(jar)>MAX_JAR)throw new IOException("not a regular JAR or exceeds size limit");
        String initialHash=LegacyArchiveCache.fingerprint(jar);
        try(ZipFile zip=new ZipFile(jar.toFile())){
            if(zip.size()>MAX_ENTRIES)throw new IOException("too many ZIP entries");
            Map<String,ZipEntry> entries=new LinkedHashMap<>();long expanded=0;
            Enumeration<? extends ZipEntry> it=zip.entries();
            while(it.hasMoreElements()){
                ZipEntry e=it.nextElement();String name=e.getName();
                safePath(name,e.isDirectory());
                if(e.isDirectory())continue;
                long size=e.getSize();
                if(size<0||size>MAX_FILE||(expanded+=size)>MAX_EXPANDED)throw new IOException("expanded size limit "+name);
                if(entries.putIfAbsent(name,e)!=null)throw new IOException("duplicate ZIP entry "+name);
            }
            ZipEntry m=entries.remove(MANIFEST);
            if(m==null)throw new IOException("missing "+MANIFEST);
            byte[] raw=read(zip,m,MAX_MANIFEST);
            JsonObject manifest=strictJson(new String(raw,StandardCharsets.UTF_8));
            allowed(manifest,"format","id","version","target","targetSha256","priority","content","replacements");
            if(integer(manifest,"format",null,1,1)!=FORMAT)throw new IOException("unsupported format");
            String id=pattern(requiredString(manifest,"id"),IDENTIFIER,"id");
            String version=requiredString(manifest,"version");if(version.length()>64)throw new IOException("version too long");
            String target=pattern(requiredString(manifest,"target"),MOD_ID,"target");
            if(Set.of("minecraft","legacybridge","bta","halplibe","fabricloader").contains(target))throw new IOException("reserved target "+target);
            String sha=optionalString(manifest,"targetSha256");if(sha!=null)pattern(sha,SHA256,"targetSha256");
            int priority=integer(manifest,"priority",0,-100000,100000);
            List<Rule> rules=new ArrayList<>();
            Set<String> selectors=new HashSet<>();
            if(manifest.has("content"))for(JsonElement item:array(manifest.get("content"))){
                JsonObject r=object(item);
                allowed(r,"kind","class","slug","name","meta","descriptions","tooltips","armor");
                String kind=requiredString(r,"kind");if(!kind.equals("item")&&!kind.equals("block"))throw new IOException("unknown content kind "+kind);
                String cls=optionalString(r,"class");
                if(cls!=null)pattern(cls,"[A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*)*","class");
                String slug=optionalString(r,"slug");
                if(slug!=null)pattern(slug,"[a-z0-9_./-]{1,160}","slug");
                String name=optionalString(r,"name");
                if(cls==null&&slug==null)throw new IOException("content selector requires exact class or slug");
                if(name!=null&&name.length()>256)throw new IOException("name too long");
                int meta=integer(r,"meta",-1,-1,65535);
                Map<String,String> d=new LinkedHashMap<>();
                if(r.has("descriptions"))for(var e:object(r.get("descriptions")).entrySet()){
                    String loc=locale(pattern(e.getKey(),LOCALE,"locale"));if(d.putIfAbsent(loc,string(e.getValue(),"description",4096))!=null)throw new IOException("duplicate normalized locale "+loc);
                }
                Map<String,List<String>> tips=new LinkedHashMap<>();
                if(r.has("tooltips"))for(var e:object(r.get("tooltips")).entrySet()){
                    String loc=locale(pattern(e.getKey(),LOCALE,"locale"));
                    List<String> values=new ArrayList<>();for(JsonElement line:array(e.getValue()))values.add(string(line,"tooltip",1024));
                    if(values.size()>32||tips.putIfAbsent(loc,List.copyOf(values))!=null)throw new IOException("invalid tooltip list "+loc);
                }
                Armor a=null;
                if(r.has("armor")){
                    if(!kind.equals("item")||meta!=-1)throw new IOException("armor requires an item selector without meta");
                    JsonObject armor=object(r.get("armor"));allowed(armor,"combat","blast","fire","fall","points","absorptionPercent","durability","material");
                    a=new Armor(decimal(armor,"combat",null,0,100),decimal(armor,"blast",null,0,100),decimal(armor,"fire",null,0,100),decimal(armor,"fall",null,0,100),
                        armor.has("points")?integer(armor,"points",null,0,100):null,
                        armor.has("absorptionPercent")?decimal(armor,"absorptionPercent",null,0,100):null,
                        armor.has("durability")?integer(armor,"durability",null,1,2147483647):null,optionalString(armor,"material"));
                }
                if(d.isEmpty()&&tips.isEmpty()&&a==null)throw new IOException("empty content rule");
                String selector=kind+"|"+cls+"|"+slug+"|"+LegacyConfigManager.normalizeMatchName(name)+"|"+meta;
                if(!selectors.add(selector))throw new IOException("duplicate selector "+selector);
                rules.add(new Rule(kind,cls,slug,name,meta,Map.copyOf(d),Map.copyOf(tips),a));
                if(rules.size()>4096)throw new IOException("too many content rules");
            }
            List<Replacement> replacements=new ArrayList<>();
            if(manifest.has("replacements"))for(var e:object(manifest.get("replacements")).entrySet()){
                if(sha==null)throw new IOException("replacements require targetSha256");
                String path=e.getKey();safePath(path,false);
                if(!(path.endsWith(".class")||path.toLowerCase(Locale.ROOT).endsWith(".png")))throw new IOException("only existing target .class and .png paths may be replaced");
                String old=pattern(string(e.getValue(),"original SHA-256",64),SHA256,"original SHA-256");
                ZipEntry payload=entries.remove("overrides/"+path);
                if(payload==null)throw new IOException("missing overrides/"+path);
                replacements.add(new Replacement(path,old,read(zip,payload,MAX_FILE)));
            }
            entries.remove("META-INF/MANIFEST.MF");
            if(!entries.isEmpty())throw new IOException("unexpected payload "+entries.keySet().iterator().next());
            if(rules.isEmpty()&&replacements.isEmpty())throw new IOException("empty patch");
            String hash=LegacyArchiveCache.fingerprint(jar);
            if(!hash.equals(initialHash))throw new IOException("patch changed while reading");
            return new Patch(id,version,target,sha,priority,displayFile,embedded,hash,List.copyOf(rules),List.copyOf(replacements));
        }
    }
    private static Map<String,byte[]> validateReplacements(Patch p,Target target,LegacyRemapper.TinyMappings mappings)throws Exception{
        if(p.replacements.isEmpty())return Map.of();
        Map<String,byte[]> accepted=new LinkedHashMap<>();
        try(ZipFile zip=LegacyArchiveLayout.open(target.scan.jar)){
            for(Replacement r:p.replacements){
                ZipEntry orig=zip.getEntry(r.path);
                if(orig==null||orig.isDirectory())throw new IOException("target entry missing "+r.path);
                byte[] original=read(zip,orig,MAX_FILE);
                if(!hash(original).equalsIgnoreCase(r.originalSha))throw new IOException("entry SHA-256 mismatch "+r.path);
                if(r.path.endsWith(".class")){
                    String root=target.scan.classRoot==null?"":target.scan.classRoot;
                    if(!r.path.startsWith(root)||LegacyRemapper.AsmTinyRemapper.skipRemapEntry(r.path,root))
                        throw new IOException("class outside selected build "+r.path);
                    ClassReader originalClass=new ClassReader(original),replacement=new ClassReader(r.bytes);
                    String name=originalClass.getClassName();
                    if(!r.path.equals(root+name+".class")||!name.equals(replacement.getClassName()))
                        throw new IOException("class binary identity mismatch "+r.path);
                    if(mappings==null||mappings.classes.containsKey(name)||mappings.classes.containsValue(name)||
                    name.equals("BaseMod")||name.equals("ModLoader")||name.equals("net/minecraft/src/BaseMod")||name.equals("net/minecraft/src/ModLoader")||
                    name.startsWith("net/minecraft/core/")||name.startsWith("net/minecraft/client/")||name.startsWith("net/minecraft/server/")||name.startsWith("com/legacybridge/")||
                    name.startsWith("java/")||name.startsWith("javax/")||name.startsWith("org/spongepowered/")||name.startsWith("net/fabricmc/")||
                    name.startsWith("org/objectweb/asm/"))throw new IOException("base/loader class replacement forbidden: "+name);
                    if(!Objects.equals(originalClass.getSuperName(),replacement.getSuperName())||
                        !Arrays.equals(originalClass.getInterfaces(),replacement.getInterfaces()))
                        throw new IOException("replacement changes class hierarchy "+name);

                    replacement.accept(new ClassNode(),0);
                }else {
                    if(!png(original)||!png(r.bytes))throw new IOException("invalid PNG "+r.path);
                }
                accepted.put(r.path,r.bytes);
            }
        }
        return accepted;
    }
    private static boolean png(byte[] b){
        if(b.length<33||!Arrays.equals(Arrays.copyOf(b,8),new byte[]{(byte)137,80,78,71,13,10,26,10}))return false;
        int w=java.nio.ByteBuffer.wrap(b,16,4).getInt(),h=java.nio.ByteBuffer.wrap(b,20,4).getInt();
        if(w<=0||h<=0||w>4096||h>4096||(long)w*h>16777216)return false;
        try{return javax.imageio.ImageIO.read(new ByteArrayInputStream(b))!=null;}catch(IOException|RuntimeException ex){return false;}
    }
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static byte[] read(ZipFile zip,ZipEntry entry,int limit)throws IOException{
        if(entry.getSize()<0||entry.getSize()>limit)throw new IOException("entry size limit "+entry.getName());
        try(InputStream in=zip.getInputStream(entry)){
            byte[] data=in.readNBytes(limit+1);if(data.length>limit||data.length!=entry.getSize())throw new IOException("entry size mismatch "+entry.getName());return data;
        }
    }
    private static void safePath(String name,boolean directory)throws IOException{
        if(directory&&name.endsWith("/"))name=name.substring(0,name.length()-1);
        if(name.isEmpty()||name.length()>512||name.startsWith("/")||name.indexOf('\\')>=0||name.indexOf(':')>=0||
            name.codePoints().anyMatch(c->c<32||c==127))throw new IOException("unsafe ZIP path "+name);
        for(String segment:name.split("/",-1))if(segment.isEmpty()||segment.equals(".")||segment.equals(".."))throw new IOException("unsafe ZIP path "+name);
    }
    private static JsonObject strictJson(String input)throws IOException{
        try(JsonReader r=new JsonReader(new StringReader(input))){
            r.setLenient(false);JsonElement e=readJson(r,0);
            if(r.peek()!=JsonToken.END_DOCUMENT)throw new IOException("trailing JSON values");return object(e);
        }catch(IllegalStateException|NumberFormatException e){throw new IOException("malformed patch JSON",e);}
    }
    private static JsonElement readJson(JsonReader r,int depth)throws IOException{
        if(depth>32)throw new IOException("JSON depth limit");
        return switch(r.peek()){
            case BEGIN_OBJECT->{JsonObject o=new JsonObject();r.beginObject();while(r.hasNext()){
                String key=r.nextName();if(o.has(key))throw new IOException("duplicate JSON field "+key);
                o.add(key,readJson(r,depth+1));
            }r.endObject();yield o;}
            case BEGIN_ARRAY->{JsonArray a=new JsonArray();r.beginArray();while(r.hasNext())a.add(readJson(r,depth+1));r.endArray();yield a;}
            case STRING->new JsonPrimitive(r.nextString());
            case NUMBER->new JsonPrimitive(new java.math.BigDecimal(r.nextString()));
            case BOOLEAN->new JsonPrimitive(r.nextBoolean());
            case NULL->{r.nextNull();yield JsonNull.INSTANCE;}
            default->throw new IOException("expected a JSON value");
        };
    }
    private static JsonObject object(JsonElement e)throws IOException{if(e==null||!e.isJsonObject())throw new IOException("expected JSON object");return e.getAsJsonObject();}
    private static JsonArray array(JsonElement e)throws IOException{if(e==null||!e.isJsonArray())throw new IOException("expected JSON array");return e.getAsJsonArray();}
    private static void allowed(JsonObject o,String... names)throws IOException{
        Set<String> keys=Set.of(names);for(var e:o.entrySet())if(!keys.contains(e.getKey()))throw new IOException("unknown field "+e.getKey());
    }
    private static String string(JsonElement e,String field,int limit)throws IOException{
        if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isString())throw new IOException("expected string "+field);
        String s=e.getAsString();if(s.isBlank()||s.length()>limit||s.indexOf('\0')>=0)throw new IOException("invalid string "+field);return s;
    }
    private static String optionalString(JsonObject o,String key)throws IOException{return o.has(key)?string(o.get(key),key,512):null;}
    private static String requiredString(JsonObject o,String key)throws IOException{return string(o.get(key),key,512);}
    private static String pattern(String value,String regex,String field)throws IOException{if(!value.matches(regex))throw new IOException("invalid "+field+": "+value);return value;}
    private static Integer integer(JsonObject o,String key,Integer def,int min,int max)throws IOException{
        if(!o.has(key)){if(def==null)throw new IOException("missing "+key);return def;}
        JsonElement e=o.get(key);if(!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isNumber())throw new IOException("not an integer "+key);
        try{int i=e.getAsBigDecimal().intValueExact();if(i<min||i>max)throw new ArithmeticException();return i;}
        catch(ArithmeticException x){throw new IOException("integer outside required range "+key);}
    }
    private static Float decimal(JsonObject o,String key,Float def,float min,float max)throws IOException{
        if(!o.has(key)){if(def==null)throw new IOException("missing "+key);return def;}
        JsonElement e=o.get(key);if(!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isNumber())throw new IOException("not a number "+key);
        float f=e.getAsFloat();if(!Float.isFinite(f)||f<min||f>max)throw new IOException("number outside required range "+key);return f;
    }
}
