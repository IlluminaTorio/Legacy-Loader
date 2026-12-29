package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;





public final class LegacyOreHostCompat {
    private static final String ORIGINAL_ALCHEMY = "072d591e192cf9ea54f514b584601323b7e67699d17c94ced84f03a367a186f0";
    private static final String[] ORES={"oreCopper","oreSilver","oreTin","oreLead","oreMercury"};
    private static final String ORIGINAL_IC2 = "729e12bdf0bffe8d14d89d33c3256b3256f8b9535a6368f2c96338119490d3a8";
    private static final String ORIGINAL_IC2_BLOCK = "d277878804d8a6e2488d9dd3742d6ebc7bc9f442150d3f6a1396d6f281ec553c";
    private static final String[] IC2_ORES={"blockOreCopper","blockOreTin","blockOreUran"};
    private static final String[] IC2_PIXELS={
        "76cb91365e42056bbbf8291bcebbd5493bd52629d9433b78d7a7c25bec770efb",
        "5556398e79c1b6660370826240bfe7b5d90f06c8346b8c2830d675a3d2e8e9bc",
        "cb303711a833ba4a4aefc15ba497cbf3e927a4dc7563bbfe82b73956381da425"};

    private static final String[] ORE_PIXELS={
        "963460e30665de9403b1094af729d133d89ce3bddaa67ab879f0eaf68a6fc50a",
        "511c45afcca7446ee5de0599161acf2a5f1110f3f05cd3067ddc7de53c876a4e",
        "33db4da576503646e0bd0271b8666e93181db9b7b9136509d890ee234f559b4a",
        "30990a9e3d943e857c8cfeefe2b0fe32bcefc50c55e95bfb22a90c9dce451819",
        "713396740e774dec6f8afa54270e7907064fb14d8154e71904e1739518ea3a80"};



    private static final byte[] MASK=HexFormat.of().parseHex("00000000080c0180000006301f30000060c001e00800001800fc186000000000");
    private static final String[] ROCKS={"stone","basalt","limestone","granite","marble","permafrost"};
    private static volatile Map<Object,Boolean> tagged = new IdentityHashMap<>();
    private static volatile Map<Object,Boolean> automatic = new IdentityHashMap<>();
    private static final int AUTO_MARKER=0x80;
    private static final java.util.Set<String> SIMPLE_METHODS=java.util.Set.of(
        "idDropped","quantityDropped","damageDropped","getBlockTextureFromSide","getBlockTextureFromSideAndMetadata",
        "getRenderType","isOpaqueCube","renderAsNormalBlock","getRenderBlockPass","harvestBlock",
        "onEntityWalking","onEntityCollidedWithBlock");
    private LegacyOreHostCompat(){}



