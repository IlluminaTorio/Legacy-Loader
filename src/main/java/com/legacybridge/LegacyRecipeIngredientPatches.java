package com.legacybridge;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.collection.NamespaceID;





public final class LegacyRecipeIngredientPatches {
    private LegacyRecipeIngredientPatches() {}
    private static final String EXAMPLE="/legacybridge/recipe-bridges.example.json";
    private static final int MAX_ACCEPT=16,MAX_FINITE=32;
    private static final String NS="[a-z0-9_.-]+:[a-z0-9_./-]+";
    private static final String RECIPE_KEY="[a-z0-9_.:/-]+";
    private record StackKey(String id,int meta) {
        Item physical(){
            try {
                int colon=id.indexOf(':');var key=new NamespaceID(id.substring(0,colon),id.substring(colon+1));Item i=Item.itemsMap.get(key);
                return i!=null&&i.namespaceID!=null&&id.equals(i.namespaceID.toString())
                        &&i.id>=0&&i.id<Item.itemsList.length&&Item.itemsList[i.id]==i?i:null;
            }catch(RuntimeException invalid){return null;}
        }
        boolean matches(ItemStack stack){
            return stack!=null&&stack.getItem()!=null&&stack.getMetadata()==meta
                    &&id.equals(stack.getItem().namespaceID.toString());
        }
    }
    private record Rule(String id,String owner,String recipe,StackKey output,StackKey input,StackKey wildcard,List<StackKey> finite,List<StackKey> accept) {}


    public interface InputOwner { void legacybridge$setInput(Object detachedInput); }
    private static volatile List<Rule> rules=List.of();
    private static boolean initialized=false;
    private static final Set<String> warned=new HashSet<>();
    private static final Set<String> activeRules=new LinkedHashSet<>();


    public static synchronized void refresh() {
        if(initialized||Registries.RECIPES==null)return;
        initialized=true;
        try {
            Path folder=FabricPaths.gameDir().resolve("config/legacybridge");Path file=folder.resolve(LegacyRecipeBridgeDocuments.FILE);
            if(!Files.exists(file,LinkOption.NOFOLLOW_LINKS)){
                Files.createDirectories(folder);
                try(InputStream template=LegacyRecipeIngredientPatches.class.getResourceAsStream(EXAMPLE)){
                    if(template!=null)try{Files.copy(template,file);}catch(FileAlreadyExistsException ignored){}
                }
            }




            var rows=LegacyRecipeBridgeDocuments.read(folder);
            List<Rule> parsed=new ArrayList<>(rows.size());Set<String> ids=new HashSet<>();
            for(JsonElement value:rows){
                JsonObject row=value.getAsJsonObject();
                requireKeys(row,Set.of("id","owner","output","accept"),Set.of("recipe","input","finite","wildcard"));
                if((row.has("input")?1:0)+(row.has("finite")?1:0)+(row.has("wildcard")?1:0)!=1)throw new IllegalArgumentException("exactly one literal, finite choice or singleton wildcard selector required");
                String ruleId=token(row,"id","[a-z0-9_.-]{1,64}");
                if(!ids.add(ruleId))throw new IllegalArgumentException("duplicate rule "+ruleId);
                String owner=token(row,"owner","[a-z0-9_.-]{1,64}");
                String recipe=row.has("recipe")?token(row,"recipe",RECIPE_KEY):null;
                if(recipe!=null&&!owner.equals(ownerOf(recipe)))throw new IllegalArgumentException("recipe owner mismatch "+ruleId);
                var output=stackKey(row.getAsJsonObject("output"));StackKey input=row.has("input")?stackKey(row.getAsJsonObject("input")):null;
                StackKey wildcard=row.has("wildcard")?stackKey(row.getAsJsonObject("wildcard"),true):null;



                if(wildcard!=null&&(recipe==null||wildcard.meta!=-1||overlaps(wildcard,output)))
                    throw new IllegalArgumentException("invalid singleton wildcard selector "+ruleId);
                List<StackKey> finite=List.of();
                if(row.has("finite")){
                    JsonArray originals=row.getAsJsonArray("finite");
                    if(originals.size()<2||originals.size()>MAX_FINITE)throw new IllegalArgumentException("invalid finite selector "+ruleId);
                    LinkedHashSet<StackKey> exact=new LinkedHashSet<>();
                    for(var entry:originals){
                        StackKey key=stackKey(entry.getAsJsonObject(),true);
                        if(exact.stream().anyMatch(old->overlaps(old,key))||overlaps(key,output))throw new IllegalArgumentException("duplicate or output in finite selector "+ruleId);
                        exact.add(key);
                    }
                    finite=List.copyOf(exact);
                }
                JsonArray accepts=row.getAsJsonArray("accept");if(accepts.size()==0||accepts.size()>MAX_ACCEPT)throw new IllegalArgumentException("invalid alternative count "+ruleId);
                LinkedHashSet<StackKey> choice=new LinkedHashSet<>();
                for(var entry:accepts){
                    var key=stackKey(entry.getAsJsonObject());
                    if(overlaps(key,input)||overlaps(key,wildcard)||overlaps(key,output)||finite.stream().anyMatch(old->overlaps(old,key)))throw new IllegalArgumentException("redundant/cyclic rule "+ruleId);
                    if(!choice.add(key))throw new IllegalArgumentException("duplicate alternative "+ruleId);
                }
                if(overlaps(output,input))throw new IllegalArgumentException("self-conversion rule "+ruleId);
                parsed.add(new Rule(ruleId,owner,recipe,output,input,wildcard,finite,List.copyOf(choice)));
            }

            rules=List.copyOf(parsed);
        }catch(IOException|RuntimeException failure){
            rules=List.of();Logger.warn("[recipe-bridges] configuration rejected: "+failure.getMessage());return;
        }
        if(rules.isEmpty())return;
        int changed=0;
        for(String namespace:new ArrayList<>(Registries.RECIPES.keySet())) {
            var ns=Registries.RECIPES.getItem(namespace);if(ns==null)continue;
            for(String group:new ArrayList<>(ns.keySet())){
                var recipes=ns.getItem(group);if(recipes==null)continue;
                for(String leaf:new ArrayList<>(recipes.keySet())){
                    Object value=recipes.getItem(leaf);
                    if(value instanceof RecipeEntryBase<?,?,?> recipe){
                        String key=leaf.indexOf(':')>=0?leaf:namespace+":"+group+"/"+leaf;
                        changed+=apply(key,recipe);
                    }
                }
            }
        }
        if(changed>0)invalidate();
        for(Rule r:rules)if(!activeRules.contains(r.id))Logger.info("[recipe-bridges] inactive "+r.id+" (recipe or exact ingredient absent)");
        Logger.info("[recipe-bridges] active rules "+activeRules.size()+"/"+rules.size()+", changed ingredient slots "+changed);
    }




