package forge;

import net.minecraft.src.EnumArmorMaterial;
import net.minecraft.src.EnumToolMaterial;
public final class EnumHelper {
    private EnumHelper(){}
    public static EnumArmorMaterial addArmorMaterial(String name,int durability,int[] reduction,int enchantability) {
        return EnumArmorMaterial.ll$add(name,durability,reduction,enchantability);
    }
    public static EnumToolMaterial addToolMaterial(String name,int level,int uses,float efficiency,int damage,int enchantability) {
        return EnumToolMaterial.ll$add(name,level,uses,efficiency,damage,enchantability);
    }
}
