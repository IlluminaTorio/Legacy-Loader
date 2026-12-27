package com.legacybridge.bridge;

import com.legacybridge.Logger;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.List;



public final class LegacyRecipeInputCompat {
    private static final String STACK="net/minecraft/src/ItemStack", ITEM="net/minecraft/src/Item";
    private static final String RECIPE="net/minecraft/src/FurnaceRecipes", HELPER="com/legacybridge/LegacyRecipeInputs";
    private static final String RESULT="(L"+STACK+";)L"+STACK+";";
    private LegacyRecipeInputCompat(){}

    public static byte[] remap(byte[] bytes){
        if(!containsAscii(bytes,"getResultFor")&&!containsAscii(bytes,"getSmeltingResult")&&!containsAscii(bytes,"CombItems"))return bytes;
        ClassNode node=new ClassNode();
        new ClassReader(bytes).accept(node,0);
        int keys=0,remainder=0;
        for(MethodNode method:node.methods){
            List<AbstractInsnNode> code=new ArrayList<>();
            for(AbstractInsnNode insn:method.instructions.toArray())if(insn.getOpcode()>=0)code.add(insn);




            if("TileEntityCombPresserBee".equals(node.name)&&("i".equals(method.name)||"g".equals(method.name))){
                for(int i=0;i+4<code.size();i++){
                    if(!(code.get(i) instanceof FieldInsnNode table)||table.getOpcode()!=Opcodes.GETSTATIC||!"mod_beekeeping".equals(table.owner)||!"CombItems".equals(table.name))continue;
                    if(!(code.get(i+1) instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD)continue;
                    if(code.get(i+2) instanceof FieldInsnNode raw&&raw.getOpcode()==Opcodes.GETFIELD&&STACK.equals(raw.owner)&&"itemID".equals(raw.name)
                            &&call(code.get(i+3),Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;")
                            &&call(code.get(i+4),Opcodes.INVOKEINTERFACE,"java/util/List","contains","(Ljava/lang/Object;)Z")){
                        method.instructions.set(raw,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"lookupBeeCombId","(L"+STACK+";)I",false));keys++;
                    }else if(i+5<code.size()&&call(code.get(i+2),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";")
                            &&code.get(i+3) instanceof FieldInsnNode raw&&raw.getOpcode()==Opcodes.GETFIELD&&ITEM.equals(raw.owner)&&"shiftedIndex".equals(raw.name)
                            &&call(code.get(i+4),Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;")
                            &&call(code.get(i+5),Opcodes.INVOKEINTERFACE,"java/util/List","indexOf","(Ljava/lang/Object;)I")){
                        method.instructions.set(code.get(i+2),new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"lookupBeeCombId","(L"+STACK+";)I",false));
                        method.instructions.remove(raw);keys++;
                    }
                }
            }
            boolean exactMangoCharcoal=false;



            if("ic2/TileEntityMacerator".equals(node.name)&&"getResultFor".equals(method.name)&&RESULT.equals(method.desc)){
                for(int i=0;i+5<code.size();i++){
                    if(!(code.get(i) instanceof VarInsnNode a)||a.getOpcode()!=Opcodes.ALOAD||a.var!=1)continue;
                    if(!call(code.get(i+1),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";"))continue;
                    if(!(code.get(i+2) instanceof VarInsnNode b)||b.getOpcode()!=Opcodes.ALOAD||b.var!=1)continue;
                    if(!call(code.get(i+3),Opcodes.INVOKEVIRTUAL,ITEM,"getItemNameIS","(L"+STACK+";)Ljava/lang/String;"))continue;
                    if(!(code.get(i+4) instanceof LdcInsnNode literal)||!"item.charcoal".equals(literal.cst))continue;
                    if(!call(code.get(i+5),Opcodes.INVOKEVIRTUAL,"java/lang/String","equals","(Ljava/lang/Object;)Z"))continue;
                    method.instructions.set(code.get(i+1),new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"isCharcoal","(L"+STACK+";)Z",false));
                    for(int j=2;j<=5;j++)method.instructions.remove(code.get(i+j));
                    keys++;exactMangoCharcoal=true;break;
                }
            }
            if("getResultFor".equals(method.name)&&RESULT.equals(method.desc)){
                for(int i=1;i+1<code.size();i++){
                    AbstractInsnNode raw=code.get(i);
                    if(!(raw instanceof FieldInsnNode field)||raw.getOpcode()!=Opcodes.GETFIELD||
                            !STACK.equals(field.owner)||!"itemID".equals(field.name)||!"I".equals(field.desc))continue;
                    if(!(code.get(i-1) instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=1)continue;
                    boolean map=i+2<code.size()&&call(code.get(i+1),Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;")
                            &&mapGet(code.get(i+2));
                    boolean furnace=call(code.get(i+1),Opcodes.INVOKEVIRTUAL,RECIPE,"getSmeltingResult","(I)L"+STACK+";");
                    if(!map&&!furnace)continue;
                    if(furnace){
                        method.instructions.remove(raw);
                        ((MethodInsnNode)code.get(i+1)).desc=RESULT;
                    }else method.instructions.set(raw,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,exactMangoCharcoal?"lookupMaceratorId":"lookupId","(L"+STACK+";)I",false));
                    keys++;
                }
            }




            if("getResultFor".equals(method.name)&&RESULT.equals(method.desc)){
                for(int i=1;i+2<code.size();i++){
                    if(!call(code.get(i),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";"))continue;
                    if(!(code.get(i-1) instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=1)continue;
                    if(!(code.get(i+1) instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETFIELD
                            ||!ITEM.equals(field.owner)||!"shiftedIndex".equals(field.name)||!"I".equals(field.desc))continue;
                    if(!call(code.get(i+2),Opcodes.INVOKEVIRTUAL,RECIPE,"getSmeltingResult","(I)L"+STACK+";"))continue;
                    boolean factory=false;
                    for(int j=0;j<i-1;j++)if(call(code.get(j),Opcodes.INVOKESTATIC,RECIPE,"smelting","()L"+RECIPE+";")){factory=true;break;}
                    if(!factory)continue;
                    method.instructions.remove(code.get(i));
                    method.instructions.remove(code.get(i+1));
                    ((MethodInsnNode)code.get(i+2)).desc=RESULT;keys++;
                }
            }





            boolean numericFurnace=false;
            if(("canSmelt".equals(method.name)&&"()Z".equals(method.desc))
                    ||("smeltItem".equals(method.name)&&"()V".equals(method.desc))){
                for(int i=0;i+2<code.size();i++){
                    if(!call(code.get(i),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";"))continue;
                    if(!(code.get(i+1) instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETFIELD
                            ||!ITEM.equals(field.owner)||!"shiftedIndex".equals(field.name)||!"I".equals(field.desc))continue;
                    if(!(code.get(i+2) instanceof MethodInsnNode lookup)||lookup.getOpcode()!=Opcodes.INVOKEVIRTUAL
                            ||!lookup.owner.endsWith("FurnaceRecipes")||!"getSmeltingResult".equals(lookup.name)
                            ||!("(I)L"+STACK+";").equals(lookup.desc))continue;
                    boolean factory=false;
                    for(int j=0;j<i;j++)if(call(code.get(j),Opcodes.INVOKESTATIC,lookup.owner,"smelting","()L"+lookup.owner+";")){factory=true;break;}
                    if(!factory)continue;
                    if(RECIPE.equals(lookup.owner)){
                        method.instructions.remove(code.get(i));
                        method.instructions.remove(code.get(i+1));lookup.desc=RESULT;
                    }else{
                        method.instructions.set(code.get(i),new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"lookupItemKey","(L"+STACK+";)I",false));
                        method.instructions.remove(code.get(i+1));
                    }
                    keys++;numericFurnace=true;
                }
            }



            if(("operate".equals(method.name)&&("()V".equals(method.desc)||"(II)V".equals(method.desc))&&
                    code.stream().anyMatch(x->x instanceof MethodInsnNode m&&"getResultFor".equals(m.name)&&RESULT.equals(m.desc)))
                    ||numericFurnace&&"smeltItem".equals(method.name)&&"()V".equals(method.desc)){
                for(int i=0;i+1<code.size();i++){
                    if(!call(code.get(i),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";")
                            ||!call(code.get(i+1),Opcodes.INVOKEVIRTUAL,ITEM,"hasContainerItem","()Z"))continue;
                    method.instructions.set(code.get(i),new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"hasContainerItem","(L"+STACK+";)Z",false));
                    method.instructions.remove(code.get(i+1));remainder++;
                }
            }
        }
        if(keys+remainder==0)return bytes;
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        Logger.info("[recipe-input] "+node.name+" lookup="+keys+" container="+remainder);
        return writer.toByteArray();
    }
    private static boolean containsAscii(byte[] bytes,String value){
        outer:for(int i=0;i<=bytes.length-value.length();i++){
            for(int j=0;j<value.length();j++)if(bytes[i+j]!=(byte)value.charAt(j))continue outer;
            return true;
        }
        return false;
    }
    private static boolean mapGet(AbstractInsnNode raw){
        return raw instanceof MethodInsnNode m&&("java/util/Map".equals(m.owner)||"java/util/HashMap".equals(m.owner)||"java/util/LinkedHashMap".equals(m.owner))
                &&(m.getOpcode()==Opcodes.INVOKEVIRTUAL||m.getOpcode()==Opcodes.INVOKEINTERFACE)
                &&"get".equals(m.name)&&"(Ljava/lang/Object;)Ljava/lang/Object;".equals(m.desc);
    }
    private static boolean call(AbstractInsnNode raw,int opcode,String owner,String name,String desc){
        return raw instanceof MethodInsnNode m&&m.getOpcode()==opcode&&owner.equals(m.owner)&&name.equals(m.name)&&desc.equals(m.desc);
    }
}
