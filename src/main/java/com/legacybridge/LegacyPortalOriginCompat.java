package com.legacybridge;


public final class LegacyPortalOriginCompat {
    private LegacyPortalOriginCompat() {}
    public static boolean sourceClass(byte[] bytes,String sha256) {
        try {
            return sha256.equals(java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(bytes)));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            return false;
        }
    }
}
