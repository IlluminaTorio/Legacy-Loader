package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.entity.TileEntity;

                                                                            
                                                                            
                                                          
public final class LegacyLabyrinthClient{
    private static boolean warned;
    private static float angle;
    private static int draws;
    private LegacyLabyrinthClient(){}
    public static int rewardDraws(){return draws;}
    public static boolean renderReward(Object renderer,TileEntity tile,TessellatorGeneral tess,double x,double y,double z,float partial){
        if(renderer==null||tile==null||!"TileEntityRewardCaseRenderer".equals(renderer.getClass().getName())||
                !"TileEntityRewardCase".equals(tile.getClass().getName()))return false;
        try{
            var legacy=(net.minecraft.src.TileEntity)tile;
            var st=(net.minecraft.src.ItemStack)tile.getClass().getMethod("getItemStack").invoke(tile);
            if(st==null||legacy.worldObj==null||legacy.tilePos==null)return true;
            var core=st.toCore();if(core==null||core.getItem()==null)return true;
            var model=net.minecraft.client.render.item.model.ItemModelDispatcher.getInstance().getDispatch(core.getItem());if(model==null)return true;
            byte light=legacy.worldObj.getBlockType(legacy.tilePos).getLightIndex(legacy.worldObj,legacy.tilePos);
            angle=(angle+1.5f)%360f;
            GLRenderer.pushFrame();try{
                GLRenderer.setShader(Shaders.ITEM);
                GLRenderer.disableState(State.CULL_FACE);
                GLRenderer.enableState(State.BLEND);
                GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);
                GLRenderer.setColor4f(1,1,1,1);
                GLRenderer.modelM4f().translate((float)x+.5f,(float)y+.52f,(float)z+.5f)
                    .rotateY((float)Math.toRadians(angle)).scale(2f/3f);
                model.render(tess,null,core,"legacybridge_labyrinth_reward",false,1,light,partial,false);draws++;
            }finally{GLRenderer.popFrame();}
        }catch(Exception|LinkageError failure){if(!warned){warned=true;Logger.warn("[Labyrinth] original reward display "+failure);}}
        return true;
    }
}
