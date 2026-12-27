package com.legacybridge.bridge;

import com.legacybridge.Logger;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.zip.*;
import javax.imageio.ImageIO;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class Legacy73HudSkin {
    public static final String METADATA="META-INF/legacybridge-health-skin.txt";
    private static final String STOCK_PATH="assets/minecraft/textures/gui/sprites/hud/heart/";
    private static final String OLD_RENDER="(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/hud/HudIngame;IIF)V";
    private static final String TARGET="net/minecraft/client/gui/hud/component/HudComponentHealthBar";
    private static final String ICON_PREFIX="minecraft:gui/hud/heart/";
    private static final Map<String,Spec> SPECS=new ConcurrentSkipListMap<>();
    private Legacy73HudSkin(){}
    private static final class Spec {
        final String namespace,owner,method;
        volatile Class<?> iface;
        volatile java.lang.reflect.Method getter;
        Spec(String namespace,String owner,String method){this.namespace=namespace;this.owner=owner;this.method=method;}
        boolean accepts(Object player){
            if(player==null)return false;
            try{
                if(iface==null){
                    Class<?> type=Class.forName(owner.replace('/','.'),false,player.getClass().getClassLoader());
                    java.lang.reflect.Method found=type.getMethod(method);
                    if(!type.isInterface()||found.getReturnType()!=int.class)return false;
                    getter=found;iface=type;
                }
                return iface.isInstance(player);
            }catch(ReflectiveOperationException|LinkageError|SecurityException ex){return false;}
        }
        boolean active(Object player){
            if(!accepts(player))return false;
            try{return ((Number)getter.invoke(player)).intValue()>0;}
            catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return false;}
        }
    }
    public static boolean hasProvider(Object player){
        for(Spec spec:SPECS.values())if(spec.accepts(player))return true;
        return false;
    }
    public static String activeNamespace(Object player){
        for(Spec spec:SPECS.values())if(spec.active(player))return spec.namespace;
        return null;
    }
    public static String replacement(String stock,String namespace){
        if(namespace==null||stock==null||!stock.startsWith(ICON_PREFIX))return stock;
        String suffix=stock.substring(ICON_PREFIX.length());
        if(suffix.startsWith("vehicle/"))return stock;
        return namespace+":gui/hud/heart/legacybridge_skin/"+suffix;
    }
    static void registerMetadata(String expected,byte[] raw){
        if(raw==null||raw.length>1024)return;
        String[] parts=new String(raw,StandardCharsets.UTF_8).split("\n");
        if(parts.length!=3||!expected.equals(parts[0])||!parts[0].matches("[a-z0-9_.-]+")
                ||!parts[1].matches("[A-Za-z0-9_$/]+")||!parts[2].matches("[A-Za-z0-9_$]+"))return;
        SPECS.put(expected,new Spec(parts[0],parts[1],parts[2]));
    }
    private static AbstractInsnNode prior(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    private static Object value(AnnotationNode a,String key){
        if(a.values!=null)for(int i=0;i<a.values.size();i+=2)if(key.equals(a.values.get(i)))return a.values.get(i+1);
        return null;
    }
    private static boolean oldHudInject(MethodNode m){
        List<AnnotationNode> as=new ArrayList<>();
        if(m.visibleAnnotations!=null)as.addAll(m.visibleAnnotations);
        if(m.invisibleAnnotations!=null)as.addAll(m.invisibleAnnotations);
        for(AnnotationNode a:as)if(a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")){
            Object method=value(a,"method");
            if(method instanceof List<?> list&&list.size()==1)method=list.get(0);
            if(("render"+OLD_RENDER).equals(method)&&Boolean.TRUE.equals(value(a,"cancellable")))return true;
        }
        return false;
    }
    private static boolean hasAssetPrefix(AbstractInsnNode first,AbstractInsnNode limit,String prefix){
        for(AbstractInsnNode n=first;n!=null&&n!=limit;n=n.getNext())
            if(n instanceof LdcInsnNode l&&l.cst instanceof String text&&text.startsWith(prefix))return true;
        return false;
    }
    private static Spec discover(String mod,File source)throws IOException{
        Spec found=null;
        try(ZipFile zip=new ZipFile(source)){
            Enumeration<? extends ZipEntry> entries=zip.entries();
            while(entries.hasMoreElements()){
                ZipEntry entry=entries.nextElement();
                if(!entry.getName().endsWith(".class"))continue;
                ClassNode cn=new ClassNode();
                try(InputStream in=zip.getInputStream(entry)){new ClassReader(in).accept(cn,0);}
                if(!MixinRemap73.mixinTargets(cn).equals(List.of(TARGET)))continue;
                for(MethodNode m:cn.methods)if(oldHudInject(m))for(AbstractInsnNode n:m.instructions){
                    if(!(n instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEINTERFACE||!"()I".equals(call.desc))continue;
                    if(!(prior(call) instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST||!cast.desc.equals(call.owner))continue;
                    if(!(prior(cast) instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETFIELD
                            ||!"net/minecraft/client/Minecraft".equals(field.owner)||!"thePlayer".equals(field.name))continue;
                    if(!(next(call) instanceof JumpInsnNode jump)||jump.getOpcode()!=Opcodes.IFLE
                            ||m.instructions.indexOf(jump.label)<=m.instructions.indexOf(jump))continue;
                    if(!hasAssetPrefix(jump.getNext(),jump.label,mod+":gui/hud/heart/")
                            ||!hasAssetPrefix(jump.label,null,ICON_PREFIX))continue;
                    ZipEntry owner=zip.getEntry(call.owner+".class");if(owner==null)continue;
                    ClassNode api=new ClassNode();try(InputStream in=zip.getInputStream(owner)){new ClassReader(in).accept(api,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
                    if((api.access&Opcodes.ACC_INTERFACE)==0||api.methods.stream().noneMatch(v->v.name.equals(call.name)&&v.desc.equals(call.desc)))continue;
                    if(found!=null)return null;
                    found=new Spec(mod,call.owner,call.name);
                }
            }
        }
        return found;
    }
    private static List<String> templates(){
        List<String> names=new ArrayList<>(List.of("container.png","container_blinking.png"));
        for(String style:List.of("survival/","hardcore/")){
            for(String base:List.of("full","full_blinking","preview/full"))names.add(style+base+".png");
            for(String base:List.of("half","half_blinking","preview/half","preview/half_right"))
                for(String suffix:List.of("","_flipped","_vertical","_vertical_flipped"))names.add(style+base+suffix+".png");
        }
        return names;
    }
    private static String base(String variant){
        for(String suffix:List.of("_vertical_flipped.png","_flipped.png","_vertical.png"))
            if(variant.endsWith(suffix))return variant.substring(0,variant.length()-suffix.length())+".png";
        return variant;
    }
    private static String oldName(String base){return base.replace("survival/","").replace("hardcore/","hardcore_").replace("preview/","preview_");}
    private static BufferedImage decode(byte[] bytes)throws IOException{
        if(bytes==null||bytes.length>65536)return null;
        BufferedImage im=ImageIO.read(new ByteArrayInputStream(bytes));
        return im!=null&&im.getWidth()==9&&im.getHeight()==9?im:null;
    }
    private static BufferedImage stock(String name)throws IOException{
        try(InputStream in=Legacy73HudSkin.class.getClassLoader().getResourceAsStream(STOCK_PATH+name)){
            return in==null?null:decode(in.readNBytes(65537));
        }
    }


    static Map<String,byte[]> prepare(String mod,File original,Map<String,byte[]> resources){
        String sourcePath="assets/"+mod+"/textures/gui/sprites/hud/heart/";
        if(!resources.containsKey(sourcePath+"full.png")||!resources.containsKey(sourcePath+"half.png"))return Map.of();
        try{
            Spec spec=discover(mod,original);if(spec==null)return Map.of();
            Map<String,byte[]> out=new LinkedHashMap<>();
            Map<String,Map<Integer,Integer>> palettes=new HashMap<>();
            for(String name:templates()){
                String base=base(name);
                Map<Integer,Integer> palette=palettes.get(base);
                if(palette==null){
                    BufferedImage before=stock(base),after=decode(resources.get(sourcePath+oldName(base)));
                    if(before==null||after==null)return Map.of();
                    palette=new HashMap<>();
                    for(int y=0;y<9;y++)for(int x=0;x<9;x++){
                        int old=before.getRGB(x,y),replacement=after.getRGB(x,y);
                        if((old>>>24)!=(replacement>>>24))return Map.of();
                        Integer prior=palette.putIfAbsent(old,replacement);
                        if(prior!=null&&prior!=replacement)return Map.of();
                    }
                    palettes.put(base,palette);
                }
                BufferedImage nativeShape=stock(name);if(nativeShape==null)return Map.of();
                BufferedImage rendered=new BufferedImage(9,9,BufferedImage.TYPE_INT_ARGB);
                for(int y=0;y<9;y++)for(int x=0;x<9;x++){
                    Integer pixel=palette.get(nativeShape.getRGB(x,y));if(pixel==null)return Map.of();
                    rendered.setRGB(x,y,pixel);
                }
                String path=sourcePath+"legacybridge_skin/"+name;
                if(resources.containsKey(path))return Map.of();
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                if(!ImageIO.write(rendered,"png",bytes))return Map.of();
                out.put(path,bytes.toByteArray());
            }
            byte[] metadata=(mod+"\n"+spec.owner+"\n"+spec.method).getBytes(StandardCharsets.UTF_8);
            out.put(METADATA,metadata);registerMetadata(mod,metadata);
            Logger.info("[bta73] "+mod+" proven original health skin "+spec.owner+"."+spec.method+" mapped "+templates().size()+" native layout textures");
            return out;
        }catch(IOException|RuntimeException|LinkageError ex){Logger.warn("[bta73] "+mod+" health skin not proven: "+ex);return Map.of();}
    }
}
