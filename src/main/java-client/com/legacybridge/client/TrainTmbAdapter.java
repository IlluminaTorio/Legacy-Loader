package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.item.ItemStack;

                                                                         
                                                                           
                                                                         
                                                                           
                                                           
public final class TrainTmbAdapter implements LanguageAdapter {
    private static final String ROOT="turing.tmb.";
    private static final String ENTRY=ROOT+"api.TMBEntrypoint", PLUGIN=ROOT+"api.ITMBPlugin";
    private static final String CATEGORY=ROOT+"api.recipe.IRecipeCategory", TRANSLATOR=ROOT+"api.recipe.IRecipeTranslator";

    @Override public <T> T create(ModContainer mod,String value,Class<T> type)throws LanguageAdapterException {
        if(!TrainTmbAdapter.class.getName().equals(value)||!ENTRY.equals(type.getName()))throw new LanguageAdapterException("Unsupported Legacy Loader TMB entrypoint: "+value);
        try {
            ClassLoader cl=type.getClassLoader(); Class<?> plugin=Class.forName(PLUGIN,false,cl);
            return type.cast(Proxy.newProxyInstance(cl,new Class<?>[]{type,plugin},new Plugin(cl))); 
        }catch(ReflectiveOperationException|LinkageError|IllegalArgumentException ex){throw new LanguageAdapterException("Legacy Loader Train TMB adapter unavailable",ex);}
    }

    private record Fuel(ItemStack stack,int ticks){}
    private record Recipe(ItemStack source,ItemStack result,List<Fuel> fuels){}
    private record Source(ItemStack tower,List<Recipe> recipes){}

                                                                             
                                                                               
