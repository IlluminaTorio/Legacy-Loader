package com.legacybridge;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class LegacyWolfFiles {
    private static final String PREFIX = "ADD TO .MINECRAFT FOLDER/";
    private static final String[] PATHS = {
        "Wolf_List.txt", "WolvesExtended_Config.txt", "brownwolf.txt", "foxwolf.txt",
        "graywolf.txt", "vanillawolf.txt", "Clothing/Clothes_List.txt",
        "Clothing/Backpacks/backpack.txt", "Clothing/Bodygear/argylebody.txt",
        "Clothing/Collars/coloredcollar.txt", "Clothing/Collars/spiked_collar.txt", "Clothing/Collars/spiked_Collar.txt",
        "Clothing/Headgear/browncap.txt", "Clothing/Headgear/sunglasses.txt"
    };

    private LegacyWolfFiles() {}

    static void install(LegacyModScanner.ScanResult source) throws IOException {
        if (!"wolfvariations".equals(source.modId)
                || !"ADD TO MINECRAFT.JAR/".equals(source.classRoot)) return;
        try (ZipFile zip = new ZipFile(source.jar)) {
            String dir = "WolfVariations/";
            if (zip.getEntry(PREFIX + dir + "WolvesExtended_Config.txt") == null) return;
            Path root = FabricPaths.gameDir().resolve("WolfVariations");
            int copied = 0;
            for (String path : PATHS) {
                ZipEntry entry = zip.getEntry(PREFIX + dir + path);
                                                                                  
                                                                                  
                                                                                    
                                                                                  
                if (entry == null && path.equals("Clothing/Collars/spiked_Collar.txt")) {
                    ZipEntry list=zip.getEntry(PREFIX+dir+"Clothing/Clothes_List.txt");
                    if(list!=null)try(InputStream in=zip.getInputStream(list)){
                        byte[] bytes=in.readNBytes(65536);
                        if(new String(bytes,java.nio.charset.StandardCharsets.ISO_8859_1).contains("spiked_Collar"))
                            entry=zip.getEntry(PREFIX+dir+"Clothing/Collars/spiked_collar.txt");
                    }
                }
                if (entry == null || entry.isDirectory()) continue;
                Path dest = root.resolve(path);
                if (Files.exists(dest, LinkOption.NOFOLLOW_LINKS)) continue;
                byte[] bytes;
                try (InputStream input = zip.getInputStream(entry)) {
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    for (int n; (n = input.read(buffer)) != -1;) {
                        if (out.size() + n > 65536) throw new IOException("Oversized Wolves Extended default: " + path);
                        out.write(buffer, 0, n);
                    }
                    bytes = out.toByteArray();
                }
                requireDirectory(root);
                Path parent = root;
                for (Path dirName : root.relativize(dest.getParent())) {
                    if (dirName.toString().isEmpty()) continue;
                    parent = parent.resolve(dirName);
                    requireDirectory(parent);
                }
                try {
                    Files.write(dest, bytes, java.nio.file.StandardOpenOption.CREATE_NEW,
                            java.nio.file.StandardOpenOption.WRITE);
                    copied++;
                } catch (FileAlreadyExistsException ignored) {
                }
            }
            if (copied != 0) Logger.info("[wolfvariations] installed " + copied + " missing stock configuration files");
        }
    }

    private static void requireDirectory(Path path) throws IOException {
        try {
            Files.createDirectory(path);
        } catch (FileAlreadyExistsException ignored) {
            if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Wolves Extended configuration path is not a directory: " + path.getFileName());
            }
        }
    }
}
