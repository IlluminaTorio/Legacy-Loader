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
    public static Spec spec(Class<?> type,String name,int id){return new Spec(type,name,id,null,false);}
    public record ModelSpec(int renderType){}
    public record ColorSpec(String name){}
    public static int texCoordToIndex(int x,int y){return x+y*32;}
    private static final java.util.Map<String,String> TRANSLATION_ALIASES=java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>());


    public static String sourceTranslationKey(String key){
        if(key==null)return null;
        synchronized(TRANSLATION_ALIASES){
            String best=null,original=null;
            for(var alias:TRANSLATION_ALIASES.entrySet())if(key.startsWith(alias.getKey()+".")&&(best==null||alias.getKey().length()>best.length())){best=alias.getKey();original=alias.getValue();}
            return best==null?null:original+key.substring(best.length());
        }
    }
    public static String liveTranslationAlias(java.util.Properties props,String key){
        String original=sourceTranslationKey(key);
        return original==null?null:props.getProperty(original);
    }
    public static boolean oldTranslucent(int id){if(id==0)return true;Block<?> b=oldLookup(id);return b!=null&&b.translucent();}
    public static Block<?> oldLookup(int id){if(id<=0||id>=Blocks.blocksList.length)return null;return Blocks.blocksList[id];}
    @SuppressWarnings({"rawtypes","unchecked"}) public static boolean oldHasTag(int id,net.minecraft.core.data.tag.Tag tag){Block<?> b=oldLookup(id);return b!=null&&b.hasTag(tag);}
    private static final java.util.Map<String,java.util.Map<Integer,Block<?>>> ORIGINAL_IDS=new java.util.HashMap<>();
    private static synchronized void rememberOriginal(String owner,int sourceId,Block<?> block){var m=ORIGINAL_IDS.computeIfAbsent(owner,k->new java.util.HashMap<>());Block<?> old=m.putIfAbsent(sourceId,block);if(old!=null&&old!=block)throw new IllegalStateException("Duplicate historical block ID "+owner+":"+sourceId);}
    public static synchronized Block<?> originalVariant(String owner,Block<?> original,int offset){var m=ORIGINAL_IDS.get(owner);if(m==null)return null;for(var e:m.entrySet())if(e.getValue()==original)return m.get(e.getKey()+offset);return null;}
    private static final java.util.Map<Block<?>,int[]> TEXTURES=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    public static int[] textures(Block<?> b){return TEXTURES.computeIfAbsent(b,k->new int[6]);}
    public static int texture(Block<?> b,net.minecraft.core.util.helper.Side side,int meta){return textures(b)[side.id];}

    public static class Logic extends BlockLogic {
        public final int id;
        protected final Material blockMaterial;
        public final int[] atlasIndices;
        public Logic(String name,int id,Material material){super(current(),material);this.id=id;this.blockMaterial=material;atlasIndices=textures(block);}
        public Block<?> setTicking(boolean value){return block.setTicking(value);}
        public void setBlockBounds(float a,float b,float c,float d,float e,float f){super.setBlockBounds(a,b,c,d,e,f);}
        public org.joml.primitives.AABBd getSelectedBoundingBoxFromPool(World w,int x,int y,int z){return new org.joml.primitives.AABBd(super.getSelectionAABB(w,pos(x,y,z)));}
        public org.joml.primitives.AABBd getCollisionBoundingBoxFromPool(World w,int x,int y,int z){var result=super.getCollisionAABB(w,pos(x,y,z));return result==null?null:new org.joml.primitives.AABBd(result);}
        @Override public org.joml.primitives.AABBdc getSelectionAABB(WorldSource w,TilePosc p){return w instanceof World world?getSelectedBoundingBoxFromPool(world,p.x(),p.y(),p.z()):super.getSelectionAABB(w,p);}
        @Override public org.joml.primitives.AABBdc getCollisionAABB(WorldSource w,TilePosc p){return w instanceof World world?getCollisionBoundingBoxFromPool(world,p.x(),p.y(),p.z()):super.getCollisionAABB(w,p);}
        public int tickRate(){return super.tickDelay();}
        public int getBlockTextureFromSideAndMetadata(net.minecraft.core.util.helper.Side side,int meta){return atlasIndices[side.id];}
        public int getBlockTexture(WorldSource w,int x,int y,int z,net.minecraft.core.util.helper.Side side){return getBlockTextureFromSideAndMetadata(side,w.getBlockMetadata(x,y,z));}
        public boolean blockActivated(World w,int x,int y,int z,net.minecraft.core.entity.player.Player p){return false;}
        @Override public boolean onInteracted(World w,TilePosc p,net.minecraft.core.entity.player.Player player,net.minecraft.core.util.helper.Side side,double a,double b){return blockActivated(w,p.x(),p.y(),p.z(),player);}
        public void onBlockRemoved(World w,int x,int y,int z,int meta){super.onRemoved(w,pos(x,y,z),meta);}
        public void onNeighborBlockChange(World w,int x,int y,int z,int id){super.onNeighborChanged(w,pos(x,y,z),Blocks.getBlock(id));}
        @Override public void onNeighborChanged(World w,TilePosc p,Block<?> b){onNeighborBlockChange(w,p.x(),p.y(),p.z(),b==null?0:b.id());}
        public void onBlockAdded(World w,int x,int y,int z){super.onPlacedByWorld(w,pos(x,y,z));}
        @Override public void onPlacedByWorld(World w,TilePosc p){onBlockAdded(w,p.x(),p.y(),p.z());}
        @Override public void onRemoved(World w,TilePosc p,int meta){onBlockRemoved(w,p.x(),p.y(),p.z(),meta);}
        public void updateTick(World w,int x,int y,int z,java.util.Random r){super.updateTick(w,pos(x,y,z),r,false);}
        @Override public void updateTick(World w,TilePosc p,java.util.Random r,boolean forced){updateTick(w,p.x(),p.y(),p.z(),r);}
        public void randomDisplayTick(World w,int x,int y,int z,java.util.Random r){super.animationTick(w,pos(x,y,z),r);}
        @Override public void animationTick(World w,TilePosc p,java.util.Random r){randomDisplayTick(w,p.x(),p.y(),p.z(),r);}
        public void onEntityCollidedWithBlock(World w,int x,int y,int z,net.minecraft.core.entity.Entity e){super.onEntityCollision(w,pos(x,y,z),e);}
        @Override public void onEntityCollision(World w,TilePosc p,net.minecraft.core.entity.Entity e){onEntityCollidedWithBlock(w,p.x(),p.y(),p.z(),e);}
        public void onBlockDestroyedByPlayer(World w,int x,int y,int z,int meta,net.minecraft.core.entity.player.Player player,Item tool){super.onDestroyedByPlayer(w,pos(x,y,z),net.minecraft.core.util.helper.Side.NONE,meta,player,tool);}
        @Override public void onDestroyedByPlayer(World w,TilePosc p,net.minecraft.core.util.helper.Side side,int meta,net.minecraft.core.entity.player.Player player,Item tool){onBlockDestroyedByPlayer(w,p.x(),p.y(),p.z(),meta,player,tool);}

        public ItemStack[] getBreakResult(World w,EnumDropCause c,int x,int y,int z,int meta,TileEntity te){return super.getBreakResult(w,c,new TilePos(x,y,z),meta,te);}
        @Override public ItemStack[] getBreakResult(World w,EnumDropCause c,TilePosc p,int meta,TileEntity te){return getBreakResult(w,c,p.x(),p.y(),p.z(),meta,te);}
    }
    public static abstract class TileLogic extends Logic {
        public TileLogic(String name,int id,Material material){super(name,id,material);}
        protected abstract TileEntity getNewBlockEntity();
    }
    public static class Rotatable extends Logic {
        public Rotatable(String name,int id,Material material){super(name,id,material);}
        @Override public int getBlockTextureFromSideAndMetadata(net.minecraft.core.util.helper.Side side,int meta){return horizontalTexture(atlasIndices,side,meta);}
        @Override public void onBlockAdded(World w,int x,int y,int z){super.onBlockAdded(w,x,y,z);defaultDirection(w,x,y,z);}
        @Override public void onPlacedByMob(World w,TilePosc p,net.minecraft.core.util.helper.Side side,net.minecraft.core.entity.Mob mob,double a,double b){super.onPlacedByMob(w,p,side,mob,a,b);w.setBlockDataNotify(p,mob.getHorizontalPlacementDirection(side).opposite().id);}
    }
    public static abstract class TileRotatable extends TileLogic {
        public TileRotatable(String name,int id,Material material){super(name,id,material);}
        @Override public int getBlockTextureFromSideAndMetadata(net.minecraft.core.util.helper.Side side,int meta){return horizontalTexture(atlasIndices,side,meta);}
        @Override public void onBlockAdded(World w,int x,int y,int z){super.onBlockAdded(w,x,y,z);defaultDirection(w,x,y,z);}
        @Override public void onPlacedByMob(World w,TilePosc p,net.minecraft.core.util.helper.Side side,net.minecraft.core.entity.Mob mob,double a,double b){super.onPlacedByMob(w,p,side,mob,a,b);w.setBlockDataNotify(p,mob.getHorizontalPlacementDirection(side).opposite().id);}
    }
    private static boolean solid(World w,int x,int y,int z){Block<?> b=Blocks.getBlock(w.getBlockId(x,y,z));return b!=null&&b.solid();}
    private static void defaultDirection(World w,int x,int y,int z){if(w.isClientSide)return;int existing=w.getBlockMetadata(x,y,z);if(existing>=2&&existing<=5)return;int meta=3;boolean n=solid(w,x,y,z-1),s=solid(w,x,y,z+1),west=solid(w,x-1,y,z),east=solid(w,x+1,y,z);if(n&&!s)meta=3;if(s&&!n)meta=2;if(west&&!east)meta=5;if(east&&!west)meta=4;w.setBlockDataNotify(pos(x,y,z),meta);}
    private static int horizontalTexture(int[] textures,net.minecraft.core.util.helper.Side side,int meta){int i=6*meta+side.id;int[] map=net.minecraft.core.util.helper.Sides.orientationLookUpHorizontal;return textures[i<0||i>=map.length?0:map[i]];}
    public static class Log extends BlockLogicLog {
        public final int id; public final int[] atlasIndices;
        public Log(String name,int id){super(current());this.id=id;atlasIndices=textures(block);}
        public Block<?> setTicking(boolean value){return block.setTicking(value);}
        public int tickRate(){return super.tickDelay();}
        public int getBlockTextureFromSideAndMetadata(net.minecraft.core.util.helper.Side side,int meta){return atlasIndices[side.id];}
        public boolean blockActivated(World w,int x,int y,int z,net.minecraft.core.entity.player.Player player){return false;}
        @Override public boolean onInteracted(World w,TilePosc p,net.minecraft.core.entity.player.Player player,net.minecraft.core.util.helper.Side side,double a,double b){return blockActivated(w,p.x(),p.y(),p.z(),player);}
        public void updateTick(World w,int x,int y,int z,java.util.Random r){super.updateTick(w,pos(x,y,z),r,false);}
        @Override public void updateTick(World w,TilePosc p,java.util.Random r,boolean forced){updateTick(w,p.x(),p.y(),p.z(),r);}
        public void randomDisplayTick(World w,int x,int y,int z,java.util.Random r){super.animationTick(w,pos(x,y,z),r);}
        @Override public void animationTick(World w,TilePosc p,java.util.Random r){randomDisplayTick(w,p.x(),p.y(),p.z(),r);}
        public ItemStack[] getBreakResult(World w,EnumDropCause c,int x,int y,int z,int meta,TileEntity te){return super.getBreakResult(w,c,meta,te);}
        @Override public ItemStack[] getBreakResult(World w,EnumDropCause c,TilePosc p,int meta,TileEntity te){return getBreakResult(w,c,p.x(),p.y(),p.z(),meta,te);}
    }
    public static abstract class Leaves extends BlockLogicLeavesBase {
        public final int id; public final int[] atlasIndices;
        public Leaves(String name,int id,Material material,boolean opaque){super(current(),material,null);this.id=id;atlasIndices=textures(block);}
    }
    public static abstract class Sapling extends BlockLogicSaplingBase {
        public final int id; public final int[] atlasIndices;
        public Sapling(String name,int id){super(current());this.id=id;atlasIndices=textures(block);}
        public abstract void growTree(World w,int x,int y,int z,java.util.Random random);
        @Override public void growTree(World w,TilePosc p,java.util.Random random){growTree(w,p.x(),p.y(),p.z(),random);}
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
        private String texture; private final String owner; private int[] faceTokens; private ModelSpec oldModel; private ColorSpec oldColor;
        private Function<Block<?>,?> blockModel;
        private Function<Item,?> itemModel;
        private Block<?> drop;
        public Builder(String mod){nativeBuilder=new BlockBuilder(mod);owner=mod;}
        private Builder(BlockBuilder b,Builder from){nativeBuilder=b;owner=from.owner;faceTokens=from.faceTokens==null?null:from.faceTokens.clone();oldModel=from.oldModel;oldColor=from.oldColor;texture=from.texture;blockModel=from.blockModel;itemModel=from.itemModel;drop=from.drop;}
        private Builder next(BlockBuilder b){return new Builder(b,this);}
        public Builder setHardness(float v){return next(nativeBuilder.setHardness(v));}
        public Builder setResistance(float v){return next(nativeBuilder.setResistance(v));}
        public Builder setLightOpacity(int v){return next(nativeBuilder.setLightOpacity(v));}
        public Builder setLuminance(int v){return next(nativeBuilder.setLuminance(v));}
        public Builder setBlockSound(BlockSound v){return next(nativeBuilder.setBlockSound(v));}
        @SuppressWarnings({"rawtypes","unchecked"}) public Builder setTags(Tag[] v){return next(nativeBuilder.setTags(v));}
        public Builder setTextures(String v){Builder n=next(nativeBuilder.clone());n.texture=v; if(!v.contains(":")){int t=LegacyEarlyBlockTextures.register(owner,v);n.faceTokens=new int[]{t,t,t,t,t,t};}return n;}
        private Builder face(String value,int... faces){Builder n=next(nativeBuilder.clone());if(n.faceTokens==null)n.faceTokens=new int[6];int t=LegacyEarlyBlockTextures.register(owner,value);for(int face:faces)n.faceTokens[face]=t;return n;}
        public Builder setTopTexture(String v){return face(v,1);}public Builder setBottomTexture(String v){return face(v,0);}public Builder setNorthTexture(String v){return face(v,2);}public Builder setSouthTexture(String v){return face(v,3);}public Builder setWestTexture(String v){return face(v,4);}public Builder setEastTexture(String v){return face(v,5);}public Builder setSideTextures(String v){return face(v,2,3,4,5);}public Builder setTopBottomTexture(String v){return face(v,0,1);}
        public Builder setTextures(int x,int y){Builder n=next(nativeBuilder.clone());int t=texCoordToIndex(x,y);n.faceTokens=new int[]{t,t,t,t,t,t};return n;}
        public Builder setBlockModel(ModelSpec model){Builder n=next(nativeBuilder.clone());n.oldModel=model;return n;}
        public Builder setBlockColor(ColorSpec color){Builder n=next(nativeBuilder.clone());n.oldColor=color;return n;}

        public Builder setBlockModel(Function<Block<?>,?> v){Builder n=next(nativeBuilder.clone());n.blockModel=v;return n;}
        public Builder setItemModel(Function<Item,?> v){Builder n=next(nativeBuilder.clone());n.itemModel=v;return n;}
        public Builder setBlockDrop(Block<?> v){Builder n=next(nativeBuilder.clone());n.drop=v;return n;}
        public Block<?> build(Spec spec){
            if(!BlockLogic.class.isAssignableFrom(spec.type()))throw new IllegalArgumentException("Not a translated old Block "+spec.type());
            String oldName=spec.name();String registryName=oldName;
            for(Block<?> existing:Blocks.blocksList)if(existing!=null&&net.minecraft.core.util.collection.NamespaceID.getPermanent(owner,"block/"+oldName).equals(existing.namespaceId())){registryName=oldName+"_"+spec.id();break;}
            int actualId=com.legacybridge.LegacyIdMap.allocEarlyNativeContent(false,owner,registryName,spec.id());
            if(!registryName.equals(oldName))TRANSLATION_ALIASES.put("tile."+owner+"."+registryName,"tile."+owner+"."+oldName);
            Block<?> b=nativeBuilder.build(registryName,registryName,actualId,block->{
                Block<?> previous=CONSTRUCTING.get();CONSTRUCTING.set(block);
                try{BlockLogic logic=spec.material()==null?(BlockLogic)spec.type().getConstructor(String.class,int.class).newInstance(spec.name(),actualId):(BlockLogic)spec.type().getConstructor(String.class,int.class,Material.class).newInstance(spec.name(),actualId,spec.material());
                    if(logic instanceof TileLogic tile)block.withEntity(tile::getNewBlockEntity);return logic;}
                catch(ReflectiveOperationException e){throw new IllegalStateException("Early block constructor "+spec.type(),e);}
                finally{if(previous==null)CONSTRUCTING.remove();else CONSTRUCTING.set(previous);}
            });
            rememberOriginal(owner,spec.id(),b);
            if(spec.lit())b.withLitInteriorSurface(true);
                        if(faceTokens!=null)System.arraycopy(faceTokens,0,textures(b),0,6);
            if(drop!=null)DROPS.put(b,drop);
            if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT){
                if(blockModel!=null)Halplibe53Bridge.setBlockModel(b,()->blockModel.apply(b));
                else if(faceTokens!=null||oldModel!=null)Halplibe53Bridge.setBlockModel(b,()->com.legacybridge.client.LegacyEarlyBlockModels.legacy(b,owner,oldModel));
                else if(texture!=null)Halplibe53Bridge.setBlockModel(b,()->com.legacybridge.client.LegacyEarlyBlockModels.standard(b,texture));
                if(oldColor!=null)Halplibe53Bridge.setBlockColor(b,()->com.legacybridge.client.LegacyEarlyBlockModels.legacyColor(oldColor));
                if(itemModel!=null)com.legacybridge.client.LegacyEarlyBlockModels.queueItem(b,itemModel);
            }
            return b;
        }
    }
    public static boolean canStay(Block<?> b,World w,int x,int y,int z){return b.canStay(w,new TilePos(x,y,z));}
    public static void lightBlock(Block<?> b,int level){b.withLightBlock(level);}
}
