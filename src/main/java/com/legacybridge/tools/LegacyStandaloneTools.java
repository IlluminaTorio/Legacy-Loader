package com.legacybridge.tools;


public final class LegacyStandaloneTools {
    private LegacyStandaloneTools() {}
    public static void main(String[] args) {
        if (args.length >= 1 && args[0].equals("--repair-rin") && args.length <= 2) {
            RepairRin.main(java.util.Arrays.copyOfRange(args,1,args.length));
            return;
        }
        System.out.println("Legacy Loader offline tools (no files changed).\nUsage: java -jar Legacy-Loader.jar --repair-rin [minecraft-directory]\nNormal gameplay: install LL as a Fabric mod for BTA 8.0.1.");
        if(args.length!=0)System.exit(1);
    }
}
