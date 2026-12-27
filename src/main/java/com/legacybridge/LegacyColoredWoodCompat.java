package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;





public final class LegacyColoredWoodCompat {
    private static final Set<String> SOURCES=Set.of("3fed250009f12a1c1a6305016cc0a813d9aba2df91c90b29ff44834ee3101cbc","b58823f4e3a922c39e0abc092ae268ab478ca89def1e64ddbb87f19a17d885a7","fdccdf340f7c50b2cd1b0340a6be5b59eb75467ae6c431edacfc9097434625e4");
    private LegacyColoredWoodCompat(){}
    private static final String STAIRS_ARCHIVE="258a5b5c00717f8d4ba1956d8b604204b061694a8fd57a510184718d86a3f4ff";
    private static LegacyModContainer checkedStairs;
    private static boolean verifiedStairs;
    private static synchronized boolean originalStairs(net.minecraft.src.Block shim){
        if(shim==null||!shim.getClass().getName().equals("BlockColoredStairs"))return false;
        var owner=BridgeRuntime.ownerOfClass("mod_ColoredWood");
        if(owner==null||!owner.active()||!"coloredwood".equals(owner.id)||owner.jar==null)return false;
        if(owner!=checkedStairs){checkedStairs=owner;verifiedStairs=false;try{
            verifiedStairs=owner.jar.length()==45977L&&STAIRS_ARCHIVE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()));
        }catch(Exception ignored){}}
        var row=LegacyContentRegistry.blockOf(shim);
        return verifiedStairs&&row!=null&&row.registered&&row.btaBlock==shim.handle()&&owner.id.equals(row.modId);
    }
    private static net.minecraft.core.block.Block<?> originalPlanks(net.minecraft.src.Block shim){
        if(!originalStairs(shim))return null;
        try{var owner=BridgeRuntime.ownerOfClass("mod_ColoredWood");var mod=Class.forName("mod_ColoredWood",false,owner.classLoader);
            var wood=(net.minecraft.src.Block)mod.getField("blockColoredWood").get(null);var row=LegacyContentRegistry.blockOf(wood);
            return row!=null&&row.registered&&owner.id.equals(row.modId)&&row.btaBlock==wood.handle()?wood.handle():null;
        }catch(ReflectiveOperationException|LinkageError failure){return null;}
    }


    public static String stairWoodTexture(net.minecraft.core.block.Block<?> block){
        if(block==null)return null;var wood=originalPlanks(net.minecraft.src.Block.shimOf(block));return wood==null?null:wood.namespaceId().toString();
    }



    public static net.minecraft.core.item.ItemStack[] stairDrops(net.minecraft.src.Block shim,net.minecraft.core.world.World world,
            net.minecraft.core.enums.EnumDropCause cause,net.minecraft.core.world.pos.TilePosc pos,net.minecraft.core.block.entity.TileEntity tile){
        if(shim==null||!shim.getClass().getName().equals("BlockColoredStairs"))return null;
        var wood=originalPlanks(shim);if(wood==null||world==null||pos==null)return null;
        if(tile==null)tile=world.getTileEntity(pos);
        if(tile==null||tile.worldObj!=world||tile.tilePos==null||tile.tilePos.x()!=pos.x()||tile.tilePos.y()!=pos.y()||tile.tilePos.z()!=pos.z()
                ||!tile.getClass().getName().equals("TileEntityColoredStairs"))return null;
        try{int color=tile.getClass().getField("color").getInt(tile);if(color<0||color>15)return null;
            var actual=cause==net.minecraft.core.enums.EnumDropCause.PICK_BLOCK?shim.handle():wood;
            return actual==null||actual.asItem()==null?null:new net.minecraft.core.item.ItemStack[]{new net.minecraft.core.item.ItemStack(actual,1,color)};
        }catch(ReflectiveOperationException|LinkageError failure){return null;}
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_ColoredWood")&&!r.getClassName().equals("mod_PaintedWoods"))return b;
        try{if(!SOURCES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("gm")||!f.name.equals("c")||!f.desc.equals("[Lgm;"))continue;
                AbstractInsnNode p=i.getNext(),id=p==null?null:p.getNext(),load=id==null?null:id.getNext(),one=load==null?null:load.getNext(),ctor=one==null?null:one.getNext();
                if(!(p instanceof FieldInsnNode pl)||pl.getOpcode()!=Opcodes.GETSTATIC||!pl.owner.equals("uu")||!pl.name.equals("y")||!pl.desc.equals("Luu;")||!(id instanceof FieldInsnNode fi)||!fi.owner.equals("uu")||!fi.name.equals("bn")||!fi.desc.equals("I")||load.getOpcode()!=Opcodes.AALOAD||one.getOpcode()!=Opcodes.ICONST_1 )continue;
                boolean explicit=ctor!=null&&ctor.getOpcode()==Opcodes.ICONST_0;
                if(explicit)ctor=ctor.getNext();
                if(!(ctor instanceof MethodInsnNode c)||!c.owner.equals("iz")||!c.name.equals("<init>")||!c.desc.equals(explicit?"(Lgm;II)V":"(Lgm;I)V"))continue;
                m.instructions.remove(i);m.instructions.remove(id);m.instructions.remove(load);c.desc=explicit?"(Luu;II)V":"(Luu;I)V";count++;
            }
            if(count!=1)throw new IllegalStateException("expected one original stack of stock planks, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[ColoredWood] original dye + stock planks recipe input restored");return w.toByteArray();
        }catch(Exception e){Logger.warn("[ColoredWood] exact source patch rejected: "+e);return b;}
    }
}
