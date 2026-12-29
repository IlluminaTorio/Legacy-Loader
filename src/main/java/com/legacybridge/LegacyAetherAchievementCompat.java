package com.legacybridge;

import java.lang.reflect.Modifier;
import net.minecraft.core.achievement.stat.Stat;
import net.minecraft.core.achievement.Achievement;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyAetherAchievementCompat {
    private static final String ORIGINAL="d5d92f315c6940c05872d77baf642308304b028cbec5ba35b650f5a3274575e5";
    private static final String ARCHIVE="ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9";
    private static volatile java.util.Set<Stat> originals;
    private LegacyAetherAchievementCompat(){}
    static byte[] remapOriginal(byte[] b){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return b;
        ClassReader reader=new ClassReader(b);if(!reader.getClassName().equals("mod_Aether")||!LegacyPortalOriginCompat.sourceClass(b,ORIGINAL))return b;
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("giveAchievement")&&m.desc.equals("(Lny;Lgs;)V")&&m.tryCatchBlocks.isEmpty()){


            m.instructions.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
            m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
            m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"gs","a","(Lvr;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));
            ClassWriter out=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(out);Logger.info("[aether] original achievement award uses native dedicated player stat callback");return out.toByteArray();
        }
        return b;
    }
    public static boolean isOriginal(Stat stat){
        if(!(stat instanceof Achievement)||!LegacyAetherDimension.active())return false;
        var known=originals;
        if(known==null){
            try{
                var owner=BridgeRuntime.ownerOfClass("mod_Aether");
                if(owner==null||!ARCHIVE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath())))return false;
                var cls=Class.forName("AetherAchievements",false,owner.classLoader);
                var set=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Stat,Boolean>());
                for(var field:cls.getFields())if(Modifier.isStatic(field.getModifiers())&&Stat.class.isAssignableFrom(field.getType())&&field.get(null) instanceof Stat s)set.add(s);
                if(set.isEmpty())return false;known=java.util.Collections.unmodifiableSet(set);originals=known;
            }catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError bad){return false;}
        }
        return known.contains(stat);
    }
}
