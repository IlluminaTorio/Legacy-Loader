package com.legacybridge;

import net.minecraft.src.MLProp;
import net.minecraft.src.ModLoader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


public final class LegacyModProperties {
    private static final long MAX_BYTES = 2L << 20;
    private static final String MASTER = "ModLoader";
    private LegacyModProperties() {}

    private static Path file(String name) throws IOException {
        if (name.isBlank() || name.contains("/") || name.contains("\\") || name.contains(":"))
            throw new IOException("Invalid configuration name");
        Path root = FabricPaths.gameDir().resolve("config");
        Files.createDirectories(root);
        Path file = root.resolve(name + ".cfg");
        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS) && !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Not a regular configuration file: " + file);
        return file;
    }

    private static Properties read(Path path) throws IOException {
        Properties p = new Properties();
        if (Files.exists(path)) {
            if (Files.size(path) > MAX_BYTES) throw new IOException("Configuration exceeds 2 MiB: " + path);
            try (InputStream input = Files.newInputStream(path)) {
                p.load(input);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Invalid properties file " + path + ": " + ex.getMessage(), ex);
            }
        }
        return p;
    }



    private static void write(Path path, Properties values, String help, boolean append) throws IOException {
        if (values.isEmpty() && append) return;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (append && Files.exists(path)) {
            if (Files.size(path) > MAX_BYTES) throw new IOException("Configuration exceeds 2 MiB: " + path);
            Files.copy(path, out);
            out.write('\n');
        }
        values.store(out, help);
        if (out.size() > MAX_BYTES) throw new IOException("Configuration exceeds 2 MiB: " + path);
        Path tmp = Files.createTempFile(path.getParent(), ".modloader-", ".cfg");
        try {
            Files.write(tmp, out.toByteArray());
            LegacyArchiveCache.publish(tmp, path);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    public static void loadConfig() throws IOException {
        Properties config = read(file(MASTER));
        ModLoader.props.clear();
        ModLoader.props.putAll(config);
    }

    public static void saveConfig() throws IOException {
        write(file(MASTER), ModLoader.props, "ModLoader Config", false);
    }

    static void prepare(List<LegacyModScanner.ScanResult> candidates) {
        if (candidates.stream().allMatch(c -> c.modClassNames.isEmpty())) return;
        try {
            loadConfig();
            Properties defaults = new Properties();
            for (var c : candidates) {
                for (String name : c.modClassNames) {
                    if (setting(name) == null) {
                        defaults.setProperty(name, "on");
                        ModLoader.props.setProperty(name, "on");
                    }
                }
            }
            write(file(MASTER), defaults, "ModLoader: set a mod to off to disable its entry point", true);
        } catch (IOException | SecurityException ex) {
            Logger.warn("[config] Cannot prepare ModLoader.cfg: " + ex);
        }
    }

    private static String setting(String name) {
        return ModLoader.props.getProperty(name, ModLoader.props.getProperty(name.substring(name.lastIndexOf('.') + 1)));
    }

    static boolean enabled(String name) {
        String value = setting(name);
        if (value == null) return true;
        String s = value.trim();
        return !s.equalsIgnoreCase("off") && !s.equalsIgnoreCase("no") && !s.equalsIgnoreCase("false");
    }

    static void apply(Class<?> mod) {


        List<Field> fields = new ArrayList<>();
        try {
            for (Field f : mod.getFields()) {
                int flags = f.getModifiers();
                if (Modifier.isStatic(flags) && !Modifier.isFinal(flags)
                        && f.isAnnotationPresent(MLProp.class)) fields.add(f);
            }
        } catch (NoClassDefFoundError | TypeNotPresentException ex) {
            Logger.warn("[config] Unavailable field type on " + mod.getName() + ": " + ex);
            return;
        }
        if (fields.isEmpty()) return;
        try {
            Path path = file(mod.getName());
            Properties stored = read(path);
            Properties defaults = new Properties();
            StringBuilder help = new StringBuilder(mod.getName());
            for (Field f : fields) {
                try {
                    MLProp prop = f.getAnnotation(MLProp.class);
                    String key = prop.name().isEmpty() ? f.getName() : prop.name();
                    double min = Math.max(prop.minD(), prop.min());
                    double max = Math.min(prop.maxD(), prop.max());
                    if (!f.canAccess(null) && !f.trySetAccessible()) continue;
                    if (stored.containsKey(key)) {
                        Object value = convert(stored.getProperty(key), f.getType());
                        if (value instanceof Number n && (!Double.isFinite(n.doubleValue())
                                || n.doubleValue() < min || n.doubleValue() > max))
                            throw new IllegalArgumentException("outside [" + min + ", " + max + "]");
                        f.set(null, value);
                    } else {
                        Object current = f.get(null);
                        if (!(current instanceof String || current instanceof Boolean || current instanceof Character
                                || current instanceof Number)) continue;
                        defaults.setProperty(key, current.toString());
                        help.append('\n').append(key).append(" (").append(f.getType().getSimpleName()).append(")");
                        if (Double.isFinite(min)) help.append(" >= ").append(min);
                        if (Double.isFinite(max)) help.append(" <= ").append(max);
                        if (!prop.info().isEmpty()) help.append("  ").append(prop.info());
                    }
                } catch (IllegalAccessException | RuntimeException ex) {
                    Logger.warn("[config] Kept default for " + mod.getName() + "." + f.getName() + ": " + ex);
                }
            }
            write(path, defaults, help.toString(), true);
        } catch (IOException | SecurityException ex) {
            Logger.warn("[config] Cannot load or update " + mod.getName() + ": " + ex);
        }
    }

    private static Object convert(String raw, Class<?> type) {
        if (type == String.class) return raw;
        String s = raw.trim();
        if (type == int.class || type == Integer.class) return Integer.valueOf(s);
        if (type == long.class || type == Long.class) return Long.valueOf(s);
        if (type == float.class || type == Float.class) return Float.valueOf(s);
        if (type == double.class || type == Double.class) return Double.valueOf(s);
        if (type == short.class || type == Short.class) return Short.valueOf(s);
        if (type == byte.class || type == Byte.class) return Byte.valueOf(s);
        if ((type == char.class || type == Character.class) && raw.length() == 1) return raw.charAt(0);
        if (type == boolean.class || type == Boolean.class) {
            if ("true".equalsIgnoreCase(s) || "on".equalsIgnoreCase(s) || "1".equals(s)) return true;
            if ("false".equalsIgnoreCase(s) || "off".equalsIgnoreCase(s) || "0".equals(s)) return false;
        }
        throw new IllegalArgumentException("invalid " + type.getSimpleName() + " setting");
    }


    public record MenuEntry(String name,boolean nextEnabled){}
    public record MenuOption(String entry,String key,String type,String value,String info,boolean editable,String reason,double min,double max){}
    private static LegacyModContainer known(String id){LegacyModContainer found=null;for(var c:LegacyModManager.loaded())if(c.id.equals(id)){if(found!=null)return null;found=c;}return found;}
    private static java.util.Set<String> menuEntryNames(LegacyModContainer c){java.util.Set<String> names=new java.util.LinkedHashSet<>(c.entryClasses);c.skipped.forEach((name,reason)->{if("disabled in ModLoader.cfg".equals(reason))names.add(name);});return names;}
    private static String storedSetting(Properties props,String name){return props.getProperty(name,props.getProperty(name.substring(name.lastIndexOf('.')+1)));}
    private static boolean isEnabled(String value){return value==null||!(value.trim().equalsIgnoreCase("off")||value.trim().equalsIgnoreCase("no")||value.trim().equalsIgnoreCase("false"));}
    public static synchronized List<MenuEntry> menuEntries(String modId)throws IOException{
        var c=known(modId);if(c==null)return List.of();Properties props=read(file(MASTER));List<MenuEntry> result=new ArrayList<>();
        for(String name:menuEntryNames(c))result.add(new MenuEntry(name,isEnabled(storedSetting(props,name))));return List.copyOf(result);
    }
    public static synchronized void menuSetEntry(String modId,String name,boolean on)throws IOException{
        var c=known(modId);if(c==null||!menuEntryNames(c).contains(name))throw new IOException("Unknown original entrypoint");
        Path target=file(MASTER);read(target);Properties delta=new Properties();delta.setProperty(name,on?"on":"off");write(target,delta,"Legacy Loader menu - restart required",true);

    }
    private static boolean sensitive(String key){String k=key.toLowerCase(java.util.Locale.ROOT);return k.contains("password")||k.contains("secret")||k.contains("token")||k.contains("apikey")||k.contains("api_key")||k.contains("username")||k.contains("path")||k.contains("directory")||k.contains("folder")||k.contains("address")||k.contains("url");}
    private static boolean idKey(String key){String k=key.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]","");return k.equals("id")||k.endsWith("id")||k.startsWith("blockid")||k.startsWith("itemid")||k.startsWith("entityid")||k.startsWith("biomeid")||k.startsWith("dimensionid")||k.startsWith("idblock")||k.startsWith("iditem")||k.startsWith("identity")||k.startsWith("idbiome")||k.startsWith("iddimension");}
    private static boolean safeNumeric(Class<?> type){return type==int.class||type==Integer.class||type==long.class||type==Long.class||type==float.class||type==Float.class||type==double.class||type==Double.class||type==short.class||type==Short.class||type==byte.class||type==Byte.class;}
    private static boolean safeBoolean(Class<?> type){return type==boolean.class||type==Boolean.class;}
    private static boolean supportedField(Field f){int flags=f.getModifiers();return Modifier.isStatic(flags)&&!Modifier.isFinal(flags)&&f.isAnnotationPresent(MLProp.class);}
    public static synchronized List<MenuOption> menuOptions(String modId)throws IOException{
        var c=known(modId);if(c==null)return List.of();List<MenuOption> result=new ArrayList<>();
        for(Object mod:c.baseMods){if(mod==null)continue;Class<?> cls=mod.getClass();Properties stored=read(file(cls.getName()));
            try{for(Field f:cls.getFields())if(supportedField(f)){
                MLProp prop=f.getAnnotation(MLProp.class);String key=prop.name().isEmpty()?f.getName():prop.name();Class<?> type=f.getType();boolean restricted=sensitive(key)||sensitive(f.getName());boolean edit=!restricted&&!idKey(key)&&!idKey(f.getName())&&(safeBoolean(type)||safeNumeric(type));
                String value="[text setting]",reason="Edit this original config manually";
                if(restricted)value="[private / custom setting]";
                else if(safeBoolean(type)||safeNumeric(type))try{String v=stored.getProperty(key);value=v!=null?v:String.valueOf(f.get(null));}catch(ReflectiveOperationException ex){value="[unavailable]";edit=false;}
                if(idKey(key)||idKey(f.getName()))reason="ID changes can break existing worlds; manual config only";
                if(edit)reason="Restart required";
                result.add(new MenuOption(cls.getName(),key,type.getSimpleName(),value,restricted?"":prop.info(),edit,reason,Math.max(prop.minD(),prop.min()),Math.min(prop.maxD(),prop.max())));
            }}catch(LinkageError|TypeNotPresentException ignored){}
        }
        result.sort(java.util.Comparator.comparing(MenuOption::entry).thenComparing(MenuOption::key));return List.copyOf(result);
    }
    public static synchronized void menuSaveOption(String modId,String entry,String key,String value)throws IOException{
        var c=known(modId);if(c==null)throw new IOException("Unknown original mod");
        MenuOption option=menuOptions(modId).stream().filter(o->o.entry.equals(entry)&&o.key.equals(key)&&o.editable).findFirst().orElseThrow(()->new IOException("This option must be edited in the original config"));
        for(Object mod:c.baseMods)if(mod.getClass().getName().equals(entry))for(Field f:mod.getClass().getFields())if(supportedField(f)){
            MLProp prop=f.getAnnotation(MLProp.class);String name=prop.name().isEmpty()?f.getName():prop.name();if(!name.equals(key))continue;
            Object typed;try{typed=convert(value,f.getType());if(typed instanceof Number n&&(!Double.isFinite(n.doubleValue())||n.doubleValue()<option.min||n.doubleValue()>option.max))throw new IllegalArgumentException("outside ["+option.min+", "+option.max+"]");}
            catch(RuntimeException ex){throw new IOException("Invalid "+option.type+" value: "+ex.getMessage(),ex);}
            Path target=file(entry);read(target);Properties delta=new Properties();delta.setProperty(key,typed.toString());write(target,delta,"Legacy Loader menu - restart required",true);return;
        }
        throw new IOException("Original field unavailable");
    }

}
