package com.legacybridge;

import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.IArmorItem;
import net.minecraft.core.item.Item;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import javax.imageio.ImageIO;

public final class LegacyArmorHud {
    private LegacyArmorHud() {}
    private static final String[] STATES={"full","half","half_flipped","infinite"};
    private static final String[][] STANDARD={
        {"         ","  #####  "," #hhmmm# ","#hmmmmmd#","#mm###dd#","#m#####d#","#m#####d#"," ##   ## ","         "},
        {" ##   ## ","#hm# #hm#","#mmm#mmm#","#dmmmmmd#"," #mmmmm# "," #mmmmm# "," #mmmmm# "," #ddddd# ","  #####  "},
        {"  #####  "," #hhhmd# "," #hmmmd# "," #md#md# "," #md#md# "," #md#md# "," #md#md# "," #dd#dd# "," ### ### "},
        {"         ","  #####  "," #hm#hd# "," #md#md# "," #md#mm# ","#mmd#dmd#","#dd# #dd#"," ##   ## ","         "}
    };
    private static final String[][] SPECIAL={
        {"       ","h  h  h","mh h hm","mmmmmmm","mdddddm"," ddddd ","       "},
        {"       ","       "," hmmmh ","mm m mm","mA d Am"," dd dd ","       "},
        {" m   m ","hmh hmh","mAm mAm","mAmhmAm","mAm mAm","mAm mAm"," dd dd "},
        {" h   h ","hmh hmh","hmmAmmh","mmd dmm","dd   dd"," d   d ","       "},
        {" hhmhh "," mmmmm "," mmmmd "," mmmmd ","mmmmddd","mdddddd","       "},
        {"    h  ","   hh  ","  hm   ","  hm   "," hm    ","hm     ","dd     "},
        {"       "," hm hm "," md md "," md md ","mmd mmd","dAA dAA"," AA AA "},
        {"       ","   h   ","  hmh  "," hAmAh ","  mAm  ","   d   ","       "}
    };
    private record Palette(int dark,int middle,int light) {}
    private record Crop(BufferedImage image,int x,int y,int width,int height) {}
    private record Sample(int rgb,int bucket) {}
    private record Colors(Palette primary,Map<Integer,Palette> accents,int primaryBucket) {}
    private static final Map<String,BufferedImage[]> CACHE=new LinkedHashMap<>(128,.75f,true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String,BufferedImage[]> e){return size()>512;}
    };
    private static final Map<String,Set<Integer>> VARIANTS=new HashMap<>();
    public static synchronized void beginExport(){VARIANTS.clear();}
    public static synchronized String variantQuery(Item item,int meta,String state,boolean flipped){
        if(item==null||item.namespaceID==null||"minecraft".equals(item.namespaceID.namespace()))return null;
        String id=item.namespaceID.toString();
        Set<Integer> known=VARIANTS.get(id);
        if(known==null||!known.contains(meta))return null;
        return item.namespaceID.namespace()+":gui/hud/armor_bar/"+item.namespaceID.value()+"/meta/"+meta+"/"+state+("half".equals(state)&&flipped?"_flipped":"");
    }
    public static int write(File root,LegacyContentRegistry.PendingItem pending,String id,BufferedImage sprite,Integer meta){
        if(!(pending.btaItem instanceof Item item)||!(item instanceof IArmorItem armor)||item.namespaceID==null||
                "minecraft".equals(item.namespaceID.namespace()))return 0;
        try{
            if(!(armor.getArmorShape() instanceof HumanArmorShape shape))return 0;
            int slot=shape.getSlotIndex();
            if(slot<0||slot>=4)return 0;
            String ns=item.namespaceID.namespace(),key=item.namespaceID.value();
            String path=key+(meta==null?"":"/meta/"+meta);
            if(!ns.matches("[a-z0-9_.-]+")||!key.matches("[a-z0-9_./-]+")||key.contains(".."))return 0;
            String label=(id+" "+pending.display+" "+(pending.shimItem==null?"":pending.shimItem.getClass().getSimpleName())).toLowerCase(Locale.ROOT);
            BufferedImage[] icons=icons(slot,label,sprite);
            File dir=new File(root,ns+"/textures/gui/sprites/hud/armor_bar/"+path);
            Files.createDirectories(dir.toPath());
            int count=0;
            for(int i=0;i<STATES.length;i++){
                File file=new File(dir,STATES[i]+".png");
                if(!file.exists()&&ImageIO.write(icons[i],"PNG",file))count++;
            }
            if(meta!=null)synchronized(LegacyArmorHud.class){VARIANTS.computeIfAbsent(item.namespaceID.toString(),k->new HashSet<>()).add(meta);}
            return count;
        }catch(Exception e){Logger.warn("[armor hud] "+id+": "+e);return 0;}
    }
    static synchronized BufferedImage[] icons(int slot,String label,BufferedImage source)throws Exception{
        int style=style(slot,label);
        Crop crop=crop(source);
        String cacheKey=slot+":"+style+":"+label.contains("chain")+":"+fingerprint(crop)+":"+fallback(label);
        BufferedImage[] hit=CACHE.get(cacheKey);
        if(hit!=null)return hit;
        char[][] shape=style>=0?outline(SPECIAL[style]):mask(STANDARD[slot]);
        Colors colors=colors(crop,label);
        BufferedImage full=new BufferedImage(9,9,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<9;y++)for(int x=0;x<9;x++){
            char level=shape[y][x];
            if(level==' ')continue;
            if(level=='#'){full.setRGB(x,y,0xff000000);continue;}
            Palette shade=colors.primary;
            int local=localAccent(crop,x,y,colors);
            if(local>=0)shade=colors.accents.getOrDefault(local,shade);
            if(level=='A'&&!colors.accents.isEmpty())shade=colors.accents.values().iterator().next();
            if(label.contains("chain")&&style<0&&level=='m')level=(x+y)%2==0?'h':'d';
            full.setRGB(x,y,switch(level){case 'h'->shade.light;case 'd'->shade.dark;default->shade.middle;});
        }
        hit=new BufferedImage[]{full,half(full,false),half(full,true),copy(full)};
        CACHE.put(cacheKey,hit);return hit;
    }
    private static int style(int slot,String label){
        if(slot==0&&(label.contains("crown")||label.contains("tiara")||label.contains("diadem")))return 0;
        if(slot==0&&(label.contains("goggle")||label.contains("spectacle")||label.contains("glasses")||label.contains("visor")))return 1;
        if(slot==1&&(label.contains("jetpack")||label.contains("batpack")||label.contains("backpack")||label.contains("battery_pack")||label.contains("air_tank")||label.contains("fuel_pack")||label.contains("parachute")))return 2;
        if(slot==1&&(label.contains("wing")||label.contains("elytra")))return 3;
        if(slot==1&&(label.contains("cape")||label.contains("cloak")))return 4;
        if(slot==1&&(label.contains("quiver")))return 5;
        if(slot==3&&(label.contains("skate")||label.contains("flipper")||label.contains("swimfin")))return 6;
        if(label.contains("amulet")||label.contains("pendant")||label.contains("talisman")||label.contains("ring_armor")||label.contains("charm_armor"))return 7;
        return -1;
    }
    private static char[][] mask(String[] s){char[][] a=new char[9][9];for(int y=0;y<9;y++)a[y]=s[y].toCharArray();return a;}
    private static char[][] outline(String[] inner){
        char[][] out=new char[9][9];for(char[] row:out)Arrays.fill(row,' ');
        for(int y=0;y<7;y++)for(int x=0;x<7;x++)if(inner[y].charAt(x)!=' '){
            out[y+1][x+1]=inner[y].charAt(x);
        }
        for(int y=0;y<9;y++)for(int x=0;x<9;x++)if(out[y][x]==' '){
            boolean neighbor=false;
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)if(Math.abs(dx)+Math.abs(dy)==1){
                int nx=x+dx,ny=y+dy;if(nx>=1&&nx<=7&&ny>=1&&ny<=7&&inner[ny-1].charAt(nx-1)!=' ')neighbor=true;
            }
            if(neighbor)out[y][x]='#';
        }
        return out;
    }
    private static Crop crop(BufferedImage im){
        if(im==null)return null;int minX=im.getWidth(),minY=im.getHeight(),maxX=-1,maxY=-1;
        for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++)if((im.getRGB(x,y)>>>24)>=80){
            minX=Math.min(minX,x);minY=Math.min(minY,y);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);
        }
        return maxX<0?null:new Crop(im,minX,minY,maxX-minX+1,maxY-minY+1);
    }
    private static String fingerprint(Crop c)throws Exception{
        if(c==null)return "none";
        MessageDigest md=MessageDigest.getInstance("SHA-256");
        md.update((byte)c.width);md.update((byte)(c.width>>>8));md.update((byte)c.height);md.update((byte)(c.height>>>8));
        for(int y=0;y<c.height;y++)for(int x=0;x<c.width;x++){
            int v=c.image.getRGB(c.x+x,c.y+y);for(int i=0;i<4;i++)md.update((byte)(v>>>(i*8)));
        }
        return HexFormat.of().formatHex(md.digest());
    }
    private static int bucket(int rgb){
        int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
        float[] h=Color.RGBtoHSB(r,g,b,null);
        if(h[1]<.19f)return 12;
        return Math.floorMod(Math.round(h[0]*12),12);
    }
    private static int lum(int rgb){return (54*((rgb>>16)&255)+183*((rgb>>8)&255)+19*(rgb&255))>>8;}
    private static Colors colors(Crop crop,String label){
        TreeMap<Integer,List<Integer>> buckets=new TreeMap<>();
        ArrayList<Integer> body=new ArrayList<>(),all=new ArrayList<>();
        if(crop!=null){
            int stride=Math.max(1,Math.max(crop.width,crop.height)/128);
            for(int y=0;y<crop.height;y+=stride)for(int x=0;x<crop.width;x+=stride){
                int rgb=crop.image.getRGB(crop.x+x,crop.y+y);
                if((rgb>>>24)<100||lum(rgb)<9)continue;
                rgb|=0xff000000;all.add(rgb);
                if(x>0&&y>0&&x<crop.width-1&&y<crop.height-1&&
                    (crop.image.getRGB(crop.x+x-1,crop.y+y)>>>24)>=80&&
                    (crop.image.getRGB(crop.x+x+1,crop.y+y)>>>24)>=80&&
                    (crop.image.getRGB(crop.x+x,crop.y+y-1)>>>24)>=80&&
                    (crop.image.getRGB(crop.x+x,crop.y+y+1)>>>24)>=80)body.add(rgb);
            }
        }
        List<Integer> useful=body.size()>=6?body:all;
        long bright=useful.stream().filter(rgb->lum(rgb)>=73).count();
        boolean lightMaterial=bright*5>=Math.max(1,useful.size());
        for(int rgb:useful){
            if(lightMaterial&&bucket(rgb)==12&&lum(rgb)<60)continue;
            buckets.computeIfAbsent(bucket(rgb),k->new ArrayList<>()).add(rgb);
        }
        if(buckets.isEmpty())return new Colors(palette(List.of(fallback(label))),Map.of(),12);
        var sorted=new ArrayList<>(buckets.entrySet());
        sorted.sort(Comparator.<Map.Entry<Integer,List<Integer>>>comparingInt(e->-e.getValue().size()).thenComparingInt(Map.Entry::getKey));
        var strongest=sorted.get(0);int total=sorted.stream().mapToInt(e->e.getValue().size()).sum();
        Palette primary=palette(strongest.getValue());
        LinkedHashMap<Integer,Palette> accent=new LinkedHashMap<>();
        TreeMap<Integer,List<Integer>> extra=new TreeMap<>();
        for(int rgb:all){
            int hue=bucket(rgb);if(hue==strongest.getKey()||lum(rgb)<24)continue;
            if(lightMaterial&&hue==12&&lum(rgb)<65)continue;
            if(hue==12&&strongest.getKey()!=12&&lum(rgb)>150&&lum(primary.middle)>75)continue;
            extra.computeIfAbsent(hue,k->new ArrayList<>()).add(rgb);
        }
        var accents=new ArrayList<>(extra.entrySet());
        accents.sort(Comparator.<Map.Entry<Integer,List<Integer>>>comparingInt(e->-e.getValue().size()).thenComparingInt(Map.Entry::getKey));
        for(var e:accents){
            if(accent.size()>=2)break;
            int hue=e.getKey(),distance=Math.abs(hue-strongest.getKey());distance=Math.min(distance,12-distance);
            if(hue!=12&&strongest.getKey()!=12&&distance<2)continue;
            if(e.getValue().size()>=Math.max(2,all.size()/24))accent.put(hue,palette(e.getValue()));
        }
        return new Colors(primary,Collections.unmodifiableMap(accent),strongest.getKey());
    }
    private static Palette palette(List<Integer> pixels){
        ArrayList<Integer> list=new ArrayList<>(pixels);list.sort(Comparator.comparingInt(LegacyArmorHud::lum).thenComparingInt(Integer::intValue));
        int d=list.get((list.size()-1)/5),m=list.get((list.size()-1)/2),h=list.get((list.size()-1)*4/5);
        if(lum(m)<39)m=mix(m,0xff777777,.28);
        if(lum(m)-lum(d)<18)d=shade(m,.66);
        if(lum(d)<20)d=mix(d,0xff555555,.30);
        if(lum(h)-lum(m)<23)h=mix(m,0xffffffff,.28);
        return new Palette(d|0xff000000,m|0xff000000,h|0xff000000);
    }
    private static int localAccent(Crop c,int x,int y,Colors colors){
        if(c==null||colors.accents.isEmpty())return -1;
        double fx=x/8.0*(c.width-1),fy=y/8.0*(c.height-1);
        int sx=(int)Math.round(fx),sy=(int)Math.round(fy),best=-1,bestN=0,all=0;
        Map<Integer,Integer> counts=new TreeMap<>();
        for(int yy=Math.max(0,sy-1);yy<=Math.min(c.height-1,sy+1);yy++)for(int xx=Math.max(0,sx-1);xx<=Math.min(c.width-1,sx+1);xx++){
            int rgb=c.image.getRGB(c.x+xx,c.y+yy);if((rgb>>>24)<100||lum(rgb)<16)continue;
            int hue=bucket(rgb);
            if(hue==12&&lum(rgb)<45&&lum(colors.primary.middle)>75)continue;
            all++;if(colors.accents.containsKey(hue)){int n=counts.merge(hue,1,Integer::sum);if(n>bestN){bestN=n;best=hue;}}
        }
        return all>0&&bestN>=Math.min(2,all)&&bestN*3>=all?best:-1;
    }
    private static int fallback(String label){
        if(label.contains("copper")||label.contains("bronze"))return 0xffb77947;
        if(label.contains("gold"))return 0xffd5a92a;
        if(label.contains("diamond"))return 0xff59c9c4;
        if(label.contains("emerald"))return 0xff42a855;
        if(label.contains("ruby"))return 0xffbd4551;
        if(label.contains("leather"))return 0xff936a49;
        if(label.contains("obsidian")||label.contains("nano")||label.contains("coal")||label.contains("rubber"))return 0xff55535b;
        return 0xffa0a0a0;
    }
    private static int shade(int a,double f){return 0xff000000|((int)(((a>>16)&255)*f)<<16)|((int)(((a>>8)&255)*f)<<8)|(int)((a&255)*f);}
    private static int mix(int a,int b,double f){
        int r=(int)Math.round(((a>>16)&255)*(1-f)+((b>>16)&255)*f),g=(int)Math.round(((a>>8)&255)*(1-f)+((b>>8)&255)*f),bl=(int)Math.round((a&255)*(1-f)+(b&255)*f);
        return 0xff000000|(r<<16)|(g<<8)|bl;
    }
    private static BufferedImage copy(BufferedImage image){BufferedImage out=new BufferedImage(9,9,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<9;y++)for(int x=0;x<9;x++)out.setRGB(x,y,image.getRGB(x,y));return out;}
    private static BufferedImage half(BufferedImage full,boolean flipped){
        BufferedImage out=copy(full);
        for(int y=0;y<9;y++)for(int x=0;x<9;x++){
            int v=full.getRGB(x,y);if((v>>>24)==0||v==0xff000000)continue;
            if(x==4)out.setRGB(x,y,0xff000000);
            else if(flipped?x<4:x>4)out.setRGB(x,y,0xff282828);
        }
        return out;
    }
}
