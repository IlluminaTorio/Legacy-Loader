package forge;
import net.minecraft.src.GuiIngame;
                                                                          
public interface IGuiIngame {
    void renderGameOverlayPre(GuiIngame gui,float partial,boolean flag,int mouseX,int mouseY,int width,int height);
    void renderGameOverlayPost(GuiIngame gui,float partial,boolean flag,int mouseX,int mouseY,int width,int height);
}
