                                                                
public class SettingFloat extends Setting<Float> {
    public float min, max, step;

    public SettingFloat(String name) { this(name, 0f); }
    public SettingFloat(String name, float value) { this(name, value, 0f, 0.1f, 1f); }
    public SettingFloat(String name, float value, float lo, float hi) { this(name, value, lo, 0.1f, hi); }
    public SettingFloat(String name, float value, float lo, float increment, float hi) {
        min = Math.min(lo, hi);
        max = Math.max(lo, hi);
        step = increment;
        initialize(name, value);
    }

    @Override public void set(Float value, String key) { super.set(value, key); }

    @Override public Float get(String key) { return super.get(key); }

    @Override protected Float normalize(Float value) {
        if (value == null || !Float.isFinite(value)) return null;
        double adjusted = value;
        if (Float.isFinite(step) && step > 0) {
            double ratio = adjusted / step;
            if (Math.abs(ratio) < Long.MAX_VALUE) adjusted = Math.round(ratio) * (double) step;
        }
        return (float) Math.max(min, Math.min(max, adjusted));
    }

    @Override protected Float parse(String value) { return Float.valueOf(value.trim()); }
}
