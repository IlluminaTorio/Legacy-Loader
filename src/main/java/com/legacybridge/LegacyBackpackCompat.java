package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.*;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.core.world.World;




public final class LegacyBackpackCompat {
    private LegacyBackpackCompat(){}
    public static File worldDirectory(World world){return LegacyProps303Compat.worldDirectory(world);}


    public static void closeOriginalGui(net.minecraft.core.entity.player.Player player,net.minecraft.src.GuiScreen screen){
        if(screen!=null)return;
        try{
            Class.forName("com.legacybridge.client.LegacyBackpackLocalCompat").getMethod("close",net.minecraft.core.entity.player.Player.class).invoke(null,player);
        }catch(ReflectiveOperationException|LinkageError ignored){}
    }


    public static boolean allowTick(Object source,Object game){
        try{return Boolean.TRUE.equals(Class.forName("com.legacybridge.client.LegacyBackpackLocalCompat").getMethod("beforeTick",Object.class,Object.class).invoke(null,source,game));}
        catch(ReflectiveOperationException|LinkageError failure){return false;}
    }
    public static boolean allowGui(Object source){
        try{return Boolean.TRUE.equals(Class.forName("com.legacybridge.client.LegacyBackpackLocalCompat").getMethod("beforeGui",Object.class).invoke(null,source));}
        catch(ReflectiveOperationException|LinkageError failure){return false;}
    }
    public static void beforeWorldClose(World world){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return;
        try{Class.forName("com.legacybridge.client.LegacyBackpackLocalCompat").getMethod("beforeClose",World.class).invoke(null,world);}
        catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[backpack-r4] close lifecycle unavailable: "+failure);}
    }
    private static final Map<World,String> SAVE_FAILURES=new WeakHashMap<>(),LOAD_FAILURES=new WeakHashMap<>();
    private static void warnOnce(Map<World,String> failures,World world,String label,Throwable failure){
        String message=failure.toString();if(!Objects.equals(failures.put(world,message),message))Logger.warn("[backpack-r4] "+label+": "+message);
    }
    private static Path file(World w)throws IOException{
        if(w==null||w.isClientSide)throw new IOException("not authoritative local world");
        File directory=worldDirectory(w);if(directory==null)throw new IOException("no original world directory");
        Path root=directory.toPath().toRealPath(),path=root.resolve("Backpack.dat");
        if(Files.isSymbolicLink(path))throw new IOException("symbolic link refused");
        return path;
    }
    private static IInventory inventory(Object owner,String name)throws Exception{
        if(owner==null||!"mod_Backpack".equals(owner.getClass().getName()))throw new IOException("not original backpack owner");
        Object inv=owner.getClass().getField(name).get(null);
        if(!(inv instanceof IInventory i)||i.getSizeInventory()!=("backpack".equals(name)?18:4))throw new IOException("unexpected original "+name+" inventory");
        return i;
    }
    private static CompoundTag read(Path path)throws IOException{
        if(!Files.exists(path))return new CompoundTag();
        try(var in=Files.newInputStream(path)){
            var root=NbtIo.readCompressed(in);if(root==null)throw new IOException("invalid original Backpack.dat");
            validate(root,"BackpackItems",18);validate(root,"QuiverItems",4);return root;
        }
    }