    public static synchronized void sourceRecipeRegistered(String key,RecipeEntryBase<?,?,?> recipe) {
        if(!initialized||rules.isEmpty())return;
        if(apply(key,recipe)>0)invalidate();
    }
    private static void invalidate(){
        Registries.RECIPES.invalidateCaches();
        LegacyCraftingChoices.invalidateIngredientCache();
    }
    public static synchronized Set<String> activeRuleIds(){return Set.copyOf(activeRules);}

    private static String ownerOf(String recipe) {int colon=recipe==null?-1:recipe.indexOf(':');return colon<=0?"":recipe.substring(0,colon);}
    private static int apply(String key,RecipeEntryBase<?,?,?> recipe){
        if(recipe==null||key==null)return 0;


        Class<?> type=recipe.getClass();
        if(type!=RecipeEntryCraftingShaped.class&&type!=RecipeEntryCraftingShapeless.class)return 0;
        if(!(recipe.getOutput() instanceof ItemStack output))return 0;
        List<Rule> matching=new ArrayList<>();String owner=ownerOf(key);
        for(Rule r:rules)if(r.owner.equals(owner)&&(r.recipe==null||r.recipe.equals(key))&&r.output.matches(output))matching.add(r);
        if(matching.isEmpty())return 0;
        Object original=recipe.getInput();boolean shaped=original instanceof RecipeSymbol[];
        Object detached;List<RecipeSymbol> inputs;
        if(shaped)inputs=new ArrayList<>(Arrays.asList((RecipeSymbol[])original));
        else if(original instanceof List<?> list){inputs=new ArrayList<>();for(Object o:list){if(!(o instanceof RecipeSymbol s))return 0;inputs.add(s);}}
        else return 0;
        int changed=0;
        IdentityHashMap<RecipeSymbol,RecipeSymbol> transformed=new IdentityHashMap<>();
        for(int i=0;i<inputs.size();i++){
            RecipeSymbol s=inputs.get(i);if(s==null)continue;
            RecipeSymbol replacement=transformed.get(s);
            if(replacement==null){replacement=rewrite(s,matching,shaped);transformed.put(s,replacement);}
            if(replacement!=s){inputs.set(i,replacement);changed++;}
        }
        if(changed==0)return 0;
        detached=shaped?inputs.toArray(RecipeSymbol[]::new):inputs;
        ((InputOwner)recipe).legacybridge$setInput(detached);
        Logger.info("[recipe-bridges] "+key+" added choices to "+changed+" ingredient slot(s) without changing output");
        return changed;
    }

