package com.legacybridge;

import com.legacybridge.experimental.FutureLegacyNormalization;
import com.legacybridge.experimental.FutureLegacyNormalization.Generation;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

import static org.objectweb.asm.Opcodes.*;







public final class FutureArchiveNormalizer extends Remapper {
    private static final String SRC = "net/minecraft/src/";
    private static final String GAME = "net/minecraft/client/Minecraft";
    private static final int MAX_ENTRIES = 16384, MAX_FILE = 16 << 20, MAX_TOTAL = 128 << 20;
    private static final Set<String> LOADER = Set.of("BaseMod","ModLoader","MLProp","BaseModMp","ModLoaderMp","Packet230ModLoader");
    private record Member(String kind, String name, String desc) {}
    private record Key(String owner, Member member) {}
    private static final class Header {
        final List<String> parents = new ArrayList<>();
        final Map<Member,Integer> declarations = new HashMap<>();
        Header(String parent, List<String> interfaces) {
            if (parent != null && !parent.isEmpty()) parents.add(parent);
            parents.addAll(interfaces);
        }
    }

    private static final class Symbols {
        final Map<String,Header> game = new HashMap<>();
        final Set<String> beta = new HashSet<>();
        final Map<String,String> names = new HashMap<>();
        final Map<Key,String> members = new HashMap<>();
        final Set<Key> getters = new HashSet<>();
        final Map<Key,Integer> extraStock = new HashMap<>();
        Symbols(Generation generation, Path map) throws IOException {
            try (BufferedReader in = Files.newBufferedReader(map)) {
                String schema = generation == Generation.B181 ? "B181_EXACT_V1" : "R125_EXACT_RESEARCH_V1";
                if (!schema.equals(in.readLine())) throw new IOException("Wrong source mapping version");
                for (String line; (line = in.readLine()) != null;) {
                    String[] r = line.split("\t",-1);
                    switch (r[0]) {
                        case "H" -> game.put(r[1],new Header(r[2],r[3].isEmpty()?List.of():Arrays.asList(r[3].split(","))));
                        case "K" -> beta.add(r[1]);
                        case "D" -> game.get(r[1]).declarations.put(new Member(r[2],r[3],r[4]),Integer.parseInt(r[5]));
                        case "C" -> names.put(r[1],r[2]);
                        case "A","G" -> {
                            Key key = new Key(r[1],new Member(r[2],r[3],r[4]));
                            members.put(key,r[6]);
                            if (r[0].equals("G")) getters.add(key);
                        }
                        default -> throw new IOException("Invalid source table row");
                    }
                }
            }
            String fx="cpw/mods/fml/client/FMLTextureFX";
            game.put(fx,new Header(generation==Generation.R125?"tt":"pg", List.of()));
            names.put(fx,fx);


            String staticTexture="ModTextureStatic";
            game.put(staticTexture,new Header(generation==Generation.R125?"tt":"pg",List.of()));
            game.put(SRC+staticTexture,new Header(generation==Generation.R125?"tt":"pg",List.of()));
            names.put(SRC+staticTexture,staticTexture);
            names.put(staticTexture,staticTexture);

            for (String name : LOADER) names.put(SRC+name,name);
            names.put(SRC+"EntityPlayer","gs");
            names.put(SRC+"EntityLiving","ls");
            names.put(SRC+"Entity","sn");
            names.put(SRC+"World","fd");
            names.put(SRC+"Minecraft",GAME);
            names.put(SRC+"EntityItem","hl");
            names.put(SRC+"AxisAlignedBB","eq");
            names.put(SRC+"NBTTagCompound","nu");
            names.put(SRC+"Vec3D","bt");
            String stack=generation==Generation.R125?"aan":"ul";
            field(stack,"a","I","a");
            field(stack,generation==Generation.R125?"e":"d","I","d");
            String biome=generation==Generation.R125?"abn":"vh";
            field(biome,"a","[L"+biome+";","biomeList");
            List<String> biomes=List.of("ocean","plains","desert","extremeHills","forest","taiga","swampland","river","hell","sky",
                "frozenOcean","frozenRiver","icePlains","iceMountains","mushroomIsland","mushroomIslandShore","beach",
                "desertHills","forestHills","taigaHills","extremeHillsEdge","jungle","jungleHills");
            for(int i=0;i<biomes.size();i++)field(biome,Character.toString('b'+i),"L"+biome+";",biomes.get(i));
            if (generation == Generation.R125) {
                method("kw","b","()V","ll$R125$b");
                field("tw","b","F","zLevel");
                names.put("es",SRC+"FutureLightmap");
                field("es","b","I","lightmapTexUnit");
                method("es","a","(IFF)V","setLightmapTextureCoords");
                method("tf","c","()V","enableGUIStandardItemLighting");
                method("aan","a","(ILacq;)V","damageItem");
                method("ady","b","()Lgh;","clone");
                method("dd","a","(Laan;IIZ)Z","mergeItemStack");
                method("xd","i","()Lrs;","lb$getWorldChunkManager");
                field("vp","p","Lnet/minecraft/client/Minecraft;","mc");
                method("qp","a","(FFFIII)Lqp;","ll$addBox");
                method("ho","a","(Lnn;FFFFFF)V","render");
                method("agu","a","(CI)Z","ll$writeKey");
                method("agu","j","()Z","isFocused");
                method("pb","a","(Lxd;IIIII)V","dropBlockAsItem");
                field("abn","F","F","temperature"); field("abn","G","F","rainfall"); field("abn","M","I","biomeID");
                names.put("alr","uu");
                names.put("ei","gm");
                names.put("aad",SRC+"Potion");
                names.put("alg",SRC+"PotionEffect");
                names.put("aaq",SRC+"EnumAction");
                names.put("fo",SRC+"EnumRarity");
                names.put("ee",SRC+"Packet250CustomPayload");
                names.put("md",SRC+"DamageSource");
                names.put("ne",SRC+"FoodStats");
                field("aan","d","Lady;","stackTagCompound");
                method("aan","a","(Laan;Laan;)Z","areItemStackTagsEqual");
                method("aan","a","(Lady;)Laan;","loadItemStackFromNBT");
                method("aan","d","(Lady;)V","setTagCompound");
                method("aan","o","()Lady;","getTagCompound");
                method("aan","n","()Z","hasTagCompound");
                method("aan","q","()Ljava/util/List;","getTooltip");
                method("aan","s","()Lfo;","getRarity");
                method("aan","r","()Z","hasEffect");
                method("aan","u","()Z","isItemEnchanted");
                method("yr","e","(Laan;)Z","hasEffect");
                method("ajw","i","()Ljava/lang/String;","getStatName");
                field("ci","f","Lci;","NOT_SAFE");
                method("xd","A","()Lakp;","ll$futureSaveHandler");
                field("yw","aU","I","ll$releaseLevel");
                field("yw","aV","I","ll$releaseTotal");
                field("yw","aW","F","ll$releaseXp");
                method("yw","i","(I)V","ll$addReleaseXp");
                method("yw","j","(I)V","ll$removeReleaseLevels");
                method("yw","aE","()I","ll$releaseXpCap");

                for(String t:List.of("yw","vq"))method(t,"b","(Ljava/lang/String;)V","ll$futureChat");
                method("aan","m","()Laaq;","getItemUseAction");
                method("yr","c","(Laan;)Laaq;","getItemUseAction");
                method("yr","f","(Laan;)Lfo;","getRarity");
                method("yr","k","()Z","isMap");
                method("io","b","(I)Laan;","getStackInSlotOnClosing");
                method("io","e","()V","openChest");method("io","f","()V","closeChest");
                method("adn","c","()Ljava/lang/String;","getCurrentLanguage");
                method("xd","a","(II)Labn;","ll$biomeAt");
                method("ali","a","(II)Labn;","ll$biomeAt");
                for(int i=0;i<5;i++)field("aaq",Character.toString('a'+i),"Laaq;",List.of("none","eat","drink","block","bow").get(i));
                for(int i=0;i<4;i++)field("fo",Character.toString('a'+i),"Lfo;",List.of("common","uncommon","rare","epic").get(i));
                field("fo","e","I","rarityColor");
                field("aad","H","I","id");method("aad","a","()I","getId");
                field("aad","a","[Laad;","potionTypes");
                for(int i=1;i<=19;i++)field("aad",Character.toString('b'+i),"Laad;","potion"+i);
                field("aad","u","Laad;","potion19");
                method("aad","b","()Z","isInstant");
                method("aad","b","(II)Z","isReady");
                method("aad","a","(Lacq;I)V","performEffect");
                method("aad","a","(Ljava/lang/String;)Laad;","setPotionName");
                method("aad","c","()Ljava/lang/String;","getName");
                method("aad","f","()Z","isBadEffect");
                method("aad","j","()I","getLiquidColor");
                method("alg","a","()I","getPotionID");
                method("alg","b","()I","getDuration");
                method("alg","c","()I","getAmplifier");
                method("alg","a","(Lalg;)V","combine");
                method("alg","a","(Lacq;)Z","onUpdate");
                method("alg","b","(Lacq;)V","performEffect");
                method("acq","a","(Laad;)Z","ll$futureHasPotion");
                method("acq","a","(Lalg;)Z","ll$futureCanApplyPotion");
                method("acq","b","(Laad;)Lalg;","ll$futureGetPotion");
                method("acq","b","(Lalg;)V","ll$futureAddPotion");
                method("acq","bf","()V","ll$futureClearPotions");
                method("acq","bg","()Ljava/util/Collection;","ll$futureActivePotions");
                method("acq","m","(I)V","ll$futureRemovePotion");

                field("ee","a","Ljava/lang/String;","channel");field("ee","b","I","length");field("ee","c","[B","data");
                field("abs","q","Z","isChunkDataPacket");
                String[] damageSources={"inFire","onFire","lava","inWall","drown","starve","cactus","fall","outOfWorld","generic","explosion","magic"};
                for(int i=0;i<damageSources.length;i++)field("md",Character.toString('b'+i),"Lmd;",damageSources[i]);
                method("md","a","()Lnn;","getEntity");
                method("md","b","()Lnn;","getSourceOfDamage");
                method("md","c","()Z","isProjectile");
                method("md","d","()Lmd;","setProjectile");
                method("md","e","()Z","isUnblockable");
                method("md","f","()F","getHungerDamage");
                method("md","g","()Z","canHarmInCreative");
                method("md","h","()Lmd;","setDamageBypassesArmor");
                method("md","i","()Lmd;","setDamageAllowedInCreativeMode");
                method("md","j","()Lmd;","setFireDamage");
                method("md","k","()Z","isFireDamage");
                method("md","l","()Ljava/lang/String;","getDamageType");
                method("md","a","(Lacq;)Lmd;","causeMobDamage");
                method("md","a","(Lyw;)Lmd;","causePlayerDamage");


                Member futureHurt=new Member("M","a","(Lmd;I)Z");
                for(var entry:game.entrySet()){
                    Integer flags=entry.getValue().declarations.get(futureHurt);
                    if(flags==null||(flags&(ACC_STATIC|ACC_PRIVATE))!=0)continue;
                    String type=entry.getKey();
                    Set<String> seen=new HashSet<>();
                    while(type!=null&&seen.add(type)){
                        if(type.equals("nn")){method(entry.getKey(),"a","(Lmd;I)Z","ll$futureDamage");break;}
                        Header h=game.get(type);
                        type=h==null||h.parents.isEmpty()?null:h.parents.get(0);
                    }
                }


                names.put("lv","com/legacybridge/FutureProfiler");
                field("lv","a","Z","enabled");
                method("lv","a","()V","reset");
                method("lv","a","(Ljava/lang/String;)V","startSection");
                method("lv","b","()V","endSection");
                method("lv","c","(Ljava/lang/String;)V","endStartSection");
                method("ahg","a","(Laan;)I","ll$futureBurnTime");
                method("ne","a","(IF)V","addStats");
                method("ne","a","(Lamm;)V","addStats");
                method("ne","a","()I","getFoodLevel");
                method("ne","b","()I","getPrevFoodLevel");
                method("ne","c","()Z","needFood");
                method("ne","d","()F","getSaturationLevel");
                method("ne","a","(F)V","addExhaustion");
                method("ne","a","(I)V","setFoodLevel");
                method("ne","b","(F)V","setFoodSaturationLevel");
                method("yw","aF","()Lne;","ll$futureFoodStats");
                method("yw","a","(Z)Z","ll$futureCanEat");

                names.put("cg",SRC+"EnumArmorMaterial");
                for (int i=0;i<5;i++) field("cg",Character.toString('a'+i),"Lcg;",
                    List.of("CLOTH","CHAIN","IRON","GOLD","DIAMOND").get(i));
                method("cg","a","()I","getEnchantability");
                method("cg","a","(I)I","getDurability");
                method("cg","b","(I)I","getDamageReduceAmount");
                method("uk","e","()I","getEnchantability");
                method("yr","b","(Ljava/lang/String;)Lyr;","setPotionEffect");
                method("yr","o","()Ljava/lang/String;","getPotionEffect");
                method("yr","p","()Z","isPotionIngredient");
                method("yr","b","(Laan;)I","getMaxItemUseDuration");
                method("yr","a","(Lxd;Lyw;Z)Lpl;","ll$futureRayTrace");
                method("yw","e","(III)Z","ll$futureCanEdit");
                method("nn","e","(I)V","ll$futureSetFire");
                method("yr","a","(II)I","getIconFromDamageForRenderPass");
                method("yr","b","(II)I","getColorFromDamage");
                method("yr","c","()Z","requiresMultipleRenderPasses");
                method("yr","a","(Laan;Ljava/util/List;)V","addInformation");
                method("yr","h","(Laan;)Ljava/lang/String;","getItemDisplayNameRaw");
                method("yr","d","(Laan;)Ljava/lang/String;","getItemDisplayName");
                method("pb","a","(ILjava/util/Random;I)I","idDropped");
                method("pb","a","(ILjava/util/Random;)I","quantityDroppedWithBonus");
                method("pb","a","(Lxd;IIIIFI)V","dropBlockAsItemWithChance");
                method("pb","i","()I","getBlockColor");
                method("pb","o","()Z","getTickRandomly");
                method("pb","p","()Z","hasTileEntity");
                method("pb","q","()Z","canSilkHarvest");
                method("pb","b","(I)Laan;","createStackedBlock");
                method("pb","g","(I)Z","isNormalCube");
                method("pb","d","(Lali;III)I","getMixedBrightnessForBlock");
                method("ali","b","(IIII)I","getLightBrightnessForSkyBlocks");
                method("ali","i","(III)Z","isAirBlock");
                method("ali","b","()I","getHeight");
                method("xd","i","(III)Z","d");
                method("xd","b","()I","getHeightBlocks");
                method("xd","b","(IIII)I","getLightBrightnessForSkyBlocks");
                method("adz","b","(I)V","setBrightness");
                method("li","<init>","(Z)V","<init>");
                method("li","a","(Lxd;IIII)V","setBlock");
                method("li","a","(Lxd;IIIII)V","setBlockAndMetadata");



                field("da","b","Luk;","material");
                field("da","a","F","efficiencyOnProperMaterialField");


                method("gb","a","(FII)V","ll$futureBackgroundLayer");




                method("wu","a","(DDD)Lwu;","a");
                method("wu","b","(DDD)Lwu;","b");
                method("wu","c","(DDD)Lwu;","c");
                method("wu","d","(DDD)Lwu;","d");
                method("wu","e","(DDD)Lwu;","e");
                method("wu","a","(Lwu;)Z","a");
                method("wu","a","(Lbo;Lbo;)Lpl;","a");
                method("nn","W","()Z","isSprinting");
                method("nn","d","(Z)V","setSprinting");



                field("nn","i","Lnn;","aG");
                field("nn","j","Lnn;","aH");
                field("acq","cj","F","aB");
                method("rt","c","(I)V","ll$futureTextureIndex");
                method("rt","s","()I","ll$futureGetTextureIndex");
                field("nn","S","Z","bq");
                field("nn","ab","Z","bC");
                field("nn","U","Ljava/util/Random;","bs");
                method("acq","d","()I","getMaxHealth");
                method("acq","bb","()I","getHealth");
                method("acq","l","(I)V","setHealthRaw");
                for(String type:List.of("ql","da","lx")) method(type,"b","()I","getItemEnchantability");
                method("amm","b","(Laan;)I","getMaxItemUseDuration");
                method("amm","b","(Laan;Lxd;Lyw;)Laan;","onFoodEaten");
                method("yr","b","(Laan;Lxd;Lyw;)Laan;","onFoodEaten");
                method("yr","a","(Laan;Lxd;Lyw;I)V","onPlayerStoppedUsing");
                method("yw","c","(Laan;I)V","ll$futureSetItemInUse");
                method("yw","ah","()Laan;","ll$futureGetItemInUse");
                method("yw","ai","()I","ll$futureItemUseCount");
                method("yw","aj","()Z","ll$futureIsUsingItem");
                method("yw","al","()I","ll$futureItemUseDuration");
                method("yw","am","()V","ll$futureStopUsingItem");
                method("yw","an","()V","ll$futureClearItemInUse");
                method("yw","ao","()Z","ll$futureIsBlocking");

                method("aan","a","(Lxd;Lyw;I)V","ll$futureOnCrafting");
                method("aan","b","(Lxd;Lyw;)Laan;","onFoodEaten");
                method("aan","l","()I","getMaxItemUseDuration");
                stockRange("pb",97,124,"lmnopqrstuvwxyzABCDEFGHIJKLM");
                stockRange("yr",360,385,"fghijklmnopqrstuvwxyzABCDE");
                method("yr","b","()I","getItemEnchantability");
                method("amm","a","(Ljava/lang/String;)Lyr;","setItemName");
                method("amm","r","()F","getSaturationModifier");
                method("amm","t","()Lamm;","setAlwaysEdible");
                method("amm","a","(IIIF)Lamm;","setPotionEffect");
            } else {


                method("ul","a","(Lxb;)Lul;","loadItemStackFromNBT");
                method("sz","e","(III)Z","ll$futureCanEdit");
                field("sz","aX","I","ll$betaXp");
                field("sz","aY","I","ll$betaLevel");
                field("sz","aZ","I","ll$betaTotal");
                method("sz","c","(I)V","ll$addBetaXp");
                method("sz","as","()I","ll$betaXpCap");
                for(String t:List.of("sz","qs"))method(t,"b","(Ljava/lang/String;)V","ll$futureChat");
                names.put("abp",SRC+"FutureFenceGate");
                method("abp","e","(Lrv;III)Z","canPlaceBlockAt");
                method("abp","c","(Lrv;III)Lrp;","getCollisionBoundingBoxFromPool");
                method("abp","a","()Z","isOpaqueCube");
                method("abp","b","()Z","renderAsNormalBlock");
                method("abp","d","()I","getRenderType");
                method("abp","a","(Lrv;IIILwd;)V","onBlockPlacedBy");
                method("abp","b","(Lrv;IIILsz;)Z","blockActivated");
                method("abp","d","(I)Z","isOpen");method("abp","f","(I)I","getDirection");
                names.put("vb",SRC+"FutureFence");
                method("vb","e","(Lrv;III)Z","canPlaceBlockAt");
                method("vb","c","(Lrv;III)Lrp;","getCollisionBoundingBoxFromPool");
                method("vb","a","()Z","isOpaqueCube");
                method("vb","b","()Z","renderAsNormalBlock");
                method("vb","d","()I","getRenderType");
                method("vb","f","(Ladg;III)Z","ll$sourceFenceConnect");
                method("gl","x_","()V","openChest");method("gl","y_","()V","closeChest");
                field("qr","l","Lnet/minecraft/client/Minecraft;","mc");
                field("kj","U","Ljava/util/Random;","bs");
                field("kj","Y","I","bw");field("kj","ab","I","bz");
                field("wd","ce","Z","az");method("kj","Q","()Z","isSprinting");
                for(String op:List.of("a","b","c","d","e"))method("rp",op,"(DDD)Lrp;",op);
                method("rp","a","(Lrp;)Z","a");method("rp","a","(Lax;Lax;)Lma;","a");
                names.put("je",SRC+"DamageSource");
                String[] beta181Damage={"InFire","OnFire","Lava","InWall","Drown","Starve","Cactus","Fall","OutOfWorld","Generic","Explosion","Magic"};
                for(int i=0;i<beta181Damage.length;i++)field("je",Character.toString('a'+i),"Lje;","beta181"+beta181Damage[i]);
                field("je","m","Ljava/lang/String;","damageType");
                method("je","a","()Lkj;","getEntity");
                method("je","e","()Lkj;","getSourceOfDamage");
                method("je","b","()Z","isUnblockable");method("je","c","()F","getHungerDamage");
                method("je","d","()Z","canHarmInCreative");method("je","f","()Lje;","setDamageBypassesArmor");method("je","g","()Lje;","setDamageAllowedInCreativeMode");
                method("je","a","(Lwd;)Lje;","causeMobDamage");method("je","a","(Lsz;)Lje;","causePlayerDamage");


                Member beta181Hurt=new Member("M","a","(Lje;I)Z");
                for(var entry:game.entrySet()){
                    Integer flags=entry.getValue().declarations.get(beta181Hurt);
                    if(flags==null||(flags&(ACC_STATIC|ACC_PRIVATE))!=0)continue;
                    String type=entry.getKey();Set<String> seen=new HashSet<>();
                    while(type!=null&&seen.add(type)){
                        if(type.equals("kj")){method(entry.getKey(),"a","(Lje;I)Z","ll$futureDamage");break;}
                        Header h=game.get(type);type=h==null||h.parents.isEmpty()?null:h.parents.get(0);
                    }
                }
                names.put("kc",SRC+"FoodStats");method("sz","at","()Lkc;","ll$futureFoodStats");
                method("sz","b","(Z)Z","ll$futureCanEat");
                method("kc","a","(IF)V","addStats");method("kc","a","(Laea;)V","addStats");
                method("kc","a","()I","getFoodLevel");method("kc","b","()I","getPrevFoodLevel");
                method("kc","c","()Z","needFood");method("kc","d","()F","getSaturationLevel");
                method("kc","a","(F)V","addExhaustion");method("kc","a","(I)V","setFoodLevel");method("kc","b","(F)V","setFoodSaturationLevel");
                names.put("ud",SRC+"Potion");names.put("ade",SRC+"PotionEffect");
                field("ud","H","I","id");field("ud","a","[Lud;","potionTypes");
                for(int i=1;i<=19;i++)field("ud",Character.toString('b'+i),"Lud;","potion"+i);
                method("wd","a","(Lud;)Z","ll$futureHasPotion");method("wd","b","(Lud;)Lade;","ll$futureGetPotion");method("wd","a","(Lade;)V","ll$futureAddPotion");method("wd","f","(I)V","ll$futureRemovePotion");
                method("ade","a","()I","getPotionID");method("ade","b","()I","getDuration");method("ade","c","()I","getAmplifier");
                method("ade","a","(Lade;)V","combine");method("ade","a","(Lwd;)Z","onUpdate");method("ade","b","(Lwd;)V","performEffect");
                method("cf","a","(Lul;IIZ)Z","mergeItemStack");
                method("lr","i","()I","getBlockColor");
                method("lr","c","(Ladg;III)I","getMixedBrightnessForBlock");
                method("adg","b","(IIII)I","getLightBrightnessForSkyBlocks");
                method("adg","i","(III)Z","isAirBlock");
                method("adg","b","()I","getHeight");
                method("rv","i","(III)Z","d");
                method("rv","b","()I","getHeightBlocks");
                method("rv","b","(IIII)I","getLightBrightnessForSkyBlocks");
                method("xe","b","(I)V","setBrightness");
                method("aea","a","(Ljava/lang/String;)Lsv;","setItemName");
                method("aea","c","(Lul;)I","getMaxItemUseDuration");
                method("sv","c","(Lul;)I","getMaxItemUseDuration");
                method("sv","a","(Lul;Lrv;Lsz;I)V","onPlayerStoppedUsing");
                method("aea","b","(Lul;Lrv;Lsz;)Lul;","onFoodEaten");
                method("sv","b","(Lul;Lrv;Lsz;)Lul;","onFoodEaten");
                method("ul","b","(Lrv;Lsz;)Lul;","onFoodEaten");
                method("ul","m","()I","getMaxItemUseDuration");
                stockRange("lr",97,109,"mnopqrstuvwxy");
                stockRange("sv",360,368,"ghijklmno");
                method("aea","m","()F","getSaturationModifier");
                method("aea","o","()Laea;","setAlwaysEdible");
                method("aea","a","(IIIF)Laea;","setPotionEffect");
            }
            String key = generation == Generation.R125 ? "afu" : "ys";
            field(key,"e","Z","pressed");
            field(key,"f","I","pressEvents");
            method(key,"c","()Z","isPressed");
        }
        void stockRange(String owner,int start,int end,String suffixes) {
            if(suffixes.length()!=end-start+1)throw new IllegalArgumentException("Invalid stock column");
            for(int id=start;id<=end;id++){
                String name="b"+suffixes.charAt(id-start);
                String desc=id==110?"Lalr;":id==373?"Lei;":"L"+owner+";";
                Member member=new Member("F",name,desc);
                if((game.get(owner).declarations.getOrDefault(member,0)&ACC_STATIC)==0)
                    throw new IllegalArgumentException("Invalid source stock "+name+" "+id);
                extraStock.put(new Key(owner,member),id);
            }
        }
        void method(String o,String n,String d,String target) { members.put(new Key(o,new Member("M",n,d)),target); }
        void field(String o,String n,String d,String target) { members.put(new Key(o,new Member("F",n,d)),target); }
    }

