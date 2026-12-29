package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
final class LegacyEarlyAchievementRewrite implements Opcodes {
    private static final String A="net/minecraft/core/achievement/Achievement", API="com/legacybridge/bridge/LegacyEarlyAchievementApi", PAGE="com/legacybridge/bridge/LegacyEarlyAchievementPage";
    private static final String OLD_PAGE="turniplabs/halplibe/util/achievements/AchievementPage", OLD_GUI="turniplabs/halplibe/util/achievements/GuiAchievements", OLD_HELPER="turniplabs/halplibe/helper/AchievementHelper";
    private static final String OLD_LIST="net/minecraft/core/achievement/AchievementList", NEW_LIST="net/minecraft/core/achievement/Achievements";
    private static final String BLOCK="net/minecraft/core/block/Block", ITEM="net/minecraft/core/item/Item", STACK="net/minecraft/core/item/ItemStack";
    private record Construct(MethodInsnNode call,TypeInsnNode alloc,AbstractInsnNode dup){}
    private static AbstractInsnNode previous(AbstractInsnNode n){for(n=n.getPrevious();n!=null&&n.getOpcode()<0;n=n.getPrevious());return n;}
    private static boolean legacyCtor(MethodInsnNode c){return c.getOpcode()==INVOKESPECIAL&&c.owner.equals(A)&&c.name.equals("<init>")&&(c.desc.equals("(ILjava/lang/String;IIL"+BLOCK+";L"+A+";)V")||c.desc.equals("(ILjava/lang/String;IIL"+ITEM+";L"+A+";)V")||c.desc.equals("(ILjava/lang/String;IIL"+STACK+";L"+A+";)V"));}
    static byte[] rewrite(byte[] raw,String owner){ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);boolean changed=false;
        for(MethodNode m:c.methods){List<Construct> changes=new ArrayList<>();try{
            boolean eligible=false;for(var i:m.instructions)if(i instanceof MethodInsnNode call&&legacyCtor(call))eligible=true;
            if(eligible){var frames=new Analyzer<SourceValue>(new SourceInterpreter()).analyze(c.name,m);for(var i:m.instructions){if(!(i instanceof MethodInsnNode call)||!legacyCtor(call))continue;var f=frames[m.instructions.indexOf(call)];if(f==null||f.getStackSize()<8)continue;var value=f.getStack(f.getStackSize()-7);if(value.insns.size()!=1)continue;var dup=value.insns.iterator().next();var before=previous(dup);if(dup.getOpcode()==DUP&&before instanceof TypeInsnNode alloc&&alloc.getOpcode()==NEW&&alloc.desc.equals(A))changes.add(new Construct(call,alloc,dup));}}
        }catch(AnalyzerException ex){com.legacybridge.Logger.warn("[bta-early-achievement] constructor analysis: "+ex);}
        for(var x:changes){m.instructions.remove(x.alloc);m.instructions.remove(x.dup);m.instructions.insertBefore(x.call,new LdcInsnNode(owner));x.call.setOpcode(INVOKESTATIC);x.call.owner=API;x.call.name="create";x.call.desc="(ILjava/lang/String;IILjava/lang/Object;L"+A+";Ljava/lang/String;)L"+A+";";x.call.itf=false;changed=true;}
        for(var i:m.instructions.toArray()){
            if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(OLD_LIST)&&f.name.equals("achievementList")&&f.desc.equals("Ljava/util/List;")){f.owner=NEW_LIST;changed=true;}
            if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&call.owner.equals(OLD_HELPER)&&call.name.equals("addPage")&&call.desc.equals("(L"+OLD_PAGE+";)V")){
                var ctor=previous(call);var dup=ctor==null?null:previous(ctor);var alloc=dup==null?null:previous(dup);
                if(ctor instanceof MethodInsnNode init&&init.getOpcode()==INVOKESPECIAL&&init.name.equals("<init>")&&init.desc.equals("()V")&&dup!=null&&dup.getOpcode()==DUP&&alloc instanceof TypeInsnNode type&&type.getOpcode()==NEW&&type.desc.equals(init.owner)){
                    m.instructions.set(alloc,new LdcInsnNode(Type.getObjectType(type.desc)));m.instructions.remove(dup);m.instructions.remove(ctor);call.owner=API;call.name="deferPage";call.desc="(Ljava/lang/Class;)V";
                }else{call.owner=API;call.desc="(L"+PAGE+";)V";}changed=true;
            }
        }}

        if(c.superName.equals(OLD_PAGE)) {FieldInsnNode tile=null;boolean conflicting=false;for(var m:c.methods)if(m.name.equals("getBackground")&&m.desc.startsWith("(L"+OLD_GUI+";"))for(var i:m.instructions)if(i instanceof MethodInsnNode call&&call.owner.equals(BLOCK)&&call.name.equals("getBlockTextureFromSideAndMetadata")&&call.desc.equals("(Lnet/minecraft/core/util/helper/Side;I)I")){
            var meta=previous(i);var side=meta==null?null:previous(meta);var field=side==null?null:previous(side);
            if(meta!=null&&meta.getOpcode()==ICONST_0&&side instanceof FieldInsnNode s&&s.getOpcode()==GETSTATIC&&s.name.equals("BOTTOM")&&field instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.desc.equals("L"+BLOCK+";")){if(tile==null)tile=f;else if(!tile.owner.equals(f.owner)||!tile.name.equals(f.name))conflicting=true;}else conflicting=true;
        }if(tile!=null&&!conflicting){MethodNode m=new MethodNode(ACC_PUBLIC,"legacyBackgroundBlock","()L"+BLOCK+";",null,null);m.instructions.add(new FieldInsnNode(GETSTATIC,tile.owner,tile.name,tile.desc));m.instructions.add(new InsnNode(ARETURN));c.methods.add(m);changed=true;}}

        if(!changed){String pool=new String(raw,java.nio.charset.StandardCharsets.ISO_8859_1);if(!pool.contains(OLD_PAGE)&&!pool.contains(OLD_GUI))return raw;}
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(new ClassRemapper(writer,new SimpleRemapper(Map.of(OLD_PAGE,PAGE,OLD_GUI,PAGE+"$Background"))));return writer.toByteArray();
    }
}
