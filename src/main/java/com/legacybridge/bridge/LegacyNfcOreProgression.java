package com.legacybridge.bridge;

import com.legacybridge.*;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import net.minecraft.core.block.*;
import net.minecraft.core.item.*;
import net.minecraft.core.world.*;

public final class LegacyNfcOreProgression {
    private static volatile LegacyModContainer owner;
    private static volatile Item rawCoal;
    private LegacyNfcOreProgression(){}
    static synchronized void prepare(ClassLoader source){
        owner=null;rawCoal=null;
        if(source==null||source!=LegacyClassLoader.sharedOrNull())return;
        var declared=BridgeRuntime.ownerOfClass("net.newfrontiercraft.nfc.events.init.ChunkListener");
        if(declared==null||!declared.active()||!"nfc".equals(declared.id)||!"babric".equals(declared.kind)||declared.classLoader!=source||!LegacyNfcMaterialCompat.verified(declared.jar))return;
        try{
            var fields=Class.forName("net.newfrontiercraft.nfc.events.init.BlockListener",false,source);
            for(String name:new String[]{"copperOre","tinOre","aluminiumOre"}){
                Object block=fields.getField(name).get(null);
                var pending=LegacyContentRegistry.blockOf(block);
                if(pending==null||!pending.registered||!declared.id.equals(pending.modId)||!(pending.btaBlock instanceof Block<?> physical)||Blocks.getBlock(physical.id())!=physical)return;
            }
            owner=declared;
            Logger.info("[nfc] Original four stock ore generation exclusions enabled for native overworld families");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Original ore progression unavailable; native generation unchanged: "+failure);}
    }
    static synchronized void release(ClassLoader source){if(owner!=null&&owner.classLoader==source){owner=null;rawCoal=null;}}
    static synchronized void commit(){
        var o=owner;if(o==null||!o.active())return;
        try{
            var c=Class.forName("net.newfrontiercraft.nfc.events.init.ItemListener",false,o.classLoader);
            Object source=c.getField("rawCoal").get(null);if(!(source instanceof net.minecraft.src.Item shim))return;
            Item physical=shim.toCore();
            if(physical==null||physical.namespaceID==null||!"nfc:item/raw_coal".equals(physical.namespaceID.toString())||Item.getItem(physical.id)!=physical)return;
            var registry=Class.forName("net.newfrontiercraft.nfc.registry.KilnRecipeRegistry",false,o.classLoader);
            Object result=registry.getMethod("getResult",net.minecraft.src.ItemStack.class).invoke(registry.getMethod("getInstance").invoke(null),new net.minecraft.src.ItemStack(shim,1,0));
            if(result==null)return;
            var output=result.getClass().getMethod("output").invoke(result);
            if(!(output instanceof net.minecraft.src.ItemStack stack))return;
            var core=stack.toCore();
            if(core==null||core.getItem()!=Items.COAL||core.getMetadata()!=0||core.stackSize!=1)return;
            Object heat=result.getClass().getMethod("requiredHeat").invoke(result);Object time=result.getClass().getMethod("requiredTime").invoke(result);
            if(!(heat instanceof Enum<?> h)||!"WARM".equals(h.name())||!Integer.valueOf(400).equals(time))return;
            rawCoal=physical;
            Logger.info("[nfc] Original raw coal drop enabled after verified WARM/400 kiln route");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Original coal drop unavailable; native coal unchanged: "+failure);}
    }
    static boolean originalActive(){var o=owner;return o!=null&&o.active();}
    public static boolean suppress(World w,int id,Int2IntArrayMap variants){
        var o=owner;
        if(o==null||!o.active()||w==null||w.getDimension()!=Dimension.OVERWORLD||!LegacyStationWorldGen.sourceDecorationAvailable(w))return false;
        if(variants!=null)return variants==BlockLogicOreCoal.variantMap||variants==BlockLogicOreIron.variantMap||variants==BlockLogicOreGold.variantMap||variants==BlockLogicOreDiamond.variantMap;
        if(id<=0||id>=Blocks.blocksList.length)return false;
        var b=Blocks.getBlock(id);if(b==null||!"minecraft".equals(b.namespaceId().namespace()))return false;
        return BlockLogicOreCoal.variantMap.containsValue(id)||BlockLogicOreIron.variantMap.containsValue(id)||BlockLogicOreGold.variantMap.containsValue(id)||BlockLogicOreDiamond.variantMap.containsValue(id);
    }
    public static ItemStack[] replaceCoal(ItemStack[] old){
        var o=owner;var item=rawCoal;
        if(o==null||!o.active()||item==null||old==null||old.length!=1||old[0]==null||old[0].getItem()!=Items.COAL||old[0].stackSize!=1||old[0].getMetadata()!=0)return old;
        return new ItemStack[]{new ItemStack(item,1,0)};
    }
}
