package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                            
public final class LegacyAetherBossRemap{
    private LegacyAetherBossRemap(){}
    public static byte[] remap(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);String name=reader.getClassName();
        if(name.equals("mod_Aether")||name.equals("mod_AetherExtended")||name.equals("AetherPoison"))return hudPhase(reader,bytes);
        if(name.equals("TileEntityEnchanter"))return enchanter(reader,bytes);
        if(name.equals("BlockIcestone"))return icestone(reader,bytes);
        if(name.equals("EntityAerwhale"))return livingMax(vectorLookup(reader,bytes),20,"courseChangeCooldown");
        if(name.equals("EntitySwet"))return livingMax(bytes,25,"textureNum");
        if(name.equals("EntityAechorPlant"))return livingMax(bytes,0,"size");
        if(name.equals("EntityMoa"))return livingMax(bytes,40,"baby");
        if(name.equals("EntityMimic"))return livingMax(bytes,40,"mouth");
        if(name.equals("EntityFireMinion"))return livingMax(bytes,40,"");
        if(name.equals("EntityAerbunny"))return livingMax(bytes,6,"mate");
        int max;
        switch(name){case "EntitySlider":max=500;break;case "EntityValkyrie":max=500;break;case "EntityFireMonster":max=50;break;default:return bytes;}
        ClassNode node=new ClassNode();reader.accept(node,0);
                                                                             
                                                                            
        boolean expected=node.methods.stream().anyMatch(m->m.name.equals("getBossMaxHP")&&m.desc.equals("()I"))||
                node.fields.stream().anyMatch(f->(f.name.equals("dungeonX")||name.equals("EntityFireMonster")&&f.name.equals("flameCount"))&&f.desc.equals("I"));
        if(!expected)return bytes;
        boolean changed=false;
        if(name.equals("EntitySlider")){
            for(MethodNode method:node.methods)if(method.name.equals("attackEntityFrom")&&method.desc.equals("(Lnet/minecraft/core/entity/Entity;I)Z")){
                for(AbstractInsnNode insn:method.instructions.toArray()){
                    if(insn instanceof TypeInsnNode cast&&cast.desc.equals("Tool")){
                        if(cast.getOpcode()==Opcodes.INSTANCEOF){
                            method.instructions.set(cast,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/src/LegacySapiToolBridge","isTool","(Ljava/lang/Object;)Z",false));
                            changed=true;
                        }else if(cast.getOpcode()==Opcodes.CHECKCAST){
                            cast.desc="java/lang/Object";changed=true;
                        }
                    }else if(insn instanceof MethodInsnNode call&&call.owner.equals("Tool")&&call.name.equals("canHarvest")&&call.desc.equals("(Lnet/minecraft/src/Block;)Z")){
                        method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/src/LegacySapiToolBridge","canHarvest","(Ljava/lang/Object;Lnet/minecraft/src/Block;)Z",false));
                        changed=true;
                    }else if(insn instanceof FrameNode frame){
                        if(frame.local!=null)java.util.Collections.replaceAll(frame.local,"Tool","java/lang/Object");
                        if(frame.stack!=null)java.util.Collections.replaceAll(frame.stack,"Tool","java/lang/Object");
                    }
                }
            }
        }
                                                                       
        if(node.methods.stream().noneMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I"))){
            MethodNode method=new MethodNode(Opcodes.ACC_PUBLIC,"getMaxHealth","()I",null,null);
            if(name.equals("EntityValkyrie")){
                                                                              
                                                                                    
                if(node.fields.stream().noneMatch(f->f.name.equals("boss")&&f.desc.equals("Z")))return bytes;
                LabelNode ordinary=new LabelNode();
                method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
                method.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,name,"boss","Z"));
                method.instructions.add(new JumpInsnNode(Opcodes.IFEQ,ordinary));
                method.instructions.add(new LdcInsnNode(500));method.instructions.add(new InsnNode(Opcodes.IRETURN));
                method.instructions.add(ordinary);
                method.instructions.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));
                method.instructions.add(new LdcInsnNode(50));method.instructions.add(new InsnNode(Opcodes.IRETURN));
            }else{
                method.instructions.add(new LdcInsnNode(max));method.instructions.add(new InsnNode(Opcodes.IRETURN));
            }
            node.methods.add(method);changed=true;
        }
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
                                                                          
                                                                          
                                                                        
                                                                      
    private static byte[] hudPhase(ClassReader reader,byte[] bytes){
        String owner=reader.getClassName();
        ClassNode node=new ClassNode();reader.accept(node,0);int edits=0;
        String hud="com/legacybridge/client/LegacyAetherHud";
        for(MethodNode m:node.methods){
            if(owner.equals("mod_Aether")&&m.name.equals("OnTickInGame")){
                m.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"beginTick","()V",false));edits++;
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.desc.equals("()V")&&
                    java.util.Set.of("renderHearts","renderJumps","renderBossHP").contains(c.name)){
                    m.instructions.set(c,new InsnNode(Opcodes.POP));edits++;
                }
            }
            if(owner.equals("mod_AetherExtended")&&m.name.equals("OnTickInGame")){
                m.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"beginExtendedTick","()V",false));edits++;
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.desc.equals("()V")){
                    if(c.name.equals("renderJumps")){m.instructions.set(c,new InsnNode(Opcodes.POP));edits++;}
                    else if(c.name.equals("renderBossHearts")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"markExtendedBoss","(Ljava/lang/Object;)V",false));edits++;}
                }
            }
            if((owner.equals("mod_Aether")&&(m.name.equals("renderHearts")||m.name.equals("renderJumps")))||
                (owner.equals("mod_AetherExtended")&&m.name.equals("renderJumps"))){
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.name.equals("drawTexturedModalRect")&&c.desc.equals("(IIIIII)V")){
                    m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"drawMountSafeRect","(Ljava/lang/Object;IIIIII)V",false));edits++;
                }
            }
            if((owner.equals("mod_Aether")&&m.name.equals("renderBossHP"))||
                (owner.equals("mod_AetherExtended")&&m.name.equals("renderBossHearts"))){
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.name.equals("drawTexturedModalRect")&&c.desc.equals("(IIIIII)V")){
                    m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"drawBossSafeRect","(Ljava/lang/Object;IIIIII)V",false));edits++;
                }
            }
            if(owner.equals("mod_Aether")&&m.name.equals("repShieldUpdate")){
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.name.equals("renderShieldEffect")&&c.desc.equals("(Lnet/minecraft/client/Minecraft;)V")){
                    m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,hud,"markShield","(Ljava/lang/Object;Lnet/minecraft/client/Minecraft;)V",false));edits++;
                }
            }
            if(owner.equals("AetherPoison")&&m.name.equals("tickRender")){
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.owner.equals(owner)){
                    if(c.name.equals("displayCureEffect")&&c.desc.equals("()V")){m.instructions.set(c,new InsnNode(Opcodes.NOP));edits++;}
                    else if(c.name.equals("displayPoisonEffect")&&c.desc.equals("(I)V")){m.instructions.set(c,new InsnNode(Opcodes.POP));edits++;}
                }
            }
        }
        if(edits==0)return bytes;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
                                                                            
                                                                           
                                                                              
                                                                          
                                                                      
    private static byte[] enchanter(ClassReader reader,byte[] bytes){
        String stack="net/minecraft/src/ItemStack",owner=reader.getClassName(),sd="L"+stack+";";
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(!node.fields.stream().anyMatch(f->f.name.equals("currentEnchantment")&&f.desc.equals("LEnchantment;"))||
           !node.fields.stream().anyMatch(f->f.name.equals("enchanterItemStacks")&&f.desc.equals("["+sd)))return bytes;
        int edits=0;
        for(MethodNode m:node.methods){
            if(m.name.equals("tick")&&m.desc.equals("()V")){
                final String helper="com/legacybridge/LegacyAetherEnchanterCompat";
                m.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"guardResult","(Ljava/lang/Object;)V",false));
                m.instructions.insert(new VarInsnNode(Opcodes.ALOAD,0));edits++;
                for(AbstractInsnNode ins:m.instructions.toArray()){
                    if(ins instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(stack)&&call.name.equals("<init>")&&call.desc.equals("(Lnet/minecraft/src/Item;I)V")){
                        InsnList metadata=new InsnList();metadata.add(new VarInsnNode(Opcodes.ALOAD,0));
                        metadata.add(new FieldInsnNode(Opcodes.GETFIELD,owner,"currentEnchantment","LEnchantment;"));
                        metadata.add(new FieldInsnNode(Opcodes.GETFIELD,"Enchantment","enchantTo",sd));
                        metadata.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,stack,"getItemDamage","()I",false));
                        m.instructions.insertBefore(call,metadata);call.desc="(Lnet/minecraft/src/Item;II)V";edits++;
                    }
                    if(ins instanceof JumpInsnNode jump&&(jump.getOpcode()==Opcodes.IF_ICMPNE||jump.getOpcode()==Opcodes.IF_ICMPEQ)){
                        AbstractInsnNode right=previousCode(jump);
                        if(!(right instanceof FieldInsnNode rf)||!rf.owner.equals(stack)||!rf.name.equals("itemID"))continue;
                        AbstractInsnNode left=previousCode(right);int limit=24;
                        while(left!=null&&limit-->0&&!(left instanceof JumpInsnNode)&&!(left instanceof FieldInsnNode lf&&lf.owner.equals(stack)&&lf.name.equals("itemID")))left=previousCode(left);
                        if(!(left instanceof FieldInsnNode lf)||!lf.owner.equals(stack)||!lf.name.equals("itemID"))continue;
                        m.instructions.remove(lf);m.instructions.remove(rf);
                        m.instructions.insertBefore(jump,new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"sameRecipeSubtype","("+sd+sd+")Z",false));
                        jump.setOpcode(jump.getOpcode()==Opcodes.IF_ICMPNE?Opcodes.IFEQ:Opcodes.IFNE);edits++;
                    }
                }
            }else if(m.name.equals("<clinit>")){
                                                                             
                                                                           
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(stack)&&call.name.equals("<init>")&&call.desc.equals("(Lnet/minecraft/src/Item;II)V")){
                    AbstractInsnNode value=previousCode(call),count=previousCode(value),item=previousCode(count);
                    if(!(item instanceof FieldInsnNode f)||!f.owner.equals("AetherItems")||!f.name.equals("Bucket"))continue;
                    if(value instanceof IntInsnNode i&&(i.operand==-2||i.operand==-3)){i.operand=-i.operand;edits++;}
                    else if(value instanceof LdcInsnNode l&&l.cst instanceof Integer v&&(v==-2||v==-3)){l.cst=-v;edits++;}
                }
            }
        }
        if(edits==0)return bytes;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static AbstractInsnNode previousCode(AbstractInsnNode n){if(n==null)return null;n=n.getPrevious();while(n!=null&&n.getOpcode()<0)n=n.getPrevious();return n;}
    private static byte[] icestone(ClassReader reader,byte[] original){
        ClassNode node=new ClassNode();reader.accept(node,0);int edits=0;
        for(MethodNode m:node.methods)if(m.name.equals("onBlockPlaced"))for(AbstractInsnNode ins:m.instructions.toArray())
            if(ins instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.name.equals("getBlockId")&&c.desc.equals("(Lnet/minecraft/core/world/World;III)I")){
                c.owner="com/legacybridge/LegacyAetherHarvest";c.name="icestoneBlockId";edits++;
            }
        if(edits==0)return original;
        ClassWriter writer=new ClassWriter(reader,0);node.accept(writer);return writer.toByteArray();
    }
                                                                              
                                                                          
                                                                    
    private static byte[] livingMax(byte[] bytes,int max,String signature){
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(!signature.isEmpty()&&node.fields.stream().noneMatch(f->f.name.equals(signature)))return bytes;
        if(node.methods.stream().anyMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I")))return bytes;
        if(signature.isEmpty()&&!node.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;)V")))return bytes;
        MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"getMaxHealth","()I",null,null);
        if(max==0){
            if(node.fields.stream().noneMatch(f->f.name.equals("size")&&f.desc.equals("I")))return bytes;
            m.instructions.add(new IntInsnNode(Opcodes.BIPUSH,10));
            m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
            m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,node.name,"size","I"));
            m.instructions.add(new InsnNode(Opcodes.ICONST_2));m.instructions.add(new InsnNode(Opcodes.IMUL));m.instructions.add(new InsnNode(Opcodes.IADD));
        }else{
                                                                              
                                                                              
                                                                           
                                                                           
                                                                              
            Integer sourceMax=null;
            for(MethodNode ctor:node.methods)if(ctor.name.equals("<init>"))
                for(AbstractInsnNode ins:ctor.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("com/legacybridge/bridge/LegacyEntityBridge")&&c.name.equals("legacyMobHealth")&&c.desc.equals("(Lnet/minecraft/core/entity/Mob;I)V")){
                    AbstractInsnNode prev=c.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                    Integer v=prev instanceof LdcInsnNode l&&l.cst instanceof Integer i?i:prev instanceof IntInsnNode i?i.operand:prev!=null&&prev.getOpcode()>=Opcodes.ICONST_M1&&prev.getOpcode()<=Opcodes.ICONST_5?prev.getOpcode()-Opcodes.ICONST_0:null;
                    if(v!=null&&v>0){if(sourceMax!=null&&!sourceMax.equals(v))return bytes;sourceMax=v;}
                }
            if(sourceMax==null)return bytes;
            m.instructions.add(new LdcInsnNode(sourceMax));
        }
        m.instructions.add(new InsnNode(Opcodes.IRETURN));node.methods.add(m);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
                                                                          
                                                                           
                                                                            
                                                                                
    private static byte[] vectorLookup(ClassReader reader,byte[] original){
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods){
            boolean factory=m.name.equals("getVector")&&m.desc.equals("(DDD)Lnet/minecraft/src/Vec3D;");
            boolean inlined=m.name.equals("openSpace")&&m.desc.equals("(FF)D");
            if(!factory&&!inlined)continue;
            boolean cls=false,method=false,reflect=false;
            for(AbstractInsnNode insn:m.instructions.toArray()){
                if(insn instanceof LdcInsnNode l&&"bt".equals(l.cst))cls=true;
                if(insn instanceof LdcInsnNode l&&"b".equals(l.cst))method=true;
                if(insn instanceof MethodInsnNode call&&call.owner.equals("java/lang/Class")&&call.name.equals("forName"))reflect=true;
            }
            if(!cls||!method||!reflect)continue;
                                                                            
                                                                              
                                                                               
            if(inlined){
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof LdcInsnNode l){
                    if("bt".equals(l.cst))l.cst="net.minecraft.src.Vec3D";
                    else if("b".equals(l.cst))l.cst="createVectorHelper";
                }
                ClassWriter writer=new ClassWriter(reader,0);node.accept(writer);return writer.toByteArray();
            }
            m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
            m.instructions.add(new VarInsnNode(Opcodes.DLOAD,1));m.instructions.add(new VarInsnNode(Opcodes.DLOAD,3));m.instructions.add(new VarInsnNode(Opcodes.DLOAD,5));
            m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/src/Vec3D","createVectorHelper","(DDD)Lnet/minecraft/src/Vec3D;",false));
            m.instructions.add(new InsnNode(Opcodes.ARETURN));
            ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
        }
        return original;
    }

}