    private static Source source() throws Exception {
        var owner=BridgeRuntime.ownerOfClass("mod_Train");
        if(owner==null||!owner.active()||!"train".equals(owner.id))return null;
        Class<?> mod=Class.forName("mod_Train",true,owner.classLoader);
        var tower=(net.minecraft.src.Block)mod.getField("distilBlockIdle").get(null);
        var crude=(net.minecraft.src.Block)mod.getField("petroleBlock").get(null);
        var sands=(net.minecraft.src.Block)mod.getField("sableBitumBlock").get(null);
        var diesel=(net.minecraft.src.Item)mod.getField("DieselItem").get(null);
        Class<?> dist=Class.forName("DistilRecipes",true,owner.classLoader);
        Object recipes=dist.getMethod("smelting").invoke(null);
        Object list=dist.getMethod("func_25194_b").invoke(recipes);
        if(!(list instanceof Map<?,?> map))return null;
        Map<Integer,ItemStack> inputs=new LinkedHashMap<>();
        inputs.put(crude.blockID,new net.minecraft.src.ItemStack(crude,1).toCore());
        inputs.put(sands.blockID,new net.minecraft.src.ItemStack(sands,1).toCore());
        inputs.put(338,new net.minecraft.src.ItemStack(338,1,0).toCore());
        Class<?> te=Class.forName("TileEntityDistil",true,owner.classLoader);
        var ctor=te.getDeclaredConstructor();ctor.setAccessible(true);Object tile=ctor.newInstance();
        Method burn=te.getDeclaredMethod("getItemBurnTime",net.minecraft.src.ItemStack.class);burn.setAccessible(true);
        List<ItemStack> candidates=new ArrayList<>();
        for(int id:new int[]{263,280,5,6,327})candidates.add(new net.minecraft.src.ItemStack(id,1,0).toCore());
        candidates.add(new net.minecraft.src.ItemStack(diesel,1).toCore());
        candidates.add(inputs.get(crude.blockID));candidates.add(inputs.get(sands.blockID));
        List<Fuel> fuels=new ArrayList<>();
        for(ItemStack item:candidates)if(item!=null)try{
            int ticks=((Number)burn.invoke(tile,net.minecraft.src.ItemStack.of(item))).intValue();
            if(ticks>0&&fuels.stream().noneMatch(f->matches(f.stack,item)))fuels.add(new Fuel(item.copy(),ticks));
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        List<Recipe> rows=new ArrayList<>();
        for(var e:inputs.entrySet()){
            Object out=map.get(e.getKey());
            if(e.getValue()==null||!(out instanceof net.minecraft.src.ItemStack legacy))continue;
            ItemStack real=legacy.toCore();
            if(real==null||real.stackSize<=0)continue;
            rows.add(new Recipe(e.getValue().copy(),real.copy(),List.copyOf(fuels)));
        }
        ItemStack catalyst=new net.minecraft.src.ItemStack(tower,1).toCore();
        if(catalyst==null||rows.isEmpty()||fuels.isEmpty())return null;
        return new Source(catalyst,List.copyOf(rows));
    }

    private static boolean matches(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata();}

    private static abstract class Adapter implements InvocationHandler {
        final ClassLoader loader;
        Adapter(ClassLoader loader){this.loader=loader;}
        Class<?> cls(String name)throws ClassNotFoundException{return Class.forName(ROOT+name,false,loader);}
        Object proxy(String name,InvocationHandler handler)throws ClassNotFoundException{return Proxy.newProxyInstance(loader,new Class<?>[]{cls(name)},handler);}
        Object make(String name,Object...args)throws Exception{
            for(Constructor<?> c:cls(name).getConstructors())if(fits(c.getParameterTypes(),args))return c.newInstance(args);
            throw new NoSuchMethodException(name+" constructor arity="+args.length);
        }
        Object staticField(String name,String field)throws Exception{return cls(name).getField(field).get(null);}
        Object staticCall(String name,String method,Object...args)throws Exception{return invokeMethod(cls(name),null,method,args);}
        Object typed(ItemStack stack)throws Exception{return staticCall("TypedIngredient","itemStackIngredient",stack.copy());}
        Object call(Object object,String method,Object...args)throws Exception{return invokeMethod(object.getClass(),object,method,args);}
        private Object invokeMethod(Class<?> type,Object object,String method,Object[] args)throws Exception{
            for(Method m:type.getMethods())if(m.getName().equals(method)&&fits(m.getParameterTypes(),args)){
                if(!m.canAccess(object))m.setAccessible(true);
                return m.invoke(object,args);
            }
            throw new NoSuchMethodException(type.getName()+"."+method+" arity="+args.length);
        }
        private static boolean fits(Class<?>[] types,Object[] args){
            if(types.length!=args.length)return false;
            for(int i=0;i<types.length;i++){
                Class<?> p=types[i];if(p.isPrimitive())p=p==int.class?Integer.class:p==boolean.class?Boolean.class:p==float.class?Float.class:p==double.class?Double.class:p==long.class?Long.class:p;
                if(args[i]==null?types[i].isPrimitive():!p.isInstance(args[i]))return false;
            }
            return true;
        }
        Object fallback(Object proxy,Method method,Object[] args)throws Throwable {
            return switch(method.getName()){
                case "equals" -> proxy==args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> "LegacyLoaderTrainTMB";
                default -> {if(method.isDefault())yield InvocationHandler.invokeDefault(proxy,method,args==null?new Object[0]:args);
                                                                                         
                    if(method.getReturnType()==void.class)yield null;
                    throw new UnsupportedOperationException("Unsupported TMB API: "+method);}
            };
        }
    }

    private static final class Plugin extends Adapter {
        Source source;Object category;
        Plugin(ClassLoader cl){super(cl);}
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            switch(method.getName()){
                case "onGatherPlugins":
                                                                                      
                    try{source=source();category=null;if(source!=null)staticCall("TMB","registerPlugin",proxy);}
                    catch(Exception|LinkageError ex){Logger.warn("[train-tmb] optional plugin skipped: "+ex);}
                    return null;
                case "getName":return "Legacy Loader: Train Mod";
                case "registerRecipeCategories":
                    if(source!=null)try{
                        category=proxy("api.recipe.IRecipeCategory",new Category(loader,source.tower));
                        call(call(args[0],"getRecipeIndex"),"registerCategory",category);
                    }catch(Exception|LinkageError ex){category=null;Logger.warn("[train-tmb] category not registered: "+ex);}
                    return null;
                case "registerRecipeCatalysts":
                    if(category!=null)try{call(call(args[0],"getRecipeIndex"),"registerCatalyst",category,typed(source.tower));}
                    catch(Exception|LinkageError ex){Logger.warn("[train-tmb] catalyst unavailable: "+ex);}
                    return null;
                case "registerRecipes":
                    if(category!=null)try{
                        Object index=call(args[0],"getRecipeIndex");
                        for(Recipe row:source.recipes){
                            Object translated=proxy("api.recipe.IRecipeTranslator",new Translator(loader,row));
                            call(index,"registerRecipe",category,translated,(Function<Object,Object>)x->x);
                        }
                        Logger.info("[train-tmb] registered "+source.recipes.size()+" original distillation recipes");
                    }catch(Exception|LinkageError ex){Logger.warn("[train-tmb] recipes unavailable: "+ex);}
                    return null;
                default:return fallback(proxy,method,args);
            }
        }
    }
    private static final class Translator extends Adapter {
        final Recipe recipe;
        Translator(ClassLoader cl,Recipe row){super(cl);recipe=row;}
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            switch(method.getName()){
                case "getOriginal":return proxy;
                case "isValidInput":{Object value=call(args[0],"getIngredient");return value instanceof ItemStack item&&(matches(recipe.source,item)||recipe.fuels.stream().anyMatch(f->matches(f.stack,item)));}
                case "isOutput":{Object value=call(args[0],"getIngredient");return value instanceof ItemStack item&&matches(recipe.result,item);}
                default:return fallback(proxy,method,args);
            }
        }
    }
    private static final class Category extends Adapter {
        private final Object background,arrowBack,arrow,icon;
        Category(ClassLoader cl,ItemStack tower)throws Exception{
            super(cl);
            background=make("client.DrawableBlank",132,55);
            String atlas="/assets/tmb/textures/gui/gui_vanilla.png";
            arrowBack=make("client.DrawableTexture",atlas,24,133,24,16,0,0,0,0,24,16);
            Object front=make("client.DrawableTexture",atlas,82,128,24,16,0,0,0,0,24,16);
            arrow=make("client.DrawableAnimated",front,200,staticField("api.drawable.IDrawableAnimated$StartDirection","LEFT"),false);
            icon=make("client.DrawableIngredient",tower.copy(),staticField("api.ItemStackIngredientRenderer","INSTANCE"));
        }
        private Recipe row(Object translator){return ((Translator)Proxy.getInvocationHandler(translator)).recipe;}
        @SuppressWarnings("unchecked") private void ingredients(Recipe row,List<?> slots)throws Exception{
            set((List<Object>)slots,0,List.of(row.source));
            set((List<Object>)slots,1,row.fuels.stream().map(Fuel::stack).toList());
            set((List<Object>)slots,2,List.of(row.result));
        }
        private void set(List<Object> slots,int i,List<ItemStack> stacks)throws Exception{
            while(slots.size()<=i)slots.add(make("util.IngredientList"));
            Object array=Array.newInstance(cls("api.ingredient.ITypedIngredient"),stacks.size());
            for(int n=0;n<stacks.size();n++)Array.set(array,n,typed(stacks.get(n)));
            call(slots.get(i),"add",array);
        }
        private Object layout()throws Exception{
            Object builder=make("RecipeLayoutBuilder"), item=staticField("api.VanillaTypes","ITEM_STACK");
            for(int i=0;i<3;i++){
                Object slot=call(builder,i==2?"addOutputSlot":"addInputSlot",i,item);
                call(call(slot,"setPosition",i==2?97:17,i==0?6:i==1?34:20),"build");
            }
            return call(builder,"build");
        }
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{
            return switch(method.getName()){
                case "getName" -> "Distillation tower";
                case "getNamespace" -> "train";
                case "getBackground" -> background;
                case "getIcon" -> icon;
                case "getRecipeLayout" -> layout();
                case "getIngredients" -> {ingredients(row(args[0]),(List<?>)args[3]);yield null;}
                case "drawRecipe" -> {
                    Object gui=call(args[0],"getGuiHelper");
                    call(arrowBack,"draw",gui,54,20);call(arrow,"draw",gui,54,20);
                    ingredients(row(args[1]),(List<?>)args[3]);yield null;}
                case "getTooltips" -> {
                    String role=String.valueOf(call(args[1],"getRole"));int y=((Number)call(args[1],"getY")).intValue();
                    if("OUTPUT".equals(role))yield List.of("Distillation tower — 200 ticks (10 seconds)");
                    if(y==34){List<String> tips=new ArrayList<>();tips.add("Fuel (alternatives)");for(Fuel f:row(args[0]).fuels)tips.add(f.stack.getDisplayName()+": "+f.ticks+" burn ticks");yield tips;}
                    yield List.of();}
                default -> fallback(proxy,method,args);
            };
        }
    }
}
