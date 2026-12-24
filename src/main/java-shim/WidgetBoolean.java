import de.matthiasmann.twl.Widget;

                                                                          
public class WidgetBoolean extends Widget {

    public WidgetBoolean(SettingBoolean setting, String label) { this(setting, label, "On", "Off"); }

    public WidgetBoolean(SettingBoolean setting, String label, String trueLabel, String falseLabel) {
        setting.displayName = label; setting.trueLabel = trueLabel; setting.falseLabel = falseLabel;
    }
}
