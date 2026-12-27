package com.legacybridge;

import java.util.*;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;




public final class LegacyIc2ContentCompat {
    private static final String SHA="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
    private static final Map<String,ArmorMaterial> MATERIALS=new HashMap<>();
    private static final String[] PAINTER_FIELDS={"Black","Red","Green","Brown","Blue","Purple","Cyan","LightGrey","DarkGrey","Pink","Lime","Yellow","Cloud","Magenta","Orange","White"};
    private static final String[] COLORS={"Black","Red","Green","Brown","Blue","Purple","Cyan","Light Gray","Gray","Pink","Lime","Yellow","Light Blue","Magenta","Orange","White"};
    private LegacyIc2ContentCompat(){}
    public static synchronized boolean original(LegacyModContainer c){
        if(c==null||!"ic2".equals(c.id)||c.jar==null)return false;
        return SOURCE.computeIfAbsent(c,v->{try{return v.jar.length()==371783L&&SHA.equals(LegacyArchiveCache.fingerprint(v.jar.toPath()));}catch(java.io.IOException e){return false;}});
    }



    public static void prepareNames(){
        for(var c:LegacyModManager.loaded())if(c.active()&&original(c)&&c.entryClasses.contains("mod_IC2"))try{
            Class<?> mod=Class.forName("mod_IC2",false,c.classLoader);
            for(int i=0;i<PAINTER_FIELDS.length;i++){
                Object s=mod.getField("itemToolPainter"+PAINTER_FIELDS[i]).get(null);
                if(s==null||!s.getClass().getName().equals("ic2.ItemToolPainter")||s.getClass().getField("color").getInt(s)!=i)continue;
                name(s,COLORS[i]+" Painter");
            }
            Object battery=mod.getField("itemBatREDischarged").get(null);
            if(battery!=null&&battery.getClass().getName().equals("ic2.ItemBatteryDischarged"))name(battery,"RE-Battery");
        }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[ic2] original painter labels unavailable: "+failure);}
    }
    private static void name(Object item,String label){
        var r=LegacyContentRegistry.itemOf(item);
        if(r==null||!r.registered||!"ic2".equals(r.modId))return;
        r.display=label;
        LegacyContentRegistry.updateTranslations(r.modId,"item",r.slug,label);
    }
    private static String role(net.minecraft.src.ItemArmor item,LegacyModContainer c){
        if(item==null||!original(c)||LegacyArmorBridge.patchedStatsFor("ic2",item)!=null)return null;
        var q=LegacyBuiltinArmor.profile("ic2",item);
        if(q==null)return null;
        String n=q.originalName();
        if(n.startsWith("itemArmorBronze"))return "bronze";
        if(n.startsWith("itemArmorNano"))return "nano";
        if(n.startsWith("itemArmorQuantum"))return "quantum";
        return switch(n){
            case "itemArmorAlloyChestplate"->"alloy";
            case "itemArmorRubBoots"->"rubber";
            case "itemArmorJetpack","itemArmorJetpackElectric"->"jetpack";
            case "itemArmorBatpack"->"batpack";
            default->null;
        };
    }
    public static boolean nativeWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){return role(item,c)!=null;}
    public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer c){
        String r=role(item,c);if(r==null)return null;




        synchronized(MATERIALS){
            return MATERIALS.computeIfAbsent(r,n->{
                var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","ic2_"+n),160);
                int[] raw=switch(n){
                    case "bronze"->new int[]{45,45,45,45};
                    case "nano"->new int[]{70,70,70,70};
                    case "quantum"->new int[]{85,85,100,100};
                    case "alloy"->new int[]{55,150,55,55};
                    case "rubber"->new int[]{5,5,5,60};
                    default->new int[]{0,0,0,0};
                };
                m.withProtectionPercentage(DamageType.COMBAT,raw[0]);m.withProtectionPercentage(DamageType.BLAST,raw[1]);
                m.withProtectionPercentage(DamageType.FIRE,raw[2]);m.withProtectionPercentage(DamageType.FALL,raw[3]);
                return ArmorMaterial.register(m);
            });
        }
    }
    public static String layerAlias(String file){return file.matches("(bronze|nano|quantum|alloy|rubber|jetpack|batpack)_[12]\\.png")?"ic2_"+file:null;}
}
