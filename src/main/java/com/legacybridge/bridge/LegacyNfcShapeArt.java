package com.legacybridge.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyBetaBlockTextures;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import javax.imageio.ImageIO;

public final class LegacyNfcShapeArt {
    private static final String[] FACES={"down","up","north","south","west","east"};
    private static final String BASE="decorative_blocks/";
    private static final String[] COLORS={"white","orange","magenta","light_blue","yellow","lime","pink","grey","light_grey","cyan","purple","blue","brown","green","red","black"};
    private static final int[][] SLABS={
        {0,0,0,16,8,16},{0,8,0,16,16,16},{8,0,0,16,16,16},{0,0,0,8,16,16},{0,0,8,16,16,16},{0,0,0,16,16,8}
    };
    private static final int[][][] STAIRS={
        {{0,0,0,8,8,16},{8,0,0,16,16,16}},
        {{0,0,0,8,16,16},{8,0,0,16,8,16}},
        {{0,0,0,16,8,8},{0,0,8,16,16,16}},
        {{0,0,0,16,16,8},{0,0,8,16,8,16}},
        {{0,8,0,8,16,16},{8,0,0,16,16,16}},
        {{0,0,0,8,16,16},{8,8,0,16,16,16}},
        {{0,8,0,16,16,8},{0,0,8,16,16,16}},
        {{0,0,0,16,16,8},{0,8,8,16,16,16}},
        {{8,0,0,16,16,16},{0,0,8,8,16,16}},
        {{0,0,0,8,16,16},{8,0,8,16,16,16}},
        {{0,0,0,8,16,16},{8,0,0,16,16,8}},
        {{8,0,0,16,16,16},{0,0,0,8,16,8}}
    };
    public record Family(LegacyStationModelArt.Geometry[] models,int inventoryOrdinal){}
    private LegacyNfcShapeArt(){}
    static int variants(String path,File jar,Object block){
        boolean slab=path.endsWith("_slabs");
        int count=switch(path){case "vanilla_slabs"->4;case "wooden_vanilla_stairs"->1;case "stone_vanilla_stairs"->2;case "non_dyed_slabs","non_dyed_stairs"->7;case "stained_planks_slabs","stained_planks_stairs","wool_slabs","wool_stairs"->16;default->0;};
        String expected=switch(path){case "vanilla_slabs"->"VanillaSlabBlock";case "wooden_vanilla_stairs"->"WoodenVanillaStairs";case "stone_vanilla_stairs"->"StoneVanillaStairs";default->slab?"LazySlabTemplate":"LazyStairsTemplate";};
        return count!=0&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block."+expected)&&LegacyNfcMaterialCompat.verified(jar)?count:0;
    }
    static Family project(String path, File jar, LegacyBabricFabricContainer source, net.minecraft.src.Block block) throws IOException {
        if(path.equals("double_stone_slab")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.DoubleStoneSlabBlock")&&LegacyNfcMaterialCompat.verified(jar))return doubleSlab();
        if(path.equals("cocoa_bean_block")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.CocoaBeanBlock")&&LegacyNfcMaterialCompat.verified(jar))return cocoa(source);
        if((path.equals("raw_cake")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.RawCakeBlock")||(path.equals("raw_pizza")||path.equals("pizza"))&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.PizzaBlock"))&&LegacyNfcMaterialCompat.verified(jar))return food(path,source);
        if(path.equals("frame")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.FrameBlock")&&LegacyNfcMaterialCompat.verified(jar))return frame(source);
        if(path.equals("hard_wall")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.WallBlock")&&LegacyNfcMaterialCompat.verified(jar))return wall(source);
        if(path.equals("fence_gate")&&block.getClass().getName().equals("net.newfrontiercraft.nfc.block.FenceGateBlock")&&LegacyNfcMaterialCompat.verified(jar))return gate();
        boolean slab=path.endsWith("_slabs");int count=variants(path,jar,block);if(count==0)return null;
        LegacyStationState.manager(block);
        var states=LegacyStationState.modelStates(block);
        int expectedCount=slab?6:12;
        if(states.size()!=expectedCount+1)return null;
        Map<String,BufferedImage> artCache=new HashMap<>();
        BufferedImage sheet;
        try(var in=LegacyNfcShapeArt.class.getResourceAsStream("/b173assets/terrain.png")){if(in==null)return null;sheet=ImageIO.read(in);}
        if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return null;
        var models=new LegacyStationModelArt.Geometry[256];int inventory=-1;var seen=new HashSet<Integer>();
        for(int ordinal=0;ordinal<states.size();ordinal++){
            var props=states.get(ordinal);if(props.size()!=1||!props.containsKey("rotations"))return null;
            int rot=Integer.parseInt(props.get("rotations"));if(rot<0||rot>expectedCount||!seen.add(rot))return null;
            if(rot==expectedCount)continue;
            if(rot==(slab?0:3))inventory=ordinal;
            for(int meta=0;meta<count;meta++){
                BufferedImage[] imgs=new BufferedImage[6];int[] uvRot=new int[6];
                for(int face=0;face<6;face++){
                    String tex=texture(path,meta,rot,face);
                    BufferedImage img=artCache.get(tex);
                    if(img==null){if(tex.startsWith("beta:")){int index=Integer.parseInt(tex.substring(5));if(index<0||index>255)return null;img=sheet.getSubimage(index%16*16,index/16*16,16,16);}
                        else {var f=source.findPath("assets/nfc/stationapi/textures/block/"+tex+".png");if(f.isEmpty()||Files.size(f.get())>(1<<20))return null;try(var in=Files.newInputStream(f.get())){img=ImageIO.read(in);}if(img==null||img.getWidth()!=16||img.getHeight()!=16)return null;}
                        artCache.put(tex,img);}
                    imgs[face]=img;
                }
                if(path.equals("vanilla_slabs")&&meta==0){
                    if (rot==2||rot==3){uvRot[0]=180;uvRot[1]=90;uvRot[4]=90;uvRot[5]=180;}
                    if (rot==4||rot==5){uvRot[0]=270;uvRot[2]=180;uvRot[3]=90;}
                }
                models[ordinal*16+meta]=model(slab?new int[][]{SLABS[rot]}:STAIRS[rot],imgs,uvRot);
            }
        }
        if(inventory<0||models[0]==null)return null;
        return new Family(models,inventory);
    }
    private static Family wall(LegacyBabricFabricContainer source)throws IOException{
        var textures=new ArrayList<BufferedImage>();for(String name:List.of("cobblestone","mossy_cobblestone","mud","firedMud")){
            var asset=source.findPath("assets/nfc/stationapi/textures/block/decorative_blocks/walls/"+name+".png");if(asset.isEmpty()||Files.size(asset.get())>(1<<20))return null;
            BufferedImage image;try(var in=Files.newInputStream(asset.get())){image=ImageIO.read(in);}if(image==null||image.getWidth()!=16||image.getHeight()!=16)return null;textures.add(image);
        }
        var models=new LegacyStationModelArt.Geometry[256];
        for(int meta=0;meta<8;meta++){
            var tex=textures.get(meta&3);var faces=new BufferedImage[]{tex,tex,tex,tex,tex,tex};
            for(int mask=0;mask<16;mask++){
                var boxes=wallBoxes(mask,false);models[meta*32+mask]=model(boxes,faces,new int[6]);
                if(mask==3||mask==12)models[meta*32+16+mask]=model(wallBoxes(mask,true),faces,new int[6]);
            }
            models[meta*32+16]=model(new int[][]{{5,0,0,11,13,16},{4,0,4,12,16,12}},faces,new int[6]);
        }
        return new Family(models,0);
    }
    private static int[][] wallBoxes(int mask,boolean above){
        if(!above&&mask==3)return new int[][]{{0,0,5,16,13,11}};
        if(!above&&mask==12)return new int[][]{{5,0,0,11,13,16}};
        var boxes=new ArrayList<int[]>();boxes.add(new int[]{4,0,4,12,16,12});
        if((mask&1)!=0)boxes.add(new int[]{0,0,5,4,13,11});if((mask&2)!=0)boxes.add(new int[]{12,0,5,16,13,11});
        if((mask&4)!=0)boxes.add(new int[]{5,0,0,11,13,4});if((mask&8)!=0)boxes.add(new int[]{5,0,12,11,13,16});return boxes.toArray(int[][]::new);
    }
    private static Family gate()throws IOException{
        BufferedImage sheet;try(var in=LegacyNfcShapeArt.class.getResourceAsStream("/b173assets/terrain.png")){if(in==null)return null;sheet=ImageIO.read(in);}if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return null;var tex=sheet.getSubimage(64,0,16,16);var faces=new BufferedImage[]{tex,tex,tex,tex,tex,tex};var models=new LegacyStationModelArt.Geometry[256];
        for(int meta=0;meta<8;meta++)for(int down=0;down<2;down++)models[meta+down*8]=model(gateBoxes(meta,down*3),faces,new int[6]);
        models[16]=model(gateBoxes(1,2),faces,new int[6]);return new Family(models,0);
    }
    private static int[][] gateBoxes(int meta,int down){
        int facing=meta&3;boolean transpose=(facing&1)!=0;boolean open=(meta&4)!=0;var boxes=new ArrayList<int[]>();
        boxes.add(new int[]{0,5,7,2,16,9});boxes.add(new int[]{14,5,7,16,16,9});
        if(!open){boxes.add(new int[]{6,6,7,8,15,9});boxes.add(new int[]{8,6,7,10,15,9});for(int x:new int[]{2,10})for(int y:new int[]{6,12})boxes.add(new int[]{x,y,7,x+4,y+3,9});}
        else{
            boolean positive=facing==0||facing==3;int far=positive?13:1,near=positive?9:3,hi=positive?13:7;
            for(int x:new int[]{0,14}){boxes.add(new int[]{x,6,far,x+2,15,far+2});for(int y:new int[]{6,12})boxes.add(new int[]{x,y,near,x+2,y+3,hi});}
        }
        for(int i=0;i<boxes.size();i++){var b=boxes.get(i);if(transpose)b=new int[]{b[2],b[1],b[0],b[5],b[4],b[3]};b[1]-=down;b[4]-=down;boxes.set(i,b);}
        return boxes.toArray(int[][]::new);
    }
    private static Family frame(LegacyBabricFabricContainer source)throws IOException{
        var images=new ArrayList<BufferedImage>();for(String name:List.of("front_frame","vertical_frame","horizontal_frame")){
            var asset=source.findPath("assets/nfc/stationapi/textures/block/machines/"+name+".png");if(asset.isEmpty()||Files.size(asset.get())>(1<<20))return null;
            BufferedImage image;try(var in=Files.newInputStream(asset.get())){image=ImageIO.read(in);}if(image==null||image.getWidth()!=16||image.getHeight()!=16)return null;images.add(image);
        }
        var front=images.get(0);var vertical=images.get(1);var horizontal=images.get(2);var models=new LegacyStationModelArt.Geometry[256];
        models[0]=model(new int[][]{{4,0,4,12,16,12}},new BufferedImage[]{front,front,vertical,vertical,vertical,vertical},new int[6]);
        models[1]=model(new int[][]{{4,4,0,12,12,16}},new BufferedImage[]{vertical,vertical,front,front,horizontal,horizontal},new int[6]);
        models[2]=model(new int[][]{{0,4,4,16,12,12}},new BufferedImage[]{horizontal,horizontal,horizontal,horizontal,front,front},new int[6]);
        return new Family(models,0);
    }
    private static Family food(String path,LegacyBabricFabricContainer source)throws IOException{
        boolean cake=path.equals("raw_cake");var cache=new HashMap<String,BufferedImage>();
        for(String side:List.of("top","side",cake?"top":"bottom")){
            var asset=source.findPath("assets/nfc/stationapi/textures/block/food/"+path+"_"+side+".png");
            if(asset.isEmpty()||Files.size(asset.get())>(1<<20))return null;
            BufferedImage image;try(var in=Files.newInputStream(asset.get())){image=ImageIO.read(in);}if(image==null||image.getWidth()!=16||image.getHeight()!=16)return null;cache.put(side,image);
        }
        var models=new LegacyStationModelArt.Geometry[256];var bottom=cache.get(cake?"top":"bottom");var top=cache.get("top");var side=cache.get("side");
        for(int meta=0;meta<6;meta++)models[meta]=model(new int[][]{{1+meta*2,0,1,15,cake?8:1,15}},new BufferedImage[]{bottom,top,side,side,side,side},new int[6]);
        return new Family(models,0);
    }
    private static Family cocoa(LegacyBabricFabricContainer source)throws IOException{
        var models=new LegacyStationModelArt.Geometry[256];
        for(int stage=0;stage<4;stage++){
            var topPath=source.findPath("assets/nfc/stationapi/textures/block/farming/cocoa_bean/top"+stage+".png");
            var sidePath=source.findPath("assets/nfc/stationapi/textures/block/farming/cocoa_bean/side"+stage+".png");
            if(topPath.isEmpty()||sidePath.isEmpty()||Files.size(topPath.get())>(1<<20)||Files.size(sidePath.get())>(1<<20))return null;
            BufferedImage top,side;try(var in=Files.newInputStream(topPath.get())){top=ImageIO.read(in);}try(var in=Files.newInputStream(sidePath.get())){side=ImageIO.read(in);}
            if(top==null||side==null||top.getWidth()!=16||top.getHeight()!=16||side.getWidth()!=16||side.getHeight()!=16)return null;
            int min=6-stage,max=10+stage,low=5-stage,high=11+stage,depth=4+stage*2;
            int[][] bounds={{0,low,min,depth,high,max},{min,low,0,max,high,depth},{16-depth,low,min,16,high,max},{min,low,16-depth,max,high,16}};
            for(int rot=0;rot<4;rot++)models[stage*4+rot]=model(new int[][]{bounds[rot]},new BufferedImage[]{top,top,side,side,side,side},new int[6]);
        }
        return new Family(models,0);
    }
    private static Family doubleSlab() throws IOException {
        BufferedImage sheet;
        try(var in=LegacyNfcShapeArt.class.getResourceAsStream("/b173assets/terrain.png")){if(in==null)return null;sheet=ImageIO.read(in);}
        if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return null;
        int[][] textures={{6,6,5,5,5,5},{208,176,192,192,192,192},{4,4,4,4,4,4},{16,16,16,16,16,16},{5,5,6,6,5,5},{5,5,5,5,6,6}};
        int[][] rotations={{0,0,0,0,0,0},{0,0,0,0,0,0},{0,0,0,0,0,0},{0,0,0,0,0,0},{270,0,180,90,0,0},{180,90,0,0,90,180}};
        var models=new LegacyStationModelArt.Geometry[256];var cache=new HashMap<Integer,BufferedImage>();
        for(int meta=0;meta<textures.length;meta++){
            var faces=new BufferedImage[6];for(int face=0;face<6;face++){int tex=textures[meta][face];faces[face]=cache.computeIfAbsent(tex,t->sheet.getSubimage(t%16*16,t/16*16,16,16));}
            models[meta]=model(new int[][]{{0,0,0,16,16,16}},faces,rotations[meta]);
        }
        return new Family(models,0);
    }
    private static String texture(String path,int meta,int rot,int face){
        if(path.equals("vanilla_slabs")){
            if(meta==0){int axis=rot<2?0:rot<4?2:1;return "beta:"+(face/2==axis?6:5);}
            if(meta==1)return "beta:"+(face==0?208:face==1?176:192);
            return "beta:"+(meta==2?4:16);
        }
        if(path.equals("wooden_vanilla_stairs"))return "beta:4";
        if(path.equals("stone_vanilla_stairs"))return "beta:"+(meta==0?16:face==0?208:face==1?176:192);
        if(path.startsWith("wool_"))return "beta:"+LegacyBetaBlockTextures.get(35,0,meta,64);
        if(path.startsWith("stained_planks_"))return BASE+"wood/planks/stained/"+COLORS[meta];
        return switch(meta){case 0->"beta:7";case 1->BASE+"worked_stone";case 2->BASE+"stone_bricks_large";case 3->BASE+"stone_bricks";case 4->BASE+"mud/bricks";case 5->BASE+"mud/fired/bricks";case 6->BASE+"wood/planks/petrified_wooden_planks";default->throw new IllegalArgumentException();};
    }
    private static JsonArray vector(int[] b,int offset){var out=new JsonArray();for(int i=0;i<3;i++)out.add(b[offset+i]);return out;}
    private static LegacyStationModelArt.Geometry model(int[][] boxes,BufferedImage[] images,int[] uvRot){
        var art=new ArrayList<BufferedImage>();int[] indices=new int[6];for(int i=0;i<6;i++){int j=art.indexOf(images[i]);if(j<0){j=art.size();art.add(images[i]);}indices[i]=j;}
        var data=new JsonObject();data.addProperty("parent","block/block");var elements=new JsonArray();
        for(int[] box:boxes){
            var el=new JsonObject();el.add("from",vector(box,0));el.add("to",vector(box,3));var faces=new JsonObject();
            for(int face=0;face<6;face++){
                var f=new JsonObject();f.addProperty("texture","#a"+indices[face]);
                int axis=switch(face/2){case 0->1;case 1->2;default->0;};
                if(face%2==0?box[axis]==0:box[axis+3]==16)f.addProperty("cullface",FACES[face]);
                if(uvRot[face]!=0)f.addProperty("rotation",uvRot[face]);
                faces.add(FACES[face],f);
            }
            el.add("faces",faces);elements.add(el);
        }
        data.add("elements",elements);return new LegacyStationModelArt.Geometry(data,List.copyOf(art),indices[2]);
    }
}
