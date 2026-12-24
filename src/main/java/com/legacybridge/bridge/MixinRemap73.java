package com.legacybridge.bridge;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.FrameNode;

   
                                                   
  
                                                                        
                                               
                                                                      
                                                                          
                                                               
  
                                                                          
                
                                                                      
                                               
                                                                         
                                                                       
                                                                  
                                                                         
                                                    
  
                                                                             
                                                                        
   
public final class MixinRemap73 {

                                                                         
        static Map<String, Map<String, Map<String, String>>> sigDrift =
                        new HashMap<String, Map<String, Map<String, String>>>();

                                                                    
        static Map<String, Map<String, String>> finalMethods =
                        new HashMap<String, Map<String, String>>();

                                                                               
        static Map<String, Map<String, Map<String, String>>> finalRedirects =
                        new HashMap<String, Map<String, Map<String, String>>>();

                                                                          
                                                                  
                                                                          
                                                                              
        static Map<String, String> methodRenames = new HashMap<String, String>();

                                                                    
                                                                    
        static Map<String, String> fieldRenames = new HashMap<String, String>();

                                                                        
        private static final Set<String> INJECT_ANNOS = new HashSet<String>();
        static {
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/Inject;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/Redirect;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/ModifyArg;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/ModifyArgs;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/ModifyVariable;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/ModifyConstant;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/injection/Accessor;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/Overwrite;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/gen/Accessor;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/gen/Invoker;");
                INJECT_ANNOS.add("Lorg/spongepowered/asm/mixin/Shadow;");
        }

        private MixinRemap73() {
        }

                                                                        
                                                               
                                                               
                                                                          
                                                                           
                                                                                
                                                                            
        public static List<String> mixinTargets(ClassNode cn) {
                List<String> out = new ArrayList<String>();
                for (AnnotationNode an : annos(cn.visibleAnnotations, cn.invisibleAnnotations)) {
                        if (!"Lorg/spongepowered/asm/mixin/Mixin;".equals(an.desc)) continue;
                        if (an.values == null) continue;
                        for (int i = 0; i < an.values.size() - 1; i += 2) {
                                if ("value".equals(an.values.get(i))) {
                                        Object v = an.values.get(i + 1);
                                        if (v instanceof List) {
                                                for (Object t : (List<?>) v) {
                                                        if (t instanceof org.objectweb.asm.Type) {
                                                                out.add(((org.objectweb.asm.Type) t).getInternalName());
                                                        }
                                                }
                                        }
                                }
                        }
                }
                return out;
        }

                                                                         
                                                                         
                                                                   
        private static List<AnnotationNode> annos(List<AnnotationNode> a, List<AnnotationNode> b) {
                if (a == null || a.isEmpty()) return b == null ? java.util.Collections.<AnnotationNode>emptyList() : b;
                if (b == null || b.isEmpty()) return a;
                List<AnnotationNode> m = new ArrayList<AnnotationNode>(a.size() + b.size());
                m.addAll(a);
                m.addAll(b);
                return m;
        }

                                                                             
                                                   
                                                                            
                                                                             
                                                                          
                                                                     
                                                                           
                                                                         
                                                                          
                                           
        private static ClassWriter framesWriter() {
                return new ClassWriter(ClassWriter.COMPUTE_FRAMES) {
                        @Override
                        protected String getCommonSuperClass(String a, String b) {
                                if (a.equals(b)) return a;
                                                                              
                                                                             
                                                                               
                                                                             
                                                                                 
                                                                            
                                                                            
                                                
                                try {
                                        java.util.Set<String> ca = typeClosureBytes(a);
                                        if (ca.contains(b)) return b;
                                        java.util.Set<String> cb = typeClosureBytes(b);
                                        if (cb.contains(a)) return a;
                                        for (String s : ca) {
                                                if (!"java/lang/Object".equals(s) && cb.contains(s)) {
                                                                                            
                                                                                                
                                                                                              
                                                                                          
                                                                             
                                                        if (!isInterfaceBytes(s)) return s;
                                                }
                                        }
                                } catch (Throwable ignored) {
                                }
                                return "java/lang/Object";
                        }
                };
        }

