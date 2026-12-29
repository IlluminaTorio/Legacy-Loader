package com.legacybridge.bridge;
import java.util.*;

public final class LegacyEarlyBlockTextures {
    private static final Map<String,Map<String,Integer>> tokens=new HashMap<>();
    private static final Map<String,Map<Integer,String>> names=new HashMap<>();
    private LegacyEarlyBlockTextures(){}
    public static synchronized int register(String owner,String name){
        if(owner==null||!owner.matches("[a-z0-9_-]+")||name==null||!name.endsWith(".png")||name.contains("..")||!name.matches("[A-Za-z0-9_./-]+"))throw new IllegalArgumentException("Invalid historical terrain source");
        String location="assets/"+owner+"/textures/block/"+name;
        if(LegacyEarlyBlockTextures.class.getClassLoader().getResource(location)==null)throw new IllegalArgumentException("Missing original legacy block asset: "+location);
        var ownerTokens=tokens.computeIfAbsent(owner,k->new LinkedHashMap<>());var ownerNames=names.computeIfAbsent(owner,k->new HashMap<>());
        Integer id=ownerTokens.get(name);if(id==null){if(ownerTokens.size()>=8192)throw new IllegalStateException("Legacy terrain token budget");id=1024+ownerTokens.size();ownerTokens.put(name,id);ownerNames.put(id,owner+":block/"+name.substring(0,name.length()-4));}return id;
    }
    public static int[] getOrCreateBlockTexture(String owner,String name){int n=register(owner,name);return new int[]{n&31,n>>>5};}
    public static int getOrCreateBlockTextureIndex(String owner,String name){return register(owner,name);}
    public static synchronized String path(String owner,int token){var map=names.get(owner);return map==null?null:map.get(token);}
}
