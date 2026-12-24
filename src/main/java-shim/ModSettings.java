import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

                                                                                               
public class ModSettings {
    public ArrayList<Setting> Settings = new ArrayList<Setting>();
    public static ArrayList<ModSettings> all = new ArrayList<ModSettings>();
    public static HashMap<String,String> contextDatadirs = new HashMap<String,String>();
    public static String currentContext = "";
    public String backendname;
    public boolean have_loaded;
    private final Set<String> loadedContexts = new HashSet<String>();

    static { contextDatadirs.put("", "mods"); }

    public ModSettings(String name) {
        backendname = name;
        synchronized (all) { all.add(this); }
    }

                                                                           
    public SettingBoolean addSetting(ModSettingScreen screen, String nicename, String backendname, boolean value) {
        SettingBoolean s = new SettingBoolean(backendname, value);
        var w = new WidgetBoolean(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingBoolean addSetting(ModSettingScreen screen, String nicename, String backendname, boolean value, String trueLabel, String falseLabel) {
        SettingBoolean s = new SettingBoolean(backendname, value);
        var w = new WidgetBoolean(s, nicename, trueLabel, falseLabel);
        screen.append(w); append(s); return s;
    }
    public SettingFloat addSetting(ModSettingScreen screen, String nicename, String backendname, float value) {
        SettingFloat s = new SettingFloat(backendname, value);
        var w = new WidgetFloat(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingFloat addSetting(ModSettingScreen screen, String nicename, String backendname, float value, float min, float step, float max) {
        SettingFloat s = new SettingFloat(backendname, value,min,step,max);
        var w = new WidgetFloat(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingInt addSetting(ModSettingScreen screen, String nicename, String backendname, int value, int min, int max) {
        SettingInt s = new SettingInt(backendname, value,min,max);
        var w = new WidgetInt(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingInt addSetting(ModSettingScreen screen, String nicename, String backendname, int value, int min, int step, int max) {
        SettingInt s = new SettingInt(backendname, value,min,step,max);
        var w = new WidgetInt(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingMulti addSetting(ModSettingScreen screen, String nicename, String backendname, int value, String... labels) {
        SettingMulti s = new SettingMulti(backendname, value,labels);
        var w = new WidgetMulti(s, nicename);
        screen.append(w); append(s); return s;
    }
    public SettingBoolean addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, boolean value) {
        SettingBoolean s = new SettingBoolean(backendname, value);
        var w = new WidgetBoolean(s, nicename);
        screen.add(w); append(s); return s;
    }
    public SettingBoolean addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, boolean value, String trueLabel, String falseLabel) {
        SettingBoolean s = new SettingBoolean(backendname, value);
        var w = new WidgetBoolean(s, nicename, trueLabel, falseLabel);
        screen.add(w); append(s); return s;
    }
    public SettingFloat addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, float value) {
        SettingFloat s = new SettingFloat(backendname, value);
        var w = new WidgetFloat(s, nicename);
        screen.add(w); append(s); return s;
    }
    public SettingFloat addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, float value, float min, float step, float max) {
        SettingFloat s = new SettingFloat(backendname, value,min,step,max);
        var w = new WidgetFloat(s, nicename);
        screen.add(w); append(s); return s;
    }
    public SettingInt addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, int value, int min, int max) {
        SettingInt s = new SettingInt(backendname, value,min,max);
        var w = new WidgetInt(s, nicename);
        screen.add(w); append(s); return s;
    }
    public SettingInt addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, int value, int min, int step, int max) {
        SettingInt s = new SettingInt(backendname, value,min,step,max);
        var w = new WidgetInt(s, nicename);
        screen.add(w); append(s); return s;
    }
    public SettingMulti addSetting(de.matthiasmann.twl.Widget screen, String nicename, String backendname, int value, String... labels) {
        SettingMulti s = new SettingMulti(backendname, value,labels);
        var w = new WidgetMulti(s, nicename);
        screen.add(w); append(s); return s;
    }

    public synchronized void append(Setting setting) {
        if (setting == null || Settings.contains(setting)) return;
        setting.parent = this;
        Settings.add(setting);
    }

    public synchronized void remove(Setting setting) {
        if (Settings.remove(setting) && setting.parent == this) setting.parent = null;
    }

    public synchronized int size() { return Settings.size(); }

    public void load() { load(""); }

    public synchronized void load(String rawContext) {
        String key = Setting.context(rawContext);
        try {
            Path path = configuration(key);
            if (path == null) return;
            Properties props = read(path);
            for (Setting setting : Settings) {
                if (setting.backendname == null) continue;
                String value = props.getProperty(setting.backendname);
                if (value == null) continue;
                try { setting.fromString(value, key); }
                catch (RuntimeException badValue) {
                    Logger.warn("GuiAPI ignoring invalid value for " + backendname + "/" + setting.backendname);
                }
            }
            loadedContexts.add(key);
            have_loaded = true;
        } catch (IOException | RuntimeException e) {
            Logger.warn("GuiAPI settings not loaded for " + backendname + ": " + e.getMessage());
        }
    }

    public void save() { save(currentContext); }

    public synchronized void save(String rawContext) {
        String key = Setting.context(rawContext);
        if (!loadedContexts.contains(key)) return;
        Path tmp = null;
        try {
            Path path = configuration(key);
            if (path == null) return;
                                                                                            
            Properties props = read(path);
            for (Setting setting : Settings) {
                if (setting.backendname != null) props.setProperty(setting.backendname, setting.toString(key));
            }
            Files.createDirectories(path.getParent());
            tmp = Files.createTempFile(path.getParent(), "legacybridge-guiapi-", ".tmp");
            try (OutputStream out = Files.newOutputStream(tmp)) { props.store(out, "GuiAPI settings"); }
            try { Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException | RuntimeException e) {
            Logger.warn("GuiAPI settings not saved for " + backendname + ": " + e.getMessage());
        } finally {
            if (tmp != null) {
                try { Files.deleteIfExists(tmp); } catch (IOException e) {
                    Logger.warn("GuiAPI couldn't remove temporary settings file");
                }
            }
        }
    }

    public synchronized void resetAll() { resetAll(currentContext); }
    public synchronized void resetAll(String key) {
        for (Setting setting : Settings) setting.reset(key);
    }

    public synchronized void copyContextAll(String from, String to) {
        for (Setting setting : Settings) setting.copyContext(from, to);
    }

    public static void setContext(String name, String location) {
        currentContext = Setting.context(name);
        if (location != null) contextDatadirs.put(currentContext, location);
        loadAll(currentContext);
    }

    public static void loadAll(String name) {
        ArrayList<ModSettings> snapshot;
        synchronized (all) { snapshot = new ArrayList<ModSettings>(all); }
        for (ModSettings mod : snapshot) mod.load(name);
    }

    private Path configuration(String key) throws IOException {
        String directory = contextDatadirs.get(key);
        if (directory == null || backendname == null || backendname.trim().isEmpty()) return null;
                                                                                      
                                                                                                       
        Path root = FabricPaths.gameDir().toRealPath();
        Path location = Paths.get(directory);
        Path component = Paths.get(backendname);
        if (location.isAbsolute() || component.isAbsolute() || component.getNameCount() != 1
                || backendname.equals(".") || backendname.equals("..") || backendname.indexOf('\\') >= 0)
            throw new IOException("invalid settings path");
        Path result = root.resolve(location).resolve(component).resolve("guiconfig.properties").normalize();
        if (!result.startsWith(root)) throw new IOException("settings path leaves the game directory");
        Path cursor = root;
        for (Path part : root.relativize(result)) {
            cursor = cursor.resolve(part);
            if (Files.isSymbolicLink(cursor)) throw new IOException("symlinked settings path not followed");
        }
        return result;
    }

    private static Properties read(Path path) throws IOException {
        Properties data = new Properties();
        if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            try (InputStream in = Files.newInputStream(path)) { data.load(in); }
        }
        return data;
    }
}
