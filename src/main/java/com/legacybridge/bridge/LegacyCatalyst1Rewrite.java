package com.legacybridge.bridge;
import java.util.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.commons.*;

final class LegacyCatalyst1Rewrite implements Opcodes {
    private static final String OLD="sunsetsatellite/catalyst/",NOW="com/legacybridge/compat/catalyst1/",TE="net/minecraft/core/block/entity/TileEntity",MENU="net/minecraft/core/player/inventory/Container",INV="net/minecraft/core/player/inventory/IInventory",SLOT="net/minecraft/core/player/inventory/slot/Slot",GUI="net/minecraft/client/gui/GuiContainer";
    private static final Map<String,String> ALIASES=Map.ofEntries(Map.entry("net/minecraft/core/item/ItemFoodStackable","com/legacybridge/bridge/LegacyEarlyFoodStackable"),Map.entry("net/minecraft/client/entity/player/EntityPlayerSP","net/minecraft/client/entity/player/PlayerLocal"),Map.entry("net/minecraft/client/option/BooleanOption","net/minecraft/client/option/OptionBoolean"),Map.entry("net/minecraft/client/render/FontRenderer","net/minecraft/client/render/font/FontRenderer"),Map.entry("net/minecraft/core/sound/SoundType","net/minecraft/core/sound/SoundCategory"),Map.entry(MENU,"net/minecraft/core/player/inventory/menu/MenuAbstract"),Map.entry(INV,"net/minecraft/core/player/inventory/container/Container"),Map.entry("net/minecraft/core/crafting/ICrafting","net/minecraft/core/crafting/ContainerListener"),Map.entry("net/minecraft/core/player/inventory/slot/SlotCrafting","net/minecraft/core/player/inventory/slot/SlotResult"),Map.entry(GUI,"net/minecraft/client/gui/container/ScreenContainerAbstract"),Map.entry("net/minecraft/client/gui/GuiTooltip","net/minecraft/client/gui/TooltipElement"),Map.entry("net/minecraft/client/render/RenderEngine","net/minecraft/client/render/TextureManager"),Map.entry("com/mojang/nbt/CompoundTag","com/mojang/nbt/tags/CompoundTag"),Map.entry("com/mojang/nbt/ListTag","com/mojang/nbt/tags/ListTag"),Map.entry("com/mojang/nbt/Tag","com/mojang/nbt/tags/Tag"));
    private static final Map<String,String> INV_NAMES=Map.of("getSizeInventory","getContainerSize","getStackInSlot","getItem","decrStackSize","removeItem","setInventorySlotContents","setItem","getInvName","getNameTranslationKey","getInventoryStackLimit","getMaxStackSize","onInventoryChanged","setChanged","canInteractWith","stillValid","sortInventory","sort");
    private static final Set<String> CATALYST=Set.of("Catalyst","CatalystEnergy","core/util/Connection","core/util/Direction","core/util/Vec3i","core/util/Vec3f","core/util/BlockInstance","core/util/TickTimer","core/util/IItemIO","core/util/MpGuiEntry","energy/api/IEnergy","energy/api/IEnergyConnection","energy/api/IEnergySink","energy/api/IEnergySource","energy/api/IEnergyItem","energy/api/LookupFuelEnergy","energy/impl/TileEntityEnergy","energy/impl/TileEntityEnergyConductor","energy/impl/ItemEnergyContainer","energy/impl/ContainerEnergy");
    static boolean evidence(byte[] raw){String pool=new String(raw,java.nio.charset.StandardCharsets.ISO_8859_1);return pool.contains(OLD+"energy/impl/ItemEnergyContainer")||pool.contains(OLD+"energy/api/IEnergy;")||pool.contains(OLD+"energy/impl/TileEntityEnergyConductor");}
    private static boolean subtype(String type,String target,Map<String,String> supers){Set<String> seen=new HashSet<>();while(type!=null&&seen.add(type)){if(type.equals(target))return true;type=supers.get(type);}return false;}
    private static boolean tile(String type,Map<String,String> supers){return subtype(type,TE,supers)||subtype(type,OLD+"energy/impl/TileEntityEnergyConductor",supers)||subtype(type,OLD+"energy/impl/TileEntityEnergy",supers);}
    private static boolean menu(String type,Map<String,String> supers){return subtype(type,MENU,supers)||subtype(type,OLD+"energy/impl/ContainerEnergy",supers);}



