package com.legacybridge.bridge;
import java.util.*;
import net.minecraft.core.item.Item;
import turniplabs.halplibe.helper.ItemBuilder;



public final class LegacyEarlyBuilderApi {
    private LegacyEarlyBuilderApi(){}
    private static final Map<ItemBuilder,String> pending=new WeakHashMap<>();
    private record Sprite(Item item,String icon,boolean explicit){}
    private static final Map<Integer,Sprite> sprites=new HashMap<>();
    public static synchronized ItemBuilder setIcon(ItemBuilder builder,String icon){
        Objects.requireNonNull(builder);if(icon!=null&&(!icon.matches("[A-Za-z0-9_-]+:[A-Za-z0-9_./-]+")||icon.contains("..")))throw new IllegalArgumentException("Unsupported historical item sprite: "+icon);
        ItemBuilder next=builder.clone();if(icon!=null)pending.put(next,icon);return next;
    }
    public static synchronized ItemBuilder carry(ItemBuilder next,ItemBuilder previous){
        String icon=pending.get(previous);if(icon!=null&&next!=null)pending.put(next,icon);return next;
    }
    public static synchronized Item build(ItemBuilder builder,Item item){
        Item result=builder.build(item);String icon=pending.get(builder);
        if(result!=null&&result.namespaceID!=null&&Item.getItem(result.id)==result){
            boolean explicit=icon!=null;
            if(!explicit){String ns=result.namespaceID.namespace(),name=result.namespaceID.value();if(name.startsWith("item/"))name=name.substring(5);
                if(!"minecraft".equals(ns)&&name.matches("[a-zA-Z0-9_./-]+")&&!name.contains("..")&&LegacyEarlyBuilderApi.class.getClassLoader().getResource("assets/"+ns+"/textures/item/"+name+".png")!=null)icon=ns+":item/"+name;
            }
            if(icon!=null)sprites.put(result.id,new Sprite(result,icon,explicit));
        }
        return result;
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    public static void createEntity(Class entityClass,int legacyId,String name,java.util.function.Supplier<?> renderer,String mod){
        if(!net.minecraft.core.entity.Entity.class.isAssignableFrom(entityClass)||legacyId<0||name==null||!name.matches("[A-Za-z0-9_./-]+")||!mod.matches("[a-z0-9_-]+"))throw new IllegalArgumentException("Unsupported historical entity registration");
        var id=new net.minecraft.core.util.collection.NamespaceID(mod,name);
        var dispatcher=net.minecraft.core.entity.EntityDispatcher.getInstance();var existing=dispatcher.entryForClass(entityClass);
        if(existing!=null){if(!existing.namespaceID.equals(id))throw new IllegalStateException("Conflicting historical entity registration: "+id);return;}
        Legacy73Compat.createEntity(entityClass,id,null,name,legacyId);
        if(dispatcher.entryForClass(entityClass)==null)throw new IllegalStateException("Failed historical entity registration: "+id);
        if(renderer!=null&&net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT)Halplibe53Bridge.setEntityModel(entityClass,renderer);
    }
    public static void refreshStockBounds(net.minecraft.core.block.Block block,net.minecraft.core.world.WorldSource world,int x,int y,int z){
        block.getBoundsFromState(world,new net.minecraft.core.world.pos.TilePos(x,y,z));
    }
    public static synchronized String sprite(Item item){Sprite s=sprites.get(item.id);return s!=null&&s.item==item?s.icon:null;}
    public static synchronized boolean explicitSprite(Item item){Sprite s=sprites.get(item.id);return s!=null&&s.item==item&&s.explicit;}
    public static synchronized boolean hasSprites(){return !sprites.isEmpty();}
}
