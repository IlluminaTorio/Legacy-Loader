package com.legacybridge.bridge;

import com.legacybridge.*;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.collection.NamespaceID;
import net.fabricmc.loader.api.FabricLoader;
import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.lang.reflect.Method;
import java.security.*;



public final class LegacyIndustryMaceratorBridge {
    private static final String INDUSTRY="a8a665db681ae591faa8dd309a84d73d93420e07c7c93c8982694a597ef79f85";
    private static final String BETA="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final String NATIVE="bd66a2327bd6566545f93a32826d555320f8da6f74f8b15e1855f3a28f57e317";
    private static final String TABLE="baboon.industry.recipe.RecipesMacerator";
    public record RuleKey(String input,String target,String output,int count) {
        public RuleKey {
            for(String key:List.of(input,target,output))if(key.length()>128||!key.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid machine recipe identity");
            if(count!=1&&count!=2)throw new IllegalArgumentException("Invalid machine recipe yield");
        }
    }
    private record Rule(Item input,Item targetInput,Item output,int count,Item donorDust,java.util.function.Supplier<ItemStack> donor) {
        RuleKey key(){return new RuleKey(input.namespaceID.toString(),targetInput.namespaceID.toString(),output.namespaceID.toString(),count);}
        boolean donorExact(){try{return exact(donor.get(),donorDust,count);}catch(RuntimeException|LinkageError failure){return false;}}

    }
    private static volatile List<Rule> rules;
    private static volatile Boolean enabled;
    private static volatile Boolean industrySource;
    private static volatile boolean tableInitialized;
    private static final ClassValue<Method> TABLE_GETTER=new ClassValue<>(){
        protected Method computeValue(Class<?> type){
            try{return type.getMethod("getRecipeList");}
            catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
        }
    };
    private LegacyIndustryMaceratorBridge(){}
    private static boolean hash(Path file,String expected){
        try(InputStream in=Files.newInputStream(file)){
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];
            for(int n;(n=in.read(b))!=-1;)digest.update(b,0,n);
            return expected.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(IOException|GeneralSecurityException ex){return false;}
    }
    public static boolean locallyEnabled(){
        Boolean cached=enabled;if(cached!=null)return cached;
        synchronized(LegacyIndustryMaceratorBridge.class){
            if(enabled!=null)return enabled;
            Path path=FabricPaths.gameDir().resolve("config/legacybridge/machine-bridges.properties");
            try{
                if(!Files.exists(path,LinkOption.NOFOLLOW_LINKS))return enabled=false;
                if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))return enabled=false;
                try(InputStream in=Files.newInputStream(path,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
                    byte[] data=in.readNBytes(257);
                    if(data.length>256)return enabled=false;
                    return enabled="ic2-to-industry-copper-tin=true".equals(new String(data,java.nio.charset.StandardCharsets.UTF_8).trim());
                }
            }catch(IOException ex){Logger.warn("[machine-bridges] configuration unavailable: "+ex);return enabled=false;}
        }
    }
    private static boolean registered(Item item){
        return item!=null&&item.namespaceID!=null&&item.id>=0&&item.id<Item.itemsList.length
                &&Item.itemsList[item.id]==item&&Item.itemsMap.get(item.namespaceID)==item;
    }
    private static Item item(String id){
        int colon=id.indexOf(':');Item found=Item.itemsMap.get(new NamespaceID(id.substring(0,colon),id.substring(colon+1)));
        return registered(found)&&id.equals(found.namespaceID.toString())?found:null;
    }
    private static boolean plain(ItemStack stack){
        return stack!=null&&stack.stackSize>0&&stack.getMetadata()==0&&stack.getData()!=null&&stack.getData().getValue().isEmpty()
                &&registered(stack.getItem())&&!stack.getItem().hasContainerItem()&&stack.getItem().getMaxDamage()<=0;
    }
    private static boolean exact(ItemStack out,Item type,int count){
        return type!=null&&plain(out)&&out.getItem()==type&&out.stackSize==count;
    }

