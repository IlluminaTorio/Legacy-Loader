import de.matthiasmann.twl.Widget;
import java.util.HashMap;

                                                                                      
public class Setting<T> extends Widget {
    public HashMap<String,T> values = new HashMap<String,T>();
    public T defvalue;
    public String backendname;
    public String displayName, trueLabel, falseLabel;
    public ModSettings parent;

    public Setting() {}

    protected final void initialize(String name, T value) {
        backendname = name;
        defvalue = value;
        values.put("", value);
    }

    protected static String context(String key) { return key == null ? "" : key; }

    public T get() { return get(ModSettings.currentContext); }

    public T get(String rawContext) {
        T value = values.get(context(rawContext));
        if (value == null) value = values.get("");
        return value == null ? defvalue : value;
    }

    public void set(T value) { set(value, ModSettings.currentContext); }

    public void set(T value, String rawContext) {
        String key = context(rawContext);
        T checked = normalize(value);
        if (checked == null) return;
        values.put(key, checked);
        if (parent != null) parent.save(key);
    }

    public void reset() { reset(ModSettings.currentContext); }
    public void reset(String key) { set(defvalue, key); }

    public void copyContext(String from, String to) {
        T value = get(from);
        if (value != null) values.put(context(to), value);
    }

    public String toString(String key) {
        T value = get(key);
        return value == null ? "" : String.valueOf(value);
    }

    public void fromString(String value, String key) {
        T parsed = normalize(parse(value));
        if (parsed != null) values.put(context(key), parsed);
    }

    protected T normalize(T value) { return value; }
    protected T parse(String value) { return null; }
}
