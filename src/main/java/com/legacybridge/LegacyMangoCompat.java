package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;


public final class LegacyMangoCompat {
    public static void registerTwilightRenderer(Class<?> tile,Object renderer){
        BridgeRuntime.shimAddTileRenderer(tile.getClassLoader(),tile,renderer);
    }

    static boolean blorpSource(byte[] input){
        try{
            String cls=new ClassReader(input).getClassName();
            String sha=switch(cls){
                case "CREEPSEntityBabyMummy" -> "72304c5d6603e56bb54dd4df904a81ea25eb14d7a9b6c4f3a8f58f835036c500";
                case "CREEPSEntityBlorp" -> "918e0b760563a103cbf57e27891425aa63469cb3661e6be765d20ccb4b581ed8";
                case "CREEPSEntityBullet" -> "e6f4deab6341ff72c5a4329cc33766aaa5bdd70401218611a90323094ed4e39b";
                case "CREEPSEntityCamel" -> "b570478cdc17c7992db232314deb1e50fce623e8f6954917385075c0e45ebe3c";
                case "CREEPSEntityCastleGuard" -> "c694f5d856ab8a9ac33a580a215d49ed1fdd29bd223b8a3510c3cf7ffb68201b";
                case "CREEPSEntityDesertLizardFireball" -> "f7e3d2ae4769a40d4888a49f68e520b50fa90d3c32a69ec20382708dc8d9537e";
                case "CREEPSEntityDigBug" -> "53c43066cd4d534316eb6c98b971f7cb57996b268a609f38fa637a54ae344a21";
                case "CREEPSEntityEvilLight" -> "9755443fc3541eda12b0037dd38c0e6abeb96390a2396dee7196ec1eba834b06";
                case "CREEPSEntityEvilScientist" -> "68b06b4a021843062b2f535a6385fc311646ffc3cf93b45af15c693c7e8bdb98";
                case "CREEPSEntityFloobMotherShip" -> "b8efcd595ce55655e5895897ebe3b018112099c331725b7d7f89ebdf57ae79b0";
                case "CREEPSEntityFloobShip" -> "ba7cd4a0d2b5c7097289d9392a9f26aad1584c958685783b3a9ea10f40d851f6";
                case "CREEPSEntityGooGoat" -> "df47166ce7ee217f3dd322f02dfc04a820230d65b5ca745de8b4a4e30dfa190b";
                case "CREEPSEntityGuineaPig" -> "8ab75845f0b30b439f1522b8c72653f90784790f2cacb7083ff1367714fa0073";
                case "CREEPSEntityHotdog" -> "083d8bdd023db59b9b61778af1109d5dd3d6d9a4c5e5ccb4999faeff49d9a425";
                case "CREEPSEntityHunchback" -> "7843c901d959c1b49787b8e4800f2d686eaac620b14afba86eca1c3e04aa9553";
                case "CREEPSEntityHunchbackSkeleton" -> "13784caf3e4499614d61853b6c19dddc3d46ef3337f029521179222574437d03";
                case "CREEPSEntityLolliman" -> "5978c86460e79223607ff44ed28c3844484d4b22f947b77d0fbaaaccf75c2ab7";
                case "CREEPSEntityPreacher" -> "a7053762e17a6643267273392578bc527fa5ecfdfb21f17c940c692037764d93";
                case "CREEPSEntityRay" -> "098429ea9764648bcf664e3cc943dea9f95de821bafc38761bbc8f22398d5343";
                case "CREEPSEntityRobotTed" -> "542e65848899f2b2f644e3a8b64828db6619e4f4c52350e6747990cd7cae305a";
                case "CREEPSEntityRocket" -> "cd87a6da5d1941492e3eff3fac31e4984664554470ddd2c70a36686b66e8d339";
                case "CREEPSEntitySnowDevil" -> "f9688e16c8a826fae55a5ab2c9c9b4063332651c0c816d9167329376b35c135a";
                case "CREEPSEntityTombstone" -> "ed9c0de40ebda656c7ff031a5a7e4507204b4a6170fcf8cf56c18c24020e631c";
                case "CREEPSEntitySchlump" -> "6beefac33b476588c52ad838e66729c7195f5f7fc67df0479804e22d3eaaffe8";
                case "CREEPSEntityHippo" -> "d9183fa693a9ef066d601fdc642702f8ae5aeccdc2f6eea3c3df4704b8a925a9";
                case "CREEPSEntityZebra" -> "b6bae53c8d7895c7ab1890ae6b7fc573844ac03458b916380d0230ab0f455e46";
                default -> null;
            };
            return sha!=null&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input)).equals(sha);
        }catch(Exception e){return false;}
    }
    public static boolean blorpTargetDead(net.minecraft.core.entity.Mob mob){
        try{return BlorpAccess.DEAD.getBoolean(mob);}catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private static class BlorpAccess{
        static final java.lang.reflect.Field DEAD;
        static{
            try{DEAD=net.minecraft.core.entity.Mob.class.getDeclaredField("dead");DEAD.setAccessible(true);}
            catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
        }
    }
    static byte[] blorpFrames(byte[] input){
        var r=new ClassReader(input);



        var writer=new ClassWriter(ClassWriter.COMPUTE_FRAMES|ClassWriter.COMPUTE_MAXS){
            @Override protected String getCommonSuperClass(String a,String b){return a.equals(b)?a:"java/lang/Object";}
        };
        ClassNode node=new ClassNode();r.accept(node,ClassReader.SKIP_FRAMES);
        for(MethodNode m:node.methods){
            for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("net/minecraft/core/entity/Mob")&&f.name.equals("dead")&&f.desc.equals("Z"))
                m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMangoCompat","blorpTargetDead","(Lnet/minecraft/core/entity/Mob;)Z",false));
        }
        node.accept(writer);return writer.toByteArray();
    }
    public static net.minecraft.src.Block aetherFlower(int id){
        var owner=BridgeRuntime.owner(null);
        var p=owner==null?null:LegacyContentRegistry.blockByLegacyId(owner.id,id);
        if(p!=null&&p.shimBlock instanceof net.minecraft.src.Block b&&b.getClass().getName().equals("BlockAetherFlower"))return b;
        throw new IllegalStateException("Aether flower source identity not found for "+id);
    }
    static boolean mangoMoonArrays(byte[] input){
        try{
            String cls=new ClassReader(input).getClassName(),sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
            return cls.equals("ChunkProviderMoon")&&sha.equals("9b0fdbb14a78b82105320e96a1ef2cc39b34e44a46b2275f894e5dff5ddf79e9")||cls.equals("MoonCaveGenerator")&&sha.equals("78987bd5657010134854985090ab53014ae420b018803f6046a1c12ccc7e98a2");
        }catch(Exception e){return false;}
    }
    static byte[] moonArrays(byte[] input){
        ClassNode c=new ClassNode();new ClassReader(input).accept(c,0);
        for(MethodNode m:c.methods)for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("net/minecraft/core/world/chunk/Chunk")&&f.desc.equals("[B")&&(f.name.equals("blocks")||f.name.equals("upperBlocks")))
            m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMoonDimension",f.name.equals("blocks")?"mangoLow":"mangoHigh","(Lnet/minecraft/core/world/chunk/Chunk;)[B",false));
        ClassWriter w=new ClassWriter(0);c.accept(w);return w.toByteArray();
    }
    static byte[] remapOriginal(byte[] input) {
        ClassReader r=new ClassReader(input);
        String n=r.getClassName();
        if(!n.equals("mod_TwilightForest")&&!n.equals("mod_MineColony")&&!n.equals("AetherGenFlowers"))return input;
        String hash;
        try{hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));}
        catch(java.security.NoSuchAlgorithmException e){return input;}
        boolean twilight=n.equals("mod_TwilightForest")&&hash.equals("c9734a8aa00f829b149af87bc90e1f6c21752ab4a699f47527fa92914ef8bf99");
        boolean colony=n.equals("mod_MineColony")&&hash.equals("4cd125731e9516d754fb25e5fb89b03c1bb78e721a3b0a951a77835ac52a12a2");
        boolean flower=n.equals("AetherGenFlowers")&&hash.equals("66217ee12a6d8c9277a4d699dae505789d5ac1d549c615bb1dde08c92bc29261");
        if(!twilight&&!colony&&!flower)return input;
        ClassNode c=new ClassNode();r.accept(c,0);
        for(MethodNode m:c.methods){
            if(flower&&m.name.equals("a")&&m.desc.equals("(Lfd;Ljava/util/Random;III)Z")){
                for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode table&&table.getOpcode()==Opcodes.GETSTATIC&&table.owner.equals("uu")&&table.name.equals("m")&&table.desc.equals("[Luu;")){
                    var next=i.getNext();while(next!=null&&next.getOpcode()!=Opcodes.AALOAD)next=next.getNext();
                    if(next!=null){m.instructions.remove(i);m.instructions.set(next,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMangoCompat","aetherFlower","(I)Lnet/minecraft/src/Block;",false));}
                }
            }
            if(twilight&&m.name.equals("addTileEntityMapping")&&m.desc.equals("(Ljava/lang/Class;Ljava/lang/String;)V")){


                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,2));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","RegisterTileEntity","(Ljava/lang/Class;Ljava/lang/String;)V",false));
                m.instructions.add(new InsnNode(Opcodes.RETURN));
                m.maxStack=2;m.maxLocals=3;
            }
            if(twilight&&m.name.equals("addTileEntityRendererMapping")&&m.desc.equals("(Ljava/lang/Class;Lje;)V")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,2));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMangoCompat","registerTwilightRenderer","(Ljava/lang/Class;Ljava/lang/Object;)V",false));
                m.instructions.add(new InsnNode(Opcodes.RETURN));
                m.maxStack=2;m.maxLocals=3;
            }
            if(twilight&&(m.name.equals("usePortal")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;I)V")|| (m.name.equals("sendToTwilightForest")||m.name.equals("sendToSurface"))&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)V"))){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
                if(m.name.equals("usePortal"))m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
                else m.instructions.add(new IntInsnNode(Opcodes.BIPUSH,m.name.equals("sendToTwilightForest")?7:0));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyMangoTwilightTravel","use","(Lnet/minecraft/client/Minecraft;I)V",false));
                m.instructions.add(new InsnNode(Opcodes.RETURN));
                m.maxStack=2;m.maxLocals=m.name.equals("usePortal")?3:2;
            }
            if(colony&&m.name.equals("AddSounds")&&m.desc.equals("()V")){
                for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("net/minecraft/client/Minecraft")&&call.name.equals("a")&&call.desc.equals("(Ljava/lang/String;Ljava/io/File;)V")){
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySoundAssets","registerMineColonySound","(Lnet/minecraft/client/Minecraft;Ljava/lang/String;Ljava/io/File;)V",false));
                }
            }
        }
        ClassWriter w=new ClassWriter(r,0);c.accept(w);return w.toByteArray();
    }
}
