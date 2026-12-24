package com.legacybridge;

                                                                                   
                                                                               
public final class LegacyCamoArmorCompat {
    private LegacyCamoArmorCompat() {}
    private static final java.util.Map<LegacyModContainer,Boolean> SOURCE=new java.util.WeakHashMap<>();
    public static synchronized boolean original(LegacyModContainer owner){
        if(owner==null||!"arcticcamo".equals(owner.id)||owner.jar==null)return false;
        return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
            String base=c.classRoot==null?"":c.classRoot;
            var a=zip.getEntry(base+"mod_ArcticCamo.class");var b=zip.getEntry(base+"mod_Camo.class");
            if(a==null||b==null)return false;
            var sha=java.security.MessageDigest.getInstance("SHA-256");var hex=java.util.HexFormat.of();
            return "cf06ef10f1d81b8dd1938e2f6e837fbfb78fb05f5ea3c083be6aec8753161d7d".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,a))))&&
                "0f431b5ff95ab68fb7c494038b24134f3ee430064b6c15306e3ff22e70c9853b".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,b))));
        }catch(Exception e){return false;}});
    }
    public static boolean prefix(String s){return "camo".equals(s)||"arcticcamo".equals(s);}
    public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return item!=null&&original(owner)&&prefix(LegacyArmorBridge.prefixForIndexPublic(item.getRenderIndex()));}
    public static boolean sourceLayer(String file){return file.matches("(camo|arcticcamo)_[12]\\.png");}
}
