package com.legacybridge;

                                                                                
public final class LegacyDyedArmorCompat {
    private LegacyDyedArmorCompat() {}
    private static final java.util.Map<LegacyModContainer,Boolean> SOURCE=new java.util.WeakHashMap<>();
    private static final String[] PREFIX={"red","dkgreenarmor","blackarmor","dkbluearmor","purple","orange","ltblue","ltgreen","pink"};
    public static synchronized boolean original(LegacyModContainer owner){
        if(owner==null||!"blackarmor".equals(owner.id)||owner.jar==null)return false;
        return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
            String base=c.classRoot==null?"":c.classRoot;
            String[] classes={"ds","mod_Blackarmor","mod_Dkbluearmor","mod_Dkgreenarmor","mod_Ltbluearmor","mod_Ltgreenarmor","mod_Orangearmor","mod_Pinkarmor","mod_Purplearmor","mod_Redarmor"};
            String[] expected={"ef44916b242759a7c872ed6b212fc343d8dcde6971ccb76fb2646dc590b413d2","f2bb11967ce150a59a89aaa8801dc103a29eb13d3b340feb1eea819d2914e7c5","617ade4f553d0f450a02270244d3c4b9d0a8f6535341b7730db954a188bcda84","a3883b0bd3c5c95b37f8da806fe62962024ff9465852658dc382530c51a57938","19f19a53e133ded8665897a6fe0754cfedbed4ba433c12e30c9123e4775c94f4","438c5ba5d6bc641c3c2b351a62952906694c37f97a92a662eb09a1dac1f48968","add1ad1b9d5472d9914ea755e07090919db8a300a78d5023746bb945011c245a","3bea867117d20b008f8a1c1885c3d935f90d7b978264a358042a225dd5408870","dd16f5e7d0faf625e4058e76848935d7211ebecaec8a5521b7eadf7ac04a9487","d40ec2fee02121a6e5b7ad0a329255d38c44c3ded40fc36f0672322918f89249"};
            var sha=java.security.MessageDigest.getInstance("SHA-256");var hex=java.util.HexFormat.of();
            for(int i=0;i<classes.length;i++){
                var entry=zip.getEntry(base+classes[i]+".class");
                if(entry==null||!expected[i].equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,entry)))))return false;
            }
            return true;
        }catch(Exception e){return false;}});
    }
    public static String prefix(int renderIndex){return renderIndex>=5&&renderIndex<=13?PREFIX[renderIndex-5]:null;}
    public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return item!=null&&prefix(item.getRenderIndex())!=null&&original(owner);}
    public static boolean sourceLayer(String file){for(String p:PREFIX)if(file.equals(p+"_1.png")||file.equals(p+"_2.png"))return true;return false;}
}
