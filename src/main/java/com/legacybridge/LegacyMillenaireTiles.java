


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
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList("MLPoint", "MLBuildingPlan", "MLBlockBuilding", "MLBlockPanel", "MLTileEntityBuilding", "MLEntityVillager", "MLGoal", "MLGoalWifeConstructionStepByStep", "MLGoalWifeGetResourcesForBuild", "MLHelper", "MLRenderVillager", "MLItemParchment", "MLWorldWrapper", "MLGuiPanelParchment", "MLGuiTrade", "MLTextureDwarvesAmulet", "MLTextureYddrasilAmulet"));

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





    public static void restoreVillagerFirstName(Object villager,String firstName){
        if(villager==null||firstName==null||firstName.isEmpty())return;
        try{villager.getClass().getField("firstName").set(villager,firstName);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot restore original Millenaire villager first name",ex);}
    }







    private static boolean relocateAtStandingLevel(Entity villager,double x,double y,double z){
        if(villager==null||villager.world==null)return false;
        World world=villager.world;int bx=(int)Math.floor(x),by=(int)Math.floor(y),bz=(int)Math.floor(z);
        if(y<1||y+villager.bbHeight>=world.getHeightBlocks()||!world.isBlockLoaded(new TilePos(bx,by,bz)))return false;
        var candidate=new org.joml.primitives.AABBd(villager.bb).translate(x-villager.x,y-villager.y,z-villager.z);
        if(!world.getCubes(villager,candidate).isEmpty())return false;


        for(int i=0;i<8;i++){
            double dx=((i&1)==0?-1:1)*villager.bbWidth*.45,dy=((i&2)==0?-.05:.05),dz=((i&4)==0?-1:1)*villager.bbWidth*.45;
            var head=new TilePos((int)Math.floor(x+dx),(int)Math.floor(y+villager.getHeadHeight()+dy),(int)Math.floor(z+dz));
            if(world.shouldBlockSuffocateEntities(head,villager.getClass()))return false;
        }
        var support=new org.joml.primitives.AABBd(candidate).translate(0,-.0625,0);
        if(world.getCubes(villager,support).isEmpty())return false;
        if(Math.abs(x-villager.x)+Math.abs(y-villager.y)+Math.abs(z-villager.z)>.0001){
            villager.setPos(x,y,z);villager.xd=villager.yd=villager.zd=0;villager.fallDistance=0;
        }
        return true;
    }



    public static void recoverVillagerPath(Entity villager,double x,double upperY,double z){
        if(!relocateAtStandingLevel(villager,x,upperY-1,z))relocateAtStandingLevel(villager,x,upperY,z);
    }







    public static boolean safeGoalTeleport(Entity villager,double x,double requestedY,double z){
        int[] dx={0,1,-1,0,0},dz={0,0,0,1,-1};double floor=Math.floor(requestedY);
        for(int i=0;i<dx.length;i++){
            if(relocateAtStandingLevel(villager,x+dx[i],floor,z+dz[i]))return true;
            if(requestedY!=floor&&relocateAtStandingLevel(villager,x+dx[i],requestedY,z+dz[i]))return true;
        }
        return false;
    }



    public static void safeStuckTeleport(Entity villager,double x,double requestedY,double z){
        double floor=Math.floor(requestedY);
        if(!relocateAtStandingLevel(villager,x,floor,z)&&requestedY!=floor)relocateAtStandingLevel(villager,x,requestedY,z);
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



    public static void clearNonHostilePlayer(net.minecraft.core.entity.Mob mob) {
        Entity e=com.legacybridge.bridge.LegacyEntityBridge.getTarget(mob);
        if(e instanceof net.minecraft.core.entity.player.Player p && !p.getGamemode().hasHostileMobs())
            com.legacybridge.bridge.LegacyEntityBridge.setTarget(mob,null);
    }

    private static void replaceBody(MethodNode method,InsnList body){
        method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();method.instructions.add(body);
    }
    private static boolean materials(ClassNode c){
        String bridge="com/legacybridge/LegacyMillenaireMaterials";
        boolean changed=false;
        for(MethodNode m:c.methods){
            if(c.name.equals("MLTileEntityBuilding")&&(m.name.equals("canAffordBuild")||m.name.equals("canAffordBuildAfterGoal"))&&m.desc.equals("(LMLBuildingPlan;)Z")){
                InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,0));q.add(new VarInsnNode(ALOAD,1));q.add(new InsnNode(m.name.equals("canAffordBuildAfterGoal")?ICONST_1:ICONST_0));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"canAfford","(Ljava/lang/Object;Ljava/lang/Object;Z)Z",false));q.add(new InsnNode(IRETURN));replaceBody(m,q);changed=true;
            }else if(c.name.equals("MLTileEntityBuilding")&&m.name.equals("getChestsContent")&&m.desc.equals("()Ljava/util/HashMap;")){
                InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,0));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"exactChestContents","(Ljava/lang/Object;)Ljava/util/HashMap;",false));q.add(new InsnNode(ARETURN));replaceBody(m,q);changed=true;
            }else if(c.name.equals("MLGuiTrade")&&m.name.equals("drawScreen")&&m.desc.equals("(IIF)V")){
                String ui="com/legacybridge/client/LegacyMillenaireMaterialTrade";
                InsnList begin=new InsnList();begin.add(new VarInsnNode(ALOAD,0));begin.add(new MethodInsnNode(INVOKESTATIC,ui,"beforeDraw","(Ljava/lang/Object;)V",false));m.instructions.insert(begin);
                for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==RETURN){InsnList end=new InsnList();end.add(new VarInsnNode(ALOAD,0));end.add(new VarInsnNode(ILOAD,1));end.add(new VarInsnNode(ILOAD,2));end.add(new MethodInsnNode(INVOKESTATIC,ui,"draw","(Ljava/lang/Object;II)V",false));m.instructions.insertBefore(i,end);}changed=true;
            }else if(c.name.equals("MLGuiTrade")&&m.name.equals("mouseClicked")&&m.desc.equals("(III)V")){
                String ui="com/legacybridge/client/LegacyMillenaireMaterialTrade";InsnList q=new InsnList();LabelNode normal=new LabelNode();q.add(new VarInsnNode(ALOAD,0));q.add(new VarInsnNode(ILOAD,1));q.add(new VarInsnNode(ILOAD,2));q.add(new VarInsnNode(ILOAD,3));q.add(new MethodInsnNode(INVOKESTATIC,ui,"click","(Ljava/lang/Object;III)Z",false));q.add(new JumpInsnNode(IFEQ,normal));q.add(new InsnNode(RETURN));q.add(normal);q.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(q);changed=true;
            }else if(c.name.equals("MLHelper")&&Set.of("countChestItems","getItemsFromChest","putItemsInChest","countFurnaceItems","getItemsFromFurnace").contains(m.name)){
                for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode field&&field.getOpcode()==GETFIELD&&field.owner.equals("net/minecraft/src/ItemStack")&&field.name.equals("itemID")&&field.desc.equals("I")){
                    m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,bridge,"tradeId","(Lnet/minecraft/src/ItemStack;)I",false));changed=true;
                }
            }else if(c.name.equals("MLTileEntityBuilding")&&(m.name.equals("tick")||m.name.equals("updateEntity"))&&m.desc.equals("()V")){
                InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,0));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"tick","(Ljava/lang/Object;)V",false));m.instructions.insert(q);changed=true;
            }else if(c.name.equals("MLTileEntityBuilding")&&m.name.equals("updateTownHallSigns")){
                for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals(c.name)&&call.name.equals("countGoods")&&call.desc.equals("(II)I")){
                    m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,bridge,"countForBuild","(Ljava/lang/Object;II)I",false));changed=true;
                }
            }else if(c.name.equals("MLEntityVillager")&&m.name.equals("takeFromBuilding")&&m.desc.equals("(LMLTileEntityBuilding;III)I")){
                InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,0));q.add(new VarInsnNode(ALOAD,1));q.add(new VarInsnNode(ILOAD,2));q.add(new VarInsnNode(ILOAD,3));q.add(new VarInsnNode(ILOAD,4));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"takeOriginal","(Ljava/lang/Object;Ljava/lang/Object;III)I",false));q.add(new InsnNode(IRETURN));replaceBody(m,q);changed=true;
            }else if(c.name.equals("MLGoalWifeGetResourcesForBuild")&&m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
                InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,1));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"reserve","(Ljava/lang/Object;)Z",false));q.add(new InsnNode(IRETURN));replaceBody(m,q);changed=true;
            }else if(c.name.equals("MLGoalWifeConstructionStepByStep")&&m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
                for(AbstractInsnNode i:m.instructions.toArray()){
                    if(i instanceof MethodInsnNode call&&call.owner.equals("MLEntityVillager")&&call.name.equals("takeFromInv")&&call.desc.equals("(III)I")){
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,bridge,"consume","(Ljava/lang/Object;III)I",false));changed=true;
                    }
                    if(i.getOpcode()==IRETURN){InsnList q=new InsnList();q.add(new VarInsnNode(ALOAD,1));q.add(new MethodInsnNode(INVOKESTATIC,bridge,"finish","(Ljava/lang/Object;)V",false));m.instructions.insertBefore(i,q);changed=true;}
                }
            }
        }
        return changed;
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
        bl |= materials(classNode);

        boolean hasVillagerType = classNode.fields.stream().anyMatch(f -> f.name.equals("vtype") && f.desc.equals("LMLVillagerType;"));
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
            if(classNode.name.equals("MLEntityVillager") && object2.name.equals("tick") && object2.desc.equals("()V")) {
                InsnList clear=new InsnList();clear.add(new VarInsnNode(ALOAD,0));clear.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTiles","clearNonHostilePlayer","(Lnet/minecraft/core/entity/Mob;)V",false));object2.instructions.insert(clear);bl=true;
            }
            if(classNode.name.equals("MLEntityVillager")&&object2.name.equals("createVillager")&&
                object2.desc.equals("(LMLCulture;Ljava/lang/String;ILnet/minecraft/core/world/World;LMLPoint;LMLPoint;LMLPoint;Ljava/lang/String;Ljava/lang/String;)LMLEntityVillager;")){
                int restored=0;
                for(AbstractInsnNode i:object2.instructions.toArray())if(i.getOpcode()==ARETURN){
                    AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                    if(prev instanceof VarInsnNode v&&v.getOpcode()==ALOAD){
                        InsnList saveName=new InsnList();saveName.add(new InsnNode(DUP));saveName.add(new VarInsnNode(ALOAD,7));saveName.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTiles","restoreVillagerFirstName","(Ljava/lang/Object;Ljava/lang/String;)V",false));object2.instructions.insertBefore(i,saveName);restored++;bl=true;
                    }
                }
                if(restored>0)Logger.info("[millenaire] original recreation preserves recorded first name: "+restored);
            }
            if(classNode.name.equals("MLEntityVillager")&&object2.name.equals("moveToPoint")&&object2.desc.equals("(LMLPoint;)V")){
                MethodInsnNode recovery=null;int calls=0;
                for(AbstractInsnNode i:object2.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.name.equals("setPos")&&c.desc.equals("(DDD)V")){recovery=c;calls++;}
                if(calls==1){object2.instructions.set(recovery,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTiles","recoverVillagerPath","(Lnet/minecraft/core/entity/Entity;DDD)V",false));bl=true;Logger.info("[millenaire] original unreachable-start recovery uses supported native standing level");}
            }
            if(classNode.name.equals("MLGoal")&&object2.name.equals("unreachableDestination")&&object2.desc.equals("(LMLEntityVillager;)Z")){
                MethodInsnNode relocation=null;int calls=0;
                for(AbstractInsnNode i:object2.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.name.equals("setPos")&&c.desc.equals("(DDD)V")){relocation=c;calls++;}
                if(calls==1){AbstractInsnNode next=relocation.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                    if(next!=null&&next.getOpcode()==ICONST_1){AbstractInsnNode ret=next.getNext();while(ret!=null&&ret.getOpcode()<0)ret=ret.getNext();
                        if(ret!=null&&ret.getOpcode()==IRETURN){
                            object2.instructions.set(relocation,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTiles","safeGoalTeleport","(Lnet/minecraft/core/entity/Entity;DDD)Z",false));object2.instructions.remove(next);bl=true;
                            Logger.info("[millenaire] original goal fallback validates actual supported teleport");
                        }
                    }
                }
            }
            if(classNode.name.equals("MLEntityVillager")&&object2.name.equals("tick")&&object2.desc.equals("()V")){
                java.util.List<MethodInsnNode> relocations=new java.util.ArrayList<>();
                for(AbstractInsnNode i:object2.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.name.equals("setPos")&&c.desc.equals("(DDD)V"))relocations.add(c);
                if(relocations.size()==2){for(MethodInsnNode c:relocations)object2.instructions.set(c,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireTiles","safeStuckTeleport","(Lnet/minecraft/core/entity/Entity;DDD)V",false));bl=true;Logger.info("[millenaire] original stuck node fallback validates actual standing geometry: "+relocations.size());}
            }



            if(hasVillagerType&&classNode.name.equals("MLEntityVillager")&&object2.name.equals("addAdditionalSaveData")&&object2.desc.equals("(Lcom/mojang/nbt/tags/CompoundTag;)V")){
                int cultureSaves=0;
                for(AbstractInsnNode i:object2.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals("MLEntityVillager")&&call.name.equals("getTownHall")&&call.desc.equals("()LMLTileEntityBuilding;")){
                    AbstractInsnNode next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                    if(next instanceof FieldInsnNode culture&&culture.getOpcode()==GETFIELD&&culture.owner.equals("MLTileEntityBuilding")&&culture.name.equals("culture")&&culture.desc.equals("LMLCulture;")){
                        object2.instructions.set(i,new FieldInsnNode(GETFIELD,"MLEntityVillager","vtype","LMLVillagerType;"));culture.owner="MLVillagerType";cultureSaves++;bl=true;
                    }
                }
                if(cultureSaves>0)Logger.info("[millenaire] original culture save uses local village type instead of world lookup: "+cultureSaves);
            }
            if (hasVillagerType && classNode.name.equals("MLEntityVillager") && object2.name.equals("getMaxHealth") && object2.desc.equals("()I")) {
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

