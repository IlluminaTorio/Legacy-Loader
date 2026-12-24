                                                                           
public class SettingInt extends Setting<Integer> {
    public int min, max, step;

    public SettingInt(String name) { this(name, 0); }
    public SettingInt(String name, int value) { this(name, value, 0, 1, 100); }
    public SettingInt(String name, int value, int lo, int hi) { this(name, value, lo, 1, hi); }
    public SettingInt(String name, int value, int lo, int increment, int hi) {
        min = Math.min(lo, hi);
        max = Math.max(lo, hi);
        step = Math.max(increment, 0);
                                                                               
        initialize(name, value);
    }

    @Override public void set(Integer value, String key) { super.set(value, key); }

    @Override public Integer get(String key) { return super.get(key); }

    @Override protected Integer normalize(Integer value) {
        if (value == null) return null;
        long adjusted = step <= 1 ? value : Math.round((double) value / step) * (long) step;
        return (int) Math.max(min, Math.min(max, adjusted));
    }

    @Override protected Integer parse(String value) { return Integer.valueOf(value.trim()); }
}