    public static void markTableReady(){tableInitialized=true;}
    public static boolean tableReady(){return tableInitialized;}
    @SuppressWarnings("unchecked")
    public static Map<Integer,ItemStack> table(Object recipes){
        if(recipes==null||!TABLE.equals(recipes.getClass().getName()))throw new IllegalArgumentException("Unrelated machine table");
        try{return (Map<Integer,ItemStack>)TABLE_GETTER.get(recipes.getClass()).invoke(recipes);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Industry source table unavailable",ex);}
    }
    public static boolean contains(Map<Integer,ItemStack> table,ItemStack input){
        return table.containsKey(input.getItem().id)||alternative(table,input)!=null;
    }
    public static ItemStack result(Object recipes,ItemStack input){
        Map<Integer,ItemStack> table=table(recipes);int id=input.getItem().id;

        if(table.containsKey(id))return table.get(id);
        return alternative(table,input);
    }
    private static ItemStack alternative(Map<Integer,ItemStack> table,ItemStack input){
        if(!locallyEnabled())return null;
        return verifiedAlternative(table,input);
    }
    private static ItemStack verifiedAlternative(Map<Integer,ItemStack> table,ItemStack input){
        if(!plain(input)||table.containsKey(input.getItem().id))return null;
        for(Rule rule:rules())if(input.getItem()==rule.input){
            ItemStack authored=table.get(rule.targetInput.id);
            return exact(authored,rule.output,rule.count)&&rule.donorExact()?authored.copy():null;
        }
        return null;
    }


    public static List<ItemStack> alternativesFor(Map<Integer,ItemStack> table,Item authoredInput,Set<RuleKey> authority){
        if(authority.isEmpty())return List.of();
        var out=new ArrayList<ItemStack>();
        for(Rule rule:rules())if(rule.targetInput==authoredInput){
            ItemStack physical=new ItemStack(rule.input,1,0);
            if(authority.contains(rule.key())&&verifiedAlternative(table,physical)!=null)out.add(physical);
        }
        return List.copyOf(out);
    }


    public static Set<RuleKey> authoritativeKeys(){
        if(!locallyEnabled()||!industryExact())return Set.of();
        try{
            var rules=rules();



            var type=Class.forName(TABLE);var field=type.getDeclaredField("recipeList");field.setAccessible(true);
            if(!(field.get(null) instanceof Map<?,?> raw))return Set.of();
            var map=new HashMap<Integer,ItemStack>();
            if(raw.isEmpty()&&!tableReady()){
                Class<?> blocks=Class.forName("baboon.industry.block.IndustryBlocks"),items=Class.forName("baboon.industry.item.IndustryItems");
                for(var row:LegacyDeclarativeMachineTable.read(type,blocks,items,null))map.put(row.input().id,row.output().copy());
            }else for(var entry:raw.entrySet())if(entry.getKey() instanceof Integer id){
                if(entry.getValue()==null)map.put(id,null);
                else if(entry.getValue() instanceof ItemStack value)map.put(id,value);
            }
            var active=new LinkedHashSet<RuleKey>();
            for(Rule rule:rules)if(verifiedAlternative(map,new ItemStack(rule.input,1,0))!=null)active.add(rule.key());
            return Collections.unmodifiableSet(active);
        }catch(Exception|LinkageError failure){return Set.of();}
    }
    public static boolean eligible(){return industryExact()&&!rules().isEmpty();}
    private static boolean industryExact(){
        Boolean cached=industrySource;if(cached!=null)return cached;
        return industrySource=LegacyBTA73Bridge.sourceArchiveMatches("industry",INDUSTRY);
    }


    public static boolean outputAllowed(boolean original,Object recipes,ItemStack input,ItemStack output){
        if(!original||input==null||output==null||!locallyEnabled())return original;
        Map<Integer,ItemStack> table=table(recipes);
        if(table.containsKey(input.getItem().id))return original;
        ItemStack result=verifiedAlternative(table,input);
        return result!=null&&plain(output)&&output.getItem()==result.getItem();
    }
    private static List<Rule> rules(){
        List<Rule> cached=rules;if(cached!=null)return cached;
        synchronized(LegacyIndustryMaceratorBridge.class){
            if(rules!=null)return rules;
            if(!industryExact())return List.of();
            try{
                var beta=BridgeRuntime.ownerOfClass("mod_IC2");
                boolean old=beta!=null&&beta.active()&&hash(beta.jar.toPath(),BETA);
                var nativeOwner=FabricLoader.getInstance().getModContainer("ic2");
                boolean modern=nativeOwner.isPresent()&&nativeOwner.get().getOrigin().getKind()==net.fabricmc.loader.api.metadata.ModOrigin.Kind.PATH
                        &&nativeOwner.get().getOrigin().getPaths().size()==1&&hash(nativeOwner.get().getOrigin().getPaths().get(0),NATIVE);
                if(old==modern)return rules=List.of();
                var result=new ArrayList<Rule>();
                for(String metal:List.of("Copper","Tin")){
                    String lower=metal.toLowerCase(Locale.ROOT);
                    Item targetOre=item("industry:item/ore.raw."+lower),targetIngot=item("industry:item/ingot."+lower),targetDust=item("industry:item/dust."+lower);
                    if(targetOre==null||targetIngot==null||targetDust==null)return List.of();
                    if(old){
                        Class<?> mod=Class.forName("mod_IC2",false,beta.classLoader);
                        Class<?> machine=Class.forName("ic2.TileEntityMacerator",false,beta.classLoader);
                        Object tile=machine.getConstructor().newInstance();
                        Method query=machine.getMethod("getResultFor",net.minecraft.src.ItemStack.class);
                        Item donorDust=betaItem(mod.getField("itemDust"+metal).get(null));
                        Item donorIngot=betaItem(mod.getField("itemIngot"+metal).get(null));
                        Item donorOre=betaItem(mod.getField("blockOre"+metal).get(null));
                        for(Item source:new Item[]{donorOre,donorIngot}){
                            int count=source==donorOre?2:1;
                            if(source==null||donorDust==null)return List.of();
                            var physical=new ItemStack(source,1,0);
                            java.util.function.Supplier<ItemStack> proof=()->{
                                BridgeRuntime.pushOwner(beta);
                                try{
                                    Object answer=query.invoke(tile,net.minecraft.src.ItemStack.of(new ItemStack(source,1,0)));
                                    return answer instanceof net.minecraft.src.ItemStack stack?stack.toCore():null;
                                }catch(ReflectiveOperationException ex){return null;}
                                finally{BridgeRuntime.popOwner();}
                            };
                            if(!exact(proof.get(),donorDust,count))return List.of();
                            result.add(new Rule(source,count==2?targetOre:targetIngot,targetDust,count,donorDust,proof));
                        }
                    }else{
                        Class<?> items=Class.forName("ic2.IC2Items"),blocks=Class.forName("ic2.IC2Blocks"),machine=Class.forName("ic2.tileentity.TileEntityMacerator");
                        Object tile=machine.getConstructor().newInstance();
                        Method query=machine.getMethod("getResultFor",ItemStack.class);
                        Item donorDust=(Item)items.getField("dust"+metal).get(null);
                        var donorInputs=new ArrayList<Item>();
                        donorInputs.add((Item)items.getField("raw"+metal).get(null));
                        for(String suffix:List.of("","Basalt","Limestone","Granite","Permafrost"))donorInputs.add(((Block<?>)blocks.getField("ore"+metal+suffix).get(null)).asItem());
                        donorInputs.add((Item)items.getField("ingot"+metal).get(null));
                        for(int i=0;i<donorInputs.size();i++){
                            Item source=donorInputs.get(i);int count=i==donorInputs.size()-1?1:2;
                            if(!registered(source)||!registered(donorDust))return List.of();
                            java.util.function.Supplier<ItemStack> proof=()->{
                                try{return (ItemStack)query.invoke(tile,new ItemStack(source,1,0));}
                                catch(ReflectiveOperationException ex){return null;}
                            };
                            if(!exact(proof.get(),donorDust,count))return List.of();
                            result.add(new Rule(source,count==2?targetOre:targetIngot,targetDust,count,donorDust,proof));
                        }
                    }
                }
                Set<Item> unique=Collections.newSetFromMap(new IdentityHashMap<>());
                for(Rule rule:result)if(!registered(rule.input)||!rule.input.namespaceID.namespace().equals("ic2")||!unique.add(rule.input))return List.of();
                Logger.info("[machine-bridges] authenticated IC2 to Industry copper/tin selectors="+result.size());
                return rules=List.copyOf(result);
            }catch(Exception|LinkageError failure){
                Logger.warn("[machine-bridges] original donor verification unavailable: "+failure);return List.of();
            }
        }
    }
    private static Item betaItem(Object value){
        if(value instanceof net.minecraft.src.Item old)return old.toCore();
        if(value instanceof net.minecraft.src.Block old){
            for(var p:LegacyContentRegistry.blocks())if("ic2".equals(p.modId)&&p.shimBlock==old&&p.registered&&p.btaBlock instanceof Block<?> b)return b.asItem();
        }
        return null;
    }
}
