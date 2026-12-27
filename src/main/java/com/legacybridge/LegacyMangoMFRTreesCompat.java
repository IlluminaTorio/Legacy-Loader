package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.src.Block;
import net.minecraft.src.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import com.legacybridge.bridge.LegacyEngineBridge;




public final class LegacyMangoMFRTreesCompat {
    private LegacyMangoMFRTreesCompat(){}
    static final String SELF="com/legacybridge/LegacyMangoMFRTreesCompat";
    private static final String SCANNER="MangoMFRTrees", BASE="fizz/minefactoryreloaded/";
    private static final Map<String,String> HASHES=Map.of(SCANNER,"72078ca5de0fd10a0b93ee9a92c7eb5f5def72b360c0b3794e4e7d972e7d4213",BASE+"tileentities/TileEntityPlanter","de2559c1de6efbc487901668092c66b0194136e3d0d48816e68f9cc0667ecf65",BASE+"tileentities/TileEntityHarvester","a6711da10f2b2561e5ea6951115c58d3f07d3b2eeb3d759273e0f556e46ac186",BASE+"register/FactoryPlantableStandard","969807042b87d5210cdbf767c14282618038e84d0294fce98146fb653da4572c",BASE+"register/FactoryHarvestableStandard","37619ee65448d58a23ec917be6b0d51d7fd03e4dfcab825a484bd603f7b70f7c",BASE+"tileentities/TileEntityFactoryBase","cbd3900d23c3bd7828c790c91d53035ef04b13593701a10055b62efd902022ac");
    private static final Map<String,String> NAMES=Map.of("uu","net.minecraft.src.Block","vg","net.minecraft.src.BlockLegacyLog","bk","net.minecraft.src.BlockLeaves","m","blocksList","z","sapling","o","getBlockName","bn","blockID","bo","blockHardness");



