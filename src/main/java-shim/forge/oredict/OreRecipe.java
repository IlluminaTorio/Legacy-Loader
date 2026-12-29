package forge.oredict;

import com.legacybridge.*;
import net.minecraft.src.*;
import java.util.*;

public abstract class OreRecipe implements IRecipe {
    private record Pending(LegacyModContainer owner,IRecipe recipe) {}
    private static final List<Pending> pending=new ArrayList<>();
    protected final ItemStack output;
    private final boolean shaped;
    private final Object[] recipe;
    protected boolean mirrored=true;

    protected OreRecipe(boolean shaped,ItemStack output,Object... args) {
        this.shaped=shaped;
        this.output=output==null?null:output.copy();
        if(shaped && args.length>0 && args[0] instanceof Boolean mirror){
            mirrored=mirror;
            args=Arrays.copyOfRange(args,1,args.length);
            if(args.length==1 && args[0] instanceof Object[] nested && !(nested instanceof String[]))args=nested;
        }
        recipe=args.clone();
        for(int i=0;i<recipe.length;i++) if(recipe[i] instanceof ItemStack s)recipe[i]=s.copy();
    }



    public static List<Object> liveList(List<Object> previous,LegacyModContainer owner) {
        var list=new ArrayList<>(previous);
        if(owner!=null)synchronized(pending){
            for(var p:pending)if(p.owner==owner)list.add(p.recipe);
        }
        return new AbstractList<>(){
            public Object get(int index){return list.get(index);}
            public int size(){return list.size();}
            public Object set(int index,Object object){Object old=list.set(index,object);removePending(old);queue(object);return old;}
            public Object remove(int index){Object old=list.remove(index);removePending(old);modCount++;return old;}
            public void add(int index,Object object){list.add(index,object);queue(object);modCount++;}
            private LegacyModContainer current(){return owner==null?BridgeRuntime.owner(null):owner;}
            private void removePending(Object o){
                if(!(o instanceof IRecipe))return;
                var mod=current();
                synchronized(pending){
                    for(var it=pending.iterator();it.hasNext();){
                        var p=it.next();
                        if(p.owner==mod && p.recipe==o){it.remove();break;}
                    }
                }
            }
            private void queue(Object o){
                if(!(o instanceof IRecipe recipe))return;
                var mod=current();
                if(mod!=null && mod.future!=null)synchronized(pending){pending.add(new Pending(mod,recipe));}
            }
        };
    }

    public static void flush() {
        List<Pending> snapshot;
        synchronized(pending){
            if(pending.isEmpty())return;
            snapshot=List.copyOf(pending);
            pending.clear();
        }
        for(var p:snapshot){
            if(!p.owner.active())continue;
            BridgeRuntime.pushOwner(p.owner);
            try {
                var r=p.recipe;
                if(r.getClass()==ShapedOreRecipe.class || r.getClass()==ShapelessOreRecipe.class){
                    var ore=(OreRecipe)r;
                    Object[] resolved=ore.resolve();
                    if(ore.shaped)BridgeRuntime.registry().addRecipe(p.owner,ore.output,resolved,ore.mirrored);
                    else BridgeRuntime.registry().addShapelessRecipe(p.owner,ore.output,resolved);
                }else if(r.getClass()==ShapedRecipes.class){
                    publishShaped(p.owner,(ShapedRecipes)r);
                }else if(r.getClass()==ShapelessRecipes.class){
                    var items=(List<?>)ModLoader.getPrivateValue(ShapelessRecipes.class,r,"recipeItems");
                    BridgeRuntime.registry().addShapelessRecipe(p.owner,r.getRecipeOutput(),items.toArray());
                }else LegacyRecipeBridge.enqueueFutureCustom(p.owner,r);
            } catch(RuntimeException|LinkageError failure){
                p.owner.status="partial";
                p.owner.skipped.put("source recipe "+p.owner.skipped.size(),failure.toString());
                Logger.warn("[forge] "+p.owner.id+" skipped recipe: "+failure);
            } finally {BridgeRuntime.popOwner();}
        }
    }