    private static final EnumMap<Generation,Symbols> CACHE = new EnumMap<>(Generation.class);
    private final Generation generation;
    private final Symbols symbols;
    private final Map<String,Header> authored = new HashMap<>();
    private Map<String,Header> peers = Map.of();
    private Set<String> relocated=Set.of();
    private final Set<String> links = new TreeSet<>();



    public static final class DependencyIndex {
        private final Generation generation;
        private final Path map;
        private final Map<String,Header> headers = new HashMap<>();
        private final Set<String> relocated=new TreeSet<>();




        public Set<String> isolateEmbeddedApis(Set<String> external) {
            Set<String> roots=new TreeSet<>();
            for(String name:headers.keySet()){
                int api=name.indexOf("/api/");
                if(api>0 && external.contains(name+".class"))roots.add(name.substring(0,api+5));
            }
            if(roots.isEmpty())return roots;
            NavigableSet<String> names=new TreeSet<>(headers.keySet());
            for(Iterator<String> it=roots.iterator();it.hasNext();){
                String root=it.next(),base=root.substring(0,root.length()-4);
                boolean implementation=false;
                for(String name:names.tailSet(base)){
                    if(!name.startsWith(base))break;
                    if(!name.startsWith(root) || name.substring(name.lastIndexOf('/')+1).startsWith("mod_")){
                        implementation=true;break;
                    }
                }
                if(implementation){it.remove();continue;}
                for(String name:names.tailSet(root)){
                    if(!name.startsWith(root))break;
                    relocated.add(name);
                }
            }
            return roots;
        }
        public String isolationKey(){return String.join("\n",relocated);}
        public DependencyIndex(Generation generation, Path map) {
            this.generation=generation;
            this.map=map;
        }
        public void add(Path input) throws IOException {
            var scan=new FutureArchiveNormalizer(generation,map);
            scan.convert(input,null);
            if ((long)headers.size()+scan.authored.size()>131072) throw new IOException("Too many indexed classes");
            scan.authored.forEach(headers::putIfAbsent);
        }
    }

