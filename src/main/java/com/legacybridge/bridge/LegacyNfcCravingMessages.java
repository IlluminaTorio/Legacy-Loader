package com.legacybridge.bridge;
import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.entity.player.Player;
import java.util.Map;
public final class LegacyNfcCravingMessages {
    private static final String PREFIX="nfc.craving.";
    private static final Map<String,String> KEYS=Map.ofEntries(
        Map.entry("§3Strange ideas go through your mind","blue_stew"),
        Map.entry("§3Otherworldly ideas go through your mind","purple_stew"),
        Map.entry("§3You have come closer to cheese equilibrium","equilibrium"),
        Map.entry("§5You have a strange desire to eat a whole piece of cheese","hint_cheese"),
        Map.entry("§5You yearn for a cheeseburger","hint_cheeseburger"),
        Map.entry("§5It feels like a mushroom burger is the only thing you want","hint_mushroom_burger"),
        Map.entry("§5Your cravings for a pizza are reaching unreasonable levels","hint_pizza"),
        Map.entry("§3This solves the strange half of the problem","blue_cheese"),
        Map.entry("§5Put a blue mushroom into the cheesemaking barrel","hint_blue_cheese"),
        Map.entry("§3This solves the otherworldly half of the problem","purple_cheese"),
        Map.entry("§5Put a purple mushroom into the cheesemaking barrel","hint_purple_cheese"),
        Map.entry("§3This shall create the toughest cheese","hardening_fungus"),
        Map.entry("§5Exotic cheese could lead to exotic mushrooms","hint_hardening_fungus"),
        Map.entry("§3You shall chop all cheese that gets in your way","osmium_axe"),
        Map.entry("§5Only an osmium axe can cut the toughest cheese","hint_osmium_axe"),
        Map.entry("§3You have transcended to a new age of cheese","super_hard_cheese"),
        Map.entry("§3You are a single step away from something incredible","resonator_base"),
        Map.entry("§5Maybe the super hard cheese binds well to an osmium ingot","hint_resonator_base"),
        Map.entry("§3An item with strange engravings sits in your hand","resonator"),
        Map.entry("§5Combine the base with the two exotic cheese variants","hint_resonator"),
        Map.entry("§4You are not proficient enough to have this","locked_cheese"),
        Map.entry("§cYou are not prepared","locked_hardening"),
        Map.entry("§cYou must master the cheese before visiting its home","locked_portal")
    );
    private LegacyNfcCravingMessages(){}
    static void register(){KEYS.forEach((value,k)->LegacyContentRegistry.putTranslation(PREFIX+k,value));}
    public static void send(Player p,String original){
        if(p==null||original==null)return;
        String suffix=KEYS.get(original);
        if(suffix==null)p.sendMessage(original);
        else p.sendMessageTranslated(PREFIX+suffix);
    }
}
