package com.legacybridge.bridge;
import java.io.*;import java.util.*;import java.util.zip.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.commons.*;

public final class LegacyEarlyRenderCallbacks implements Opcodes {
    private static final String OLD="net/minecraft/client/render/RenderBlocks",NEW="com/legacybridge/client/LegacyEarlyRenderBlocks",WORLD="net/minecraft/core/world/WorldSource",BLOCK="net/minecraft/core/block/Block";
    public record Callback(String className,String method,String sourceBlockType,int renderType){}
    private static final Map<String,Map<Integer,Callback>> callbacks=new HashMap<>();
    public static synchronized Callback callback(String owner,int type){var m=callbacks.get(owner);return m==null?null:m.get(type);}
    public static synchronized void scan(File file,String owner){if(callbacks.containsKey(owner))return;Map<Integer,Callback> found=new LinkedHashMap<>();
        try(ZipFile zip=new ZipFile(file)){int count=0;var entries=zip.entries();while(entries.hasMoreElements()){
            var entry=entries.nextElement();String name=entry.getName();if(!name.endsWith(".class")||!name.toLowerCase(Locale.ROOT).contains("mixin")||entry.getSize()>1024*1024)continue;if(++count>256)break;
            ClassNode c=new ClassNode();new ClassReader(zip.getInputStream(entry).readAllBytes()).accept(c,0);
            boolean oldTarget=false;if(c.invisibleAnnotations!=null)for(var annotation:c.invisibleAnnotations)if(annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")&&annotation.values!=null)for(var value:annotation.values)if(value instanceof List<?> list&&list.stream().anyMatch(x->x instanceof Type t&&t.getInternalName().equals(OLD)))oldTarget=true;
            if(!oldTarget)continue;
            for(var method:c.methods){List<AbstractInsnNode> code=new ArrayList<>();for(var i:method.instructions)if(i.getOpcode()>=0)code.add(i);
                for(int j=0;j+10<code.size();j++){
                    if(!(code.get(j) instanceof VarInsnNode v)||v.getOpcode()!=ILOAD||v.var!=2||!(code.get(j+1) instanceof IntInsnNode type)||type.getOpcode()!=BIPUSH||code.get(j+2).getOpcode()!=IF_ICMPNE)continue;
                    for(int k=j+3;k<Math.min(code.size(),j+15);k++)if(code.get(k) instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&call.desc.startsWith("(L"+OLD+";L"+WORLD+";L")&&call.desc.endsWith(";III)Z")){
                        if(k+2>=code.size()||!(code.get(k+1) instanceof MethodInsnNode box)||!box.owner.equals("java/lang/Boolean")||!box.name.equals("valueOf")||!(code.get(k+2) instanceof MethodInsnNode cir)||!cir.owner.equals("org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable")||!cir.name.equals("setReturnValue"))continue;
                        Type[] args=Type.getArgumentTypes(call.desc);if(args.length!=6||zip.getEntry(call.owner+".class")==null||zip.getEntry(args[2].getInternalName()+".class")==null)continue;
                        Callback value=new Callback(call.owner,call.name,args[2].getInternalName(),type.operand);if(found.putIfAbsent(type.operand,value)!=null&&!found.get(type.operand).equals(value))throw new IllegalStateException("Conflicting historical source render callbacks");
                    }
                }
            }
        }}catch(Exception ex){com.legacybridge.Logger.warn("[bta-early-render] source callback scan "+owner+": "+ex);found.clear();}
        callbacks.put(owner,Map.copyOf(found));if(!found.isEmpty())com.legacybridge.Logger.info("[bta-early-render] original callbacks "+owner+": "+found);
    }
    static byte[] rewrite(byte[] raw,String owner){Map<Integer,Callback> map=callbacks.get(owner);if(map==null||map.isEmpty())return raw;
        ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);var target=map.values().stream().filter(x->x.className.equals(c.name)).findFirst().orElse(null);if(target==null)return raw;
        boolean changed=false;
        for(var m:c.methods){if(!m.name.equals(target.method)||!m.desc.startsWith("(L"+OLD+";L"+WORLD+";"))continue;
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call){
                if(call.name.equals("setBlockBounds")&&call.desc.equals("(FFFFFF)V")){call.setOpcode(INVOKESTATIC);call.owner=NEW;call.name="setBounds";call.desc="(Ljava/lang/Object;FFFFFF)V";call.itf=false;changed=true;}
                else if(call.owner.equals(OLD)&&call.name.equals("renderStandardBlock")&&call.desc.equals("(L"+BLOCK+";III)Z")){call.desc="(Ljava/lang/Object;III)Z";changed=true;}
            }
        }
        if(!changed)return raw;ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(new ClassRemapper(writer,new SimpleRemapper(Map.of(OLD,NEW))));return writer.toByteArray();
    }
}
