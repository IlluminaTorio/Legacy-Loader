package com.legacybridge.experimental;

import java.io.InputStream;
import java.util.LinkedHashSet;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class FutureEntryPreflight {
    private FutureEntryPreflight() {}
    public static void verify(Class<?> entry,ClassLoader loader) throws java.io.IOException,ClassNotFoundException {
        final String internal=entry.getName().replace('.','/');
        final ClassNode node=new ClassNode();
        try(InputStream in=loader.getResourceAsStream(internal+".class")){
            if(in==null)return;
            new ClassReader(in).accept(node,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        }
        if(!internal.equals(node.name))return;
        for(MethodNode m:node.methods){
            if(!m.desc.equals("()V")||!(m.name.equals("<init>")||m.name.equals("<clinit>")))continue;
            if(!m.tryCatchBlocks.isEmpty())continue;
            boolean branched=false;
            for(AbstractInsnNode i:m.instructions)if(i instanceof JumpInsnNode||i instanceof TableSwitchInsnNode||i instanceof LookupSwitchInsnNode){branched=true;break;}
            if(branched)continue;
            var required=new LinkedHashSet<String>();
            for(AbstractInsnNode i:m.instructions){
                int op=i.getOpcode();
                if(op==Opcodes.RETURN||op==Opcodes.ATHROW)break;
                if(i instanceof MethodInsnNode call&&(op==Opcodes.INVOKESTATIC||op==Opcodes.INVOKESPECIAL))required.add(call.owner);
                else if(i instanceof FieldInsnNode field&&(op==Opcodes.GETSTATIC||op==Opcodes.PUTSTATIC))required.add(field.owner);
                else if(i instanceof TypeInsnNode type&&op==Opcodes.NEW)required.add(type.desc);
                else if(i instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getSort()==Type.OBJECT)required.add(t.getInternalName());
            }
            for(String owner:required){
                if(owner.equals(internal)||owner.startsWith("["))continue;
                try{Class.forName(owner.replace('/','.'),false,loader);}
                catch(ClassNotFoundException missing){
                    throw new ClassNotFoundException("Future archive entry "+entry.getName()+" "+m.name+" requires missing class "+owner.replace('/','.')+" before initialization; registration not started",missing);
                }catch(LinkageError deferred){


                }
            }
        }
    }
}
