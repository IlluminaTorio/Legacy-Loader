package com.legacybridge.mixin;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=TextureRegistry.class,remap=false)
public abstract class LegacyTextureArchiveScanMixin {
    @Redirect(method="getFilesAndSubFiles(Ljava/lang/String;Z)[Ljava/lang/String;",at=@At(value="INVOKE",target="Ljava/nio/file/FileSystems;newFileSystem(Ljava/net/URI;Ljava/util/Map;)Ljava/nio/file/FileSystem;"),require=1)
    private static FileSystem lb$privateArchiveScan(URI uri,Map<String,?> environment)throws IOException {
        try{return FileSystems.newFileSystem(uri,environment);}
        catch(FileSystemAlreadyExistsException occupied){
            if(!"jar".equals(uri.getScheme()))throw occupied;
            String location=uri.getRawSchemeSpecificPart();int separator=location.indexOf("!/");
            if(separator>=0)location=location.substring(0,separator);
            Path archive;
            try{
                URI nested=URI.create(location);
                if(!"file".equals(nested.getScheme()))throw occupied;
                archive=Path.of(nested);
            }catch(IllegalArgumentException invalid){throw occupied;}
            if(!archive.isAbsolute()||!Files.isRegularFile(archive))throw occupied;



            return FileSystems.newFileSystem(archive,environment);
        }
    }
}
