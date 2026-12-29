package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.saveddata.maps.ItemMapSavedData;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcEmptyMap {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/item/EmptyMapItem",SELF="com/legacybridge/bridge/LegacyNfcEmptyMap";
    private static final String STACK="Lnet/minecraft/src/ItemStack;",WORLD="Lnet/minecraft/core/world/World;",PLAYER="Lnet/minecraft/core/entity/player/Player;",DESC="("+STACK+WORLD+PLAYER+")"+STACK;
    private LegacyNfcEmptyMap(){}
    public static ItemStack use(ItemStack input,World world,Player player){
        if(input==null||world==null||player==null||player.world!=world||LegacyWorldBridge.isRemote(world)||ItemStack.legacyStackCount(input)<=0)return input;
        var source=input.getItem();var physical=input.toCore();
        if(source==null||!ORIGINAL.replace('/','.').equals(source.getClass().getName())||physical==null||physical.getItem()!=source.toCore()||physical.getItem().namespaceID==null||!"nfc:item/empty_map".equals(physical.getItem().namespaceID.toString()))return input;
        var owner=BridgeRuntime.ownerOfClass(source.getClass().getName());if(owner==null||!owner.active()||!"nfc".equals(owner.id)||!"babric".equals(owner.kind)||owner.classLoader!=source.getClass().getClassLoader())return input;
        ItemStack created=LegacyNativeMapAllocation.create(world,player,3);if(created==null)return input;
        var actual=created.toCore();if(actual==null||actual.getItem()!=Items.MAP||!ItemMap.hasInitialized(actual)||actual.getData().getByte("scale")!=3)return input;
        var saved=world.getSavedData(ItemMapSavedData.class,LegacyNativeMapAllocation.key(actual.getMetadata(),3));
        if(!(saved instanceof ItemMapSavedData data)||data.dimension!=world.dimension.id||data.scale!=3)return input;
        data.addCarriedBy(player);int count=ItemStack.legacyStackCount(input);ItemStack.legacyStackCount(input,count-1);com.legacybridge.LegacyCompat.syncBack(input);
        if(count==1)return created;
        var inventory=LegacyEngineBridge.getInventoryPlayer(player);
        if(inventory==null||!inventory.addItemStackToInventory(created))LegacyEngineBridge.dropPlayerItemLegacy(player,created);
        return input;
    }


    public static boolean ready(net.minecraft.src.Item item){
        if(item==null||!ORIGINAL.replace('/','.').equals(item.getClass().getName()))return false;
        var owner=BridgeRuntime.ownerOfClass(item.getClass().getName());
        if(owner==null||!owner.active()||!"nfc".equals(owner.id)||!"babric".equals(owner.kind)||owner.classLoader!=item.getClass().getClassLoader())return false;
        try{var marker=item.getClass().getDeclaredMethod("lb$nfcNativeMapReady");return marker.isSynthetic()&&java.lang.reflect.Modifier.isStatic(marker.getModifiers())&&marker.getReturnType()==boolean.class&&Boolean.TRUE.equals(marker.invoke(null));}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return false;}
    }
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,0);MethodNode target=null;
        for(var m:node.methods)if(m.name.equals("onItemRightClick")&&m.desc.equals(DESC)){if(target!=null)throw new IllegalStateException("Ambiguous NFC source map callback");target=m;}
        if(target==null)throw new IllegalStateException("Original NFC blank map callback missing");
        int counter=0,returns=0;boolean mapLiteral=false;
        for(var i:target.instructions){if(i instanceof MethodInsnNode c&&c.name.equals("getUniqueDataId"))counter++;if(i.getOpcode()==Opcodes.ARETURN)returns++;if(i instanceof LdcInsnNode l&&"map".equals(l.cst))mapLiteral=true;}
        if(counter!=1||returns!=2||!mapLiteral)throw new IllegalStateException("Original NFC map allocation callback shape changed: "+counter+"/"+returns);
        target.instructions.clear();target.tryCatchBlocks.clear();target.localVariables=null;target.visibleLocalVariableAnnotations=null;target.invisibleLocalVariableAnnotations=null;
        target.visitVarInsn(Opcodes.ALOAD,1);target.visitVarInsn(Opcodes.ALOAD,2);target.visitVarInsn(Opcodes.ALOAD,3);target.visitMethodInsn(Opcodes.INVOKESTATIC,SELF,"use",DESC,false);target.visitInsn(Opcodes.ARETURN);
        String marker="lb$nfcNativeMapReady";for(var existing:node.methods)if(existing.name.equals(marker))throw new IllegalStateException("Reserved NFC native map marker collision");
        var capability=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC|Opcodes.ACC_FINAL|Opcodes.ACC_SYNTHETIC,marker,"()Z",null,null);capability.visitCode();capability.visitInsn(Opcodes.ICONST_1);capability.visitInsn(Opcodes.IRETURN);capability.visitMaxs(1,0);capability.visitEnd();node.methods.add(capability);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
