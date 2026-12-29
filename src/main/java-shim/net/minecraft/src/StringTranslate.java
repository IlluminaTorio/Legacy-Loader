package net.minecraft.src;

import java.util.Properties;



public class StringTranslate implements StationTranslationAccessor {
    private static StringTranslate instance = new StringTranslate();
    private Properties translateTable = new Properties();

    public static StringTranslate getInstance() { return instance; }
    @Override public Properties getTranslations(){return translateTable;}

    void put(String key, String value) {
        if (key != null && value != null) translateTable.setProperty(key, value);
    }

    public String translateKey(String key) {
        if (key == null) return "";
        String local=translateTable.getProperty(key);
        String localized=com.legacybridge.LegacyContentRegistry.localizedExternalKey(key,local);
        if(localized!=null)return localized;
        try{
            var lang=net.minecraft.core.lang.I18n.getInstance();
            String translated=lang.translateKey(key);
            if(translated!=null&&!key.equals(translated))return translated;
            String nativeKey=switch(key){
                case "gui.cancel"->"gui.create_world.button.cancel";
                case "gui.done"->"gui.options.button.done";
                case "gui.yes"->"gui.options.difficultylock.button.yes";
                case "gui.no"->"gui.options.difficultylock.button.no";
                case "gui.back"->"gui.controller_setup.button.back";
                case "gui.save"->"gui.add_server.button.save";
                default->null;
            };
            if(nativeKey!=null){translated=lang.translateKey(nativeKey);if(translated!=null&&!nativeKey.equals(translated))return translated;}
        }catch(Throwable ignored){}
        return key;
    }

    public String translateKeyFormat(String key, Object... values) {
        String format = translateKey(key);
        try { return String.format(format, values); }
        catch (java.util.IllegalFormatException badFormat) { return format; }
    }

    public String translateNamedKey(String key) {
        if (key == null) return "";
        String full = key + ".name";
        return com.legacybridge.LegacyContentRegistry.localizedExternalKey(full, translateTable.getProperty(full, ""));
    }

    public String getCurrentLanguage(){
        try{
            var language=net.minecraft.core.lang.I18n.getInstance().getCurrentLanguage();
            if(language!=null){String id=language.getId().replace('-','_');String[] p=id.split("_",2);
                return p.length==2?p[0].toLowerCase(java.util.Locale.ROOT)+"_"+p[1].toUpperCase(java.util.Locale.ROOT):id;}
        }catch(RuntimeException|LinkageError|AssertionError ignored){}
        return "en_US";
    }
}
