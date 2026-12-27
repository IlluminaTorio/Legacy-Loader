package com.legacybridge;

import java.io.File;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyMillenaireFurnaceCompat implements Opcodes {
    private static final String MINER="0944a19a6d8dc3dc3e072261802486a338dd546b2c58824cd68801192d654946";
    private static final String INDIAN="d4ef8da78100901e140acaa8edff688a3a10efeb235cc43e2d05b34a99346a03";
    private static final String B="c8ffc318104ef8fbd778f1efc3a86070753209b9c023057377d2c750fb6ee208";
    private static final String SELF="com/legacybridge/LegacyMillenaireFurnaceCompat";
    private LegacyMillenaireFurnaceCompat(){}
    static boolean verified(File code,File distribution){
        if(LegacyMillenaireChildCompat.verified(code,distribution))return true;
        try{return code!=null&&code.length()==1768026L&&B.equals(LegacyArchiveCache.fingerprint(code.toPath()));}
        catch(java.io.IOException e){return false;}
    }
    public static boolean canAddFuel(Object tile){
        if(!(tile instanceof TileEntityFurnace machine))return false;
        ItemStack existing=machine.getItem(1);
        return existing==null||(existing.getItem() instanceof ItemBlock<?> ib&&ib.getBlock()==Blocks.PLANKS_OAK
                &&existing.getMetadata()==0&&existing.stackSize>0&&existing.stackSize<=60
                &&(existing.getData()==null||existing.getData().getValues().isEmpty()));
    }
    public static int roundedPlanks(int room,int available){
        return Math.max(0,Math.min(room,available))/4*4;
    }


    public static void retainTransferredOutput(Object tile,int moved){
        if(moved<=0||!(tile instanceof TileEntityFurnace machine))return;
        ItemStack output=machine.getItem(2);
        if(output==null||output.stackSize<=0)return;
        if(moved>=output.stackSize)machine.setItem(2,(ItemStack)null);
        else{ItemStack remainder=output.copy();remainder.stackSize-=moved;machine.setItem(2,remainder);}
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){for(n=n.getPrevious();n!=null&&n.getOpcode()<0;n=n.getPrevious()){}return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){for(n=n.getNext();n!=null&&n.getOpcode()<0;n=n.getNext()){}return n;}
    private static boolean field(AbstractInsnNode n,int op,String owner,String name){return n instanceof FieldInsnNode f&&f.getOpcode()==op&&owner.equals(f.owner)&&name.equals(f.name);}
    private static boolean invoke(AbstractInsnNode n,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    static byte[] remapOriginal(byte[] original){
        ClassReader reader=new ClassReader(original);
        String cls=reader.getClassName();
        boolean indian="MLGoalIndianCookBricks".equals(cls);
        if(!indian&&!"MLGoalMinerCookResources".equals(cls))return original;
        try{if(!(indian?INDIAN:MINER).equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(original))))return original;}
        catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
        ClassNode node=new ClassNode();reader.accept(node,0);
        int guards=0,rounds=0,debits=0,metaGuards=0,outputGuards=0,outputKeeps=0,brickPreview=0;
        for(MethodNode m:node.methods){
            boolean action=m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z");
            boolean dest=m.name.equals("getDestination")&&m.desc.equals("(LMLEntityVillager;)LMLPoint;");
            if(!action&&!dest)continue;



            if(indian&&dest)for(AbstractInsnNode n:m.instructions.toArray()){
                if(!(n instanceof IntInsnNode meta)||meta.getOpcode()!=BIPUSH||meta.operand!=10)continue;
                AbstractInsnNode id=prev(n),block=prev(id),flag=next(n),count=next(flag);
                if(!field(block,GETSTATIC,"mod_Millenaire","stone_decoration")||!field(id,GETFIELD,"MLBlockDecorative","bn")
                    ||flag.getOpcode()!=ICONST_0||!invoke(count,"MLTileEntityBuilding","nbGoodAvailable","(IIZ)I"))continue;
                m.instructions.set(n,new InsnNode(ICONST_1));brickPreview++;
            }


            LabelNode skip=null;AbstractInsnNode first=null;
            for(AbstractInsnNode n:m.instructions.toArray())if(field(n,GETSTATIC,"uu","K")){
                AbstractInsnNode p=prev(n),a=prev(p);
                if(!invoke(p,"MLEntityVillager",indian?"getTownHall":"getHouse","()LMLTileEntityBuilding;")||!(a instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=1)continue;
                AbstractInsnNode q=next(next(n));
                if(q==null||q.getOpcode()!=ICONST_M1)continue;
                q=next(q);
                if(indian&&dest){if(q.getOpcode()!=ICONST_0)continue;q=next(q);}
                if(!invoke(q,"MLTileEntityBuilding",indian&&dest?"nbGoodAvailable":"countGoods",indian&&dest?"(IIZ)I":"(II)I"))continue;
                AbstractInsnNode j=next(q);
                if(!(j instanceof JumpInsnNode jump)||j.getOpcode()!=IFLE)continue;
                first=a;skip=jump.label;break;
            }
            if(first==null||skip==null)return original;
            InsnList guard=new InsnList();guard.add(new VarInsnNode(ALOAD,action?2:6));
            guard.add(new MethodInsnNode(INVOKESTATIC,SELF,"canAddFuel","(Ljava/lang/Object;)Z",false));
            guard.add(new JumpInsnNode(IFEQ,skip));m.instructions.insertBefore(first,guard);guards++;


            if(action) for(AbstractInsnNode n=first;n!=null&&n!=skip;n=n.getNext()){
                if(invoke(n,"java/lang/Math","min","(II)I")){
                    MethodInsnNode call=(MethodInsnNode)n;call.owner=SELF;call.name="roundedPlanks";rounds++;
                }
            }
            if(indian&&action)for(AbstractInsnNode n:m.instructions.toArray())if(invoke(n,"MLTileEntityBuilding","takeGoods","(III)I")){
                AbstractInsnNode b=prev(n),a=prev(b);

                if(a instanceof VarInsnNode v&&v.getOpcode()==ILOAD&&v.var==5&&(b.getOpcode()==ICONST_0||b.getOpcode()==ICONST_1)){
                    m.instructions.remove(b);m.instructions.insertBefore(a,b);debits++;
                }
            }



            if(indian)for(AbstractInsnNode n:m.instructions.toArray())if(field(n,GETFIELD,"iz","c")){
                AbstractInsnNode a=next(n),b=next(a),j=next(b);
                if(!field(a,GETSTATIC,"mod_Millenaire","stone_decoration")||!field(b,GETFIELD,"MLBlockDecorative","bn")||!(j instanceof JumpInsnNode jump)||j.getOpcode()!=IF_ICMPNE)continue;
                AbstractInsnNode call=prev(n),slot=prev(call),tile=prev(slot);
                if(!invoke(call,"sk","f_","(I)Liz;")||slot.getOpcode()!=ICONST_0||!(tile instanceof VarInsnNode v)||v.var!=(action?2:6))continue;
                InsnList extra=new InsnList();extra.add(new VarInsnNode(ALOAD,v.var));extra.add(new InsnNode(ICONST_0));
                extra.add(new MethodInsnNode(INVOKEVIRTUAL,"sk","f_","(I)Liz;",false));extra.add(new MethodInsnNode(INVOKEVIRTUAL,"iz","i","()I",false));
                extra.add(new InsnNode(ICONST_1));extra.add(new JumpInsnNode(IF_ICMPNE,jump.label));m.instructions.insert(j,extra);metaGuards++;
                break;
            }
            if(indian)for(AbstractInsnNode n:m.instructions.toArray())if(field(n,GETFIELD,"iz","c")){
                AbstractInsnNode a=next(n),b=next(a),j=next(b);
                boolean brick=field(a,GETSTATIC,"mod_Millenaire","stone_decoration")&&field(b,GETFIELD,"MLBlockDecorative","bn");
                boolean stone=field(a,GETSTATIC,"uu","u")&&field(b,GETFIELD,"uu","bn");
                if((!brick&&!stone)||!(j instanceof JumpInsnNode jump)||j.getOpcode()!=IF_ICMPNE)continue;
                AbstractInsnNode call=prev(n),slot=prev(call),tile=prev(slot);
                if(!invoke(call,"sk","f_","(I)Liz;")||slot.getOpcode()!=ICONST_2||!(tile instanceof VarInsnNode v)||v.var!=(action?2:6))continue;
                InsnList extra=new InsnList();extra.add(new VarInsnNode(ALOAD,v.var));extra.add(new InsnNode(ICONST_2));
                extra.add(new MethodInsnNode(INVOKEVIRTUAL,"sk","f_","(I)Liz;",false));extra.add(new MethodInsnNode(INVOKEVIRTUAL,"iz","i","()I",false));
                extra.add(new JumpInsnNode(IFNE,jump.label));m.instructions.insert(j,extra);outputGuards++;
            }
            if(indian&&action)for(AbstractInsnNode n:m.instructions.toArray())if(invoke(n,"MLTileEntityBuilding","storeGoods","(III)I")){
                AbstractInsnNode pop=next(n),tile=next(pop),slot=next(tile),nil=next(slot),set=next(nil);
                if(pop.getOpcode()!=POP||!(tile instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=2
                    ||slot.getOpcode()!=ICONST_2||nil.getOpcode()!=ACONST_NULL||!invoke(set,"sk","a","(ILiz;)V"))return original;
                m.instructions.set(pop,new VarInsnNode(ISTORE,5));m.instructions.set(slot,new VarInsnNode(ILOAD,5));m.instructions.remove(nil);
                m.instructions.set(set,new MethodInsnNode(INVOKESTATIC,SELF,"retainTransferredOutput","(Ljava/lang/Object;I)V",false));outputKeeps++;
            }
        }
        if(guards!=2||rounds!=2||debits!=(indian?2:0)||metaGuards!=(indian?2:0)
            ||outputGuards!=(indian?6:0)||outputKeeps!=(indian?2:0)||brickPreview!=(indian?1:0))return original;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[millenaire] exact original "+cls+": native furnace fuel and stock conservation"+(indian?"; dried-brick preview subtype 1":""));
        return writer.toByteArray();
    }
}