    private static void oldArmorArrayIndices(String owner,MethodNode method){
        final String old="net/minecraft/core/player/inventory/InventoryPlayer",modern="net/minecraft/core/player/inventory/container/ContainerInventory",stackArray="[Lnet/minecraft/core/item/ItemStack;";
        java.util.function.Predicate<AbstractInsnNode> armorField=i->i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&(f.owner.equals(old)||f.owner.equals(modern))&&f.name.equals("armorInventory")&&f.desc.equals(stackArray);
        if(java.util.Arrays.stream(method.instructions.toArray()).noneMatch(armorField))return;
        try{
            var frames=new org.objectweb.asm.tree.analysis.Analyzer<org.objectweb.asm.tree.analysis.SourceValue>(new org.objectweb.asm.tree.analysis.SourceInterpreter()).analyze(owner,method);
            AbstractInsnNode[] insns=method.instructions.toArray();
            for(int i=0;i<insns.length;i++){
                int opcode=insns[i].getOpcode();if(opcode!=AALOAD&&opcode!=AASTORE)continue;
                var frame=frames[i];int operands=opcode==AALOAD?2:3;if(frame==null||frame.getStackSize()<operands)continue;
                var array=frame.getStack(frame.getStackSize()-operands);
                if(array.insns.size()!=1||!armorField.test(array.insns.iterator().next()))continue;
                InsnList fix=new InsnList();if(opcode==AASTORE)fix.add(new InsnNode(SWAP));
                fix.add(new InsnNode(ICONST_3));fix.add(new InsnNode(SWAP));fix.add(new InsnNode(ISUB));
                if(opcode==AASTORE)fix.add(new InsnNode(SWAP));method.instructions.insertBefore(insns[i],fix);
            }
        }catch(org.objectweb.asm.tree.analysis.AnalyzerException malformed){ }
    }




