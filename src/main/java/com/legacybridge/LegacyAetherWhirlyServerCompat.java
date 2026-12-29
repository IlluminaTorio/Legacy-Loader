package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.Random;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyAetherWhirlyServerCompat {
    private static final String ORIGINAL="1cc066971c9fb5c9c18f62809974f47c65418fb1d826aaa5a27823af832374c5";
    private static final String NAME="Whirly", SELF="com/legacybridge/LegacyAetherWhirlyServerCompat";
    private LegacyAetherWhirlyServerCompat(){}

    public static void consumeParticleRolls(Random r,boolean targeted,Object target){int n=(!targeted&&target==null)?2:3;for(int i=0;i<3*n;i++)r.nextFloat();}
    public static byte[] remapOriginal(byte[] b){
        boolean dedicated=net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER;
        ClassReader reader=new ClassReader(b);if(!NAME.equals(reader.getClassName()))return b;
        try{
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(!ORIGINAL.equals(hash)){Logger.warn("[aether] dedicated Whirly source differs from verified 1.02: "+hash);return b;}
            ClassNode n=new ClassNode();reader.accept(n,ClassReader.EXPAND_FRAMES);
            if(!dedicated)return clientVisual(reader,n);
            if(!n.fields.removeIf(f->f.name.equals("Enty")&&f.desc.equals("Ldn;")))throw new IllegalStateException("source particle renderer field missing");
            MethodNode ctor=exact(n,"<init>","(Lfd;)V"),tick=exact(n,"f_","()V"),remove=exact(n,"K","()V");

            cut(ctor,line(ctor,30),line(ctor,31),null,false);

            InsnList rolls=new InsnList();rolls.add(new VarInsnNode(Opcodes.ALOAD,0));rolls.add(new FieldInsnNode(Opcodes.GETFIELD,NAME,"bs","Ljava/util/Random;"));rolls.add(new VarInsnNode(Opcodes.ILOAD,1));rolls.add(new VarInsnNode(Opcodes.ALOAD,0));rolls.add(new FieldInsnNode(Opcodes.GETFIELD,NAME,"d","Lsn;"));rolls.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"consumeParticleRolls","(Ljava/util/Random;ZLjava/lang/Object;)V",false));
            cut(tick,line(tick,94),line(tick,126),rolls,true);
            cut(tick,line(tick,190),line(tick,210),null,false);

            if(!remove.tryCatchBlocks.isEmpty())throw new IllegalStateException("unexpected source cleanup exception path");
            remove.instructions.clear();remove.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));remove.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"EntityAetherAnimal","K","()V",false));remove.instructions.add(new InsnNode(Opcodes.RETURN));clearDebug(remove);
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);
            Logger.info("[aether] dedicated original Whirly particle presentation removed; source physical tick retained");return writer.toByteArray();
        }catch(Exception e){Logger.warn("[aether] dedicated Whirly exact transform rejected: "+e);return b;}
    }


    private static byte[] clientVisual(ClassReader reader,ClassNode n){
        MethodNode source=exact(n,"f_","()V");
        MethodNode visual=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"legacybridge$remoteWhirlyParticles","(Z)V",null,null);
        source.accept(visual);
        LabelNode first=(LabelNode)visual.instructions.getFirst();
        InsnList setup=new InsnList();setup.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/util/Collections","emptyList","()Ljava/util/List;",false));setup.add(new VarInsnNode(Opcodes.ASTORE,2));
        cut(visual,first,line(visual,94),setup,true);
        AbstractInsnNode flag=nextOpcode(line(visual,94)),jump=nextOpcode(flag),self=nextOpcode(jump),target=nextOpcode(self),targetJump=nextOpcode(target);
        if(!(flag instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&v.var==1)||!(jump instanceof JumpInsnNode j&&j.getOpcode()==Opcodes.IFNE)||!(self instanceof VarInsnNode a&&a.getOpcode()==Opcodes.ALOAD&&a.var==0)||!(target instanceof FieldInsnNode f&&f.owner.equals(NAME)&&f.name.equals("d")&&f.desc.equals("Lsn;"))||!(targetJump instanceof JumpInsnNode k&&k.getOpcode()==Opcodes.IFNONNULL&&k.label==j.label))throw new IllegalStateException("source visual branch differs");

        visual.instructions.remove(self);visual.instructions.remove(target);visual.instructions.remove(targetJump);
        cut(visual,line(visual,130),line(visual,190),null,false);
        n.methods.add(visual);ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);n.accept(writer);
        Logger.info("[aether] original Whirly remote presentation clone linked");return writer.toByteArray();
    }
    private static AbstractInsnNode nextOpcode(AbstractInsnNode ins){do{ins=ins.getNext();}while(ins!=null&&ins.getOpcode()<0);return ins;}
    private static MethodNode exact(ClassNode n,String name,String desc){return n.methods.stream().filter(m->m.name.equals(name)&&m.desc.equals(desc)).findFirst().orElseThrow();}
    private static LabelNode line(MethodNode m,int number){for(var ins:m.instructions)if(ins instanceof LineNumberNode ln&&ln.line==number)return ln.start;throw new IllegalStateException("missing source line "+number);}
    private static void clearDebug(MethodNode m){if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;}
    private static void cut(MethodNode m,LabelNode start,LabelNode end,InsnList replacement,boolean keepStart){
        AbstractInsnNode first=start;
        if(keepStart){first=start.getNext();while(first!=null&&first!=end&&first.getOpcode()<0)first=first.getNext();}
        var doomed=new HashSet<AbstractInsnNode>();
        for(var ins=first;ins!=end;ins=ins.getNext()){if(ins==null)throw new IllegalStateException("invalid presentation range");doomed.add(ins);}
        if(doomed.isEmpty())throw new IllegalStateException("empty presentation range");

        for(var ins:m.instructions.toArray())if(!doomed.contains(ins)){
            if(ins instanceof JumpInsnNode j&&doomed.contains(j.label)){if(j.label!=start)throw new IllegalStateException("external branch into presentation");j.label=end;}
            if(ins instanceof LookupSwitchInsnNode l){if(doomed.contains(l.dflt)||l.labels.stream().anyMatch(doomed::contains))throw new IllegalStateException("switch into presentation");}
            if(ins instanceof TableSwitchInsnNode t){if(doomed.contains(t.dflt)||t.labels.stream().anyMatch(doomed::contains))throw new IllegalStateException("switch into presentation");}
        }
        if(m.tryCatchBlocks.stream().anyMatch(t->doomed.contains(t.start)||doomed.contains(t.end)||doomed.contains(t.handler)))throw new IllegalStateException("exception path into presentation");
        for(var ins:m.instructions.toArray())if(doomed.contains(ins))m.instructions.remove(ins);
        if(replacement!=null)m.instructions.insertBefore(end,replacement);
        clearDebug(m);
    }
}
