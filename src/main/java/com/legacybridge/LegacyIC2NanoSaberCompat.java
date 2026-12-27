package com.legacybridge;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyIC2NanoSaberCompat {
    private static final String ORIGINAL="7501b558ca1850867dc890327e4ba958fe187e099c9b896294821a8c4bca9b1c";
    private static final String MOD_ORIGINAL="729e12bdf0bffe8d14d89d33c3256b3256f8b9535a6368f2c96338119490d3a8";
    private static final String ARCHIVE="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final String OWNER="com/legacybridge/LegacyIC2NanoSaberCompat";
    private LegacyIC2NanoSaberCompat(){}
    public static void switchSaber(ItemStack stack,Item target){
        if(stack!=null&&target!=null&&target.getClass().getName().equals("ic2.ItemNanoSaber"))stack.lb$replaceItemIdentity(target);
    }
    public static boolean isSaberTransition(Item before,net.minecraft.core.item.ItemStack stack) {
        return before!=null&&stack!=null&&before!=stack.getItem()&&stack.getItem()!=null
                &&before.getClass().getName().equals("ic2.ItemNanoSaber")&&stack.getItem().getClass()==before.getClass();
    }

    public static Item armorItem(ItemStack stack){return stack==null?null:stack.getItem();}



    public static void playSwing(Entity source,String sound,float volume,float pitch){
        if(source!=null&&source.world!=null)com.legacybridge.bridge.LegacyEngineBridge.playSoundAtEntity(source.world,source,sound,volume,pitch);
    }
    public static boolean allowTimedLoss(Player player){return player!=null&&player.world!=null&&!player.world.isClientSide;}

    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){if(i==null)return null;do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean field(AbstractInsnNode i,int op,String owner,String name,String desc){
        return i instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);
    }
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);
        if("mod_IC2".equals(r.getClassName())&&LegacyPortalOriginCompat.sourceClass(bytes,MOD_ORIGINAL))
            return remapNames(r);
        if(!r.getClassName().equals("ic2/ItemNanoSaber")||!LegacyPortalOriginCompat.sourceClass(bytes,ORIGINAL))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int switches=0,armor=0,sounds=0,timed=0;
        for(MethodNode m:c.methods){
            boolean hit=m.name.equals("a")&&m.desc.equals("(Liz;Lls;Lls;)Z");
            boolean mining=m.name.equals("a")&&m.desc.equals("(Liz;Luu;)F");
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(field(i,Opcodes.PUTFIELD,"iz","c","I")){
                    AbstractInsnNode id=prior(i),item=prior(id);
                    if(!field(id,Opcodes.GETFIELD,"gm","bf","I")||!(item instanceof FieldInsnNode f)
                            ||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("mod_IC2")||!f.desc.equals("Lgm;")
                            ||!java.util.Set.of("itemNanoSaber","itemNanoSaberOff").contains(f.name))continue;
                    m.instructions.remove(id);
                    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"switchSaber","(Lnet/minecraft/src/ItemStack;Lnet/minecraft/src/Item;)V",false));switches++;
                }else if(hit&&i instanceof MethodInsnNode call&&call.owner.equals("iz")&&call.name.equals("a")&&call.desc.equals("()Lgm;")){
                    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"armorItem","(Lnet/minecraft/src/ItemStack;)Lnet/minecraft/src/Item;",false));armor++;
                }else if((hit||mining)&&field(i,Opcodes.GETSTATIC,"mod_IC2","player","Lgs;")){
                    AbstractInsnNode world=next(i),player=next(world),load=next(player),getSound=next(load),vol=next(getSound),pitch=next(vol),play=next(pitch);
                    if(!field(world,Opcodes.GETFIELD,"gs","aI","Lfd;")||!field(player,Opcodes.GETSTATIC,"mod_IC2","player","Lgs;")
                            ||!(getSound instanceof MethodInsnNode get&&get.owner.equals(c.name)&&get.name.equals("getRandomSwingSound")&&get.desc.equals("()Ljava/lang/String;"))
                            ||!(play instanceof MethodInsnNode call&&call.owner.equals("fd")&&call.name.equals("a")&&call.desc.equals("(Lsn;Ljava/lang/String;FF)V")))continue;
                    if(hit)m.instructions.set(i,new VarInsnNode(Opcodes.ALOAD,3));
                    m.instructions.remove(world);m.instructions.remove(player);
                    m.instructions.set(play,new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"playSwing","(Lnet/minecraft/core/entity/Entity;Ljava/lang/String;FF)V",false));sounds++;
                }
            }
            if(m.name.equals("timedLoss")&&m.desc.equals("(Lgs;)V")){

                LabelNode allowed=new LabelNode();InsnList pre=new InsnList();
                pre.add(new VarInsnNode(Opcodes.ALOAD,0));pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,OWNER,"allowTimedLoss","(Lnet/minecraft/core/entity/player/Player;)Z",false));
                pre.add(new JumpInsnNode(Opcodes.IFNE,allowed));pre.add(new InsnNode(Opcodes.RETURN));
                pre.add(allowed);pre.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(pre);timed++;
            }
        }
        if(switches!=3||armor!=1||sounds!=2||timed!=1)throw new IllegalStateException("Exact Nano Saber edit mismatch "+switches+"/"+armor+"/"+sounds+"/"+timed);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[IC2] exact Nano Saber identity, armor/swing and authoritative timed-loss adapters");
        return writer.toByteArray();
    }




    private static byte[] remapNames(ClassReader r){
        ClassNode c=new ClassNode();r.accept(c,0);int edits=0;
        for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call
                &&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("ModLoader")
                &&call.name.equals("AddName")&&call.desc.equals("(Ljava/lang/Object;Ljava/lang/String;)V")){
            var name=prior(i);var item=prior(name);
            if(!(name instanceof LdcInsnNode text)||!"Nano Saber".equals(text.cst)
                    ||!field(item,Opcodes.GETSTATIC,"mod_IC2","itemNanoSaber","Lgm;"))continue;
            InsnList add=new InsnList();add.add(new FieldInsnNode(Opcodes.GETSTATIC,"mod_IC2","itemNanoSaberOff","Lgm;"));
            add.add(new LdcInsnNode(text.cst));add.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","AddName","(Ljava/lang/Object;Ljava/lang/String;)V",false));
            m.instructions.insert(i,add);edits++;
        }
        if(edits!=1)throw new IllegalStateException("Exact Nano Saber name edit mismatch "+edits);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
    private static boolean scanned;
    private static java.lang.reflect.Method drain;
    private static java.lang.reflect.Field ticker;
    private static Item activeSaber;
    private static synchronized void resolve(){
        if(scanned)return;scanned=true;
        for(var c:LegacyModManager.loaded())if(c.active()&&c.entryClasses.contains("mod_IC2"))try{
            if(!ARCHIVE.equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
            Class<?> type=Class.forName("ic2.ItemNanoSaber",true,c.classLoader);
            Class<?> mod=Class.forName("mod_IC2",true,c.classLoader);
            java.lang.reflect.Method method=type.getMethod("timedLoss",Player.class);
            java.lang.reflect.Field tick=type.getField("ticker");
            Object item=mod.getField("itemNanoSaber").get(null);
            if(item instanceof Item old){drain=method;ticker=tick;activeSaber=old;return;}
        }catch(Exception|LinkageError failure){Logger.warn("[IC2] Nano Saber source tick unavailable: "+failure);}
    }




    public static void serverTick(Player player){
        if(!allowTimedLoss(player)||net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return;
        int phase=player.tickCount&63;if((phase&15)!=0)return;
        if(!scanned)resolve();if(drain==null||activeSaber==null)return;
        boolean any=false;for(var stack:player.inventory.mainInventory)if(stack!=null&&stack.getItem()==activeSaber){any=true;break;}
        if(!any)return;
        synchronized(LegacyIC2NanoSaberCompat.class){
            try{
                int prev=ticker.getInt(null);
                try{ticker.setInt(null,(phase+63)&63);drain.invoke(null,player);}
                finally{ticker.setInt(null,prev);}
            }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[IC2] exact Nano Saber dedicated timedLoss: "+failure);drain=null;}
        }
    }
}