    private boolean modType(String name) {
        return authored.containsKey(name) || peers.containsKey(name);
    }
    private final LinkedHashSet<String> unresolved = new LinkedHashSet<>();
    private final Set<String> entrypoints = new TreeSet<>();
    private final Set<String> sneakHeldClasses = new TreeSet<>();

    private FutureArchiveNormalizer(Generation g, Path map) throws IOException {
        generation = g;
        synchronized (CACHE) {
            if (!CACHE.containsKey(g)) CACHE.put(g,new Symbols(g,map));
            symbols = CACHE.get(g);
        }
    }

    private void issue(String message) {
        if (unresolved.size() < 32) unresolved.add(message.length()>240?message.substring(0,240):message);
    }

    private String physical(String name) {
        return relocated.contains(name)?"legacybridge/isolated/"+generation.name()+"/"+name:name;
    }
    @Override public Object mapValue(Object value) {


        if(!relocated.isEmpty() && value instanceof String s){
            String name=s.replace('.','/');
            if(relocated.contains(name)){
                String mapped=map(name);
                return s.indexOf('/')>=0?mapped:mapped.replace('/','.');
            }
        }
        return super.mapValue(value);
    }
    @Override public String map(String name) {
        if(name==null)return null;
        if(authored.containsKey(name))return physical(name);
        if (peers.containsKey(name)) {
            String actual=physical(name);
            links.add(actual+".class");
            return actual;
        }




        if (("paulscode/sound/SoundSystem".equals(name)||"paulscode/sound/SoundSystemConfig".equals(name))
                && FutureArchiveNormalizer.class.getClassLoader().getResource(name+".class")!=null)
            return name;
        String result = symbols.names.get(name);
        if (result != null) return result;
        if (symbols.game.containsKey(name) || symbols.beta.contains(name)) {

            issue("class "+name);
            return "legacybridge/unresolved/"+generation.name()+"/"+name;
        }
        return name;
    }

