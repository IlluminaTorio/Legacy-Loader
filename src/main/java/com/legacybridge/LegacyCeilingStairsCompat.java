package com.legacybridge;

import java.util.IdentityHashMap;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.ItemStack;

                                                                            
                                                                        
                                                     
public final class LegacyCeilingStairsCompat {
    private static final String MOD="kaevator_upstairs";
    private static final String LEGACY="BlockUpStairs_Kaevator";
    private static final IdentityHashMap<Object,Block<?>> checked=new IdentityHashMap<>();
    private LegacyCeilingStairsCompat(){}
    private static boolean hash(ZipFile zip,String path,String expected)throws Exception{
        var e=zip.getEntry(path);if(e==null)return false;
        try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
    }
    private static synchronized Block<?> resolve(Object shim){
        if(shim==null||!LEGACY.equals(shim.getClass().getName()))return null;
        var cached=checked.get(shim);if(cached!=null)return cached;
        var p=LegacyContentRegistry.blockOf(shim);
        if(p==null||!p.registered||!MOD.equals(p.modId)||!(p.btaBlock instanceof Block<?> b)||b.asItem()==null)return null;
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!MOD.equals(c.id)||!c.entryClasses.contains("mod_Kaevator_UpStairs")||
                    c.classLoader!=shim.getClass().getClassLoader())continue;
            try(var zip=new ZipFile(c.jar)){
                String root=c.classRoot==null?"":c.classRoot;
                if(!hash(zip,root+"mod_Kaevator_UpStairs.class","4109e8494790ab1ab1fb547022e9d5784514d09d74cc26ed26db48febe161a01")
                        ||!hash(zip,root+LEGACY+".class","b486bf27b02c02e47ed956b4e4d57a10bdb90dd346fa22ce7d2a4a9bb6e19c92")
                        ||!hash(zip,root+"ItemUpStairs_Kaevator.class","8abd2981b9342006eaea211dd0153509ab3e0bcdb46e0a419ed43a4322266d8e"))continue;
                Class<?> mod=Class.forName("mod_Kaevator_UpStairs",false,c.classLoader);
                for(String name:new String[]{"Wood","Cobblestone","Glass","Sandstone","Dirt","Stone","Sand","Snow","Bricks","Gravel","Gold","Steel","Obsidian","Diamond"}){
                    if(mod.getField("BlockKaev"+name+"UpStairs").get(null)!=shim)continue;
                    Object item=mod.getField("ItemKaev"+name+"UpStairs").get(null);
                    if(LegacyContentRegistry.originalBlockItem(b)!=item)continue;
                    checked.put(shim,b);return b;
                }
            }catch(Exception|LinkageError ignored){}
        }
        return null;
    }
    private static volatile Object exactSaw;
    private static synchronized boolean originalSaw(Object shim){
        if(shim==null||!"ItemSaw_Kaevator".equals(shim.getClass().getName()))return false;
        if(exactSaw==shim)return true;
        var p=LegacyContentRegistry.itemOf(shim);
        if(p==null||!p.registered||!MOD.equals(p.modId)||p.shimItem!=shim)return false;
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!MOD.equals(c.id)||!c.entryClasses.contains("mod_Kaevator_UpStairs")||
                    c.classLoader!=shim.getClass().getClassLoader())continue;
            try(var zip=new ZipFile(c.jar)){
                String root=c.classRoot==null?"":c.classRoot;
                if(!hash(zip,root+"mod_Kaevator_UpStairs.class","4109e8494790ab1ab1fb547022e9d5784514d09d74cc26ed26db48febe161a01")
                        ||!hash(zip,root+"ItemSaw_Kaevator.class","0a95f4a475fd7d29e53922bd5a64f71a3c3b215fb9e0d45ad195031f43c7ea3e"))continue;
                Class<?> mod=Class.forName("mod_Kaevator_UpStairs",false,c.classLoader);
                if(mod.getField("ItemKaevSaw").get(null)!=shim)continue;
                exactSaw=shim;return true;
            }catch(Exception|LinkageError ignored){}
        }
        return false;
    }
                                                                            
                                                                         
    public static boolean unsupportedSawTarget(Object shim,net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos){
        if(!originalSaw(shim)||world==null||pos==null)return false;
        int id=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(world,pos.x(),pos.y(),pos.z());
        return id<0||id>=256;
    }
    public static boolean recipeWildcard(String mod,Object ingredient,ItemStack resolved){
        if(!MOD.equals(mod)||resolved==null)return false;
        var b=resolve(ingredient);return b!=null&&b.asItem()==resolved.getItem();
    }
    public static ItemStack[] rotatedPick(Object shim,int meta){
        if(meta<0||meta>15)return null;
        var b=resolve(shim);
        return b==null?null:new ItemStack[]{new ItemStack(b,1,meta&12)};
    }
}
