package net.minecraft.src;
import com.mojang.nbt.tags.CompoundTag;
                                                                                       
public abstract class MapDataBase {
    public final String mapName;
    private boolean dirty;
    public MapDataBase(String name){this.mapName=name;}
    public abstract void readFromNBT(CompoundTag tag);
    public abstract void writeToNBT(CompoundTag tag);
    public void markDirty(){setDirty(true);}
    public void setDirty(boolean dirty){this.dirty=dirty;}
    public boolean isDirty(){return dirty;}
}