    private Header header(String owner) {
        Header h = authored.get(owner);
        if(h==null)h=peers.get(owner);
        return h == null ? symbols.game.get(owner) : h;
    }

    private boolean declaresLocally(String owner,Member member) {
        Set<String> seen=new HashSet<>();
        while(owner!=null && modType(owner) && seen.add(owner)){
            Header h=header(owner);
            if(h.declarations.containsKey(member))return true;
            owner=h.parents.isEmpty()?null:h.parents.get(0);
        }
        return false;
    }
    private boolean derives(String owner,String wanted) {
        Set<String> seen = new HashSet<>();
        while (owner != null && seen.add(owner)) {
            if (owner.equals(wanted) || owner.equals(SRC+wanted)) return true;
            if (wanted.equals("BaseMod") && (owner.equals("BaseModMp") || owner.equals(SRC+"BaseModMp") || owner.equals("forge/NetworkMod"))) return true;
            Header h = header(owner);
            owner = h==null || h.parents.isEmpty()?null:h.parents.get(0);
        }
        return false;
    }



    private Key declaration(String owner,Member member) {
        if (owner.startsWith(SRC) && LOADER.contains(owner.substring(SRC.length()))) owner=owner.substring(SRC.length());
        Deque<String> queue = new ArrayDeque<>();
        queue.add(owner);
        Set<String> seen = new HashSet<>();
        while (!queue.isEmpty()) {
            String type = queue.removeFirst();
            if (!seen.add(type)) continue;
            Header h = header(type);
            if (h == null) continue;
            Integer flags = h.declarations.get(member);
            if (flags != null) {
                if (!modType(type)) {
                    if (type.equals(owner) || member.kind.equals("F") || (flags & ACC_PRIVATE)==0)
                        return new Key(type,member);
                } else if (member.kind.equals("F") || (flags & (ACC_STATIC|ACC_PRIVATE))!=0) return null;
            }
            queue.addAll(h.parents);
        }
        return null;
    }

    private String rename(String owner,Member member) {
        String name = member.name;
        if (name.startsWith("<")) return name;



        if(generation==Generation.R125 && member.kind.equals("M")
            && name.equals("getPlacedBlockMetadata") && member.desc.equals("(I)I")
            && modType(owner) && derives(owner,"vd")) {
            Header own=header(owner);
            if(own!=null && own.declarations.containsKey(member)
                && own.declarations.containsKey(new Member("M","a","(I)I")))
                return "ll$futurePlacedBlockMetadataHelper";
        }
        Key key = declaration(owner,member);
        if (key == null) {
            if(derives(owner,"BaseMod"))return switch(name) {
                case "generateSurface" -> "GenerateSurface";
                case "generateNether" -> "GenerateNether";
                case "keyboardEvent" -> "KeyboardEvent";
                case "dispenseEntity" -> "DispenseEntity";
                case "onItemPickup" -> "OnItemPickup";
                default -> name;
            };
            return name;
        }
        String beta = symbols.members.get(key);
        if (beta==null && member.kind.equals("M") && !LOADER.contains(key.owner)) {

            Header own=header(key.owner);
            if (own!=null && (own.declarations.getOrDefault(member,0)&(ACC_PRIVATE|ACC_STATIC))==0) {
                for (String parent:own.parents) {
                    Key inherited=declaration(parent,member);
                    if (inherited!=null && (header(inherited.owner).declarations.getOrDefault(member,0)&(ACC_PRIVATE|ACC_STATIC))==0) {
                        beta=symbols.members.get(inherited);
                        if (beta!=null) break;
                    }
                }
            }
        }
        if (beta != null) return beta;
        if (LOADER.contains(key.owner)) return switch (name) {
            case "generateSurface" -> "GenerateSurface";
            case "generateNether" -> "GenerateNether";
            case "keyboardEvent" -> "KeyboardEvent";
            case "dispenseEntity" -> "DispenseEntity";
            case "onItemPickup" -> "OnItemPickup";
            default -> name;
        };
        if (name.equals("toString") || name.equals("equals") || name.equals("hashCode")
            || name.equals("values") || name.equals("valueOf") || name.equals("clone")) return name;
        if (!symbols.names.containsKey(key.owner)) return name;
        issue(key.owner+"."+name+member.desc);
        return "ll$"+generation.name()+"$"+name;
    }

    @Override public String mapMethodName(String owner,String name,String desc) {
        return rename(owner,new Member("M",name,desc));
    }
    @Override public String mapFieldName(String owner,String name,String desc) {
        return rename(owner,new Member("F",name,desc));
    }

