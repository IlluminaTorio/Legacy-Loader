package com.legacybridge;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;






final class LegacyGcapi12ConfigMenu {
    private static final String MOD="mostlymodernrecipes", FILE="config/mostlymodernrecipes/config.json";
    private static final String PKG="net.glasslauncher.mods.api.gcapi.", SOURCE="com.github.telvarost.mostlymodernrecipes.Config";
    private static final long LIMIT=1L<<20;
    private LegacyGcapi12ConfigMenu(){}
    static boolean ownsFile(String file){return FILE.equals(file);}
    private record Entry(String id,String label,String reason){}
    private record Handle(LegacyGcapiConfigMenu.Option option,Context context,byte[] original,Map<?,?> parsed){}
    private static LegacyBabricFabricContainer exact(String id,long size,String sha,ClassLoader loader)throws Exception{
        Object raw=FabricLoader.getInstance().getModContainer(id).orElse(null);
        if(!(raw instanceof LegacyBabricFabricContainer p)||p.legacyContainer().classLoader!=loader||p.legacyContainer().jar==null||p.legacyContainer().jar.length()!=size||!sha.equals(LegacyArchiveCache.fingerprint(p.legacyContainer().jar.toPath())))throw new IOException("Unsupported original config provider: "+id);
        if(!p.legacyContainer().active())throw new IOException("Original config provider inactive: "+id);
        return p;
    }
    static boolean supports(String owner){if(!MOD.equals(owner))return false;try{var loader=LegacyClassLoader.sharedOrNull();if(loader==null)return false;
        exact(MOD,21891L,"0865ddf55b44bf5c70bde5b75d71c32ad82ea093f788d546cfaf441276712841",loader);
        exact("gcapi",201941L,"b227f59e7e2f3cd6b0f23aaf9dc3d59b045ad4e3b1487c90f1733a75c7469c21",loader);



        boolean station=false;for(var m:com.legacybridge.bridge.BabricBridge.detect())if("stationapi".equals(m.id)&&m.jar!=null&&m.jar.length()==34199301L&&"1f4ae19a037a0d004768d2c718fc589d0d118ef5c7f09549246f4448dcd2a5de".equals(LegacyArchiveCache.fingerprint(m.jar.toPath())))station=true;
        return station;
    }catch(Exception|LinkageError failure){return false;}}
    private static final class Context {
        final ClassLoader loader;
        final Path file;
        final Class<?> parser,primitive;
        final List<Entry> entries;
        Context(String owner)throws Exception{
            if(!supports(owner))throw new IOException("Unsupported original GCAPI 1.2.0 configuration");
            loader=LegacyClassLoader.sharedOrNull();var provider=FabricLoader.getInstance().getModContainer(MOD).orElseThrow();
            Class<?> core=Class.forName(PKG+"impl.GCCore",false,loader),category=Class.forName(PKG+"impl.config.ConfigCategory",false,loader),tuple=Class.forName("uk.co.benjiweber.expressions.tuple.BiTuple",false,loader),boolEntry=Class.forName(PKG+"impl.config.entry.BooleanConfigEntry",false,loader),fields=Class.forName(SOURCE+"$ConfigFields",false,loader),src=Class.forName(SOURCE,false,loader);
            @SuppressWarnings("unchecked") Class<? extends Annotation> name=(Class<? extends Annotation>)Class.forName(PKG+"api.ConfigName",false,loader);
            @SuppressWarnings("unchecked") Class<? extends Annotation> comment=(Class<? extends Annotation>)Class.forName("blue.endless.jankson.Comment",false,loader);
            parser=Class.forName("blue.endless.jankson.Jankson",false,loader);primitive=Class.forName("blue.endless.jankson.JsonPrimitive",false,loader);
            if(core.getClassLoader()!=loader||category.getClassLoader()!=loader||boolEntry.getClassLoader()!=loader||src.getClassLoader()!=loader||fields.getClassLoader()!=loader||parser.getClassLoader()!=loader||primitive.getClassLoader()!=loader)throw new IOException("Original config class ownership mismatch");
            if(!(provider instanceof LegacyBabricFabricContainer nativeProvider)||!nativeProvider.ownsClass(SOURCE)||!nativeProvider.ownsClass(SOURCE+"$ConfigFields"))throw new IOException("Original config fields outside exact provider");
            Field loaded=core.getDeclaredField("loaded");loaded.setAccessible(true);if(!loaded.getBoolean(null))throw new IOException("Original config lifecycle incomplete");
            var idType=Class.forName("net.modificationstation.stationapi.api.util.Identifier",false,loader);
            Object key=idType.getMethod("of",String.class).invoke(null,MOD+":config");var configs=(Map<?,?>)core.getField("MOD_CONFIGS").get(null);Object pair=configs.get(key);
            if(pair==null||!tuple.isInstance(pair)||!(tuple.getMethod("one").invoke(pair) instanceof EntrypointContainer<?> ec)||ec.getProvider()!=provider||ec.getEntrypoint().getClass()!=src)throw new IOException("Original config root owner mismatch");
            Object root=tuple.getMethod("two").invoke(pair);if(!category.isInstance(root)||!category.getField("isRoot").getBoolean(root))throw new IOException("Original config root incomplete");
            Field values=category.getField("values");Object multi=values.get(root);Collection<?> children=(Collection<?>)values.getType().getMethod("values").invoke(multi);
            if(children.size()!=12)throw new IOException("Unexpected original config row count");
            List<Entry> found=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(Object child:children){if(child==null||child.getClass()!=boolEntry||boolEntry.getField("multiplayerLoaded").getBoolean(child))throw new IOException("Original local boolean entry not available");
                String id=(String)boolEntry.getField("id").get(child);Field field=(Field)boolEntry.getField("parentField").get(child);
                if(field.getDeclaringClass()!=fields||field.getType()!=Boolean.class||!Modifier.isStatic(field.getModifiers())||!field.getName().equals(id)||!id.matches("[A-Za-z0-9_]{1,96}")||!seen.add(id))throw new IOException("Original boolean field mismatch");
                Annotation label=field.getAnnotation(name),note=field.getAnnotation(comment);
                if(label==null||note==null)throw new IOException("Original option metadata missing");String text=(String)name.getMethod("value").invoke(label),reason=(String)comment.getMethod("value").invoke(note);
                if(!text.equals(boolEntry.getField("name").get(child))||!"Restart required".equals(reason)||!(boolEntry.getField("value").get(child) instanceof Boolean))throw new IOException("Original option metadata mismatch");
                found.add(new Entry(id,text,reason));}
            if(seen.size()!=12)throw new IOException("Original config lifecycle incomplete");found.sort(Comparator.comparing(Entry::id));entries=List.copyOf(found);
            Path dir=FabricLoader.getInstance().getConfigDir().toAbsolutePath().normalize();Path mod=dir.resolve(MOD);file=mod.resolve("config.json");
            if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)||!Files.isDirectory(mod,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(dir)||Files.isSymbolicLink(mod)||!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(file)||!file.toRealPath().startsWith(dir.toRealPath()))throw new IOException("Original local config unavailable");
        }
        Map<?,?> parse(byte[] bytes)throws Exception {String text=new String(bytes,StandardCharsets.UTF_8);if(!Arrays.equals(text.getBytes(StandardCharsets.UTF_8),bytes))throw new IOException("Original config is not valid UTF-8");Object builder=parser.getMethod("builder").invoke(null);Object instance=builder.getClass().getMethod("build").invoke(builder);Object json=parser.getMethod("load",String.class).invoke(instance,text);if(!(json instanceof Map<?,?> map)||map.size()>1024)throw new IOException("Original Jankson object unavailable");return map;}
        Boolean bool(Object element)throws Exception{if(element==null||element.getClass()!=primitive)return null;Object raw=primitive.getMethod("getValue").invoke(element);return raw instanceof Boolean b?b:null;}
    }
    private static byte[] read(Path target)throws IOException{if(!Files.isRegularFile(target,LinkOption.NOFOLLOW_LINKS)||Files.size(target)>LIMIT)throw new IOException("Original config too large or unavailable");try(var in=Files.newInputStream(target,LinkOption.NOFOLLOW_LINKS)){byte[] b=in.readNBytes((int)LIMIT+1);if(b.length>LIMIT)throw new IOException("Original config too large");return b;}}
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static List<Handle> handles(String owner)throws Exception {var c=new Context(owner);byte[] original=read(c.file);var parsed=c.parse(original);String revision=hash(original);List<Handle> result=new ArrayList<>();for(var entry:c.entries){Boolean val=c.bool(parsed.get(entry.id));if(val==null)throw new IOException("Original boolean setting absent: "+entry.id);var option=new LegacyGcapiConfigMenu.Option(FILE,entry.id,"boolean",val.toString(),entry.label,true,entry.reason,0,1,List.of(),revision);result.add(new Handle(option,c,original,parsed));}return List.copyOf(result);}
    static List<LegacyGcapiConfigMenu.Option> options(String owner){try{return handles(owner).stream().map(Handle::option).toList();}catch(Exception|LinkageError failure){return List.of();}}
    static void save(String owner,LegacyGcapiConfigMenu.Option old,String value)throws IOException{
        try{Handle h=handles(owner).stream().filter(x->x.option.file().equals(old.file())&&x.option.path().equals(old.path())).findFirst().orElseThrow(()->new IOException("Original setting not available"));var current=h.option;
            if(!current.editable()||!current.revision().equals(old.revision())||!current.value().equals(old.value())||!current.type().equals(old.type()))throw new IOException("Original config changed or is read-only; reopen settings");
            if(!"true".equals(value)&&!"false".equals(value))throw new IOException("Original GCAPI boolean must be true or false");if(current.value().equals(value))return;
            String source=new String(h.original,StandardCharsets.UTF_8);String quoted=Pattern.quote("\""+current.path()+"\"");var matcher=Pattern.compile("(?m)^([ \\t]*"+quoted+"[ \\t]*:[ \\t]*)(true|false)([ \\t]*,?[ \\t]*(?://[^\\r\\n]*)?\\r?)$").matcher(source);
            if(!matcher.find())throw new IOException("Original config scalar requires manual editing; formatting preserved");String edited=source.substring(0,matcher.start(2))+value+source.substring(matcher.end(2));if(matcher.find())throw new IOException("Ambiguous original config scalar");byte[] next=edited.getBytes(StandardCharsets.UTF_8);Map<?,?> actual=h.context.parse(next);
            if(!h.parsed.keySet().equals(actual.keySet()))throw new IOException("Original config keys would change");for(var e:h.parsed.entrySet()){if(e.getKey().equals(current.path())){if(!Boolean.valueOf(value).equals(h.context.bool(actual.get(e.getKey()))))throw new IOException("Original config edit did not validate");}else if(!Objects.equals(e.getValue(),actual.get(e.getKey())))throw new IOException("Unrelated original config value would change");}
            Path target=h.context.file;if(!Arrays.equals(read(target),h.original))throw new IOException("Original config changed externally; reopen settings");
            Path backup=Files.createTempFile(target.getParent(),".ll-gcapi-backup-",".json");Files.write(backup,h.original);Path temp=Files.createTempFile(target.getParent(),".ll-gcapi-edit-",".json");try{Files.write(temp,next);if(!Arrays.equals(read(target),h.original))throw new IOException("Original config changed externally; reopen settings");Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}
        }catch(IOException e){throw e;}catch(Exception|LinkageError e){throw new IOException("Could not safely save original GCAPI 1.2.0 config",e);}
    }
}
