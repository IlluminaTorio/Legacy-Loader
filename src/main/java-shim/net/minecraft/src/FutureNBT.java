package net.minecraft.src;

import java.io.*;
import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.CompoundTag;

public final class FutureNBT {
    private FutureNBT(){}
    public static byte[] compress(CompoundTag tag) throws IOException {
        var bytes=new ByteArrayOutputStream();
        NbtIo.writeCompressed(tag,bytes);
        return bytes.toByteArray();
    }
    public static CompoundTag decompress(byte[] bytes) throws IOException {
        try(var stream=new ByteArrayInputStream(bytes)){return NbtIo.readCompressed(stream);}
    }
}