    private static boolean publicInstance(ClassNode node,String name,String desc) {
        return node.methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(desc) && (m.access & (ACC_PUBLIC|ACC_STATIC))==ACC_PUBLIC);
    }

    private static boolean has(ClassNode node,String name,String desc) {
        return node.methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(desc));
    }



    private static void tickBridge(ClassNode node,boolean gui) {
        String target=gui?"OnTickInGUI":"OnTickInGame";
        String bridgeName=gui?"ll$futureGuiTick":"ll$futureGameTick";
        String plain="(L"+GAME+";"+(gui?"Lda;":"")+")Z";
        String timed="(F"+plain.substring(1);
        if (has(node,bridgeName,timed))return;
        for (String desc:List.of(timed,plain))for (MethodNode m:new ArrayList<>(node.methods)) {
            if (!m.name.equalsIgnoreCase(target) || !m.desc.equals(desc) ||
                (m.access & (ACC_STATIC|ACC_PRIVATE|ACC_ABSTRACT))!=0) continue;
            MethodNode bridge=new MethodNode(ACC_PUBLIC|ACC_SYNTHETIC,bridgeName,timed,null,null);
            bridge.visitVarInsn(ALOAD,0);
            if(desc.equals(timed))bridge.visitVarInsn(FLOAD,1);
            bridge.visitVarInsn(ALOAD,2);
            if(gui)bridge.visitVarInsn(ALOAD,3);
            bridge.visitMethodInsn(INVOKEVIRTUAL,node.name,m.name,m.desc,false);
            bridge.visitInsn(IRETURN);
            node.methods.add(bridge);
            return;
        }
    }




    private void shiftItemConstructor(MethodNode m,MethodInsnNode call,int scratch) {
        if (modType(call.owner) || !call.desc.startsWith("(I")) return;
        String item=generation==Generation.R125?"yr":"sv";
        String blockItem=generation==Generation.R125?"vd":"qi";
        boolean named=call.owner.startsWith(SRC) && Set.of("Item","ItemSword","ItemSpade","ItemAxe",
            "ItemHoe","ItemArmor","ItemFood","ItemTool","ItemPickaxe","ItemShears","ItemBow","ItemSeeds","ItemBucket")
            .contains(call.owner.substring(SRC.length()));
        if (!named && (!derives(call.owner,item) || derives(call.owner,blockItem))) return;
        Type[] args=Type.getArgumentTypes(call.desc);
        InsnList fix=new InsnList();
        int slot=scratch;
        for (int i=args.length-1;i>0;i--) {
            fix.add(new VarInsnNode(args[i].getOpcode(ISTORE),slot));
            slot+=args[i].getSize();
        }
        fix.add(new IntInsnNode(SIPUSH,256));
        fix.add(new InsnNode(IADD));
        for (int i=1;i<args.length;i++) {
            slot-=args[i].getSize();
            fix.add(new VarInsnNode(args[i].getOpcode(ILOAD),slot));
        }
        m.instructions.insertBefore(call,fix);
    }

    private static List<AbstractInsnNode> opcodes(MethodNode m){return Arrays.stream(m.instructions.toArray()).filter(n->n.getOpcode()>=0).toList();}
    private static boolean field(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof FieldInsnNode f&&f.getOpcode()==op&&owner.equals(f.owner)&&name.equals(f.name)&&desc.equals(f.desc);}
    private static boolean method(AbstractInsnNode n,int op,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.getOpcode()==op&&owner.equals(m.owner)&&name.equals(m.name)&&desc.equals(m.desc);}
    private static Integer constantInteger(AbstractInsnNode n){if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;if(n instanceof IntInsnNode i&&(i.getOpcode()==BIPUSH||i.getOpcode()==SIPUSH))return i.operand;int op=n.getOpcode();return op>=ICONST_M1&&op<=ICONST_5?op-ICONST_0:null;}
    private boolean exactSneakHeldCallback(ClassNode cn){
        if(!derives(cn.name,"lr"))return false;
        for(MethodNode m:cn.methods)if(m.name.equals("b")&&m.desc.equals("(Lrv;IIILsz;)Z")&&(m.access&Opcodes.ACC_STATIC)==0){


            if((m.access&(ACC_PRIVATE|ACC_ABSTRACT))!=0 || declaration(cn.name,new Member("M",m.name,m.desc))==null)continue;
            boolean sneak=false,held=false;for(AbstractInsnNode n:m.instructions){
                sneak|=method(n,Opcodes.INVOKEVIRTUAL,"sz","P","()Z");held|=method(n,Opcodes.INVOKEVIRTUAL,"sz","aj","()Lul;");
            }
            if(sneak&&held){System.out.println("B181_EXACT_SNEAK_HELD_ACTIVATION "+cn.name);return true;}
        }
        return false;
    }
    private static Set<LabelNode> branchTargets(MethodNode m){
        Set<LabelNode> targets=Collections.newSetFromMap(new IdentityHashMap<LabelNode,Boolean>());
        for(var t:m.tryCatchBlocks){targets.add(t.start);targets.add(t.end);targets.add(t.handler);}
        for(AbstractInsnNode n:m.instructions){if(n instanceof JumpInsnNode j)targets.add(j.label);if(n instanceof TableSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}if(n instanceof LookupSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}}return targets;
    }
    private static boolean straight(AbstractInsnNode first,AbstractInsnNode last,Set<LabelNode> targets){for(AbstractInsnNode n=first.getNext();n!=last;n=n.getNext())if(n==null||n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l))return false;return true;}
    private boolean ownedStaticBlock(AbstractInsnNode n){
        return n instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.desc.equals("Llr;")&&authored.containsKey(f.owner)&&authored.get(f.owner).declarations.containsKey(new Member("F",f.name,f.desc));
    }
    private boolean typedItemField(AbstractInsnNode n){
        if(!(n instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.desc.equals("Lsv;"))return false;
        if(authored.containsKey(f.owner))return authored.get(f.owner).declarations.containsKey(new Member("F",f.name,f.desc));

        return f.owner.equals("sv")&&symbols.members.containsKey(new Key("sv",new Member("F",f.name,f.desc)));
    }
    private void rewriteExactTypedInteractionOperations(ClassNode cn){
        int calls=0;
        for(MethodNode m:cn.methods){


            boolean changed;
            do{changed=false;var a=opcodes(m);var targets=branchTargets(m);
                for(int i=0;i<a.size();i++){
                    AbstractInsnNode n=a.get(i);


                    if(i+3<a.size()&&field(n,Opcodes.GETFIELD,"ul","c","I")&&typedItemField(a.get(i+1))&&field(a.get(i+2),Opcodes.GETFIELD,"sv","br","I")&&a.get(i+3) instanceof JumpInsnNode j&&(j.getOpcode()==Opcodes.IF_ICMPEQ||j.getOpcode()==Opcodes.IF_ICMPNE)&&straight(n,j,targets)){
                        m.instructions.remove(n);m.instructions.set(a.get(i+2),new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourceStackMatches","(Lul;Lsv;)Z",false));j.setOpcode(j.getOpcode()==Opcodes.IF_ICMPEQ?Opcodes.IFNE:Opcodes.IFEQ);calls++;changed=true;break;
                    }


                    if(i>0&&i+1<a.size()&&ownedStaticBlock(a.get(i-1))&&field(n,Opcodes.GETFIELD,"lr","bA","I")){
                        var call=a.get(i+1);
                        if(method(call,Opcodes.INVOKEVIRTUAL,"rv","j","(IIII)V")&&straight(a.get(i-1),call,targets)){
                            m.instructions.remove(n);m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourceNotifyOwnedBlock","(Lrv;IIILlr;)V",false));calls++;changed=true;break;
                        }
                        if(i+2<a.size()&&(constantInteger(call)!=null||call instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD)&&method(a.get(i+2),Opcodes.INVOKEVIRTUAL,"rv","a","(IIIII)V")&&straight(a.get(i-1),a.get(i+2),targets)){
                            m.instructions.remove(n);m.instructions.set(a.get(i+2),new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourceScheduleOwnedBlock","(Lrv;IIILlr;I)V",false));calls++;changed=true;break;
                        }
                    }



                    if((m.access&Opcodes.ACC_STATIC)!=0&&m.desc.equals("()[I")&&field(n,Opcodes.GETSTATIC,"lr","m","[Llr;")){
                        int end=-1;
                        if(i+3<a.size()&&a.get(i+1) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&a.get(i+2).getOpcode()==Opcodes.AALOAD)end=i+2;
                        else if(i+6<a.size()&&a.get(i+1) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&a.get(i+2) instanceof LdcInsnNode key&&key.cst instanceof String&&method(a.get(i+3),Opcodes.INVOKEVIRTUAL,"java/util/Properties","getProperty","(Ljava/lang/String;)Ljava/lang/String;")&&method(a.get(i+4),Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(Ljava/lang/String;)Ljava/lang/Integer;")&&method(a.get(i+5),Opcodes.INVOKEVIRTUAL,"java/lang/Integer","intValue","()I")&&a.get(i+6).getOpcode()==Opcodes.AALOAD)end=i+6;
                        if(end>=0&&end+1<a.size()&&a.get(end+1) instanceof JumpInsnNode j&&(j.getOpcode()==Opcodes.IFNULL||j.getOpcode()==Opcodes.IFNONNULL)&&straight(n,j,targets)){
                            m.instructions.remove(n);m.instructions.set(a.get(end),new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourceB181BlockSlotFree","(I)Z",false));j.setOpcode(j.getOpcode()==Opcodes.IFNULL?Opcodes.IFNE:Opcodes.IFEQ);calls++;changed=true;break;
                        }
                    }


                    if(method(n,Opcodes.INVOKEVIRTUAL,"qs","b","(Ljava/lang/String;)V")){
                        m.instructions.set(n,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourcePlayerChat","(Lqs;Ljava/lang/String;)V",false));calls++;changed=true;break;
                    }
                    if(method(n,Opcodes.INVOKEVIRTUAL,"abj","b","()V")){
                        m.instructions.set(n,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/experimental/Beta181ItemBlockBridge","sourceClearChat","(Labj;)V",false));calls++;changed=true;break;
                    }
                }
            }while(changed);
        }
        if(calls>0)System.out.println("B181_EXACT_TYPED_INTERACTION_OPERATIONS "+cn.name+" calls="+calls);
    }






    private void guardFixedSpawnerTarget(ClassNode node) {
        boolean release=generation==Generation.R125;
        String item=release?"yr":"sv",block=release?"pb":"lr",tile=release?"cj":"bn";
        String desc=release?"(Laan;Lyw;Lxd;IIII)Z":"(Lul;Lsz;Lrv;IIII)Z";
        if(!derives(node.name,item)||node.interfaces.contains("com/legacybridge/FutureSpawnerRules$Target")
                ||has(node,"ll$fixedSpawnerTarget","()Ljava/lang/String;"))return;
        for(MethodNode m:node.methods) {
            if(!m.name.equals("a")||!m.desc.equals(desc)||(m.access&(ACC_STATIC|ACC_ABSTRACT|ACC_PRIVATE))!=0)continue;
            var a=opcodes(m);
            FieldInsnNode target=null; int setters=0;
            boolean originalSpawner=false,cast=false;
            for(int i=0;i<a.size();i++){
                var n=a.get(i);
                originalSpawner|=field(n,GETSTATIC,block,release?"as":"at","L"+block+";");
                cast|=n instanceof TypeInsnNode t&&t.getOpcode()==CHECKCAST&&t.desc.equals(tile);
                if(!method(n,INVOKEVIRTUAL,tile,"a","(Ljava/lang/String;)V"))continue;
                setters++;
                if(i>=2&&a.get(i-2) instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==0
                        &&a.get(i-1) instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals(node.name)
                        &&f.desc.equals("Ljava/lang/String;")&&straight(a.get(i-2),n,branchTargets(m)))target=f;
            }
            if(setters!=1||target==null||!originalSpawner||!cast)continue;
            final String name=target.name;
            if(node.fields.stream().noneMatch(f->f.name.equals(name)&&f.desc.equals("Ljava/lang/String;")
                    &&(f.access&ACC_PRIVATE)!=0&&(f.access&ACC_STATIC)==0))continue;
            int writes=0;boolean constructor=false;
            for(MethodNode f:node.methods){
                var ops=opcodes(f);
                for(int i=0;i<ops.size();i++)if(field(ops.get(i),PUTFIELD,node.name,name,"Ljava/lang/String;")){
                    writes++;
                    constructor|=f.name.equals("<init>")&&f.desc.equals("(ILjava/lang/String;)V")&&i>=2
                        &&ops.get(i-2) instanceof VarInsnNode self&&self.getOpcode()==ALOAD&&self.var==0
                        &&ops.get(i-1) instanceof VarInsnNode arg&&arg.getOpcode()==ALOAD&&arg.var==2;
                }
            }
            if(writes!=1||!constructor)continue;
            InsnList guard=new InsnList();LabelNode valid=new LabelNode();
            guard.add(new VarInsnNode(ALOAD,0));
            guard.add(new FieldInsnNode(GETFIELD,node.name,name,"Ljava/lang/String;"));
            guard.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureSpawnerRules","allows",
                    "(Ljava/lang/String;)Z",false));
            guard.add(new JumpInsnNode(IFNE,valid));guard.add(new InsnNode(ICONST_0));guard.add(new InsnNode(IRETURN));
            guard.add(valid);guard.add(new FrameNode(F_SAME,0,null,0,null));
            m.instructions.insert(guard);
            MethodNode getter=new MethodNode(ACC_PUBLIC|ACC_SYNTHETIC,"ll$fixedSpawnerTarget","()Ljava/lang/String;",null,null);
            getter.visitVarInsn(ALOAD,0);getter.visitFieldInsn(GETFIELD,node.name,name,"Ljava/lang/String;");getter.visitInsn(ARETURN);
            node.interfaces.add("com/legacybridge/FutureSpawnerRules$Target");node.methods.add(getter);
            System.out.println("FUTURE_FIXED_SPAWNER_TARGET "+node.name);
            return;
        }
    }






    private void rewriteStockBlockUseReplacement(ClassNode node){
        if(!derives(node.name,"BaseMod"))return;
        final Member use=new Member("M","a","(Lul;Lsz;Lrv;IIII)Z");
        for(MethodNode m:node.methods){
            var ops=opcodes(m);var targets=branchTargets(m);
            for(int i=0;i+11<ops.size();i++){
                if(!field(ops.get(i),GETSTATIC,"sv","f","[Lsv;"))continue;
                Integer slot=constantInteger(ops.get(i+1));
                if(slot==null||slot<0||slot>=256||ops.get(i+2).getOpcode()!=ACONST_NULL
                        ||ops.get(i+3).getOpcode()!=AASTORE||!field(ops.get(i+4),GETSTATIC,"sv","f","[Lsv;")
                        ||!slot.equals(constantInteger(ops.get(i+5)))
                        ||!(ops.get(i+6) instanceof TypeInsnNode type)||type.getOpcode()!=NEW||!modType(type.desc)
                        ||ops.get(i+7).getOpcode()!=DUP||!slot.equals(constantInteger(ops.get(i+8)))
                        ||!method(ops.get(i+9),INVOKESPECIAL,type.desc,"<init>","(I)V"))continue;
                Header h=authored.get(type.desc);
                if(h==null||h.parents.isEmpty()||!h.parents.get(0).equals("sv")
                        ||!h.declarations.containsKey(use)||h.declarations.keySet().stream().anyMatch(k->
                            k.kind.equals("M")&&!k.name.startsWith("<")&&!k.equals(use)&&declaration("sv",k)!=null))continue;
                int end=-1;
                for(int j=i+10;j<Math.min(i+24,ops.size());j++){
                    var n=ops.get(j);
                    if(n.getOpcode()==AASTORE){end=j;break;}
                    if(constantInteger(n)!=null||n instanceof LdcInsnNode l&&l.cst instanceof String)continue;
                    if(n instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL
                            &&(call.owner.equals(type.desc)||call.owner.equals("sv"))
                            &&Set.of("(II)Lsv;","(I)Lsv;","(Ljava/lang/String;)Lsv;").contains(call.desc))continue;
                    break;
                }
                if(end<0||!straight(ops.get(i),ops.get(end),targets))continue;
                for(int k=0;k<=4;k++)m.instructions.remove(ops.get(i+k));
                m.instructions.set(ops.get(end),new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureStockUse",
                        "declare","(ILsv;)V",false));
                System.out.println("B181_STOCK_BLOCK_USE_REPLACEMENT "+type.desc+" slot="+slot);
                return;
            }
        }
    }



    private static void blockTableReads(ClassNode node,boolean release){
        String block=release?"pb":"lr",desc="[L"+block+";";
        for(MethodNode m:node.methods){
            boolean table=false,load=false;
            for(AbstractInsnNode insn:m.instructions){
                if(insn instanceof FieldInsnNode f && f.getOpcode()==GETSTATIC &&
                   f.owner.equals(block) && f.name.equals("m") && f.desc.equals(desc))table=true;
                if(insn.getOpcode()==AALOAD)load=true;
            }
            if(!table || !load)continue;
            try {
                var analyzer=new Analyzer<SourceValue>(new SourceInterpreter(ASM9){
                    @Override public SourceValue copyOperation(AbstractInsnNode insn,SourceValue v){
                        return switch(insn.getOpcode()){
                            case ALOAD,ASTORE,DUP -> v;
                            default -> super.copyOperation(insn,v);
                        };
                    }
                });
                var frames=analyzer.analyze(node.name,m);
                var insns=m.instructions.toArray();
                for(int i=0;i<insns.length;i++){
                    var frame=frames[i];
                    if(insns[i].getOpcode()!=AALOAD || frame==null || frame.getStackSize()<2)continue;
                    var sources=frame.getStack(frame.getStackSize()-2).insns;
                    if(sources.size()!=1 || !(sources.iterator().next() instanceof FieldInsnNode f) ||
                       f.getOpcode()!=GETSTATIC || !f.owner.equals(block) || !f.name.equals("m") ||
                       !f.desc.equals(desc))continue;
                    m.instructions.insertBefore(insns[i],new IntInsnNode(BIPUSH,release?124:109));
                    m.instructions.set(insns[i],new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureContent",
                        "blockAt","("+desc+"II)L"+block+";",false));
                }
            }catch(AnalyzerException ignored){

            }
        }
    }

    private static boolean worldBlockCall(MethodNode m,AbstractInsnNode n,boolean release){
        if(!(n instanceof MethodInsnNode c))return false;
        boolean access=c.getOpcode()==INVOKEINTERFACE && c.owner.equals(release?"ali":"adg");
        if(!access && (c.getOpcode()!=INVOKEVIRTUAL || !c.owner.equals(release?"xd":"rv")))return false;
        String target,desc="(L"+c.owner+";"+c.desc.substring(1);
        switch(c.name+c.desc){
            case "a(III)I" -> {
                target=access?"futureAccessId":"futureId";
                m.instructions.insertBefore(n,new IntInsnNode(BIPUSH,release?124:109));
                desc="(L"+c.owner+";IIII)I";
            }
            case "e(III)I" -> target=access?"futureAccessData":"futureData";
            case "c(IIII)Z","f(IIII)V" -> {
                if(access)return false;
                target=c.name.equals("c")?"futureSetData":"futureNotifyData";
            }
            case "d(IIII)Z","g(IIII)Z","b(IIIII)Z","d(IIIII)Z" -> {
                if(access)return false;
                boolean plain=c.desc.equals("(IIII)Z");
                if(plain)m.instructions.insertBefore(n,new InsnNode(ICONST_0));
                boolean notify=c.name.equals(plain?"g":"d");
                m.instructions.insertBefore(n,new InsnNode(notify?ICONST_1:ICONST_0));
                m.instructions.insertBefore(n,new IntInsnNode(BIPUSH,release?124:109));
                target="futurePlace";
                desc="(L"+c.owner+";IIIIIZI)Z";
            }
            default -> {return false;}
        }
        m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge",target,desc,false));
        return true;
    }



    private static boolean chunkCall(MethodNode m,AbstractInsnNode n,boolean release){
        String chunk=release?"ack":"vy",tile=release?"kw":"ij";
        String access="com/legacybridge/FutureChunks";
        if(n instanceof FieldInsnNode f && f.getOpcode()==GETFIELD && f.owner.equals(chunk)){
            String target=null;
            if(f.desc.equals("I") && f.name.equals(release?"g":"l"))target="x";
            if(f.desc.equals("I") && f.name.equals(release?"h":"m"))target="z";
            if(f.desc.equals(release?"Lxd;":"Lrv;") && f.name.equals(release?"e":"f"))target="world";
            if(target==null)return false;
            m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,access,target,"(L"+chunk+";)"+f.desc,false));
            return true;
        }
        if(!(n instanceof MethodInsnNode c) || c.getOpcode()!=INVOKEVIRTUAL || !c.owner.equals(chunk))return false;
        String target=switch(c.name+c.desc){
            case "a(III)I" -> "id";
            case "c(III)I" -> release?"data":null;
            case "b(III)I" -> release?null:"data";
            case "a(IIII)Z","a(IIIII)Z" -> "setBlock";
            case "b(IIII)Z" -> release?"setData":null;
            case "b(IIII)V" -> release?null:"setBetaData";
            case "f(III)V" -> release?"removeTile":null;
            case "e(III)V" -> release?null:"removeTile";
            default -> null;
        };
        if(c.name.equals(release?"e":"d") && c.desc.equals("(III)L"+tile+";"))target="getTile";
        if(c.name.equals("a") && c.desc.equals("(IIIL"+tile+";)V"))target="putTile";
        if(target==null)return false;
        String desc="(L"+chunk+";"+c.desc.substring(1);
        if(target.equals("id") || target.equals("setBlock")){
            boolean read=target.equals("id");
            if(!read && c.desc.equals("(IIII)Z"))m.instructions.insertBefore(c,new InsnNode(ICONST_0));
            m.instructions.insertBefore(c,new IntInsnNode(BIPUSH,release?124:109));
            target=read?"sourceId":"sourceSet";
            desc="(L"+chunk+";"+(read?"IIII)I":"IIIIII)Z");
        }
        m.instructions.set(c,new MethodInsnNode(INVOKESTATIC,access,target,desc,false));
        return true;
    }

    private byte[] transform(ClassNode node) throws IOException {
        blockTableReads(node,generation==Generation.R125);
        guardFixedSpawnerTarget(node);
        if(generation==Generation.B181)rewriteStockBlockUseReplacement(node);
        if(generation==Generation.B181){if(exactSneakHeldCallback(node))sneakHeldClasses.add(node.name.replace('/','.'));rewriteExactTypedInteractionOperations(node);}
        boolean release=generation==Generation.R125;
        String packs=release?"gi":"er",pack=release?"h":"g";
        String player=release?"yw":"sz",world=release?"xd":"rv";
        String entityItem=release?"fq":"ee",stack=release?"aan":"ul";
        String tile=release?"kw":"ij",tileTag=release?"ady":"xb";
        for (MethodNode method:node.methods) for (AbstractInsnNode n:method.instructions.toArray()) {
            if(chunkCall(method,n,release)||worldBlockCall(method,n,release))continue;
            if(n instanceof MethodInsnNode c && c.getOpcode()==INVOKESTATIC &&
                (c.owner.equals("ModLoader")||c.owner.equals(SRC+"ModLoader"))){
                boolean isLoaded=c.name.equals("isModLoaded") && c.desc.equals("(Ljava/lang/String;)Z");
                if(isLoaded || c.name.equals("getLoadedMods") && c.desc.equals("()Ljava/util/List;")){
                    method.instructions.insertBefore(n,new LdcInsnNode(generation.sourceVersion));
                    method.instructions.set(n,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureContent",
                        isLoaded?"isModLoaded":"loadedMods",isLoaded?"(Ljava/lang/String;Ljava/lang/String;)Z":
                        "(Ljava/lang/String;)Ljava/util/List;",false));
                    continue;
                }
            }


            if(n instanceof MethodInsnNode c && c.getOpcode()==INVOKEVIRTUAL &&
                (c.name.equals("a")||c.name.equals("b")) && c.desc.equals("(L"+tileTag+";)V")
                && derives(c.owner,tile)){
                method.instructions.set(c,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureTileData",
                    c.name.equals("a")?"read":"write","(L"+tile+";L"+tileTag+";)V",false));
                continue;
            }




            if(n instanceof LdcInsnNode literal&&literal.cst instanceof Type t&&t.getSort()==Type.OBJECT
                    && "yo".equals(symbols.names.get(t.getInternalName()))&&!modType(t.getInternalName())){
                AbstractInsnNode next=n.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                boolean soundQuery=Arrays.stream(method.instructions.toArray()).anyMatch(a->a instanceof LdcInsnNode l
                        &&l.cst instanceof Type x&&x.getSort()==Type.OBJECT&&"paulscode/sound/SoundSystem".equals(x.getInternalName()));
                if(soundQuery&&next instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL
                        &&"java/lang/Class".equals(call.owner)&&"getDeclaredFields".equals(call.name)
                        &&"()[Ljava/lang/reflect/Field;".equals(call.desc)){
                    literal.cst=Type.getObjectType("net/minecraft/client/sound/SoundEngine");
                }
            }



            if(release && n instanceof FieldInsnNode cap && cap.getOpcode()==GETFIELD
                && cap.owner.equals(player) && cap.name.equals("aT") && cap.desc.equals("Lqu;")
                && cap.getNext() instanceof FieldInsnNode flag && flag.getOpcode()==GETFIELD
                && flag.owner.equals("qu") && flag.desc.equals("Z")
                && Set.of("a","c","d").contains(flag.name)){
                String query=switch(flag.name){case "a" -> "invulnerable";case "c" -> "canFly";default -> "creative";};
                method.instructions.set(cap,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FuturePlayerActions",
                    query,"(L"+player+";)Z",false));
                method.instructions.remove(flag);
                continue;
            }
            if(release && n instanceof MethodInsnNode drop && drop.getOpcode()==INVOKEVIRTUAL
                && derives(drop.owner,player) && drop.name.equals("a")
                && (drop.desc.equals("(Laan;)Lfq;")||drop.desc.equals("(Laan;Z)Lfq;"))
                && !declaresLocally(drop.owner,new Member("M",drop.name,drop.desc))){
                method.instructions.set(drop,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FuturePlayerActions",
                    "drop","(L"+player+";"+drop.desc.substring(1),false));
                continue;
            }
            if (release && n instanceof FieldInsnNode tag && tag.owner.equals("aan") && tag.name.equals("d")
                    && tag.desc.equals("Lady;") && (tag.getOpcode()==GETFIELD || tag.getOpcode()==PUTFIELD)) {
                boolean read=tag.getOpcode()==GETFIELD;
                method.instructions.set(tag,new MethodInsnNode(INVOKEVIRTUAL,tag.owner,
                    read?"getTagCompound":"setTagCompound",read?"()Lady;":"(Lady;)V",false));
                continue;
            }
            if (n instanceof FieldInsnNode f && f.owner.equals(entityItem) && f.name.equals("a")
                    && f.desc.equals("L"+stack+";") && (f.getOpcode()==GETFIELD || f.getOpcode()==PUTFIELD)) {
                boolean get=f.getOpcode()==GETFIELD;
                method.instructions.set(f,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge",
                    get?"getEntityItemStack":"setEntityItemStack","(L"+entityItem+";"+(get?")"+f.desc:f.desc+")V"),false));
                continue;
            }
            if(release && n instanceof FieldInsnNode screen && screen.owner.equals(GAME)
                    && screen.name.equals("s") && screen.desc.equals("Lvp;")
                    && (screen.getOpcode()==GETFIELD || screen.getOpcode()==PUTFIELD)){
                boolean read=screen.getOpcode()==GETFIELD;
                method.instructions.set(screen,new MethodInsnNode(INVOKESTATIC,
                    read?SRC+"FutureClientAccess":"com/legacybridge/LegacyGuiBridge",
                    read?"currentScreen":"setCurrentScreen",
                    "(L"+GAME+";"+(read?")Lvp;":"Lvp;)V"),false));
                continue;
            }
            if(release && n instanceof TypeInsnNode type && type.getOpcode()==INSTANCEOF && type.desc.equals("sr")){
                method.instructions.set(type,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess",
                    "isCreativeInventory","(Ljava/lang/Object;)Z",false));
                continue;
            }
            if(n instanceof FieldInsnNode f && f.getOpcode()==GETFIELD) {
                if (f.owner.equals(GAME) && f.desc.equals("L"+packs+";") && f.name.equals(release?"E":"D")) {
                    method.instructions.set(f,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess","packs",
                        "(L"+GAME+";)"+f.desc,false));
                    continue;
                }
                if (f.owner.equals(packs) && f.name.equals("a") && f.desc.equals("L"+pack+";")) {
                    method.instructions.set(f,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess","selected",
                        "(L"+packs+";)"+f.desc,false));
                    continue;
                }
            }
            if (n instanceof MethodInsnNode c) {
                if (c.name.equals("openGui") && c.desc.equals("(LBaseMod;IL"+world+";III)V")
                    && c.getOpcode()==INVOKEVIRTUAL && derives(c.owner,player) && !declaresLocally(c.owner,new Member("M",c.name,c.desc))) {
                    method.instructions.set(c,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess","openGui",
                        "(L"+player+";"+c.desc.substring(1),false));
                    continue;
                }
                if (release && c.owner.equals("at") && c.name.equals("a") && c.getOpcode()==INVOKESTATIC &&
                    (c.desc.equals("(Lady;)[B") || c.desc.equals("([B)Lady;"))) {
                    c.owner=SRC+"FutureNBT";
                    c.name=c.desc.endsWith("[B")?"compress":"decompress";
                    continue;
                }
                if (release && c.owner.equals("nl") && c.name.equals("a") && c.desc.equals("(Ljava/lang/String;III)I") && c.getOpcode()==INVOKEVIRTUAL) {
                    method.instructions.set(c,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess",
                        "drawWithShadow","(Lnl;Ljava/lang/String;III)I",false));
                    continue;
                }
                if (c.owner.equals(release?"ki":"hw") && c.name.equals("b") && c.desc.equals("()F") && c.getOpcode()==INVOKEVIRTUAL) {
                    method.instructions.set(c,new MethodInsnNode(INVOKESTATIC,SRC+"FutureClientAccess","reach","(Ljava/lang/Object;)F",false));
                    continue;
                }
                if (release && c.owner.equals(GAME)) {
                    if(c.name.equals("a") && c.desc.equals("(Lvp;)V") && c.getOpcode()==INVOKEVIRTUAL) {
                        method.instructions.set(c,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyGuiBridge",
                            "displayGuiScreen","(L"+GAME+";Lvp;)V",false));
                        continue;
                    }
                    if(c.name.equals("C") && c.desc.equals("()Ljava/lang/String;") && c.getOpcode()==INVOKESTATIC) {
                        c.owner=SRC+"FutureClientAccess";
                        c.name="sourceVersion";
                    }
                }
            }
            if (n instanceof MethodInsnNode c && c.name.equals("setTextureFile") && c.desc.equals("(Ljava/lang/String;)V")
                && c.getOpcode()==INVOKEVIRTUAL && !declaresLocally(c.owner,new Member("M",c.name,c.desc))) {
                String item=generation==Generation.R125?"yr":"sv";
                String block=generation==Generation.R125?"pb":"lr";
                String type=derives(c.owner,item)?item:derives(c.owner,block)?block:null;
                if(type!=null){
                    c.desc="(Ljava/lang/String;)L"+type+";";
                    method.instructions.insert(c,new InsnNode(POP));
                }
            }
            if (n instanceof MethodInsnNode c && c.getOpcode()==INVOKESPECIAL && c.name.equals("<init>"))
            {

                if (c.desc.equals("(Z)V") && "yh".equals(symbols.names.get(c.owner))) {
                    method.instructions.insertBefore(c,new InsnNode(POP));
                    c.desc="()V";
                }
                shiftItemConstructor(method,c,method.maxLocals);
            }
            if (n instanceof FieldInsnNode get && get.getOpcode()==GETFIELD) {
                Key key=declaration(get.owner,new Member("F",get.name,get.desc));
                if (key!=null && "gp".equals(symbols.names.get(key.owner)) &&
                    "e".equals(symbols.members.get(key)) && get.desc.startsWith("L")) {
                    method.instructions.set(get,new MethodInsnNode(INVOKEVIRTUAL,get.owner,"ll$inventory","()"+get.desc,false));
                    continue;
                }
            }
            if (n instanceof FieldInsnNode get && get.getOpcode()==GETSTATIC) {
                Key key=declaration(get.owner,new Member("F",get.name,get.desc));
                Integer id=key==null?null:symbols.extraStock.get(key);
                if (id!=null) {
                    if(!Set.of(98,107,108,109,112,114,123,124,361).contains(id))issue("source-only stock ID "+id+" (no BTA item)");
                    method.instructions.insertBefore(get,new LdcInsnNode(id));
                    method.instructions.set(get,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureContent",
                        id<256?"stockBlock":"stockItem","(I)"+get.desc,false));
                    continue;
                }
            }
            if (n instanceof FieldInsnNode f && f.getOpcode()==PUTFIELD) {
                Key field=declaration(f.owner,new Member("F",f.name,f.desc));


                if(field!=null && field.owner.equals(tile) && symbols.getters.contains(field)){
                    String setter=switch(f.name){
                        case "j" -> "setX";
                        case "k" -> "setY";
                        case "l" -> "setZ";
                        case "i" -> "setWorld";
                        default -> null;
                    };
                    if(setter!=null && f.desc.equals(setter.equals("setWorld")?"L"+world+";":"I")){
                        method.instructions.set(f,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureTileData",
                            setter,"(L"+tile+";"+f.desc+")V",false));
                        continue;
                    }
                }
                if (field!=null && symbols.getters.contains(field)) throw new IOException("Cannot write mapped read-only field "+f.owner+"."+f.name);
            }
            if (n instanceof MethodInsnNode c && generation==Generation.R125 && c.owner.equals("adz")
                && c.name.equals("a") && c.desc.equals("()I") && c.getOpcode()==INVOKEVIRTUAL) {

                c.desc="()V";
                if (c.getNext()!=null && c.getNext().getOpcode()==POP) method.instructions.remove(c.getNext());
                else { method.instructions.insert(c,new InsnNode(ICONST_0)); issue("Tessellator.draw byte count unavailable"); }
            }
        }
        ClassNode mapped=new ClassNode();
        node.accept(new ClassRemapper(mapped,this));
        if(generation==Generation.B181&&derives(node.name,"vb"))
            mapped.interfaces.add("com/legacybridge/FutureFenceRules$Fence");
        if (derives(node.name,"BaseMod")) {
            mapped.interfaces.add(SRC+"FutureTickHook");
            tickBridge(mapped,false);
            tickBridge(mapped,true);
        }
        if(derives(node.name,release?"agy":"zt"))
            mapped.interfaces.add("com/legacybridge/FutureGameplay$Machine");
        if(derives(node.name,release?"pb":"lr") && has(mapped,"getBlockDropped","(Lfd;IIIII)Ljava/util/ArrayList;"))
            mapped.interfaces.add("com/legacybridge/FutureGameplay$CustomDrops");
        if(derives(node.name,release?"pb":"lr") && publicInstance(mapped,"removeBlockByPlayer","(Lfd;Lgs;III)Z"))
            mapped.interfaces.add("com/legacybridge/FutureGameplay$PlayerRemoval");
        if(derives(node.name,release?"yr":"sv") && publicInstance(mapped,"onBlockStartBreak","(Liz;IIILgs;)Z"))
            mapped.interfaces.add("com/legacybridge/FutureGameplay$BreakTool");

        if (derives(node.name,release?"dd":"cf") && has(mapped,"a","(I)Liz;")
                && !has(mapped,"transferStackInSlot","(Lgs;I)Liz;")) {
            MethodNode shift=new MethodNode(ACC_PUBLIC|ACC_SYNTHETIC,"transferStackInSlot","(Lgs;I)Liz;",null,null);
            shift.visitVarInsn(ALOAD,0);
            shift.visitVarInsn(ILOAD,2);
            shift.visitMethodInsn(INVOKEVIRTUAL,mapped.name,"a","(I)Liz;",false);
            shift.visitInsn(ARETURN);
            mapped.methods.add(shift);
        }
        Set<String> signatures=new HashSet<>();
        for (MethodNode m:mapped.methods) if (!signatures.add(m.name+m.desc))
            throw new IOException("Ambiguous mapped methods in "+node.name+"."+m.name+m.desc);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        mapped.accept(writer);
        return writer.toByteArray();
    }


    public static ZipFile openForIndex(File archive) throws IOException { return LegacyArchiveLayout.open(archive); }

    private static String safePath(String raw) throws IOException {
        String path = LegacyArchiveLayout.normalize(raw);
        if (path.isBlank() || path.startsWith("/") || path.contains(":") || path.indexOf('\0')>=0 ||
            path.contains("//") || Arrays.stream(path.split("/")).anyMatch(s->s.equals("..") || s.equals(".")))
            throw new IOException("Unsafe archive path "+raw);
        return path;
    }

    private static boolean unsupportedMetadata(String path) {
        return path.equals("fabric.mod.json") || path.equals("quilt.mod.json") || path.equals("meta-inf/mods.toml")
            || path.equals("meta-inf/neoforge.mods.toml") || path.equals(FutureLegacyNormalization.MARKER.toLowerCase(Locale.ROOT)) || path.equals(FutureLegacyNormalization.SNEAK_HELD.toLowerCase(Locale.ROOT));
    }

    private static boolean reservedClass(String name) {
        return name.startsWith("java/") || name.startsWith("javax/") || name.startsWith("com/legacybridge/")
            || name.startsWith("legacybridge/") || name.startsWith("org/objectweb/asm/") || name.startsWith("net/fabricmc/")
            || name.startsWith("net/minecraft/client/") || name.startsWith("net/minecraft/core/")
            || name.startsWith("legacybridge_") || name.startsWith("org/spongepowered/");
    }

    private void index(ClassNode node) throws IOException {
        if (symbols.game.containsKey(node.name) || symbols.beta.contains(node.name) || symbols.names.containsKey(node.name)
            || reservedClass(node.name) || LOADER.contains(node.name))
            throw new IOException("Game, runtime or loader replacement "+node.name);
        Header header = new Header(node.superName,node.interfaces);
        for (FieldNode f:node.fields) header.declarations.put(new Member("F",f.name,f.desc),f.access);
        for (MethodNode m:node.methods) header.declarations.put(new Member("M",m.name,m.desc),m.access);
        if (authored.put(node.name,header)!=null) throw new IOException("Duplicate class "+node.name);
    }

    private static void write(ZipOutputStream out, String name, byte[] bytes) throws IOException {
        ZipEntry entry=new ZipEntry(name);
        entry.setTime(0L);
        out.putNextEntry(entry);
        out.write(bytes);
        out.closeEntry();
    }

    private void convert(Path source,Path target) throws IOException {
        Map<String,ClassNode> classes=new TreeMap<>();
        Map<String,byte[]> assets=new TreeMap<>();
        Set<String> seen=new HashSet<>();
        Set<String> roots=new HashSet<>();
        int total=0;
        try (ZipFile zip=LegacyArchiveLayout.open(source.toFile())) {
            if (zip.size()>MAX_ENTRIES) throw new IOException("Too many archive entries");
            var entries=zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry=entries.nextElement();
                if (entry.isDirectory()) continue;
                String path=safePath(entry.getName());
                if (!seen.add(path)) throw new IOException("Duplicate entry "+path);
                String lower=path.toLowerCase(Locale.ROOT);
                if (unsupportedMetadata(lower)) throw new IOException("Already converted or incompatible loader metadata "+path);
                if (LegacyArchiveLayout.ignored(path) || LegacyArchiveLayout.otherBuild(path) ||
                    lower.startsWith("meta-inf/") || lower.endsWith(".java") || lower.endsWith(".jar") ||
                    lower.endsWith(".zip") || lower.endsWith("module-info.class")) continue;
                if (entry.getSize()>MAX_FILE || entry.getSize()>MAX_TOTAL-total) throw new IOException("Oversized input "+path);
                if(target==null && !path.endsWith(".class"))continue;
                byte[] bytes;
                try (InputStream in=zip.getInputStream(entry)) {
                    bytes=in.readNBytes(Math.min(MAX_FILE,MAX_TOTAL-total)+1);
                }
                if (bytes.length>MAX_FILE || (total+=bytes.length)>MAX_TOTAL) throw new IOException("Archive exceeds size limits");
                if (!path.endsWith(".class")) { assets.put(path,bytes); continue; }
                ClassReader reader=new ClassReader(bytes);
                String name=reader.getClassName();
                String root=LegacyArchiveLayout.root(path,name);
                if (root==null) throw new IOException("Class name does not match path "+path);
                if (LegacyArchiveLayout.optional(root)) continue;
                if (LegacyArchiveLayout.referencesGeneratedFutureAdapter(zip,entry))
                    throw new IOException("Reserved generated adapter in input "+path);
                ClassNode node=new ClassNode();
                reader.accept(node,target==null ? ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES : 0);
                index(node);
                if(target==null) continue;
                classes.put(name,node);
                roots.add(root);
                String simple=name.substring(name.lastIndexOf('/')+1);
                if (simple.startsWith("mod_") && !simple.contains("$") && LegacyArchiveLayout.constructible(reader))
                    entrypoints.add(name);
            }
        }
        if(authored.isEmpty())throw new IOException("No client classes in archive");
        if(target==null)return;


        if ((entrypoints.isEmpty() && peers.isEmpty()) || (!entrypoints.isEmpty() && entrypoints.stream().noneMatch(n->derives(n,"BaseMod"))))
            throw new IOException("No mod_* with a no-arg constructor extending BaseMod, BaseModMp or forge.NetworkMod");
        String prefix=roots.size()==1?roots.iterator().next():"";
        try (ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(target,StandardOpenOption.CREATE_NEW))) {
            for (var entry:classes.entrySet()) write(out,physical(entry.getKey())+".class",transform(entry.getValue()));
            for (var asset:assets.entrySet()) {
                String name=asset.getKey();
                if (!prefix.isEmpty() && name.startsWith(prefix)) name=name.substring(prefix.length());
                String lower=name.toLowerCase(Locale.ROOT);
                if (unsupportedMetadata(lower) || lower.startsWith("meta-inf/") || lower.startsWith("__ll_"))
                    throw new IOException("Reserved metadata in client tree "+name);
                write(out,name,asset.getValue());
            }
            write(out,FutureLegacyNormalization.MARKER,(generation.sourceVersion+"\n").getBytes(StandardCharsets.UTF_8));
            if(!sneakHeldClasses.isEmpty()){byte[] caps=(String.join("\n",sneakHeldClasses)+"\n").getBytes(StandardCharsets.UTF_8);if(caps.length>65536)throw new IOException("Too many original activation capabilities");write(out,FutureLegacyNormalization.SNEAK_HELD,caps);}
        }
    }

    public static List<String> normalize(Generation generation, Path map,Path input,Path output) throws IOException {
        return normalize(generation,map,input,output,null,new TreeSet<>());
    }
    public static List<String> normalize(Generation generation, Path map, Path input, Path output,
                                         DependencyIndex index,Set<String> links) throws IOException {
        FutureArchiveNormalizer remapper=new FutureArchiveNormalizer(generation,map);
        if (index!=null) {
            if(index.generation!=generation || !index.map.equals(map))throw new IOException("Wrong future dependency index");
            remapper.peers=index.headers;
            remapper.relocated=index.relocated;
        }
        try { remapper.convert(input,output); }
        catch (RuntimeException e) { throw new IOException("Invalid "+generation.sourceVersion+" archive: "+e,e); }
        links.addAll(remapper.links);
        return List.copyOf(remapper.unresolved);
    }
}
