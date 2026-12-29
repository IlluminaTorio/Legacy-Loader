package com.legacybridge.client;
import com.legacybridge.bridge.LegacyStationModelArt;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

public final class LegacyBlockModelBnbObj<T extends BlockLogic> extends BlockModelStandard<T>{
    private final String base;
    private final LegacyStationModelArt.ObjArt art;
    public LegacyBlockModelBnbObj(Block<T> block,net.minecraft.src.Block original,String base,LegacyStationModelArt.ObjArt art){
        super(block);this.base=base;this.art=art;setAllTextures(base);onRenderLayer(original.getRenderBlockPass());
    }
    public LegacyStationModelArt.ObjArt sourceArt(){return art;}
    public LegacyStationModelArt.ModelChoice selection(WorldSource world,TilePosc pos){
        return art.choose((world.getBlockData(pos)>>>4)&15,LegacyStationModelArt.VariantArt.seed(pos.x(),pos.y(),pos.z()));
    }
    private boolean draw(TessellatorGeneral tess,LegacyStationModelArt.ModelChoice choice,double x,double y,double z,int light,int tint){
        if(choice==null)return false;var mesh=art.meshes().get(choice.model());boolean rendered=false;
        for(var quad:mesh.quads()){
            var icon=LegacyTextureLookup.find(base+"_obj"+choice.model()+"_a"+quad.texture());if(icon==null||icon.getArea()<=0)continue;
            tess.setLightmapCoord1i(quad.emissive()?255:light);tess.setColorOpaque3f(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f);
            tess.setNormal(0,1,0);
            float[] data=quad.data();for(int i=0;i<4;i++){
                double vx=data[i*5],vy=data[i*5+1],vz=data[i*5+2],rx=vx,rz=vz;
                switch(choice.y()&3){case 1->{rx=1-vz;rz=vx;}case 2->{rx=1-vx;rz=1-vz;}case 3->{rx=vz;rz=1-vx;}default->{}}
                tess.addVertexWithUV(x+rx,y+vy,z+rz,icon.getSubIconU(data[i*5+3]),icon.getSubIconV(data[i*5+4]));
            }rendered=true;
        }return rendered;
    }
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        int tint=BlockColorDispatcher.getInstance().getDispatch(block).getWorldColor(world,pos,0);
        return draw(tess,selection(world,pos),pos.x(),pos.y(),pos.z(),block.getLightIndex(world,pos)&255,tint);
    }
    @Override public void renderStandalone(TessellatorGeneral tess,int meta,byte light){
        var selected=art.choose((meta>>>4)&15,42L);
        if(selected==null||art.meshes().get(selected.model()).quads().isEmpty()){
            for(int i=0;i<art.meshes().size();i++)if(!art.meshes().get(i).quads().isEmpty()){selected=new LegacyStationModelArt.ModelChoice(i,0,0,1,false);break;}
        }
        tess.offsetTranslation(-.5,-.5,-.5);tess.startDrawingQuads();draw(tess,selected,0,0,0,light&255,getStandaloneTintColor(meta));tess.draw();tess.offsetTranslation(.5,.5,.5);
    }
    @Override public boolean shouldItemRender3d(){return true;}
}
