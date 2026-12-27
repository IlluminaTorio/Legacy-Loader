package com.legacybridge.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

final class LegacyRendererAbi73 {
    private static final String ITEM_MODEL="net/minecraft/client/render/item/model/ItemModelStandard";
    private static final String POSES="com/legacybridge/client/LegacyItemModelPoses73";
    private static final String ENTITY_RENDERER="net/minecraft/client/render/entity/EntityRenderer";
    private static final String SHADOW="com/legacybridge/client/LegacyRendererShadowAccess73";
    private static final String SLIME="net/minecraft/client/render/entity/MobRendererSlime";
    private static final String SLIME_MODEL="net/minecraft/client/render/model/ModelSlime";
    private static final String SLIME_COMPAT="com/legacybridge/client/LegacyStandardSlimeRenderer73";
    private static final String TILE_RENDERER="net/minecraft/client/render/tileentity/TileEntityRenderer";
    private static final String TILE_DISPATCHER="net/minecraft/client/render/TileEntityRenderDispatcher";
    private static final String TILE_ACCESS="com/legacybridge/client/LegacyTileRendererAccess73";
    private static final String ENTITY_DISPATCHER="net/minecraft/client/render/EntityRendererDispatcher";
    private static final String OLD_ENTITY_DISPATCHER="net/minecraft/client/render/EntityRenderDispatcher";
    private static final String FLAG_RENDERER="net/minecraft/client/render/tileentity/TileEntityRendererFlag";
    private static final String FLAG="net/minecraft/core/block/entity/TileEntityFlag";
    private static final String TESS="net/minecraft/client/render/tessellator/TessellatorGeneral";
    private static final String OLD_TESS="net/minecraft/client/render/tessellator/Tessellator";
    private static final String DIRECT_GL="com/legacybridge/client/LegacyDirectRenderer73";
    private static final String SCREEN="net/minecraft/client/gui/Screen";
    private static final String OLD_FONT="net/minecraft/client/render/Font";
    private static final String FONT="net/minecraft/client/render/font/Font";
    private static final String FONT_RENDERER="Lnet/minecraft/client/render/font/FontRenderer;";
    private static final String FONT_ACCESS="com/legacybridge/client/LegacyFontApi73";
    private static final String GL="com/legacybridge/gl/LegacyGL11";
    private static final String ENTITY="net/minecraft/core/entity/Entity";
    private static final String MOB="net/minecraft/core/entity/Mob";
    private static final String NAMESPACE="Lnet/minecraft/core/util/collection/NamespaceID;";
    private static final String MOB_TEXTURE_ACCESS="com/legacybridge/client/LegacyMobTextureAccess73";
    private static final String ATLAS="net/minecraft/client/render/texture/stitcher/AtlasStitcher";
    private static final String BLOCK_MODEL="net/minecraft/client/render/block/model/BlockModel";
    private static final String STANDARD_BLOCK_MODEL="net/minecraft/client/render/block/model/BlockModelStandard";
    private static final String NATIVE_RENDER="com/legacybridge/client/LegacyNativeRenderer73";
    private static final String ENTITY_ITEM="net/minecraft/core/entity/EntityItem";
    private static final String ITEM_PREVIEW="com/legacybridge/client/LegacySyntheticItemPreview73";
    private static final String HALP="com/legacybridge/bridge/Halplibe53Bridge";
    private static final int FULL=1,ROTATE=2,SHADOW_FIELD=4,TILE_SETTER=8,ENTITY_SETTER=16,ENTITY_LIGHT=32,MOB_TEXTURE=64,TILE_LOAD=128,SCREEN_FONT=256;
    private static final java.util.Set<String> GL_API=legacyGlMethods();
    private static java.util.Set<String> legacyGlMethods(){
        try(var in=LegacyRendererAbi73.class.getResourceAsStream("/"+GL+".class")){
            if(in==null)return java.util.Set.of();ClassNode node=new ClassNode();
            new ClassReader(in).accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            java.util.Set<String> names=new java.util.HashSet<>();
            for(MethodNode m:node.methods)if((m.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC)&&m.name.startsWith("gl"))names.add(m.name+m.desc);
            return java.util.Set.copyOf(names);
        }catch(Exception|LinkageError bad){return java.util.Set.of();}
    }
    private static final ConcurrentHashMap<String,Integer> members=new ConcurrentHashMap<>();
    static void registerSourceClass(ClassNode cn){members.put(cn.name,memberFlags(cn));}
    private static int memberFlags(ClassNode cn){
        int f=0;for(MethodNode m:cn.methods){
            if(m.desc.equals("()L"+ITEM_MODEL+";")){
                if(m.name.equals("setFull3D"))f|=FULL;
                else if(m.name.equals("setRotateWhenRendering"))f|=ROTATE;
            }else if(m.name.equals("setRenderDispatcher")&&m.desc.equals("(L"+TILE_DISPATCHER+";)V"))f|=TILE_SETTER;
            else if(m.name.equals("init")&&(m.desc.equals("(L"+ENTITY_DISPATCHER+";)V")||m.desc.equals("(L"+OLD_ENTITY_DISPATCHER+";)V")))f|=ENTITY_SETTER;
            else if(m.name.equals("getLightmapCoord")&&m.desc.equals("(F)I"))f|=ENTITY_LIGHT;
            else if(m.name.equals("loadTexture")&&m.desc.equals("(Ljava/lang/String;)V"))f|=TILE_LOAD;
        }
        for(FieldNode field:cn.fields){if(field.name.equals("shadowSize")&&field.desc.equals("F"))f|=SHADOW_FIELD;else if(field.name.equals("textureIdentifier")&&field.desc.equals(NAMESPACE))f|=MOB_TEXTURE;else if(field.name.equals("font")&&(field.desc.equals("L"+FONT+";")||field.desc.equals("L"+OLD_FONT+";")))f|=SCREEN_FONT;}
        return f;
    }
    private static Integer declared(String owner){
        Integer known=members.get(owner);if(known!=null)return known;
        try{byte[] bytes=LegacyBTA73Bridge.readEngineClass(owner);if(bytes==null)return null;ClassNode node=new ClassNode();
            new ClassReader(bytes).accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            int flags=memberFlags(node);members.putIfAbsent(owner,flags);return flags;
        }catch(Throwable ignored){return null;}
    }
    private static boolean inherits(String owner,String base,int flag){
        for(String ancestor:MixinRemap73.engineAncestors(owner)){
            if(ancestor.equals(base))return true;
            Integer declared=declared(ancestor);if(declared==null||(declared&flag)!=0)return false;
        }
        return false;
    }
    private static final String MODEL_BASE="Lnet/minecraft/client/render/model/ModelBase;";
    private LegacyRendererAbi73(){}
    static boolean adapt(ClassNode owner,MethodNode method){
        boolean changed=false;
        var rendererAncestors=MixinRemap73.engineAncestors(owner.superName);
        boolean legacyEntityRenderer=rendererAncestors.contains(ENTITY_RENDERER)||rendererAncestors.contains(TILE_RENDERER);
        boolean legacyScreen=rendererAncestors.contains(SCREEN);
        String heldDescriptor="(Lnet/minecraft/client/render/ItemRenderer;Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/item/ItemStack;)V";
        boolean authoredHeld=rendererAncestors.contains(ITEM_MODEL)&&method.desc.equals(heldDescriptor)
                &&(method.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC|Opcodes.ACC_ABSTRACT))==Opcodes.ACC_PUBLIC
                &&(method.name.equals("heldTransformFirstPerson")||method.name.equals("heldTransformThirdPerson"))
                &&safeAuthoredHeld(method);
        String held="com/legacybridge/client/LegacyHeldItemPose73";
        String marker=held+(method.name.equals("heldTransformFirstPerson")?"$AuthoredFirst":"$AuthoredThird");
        if(authoredHeld&&!owner.interfaces.contains(marker)){owner.interfaces.add(marker);changed=true;}
        for(AbstractInsnNode insn:method.instructions.toArray()){
            if(insn instanceof MethodInsnNode call){
                if(authoredHeld&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("org/lwjgl/opengl/GL11")
                        &&((call.name.equals("glTranslatef")||call.name.equals("glScalef"))&&call.desc.equals("(FFF)V")
                        ||call.name.equals("glRotatef")&&call.desc.equals("(FFFF)V"))){
                    call.owner=held;changed=true;
                }else if(legacyEntityRenderer&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals(BLOCK_MODEL)&&call.name.equals("setRenderBlocks")&&(call.desc.equals("(Lnet/minecraft/client/render/block/model/RenderBlocks;)V")||call.desc.equals("(Lnet/minecraft/client/render/RenderBlocks;)V"))
                        &&prev(call) instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETFIELD&&field.owner.equals("net/minecraft/client/render/ItemRenderer")&&field.name.equals("renderBlocksInstance")&&(field.desc.equals("Lnet/minecraft/client/render/block/model/RenderBlocks;")||field.desc.equals("Lnet/minecraft/client/render/RenderBlocks;"))){
                    method.instructions.set(field,new InsnNode(Opcodes.POP));method.instructions.remove(call);changed=true;
                }else if(legacyEntityRenderer&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("net/minecraft/client/render/item/model/ItemModel")&&call.name.equals("renderAsItemEntity")
                        &&(call.desc.equals("(L"+TESS+";L"+ENTITY+";Ljava/util/Random;Lnet/minecraft/core/item/ItemStack;IFFF)V")||call.desc.equals("(L"+OLD_TESS+";L"+ENTITY+";Ljava/util/Random;Lnet/minecraft/core/item/ItemStack;IFFF)V"))){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=NATIVE_RENDER;call.name="renderAsItemEntity";call.desc="(Lnet/minecraft/client/render/item/model/ItemModel;L"+TESS+";L"+ENTITY+";Ljava/util/Random;Lnet/minecraft/core/item/ItemStack;IFFF)V";call.itf=false;changed=true;
                }else if((legacyEntityRenderer||legacyScreen)&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("org/lwjgl/opengl/GL11")&&GL_API.contains(call.name+call.desc)){
                    call.owner=GL;
                    if(!owner.interfaces.contains(DIRECT_GL))owner.interfaces.add(DIRECT_GL);
                    changed=true;
                }else if((legacyScreen||legacyEntityRenderer)&&(call.owner.equals(FONT)||call.owner.equals(OLD_FONT))){
                    String fn=null,desc=call.desc;
                    if(call.name.equals("getStringWidth")&&desc.equals("(Ljava/lang/String;)I"))fn="width";
                    else if(call.name.equals("drawString")&&desc.equals("(Ljava/lang/String;IIIZ)I"))fn="draw";
                    else if(call.name.equals("drawString")&&desc.equals("(Ljava/lang/String;III)V"))fn="plain";
                    else if(call.name.equals("drawStringWithShadow")&&desc.equals("(Ljava/lang/String;III)V"))fn="shadow";
                    if(fn!=null){call.setOpcode(Opcodes.INVOKESTATIC);call.owner=FONT_ACCESS;call.name=fn;call.desc="("+FONT_RENDERER+desc.substring(1);call.itf=false;changed=true;}
                }else if((call.getOpcode()==Opcodes.INVOKEVIRTUAL||call.getOpcode()==Opcodes.INVOKESPECIAL)&&call.name.equals("loadTexture")&&call.desc.equals("(Ljava/lang/String;)V")&&inherits(call.owner,TILE_RENDERER,TILE_LOAD)){
                    call.name="bindTexture";changed=true;
                 }else if(legacyEntityRenderer&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(ENTITY_ITEM)&&call.name.equals("<init>")
                        &&call.desc.equals("(Lnet/minecraft/core/world/World;)V")){
                    AbstractInsnNode value=prev(call),dup=prev(value),alloc=prev(dup);
                    if(value!=null&&value.getOpcode()==Opcodes.ACONST_NULL&&dup!=null&&dup.getOpcode()==Opcodes.DUP
                            &&alloc instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.NEW&&type.desc.equals(ENTITY_ITEM)){
                        type.desc=ITEM_PREVIEW;call.owner=ITEM_PREVIEW;changed=true;
                    }
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals(ATLAS)&&call.name.equals("bind")&&call.desc.equals("()Z")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=NATIVE_RENDER;call.name="bindAtlas";call.desc="(L"+ATLAS+";)Z";call.itf=false;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&(call.owner.equals(BLOCK_MODEL)||call.owner.equals(STANDARD_BLOCK_MODEL))&&call.name.equals("renderBlockOnInventory")
                        &&(call.desc.equals("(L"+OLD_TESS+";IFLjava/lang/Integer;)V")||call.desc.equals("(L"+TESS+";IFLjava/lang/Integer;)V")
                        ||call.desc.equals("(L"+OLD_TESS+";IFFLjava/lang/Integer;)V")||call.desc.equals("(L"+TESS+";IFFLjava/lang/Integer;)V"))){
                    boolean alpha=call.desc.contains(";IFF");call.setOpcode(Opcodes.INVOKESTATIC);call.owner=NATIVE_RENDER;call.name="renderBlockOnInventory";
                    call.desc="(L"+BLOCK_MODEL+";L"+TESS+";"+(alpha?"IFF":"IF")+"Ljava/lang/Integer;)V";call.itf=false;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals(STANDARD_BLOCK_MODEL)&&call.name.equals("renderBlockWithBounds")
                        &&(call.desc.equals("(L"+TESS+";Lorg/joml/primitives/AABBd;IFFLjava/lang/Integer;)V")||call.desc.equals("(L"+OLD_TESS+";Lnet/minecraft/core/util/phys/AABB;IFFLjava/lang/Integer;)V"))){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=NATIVE_RENDER;call.name="renderBlockWithBounds";
                    call.desc="(L"+STANDARD_BLOCK_MODEL+";L"+TESS+";Lorg/joml/primitives/AABBd;IFFLjava/lang/Integer;)V";call.itf=false;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.name.equals("getLightmapCoord")&&call.desc.equals("(F)I")&&inherits(call.owner,ENTITY,ENTITY_LIGHT)){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=HALP;call.name="entityLightmapCoord73";call.desc="(L"+ENTITY+";F)I";call.itf=false;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.desc.equals("()L"+ITEM_MODEL+";")
                        &&(call.name.equals("setFull3D")||call.name.equals("setRotateWhenRendering"))
                        &&inherits(call.owner,ITEM_MODEL,call.name.equals("setFull3D")?FULL:ROTATE)){
                    String name=call.name.equals("setFull3D")?"legacyFull3D":"legacyRotate";
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=POSES;call.name=name;call.desc="(L"+ITEM_MODEL+";)L"+ITEM_MODEL+";";call.itf=false;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.name.equals("setRenderDispatcher")
                        &&call.desc.equals("(L"+TILE_DISPATCHER+";)V")&&inherits(call.owner,TILE_RENDERER,TILE_SETTER)){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=TILE_ACCESS;call.name="setDispatcher";
                    call.desc="(L"+TILE_RENDERER+";L"+TILE_DISPATCHER+";)V";call.itf=true;changed=true;
                }else if((call.getOpcode()==Opcodes.INVOKEVIRTUAL||call.getOpcode()==Opcodes.INVOKESPECIAL)&&call.name.equals("init")
                        &&(call.desc.equals("(L"+ENTITY_DISPATCHER+";)V")||call.desc.equals("(L"+OLD_ENTITY_DISPATCHER+";)V"))
                        &&inherits(call.owner,ENTITY_RENDERER,ENTITY_SETTER)){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=SHADOW;call.name="setDispatcher";
                    call.desc="(L"+ENTITY_RENDERER+";L"+ENTITY_DISPATCHER+";)V";call.itf=true;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals(FLAG_RENDERER)&&call.name.equals("doRender")
                        &&call.desc.equals("(L"+FLAG+";DDDFZFF)V")){
                    int tessLocal=tessellatorParameter(method);
                    if(tessLocal>=0)method.instructions.insertBefore(call,new VarInsnNode(Opcodes.ALOAD,tessLocal));
                    else method.instructions.insertBefore(call,new MethodInsnNode(Opcodes.INVOKESTATIC,NATIVE_RENDER,"currentTessellator","()L"+TESS+";",false));
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=TILE_ACCESS;call.name="renderFlag";
                    call.desc="(L"+FLAG_RENDERER+";L"+FLAG+";DDDFZFFL"+TESS+";)V";call.itf=true;changed=true;
                }else if(call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(SLIME)&&call.name.equals("<init>")
                        &&call.desc.equals("("+MODEL_BASE+MODEL_BASE+"F)V")){
                    if(standardSlime(method,call))changed=true;
                }
             }else if(legacyScreen&&insn instanceof FieldInsnNode screenFont&&screenFont.getOpcode()==Opcodes.GETFIELD&&screenFont.name.equals("font")
                    &&(screenFont.desc.equals("L"+FONT+";")||screenFont.desc.equals("L"+OLD_FONT+";"))&&inherits(screenFont.owner,SCREEN,SCREEN_FONT)){
                screenFont.owner=SCREEN;screenFont.name="fontRenderer";screenFont.desc=FONT_RENDERER;changed=true;
            }else if((legacyScreen||legacyEntityRenderer)&&insn instanceof FieldInsnNode fontField&&fontField.getOpcode()==Opcodes.GETFIELD&&fontField.owner.equals("net/minecraft/client/Minecraft")&&fontField.name.equals("font")
                    &&(fontField.desc.equals("L"+FONT+";")||fontField.desc.equals("L"+OLD_FONT+";"))){
                fontField.desc=FONT_RENDERER;changed=true;
            }else if((legacyScreen||legacyEntityRenderer)&&insn instanceof FieldInsnNode fontHeight&&fontHeight.getOpcode()==Opcodes.GETFIELD&&fontHeight.name.equals("fontHeight")&&fontHeight.desc.equals("I")&&(fontHeight.owner.equals(FONT)||fontHeight.owner.equals(OLD_FONT))){
                method.instructions.set(fontHeight,new MethodInsnNode(Opcodes.INVOKESTATIC,FONT_ACCESS,"height","("+FONT_RENDERER+")I",false));changed=true;
            }else if(insn instanceof FieldInsnNode sharedBlocks&&sharedBlocks.getOpcode()==Opcodes.GETSTATIC&&sharedBlocks.name.equals("renderBlocks")
                    &&(sharedBlocks.owner.equals(BLOCK_MODEL)||sharedBlocks.owner.equals(STANDARD_BLOCK_MODEL))
                    &&(sharedBlocks.desc.equals("Lnet/minecraft/client/render/block/model/RenderBlocks;")||sharedBlocks.desc.equals("Lnet/minecraft/client/render/RenderBlocks;"))){
                method.instructions.set(sharedBlocks,new MethodInsnNode(Opcodes.INVOKESTATIC,NATIVE_RENDER,"sharedRenderBlocks","()Lnet/minecraft/client/render/block/model/RenderBlocks;",false));changed=true;
            }else if(insn instanceof FieldInsnNode globalTess&&globalTess.getOpcode()==Opcodes.GETSTATIC&&globalTess.name.equals("instance")
                    &&((globalTess.owner.equals(TESS)&&globalTess.desc.equals("L"+TESS+";"))||(globalTess.owner.equals(OLD_TESS)&&globalTess.desc.equals("L"+OLD_TESS+";")))){
                method.instructions.set(globalTess,new MethodInsnNode(Opcodes.INVOKESTATIC,NATIVE_RENDER,"currentTessellator","()L"+TESS+";",false));changed=true;
            }else if(insn instanceof FieldInsnNode tex&&tex.getOpcode()==Opcodes.PUTFIELD&&tex.name.equals("textureIdentifier")&&tex.desc.equals(NAMESPACE)&&inherits(tex.owner,MOB,MOB_TEXTURE)){
                method.instructions.set(tex,new MethodInsnNode(Opcodes.INVOKESTATIC,MOB_TEXTURE_ACCESS,"assignTexture","(L"+MOB+";"+NAMESPACE+")V",true));changed=true;
            }else if(insn instanceof FieldInsnNode field&&field.name.equals("shadowSize")&&field.desc.equals("F")
                    &&(field.getOpcode()==Opcodes.PUTFIELD||field.getOpcode()==Opcodes.GETFIELD)){
                if(inherits(field.owner,ENTITY_RENDERER,SHADOW_FIELD)){boolean write=field.getOpcode()==Opcodes.PUTFIELD;
                    method.instructions.set(field,new MethodInsnNode(Opcodes.INVOKESTATIC,SHADOW,write?"writeShadow":"readShadow",
                         write?"(L"+ENTITY_RENDERER+";F)V":"(L"+ENTITY_RENDERER+";)F",true));changed=true;}
            }
        }
        return changed;
    }
    private static boolean safeAuthoredHeld(MethodNode method){
        boolean transform=false;
        for(AbstractInsnNode op:method.instructions.toArray()){
            int opcode=op.getOpcode();
            if(op instanceof MethodInsnNode call){
                if(opcode==Opcodes.INVOKESTATIC&&call.owner.equals("org/lwjgl/opengl/GL11")&&
                        ((call.name.equals("glTranslatef")||call.name.equals("glScalef"))&&call.desc.equals("(FFF)V")
                        ||call.name.equals("glRotatef")&&call.desc.equals("(FFFF)V"))){
                    transform=true;
                }else if(opcode!=Opcodes.INVOKEINTERFACE||!call.desc.equals("()Z")
                        ||!call.name.matches("(?:.*\\$)?(?:get|is|has)[A-Z].*"))return false;
            }else if(opcode==Opcodes.PUTFIELD||opcode==Opcodes.PUTSTATIC||opcode==Opcodes.NEW||
                    opcode==Opcodes.MONITORENTER||opcode==Opcodes.MONITOREXIT||opcode==Opcodes.INVOKEDYNAMIC)return false;
        }
        return transform;
    }
    private static int tessellatorParameter(MethodNode method){
        int slot=(method.access&Opcodes.ACC_STATIC)!=0?0:1;
        for(Type t:Type.getArgumentTypes(method.desc)){
            if(t.getSort()==Type.OBJECT&&(t.getInternalName().equals(TESS)||t.getInternalName().equals(OLD_TESS)))return slot;
            slot+=t.getSize();
        }
        return -1;
    }
    private static AbstractInsnNode prev(AbstractInsnNode v){if(v==null)return null;do{v=v.getPrevious();}while(v!=null&&v.getOpcode()<0);return v;}
    private static boolean standardSlime(MethodNode m,MethodInsnNode ctor){



        AbstractInsnNode f=prev(ctor);if(!(f instanceof LdcInsnNode x&&x.cst instanceof Float)
                &&(f==null||f.getOpcode()<Opcodes.FCONST_0||f.getOpcode()>Opcodes.FCONST_2))return false;
        ArrayList<AbstractInsnNode> remove=new ArrayList<>(8);AbstractInsnNode n=prev(f);
        for(int variant:new int[]{0,16}){
            if(!(n instanceof MethodInsnNode init)||init.getOpcode()!=Opcodes.INVOKESPECIAL||!init.owner.equals(SLIME_MODEL)||!init.name.equals("<init>")||!init.desc.equals("(I)V"))return false;
            remove.add(n);n=prev(n);
            if(!integer(n,variant))return false;remove.add(n);n=prev(n);
            if(n==null||n.getOpcode()!=Opcodes.DUP)return false;remove.add(n);n=prev(n);
            if(!(n instanceof TypeInsnNode type)||type.getOpcode()!=Opcodes.NEW||!type.desc.equals(SLIME_MODEL))return false;
            remove.add(n);n=prev(n);
        }
        if(n==null||n.getOpcode()!=Opcodes.DUP)return false;n=prev(n);
        if(!(n instanceof TypeInsnNode alloc)||alloc.getOpcode()!=Opcodes.NEW||!alloc.desc.equals(SLIME))return false;
        for(AbstractInsnNode q:remove)m.instructions.remove(q);
        alloc.desc=SLIME_COMPAT;ctor.owner=SLIME_COMPAT;ctor.desc="(F)V";return true;
    }
    private static boolean integer(AbstractInsnNode n,int value){
        return n!=null&&((value>=-1&&value<=5&&n.getOpcode()==Opcodes.ICONST_0+value)
                ||(n instanceof IntInsnNode i&&(i.getOpcode()==Opcodes.BIPUSH||i.getOpcode()==Opcodes.SIPUSH)&&i.operand==value)
                ||(n instanceof LdcInsnNode l&&l.cst instanceof Integer i&&i==value));
    }
}
