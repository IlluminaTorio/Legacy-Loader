package com.legacybridge.mixin;
import com.legacybridge.FutureStackTags;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.*;
@Mixin(ItemStack.class)
public abstract class FutureStackTagMixin implements FutureStackTags.Access {
    @Shadow private CompoundTag tag;
    @Shadow public abstract void setData(CompoundTag data);


    @Unique private CompoundTag ll$explicitSourceTag;
    @Override public void ll$attachSourceTag(CompoundTag source){
        if(source==null){ll$explicitSourceTag=null;setData(null);return;}
        tag=source;ll$explicitSourceTag=source;
    }
    @Override public boolean ll$sourceTagPresent(){return ll$explicitSourceTag!=null&&ll$explicitSourceTag==tag;}
}
