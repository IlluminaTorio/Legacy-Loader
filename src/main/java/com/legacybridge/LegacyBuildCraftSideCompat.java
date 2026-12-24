package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Map;

                                                                      
                                                                             
                                                                               
public final class LegacyBuildCraftSideCompat {
    private record Patch(String hash,Map<String,String> rendererNames,int count){}
    private static final Map<String,Patch> EXACT=Map.of(
       "mod_BuildCraftCore", new Patch("6b024d678ef4bdd112e6f9bd22a9139de34897e6690e1a8a2f59c9e98e2afa45",Map.of("bb","net.minecraft.src.RenderItem"),1),
       "mod_BuildCraftFactory", new Patch("e3d66d188d3d383b675945e4aa603c9706aba4aef752f639a65b258725f08f62",Map.of("buildcraft/factory/RenderMiningWell","buildcraft.factory.RenderMiningWell","buildcraft/factory/RenderTank","buildcraft.factory.RenderTank"),2),
       "mod_BuildCraftTransport", new Patch("fba64a6cb5c8c94dc21cb8a1faab39bb266a887c5d9ca04c5fe7ac5d668c9dce",Map.of("buildcraft/transport/RenderPipe","buildcraft.transport.RenderPipe"),1));
    private LegacyBuildCraftSideCompat(){}
    public static Object renderer(String name){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return null;
        try{
            ClassLoader loader=LegacyClassLoader.sharedOrNull();
            if(loader==null)loader=LegacyBuildCraftSideCompat.class.getClassLoader();
            return Class.forName(name,true,loader).getDeclaredConstructor().newInstance();
        }catch(ReflectiveOperationException e){throw new IllegalStateException("BuildCraft original client renderer "+name,e);}
    }
    public static boolean clientRuntime(){return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT;}
    private static byte[] remapTransportParticles(byte[] bytes,ClassReader reader) {
        try {
            if(!"3badc9de8814fea5c993911dbc698506b2a20c345a92c8e0e16a0ae8c26a23b0".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
            ClassNode node=new ClassNode();reader.accept(node,0);
            for(MethodNode m:node.methods)if("obsidianPipePickup".equals(m.name)&&"(Lfd;Lhl;Low;)V".equals(m.desc)) {
                LabelNode client=new LabelNode();InsnList guard=new InsnList();
                guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBuildCraftSideCompat","clientRuntime","()Z",false));
                guard.add(new JumpInsnNode(Opcodes.IFNE,client));guard.add(new InsnNode(Opcodes.RETURN));
                guard.add(client);guard.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
                m.instructions.insert(guard);
                ClassWriter writer=new ClassWriter(0);node.accept(writer);
                Logger.info("[buildcraft] exact Obsidian pickup particles stay client-only");
                return writer.toByteArray();
            }
        }catch(Exception e){Logger.warn("[buildcraft] Obsidian particle guard failed: "+e);}
        return bytes;
    }
                                                                            
                                                                              
                                                                               
    private static byte[] remapGoldenBase(byte[] bytes,ClassReader reader) {
        try {
            if(!"b5b93920b5a2a42d97b046b387809aa658134c138cad7700864549f4a335e57a".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
            ClassNode node=new ClassNode();reader.accept(node,0);
            for(MethodNode m:node.methods)if("<init>".equals(m.name)&&"(I)V".equals(m.desc)) {
                AbstractInsnNode ret=null;
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn.getOpcode()==Opcodes.RETURN){if(ret!=null)return bytes;ret=insn;}
                if(ret==null)return bytes;
                InsnList patch=new InsnList();
                patch.add(new VarInsnNode(Opcodes.ALOAD,0));patch.add(new VarInsnNode(Opcodes.ALOAD,0));
                patch.add(new FieldInsnNode(Opcodes.GETFIELD,reader.getClassName(),"inactiveTexture","I"));
                patch.add(new FieldInsnNode(Opcodes.PUTFIELD,reader.getClassName(),"bm","I"));
                m.instructions.insertBefore(ret,patch);
                ClassWriter writer=new ClassWriter(0);node.accept(writer);
                Logger.info("[buildcraft] exact Golden Pipe base uses original inactive texture");
                return writer.toByteArray();
            }
        }catch(Exception e){Logger.warn("[buildcraft] Golden Pipe base adaptation failed: "+e);}
        return bytes;
    }
                                                                        
                                                                               
                                                                                
    private static byte[] remapEngineArt(byte[] bytes,ClassReader reader){
        try{
            if(!"25824376db4cbfc8174444cf4f43015855dd7af7a9797ff9b960be62ea460019".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
            ClassNode node=new ClassNode();reader.accept(node,0);
            String owner="com/legacybridge/client/LegacyBuildCraftEngineArt";
            for(MethodNode m:node.methods)if("render".equals(m.name)&&"(Lbuildcraft/energy/Engine$EnergyStage;FLbuildcraft/api/Orientations;Ljava/lang/String;DDD)V".equals(m.desc)){
                int gl=0,tex=0,part=0;
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call){
                    if("org/lwjgl/opengl/GL11".equals(call.owner)&&java.util.Set.of("glPushMatrix","glPopMatrix","glDisable","glEnable","glTranslatef").contains(call.name)){call.owner=owner;gl++;}
                    else if("forge/MinecraftForgeClient".equals(call.owner)&&"bindTexture".equals(call.name)&&"(Ljava/lang/String;)V".equals(call.desc)){call.owner=owner;tex++;}
                    else if("ps".equals(call.owner)&&"a".equals(call.name)&&"(F)V".equals(call.desc)){
                        m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,owner,"renderPart","(Lps;F)V",false));part++;
                    }
                }
                if(gl!=9||tex!=3||part!=4)return bytes;
                ClassWriter writer=new ClassWriter(0);node.accept(writer);Logger.info("[buildcraft] exact Engine model uses source geometry/texture capture");return writer.toByteArray();
            }
        }catch(Exception e){Logger.warn("[buildcraft] Engine source render adaptation failed: "+e);}
        return bytes;
    }
    static byte[] remapOriginal(byte[] bytes){
        var r=new ClassReader(bytes);if("buildcraft/energy/RenderEngine".equals(r.getClassName()))return remapEngineArt(bytes,r);if("buildcraft/transport/TransportProxy".equals(r.getClassName()))return remapTransportParticles(bytes,r);if("buildcraft/transport/BlockGoldenPipe".equals(r.getClassName()))return remapGoldenBase(bytes,r);var patch=EXACT.get(r.getClassName());if(patch==null)return bytes;
        try{
            if(!patch.hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;
            var c=new ClassNode();r.accept(c,0);int replaced=0;
            for(var method:c.methods){
                if(!method.name.equals("<init>")&&!method.name.equals("ModsLoaded"))continue;
                for(var i:method.instructions.toArray())if(i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.NEW&&patch.rendererNames.containsKey(type.desc)){
                    AbstractInsnNode dup=next(i), call=next(dup);
                    if(dup==null||dup.getOpcode()!=Opcodes.DUP||!(call instanceof MethodInsnNode ctor)||ctor.getOpcode()!=Opcodes.INVOKESPECIAL||
                            !ctor.owner.equals(type.desc)||!ctor.name.equals("<init>")||!ctor.desc.equals("()V"))return bytes;
                    var sequence=new InsnList();sequence.add(new LdcInsnNode(patch.rendererNames.get(type.desc)));
                    sequence.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBuildCraftSideCompat","renderer","(Ljava/lang/String;)Ljava/lang/Object;",false));
                    sequence.add(new TypeInsnNode(Opcodes.CHECKCAST,type.desc));
                    method.instructions.insertBefore(i,sequence);method.instructions.remove(i);method.instructions.remove(dup);method.instructions.remove(call);replaced++;
                }
            }
            if(replaced!=patch.count)return bytes;
            var writer=new ClassWriter(0);c.accept(writer);
            Logger.info("[buildcraft] client-only renderer allocations isolated in "+r.getClassName()+" count="+replaced);
            return writer.toByteArray();
        }catch(Exception e){Logger.warn("[buildcraft] renderer side adaptation failed: "+e);return bytes;}
    }
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
}