    private static boolean overlaps(StackKey a,StackKey b){
        return a!=null&&b!=null&&a.id.equals(b.id)&&(a.meta==b.meta||a.meta==-1||b.meta==-1);
    }
    private static boolean plain(ItemStack stack){
        if(stack==null||stack.getData()==null||!stack.getData().getValue().isEmpty())return false;
        Item item=stack.getItem();return item!=null&&!item.hasContainerItem()&&item.getMaxDamage()<=0;
    }
    private static boolean exactFinite(List<StackKey> expected,List<ItemStack> raw,RecipeSymbol source){


        if(expected.isEmpty()||raw==null||raw.size()!=expected.size()||source.getAmount()!=1)return false;
        Set<StackKey> unseen=new HashSet<>(expected);
        for(ItemStack item:raw){
            if(!plain(item)||item.stackSize!=1||!LegacyIngredientAlternatives.validChoice(item,1))return false;
            StackKey identity=new StackKey(item.getItem().namespaceID.toString(),item.getMetadata());
            if(!unseen.remove(identity)||identity.physical()!=item.getItem())return false;
        }


        return unseen.isEmpty();
    }
    private static RecipeSymbol rewrite(RecipeSymbol source,List<Rule> matching,boolean shaped){
        if(source.getClass()!=RecipeSymbol.class||source.getItemGroup()!=null||source.getStack()==null||
                source.getAmount()<1||source.getAmount()>64||(shaped&&source.getSymbol()==0))return source;
        ItemStack original=source.getStack();
        List<ItemStack> authored=LegacyIngredientAlternatives.rawChoices(source);
        boolean singletonWildcard=false;
        if(authored==null){
            if(!plain(original)||source.resolve().size()!=1)return source;
            if(original.getMetadata()<0){



                singletonWildcard=original.getMetadata()==-1&&original.stackSize==1&&source.getAmount()==1
                        &&LegacyIngredientAlternatives.validChoice(original,1)
                        &&LegacyIngredientAlternatives.same(original,source.resolve().get(0));
                if(!singletonWildcard)return source;
            }
        }else{
            if(authored.isEmpty()||!LegacyIngredientAlternatives.same(original,authored.get(0)))return source;
            if(authored.size()==1){
                singletonWildcard=plain(original)&&original.getMetadata()==-1&&original.stackSize==1
                        &&source.getAmount()==1&&LegacyIngredientAlternatives.validChoice(original,1)
                        &&source.resolve().size()==1&&LegacyIngredientAlternatives.same(original,source.resolve().get(0));
                if(!singletonWildcard)return source;
            }
        }
        List<ItemStack> choices=new ArrayList<>();
        if(authored==null)choices.add(original.copy());else choices.addAll(authored);
        int originalCount=choices.size();
        for(Rule r:matching){
            if(r.output.physical()==null)continue;
            if(singletonWildcard){
                if(r.wildcard==null||!r.wildcard.matches(original)||r.wildcard.physical()!=original.getItem())continue;
            }else if(authored==null){if(r.input==null||!r.input.matches(original)||r.input.physical()!=original.getItem())continue;}
            else if(r.input!=null||r.wildcard!=null||!exactFinite(r.finite,authored,source))continue;
            for(StackKey alt:r.accept){
                Item actual=alt.physical();
                if(actual==null||actual.hasContainerItem()||actual.getMaxDamage()>0){
                    if(warned.add(r.id+":"+alt.id))Logger.info("[recipe-bridges] exact alternative inactive "+r.id+": "+alt.id);continue;
                }
                ItemStack candidate=new ItemStack(actual,original.stackSize,alt.meta);


                if(!alt.matches(candidate)||candidate.stackSize!=original.stackSize||!LegacyIngredientAlternatives.validChoice(candidate,source.getAmount()))continue;
                if(choices.size()>=LegacyIngredientAlternatives.MAX_CHOICES)break;
                if(choices.stream().noneMatch(s->LegacyIngredientAlternatives.same(s,candidate))){choices.add(candidate);activeRules.add(r.id);}
            }
        }
        return choices.size()==originalCount?source:LegacyIngredientAlternatives.create(source.getSymbol(),choices,source.getAmount());
    }

    private static StackKey stackKey(JsonObject o){return stackKey(o,false);}
    private static StackKey stackKey(JsonObject o,boolean allowSourceWildcard){
        requireKeys(o,Set.of("item","meta"),Set.of());int meta=integer(o,"meta");
        if(meta<(allowSourceWildcard?-1:0)||meta>65535)throw new IllegalArgumentException("exact metadata required");
        return new StackKey(token(o,"item",NS),meta);
    }
    private static void requireKeys(JsonObject o,Set<String> required,Set<String> optional){
        if(!o.keySet().containsAll(required))throw new IllegalArgumentException("missing required recipe patch fields");
        for(String key:o.keySet())if(!required.contains(key)&&!optional.contains(key))throw new IllegalArgumentException("unknown recipe patch field "+key);
    }
    private static String token(JsonObject o,String key,String pattern){
        JsonElement e=o.get(key);if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isString())throw new IllegalArgumentException(key+" must be a string");
        String s=e.getAsString();if(s.length()>192||!s.matches(pattern)||s.contains(".."))throw new IllegalArgumentException("invalid "+key);return s;
    }
    private static int integer(JsonObject o,String key){
        JsonElement e=o.get(key);if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException(key+" must be an integer");
        try{return e.getAsBigDecimal().intValueExact();}catch(ArithmeticException invalid){throw new IllegalArgumentException("invalid integer "+key);}
    }
}
