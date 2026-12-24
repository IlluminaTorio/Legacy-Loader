package net.minecraft.src;

import java.lang.reflect.Method;
import com.legacybridge.LegacyClassLoader;

                                                                        
                                                                          
                                                                          
                                                                           
                                
public final class LegacySapiToolBridge{
    private LegacySapiToolBridge(){}
    private static boolean actualTool(Object item){
        if(item==null)return false;
        for(Class<?> c=item.getClass();c!=null;c=c.getSuperclass())if("Tool".equals(c.getName()))return true;
        return false;
    }
    public static boolean isTool(Object item){
        return actualTool(item)||item instanceof ItemTool;
    }
    private static Object toolBase(ItemTool tool)throws ReflectiveOperationException{
        try{
            Method m=tool.getClass().getMethod("getToolBase");return m.invoke(tool);
        }catch(NoSuchMethodException absent){
                                                              
            String name=tool instanceof ItemPickaxe?"Pickaxe":tool instanceof ItemAxe?"Axe":tool instanceof ItemSpade?"Shovel":null;
            if(name==null)return null;
            ClassLoader loader=LegacyClassLoader.sharedOrNull();
            if(loader==null)return null;
            return Class.forName("ToolBase",true,loader).getField(name).get(null);
        }
    }
    private static float power(ItemTool tool){
                                                                              
        EnumToolMaterial material=tool.material;
        return material==EnumToolMaterial.EMERALD?80f:material==EnumToolMaterial.IRON?60f:material==EnumToolMaterial.STONE?40f:20f;
    }
    private static boolean onList(ItemTool tool,Object base,int blockId)throws ReflectiveOperationException{
        if(tool.blocksEffective!=null)for(Block b:tool.blocksEffective)if(b!=null&&b.blockID==blockId)return true;
        if(base!=null){
            Object list=base.getClass().getField("mineBlocks").get(base);
            if(list instanceof Iterable<?> values)for(Object entry:values)
                if(entry!=null&&entry.getClass().getField("blockID").getInt(entry)==blockId)return true;
        }
        return false;
    }
    public static boolean canHarvest(Object item,Block block){
        if(block==null||item==null)return false;
        try{
            if(actualTool(item))return Boolean.TRUE.equals(item.getClass().getMethod("canHarvest",Block.class).invoke(item,block));
            if(!(item instanceof ItemTool tool))return false;
            Object base=toolBase(tool);float power=power(tool);
                                                                             
                                                                              
            if(!onList(tool,base,block.blockID)){
                Material m=block.blockMaterial;
                if(tool instanceof ItemPickaxe){
                    if(tool.shiftedIndex<=369)return false;
                    if(m==Material.rock||m==Material.ice||m==Material.iron&&power>=40f)return true;
                }else if(tool instanceof ItemAxe){
                    if(tool.shiftedIndex<=369)return false;
                    if(m==Material.wood||m==Material.leaves||m==Material.plants||m==Material.cactus||m==Material.pumpkin)return true;
                }else if(tool instanceof ItemSpade){
                    if(tool.shiftedIndex<=369)return false;
                    if(m==Material.grass||m==Material.ground||m==Material.sand||m==Material.snowLayer||m==Material.builtSnow||m==Material.clay)return true;
                }
            }
            if(base!=null&&Boolean.TRUE.equals(base.getClass().getMethod("canHarvest",Block.class,float.class).invoke(base,block,power)))return true;
                                                                           
                                                                             
                                                                             
            if(tool.blocksEffective!=null)for(Block b:tool.blocksEffective)
                if(b!=null&&(b.blockID==block.blockID||power>=0f))return true;
            return false;
        }catch(ReflectiveOperationException e){
            throw new IllegalStateException("Original SAPI ToolBase unavailable for "+item.getClass().getName(),e);
        }
    }
}
