package com.legacybridge;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;





final class LegacyUnsafeBaseEditGuard {
    private LegacyUnsafeBaseEditGuard() {}
    private static final String OLD_SMART_MOVING_MOD = "1763a7b1bdb047e9453d95f842e9778705498c081677124662b46c8db900fadb";
    private static final String OLD_SMART_MOVING_ENTRY = "4b693780396ef14d7a938e288d9c3e150dec65d2de60abc7ff4c29eae2272ce9";
    record Unsupported(String version,String reason) {}
    static Unsupported unsupported(LegacyModScanner.ScanResult scan) {
        if(!scan.modClassNames.contains("mod_SmartMoving"))return null;


        String root=scan.classRoot==null?"":scan.classRoot;
        try (ZipFile zip=new ZipFile(scan.jar)) {
            if (matches(zip,root+"net/minecraft/move/SmartMovingMod.class",OLD_SMART_MOVING_MOD)
                    && matches(zip,root+"mod_SmartMoving.class",OLD_SMART_MOVING_ENTRY)) {
                return new Unsupported("2.8","Smart Moving 2.8 uses an unsupported direct player replacement before PlayerAPI; its original Replace method removes the live BTA player from the world before accessing obsolete sendQueue. This archive was not activated. Use a verified PlayerAPI version (3.4 or 3.5) on BTA 8.0.1.");
            }
        } catch (IOException|NoSuchAlgorithmException ignored) {

        }
        return null;
    }
    private static boolean matches(ZipFile zip,String path,String expected)throws IOException,NoSuchAlgorithmException {
        ZipEntry entry=zip.getEntry(path);
        if(entry==null||entry.isDirectory()||entry.getSize()>65536)return false;
        try(InputStream in=zip.getInputStream(entry)){
            byte[] data=in.readNBytes(65537);
            if(data.length>65536)return false;
            return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));
        }
    }
}
