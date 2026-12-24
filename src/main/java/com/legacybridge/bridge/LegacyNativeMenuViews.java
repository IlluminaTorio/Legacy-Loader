package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.src.Container;
import net.minecraft.src.Slot;

                                                                          
                                                                          
                                                          
public final class LegacyNativeMenuViews {
    private LegacyNativeMenuViews(){}
    private static final WeakHashMap<MenuAbstract,WeakReference<Container>> VIEWS=new WeakHashMap<>();
    private static Container existing(Player p,String name){
        if(p==null)return null;
        try{Object value=p.getClass().getField(name).get(p);if(value instanceof Container c)return c;}
        catch(ReflectiveOperationException|LinkageError ignored){}
        return null;
    }
    public static Container player(Player p){
        if(p==null)return null;Container old=existing(p,"inventorySlots");return old!=null?old:view(p.inventoryMenu);
    }
    public static Container current(Player p){return p==null?null:view(p.containerMenu);}
    public static synchronized Container view(MenuAbstract menu){
        if(menu==null)return null;
        WeakReference<Container> ref=VIEWS.get(menu);Container view=ref==null?null:ref.get();
        if(view!=null&&view.slots.size()==menu.slots.size())return view;
        view=new Container();view.windowId=menu.containerId;
        for(var slot:menu.slots){
            int physical=slot.index;var container=slot.getContainer();
            for(int i=0;i<container.getContainerSize();i++)if(slot.isAt(container,i)){physical=i;break;}
            view.addSlot(new Slot(slot,physical));
        }
        VIEWS.put(menu,new WeakReference<>(view));return view;
    }
}
