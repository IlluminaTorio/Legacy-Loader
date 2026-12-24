package com.legacybridge;

import java.awt.image.BufferedImage;
import java.util.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

                                                                            
                                                                            
public final class LegacyPrivateBlockAtlas {
    private static final Map<Object,Optional<BufferedImage>> atlases=new IdentityHashMap<>();
    private LegacyPrivateBlockAtlas(){}
    public static BufferedImage sheet(String modId,Object shim){
        if(!(shim instanceof net.minecraft.src.Block block))return null;
        Object mod;
        try{mod=LegacyShapeRegistry.customModelMod(block.getRenderType());}catch(RuntimeException|LinkageError e){return null;}
        if(mod==null)return null;
        var owner=BridgeRuntime.ownerOfClass(mod.getClass().getName());
        if(owner==null||!owner.id.equals(modId)||owner.jar==null)return null;
        synchronized(atlases){return atlases.computeIfAbsent(mod,m->Optional.ofNullable(find(owner,m))).orElse(null);}
    }
    private static AbstractInsnNode next(AbstractInsnNode node){do{node=node.getNext();}while(node!=null&&node.getOpcode()<0);return node;}
    private static BufferedImage find(LegacyModContainer owner,Object mod){
        try(var zip=LegacyArchiveLayout.open(owner.jar)){
            String root=owner.classRoot==null?"":owner.classRoot;
            if(!root.isEmpty()&&!root.endsWith("/"))root+="/";
            String path=root+mod.getClass().getName().replace('.','/')+".class";
            var entry=zip.getEntry(path);if(entry==null||entry.getSize()>2_000_000)return null;
            byte[] data=LegacyExternalPatches.classBytes(owner.jar,zip,entry);
            ClassNode cn=new ClassNode();new ClassReader(data).accept(cn,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            Set<String> world=new HashSet<>(),inventory=new HashSet<>();
            for(MethodNode m:cn.methods){
                Set<String> names="RenderWorldBlock".equals(m.name)||"renderWorldBlock".equals(m.name)?world:"RenderInvBlock".equals(m.name)||"renderInvBlock".equals(m.name)?inventory:null;
                if(names==null)continue;
                for(AbstractInsnNode insn:m.instructions){
                    if(!(insn instanceof LdcInsnNode ldc)||!(ldc.cst instanceof String texture)||!texture.startsWith("/")||!texture.toLowerCase(Locale.ROOT).endsWith(".png")||texture.equals("/terrain.png")||texture.equals("/gui/items.png"))continue;
                                                                                              
                    if(next(insn) instanceof MethodInsnNode get && "(Ljava/lang/String;)I".equals(get.desc)
                           &&next(get) instanceof MethodInsnNode bind&&"(I)V".equals(bind.desc)&&get.owner.equals(bind.owner))names.add(texture);
                }
            }
            if(world.size()!=1||!world.equals(inventory))return null;
            String texture=world.iterator().next();
            BufferedImage img=BridgeRuntime.textures().loadImageForModStrict(owner.id,texture);
            if(img==null||img.getWidth()!=256||img.getHeight()!=256)return null;
            Logger.info("[content] resolved original custom block atlas "+owner.id+" "+texture);
            return img;
        }catch(Exception|LinkageError e){return null;}
    }
}
