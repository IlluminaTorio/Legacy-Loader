package com.legacybridge.bridge;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.block.*;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.data.tag.Tag;
import net.minecraft.core.item.*;
import net.minecraft.core.sound.BlockSound;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.*;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import turniplabs.halplibe.helper.BlockBuilder;

public final class LegacyEarlyBlockApi {
    private LegacyEarlyBlockApi(){}
    private static final java.util.Map<Block<?>,Block<?>> DROPS=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    public static Block<?> dropBlock(Block<?> b){return DROPS.getOrDefault(b,b);}
    private static final ThreadLocal<Block<?>> CONSTRUCTING=new ThreadLocal<>();
    private static Block<?> current(){return Objects.requireNonNull(CONSTRUCTING.get(),"Old block logic constructed outside builder");}
    public record Spec(Class<?> type,String name,int id,Material material,boolean lit){
        public Spec withLitInteriorSurface(boolean b){return new Spec(type,name,id,material,b);}
    }
    public static Spec spec(Class<?> type,String name,int id,Material mat){return new Spec(type,name,id,mat,false);}
    public static class Logic extends BlockLogic {
        public final int id;
        protected final Material blockMaterial;
        public Logic(String name,int id,Material material){super(current(),material);this.id=id;this.blockMaterial=material;}
        public ItemStack[] getBreakResult(World w,EnumDropCause c,int x,int y,int z,int meta,TileEntity te){return super.getBreakResult(w,c,new TilePos(x,y,z),meta,te);}
        @Override public ItemStack[] getBreakResult(World w,EnumDropCause c,TilePosc p,int meta,TileEntity te){return getBreakResult(w,c,p.x(),p.y(),p.z(),meta,te);}
    }
    private static Fluid getFluid(Material mat){if(mat==Materials.WATER)return new FluidWater();if(mat==Materials.LAVA)return new FluidLava();throw new IllegalArgumentException("Unmapped early fluid material "+mat);}
    private static TilePos pos(int x,int y,int z){return new TilePos(x,y,z);}
    public static class Flowing extends BlockLogicFluidFlowing {
        public final int id;
        protected final Material blockMaterial;
        public Flowing(String name,int id,Material mat){super(current(),mat,getFluid(mat),mat==Materials.WATER?Blocks.FLUID_WATER_STILL:Blocks.FLUID_LAVA_STILL);this.id=id;this.blockMaterial=mat;}
        public int getDepth(WorldSource w,int x,int y,int z){return super.getDepth(w,pos(x,y,z));}
        public int tickRate(){return super.tickDelay();}
        public void fizz(World w,int x,int y,int z){BlockLogicFluid.fizz(w,pos(x,y,z));}
        public void updateTick(World w,int x,int y,int z,java.util.Random r){super.updateTick(w,pos(x,y,z),r,false);}
        @Override public void updateTick(World w,TilePosc p,java.util.Random r,boolean forced){updateTick(w,p.x(),p.y(),p.z(),r);}
        public boolean canPlaceBlockAt(World w,int x,int y,int z){return super.canPlaceAt(w,pos(x,y,z));}
        @Override public boolean canPlaceAt(World w,TilePosc p){return canPlaceBlockAt(w,p.x(),p.y(),p.z());}
        public boolean canBlockStay(World w,int x,int y,int z){return super.canStay(w,pos(x,y,z));}
        @Override public boolean canStay(World w,TilePosc p){return canBlockStay(w,p.x(),p.y(),p.z());}
        public void onBlockRemoved(World w,int x,int y,int z,int meta){super.onRemoved(w,pos(x,y,z),meta);}
        @Override public void onRemoved(World w,TilePosc p,int meta){onBlockRemoved(w,p.x(),p.y(),p.z(),meta);}
        public ItemStack[] getBreakResult(World w,EnumDropCause c,int x,int y,int z,int meta,TileEntity te){return super.getBreakResult(w,c,meta,te);}
        @Override public ItemStack[] getBreakResult(World w,EnumDropCause c,TilePosc p,int meta,TileEntity te){return getBreakResult(w,c,p.x(),p.y(),p.z(),meta,te);}
    }
    public static class Still extends BlockLogicFluidStill {
        public final int id;
        protected final Material blockMaterial;
        public Still(String name,int id,Material mat){super(current(),mat,getFluid(mat),mat==Materials.WATER?Blocks.FLUID_WATER_FLOWING:Blocks.FLUID_LAVA_FLOWING);this.id=id;this.blockMaterial=mat;}
        public int tickRate(){return super.tickDelay();}
        public void fizz(World w,int x,int y,int z){BlockLogicFluid.fizz(w,pos(x,y,z));}
        public void updateTick(World w,int x,int y,int z,java.util.Random r){super.updateTick(w,pos(x,y,z),r,false);}
        @Override public void updateTick(World w,TilePosc p,java.util.Random r,boolean forced){updateTick(w,p.x(),p.y(),p.z(),r);}
        public void onNeighborBlockChange(World w,int x,int y,int z,int id){super.onNeighborChanged(w,pos(x,y,z),Blocks.getBlock(id));}
        @Override public void onNeighborChanged(World w,TilePosc p,Block<?> b){onNeighborBlockChange(w,p.x(),p.y(),p.z(),b==null?0:b.id());}
        public boolean canPlaceBlockAt(World w,int x,int y,int z){return super.canPlaceAt(w,pos(x,y,z));}
        @Override public boolean canPlaceAt(World w,TilePosc p){return canPlaceBlockAt(w,p.x(),p.y(),p.z());}
        public boolean canBlockStay(World w,int x,int y,int z){return super.canStay(w,pos(x,y,z));}
        @Override public boolean canStay(World w,TilePosc p){return canBlockStay(w,p.x(),p.y(),p.z());}
        public void onBlockRemoved(World w,int x,int y,int z,int meta){super.onRemoved(w,pos(x,y,z),meta);}
        @Override public void onRemoved(World w,TilePosc p,int meta){onBlockRemoved(w,p.x(),p.y(),p.z(),meta);}
        public ItemStack[] getBreakResult(World w,EnumDropCause c,int x,int y,int z,int meta,TileEntity te){return super.getBreakResult(w,c,meta,te);}
        @Override public ItemStack[] getBreakResult(World w,EnumDropCause c,TilePosc p,int meta,TileEntity te){return getBreakResult(w,c,p.x(),p.y(),p.z(),meta,te);}
    }
    public static final class Builder {
        private final BlockBuilder nativeBuilder;
        private String texture;
        private Function<Block<?>,?> blockModel;
        private Function<Item,?> itemModel;
        private Block<?> drop;
        public Builder(String mod){nativeBuilder=new BlockBuilder(mod);}
        private Builder(BlockBuilder b,Builder from){nativeBuilder=b;texture=from.texture;blockModel=from.blockModel;itemModel=from.itemModel;drop=from.drop;}
        private Builder next(BlockBuilder b){return new Builder(b,this);}
        public Builder setHardness(float v){return next(nativeBuilder.setHardness(v));}
        public Builder setResistance(float v){return next(nativeBuilder.setResistance(v));}
        public Builder setLightOpacity(int v){return next(nativeBuilder.setLightOpacity(v));}
        public Builder setLuminance(int v){return next(nativeBuilder.setLuminance(v));}
        public Builder setBlockSound(BlockSound v){return next(nativeBuilder.setBlockSound(v));}
        @SuppressWarnings({"rawtypes","unchecked"}) public Builder setTags(Tag[] v){return next(nativeBuilder.setTags(v));}
        public Builder setTextures(String v){Builder n=next(nativeBuilder.clone());n.texture=v;return n;}
        public Builder setBlockModel(Function<Block<?>,?> v){Builder n=next(nativeBuilder.clone());n.blockModel=v;return n;}
        public Builder setItemModel(Function<Item,?> v){Builder n=next(nativeBuilder.clone());n.itemModel=v;return n;}
        public Builder setBlockDrop(Block<?> v){Builder n=next(nativeBuilder.clone());n.drop=v;return n;}
        public Block<?> build(Spec spec){
            if(!BlockLogic.class.isAssignableFrom(spec.type()))throw new IllegalArgumentException("Not a translated old Block "+spec.type());
            Block<?> b=nativeBuilder.build(spec.name(),spec.id(),block->{
                Block<?> previous=CONSTRUCTING.get();CONSTRUCTING.set(block);
                try{return (BlockLogic) spec.type().getConstructor(String.class,int.class,Material.class).newInstance(spec.name(),spec.id(),spec.material());}
                catch(ReflectiveOperationException e){throw new IllegalStateException("Early block constructor "+spec.type(),e);}
                finally{if(previous==null)CONSTRUCTING.remove();else CONSTRUCTING.set(previous);}
            });
            if(spec.lit())b.withLitInteriorSurface(true);
            if(drop!=null)DROPS.put(b,drop);
            if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT){
                if(blockModel!=null)Halplibe53Bridge.setBlockModel(b,()->blockModel.apply(b));
                else if(texture!=null)Halplibe53Bridge.setBlockModel(b,()->com.legacybridge.client.LegacyEarlyBlockModels.standard(b,texture));
                if(itemModel!=null)com.legacybridge.client.LegacyEarlyBlockModels.queueItem(b,itemModel);
            }
            return b;
        }
    }
    public static boolean canStay(Block<?> b,World w,int x,int y,int z){return b.canStay(w,new TilePos(x,y,z));}
    public static void lightBlock(Block<?> b,int level){b.withLightBlock(level);}
}
