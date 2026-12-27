package com.legacybridge;

import java.awt.image.BufferedImage;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;






public final class LegacyDamageItemIcons {
    public record Plan(MethodHandle selector,Map<Integer,BufferedImage> art){}
    private record ReturnValue(FieldInsnNode field,int add){
        Integer value(Object item)throws ReflectiveOperationException{
            if(field==null)return add;
            Class<?> type=Class.forName(field.owner.replace('/','.'),false,item.getClass().getClassLoader());
            Field f=null;
            for(Class<?> c=type;c!=null;c=c.getSuperclass()){
                try{f=c.getDeclaredField(field.name);break;}catch(NoSuchFieldException ignored){}
            }
            if(f==null||Modifier.isStatic(f.getModifiers())!=(field.getOpcode()==Opcodes.GETSTATIC))return null;
            f.setAccessible(true);
            return f.getInt(Modifier.isStatic(f.getModifiers())?null:item)+add;
        }
    }
    private static final Map<Method,Optional<List<ReturnValue>>> ANALYSIS=new HashMap<>();
    private static final Map<String,Plan> PLANS=new HashMap<>();
    private LegacyDamageItemIcons(){}
    public static void clear(){PLANS.clear();ANALYSIS.clear();}
    public static Plan plan(String owner,String slug){return PLANS.get(owner+":"+slug);}




    public static boolean discover(String owner,String slug,Object item,IntFunction<BufferedImage> art){
        if(item==null)return false;
        try{
            Method method=selector(item.getClass());
            if(method==null)return false;
            var returns=ANALYSIS.computeIfAbsent(method,m->Optional.ofNullable(analyze(m))).orElse(null);
            if(returns==null)return false;
            Map<Integer,BufferedImage> images=new LinkedHashMap<>();
            for(ReturnValue expression:returns){
                Integer index=expression.value(item);
                if(index==null||index<0||index>=4096)return false;
                if(images.containsKey(index))continue;
                BufferedImage image=art.apply(index);
                if(image==null)return false;
                images.put(index,image);
            }
            if(images.size()<2)return false;
            method.setAccessible(true);
            MethodHandle live=MethodHandles.lookup().unreflect(method).bindTo(item).asType(MethodType.methodType(int.class,int.class));
            PLANS.put(owner+":"+slug,new Plan(live,Collections.unmodifiableMap(images)));
            return true;
        }catch(Exception|LinkageError failure){return false;}
    }
    private static Method selector(Class<?> type){
        for(String name:new String[]{"getIconFromDamage","getItemIconFromDamage"}){
            try{
                Method m=type.getMethod(name,int.class);
                if(m.getReturnType()==int.class&&m.getDeclaringClass().getClassLoader() instanceof LegacyClassLoader)return m;
            }catch(NoSuchMethodException ignored){}
        }
        return null;
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){
        if(n==null)return null;
        do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);
        return n;
    }
    private static Integer constant(AbstractInsnNode n){
        if(n==null)return null;
        int op=n.getOpcode();
        if(op>=Opcodes.ICONST_M1&&op<=Opcodes.ICONST_5)return op-Opcodes.ICONST_0;
        if(n instanceof IntInsnNode i&&(op==Opcodes.BIPUSH||op==Opcodes.SIPUSH))return i.operand;
        if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;
        return null;
    }
    private static boolean directIntField(AbstractInsnNode n){
        if(!(n instanceof FieldInsnNode f)||!f.desc.equals("I"))return false;
        if(f.getOpcode()==Opcodes.GETSTATIC)return true;
        return f.getOpcode()==Opcodes.GETFIELD&&prev(f) instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==0;
    }
    private static ReturnValue directReturn(AbstractInsnNode n){
        AbstractInsnNode value=prev(n);
        Integer literal=constant(value);
        if(literal!=null)return new ReturnValue(null,literal);
        if(directIntField(value))return new ReturnValue((FieldInsnNode)value,0);
        if(value!=null&&(value.getOpcode()==Opcodes.IADD||value.getOpcode()==Opcodes.ISUB)){
            AbstractInsnNode offset=prev(value),field=prev(offset);
            Integer add=constant(offset);
            if(add!=null&&directIntField(field))
                return new ReturnValue((FieldInsnNode)field,value.getOpcode()==Opcodes.ISUB?-add:add);
        }
        return null;
    }
    private static List<ReturnValue> analyze(Method method){
        try{
            Class<?> c=method.getDeclaringClass();
            if(!(c.getClassLoader() instanceof LegacyClassLoader loader))return null;
            String jar=loader.jarOfClass(c.getName());
            if(jar==null)return null;
            String owner=Type.getInternalName(c),entryName=owner+".class";
            ClassNode node=new ClassNode();
            try(ZipFile zip=new ZipFile(jar)){
                var entry=zip.getEntry(entryName);
                if(entry==null)for(var candidate:Collections.list(zip.entries()))if(candidate.getName().endsWith("/"+entryName)){
                    if(entry!=null)return null;entry=candidate;
                }
                if(entry==null)return null;
                new ClassReader(zip.getInputStream(entry)).accept(node,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            }
            if(!owner.equals(node.name))return null;
            MethodNode source=null;
            for(var m:node.methods)if(m.name.equals(method.getName())&&m.desc.equals("(I)I")){source=m;break;}
            if(source==null||source.instructions.size()>512||!source.tryCatchBlocks.isEmpty())return null;
            List<ReturnValue> returns=new ArrayList<>();
            for(var n:source.instructions){
                int op=n.getOpcode();
                if(n instanceof MethodInsnNode call){



                    if(!call.owner.equals("java/util/Random")||!call.name.equals("nextBoolean")||!call.desc.equals("()Z"))return null;
                }else if(n instanceof FieldInsnNode field){
                    if(op!=Opcodes.GETFIELD&&op!=Opcodes.GETSTATIC)return null;
                    if(!(field.desc.length()==1&&"ZBCSIJFD".contains(field.desc))
                            &&!(op==Opcodes.GETSTATIC&&field.desc.equals("Ljava/util/Random;")))return null;
                }else if(n instanceof JumpInsnNode jump){
                    if(source.instructions.indexOf(jump.label)<=source.instructions.indexOf(n))return null;
                }else if(n instanceof TableSwitchInsnNode sw){
                    int at=source.instructions.indexOf(n);
                    if(source.instructions.indexOf(sw.dflt)<=at)return null;
                    for(var label:sw.labels)if(source.instructions.indexOf(label)<=at)return null;
                }else if(n instanceof LookupSwitchInsnNode sw){
                    int at=source.instructions.indexOf(n);
                    if(source.instructions.indexOf(sw.dflt)<=at)return null;
                    for(var label:sw.labels)if(source.instructions.indexOf(label)<=at)return null;
                }else if(n instanceof TypeInsnNode||n instanceof InvokeDynamicInsnNode||n instanceof MultiANewArrayInsnNode
                        ||op==Opcodes.NEWARRAY||op==Opcodes.MONITORENTER||op==Opcodes.MONITOREXIT||op==Opcodes.ATHROW
                        ||(op>=Opcodes.IASTORE&&op<=Opcodes.SASTORE))return null;
                else if(op==Opcodes.IRETURN){
                    ReturnValue value=directReturn(n);if(value==null)return null;returns.add(value);
                }
            }
            return returns.isEmpty()||returns.size()>256?null:List.copyOf(returns);
        }catch(Exception|LinkageError failure){return null;}
    }
}
