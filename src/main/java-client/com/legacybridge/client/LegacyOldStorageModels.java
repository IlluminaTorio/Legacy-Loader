package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.useless.dragonfly.data.block.mojang.CompiledBlockModelMojangData;
import org.useless.dragonfly.models.block.mojang.StaticBlockModelMojang;




public final class LegacyOldStorageModels {
    private static final Side[] FACES = {Side.TOP,Side.BOTTOM,Side.NORTH,Side.SOUTH,Side.EAST,Side.WEST};

    public static void apply() {
        if(!LegacyOldStorageCompat.active()) return;
        var dispatcher=BlockModelDispatcher.getInstance();
        if(dispatcher==null) return;
        String[] names={"steel","gold","diamond"};
        int[] ids={42,41,57};
        for(int i=0;i<ids.length;i++) if(VanillaBlocks.byLegacyId(ids[i]) instanceof Block<?> b) {
            try { applyCube(dispatcher,b,names[i]); }
            catch(ReflectiveOperationException|RuntimeException failure) {
                Logger.warn("[OldStorageBlocks] native source texture selection "+b.namespaceId()+": "+failure);
            }
        }
    }

    private static void applyCube(BlockModelDispatcher dispatcher,Block<?> b,String name)throws ReflectiveOperationException {
        var current=dispatcher.getDispatch(b);

        if(current==null||current.getClass()!=BlockModelGeneric.class
                ||!(((BlockModelGeneric<?>)current).getModelFromData(0) instanceof StaticBlockModelMojang model))return;
        var field=StaticBlockModelMojang.class.getDeclaredField("compiled");field.setAccessible(true);
        var data=(CompiledBlockModelMojangData)field.get(model);
        if(data==null||!b.namespaceId().equals(data.data.modelId())||data.elements.length!=1)return;
        var cube=data.elements[0];
        if(cube.minX!=0||cube.minY!=0||cube.minZ!=0||cube.maxX!=1||cube.maxY!=1||cube.maxZ!=1||cube.faces!=6)return;
        String base="legacybridge:block/oldstorage_"+name+"_";
        IconCoordinate top=texture(base+"top"),bottom=texture(base+"bottom"),side=texture(base+"side");



        if(top==null||bottom==null||side==null)return;
        var selected=new IconCoordinate[6];
        var seen=new java.util.HashSet<Side>();
        for(int j=0;j<cube.faces;j++){
            Side face=null;for(Side candidate:FACES)if(cube.directions[j]==candidate.direction()){face=candidate;break;}
            if(face==null||!seen.add(face))return;
            selected[j]=face==Side.TOP?top:face==Side.BOTTOM?bottom:side;
        }


        System.arraycopy(selected,0,cube.textures,0,selected.length);
        for(Side face:FACES){
            String key=face.direction().name().toLowerCase(java.util.Locale.ROOT);
            IconCoordinate icon=face==Side.TOP?top:face==Side.BOTTOM?bottom:side;
            data.textures.put("#"+key,icon);
            data.textures.put("#particle_"+key,icon);
        }
        data.textures.put("#overlay",side);
    }

    private static IconCoordinate texture(String key){
        IconCoordinate icon=TextureRegistry.getTexture(key);
        return icon!=null&&key.equals(icon.namespaceId.toString())?icon:null;
    }
}
