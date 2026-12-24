package com.legacybridge;

import java.lang.reflect.Field;
import net.minecraft.src.ItemStack;

                                                                          
                                                                  
public final class LegacyAetherEnchanterCompat{
    private LegacyAetherEnchanterCompat(){}
    public static boolean sameRecipeSubtype(ItemStack a,ItemStack recipe){
        if(a==null||recipe==null||a.itemID!=recipe.itemID)return false;
        var item=recipe.getItem();
        if(item==null)return false;
        return !item.getHasSubtypes()||a.getItemDamage()==recipe.getItemDamage();
    }
    private record Fields(Field current,Field stacks,Field progress,Field time,Field output){}
    private static final java.util.Map<Class<?>,Fields> cache=new java.util.HashMap<>();
    private static boolean warned;
    private static Field access(Class<?> type,String n)throws ReflectiveOperationException{Field f=type.getDeclaredField(n);f.setAccessible(true);return f;}
                                                                           
                                                                                     
    public static void guardResult(Object tile){
        if(tile==null)return;
        try{
            Fields f=cache.get(tile.getClass());
            if(f==null){Class<?> type=tile.getClass();Field current=access(type,"currentEnchantment");
                f=new Fields(current,access(type,"enchanterItemStacks"),access(type,"enchantProgress"),access(type,"enchantTimeForItem"),access(current.getType(),"enchantTo"));cache.put(type,f);}
            Object enchantment=f.current.get(tile);if(enchantment==null)return;
            ItemStack[] stacks=(ItemStack[])f.stacks.get(tile);if(stacks==null||stacks.length<3||stacks[2]==null)return;
            ItemStack out=(ItemStack)f.output.get(enchantment);
            if(out==null||!sameRecipeSubtype(stacks[2],out)||stacks[2].stackSize>=out.getMaxStackSize()){
                f.current.set(tile,null);f.progress.setInt(tile,0);f.time.setInt(tile,0);
            }
        }catch(ReflectiveOperationException|LinkageError failure){if(!warned){warned=true;Logger.warn("[aether] enchant output guard "+failure);}}
    }
}
