package com.legacybridge;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.List;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;




public final class LegacyModPresentation {
    private LegacyModPresentation(){}
    public static final String ICON="legacybridge-modmenu-icon.png";
    private static final Map<String,String> TITLES=Map.ofEntries(
        Map.entry("ic2","IndustrialCraft 2"),Map.entry("ee","Equivalent Exchange"),Map.entry("fcbetterthanwolves","Better Than Wolves"),
        Map.entry("r2btwextras","Better Than Wolves Extras"),Map.entry("wirelessredstone","Wireless Redstone"),
        Map.entry("buildcraftcore","BuildCraft: Core"),Map.entry("buildcrafttransport","BuildCraft: Transport"),Map.entry("buildcraftfactory","BuildCraft: Factory"),Map.entry("buildcraftenergy","BuildCraft: Energy"),Map.entry("buildcraftbuilders","BuildCraft: Builders"),
        Map.entry("redpowercore","RedPower: Core"),Map.entry("redpowerwiring","RedPower: Wiring"),Map.entry("redpowerlogic","RedPower: Logic"),Map.entry("redpowerlighting","RedPower: Lighting"),Map.entry("redpowerarray","RedPower: Array"),
        Map.entry("moondimension","Moon Dimension"),Map.entry("beekeeping","Nandonalt's Beekeeping"),Map.entry("paxelaethercompt","Paxels for the Aether"),Map.entry("sliderweaponconfiguration","Slider Weapon Configuration"),Map.entry("accessorydrop","Accessory Drop"),Map.entry("disableaetherbed","Disable Aether Bed"),Map.entry("vastlybetterthanmango","Vastly Better Than Mango"),Map.entry("clayman","Clay Soldiers"),Map.entry("allocator","Pfaeff's Mod"),Map.entry("fan","Fan"),Map.entry("snowmen","Snowmen"),Map.entry("netherstorage","Nether Storage"),Map.entry("sucker","Herobrine"),Map.entry("milksquid","Milk Squid"),Map.entry("chickengliding","Chicken Gliding"),Map.entry("066-milksquid_-_client","Milk Squid"),Map.entry("078-chickenglidingv1","Chicken Gliding"),Map.entry("arrows","Arrows"),Map.entry("armor","Armor Stand"),Map.entry("minecraftstore","Minecraft Store"),Map.entry("mangotweaks","Mango Tweaks"),Map.entry("burnic2","Burn IC2"),Map.entry("advancedmachines","IC2 Advanced Machines"),Map.entry("deeperoceans","Deeper Oceans"),Map.entry("worldgeneratoroverrides","World Settings"),Map.entry("ravine","Ravines"),Map.entry("minefactoryic2refinediron","MineFactory IC2 Refined Iron"),Map.entry("twilightforestbreakingspeedfix","Twilight Forest Breaking Speed Fix"),Map.entry("eeaxetoolsforge","Equivalent Exchange Axe Tools"),Map.entry("aetheraxetoolsforge","Aether Axe Tools"),Map.entry("millenaireindestructiblebuildingblock","Millenaire Indestructible Building Block"),Map.entry("mineshaft","Mineshaft"),Map.entry("btwpeaceful","Better Than Wolves Peaceful"),Map.entry("zeppelin","Zeppelin"),Map.entry("worldedititems","WorldEdit Items"),Map.entry("wirelesstriangulator","Wireless Triangulator"),Map.entry("wirelesssniffer","Wireless Sniffer"),Map.entry("wirelessremote","Wireless Remote"),Map.entry("powerconfigurator","Wireless Redstone Power Configurator"),Map.entry("wirelessclocker","Wireless Clocker"),Map.entry("todo","Todo"),Map.entry("tf2teleporter","TF2 Teleporter"),Map.entry("teleportpipe","Teleport Pipes"),Map.entry("redstonepipe","Redstone Pipes"),Map.entry("portalgun","Portal Gun"),Map.entry("radioblock","PK Radio"),Map.entry("pistons","Pistons Mod"),Map.entry("morecreepsandweirdos","More Creeps and Weirdos"),Map.entry("mocreatures","Mo' Creatures"),Map.entry("minefactory","MineFactory Reloaded"),Map.entry("fossil","Fossils and Archeology"),Map.entry("nether","NetherCraft"),Map.entry("minecolony","MineColony"),Map.entry("millenaire","Millenaire"),Map.entry("jetpackfalldamagefix","Jetpack Fall Damage Fix"),Map.entry("ironchest","Iron Chests"),Map.entry("mininglaserconfiguration","Mining Laser Configuration"),Map.entry("ic2eqex","IC2 Equivalent Exchange Recipes"),Map.entry("energylink","Energy Link"),Map.entry("elementalcreepers","Elemental Creepers"),Map.entry("jbdynamo","Dynamo Mod"),Map.entry("craftingtableii","Crafting Table II"),Map.entry("coral","Coral Reef"),Map.entry("chunkloader","Chunk Loader"),Map.entry("twilightforest","Twilight Forest"),Map.entry("betatweaks","Beta Tweaks"),Map.entry("weaponmod","Balkon's WeaponMod"),Map.entry("airship","Airships"),Map.entry("aetherlockedblockitems","Aether Locked Block Items"),Map.entry("xiefarming","Xie's Farming Mod"),Map.entry("zipline","Zipline"),Map.entry("forestry","Forestry"));
    public static String name(LegacyModContainer c){
        if(c.displayName!=null&&!c.displayName.isBlank())return c.displayName;
        if(c.id.equals("trivia")&&c.entryClasses.stream().anyMatch(x->x.endsWith("mod_Aether")))return "The Aether";
        String known=TITLES.get(c.id);if(known!=null)return known;
        for(String cn:c.entryClasses){String n=cn.substring(cn.lastIndexOf('.')+1);if(n.startsWith("mod_")&&n.length()>4)return words(n.substring(4));}
        return words(c.id);
    }
    private static String words(String id){String s=id.replaceAll("(?<=[a-z0-9])(?=[A-Z])"," ").replace('_',' ').replace('-',' ').replaceAll("^\\d+ +","").trim();return s.isEmpty()?"Legacy Mod":Character.toUpperCase(s.charAt(0))+s.substring(1);}
    private static byte[] readIcon(File jar,String path)throws IOException{
        if(jar==null||path==null||path.isBlank()||path.startsWith("/")||path.contains("..")||path.contains("\\"))return null;
        try(ZipFile zip=new ZipFile(jar)){var e=zip.getEntry(path);if(e==null||e.isDirectory()||e.getSize()<0||e.getSize()>2_097_152)return null;
            try(var in=zip.getInputStream(e)){byte[] b=in.readNBytes(2_097_153);return b.length<=2_097_152?b:null;}}
    }
    private static BufferedImage decode(byte[] bytes)throws IOException{
        if(bytes==null||bytes.length==0)return null;
        try(ImageInputStream in=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){if(in==null)return null;var readers=ImageIO.getImageReaders(in);if(!readers.hasNext())return null;ImageReader r=readers.next();try{r.setInput(in,true,true);int w=r.getWidth(0),h=r.getHeight(0);if(w<1||h<1||w>512||h>512||w!=h)return null;BufferedImage img=r.read(0);for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((img.getRGB(x,y)>>>24)>0)return img;return null;}finally{r.dispose();}}
    }
    private static byte[] chooseArchiveIcon(LegacyModContainer c){
        var paths=new LinkedHashSet<String>();if(c.iconPath!=null)paths.add(c.iconPath);paths.add("assets/"+c.id+"/icon.png");paths.add("icon.png");paths.add("logo.png");
        for(File jar:new File[]{c.jar,c.parentJar})for(String path:paths)try{byte[] b=readIcon(jar,path);if(decode(b)!=null)return b;}catch(IOException|RuntimeException ignored){}
        return null;
    }
    private static byte[] chooseSprite(LegacyModContainer c){
        Path base=FabricPaths.gameDir().resolve("legacybridge/assets").resolve(c.id).resolve("textures");
        for(boolean item:new boolean[]{true,false}){
            var slugs=new TreeSet<String>();if(item){for(var p:LegacyContentRegistry.items())if(p.registered&&c.id.equals(p.modId)&&p.slug!=null)slugs.add(p.slug);}else{for(var p:LegacyContentRegistry.blocks())if(p.registered&&c.id.equals(p.modId)&&p.slug!=null)slugs.add(p.slug);}
            for(String slug:slugs){if(!slug.matches("[a-zA-Z0-9_.-]+"))continue;Path p=base.resolve(item?"item":"block").resolve(slug+".png");try{if(!Files.isRegularFile(p)||Files.size(p)>2_097_152)continue;byte[] b=Files.readAllBytes(p);if(genuineSprite(decode(b)))return b;}catch(IOException|RuntimeException ignored){}}
        }return null;
    }


