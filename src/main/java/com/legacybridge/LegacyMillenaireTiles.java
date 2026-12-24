  
                             
   
package com.legacybridge;

import com.legacybridge.LegacyContentRegistry;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class LegacyMillenaireTiles
implements Opcodes {
    private static final String WORLD = "net/minecraft/core/world/World";
    private static final String LEGACY = "net/minecraft/src/TileEntity";
    private static final String NATIVE = "net/minecraft/core/block/entity/TileEntity";
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList("MLPoint", "MLBuildingPlan", "MLBlockBuilding", "MLBlockPanel", "MLTileEntityBuilding", "MLEntityVillager", "MLGoalWifeConstructionStepByStep", "MLHelper", "MLRenderVillager", "MLItemParchment", "MLWorldWrapper", "MLGuiPanelParchment", "MLTextureDwarvesAmulet", "MLTextureYddrasilAmulet"));

    private LegacyMillenaireTiles() {
    }

    public static TileEntity getBlockTileEntity(World world, int n, int n2, int n3) {
        return world.getTileEntity(new TilePos(n, n2, n3));
    }

    public static Entity createVillagerEntity(String string, World world) {
        String string2 = string;
        if ("ml_GenericVillager".equals(string) || "ml_GenericAsimmFemale".equals(string) || "ml_GenericSimmFemale".equals(string)) {
            string2 = "millenaire:entity/" + LegacyContentRegistry.slugify(string);
        }
        return EntityDispatcher.getInstance().createEntityInWorld(string2, world);
    }

                                                                          
                                                                             
                                                                                
    private static boolean batchMap(ClassNode node){
        MethodNode draw=null,pixel=null; AbstractInsnNode flushBefore=null;
        for(MethodNode m:node.methods){
            if(m.name.equals("drawScreen")&&m.desc.equals("(IIF)V"))draw=m;
            else if(m.name.equals("drawPixel")&&m.desc.equals("(III)V"))pixel=m;
        }
        if(draw==null||pixel==null)return false;
        int pixelCalls=0,villagerReads=0,gradientCalls=0;
        for(AbstractInsnNode i:draw.instructions.toArray()){
            if(i instanceof MethodInsnNode c&&c.owner.equals(node.name)&&c.name.equals("drawPixel")&&c.desc.equals("(III)V"))pixelCalls++;
            if(i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("MLTileEntityBuilding")&&f.name.equals("villagers")){
                flushBefore=i;villagerReads++;
            }
        }
        for(AbstractInsnNode i:pixel.instructions.toArray())if(i instanceof MethodInsnNode c&&c.name.equals("drawGradientRect")&&c.desc.equals("(IIIIII)V"))gradientCalls++;
        if(pixelCalls!=2||villagerReads!=1||gradientCalls!=1)return false;
        String bridge="com/legacybridge/client/LegacyMillenaireMap";
        draw.instructions.insert(new MethodInsnNode(INVOKESTATIC,bridge,"clear","()V",false));
        draw.instructions.insertBefore(flushBefore,new MethodInsnNode(INVOKESTATIC,bridge,"flush","()V",false));
        pixel.instructions.clear();
        pixel.tryCatchBlocks.clear();if(pixel.localVariables!=null)pixel.localVariables.clear();
        pixel.instructions.add(new VarInsnNode(ILOAD,1));pixel.instructions.add(new VarInsnNode(ILOAD,2));pixel.instructions.add(new VarInsnNode(ILOAD,3));
        pixel.instructions.add(new MethodInsnNode(INVOKESTATIC,bridge,"pixel","(III)V",false));pixel.instructions.add(new InsnNode(RETURN));
        return true;
    }

                                                                        
                                                                          
                                                               
    private static boolean amuletHeight(ClassNode node){
        boolean dwarves=node.name.equals("MLTextureDwarvesAmulet"),tree=node.name.equals("MLTextureYddrasilAmulet");
        if(!dwarves&&!tree)return false;
        String bridge="com/legacybridge/client/LegacyMillenaireAmulets";
        for(MethodNode m:node.methods){
            if(!m.name.equals("onTick")||!m.desc.equals("()V"))continue;
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof IntInsnNode value))continue;
                AbstractInsnNode prev=i.getPrevious(),next=i.getNext();
                while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(dwarves&&value.operand==127&&next instanceof MethodInsnNode c&&c.owner.equals("java/lang/Math")&&c.name.equals("min")&&c.desc.equals("(II)I")){
                    m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,bridge,"oreCeiling","()I",false));
                    return true;
                }
                if(tree&&value.operand==8&&prev instanceof MethodInsnNode c&&c.owner.equals("MLPoint")&&c.name.equals("getiY")&&c.desc.equals("()I")&&next!=null&&next.getOpcode()==IDIV){
                    m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,bridge,"elevationBand","(I)I",false));
                    m.instructions.remove(next);
                    return true;
                }
            }
        }
        return false;
    }

    static byte[] remap(byte[] byArray) {
        ClassReader classReader = new ClassReader(byArray);
        if (!TYPES.contains(classReader.getClassName())) {
            return byArray;
        }
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, 0);
        boolean bl = classNode.name.equals("MLGuiPanelParchment") && batchMap(classNode);
        bl |= amuletHeight(classNode);
        for (MethodNode object2 : classNode.methods) {
            AbstractInsnNode abstractInsnNode;
            if (classNode.name.equals("MLRenderVillager") && object2.name.equals("displayText")
                    && object2.desc.equals("(Ljava/lang/String;FIFFF)V")) {
                object2.instructions.clear();
                object2.tryCatchBlocks.clear();
                if(object2.localVariables!=null)object2.localVariables.clear();
                object2.instructions.add(new VarInsnNode(ALOAD,1));
                object2.instructions.add(new VarInsnNode(FLOAD,2));
                object2.instructions.add(new VarInsnNode(ILOAD,3));
                object2.instructions.add(new VarInsnNode(FLOAD,4));
                object2.instructions.add(new VarInsnNode(FLOAD,5));
                object2.instructions.add(new VarInsnNode(FLOAD,6));
                object2.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/client/LegacyMillenaireLabels","queue","(Ljava/lang/String;FIFFF)V",false));
                object2.instructions.add(new InsnNode(RETURN));
                bl=true;
                continue;
            }
            if (classNode.name.equals("MLEntityVillager") && object2.name.equals("getMaxHealth") && object2.desc.equals("()I")) {
                LabelNode labelNode = new LabelNode();
                InsnList insnList = new InsnList();
                insnList.add(new VarInsnNode(25, 0));
                insnList.add(new FieldInsnNode(180, classNode.name, "vtype", "LMLVillagerType;"));
                insnList.add(new JumpInsnNode(199, labelNode));
                insnList.add(new IntInsnNode(16, 20));
                insnList.add(new InsnNode(172));
                insnList.add(labelNode);
                insnList.add(new FrameNode(3, 0, null, 0, null));
                object2.instructions.insert(insnList);
                bl = true;
            }
            boolean labelNode = false;
            AbstractInsnNode[] abstractInsnNodeArray = object2.instructions.toArray();
            int n = abstractInsnNodeArray.length;
            int n2 = 0;
            while (n2 < n) {
                AbstractInsnNode abstractInsnNode2 = abstractInsnNodeArray[n2];
                                                                           
                                                                          
                                                                             
                if ((classNode.name.equals("MLItemParchment")||classNode.name.equals("MLWorldWrapper"))
                    && abstractInsnNode2 instanceof FieldInsnNode field && field.getOpcode()==GETFIELD
                    && field.owner.equals("net/minecraft/core/world/chunk/Chunk") && field.name.equals("isChunkLoaded")
                    && field.desc.equals("Z")) {
                    field.name="isLoaded";
                    bl=true;
                }
                                                                           
                                                                            
                                                                          
                                                                             
                if (classNode.name.equals("MLHelper") && object2.name.equals("putItemsInChest")
                    && abstractInsnNode2 instanceof MethodInsnNode count && count.getOpcode()==INVOKESTATIC
                    && count.owner.equals("net/minecraft/src/ItemStack") && count.name.equals("legacyStackCount")
                    && count.desc.equals("(Lnet/minecraft/src/ItemStack;I)V")) {
                    object2.instructions.set(count,new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/src/ItemStack","lb$setLiveCount","(I)V",false));
                    bl=true;
                }
                if (abstractInsnNode2 instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode)abstractInsnNode2;
                    if (call.getOpcode() == 184 && call.owner.equals("com/legacybridge/bridge/LegacyEngineBridge") && call.name.equals("getBlockTileEntity") && call.desc.equals("(Lnet/minecraft/core/world/World;III)Lnet/minecraft/src/TileEntity;")) {
                        call.owner = "com/legacybridge/LegacyMillenaireTiles";
                        call.desc = "(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/block/entity/TileEntity;";
                        labelNode = true;
                    } else if (call.getOpcode() == 184 && call.owner.equals("net/minecraft/core/entity/EntityDispatcher") && call.name.equals("createEntityInWorld") && call.desc.equals("(Ljava/lang/String;Lnet/minecraft/core/world/World;)Lnet/minecraft/core/entity/Entity;")) {
                        call.owner = "com/legacybridge/LegacyMillenaireTiles";
                        call.name = "createVillagerEntity";
                        bl = true;
                    }
                }
                ++n2;
            }
            if (!labelNode) continue;
            bl = true;
            abstractInsnNodeArray = object2.instructions.toArray();
            n = abstractInsnNodeArray.length;
            n2 = 0;
            while (n2 < n) {
                AbstractInsnNode abstractInsnNode3 = abstractInsnNodeArray[n2];
                if (abstractInsnNode3 instanceof FrameNode) {
                    abstractInsnNode = (FrameNode)abstractInsnNode3;
                    if (((FrameNode)abstractInsnNode).local != null) {
                        Collections.replaceAll(((FrameNode)abstractInsnNode).local, LEGACY, NATIVE);
                    }
                    if (((FrameNode)abstractInsnNode).stack != null) {
                        Collections.replaceAll(((FrameNode)abstractInsnNode).stack, LEGACY, NATIVE);
                    }
                }
                ++n2;
            }
            if (object2.localVariables == null) continue;
            for (LocalVariableNode localVariableNode : object2.localVariables) {
                if (!localVariableNode.desc.equals("Lnet/minecraft/src/TileEntity;")) continue;
                localVariableNode.desc = "Lnet/minecraft/core/block/entity/TileEntity;";
            }
        }
        if (!bl) {
            return byArray;
        }
        ClassWriter classWriter = new ClassWriter(classReader, 1);
        classNode.accept(classWriter);
        return classWriter.toByteArray();
    }
}

