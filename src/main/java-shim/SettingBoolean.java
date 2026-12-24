                                                                         
public class SettingBoolean extends Setting<Boolean> {
    public SettingBoolean(String name) { this(name, false); }
    public SettingBoolean(String name, Boolean value) { initialize(name, Boolean.TRUE.equals(value)); }

    @Override public void set(Boolean value, String key) { super.set(value, key); }

    @Override public Boolean get(String key) { return super.get(key); }

    @Override protected Boolean parse(String value) {
        if ("true".equalsIgnoreCase(value)) return Boolean.TRUE;
        if ("false".equalsIgnoreCase(value)) return Boolean.FALSE;
        return null;
    }
}
