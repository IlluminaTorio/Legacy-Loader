package com.legacybridge.client;

import com.legacybridge.client.LegacyMachineRecipes.*;
import static com.legacybridge.client.LegacyMachineRecipes.matches;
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
        if(!TrainTmbAdapter.class.getName().equals(value)||!(ENTRY.equals(type.getName())||type==Object.class))throw new LanguageAdapterException("Unsupported Legacy Loader TMB entrypoint: "+value);
        try {
            ClassLoader cl=TrainTmbAdapter.class.getClassLoader(); Class<?> plugin=Class.forName(PLUGIN,false,cl);
            return type.cast(Proxy.newProxyInstance(cl,new Class<?>[]{Class.forName(ENTRY,false,cl),plugin},new Plugin(cl)));
        }catch(ReflectiveOperationException|LinkageError|IllegalArgumentException ex){throw new LanguageAdapterException("Legacy Loader Train TMB adapter unavailable",ex);}
    }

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
        List<Source> sources=List.of();
        final Map<Source,Object> categories=new LinkedHashMap<>();
        Plugin(ClassLoader cl){super(cl);}
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            switch(method.getName()){
                case "onGatherPlugins":
                    try{sources=LegacyMachineRecipes.snapshot();categories.clear();if(!sources.isEmpty())staticCall("TMB","registerPlugin",proxy);}
                    catch(Exception|LinkageError ex){Logger.warn("[machine-tmb] optional plugin skipped: "+ex);}
                    return null;
                case "getName":return "Legacy Loader: machine recipes";
                case "registerRecipeCategories":
                    for(Source source:sources)try{
                        Object category=proxy("api.recipe.IRecipeCategory",new Category(loader,source));
                        call(call(args[0],"getRecipeIndex"),"registerCategory",category);
                        categories.put(source,category);
                    }catch(Exception|LinkageError ex){Logger.warn("[machine-tmb] category not registered: "+ex);}
                    return null;
                case "registerRecipeCatalysts":
                    for(var e:categories.entrySet())try{call(call(args[0],"getRecipeIndex"),"registerCatalyst",e.getValue(),typed(e.getKey().tower()));}
                    catch(Exception|LinkageError ex){Logger.warn("[machine-tmb] catalyst unavailable: "+ex);}
                    return null;
                case "registerRecipes":
                    for(var e:categories.entrySet())try{
                        Object index=call(args[0],"getRecipeIndex");
                        for(Recipe row:e.getKey().recipes()){
                            Object translated=proxy("api.recipe.IRecipeTranslator",new Translator(loader,e.getKey(),row));
                            call(index,"registerRecipe",e.getValue(),translated,(Function<Object,Object>)x->x);
                        }
                        Logger.info("[machine-tmb] registered "+e.getKey().recipes().size()+" "+e.getKey().name()+" recipes");
                    }catch(Exception|LinkageError ex){Logger.warn("[machine-tmb] recipes unavailable: "+ex);}
                    return null;
                default:return fallback(proxy,method,args);
            }
        }
    }
    private static final class Translator extends Adapter {
        final Recipe recipe;
        final String key;
        Translator(ClassLoader cl,Source source,Recipe row){super(cl);recipe=row;key=source.owner()+"/"+source.id()+"/"+row.key();}
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
            switch(method.getName()){
                case "toString":return key;
                case "getOriginal":return proxy;
                case "isValidInput":{Object value=call(args[0],"getIngredient");return value instanceof ItemStack item&&(recipe.acceptsInput(item)||recipe.fuels().stream().anyMatch(f->matches(f.stack(),item)));}
                case "isOutput":{Object value=call(args[0],"getIngredient");return value instanceof ItemStack item&&matches(recipe.result(),item);}
                default:return fallback(proxy,method,args);
            }
        }
    }
    private static final class Category extends Adapter {
        private final Object background,arrowBack,arrowFront,icon;
        private final Map<Integer,Object> arrows=new HashMap<>();
        final Source source;
        final boolean hasFuel;
        final int inputCount;
        Category(ClassLoader cl,Source source)throws Exception{
            super(cl);this.source=source;this.hasFuel=source.recipes().stream().anyMatch(x->!x.fuels().isEmpty());
            inputCount=source.recipes().stream().mapToInt(x->x.consumedInputs().size()).max().orElse(1);
            background=make("client.DrawableBlank",132,inputCount>1?73:55);
            String atlas="/assets/tmb/textures/gui/gui_vanilla.png";
            arrowBack=make("client.DrawableTexture",atlas,24,133,24,16,0,0,0,0,24,16);
            arrowFront=make("client.DrawableTexture",atlas,82,128,24,16,0,0,0,0,24,16);
            icon=make("client.DrawableIngredient",source.tower().copy(),staticField("api.ItemStackIngredientRenderer","INSTANCE"));
        }
        private Recipe row(Object translator){return ((Translator)Proxy.getInvocationHandler(translator)).recipe;}
        @SuppressWarnings("unchecked") private void ingredients(Recipe row,List<?> slots)throws Exception{
            var consumed=row.consumedInputs();
            for(int i=0;i<inputCount;i++)set((List<Object>)slots,i,i<consumed.size()?consumed.get(i):List.of());
            if(hasFuel)set((List<Object>)slots,inputCount,row.fuels().stream().map(Fuel::stack).toList());
            set((List<Object>)slots,inputCount+(hasFuel?1:0),List.of(row.result()));
        }
        private void set(List<Object> slots,int i,List<ItemStack> stacks)throws Exception{
            while(slots.size()<=i)slots.add(make("util.IngredientList"));
            Object array=Array.newInstance(cls("api.ingredient.ITypedIngredient"),stacks.size());
            for(int n=0;n<stacks.size();n++)Array.set(array,n,typed(stacks.get(n)));
            call(slots.get(i),"add",array);
        }
        private Object layout()throws Exception{
            Object builder=make("RecipeLayoutBuilder"), item=staticField("api.VanillaTypes","ITEM_STACK");
            int outputIndex=inputCount+(hasFuel?1:0);
            for(int i=0;i<=outputIndex;i++){
                boolean output=i==outputIndex,fuel=hasFuel&&i==inputCount;
                Object slot=call(builder,output?"addOutputSlot":"addInputSlot",i,item);
                int x=inputCount>1?output?97:fuel?24:13+(i%2)*22:output?97:17;
                int y=inputCount>1?output?24:fuel?48:4+(i/2)*22:output||!hasFuel?20:i==0?6:34;
                call(call(slot,"setPosition",x,y),"build");
            }
            return call(builder,"build");
        }
        @Override public Object invoke(Object proxy,Method method,Object[] args)throws Throwable{
            return switch(method.getName()){
                case "getName","getTitleKey" -> source.name();
                case "getNamespace" -> source.owner();
                case "getBackground" -> background;
                case "getIcon" -> icon;
                case "getRecipeLayout" -> layout();
                case "getIngredients" -> {ingredients(row(args[0]),(List<?>)args[3]);yield null;}
                case "drawRecipe" -> {
                    Object gui=call(args[0],"getGuiHelper");
                    int ticks=row(args[1]).ticks(source.ticks());Object arrow=arrows.get(ticks);
                    if(arrow==null){arrow=make("client.DrawableAnimated",arrowFront,ticks,staticField("api.drawable.IDrawableAnimated$StartDirection","LEFT"),false);arrows.put(ticks,arrow);}
                    call(arrowBack,"draw",gui,inputCount>1?60:54,inputCount>1?24:20);call(arrow,"draw",gui,inputCount>1?60:54,inputCount>1?24:20);
                    ingredients(row(args[1]),(List<?>)args[3]);yield null;}
                case "getTooltips" -> {
                    String role=String.valueOf(call(args[1],"getRole"));int y=((Number)call(args[1],"getY")).intValue();
                    Recipe recipe=row(args[0]);
                    if("OUTPUT".equals(role)){
                        List<String> tips=new ArrayList<>();tips.add(source.name()+" — "+recipe.ticks(source.ticks())+" ticks");
                        if(!recipe.note().isBlank())tips.add(recipe.note());
                        yield tips;
                    }
                    if(hasFuel&&y==(inputCount>1?48:34)){
                        List<String> tips=new ArrayList<>(LegacyMachineRecipes.fuelDescriptions(recipe.fuels()));
                        if(recipe.processingTicks()>0&&!recipe.note().isBlank())tips.add(recipe.note());yield tips;
                    }
                    if(!recipe.note().isBlank())yield List.of(recipe.note());
                    yield List.of();}
                default -> fallback(proxy,method,args);
            };
        }
    }
}