        public static byte[] processMixin(byte[] remappedBytes, Map<String, String> classRenames) {
                ClassNode cn = new ClassNode();
                new ClassReader(remappedBytes).accept(cn, 0);
                List<String> targets = mixinTargets(cn);
                if (targets.isEmpty()) return remappedBytes;

                                                                       
                Map<String, String> rev = new HashMap<String, String>();
                for (Map.Entry<String, String> e : classRenames.entrySet()) {
                        rev.put(e.getValue(), e.getKey());
                }

                boolean changed = false;
                for (MethodNode mn : cn.methods) {
                                                                                    
                        List<AnnotationNode> ma = annos(mn.visibleAnnotations, mn.invisibleAnnotations);
                        if (!ma.isEmpty()) {
                                for (AnnotationNode an : ma) {
                                        if (rewriteAnnotation(an, targets, rev)) changed = true;
                                }
                        }
                                                                                  
                                                                                     
                                                                             
                                                                            
                        try {
                                if (adaptWrapOperationDroppedArgs(cn, mn, rev)) changed = true;
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[bta73] wrapop adaptation failed on "
                                                + cn.name + "." + mn.name + ": " + t);
                        }
                                                                   
                        String newDesc = adaptHandlerDescriptor(cn, mn, targets, rev);
                        if (newDesc != null) {
                                if (adaptHandlerBody(mn, newDesc)) {
                                        mn.desc = newDesc;
                                        changed = true;
                                }
                        }
                                                                                  
                                                                     
                                                                                 
                        try {
                                if (localizeDecoratorLocals(cn, mn, targets)) changed = true;
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[bta73] local-sugar fix failed on "
                                                + cn.name + "." + mn.name + ": " + t);
                        }
                }
                                                                                
                                                                         
                                                                               
                                                                             
                                                                         
                                                                              
                try {
                        if (wrapHandlersWithGuard(cn)) changed = true;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] handler guard failed on "
                                        + cn.name + ": " + t);
                }
                if (!changed) return remappedBytes;
                trimParamAnnotations(cn);
                ClassWriter cw = framesWriter();
                try {
                        cn.accept(cw);
                } catch (Throwable t) {
                        StringBuilder dbg = new StringBuilder("[bta73] processMixin accept failed on "
                                        + cn.name + ": " + t + "\n");
                        for (MethodNode mn : cn.methods) {
                                dbg.append("  ").append(mn.name).append(mn.desc)
                                                .append(" len=").append(mn.desc.length()).append("\n");
                        }
                        com.legacybridge.Logger.warn(dbg.toString());
                        throw t;
                }
                return cw.toByteArray();
        }

                                                                            
                                                                             
                                                                              
                                                                         
                                                                           
                                       
        @SuppressWarnings("unchecked")
        private static boolean wrapHandlersWithGuard(ClassNode cn) {
                boolean changed = false;
                for (MethodNode m : cn.methods) {
                        List<AnnotationNode> annos = annos(m.visibleAnnotations, m.invisibleAnnotations);
                        if (annos == null || annos.isEmpty()) continue;
                        boolean injector = false;
                        for (AnnotationNode an : annos) {
                                if (an.desc != null && (an.desc.contains("org/spongepowered/asm/mixin/injection")
                                                || an.desc.contains("com/llamalad7/mixinextras"))) {
                                        injector = true;
                                        break;
                                }
                        }
                        if (!injector) continue;
                        if (m.instructions == null || m.instructions.size() == 0) continue;
                        Type ret = Type.getReturnType(m.desc);
                        int slot = 0;
                        if ((m.access & Opcodes.ACC_STATIC) == 0) slot = 1;
                        for (Type a : Type.getArgumentTypes(m.desc)) slot += a.getSize();
                        org.objectweb.asm.tree.LabelNode start = new org.objectweb.asm.tree.LabelNode();
                        org.objectweb.asm.tree.LabelNode end = new org.objectweb.asm.tree.LabelNode();
                        org.objectweb.asm.tree.LabelNode handler = new org.objectweb.asm.tree.LabelNode();
                        m.tryCatchBlocks.add(new org.objectweb.asm.tree.TryCatchBlockNode(
                                        start, end, handler, "java/lang/Throwable"));
                        InsnList pre = new InsnList();
                        pre.add(start);
                        m.instructions.insert(pre);
                        InsnList post = new InsnList();
                        post.add(end);
                        post.add(handler);
                        post.add(new VarInsnNode(Opcodes.ASTORE, slot));
                        post.add(new LdcInsnNode(cn.name + "." + m.name));
                        post.add(new VarInsnNode(Opcodes.ALOAD, slot));
                        post.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                        "com/legacybridge/bridge/LegacyBTA73Bridge", "mixinHandlerFailed",
                                        "(Ljava/lang/String;Ljava/lang/Throwable;)V", false));
                        switch (ret.getSort()) {
                                case Type.VOID: post.add(new InsnNode(Opcodes.RETURN)); break;
                                case Type.BOOLEAN: case Type.CHAR: case Type.BYTE: case Type.SHORT: case Type.INT:
                                        post.add(new InsnNode(Opcodes.ICONST_0)); post.add(new InsnNode(Opcodes.IRETURN)); break;
                                case Type.FLOAT: post.add(new InsnNode(Opcodes.FCONST_0)); post.add(new InsnNode(Opcodes.FRETURN)); break;
                                case Type.LONG: post.add(new InsnNode(Opcodes.LCONST_0)); post.add(new InsnNode(Opcodes.LRETURN)); break;
                                case Type.DOUBLE: post.add(new InsnNode(Opcodes.DCONST_0)); post.add(new InsnNode(Opcodes.DRETURN)); break;
                                default: post.add(new InsnNode(Opcodes.ACONST_NULL)); post.add(new InsnNode(Opcodes.ARETURN)); break;
                        }
                        m.instructions.add(post);
                        m.maxLocals = Math.max(m.maxLocals, slot + 1);
                        changed = true;
                }
                return changed;
        }

                                                        
        private static final String LOCAL_ANNO = "Lcom/llamalad7/mixinextras/sugar/Local;";

                                                                         
                                                                               
                                                                          
                                                                      
                                                               
                                                                           
                                                                       
          
                                                                         
                                  
                                                    
                                                    
                                                                  
                                                                           
                                                                            
                                                                             
                                                                         
        @SuppressWarnings("unchecked")
        private static boolean localizeDecoratorLocals(ClassNode cn, MethodNode mn, List<String> targets) {
                boolean isDecorator = false;
                for (String t : targets) {
                        if (t.indexOf("ChunkDecorator") >= 0) { isDecorator = true; break; }
                }
                if (!isDecorator) return false;
                boolean hasInject = false;
                for (AnnotationNode an : annos(mn.visibleAnnotations, mn.invisibleAnnotations)) {
                        if ("Lorg/spongepowered/asm/mixin/injection/Inject;".equals(an.desc)) {
                                hasInject = true; break;
                        }
                }
                if (!hasInject) return false;

                org.objectweb.asm.Type[] args = org.objectweb.asm.Type.getArgumentTypes(mn.desc);
                int n = args.length;
                                                    
                List<List<AnnotationNode>> pannos = new ArrayList<List<AnnotationNode>>(n);
                for (int i = 0; i < n; i++) {
                        List<AnnotationNode> l = new ArrayList<AnnotationNode>();
                        if (mn.visibleParameterAnnotations != null && i < mn.visibleParameterAnnotations.length
                                        && mn.visibleParameterAnnotations[i] != null) {
                                l.addAll(mn.visibleParameterAnnotations[i]);
                        }
                        if (mn.invisibleParameterAnnotations != null && i < mn.invisibleParameterAnnotations.length
                                        && mn.invisibleParameterAnnotations[i] != null) {
                                l.addAll(mn.invisibleParameterAnnotations[i]);
                        }
                        pannos.add(l);
                }
                                                         
                int firstLocal = n;
                while (firstLocal > 0 && hasAnnoDesc(pannos.get(firstLocal - 1), LOCAL_ANNO)) firstLocal--;
                if (firstLocal == n) return false;                                   
                                                 
                int chunkIdx = -1;
                for (int i = 0; i < firstLocal; i++) {
                        if ("Lnet/minecraft/core/world/chunk/Chunk;".equals(args[i].toString())) {
                                chunkIdx = i; break;
                        }
                }
                if (chunkIdx < 0) return false;
                                                                             
                int base = (mn.access & org.objectweb.asm.Opcodes.ACC_STATIC) != 0 ? 0 : 1;
                int[] slots = new int[n];
                int s = base;
                for (int i = 0; i < n; i++) {
                        slots[i] = s;
                        s += args[i].getSize();
                }
                                                                                
                                                                              
                                      
                org.objectweb.asm.tree.InsnList pre = new org.objectweb.asm.tree.InsnList();
                for (int i = firstLocal; i < n; i++) {
                        String name = localSugarName(pannos.get(i));
                        String type = args[i].toString();
                        int slot = slots[i];
                        if (args[i].getSize() != 1) return false;                                          
                        if (("rand".equals(name) || "random".equals(name))
                                        && "Ljava/util/Random;".equals(type)) {
                                                                                    
                                                                                       
                                pre.add(new org.objectweb.asm.tree.TypeInsnNode(
                                                org.objectweb.asm.Opcodes.NEW, "java/util/Random"));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.DUP));
                                appendChunkX(pre, slots[chunkIdx]);
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.I2L));
                                pre.add(new org.objectweb.asm.tree.LdcInsnNode(341873128712L));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.LMUL));
                                appendChunkZ(pre, slots[chunkIdx]);
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.I2L));
                                pre.add(new org.objectweb.asm.tree.LdcInsnNode(132897987541L));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.LMUL));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.LADD));
                                pre.add(new org.objectweb.asm.tree.MethodInsnNode(
                                                org.objectweb.asm.Opcodes.INVOKESPECIAL, "java/util/Random",
                                                "<init>", "(J)V", false));
                                pre.add(new org.objectweb.asm.tree.VarInsnNode(
                                                org.objectweb.asm.Opcodes.ASTORE, slot));
                        } else if ("x".equals(name) && "I".equals(type)) {
                                appendChunkX(pre, slots[chunkIdx]);
                                pre.add(new org.objectweb.asm.tree.IntInsnNode(
                                                org.objectweb.asm.Opcodes.SIPUSH, 16));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.IMUL));
                                pre.add(new org.objectweb.asm.tree.VarInsnNode(
                                                org.objectweb.asm.Opcodes.ISTORE, slot));
                        } else if ("z".equals(name) && "I".equals(type)) {
                                appendChunkZ(pre, slots[chunkIdx]);
                                pre.add(new org.objectweb.asm.tree.IntInsnNode(
                                                org.objectweb.asm.Opcodes.SIPUSH, 16));
                                pre.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.IMUL));
                                pre.add(new org.objectweb.asm.tree.VarInsnNode(
                                                org.objectweb.asm.Opcodes.ISTORE, slot));
                        } else if ("y".equals(name) && "I".equals(type)) {
                                pre.add(new org.objectweb.asm.tree.IntInsnNode(
                                                org.objectweb.asm.Opcodes.SIPUSH, 64));
                                pre.add(new org.objectweb.asm.tree.VarInsnNode(
                                                org.objectweb.asm.Opcodes.ISTORE, slot));
                        } else {
                                return false;                                                 
                        }
                }
                                                                  
                StringBuilder nb = new StringBuilder("(");
                for (int i = 0; i < firstLocal; i++) nb.append(args[i].toString());
                nb.append(')');
                nb.append(org.objectweb.asm.Type.getReturnType(mn.desc).toString());
                mn.desc = nb.toString();
                                                                                  
                                                                   
                if (mn.visibleParameterAnnotations != null
                                && mn.visibleParameterAnnotations.length > firstLocal) {
                        List<AnnotationNode>[] v = new List[firstLocal];
                        for (int i = 0; i < firstLocal; i++) v[i] = mn.visibleParameterAnnotations[i];
                        mn.visibleParameterAnnotations = v;
                }
                if (mn.invisibleParameterAnnotations != null
                                && mn.invisibleParameterAnnotations.length > firstLocal) {
                        List<AnnotationNode>[] v = new List[firstLocal];
                        for (int i = 0; i < firstLocal; i++) v[i] = mn.invisibleParameterAnnotations[i];
                        mn.invisibleParameterAnnotations = v;
                }
                                                                           
                                                                           
                mn.instructions.insert(pre);
                if (mn.localVariables != null) {
                                                                               
                                                                               
                        mn.localVariables.clear();
                }
                com.legacybridge.Logger.info("[bta73] local-sugar: " + cn.name + "." + mn.name
                                + " @Local params replaced with derived locals ("
                                + (n - firstLocal) + " sugar param(s))");
                return true;
        }

                                                                
        private static int chunkSlotOf(int[] slots, int chunkIdx) {
                return slots[chunkIdx];
        }

                                                        
        private static void appendChunkX(org.objectweb.asm.tree.InsnList pre, int chunkSlot) {
                pre.add(new org.objectweb.asm.tree.VarInsnNode(org.objectweb.asm.Opcodes.ALOAD, chunkSlot));
                pre.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETFIELD,
                                "net/minecraft/core/world/chunk/Chunk", "pos",
                                "Lnet/minecraft/core/world/pos/ChunkPos;"));
                pre.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETFIELD,
                                "net/minecraft/core/world/pos/ChunkPos", "x", "I"));
        }

                                                        
        private static void appendChunkZ(org.objectweb.asm.tree.InsnList pre, int chunkSlot) {
                pre.add(new org.objectweb.asm.tree.VarInsnNode(org.objectweb.asm.Opcodes.ALOAD, chunkSlot));
                pre.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETFIELD,
                                "net/minecraft/core/world/chunk/Chunk", "pos",
                                "Lnet/minecraft/core/world/pos/ChunkPos;"));
                pre.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETFIELD,
                                "net/minecraft/core/world/pos/ChunkPos", "z", "I"));
        }

                                                                      
        private static String localSugarName(List<AnnotationNode> annos) {
                for (AnnotationNode an : annos) {
                        if (!LOCAL_ANNO.equals(an.desc) || an.values == null) continue;
                        for (int i = 0; i < an.values.size() - 1; i += 2) {
                                if (!"name".equals(an.values.get(i))) continue;
                                Object v = an.values.get(i + 1);
                                if (v instanceof List && !((List<?>) v).isEmpty()) {
                                        return String.valueOf(((List<?>) v).get(0));
                                }
                                return String.valueOf(v);
                        }
                }
                return "";
        }

                                                                           
        private static boolean hasAnnoDesc(List<AnnotationNode> annos, String desc) {
                for (AnnotationNode an : annos) {
                        if (desc.equals(an.desc)) return true;
                }
                return false;
        }

                                                                          
        @SuppressWarnings("unchecked")
        private static boolean rewriteAnnotation(AnnotationNode an, List<String> targets,
                        Map<String, String> rev) {
                if (an.values == null) return false;
                boolean changed = false;
                for (int i = 0; i < an.values.size() - 1; i += 2) {
                        String key = (String) an.values.get(i);
                        Object val = an.values.get(i + 1);
                        if (!"method".equals(key) && !"target".equals(key)) continue;
                        if (val instanceof List) {
                                List<Object> list = (List<Object>) val;
                                for (int j = 0; j < list.size(); j++) {
                                        String s = String.valueOf(list.get(j));
                                        String r = rewriteMethodSpec(s, targets, rev, "target".equals(key));
                                        if (r != null) {
                                                list.set(j, r);
                                                changed = true;
                                        }
                                }
                        } else if (val instanceof String) {
                                String r = rewriteMethodSpec((String) val, targets, rev, "target".equals(key));
                                if (r != null) {
                                        an.values.set(i + 1, r);
                                        changed = true;
                                }
                        }
                }
                                                                  
                if (an.values != null) {
                        for (int i = 0; i < an.values.size() - 1; i += 2) {
                                String key = (String) an.values.get(i);
                                if (!"at".equals(key) && !"slice".equals(key)) continue;
                                Object val = an.values.get(i + 1);
                                List<Object> ats = null;
                                if (val instanceof List && !((List<?>) val).isEmpty()
                                                && ((List<?>) val).get(0) instanceof AnnotationNode) {
                                        ats = (List<Object>) val;
                                } else if (val instanceof AnnotationNode) {
                                        ats = new ArrayList<Object>();
                                        ats.add(val);
                                }
                                if (ats == null) continue;
                                for (Object o : ats) {
                                        if (o instanceof AnnotationNode) {
                                                if (rewriteAnnotation((AnnotationNode) o, targets, rev)) changed = true;
                                        }
                                }
                        }
                }
                return changed;
        }

           
                                           
                                                                        
                                                                                  
                                                                         
                                                       
           
        private static String rewriteMethodSpec(String spec, List<String> targets,
                        Map<String, String> rev, boolean withOwner) {
                try {
                        if (withOwner) {
                                                                                   
                                                                                   
                                                                                     
                                                                                   
                                                                             
                                                                                     
                                if (spec.startsWith("L")) {
                                        int semi = spec.indexOf(';');
                                        if (semi > 2) {
                                                String owner = spec.substring(1, semi);
                                                String rest = spec.substring(semi + 1);
                                                String r = rewriteNameDesc(rest, owner, rev);
                                                return r == null ? null : "L" + owner + ";" + r;
                                        }
                                        return null;
                                }
                                                                      
                                int dot = spec.indexOf('.');
                                int op = spec.indexOf('(');
                                if (dot <= 0 || op <= dot) return null;
                                String owner = spec.substring(0, dot);
                                String rest = spec.substring(dot + 1);                 
                                String r = rewriteNameDesc(rest, owner, rev);
                                return r == null ? null : owner + "." + r;
                        }
                        int op = spec.indexOf('(');
                        if (op < 0) {
                                                                                
                                                                                
                                                                                     
                                                                                
                                                                                
                                                                                  
                                String rn = methodRenames.get(spec);
                                return rn != null ? rn : null;                                          
                        }
                        String name = spec.substring(0, op);
                                                                                  
                        String descPart = spec.substring(op);
                        String desc = descPart.contains(")") && descPart.indexOf(')') == descPart.length() - 1
                                        ? descPart : null;                        
                        if (desc == null) {
                                                   
                                int cp = descPart.lastIndexOf(')');
                                if (cp < 0) return null;
                                desc = descPart.substring(0, cp + 1);
                        }
                        for (String t : targets) {
                                String t73 = sigDrift.containsKey(t) ? t
                                                : (rev.containsKey(t) ? rev.get(t) : t);
                                Map<String, Map<String, String>> byName = sigDrift.get(t73);
                                if (byName == null) continue;
                                Map<String, String> dd = byName.get(name);
                                if (dd == null) continue;
                                                                                    
                                String d80 = dd.get(descPart);
                                if (d80 != null) return name + d80;
                                d80 = dd.get(desc);
                                if (d80 == null) continue;
                                                                         
                                String retSuffix = spec.substring(spec.lastIndexOf(')') + 1);
                                return name + d80 + retSuffix;
                        }
                                                                          
                                                                               
                                                                                     
                                                                             
                                                                           
                                                                            
                        String rn = methodRenames.get(name);
                        if (rn != null) {
                                for (String t : targets) {
                                        String t73 = sigDrift.containsKey(t) ? t
                                                        : (rev.containsKey(t) ? rev.get(t) : t);
                                        Map<String, Map<String, String>> byName2 = sigDrift.get(t73);
                                        if (byName2 == null) continue;
                                        Map<String, String> dd2 = byName2.get(rn);
                                        if (dd2 == null) continue;
                                        String d80b = dd2.get(descPart);
                                        if (d80b == null) d80b = dd2.get(desc);
                                        if (d80b == null) continue;
                                        String retSuffix = spec.substring(spec.lastIndexOf(')') + 1);
                                        return rn + d80b + retSuffix;
                                }
                                return rn + descPart;
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                          
                                                                        
                                                                           
                                                                         
                                                                            
                                                                
                                                                   
        private static boolean adaptWrapOperationDroppedArgs(ClassNode cn, MethodNode mn,
                        Map<String, String> rev) {
                AnnotationNode wrapAnno = null;
                for (AnnotationNode an : annos(mn.visibleAnnotations, mn.invisibleAnnotations)) {
                        if ("Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;".equals(an.desc)) {
                                wrapAnno = an;
                                break;
                        }
                }
                if (wrapAnno == null || wrapAnno.values == null) return false;
                                                                                  
                String target = null;
                for (int i = 0; i < wrapAnno.values.size() - 1; i += 2) {
                        if (!"at".equals(wrapAnno.values.get(i))) continue;
                        Object v = wrapAnno.values.get(i + 1);
                        List<?> ats = v instanceof List ? (List<?>) v : java.util.Collections.singletonList(v);
                        for (Object o : ats) {
                                if (!(o instanceof AnnotationNode)) continue;
                                AnnotationNode at = (AnnotationNode) o;
                                if (at.values == null) continue;
                                for (int j = 0; j < at.values.size() - 1; j += 2) {
                                        if ("target".equals(at.values.get(j))) {
                                                Object tv = at.values.get(j + 1);
                                                if (tv instanceof List && !((List<?>) tv).isEmpty()) {
                                                        target = String.valueOf(((List<?>) tv).get(0));
                                                } else if (tv instanceof String) {
                                                        target = (String) tv;
                                                }
                                        }
                                }
                        }
                }
                if (target == null) return false;
                                               
                if (!target.startsWith("L")) return false;
                int semi = target.indexOf(';');
                if (semi < 0) return false;
                String owner = target.substring(1, semi);
                String rest = target.substring(semi + 1);
                int op = rest.indexOf('(');
                if (op <= 0) return false;
                String name = rest.substring(0, op);
                String descPart = rest.substring(op);
                int cp = descPart.lastIndexOf(')');
                if (cp < 0) return false;
                String desc80Full = descPart.substring(0, cp + 1) + descPart.substring(cp + 1);
                                                                    
                String owner73 = sigDrift.containsKey(owner) ? owner
                                : (rev.containsKey(owner) ? rev.get(owner) : owner);
                Map<String, String> dd = sigDrift.get(owner73) == null ? null : sigDrift.get(owner73).get(name);
                if (dd == null) return false;
                String desc73Full = null;
                for (Map.Entry<String, String> e : dd.entrySet()) {
                        if (e.getValue().equals(desc80Full)) { desc73Full = e.getKey(); break; }
                }
                if (desc73Full == null || desc73Full.equals(desc80Full)) return false;
                Type[] a73 = Type.getArgumentTypes(desc73Full);
                Type[] a80 = Type.getArgumentTypes(desc80Full);
                                                     
                List<Integer> dropped = new ArrayList<Integer>();
                int i73 = 0, i80 = 0;
                while (i73 < a73.length && i80 < a80.length) {
                        if (a73[i73].equals(a80[i80])) { i73++; i80++; continue; }
                                                             
                        boolean skipped = false;
                        if (i73 + 1 < a73.length && a73[i73 + 1].equals(a80[i80])) {
                                dropped.add(i73);
                                i73++;
                                skipped = true;
                        }
                        if (!skipped) return false;                           
                }
                while (i73 < a73.length) { dropped.add(i73); i73++; }
                if (dropped.isEmpty()) return false;
                                                                 
                Type[] hp = Type.getArgumentTypes(mn.desc);
                if (hp.length < a73.length + 1) return false;
                for (int i = 0; i < a73.length; i++) {
                        if (!hp[i].equals(a73[i])) return false;
                }
                                                                       
                StringBuilder nb = new StringBuilder("(");
                List<Integer> keptLeading = new ArrayList<Integer>();
                for (int i = 0; i < a73.length; i++) {
                        if (dropped.contains(Integer.valueOf(i))) continue;
                        nb.append(a73[i].getDescriptor());
                        keptLeading.add(i);
                }
                for (int i = a73.length; i < hp.length; i++) nb.append(hp[i].getDescriptor());
                nb.append(")").append(Type.getReturnType(mn.desc).getDescriptor());
                String newDesc = nb.toString();
                                                              
                boolean isStatic = (mn.access & Opcodes.ACC_STATIC) != 0;
                Map<Integer, Integer> slotMap = new HashMap<Integer, Integer>();
                int oldSlot = isStatic ? 0 : 1, newSlot = isStatic ? 0 : 1;
                int droppedSize = 0;
                for (int i = 0; i < a73.length; i++) {
                        if (dropped.contains(Integer.valueOf(i))) {
                                droppedSize += a73[i].getSize();
                                oldSlot += a73[i].getSize();
                                continue;
                        }
                        slotMap.put(oldSlot, newSlot);
                        oldSlot += a73[i].getSize();
                        newSlot += a73[i].getSize();
                }
                int oldParamEnd = oldSlot;
                for (int i = a73.length; i < hp.length; i++) {
                        slotMap.put(oldSlot, newSlot);
                        oldSlot += hp[i].getSize();
                        newSlot += hp[i].getSize();
                }
                                  
                for (AbstractInsnNode ins : mn.instructions.toArray()) {
                        if (ins instanceof VarInsnNode) {
                                VarInsnNode vn = (VarInsnNode) ins;
                                Integer to = slotMap.get(vn.var);
                                if (to != null) { vn.var = to; continue; }
                                if (vn.var >= oldParamEnd) vn.var -= droppedSize;
                        }
                }
                mn.maxLocals = Math.max(0, mn.maxLocals - droppedSize);
                                                                                  
                                                                          
                                                                            
                                                                              
                                                                           
                                             
                List<AnnotationNode>[] vpa = shiftParamAnnos(mn.visibleParameterAnnotations, dropped);
                List<AnnotationNode>[] ipa = shiftParamAnnos(mn.invisibleParameterAnnotations, dropped);
                stripParamLayout(mn);
                mn.visibleParameterAnnotations = vpa;
                mn.invisibleParameterAnnotations = ipa;
                                                                          
                AbstractInsnNode[] arr = mn.instructions.toArray();
                for (int idx = 0; idx < arr.length; idx++) {
                        if (!(arr[idx] instanceof MethodInsnNode)) continue;
                        MethodInsnNode mi = (MethodInsnNode) arr[idx];
                        if (mi.getOpcode() != Opcodes.INVOKEINTERFACE || !"call".equals(mi.name)) continue;
                                                                
                        AbstractInsnNode a = arr[idx].getPrevious();
                        java.util.List<int[]> blocks = new ArrayList<int[]>();                                        
                        AbstractInsnNode anew = null;
                                                                                                
                        AbstractInsnNode cur = arr[idx].getPrevious();                         
                        int foundBlocks = 0;
                        while (cur != null) {
                                if (cur.getOpcode() == Opcodes.ANEWARRAY) { anew = cur; break; }
                                if (cur.getOpcode() != Opcodes.AASTORE) return false;
                                                                                                  
                                AbstractInsnNode aastore = cur;
                                AbstractInsnNode valEnd = aastore.getPrevious();
                                                                         
                                AbstractInsnNode p = valEnd;
                                int guard = 0;
                                while (p != null && guard++ < 8 && p.getOpcode() != Opcodes.DUP) {
                                        p = p.getPrevious();
                                }
                                if (p == null) return false;
                                AbstractInsnNode dup = p;
                                                                                   
                                                                                   
                                AbstractInsnNode idxConst = dup.getNext();
                                int arrayIndex = constValue(idxConst);
                                if (arrayIndex < 0) return false;
                                blocks.add(new int[]{arrayIndex, indexOf(arr, dup), indexOf(arr, aastore)});
                                foundBlocks++;
                                cur = dup.getPrevious();
                        }
                        if (anew == null) return false;
                                                                                   
                        java.util.Collections.reverse(blocks);
                        int removed = 0;
                        for (int[] b : blocks) {
                                int ai = b[0];
                                boolean drop = false;
                                for (Integer d : dropped) {
                                        if (d.intValue() == ai) { drop = true; break; }
                                }
                                if (drop) {
                                        for (int k = b[1]; k <= b[2]; k++) {
                                                mn.instructions.remove(arr[k]);
                                        }
                                        removed++;
                                } else {
                                                                                                          
                                        int shift = 0;
                                        for (Integer d : dropped) {
                                                if (d.intValue() < ai) shift++;
                                        }
                                        if (shift > 0) {
                                                AbstractInsnNode constNode = arr[b[1] + 1];
                                                setConstValue(mn, constNode, ai - shift);
                                        }
                                }
                        }
                        if (removed > 0) {
                                                             
                                AbstractInsnNode cnt = anew.getPrevious();
                                int cntVal = constValue(cnt);
                                if (cntVal < 0) return false;
                                setConstValue(mn, cnt, cntVal - removed);
                        }
                        break;                                                      
                }
                mn.desc = newDesc;
                com.legacybridge.Logger.info("[bta73] wrapop adapted " + cn.name + "." + mn.name
                                + ": dropped arg(s) " + dropped + " -> " + newDesc);
                return true;
        }

                                                                                   
        private static List<AnnotationNode>[] shiftParamAnnos(List<AnnotationNode>[] annos, List<Integer> dropped) {
                if (annos == null || annos.length == 0) return annos;
                @SuppressWarnings("unchecked")
                List<AnnotationNode>[] out = new List[Math.max(0, annos.length - dropped.size())];
                int j = 0;
                for (int i = 0; i < annos.length; i++) {
                        if (dropped.contains(Integer.valueOf(i))) continue;
                        if (j < out.length) out[j++] = annos[i];
                }
                return out;
        }

                                                                                      
        private static int constValue(AbstractInsnNode n) {
                if (n == null) return -1;
                switch (n.getOpcode()) {
                        case Opcodes.ICONST_0: return 0;
                        case Opcodes.ICONST_1: return 1;
                        case Opcodes.ICONST_2: return 2;
                        case Opcodes.ICONST_3: return 3;
                        case Opcodes.ICONST_4: return 4;
                        case Opcodes.ICONST_5: return 5;
                        case Opcodes.BIPUSH:
                        case Opcodes.SIPUSH: return ((IntInsnNode) n).operand;
                        case Opcodes.LDC:
                                Object v = ((LdcInsnNode) n).cst;
                                return v instanceof Integer ? ((Integer) v).intValue() : -1;
                        default: return -1;
                }
        }

                                                                           
        private static void setConstValue(MethodNode mn, AbstractInsnNode n, int val) {
                AbstractInsnNode repl;
                if (val >= 0 && val <= 5) {
                        repl = new InsnNode(Opcodes.ICONST_0 + val);
                } else if (val >= -128 && val <= 127) {
                        repl = new IntInsnNode(Opcodes.BIPUSH, val);
                } else {
                        repl = new LdcInsnNode(Integer.valueOf(val));
                }
                mn.instructions.insert(n, repl);
                mn.instructions.remove(n);
        }

        private static int indexOf(AbstractInsnNode[] arr, AbstractInsnNode n) {
                for (int i = 0; i < arr.length; i++) if (arr[i] == n) return i;
                return -1;
        }

        private static String rewriteNameDesc(String nameDesc, String owner, Map<String, String> rev) {
                int op = nameDesc.indexOf('(');
                if (op <= 0) return null;
                String name = nameDesc.substring(0, op);
                                                                                 
                                                                        
                String owner73 = sigDrift.containsKey(owner)
                                ? owner
                                : (rev.containsKey(owner) ? rev.get(owner) : owner);
                Map<String, Map<String, String>> byName = sigDrift.get(owner73);
                if (byName == null) {
                                                                                
                                                                             
                                                                               
                        String rn = methodRenames.get(name);
                        return rn != null ? rn + nameDesc.substring(op) : null;
                }
                Map<String, String> dd = byName.get(name);
                if (dd == null) {
                                                                               
                        String rn = methodRenames.get(name);
                        return rn != null ? rn + nameDesc.substring(op) : null;
                }
                String descPart = nameDesc.substring(op);
                int cp = descPart.lastIndexOf(')');
                if (cp < 0) return null;
                String desc = descPart.substring(0, cp + 1);
                String ret = descPart.substring(cp + 1);
                                                                               
                                                                                
                                                       
                String d80 = dd.get(descPart);
                if (d80 != null && d80.indexOf(')') < d80.length() - 1) {
                        return name + d80;                                           
                }
                d80 = dd.get(desc);
                if (d80 == null) return null;
                return name + d80 + ret;
        }

                                                                               

                                                                       
                                                                            
        private static String adaptHandlerDescriptor(ClassNode cn, MethodNode mn,
                        List<String> targets, Map<String, String> rev) {
                List<AnnotationNode> ma = annos(mn.visibleAnnotations, mn.invisibleAnnotations);
                if (ma.isEmpty()) return null;
                boolean isHandler = false;
                String injectedName = null;
                for (AnnotationNode an : ma) {
                        if (!INJECT_ANNOS.contains(an.desc)) continue;
                        isHandler = true;
                        if (an.values != null) {
                                for (int i = 0; i < an.values.size() - 1; i += 2) {
                                        if ("method".equals(an.values.get(i))) {
                                                Object v = an.values.get(i + 1);
                                                if (v instanceof List && !((List<?>) v).isEmpty()) {
                                                        injectedName = String.valueOf(((List<?>) v).get(0));
                                                } else if (v instanceof String) {
                                                        injectedName = (String) v;
                                                }
                                        }
                                }
                        }
                }
                if (!isHandler || injectedName == null) return null;
                int op = injectedName.indexOf('(');
                String tname = op > 0 ? injectedName.substring(0, op) : injectedName;
                for (String t : targets) {
                        String t73 = rev.containsKey(t) ? rev.get(t) : t;
                        Map<String, Map<String, String>> byName = sigDrift.get(t73);
                        if (byName == null) continue;
                        Map<String, String> dd = byName.get(tname);
                        if (dd == null) continue;
                        for (Map.Entry<String, String> e : dd.entrySet()) {
                                String desc73 = e.getKey();
                                String desc80 = e.getValue();
                                String newH = adaptDescriptor(mn.desc, desc73, desc80);
                                if (newH != null) return newH;
                        }
                }
                return null;
        }

                                                                             
                                                                            
                                                                             
        private static String adaptDescriptor(String handlerDesc, String target73, String target80) {
                Type[] hp = Type.getArgumentTypes(handlerDesc);
                Type[] tp = Type.getArgumentTypes(target73);
                Type[] op = Type.getArgumentTypes(target80);
                                                                              
                if (hp.length < tp.length) return null;
                                                                 
                                                                       
                int i73 = 0, i80 = 0;
                List<Type> outParams = new ArrayList<Type>();
                boolean matchedPrefix = true;
                int replaceAt = -1;
                while (i73 < tp.length && i80 < op.length) {
                        Type a = tp[i73], b = op[i80];
                        if (a.getSort() == Type.INT && b.getSort() == Type.OBJECT
                                        && "net/minecraft/core/world/pos/TilePosc".equals(b.getInternalName())) {
                                                                                         
                                if (i73 + 2 < tp.length && tp[i73 + 1].getSort() == Type.INT
                                                && tp[i73 + 2].getSort() == Type.INT) {
                                        replaceAt = outParams.size();
                                        outParams.add(b);
                                        i73 += 3;
                                        i80 += 1;
                                        continue;
                                }
                        }
                        if (!a.equals(b)) {
                                matchedPrefix = false;
                                break;
                        }
                        outParams.add(a);
                        i73++;
                        i80++;
                }
                if (!matchedPrefix || replaceAt < 0 || i73 != tp.length || i80 != op.length) return null;
                                                                
                for (int i = tp.length; i < hp.length; i++) {
                        outParams.add(hp[i]);
                }
                                                                                
                if (replaceAt + 2 >= hp.length) return null;
                if (hp[replaceAt].getSort() != Type.INT || hp[replaceAt + 1].getSort() != Type.INT
                                || hp[replaceAt + 2].getSort() != Type.INT) return null;
                Type ret = Type.getReturnType(handlerDesc);
                StringBuilder sb = new StringBuilder("(");
                for (int i = 0; i < hp.length; i++) {
                        if (i == replaceAt) {
                                sb.append("Lnet/minecraft/core/world/pos/TilePosc;");
                                i += 2;                   
                        } else {
                                sb.append(hp[i].getDescriptor());
                        }
                }
                sb.append(')').append(ret.getDescriptor());
                return sb.toString();
        }

                                                                                 
        private static boolean adaptHandlerBody(MethodNode mn, String newDesc) {
                try {
                        stripParamLayout(mn);
                        Type[] oldP = Type.getArgumentTypes(mn.desc);
                        Type[] newP = Type.getArgumentTypes(newDesc);
                                                                              
                        Map<Integer, Integer> slotMap = new HashMap<Integer, Integer>();
                        int oldSlot = 1, newSlot = 1;                 
                        int tileposNewSlot = -1;
                        List<Integer> coordOldSlots = null;
                        int oldMax = Math.max(mn.maxLocals, oldSlot);
                        boolean ok = true;
                        int io = 0, in = 0;
                        while (io < oldP.length && in < newP.length) {
                                if (oldP[io].getSort() == Type.INT && newP[in].getSort() == Type.OBJECT
                                                && "net/minecraft/core/world/pos/TilePosc".equals(newP[in].getInternalName())) {
                                        tileposNewSlot = newSlot;
                                        coordOldSlots = new ArrayList<Integer>();
                                        coordOldSlots.add(oldSlot);
                                        coordOldSlots.add(oldSlot + 1);
                                        coordOldSlots.add(oldSlot + 2);
                                        oldSlot += 3;
                                        newSlot += 1;
                                        io += 3;
                                        in += 1;
                                } else if (oldP[io].equals(newP[in])) {
                                        int size = oldP[io].getSize();
                                        slotMap.put(oldSlot, newSlot);
                                        oldSlot += size;
                                        newSlot += size;
                                        io++;
                                        in++;
                                } else {
                                        ok = false;
                                        break;
                                }
                        }
                        if (!ok || tileposNewSlot < 0 || coordOldSlots == null) return false;
                                                   
                        while (io < oldP.length && in < newP.length) {
                                slotMap.put(oldSlot, newSlot);
                                oldSlot += oldP[io].getSize();
                                newSlot += newP[in].getSize();
                                io++;
                                in++;
                        }
                                                        
                        int xSlot = newSlot + (newP.length - in) * 0;                         
                                                     
                        int newParamsEnd = 1;
                        for (Type t : newP) newParamsEnd += t.getSize();
                        int xs = newParamsEnd, ys = newParamsEnd + 1, zs = newParamsEnd + 2;
                        slotMap.put(coordOldSlots.get(0), xs);
                        slotMap.put(coordOldSlots.get(1), ys);
                        slotMap.put(coordOldSlots.get(2), zs);
                                                                             
                                                   
                        int oldParamsEnd = 1;
                        for (Type t : oldP) oldParamsEnd += t.getSize();
                        for (int l = oldParamsEnd; l < oldMax; l++) {
                                if (!slotMap.containsKey(l)) {
                                        slotMap.put(l, l + (zs + 1 - oldParamsEnd));
                                }
                        }
                        int newMaxLocals = Math.max(newParamsEnd + 3,
                                        oldMax + (zs + 1 - oldParamsEnd));

                                                                           
                                                                               
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (insn instanceof VarInsnNode) {
                                        VarInsnNode v = (VarInsnNode) insn;
                                        Integer to = slotMap.get(v.var);
                                        if (to != null) v.var = to;
                                } else if (insn instanceof org.objectweb.asm.tree.IincInsnNode) {
                                        org.objectweb.asm.tree.IincInsnNode inc =
                                                        (org.objectweb.asm.tree.IincInsnNode) insn;
                                        Integer to = slotMap.get(inc.var);
                                        if (to != null) inc.var = to;
                                }
                        }
                                                                       
                        InsnList pro = new InsnList();
                        pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNewSlot));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "x", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, xs));
                        pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNewSlot));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "y", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, ys));
                        pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNewSlot));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "z", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, zs));
                        mn.instructions.insert(pro);
                        mn.maxLocals = newMaxLocals;
                        return true;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-mixin] handler body adapt failed: " + t);
                        return false;
                }
        }

                                                                              

           
                                                                            
                                                                      
                                                                             
                                                                                   
                                                                      
                                     
           
                                                                           
                                                                              
                                                                            
                                                                                  
        static final Set<String> MAP_DECLARED_METHODS = new HashSet<String>(java.util.Arrays.asList(
                        "values", "keySet", "entrySet", "size", "isEmpty", "get", "put", "remove",
                        "containsKey", "containsValue", "clear", "putAll", "forEach", "getOrDefault",
                        "putIfAbsent", "computeIfAbsent", "computeIfPresent", "merge", "replace"));

                                                                          
                                                                        
                                                                               
                                                                    
                                                                             
                                                                             
                                                             
        static final String WIDEN_TO = "net/minecraft/client/render/block/model/BlockModelStandard";
        static final String TORCH_TYPE = "net/minecraft/client/render/block/model/generic/BlockModelGenericTorch";
        static final Set<String> WIDENED_BRIDGES = new HashSet<String>(java.util.Arrays.asList(
                        "setTexDropInt", "setAllTexturesDropInt"));

                                                                              
                                                                       
        static final Set<String> OBJECT_PARAM0_BRIDGES = new HashSet<String>(java.util.Arrays.asList(
                        "recipeCreateAny"));

        static final Map<String, String> MANUAL_BRIDGES = new HashMap<String, String>();
        static {
                                                                            
                                                                           
                                                                            
                MANUAL_BRIDGES.put("net/minecraft/core/player/inventory/container/ContainerInventory\tarmorItemInSlot\t(I)Lnet/minecraft/core/item/ItemStack;", "armorItemInSlot");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/BlockBuilder\tsetImmovable\t()Lturniplabs/halplibe/helper/BlockBuilder;", "setBlockBuilderNoop");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/BlockBuilder\tsetVisualUpdateOnMetadata\t()Lturniplabs/halplibe/helper/BlockBuilder;", "setBlockBuilderNoop");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/BlockBuilder\tsetTickOnLoad\t()Lturniplabs/halplibe/helper/BlockBuilder;", "blockBuilderTickOnLoad");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/EntityHelper\tcreateEntity\t(Ljava/lang/Class;Lnet/minecraft/core/util/collection/NamespaceID;Ljava/lang/String;)V", "createEntity");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/EntityHelper\tcreateTileEntity\t(Ljava/lang/Class;Lnet/minecraft/core/util/collection/NamespaceID;)V", "createTileEntity2");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/EntityHelper\tcreateTileEntity\t(Ljava/lang/Class;Lnet/minecraft/core/util/collection/NamespaceID;Ljava/lang/String;)V", "createTileEntity3");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/ModelHelper\tsetEntityModel\t(Ljava/lang/Class;Ljava/util/function/Supplier;)V", "setEntityModel");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/ModelHelper\tsetTileEntityModel\t(Ljava/lang/Class;Ljava/util/function/Supplier;)V", "setTileEntityModel");
                                                                             
                                                                             
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/ModelHelper\tsetBlockModel\t(Lnet/minecraft/core/block/Block;Ljava/util/function/Supplier;)V", "setBlockModel");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/ModelHelper\tsetBlockColor\t(Lnet/minecraft/core/block/Block;Ljava/util/function/Supplier;)V", "setBlockColor");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/ModelHelper\tsetItemModel\t(Lnet/minecraft/core/item/Item;Ljava/util/function/Supplier;)V", "setItemModel");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/TextureHelper\tinitializeAllFiles\t(Ljava/lang/String;Lnet/minecraft/client/render/texture/stitcher/AtlasStitcher;I)V", "initializeAllFiles");
                                                                              
                MANUAL_BRIDGES.put("net/minecraft/core/world/generate/feature/WorldFeatureOre$OreMap\tput\t(II)V", "oreMapPut");
                                                                              
                                                                           
                                                              
                                                                            
                                                          
                MANUAL_BRIDGES.put("net/minecraft/client/render/LightmapHelper\tisLightmapEnabled\t()Z", "lightmapEnabled73");
                MANUAL_BRIDGES.put("net/minecraft/client/render/LightmapHelper\tsetLightmapCoord\t(I)V", "lightmapSetCoord73");
                MANUAL_BRIDGES.put("net/minecraft/client/render/LightmapHelper\tgetLightmapCoord\t(II)I", "lightmapCoord73");
                                                                                
                                                                             
                                                                              
                                                           
                MANUAL_BRIDGES.put("net/minecraft/core/world/World\tcanPlaceOnSurfaceOfBlock\t(III)Z", "canPlaceOnSurfaceOfBlock73");
                                                                                           
                                                                                 
                String SETTEX73 = "\tsetTex\t(ILjava/lang/String;[Lnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/block/model/BlockModelStandard;";
                String SETALL73 = "\tsetAllTextures\t(ILjava/lang/String;)Lnet/minecraft/client/render/block/model/BlockModelStandard;";
                for (String ow : new String[] {
                                "net/minecraft/client/render/block/model/BlockModelStandard",
                                "net/minecraft/client/render/block/model/BlockModelHorizontalRotation",
                                "net/minecraft/client/render/block/model/BlockModelAlgae",
                                "net/minecraft/client/render/block/model/BlockModelAxisAligned",
                                "net/minecraft/client/render/block/model/BlockModelCrossedSquares",
                                "net/minecraft/client/render/block/model/BlockModelDoor",
                                "net/minecraft/client/render/block/model/BlockModelFenceThin",
                                "net/minecraft/client/render/block/model/BlockModelFluid",
                                "net/minecraft/client/render/block/model/BlockModelFullyRotatable",
                                "net/minecraft/client/render/block/model/BlockModelLayer",
                                                                                   
                                                                                 
                                                                  
                                "net/minecraft/client/render/block/model/BlockModelLadder",
                                "net/minecraft/client/render/block/model/BlockModelLever",
                                "net/minecraft/client/render/block/model/BlockModelWool",
                                "net/minecraft/client/render/block/model/BlockModelTransparent",
                                "net/minecraft/client/render/block/model/BlockModelTrapDoor",
                                "net/minecraft/client/render/block/model/BlockModelTorch",
                                "net/minecraft/client/render/block/model/generic/BlockModelGenericTorch"}) {
                        MANUAL_BRIDGES.put(ow + SETTEX73, "setTexDropInt");
                        MANUAL_BRIDGES.put(ow + SETALL73, "setAllTexturesDropInt");
                }
                                                                               
                                                                                 
                                                                           
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/recipeBuilders/RecipeBuilderFurnace\tcreate\t(Ljava/lang/String;Lnet/minecraft/core/item/ItemStack;)V", "recipeCreateAny");
                                                                                
                                                            
                MANUAL_BRIDGES.put("net/minecraft/client/render/item/model/ItemModelStandard\tsetFull3D\t()Lnet/minecraft/client/render/item/model/ItemModelStandard;", "itemModelIdentity");
                                                                                 
                MANUAL_BRIDGES.put("net/minecraft/core/block/Block\twithImmovableFlagSet\t()Lnet/minecraft/core/block/Block;", "blockIdentity");
                MANUAL_BRIDGES.put("net/minecraft/core/block/Block\twithDisabledNeighborNotifyOnMetadataChange\t()Lnet/minecraft/core/block/Block;", "blockIdentity");
                                                                        
                                                                        
                                                                      
                                                                      
                                                               
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/RecipeBuilder\tModifyTrommel\t(Ljava/lang/String;Ljava/lang/String;)Lturniplabs/halplibe/helper/recipeBuilders/modifiers/TrommelModifier;", "modifyTrommelSafe");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/RecipeBuilder\tModifyWorkbench\t(Ljava/lang/String;)Lturniplabs/halplibe/helper/recipeBuilders/modifiers/WorkbenchModifier;", "modifyWorkbenchSafe");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/RecipeBuilder\tModifyFurnace\t(Ljava/lang/String;)Lturniplabs/halplibe/helper/recipeBuilders/modifiers/FurnaceModifier;", "modifyFurnaceSafe");
                MANUAL_BRIDGES.put("turniplabs/halplibe/helper/RecipeBuilder\tModifyBlastFurnace\t(Ljava/lang/String;)Lturniplabs/halplibe/helper/recipeBuilders/modifiers/BlastFurnaceModifier;", "modifyBlastFurnaceSafe");
        }

                                                                             
                                                                          
                                                                             
                                                          
        static final Map<String, String> DESC_REWRITES = new HashMap<String, String>();
        static {
                                                                               
                                                                               
                DESC_REWRITES.put("net/minecraft/core/world/generate/feature/WorldFeatureOre\t<init>\t(Lnet/minecraft/core/world/generate/feature/WorldFeatureOre$OreMap;I)V",
                                "(Lit/unimi/dsi/fastutil/ints/Int2IntArrayMap;I)V");
                                                                      
                                                                    
                DESC_REWRITES.put("com/mojang/logging/LogUtils\tgetLogger\t()Lorg/slf4j/Logger;",
                                "()Lcom/mojang/logging/CategorizedLogger;");
                                                                                     
                                                                                   
                                                                              
                                                                                 
                String BF = "turniplabs/halplibe/helper/recipeBuilders/RecipeBuilderBlastFurnace";
                String RB = "turniplabs/halplibe/helper/recipeBuilders/RecipeBuilder";
                DESC_REWRITES.put(BF + "\tsetInput\t(Lnet/minecraft/core/item/IItemConvertible;)L" + RB + "Furnace;",
                                "(Lnet/minecraft/core/item/IItemConvertible;)L" + BF + ";");
                DESC_REWRITES.put(BF + "\tsetInput\t(Lnet/minecraft/core/item/ItemStack;)L" + RB + "Furnace;",
                                "(Lnet/minecraft/core/item/ItemStack;)L" + BF + ";");
                DESC_REWRITES.put(BF + "\tsetInput\t(Ljava/lang/String;)L" + RB + "Furnace;",
                                "(Ljava/lang/String;)L" + BF + ";");
                                                                     
                                                                             
                                                                             
                                                                            
                                                                        
                                                                          
                                       
                DESC_REWRITES.put("net/minecraft/core/world/World\tcheckIfAABBIsClear\t(Lnet/minecraft/core/util/phys/AABB;)Z",
                                "(Lorg/joml/primitives/AABBdc;)Z");
        }

                                                                            
                                                                   
                                                                             
                                                    
        private static final java.util.concurrent.ConcurrentHashMap<String, String> supersOf =
                        new java.util.concurrent.ConcurrentHashMap<String, String>();

                                                                   
                                                              
        public static void registerSuper(String cls, String sup) {
                if (cls != null && sup != null) supersOf.put(cls, sup);
        }

                                                                                
        private static boolean descendsFromTorch(String owner) {
                String s = owner;
                for (int i = 0; i < 12 && s != null; i++) {
                        if (s.equals("net/minecraft/client/render/block/model/generic/BlockModelGenericTorch")
                                        || s.equals("net/minecraft/client/render/block/model/BlockModelTorch")) {
                                return true;
                        }
                        s = supersOf.get(s);
                }
                return false;
        }

        private static boolean bridgeStaticClientOption(MethodNode method, AbstractInsnNode instruction) {
                if (!(instruction instanceof FieldInsnNode)) return false;
                FieldInsnNode settings = (FieldInsnNode) instruction;
                if (settings.getOpcode() != Opcodes.GETFIELD
                                || !settings.owner.equals("net/minecraft/client/Minecraft")
                                || !settings.name.equals("gameSettings")
                                || !settings.desc.equals("Lnet/minecraft/client/option/GameSettings;")
                                || !(settings.getNext() instanceof FieldInsnNode)) return false;
                FieldInsnNode option = (FieldInsnNode) settings.getNext();
                if (option.getOpcode() != Opcodes.GETFIELD
                                || !option.owner.equals("net/minecraft/client/option/GameSettings")) return false;

                String currentName;
                if (option.name.equals("thirdPersonView")
                                && option.desc.equals("Lnet/minecraft/client/option/OptionInteger;")) {
                        currentName = "THIRD_PERSON_VIEW";
                } else if (option.name.equals("keyJump")
                                && option.desc.equals("Lnet/minecraft/client/option/KeyBinding;")) {
                        currentName = "KEY_JUMP";
                } else {
                        return false;
                }

                method.instructions.set(settings, new InsnNode(Opcodes.POP));
                option.setOpcode(Opcodes.GETSTATIC);
                option.name = currentName;
                return true;
        }

        public static byte[] bridgeCallSites(byte[] remappedBytes, Map<String, String> classRenames) {
                ClassNode cn = new ClassNode();
                new ClassReader(remappedBytes).accept(cn, 0);
                Map<String, String> rev = new HashMap<String, String>();
                for (Map.Entry<String, String> e : classRenames.entrySet()) {
                        rev.put(e.getValue(), e.getKey());
                }
                boolean changed = false;
                for (MethodNode mn : cn.methods) {
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (bridgeStaticClientOption(mn, insn)) {
                                        changed = true;
                                        continue;
                                }
                                if (!(insn instanceof MethodInsnNode)) continue;
                                MethodInsnNode mi = (MethodInsnNode) insn;
                                                                                     
                                                                                        
                                                                                          
                                                                                          
                                                                                          
                                                                                       
                                                                          
                                if (mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && "net/minecraft/core/world/World".equals(mi.owner)
                                                && "getWorldType".equals(mi.name)
                                                && mi.desc.equals("()Lnet/minecraft/core/world/type/WorldType;")) {
                                        AbstractInsnNode nxt = mi.getNext();
                                        if (nxt instanceof MethodInsnNode) {
                                                MethodInsnNode m2 = (MethodInsnNode) nxt;
                                                String br = null;
                                                if ("getMinY".equals(m2.name) && "()I".equals(m2.desc)) br = "worldTypeMinY";
                                                if ("getMaxY".equals(m2.name) && "()I".equals(m2.desc)) br = "worldTypeMaxY";
                                                if ("getYRange".equals(m2.name) && "()I".equals(m2.desc)) br = "worldTypeYRange";
                                                if (br != null && "net/minecraft/core/world/type/WorldType".equals(m2.owner)) {
                                                        mn.instructions.remove(mi);
                                                        m2.setOpcode(Opcodes.INVOKESTATIC);
                                                        m2.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                        m2.name = br;
                                                        m2.desc = "(Lnet/minecraft/core/world/World;)I";
                                                        m2.itf = false;
                                                        changed = true;
                                                        continue;
                                                }
                                        }
                                }
                                                                                       
                                                                                   
                                                                                   
                                                                                        
                                                                                    
                                                                                      
                                                                             
                                if (mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && "java/util/HashMap".equals(mi.owner)
                                                && MAP_DECLARED_METHODS.contains(mi.name)) {
                                                                                    
                                                                             
                                        mi.setOpcode(Opcodes.INVOKEINTERFACE);
                                        mi.owner = "java/util/Map";
                                        mi.itf = true;
                                        changed = true;
                                        continue;
                                }
                                                                                    
                                                                                     
                                                                                   
                                                                                     
                                                                               
                                if (mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && "setArmorModel".equals(mi.name)
                                                && mi.desc.equals("(Lnet/minecraft/client/render/model/ModelBase;)V")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "armorModelNoop";
                                        mi.desc = "(Ljava/lang/Object;Lnet/minecraft/client/render/model/ModelBase;)V";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                                                                   
                                                                                     
                                                                                       
                                                                               
                                                                                
                                                                                       
                                                                                   
                                                                                    
                                                                               
                                                           
                                if (mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && "addDispatch".equals(mi.name)
                                                && mi.desc.equals("(Ljava/lang/Object;Ljava/lang/Object;)V")
                                                && ("net/minecraft/client/entity/particle/ParticleDispatcher".equals(mi.owner)
                                                                || "net/minecraft/client/render/particle/ParticleDispatcher".equals(mi.owner))) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/LegacyBTA73Bridge";
                                        mi.name = "registerModParticle73";
                                        mi.desc = "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                                                                       
                                                                                    
                                                                                       
                                                                                       
                                                                                       
                                                                                     
                                                                                           
                                if (mi.name.equals("setLightmapCoord1i") && mi.desc.equals("(I)V")
                                                && (mi.owner.endsWith("TessellatorGeneral")
                                                                || mi.owner.endsWith("LightmapHelper"))) {
                                        boolean originallyStatic = mi.getOpcode() == Opcodes.INVOKESTATIC;
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = originallyStatic ? "lightmapSetCoord73" : "lightmapSet1i73";
                                        mi.desc = originallyStatic ? "(I)V" : "(Ljava/lang/Object;I)V";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/client/render/LightmapHelper")) {
                                        if (mi.name.equals("setLightmapCoord") && mi.desc.equals("(I)V")) {
                                                boolean originallyStatic = mi.getOpcode() == Opcodes.INVOKESTATIC;
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = originallyStatic ? "lightmapSetCoord73" : "lightmapSet1i73";
                                                mi.desc = originallyStatic ? "(I)V" : "(Ljava/lang/Object;I)V";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("getLightmapCoord") && mi.desc.equals("(II)I")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "lightmapCoord73";
                                                mi.desc = "(II)I";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("max") && mi.desc.equals("(II)I")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "lightmapMax73";
                                                mi.desc = "(II)I";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                }
                                if (mi.owner.equals("net/minecraft/client/render/block/color/BlockColor")
                                                && mi.name.equals("getWorldColor")
                                                && mi.desc.equals("(Lnet/minecraft/core/world/WorldSource;III)I")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "blockWorldColor73";
                                        mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/world/WorldSource;III)I";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/client/render/block/color/BlockColorDispatcher")
                                                && mi.name.equals("getDispatch")
                                                && mi.desc.equals("(Ljava/lang/Object;)Ljava/lang/Object;")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "colorDispatch73";
                                        mi.desc = "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/client/render/block/model/BlockModelStandard")
                                                && mi.name.equals("shouldSideBeRendered")
                                                && mi.desc.equals("(Lnet/minecraft/core/world/WorldSource;Lorg/joml/primitives/AABBd;IIII)Z")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "shouldSideBeRendered73";
                                        mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/world/WorldSource;Lorg/joml/primitives/AABBd;IIII)Z";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/client/render/entity/MobRenderer")
                                                && mi.name.equals("setupRotations")
                                                && mi.desc.equals("(Lnet/minecraft/core/entity/Mob;FFF)V")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "legacySetupRotations73";
                                        mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/entity/Mob;FFF)V";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/core/block/Block")) {
                                        if (mi.name.equals("onNeighborBlockChange")
                                                        && mi.desc.equals("(Lnet/minecraft/core/world/World;IIII)V")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "neighborChanged73";
                                                mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/world/World;IIII)V";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("isBuried")
                                                        && mi.desc.equals("(Lnet/minecraft/core/world/World;III)Z")) {
                                                boolean hadReceiver = mi.getOpcode() != Opcodes.INVOKESTATIC;
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/LegacyMossBurial73";
                                                mi.name = "isBuried73";
                                                if (hadReceiver) mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/world/World;III)Z";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                }
                                if (mi.owner.equals("net/minecraft/core/item/ItemBucket")
                                                && mi.name.equals("useBucket")
                                                && mi.desc.equals("(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/item/ItemStack;)Z")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = "useBucketCompat73";
                                        mi.desc = "(Ljava/lang/Object;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/item/ItemStack;)Z";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/core/block/BlockLogicFallingBlock")
                                                && (mi.name.equals("onBlockLeftClicked")
                                                                || mi.name.equals("onBlockRightClicked"))) {
                                        boolean zRet = mi.desc.endsWith("Z");
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = zRet ? "fallingClickNoopZ73" : "fallingClickNoop73";
                                        mi.desc = "(Ljava/lang/Object;"
                                                        + mi.desc.substring(1, mi.desc.length() - 1)
                                                        + ")"
                                                        + mi.desc.substring(mi.desc.length() - 1);
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (mi.owner.equals("net/minecraft/client/Minecraft")) {
                                                                                        
                                                                                             
                                                                                          
                                                                                          
                                        if ((mi.name.equals("o") || mi.name.equals("p"))
                                                        && mi.desc.equals("()Ljava/lang/String;")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "debugString73";
                                                mi.desc = "(Ljava/lang/Object;)Ljava/lang/String;";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("q") && mi.desc.equals("()Ljava/lang/String;")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "worldName73";
                                                mi.desc = "(Ljava/lang/Object;)Ljava/lang/String;";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("r") && mi.desc.equals("()Ljava/lang/String;")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "positionLine73";
                                                mi.desc = "(Ljava/lang/Object;)Ljava/lang/String;";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                        if (mi.name.equals("u") && mi.desc.equals("()Z")) {
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                                mi.name = "gameSettingsFlag73";
                                                mi.desc = "(Ljava/lang/Object;)Z";
                                                mi.itf = false;
                                                changed = true;
                                                continue;
                                        }
                                }
                                                                               
                                                                                   
                                                                                    
                                                                                 
                                                                                  
                                                                                   
                                                                                
                                                                                    
                                                                                 
                                                                         
                                String owner73 = sigDrift.containsKey(mi.owner)
                                                ? mi.owner
                                                : (rev.containsKey(mi.owner) ? rev.get(mi.owner) : mi.owner);
                                                                                                
                                String d80 = DESC_REWRITES.get(owner73 + "\t" + mi.name + "\t" + mi.desc);
                                if (d80 != null) {
                                        mi.desc = d80;
                                        changed = true;
                                        continue;
                                }
                                                                              
                                String manual = MANUAL_BRIDGES.get(owner73 + "\t" + mi.name + "\t" + mi.desc);
                                                                                                    
                                                                                              
                                                                                               
                                                                                           
                                                                                            
                                                                                 
                                if (manual == null && mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && ("setTex".equals(mi.name) || "setAllTextures".equals(mi.name))) {
                                        boolean tex = "setTex".equals(mi.name)
                                                        && mi.desc.equals("(ILjava/lang/String;[Lnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/block/model/BlockModelStandard;");
                                        boolean all = "setAllTextures".equals(mi.name)
                                                        && mi.desc.equals("(ILjava/lang/String;)Lnet/minecraft/client/render/block/model/BlockModelStandard;");
                                        if (tex || all) {
                                                manual = tex ? "setTexDropInt" : "setAllTexturesDropInt";
                                        }
                                }
                                                                                    
                                                                                 
                                                                                
                                                                                       
                                if (manual == null && mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                                && isFaceMethodName(mi.name)
                                                && mi.desc.equals("(Lnet/minecraft/client/render/tessellator/Tessellator;"
                                                                + "Lnet/minecraft/core/util/phys/AABB;DDD"
                                                                + "Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;)V")) {
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Legacy73Compat";
                                        mi.name = mi.name;                                              
                                        mi.desc = "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;"
                                                        + "DDDLjava/lang/Object;)V";
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                if (manual != null) {
                                        StringBuilder msb = new StringBuilder("(");
                                                                                        
                                                                                        
                                                                                        
                                                                                       
                                                                                 
                                        String torchRet = null;
                                        if (mi.getOpcode() != Opcodes.INVOKESTATIC) {
                                                                                                 
                                                                                                  
                                                                                                 
                                                                                              
                                                                                                
                                                boolean objectParam0 = OBJECT_PARAM0_BRIDGES.contains(manual);
                                                boolean torch = mi.owner.endsWith("BlockModelGenericTorch")
                                                                || mi.owner.endsWith("BlockModelTorch")
                                                                || descendsFromTorch(mi.owner);
                                                if (objectParam0) {
                                                        msb.append("Ljava/lang/Object;");
                                                } else if (WIDENED_BRIDGES.contains(manual) && torch) {
                                                        msb.append('L').append(TORCH_TYPE).append(';');
                                                        manual = manual + "Torch";
                                                        torchRet = "Lnet/minecraft/client/render/block/model/BlockModel;";
                                                } else if (WIDENED_BRIDGES.contains(manual)) {
                                                        msb.append('L').append(WIDEN_TO).append(';');
                                                } else {
                                                        msb.append('L').append(mi.owner).append(';');
                                                }
                                        }
                                        for (Type a : Type.getArgumentTypes(mi.desc)) msb.append(a.getDescriptor());
                                        msb.append(')').append(torchRet != null ? torchRet
                                                        : Type.getReturnType(mi.desc).getDescriptor());
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Halplibe53Bridge";
                                        mi.name = manual;
                                        mi.desc = msb.toString();
                                        mi.itf = false;
                                        changed = true;
                                        continue;
                                }
                                Map<String, Map<String, String>> byName = sigDrift.get(owner73);
                                if (byName == null) continue;
                                Map<String, String> dd = byName.get(mi.name);
                                if (dd == null) continue;
                                String sd80 = dd.get(mi.desc);
                                if (sd80 == null || sd80.equals(mi.desc)) continue;
                                if (!Legacy73Calls.hasBridge(mi.owner, mi.name, mi.desc)) continue;
                                String bridgeName = Legacy73Calls.bridgeName(mi.owner, mi.name, mi.desc);
                                                                                                
                                StringBuilder sb = new StringBuilder("(");
                                if (mi.getOpcode() != Opcodes.INVOKESTATIC) {
                                        sb.append('L').append(mi.owner).append(';');
                                }
                                Type[] args = Type.getArgumentTypes(mi.desc);
                                for (Type a : args) sb.append(a.getDescriptor());
                                sb.append(')').append(Type.getReturnType(mi.desc).getDescriptor());
                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                mi.owner = "com/legacybridge/bridge/Legacy73Calls";
                                mi.name = bridgeName;
                                mi.desc = sb.toString();
                                mi.itf = false;
                                changed = true;
                        }
                }
                if (fixSuperCtors(cn, rev)) changed = true;
                if (fixLambdaCtors(cn, rev, classRenames)) changed = true;
                if (fixAabbFieldOwners(cn)) changed = true;
                if (fixLegacyCubeFields(cn)) changed = true;
                if (!changed) return remappedBytes;
                trimParamAnnotations(cn);
                ClassWriter cw = framesWriter();
                cn.accept(cw);
                return cw.toByteArray();
        }

                                                                          
                                                                           
                                                                            
                                                                             
        @SuppressWarnings("unchecked")
        private static void trimParamAnnotations(ClassNode cn) {
                for (MethodNode mn : cn.methods) {
                        try {
                                int n = Type.getArgumentTypes(mn.desc).length;
                                if (mn.visibleParameterAnnotations != null
                                                && mn.visibleParameterAnnotations.length != n) {
                                        List<AnnotationNode>[] v = new List[n];
                                        for (int i = 0; i < n; i++) {
                                                v[i] = (i < mn.visibleParameterAnnotations.length
                                                                && mn.visibleParameterAnnotations[i] != null)
                                                                ? mn.visibleParameterAnnotations[i]
                                                                : new ArrayList<AnnotationNode>();
                                        }
                                        mn.visibleParameterAnnotations = v;
                                }
                                if (mn.invisibleParameterAnnotations != null
                                                && mn.invisibleParameterAnnotations.length != n) {
                                        List<AnnotationNode>[] v = new List[n];
                                        for (int i = 0; i < n; i++) {
                                                v[i] = (i < mn.invisibleParameterAnnotations.length
                                                                && mn.invisibleParameterAnnotations[i] != null)
                                                                ? mn.invisibleParameterAnnotations[i]
                                                                : new ArrayList<AnnotationNode>();
                                        }
                                        mn.invisibleParameterAnnotations = v;
                                }
                                                                                
                                                                                
                                                                              
                                                                         
                                int vlen = mn.visibleParameterAnnotations != null
                                                ? mn.visibleParameterAnnotations.length : 0;
                                int ilen = mn.invisibleParameterAnnotations != null
                                                ? mn.invisibleParameterAnnotations.length : 0;
                                trySetField(mn, "visibleAnnotableParameterCount", vlen);
                                trySetField(mn, "invisibleAnnotableParameterCount", ilen);
                        } catch (Throwable ignored) {
                        }
                }
        }

                                                                             
                                                                              
                                                                              
        private static void trySetField(MethodNode mn, String name, int value) {
                try {
                    java.lang.reflect.Field f = MethodNode.class.getDeclaredField(name);
                    f.setAccessible(true);
                    f.setInt(mn, value);
                } catch (Throwable ignored) {
                }
        }

                                                                               
        static int descHash(String s) {
                return s.hashCode();
        }

                                                                               

           
                                                                          
                                                                           
                                                                        
                                                                            
                          
                                                                        
                                                                         
                                                    
                                                                           
                                                                          
                                                                       
                                                                           
                                              
           
        public static byte[] redirectFinalOverrides(byte[] remappedBytes) {
                ClassNode cn = new ClassNode();
                new ClassReader(remappedBytes).accept(cn, 0);
                if (cn.superName == null) return remappedBytes;
                                                         
                List<String> chain = new ArrayList<String>();
                String s = cn.superName;
                while (s != null && chain.size() < 12 && s.startsWith("net/minecraft/")) {
                        chain.add(s);
                        s = superclassOf(s);
                }
                if (chain.isEmpty()) return remappedBytes;
                boolean changed = false;
                for (MethodNode mn : cn.methods) {
                        if ((mn.access & Opcodes.ACC_STATIC) != 0) continue;
                        if (mn.name.startsWith("<")) continue;
                        String hit = findFinal(chain, mn.name, mn.desc);
                        if (hit == null) continue;
                                                                         
                        Map<String, String> rd = finalRedirects.get(hit) != null
                                        ? finalRedirects.get(hit).get(mn.name + "\t" + mn.desc) : null;
                        if (rd != null) {
                                String to = rd.get("to");
                                String desc80 = rd.get("desc");
                                String mapStr = rd.get("map");
                                boolean done = false;
                                if (desc80.equals(mn.desc)) {
                                        mn.name = to;
                                        changed = true;
                                        done = true;
                                } else if (mapStr != null) {
                                        List<Integer> perm = parsePerm(mapStr);
                                        if (perm != null && adaptHandlerBodyPerm(mn, desc80, perm)) {
                                                mn.desc = desc80;
                                                mn.name = to;
                                                changed = true;
                                                done = true;
                                        }
                                }
                                if (done) continue;
                        }
                                                                              
                        String driftDesc = openDriftDesc(chain, hit, mn.name, mn.desc);
                        if (driftDesc != null) {
                                String newDesc = adaptDescriptor(mn.desc, mn.desc, driftDesc);
                                if (newDesc != null && adaptHandlerBody(mn, newDesc)) {
                                        mn.desc = newDesc;
                                        changed = true;
                                        continue;
                                }
                        }
                                                                             
                        mn.name = mn.name + "$lb73final";
                        changed = true;
                        com.legacybridge.Logger.warn("[bta73] " + cn.name + "." + mn.name
                                        + " overrides a FINAL 8.0.1 method with no open point - renamed inert");
                }
                if (!changed) return remappedBytes;
                trimParamAnnotations(cn);
                ClassWriter cw = framesWriter();
                cn.accept(cw);
                return cw.toByteArray();
        }

                                                                         
                                                                             
                                                                      
        private static void stripParamLayout(MethodNode mn) {
                mn.visibleParameterAnnotations = null;
                mn.invisibleParameterAnnotations = null;
                mn.parameters = null;
                mn.visibleTypeAnnotations = null;
                mn.invisibleTypeAnnotations = null;
                mn.localVariables = null;
        }

                                                               
                                                                            
                                                                          
                                          
        static boolean adaptHandlerBodyPerm(MethodNode mn, String newDesc, List<Integer> perm) {
                try {
                        Type[] oldP = Type.getArgumentTypes(mn.desc);
                        Type[] newP = Type.getArgumentTypes(newDesc);
                        if (!newDesc.equals(mn.desc)) stripParamLayout(mn);
                        if (perm.size() != oldP.length) return false;
                        Map<Integer, Integer> slotMap = new HashMap<Integer, Integer>();
                                          
                        int[] newSlots = new int[newP.length];
                        int s = 1;
                        for (int i = 0; i < newP.length; i++) {
                                newSlots[i] = s;
                                s += newP[i].getSize();
                        }
                        int newParamsEnd = s;
                        int xs = -1, ys = -1, zs = -1;
                                                    
                        int oldSlot = 1;
                        List<Integer> coordOld = new ArrayList<Integer>();
                        int tileposNew = -1;
                        for (int i = 0; i < oldP.length; i++) {
                                int target = perm.get(i);
                                if (oldP[i].getSort() == Type.INT && target < newP.length
                                                && newP[target].getSort() == Type.OBJECT
                                                && "net/minecraft/core/world/pos/TilePosc".equals(newP[target].getInternalName())) {
                                                                                
                                        coordOld.add(oldSlot);
                                        tileposNew = newSlots[target];
                                        oldSlot += 1;
                                } else {
                                        slotMap.put(oldSlot, newSlots[target]);
                                        oldSlot += oldP[i].getSize();
                                }
                        }
                        if (coordOld.size() == 3) {
                                xs = newParamsEnd;
                                ys = newParamsEnd + 1;
                                zs = newParamsEnd + 2;
                                slotMap.put(coordOld.get(0), xs);
                                slotMap.put(coordOld.get(1), ys);
                                slotMap.put(coordOld.get(2), zs);
                        }
                        int oldParamsEnd = 1;
                        for (Type t : oldP) oldParamsEnd += t.getSize();
                        int oldMax = Math.max(mn.maxLocals, oldParamsEnd);
                        int shift = coordOld.size() == 3 ? (newParamsEnd + 3 - oldParamsEnd)
                                        : (newParamsEnd - oldParamsEnd);
                        for (int l = oldParamsEnd; l < oldMax; l++) {
                                if (!slotMap.containsKey(l)) slotMap.put(l, l + shift);
                        }
                                                                                
                                                                             
                                                                      
                                                                               
                                                                           
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (insn instanceof VarInsnNode) {
                                        VarInsnNode v = (VarInsnNode) insn;
                                        Integer to = slotMap.get(v.var);
                                        if (to != null) v.var = to;
                                } else if (insn instanceof org.objectweb.asm.tree.IincInsnNode) {
                                        org.objectweb.asm.tree.IincInsnNode inc =
                                                        (org.objectweb.asm.tree.IincInsnNode) insn;
                                        Integer to = slotMap.get(inc.var);
                                        if (to != null) inc.var = to;
                                }
                        }
                        if (coordOld.size() == 3) {
                                InsnList pro = new InsnList();
                                pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNew));
                                pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                "net/minecraft/core/world/pos/TilePosc", "x", "()I", true));
                                pro.add(new VarInsnNode(Opcodes.ISTORE, xs));
                                pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNew));
                                pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                "net/minecraft/core/world/pos/TilePosc", "y", "()I", true));
                                pro.add(new VarInsnNode(Opcodes.ISTORE, ys));
                                pro.add(new VarInsnNode(Opcodes.ALOAD, tileposNew));
                                pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                "net/minecraft/core/world/pos/TilePosc", "z", "()I", true));
                                pro.add(new VarInsnNode(Opcodes.ISTORE, zs));
                                mn.instructions.insert(pro);
                        }
                        mn.maxLocals = Math.max(newParamsEnd + (coordOld.size() == 3 ? 3 : 0),
                                        oldMax + shift);
                        return true;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-mixin] perm body adapt failed: " + t);
                        return false;
                }
        }

                                                                   
                                                                                         

                                                                             
                                                                             
                                                                              
                                                                         
                                                        
                                                                                                          
                                                                                 
                                                                  
        private static final class CtorFix {
                final String desc80;
                final int[] ops;
                final String[] strs;
                                                                   
                                                                     
                                                                              
                                                                              
                                                                             
                final boolean attachModel;
                CtorFix(String d, int[] o) { desc80 = d; ops = o; strs = null; attachModel = false; }
                CtorFix(String d, int[] o, String[] s) { desc80 = d; ops = o; strs = s; attachModel = false; }
                CtorFix(String d, int[] o, String[] s, boolean am) { desc80 = d; ops = o; strs = s; attachModel = am; }
        }

        static final Map<String, CtorFix> CTOR_FIXES = new HashMap<String, CtorFix>();
        static {
                CTOR_FIXES.put("net/minecraft/core/block/BlockLogicFluidFlowing\t<init>\t(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;Lnet/minecraft/core/block/Block;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;Lnet/minecraft/core/block/Fluid;Lnet/minecraft/core/block/Block;)V",
                                                new int[] {0, 3, 4, 4, 7, 1}));
                                                                                 
                                                                            
                CTOR_FIXES.put("net/minecraft/core/block/BlockLogicSand\t<init>\t(Lnet/minecraft/core/block/Block;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;)V",
                                                new int[] {6}));
                CTOR_FIXES.put("net/minecraft/core/block/BlockLogicFluidStill\t<init>\t(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;Lnet/minecraft/core/block/Block;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;Lnet/minecraft/core/block/Fluid;Lnet/minecraft/core/block/Block;)V",
                                                new int[] {0, 3, 4, 4, 7, 1}));
                                                                               
                                                                             
                                                                                 
                                                             
                CTOR_FIXES.put("net/minecraft/core/block/BlockLogicCandle\t<init>\t(Lnet/minecraft/core/block/Block;Lnet/minecraft/core/block/material/Material;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;)V",
                                                new int[] {5}));
                                                                             
                                                                              
                                                                       
                                                                               
                CTOR_FIXES.put("net/minecraft/client/render/entity/MobRenderer\t<init>\t(Lnet/minecraft/client/render/model/ModelBase;F)V",
                                new CtorFix("(F)V",
                                                new int[] {9, 3, 10}, null, true));
                                                                                    
                                                                               
                                                                                 
                                                                             
                                                                      
                CTOR_FIXES.put("net/minecraft/core/item/ItemArmor\t<init>\t(Ljava/lang/String;Ljava/lang/String;ILnet/minecraft/core/item/material/ArmorMaterial;I)V",
                                new CtorFix("(Ljava/lang/String;Ljava/lang/String;ILnet/minecraft/core/item/material/ArmorMaterial;Lnet/minecraft/core/enums/IArmorShape;)V",
                                                new int[] {2, 3, 4, 8, 12}));
                                                                             
                                                                            
                                                                           
                CTOR_FIXES.put("net/minecraft/client/render/block/model/BlockModelTorch\t<init>\t(Lnet/minecraft/core/block/Block;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;Ljava/lang/String;)V",
                                                new int[] {13},
                                                new String[] {"minecraft:block/torch"}));
                                                                                 
                                                        
                CTOR_FIXES.put("net/minecraft/client/render/block/model/BlockModelFluid\t<init>\t(Lnet/minecraft/core/block/Block;)V",
                                new CtorFix("(Lnet/minecraft/core/block/Block;Ljava/lang/String;Ljava/lang/String;)V",
                                                new int[] {13, 14},
                                                new String[] {"minecraft:block/fluid/water/still", "minecraft:block/fluid/water/flowing"}));
                                                                          
                                                                       
                                                                          
                                                                               
                CTOR_FIXES.put("net/minecraft/client/render/entity/MobRendererBiped\t<init>\t(Lnet/minecraft/client/render/model/ModelBiped;F)V",
                                new CtorFix("(F)V",
                                                new int[] {9, 3, 10}, null, true));
        }

                                  
        static final String[][] OP_TARGETS = {
                        {}, {}, {}, {}, {},
                        { "net/minecraft/core/block/material/Materials\tSAND\tLnet/minecraft/core/block/material/Material;" },
                        { "com/legacybridge/bridge/Halplibe53Bridge\tfluidFor\t(Lnet/minecraft/core/block/material/Material;)Lnet/minecraft/core/block/Fluid;" },
                        {},
                        { "com/legacybridge/bridge/Halplibe53Bridge\tarmorShapeFor\t(I)Lnet/minecraft/core/enums/IArmorShape;" },
        };

                                                                           
        private static int ctorBridgeSeq = 0;

                                                                       
                                                                            
                                                                          
                                                                        
                                                                    
                                                                             
                                                                             
                                                                           
                                                                           
                                                                        
                                                                             
                                                                             
        public static byte[] wrapEntrypointMethods(String internalName, byte[] bytes, String modId) {
                try {
                        ClassNode cn = new ClassNode();
                        new ClassReader(bytes).accept(cn, 0);
                        int acc = cn.access;
                        if ((acc & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_INTERFACE | Opcodes.ACC_ANNOTATION)) != 0) return null;
                        int wrapped = 0;
                        for (MethodNode m : cn.methods) {
                                if ("<init>".equals(m.name) || "<clinit>".equals(m.name)) continue;
                                if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_NATIVE | Opcodes.ACC_ABSTRACT
                                                | Opcodes.ACC_FINAL | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE)) != 0) continue;
                                if ((m.access & Opcodes.ACC_PRIVATE) != 0) continue;
                                Type ret = Type.getReturnType(m.desc);
                                                                               
                                if (ret.getSort() != Type.VOID
                                                && (m.name.startsWith("get") || m.name.startsWith("is")
                                                                || m.name.startsWith("has"))) continue;
                                if ("hashCode".equals(m.name) || "equals".equals(m.name)
                                                || "toString".equals(m.name)) continue;
                                int slot = 1;
                                for (Type a : Type.getArgumentTypes(m.desc)) slot += a.getSize();
                                org.objectweb.asm.tree.LabelNode start = new org.objectweb.asm.tree.LabelNode();
                                org.objectweb.asm.tree.LabelNode end = new org.objectweb.asm.tree.LabelNode();
                                org.objectweb.asm.tree.LabelNode handler = new org.objectweb.asm.tree.LabelNode();
                                m.tryCatchBlocks.add(new org.objectweb.asm.tree.TryCatchBlockNode(
                                                start, end, handler, "java/lang/Throwable"));
                                InsnList pre = new InsnList();
                                pre.add(start);
                                m.instructions.insert(pre);
                                InsnList post = new InsnList();
                                post.add(end);
                                                                                           
                                                                                              
                                                                                    
                                post.add(handler);
                                post.add(new VarInsnNode(Opcodes.ASTORE, slot));
                                post.add(new LdcInsnNode(modId == null ? internalName : modId));
                                post.add(new LdcInsnNode(m.name));
                                post.add(new VarInsnNode(Opcodes.ALOAD, slot));
                                post.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                "com/legacybridge/bridge/LegacyBTA73Bridge", "entrypointFailed",
                                                "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V", false));
                                switch (ret.getSort()) {
                                        case Type.VOID: post.add(new InsnNode(Opcodes.RETURN)); break;
                                        case Type.BOOLEAN: case Type.CHAR: case Type.BYTE: case Type.SHORT: case Type.INT:
                                                post.add(new InsnNode(Opcodes.ICONST_0)); post.add(new InsnNode(Opcodes.IRETURN)); break;
                                        case Type.FLOAT: post.add(new InsnNode(Opcodes.FCONST_0)); post.add(new InsnNode(Opcodes.FRETURN)); break;
                                        case Type.LONG: post.add(new InsnNode(Opcodes.LCONST_0)); post.add(new InsnNode(Opcodes.LRETURN)); break;
                                        case Type.DOUBLE: post.add(new InsnNode(Opcodes.DCONST_0)); post.add(new InsnNode(Opcodes.DRETURN)); break;
                                        default: post.add(new InsnNode(Opcodes.ACONST_NULL)); post.add(new InsnNode(Opcodes.ARETURN)); break;
                                }
                                m.instructions.add(post);
                                m.maxLocals = Math.max(m.maxLocals, slot + 1);
                                wrapped++;
                        }
                        if (wrapped == 0) return null;
                        ClassWriter cw = framesWriter();
                        cn.accept(cw);
                        return cw.toByteArray();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] entrypoint wrap failed on "
                                        + internalName + ": " + t);
                        return null;
                }
        }

                                                                            
                                                                              
        private static final java.util.Set<String> AABB_COORD_FIELDS = new java.util.HashSet<String>(
                        java.util.Arrays.asList("minX", "minY", "minZ", "maxX", "maxY", "maxZ"));

                                                                         
                                                                              
                                                                              
                                                                             
                                                                          
                                                                            
                                                                      
                                                                            
                                                                             
                                                                      
                                                                              
        private static boolean fixLegacyCubeFields(ClassNode cn) {
                boolean changed = false;
                for (MethodNode m : cn.methods) {
                        for (AbstractInsnNode n : m.instructions) {
                                if (!(n instanceof FieldInsnNode)) continue;
                                FieldInsnNode f = (FieldInsnNode)n;
                                if (!"net/minecraft/client/render/model/Cube".equals(f.owner) || !"F".equals(f.desc)) continue;
                                switch (f.name) {
                                        case "x": f.name = "rotationPointX"; break;
                                        case "y": f.name = "rotationPointY"; break;
                                        case "z": f.name = "rotationPointZ"; break;
                                        case "xRot": f.name = "rotateAngleX"; break;
                                        case "yRot": f.name = "rotateAngleY"; break;
                                        case "zRot": f.name = "rotateAngleZ"; break;
                                        default: continue;
                                }
                                changed = true;
                        }
                }
                return changed;
        }

        private static boolean fixAabbFieldOwners(ClassNode cn) {
                boolean changed = false;
                for (MethodNode mn : cn.methods) {
                                                                               
                                                                                
                                                                               
                                                                        
                                                                             
                                                                            
                                                                               
                                                                         
                                                                              
                        String[] slotOrigin = new String[Math.max(16, mn.maxLocals + 8)];
                        java.util.Arrays.fill(slotOrigin, null);
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (!(insn instanceof FieldInsnNode)) {
                                                                                 
                                        if (insn instanceof VarInsnNode) {
                                                VarInsnNode v = (VarInsnNode) insn;
                                                if (v.getOpcode() == Opcodes.ASTORE && v.var < slotOrigin.length) {
                                                        AbstractInsnNode p = v.getPrevious();
                                                        String t = producerResultType(p);
                                                        if (t != null) slotOrigin[v.var] = t;
                                                }
                                        }
                                        continue;
                                }
                                FieldInsnNode fi = (FieldInsnNode) insn;
                                if ((fi.getOpcode() != Opcodes.GETFIELD && fi.getOpcode() != Opcodes.PUTFIELD)
                                                || !"net/minecraft/core/util/phys/AABB".equals(fi.owner)
                                                || !AABB_COORD_FIELDS.contains(fi.name)
                                                || !"D".equals(fi.desc)) continue;
                                String recv = producerResultType(insn.getPrevious());
                                if (recv == null && insn.getPrevious() instanceof VarInsnNode) {
                                        VarInsnNode v = (VarInsnNode) insn.getPrevious();
                                        if (v.getOpcode() == Opcodes.ALOAD && v.var < slotOrigin.length) {
                                                recv = slotOrigin[v.var];
                                        }
                                }
                                if ("Lorg/joml/primitives/AABBd;".equals(recv)) {
                                        fi.owner = "org/joml/primitives/AABBd";
                                        changed = true;
                                }
                                                                                 
                                                                                   
                                                                                   
                                                                                 
                        }
                }
                return changed;
        }

                                                                             
                                                                           
        private static String producerResultType(AbstractInsnNode p) {
                if (p == null) return null;
                if (p instanceof FieldInsnNode) {
                        FieldInsnNode f = (FieldInsnNode) p;
                        if (f.getOpcode() == Opcodes.GETFIELD) return f.desc;
                        return null;
                }
                if (p instanceof MethodInsnNode) {
                        MethodInsnNode m = (MethodInsnNode) p;
                        int cp = m.desc.lastIndexOf(')');
                        return cp >= 0 ? m.desc.substring(cp + 1) : null;
                }
                return null;
        }

                                                                        
                                                                              
                                                       
                                                                          
                                                                   
                                                                       
                                                                           
                                                                          
                                                                        
        public static byte[] neutralizeBrokenModelOverrides(byte[] bytes) {
                try {
                        ClassNode cn = new ClassNode();
                        new ClassReader(bytes).accept(cn, 0);
                        boolean isModelClass = false;
                        String sup = cn.superName;
                        for (int i = 0; i < 10 && sup != null; i++) {
                                if (sup.startsWith("net/minecraft/client/render/block/model/")
                                                || sup.startsWith("net/minecraft/client/render/item/model/")) {
                                        isModelClass = true;
                                        break;
                                }
                                sup = superclassOf(sup);
                        }
                        if (!isModelClass) return bytes;
                        boolean changed = false;
                        for (MethodNode mn : cn.methods) {
                                if (!mn.name.startsWith("getBlockTexture")) continue;
                                Type ret = Type.getReturnType(mn.desc);
                                if (ret.getSort() != Type.OBJECT && ret.getSort() != Type.ARRAY) continue;
                                boolean deadField = false;
                                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                        if (!(insn instanceof FieldInsnNode)) continue;
                                        FieldInsnNode fi = (FieldInsnNode) insn;
                                        if (!fi.owner.startsWith("net/minecraft/")) continue;
                                        if (!fieldExistsInEngine(fi.owner, fi.name)) { deadField = true; break; }
                                }
                                if (!deadField) continue;
                                mn.instructions.clear();
                                mn.tryCatchBlocks.clear();
                                mn.localVariables = null;
                                InsnList il = new InsnList();
                                il.add(new InsnNode(Opcodes.ACONST_NULL));
                                il.add(new InsnNode(Opcodes.ARETURN));
                                mn.instructions.add(il);
                                mn.maxStack = 1;
                                changed = true;
                                com.legacybridge.Logger.warn("[bta73] neutralized " + cn.name + "."
                                                + mn.name + " (reads a field deleted in 8.0.1"
                                                + " - block falls back to the standard texture)");
                        }
                        if (!changed) return bytes;
                        ClassWriter cw = framesWriter();
                        cn.accept(cw);
                        return cw.toByteArray();
                } catch (Throwable t) {
                        return bytes;
                }
        }

                                                                           
                                                                 
        private static final java.util.Map<String, java.util.Set<String>> ENGINE_FIELD_CACHE =
                        new java.util.HashMap<String, java.util.Set<String>>();

        private static boolean fieldExistsInEngine(String owner, String field) {
                try {
                        java.util.Set<String> fields = ENGINE_FIELD_CACHE.get(owner);
                        if (fields == null) {
                                fields = new java.util.HashSet<String>();
                                String cur = owner;
                                int guard = 0;
                                while (cur != null && cur.startsWith("net/minecraft/") && guard++ < 10) {
                                        byte[] cb;
                                        try {
                                                cb = LegacyBTA73Bridge.readEngineClass(cur);
                                        } catch (Throwable t) {
                                                cb = null;
                                        }
                                        if (cb == null) break;
                                        ClassNode cn = new ClassNode();
                                        new ClassReader(cb).accept(cn, 0);
                                        for (Object fo : cn.fields) {
                                                org.objectweb.asm.tree.FieldNode fn = (org.objectweb.asm.tree.FieldNode) fo;
                                                fields.add(fn.name);
                                        }
                                        cur = cn.superName;
                                }
                                ENGINE_FIELD_CACHE.put(owner, fields);
                        }
                        return fields.contains(field);
                } catch (Throwable t) {
                        return true;                           
                }
        }

                                                                             
                                                                              
                                                                  
                                                                               
                                                                           
                                                                              
                                                                             
                                                                          
                                                                       
                                                                           
                                                                             
                                                                            
                                                  
                                                                              
                                                                             
                                                                           
        private static boolean fixLambdaCtors(ClassNode cn, Map<String, String> rev, Map<String, String> classRenames) {
                boolean changed = false;
                List<MethodNode> bridges = new ArrayList<MethodNode>();
                for (MethodNode mn : cn.methods) {
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (!(insn instanceof InvokeDynamicInsnNode)) continue;
                                InvokeDynamicInsnNode idn = (InvokeDynamicInsnNode) insn;
                                for (int i = 0; i < idn.bsmArgs.length; i++) {
                                        if (!(idn.bsmArgs[i] instanceof Handle)) continue;
                                        Handle h = (Handle) idn.bsmArgs[i];
                                        if (h.getTag() != Opcodes.H_NEWINVOKESPECIAL
                                                        || !"<init>".equals(h.getName())) continue;
                                        String owner73 = rev.containsKey(h.getOwner()) ? rev.get(h.getOwner()) : h.getOwner();
                                        CtorFix fx = CTOR_FIXES.get(owner73 + "\t<init>\t" + h.getDesc());
                                        if (fx == null) fx = CTOR_FIXES.get(h.getOwner() + "\t<init>\t" + h.getDesc());
                                        if (fx == null) continue;
                                        boolean simple = true;
                                        for (int op : fx.ops) {
                                                if (op != 6 && op != 13 && op != 14) { simple = false; break; }
                                        }
                                        if (!simple) continue;
                                        String owner801 = classRenames.containsKey(owner73)
                                                        ? classRenames.get(owner73) : owner73;
                                                                                           
                                        String bridgeName = "lb$ctorBridge$" + (ctorBridgeSeq++);
                                        Type[] args = Type.getArgumentTypes(h.getDesc());
                                        StringBuilder bd = new StringBuilder("(");
                                        for (Type a : args) bd.append(a.getDescriptor());
                                        bd.append(")L").append(owner801).append(";");
                                        MethodNode bridge = new MethodNode(
                                                        Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
                                                        bridgeName, bd.toString(), null, null);
                                        bridge.instructions.add(new TypeInsnNode(Opcodes.NEW, owner801));
                                        bridge.instructions.add(new InsnNode(Opcodes.DUP));
                                        int slot = 0;
                                        for (Type a : args) {
                                                bridge.instructions.add(new VarInsnNode(a.getOpcode(Opcodes.ILOAD), slot));
                                                slot += a.getSize();
                                        }
                                        for (int op : fx.ops) {
                                                if (op == 6) {
                                                        String[] t = OP_TARGETS[5];
                                                        int s1 = t[0].indexOf('\t');
                                                        int s2 = t[0].indexOf('\t', s1 + 1);
                                                        bridge.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC,
                                                                        t[0].substring(0, s1), t[0].substring(s1 + 1, s2),
                                                                        t[0].substring(s2 + 1)));
                                                } else if (op == 13) {
                                                        bridge.instructions.add(new LdcInsnNode(fx.strs != null && fx.strs.length > 0
                                                                        ? fx.strs[0] : ""));
                                                } else if (op == 14) {
                                                        bridge.instructions.add(new LdcInsnNode(fx.strs != null && fx.strs.length > 1
                                                                        ? fx.strs[1] : ""));
                                                }
                                        }
                                        bridge.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,
                                                        owner801, "<init>", fx.desc80, false));
                                        bridge.instructions.add(new InsnNode(Opcodes.ARETURN));
                                        bridge.maxStack = slot + 5;
                                        bridge.maxLocals = slot;
                                        bridges.add(bridge);
                                        idn.bsmArgs[i] = new Handle(Opcodes.H_INVOKESTATIC, cn.name, bridgeName,
                                                        bd.toString(), false);
                                        changed = true;
                                }
                        }
                }
                                                                                    
                if (!bridges.isEmpty()) cn.methods.addAll(bridges);
                return changed;
        }

                                                                             
        private static boolean fixSuperCtors(ClassNode cn, Map<String, String> rev) {
                boolean changed = false;
                for (MethodNode mn : cn.methods) {
                        for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                if (!(insn instanceof MethodInsnNode)) continue;
                                MethodInsnNode mi = (MethodInsnNode) insn;
                                if (mi.getOpcode() != Opcodes.INVOKESPECIAL || !mi.name.equals("<init>")) continue;
                                String owner73 = rev.containsKey(mi.owner) ? rev.get(mi.owner) : mi.owner;
                                CtorFix fx = CTOR_FIXES.get(owner73 + "\t" + mi.name + "\t" + mi.desc);
                                if (fx == null) fx = CTOR_FIXES.get(mi.owner + "\t" + mi.name + "\t" + mi.desc);
                                if (fx == null) continue;
                                                                                   
                                                                                  
                                                                                    
                                                                                   
                                                                                
                                                                                 
                                                                               
                                                                              
                                                                             
                                TypeInsnNode allocation = duplicatedAllocation(mn, insn, mi.owner);
                                String direct = fx.attachModel && allocation != null ? directRenderer(mi.owner) : null;
                                if (direct != null) {
                                        allocation.desc = direct;
                                        mi.owner = direct;
                                        mi.desc = "(Ljava/lang/Object;F)V";
                                        changed = true;
                                        continue;
                                }
                                boolean receiverOnStack = allocation != null;
                                if ((mn.access & Opcodes.ACC_STATIC) != 0) receiverOnStack = true;
                                int t1 = mn.maxLocals + 1;
                                int t2 = mn.maxLocals + 2;
                                                                            
                                                                                
                                                         
                                mn.maxLocals = t2 + 1;
                                InsnList pre = new InsnList();
                                for (int op : fx.ops) {
                                        switch (op) {
                                                case 0: pre.add(new VarInsnNode(Opcodes.ASTORE, t1)); break;
                                                case 1: pre.add(new VarInsnNode(Opcodes.ALOAD, t1)); break;
                                                case 2: pre.add(new VarInsnNode(Opcodes.ISTORE, t1)); break;
                                                case 3: pre.add(new VarInsnNode(Opcodes.ASTORE, t2)); break;
                                                case 4: pre.add(new VarInsnNode(Opcodes.ALOAD, t2)); break;
                                                case 5: pre.add(new InsnNode(Opcodes.POP)); break;
                                                case 6: {
                                                        String[] t = OP_TARGETS[5];
                                                        int s1 = t[0].indexOf('\t');
                                                        int s2 = t[0].indexOf('\t', s1 + 1);
                                                        pre.add(new FieldInsnNode(Opcodes.GETSTATIC,
                                                                        t[0].substring(0, s1), t[0].substring(s1 + 1, s2),
                                                                        t[0].substring(s2 + 1)));
                                                        break;
                                                }
                                                case 7: {
                                                        String[] t = OP_TARGETS[6];
                                                        int s1 = t[0].indexOf('\t');
                                                        int s2 = t[0].indexOf('\t', s1 + 1);
                                                        pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                                        t[0].substring(0, s1), t[0].substring(s1 + 1, s2),
                                                                        t[0].substring(s2 + 1), false));
                                                        break;
                                                }
                                                case 8: pre.add(new VarInsnNode(Opcodes.ILOAD, t1)); break;
                                                case 9: pre.add(new VarInsnNode(Opcodes.FSTORE, t1)); break;
                                                case 10: pre.add(new VarInsnNode(Opcodes.FLOAD, t1)); break;
                                                case 12: {
                                                        String[] t = OP_TARGETS[8];
                                                        int s1 = t[0].indexOf('\t');
                                                        int s2 = t[0].indexOf('\t', s1 + 1);
                                                        pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                                        t[0].substring(0, s1), t[0].substring(s1 + 1, s2),
                                                                        t[0].substring(s2 + 1), false));
                                                        break;
                                                }
                                                case 13: pre.add(new LdcInsnNode(fx.strs != null && fx.strs.length > 0
                                                                ? fx.strs[0] : "")); break;
                                                case 14: pre.add(new LdcInsnNode(fx.strs != null && fx.strs.length > 1
                                                                ? fx.strs[1] : "")); break;
                                        }
                                }
                                mn.instructions.insertBefore(insn, pre);
                                mi.desc = fx.desc80;
                                                                       
                                if (fx.attachModel) {
                                        InsnList post = new InsnList();
                                        if (receiverOnStack) {
                                                                                          
                                                                                
                                                                                  
                                                post.add(new InsnNode(Opcodes.DUP));
                                        } else {
                                                                                  
                                                                          
                                                post.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        }
                                        post.add(new VarInsnNode(Opcodes.ALOAD, t2));
                                        post.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                        "com/legacybridge/bridge/LegacyBTA73Bridge",
                                                        "attachModel",
                                                        "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                                        mn.instructions.insert(insn, post);
                                }
                                changed = true;
                        }
                }
                return changed;
        }

        private static String directRenderer(String owner) {
                String bridge = "com/legacybridge/bridge/Legacy73DirectRenderer$";
                switch (owner) {
                        case "net/minecraft/client/render/entity/MobRenderer": return bridge + "Basic";
                        case "net/minecraft/client/render/entity/MobRendererBiped": return bridge + "Biped";
                        default: return null;
                }
        }

                                                                               
                                                                             
                                                                            
                                                                            
                                                                          
                                                                              
        private static TypeInsnNode duplicatedAllocation(MethodNode mn, AbstractInsnNode target, String owner) {
                try {
                        java.util.List<Object> stack = new ArrayList<Object>();
                        java.util.Set<LabelNode> jumpTargets = new java.util.HashSet<LabelNode>();
                        for (AbstractInsnNode in : mn.instructions.toArray()) {
                                if (in instanceof JumpInsnNode) jumpTargets.add(((JumpInsnNode) in).label);
                                if (in instanceof TableSwitchInsnNode) {
                                        jumpTargets.add(((TableSwitchInsnNode) in).dflt);
                                        jumpTargets.addAll(((TableSwitchInsnNode) in).labels);
                                }
                                if (in instanceof LookupSwitchInsnNode) {
                                        jumpTargets.add(((LookupSwitchInsnNode) in).dflt);
                                        jumpTargets.addAll(((LookupSwitchInsnNode) in).labels);
                                }
                        }
                        for (AbstractInsnNode in : mn.instructions) {
                                if (in instanceof LabelNode && jumpTargets.contains(in)) {
                                                                               
                                                                                   
                                        return null;
                                }
                                if (in == target) {
                                                                               
                                                                          
                                        int argc = Type.getArgumentTypes(((MethodInsnNode) target).desc).length;
                                        int need = argc + 1;
                                        if (stack.size() < need) return null;
                                        Object recv = stack.get(stack.size() - need);
                                        if (!(recv instanceof TypeInsnNode) || !owner.equals(((TypeInsnNode) recv).desc)) return null;
                                                                               
                                                                              
                                        if (stack.size() < need + 1) return null;
                                        Object below = stack.get(stack.size() - need - 1);
                                        return below == recv ? (TypeInsnNode)recv : null;
                                }
                                simStep(in, stack);
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                 
                                                                              
                                                                          
        private static void simStep(AbstractInsnNode in, java.util.List<Object> stack) {
                if (in instanceof FrameNode || in instanceof LineNumberNode) return;
                if (in instanceof LabelNode) return;
                int op = in.getOpcode();
                if (op <= 0) return;
                switch (op) {
                        case Opcodes.NOP: case Opcodes.GOTO: case Opcodes.IINC:
                                break;
                                         
                        case Opcodes.ACONST_NULL: case Opcodes.ICONST_M1: case Opcodes.ICONST_0:
                        case Opcodes.ICONST_1: case Opcodes.ICONST_2: case Opcodes.ICONST_3:
                        case Opcodes.ICONST_4: case Opcodes.ICONST_5: case Opcodes.FCONST_0:
                        case Opcodes.FCONST_1: case Opcodes.FCONST_2:
                        case Opcodes.BIPUSH: case Opcodes.SIPUSH:
                                stack.add("T"); break;
                        case Opcodes.LDC: {
                                Object c = ((LdcInsnNode) in).cst;
                                stack.add((c instanceof Double || c instanceof Long) ? "W" : "T"); break;
                        }
                                                                               
                                             
                        case Opcodes.LCONST_0: case Opcodes.LCONST_1: case Opcodes.DCONST_0:
                        case Opcodes.DCONST_1:
                                stack.add("W"); break;
                                                               
                        case Opcodes.ILOAD: case Opcodes.FLOAD: case Opcodes.ALOAD:
                                stack.add("T"); break;
                        case Opcodes.LLOAD: case Opcodes.DLOAD:
                                stack.add("W"); break;
                                                                
                        case Opcodes.ISTORE: case Opcodes.FSTORE: case Opcodes.ASTORE:
                        case Opcodes.LSTORE: case Opcodes.DSTORE:
                                popN(stack, 1); break;
                                      
                        case Opcodes.IALOAD: case Opcodes.FALOAD: case Opcodes.AALOAD:
                        case Opcodes.BALOAD: case Opcodes.CALOAD: case Opcodes.SALOAD:
                                popN(stack, 2); stack.add("T"); break;
                        case Opcodes.LALOAD: case Opcodes.DALOAD:
                                popN(stack, 2); stack.add("W"); break;
                                                                          
                        case Opcodes.IASTORE: case Opcodes.FASTORE: case Opcodes.AASTORE:
                        case Opcodes.BASTORE: case Opcodes.CASTORE: case Opcodes.SASTORE:
                        case Opcodes.LASTORE: case Opcodes.DASTORE:
                                popN(stack, 3); break;
                        case Opcodes.POP: popN(stack, 1); break;
                        case Opcodes.POP2: {
                                                       
                                if (!stack.isEmpty() && "W".equals(stack.get(stack.size() - 1))) {
                                        popN(stack, 1);
                                } else {
                                        popN(stack, 2);
                                }
                                break;
                        }
                        case Opcodes.DUP: {
                                if (!stack.isEmpty()) stack.add(stack.get(stack.size() - 1));
                                break;
                        }
                        case Opcodes.DUP_X1: {
                                if (stack.size() >= 2) {
                                        Object v = stack.remove(stack.size() - 1);
                                        stack.add(stack.size() - 1, v);
                                }
                                break;
                        }
                        case Opcodes.DUP_X2: {
                                if (stack.size() >= 2) {
                                        Object v = stack.remove(stack.size() - 1);
                                        int n = stack.size();
                                        stack.add(Math.max(0, n - 2), v);
                                }
                                break;
                        }
                        case Opcodes.DUP2: {
                                if (stack.size() >= 2) {
                                        if ("W".equals(stack.get(stack.size() - 1))) {
                                                stack.add("W");                      
                                        } else {
                                                stack.add(stack.get(stack.size() - 2));
                                                stack.add(stack.get(stack.size() - 2));
                                        }
                                }
                                break;
                        }
                        case Opcodes.DUP2_X1: case Opcodes.DUP2_X2: {
                                                                                    
                                break;
                        }
                        case Opcodes.SWAP: {
                                if (stack.size() >= 2) {
                                        Object a = stack.remove(stack.size() - 1);
                                        Object b = stack.remove(stack.size() - 1);
                                        stack.add(a); stack.add(b);
                                }
                                break;
                        }
                                                      
                        case Opcodes.IADD: case Opcodes.ISUB: case Opcodes.IMUL:
                        case Opcodes.IDIV: case Opcodes.IREM: case Opcodes.ISHL:
                        case Opcodes.ISHR: case Opcodes.IUSHR: case Opcodes.IAND:
                        case Opcodes.IOR: case Opcodes.IXOR: case Opcodes.FADD:
                        case Opcodes.FSUB: case Opcodes.FMUL: case Opcodes.FDIV:
                        case Opcodes.FREM:
                                popN(stack, 2); stack.add("T"); break;
                                                       
                        case Opcodes.LADD: case Opcodes.LSUB: case Opcodes.LMUL:
                        case Opcodes.LDIV: case Opcodes.LREM: case Opcodes.LAND:
                        case Opcodes.LOR: case Opcodes.LXOR: case Opcodes.DADD:
                        case Opcodes.DSUB: case Opcodes.DMUL: case Opcodes.DDIV:
                        case Opcodes.DREM:
                                popN(stack, 2); stack.add("W"); break;
                                                         
                        case Opcodes.LSHL: case Opcodes.LSHR: case Opcodes.LUSHR:
                                popN(stack, 2); stack.add("W"); break;
                                                   
                        case Opcodes.LCMP: case Opcodes.FCMPL: case Opcodes.FCMPG:
                        case Opcodes.DCMPL: case Opcodes.DCMPG:
                                popN(stack, 2); stack.add("T"); break;
                                                                        
                        case Opcodes.I2L: case Opcodes.I2D: case Opcodes.F2L: case Opcodes.F2D:
                                popN(stack, 1); stack.add("W"); break;
                        case Opcodes.L2I: case Opcodes.L2F: case Opcodes.L2D:
                        case Opcodes.D2I: case Opcodes.D2F: case Opcodes.D2L:
                        case Opcodes.I2B: case Opcodes.I2C: case Opcodes.I2S:
                        case Opcodes.I2F: case Opcodes.F2I:
                                popN(stack, 1); stack.add("T"); break;
                        case Opcodes.INEG: case Opcodes.FNEG:
                                popN(stack, 1); stack.add("T"); break;
                        case Opcodes.LNEG: case Opcodes.DNEG:
                                popN(stack, 1); stack.add("W"); break;
                                                                                
                        case Opcodes.IFEQ: case Opcodes.IFNE: case Opcodes.IFLT:
                        case Opcodes.IFGE: case Opcodes.IFGT: case Opcodes.IFLE:
                        case Opcodes.IFNULL: case Opcodes.IFNONNULL:
                                popN(stack, 1); break;
                        case Opcodes.IF_ICMPEQ: case Opcodes.IF_ICMPNE: case Opcodes.IF_ICMPLT:
                        case Opcodes.IF_ICMPGE: case Opcodes.IF_ICMPGT: case Opcodes.IF_ICMPLE:
                        case Opcodes.IF_ACMPEQ: case Opcodes.IF_ACMPNE:
                                popN(stack, 2); break;
                        case Opcodes.GETFIELD: {
                                Type t = Type.getType(((FieldInsnNode) in).desc);
                                popN(stack, 1);
                                stack.add(t.getSize() == 2 ? "W" : "T"); break;
                        }
                        case Opcodes.PUTFIELD:
                                popN(stack, 2); break;
                        case Opcodes.GETSTATIC: {
                                Type t = Type.getType(((FieldInsnNode) in).desc);
                                stack.add(t.getSize() == 2 ? "W" : "T"); break;
                        }
                        case Opcodes.PUTSTATIC:
                                popN(stack, 1); break;
                        case Opcodes.NEW: {
                                stack.add(in); break;
                        }
                        case Opcodes.NEWARRAY: case Opcodes.ANEWARRAY:
                                popN(stack, 1); stack.add("T"); break;
                        case Opcodes.MULTIANEWARRAY:
                                popN(stack, ((MultiANewArrayInsnNode) in).dims); stack.add("T"); break;
                        case Opcodes.CHECKCAST:
                                break;                            
                        case Opcodes.INSTANCEOF:
                                popN(stack, 1); stack.add("T"); break;
                        case Opcodes.MONITORENTER: case Opcodes.MONITOREXIT:
                                popN(stack, 1); break;
                        case Opcodes.INVOKEVIRTUAL: case Opcodes.INVOKEINTERFACE:
                        case Opcodes.INVOKESPECIAL: case Opcodes.INVOKESTATIC: {
                                MethodInsnNode mi = (MethodInsnNode) in;
                                Type[] as = Type.getArgumentTypes(mi.desc);
                                popN(stack, as.length + (op == Opcodes.INVOKESTATIC ? 0 : 1));
                                Type ret = Type.getReturnType(mi.desc);
                                if (ret.getSort() == Type.VOID) break;
                                stack.add(ret.getSize() == 2 ? "W" : "T"); break;
                        }
                        case Opcodes.INVOKEDYNAMIC: {
                                InvokeDynamicInsnNode idn = (InvokeDynamicInsnNode) in;
                                Type[] as = Type.getArgumentTypes(idn.desc);
                                popN(stack, as.length);
                                Type ret = Type.getReturnType(idn.desc);
                                if (ret.getSort() == Type.VOID) break;
                                stack.add(ret.getSize() == 2 ? "W" : "T"); break;
                        }
                        default:
                                                                             
                                                                          
                                break;
                }
        }

        private static void popN(java.util.List<Object> stack, int n) {
                for (int i = 0; i < n && !stack.isEmpty(); i++) stack.remove(stack.size() - 1);
        }

        static List<Integer> parsePerm(String s) {
                try {
                        List<Integer> out = new ArrayList<Integer>();
                        for (String p : s.split(",")) {
                                out.add(Integer.valueOf(p.replaceAll("[^0-9-]", "").trim()));
                        }
                        return out;
                } catch (Throwable t) {
                        return null;
                }
        }

        private static String superclassOf(String cls) {
                try {
                        ClassReader cr = new ClassReader(
                                        LegacyBTA73Bridge.readEngineClass(cls));
                        ClassNode n = new ClassNode();
                        cr.accept(n, 0);
                        return n.superName;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                               
        private static String findFinal(List<String> chain, String name, String desc) {
                for (String c : chain) {
                        Map<String, String> mm = finalMethods.get(c);
                        if (mm == null) continue;
                        String f = mm.get(name + "\t" + desc);
                        if ("F".equals(f)) return c;
                        if ("O".equals(f)) return null;                              
                }
                return null;
        }

                                                                               
                                                                            
                                                                            
                                                                        
        private static String openDriftDesc(List<String> chain, String owner, String name, String desc) {
                Map<String, String> mm = finalMethods.get(owner);
                if (mm == null) return null;
                for (Map.Entry<String, String> e : mm.entrySet()) {
                        if (!"O".equals(e.getValue())) continue;
                        String k = e.getKey();
                        int tab = k.indexOf('\t');
                        if (!k.substring(0, tab).equals(name)) continue;
                        String openDesc = k.substring(tab + 1);
                        if (openDesc.equals(desc)) continue;
                        if (adaptDescriptor(desc, desc, openDesc) != null) return openDesc;
                }
                return null;
        }

                                                                                   
                                                                            
          
                                                                           
                                                                              
                                                                            
                                                                         
                                                                            
                                                                               
                                                                           
                                                                               
                                                                             
                                                               
                                            
          
                                                                             
                                                                               
                                                                        
                                                                              
                                                                            
                                                                            
                                                                            

                                                                             
                                                                   
        static final Map<String, String> MEMBER_RENAMES = new HashMap<String, String>();
        static {
                MEMBER_RENAMES.put("net/minecraft/client/render/tessellator/TessellatorGeneral"
                                + "\tsetLightmapCoord\t(I)V", "setLightmapCoord1i");
                                                                             
                                                                               
                                                                               
                                                                        
                                                                            
                                                                           
                                                                         
                                                                         
                MEMBER_RENAMES.put("net/minecraft/client/render/tessellator/TessellatorGeneral"
                                + "\tsetColorOpaque\t(III)V", "setColorOpaque3i");
                MEMBER_RENAMES.put("net/minecraft/client/render/tessellator/TessellatorGeneral"
                                + "\tsetColorRGBA\t(IIII)V", "setColor4i");
        }

                                                                            
                                                                           
                                                                  
        static final Map<String, String> MISSING_COMPAT = new HashMap<String, String>();
        static {
                                                                               
                                                                            
                                                                         
                                               
                MISSING_COMPAT.put("getBlockBrightness"
                                + "\t(Lnet/minecraft/core/world/WorldSource;III)F", "getBlockBrightness");
                                                                               
                                                                               
                                                                               
                                                                               
                MISSING_COMPAT.put("isLightmapEnabled\t()Z", "isLightmapEnabled");
                                                                             
                                                                              
                                                                               
                                                                              
                                                                              
                MISSING_COMPAT.put("getBlockBoundsFromState"
                                + "\t(Lnet/minecraft/core/world/WorldSource;III)Lnet/minecraft/core/util/phys/AABB;",
                                "getBlockBoundsFromState");
                                                                              
                                                                              
                                                                               
                                                                 
                MISSING_COMPAT.put("getLightmapCoord"
                                + "\t(Lnet/minecraft/core/world/WorldSource;III)I", "getLightmapCoord");
                                                                    
                                                                             
                                                                            
                                                                            
                                                            
                MISSING_COMPAT.put("setColorOpaque_F\t(FFF)V", "tessSetColorOpaqueF");
                MISSING_COMPAT.put("setColorRGBA_F\t(FFFF)V", "tessSetColorRGBAF");
                                                                            
                                                                             
                                                                                 
                                                                              
                                                                           
                                                                               
                                                                             
                                                            
                MISSING_COMPAT.put("net/minecraft/core/world/World\tsetBlock\t(IIII)Z", "setBlock73");
                MISSING_COMPAT.put("net/minecraft/core/world/World\tsetBlockRaw\t(IIII)Z", "setBlock73");
                MISSING_COMPAT.put("net/minecraft/core/world/World\tsetBlockAndMetadata\t(IIIII)Z", "setBlockAndMeta73");
                MISSING_COMPAT.put("net/minecraft/core/world/World\tsetBlockMetadata\t(IIII)Z", "setBlockMeta73");
                MISSING_COMPAT.put("net/minecraft/core/world/World\tsetBlockMetadataWithNotify\t(IIII)V", "setBlockMetaNotify73");
        }

                                                                         
        static final Map<String, Boolean> ownerIsInterface = new HashMap<String, Boolean>();

        private static boolean isEngineInterface(String owner) {
                Boolean b = ownerIsInterface.get(owner);
                if (b != null) return b.booleanValue();
                boolean out = false;
                                                                              
                                                                               
                                                                                 
                                                                              
                                                                                 
                                                                             
                try {
                        byte[] bytes = com.legacybridge.bridge.LegacyBTA73Bridge.readEngineClass(owner);
                        out = bytes != null && (classAccessFromBytes(bytes) & 0x0200) != 0;
                } catch (Throwable ignored) {
                        out = false;                               
                }
                ownerIsInterface.put(owner, out);
                return out;
        }

                                   
        private static int u2(byte[] b, int off) {
                return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
        }

                                                                     
        private static int poolEnd(byte[] b) {
                try {
                        int n = u2(b, 8);
                        int off = 10;
                        int i = 1;
                        while (i < n) {
                                byte tag = b[off];
                                off++;
                                switch (tag) {
                                        case 1: { int len = u2(b, off); off += 2 + len; break; }
                                        case 7: case 8: case 16: case 19: case 20: off += 2; break;
                                        case 15: off += 3; break;
                                        case 3: case 4: off += 4; break;
                                        case 5: case 6: off += 8; i++; break;
                                        case 9: case 10: case 11: case 12: case 17: case 18: off += 4; break;
                                        default: return -1;
                                }
                                i++;
                        }
                        return off;
                } catch (Throwable t) {
                        return -1;
                }
        }

                                                                      
        private static int classAccessFromBytes(byte[] b) {
                int off = poolEnd(b);
                if (off < 0 || off + 2 > b.length) return 0;
                return u2(b, off);
        }

                                                                  
                                                                           
                                                                              
                                                                           
                                                                     
                        
        private static String[] classHierarchyFromBytes(byte[] b) {
                try {
                        if (b == null || b.length < 10) return null;
                        int off = poolEnd(b);
                        if (off < 0) return null;
                        off += 2;                
                        off += 2;              
                        int superIdx = u2(b, off); off += 2;
                        int nIf = u2(b, off); off += 2;
                        if (nIf < 0 || nIf > 64) return null;
                        int[] clsIdxs = new int[nIf];
                        for (int k = 0; k < nIf; k++) {
                                clsIdxs[k] = u2(b, off); off += 2;
                        }
                                                                                     
                        java.util.Map<Integer, String> cache = new HashMap<Integer, String>();
                        String sup = superIdx == 0 ? null : cpClassName(b, cache, superIdx);
                        StringBuilder ifs = new StringBuilder();
                        for (int k = 0; k < nIf; k++) {
                                String nm = cpClassName(b, cache, clsIdxs[k]);
                                if (nm == null) continue;
                                if (ifs.length() > 0) ifs.append(',');
                                ifs.append(nm);
                        }
                        return new String[] { sup, ifs.toString() };
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                
        private static String cpClassName(byte[] b, java.util.Map<Integer, String> cache, int idx) {
                try {
                        String hit = cache.get(idx);
                        if (hit != null) return hit;
                        int off = 10;
                        int n = u2(b, 8);
                        int i = 1;
                        while (i < n) {
                                byte tag = b[off];
                                int entryStart = off;
                                off++;
                                switch (tag) {
                                        case 1: { int len = u2(b, off); off += 2 + len; break; }
                                        case 7: {
                                                if (i == idx) {
                                                        int nameIdx = u2(b, off);
                                                        String nm = cpUtf8(b, nameIdx);
                                                        cache.put(idx, nm);
                                                        return nm;
                                                }
                                                off += 2; break;
                                        }
                                        case 8: case 16: case 19: case 20: off += 2; break;
                                        case 15: off += 3; break;
                                        case 3: case 4: off += 4; break;
                                        case 5: case 6: off += 8; i++; break;
                                        case 9: case 10: case 11: case 12: case 17: case 18: off += 4; break;
                                        default: return null;
                                }
                                i++;
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                }
        }

                                         
        private static String cpUtf8(byte[] b, int idx) {
                try {
                        int off = 10;
                        int n = u2(b, 8);
                        int i = 1;
                        while (i < n) {
                                byte tag = b[off];
                                off++;
                                switch (tag) {
                                        case 1: {
                                                int len = u2(b, off);
                                                if (i == idx) {
                                                        return new String(b, off + 2, len,
                                                                        java.nio.charset.StandardCharsets.UTF_8);
                                                }
                                                off += 2 + len; break;
                                        }
                                        case 7: case 8: case 16: case 19: case 20: off += 2; break;
                                        case 15: off += 3; break;
                                        case 3: case 4: off += 4; break;
                                        case 5: case 6: off += 8; i++; break;
                                        case 9: case 10: case 11: case 12: case 17: case 18: off += 4; break;
                                        default: return null;
                                }
                                i++;
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                            
        private static java.util.Set<String> typeClosureBytes(String cls) {
                java.util.Set<String> out = new java.util.LinkedHashSet<String>();
                java.util.ArrayDeque<String> q = new java.util.ArrayDeque<String>();
                q.add(cls);
                while (!q.isEmpty() && out.size() < 64) {
                        String c = q.poll();
                        if (c == null || !out.add(c)) continue;
                        byte[] b;
                        try {
                                b = com.legacybridge.bridge.LegacyBTA73Bridge.readEngineClass(c);
                        } catch (Throwable t) {
                                b = null;
                        }
                        if (b == null) continue;
                        String[] hi = classHierarchyFromBytes(b);
                        if (hi == null) continue;
                        if (hi[0] != null && !"java/lang/Object".equals(hi[0])) q.add(hi[0]);
                        if (!hi[1].isEmpty()) {
                                for (String f : hi[1].split(",")) {
                                        if (f != null && !f.isEmpty()) q.add(f);
                                }
                        }
                }
                return out;
        }

                                                                              
                                                                            
                                                  
        private static boolean isInterfaceBytes(String cls) {
                try {
                        byte[] b = com.legacybridge.bridge.LegacyBTA73Bridge.readEngineClass(cls);
                        if (b == null || b.length < 10) return false;
                        int pos = 8;
                        int cpn = ((b[pos] & 0xFF) << 8) | (b[pos + 1] & 0xFF);
                        pos += 2;
                        int i = 1;
                        while (i < cpn && pos < b.length) {
                                int tag = b[pos] & 0xFF;
                                pos++;
                                int sz;
                                switch (tag) {
                                        case 1: {
                                                int ln = ((b[pos] & 0xFF) << 8) | (b[pos + 1] & 0xFF);
                                                sz = 2 + ln;
                                                break;
                                        }
                                        case 7: case 8: case 16: case 19: case 20: sz = 2; break;
                                        case 15: sz = 3; break;
                                        case 3: case 4: case 9: case 10: case 11: case 12: case 17: case 18: sz = 4; break;
                                        case 5: case 6: sz = 8; i++; break;
                                        default: return false;
                                }
                                pos += sz;
                                i++;
                        }
                        if (pos + 2 > b.length) return false;
                        int acc = ((b[pos] & 0xFF) << 8) | (b[pos + 1] & 0xFF);
                        return (acc & 0x0200) != 0;
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                          
                                                                      
                                                                
        static List<String> engineAncestors(String cls) {
                List<String> out = new ArrayList<String>();
                java.util.Set<String> seen = new HashSet<String>();
                String c = cls;
                while (c != null && !seen.contains(c)) {
                        seen.add(c);
                        if (!"java/lang/Object".equals(c)) out.add(c);
                        String sup = supersOf.get(c);
                        if (sup == null) sup = superclassOf(c);
                        c = sup;
                }
                return out;
        }

                                                                          
        private static boolean engineDeclares(String cls, String name, String desc) {
                try {
                        byte[] b = com.legacybridge.bridge.LegacyBTA73Bridge.readEngineClass(cls);
                        if (b == null) return false;
                        ClassNode n = new ClassNode();
                        new ClassReader(b).accept(n, 0);
                        for (MethodNode m : n.methods) {
                                if (m.name.equals(name) && m.desc.equals(desc)) return true;
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                             
                                                                               
                                                                 
        static String remapDescThrough(String desc, Map<String, String> renames) {
                if (desc == null || renames == null || renames.isEmpty()) return desc;
                Type[] args = Type.getArgumentTypes(desc);
                Type ret = Type.getReturnType(desc);
                StringBuilder sb = new StringBuilder("(");
                for (Type a : args) {
                        if (a.getSort() == Type.OBJECT) {
                                String to = renames.get(a.getInternalName());
                                sb.append(to != null ? "L" + to + ";" : a.getDescriptor());
                        } else {
                                sb.append(a.getDescriptor());
                        }
                }
                sb.append(")");
                if (ret.getSort() == Type.OBJECT) {
                        String to = renames.get(ret.getInternalName());
                        sb.append(to != null ? "L" + to + ";" : ret.getDescriptor());
                } else {
                        sb.append(ret.getDescriptor());
                }
                return sb.toString();
        }

                                                                                   
                                                     

                                                                             
                                                                             
                                                                            
                                                                            
                                                                      
                                                                           
                                                                             
        private static final String[][] LOGIC_BRIDGES = {
                                                                       
                                                                                             
                        { "canBlockStay", "(Lnet/minecraft/core/world/World;III)Z",
                          "canStay", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z", "0" },
                        { "canPlaceBlockAt", "(Lnet/minecraft/core/world/World;III)Z",
                          "canPlaceAt", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z", "0" },
                                                                                  
                        { "onNeighborBlockChange", "(Lnet/minecraft/core/world/World;IIII)V",
                          "onNeighborChanged", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)V", "1" },
                                                                                         
                        { "onBlockRightClicked", "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/util/helper/Side;DD)Z",
                          "onInteracted", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/util/helper/Side;DD)Z", "2" },
                                                                                     
                        { "onPlacedByMob", "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;Lnet/minecraft/core/entity/Mob;DD)V",
                          "onPlacedByMob", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;Lnet/minecraft/core/entity/Mob;DD)V", "3" },
                                                                                   
                                                                                    
                                                                                 
                                                                                   
                                                                               
                                                                               
                                                                    
                        { "getCollisionBoundingBoxFromPool", "(Lnet/minecraft/core/world/WorldSource;III)Lnet/minecraft/core/util/phys/AABB;",
                          "getCollisionAABB", "(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)Lorg/joml/primitives/AABBdc;", "4" },
                                                                                      
                                                                         
                        { "onEntityCollidedWithBlock", "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/Entity;)V",
                          "onEntityInside", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/entity/Entity;Lorg/joml/Vector3d;)V", "5" },
                                                                               
                        { "onEntityWalking", "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/Entity;)V",
                          "onEntityWalkedOn", "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/entity/Entity;)V", "6" },
        };

                                                                          
                                                                                 
                                                                             
                                                                           
                                                                            
                                                                            
        private static boolean hasMethod(ClassNode cn, String name, String desc) {
                for (MethodNode m : cn.methods) {
                        if (m.name.equals(name) && m.desc.equals(desc)) return true;
                }
                return false;
        }

        private static boolean synthesizeBridges(ClassNode cn, List<String> chain) {
                boolean changed = false;
                try {
                                                                                  
                                                                        
                        if (cn.name.contains("Dripleaf") || cn.name.contains("PowderSnow")) {
                                StringBuilder dbg = new StringBuilder("[syn-diag] " + cn.name + " super=" + cn.superName
                                                + " chain=" + chain + " methods:");
                                for (MethodNode m : cn.methods) {
                                        dbg.append(' ').append(m.name).append('|').append(m.desc);
                                }
                                com.legacybridge.Logger.warn(dbg.toString());
                        }
                                                      
                        if (chain.contains("net/minecraft/core/block/BlockLogic")) {
                                                                                     
                                                                                    
                                                                                     
                                                                                     
                                                                         
                                                                                   
                                                                                
                                                                                  
                                                                                   
                                                                                
                                                                                 
                                if (cn.name.endsWith("DripleafBig")
                                                && !hasMethod(cn, "canPlaceAt",
                                                                "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z")) {
                                        String cd = "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z";
                                        MethodNode mv = new MethodNode(Opcodes.ACC_PUBLIC, "canPlaceAt", cd, null, null);
                                        InsnList il = mv.instructions;
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 2));
                                        il.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                        "net/minecraft/core/world/pos/TilePosc", "x", "()I", true));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 2));
                                        il.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                        "net/minecraft/core/world/pos/TilePosc", "y", "()I", true));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 2));
                                        il.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                        "net/minecraft/core/world/pos/TilePosc", "z", "()I", true));
                                        il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                        "com/legacybridge/bridge/Legacy73Compat", "dripleafBigCanPlaceAt",
                                                        "(Ljava/lang/Object;Lnet/minecraft/core/world/World;III)Z", false));
                                        il.add(new InsnNode(Opcodes.IRETURN));
                                        mv.maxStack = 6;
                                        mv.maxLocals = 6;
                                        cn.methods.add(mv);
                                        changed = true;
                                        com.legacybridge.Logger.info("[bta73-syn] " + cn.name
                                                        + ": canPlaceAt -> dripleafBigCanPlaceAt (water OR ground)");
                                }
                                for (String[] spec : LOGIC_BRIDGES) {
                                        String oldName = spec[0], oldDesc = spec[1];
                                        String newName = spec[2], newDesc = spec[3];
                                        int mode = Integer.parseInt(spec[4]);
                                        if (oldName.equals(newName) && hasMethod(cn, newName, newDesc)) continue;                   
                                        if (!hasMethod(cn, oldName, oldDesc)) continue;
                                        if (hasMethod(cn, newName, newDesc)) continue;                    
                                        MethodNode mv = new MethodNode(Opcodes.ACC_PUBLIC, newName, newDesc,
                                                        null, null);
                                        InsnList il = mv.instructions;
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                                                                                 
                                        String[] xyz = { "x", "y", "z" };
                                        for (String ax : xyz) {
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 2));
                                                il.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                                                "net/minecraft/core/world/pos/TilePosc",
                                                                ax, "()I", true));
                                        }
                                        if (mode == 1) {
                                                                                   
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 3));
                                                il.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                                                                "net/minecraft/core/block/Block",
                                                                "id", "()I", false));
                                        } else if (mode == 2) {
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 3));          
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 4));        
                                                il.add(new VarInsnNode(Opcodes.DLOAD, 5));
                                                il.add(new VarInsnNode(Opcodes.DLOAD, 7));
                                        } else if (mode == 3) {
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 3));        
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 4));       
                                                il.add(new VarInsnNode(Opcodes.DLOAD, 5));
                                                il.add(new VarInsnNode(Opcodes.DLOAD, 7));
                                        } else if (mode == 5 || mode == 6) {
                                                                                         
                                                il.add(new VarInsnNode(Opcodes.ALOAD, 3));          
                                                                                               
                                        }
                                        if (mode == 4) {
                                                                                                   
                                                                                                     
                                                                                                   
                                                                                         
                                                                                              
                                                                                        
                                                il.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cn.name,
                                                                oldName, oldDesc, false));
                                                il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                                "com/legacybridge/bridge/Legacy73Compat", "wrapAABB",
                                                                "(Lnet/minecraft/core/util/phys/AABB;)Lorg/joml/primitives/AABBdc;", false));
                                                il.add(new InsnNode(Opcodes.ARETURN));
                                                mv.maxStack = 8;
                                                mv.maxLocals = 6;
                                                cn.methods.add(mv);
                                                changed = true;
                                                com.legacybridge.Logger.info("[bta73-syn] " + cn.name + ": "
                                                                + newName + " -> " + oldName + " (mode " + mode + ")");
                                                continue;
                                        }
                                        il.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cn.name,
                                                        oldName, oldDesc, false));
                                        il.add(new InsnNode(newDesc.endsWith("Z") ? Opcodes.IRETURN : Opcodes.RETURN));
                                        mv.maxStack = 8;
                                        mv.maxLocals = 10;
                                        cn.methods.add(mv);
                                        changed = true;
                                        com.legacybridge.Logger.info("[bta73-syn] " + cn.name + ": "
                                                        + newName + " -> " + oldName + " (mode " + mode + ")");
                                }
                        }
                                                       
                        if (chain.contains("net/minecraft/client/render/entity/MobRenderer")
                                        && !"net/minecraft/client/render/entity/MobRenderer".equals(cn.name)) {
                                String gDesc = "(Lnet/minecraft/core/entity/Mob;FFI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;";
                                if (!hasMethod(cn, "getAndSetupModelForLayer", gDesc)) {
                                        MethodNode mv = new MethodNode(Opcodes.ACC_PUBLIC,
                                                        "getAndSetupModelForLayer", gDesc, null, null);
                                        InsnList il = mv.instructions;
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                        il.add(new VarInsnNode(Opcodes.FLOAD, 2));
                                        il.add(new VarInsnNode(Opcodes.FLOAD, 3));
                                        il.add(new VarInsnNode(Opcodes.ILOAD, 4));
                                        il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                        "com/legacybridge/bridge/LegacyBTA73Bridge$ClientRendering",
                                                        "legacyModelLayer",
                                                        "(Ljava/lang/Object;Lnet/minecraft/core/entity/Mob;FFI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;",
                                                        false));
                                        il.add(new InsnNode(Opcodes.ARETURN));
                                        mv.maxStack = 6;
                                        mv.maxLocals = 6;
                                        cn.methods.add(mv);
                                        changed = true;
                                        com.legacybridge.Logger.info("[bta73-syn] " + cn.name
                                                        + ": getAndSetupModelForLayer -> LegacyBTA73Bridge.ClientRendering.legacyModelLayer");
                                }
                                String pDesc = "(Lnet/minecraft/core/entity/Mob;DDDFF)V";
                                if (!hasMethod(cn, "preRenderTransform", pDesc)) {
                                        MethodNode mv = new MethodNode(Opcodes.ACC_PUBLIC,
                                                        "preRenderTransform", pDesc, null, null);
                                        InsnList il = mv.instructions;
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                                                                                
                                                                           
                                        il.add(new VarInsnNode(Opcodes.DLOAD, 2));
                                        il.add(new VarInsnNode(Opcodes.DLOAD, 4));
                                        il.add(new VarInsnNode(Opcodes.DLOAD, 6));
                                        il.add(new VarInsnNode(Opcodes.FLOAD, 8));
                                        il.add(new VarInsnNode(Opcodes.FLOAD, 9));
                                        il.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                        "com/legacybridge/bridge/LegacyBTA73Bridge",
                                                        "legacyPreRender",
                                                        "(Ljava/lang/Object;Lnet/minecraft/core/entity/Mob;DDDFF)V",
                                                        false));
                                        il.add(new InsnNode(Opcodes.RETURN));
                                        mv.maxStack = 8;
                                        mv.maxLocals = 8;
                                        cn.methods.add(mv);
                                        changed = true;
                                        com.legacybridge.Logger.info("[bta73-syn] " + cn.name
                                                        + ": preRenderTransform -> LegacyBTA73Bridge.legacyPreRender");
                                }
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-syn] failed on " + cn.name + ": " + t);
                }
                return changed;
        }

                                                                       
                                                                            
                                                                          
                                                                            
                                                                           
                                                                          
                                                                         
                                                                          
                                                                     
                                                                       
                                                                   
                                                            
                                                                         
                                                                           
                                                                        
                                                                         
        private static boolean migrateMayPlaceOn(ClassNode cn, List<String> chain) {
                boolean changed = false;
                try {
                        if (!chain.contains("net/minecraft/core/block/BlockLogic")) return false;
                        boolean blockForm = hasMethod(cn, "mayPlaceOn", "(Lnet/minecraft/core/block/Block;)Z");
                        boolean intForm = hasMethod(cn, "mayPlaceOn", "(I)Z");
                                                                                  
                                                                                 
                                                                                  
                                                                     
                        if (intForm && !blockForm && !hasMethod(cn, "lb$mayPlaceOnI", "(I)Z")) {
                                for (MethodNode m : cn.methods) {
                                        if (m.name.equals("mayPlaceOn") && m.desc.equals("(I)Z")) {
                                                m.name = "lb$mayPlaceOnI";
                                                changed = true;
                                        }
                                }
                                if (changed) {
                                        MethodNode mv = new MethodNode(Opcodes.ACC_PUBLIC, "mayPlaceOn",
                                                        "(Lnet/minecraft/core/block/Block;)Z", null, null);
                                        InsnList il = mv.instructions;
                                        org.objectweb.asm.tree.LabelNode nonNull = new org.objectweb.asm.tree.LabelNode();
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                        il.add(new JumpInsnNode(Opcodes.IFNONNULL, nonNull));
                                        il.add(new InsnNode(Opcodes.ICONST_0));
                                        il.add(new InsnNode(Opcodes.IRETURN));
                                        il.add(nonNull);
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                        il.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                        il.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                                                        "net/minecraft/core/block/Block", "id", "()I", false));
                                        il.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cn.name,
                                                        "lb$mayPlaceOnI", "(I)Z", false));
                                        il.add(new InsnNode(Opcodes.IRETURN));
                                        mv.maxStack = 3;
                                        mv.maxLocals = 3;
                                        cn.methods.add(mv);
                                        blockForm = true;
                                        com.legacybridge.Logger.info("[bta73-syn] " + cn.name
                                                        + ": mayPlaceOn(I)Z -> lb$mayPlaceOnI + mayPlaceOn(Block)Z");
                                }
                        }
                                                                                  
                                                                              
                                                                                
                                                                                
                                                                                  
                                                                                 
                                                                              
                                                                                  
                                                                                 
                                                                            
                                                                             
                                                                                
                                                                
                        if (chain.contains("net/minecraft/core/block/BlockLogicFlower")
                                        && (blockForm || intForm)
                                        && !hasMethod(cn, "canStay",
                                                        "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z")) {
                                MethodNode cs = new MethodNode(Opcodes.ACC_PUBLIC, "canStay",
                                                "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z",
                                                null, null);
                                InsnList cil = cs.instructions;
                                cil.add(new VarInsnNode(Opcodes.ALOAD, 0));
                                cil.add(new VarInsnNode(Opcodes.ALOAD, 1));
                                cil.add(new VarInsnNode(Opcodes.ALOAD, 2));
                                cil.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                "com/legacybridge/bridge/Legacy73Compat", "flowerCanStay",
                                                "(Ljava/lang/Object;Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z",
                                                false));
                                cil.add(new InsnNode(Opcodes.IRETURN));
                                cs.maxStack = 3;
                                cs.maxLocals = 3;
                                cn.methods.add(cs);
                                changed = true;
                                com.legacybridge.Logger.info("[bta73-syn] " + cn.name
                                                + ": canStay -> flowerCanStay (cave-flora guard)");
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-syn] mayPlaceOn migration failed on "
                                        + cn.name + ": " + t);
                }
                return changed;
        }

           
                                                                     
                                                                            
                                                                         
                                                                
                                                                            
                                                                       
                                                                      
                                                                  
                                                  
                                                                      
                                                                          
        public static byte[] fixInterfaceDefaultSupers(byte[] bytes) {
                try {
                        ClassNode cn = new ClassNode();
                        new ClassReader(bytes).accept(cn, 0);
                        final String className = cn.name;
                        boolean changed = false;
                        final String TARGET_OWNER = "net/minecraft/core/block/BlockLogic";
                        final String TARGET_NAME = "onNeighborBlockChange";
                        final String TARGET_DESC = "(Lnet/minecraft/core/world/World;IIII)V";
                        final String SUPER_OWNER = "net/minecraft/core/block/BlockLogic";
                        final String SUPER_NAME = "onNeighborChanged";
                        final String SUPER_DESC = "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)V";
                        for (MethodNode mn : cn.methods) {
                                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                        if (!(insn instanceof MethodInsnNode)) continue;
                                        MethodInsnNode mi = (MethodInsnNode) insn;
                                        if (mi.getOpcode() != Opcodes.INVOKESPECIAL) continue;
                                        if (!TARGET_OWNER.equals(mi.owner) || !TARGET_NAME.equals(mi.name)
                                                        || !TARGET_DESC.equals(mi.desc)) continue;
                                                                               
                                                                                      
                                        int need = 6;
                                        java.util.List<AbstractInsnNode> pushes = new ArrayList<AbstractInsnNode>(need);
                                        AbstractInsnNode cur = mi.getPrevious();
                                        boolean simple = true;
                                        for (int k = 0; k < need; k++) {
                                                if (cur == null || !(cur instanceof VarInsnNode)) { simple = false; break; }
                                                pushes.add(0, cur);
                                                cur = cur.getPrevious();
                                        }
                                        if (!simple) continue;
                                        VarInsnNode thisL = (VarInsnNode) pushes.get(0);
                                        VarInsnNode worldL = (VarInsnNode) pushes.get(1);
                                        VarInsnNode xL = (VarInsnNode) pushes.get(2);
                                        VarInsnNode yL = (VarInsnNode) pushes.get(3);
                                        VarInsnNode zL = (VarInsnNode) pushes.get(4);
                                        VarInsnNode idL = (VarInsnNode) pushes.get(5);
                                        if (thisL.getOpcode() != Opcodes.ALOAD || worldL.getOpcode() != Opcodes.ALOAD
                                                        || xL.getOpcode() != Opcodes.ILOAD || yL.getOpcode() != Opcodes.ILOAD
                                                        || zL.getOpcode() != Opcodes.ILOAD || idL.getOpcode() != Opcodes.ILOAD) continue;
                                        InsnList rep = new InsnList();
                                        rep.add(new VarInsnNode(Opcodes.ALOAD, thisL.var));
                                        rep.add(new VarInsnNode(Opcodes.ALOAD, worldL.var));
                                        rep.add(new TypeInsnNode(Opcodes.NEW, "net/minecraft/core/world/pos/TilePos"));
                                        rep.add(new InsnNode(Opcodes.DUP));
                                        rep.add(new VarInsnNode(Opcodes.ILOAD, xL.var));
                                        rep.add(new VarInsnNode(Opcodes.ILOAD, yL.var));
                                        rep.add(new VarInsnNode(Opcodes.ILOAD, zL.var));
                                        rep.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,
                                                        "net/minecraft/core/world/pos/TilePos", "<init>", "(III)V", false));
                                        rep.add(new VarInsnNode(Opcodes.ILOAD, idL.var));
                                        rep.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                                                        "net/minecraft/core/block/Blocks", "getBlock",
                                                        "(I)Lnet/minecraft/core/block/Block;", false));
                                        for (AbstractInsnNode pn : pushes) {
                                                mn.instructions.remove(pn);
                                        }
                                        mi.owner = SUPER_OWNER;
                                        mi.name = SUPER_NAME;
                                        mi.desc = SUPER_DESC;
                                        mn.instructions.insertBefore((AbstractInsnNode) insn, rep);
                                        changed = true;
                                        com.legacybridge.Logger.info("[bta73-ov] super onNeighborBlockChange(World,IIII) of "
                                                        + className + "." + mn.name
                                                        + " retargeted to BlockLogic.onNeighborChanged(World,TilePosc,Block)"
                                                        + " (interface-default recursion guard)");
                                }
                        }
                        if (!changed) return bytes;
                        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                        cn.accept(cw);
                        return cw.toByteArray();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-ov] interface-default super fix failed: " + t);
                        return bytes;
                }
        }

                                                                              
        public static byte[] adaptOverrides(byte[] bytes, Map<String, String> classRenames) {
                ClassNode cn = new ClassNode();
                new ClassReader(bytes).accept(cn, 0);
                boolean changed = false;
                List<String> chain = engineAncestors(cn.superName);
                for (MethodNode mn : cn.methods) {
                        if (mn.name.startsWith("<")) continue;
                                                                                  
                                                            
                        if (DeepItemModels73.adapt(cn.name, mn)) changed = true;
                        if (LegacyMobEffects73.adapt(cn.name, chain.contains(LegacyMobEffects73.ENTITY)
                                        && cn.fields.stream().noneMatch(f -> "noPhysics".equals(f.name)), mn))
                                changed = true;
                        if (fixupCalls(cn, mn, classRenames)) changed = true;
                                                                                 
                                                                 
                        if (hasInjectionAnno(mn)) continue;
                        try {
                                String[] pair = findDriftForOverride(chain, mn, classRenames);
                                if (pair != null) {
                                        String desc80 = pair[1];
                                        if (preserveRendererBridge(cn, chain, mn, desc80)) continue;
                                        if (adaptOverrideBody(mn, pair[0], desc80, classRenames)) {
                                                mn.desc = desc80;
                                                changed = true;
                                                com.legacybridge.Logger.info("[bta73-ov] adapted override "
                                                                + cn.name + "." + mn.name + " -> " + desc80);
                                                                                 
                                                                            
                                                                                  
                                                                                   
                                                if (fixupCalls(cn, mn, classRenames)) changed = true;
                                        }
                                }
                        } catch (Throwable t) {
                                com.legacybridge.Logger.warn("[bta73-ov] override adapt failed on "
                                                + cn.name + "." + mn.name + ": " + t);
                        }
                }
                                                                           
                                                                           
                                                                             
                                                                          
                                                                         
                                                               
                if (synthesizeBridges(cn, chain)) changed = true;
                                                                              
                                                                           
                                                                        
                                                                        
                                                            
                if (migrateMayPlaceOn(cn, chain)) changed = true;
                if (!changed) return bytes;
                ClassWriter cw = framesWriter();
                try {
                        cn.accept(cw);
                        return cw.toByteArray();
                } catch (Throwable t) {
                                                                           
                                                                             
                                                                          
                        try {
                                java.io.File d = new java.io.File("build/augment-out/dump73");
                                d.mkdirs();
                                StringBuilder sb = new StringBuilder();
                                sb.append("class ").append(cn.name).append(" methods:\n");
                                for (MethodNode m : cn.methods) {
                                        sb.append("  ").append(m.name).append(m.desc)
                                                        .append(" maxLocals=").append(m.maxLocals)
                                                        .append(" maxStack=").append(m.maxStack).append('\n');
                                                                                         
                                        if (!m.name.startsWith("<")) {
                                                for (AbstractInsnNode ai : m.instructions.toArray()) {
                                                        if (ai instanceof MethodInsnNode) {
                                                                MethodInsnNode mm = (MethodInsnNode) ai;
                                                                sb.append("    ").append(opcodeName(mm.getOpcode()))
                                                                                .append(' ').append(mm.owner).append('.')
                                                                                .append(mm.name).append(mm.desc).append('\n');
                                                        } else if (ai instanceof VarInsnNode) {
                                                                VarInsnNode vv = (VarInsnNode) ai;
                                                                sb.append("    ").append(opcodeName(vv.getOpcode()))
                                                                                .append(' ').append(vv.var).append('\n');
                                                        } else if (ai instanceof FieldInsnNode) {
                                                                FieldInsnNode ff = (FieldInsnNode) ai;
                                                                sb.append("    ").append(opcodeName(ff.getOpcode()))
                                                                                .append(' ').append(ff.owner).append('.')
                                                                                .append(ff.name).append(ff.desc).append('\n');
                                                        } else if (ai instanceof LabelNode) {
                                                                sb.append("    L:\n");
                                                        }
                                                }
                                        }
                                }
                                java.io.FileOutputStream fo = new java.io.FileOutputStream(
                                                new java.io.File(d, cn.name.substring(cn.name.lastIndexOf('/') + 1) + ".txt"));
                                try {
                                        fo.write(sb.toString().getBytes("UTF-8"));
                                } finally {
                                        fo.close();
                                }
                        } catch (Throwable ignored) {
                        }
                        throw t;
                }
        }

        private static String opcodeName(int op) {
                switch (op) {
                        case Opcodes.INVOKEVIRTUAL: return "invokevirtual";
                        case Opcodes.INVOKESTATIC: return "invokestatic";
                        case Opcodes.INVOKEINTERFACE: return "invokeinterface";
                        case Opcodes.INVOKESPECIAL: return "invokespecial";
                        case Opcodes.GETFIELD: return "getfield";
                        case Opcodes.GETSTATIC: return "getstatic";
                        case Opcodes.PUTFIELD: return "putfield";
                        case Opcodes.ALOAD: return "aload";
                        case Opcodes.ILOAD: return "iload";
                        case Opcodes.DLOAD: return "dload";
                        case Opcodes.ASTORE: return "astore";
                        case Opcodes.ISTORE: return "istore";
                        case Opcodes.DSTORE: return "dstore";
                        default: return "op" + op;
                }
        }

        private static boolean hasInjectionAnno(MethodNode mn) {
                List<AnnotationNode> ma = annos(mn.visibleAnnotations, mn.invisibleAnnotations);
                if (ma.isEmpty()) return false;
                for (AnnotationNode an : ma) {
                        if (INJECT_ANNOS.contains(an.desc)) return true;
                }
                return false;
        }

        private static boolean bridgeOldAabbCall(MethodInsnNode call) {
                final String boxOwner = "org/joml/primitives/AABBd";
                final String box = "L" + boxOwner + ";";
                if (!boxOwner.equals(call.owner)) return false;
                String name;
                if (call.getOpcode() == Opcodes.INVOKESTATIC &&
                                "getTemporaryBB".equals(call.name) && ("(DDDDDD)" + box).equals(call.desc)) {
                        name = "getBoundingBoxFromPool";
                } else if (call.getOpcode() == Opcodes.INVOKEVIRTUAL) {
                        if ("copy".equals(call.name) && ("()" + box).equals(call.desc)) {
                                name = "copy";
                        } else if (("(DDD)" + box).equals(call.desc) && "grow".equals(call.name)) {
                                name = "expand";
                        } else if (("(DDD)" + box).equals(call.desc) && "move".equals(call.name)) {
                                name = "offset";
                        } else {
                                return false;
                        }
                        call.desc = "(" + box + call.desc.substring(1);
                } else {
                        return false;
                }
                call.setOpcode(Opcodes.INVOKESTATIC);
                call.owner = "com/legacybridge/bridge/LegacyAABBBridge";
                call.name = name;
                call.itf = false;
                return true;
        }

                                      
        private static boolean fixupCalls(ClassNode cn, MethodNode mn, Map<String, String> classRenames) {
                boolean changed = false;
                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                                                                             
                                                                                
                                                                              
                                                                              
                                                                                
                                                                             
                        if (insn instanceof FieldInsnNode) {
                                FieldInsnNode fi = (FieldInsnNode) insn;
                                if (fi.getOpcode() == Opcodes.GETFIELD
                                                && "net/minecraft/client/render/block/model/RenderBlocks".equals(fi.owner)
                                                && "blockAccess".equals(fi.name)
                                                && fi.desc.equals("Lnet/minecraft/core/world/WorldSource;")) {
                                        Integer srcSlot = worldSourceSlot(mn);
                                        if (srcSlot != null) {
                                                InsnList repl = new InsnList();
                                                repl.add(new InsnNode(Opcodes.POP));
                                                repl.add(new VarInsnNode(Opcodes.ALOAD, srcSlot));
                                                mn.instructions.insert(fi, repl);
                                                mn.instructions.remove(fi);
                                                changed = true;
                                                continue;
                                        } else {
                                                com.legacybridge.Logger.warn("[bta73-ov] " + cn.name + "."
                                                                + mn.name + ": RenderBlocks.blockAccess with no WorldSource param in sight");
                                        }
                                }
                        }
                        if (!(insn instanceof MethodInsnNode)) continue;
                        MethodInsnNode mi = (MethodInsnNode) insn;
                        if (bridgeOldAabbCall(mi)) {
                                changed = true;
                                continue;
                        }
                                                          
                        String rn = MEMBER_RENAMES.get(mi.owner + "\t" + mi.name + "\t" + mi.desc);
                        if (rn == null && classRenames != null) {
                                                                               
                                String rev = null;
                                for (Map.Entry<String, String> e : classRenames.entrySet()) {
                                        if (e.getValue().equals(mi.owner)) { rev = e.getKey(); break; }
                                }
                                if (rev != null) {
                                        rn = MEMBER_RENAMES.get(rev + "\t" + mi.name + "\t" + mi.desc);
                                }
                        }
                        if (rn != null && !rn.equals(mi.name)) {
                                mi.name = rn;
                                changed = true;
                        }
                                                                        
                        if (mi.getOpcode() == Opcodes.INVOKEVIRTUAL
                                        || mi.getOpcode() == Opcodes.INVOKESPECIAL
                                        || mi.getOpcode() == Opcodes.INVOKESTATIC) {
                                if (isEngineInterface(mi.owner) && mi.getOpcode() != Opcodes.INVOKESTATIC) {
                                        mi.setOpcode(Opcodes.INVOKEINTERFACE);
                                        mi.itf = true;
                                        changed = true;
                                }
                        } else if (mi.getOpcode() == Opcodes.INVOKEINTERFACE) {
                                if (!isEngineInterface(mi.owner)) {
                                                                                 
                                                                                   
                                                                             
                                        try {
                                                byte[] ob = com.legacybridge.bridge.LegacyBTA73Bridge.readEngineClass(mi.owner);
                                                if (ob != null && (classAccessFromBytes(ob) & 0x0200) == 0) {
                                                        mi.setOpcode(Opcodes.INVOKEVIRTUAL);
                                                        mi.itf = false;
                                                        changed = true;
                                                }
                                        } catch (Throwable ignored) {
                                        }
                                }
                        }
                                                                                 
                                                                                  
                                                                                   
                                                                               
                                                                                  
                        String compat = MISSING_COMPAT.get(mi.name + "\t" + mi.desc);
                                                                                    
                                                                                 
                        String compatScoped = MISSING_COMPAT.get(mi.owner + "\t" + mi.name + "\t" + mi.desc);
                        if (compatScoped != null) compat = compatScoped;
                        if (compat != null
                                        && !"com/legacybridge/bridge/Legacy73Compat".equals(mi.owner)) {
                                boolean engineHas = false;
                                for (String anc : engineAncestors(cn.superName)) {
                                        if (engineDeclares(anc, mi.name, mi.desc)) { engineHas = true; break; }
                                }
                                if (!mi.owner.equals(cn.name)) {
                                                                                              
                                                                                   
                                        for (String anc : engineAncestors(cn.superName)) {
                                                if (mi.owner.equals(anc)) { engineHas = true; break; }
                                        }
                                }
                                if (!engineHas) {
                                                                                         
                                                                                         
                                                                                   
                                                                                       
                                        boolean wasStatic = mi.getOpcode() == Opcodes.INVOKESTATIC;
                                        String newDesc = wasStatic
                                                        ? mi.desc
                                                        : "(Ljava/lang/Object;" + mi.desc.substring(1);
                                        String compatName = compat;
                                        if (wasStatic) {
                                                                                                   
                                                compatName = compat + "S";
                                        }
                                        mi.setOpcode(Opcodes.INVOKESTATIC);
                                        mi.owner = "com/legacybridge/bridge/Legacy73Compat";
                                        mi.name = compatName;
                                        mi.desc = newDesc;
                                        mi.itf = false;
                                        changed = true;
                                }
                        }
                                                                               
                                                                               
                                                                              
                                                                               
                                                                              
                        if (mi.owner.startsWith("turniplabs/halplibe/")) {
                                if (halplibeDriftFixup(cn, mn, mi)) changed = true;
                        }
                                                                                
                                                                             
                                                                              
                                                                               
                                                                             
                                                                              
                                                                                   
                                                                               
                                                                           
                                                                      
                                                                                 
                                                                                 
                                         
                        if ("mayPlaceOn".equals(mi.name) && "(I)Z".equals(mi.desc)
                                        && mi.getOpcode() != Opcodes.INVOKESTATIC) {
                                mn.instructions.insertBefore(mi, new MethodInsnNode(
                                                Opcodes.INVOKESTATIC,
                                                "com/legacybridge/bridge/Legacy73Compat",
                                                "blockOrAir",
                                                "(I)Lnet/minecraft/core/block/Block;", false));
                                mi.desc = "(Lnet/minecraft/core/block/Block;)Z";
                                changed = true;
                        }
                }
                return changed;
        }

                                                                      
                                                                         
                                                                            
                                                    
        private static boolean halplibeDriftFixup(ClassNode cn, MethodNode mn, MethodInsnNode mi) {
                                                                       
                if ("turniplabs/halplibe/helper/BlockBuilder".equals(mi.owner)
                                && "setTickOnLoad".equals(mi.name)
                                && "()Lturniplabs/halplibe/helper/BlockBuilder;".equals(mi.desc)) {
                        mn.instructions.insertBefore(mi, new InsnNode(Opcodes.ICONST_1));
                        mi.name = "setTicking";
                        mi.desc = "(Z)Lturniplabs/halplibe/helper/BlockBuilder;";
                        return true;
                }
                                                                              
                                                                       
                                                                            
                                                                
                if ("turniplabs/halplibe/helper/BlockBuilder".equals(mi.owner)
                                && "setVisualUpdateOnMetadata".equals(mi.name)
                                && "()Lturniplabs/halplibe/helper/BlockBuilder;".equals(mi.desc)) {
                        mn.instructions.remove(mi);
                        return true;
                }
                                                                             
                                                                             
                                                                           
                                                                    
                if ("turniplabs/halplibe/helper/EntityHelper".equals(mi.owner)
                                && "createEntity".equals(mi.name)
                                && "(Ljava/lang/Class;Lnet/minecraft/core/util/collection/NamespaceID;Ljava/lang/String;)V".equals(mi.desc)) {
                        mi.setOpcode(Opcodes.INVOKESTATIC);
                        mi.owner = "com/legacybridge/bridge/Legacy73Compat";
                        mi.name = "createEntity";
                        mi.desc = "(Ljava/lang/Class;Lnet/minecraft/core/util/collection/NamespaceID;Ljava/lang/String;)V";
                        mi.itf = false;
                        return true;
                }
                                                                    
                                                                     
                                                           
                if ("turniplabs/halplibe/helper/ModelHelper".equals(mi.owner)
                                && "setEntityModel".equals(mi.name)
                                && "(Ljava/lang/Class;Ljava/util/function/Supplier;)V".equals(mi.desc)) {
                        InsnList repl = new InsnList();
                        repl.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "java/util/function/Supplier", "get", "()Ljava/lang/Object;", true));
                        repl.add(new org.objectweb.asm.tree.TypeInsnNode(Opcodes.CHECKCAST,
                                        "net/minecraft/client/render/entity/EntityRenderer"));
                        mn.instructions.insertBefore(mi, repl);
                        mi.setOpcode(Opcodes.INVOKESTATIC);
                        mi.desc = "(Ljava/lang/Class;Lnet/minecraft/client/render/entity/EntityRenderer;)V";
                        mi.itf = false;
                        return true;
                }
                                                                                
                                                                               
                if ("turniplabs/halplibe/helper/recipeBuilders/RecipeBuilderBlastFurnace".equals(mi.owner)
                                && "setInput".equals(mi.name)
                                && mi.desc.endsWith(")Lturniplabs/halplibe/helper/recipeBuilders/RecipeBuilderFurnace;")) {
                        mi.desc = mi.desc.substring(0, mi.desc.lastIndexOf(')') + 1)
                                        + "Lturniplabs/halplibe/helper/recipeBuilders/RecipeBuilderBlastFurnace;";
                        return true;
                }
                return false;
        }

                                                                            
                                          
        private static Integer worldSourceSlot(MethodNode mn) {
                try {
                        Type[] ps = Type.getArgumentTypes(mn.desc);
                        int slot = 1;
                        for (Type t : ps) {
                                if (t.getSort() == Type.OBJECT
                                                && "net/minecraft/core/world/WorldSource".equals(t.getInternalName())) {
                                        return slot;
                                }
                                slot += t.getSize();
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static boolean isFaceMethodName(String n) {
                return "renderTopFace".equals(n) || "renderBottomFace".equals(n)
                                || "renderNorthFace".equals(n) || "renderSouthFace".equals(n)
                                || "renderWestFace".equals(n) || "renderEastFace".equals(n);
        }

                                                                        
                                                                  
        private static String[] findDriftForOverride(List<String> chain, MethodNode mn,
                        Map<String, String> classRenames) {
                for (String anc : chain) {
                        Map<String, Map<String, String>> byName = sigDrift.get(anc);
                        if (byName == null) continue;
                        Map<String, String> dd = byName.get(mn.name);
                        if (dd == null) continue;
                        for (Map.Entry<String, String> e : dd.entrySet()) {
                                String desc73r = remapDescThrough(e.getKey(), classRenames);
                                if (!mn.desc.equals(desc73r)) continue;
                                String desc80 = e.getValue();
                                if (mn.desc.equals(desc80)) continue;                         
                                                                            
                                if (!engineDeclares(anc, mn.name, desc80)) continue;
                                return new String[] { desc73r, desc80 };
                        }
                }
                return null;
        }

        private static boolean preserveRendererBridge(ClassNode owner, List<String> chain,
                        MethodNode method, String targetDesc) {
                final String renderPrefix = "(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;";
                final String entityRender = renderPrefix + "Lnet/minecraft/core/entity/Entity;DDDFF)V";
                final String mobRender = renderPrefix + "Lnet/minecraft/core/entity/Mob;DDDFF)V";
                final int bridge = Opcodes.ACC_BRIDGE | Opcodes.ACC_SYNTHETIC;
                final String renderer = "net/minecraft/client/render/entity/MobRenderer";
                if (!"render".equals(method.name) || (method.access & bridge) != bridge ||
                                !entityRender.equals(method.desc) || !mobRender.equals(targetDesc) ||
                                !chain.contains(renderer) || !engineDeclares(renderer, method.name, entityRender)) {
                        return false;
                }
                                                                             
                                                                            
                for (MethodNode other : owner.methods) {
                        if (other != method && other.name.equals(method.name) && other.desc.equals(mobRender)) {
                                return true;
                        }
                }
                return false;
        }

                                                                       
                                                                        
                                                                      
                                                                        
                                                                         
        private static boolean adaptOverrideBody(MethodNode mn, String desc73, String desc80,
                        Map<String, String> classRenames) {
                stripParamLayout(mn);
                Type[] oldP = Type.getArgumentTypes(desc73);
                Type[] newP = Type.getArgumentTypes(desc80);
                Map<Integer, Integer> slotMap = new HashMap<Integer, Integer>();
                                                                                                   
                List<int[]> tileRuns = new ArrayList<int[]>();
                List<int[]> blockUnpacks = new ArrayList<int[]>();
                                                                              
                                                                   
                int insertedSourceSlot = -1;
                                                                               
                                                                               
                                                                
                List<int[]> insertedTailSlots = new ArrayList<int[]>();
                int oldSlot = 1, newSlot = 1;
                int i = 0, j = 0;
                boolean ok = true;
                while (i < oldP.length) {
                        if (j >= newP.length) { ok = false; break; }
                        Type a = oldP[i], b = newP[j];
                                              
                        if (a.getSort() == Type.INT && b.getSort() == Type.OBJECT
                                        && "net/minecraft/core/world/pos/TilePosc".equals(b.getInternalName())
                                        && i + 2 < oldP.length
                                        && oldP[i + 1].getSort() == Type.INT && oldP[i + 2].getSort() == Type.INT) {
                                tileRuns.add(new int[] { newSlot, oldSlot, oldSlot + 1, oldSlot + 2 });
                                oldSlot += 3;
                                newSlot += 1;
                                i += 3;
                                j += 1;
                                continue;
                        }
                                                            
                        if (a.getSort() == Type.INT && b.getSort() == Type.OBJECT
                                        && "net/minecraft/core/block/Block".equals(b.getInternalName())) {
                                blockUnpacks.add(new int[] { newSlot, oldSlot });
                                oldSlot += 1;
                                newSlot += 1;
                                i += 1;
                                j += 1;
                                continue;
                        }
                                          
                        if (a.equals(b)) {
                                slotMap.put(oldSlot, newSlot);
                                oldSlot += a.getSize();
                                newSlot += b.getSize();
                                i++;
                                j++;
                                continue;
                        }
                                                                          
                        if (a.getSort() == Type.OBJECT && b.getSort() == Type.OBJECT) {
                                slotMap.put(oldSlot, newSlot);
                                oldSlot += 1;
                                newSlot += 1;
                                i++;
                                j++;
                                continue;
                        }
                                                                                
                                                                              
                                                
                        if (b.getSort() == Type.OBJECT || b.getSort() == Type.INT
                                        || b.getSort() == Type.BOOLEAN) {
                                if (b.getSort() == Type.OBJECT
                                                && "net/minecraft/core/world/WorldSource".equals(b.getInternalName())
                                                && insertedSourceSlot < 0) {
                                        insertedSourceSlot = newSlot;
                                }
                                insertedTailSlots.add(new int[] { newSlot, b.getSort() });
                                newSlot += b.getSize();
                                j++;
                                continue;
                        }
                                                                              
                        ok = false;
                        break;
                }
                                                                              
                while (j < newP.length) {
                        insertedTailSlots.add(new int[] { newSlot, newP[j].getSort() });
                        newSlot += newP[j].getSize();
                        j++;
                }
                if (!ok) return false;
                int oldParamsEnd = 1;
                for (Type t : oldP) oldParamsEnd += t.getSize();
                int newParamsEnd = newSlot;                            
                                                               
                                                                               
                                                                                
                int cursor = newParamsEnd;
                for (int k = 0; k < tileRuns.size(); k++) {
                        int[] r = tileRuns.get(k);
                        int oldX = r[1], oldY = r[2], oldZ = r[3];
                        int xs = cursor, ys = cursor + 1, zs = cursor + 2;
                        slotMap.put(oldX, xs);
                        slotMap.put(oldY, ys);
                        slotMap.put(oldZ, zs);
                        tileRuns.set(k, new int[] { r[0], xs, ys, zs });
                        cursor += 3;
                }
                                                                   
                                                                              
                for (int k = 0; k < blockUnpacks.size(); k++) {
                        int[] u = blockUnpacks.get(k);
                        int oldI = u[1];
                        int unpack = cursor;
                        slotMap.put(oldI, unpack);
                        blockUnpacks.set(k, new int[] { u[0], unpack });
                        cursor += 1;
                }
                                                             
                int oldMax = Math.max(mn.maxLocals, oldParamsEnd);
                for (int l = oldParamsEnd; l < oldMax; l++) {
                        if (!slotMap.containsKey(l)) {
                                slotMap.put(l, l + (cursor - oldParamsEnd));
                        }
                }
                mn.maxLocals = Math.max(cursor, oldMax + (cursor - oldParamsEnd));
                                     
                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                        if (insn instanceof VarInsnNode) {
                                VarInsnNode v = (VarInsnNode) insn;
                                Integer to = slotMap.get(v.var);
                                if (to != null) v.var = to;
                        } else if (insn instanceof org.objectweb.asm.tree.IincInsnNode) {
                                org.objectweb.asm.tree.IincInsnNode inc =
                                                (org.objectweb.asm.tree.IincInsnNode) insn;
                                Integer to = slotMap.get(inc.var);
                                if (to != null) inc.var = to;
                        }
                }
                                                                                
                InsnList pro = new InsnList();
                for (int[] r : tileRuns) {
                        pro.add(new VarInsnNode(Opcodes.ALOAD, r[0]));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "x", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, r[1]));
                        pro.add(new VarInsnNode(Opcodes.ALOAD, r[0]));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "y", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, r[2]));
                        pro.add(new VarInsnNode(Opcodes.ALOAD, r[0]));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,
                                        "net/minecraft/core/world/pos/TilePosc", "z", "()I", true));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, r[3]));
                }
                for (int[] u : blockUnpacks) {
                        pro.add(new VarInsnNode(Opcodes.ALOAD, u[0]));
                        pro.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                                        "net/minecraft/core/block/Block", "id", "()I", false));
                        pro.add(new VarInsnNode(Opcodes.ISTORE, u[1]));
                }
                mn.instructions.insert(pro);
                                                                             
                                                                               
                                                    
                                                                             
                                                                             
                                                                              
                try {
                        superCallRewrite(mn, desc73, desc80, tileRuns, blockUnpacks,
                                        insertedSourceSlot, insertedTailSlots);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73-ov] super-call rewrite failed on "
                                        + mn.name + ": " + t);
                }
                return true;
        }

                                                                         
                                                                            
                                                                           
                                                                          
                                                                          
                                                                            
                               
        private static void middleRunRewrite(MethodNode mn, String desc73, String desc80,
                        List<int[]> tileRuns, List<int[]> insertedTailSlots) {
                if (tileRuns.isEmpty()) return;
                Type[] oldP = Type.getArgumentTypes(desc73);
                java.util.Map<Integer, int[]> runByXs = new java.util.HashMap<Integer, int[]>();
                for (int[] r : tileRuns) {
                        runByXs.put(r[1], r);                                    
                }
                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                        if (!(insn instanceof MethodInsnNode)) continue;
                        MethodInsnNode mi = (MethodInsnNode) insn;
                        if (mi.getOpcode() != Opcodes.INVOKESPECIAL) continue;
                        if (!mi.name.equals(mn.name)) continue;
                        if (!mi.desc.equals(desc73)) continue;
                                                                               
                                                                            
                        java.util.List<AbstractInsnNode> pushes =
                                        new ArrayList<AbstractInsnNode>(oldP.length);
                        AbstractInsnNode cur = mi.getPrevious();
                        boolean simple = true;
                        for (int k = 0; k < oldP.length; k++) {
                                if (cur == null || !(cur instanceof VarInsnNode)) { simple = false; break; }
                                VarInsnNode v = (VarInsnNode) cur;
                                int psort = oldP[oldP.length - 1 - k].getSort();
                                                                                       
                                                                                         
                                                                                     
                                                                                  
                                                                            
                                boolean primLoad = (psort == Type.INT || psort == Type.BOOLEAN
                                                || psort == Type.BYTE || psort == Type.SHORT || psort == Type.CHAR);
                                boolean isLoad = (v.getOpcode() == Opcodes.ALOAD
                                                && psort == Type.OBJECT)
                                                || ((v.getOpcode() == Opcodes.ILOAD) && primLoad);
                                if (!isLoad) { simple = false; break; }
                                pushes.add(0, cur);
                                cur = cur.getPrevious();
                        }
                        if (!simple) continue;
                                                                                 
                                                            
                        InsnList rep = new InsnList();
                        int p = 0;
                        boolean ok = true;
                        while (p < oldP.length) {
                                Type a = oldP[p];
                                if (a.getSort() == Type.INT && p + 2 < oldP.length
                                                && oldP[p + 1].getSort() == Type.INT
                                                && oldP[p + 2].getSort() == Type.INT) {
                                        VarInsnNode lx = (VarInsnNode) pushes.get(p);
                                        VarInsnNode ly = (VarInsnNode) pushes.get(p + 1);
                                        VarInsnNode lz = (VarInsnNode) pushes.get(p + 2);
                                        int[] run = runByXs.get(lx.var);
                                        if (run != null && ly.var == run[2] && lz.var == run[3]) {
                                                rep.add(new VarInsnNode(Opcodes.ALOAD, run[0]));
                                                p += 3;
                                                continue;
                                        }
                                }
                                rep.add(pushes.get(p).clone(null));
                                p += a.getSize();
                        }
                        if (!ok) continue;
                                                                          
                                                                         
                        for (int[] ins : insertedTailSlots) {
                                int sort = ins[1];
                                if (sort == Type.OBJECT) {
                                        rep.add(new VarInsnNode(Opcodes.ALOAD, ins[0]));
                                } else if (sort == Type.BOOLEAN || sort == Type.INT) {
                                        rep.add(new VarInsnNode(Opcodes.ILOAD, ins[0]));
                                } else if (sort == Type.LONG) {
                                        rep.add(new VarInsnNode(Opcodes.LLOAD, ins[0]));
                                } else if (sort == Type.FLOAT) {
                                        rep.add(new VarInsnNode(Opcodes.FLOAD, ins[0]));
                                } else if (sort == Type.DOUBLE) {
                                        rep.add(new VarInsnNode(Opcodes.DLOAD, ins[0]));
                                }
                        }
                                                                          
                        for (AbstractInsnNode pn : pushes) {
                                mn.instructions.remove(pn);
                        }
                        mn.instructions.insertBefore((AbstractInsnNode) insn, rep);
                        mi.desc = desc80;
                        com.legacybridge.Logger.info("[bta73-ov] middle-run super call adapted: "
                                        + mi.name + " -> " + desc80);
                }
        }

                                                                 
        private static void superCallRewrite(MethodNode mn, String desc73, String desc80,
                        List<int[]> tileRuns, List<int[]> blockUnpacks, int sourceSlot,
                        List<int[]> insertedTailSlots) {
                Type[] oldP = Type.getArgumentTypes(desc73);
                                                                        
                                                   
                boolean tailIII = oldP.length >= 3
                                && oldP[oldP.length - 1].getSort() == Type.INT
                                && oldP[oldP.length - 2].getSort() == Type.INT
                                && oldP[oldP.length - 3].getSort() == Type.INT
                                && Type.getArgumentTypes(desc80).length == oldP.length - 2
                                && Type.getArgumentTypes(desc80)[oldP.length - 3].getSort() == Type.OBJECT
                                && "net/minecraft/core/world/pos/TilePosc"
                                                .equals(Type.getArgumentTypes(desc80)[oldP.length - 3].getInternalName());
                                              
                boolean tailI = !tailIII && oldP.length >= 1
                                && oldP[oldP.length - 1].getSort() == Type.INT
                                && Type.getArgumentTypes(desc80).length == oldP.length
                                && Type.getArgumentTypes(desc80)[oldP.length - 1].getSort() == Type.OBJECT
                                && "net/minecraft/core/block/Block"
                                                .equals(Type.getArgumentTypes(desc80)[oldP.length - 1].getInternalName());
                                                                                  
                boolean tailIIISrc = false;
                if (tailIII && sourceSlot > 0) {
                        Type[] newP = Type.getArgumentTypes(desc80);
                                                                                
                                                                            
                        tailIIISrc = newP.length >= 2
                                        && "net/minecraft/core/world/WorldSource"
                                                        .equals(newP[newP.length - 2].getInternalName());
                }
                if (!tailIII && !tailI) {
                                                                                  
                                                                                    
                                                                                   
                                                                               
                                                                                 
                                                                                 
                                                                                 
                                                                                        
                                                
                        middleRunRewrite(mn, desc73, desc80, tileRuns, insertedTailSlots);
                        return;
                }
                java.util.Map<Integer, int[]> runByXs = new java.util.HashMap<Integer, int[]>();
                for (int[] r : tileRuns) {
                        runByXs.put(r[1], r);                                         
                }
                java.util.Map<Integer, int[]> blockByUnpack = new java.util.HashMap<Integer, int[]>();
                for (int[] u : blockUnpacks) {
                        blockByUnpack.put(u[1], u);                                           
                }
                for (AbstractInsnNode insn : mn.instructions.toArray()) {
                        if (!(insn instanceof MethodInsnNode)) continue;
                        MethodInsnNode mi = (MethodInsnNode) insn;
                        if (mi.getOpcode() != Opcodes.INVOKESPECIAL) continue;
                        if (!mi.name.equals(mn.name)) continue;
                        if (!mi.desc.equals(desc73)) continue;
                                                        
                        if (tailI) {
                                AbstractInsnNode prev = mi.getPrevious();
                                if (prev instanceof VarInsnNode && prev.getOpcode() == Opcodes.ILOAD) {
                                        int v = ((VarInsnNode) prev).var;
                                        int[] bu = blockByUnpack.get(v);
                                        if (bu != null) {
                                                VarInsnNode al = new VarInsnNode(Opcodes.ALOAD, bu[0]);
                                                mn.instructions.set(prev, al);
                                                mi.desc = desc80;
                                        } else {
                                                                                               
                                                                                              
                                                                                            
                                                                                               
                                                String owner0 = mi.owner;
                                                String name0 = mi.name;
                                                String desc73Full = mi.desc;
                                                String blockDesc = lookupBlockDesc(desc73Full);
                                                mi.setOpcode(Opcodes.INVOKESTATIC);
                                                mi.owner = "com/legacybridge/bridge/Legacy73Compat";
                                                mi.name = "blockFromId";
                                                mi.desc = "(I)Lnet/minecraft/core/block/Block;";
                                                mn.instructions.insert(mi, new MethodInsnNode(
                                                                Opcodes.INVOKESPECIAL, owner0, name0, blockDesc, false));
                                        }
                                }
                        } else if (tailIII) {
                                                                 
                                AbstractInsnNode i3 = mi.getPrevious();
                                AbstractInsnNode i2 = i3 != null ? i3.getPrevious() : null;
                                AbstractInsnNode i1 = i2 != null ? i2.getPrevious() : null;
                                if (i3 instanceof VarInsnNode && i3.getOpcode() == Opcodes.ILOAD
                                                && i2 instanceof VarInsnNode && i2.getOpcode() == Opcodes.ILOAD
                                                && i1 instanceof VarInsnNode && i1.getOpcode() == Opcodes.ILOAD) {
                                        int[] run = runByXs.get(((VarInsnNode) i1).var);
                                        if (run != null && ((VarInsnNode) i2).var == run[2]
                                                        && ((VarInsnNode) i3).var == run[3]) {
                                                InsnList rep = new InsnList();
                                                if (tailIIISrc) {
                                                        rep.add(new VarInsnNode(Opcodes.ALOAD, sourceSlot));
                                                }
                                                rep.add(new VarInsnNode(Opcodes.ALOAD, run[0]));
                                                mn.instructions.insert(i1, rep);
                                                mn.instructions.remove(i1);
                                                mn.instructions.remove(i2);
                                                mn.instructions.remove(i3);
                                                mi.desc = desc80;
                                        }
                                }
                        }
                }
        }

        private static String lookupBlockDesc(String intDesc) {
                                                     
                int cp = intDesc.lastIndexOf(')');
                return intDesc.substring(0, cp) + "Lnet/minecraft/core/block/Block;" + intDesc.substring(cp);
        }
}
