package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Method;
import java.util.*;




public final class FutureItemPresentation {
    private FutureItemPresentation(){}
    private record NameProvider(LegacyModContainer owner,net.minecraft.src.Item original){}
    private record CreativeProvider(LegacyModContainer owner,Object original,Method callback){}
    private static volatile Map<Item,NameProvider> names=Map.of();
    private static volatile Map<Item,CreativeProvider> callbacks=Map.of();
    private static volatile Map<Item,List<ItemStack>> catalog=Map.of();
    private static final ThreadLocal<Boolean> naming=new ThreadLocal<>();
    private static LegacyModContainer owner(String mod){
        for(var c:LegacyModManager.loaded())if(c.active()&&mod.equals(c.id)&&c.future!=null&&"1.2.5".equals(c.future.generation().sourceVersion))return c;
        return null;
    }


    public static boolean prefixedSourceName(Object shim){
        if(shim==null)return false;
        var pinned=BridgeRuntime.owner(shim.getClass().getClassLoader());
        if(pinned!=null&&pinned.future==null)return false;
        String id=null;
        if(shim instanceof net.minecraft.src.Item){var p=LegacyContentRegistry.itemOf(shim);if(p!=null)id=p.modId;}
        else if(shim instanceof net.minecraft.src.Block){var p=LegacyContentRegistry.blockOf(shim);if(p!=null)id=p.modId;}
        if(id==null)return false;
        if(pinned!=null&&id.equals(pinned.id)&&pinned.future!=null&&"1.2.5".equals(pinned.future.generation().sourceVersion))return true;
        return owner(id)!=null;
    }
    private static void bindName(Map<Item,NameProvider> out,Item item,Object original,LegacyModContainer owner){
        if(item==null||!(original instanceof net.minecraft.src.Item source)||!owner.id.equals(item.namespaceID.namespace()))return;
        try{
            Method m=source.getClass().getMethod("getItemDisplayName",net.minecraft.src.ItemStack.class);
            if(m.getDeclaringClass()==net.minecraft.src.Item.class)return;
            out.put(item,new NameProvider(owner,source));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static void bindCreative(Map<Item,CreativeProvider> out,Item nativeItem,Object original,LegacyModContainer owner){
        if(nativeItem==null||original==null||!owner.id.equals(nativeItem.namespaceID.namespace()))return;
        try{
            Method m=original.getClass().getMethod("addCreativeItems",ArrayList.class);
            if(m.getDeclaringClass().getClassLoader()!=owner.classLoader)return;
            out.put(nativeItem,new CreativeProvider(owner,original,m));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }



    private static String classLabel(Object original,String existing){
        if(original==null||existing==null||!existing.matches("[A-Za-z0-9_]+"))return null;
        String token=original.getClass().getSimpleName().replaceFirst("^(Item|Block)","");
        if(token.isEmpty()||!token.replace("_","").equalsIgnoreCase(existing.replace("_","")))return null;
        String label=LegacyContentRegistry.prettify(token);
        return label.equals(existing)?null:label;
    }
    static void prepare(){
        Map<Item,NameProvider> n=new IdentityHashMap<>();Map<Item,CreativeProvider> c=new IdentityHashMap<>();
        for(var p:LegacyContentRegistry.items()){
            var owner=owner(p.modId);
            if(owner==null||!p.registered||!(p.btaItem instanceof Item item))continue;
            bindName(n,item,p.shimItem,owner);bindCreative(c,item,p.shimItem,owner);
            String label=classLabel(p.shimItem,p.display);
            if(label!=null){LegacyContentRegistry.putTranslation(item.getKey()+".name",label);LegacyContentRegistry.putTranslation("item."+p.modId+"."+p.slug+".name",label);}

        }
        for(var p:LegacyContentRegistry.blocks()){
            var owner=owner(p.modId);
            if(owner==null||!p.registered||!(p.btaBlock instanceof Block<?> b))continue;
            Item nativeItem=b.asItem();var provider=LegacyContentRegistry.originalBlockItem(b);
            String label=classLabel(p.shimBlock,p.display);
            if(label!=null)LegacyContentRegistry.putTranslation("tile."+p.modId+"."+p.slug+".name",label);

            bindName(n,nativeItem,provider,owner);bindCreative(c,nativeItem,provider,owner);

            bindCreative(c,nativeItem,p.shimBlock,owner);
        }
        names=Collections.unmodifiableMap(n);callbacks=Collections.unmodifiableMap(c);
        if(!n.isEmpty()||!c.isEmpty())Logger.info("[future-ui] source display providers="+n.size()+" creative callbacks="+c.size());
    }
    public static String displayName(ItemStack stack){
        if(stack==null||stack.getItem()==null||Boolean.TRUE.equals(naming.get()))return null;
        NameProvider route=names.get(stack.getItem());if(route==null)return null;
        naming.set(true);BridgeRuntime.pushOwner(route.owner());
        try{


            var original=net.minecraft.src.ItemStack.of(stack.copy());
            String result=route.original().getItemDisplayName(original);
            if(result==null||result.isBlank()||result.length()>512)return null;
            String raw=route.original().getItemNameIS(original);


            if(result.equals(raw)||result.equals(raw+".name"))return null;
            if((result.startsWith("item.")||result.startsWith("tile.")||result.startsWith("storage.")||result.startsWith("bees."))&&result.matches("[A-Za-z0-9_.-]+"))return null;
            return result;
        }catch(RuntimeException|LinkageError ignored){return null;}
        finally{BridgeRuntime.popOwner();naming.remove();}
    }
    private static boolean same(ItemStack a,ItemStack b){
        return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());
    }


    static synchronized void prepareCatalog(){
        if(callbacks.isEmpty()){catalog=Map.of();return;}
        Map<Item,List<ItemStack>> all=new IdentityHashMap<>();int total=0;
        for(var e:callbacks.entrySet()){
            Item expected=e.getKey();CreativeProvider route=e.getValue();ArrayList<Object> legacy=new ArrayList<>();
            BridgeRuntime.pushOwner(route.owner());
            try{
                route.callback().invoke(route.original(),legacy);
                if(legacy.size()>16384)throw new IllegalStateException("excessive source creative variants");
                List<ItemStack> out=new ArrayList<>();
                for(Object raw:legacy)if(raw instanceof net.minecraft.src.ItemStack stack&&stack.stackSize>0){
                    ItemStack core=stack.toCore();
                    if(core==null||core.getItem()!=expected)continue;
                    ItemStack copy=core.copy();copy.stackSize=1;
                    if(out.stream().noneMatch(s->same(s,copy)))out.add(copy);
                }


                if(!legacy.isEmpty()&&out.isEmpty())continue;
                all.put(expected,List.copyOf(out));total+=out.size();
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                Logger.warn("[future-ui] creative callback unavailable "+expected.namespaceID+": "+failure);
            }finally{BridgeRuntime.popOwner();}
        }
        catalog=Collections.unmodifiableMap(all);
        Logger.info("[future-ui] source creative groups="+all.size()+" stacks="+total);
    }
    public static boolean hasCatalogEntries(){return !catalog.isEmpty();}
    public static boolean hasCatalog(Item item){return catalog.containsKey(item);}
    public static boolean invalidCatalog(ItemStack stack){
        if(stack==null)return false;List<ItemStack> entries=catalog.get(stack.getItem());
        return entries!=null&&entries.stream().noneMatch(v->same(v,stack));
    }
    public static List<ItemStack> catalog(Item item){return catalog.get(item);}
    public static boolean catalogContains(List<ItemStack> entries,ItemStack stack){return entries.stream().anyMatch(v->same(v,stack));}
}
