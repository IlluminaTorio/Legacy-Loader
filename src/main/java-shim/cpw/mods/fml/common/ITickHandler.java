package cpw.mods.fml.common;

public interface ITickHandler {
    void tickStart(java.util.EnumSet<TickType> type,Object... data);
    void tickEnd(java.util.EnumSet<TickType> type,Object... data);
    java.util.EnumSet<TickType> ticks();
    String getLabel();
}
