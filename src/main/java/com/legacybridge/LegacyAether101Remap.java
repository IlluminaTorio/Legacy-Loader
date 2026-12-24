package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                            
                                                                           
                                                                              
public final class LegacyAether101Remap implements Opcodes {
    private static final String P="net/minecraft/core/entity/player/Player", LOCAL="net/minecraft/client/entity/player/PlayerLocal";
    private static final String INV="net/minecraft/src/InventoryPlayer", I="L"+INV+";", STACK="net/minecraft/src/ItemStack";
    private static final String TAG="Lcom/mojang/nbt/tags/CompoundTag;", STATE="com/legacybridge/LegacyAether101State";
    private static final String ACCESS=STATE+"$Access", OLD="EntityPlayerAether", MENU="Lnet/minecraft/src/Container;";
    private LegacyAether101Remap(){}
    public static byte[] remap(byte[] bytes){
        ClassReader r=new ClassReader(bytes);String name=r.getClassName();
        if(!name.equals(OLD)&&!name.equals("InventoryPlayerMoreSlots")&&!name.equals("mod_Aether"))return bytes;
        ClassNode n=new ClassNode();r.accept(n,0);boolean changed=false;
        if(name.equals(OLD)&&n.superName.equals(P)){player(n);changed=true;}
        if(name.equals("InventoryPlayerMoreSlots")&&n.superName.equals(INV)){inventory(n);changed=true;}
        if(name.equals("mod_Aether"))changed|=removeUnsafeTickSwap(n);
        if(!changed)return bytes;
        ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
    }
    private static void inventory(ClassNode n){
                                                                                 
                                                                                 
        for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray()){
            if(i.getOpcode()!=POP2)continue;
            AbstractInsnNode prev=prev(i), len=prev(prev);
            if(!(prev instanceof TypeInsnNode a)||a.getOpcode()!=ANEWARRAY||!a.desc.equals(STACK)||!(len instanceof IntInsnNode v))continue;
            if(v.operand==12||v.operand==36)m.instructions.set(i,new FieldInsnNode(PUTFIELD,INV,v.operand==12?"armorInventory":"mainInventory","[L"+STACK+";"));
        }
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){while(n!=null){n=n.getPrevious();if(n!=null&&n.getOpcode()>=0)return n;}return null;}
    private static MethodNode method(ClassNode n,String name,String desc){
        for(MethodNode m:n.methods)if(m.name.equals(name)&&m.desc.equals(desc))return m;return null;
    }
    private static void erase(MethodNode m){
        m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
        m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
    }
    private static void addGetter(ClassNode n,String name,String desc,String field,String type,int op){
        MethodNode m=new MethodNode(ACC_PUBLIC,name,desc,null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new FieldInsnNode(GETFIELD,OLD,field,type));m.instructions.add(new InsnNode(op));n.methods.add(m);
    }
    private static void addSetter(ClassNode n,String name,String desc,String field,String type,int op){
        MethodNode m=new MethodNode(ACC_PUBLIC,name,desc,null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(op,1));
        m.instructions.add(new FieldInsnNode(PUTFIELD,OLD,field,type));m.instructions.add(new InsnNode(RETURN));n.methods.add(m);
    }
    private static void player(ClassNode n){
        n.superName=LOCAL;n.interfaces.add(ACCESS);
        n.fields.add(new FieldNode(ACC_PRIVATE,"lb$aetherInventory",I,null,null));
        addGetter(n,"lb$aetherInventory","()"+I,"lb$aetherInventory",I,ARETURN);
        addSetter(n,"lb$aetherInventory","("+I+")V","lb$aetherInventory",I,ALOAD);
        addGetter(n,"lb$aetherMaxHealth","()I","maxHealth","I",IRETURN);
        addSetter(n,"lb$aetherMaxHealth","(I)V","maxHealth","I",ILOAD);
        for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray()){
            if(i instanceof MethodInsnNode call && call.getOpcode()==INVOKESPECIAL && call.owner.equals(P))call.owner=LOCAL;
            if(m.name.equals("<init>")&&i.getOpcode()==POP2&&prev(i) instanceof MethodInsnNode ctor&&ctor.owner.equals("InventoryPlayerMoreSlots")&&ctor.name.equals("<init>"))
                m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,STATE,"attach","(L"+P+";"+I+")V",false));
            if(i instanceof FieldInsnNode f&&f.getOpcode()==PUTFIELD&&f.name.equals("containerMenu")&&f.desc.equals(MENU))
                m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyPlayerBases","setLegacyMenu","(L"+P+";Ljava/lang/Object;)V",false));
            if(m.name.equals("isInWater")&&i instanceof MethodInsnNode call&&call.owner.equals(OLD)&&call.name.equals("isInWater")&&call.desc.equals("()Z")){
                call.owner=LOCAL;call.setOpcode(INVOKESPECIAL);                                                 
            }
        }
                                                                               
                                                                                
        for(String action:new String[]{"read","write"}) {
            String name=action.equals("read")?"readAdditionalSaveData":"addAdditionalSaveData";
            MethodNode m=method(n,name,"("+TAG+")V");if(m==null)throw new IllegalStateException("Absent old "+name);
            erase(m);m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));
            m.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOCAL,name,"("+TAG+")V",false));
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,STATE,action,"(L"+P+";"+TAG+")V",false));m.instructions.add(new InsnNode(RETURN));
        }
                                                                                
                                                                                  
        MethodNode remove=method(n,"remove","()V");if(remove!=null){
            erase(remove);remove.instructions.add(new VarInsnNode(ALOAD,0));remove.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOCAL,"remove","()V",false));remove.instructions.add(new InsnNode(RETURN));
        }
        MethodNode death=new MethodNode(ACC_PUBLIC,"onDeath","(Lnet/minecraft/core/entity/Entity;)V",null,null);
        death.instructions.add(new VarInsnNode(ALOAD,0));death.instructions.add(new MethodInsnNode(INVOKESTATIC,STATE,"beforeDeath","(L"+P+";)V",false));
        death.instructions.add(new VarInsnNode(ALOAD,0));death.instructions.add(new VarInsnNode(ALOAD,1));
        death.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOCAL,"onDeath","(Lnet/minecraft/core/entity/Entity;)V",false));death.instructions.add(new InsnNode(RETURN));n.methods.add(death);
        if(method(n,"getMaxHealth","()I")==null){
            MethodNode max=new MethodNode(ACC_PUBLIC,"getMaxHealth","()I",null,null);max.instructions.add(new IntInsnNode(BIPUSH,20));max.instructions.add(new VarInsnNode(ALOAD,0));
            max.instructions.add(new FieldInsnNode(GETFIELD,OLD,"maxHealth","I"));max.instructions.add(new MethodInsnNode(INVOKESTATIC,"java/lang/Math","max","(II)I",false));max.instructions.add(new InsnNode(IRETURN));n.methods.add(max);
        }
                                                                                
                                                                             
        MethodNode strength=new MethodNode(ACC_PUBLIC,"getCurrentPlayerStrVsBlock","(Lnet/minecraft/core/block/Block;)F",null,null);
        strength.instructions.add(new VarInsnNode(ALOAD,0));strength.instructions.add(new VarInsnNode(ALOAD,1));
        strength.instructions.add(new VarInsnNode(ALOAD,0));strength.instructions.add(new VarInsnNode(ALOAD,1));
        strength.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOCAL,"getCurrentPlayerStrVsBlock","(Lnet/minecraft/core/block/Block;)F",false));
        strength.instructions.add(new MethodInsnNode(INVOKESTATIC,STATE,"strength","(L"+P+";Lnet/minecraft/core/block/Block;F)F",false));
        strength.instructions.add(new InsnNode(FRETURN));n.methods.add(strength);
        MethodNode protection=new MethodNode(ACC_PUBLIC,"getTotalProtectionAmount","(Lnet/minecraft/core/util/helper/DamageType;)F",null,null);
        protection.instructions.add(new VarInsnNode(ALOAD,0));protection.instructions.add(new VarInsnNode(ALOAD,1));
        protection.instructions.add(new VarInsnNode(ALOAD,0));protection.instructions.add(new VarInsnNode(ALOAD,1));
        protection.instructions.add(new MethodInsnNode(INVOKESPECIAL,LOCAL,"getTotalProtectionAmount","(Lnet/minecraft/core/util/helper/DamageType;)F",false));
        protection.instructions.add(new MethodInsnNode(INVOKESTATIC,STATE,"protection","(L"+P+";Lnet/minecraft/core/util/helper/DamageType;F)F",false));
        protection.instructions.add(new InsnNode(FRETURN));n.methods.add(protection);
        MethodNode wear=new MethodNode(ACC_PUBLIC,"damageArmor","(I)V",null,null);
        wear.instructions.add(new VarInsnNode(ALOAD,0));wear.instructions.add(new VarInsnNode(ILOAD,1));
        wear.instructions.add(new MethodInsnNode(INVOKESTATIC,STATE,"damageArmor","(L"+P+";I)V",false));wear.instructions.add(new InsnNode(RETURN));n.methods.add(wear);
    }
    private static boolean removeUnsafeTickSwap(ClassNode n){
        MethodNode m=method(n,"OnTickInGame","(Lnet/minecraft/client/Minecraft;)Z");if(m==null)return false;
        for(AbstractInsnNode insn:m.instructions.toArray()){
            if(!(insn instanceof TypeInsnNode test)||test.getOpcode()!=INSTANCEOF||!test.desc.equals(OLD))continue;
            AbstractInsnNode next=test.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
            if(!(next instanceof JumpInsnNode done)||done.getOpcode()!=IFNE)continue;
                                                                           
                                                                             
            boolean legacyReplacement=false;
            for(AbstractInsnNode i=done.getNext();i!=null&&i!=done.label;i=i.getNext())
                if(i instanceof TypeInsnNode alloc&&alloc.getOpcode()==NEW&&alloc.desc.equals(OLD))legacyReplacement=true;
            if(!legacyReplacement)continue;
                                                                             
                                                                            
            MethodNode renderer=method(n,"AddRenderer","(Ljava/util/Map;)V");
            if(renderer!=null)for(AbstractInsnNode render:renderer.instructions.toArray())
                if(render instanceof LdcInsnNode constant&&constant.cst.equals(Type.getObjectType(P))&&render.getNext()!=null)constant.cst=Type.getObjectType(OLD);

            for(AbstractInsnNode i=done.getNext();i!=null&&i!=done.label;){AbstractInsnNode following=i.getNext();m.instructions.remove(i);i=following;}
            InsnList guard=new InsnList();guard.add(new VarInsnNode(ALOAD,1));
            guard.add(new MethodInsnNode(INVOKESTATIC,STATE,"failUnsafeReplacement","(Lnet/minecraft/client/Minecraft;)V",false));
            m.instructions.insert(done,guard);
            if(m.localVariables!=null)m.localVariables.clear();
            return true;
        }
        return false;
    }
}
