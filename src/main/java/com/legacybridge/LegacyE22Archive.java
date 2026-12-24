package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

                                                                         
                                                                           
                                                                      
final class LegacyE22Archive implements Opcodes {
    private static final String STOCK_CONT="net/minecraft/src/ContainerPlayer",STOCK_GUI="net/minecraft/src/GuiInventory";
    private static final String CONT="LegacyE22ContainerPlayer",GUI="LegacyE22GuiInventory",PLAYER="net/minecraft/core/entity/player/Player";
    static String name(String raw){return switch(raw){case "aa.class"->CONT+".class";case "ue.class"->GUI+".class";default->raw;};}
    private static int integer(AbstractInsnNode n){
        if(n instanceof IntInsnNode i&&(i.getOpcode()==BIPUSH||i.getOpcode()==SIPUSH))return i.operand;
        if(n instanceof LdcInsnNode i&&i.cst instanceof Integer x)return x;
        if(n!=null&&n.getOpcode()>=ICONST_0&&n.getOpcode()<=ICONST_5)return n.getOpcode()-ICONST_0;
        return -1;
    }
    private static boolean stockAllocation(String c,int raw){
        return switch(c){
            case "E22_ItemArmorHS"->raw>=42&&raw<=61;
            case "E22_ItemArrow"->raw==6;
            case "E22_ItemAmmo"->raw==83;
            case "RC_ItemBow"->raw==5;
            case "RC_ItemBrick"->raw==80;
            case "RC_ItemSnowball"->raw==76;
            case "RC_ItemEgg"->raw==88;
            case "RC_ItemSlimeBall"->raw==85;
            case "RC_ItemFlint"->raw==62;
            case "RC_ItemClay"->raw==81;
            default->false;
        };
    }
    static byte[] transform(byte[] bytes){
        ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);
        for(MethodNode m:n.methods)for(AbstractInsnNode insn:m.instructions.toArray()){
                                                                             
                                                                            
                                                                               
            if((n.name.equals("mod_2by2")||n.name.equals("mod_Rangecraft"))&&insn instanceof TypeInsnNode alloc&&alloc.getOpcode()==NEW){
                AbstractInsnNode d=alloc.getNext();while(d!=null&&d.getOpcode()<0)d=d.getNext();
                AbstractInsnNode value=d==null?null:d.getNext();while(value!=null&&value.getOpcode()<0)value=value.getNext();
                int raw=integer(value);
                if(d!=null&&d.getOpcode()==DUP&&stockAllocation(alloc.desc,raw))m.instructions.set(value,new LdcInsnNode(raw+256));
            }
            if(insn instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.desc.equals("L"+STOCK_CONT+";")&&f.owner.startsWith("net/minecraft/")&& !f.owner.equals(STOCK_GUI)&&!f.owner.equals(STOCK_CONT)){
                                                                           
                                                                            
                if(f.owner.contains("/entity/player/")||f.owner.endsWith("/Player")){
                    InsnList r=new InsnList();r.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyE22Compat","container","(L"+PLAYER+";)Lnet/minecraft/src/Container;",false));r.add(new TypeInsnNode(CHECKCAST,CONT));m.instructions.insertBefore(f,r);m.instructions.remove(f);
                }
            }
            if(insn instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/src/SlotArmor")&&call.name.equals("<init>"))call.desc=call.desc.replace("L"+STOCK_CONT+";","Lnet/minecraft/src/Container;");
        }
        if(n.name.equals("E22_WorldGenTreesSmall")||n.name.equals("E22_WorldGenTaigaSmall"))for(MethodNode m:n.methods)if(m.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z")){
                                                                          
                                                                            
                                                                              
            for(AbstractInsnNode insn:m.instructions.toArray())if(integer(insn)==128){InsnList r=new InsnList();r.add(new VarInsnNode(ALOAD,1));r.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(insn,r);m.instructions.remove(insn);}
        }
        if(n.name.equals("E22_ItemGrenadeLit"))for(MethodNode m:n.methods)if(m.name.equals("getGrenadeInSlot")&&m.desc.startsWith("(Lnet/minecraft/core/entity/player/Player;ILnet/minecraft/src/ItemStack;)L")){
            String result=Type.getReturnType(m.desc).getInternalName();m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ILOAD,2));m.instructions.add(new VarInsnNode(ALOAD,3));m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyE22Compat","liveGrenade","(Lnet/minecraft/core/entity/player/Player;ILnet/minecraft/src/ItemStack;)Ljava/lang/Object;",false));m.instructions.add(new TypeInsnNode(CHECKCAST,result));m.instructions.add(new InsnNode(ARETURN));
        }
        if(n.name.equals("E22_Utils"))for(MethodNode m:n.methods)if(m.name.equals("AttackEntityFrom")&&m.desc.equals("(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/entity/Mob;IFZ)Z")){
                                                                         
                                                                                 
            m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ILOAD,2));m.instructions.add(new VarInsnNode(FLOAD,3));m.instructions.add(new VarInsnNode(ILOAD,4));m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyE22Compat","attack",m.desc,false));m.instructions.add(new InsnNode(IRETURN));
        }
        if(n.name.equals("EI_GuiIngame"))for(MethodNode m:n.methods){
                                                                          
                                                                                 
            if(m.name.equals("renderGameOverlayPre"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.name.equals("drawTexturedModalRect")&&c.desc.equals("(IIIIII)V")){
                InsnList pops=new InsnList();for(int i=0;i<7;i++)pops.add(new InsnNode(POP));m.instructions.insertBefore(c,pops);m.instructions.remove(c);
            }
            if(m.name.equals("renderGameOverlayPost")){m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new InsnNode(RETURN));}
        }
        if(n.name.equals("E22_BlockGrill"))for(MethodNode m:n.methods)if(m.name.equals("closeGUI"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.owner.equals(PLAYER)&&c.name.equals("closeScreen")&&c.desc.equals("()V")){
            m.instructions.set(c,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyE22Compat","closeGrillScreen","(L"+PLAYER+";)V",false));
        }
        if(n.name.equals("E22_TileEntityGrill"))for(MethodNode m:n.methods)if(m.name.equals("canSmelt"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof TypeInsnNode c&&c.getOpcode()==INSTANCEOF&&c.desc.endsWith("/ItemFood")){
            m.instructions.set(c,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyE22Compat","isFood","(Ljava/lang/Object;)Z",false));
        }
        if(n.name.equals("E22_TileEntityDirMarkRenderer"))for(MethodNode m:n.methods)if(m.name.equals("loadTexture")&&m.desc.equals("(Ljava/lang/String;)V")){
                                                                           
                                                                             
                                                                         
            m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(ALOAD,1));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEntityBridge","bindModTexture","(Ljava/lang/String;)V",false));m.instructions.add(new InsnNode(RETURN));
        }
        if(n.name.equals(STOCK_GUI))for(MethodNode m:n.methods)if(m.name.equals("drawGuiContainerBackgroundLayer")&&m.desc.equals("(F)V")){
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.owner.equals(STOCK_CONT)&&c.name.equals("drawGuiBackgroundLayer")){
                                                                               
                                                                           
                for(AbstractInsnNode cut=c.getNext();cut!=null;){AbstractInsnNode next=cut.getNext();m.instructions.remove(cut);cut=next;}
                m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(FLOAD,1));m.instructions.add(new VarInsnNode(ILOAD,3));m.instructions.add(new VarInsnNode(ILOAD,4));
                m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new FieldInsnNode(GETFIELD,STOCK_GUI,"xSize_lo","F"));m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new FieldInsnNode(GETFIELD,STOCK_GUI,"ySize_lo","F"));
                m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/client/LegacyE22PlayerPreview","render","(Lnet/minecraft/src/GuiContainer;FIIF F)V".replace(" ",""),false));m.instructions.add(new InsnNode(RETURN));m.localVariables=null;m.tryCatchBlocks.clear();break;
            }
        }
        ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        n.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return switch(n){case STOCK_CONT->CONT;case STOCK_GUI->GUI;default->n;};}}));
        return w.toByteArray();
    }
}
