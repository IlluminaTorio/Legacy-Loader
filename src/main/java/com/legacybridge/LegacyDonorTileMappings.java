package com.legacybridge;

import java.util.List;
import java.util.zip.ZipFile;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;







final class LegacyDonorTileMappings {
    private LegacyDonorTileMappings() {}
    static void register(List<LegacyModContainer> owners) {
        for(var owner:owners) {
            if(owner==null||!owner.active()||owner.jar==null||owner.classLoader==null) continue;
            try(var zip=new ZipFile(owner.jar)) {
                String root=owner.classRoot==null?"":owner.classRoot;
                var entry=zip.getEntry(root+"ow.class");
                if(entry==null)continue;
                ClassReader reader=new ClassReader(LegacyArchiveLayout.readClass(zip,entry));
                if(!"ow".equals(reader.getClassName()))continue;
                ClassNode cls=new ClassNode();reader.accept(cls,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                for(var m:cls.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))
                    for(var ins:m.instructions.toArray()) {
                        if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC
                           ||!call.owner.equals("ow")||!call.name.equals("a")
                           ||!call.desc.equals("(Ljava/lang/Class;Ljava/lang/String;)V"))continue;


                        if(!(call.getPrevious() instanceof LdcInsnNode idc)||!(idc.cst instanceof String id)
                           ||!(idc.getPrevious() instanceof LdcInsnNode typec)||!(typec.cst instanceof Type t)
                           ||t.getSort()!=Type.OBJECT||id.isEmpty()||id.length()>128)continue;
                        String internal=t.getInternalName(),binary=t.getClassName();


                        if(zip.getEntry(root+internal+".class")==null||BridgeRuntime.ownerOfClass(binary)!=owner)continue;
                        Class<?> actual=Class.forName(binary,false,owner.classLoader);
                        if(!net.minecraft.src.TileEntity.class.isAssignableFrom(actual)
                            ||actual==net.minecraft.src.TileEntity.class)continue;
                        boolean mapped=false;
                        try{mapped=TileEntityDispatcher.getIDFromClass((Class)actual)!=null;}
                        catch(RuntimeException missing){ }
                        if(mapped)continue;
                        BridgeRuntime.pushOwner(owner);
                        try{BridgeRuntime.shimRegisterTileEntity(owner.classLoader,actual,id);}
                        finally{BridgeRuntime.popOwner();}
                        Logger.info("[TE] preserved literal original donor mapping "+binary+" = "+id);
                    }
            }catch(Throwable failure){Logger.warn("[TE] literal donor mapping scan "+owner.id+": "+failure);}
        }
    }
}
