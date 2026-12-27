package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




final class LegacyMillenaireLogisticsCompat implements Opcodes {
    private LegacyMillenaireLogisticsCompat() {}
    static String source(byte[] raw){
        String name=new ClassReader(raw).getClassName();boolean verified=switch(name){
            case "MLEntityVillager"->LegacyPortalOriginCompat.sourceClass(raw,"fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de");
            case "MLTileEntityBuilding"->LegacyPortalOriginCompat.sourceClass(raw,"f3598aac3343dbb9de155f66f77275351329e19cfb009fcd973479ac9d33eefb")||LegacyPortalOriginCompat.sourceClass(raw,"a265861932ed6235ba310e13d8664775391ae36e73d8fcd4f8cf003ec1dd79dc");
            case "MLGoalIndianHarvestSugarCane"->LegacyPortalOriginCompat.sourceClass(raw,"841413dc5da1617ab945fff98b50ded9f9edfe9862991ac2671277e787941b70");
            case "MLGoalGoDrink"->LegacyPortalOriginCompat.sourceClass(raw,"f590bb1c11e4968a9aa2543b573573d4efc5b47f8e348b182c31e44d685df616");
            case "MLGoalGuardPatrol"->LegacyPortalOriginCompat.sourceClass(raw,"706b30dad9a7a1f86f6fd533dc4db5a6b30c97ef661436a5e824c673fe342812");
            default->false;};return verified?name:null;
    }
    private static void load(InsnList i,int op,int n){i.add(new VarInsnNode(op,n));}
    private static void invoke(InsnList i,String owner,String name,String desc){i.add(new MethodInsnNode(INVOKEVIRTUAL,owner,name,desc,false));}
    static byte[] remapVerified(byte[] raw,String source){
        if(source==null)return raw;ClassReader reader=new ClassReader(raw);if(!source.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        if(source.equals("MLTileEntityBuilding")){



            for(MethodNode m:node.methods)if((m.name.equals("nbGoodNeeded")&&m.desc.equals("(II)I"))||(m.name.equals("nbGoodAvailable")&&m.desc.equals("(IIZ)I"))){int changed=0;
                for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("MLCulture")&&f.name.equals("goods")&&f.desc.equals("Ljava/util/HashMap;")){f.name="goodsByItem";changed++;}
                if(changed!=2)return raw;modified++;
            }
            if(modified!=2)return raw;
        }else if(source.equals("MLGoalGuardPatrol")){
            for(MethodNode m:node.methods)if(m.name.equals("getHeldItemsTravelling")&&m.desc.equals("(LMLEntityVillager;)[Liz;"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("mod_Millenaire")&&f.name.equals("normanAxe")&&f.desc.equals("Lgm;")){f.name="normanBroadsword";modified++;}
            if(modified!=1)return raw;
        }else if(source.equals("MLGoalIndianHarvestSugarCane")){



            for(MethodNode m:node.methods)if(m.name.equals("priority")&&m.desc.equals("(LMLEntityVillager;)I"))
                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("mod_Millenaire")&&f.name.equals("turmeric")&&f.desc.equals("Lgm;")){
                    AbstractInsnNode id=ins.getNext();while(id!=null&&id.getOpcode()<0)id=id.getNext();
                    AbstractInsnNode meta=id.getNext();while(meta!=null&&meta.getOpcode()<0)meta=meta.getNext();
                    AbstractInsnNode flag=meta.getNext();while(flag!=null&&flag.getOpcode()<0)flag=flag.getNext();
                    AbstractInsnNode count=flag.getNext();while(count!=null&&count.getOpcode()<0)count=count.getNext();
                    if(!(id instanceof FieldInsnNode item&&item.getOpcode()==GETFIELD&&item.owner.equals("gm")&&item.name.equals("bf")&&item.desc.equals("I"))
                       ||meta.getOpcode()!=ICONST_0||flag.getOpcode()!=ICONST_0
                       ||!(count instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals("MLTileEntityBuilding")&&c.name.equals("nbGoodAvailable")&&c.desc.equals("(IIZ)I")))return raw;
                    f.owner="gm";f.name="aH";modified++;
                }
            if(modified!=1)return raw;
        }else if(source.equals("MLGoalGoDrink")){




            for(MethodNode m:node.methods)if((m.name.equals("getDestination")&&m.desc.equals("(LMLEntityVillager;)LMLPoint;"))||(m.name.equals("isPossible")&&m.desc.equals("(LMLEntityVillager;)Z")))for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals("MLTileEntityBuilding")&&c.name.equals("getRandomLocationWithTag")&&c.desc.equals("(Ljava/lang/String;)LMLPoint;")){
                AbstractInsnNode prior=ins.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
                if(!(prior instanceof LdcInsnNode tag&&"Drinking".equals(tag.cst)))return raw;
                m.instructions.remove(prior);m.instructions.set(c,new MethodInsnNode(INVOKESTATIC,source,"lb$drinkingDestination","(LMLTileEntityBuilding;)LMLPoint;",false));modified++;
            }
            if(modified!=2)return raw;
            MethodNode fallback=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,"lb$drinkingDestination","(LMLTileEntityBuilding;)LMLPoint;",null,null);
            InsnList f=fallback.instructions;LabelNode found=new LabelNode();load(f,ALOAD,0);f.add(new LdcInsnNode("Drinking"));invoke(f,"MLTileEntityBuilding","getRandomLocationWithTag","(Ljava/lang/String;)LMLPoint;");load(f,ASTORE,1);load(f,ALOAD,1);f.add(new JumpInsnNode(IFNONNULL,found));load(f,ALOAD,0);f.add(new LdcInsnNode("drinking"));invoke(f,"MLTileEntityBuilding","getRandomLocationWithTag","(Ljava/lang/String;)LMLPoint;");f.add(new InsnNode(ARETURN));f.add(found);f.add(new FrameNode(F_APPEND,1,new Object[]{"MLPoint"},0,null));load(f,ALOAD,1);f.add(new InsnNode(ARETURN));fallback.maxLocals=2;node.methods.add(fallback);
        }else if(source.equals("MLEntityVillager")){
            for(MethodNode m:node.methods)if(m.name.equals("putInBuilding")&&m.desc.equals("(LMLTileEntityBuilding;III)I")){
                int take=0,store=0;for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call){if(call.owner.equals("MLEntityVillager")&&call.name.equals("takeFromInv")&&call.desc.equals("(III)I"))take++;if(call.owner.equals("MLTileEntityBuilding")&&call.name.equals("storeGoods")&&call.desc.equals("(III)I"))store++;}
                if(take!=1||store!=1)return raw;
                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();InsnList i=m.instructions;


                load(i,ALOAD,0);load(i,ILOAD,2);load(i,ILOAD,3);load(i,ILOAD,4);invoke(i,"MLEntityVillager","takeFromInv","(III)I");load(i,ISTORE,4);
                load(i,ALOAD,1);load(i,ILOAD,2);load(i,ILOAD,3);load(i,ILOAD,4);invoke(i,"MLTileEntityBuilding","storeGoods","(III)I");load(i,ISTORE,5);



                LabelNode finish=new LabelNode(),wildcard=new LabelNode();load(i,ILOAD,3);i.add(new JumpInsnNode(IFLT,wildcard));
                load(i,ILOAD,5);load(i,ILOAD,4);i.add(new JumpInsnNode(IF_ICMPGE,finish));
                load(i,ALOAD,0);load(i,ILOAD,2);load(i,ILOAD,3);load(i,ILOAD,4);load(i,ILOAD,5);i.add(new InsnNode(ISUB));invoke(i,"MLEntityVillager","addToInv","(III)V");
                i.add(finish);i.add(new FrameNode(F_APPEND,1,new Object[]{INTEGER},0,null));load(i,ILOAD,5);i.add(new InsnNode(IRETURN));
                i.add(wildcard);i.add(new FrameNode(F_SAME,0,null,0,null));load(i,ILOAD,4);i.add(new InsnNode(IRETURN));m.maxLocals=6;modified++;
            }
            if(modified!=1)return raw;
        }else return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+source+" logistics/role source correction");return writer.toByteArray();
    }
}