    private static final Pattern TREE=Pattern.compile("(?i)log(?!ic)|rubwood|leaves|leaf|sapling");
    private record Entry(Block shim,String owner,int raw,int nativeId){}
    private static volatile Map<Integer,Entry> physical=Map.of();
    private static volatile Map<Block,Entry> byShim=Map.of();
    private static volatile Block[] privateBlocks;
    private static boolean authenticatedGroup(){
        try{
            var owner=BridgeRuntime.ownerOfClass(SCANNER);if(owner==null||owner.jar==null)return false;
            if(!"94b9307df00a1e1fd2cae8813d8febf7691bc1d995b4a0d5ebfcdd4484cbf773".equals(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())))))return false;
            for(String raw:HASHES.keySet()){var source=BridgeRuntime.ownerOfClass(raw.replace('/','.'));if(source==null||!owner.jar.equals(source.jar))return false;}
            return true;
        }catch(Exception|LinkageError failure){return false;}
    }
    public static Object[] scanView(Object[] original){


        if(!authenticatedGroup()){Logger.warn("[mango-mfr] tree source group differs; no automatic tree registration");return new Object[0];}
        var entries=new HashMap<Integer,Entry>();var identities=new IdentityHashMap<Block,Entry>();
        var seen=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());var result=new ArrayList<Object>();
        for(Object o:original)if(o!=null&&seen.add(o))result.add(o);
        var view=Block.blocksList.clone();
        for(var p:LegacyContentRegistry.blocks())if(p.shimBlock instanceof Block b&&p.btaId>0&&p.btaId<view.length&&!"minefactory".equals(p.modId)){
            String className=b.getClass().getSimpleName();String name=b.getBlockName();
            if(!(b instanceof net.minecraft.src.BlockLegacyLog||b instanceof net.minecraft.src.BlockLeaves||b instanceof net.minecraft.src.BlockSapling||TREE.matcher(name).find()||TREE.matcher(className).find()))continue;
            Entry e=new Entry(b,p.modId,p.legacyId,p.btaId);if(entries.putIfAbsent(p.btaId,e)!=null)continue;identities.put(b,e);view[p.btaId]=b;
            if(seen.add(b))result.add(b);
        }
        privateBlocks=view;physical=Map.copyOf(entries);byShim=Collections.unmodifiableMap(identities);
        return result.toArray();
    }
    public static int scanKey(java.lang.reflect.Field field,Object b)throws IllegalAccessException {Entry e=byShim.get(b);return e==null?field.getInt(b):e.nativeId;}
    public static Block[] machineBlocks(){Block[] array=privateBlocks;return array==null?Block.blocksList:array;}
    public static int machineBlockKey(World world,int x,int y,int z){
        if(world!=null){var actual=world.getBlockType(new TilePos(x,y,z));if(actual!=null){Entry e=physical.get(actual.id());if(e!=null&&e.shim.handle()==actual)return e.nativeId;}}
        return LegacyEngineBridge.getBlockId(world,x,y,z);
    }
    public static int machineItemKey(ItemStack stack){
        if(stack==null)return 0;var actual=stack.toCore();if(actual!=null&&actual.getItem()!=null){Entry e=physical.get(actual.getItem().id);if(e!=null&&e.shim.handle().asItem()==actual.getItem())return e.nativeId;}
        return stack.itemID;
    }
    public static boolean machinePlace(World world,int x,int y,int z,int id,int meta){Entry e=physical.get(id);if(e!=null&&world!=null){var block=e.shim.handle();if(block!=null&&block.id()==id)return world.setBlockTypeDataNotify(new TilePos(x,y,z),block,meta);}return LegacyEngineBridge.setBlockAndMetadataWithNotify(world,x,y,z,id,meta);}
    public static ItemStack machineDrop(int id,int size,int meta,Block block){
        Entry e=byShim.get(block);if(e==null)return new ItemStack(id,size,meta);
        if(id<=0||size<=0)return null;



        if(id==e.raw){var actual=block.handle();if(actual!=null&&actual.asItem()!=null)return ItemStack.of(new net.minecraft.core.item.ItemStack(actual.asItem(),size,meta));}
        var ownerBlock=LegacyContentRegistry.blockByLegacyId(e.owner,id);
        if(ownerBlock!=null&&ownerBlock.modId.equals(e.owner)&&ownerBlock.btaBlock instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null)return ItemStack.of(new net.minecraft.core.item.ItemStack(actual.asItem(),size,meta));
        var ownerItem=LegacyContentRegistry.itemByLegacyId(e.owner,id);
        if(ownerItem!=null&&ownerItem.modId.equals(e.owner)&&ownerItem.btaItem instanceof net.minecraft.core.item.Item actual)return ItemStack.of(new net.minecraft.core.item.ItemStack(actual,size,meta));
        if(VanillaBlocks.byLegacyId(id) instanceof net.minecraft.core.block.Block<?> actual&&actual.asItem()!=null)return ItemStack.of(new net.minecraft.core.item.ItemStack(actual.asItem(),size,meta));
        if(VanillaItems.byLegacyId(id) instanceof net.minecraft.core.item.Item actual)return ItemStack.of(new net.minecraft.core.item.ItemStack(actual,size,meta));
        Logger.warn("[mango-mfr] refusing ambiguous tree drop "+e.owner+" raw="+id);return null;
    }
    static byte[] remapOriginal(byte[] b){
        String name=new ClassReader(b).getClassName(),hash=HASHES.get(name);if(hash==null||!LegacyPortalOriginCompat.sourceClass(b,hash))return b;
        ClassNode node=new ClassNode();new ClassReader(b).accept(node,0);int changed=0, saplingType=0,views=0,keys=0;
        if(name.equals(SCANNER)){
            for(var m:node.methods)if(m.name.equals("registerAll")&&m.desc.equals("()V"))for(var i:m.instructions.toArray()) {
                if(i instanceof LdcInsnNode ldc && ldc.cst instanceof String old && NAMES.containsKey(old)){ldc.cst=NAMES.get(old);changed++;}
                if(i instanceof MethodInsnNode call && call.owner.equals("java/lang/Object") && call.name.equals("getClass") && call.desc.equals("()Ljava/lang/Class;") && call.getNext() instanceof VarInsnNode store && store.getOpcode()==Opcodes.ASTORE && store.var==7){m.instructions.insertBefore(call,new InsnNode(Opcodes.POP));m.instructions.set(call,new LdcInsnNode(Type.getObjectType("net/minecraft/src/BlockSapling")));saplingType++;}
                if(i instanceof TypeInsnNode cast&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals("[Ljava/lang/Object;")){m.instructions.insert(cast,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"scanView","([Ljava/lang/Object;)[Ljava/lang/Object;",false));views++;}
                if(i instanceof MethodInsnNode call&&call.owner.equals("java/lang/reflect/Field")&&call.name.equals("getInt")&&call.desc.equals("(Ljava/lang/Object;)I")){m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"scanKey","(Ljava/lang/reflect/Field;Ljava/lang/Object;)I",false));keys++;}
            }
            if(changed!=NAMES.size()||saplingType!=1||views!=1||keys!=1)return b;
        }else{
            for(var m:node.methods){if(name.endsWith("TileEntityFactoryBase")){
                if(m.name.equals("getBlockDrop")&&m.desc.equals("(Luu;Lfd;I)Liz;")){
                    TypeInsnNode allocation=null;AbstractInsnNode duplicate=null;
                    for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode n&&n.getOpcode()==Opcodes.NEW&&n.desc.equals("iz")){allocation=n;duplicate=n.getNext();}else if(i instanceof MethodInsnNode c&&c.owner.equals("iz")&&c.name.equals("<init>")&&c.desc.equals("(III)V")&&allocation!=null&&duplicate!=null&&duplicate.getOpcode()==Opcodes.DUP){m.instructions.remove(allocation);m.instructions.remove(duplicate);m.instructions.insertBefore(c,new VarInsnNode(Opcodes.ALOAD,1));m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"machineDrop","(IIILuu;)Liz;",false));changed++;}
                }
                continue;
            }
            for(var i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")&&f.desc.equals("[Luu;")){m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"machineBlocks","()[Luu;",false));changed++;}
                else if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("iz")&&f.name.equals("c")&&f.desc.equals("I")){m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"machineItemKey","(Liz;)I",false));changed++;}
                else if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("fd")&&c.name.equals("a")&&c.desc.equals("(III)I")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"machineBlockKey","(Lfd;III)I",false));changed++;}
                else if(name.endsWith("TileEntityPlanter")&&i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("fd")&&c.name.equals("b")&&c.desc.equals("(IIIII)Z")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"machinePlace","(Lfd;IIIII)Z",false));changed++;}
            }}
            if(changed==0)return b;
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[mango-mfr] authentic physical tree identity "+name+" rewritten="+changed);return writer.toByteArray();
    }
}