    private static void publishShaped(LegacyModContainer owner,ShapedRecipes r){

        int w=(Integer)ModLoader.getPrivateValue(ShapedRecipes.class,r,"recipeWidth");
        int h=(Integer)ModLoader.getPrivateValue(ShapedRecipes.class,r,"recipeHeight");
        var items=(ItemStack[])ModLoader.getPrivateValue(ShapedRecipes.class,r,"recipeItems");
        if(w<1 || h<1 || w>3 || h>3 || items.length!=w*h)
            throw new IllegalArgumentException("Invalid ShapedRecipes grid");
        String[] rows=new String[h];
        var args=new ArrayList<Object>();
        args.add(rows);
        for(int y=0;y<h;y++){
            var row=new StringBuilder();
            for(int x=0;x<w;x++){
                int i=x+y*w;
                char key=(char)('a'+i);
                if(items[i]==null)row.append(' ');
                else {row.append(key);args.add(key);args.add(items[i]);}
            }
            rows[y]=row.toString();
        }
        BridgeRuntime.registry().addRecipe(owner,r.getRecipeOutput(),args.toArray());
    }
    private Object[] resolve() {
        Object[] out=recipe.clone();
        int i=0;
        if(shaped){
            if(out.length>0 && out[0] instanceof String[])i++;
            else while(i<out.length && out[i] instanceof String)i++;
            i++;
        }
        for(;i<out.length;i+=shaped?2:1)if(out[i] instanceof String ore){
            var stacks=OreDictionary.getOres(ore);
            if(stacks.isEmpty())throw new IllegalArgumentException("Unregistered ore "+ore);
            out[i]=new ArrayList<>(stacks);
        }
        return out;
    }
    private static boolean accepts(Object expected,ItemStack actual) {
        if(expected==null||actual==null)return expected==actual;
        if(expected instanceof Collection<?> values){for(Object x:values)if(accepts(x,actual))return true;return false;}
        if(expected instanceof Item i)return actual.getItem()==i;
        if(expected instanceof Block b)return actual.itemID==b.legacyId;
        if(!(expected instanceof ItemStack s) || s.itemID!=actual.itemID)return false;
        if(s.originalRecipeItem()!=null && actual.originalRecipeItem()!=null && s.originalRecipeItem()!=actual.originalRecipeItem())return false;
        return s.itemDamage<0 || s.itemDamage==32767 || s.itemDamage==actual.itemDamage;
    }
    public boolean matches(InventoryCrafting grid) {
        Object[] data;
        try{data=resolve();}catch(IllegalArgumentException unknown){return false;}
        if(!shaped){
            return LegacyShapelessMatcher.matches(Arrays.asList(data), grid.getSizeInventory(),
                    grid::getStackInSlot, OreRecipe::accepts);
        }
        List<String> rows=new ArrayList<>();int at=0;
        if(data.length>0 && data[0] instanceof String[] a){rows.addAll(Arrays.asList(a));at++;}
        else while(at<data.length && data[at] instanceof String row){rows.add(row);at++;}
        if(rows.isEmpty())return false;
        Map<Object,Object> keys=new HashMap<>();
        for(;at+1<data.length;at+=2)keys.put(data[at],data[at+1]);
        int w=rows.get(0).length(),h=rows.size();
        for(int dx=0;dx<=grid.getWidth()-w;dx++)for(int dy=0;dy<=grid.getHeight()-h;dy++)for(int mirror=0;mirror<=(mirrored?1:0);mirror++){
            boolean match=true;
            for(int y=0;y<grid.getHeight() && match;y++)for(int x=0;x<grid.getWidth();x++){
                int sx=x-dx,sy=y-dy;
                char key=sx<0||sy<0||sx>=w||sy>=h?' ':rows.get(sy).charAt(mirror==0?sx:w-sx-1);
                if((key!=' '&&!keys.containsKey(key))||!accepts(keys.get(key),grid.getStackInRowAndColumn(x,y))){match=false;break;}
            }
            if(match)return true;
        }
        return false;
    }
    public ItemStack getRecipeOutput(){return output;}
    public ItemStack getCraftingResult(InventoryCrafting grid){return output.copy();}
    public int getRecipeSize(){
        if(!shaped || recipe.length==0)return recipe.length;
        if(recipe[0] instanceof String[] a)return a.length==0?0:a.length*a[0].length();
        int size=0;for(Object o:recipe){if(!(o instanceof String row))break;size+=row.length();}
        return size;
    }
}
