package com.legacybridge;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.helper.DamageType;

                                                                                                           
public final class LegacyWoolArmorCompat {
    private LegacyWoolArmorCompat() {}
    private static final java.util.Map<LegacyModContainer,Boolean> SOURCE=new java.util.WeakHashMap<>();
    private static final String[] PREFIX={"wool","orangewool","magentawool","lightbluewool","yellowwool","limewool","pinkwool","graywool","lightgraywool","cyanwool","purplewool","bluewool","brownwool","greenwool","redwool","blackwool"};
    public static synchronized boolean original(LegacyModContainer owner){
        if(owner==null||!"woolarmor".equals(owner.id)||owner.jar==null)return false;
        return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
            var entry=zip.getEntry((c.classRoot==null?"":c.classRoot)+"mod_Woolarmor.class");
            return entry!=null&&"5945974c7aea39d6b47db0d430a92c248ec7a8e8a12a96e33858fe2b03c33252".equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,entry))));
        }catch(Exception e){return false;}});
    }
    public static String prefix(int renderIndex){return renderIndex>=5&&renderIndex<=20?PREFIX[renderIndex-5]:null;}
    public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return item!=null&&original(owner)&&prefix(item.getRenderIndex())!=null;}
    public static boolean sourceLayer(String file){for(String p:PREFIX)if(file.equals(p+"_1.png")||file.equals(p+"_2.png"))return true;return false;}
    public static void balance(ArmorMaterial material){
        material.withProtectionPercentage(DamageType.COMBAT,10);
        material.withProtectionPercentage(DamageType.BLAST,10);
        material.withProtectionPercentage(DamageType.FIRE,5);
        material.withProtectionPercentage(DamageType.FALL,90);
    }
}
