package com.legacybridge.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

   
                                                                             
                                                                        
                                                  
  
                                                                        
                                                 
                                                                               
                                                                              
                                                                              
                                                                      
                                                                    
  
                                                                               
                                                                           
                                     
   
public final class DonorMerger implements Opcodes {

                                                                     
    public interface ClassBytes {
        byte[] bytes(String internalName);
    }

                                                        
    public interface Exists {
        boolean exists(String name, String desc, boolean isMethod);
    }

    private DonorMerger() {
    }

                                                                               
                                                                       
                                                                               
                                                                           
                                                                           
                                                                         
                                                                         
                                                                        
                                                                        
                                                                             
                                                  
    private static final java.util.Set<String> ENGINE_SHADOW_DENY = new java.util.HashSet<String>(
                    java.util.Arrays.asList(
                    "net/minecraft/core/world/World\u0001getBlockId\u0001(III)I",
                    "net/minecraft/core/world/World\u0001isBlockNormalCube\u0001(III)Z"));

                                                                               
    static boolean returnsShimConstructsCore(MethodNode mn) {
        String ret = mn.desc.substring(mn.desc.indexOf(')') + 1);
        if (!ret.startsWith("Lnet/minecraft/src/")) return false;
        if (mn.instructions == null) return false;
        for (AbstractInsnNode insn : mn.instructions.toArray()) {
            if (insn instanceof org.objectweb.asm.tree.TypeInsnNode) {
                org.objectweb.asm.tree.TypeInsnNode ti = (org.objectweb.asm.tree.TypeInsnNode) insn;
                if (ti.getOpcode() == org.objectweb.asm.Opcodes.NEW
                                && ti.desc.startsWith("net/minecraft/core/")) {
                    return true;
                }
            }
        }
        return false;
    }

                                                                             
                                                                        
