package com.legacybridge;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

                                                                          
                                                                           
                                                                           
                                                                            
                                                                         
public final class LegacyAetherKeepItems {
    private LegacyAetherKeepItems(){}
    private record Held(Class<?> owner,net.minecraft.core.item.ItemStack[] main,net.minecraft.core.item.ItemStack[] armor,ItemStack[] accessories){}
    private record Before(net.minecraft.src.InventoryPlayer view,net.minecraft.core.item.ItemStack[] main,net.minecraft.core.item.ItemStack[] armor){}
    private static final Map<Player,Before> inDeath=new WeakHashMap<>();
    private static final Map<Player,Held> held=new WeakHashMap<>();
    private static Object base(Player p,String name){
        for(Object b:LegacyPlayerBases.bases(p))if(b.getClass().getName().equals(name))return b;
        return null;
    }
    private static Field staticField(Class<?> c,String name)throws ReflectiveOperationException{
        Field f=c.getDeclaredField(name);f.setAccessible(true);return f;
    }
    private static ItemStack[] copy(ItemStack[] a){
        if(a==null)return null;ItemStack[] b=new ItemStack[a.length];
        for(int i=0;i<a.length;i++)b[i]=ItemStack.copyItemStack(a[i]);
        return b;
    }
    private static net.minecraft.core.item.ItemStack[] nativeCopy(net.minecraft.core.item.ItemStack[] a){
        var out=new net.minecraft.core.item.ItemStack[a.length];
        for(int i=0;i<a.length;i++)if(a[i]!=null)out[i]=a[i].copy();
        return out;
    }
    private static int occupied(Object[] a){int n=0;if(a!=null)for(Object x:a)if(x!=null)n++;return n;}
    public static synchronized void beforeDeath(Player p){
        if(base(p,"PlayerBaseKeepItems")==null)return;
        var view=LegacyEngineBridge.getInventoryPlayer(p);
        view.syncFromCore();
                                                                            
                                                                               
                                                                               
        inDeath.put(p,new Before(view,nativeCopy(p.inventory.mainInventory),nativeCopy(p.inventory.armorInventory)));
    }
    public static synchronized void afterDeath(Player p){
        Object b=base(p,"PlayerBaseKeepItems");if(b==null)return;
        try{
            Class<?> type=b.getClass();
            ItemStack[] main=copy((ItemStack[])staticField(type,"mainInventory").get(null));
            ItemStack[] armor=copy((ItemStack[])staticField(type,"armorInventory").get(null));
            ItemStack[] accessories=copy((ItemStack[])staticField(type,"aetherInventory").get(null));
            if(main==null||armor==null||main.length!=36||armor.length!=4||
                    (accessories!=null&&accessories.length!=8))throw new IllegalStateException("Original arrays did not initialize");
            Before before=inDeath.remove(p);
            if(before==null)throw new IllegalStateException("No matching native death capture");
                                                                        
                                                                        
            before.view().syncFromCore();
            java.util.Arrays.fill(p.inventory.mainInventory,null);
            java.util.Arrays.fill(p.inventory.armorInventory,null);
            before.view().syncFromCore();
            held.put(p,new Held(type,before.main(),before.armor(),accessories));
            Logger.info("[Aether KeepItems] captured original onDeath arrays for "+p.uuid+
                " original main/armor="+occupied(main)+"/"+occupied(armor)+" native="+occupied(before.main())+"/"+occupied(before.armor()));
        }catch(Throwable failure){Logger.warn("[Aether KeepItems] original death capture failed: "+failure);}
    }
    public static synchronized void afterRespawn(Player previous,Player current){
        if(previous==null||current==null||previous==current||!current.isAlive()||
                !previous.uuid.equals(current.uuid)||base(current,"PlayerBaseKeepItems")==null)return;
        Held h=held.get(previous);if(h==null)return;
        try{
                                                                              
                                                                       
            ItemStack[] extra=null;
            if(h.accessories()!=null){
                Object a=base(current,"PlayerBaseAether");
                if(a==null)throw new IllegalStateException("Original Aether player base absent");
                Object inv=a.getClass().getField("inv").get(a);
                extra=(ItemStack[])inv.getClass().getField("slots").get(inv);
                if(extra==null||extra.length!=8)throw new IllegalStateException("Original accessory inventory absent");
            }
            var legacy=LegacyEngineBridge.getInventoryPlayer(current);
            legacy.syncFromCore();
                                                                            
                                                                            
                                                                             
                                                                              
            var main=nativeCopy(h.main());var armor=nativeCopy(h.armor());
            System.arraycopy(main,0,current.inventory.mainInventory,0,main.length);
            System.arraycopy(armor,0,current.inventory.armorInventory,0,armor.length);
            if(extra!=null)for(int i=0;i<8;i++)extra[i]=ItemStack.copyItemStack(h.accessories()[i]);
            legacy.syncFromCore();
            for(String n:new String[]{"mainInventory","armorInventory","aetherInventory"})staticField(h.owner(),n).set(null,null);
            held.remove(previous);
            Logger.info("[Aether KeepItems] delivered original arrays once after native respawn for "+current.uuid+
                " native main/armor="+occupied(current.inventory.mainInventory)+"/"+occupied(current.inventory.armorInventory));
        }catch(Throwable failure){Logger.warn("[Aether KeepItems] original respawn restore failed: "+failure);}
    }
}
