package com.legacybridge.client;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.client.render.item.model.*;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.*;



public final class LegacyEarlyIconApi {
    private LegacyEarlyIconApi(){}
    private static final int FIRST_TOKEN=1024,MAX_TEXTURES=4096;
    private static final Map<String,Map<String,Integer>> tokensByAsset=new HashMap<>();
    private static final Map<String,Map<Integer,String>> assetsByToken=new HashMap<>();
    public static synchronized int[] getOrCreateItemTexture(String mod,String path){
        if(mod==null||!mod.matches("[a-z0-9_-]+")||path==null||!path.endsWith(".png")||path.contains("..")||!path.matches("[A-Za-z0-9_./-]+"))throw new IllegalArgumentException("Unsupported historical icon path");
        String resource="assets/"+mod+"/textures/item/"+path;
        if(LegacyEarlyIconApi.class.getClassLoader().getResource(resource)==null)throw new IllegalArgumentException("Missing original historical icon asset: "+resource);
        String id=mod+":item/"+path.substring(0,path.length()-4);
        var byAsset=tokensByAsset.computeIfAbsent(mod,k->new LinkedHashMap<>());var byToken=assetsByToken.computeIfAbsent(mod,k->new HashMap<>());
        Integer token=byAsset.get(id);if(token==null){if(byAsset.size()>=MAX_TEXTURES)throw new IllegalStateException("Historical icon token budget exhausted: "+mod);token=FIRST_TOKEN+byAsset.size();byAsset.put(id,token);byToken.put(token,id);}
        return new int[]{token&31,token>>>5};
    }
    public static int iconCoordToIndex(int x,int y){return x+y*32;}
    private static synchronized String asset(String mod,int token){var map=assetsByToken.get(mod);return map==null?null:map.get(token);}
    public static void installModels(){installModels(ItemModelDispatcher.getInstance());}
    public static void installModels(ItemModelDispatcher dispatch){
        Set<String> namespaces;synchronized(LegacyEarlyIconApi.class){namespaces=Set.copyOf(assetsByToken.keySet());}
        if((namespaces.isEmpty()&&!com.legacybridge.bridge.LegacyEarlyBuilderApi.hasSprites()&&!com.legacybridge.bridge.LegacyEarlyItemConstruction.hasTextures())||TextureRegistry.worldAtlas==null)return;
        int installed=0;
        for(Item item:Item.itemsList){if(item==null||item.namespaceID==null)continue;
            if(com.legacybridge.bridge.LegacyEarlyItemConstruction.owns(item)){
                String sourceIcon=com.legacybridge.bridge.LegacyEarlyItemConstruction.explicit(item);Method stackMethod=null,metaMethod=null;
                try{stackMethod=item.getClass().getMethod("getIconIndex",ItemStack.class);}catch(NoSuchMethodException ignored){}
                try{metaMethod=item.getClass().getMethod("getIconFromDamage",int.class);}catch(NoSuchMethodException ignored){}
                if(metaMethod!=null&&stackMethod!=null&&stackMethod.getDeclaringClass()==com.legacybridge.compat.catalyst1.energy.impl.ItemEnergyContainer.class)stackMethod=null;
                if(sourceIcon!=null||stackMethod!=null||metaMethod!=null){dispatch.addDispatch(new OldStackIconModel(item,sourceIcon,stackMethod,metaMethod));installed++;continue;}
            }
            String explicit=com.legacybridge.bridge.LegacyEarlyBuilderApi.sprite(item);
            if(explicit!=null&&TextureRegistry.hasTexture(explicit)){
                ItemModel existing=dispatch.getDispatch(new ItemStack(item,1,0));
                if(existing instanceof ExplicitModel)continue;
                boolean replace=existing==null||existing==dispatch.getDefault()||existing==ItemModelDispatcher.emptyModel;
                if(existing!=null&&existing.getClass()==ItemModelStandard.class){IconCoordinate c=existing.getIcon(null,new ItemStack(item,1,0));replace|=com.legacybridge.bridge.LegacyEarlyBuilderApi.explicitSprite(item)||c==null||c==ItemModelStandard.ITEM_TEXTURE_MISSING||c==ItemModelStandard.ITEM_TEXTURE_UNASSIGNED;}
                if(replace){dispatch.addDispatch(new ExplicitModel(item,explicit));installed++;continue;}
            }
            if(!namespaces.contains(item.namespaceID.namespace()))continue;
            try{
                Method icon=item.getClass().getMethod("getIconFromDamage",int.class);if(icon.getReturnType()!=int.class)continue;
                int token=(Integer)icon.invoke(item,0);String path=asset(item.namespaceID.namespace(),token);if(path==null||!TextureRegistry.hasTexture(path))continue;
                ItemStack stack=new ItemStack(item,1,0);ItemModel existing=dispatch.getDispatch(stack);
                if(existing instanceof IconModel)continue;

                if(existing!=null&&existing!=dispatch.getDefault()&&existing!=ItemModelDispatcher.emptyModel){
                    if(existing.getClass()!=ItemModelStandard.class)continue;
                    IconCoordinate coordinate=existing.getIcon(null,stack);
                    if(coordinate!=null&&coordinate!=ItemModelStandard.ITEM_TEXTURE_MISSING&&coordinate!=ItemModelStandard.ITEM_TEXTURE_UNASSIGNED)continue;
                }
                dispatch.addDispatch(new IconModel(item,icon,path));installed++;
            }catch(ReflectiveOperationException|RuntimeException failure){com.legacybridge.Logger.warn("[bta-early] original icon model not installed for "+item.namespaceID+": "+failure);}
        }
        if(installed>0)com.legacybridge.Logger.info("[bta-early] native historical icon models installed: "+installed);
    }
    private static final class OldStackIconModel extends ItemModelStandard {
        final Method stackMethod,metaMethod;final String owner;
        OldStackIconModel(Item item,String icon,Method stackMethod,Method metaMethod){super(item,false);this.owner=item.namespaceID.namespace();this.stackMethod=stackMethod;this.metaMethod=metaMethod;if(icon!=null)setIcon(icon);}
        @Override public IconCoordinate getIcon(Entity entity,ItemStack stack){if(stack!=null)try{
            Integer token=stackMethod!=null?(Integer)stackMethod.invoke(item,stack):metaMethod!=null?(Integer)metaMethod.invoke(item,stack.getMetadata()):null;
            if(token!=null){String path=com.legacybridge.bridge.LegacyEarlyItemConstruction.asset(owner,token);if(path!=null&&TextureRegistry.hasTexture(path))return TextureRegistry.getTexture(path);}
        }catch(ReflectiveOperationException|RuntimeException failure){}return super.getIcon(entity,stack);}
    }
    private static final class ExplicitModel extends ItemModelStandard{
        ExplicitModel(Item item,String sprite){super(item,false);setIcon(sprite);}
    }
    private static final class IconModel extends ItemModelStandard{
        private final Method callback;private final String namespace;private int generation=-1;
        private final Map<Integer,IconCoordinate> icons=new LinkedHashMap<Integer,IconCoordinate>(64,0.75f,true){protected boolean removeEldestEntry(Map.Entry<Integer,IconCoordinate> e){return size()>64;}};
        IconModel(Item item,Method callback,String initialSprite){super(item,false);setIcon(initialSprite);this.callback=callback;namespace=item.namespaceID.namespace();}
        @Override public IconCoordinate getIcon(Entity entity,ItemStack stack){
            if(stack==null)return super.getIcon(entity,stack);
            if(generation!=TextureRegistry.reloadGeneration){generation=TextureRegistry.reloadGeneration;icons.clear();}
            int meta=stack.getMetadata();IconCoordinate current=icons.get(meta);if(current!=null)return current;
            try{int token=(Integer)callback.invoke(item,meta);String id=asset(namespace,token);if(id!=null&&TextureRegistry.hasTexture(id)){current=TextureRegistry.getTexture(id);if(current!=null){icons.put(meta,current);return current;}}}catch(ReflectiveOperationException|RuntimeException ignored){}
            return super.getIcon(entity,stack);
        }
    }
}