    private static void sideGateGuiTuple(String owner,MethodNode method,Map<String,String> supers){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return;
        String tuple=OLD+"core/util/MpGuiEntry",signature="(Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;)V";
        java.util.function.Predicate<AbstractInsnNode> registration=i->i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESPECIAL&&c.owner.equals(tuple)&&c.name.equals("<init>")&&c.desc.equals(signature);
        if(java.util.Arrays.stream(method.instructions.toArray()).noneMatch(registration))return;
        try{
            var frames=new org.objectweb.asm.tree.analysis.Analyzer<org.objectweb.asm.tree.analysis.SourceValue>(new org.objectweb.asm.tree.analysis.SourceInterpreter()).analyze(owner,method);
            AbstractInsnNode[] insns=method.instructions.toArray();
            for(int i=0;i<insns.length;i++){
                if(!registration.test(insns[i]))continue;var frame=frames[i];if(frame==null||frame.getStackSize()<4)continue;
                LdcInsnNode[] literals=new LdcInsnNode[3];String[] types=new String[3];boolean proven=true;
                for(int j=0;j<3;j++){var value=frame.getStack(frame.getStackSize()-3+j);if(value.insns.size()!=1||!(value.insns.iterator().next() instanceof LdcInsnNode l)||!(l.cst instanceof Type t)||t.getSort()!=Type.OBJECT){proven=false;break;}literals[j]=l;types[j]=t.getInternalName();}
                if(!proven||!tile(types[0],supers)||!menu(types[2],supers)||!(subtype(types[1],GUI,supers)||subtype(types[1],"net/minecraft/client/gui/container/ScreenContainerAbstract",supers)))continue;

                AbstractInsnNode next=literals[1].getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(next!=literals[2])continue;next=next.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();if(next!=insns[i])continue;
                method.instructions.set(literals[1],new InsnNode(ACONST_NULL));
            }
        }catch(org.objectweb.asm.tree.analysis.AnalyzerException malformed){ }
    }
    static byte[] rewrite(byte[] raw,Map<String,String> supers,String owner){ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);boolean te=tile(c.name,supers),isMenu=menu(c.name,supers),gui=subtype(c.name,GUI,supers),slot=subtype(c.name,SLOT,supers),item=subtype(c.name,"net/minecraft/core/item/Item",supers)||subtype(c.name,OLD+"energy/impl/ItemEnergyContainer",supers);List<MethodNode> added=new ArrayList<>();
        for(var m:c.methods){
            sideGateGuiTuple(c.name,m,supers);
            oldArmorArrayIndices(c.name,m);

            if(te&&INV_NAMES.containsKey(m.name))m.name=INV_NAMES.get(m.name);
            if(te&&m.desc.contains("com/mojang/nbt/CompoundTag")){if(m.name.equals("readFromNBT"))m.name="readAdditionalData";if(m.name.equals("writeToNBT"))m.name="writeAdditionalData";}
            if(isMenu&&m.desc.endsWith("Ljava/util/List;")){if(m.name.equals("getMoveSlots"))m.name="legacyMoveSlots";if(m.name.equals("getTargetSlots"))m.name="legacyTargetSlots";}
            if(gui&&m.name.equals("drawScreen")&&m.desc.equals("(IIF)V"))m.name="render";
            if(item&&m.name.equals("onItemRightClick")&&m.desc.equals("(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;"))m.name="onUse";
            if(item&&m.name.equals("onBlockDestroyed")&&m.desc.equals("(Lnet/minecraft/core/world/World;Lnet/minecraft/core/item/ItemStack;IIIILnet/minecraft/core/entity/Mob;)Z")){
                MethodNode delegate=new MethodNode(ACC_PUBLIC,"onBlockDestroyed","(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Mob;Lnet/minecraft/core/block/Block;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;)Z",null,null);
                for(int var:new int[]{0,2,1,4})delegate.instructions.add(new VarInsnNode(ALOAD,var));delegate.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/block/Block","id","()I",false));for(String coordinate:new String[]{"x","y","z"}){delegate.instructions.add(new VarInsnNode(ALOAD,5));delegate.instructions.add(new MethodInsnNode(INVOKEINTERFACE,"net/minecraft/core/world/pos/TilePosc",coordinate,"()I",true));}delegate.instructions.add(new VarInsnNode(ALOAD,3));delegate.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,c.name,m.name,m.desc,false));delegate.instructions.add(new InsnNode(IRETURN));added.add(delegate);
            }
            if(item&&m.name.equals("getDamageVsEntity")&&m.desc.equals("(Lnet/minecraft/core/entity/Entity;)I")){
                MethodNode delegate=new MethodNode(ACC_PUBLIC,"getDamageVsEntity","(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/Entity;)I",null,null);delegate.instructions.add(new VarInsnNode(ALOAD,0));delegate.instructions.add(new VarInsnNode(ALOAD,2));delegate.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,c.name,m.name,m.desc,false));delegate.instructions.add(new InsnNode(IRETURN));added.add(delegate);
            }
            if(slot&&m.name.equals("isItemValid")&&m.desc.equals("(Lnet/minecraft/core/item/ItemStack;)Z"))m.name="mayPlace";
            for(var i:m.instructions.toArray()){
                if(i instanceof LdcInsnNode literal&&"soul_sand".equals(literal.cst)){
                    var a=literal.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();var b=literal.getNext();while(b!=null&&b.getOpcode()<0)b=b.getNext();
                    if(a instanceof FieldInsnNode field&&field.name.equals("TROMMEL")&&field.owner.equals("net/minecraft/core/data/registry/recipe/RecipeRegistry")&&b instanceof MethodInsnNode get&&get.name.equals("getItem")&&get.owner.equals("net/minecraft/core/data/registry/recipe/RecipeGroup"))literal.cst="soulsand";
                }
                if(i instanceof TypeInsnNode ty&&ty.getOpcode()==INSTANCEOF&&ty.desc.equals("net/minecraft/core/block/BlockChest")){m.instructions.set(ty,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyCatalyst1NativeApi","isChest","(Lnet/minecraft/core/block/Block;)Z",false));continue;}
                if(i instanceof FieldInsnNode f){
                    if(f.getOpcode()==GETFIELD&&f.name.equals("blockToPlace")&&f.desc.equals("Lnet/minecraft/core/block/Block;")){f.owner="net/minecraft/core/item/ItemPlaceable";f.name="block";AbstractInsnNode n=f.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();if(n instanceof TypeInsnNode type&&type.getOpcode()==CHECKCAST&&LegacyEarlyBlockRewrite.oldBlockType(type.desc,supers))m.instructions.insertBefore(type,new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/block/Block","getLogic","()Lnet/minecraft/core/block/BlockLogic;",false));}

                    if(f.getOpcode()==GETFIELD&&f.name.equals("gameSettings")&&f.owner.equals("net/minecraft/client/Minecraft")){
                        AbstractInsnNode n=f.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();
                        if(n instanceof FieldInsnNode g&&g.getOpcode()==GETFIELD&&g.name.equals("swapCraftingButtons")&&g.desc.equals("Lnet/minecraft/client/option/BooleanOption;")){m.instructions.set(f,new InsnNode(POP));g.setOpcode(GETSTATIC);g.name="SWAP_CRAFTING_BUTTONS";g.desc="Lnet/minecraft/client/option/OptionBoolean;";continue;}
                    }
                    if(f.getOpcode()==GETFIELD&&f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("theWorld")){f.name="currentWorld";f.desc="Lnet/minecraft/client/world/WorldClient;";}
                    if(f.getOpcode()==GETFIELD&&f.owner.equals("net/minecraft/core/world/World")&&f.name.equals("worldType")){m.instructions.set(f,new MethodInsnNode(INVOKEVIRTUAL,f.owner,"getWorldType","()"+f.desc,false));continue;}

                    if(f.getOpcode()==GETFIELD&&f.desc.equals("I")&&Set.of("x","y","z").contains(f.name)&&tile(f.owner,supers)){m.instructions.set(f,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyCatalyst1NativeApi",f.name,"(L"+TE+";)I",false));continue;}
                    if(f.owner.equals(SLOT)&&f.name.equals("id")&&f.desc.equals("I"))f.name="index";
                    if(menu(f.owner,supers)&&f.desc.equals("Ljava/util/List;")){if(f.name.equals("inventorySlots"))f.name="slots";else if(f.name.equals("inventoryItemStacks"))f.name="lastSlots";else if(f.name.equals("crafters"))f.name="containerListeners";}
                    if(menu(f.owner,supers)&&f.name.equals("windowId")&&f.desc.equals("I"))f.name="containerId";
                    if(f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("renderEngine")){f.name="textureManager";f.desc="Lnet/minecraft/client/render/TextureManager;";}
                }
                if(i instanceof MethodInsnNode call){
                    if(call.name.equals("onItemRightClick")&&call.desc.equals("(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;"))call.name="onUse";

                    if(call.owner.equals("turniplabs/halplibe/helper/ArmorHelper")&&call.name.equals("createArmorMaterial")&&call.desc.equals("(Ljava/lang/String;IFFFF)Lnet/minecraft/core/item/material/ArmorMaterial;")){m.instructions.insertBefore(call,new LdcInsnNode(owner));call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="armor";call.desc="(Ljava/lang/String;IFFFFLjava/lang/String;)Lnet/minecraft/core/item/material/ArmorMaterial;";continue;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("setBlockTileEntity")&&call.desc.equals("(IIILnet/minecraft/core/block/entity/TileEntity;)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="setTile";call.desc="(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/block/entity/TileEntity;)V";continue;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockMaterial")&&call.desc.equals("(III)Lnet/minecraft/core/block/material/Material;")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="material";call.desc="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/block/material/Material;";continue;}
                    if(call.owner.equals("net/minecraft/core/block/BlockChest")&&call.name.equals("getInventory")&&call.desc.startsWith("(Lnet/minecraft/core/world/World;III)")){call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="chest";call.desc="(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/player/inventory/container/Container;";continue;}
                    if(call.owner.equals("net/minecraft/core/player/inventory/container/ContainerInventory")&&call.name.equals("damageArmor")&&call.desc.equals("(II)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.desc="(Lnet/minecraft/core/player/inventory/container/ContainerInventory;II)V";continue;}
                    if(call.owner.equals("net/minecraft/core/util/helper/Side")&&Set.of("getOffsetX","getOffsetY","getOffsetZ").contains(call.name)&&call.desc.equals("()I"))call.name="offset"+call.name.substring(call.name.length()-1);

                    if(call.owner.equals("net/minecraft/core/util/phys/AABB")&&call.name.equals("getBoundingBoxFromPool")&&call.desc.equals("(DDDDDD)Lnet/minecraft/core/util/phys/AABB;")){call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="oldBox";call.desc="(DDDDDD)Lorg/joml/primitives/AABBd;";continue;}
                    if(call.owner.equals("net/minecraft/core/util/phys/AABB")&&call.name.equals("setBounds")&&call.desc.equals("(DDDDDD)Lnet/minecraft/core/util/phys/AABB;")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="oldSetBounds";call.desc="(Lorg/joml/primitives/AABBd;DDDDDD)Lorg/joml/primitives/AABBd;";call.itf=false;continue;}

                    if(call.owner.equals("org/lwjgl/opengl/GL11")&&Set.of("glColor4f","glDisable","glEnable","glPushMatrix","glPopMatrix","glTranslatef","glCullFace").contains(call.name)){
                        if(call.name.equals("glCullFace"))call.owner="com/legacybridge/client/LegacyCatalyst1Client";else call.owner="com/legacybridge/gl/LegacyGL11";
                    }
                    if(call.owner.equals("net/minecraft/core/player/gamemode/Gamemode")&&call.name.equals("consumeBlocks")&&call.desc.equals("()Z"))call.name="hasBlockConsumption";
                    if(call.owner.equals("net/minecraft/core/world/type/WorldType")&&call.name.equals("getDayNightCycleLengthTicks")&&call.desc.equals("()I"))call.name="getDayNightCycleTicks";
                    if(call.name.equals("drawStringCenteredNoShadow")||call.name.equals("drawStringNoShadow")){if(call.desc.equals("(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/String;III)V")||call.desc.equals("(Lnet/minecraft/client/render/FontRenderer;Ljava/lang/String;III)V"))call.desc="(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/CharSequence;III)V";}
                    if((call.owner.equals("net/minecraft/client/render/FontRenderer")||call.owner.equals("net/minecraft/client/render/font/FontRenderer"))&&call.name.equals("drawString")&&call.desc.equals("(Ljava/lang/String;III)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/client/LegacyCatalyst1Client";call.desc="(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/String;III)V";call.itf=false;}
                    if(call.owner.equals("net/minecraft/client/gui/GuiTooltip")&&call.name.equals("render")&&call.desc.equals("(Ljava/lang/String;IIII)V"))call.desc="(Ljava/lang/CharSequence;IIII)V";

                    if(call.getOpcode()==INVOKESTATIC&&call.owner.equals("turniplabs/halplibe/helper/EntityHelper$Core")&&call.name.equals("createTileEntity")&&call.desc.equals("(Ljava/lang/Class;Ljava/lang/String;)V")){m.instructions.insertBefore(call,new LdcInsnNode(owner));call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="registerTile";call.desc="(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V";continue;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("spawnParticle")&&call.desc.equals("(Ljava/lang/String;DDDDDD)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyWorldBridge";call.desc="(Lnet/minecraft/core/world/World;Ljava/lang/String;DDDDDD)V";continue;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("playSoundAtEntity")&&call.desc.equals("(Lnet/minecraft/core/entity/Entity;Ljava/lang/String;FF)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="playAtEntity";call.desc="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Entity;Ljava/lang/String;FF)V";continue;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("playSoundEffect")&&call.desc.equals("(Lnet/minecraft/core/sound/SoundType;DDDLjava/lang/String;FF)V")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyCatalyst1NativeApi";call.name="playSound";call.desc="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/sound/SoundCategory;DDDLjava/lang/String;FF)V";continue;}

                    if((tile(call.owner,supers)||call.owner.equals(INV)||call.owner.equals("net/minecraft/core/player/inventory/container/ContainerInventory"))&&INV_NAMES.containsKey(call.name))call.name=INV_NAMES.get(call.name);
                    if(tile(call.owner,supers)&&call.getOpcode()==INVOKESPECIAL&&call.desc.contains("com/mojang/nbt/CompoundTag")){if(call.name.equals("readFromNBT"))call.name="readAdditionalData";if(call.name.equals("writeToNBT"))call.name="writeAdditionalData";}
                    if(menu(call.owner,supers)&&call.desc.endsWith("Ljava/util/List;")){if(call.name.equals("getSlots"))call.name="legacySlots";else if(call.name.equals("getMoveSlots"))call.name="legacyMoveSlots";else if(call.name.equals("getTargetSlots"))call.name="legacyTargetSlots";}
                    if(subtype(call.owner,GUI,supers)&&call.name.equals("drawScreen")&&call.desc.equals("(IIF)V"))call.name="render";
                    if(call.owner.equals(SLOT)&&call.name.equals("getStack")&&call.desc.equals("()Lnet/minecraft/core/item/ItemStack;"))call.name="getItemStack";
                    if(call.owner.equals("net/minecraft/client/render/RenderEngine")&&call.name.equals("getTexture")&&call.desc.equals("(Ljava/lang/String;)I")){call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/client/LegacyCatalyst1Client";call.name="textureId";call.desc="(Lnet/minecraft/client/render/TextureManager;Ljava/lang/String;)I";call.itf=false;}
                    if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockTileEntity"))call.name="getTileEntity";
                    if(call.owner.equals("net/minecraft/core/world/WorldSource")&&call.name.equals("getBlockTileEntity"))call.name="getTileEntity";
                    if((call.owner.equals("net/minecraft/core/util/helper/Side")||call.owner.equals("net/minecraft/core/util/helper/Direction"))&&call.name.equals("getId")&&call.desc.equals("()I")){m.instructions.set(call,new FieldInsnNode(GETFIELD,call.owner,"id","I"));continue;}
                }
            }
        }
        c.methods.addAll(added);ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(new ClassRemapper(writer,new Remapper(){@Override public String map(String n){String direct=ALIASES.get(n);if(direct!=null)return direct;if(n.startsWith(OLD)&&CATALYST.contains(n.substring(OLD.length())))return NOW+n.substring(OLD.length());return n;}}));return writer.toByteArray();
    }
}
