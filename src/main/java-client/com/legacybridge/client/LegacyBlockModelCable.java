package com.legacybridge.client;

import java.lang.reflect.Method;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

   
                                                                              
                                                                         
                                                                      
                                                                           
                                        
  
                                                                            
                                                                             
                                                                     
                                                                          
                                      
  
                                                                        
                                                             
   
public class LegacyBlockModelCable<T extends BlockLogic> extends BlockModelStandard<T> {

    private static final int[][] DIRS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1},
    };

    private final String textureNsid;
    private final Object shimBlock;
    private Method thicknessMethod;
    private final boolean originalIc2;
    private final Class<?> cableTile, sink, sourceType, conductor;
    private final Method originalCanInteract;
    private final java.lang.reflect.Field originalColor;

    public LegacyBlockModelCable(Block<T> block, Object shimBlock, String textureNsid) {
        super(block);
        this.shimBlock = shimBlock;
        this.textureNsid = textureNsid;
        Class<?> ct=null,si=null,so=null,co=null;Method interact=null;java.lang.reflect.Field color=null;
        if(shimBlock.getClass().getName().equals("ic2.BlockCable"))try{
            ClassLoader l=shimBlock.getClass().getClassLoader();ct=Class.forName("ic2.TileEntityCable",false,l);si=Class.forName("ic2.IEnergySink",false,l);so=Class.forName("ic2.IEnergySource",false,l);co=Class.forName("ic2.IEnergyConductor",false,l);interact=ct.getMethod("canInteractWithCable",ct);color=ct.getField("color");
        }catch(ReflectiveOperationException|LinkageError ignored){}
        cableTile=ct;sink=si;sourceType=so;conductor=co;originalCanInteract=interact;originalColor=color;originalIc2=ct!=null&&si!=null&&so!=null&&co!=null&&interact!=null&&color!=null;
    }

    private float thickness(int meta) {
        if (thicknessMethod == null) {
            try {
                thicknessMethod = shimBlock.getClass().getMethod("getCableThickness", int.class);
            } catch (Throwable t) {
                return 6.0f / 16.0f;
            }
        }
        try {
            Object r = thicknessMethod.invoke(shimBlock, Integer.valueOf(meta));
            if (r instanceof Float) {
                float f = ((Float) r).floatValue();
                if (f > 0.0f && f <= 1.0f) return f;
            }
        } catch (Throwable ignored) {
        }
        return 6.0f / 16.0f;
    }

    private boolean connects(WorldSource source, TilePosc pos, int[] d) {
        try {
            TilePos n = new TilePos(pos.x() + d[0], pos.y() + d[1], pos.z() + d[2]);
            Block<?> nb = source.getBlockType(n);
            if (nb == null) return false;
            if(originalIc2){Object own=source.getTileEntity(pos),other=source.getTileEntity(n);if(!cableTile.isInstance(own)||other==null)return false;
                if(cableTile.isInstance(other))return Boolean.TRUE.equals(originalCanInteract.invoke(own,other));
                                                                                                            
                return sink.isInstance(other)||sourceType.isInstance(other)||conductor.isInstance(other);
            }
            if (nb.id() == this.block.id()) return true;                    
                                                                                
            return source.getTileEntity(n) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource source,
                          @NotNull TilePosc pos) {
        int meta = source.getBlockData(pos);
        float f = thickness(meta);
        float fi = (1.0f - f) / 2.0f;
        boolean any = false;
                      
        any |= renderBox(tessellator, source, pos,
                new AABBd(fi, fi, fi, fi + f, fi + f, fi + f), meta);
                                                                                 
        for (int i = 0; i < DIRS.length; i++) {
            if (!connects(source, pos, DIRS[i])) continue;
            AABBd arm;
            switch (i) {
                case 0:  arm = new AABBd(fi + f, fi, fi, 1.0, fi + f, fi + f); break;      
                case 1:  arm = new AABBd(0.0, fi, fi, fi, fi + f, fi + f); break;         
                case 2:  arm = new AABBd(fi, fi + f, fi, fi + f, 1.0, fi + f); break;      
                case 3:  arm = new AABBd(fi, 0.0, fi, fi + f, fi, fi + f); break;         
                case 4:  arm = new AABBd(fi, fi, fi + f, fi + f, fi + f, 1.0); break;      
                default: arm = new AABBd(fi, fi, 0.0, fi + f, fi + f, fi); break;         
            }
            any |= renderBox(tessellator, source, pos, arm, meta);
        }
        return any;
    }

    private boolean renderBox(TessellatorGeneral tess, WorldSource source, TilePosc pos,
                              AABBdc bounds, int meta) {
        try {
            return renderBlocks.renderStandardBlock(tess, source, this, bounds, pos);
        } catch (Throwable t) {
            return false;
        }
    }
                                                                           
                                                        
    @Override
    public IconCoordinate getBlockTextureFromSideAndMetadata(@NotNull Side side, int data) {
        IconCoordinate c = null;
        try {
            c = LegacyTextureLookup.find(textureNsid + "_m" + data + "_north");
        } catch (Throwable ignored) {
        }
        if (c != null) return c;
        try {
            c = LegacyTextureLookup.find(textureNsid);
        } catch (Throwable ignored) {
        }
        if (c != null) return c;
        return super.getBlockTextureFromSideAndMetadata(side, data);
    }

    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        int meta=source.getBlockData(pos);
        if(originalIc2)try{Object tile=source.getTileEntity(pos);if(cableTile.isInstance(tile)){
            int color=originalColor.getInt(tile);var icon=LegacyTextureLookup.find(textureNsid+"_m"+meta+"_c"+color);if(icon!=null)return icon;
        }}catch(ReflectiveOperationException|LinkageError ignored){}
        return getBlockTextureFromSideAndMetadata(side,meta);
    }

    @Override
    public boolean shouldItemRender3d() {
        return true;
    }

                                                                             
    @NotNull
    @Override
    public AABBdc getBlockBoundsForItemRender() {
        float f = 6.0f / 16.0f;
        float fi = (1.0f - f) / 2.0f;
        return new AABBd(fi, fi, fi, fi + f, fi + f, fi + f);
    }
}
