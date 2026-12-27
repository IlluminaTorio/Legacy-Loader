package com.legacybridge.bridge;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.zip.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class Legacy73HeadAttachment {
    public static final String METADATA="META-INF/legacybridge-head-attachment.txt";
    private static final String TARGET="net/minecraft/client/render/entity/MobRendererBiped";
    private static final Map<String,Spec> SPECS=new ConcurrentSkipListMap<>();
    private Legacy73HeadAttachment(){}
    private static final class Spec {
        final String owner,method,field;
        volatile Class<?> iface;
        volatile java.lang.reflect.Method getter;
        volatile Block<?> block;
        Spec(String owner,String method,String field){this.owner=owner;this.method=method;this.field=field;}
        ItemStack attachment(Mob mob){
            try{
                if(iface==null){Class<?> type=Class.forName(owner.replace('/','.'),false,mob.getClass().getClassLoader());
                    java.lang.reflect.Method found=type.getMethod(method);
                    if(!type.isInterface()||found.getReturnType()!=boolean.class)return null;
                    getter=found;iface=type;
                }
                if(!iface.isInstance(mob)||!Boolean.TRUE.equals(getter.invoke(mob)))return null;
                if(block==null){Object value=Blocks.class.getField(field).get(null);if(!(value instanceof Block<?> b))return null;block=b;}
                return block.getDefaultStack();
            }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return null;}
        }
    }
    public static ItemStack attachment(Mob mob){
        if(mob!=null)for(Spec s:SPECS.values()){ItemStack stack=s.attachment(mob);if(stack!=null)return stack;}
        return null;
    }
    static void registerMetadata(String expected,byte[] raw){
        if(raw==null||raw.length>1024)return;
        String[] parts=new String(raw,StandardCharsets.UTF_8).split("\n");
        if(parts.length!=4||!expected.equals(parts[0])||!parts[1].matches("[A-Za-z0-9_$/]+")||!parts[2].matches("[A-Za-z0-9_$]+")||!parts[3].matches("[A-Z0-9_]+"))return;
        SPECS.put(expected,new Spec(parts[1],parts[2],parts[3]));
    }
    private static Object value(AnnotationNode a,String key){if(a.values!=null)for(int i=0;i<a.values.size();i+=2)if(key.equals(a.values.get(i)))return a.values.get(i+1);return null;}
    private static boolean sourceInjection(MethodNode m){
        List<AnnotationNode> as=new ArrayList<>();if(m.visibleAnnotations!=null)as.addAll(m.visibleAnnotations);if(m.invisibleAnnotations!=null)as.addAll(m.invisibleAnnotations);
        for(AnnotationNode a:as)if(a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")){
            Object v=value(a,"method");if(v instanceof List<?> list&&list.size()==1)v=list.get(0);
            Object at=value(a,"at");if(at instanceof List<?> list&&list.size()==1)at=list.get(0);
            if("renderAdditional(Lnet/minecraft/core/entity/Mob;F)V".equals(v)&&at instanceof AnnotationNode n&&"HEAD".equals(value(n,"value")))return true;
        }
        return false;
    }
    private static AbstractInsnNode prior(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    private static boolean op(AbstractInsnNode n,int code){return n!=null&&n.getOpcode()==code;}
    private static boolean number(AbstractInsnNode n,float f){return n instanceof LdcInsnNode l&&l.cst instanceof Float a&&a==f;}
    private static boolean method(AbstractInsnNode n,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean standardHeadTransform(MethodNode m){
        boolean bone=false,translate=false,rotate=false,scale=false,render=false,push=false,pop=false;
        for(AbstractInsnNode n:m.instructions){
            if(method(n,"net/minecraft/client/render/model/Cube","translateTo","(F)V")&&number(prior(n),.0625f)&&prior(prior(n)) instanceof FieldInsnNode f&&f.name.equals("head")&&f.owner.equals("net/minecraft/client/render/model/ModelBiped"))bone=true;
            if(method(n,"org/lwjgl/opengl/GL11","glPushMatrix","()V"))push=true;
            if(method(n,"org/lwjgl/opengl/GL11","glPopMatrix","()V"))pop=true;
            if(method(n,"org/lwjgl/opengl/GL11","glTranslatef","(FFF)V")&&op(prior(n),Opcodes.FCONST_0)&&number(prior(prior(n)),-.25f)&&op(prior(prior(prior(n))),Opcodes.FCONST_0))translate=true;
            if(method(n,"org/lwjgl/opengl/GL11","glRotatef","(FFFF)V")&&op(prior(n),Opcodes.FCONST_0)&&op(prior(prior(n)),Opcodes.FCONST_1)&&op(prior(prior(prior(n))),Opcodes.FCONST_0)&&number(prior(prior(prior(prior(n)))),180f))rotate=true;
            if(method(n,"org/lwjgl/opengl/GL11","glScalef","(FFF)V")&&prior(n) instanceof VarInsnNode a&&a.getOpcode()==Opcodes.FLOAD&&op(prior(a),Opcodes.FNEG)&&prior(prior(a)) instanceof VarInsnNode b&&b.var==a.var&&prior(b) instanceof VarInsnNode c&&c.var==a.var){
                int stores=0;boolean exact=false;for(AbstractInsnNode i:m.instructions)if(i instanceof VarInsnNode v&&v.var==a.var&&v.getOpcode()==Opcodes.FSTORE){stores++;exact=number(prior(v),.625f);}scale=stores==1&&exact;
            }
            if(method(n,"net/minecraft/client/render/item/model/ItemModel","renderItem","(Lnet/minecraft/client/render/tessellator/Tessellator;Lnet/minecraft/client/render/ItemRenderer;Lnet/minecraft/core/entity/Mob;Lnet/minecraft/core/item/ItemStack;)V"))render=true;
        }
        return bone&&translate&&rotate&&scale&&render&&push&&pop;
    }
    static byte[] prepare(String mod,File source){
        try(ZipFile zip=new ZipFile(source)){
            Spec found=null;Enumeration<? extends ZipEntry> entries=zip.entries();
            while(entries.hasMoreElements()){
                ZipEntry entry=entries.nextElement();if(!entry.getName().endsWith(".class"))continue;
                ClassNode cn=new ClassNode();try(InputStream in=zip.getInputStream(entry)){new ClassReader(in).accept(cn,0);}
                if(!MixinRemap73.mixinTargets(cn).equals(List.of(TARGET)))continue;
                for(MethodNode m:cn.methods)if(sourceInjection(m)&&standardHeadTransform(m))for(AbstractInsnNode n:m.instructions){
                    if(!(n instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEINTERFACE||!call.desc.equals("()Z"))continue;
                    if(!(prior(call) instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST||!cast.desc.equals(call.owner))continue;
                    if(!(prior(cast) instanceof VarInsnNode arg)||arg.getOpcode()!=Opcodes.ALOAD||arg.var!=1)continue;
                    if(!(prior(arg) instanceof JumpInsnNode guard)||guard.getOpcode()!=Opcodes.IFEQ||!(prior(guard) instanceof TypeInsnNode inst)||inst.getOpcode()!=Opcodes.INSTANCEOF||!inst.desc.equals(call.owner))continue;
                    if(!(next(call) instanceof JumpInsnNode condition)||condition.getOpcode()!=Opcodes.IFEQ)continue;
                    if(!(next(condition) instanceof FieldInsnNode block)||block.getOpcode()!=Opcodes.GETSTATIC||!block.owner.equals("net/minecraft/core/block/Blocks")||!block.desc.equals("Lnet/minecraft/core/block/Block;"))continue;
                    if(!method(next(block),"net/minecraft/core/block/Block","getDefaultStack","()Lnet/minecraft/core/item/ItemStack;"))continue;
                    ZipEntry owner=zip.getEntry(call.owner+".class");if(owner==null)continue;
                    ClassNode api=new ClassNode();try(InputStream in=zip.getInputStream(owner)){new ClassReader(in).accept(api,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
                    if((api.access&Opcodes.ACC_INTERFACE)==0||api.methods.stream().noneMatch(v->v.name.equals(call.name)&&v.desc.equals(call.desc)))continue;
                    if(found!=null)return null;found=new Spec(call.owner,call.name,block.name);
                }
            }
            if(found==null)return null;
            byte[] raw=(mod+"\n"+found.owner+"\n"+found.method+"\n"+found.field).getBytes(StandardCharsets.UTF_8);registerMetadata(mod,raw);
            com.legacybridge.Logger.info("[bta73] "+mod+" proven original head attachment "+found.owner+"."+found.method+" -> "+found.field);
            return raw;
        }catch(IOException|RuntimeException|LinkageError ex){return null;}
    }
}
