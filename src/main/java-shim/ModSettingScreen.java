import de.matthiasmann.twl.Widget;
import java.util.ArrayList;

                                                                                                 
public class ModSettingScreen {
    public final String title;
    public final ArrayList<Widget> widgets = new ArrayList<>();
    public ModSettingScreen(String title) { this.title = title; }
    public void append(Widget widget) { if (widget != null) widgets.add(widget); }
}
