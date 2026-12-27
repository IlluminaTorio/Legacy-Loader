package com.legacybridge;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;




public final class LegacyGcapiConfigMenu {
    private static final String P="net.glasslauncher.mods.gcapi3.";
    private static final String SHA="521fd621dd3aede2132fa06572e3493cd2dc99e453cc5a1fde79aee9f37c639f";
    private static final long LIMIT=1L<<20;
    private LegacyGcapiConfigMenu(){}
    public record Option(String file,String path,String type,String value,String info,boolean editable,String reason,double min,double max,List<String> choices,String revision){}
    private record Root(Object category,String name,Path file){}
    private record Handle(Option option,Object yaml,Path target,byte[] original,ClassLoader loader,long elementMin,long elementMax){}
    private static final class Context {
        final ClassLoader loader;
        final Class<?> core,category,entry,yaml,section,annotation;
        final Object provider;
        final Path config;
        final List<Root> roots;
        Context(String mod)throws Exception {
            if(!mod.matches("[a-z0-9_.-]{1,128}"))throw new IOException("Invalid original config owner");
            loader=LegacyClassLoader.sharedOrNull();if(loader==null)throw new IOException("Original GCAPI3 is not loaded");
            Object api=FabricLoader.getInstance().getModContainer("gcapi3").orElse(null);
            if(!(api instanceof LegacyBabricFabricContainer gcapi)||!gcapi.legacyContainer().active()||gcapi.legacyContainer().classLoader!=loader||!SHA.equals(LegacyArchiveCache.fingerprint(gcapi.legacyContainer().jar.toPath())))throw new IOException("Unsupported original GCAPI3 build");
            provider=FabricLoader.getInstance().getModContainer(mod).orElse(null);if(!(provider instanceof LegacyBabricFabricContainer b)||!b.legacyContainer().active()||b.legacyContainer().classLoader!=loader)throw new IOException("Original config provider unavailable");
            core=Class.forName(P+"impl.GCCore",false,loader);category=Class.forName(P+"impl.object.ConfigCategoryHandler",false,loader);entry=Class.forName(P+"impl.object.ConfigEntryHandler",false,loader);annotation=Class.forName(P+"api.ConfigEntry",false,loader);yaml=Class.forName(P+"impl.GlassYamlFile",false,loader);section=Class.forName("org.simpleyaml.configuration.ConfigurationSection",false,loader);
            if(core.getClassLoader()!=loader||category.getClassLoader()!=loader||entry.getClassLoader()!=loader||yaml.getClassLoader()!=loader)throw new IOException("Original GCAPI3 config class ownership mismatch");
            var loaded=core.getDeclaredField("loaded");loaded.setAccessible(true);if(!loaded.getBoolean(null)||core.getField("multiplayerSave").get(null)!=null)throw new IOException("Original local configs not ready");
            config=FabricLoader.getInstance().getConfigDir().toAbsolutePath().normalize();var actual=((java.io.File)core.getMethod("getSaveFolder").invoke(null)).toPath().toAbsolutePath().normalize();if(!config.equals(actual))throw new IOException("Non-local GCAPI3 config root");
            Path modDir=config.resolve(mod);if(!Files.isDirectory(config,LinkOption.NOFOLLOW_LINKS)||!Files.isDirectory(modDir,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(modDir))throw new IOException("Original local config folder unavailable");
            Map<?,?> configs=(Map<?,?>)core.getField("MOD_CONFIGS").get(null);if(configs.size()>1024)throw new IOException("Too many original config roots");
            ArrayList<Root> found=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(Object root:configs.values())if(root!=null){var type=root.getClass();if(type.getClassLoader()!=loader||!type.getName().equals(P+"impl.ConfigRootEntry"))continue;
                if(type.getMethod("modContainer").invoke(root)!=provider)continue;
                Object rootAnnotation=type.getMethod("configRoot").invoke(root);String name=String.valueOf(Class.forName(P+"api.ConfigRoot",false,loader).getMethod("value").invoke(rootAnnotation));
                if(!component(name)||!seen.add(name))continue;
                Object rootCategory=type.getMethod("configCategoryHandler").invoke(root);if(!category.isInstance(rootCategory))continue;
                Path file=modDir.resolve(name+".yml");if(Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(file)&&file.toRealPath().startsWith(config.toRealPath()))found.add(new Root(rootCategory,name,file));
            }
            found.sort(Comparator.comparing(Root::name));roots=List.copyOf(found);
        }
        Object parse(byte[] bytes)throws Exception {Object y=yaml.getConstructor().newInstance();yaml.getMethod("loadFromString",String.class).invoke(y,new String(bytes,StandardCharsets.UTF_8));return y;}
        Object get(Object y,String path)throws Exception{return yaml.getMethod("get",String.class).invoke(y,path);}
        Map<String,Object> leaves(Object y)throws Exception {
            Set<?> keys=(Set<?>)yaml.getMethod("getKeys",boolean.class).invoke(y,true);if(keys.size()>4096)throw new IOException("Too many YAML paths");Map<String,Object> result=new HashMap<>();
            for(Object k:keys)if(k instanceof String s){Object value=get(y,s);if(value!=null&&!section.isInstance(value))result.put(s,value);}
            return result;
        }
    }
    private static boolean component(String x){return x.matches("[A-Za-z0-9_-]{1,96}");}
    private static boolean sensitive(String key){String x=key.toLowerCase(Locale.ROOT);return x.contains("password")||x.contains("token")||x.contains("secret")||x.contains("apikey")||x.contains("api_key")||x.contains("username")||x.contains("url")||x.contains("address")||x.contains("path")||x.contains("directory")||x.contains("folder");}
    private static boolean protectedIdentity(String key,String info){String x=key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");String d=info.toLowerCase(Locale.ROOT);return x.equals("id")||x.endsWith("id")||x.startsWith("blockid")||x.startsWith("itemid")||x.startsWith("entityid")||x.startsWith("dimensionid")||x.contains("migration")||x.endsWith("offset")||d.contains("migrate saves")||d.contains("migration");}
    private static byte[] read(Path p)throws IOException {if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>LIMIT)throw new IOException("Original config unavailable or too large");try(var in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){byte[] b=in.readNBytes((int)LIMIT+1);if(b.length>LIMIT)throw new IOException("Original config too large");return b;}}
    private static String hash(byte[] bytes)throws Exception{return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    @SuppressWarnings("unchecked")private static void walk(Context c,Root root,Object category,String path,Object yaml,byte[] bytes,String revision,List<Handle> out,Set<Object> seen,int depth)throws Exception {
        if(depth>8||!seen.add(category)||out.size()>=256)return;
        Object values=c.category.getField("values").get(category);Collection<?> children=(Collection<?>)values.getClass().getMethod("values").invoke(values);
        if(children.size()>1024)throw new IOException("Too many original config entries");
        for(Object child:children){if(child==null||out.size()>=256)continue;Class<?> type=child.getClass();String key=String.valueOf(type.getField("id").get(child));if(!component(key))continue;String full=path.isEmpty()?key:path+"."+key;
            if(c.category.isInstance(child)){walk(c,root,child,full,yaml,bytes,revision,out,seen,depth+1);continue;}
            if(!c.entry.isInstance(child))continue;
            Field field=(Field)type.getField("parentField").get(child);Annotation anno=field.getAnnotation((Class<? extends Annotation>)c.annotation);if(anno==null||Boolean.TRUE.equals(c.annotation.getMethod("hidden").invoke(anno)))continue;
            String info=String.valueOf(c.annotation.getMethod("description").invoke(anno));String comment=String.valueOf(c.annotation.getMethod("comment").invoke(anno));String longInfo=String.valueOf(c.annotation.getMethod("longDescription").invoke(anno));String friendly=String.valueOf(c.annotation.getMethod("name").invoke(anno));if(info.isBlank())info=longInfo;if(info.isBlank())info=comment;if(!friendly.isBlank())info=friendly+(info.isBlank()?"":": "+info);if(info.length()>160)info=info.substring(0,160);
            Class<?> ft=field.getType();List<String> choices=new ArrayList<>();String kind="manual",display="[manual setting]",reason="Original format - manual file";boolean edit=false;
            double min=((Number)c.annotation.getMethod("minValue").invoke(anno)).doubleValue(),max=((Number)c.annotation.getMethod("maxValue").invoke(anno)).doubleValue();Object v=c.get(yaml,full);
            long elementMin=0,elementMax=0;
            if(sensitive(full)){display="[private setting]";reason="Private / manual file";}
            else if(ft==boolean.class||ft==Boolean.class){kind="boolean";if(v instanceof Boolean b){display=b.toString();edit=true;}}
            else if(ft.isEnum()){kind="enum";Object[] enums=ft.getEnumConstants();if(enums.length<=64&&v instanceof Number n&&n.doubleValue()==n.intValue()&&n.intValue()>=0&&n.intValue()<enums.length){for(Object x:enums)choices.add(((Enum<?>)x).name());display=choices.get(n.intValue());edit=true;}}
            else if(ft==String[].class&&v instanceof List<?> list){
                kind="string_list";min=Math.max(0,((Number)c.annotation.getMethod("minArrayLength").invoke(anno)).longValue());
                max=Math.min(64,((Number)c.annotation.getMethod("maxArrayLength").invoke(anno)).longValue());
                elementMin=Math.max(1,((Number)c.annotation.getMethod("minLength").invoke(anno)).longValue());
                elementMax=Math.min(128,((Number)c.annotation.getMethod("maxLength").invoke(anno)).longValue());
                if(min<=max&&elementMin<=elementMax&&list.size()>=min&&list.size()<=max){
                    var tokens=new ArrayList<String>();boolean valid=true;
                    for(Object element:list){if(!(element instanceof String token)||!safeToken(token,elementMin,elementMax)){valid=false;break;}tokens.add(token);}
                    if(valid){display=String.join(", ",tokens);edit=display.length()<=512;if(edit){info=(info.isBlank()?"":info+" | ")+"Comma-separated values";}}
                }
            }
            else if(ft==int.class||ft==Integer.class||ft==float.class||ft==Float.class||ft==double.class||ft==Double.class){kind=ft==int.class||ft==Integer.class?"integer":ft==float.class||ft==Float.class?"float":"double";if(v instanceof Number n&&Double.isFinite(n.doubleValue())&&Double.isFinite(min)&&Double.isFinite(max)&&min<=max){display=n.toString();edit=true;}}
            if(protectedIdentity(full,info+" "+comment)){edit=false;reason="Registry / save migration value is read-only";}else if(edit)reason="Restart required";
            String label="config/"+root.file.getParent().getFileName()+"/"+root.file.getFileName();Option option=new Option(label,full,kind,display,info,edit,reason,min,max,List.copyOf(choices),revision);out.add(new Handle(option,yaml,root.file,bytes,c.loader,elementMin,elementMax));
        }
    }
    private static List<Handle> handles(String owner)throws Exception {Context c=new Context(owner);List<Handle> out=new ArrayList<>();for(Root root:c.roots){byte[] original=read(root.file);Object y=c.parse(original);walk(c,root,root.category,"",y,original,hash(original),out,Collections.newSetFromMap(new IdentityHashMap<>()),0);}return List.copyOf(out);}
    public static synchronized List<Option> options(String owner){if(LegacyGcapi12ConfigMenu.supports(owner))return LegacyGcapi12ConfigMenu.options(owner);try{return handles(owner).stream().map(Handle::option).toList();}catch(Exception|LinkageError failure){return List.of();}}
    public static boolean isOriginalGcapi12(Option option){return option!=null&&LegacyGcapi12ConfigMenu.ownsFile(option.file());}
    private static boolean safeToken(String token,long min,long max){
        return token.length()>=min&&token.length()<=max&&token.matches("[A-Za-z0-9_./:-]+");
    }
    private static Object value(Handle handle,String text)throws IOException {
        Option o=handle.option;
        if(text==null||text.length()>(o.type.equals("string_list")?512:64))throw new IOException("Invalid original config value");
        try{return switch(o.type){
            case "string_list"->{
                List<String> tokens=new ArrayList<>();
                if(!text.isBlank())for(String part:text.split(",",-1)){
                    String token=part.trim();if(!safeToken(token,handle.elementMin,handle.elementMax))throw new IllegalArgumentException();tokens.add(token);
                }
                if(tokens.size()<o.min||tokens.size()>o.max)throw new IllegalArgumentException();
                yield List.copyOf(tokens);
            }
            case "boolean"->{if(!text.equalsIgnoreCase("true")&&!text.equalsIgnoreCase("false"))throw new IllegalArgumentException();yield Boolean.parseBoolean(text);}
            case "enum"->{int n=o.choices.indexOf(text);if(n<0)throw new IllegalArgumentException();yield n;}
            case "integer"->{int n=Integer.parseInt(text);if(n<o.min||n>o.max)throw new IllegalArgumentException();yield n;}
            case "float"->{float n=Float.parseFloat(text);if(!Float.isFinite(n)||n<o.min||n>o.max)throw new IllegalArgumentException();yield n;}
            case "double"->{double n=Double.parseDouble(text);if(!Double.isFinite(n)||n<o.min||n>o.max)throw new IllegalArgumentException();yield n;}
            default->throw new IllegalArgumentException();};}catch(RuntimeException invalid){throw new IOException("Value violates the original GCAPI3 bounds or type");}
    }
    private static boolean equal(Object a,Object b){if(a instanceof Number x&&b instanceof Number y)return Double.compare(x.doubleValue(),y.doubleValue())==0;return java.util.Objects.deepEquals(a,b);}



    private static byte[] editList(Context c,String source,String key,String path,Map<String,Object> original,List<?> set)throws Exception {
        java.util.regex.Pattern head=java.util.regex.Pattern.compile("(?m)^([ ]*)("+java.util.regex.Pattern.quote(key)+"[ ]*:[ ]*)(\\[\\])?([ ]*(?:#[^\r\n]*)?)(\r?\n|$)");
        java.util.regex.Pattern tokenLine=java.util.regex.Pattern.compile("([ ]+)-[ ]+(?:\"([A-Za-z0-9_./:-]+)\"|'([A-Za-z0-9_./:-]+)'|([A-Za-z0-9_./:-]+))[ ]*(\r?\n|$)");
        var matcher=head.matcher(source);byte[] winner=null;int count=0;
        while(matcher.find()){
            if(++count>32)throw new IOException("Ambiguous original YAML sequence");
            String indent=matcher.group(1),lineBreak=matcher.group(5);if(lineBreak.isEmpty())lineBreak="\n";
            int end=matcher.end();String entryIndent=indent+"  ";List<String> previous=new ArrayList<>();
            if(matcher.group(3)==null){
                while(end<source.length()){
                    var entry=tokenLine.matcher(source);entry.region(end,source.length());if(!entry.lookingAt())break;
                    String nextIndent=entry.group(1);if(nextIndent.length()<=indent.length())break;
                    if(previous.isEmpty())entryIndent=nextIndent;else if(!entryIndent.equals(nextIndent))break;
                    String value=entry.group(2)!=null?entry.group(2):entry.group(3)!=null?entry.group(3):entry.group(4);
                    previous.add(value);end=entry.end();if(previous.size()>64)break;
                }
            }
            if(!java.util.Objects.equals(previous,original.get(path)))continue;
            StringBuilder updated=new StringBuilder();updated.append(source,0,matcher.start());
            updated.append(indent).append(matcher.group(2));
            if(set.isEmpty()){if(!matcher.group(2).endsWith(" "))updated.append(' ');updated.append("[]");}
            updated.append(matcher.group(4)).append(lineBreak);
            for(Object token:set)updated.append(entryIndent).append("- \"").append(token).append("\"").append(lineBreak);
            updated.append(source.substring(end));
            byte[] trial=updated.toString().getBytes(StandardCharsets.UTF_8);if(trial.length>LIMIT)continue;
            Map<String,Object> actual;try{actual=c.leaves(c.parse(trial));}catch(Exception malformed){continue;}if(!original.keySet().equals(actual.keySet()))continue;
            boolean valid=true;for(var e:original.entrySet())if(!equal(e.getKey().equals(path)?set:e.getValue(),actual.get(e.getKey()))){valid=false;break;}
            if(!valid)continue;if(winner!=null)throw new IOException("Ambiguous original YAML sequence");winner=trial;
        }
        return winner;
    }
    public static synchronized void save(String owner,Option old,String text)throws IOException {
        if(isOriginalGcapi12(old)){LegacyGcapi12ConfigMenu.save(owner,old,text);return;}
        try{
            Handle h=handles(owner).stream().filter(x->x.option.file.equals(old.file)&&x.option.path.equals(old.path)).findFirst().orElseThrow(()->new IOException("Original config setting not available"));Option current=h.option;
            if(!current.editable||!current.revision.equals(old.revision)||!current.type.equals(old.type)||!current.value.equals(old.value))throw new IOException("Original config changed or is read-only; reopen settings");
            Object set=value(h,text);Context c=new Context(owner);if(c.loader!=h.loader)throw new IOException("Original config provider changed");
            Map<String,Object> original=c.leaves(h.yaml);if(!original.containsKey(current.path))throw new IOException("Original YAML key no longer exists");
            String source=new String(h.original,StandardCharsets.UTF_8);if(!java.util.Arrays.equals(source.getBytes(StandardCharsets.UTF_8),h.original))throw new IOException("Original config is not valid UTF-8");
            String key=current.path.substring(current.path.lastIndexOf('.')+1);
            byte[] next;
            if(current.type.equals("string_list"))next=editList(c,source,key,current.path,original,(List<?>)set);
            else{
            String scalar="(?:true|false|[-+]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][-+]?[0-9]+)?)";
            var matcher=java.util.regex.Pattern.compile("(?m)^([ \\t]*"+java.util.regex.Pattern.quote(key)+"[ \\t]*:[ \\t]*)("+scalar+")([ \\t]*(?:#[^\\r\\n]*)?\\r?)$").matcher(source);
            next=null;int candidates=0;
            while(matcher.find()){
                if(++candidates>32)throw new IOException("Ambiguous original YAML scalar");
                String updated=source.substring(0,matcher.start(2))+set+source.substring(matcher.end(2));byte[] trial=updated.getBytes(StandardCharsets.UTF_8);if(trial.length>LIMIT)continue;
                Map<String,Object> actual=c.leaves(c.parse(trial));if(!original.keySet().equals(actual.keySet()))continue;
                boolean valid=true;for(var e:original.entrySet())if(!equal(e.getKey().equals(current.path)?set:e.getValue(),actual.get(e.getKey()))){valid=false;break;}
                if(!valid)continue;if(next!=null)throw new IOException("Ambiguous original YAML scalar");next=trial;
            }
            }
            if(next==null)throw new IOException("Original YAML value requires manual editing; formatting preserved");
            if(!java.util.Arrays.equals(read(h.target),h.original))throw new IOException("Original config changed externally; reopen settings");
            Path backup=Files.createTempFile(h.target.getParent(),".ll-gcapi-backup-",".yml");Files.write(backup,h.original);
            Path tmp=Files.createTempFile(h.target.getParent(),".ll-gcapi-edit-",".yml");try{Files.write(tmp,next);if(!java.util.Arrays.equals(read(h.target),h.original))throw new IOException("Original config changed externally; reopen settings");Files.move(tmp,h.target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
        }catch(IOException e){throw e;}catch(Exception|LinkageError e){throw new IOException("Could not safely save original GCAPI3 config",e);}
    }
}
