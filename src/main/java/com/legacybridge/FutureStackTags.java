package com.legacybridge;
import com.mojang.nbt.tags.CompoundTag;

public final class FutureStackTags {
    private FutureStackTags(){}
    public interface Access {
        void ll$attachSourceTag(CompoundTag tag);
        boolean ll$sourceTagPresent();
    }
}
