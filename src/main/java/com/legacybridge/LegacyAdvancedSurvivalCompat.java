package com.legacybridge;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.item.tool.ItemTool;
import net.minecraft.core.item.tool.ItemToolSword;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                                         
                                                                             
                                                                                
public final class LegacyAdvancedSurvivalCompat {
    private static volatile boolean active;
    private static final String ORIGINAL="b6429543473c68af26d9d9370965d56d057661d7000c97cc64b0eadc52dc213b";
    public static boolean active(){return active;}
    private LegacyAdvancedSurvivalCompat(){}
    private static boolean exact(File f){
        try{return f!=null&&f.isFile()&&f.length()<1024*1024&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f.toPath()))).equals(ORIGINAL);}
        catch(Exception e){return false;}
    }
    public static void initialize(){
        if(active)return;
        var owner=BridgeRuntime.ownerOfClass("mod_SurvivalFood");
        if(owner==null||!owner.active()||!(exact(owner.jar)||exact(owner.parentJar)))return;
        try{
            int[][] ids={{268,269,270,271,290},{272,273,274,275,291},{267,256,257,258,292},{276,277,278,279,293},{283,284,285,286,294}};
            int[] durability={59,131,250,1561,32};
            var mat=ItemTool.class.getDeclaredField("material");mat.setAccessible(true);
            var damage=ItemTool.class.getDeclaredField("damageVsEntity");damage.setAccessible(true);
            var swordMat=ItemToolSword.class.getDeclaredField("material");swordMat.setAccessible(true);
            var swordDamage=ItemToolSword.class.getDeclaredField("weaponDamage");swordDamage.setAccessible(true);
            var maxDamage=Item.class.getDeclaredMethod("setMaxDamage",int.class);maxDamage.setAccessible(true);
                                                                     
            Item[][] items=new Item[5][5];
            for(int i=0;i<5;i++)for(int j=0;j<5;j++){
                Object found=VanillaItems.byLegacyId(ids[i][j]);
                if(!(found instanceof Item it)||(j==0?!(it instanceof ItemToolSword):!(it instanceof ItemTool)))throw new IllegalStateException("original tool missing "+ids[i][j]);
                items[i][j]=it;
            }
            for(int i=0;i<5;i++)for(int j=0;j<5;j++){
                Item it=items[i][j];
                ToolMaterial prior=(ToolMaterial)(j==0?swordMat.get(it):mat.get(it));
                float efficiency=i==4?12f:0f;
                ToolMaterial replacement=new ToolMaterial().setDurability(durability[i]).setMiningLevel(0).setDamage(0).setEfficiency(efficiency,efficiency).setSilkTouch(prior.isSilkTouch());
                if(j==0){swordMat.set(it,replacement);swordDamage.setInt(it,4);}
                else {mat.set(it,replacement);damage.setInt(it,damage.getInt(it)-prior.getDamage());}
                maxDamage.invoke(it,durability[i]);
            }
            active=true;
            Logger.info("[AdvancedSurvival] exact original base edits active (25 legacy tools, mob difficulty, boat, death caption; BTA-only tools retained)");
        }catch(Exception e){Logger.error("[AdvancedSurvival] original base edits failed",e);}
    }
}
