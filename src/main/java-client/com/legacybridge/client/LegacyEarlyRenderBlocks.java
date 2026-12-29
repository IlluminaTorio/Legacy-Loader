package com.legacybridge.client;
import net.minecraft.client.render.block.model.*;import net.minecraft.client.render.tessellator.TessellatorGeneral;import net.minecraft.core.block.Block;import net.minecraft.core.world.WorldSource;import net.minecraft.core.world.pos.TilePosc;import org.joml.primitives.AABBd;

public class LegacyEarlyRenderBlocks {
    private static final ThreadLocal<LegacyEarlyRenderBlocks> ACTIVE=new ThreadLocal<>();
    private BlockModelStandard model;private Block<?> block;private WorldSource world;private TilePosc pos;private TessellatorGeneral tess;private RenderBlocks nativeRenderer;private AABBd bounds;
    public LegacyEarlyRenderBlocks(){}
    public LegacyEarlyRenderBlocks(BlockModelStandard model,Block<?> block,WorldSource world,TilePosc pos,TessellatorGeneral tess,RenderBlocks renderer){this.model=model;this.block=block;this.world=world;this.pos=pos;this.tess=tess;nativeRenderer=renderer;bounds=new AABBd(block.getLogic().getBounds());}
    public static boolean invoke(java.lang.reflect.Method method,LegacyEarlyRenderBlocks scope)throws ReflectiveOperationException {var previous=ACTIVE.get();ACTIVE.set(scope);try{return (Boolean)method.invoke(null,scope,scope.world,scope.block.getLogic(),scope.pos.x(),scope.pos.y(),scope.pos.z());}finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}}
    private boolean owns(Object b){return b==block||b==block.getLogic();}
    public static void setBounds(Object block,float a,float b,float c,float d,float e,float f){var active=ACTIVE.get();if(active==null||!active.owns(block))throw new IllegalStateException("old render bounds outside original source callback");active.bounds=new AABBd(a,b,c,d,e,f);}
    public boolean renderStandardBlock(Object target,int x,int y,int z){if(!owns(target)||x!=pos.x()||y!=pos.y()||z!=pos.z())throw new IllegalArgumentException("Foreign historical render callback state");return nativeRenderer.renderStandardBlock(tess,world,model,bounds,pos);}
}
