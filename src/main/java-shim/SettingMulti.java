                                                                                           
public class SettingMulti extends Setting<Integer> {
    public String[] labels;

    public SettingMulti(String name, int initial, String... values) {
        labels = values == null ? new String[0] : values.clone();
        Integer valid = normalize(initial);
        initialize(name, valid == null ? 0 : valid);
    }

    public SettingMulti(String name, String... values) { this(name, 0, values); }

    public String getLabel() { return getLabel(ModSettings.currentContext); }
    public String getLabel(String key) { return toString(key); }
    public void set(String label) { set(label, ModSettings.currentContext); }
    public void set(String label, String key) {
        if (label == null) return;
        try { super.set(parse(label), key); } catch (NumberFormatException ignored) {}
    }
    public void next() { next(ModSettings.currentContext); }
    public void next(String key) {
        if (labels.length > 0) super.set((get(key) + 1) % labels.length, key);
    }

    @Override public void set(Integer value, String key) { super.set(value, key); }

    @Override public Integer get(String key) { return super.get(key); }

    @Override protected Integer normalize(Integer value) {
        return value != null && value >= 0 && value < labels.length ? value : null;
    }

    @Override protected Integer parse(String value) {
        for (int i = 0; i < labels.length; i++) if (value.equals(labels[i])) return i;
        return Integer.valueOf(value.trim());
    }

    @Override public String toString(String key) {
        int i = get(key);
        return i >= 0 && i < labels.length && labels[i] != null ? labels[i] : String.valueOf(i);
    }
}