    private static boolean hasSelfSpecial(MethodNode m, String targetName) {
        return hasSelfSpecial(m, targetName, null);
    }

                                                                           
                                                                              
                                                                            
                                                                      
                                                                       
                                                                           
                                          
    private static boolean hasSelfSpecial(MethodNode m, String targetName, java.util.Set<String> chain) {
        if (m.instructions == null) return false;
        for (AbstractInsnNode insn : m.instructions.toArray()) {
            if (insn instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode) insn;
                if (mi.getOpcode() == org.objectweb.asm.Opcodes.INVOKESPECIAL) {
                    if (mi.owner.equals(targetName)) return true;
                    if (mi.name.equals("<init>")) continue;                                   
                    if (chain != null && !chain.contains(mi.owner)) return true;
                }
            }
        }
        return false;
    }

    public static byte[] merge(byte[] targetBytes, byte[] donorBytes, final Exists exists,
                               final ClassBytes classBytes, StringBuilder report) {
        return merge(targetBytes, donorBytes, exists, classBytes, report, false);
    }

                                                                          
                                                                               

                                                                             
                                                                        


    public static byte[] merge(byte[] targetBytes, byte[] donorBytes, final Exists exists,
                               final ClassBytes classBytes, StringBuilder report, boolean dropClinit) {
        return merge(targetBytes, donorBytes, exists, classBytes, report, dropClinit, false);
    }

                                                                              
                                                                          
                                                                           
                                                                          
                                                                 
    public static byte[] merge(byte[] targetBytes, byte[] donorBytes, final Exists exists,
                               final ClassBytes classBytes, StringBuilder report, boolean dropClinit, boolean noFrames) {
        ClassNode target = new ClassNode();
        new ClassReader(targetBytes).accept(target, 0);
        ClassNode donor = new ClassNode();
        new ClassReader(donorBytes).accept(donor, 0);

                                                                            
                                                                             
                                                                              
                                                             
        final boolean targetIsInterface = (target.access & ACC_INTERFACE) != 0;

        int addedF = 0, addedM = 0, skippedF = 0, skippedM = 0;
        final java.util.Set<String> addedStatics = new java.util.HashSet<String>();

                           
        for (FieldNode df : donor.fields) {
            if (targetIsInterface) {
                                                             
                skippedF++;
                continue;
            }
            boolean ex = exists.exists(df.name, df.desc, false);
            boolean own = hasField(target, df.name);
            if (!ex && !own) {
                target.fields.add(df);
                addedF++;
                if ((df.access & ACC_STATIC) != 0) {
                    addedStatics.add(df.name + "\u0001" + df.desc);
                }
            } else {
                skippedF++;
            }
        }

                            
                                                                           
        final java.util.Set<String> targetChain = new java.util.HashSet<String>();
        {
            String cur = target.superName;
            int guard = 0;
            while (cur != null && !cur.equals("java/lang/Object") && guard++ < 24) {
                targetChain.add(cur);
                byte[] b = classBytes != null ? classBytes.bytes(cur) : null;
                if (b == null) break;
                try {
                    cur = new ClassReader(b).getSuperName();
                } catch (Throwable t) {
                    break;
                }
            }
        }
        List<MethodNode> donorInits = new ArrayList<MethodNode>();
        for (MethodNode dm : donor.methods) {
            if (dm.name.equals("<init>")) continue;
            if (dm.name.equals("<clinit>")) { donorInits.add(dm); continue; }
                                                                              
                                                                              
                                                                        
                                                                             
                                                                        
            if (hasSelfSpecial(dm, target.name, targetChain)) {
                skippedM++;
                continue;
            }
                                                                              
                                                                         
                                                                          
                                                                
            if (returnsShimConstructsCore(dm)) {
                skippedM++;
                continue;
            }
            boolean ex = exists.exists(dm.name, dm.desc, true);
            boolean own = hasMethod(target, dm.name, dm.desc);
            if (ENGINE_SHADOW_DENY.contains(target.name + "\u0001" + dm.name + "\u0001" + dm.desc)) {
                System.out.println("[LegacyAgent] shadow-deny: " + target.name + "." + dm.name + dm.desc
                                + " kept the ENGINE default (donor body skipped)");
                skippedM++;
                continue;
            }
            if (!ex && !own) {
                if (targetIsInterface) {
                                                                             
                    dm.access = (dm.access & ~(ACC_PRIVATE | ACC_PROTECTED | ACC_FINAL
                            | ACC_SYNCHRONIZED | ACC_BRIDGE)) | ACC_PUBLIC;
                                                                               
                                                                             
                                                                          
                    if ((dm.access & ACC_ABSTRACT) != 0 && dm.instructions == null) {
                        skippedM++;
                        continue;
                    }
                }
                target.methods.add(dm);
                addedM++;
            } else {
                skippedM++;
            }
        }

                                  
        int clinitAdded = 0;
        for (MethodNode dClinit : donorInits) {
            if (dropClinit) {
                                                                            
                                                                              
                                                                            
                                                                               
                                                                        
                                                                            
                                                                               
                                                                              
                                                                       
                InsnList salvaged = salvageSafeStaticInits(dClinit, addedStatics);
                MethodNode tClinit = null;
                for (MethodNode m : target.methods) {
                    if (m.name.equals("<clinit>") && m.desc.equals("()V")) { tClinit = m; break; }
                }
                if (salvaged != null && salvaged.size() > 0 && tClinit == null) {
                    MethodNode fresh = new MethodNode(ACC_STATIC, "<clinit>", "()V", null, null);
                    fresh.instructions.add(salvaged);
                    fresh.instructions.add(new InsnNode(RETURN));
                    fresh.maxStack = 1;                                     
                    fresh.maxLocals = 0;
                    target.methods.add(fresh);
                    clinitAdded++;
                }
                break;
            }
            InsnList safe = neutralize(dClinit.instructions, exists);
            MethodNode tClinit = null;
            for (MethodNode m : target.methods) {
                if (m.name.equals("<clinit>") && m.desc.equals("()V")) { tClinit = m; break; }
            }
            if (tClinit == null) {
                tClinit = new MethodNode(ACC_STATIC, "<clinit>", "()V", null, null);
                target.methods.add(tClinit);
            }
            tClinit.instructions.add(safe);
            if (tClinit.tryCatchBlocks == null) tClinit.tryCatchBlocks = new ArrayList<TryCatchBlockNode>();
                                                                                         
            tClinit.tryCatchBlocks.addAll(dClinit.tryCatchBlocks);
            clinitAdded++;
        }

        ClassWriter cw = new ClassWriter((noFrames ? 0 : ClassWriter.COMPUTE_FRAMES) | ClassWriter.COMPUTE_MAXS) {
            @Override
            protected String getCommonSuperClass(String type1, String type2) {
                return manualCommonSuper(type1, type2, classBytes);
            }
        };
        target.accept(cw);
        if (report != null) {
            report.append("merge ").append(donor.name).append(" -> ").append(target.name)
                    .append(" +").append(addedF).append("f +").append(addedM).append("m")
                    .append(" (skip ").append(skippedF).append("f ").append(skippedM).append("m")
                    .append(", clinit ").append(clinitAdded).append(")\n");
        }
        return cw.toByteArray();
    }

       
                                                                             
                                                                          
                                                                          
                                                                             
                                                                          
                                                                     
       
    private static InsnList salvageSafeStaticInits(MethodNode clinit, java.util.Set<String> addedStatics) {
        InsnList out = new InsnList();
        java.util.List<AbstractInsnNode> pending = new ArrayList<AbstractInsnNode>();
        for (AbstractInsnNode insn : clinit.instructions.toArray()) {
            int op = insn.getOpcode();
            if (op == -1) continue;                                  
            if (op == PUTSTATIC) {
                FieldInsnNode fin = (FieldInsnNode) insn;
                if (addedStatics.contains(fin.name + "\u0001" + fin.desc) && sliceIsSafe(pending)) {
                    java.util.Map<LabelNode, LabelNode> none = new java.util.HashMap<LabelNode, LabelNode>();
                    for (AbstractInsnNode p : pending) out.add(p.clone(none));
                    out.add(insn.clone(none));
                }
                pending.clear();
            } else {
                pending.add(insn);
            }
        }
        return out.size() > 0 ? out : null;
    }

                                                                      
    private static boolean sliceIsSafe(java.util.List<AbstractInsnNode> slice) {
        for (AbstractInsnNode n : slice) {
            int op = n.getOpcode();
            switch (op) {
                case LDC:
                    Object cst = ((LdcInsnNode) n).cst;
                    if (!(cst instanceof String || cst instanceof Integer || cst instanceof Float
                            || cst instanceof Long || cst instanceof Double || cst instanceof Short
                            || cst instanceof Byte || cst instanceof Character || cst instanceof Boolean)) {
                        return false;                                                   
                    }
                    break;
                case ICONST_0: case ICONST_1: case ICONST_2: case ICONST_3: case ICONST_4: case ICONST_5:
                case LCONST_0: case LCONST_1: case FCONST_0: case FCONST_1: case FCONST_2:
                case DCONST_0: case DCONST_1:
                case BIPUSH: case SIPUSH:
                case NEWARRAY:
                    break;
                case ANEWARRAY: {
                    String desc = ((TypeInsnNode) n).desc;
                                                                           
                                                                             
                    if (!(desc.equals("[Z") || desc.equals("[B") || desc.equals("[C") || desc.equals("[S")
                            || desc.equals("[I") || desc.equals("[J") || desc.equals("[F") || desc.equals("[D")
                            || desc.equals("java/lang/String"))) {
                        return false;
                    }
                    break;
                }
                case DUP: case DUP_X1: case DUP_X2: case DUP2: case DUP2_X1: case DUP2_X2:
                case SWAP: case POP: case POP2: case NOP:
                case AASTORE: case IASTORE: case FASTORE: case DASTORE: case LASTORE:
                case BASTORE: case CASTORE: case SASTORE:
                    break;
                default:
                    return false;                                            
            }
        }
        return true;
    }

                                                                                      
    private static InsnList neutralize(InsnList list, Exists exists) {
        for (AbstractInsnNode insn : list.toArray()) {
            if (insn.getOpcode() == PUTSTATIC) {
                FieldInsnNode fin = (FieldInsnNode) insn;
                                                                               
                boolean cat2 = "J".equals(fin.desc) || "D".equals(fin.desc);
                boolean preExisting = exists.exists(fin.name, fin.desc, false)
                                                                                             
                                                                                                       
                        ;
                if (preExisting) {
                    list.set(insn, new InsnNode(cat2 ? POP2 : POP));
                }
            }
        }
        return list;
    }

    private static boolean hasField(ClassNode cn, String name) {
        for (FieldNode f : cn.fields) if (f.name.equals(name)) return true;
        return false;
    }

    private static boolean hasMethod(ClassNode cn, String name, String desc) {
        for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return true;
        return false;
    }

                                                                                      
    static String manualCommonSuper(String type1, String type2, ClassBytes cb) {
        if (type1.equals(type2)) return type1;
        Set<String> chain1 = superChain(type1, cb);
        Set<String> chain2 = superChain(type2, cb);
        if (chain1.contains(type2)) return type2;
        if (chain2.contains(type1)) return type1;
                                                       
        for (String c1 : chain1) {
            if (chain2.contains(c1) && isClass(c1, cb)) return c1;
        }
                                                                                        
        return "java/lang/Object";
    }

    private static boolean isClass(String internal, ClassBytes cb) {
        byte[] b = cb.bytes(internal);
        if (b == null) return true;                                              
        return (b[0] & 0xFF) == 0xCA && (readU2(b, 0) & 0x0200) == 0;                     
    }

    private static int readU2(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

                                                                       
    static Set<String> superChain(String internal, ClassBytes cb) {
        Set<String> out = new java.util.LinkedHashSet<String>();
        collect(internal, cb, out, 0);
        return out;
    }

    private static void collect(String internal, ClassBytes cb, Set<String> out, int depth) {
        if (internal == null || depth > 24 || !out.add(internal)) return;
        byte[] b = cb.bytes(internal);
        if (b == null) return;
        try {
            ClassReader r = new ClassReader(b);
            String sup = r.getSuperName();
            collect(sup, cb, out, depth + 1);
            for (String itf : r.getInterfaces()) collect(itf, cb, out, depth + 1);
        } catch (Throwable ignored) {
        }
    }
}
