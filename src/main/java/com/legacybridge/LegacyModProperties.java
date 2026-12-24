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
}
