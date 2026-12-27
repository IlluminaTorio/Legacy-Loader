package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.world.World;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireMerchantNightCompat implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireMerchantNightCompat";
    private static final String TAG="com/mojang/nbt/tags/CompoundTag", WORLD="net/minecraft/core/world/World";
    private static final String STAMP="lb$merchantNightStamp", COUNT_KEY="LegacyBridgeMillenaireMerchantNightCount",
            STAMP_KEY="LegacyBridgeMillenaireMerchantNightActionTime";
    private LegacyMillenaireMerchantNightCompat(){}
    public static void write(CompoundTag tag,int count,boolean performed,long stamp){
        tag.putInt(COUNT_KEY,count);tag.putLong(STAMP_KEY,performed?stamp:0);
    }
    public static int readCount(CompoundTag tag){return tag.getInteger(COUNT_KEY);}
    public static long readStamp(CompoundTag tag){return tag.getLong(STAMP_KEY);}
    public static boolean performed(long stamp){return stamp!=0;}
    public static long stamp(World world){return world==null||world.isDaytime()?0:world.getWorldTime();}
    public static boolean valid(boolean performed,long stamp,World world){


        return performed&&(stamp==0||world!=null&&!world.isDaytime()&&Math.floorDiv(stamp,24000L)==Math.floorDiv(world.getWorldTime(),24000L));
    }


    public static long childStamp(boolean child,long previous,World world){return child?stamp(world):previous;}
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static void self(InsnList out){out.add(new VarInsnNode(ALOAD,0));}
    private static void field(InsnList out,String owner,String name,String desc){out.add(new FieldInsnNode(GETFIELD,owner,name,desc));}
    private static void put(InsnList out,String owner,String name,String desc){out.add(new FieldInsnNode(PUTFIELD,owner,name,desc));}
    private static void invoke(InsnList out,String name,String desc){out.add(new MethodInsnNode(INVOKESTATIC,SELF,name,desc,false));}
    private static void world(InsnList out,String owner,boolean villager){self(out);if(villager)field(out,owner,"world","L"+WORLD+";");else out.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","getTEWorld","(Lnet/minecraft/core/block/entity/TileEntity;)L"+WORLD+";",false));}
    private static InsnList stamp(String owner,boolean villager){InsnList out=new InsnList();self(out);world(out,owner,villager);invoke(out,"stamp","(L"+WORLD+";)J");put(out,owner,STAMP,"J");return out;}
    static byte[] mapped(byte[] bytes,String verified){
        if(verified==null)return bytes;ClassReader reader=new ClassReader(bytes);String owner=reader.getClassName();if(!owner.equals(verified))return bytes;
        boolean villager=owner.equals("MLEntityVillager");if(!villager&&!owner.equals("MLTileEntityBuilding"))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        String count=villager?"foreignMerchantNbNights":"nbNightsMerchant",read=villager?"readAdditionalSaveData":"readAdditionalData",write=villager?"addAdditionalSaveData":"writeAdditionalData",tick=villager?"tick":"updateInn";
        if(node.fields.stream().anyMatch(f->f.name.equals(STAMP)))return bytes;
        MethodNode load=null,save=null,update=null,foreign=null;
        for(MethodNode m:node.methods){
            if(m.desc.equals("(L"+TAG+";)V")){if(m.name.equals(read))load=m;if(m.name.equals(write))save=m;}
            if(m.name.equals(tick)&&m.desc.equals("()V"))update=m;
            if(villager&&m.name.equals("foreignMerchantNightAction")&&m.desc.equals("()Z"))foreign=m;
        }
        if(load==null||save==null||update==null||villager&&foreign==null)return bytes;
        AbstractInsnNode at=null;
        if(villager){for(AbstractInsnNode i:foreign.instructions.toArray())if(i.getOpcode()==IRETURN){if(at!=null)return bytes;at=i;}}
        else for(AbstractInsnNode i:update.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==PUTFIELD&&f.name.equals("nightActionPerformed")&&prior(f).getOpcode()==ICONST_1){if(at!=null)return bytes;at=i;}
        if(at==null)return bytes;
        int reads=0,writes=0;
        for(AbstractInsnNode i:load.instructions.toArray())if(i.getOpcode()==RETURN){
            InsnList code=new InsnList();self(code);code.add(new VarInsnNode(ALOAD,1));invoke(code,"readCount","(L"+TAG+";)I");put(code,owner,count,"I");
            self(code);code.add(new VarInsnNode(ALOAD,1));invoke(code,"readStamp","(L"+TAG+";)J");put(code,owner,STAMP,"J");
            self(code);self(code);field(code,owner,STAMP,"J");invoke(code,"performed","(J)Z");put(code,owner,"nightActionPerformed","Z");
            load.instructions.insertBefore(i,code);reads++;
        }
        for(AbstractInsnNode i:save.instructions.toArray())if(i.getOpcode()==RETURN){
            InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,1));self(code);field(code,owner,count,"I");self(code);field(code,owner,"nightActionPerformed","Z");self(code);field(code,owner,STAMP,"J");invoke(code,"write","(L"+TAG+";IZJ)V");save.instructions.insertBefore(i,code);writes++;
        }
        if(reads==0||writes==0)return bytes;
        InsnList guard=new InsnList();self(guard);self(guard);field(guard,owner,"nightActionPerformed","Z");self(guard);field(guard,owner,STAMP,"J");world(guard,owner,villager);invoke(guard,"valid","(ZJL"+WORLD+";)Z");put(guard,owner,"nightActionPerformed","Z");update.instructions.insert(guard);
        if(villager){
            foreign.instructions.insertBefore(at,stamp(owner,true));





            MethodNode childNight=null;AbstractInsnNode childReturn=null;int anchors=0;
            for(MethodNode m:node.methods)if(m.name.equals("performNightAction")&&m.desc.equals("()Z")){
                childNight=m;for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==IRETURN&&prior(i).getOpcode()==ICONST_1){childReturn=prior(i);anchors++;}
            }
            if(childNight!=null&&anchors==1){
                InsnList childCode=new InsnList();self(childCode);self(childCode);childCode.add(new MethodInsnNode(INVOKEVIRTUAL,owner,"isChild","()Z",false));self(childCode);field(childCode,owner,STAMP,"J");world(childCode,owner,true);invoke(childCode,"childStamp","(ZJL"+WORLD+";)J");put(childCode,owner,STAMP,"J");childNight.instructions.insertBefore(childReturn,childCode);
                Logger.info("[millenaire] exact original child successful night growth guard persisted");
            }
        }else update.instructions.insert(at,stamp(owner,false));
        node.fields.add(new FieldNode(ACC_PRIVATE|ACC_SYNTHETIC,STAMP,"J",null,null));
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+owner+" merchant night counters persisted");byte[] result=writer.toByteArray();return villager?LegacyMillenaireHouseholdDeficit.mappedActor(result):result;
    }
}
