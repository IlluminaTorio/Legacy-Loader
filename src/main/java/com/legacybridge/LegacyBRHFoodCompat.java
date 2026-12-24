package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.MobChicken;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.world.World;

                                                                           
                                                                            
                                                                                  
public final class LegacyBRHFoodCompat {
    private static final String ORIGINAL="9fb7041d71ce52b7928761e44980ae2fda5a6c6f5e065d8cdc879ced1782b556";
    private record Source(Item chicken, Item cereal, Map<Item,Item> containers){}
    private static volatile Source source;
    private LegacyBRHFoodCompat(){}
    public static void activate(LegacyModContainer c){
        if(c==null||!c.active()||!c.entryClasses.contains("mod_Food")||c.jar==null)return;
        try{
            if(Files.size(c.jar.toPath())!=14120||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return;
            var cls=Class.forName("mod_Food",false,c.classLoader);
            var chicken=item(cls,"chicken");var cereal=item(cls,"cereal");var water=item(cls,"waterGlass");var milk=item(cls,"milkGlass");var hot=item(cls,"hotChocolate");
                                                                                 
            if(!owned(c,chicken)||!owned(c,cereal)||!owned(c,water)||!owned(c,milk)||!owned(c,hot))return;
            var glass=item(cls,"glass");var mug=item(cls,"mug");if(!owned(c,glass)||!owned(c,mug))return;
            Map<Item,Item> containers=new IdentityHashMap<>();containers.put(water,glass);containers.put(milk,glass);containers.put(hot,mug);
            source=new Source(chicken,cereal,containers);Logger.info("[BRHFood] exact source chicken death drops and safe stacked container servings active");
        }catch(Exception|LinkageError e){Logger.warn("[BRHFood] exact source activation failed: "+e);}
    }
    private static Item item(Class<?> cls,String field)throws Exception{return ((net.minecraft.src.Item)cls.getField(field).get(null)).toCore();}
    private static boolean owned(LegacyModContainer c,Item item){var p=LegacyContentRegistry.itemOf(item);return p!=null&&c.id.equals(p.modId)&&p.shimItem==item&&(item.getClass().getClassLoader()==c.classLoader||item.getClass()==net.minecraft.src.Item.class);}
                                                                               
                                                                                    
    public static ItemStack remainder(Item item,ItemStack nativeInput,net.minecraft.src.ItemStack input,net.minecraft.src.ItemStack output,int before,World world,Player player){
        var active=source;if(active==null||input==null||output==null||input==output||world==null||player==null||before<1||input.stackSize!=before-1)return null;
        Item empty=item==active.cereal?Items.BOWL:active.containers.get(item);if(empty==null)return null;
                                                                                   
        int expected=empty==Items.BOWL?281:((net.minecraft.src.Item)empty).legacyId;
        if(output.itemID!=expected||output.stackSize!=1)return null;
        LegacyCompat.syncBack(input);
        var rem=new ItemStack(empty,1,0);if(before==1)return rem;
        if(!world.isClientSide){player.inventory.insertItem(rem,true);if(rem.stackSize>0)player.dropPlayerItem(rem);}
        return nativeInput;
    }
                                                                           
    public static boolean drops(Mob mob,Random random){
        var active=source;if(active==null||mob==null||mob.getClass()!=MobChicken.class||mob.world.isClientSide)return false;
        int count=random.nextInt(3);for(int i=0;i<count;i++)mob.dropItem(new ItemStack(Items.FEATHER_CHICKEN,1,0),0f);
        count=random.nextInt(3);for(int i=0;i<count;i++)mob.dropItem(new ItemStack(active.chicken,1,0),0f);
        return true;
    }
}