    private static boolean genuineSprite(BufferedImage img){
        if(img==null)return false;
        if(img.getWidth()==16&&img.getHeight()==16){
            boolean placeholder=true;
            for(int y=0;y<16&&placeholder;y++)for(int x=0;x<16;x++){
                boolean border=x==0||y==0||x==15||y==15;
                int expected=border?0xffaaaaaa:((x==y||x+y==15)?0xffdd3333:0xff2a2a2a);
                if(img.getRGB(x,y)!=expected){placeholder=false;break;}
            }
            if(placeholder)return false;
        }

        boolean onlyChecker=true;
        for(int y=0;y<img.getHeight()&&onlyChecker;y++)for(int x=0;x<img.getWidth();x++){
            int col=img.getRGB(x,y);if(col!=0xffff00ff&&col!=0xff000000){onlyChecker=false;break;}
        }
        return !onlyChecker;
    }
    private static byte[] projectIcon(LegacyModContainer c){


        if(!c.id.matches("[a-z0-9_.-]+"))return null;
        if("trivia".equals(c.id)&&c.entryClasses.stream().noneMatch(n->n.endsWith("mod_Aether")))return null;
        try(var in=LegacyModPresentation.class.getResourceAsStream("/legacybridge/modicons/"+c.id+".png")){
            if(in==null)return null;byte[] b=in.readNBytes(2_097_153);return b.length<=2_097_152&&decode(b)!=null?b:null;
        }catch(IOException|RuntimeException failure){return null;}
    }
    private static BufferedImage render(BufferedImage source){
        BufferedImage out=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();try{
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(source,0,0,32,32,null);return out;
        }finally{g.dispose();}
    }
    private static final Map<String,Optional<Path>> CACHE=new HashMap<>();
    public static synchronized Path icon(LegacyModContainer c){
        Optional<Path> cached=CACHE.get(c.id);
        if(cached!=null&&(cached.isEmpty()||Files.isRegularFile(cached.get())))return cached.orElse(null);
        try{
            byte[] bytes=chooseArchiveIcon(c);if(bytes==null)bytes=projectIcon(c);if(bytes==null)bytes=chooseSprite(c);
            BufferedImage source=decode(bytes);
            if(source==null){CACHE.put(c.id,Optional.empty());return null;}
            MessageDigest hash=MessageDigest.getInstance("SHA-256");hash.update(c.id.getBytes(java.nio.charset.StandardCharsets.UTF_8));hash.update(name(c).getBytes(java.nio.charset.StandardCharsets.UTF_8));hash.update((byte)2);hash.update(bytes);
            String key=HexFormat.of().formatHex(hash.digest()).substring(0,24);Path root=FabricPaths.gameDir().resolve("config/legacybridge/modmenu-icons");Files.createDirectories(root);Path path=root.resolve(key+".png");
            if(!Files.isRegularFile(path)||decode(Files.readAllBytes(path))==null){Path temp=Files.createTempFile(root,"icon-",".png");try{ImageIO.write(render(source),"PNG",temp.toFile());Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}}
            CACHE.put(c.id,Optional.of(path));return path;
        }catch(Exception|LinkageError failure){Logger.warn("[modmenu] cannot prepare icon for "+c.id+": "+failure);CACHE.put(c.id,Optional.empty());return null;}
    }
}
