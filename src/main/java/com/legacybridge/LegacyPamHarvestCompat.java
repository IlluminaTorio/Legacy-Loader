package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.zip.ZipFile;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.Items;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

                                                                                           
public final class LegacyPamHarvestCompat {
    private static final String ORIGINAL_MOD="44e91e05069be2514c1c329cdb361e8a2e2fcb15f05e97a7b23731e42f6e3897";
    private static final String ORIGINAL_CROP="ac41d85c4ebb99a44b10bd6e07a31c90287e2b4bd83faecb9b55d9c175572863";
    private static final String ORIGINAL_GRASS="264b89a3967287f1d6332863669ae6f3fb15f11e9053507100baee06d8dae39c";
    private static volatile Item[] originalSeeds;
    private static final Map<Object,Boolean> checked=new IdentityHashMap<>();
    private LegacyPamHarvestCompat(){}
    private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
        var entry=zip.getEntry(path);if(entry==null)return false;
        try(var in=zip.getInputStream(entry)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
    }
    private static synchronized boolean original(Object crop) {
        Class<?> type=crop.getClass();
        if(!"BlockPamCrops".equals(type.getName()))return false;
        Boolean cached=checked.get(crop);if(cached!=null)return cached;
        var pending=LegacyContentRegistry.blockOf(crop);
        if(pending==null||!pending.registered)return false;
        boolean exact=false;
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!c.entryClasses.contains("mod_Pamfood")||c.classLoader!=type.getClassLoader()||!c.id.equals(pending.modId))continue;
            try(var zip=new ZipFile(c.jar)) {
                String root=c.classRoot==null?"":c.classRoot;
                if(hash(zip,root+"mod_Pamfood.class",ORIGINAL_MOD)&&hash(zip,root+"BlockPamCrops.class",ORIGINAL_CROP)){
                    Object[] plants=(Object[])Class.forName("mod_Pamfood",false,c.classLoader).getField("plantables").get(null);
                    if(plants!=null&&plants.length==16)for(Object p:plants)if(p==crop){exact=true;break;}
                    if(exact)break;
                }
            }catch(Exception|LinkageError ignored){}
        }
        checked.put(crop,exact);return exact;
    }
                                                                                 
                                                                                                    
    private static synchronized Item[] seeds() {
        if(originalSeeds!=null)return originalSeeds;
        for(var c:LegacyModManager.loaded()) {
            if(!c.active()||!c.entryClasses.contains("mod_Pamfood"))continue;
            try(var zip=new ZipFile(c.jar)) {
                String root=c.classRoot==null?"":c.classRoot;
                if(!hash(zip,root+"mod_Pamfood.class",ORIGINAL_MOD)||!hash(zip,root+"ru.class",ORIGINAL_GRASS))continue;
                Class<?> mod=Class.forName("mod_Pamfood",false,c.classLoader);
                Object[] source=(Object[])mod.getField("seeds").get(null);
                if(source==null||source.length!=16)continue;
                Item[] resolved=new Item[16];boolean good=true;
                for(int n=0;n<16;n++) {
                    var entry=LegacyContentRegistry.itemOf(source[n]);
                    if(entry==null||!entry.registered||!c.id.equals(entry.modId)||!(entry.btaItem instanceof Item it)){good=false;break;}
                    resolved[n]=it;
                }
                if(good){originalSeeds=resolved;return resolved;}
            }catch(Exception|LinkageError ignored){}
        }
        return null;
    }
    public static ItemStack[] grassDrops(BlockLogic logic,World world,EnumDropCause cause) {
        if(world==null||logic==null||cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH||
                (logic.id()!=Blocks.TALLGRASS.id()&&logic.id()!=Blocks.TALLGRASS_FERN.id()))return null;
        Item[] seeds=seeds();if(seeds==null)return null;
        if(world.rand.nextInt(136)==0)return new ItemStack[]{new ItemStack(Items.SEEDS_WHEAT,1,0)};
        for(int n=0;n<seeds.length;n++)if(world.rand.nextInt(136)==n+1)return new ItemStack[]{new ItemStack(seeds[n],1,0)};
        return new ItemStack[0];
    }
                                                                                        
                                                                              
    public static Boolean fertilize(Object crop,ItemStack stack,Player player,World world,TilePosc pos){
        if(crop==null||!original(crop))return null;
        var pending=LegacyContentRegistry.blockOf(crop);
        if(pending==null||pending.btaBlock!=world.getBlockType(pos)||world.getBlockData(pos)>=7||stack==null||stack.stackSize<=0)return false;
        try {
            var method=crop.getClass().getMethod("fertilize",World.class,int.class,int.class,int.class);
            if(method.getReturnType()!=void.class)return null;
            if(world.isClientSide)return true;
            int before=world.getBlockData(pos);method.invoke(crop,world,pos.x(),pos.y(),pos.z());
            boolean changed=world.getBlockType(pos)==pending.btaBlock&&before!=world.getBlockData(pos)&&world.getBlockData(pos)==7;
            if(changed&&(player==null||player.getGamemode().hasBlockConsumption()))stack.stackSize--;
            return changed;
        }catch(ReflectiveOperationException|LinkageError e){return false;}
    }
}
