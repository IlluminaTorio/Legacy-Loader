package com.legacybridge.bridge;
import java.util.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
final class LegacyEarlyItemConstructionRewrite implements Opcodes {
    private static final String API="com/legacybridge/bridge/LegacyEarlyItemConstruction",I="net/minecraft/core/item/Item",H="turniplabs/halplibe/helper/ItemHelper",T="turniplabs/halplibe/helper/TextureHelper";
    private static AbstractInsnNode prev(AbstractInsnNode n){for(n=n.getPrevious();n!=null&&n.getOpcode()<0;n=n.getPrevious());return n;}
    private static boolean lateTags(MethodNode m){if(!m.desc.equals("()V")||(m.access&ACC_PRIVATE)==0||(m.access&ACC_STATIC)!=0)return false;boolean tags=false,stock=false;
        for(var i:m.instructions){if(i instanceof FieldInsnNode f){if(f.getOpcode()!=GETSTATIC)return false;if(f.owner.equals(I)||f.owner.equals("net/minecraft/core/item/Items"))stock=true;}
            if(i instanceof MethodInsnNode call){if(!call.owner.equals(I)||!call.name.equals("withTags")||!call.desc.equals("([Lnet/minecraft/core/data/tag/Tag;)L"+I+";"))return false;tags=true;}
            if(i instanceof JumpInsnNode||i instanceof InvokeDynamicInsnNode||i instanceof LookupSwitchInsnNode||i instanceof TableSwitchInsnNode)return false;
        }return tags&&stock;}
    static byte[] rewrite(byte[] raw,String owner){ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);boolean changed=false;Set<String> deferred=new HashSet<>();for(var m:c.methods)if(lateTags(m))deferred.add(m.name);
        for(MethodNode m:c.methods){ boolean has=false;for(var i:m.instructions)if(i instanceof MethodInsnNode call&&oldCreate(call))has=true;
            if(has)try{var frames=new Analyzer<SourceValue>(new SourceInterpreter()).analyze(c.name,m);var original=m.instructions.toArray();for(int index=0;index<original.length;index++){var i=original[index];
                if(!(i instanceof MethodInsnNode call)||!oldCreate(call))continue;int len=Type.getArgumentTypes(call.desc).length;var f=frames[index];if(f==null||f.getStackSize()<len)continue;int base=f.getStackSize()-len;
                var item=f.getStack(base+1);var k=f.getStack(base+2);var mod=f.getStack(base);

                while(item.insns.size()==1&&item.insns.iterator().next() instanceof MethodInsnNode fluent&&fluent.owner.equals(I)&&fluent.name.equals("setMaxStackSize")&&fluent.desc.equals("(I)L"+I+";")){
                    int at=-1;for(int a=0;a<original.length;a++)if(original[a]==fluent){at=a;break;}
                    if(at<0||frames[at]==null||frames[at].getStackSize()<2)break;item=frames[at].getStack(frames[at].getStackSize()-2);
                }if(item.insns.size()!=1||k.insns.size()!=1||mod.insns.size()!=1)continue;
                var dup=item.insns.iterator().next();var before=prev(dup);
                if(dup.getOpcode()!=DUP||!(before instanceof TypeInsnNode alloc)||alloc.getOpcode()!=NEW||!(k.insns.iterator().next() instanceof LdcInsnNode key)||!(key.cst instanceof String text))continue;
                int allocation=-1;for(int a=0;a<original.length;a++)if(original[a]==alloc){allocation=a;break;}
                if(allocation<0||frames[allocation]==null||frames[allocation].getStackSize()==0||!frames[allocation].getStack(frames[allocation].getStackSize()-1).insns.equals(mod.insns))continue;
                InsnList pre=new InsnList();pre.add(new InsnNode(DUP));pre.add(new LdcInsnNode(owner));pre.add(new LdcInsnNode(text));pre.add(new MethodInsnNode(INVOKESTATIC,API,"beginVerified","(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",false));m.instructions.insertBefore(alloc,pre);call.owner=API;changed=true;
            }}catch(AnalyzerException ex){com.legacybridge.Logger.warn("[bta-early] original ItemHelper constructor analysis: "+ex);}
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call){
                if(call.owner.equals(c.name)&&call.desc.equals("()V")&&deferred.contains(call.name)&&(call.getOpcode()==INVOKESPECIAL||call.getOpcode()==INVOKEVIRTUAL)){
                    m.instructions.insertBefore(call,new LdcInsnNode(Type.getObjectType(c.name)));m.instructions.insertBefore(call,new LdcInsnNode(call.name));call.setOpcode(INVOKESTATIC);call.owner=API;call.name="deferLate";call.desc="(Ljava/lang/Object;Ljava/lang/Class;Ljava/lang/String;)V";call.itf=false;changed=true;continue;
                }
                if(call.getOpcode()==INVOKESPECIAL&&call.name.equals("<init>")&&(call.owner.equals("net/minecraft/core/item/ItemArmor")&&call.desc.equals("(Ljava/lang/String;ILnet/minecraft/core/item/material/ArmorMaterial;I)V")||call.owner.equals("net/minecraft/core/item/ItemPlaceable")&&call.desc.equals("(Ljava/lang/String;ILnet/minecraft/core/block/Block;)V"))){
                    boolean armor=call.owner.endsWith("ItemArmor");int shape=m.maxLocals++,object=m.maxLocals++,id=m.maxLocals++,name=m.maxLocals++;InsnList fix=new InsnList();if(armor)fix.add(new VarInsnNode(ISTORE,shape));fix.add(new VarInsnNode(ASTORE,object));fix.add(new VarInsnNode(ISTORE,id));fix.add(new VarInsnNode(ASTORE,name));fix.add(new VarInsnNode(ALOAD,name));fix.add(new MethodInsnNode(INVOKESTATIC,API,"explicitName","(Ljava/lang/String;)Ljava/lang/String;",false));fix.add(new MethodInsnNode(INVOKESTATIC,API,"namespaceStringAndClear","()Ljava/lang/String;",false));fix.add(new VarInsnNode(ILOAD,id));fix.add(new MethodInsnNode(INVOKESTATIC,API,"id","(I)I",false));fix.add(new VarInsnNode(ALOAD,object));
                    if(armor){fix.add(new VarInsnNode(ILOAD,shape));fix.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyCatalyst1NativeApi","oldArmorShape","(I)Lnet/minecraft/core/enums/IArmorShape;",false));call.desc="(Ljava/lang/String;Ljava/lang/String;ILnet/minecraft/core/item/material/ArmorMaterial;Lnet/minecraft/core/enums/IArmorShape;)V";}else call.desc="(Ljava/lang/String;Ljava/lang/String;ILnet/minecraft/core/block/Block;)V";m.instructions.insertBefore(call,fix);changed=true;
                }else if(call.getOpcode()==INVOKESPECIAL&&call.owner.equals(I)&&call.name.equals("<init>")&&call.desc.equals("(I)V")){
                    int slot=m.maxLocals++;InsnList fix=new InsnList();fix.add(new VarInsnNode(ISTORE,slot));fix.add(new MethodInsnNode(INVOKESTATIC,API,"namespace","()Lnet/minecraft/core/util/collection/NamespaceID;",false));fix.add(new MethodInsnNode(INVOKESTATIC,API,"translation","()Ljava/lang/String;",false));fix.add(new VarInsnNode(ILOAD,slot));fix.add(new MethodInsnNode(INVOKESTATIC,API,"id","(I)I",false));m.instructions.insertBefore(call,fix);call.desc="(Lnet/minecraft/core/util/collection/NamespaceID;Ljava/lang/String;I)V";changed=true;
                }else if(call.getOpcode()==INVOKESTATIC&&call.owner.equals(T)&&call.name.equals("getOrCreateItemTexture")&&call.desc.equals("(Ljava/lang/String;Ljava/lang/String;)[I")){call.owner=API;changed=true;}
                else if(call.getOpcode()==INVOKESTATIC&&call.owner.equals(I)&&call.name.equals("iconCoordToIndex")&&call.desc.equals("(II)I")){call.owner=API;changed=true;}
            }
        }if(!changed)return raw;ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
    }
    private static boolean oldCreate(MethodInsnNode c){return c.getOpcode()==INVOKESTATIC&&c.owner.equals(H)&&c.name.equals("createItem")&&(c.desc.equals("(Ljava/lang/String;L"+I+";Ljava/lang/String;)L"+I+";")||c.desc.equals("(Ljava/lang/String;L"+I+";Ljava/lang/String;Ljava/lang/String;)L"+I+";"));}
}
