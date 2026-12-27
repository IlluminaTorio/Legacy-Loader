package com.legacybridge.client;

import com.legacybridge.LegacyModContainer;
import com.legacybridge.LegacyModManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenMainMenu;
import net.minecraft.client.gui.popup.PopupBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class LegacyLoadWarnings {
    private static boolean shown;
    private static final Set<String> SHOCK = Set.of("SAPI", "IInterceptBlockSet", "IInterceptHarvest", "IReach", "Loc", "DimensionBase", "DungeonLoot", "GenDeposit", "ACPage", "AnimBase", "BlockHarvestPower", "ToolBase");
    private static final Set<String> PLAYER = Set.of("PlayerAPI", "PlayerBase", "PlayerBaseServer", "PlayerAPIClient", "PlayerAPIServer");
    private LegacyLoadWarnings() {}

    public static String missingClass(String error) {
        if(error == null) return null;
        for(String prefix : new String[]{"java.lang.ClassNotFoundException: ", "java.lang.NoClassDefFoundError: "}) {
            int at=error.indexOf(prefix);
            if(at<0)continue;
            String name=error.substring(at+prefix.length()).trim();
            if(name.matches("[A-Za-z_$][A-Za-z0-9_$.\\/]*"))return name.replace('/', '.');
        }
        return null;
    }
    public static String dependencyFor(String missing) {
        if(missing==null)return null;
        if(SHOCK.contains(missing))return "ShockAhPI r5.1 (Beta 1.7.3)";
        if(PLAYER.contains(missing))return "PlayerAPI v1.7 (Beta 1.7.3)";
        if(missing.equals("ModelRendererTurbo"))return "Turbo Model Thingy (Beta 1.7.3)";
        if(missing.startsWith("ibxm.")||missing.equals("paulscode.sound.codecs.CodecIBXM"))return "AudioMod (Beta 1.7.3)";
        return null;
    }
    public static List<String> messages() {
        List<String> result=new ArrayList<>();
        for(LegacyModContainer mod:LegacyModManager.loaded()) {
            Map<String,String> failures=mod.failures.isEmpty()&&mod.error!=null?Map.of("archive",mod.error):mod.failures;
            for(var failure:failures.entrySet()) {
                String missing=missingClass(failure.getValue());
                if(missing==null) continue;
                String name=mod.displayName==null||mod.displayName.isBlank()?mod.jarName:mod.displayName;
                String dependency=dependencyFor(missing);
                String line=name+" ("+failure.getKey()+")\nMissing class: "+missing+".\n";
                if(dependency!=null)line+="Check or install "+dependency+" in the mods folder.";
                else line+="Check the mod's required libraries and Beta 1.7.3 version.";
                if(failure.getKey().equals("mod_Aether")&&mod.jarName.contains("1.02"))line+="\nAether 1.02 requires ShockAhPI r5.1 and PlayerAPI v1.7.";
                result.add(line);
            }
        }
        return List.copyOf(result);
    }
    public static void tick(Minecraft mc) {
        if(shown || !(mc.currentScreen instanceof ScreenMainMenu))return;
        shown=true;
        List<String> warnings=messages();
        if(warnings.isEmpty())return;
        String message=String.join("\n\n",warnings)+"\n\nRestart after adding the required files. Back up your worlds before continuing.";
        mc.displayScreen(new PopupBuilder(mc.currentScreen, 300)
                .withLabelLiteral("Legacy Loader: missing dependencies",0xFFFFAA55)
                .withMessageBox("legacy-dependencies",122,message,46)
                .withButtonGroup("ok",new String[]{"Continue"},new int[]{0})
                .closeOnEsc(0).closeOnEnter(0).build());
    }
}