    static void prepare(Map<String,BufferedImage> original,Map<String,BufferedImage[]> sides, Map<String,BufferedImage[][]> variants) {
        Map<Object,Boolean> resolved=new IdentityHashMap<>();
        BufferedImage[] hosts=new BufferedImage[ROCKS.length];
        for(int i=1;i<hosts.length;i++) hosts[i]=loadNativeHost(ROCKS[i]);
        boolean art=true;for(int i=1;i<hosts.length;i++) art &= hosts[i]!=null;
        int alchemyCount=0,ic2Count=0,toolsCount=0;
        for(var container:LegacyModManager.loaded()) {
            if(!container.active())continue;
            boolean alchemy=container.entryClasses.contains("mod_Alchemy");
            boolean ic2=container.entryClasses.contains("mod_IC2");
            boolean tools=container.entryClasses.contains("mod_Ore")&&container.entryClasses.contains("mod_Armor")&&container.entryClasses.contains("mod_Tools");
            if((alchemy?1:0)+(ic2?1:0)+(tools?1:0)!=1)continue;
            String modClass=alchemy?"mod_Alchemy":ic2?"mod_IC2":"mod_Ore";
            String[] ores=alchemy?ORES:ic2?IC2_ORES:new String[]{"RubyOre","emeraldOre"},pixels=alchemy?ORE_PIXELS:ic2?IC2_PIXELS:new String[]{"5bd75c37084b8ee56c01db82b00c0a810db3d39bab38bda11b76626407dd8e47","5aec2dacf7f4fbb6b115389683da8775bd4970cfb3d835aaa1d34ac0678164d0"};
            try(var zip=LegacyArchiveLayout.open(container.jar)) {
                String root=container.classRoot==null?"":container.classRoot;
                var entry=zip.getEntry(root+modClass+".class");
                if(entry==null||!(alchemy?ORIGINAL_ALCHEMY:ic2?ORIGINAL_IC2:"13c3a09673bda0e15e921f6efdf6cd74c6e0f66780c03916ab7a29c1963fd956").equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(zip,entry)))))continue;
                Class<?> blockClass=net.minecraft.src.Block.class;
                if(ic2){
                    var blockEntry=zip.getEntry(root+"ic2/BlockTex.class");
                    if(blockEntry==null||!ORIGINAL_IC2_BLOCK.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(zip,blockEntry)))))continue;
                    blockClass=Class.forName("ic2.BlockTex",false,container.classLoader);
                }
                var clazz=Class.forName(modClass,false,container.classLoader);
                for(int i=0;i<ores.length;i++) {
                    Object shim=clazz.getField(ores[i]).get(null);
                    if(shim==null||(!tools&&shim.getClass()!=blockClass)||tools&&!shim.getClass().getName().equals(i==0?"BlockRubyOre":"BlockGreenOre"))continue;
                    var p=LegacyContentRegistry.blockOf(shim);
                    if(p==null||!p.registered||!container.id.equals(p.modId)||!(p.btaBlock instanceof Block<?>))continue;
                    String key=p.modId+":"+p.slug;
                    var sprite=original.get(key);
                    if(sprite==null||!pixels[i].equals(pixelHash(sprite))||variants.containsKey(key))continue;
                    resolved.put(shim,Boolean.TRUE);resolved.put(p.btaBlock,Boolean.TRUE);if(alchemy)alchemyCount++;else if(ic2)ic2Count++;else toolsCount++;
                    if(art){
                        BufferedImage[][] faces=new BufferedImage[16][];
                        for(int meta=1;meta<hosts.length;meta++){
                            var face=composite(sprite,hosts[meta]);
                            faces[meta]=new BufferedImage[6];Arrays.fill(faces[meta],face);
                        }

                        variants.put(key,faces);
                    }
                }
            }catch(Exception|LinkageError e){Logger.warn("[ore hosts] exact "+modClass+" variant setup failed: "+e);}
        }
        Map<Object,Boolean> discovered=new IdentityHashMap<>();
        BufferedImage betaStone=loadBetaStone();
        int genericCount=0;
        if(betaStone!=null)for(var p:LegacyContentRegistry.blocks()){
            if(!p.registered||resolved.containsKey(p.shimBlock)||!(p.shimBlock instanceof net.minecraft.src.Block shim)
                    ||!(p.btaBlock instanceof Block<?> nativeBlock))continue;
            String key=p.modId+":"+p.slug;
            if(p.stationNamed){
                var authored=com.legacybridge.bridge.LegacyStationContent.authoredNfcHostSprite(shim);
                if(authored!=null&&!variants.containsKey(key)){
                byte[] originalMask=new byte[32];int bg=0;boolean opaque=true;
                for(int i=0;i<256;i++){int x=i%16,y=i/16,a=authored.getRGB(x,y);if((a>>>24)!=255){opaque=false;break;}if(a==betaStone.getRGB(x,y))bg++;else originalMask[i/8]|=(byte)(1<<(7-i%8));}
                if(!opaque||bg<190||bg>244)continue;
                resolved.put(shim,true);resolved.put(nativeBlock,true);discovered.put(shim,true);discovered.put(nativeBlock,true);genericCount++;
                if(art){var faces=new BufferedImage[16][];for(int meta=1;meta<hosts.length;meta++){BufferedImage face=composite(authored,hosts[meta],originalMask);faces[meta]=new BufferedImage[6];Arrays.fill(faces[meta],face);}variants.put(key,faces);}
                Logger.info("[ore hosts] Original NFC single-state ore "+key+" preserved foreground; host pixels="+bg);
                continue;
                }
            }
            if(variants.containsKey(key)||sides.containsKey(key))continue;
            var sprite=original.get(key);byte[] mask=discoverMask(p,sprite,betaStone);
            if(mask==null||!simpleOre(shim)||!singleKindBlockItem(p))continue;
            resolved.put(shim,true);resolved.put(nativeBlock,true);
            discovered.put(shim,true);discovered.put(nativeBlock,true);genericCount++;
            if(art){
                BufferedImage[][] faces=new BufferedImage[16][];
                for(int meta=1;meta<hosts.length;meta++){
                    var face=composite(sprite,hosts[meta],mask);
                    faces[meta]=new BufferedImage[6];Arrays.fill(faces[meta],face);
                }
                variants.put(key,faces);
            }
            Logger.info("[ore hosts] discovered "+key+" replaceable stone-background pixels="+(256-maskCount(mask)));
        }
        automatic=discovered;tagged=resolved;
        if(genericCount>0)Logger.info("[ore hosts] automatic variants enabled="+genericCount+" native rock assets="+art);
        if(alchemyCount>0)Logger.info("[ore hosts] Alchemy variants enabled="+alchemyCount+" native rock assets="+art);
        if(toolsCount>0)Logger.info("[ore hosts] Tools n Stuff variants enabled="+toolsCount+" native rock assets="+art);
        if(ic2Count>0)Logger.info("[ore hosts] IC2 variants enabled="+ic2Count+" native rock assets="+art);
    }

    private static BufferedImage loadBetaStone(){
        try(InputStream in=LegacyOreHostCompat.class.getResourceAsStream("/b173assets/terrain.png")){
            if(in==null)return null;var atlas=ImageIO.read(in);
            if(atlas==null||atlas.getWidth()!=256||atlas.getHeight()!=256)return null;
            return atlas.getSubimage(16,0,16,16);
        }catch(Exception e){Logger.warn("[ore hosts] original stone unavailable: "+e);return null;}
    }
    private static int maskCount(byte[] mask){int count=0;for(byte b:mask)count+=Integer.bitCount(b&255);return count;}



    private static byte[] discoverMask(LegacyContentRegistry.PendingBlock p, BufferedImage sprite,BufferedImage stone){
        if(sprite==null||sprite.getWidth()!=16||sprite.getHeight()!=16)return null;
        byte[] mask=new byte[32];int differing=0;
        for(int i=0;i<256;i++){
            int x=i%16,y=i/16,a=sprite.getRGB(x,y);
            if((a>>>24)!=255)return null;
            if(a!=stone.getRGB(x,y)){mask[i/8]|=(byte)(1<<(7-i%8));differing++;}
        }
        if(differing<12)return null;
        if(Arrays.equals(mask,MASK))return mask;
        String name=(p.slug+" "+p.display+" "+p.shimBlock.getClass().getSimpleName()).toLowerCase(java.util.Locale.ROOT);
        boolean oreHint=name.matches(".*(?:^|[^a-z])ore(?:[^a-z]|$).*")||name.contains("oreblock")||name.endsWith("ore");
        if(differing<=61&&oreHint)return mask;





        if(!oreHint)return null;
        if(256-differing<112)return regradedStoneMask(sprite,stone);
        java.util.Set<Integer> palette=new java.util.HashSet<>();
        for(int i=0;i<256;i++)palette.add(stone.getRGB(i%16,i/16));
        byte[] paletteMask=new byte[32];int background=0,chromatic=0;
        for(int i=0;i<256;i++){
            int a=sprite.getRGB(i%16,i/16);
            if(palette.contains(a)){background++;continue;}
            paletteMask[i/8]|=(byte)(1<<(7-i%8));
            int r=(a>>>16)&255,g=(a>>>8)&255,b=a&255;
            if(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>=20)chromatic++;
        }
        if(background<145||background>244||5*(256-differing)<4*background||chromatic<24)return null;
        return paletteMask;
    }




    private static byte[] regradedStoneMask(BufferedImage sprite,BufferedImage stone){
        var counts=new java.util.TreeMap<Integer,Map<Integer,Integer>>();
        for(int i=0;i<256;i++){
            int old=stone.getRGB(i%16,i/16)&255,a=sprite.getRGB(i%16,i/16);
            counts.computeIfAbsent(old,k->new java.util.HashMap<>()).merge(a,1,Integer::sum);
        }
        var dominant=new java.util.HashSet<Integer>();int alignment=0,total=0,last=-1,classes=0;
        for(var e:counts.entrySet()){
            int n=e.getValue().values().stream().mapToInt(Integer::intValue).sum();
            if(n<8)continue;
            var best=e.getValue().entrySet().stream().max(java.util.Map.Entry.comparingByValue()).orElseThrow();
            int a=best.getKey(),grey=grey(a);
            if(chroma(a)>4||Math.abs(grey-e.getKey())>16||grey<last||100*best.getValue()<65*n)return null;
            last=grey;alignment+=best.getValue();total+=n;classes++;dominant.add(a);
        }
        if(classes<4||dominant.size()<3||alignment*100<total*75)return null;
        var neutral=new java.util.HashMap<Integer,int[]>();
        for(int i=0;i<256;i++){
            int a=sprite.getRGB(i%16,i/16);if(chroma(a)>4)continue;
            int[] n=neutral.computeIfAbsent(a,k->new int[2]);n[0]++;
            if(Math.abs(grey(a)-(stone.getRGB(i%16,i/16)&255))<=12)n[1]++;
        }
        for(var e:neutral.entrySet())if(e.getValue()[0]>=2&&10*e.getValue()[1]>=9*e.getValue()[0])dominant.add(e.getKey());
        byte[] mask=new byte[32];int background=0,chromatic=0;
        for(int i=0;i<256;i++){
            int a=sprite.getRGB(i%16,i/16);
            if(dominant.contains(a)){background++;continue;}
            if(chroma(a)>=20)chromatic++;
            mask[i/8]|=(byte)(1<<(7-i%8));
        }
        return background>=145&&background<=244&&chromatic>=24?mask:null;
    }
    private static int grey(int a){return (((a>>>16)&255)+((a>>>8)&255)+(a&255))/3;}
    private static int chroma(int a){int r=(a>>>16)&255,g=(a>>>8)&255,b=a&255;return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));}





    private static boolean singleKindBlockItem(LegacyContentRegistry.PendingBlock p){
        if(!LegacyContentRegistry.usesCustomBlockItem(p))return true;
        var item=LegacyContentRegistry.originalBlockItem(p.btaBlock);
        if(item==null||item.hasSubtypes)return false;
        var owner=BridgeRuntime.ownerOfClass(item.getClass().getName());if(owner==null)return false;
        for(Class<?> c=item.getClass();c!=net.minecraft.src.ItemBlock.class;c=c.getSuperclass()){
            if(c==null)return false;
            for(var method:c.getDeclaredMethods()){
                if(java.lang.reflect.Modifier.isStatic(method.getModifiers())||method.isSynthetic()||method.isBridge())continue;
                if(!java.util.Set.of("onItemUse","getItemNameIS","getItemName").contains(method.getName()))return false;
            }
        }
        BridgeRuntime.pushOwner(owner);
        try{
            String name=null;
            for(int i=0;i<16;i++){
                if(item.getPlacedBlockMetadata(i)!=0)return false;
                String next=item.getItemNameIS(new net.minecraft.src.ItemStack(item,1,i));
                if(next==null||next.isBlank()||i>0&&!next.equals(name))return false;
                name=next;
            }
            return true;
        }catch(RuntimeException|LinkageError failure){return false;}
        finally{BridgeRuntime.popOwner();}
    }




    private static boolean simpleOre(net.minecraft.src.Block block){
        try{
            if(block.blockMaterial!=net.minecraft.src.Material.rock||block.getRenderType()!=0
                    ||!block.isOpaqueCube()||!block.renderAsNormalBlock()||block.getRenderBlockPass()!=0
                    ||block.minX!=0||block.minY!=0||block.minZ!=0||block.maxX!=1||block.maxY!=1||block.maxZ!=1)return false;
            for(int i=0;i<16;i++)if(block.hasTileEntity(i))return false;
            for(Class<?> c=block.getClass();c!=net.minecraft.src.Block.class;c=c.getSuperclass()){
                if(c==null)return false;
                for(var m:c.getDeclaredMethods()){
                    if(java.lang.reflect.Modifier.isStatic(m.getModifiers())||m.isSynthetic()||m.isBridge())continue;
                    if(!SIMPLE_METHODS.contains(m.getName()))return false;
                }
                if(!metadataIndependent(c))return false;
            }
            return true;
        }catch(Exception|LinkageError failure){return false;}
    }
    private static boolean metadataIndependent(Class<?> type)throws Exception{
        var owner=BridgeRuntime.ownerOfClass(type.getName());if(owner==null)return false;
        try(var zip=LegacyArchiveLayout.open(owner.jar)){
            String root=owner.classRoot==null?"":owner.classRoot;
            var original=zip.getEntry(root+type.getName().replace('.','/')+".class");if(original==null)return false;
            var node=new org.objectweb.asm.tree.ClassNode();
            new org.objectweb.asm.ClassReader(LegacyArchiveLayout.readClass(zip,original)).accept(node,0);
            for(var method:node.methods){
                if((method.access&org.objectweb.asm.Opcodes.ACC_STATIC)!=0)continue;
                int metadata=-1;
                if((method.name.equals("a")||method.name.equals("idDropped"))&&(method.desc.equals("(ILjava/util/Random;)I")||method.desc.equals("(ILjava/util/Random;I)I")))metadata=1;
                if((method.name.equals("b_")||method.name.equals("damageDropped"))&&method.desc.equals("(I)I"))metadata=1;
                if((method.name.equals("a")||method.name.equals("getBlockTextureFromSideAndMetadata"))&&method.desc.equals("(II)I"))metadata=2;




                if(method.desc.equals("(Lfd;IIILsn;)V")||method.desc.equals("(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/Entity;)V")){
                    for(var ins:method.instructions.toArray()){
                        if(ins.getOpcode()==org.objectweb.asm.Opcodes.PUTFIELD||ins.getOpcode()==org.objectweb.asm.Opcodes.PUTSTATIC)return false;
                        if(ins instanceof org.objectweb.asm.tree.MethodInsnNode call){
                            boolean sibling=call.owner.equals(node.name)&&call.desc.equals(method.desc);
                            boolean entity=call.owner.equals("sn")||call.owner.equals("net/minecraft/core/entity/Entity");
                            boolean random=call.owner.equals("java/util/Random");
                            if(!sibling&&!entity&&!random)return false;
                        }
                    }
                }
                if(metadata>=0)for(var instruction:method.instructions.toArray()){
                    if(instruction instanceof org.objectweb.asm.tree.VarInsnNode load&&load.var==metadata
                       &&load.getOpcode()==org.objectweb.asm.Opcodes.ILOAD)return false;
                    if(instruction instanceof org.objectweb.asm.tree.IincInsnNode inc&&inc.var==metadata)return false;
                }
            }
            return true;
        }
    }

    private static BufferedImage loadNativeHost(String name){
        try(InputStream in=Blocks.class.getResourceAsStream("/assets/minecraft/textures/block/"+name+".png")){
            if(in==null)return null;var image=ImageIO.read(in);
            return image!=null&&image.getWidth()==16&&image.getHeight()==16?image:null;
        }catch(Exception e){Logger.warn("[ore hosts] native rock texture "+name+": "+e);return null;}
    }
    private static String pixelHash(BufferedImage image){
        if(image.getWidth()!=16||image.getHeight()!=16)return "";
        var digest=LegacyArchiveCache.newDigest();
        for(int y=0;y<16;y++)for(int x=0;x<16;x++){
            int pixel=image.getRGB(x,y);digest.update((byte)(pixel>>>24));digest.update((byte)(pixel>>>16));digest.update((byte)(pixel>>>8));digest.update((byte)pixel);
        }
        return LegacyArchiveCache.hex(digest.digest());
    }
    static BufferedImage composite(BufferedImage original,BufferedImage host){return composite(original,host,MASK);}
    private static BufferedImage composite(BufferedImage original,BufferedImage host,byte[] mask){
        var image=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<256;i++){
            boolean ore=(mask[i/8]&(1<<(7-i%8)))!=0;
            int x=i%16,y=i/16;
            image.setRGB(x,y,(ore?original:host).getRGB(x,y));
        }
        return image;
    }
    public static boolean tagged(Object block){return tagged.containsKey(block);}
    public static boolean automatic(Object block){return automatic.containsKey(block);}
    public static boolean marked(Object block,int data){return automatic(block)&&data>AUTO_MARKER&&data<=AUTO_MARKER+5;}
    public static int legacyData(Object block,int data){return marked(block,data)?0:data;}
    public static int modelMeta(Block<?> block,int data){
        if(!automatic(block))return data&15;
        return marked(block,data)?data-AUTO_MARKER:0;
    }


    public static int metadata(Block<?> target,Block<?> host){
        if(!tagged(target))return 0;
        int meta=host==Blocks.BASALT?1:host==Blocks.LIMESTONE?2:host==Blocks.GRANITE?3:host==Blocks.MARBLE?4:host==Blocks.PERMAFROST?5:0;
        return meta>0&&automatic(target)?AUTO_MARKER|meta:meta;
    }
}
