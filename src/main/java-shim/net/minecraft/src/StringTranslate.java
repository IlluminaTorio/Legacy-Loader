package net.minecraft.src;

import java.util.Properties;

                                                                         
                                                           
public class StringTranslate {
    private static StringTranslate instance = new StringTranslate();
    private Properties translateTable = new Properties();

    public static StringTranslate getInstance() { return instance; }

    void put(String key, String value) {
        if (key != null && value != null) translateTable.setProperty(key, value);
    }

    public String translateKey(String key) {
        if (key == null) return "";
        String local=translateTable.getProperty(key);
        if(local!=null)return local;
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
        return key == null ? "" : translateTable.getProperty(key + ".name", "");
    }
}