    private static void validate(CompoundTag root,String key,int limit)throws IOException{
        if(!root.containsKey(key))return;
        if(!(root.getTagOrDefault(key,null) instanceof ListTag list)||list.tagCount()>limit)throw new IOException("invalid "+key);
        Set<Integer> seen=new HashSet<>();
        for(int i=0;i<list.tagCount();i++){
            if(!(list.tagAt(i) instanceof CompoundTag row)||!(row.getTagOrDefault("Slot",null) instanceof ByteTag)
                    ||!(row.getTagOrDefault("id",null) instanceof ShortTag)||!(row.getTagOrDefault("Damage",null) instanceof ShortTag)
                    ||!(row.getTagOrDefault("Count",null) instanceof ByteTag||row.getTagOrDefault("Count",null) instanceof ShortTag))
                throw new IOException("invalid "+key+" row");
            int slot=row.getByte("Slot")&255;
            if(slot>=limit||!seen.add(slot))throw new IOException("ambiguous "+key+" slot");


            if(row.getTagOrDefault("Count",null) instanceof ByteTag)row.putShort("Count",(short)row.getByte("Count"));
            var stack=ItemStack.loadItemStackFromNBT(row);
            var core=stack==null?null:stack.toCore();
            if(core==null||core.getItem()==null||core.stackSize<=0||core.stackSize>Math.min(64,core.getMaxStackSize()))
                throw new IOException("invalid or unavailable "+key+" item");
        }
    }
    private static void classicCounts(CompoundTag root,String key){
        var rows=root.getList(key);
        for(int i=0;i<rows.tagCount();i++){var row=(CompoundTag)rows.tagAt(i);row.putByte("Count",(byte)row.getShort("Count"));}
    }
    private static ItemStack[] snapshot(IInventory inv){
        ItemStack[] rows=new ItemStack[inv.getSizeInventory()];
        for(int i=0;i<rows.length;i++)rows[i]=inv.getStackInSlot(i);
        return rows;
    }
    private static void restore(IInventory inv,ItemStack[] rows){
        for(int i=0;i<rows.length;i++)inv.setInventorySlotContents(i,rows[i]);
    }
    public static synchronized boolean saveStorage(Object owner,World world){
        try{
            Path path=file(world);var pack=inventory(owner,"backpack");var quiver=inventory(owner,"quiver");
            var root=read(path);
            pack.getClass().getMethod("save",CompoundTag.class).invoke(pack,root);
            quiver.getClass().getMethod("save",CompoundTag.class).invoke(quiver,root);
            validate(root,"BackpackItems",18);validate(root,"QuiverItems",4);


            classicCounts(root,"BackpackItems");classicCounts(root,"QuiverItems");
            Path tmp=Files.createTempFile(path.getParent(),"Backpack-",".tmp");
            try{try(var out=Files.newOutputStream(tmp)){NbtIo.writeCompressed(root,out);}
                Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            }finally{Files.deleteIfExists(tmp);}
            SAVE_FAILURES.remove(world);return true;
        }catch(Exception|LinkageError failure){warnOnce(SAVE_FAILURES,world,"original save retained",failure);return false;}
    }
    public static synchronized boolean loadStorage(Object owner,World world){
        try{
            var root=read(file(world));var pack=inventory(owner,"backpack");var quiver=inventory(owner,"quiver");
            var a=snapshot(pack);var b=snapshot(quiver);
            try{
                pack.getClass().getMethod("load",CompoundTag.class).invoke(pack,root);
                quiver.getClass().getMethod("load",CompoundTag.class).invoke(quiver,root);
            }catch(Exception failure){restore(pack,a);restore(quiver,b);throw failure;}
            LOAD_FAILURES.remove(world);return true;
        }catch(Exception|LinkageError failure){warnOnce(LOAD_FAILURES,world,"original load refused",failure);return false;}
    }
    public static void clearOnLoad(Object self){
        if(self instanceof net.minecraft.src.IInventory inv)
            for(int i=0;i<inv.getSizeInventory();i++)inv.setInventorySlotContents(i,null);
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b); String name=r.getClassName();
        String exact=switch(name){
            case "mod_Backpack" -> "8573c250c8d8686f7b66f4e204f7712389ca4f89d4f82751011f869b404e47fd";
            case "InventoryBackpack" -> "f8beee4f83cff361f23fac1101ad9d7af79bfb8617489d99c0d05a4d0938c1d1";
            case "InventoryQuiver" -> "6afca9bf66300f4f844ac86533249b99faa76cc290a1137493afec0c3cb233bc";
            default -> null;
        };
        if(exact==null)return b;
        try{
            if(!exact.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0,closeCount=0,tickCount=0,guiCount=0,storageCount=0;
            for(MethodNode m:n.methods){
                if(name.equals("mod_Backpack")&&m.name.equals("GetWorldSaveLocation")&&m.desc.equals("(Lfd;)Ljava/io/File;")&&(m.access&Opcodes.ACC_STATIC)!=0){
                    boolean cast=false,call=false;
                    for(AbstractInsnNode i:m.instructions){if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("fm"))cast=true;if(i instanceof MethodInsnNode c&&c.owner.equals("fm")&&c.name.equals("a")&&c.desc.equals("()Ljava/io/File;"))call=true;}
                    if(!cast||!call)throw new IllegalStateException("unexpected world-directory shape");
                    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","worldDirectory","(Lfd;)Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=1;m.maxLocals=1;count++;
                } else if(name.equals("mod_Backpack")&&m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                    var allowed=new LabelNode();InsnList pre=new InsnList();pre.add(new VarInsnNode(Opcodes.ALOAD,0));pre.add(new VarInsnNode(Opcodes.ALOAD,1));
                    pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","allowTick","(Ljava/lang/Object;Ljava/lang/Object;)Z",false));
                    pre.add(new JumpInsnNode(Opcodes.IFNE,allowed));pre.add(new InsnNode(Opcodes.ICONST_1));pre.add(new InsnNode(Opcodes.IRETURN));pre.add(allowed);pre.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(pre);tickCount++;
                } else if(name.equals("mod_Backpack")&&Set.of("saveNBT","loadNBT").contains(m.name)&&m.desc.equals("(Lfd;)V")){
                    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
                    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat",m.name.equals("saveNBT")?"saveStorage":"loadStorage","(Ljava/lang/Object;Lnet/minecraft/core/world/World;)Z",false));
                    m.instructions.add(new InsnNode(Opcodes.POP));m.instructions.add(new InsnNode(Opcodes.RETURN));m.maxStack=2;m.maxLocals=2;storageCount++;
                } else if(name.equals("mod_Backpack")&&m.name.equals("KeyboardEvent")&&m.desc.equals("(Lqb;)V")){
                    for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("ModLoader")&&call.name.equals("OpenGUI")&&call.desc.equals("(Lgs;Lda;)V")&&call.getPrevious()!=null&&call.getPrevious().getOpcode()==Opcodes.ACONST_NULL){
                        call.owner="com/legacybridge/LegacyBackpackCompat";call.name="closeOriginalGui";closeCount++;
                    }
                    var allowed=new LabelNode();InsnList pre=new InsnList();pre.add(new VarInsnNode(Opcodes.ALOAD,0));
                    pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","allowGui","(Ljava/lang/Object;)Z",false));
                    pre.add(new JumpInsnNode(Opcodes.IFNE,allowed));pre.add(new InsnNode(Opcodes.RETURN));pre.add(allowed);pre.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(pre);guiCount++;
                } else if(!name.equals("mod_Backpack")&&m.name.equals("load")&&m.desc.equals("(Lnu;)V")){
                    InsnList clear=new InsnList(); clear.add(new VarInsnNode(Opcodes.ALOAD,0));clear.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","clearOnLoad","(Ljava/lang/Object;)V",false));m.instructions.insert(clear);m.maxStack=Math.max(m.maxStack,1);count++;
                }
            }
            if(count!=1||(name.equals("mod_Backpack")&&(closeCount!=1||tickCount!=1||guiCount!=1||storageCount!=2)))throw new IllegalStateException("unexpected exact patch count "+count+", close "+closeCount+", tick "+tickCount+", gui "+guiCount+", storage "+storageCount);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[backpack-r4] original save compatibility "+name);return w.toByteArray();
        }catch(Exception e){Logger.warn("[backpack-r4] exact patch rejected: "+e);return b;}
    }
}
