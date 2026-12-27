package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.util.*;



final class LegacyMineFactoryFisherRecipes {
    record Output(ItemStack stack,float chance){}
    record Row(String id,String label,List<ItemStack> inputs,List<Output> outputs,String note){}
    record Fisher(String owner,ItemStack station,List<Row> rows){}
    static Fisher read(){
        var owner=BridgeRuntime.ownerOfClass("mod_MineFactory");if(owner==null||!owner.active()||!"minefactory".equals(owner.id))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
            if(!"94b9307df00a1e1fd2cae8813d8febf7691bc1d995b4a0d5ebfcdd4484cbf773".equals(hash))return null;
            var core=Class.forName("fizz.minefactoryreloaded.register.MineFactoryReloadedCore",false,owner.classLoader);
            var kind=Class.forName("fizz.minefactoryreloaded.register.MineFactoryReloadedCore$Machine",false,owner.classLoader);
            int meta=((Number)kind.getMethod("value").invoke(kind.getField("Fisher").get(null))).intValue();
            var block=(net.minecraft.src.Block)core.getField("machineBlock").get(null);var station=new net.minecraft.src.ItemStack(block,1,meta).toCore();
            if(station==null||meta!=6||!owner.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))return null;
            var fisher=Class.forName("fizz.minefactoryreloaded.tileentities.TileEntityFisher",false,owner.classLoader);
            var field=fisher.getDeclaredField("fishables");field.setAccessible(true);
            if(!(field.get(null) instanceof Map<?,?> map))return null;
            boolean water=map.values().stream().anyMatch(x->x.getClass().getName().equals("fizz.minefactoryreloaded.register.FactoryFisherWater")),ice=map.values().stream().anyMatch(x->x.getClass().getName().equals("fizz.minefactoryreloaded.register.FactoryFisherIce"));
            if(!water||!ice)return null;
            ItemStack empty=new net.minecraft.src.ItemStack(net.minecraft.src.Item.bucketEmpty,1,0).toCore(), filled=new net.minecraft.src.ItemStack(net.minecraft.src.Item.bucketWater,1,0).toCore();
            ItemStack fish=new net.minecraft.src.ItemStack(net.minecraft.src.Item.fishRaw,1,0).toCore(),snow=new net.minecraft.src.ItemStack(net.minecraft.src.Item.snowball,1,0).toCore(), iceBlock=new net.minecraft.src.ItemStack(net.minecraft.src.Block.ice,1,0).toCore();
            if(empty==null||filled==null||fish==null||snow==null||iceBlock==null)return null;
            String waterNote="Powered Fisher directly above the center of a 3×3 water surface. Center must be still water; all nine may otherwise be still or flowing water. One independent 5% fish roll per work action; water is not taken from the world. Output is ejected or routed by the machine.";
            String iceNote="Powered Fisher directly above a 3×3 ice surface. The source checks all nine ice blocks. One independent 5% snowball roll per work action; ice surface is not consumed. If both water bucket and snowball are supplied, both conversions happen in the same action.";
            List<Row> rows=new ArrayList<>();
            rows.add(new Row("water/fish","Water surface",List.of(),List.of(new Output(fish,.05f)),waterNote+" No empty bucket supplied."));
            rows.add(new Row("water/bucket","Water surface",List.of(empty),List.of(new Output(filled,1f),new Output(fish,.05f)),waterNote+" An empty bucket is converted to a water bucket."));
            rows.add(new Row("ice/snow","Ice surface",List.of(),List.of(new Output(snow,.05f)),iceNote+" No water bucket or snowball supplied."));
            rows.add(new Row("ice/bucket","Ice surface",List.of(filled),List.of(new Output(iceBlock,1f),new Output(empty,1f),new Output(snow,.05f)),iceNote+" Water bucket consumed, empty bucket returned."));
            rows.add(new Row("ice/snowball","Ice surface",List.of(snow),List.of(new Output(iceBlock,1f),new Output(snow,.05f)),iceNote+" One snowball is consumed."));
            ItemStack two=iceBlock.copy();two.stackSize=2;
            rows.add(new Row("ice/both","Ice surface",List.of(filled,snow),List.of(new Output(two,1f),new Output(empty,1f),new Output(snow,.05f)),iceNote+" Both materials in the inventory are consumed."));
            return new Fisher(owner.id,station,List.copyOf(rows));
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] MineFactory Fisher unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
}
