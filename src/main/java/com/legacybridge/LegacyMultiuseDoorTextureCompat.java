package com.legacybridge;

import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.TreeSet;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.src.Block;
import net.minecraft.src.BlockDoor;
import net.minecraft.src.IBlockAccess;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;





public final class LegacyMultiuseDoorTextureCompat {
    private static final String ARCHIVE="c8c5346f2e107e2b5b11f62486286df002554d4f9ae1d00438c44b23899c4714";
    private static final String ENTRY="b74f0ff71932ee9338c9d2def90b0ed9f4b8a1eb529df8d5bdf261551073e3bc";
    private static final String DOOR="e010633ba8940a099c31d5597cd642cfc754f5f724e1f1a1adb239928055aeb4";
    private static final java.util.concurrent.ConcurrentMap<java.io.File,Boolean> verified=new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean exactOwner(LegacyModContainer owner){
        if(owner==null||!"multiusedoors".equals(owner.id)||owner.jar==null)return false;
        return verified.computeIfAbsent(owner.jar,f->{try{return ARCHIVE.equals(hash(Files.readAllBytes(f.toPath())));}catch(Exception e){return false;}});
    }
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    public static boolean matchesDoor(byte[] original){try{return "MUDoorB".equals(new ClassReader(original).getClassName())&&DOOR.equals(hash(original));}catch(Exception e){return false;}}



    public static byte[] remapOriginal(byte[] bytes,boolean verifiedDoor){
        try{
            ClassReader reader=new ClassReader(bytes);String name=reader.getClassName();boolean isEntry="mod_MultiuseDoors".equals(name)&&ENTRY.equals(hash(bytes));
            if(!isEntry&&!(verifiedDoor&&"MUDoorB".equals(name)))return bytes;
            ClassNode node=new ClassNode();reader.accept(node,0);int count=0;
            for(var method:node.methods){
                if(isEntry&&method.name.equals("doesImageExist")&&method.desc.equals("(Ljava/lang/String;)Z"))for(var insn:method.instructions.toArray()){
                    if(insn instanceof MethodInsnNode m&&m.getOpcode()==Opcodes.INVOKEVIRTUAL&&m.owner.equals("java/lang/Class")&&m.name.equals("getResourceAsStream")&&m.desc.equals("(Ljava/lang/String;)Ljava/io/InputStream;")){
                        method.instructions.set(m,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMultiuseDoorTextureCompat","openSourceTexture","(Ljava/lang/Class;Ljava/lang/String;)Ljava/io/InputStream;",false));count++;
                    }
                }
                if(verifiedDoor&&method.name.equals("a")&&method.desc.equals("(Lxp;IIII)I"))for(var insn:method.instructions.toArray()){
                    if(insn instanceof MethodInsnNode m&&m.getOpcode()==Opcodes.INVOKEVIRTUAL&&m.owner.equals("MUDoorB")&&m.name.equals("a")&&m.desc.equals("(II)I")){
                        method.instructions.set(m,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMultiuseDoorTextureCompat","baseTexture","(Lnet/minecraft/src/Block;II)I",false));count++;
                    }
                }
            }
            if(count!=1)throw new IllegalStateException("unexpected source texture pattern count "+count);
            ClassWriter writer=new ClassWriter(0);node.accept(writer);Logger.info("[MultiuseDoors] exact source texture contract "+name);return writer.toByteArray();
        }catch(Exception|LinkageError failure){Logger.warn("[MultiuseDoors] exact texture pattern unavailable: "+failure);return bytes;}
    }
    public static InputStream openSourceTexture(Class<?> anchor,String request){
        var owner=BridgeRuntime.owner(null);if(owner==null)owner=BridgeRuntime.ownerOfClass("mod_MultiuseDoors");
        if(!exactOwner(owner)||request==null||!request.startsWith("/doors/")||!request.endsWith(".png")||request.contains("..")||!(owner.classLoader instanceof LegacyClassLoader loader))return LegacyClassResources.getResourceAsStream(anchor,request);
        try{return LegacyResources.open(loader.resourceFrom(owner.loadedJar,LegacyResources.normalize(request)));}
        catch(java.io.IOException failure){return null;}
    }
    private static final ClassValue<Boolean> exactDoor=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> type){var owner=BridgeRuntime.ownerOfClass("mod_MultiuseDoors");return "MUDoorB".equals(type.getName())&&exactOwner(owner)&&owner.classLoader==type.getClassLoader();}
    };
    public static boolean ownsBlock(Object block){return block instanceof BlockDoor&&!((BlockDoor)block).vanillaStatic&&exactDoor.get(block.getClass());}




    public static int baseTexture(Block block,int side,int meta){
        if(!(block instanceof BlockDoor door)||!ownsBlock(door))return block.getBlockTextureFromSideAndMetadata(side,meta);
        int base=block.blockMaterial==net.minecraft.src.Material.iron?98:97;if(side==0||side==1)return base;
        int state=door.getState(meta);if((state==0||state==2)^(side<=3))return base;
        int flip=state/2+((side&1)^state)+(meta&4)/4;
        int index=base-(meta&8)*2;return (flip&1)!=0?-index:index;
    }
    private record PanelIcon(java.lang.invoke.MethodHandle getter){}
    private static final PanelIcon NO_PANEL=new PanelIcon(null);
    private static final ClassValue<PanelIcon> panelIcons=new ClassValue<>(){
        @Override protected PanelIcon computeValue(Class<?> type){var owner=BridgeRuntime.ownerOfClass("mod_MultiuseDoors");
            if(!"MUDoorIB".equals(type.getName())||!exactOwner(owner)||owner.classLoader!=type.getClassLoader())return NO_PANEL;
            try{return new PanelIcon(java.lang.invoke.MethodHandles.publicLookup().unreflect(type.getMethod("getIconFromDamage",int.class)).asType(java.lang.invoke.MethodType.methodType(int.class,Object.class,int.class)));}
            catch(ReflectiveOperationException|LinkageError failure){return NO_PANEL;}
        }
    };
    public static int panelIcon(Object item,int meta){if(item==null)return -1;var getter=panelIcons.get(item.getClass()).getter();if(getter==null)return -1;
        try{return (int)getter.invokeExact(item,meta);}catch(Throwable unavailable){return -1;}}
    public static Set<Integer> textureIndices(Block block){
        if(!ownsBlock(block))return Set.of();var indices=new TreeSet<Integer>();
        for(String field:new String[]{"doorTex","doorTopTex","halfDoorTex","gateTex","shutterTex","halfWindowTex","gateWindowTex","windowTex"})try{int n=block.getClass().getField(field).getInt(block);if(n>=0&&n<256)indices.add(n);}catch(ReflectiveOperationException ignored){}
        int base=block.blockMaterial==net.minecraft.src.Material.iron?98:97;indices.add(base);indices.add(base-16);
        return indices;
    }
    public static int type(BlockDoor door,WorldSource world,TilePosc pos){
        if(!ownsBlock(door))return -1;try{var access=world instanceof IBlockAccess a?a:new LegacyWorldSourceAccess(world);return (int)door.getClass().getMethod("getDoorType",IBlockAccess.class,int.class,int.class,int.class).invoke(door,access,pos.x(),pos.y(),pos.z());}catch(Exception|LinkageError failure){return -1;}
    }
}
