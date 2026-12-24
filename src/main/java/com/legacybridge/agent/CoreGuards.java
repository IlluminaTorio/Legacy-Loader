package com.legacybridge.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

   
                                                                             
                                                                          
                                                                        
                                                                   
                                                                            
                                         
  
                
                                                                   
                                                                           
                                                                          
                                                             
                                                                         
                                                                         
                                                                       
                                                                          
                                                       
                                                                         
                                      
                                                                       
                                              
  
                                                                       
   
final class CoreGuards {

    private static final Set<String> GUARD_CLASSES = new HashSet<String>(Arrays.asList(
            "net/minecraft/core/world/World",
            "net/minecraft/core/entity/Mob",
            "net/minecraft/core/entity/Entity",
            "net/minecraft/core/world/chunk/Chunk",
            "net/minecraft/core/block/Block",
            "net/minecraft/core/block/BlockLogic"));

                                                           
    private static final List<String> GUARD_METHODS = Arrays.asList(
            "playSoundAtEntity", "playSoundEffect", "playSound",
            "playHurtSound", "playLivingSound", "onUnload");

                                                                               
    private static final List<String> NULL_TE_METHODS = Arrays.asList(
            "net/minecraft/core/world/World|setTileEntity");

                                                                           
                                                                         
                                                                      
                                                                 
    private static final List<String> DROP_ID_METHODS = Arrays.asList(
            "net/minecraft/core/entity/Entity|dropItem");

    private CoreGuards() {
    }

                                                                                                            
    static byte[] apply(String className, byte[] bytes, final ClassLoader loader) {
        if (!needsGuard(className)) return bytes;
        final com.legacybridge.agent.DonorMerger.ClassBytes cb =
                new com.legacybridge.agent.DonorMerger.ClassBytes() {
                    public byte[] bytes(String internalName) {
                        ClassLoader cl = loader != null ? loader : CoreGuards.class.getClassLoader();
                        try {
                            java.io.InputStream in = cl.getResourceAsStream(internalName + ".class");
                            if (in == null) return null;
                            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                            byte[] buf = new byte[8192];
                            int r;
                            while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
                            in.close();
                            return bos.toByteArray();
                        } catch (Throwable t) {
                            return null;
                        }
                    }
                };
        try {
            byte[] out = wrapTryCatch(className, bytes, cb);
            out = wrapNullTe(className, out, cb);
            out = wrapDropId(className, out, cb);
            if ("net/minecraft/core/block/Block".equals(className)) {
                out = teDispatchPatch(out, cb);
            }
                                                                                  
                                                                                   
                                                                                 
            if ("net/minecraft/core/block/BlockLogic".equals(className)) {
                out = logicCompat(out);
            }
            return out;
        } catch (Throwable t) {
            System.err.println("[LegacyAgent] coreguard failed for " + className + ": " + t);
            return bytes;
        }
    }

                                                                           
    static boolean needsGuard(String className) {
        return className != null && GUARD_CLASSES.contains(className);
    }

                                                                                

    private static byte[] wrapTryCatch(String cls, byte[] bytes, com.legacybridge.agent.DonorMerger.ClassBytes cb) {
        ClassNode cn = read(bytes);
        boolean changed = false;
        for (Object m : cn.methods.toArray()) {
            MethodNode mn = (MethodNode) m;
            if (!GUARD_METHODS.contains(mn.name)) continue;
            if (isWrapperCandidateInvalid(mn)) continue;
            String origName = mn.name;
            String rawName = origName + "$raw";
            if (hasRawTwin(cn, rawName, mn.desc)) continue;              
            mn.name = rawName;
            cn.methods.add(tryCatchWrapper(cn.name, mn, origName));
            changed = true;
        }
        return changed ? write(cn, cb) : bytes;
    }

                                                                              

    private static byte[] wrapNullTe(String cls, byte[] bytes, com.legacybridge.agent.DonorMerger.ClassBytes cb) {
        if (!NULL_TE_METHODS.contains(cls + "|setTileEntity")) return bytes;
        ClassNode cn = read(bytes);
        boolean changed = false;
        for (Object m : cn.methods.toArray()) {
            MethodNode mn = (MethodNode) m;
            if (!"setTileEntity".equals(mn.name)) continue;
            if (isWrapperCandidateInvalid(mn)) continue;
            if (hasRawTwin(cn, "setTileEntity$raw", mn.desc)) continue;              
            mn.name = "setTileEntity$raw";
            cn.methods.add(nullTeWrapper(cn.name, mn, "setTileEntity"));
            changed = true;
        }
        return changed ? write(cn, cb) : bytes;
    }

                                                                                

                                                                           
                                                                           
    private static byte[] wrapDropId(String cls, byte[] bytes, com.legacybridge.agent.DonorMerger.ClassBytes cb) {
        if (!DROP_ID_METHODS.contains(cls + "|dropItem")) return bytes;
        ClassNode cn = read(bytes);
        boolean changed = false;
        for (Object m : cn.methods.toArray()) {
            MethodNode mn = (MethodNode) m;
            if (!"dropItem".equals(mn.name)) continue;
            Type[] args = Type.getArgumentTypes(mn.desc);
            if (args.length < 2 || args[0].getSort() != Type.INT || args[1].getSort() != Type.INT) continue;
            if (isWrapperCandidateInvalid(mn)) continue;
            String rawName = "dropItem$raw";
            if (hasRawTwin(cn, rawName, mn.desc)) continue;              
            mn.name = rawName;
            cn.methods.add(dropIdWrapper(cn.name, mn, "dropItem"));
            changed = true;
        }
        return changed ? write(cn, cb) : bytes;
    }

                                                                                        
    private static MethodNode dropIdWrapper(String owner, MethodNode raw, String origName) {
        MethodNode w = new MethodNode(raw.access, origName, raw.desc, raw.signature, null);
        Type[] args = Type.getArgumentTypes(raw.desc);
        w.visitCode();
        w.visitVarInsn(Opcodes.ALOAD, 0);
        int slot = 1;
        for (Type arg : args) {
            w.visitVarInsn(arg.getOpcode(Opcodes.ILOAD), slot);
            slot += arg.getSize();
        }
        StringBuilder desc = new StringBuilder("(L").append(owner).append(";II");
        if (args.length >= 3 && args[2].getSort() == Type.FLOAT) desc.append("F");
        desc.append(")Lnet/minecraft/core/entity/EntityItem;");
        w.visitMethodInsn(Opcodes.INVOKESTATIC,
                "com/legacybridge/bridge/LegacyEntityBridge", "dropItemSafe",
                desc.toString(), false);
        w.visitInsn(Opcodes.ARETURN);
        w.visitMaxs(slot + 2, slot);
        w.visitEnd();
        return w;
    }

                                                                                  

       
                             
                                    
                                                                                
              
                                    
                                                                                
                                
                                                    
               
       
    private static byte[] teDispatchPatch(byte[] bytes, com.legacybridge.agent.DonorMerger.ClassBytes cb) {
        ClassNode cn = read(bytes);
        int patched = 0;
        for (Object m : cn.methods.toArray()) {
            MethodNode mn = (MethodNode) m;
            if (!"onPlacedByWorld".equals(mn.name) || mn.instructions == null) continue;
            if (hasBridgeCall(mn)) continue;              
            AbstractInsnNode[] insns = mn.instructions.toArray();
            for (int i = 0; i + 3 < insns.length; i++) {
                if (!(insns[i] instanceof FieldInsnNode)) continue;
                FieldInsnNode fin = (FieldInsnNode) insns[i];
                if (!"entitySupplier".equals(fin.name)) continue;
                if (!(insns[i + 1] instanceof MethodInsnNode)) continue;
                MethodInsnNode get = (MethodInsnNode) insns[i + 1];
                if (get.getOpcode() != Opcodes.INVOKEINTERFACE
                        || !"get".equals(get.name)
                        || !get.owner.contains("Supplier")) continue;
                if (!(insns[i + 2] instanceof TypeInsnNode)
                        || ((TypeInsnNode) insns[i + 2]).getOpcode() != Opcodes.CHECKCAST) continue;
                if (!(insns[i + 3] instanceof MethodInsnNode)) continue;
                MethodInsnNode setTe = (MethodInsnNode) insns[i + 3];
                if (!"setTileEntity".equals(setTe.name)) continue;
                AbstractInsnNode prev = insns[i].getPrevious();
                if (!(prev instanceof VarInsnNode) || ((VarInsnNode) prev).var != 0) continue;

                Type[] params = Type.getArgumentTypes(mn.desc);
                if (params.length < 2) continue;
                int stash = 1;
                for (Type p : params) stash += p.getSize();
                String bridgeDesc = "(" + params[0].getDescriptor()
                        + params[1].getDescriptor()
                        + "Lnet/minecraft/core/block/Block;)"
                        + "Lnet/minecraft/core/block/entity/TileEntity;";

                LabelNode skip = new LabelNode();
                InsnList repl = new InsnList();
                repl.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                        "com/legacybridge/bridge/LegacyBlockBridge",
                        "supplyTileEntity", bridgeDesc, false));
                repl.add(new VarInsnNode(Opcodes.ASTORE, stash));
                repl.add(new VarInsnNode(Opcodes.ALOAD, stash));
                repl.add(new JumpInsnNode(Opcodes.IFNULL, skip));
                repl.add(new VarInsnNode(Opcodes.ALOAD, 1));
                repl.add(new VarInsnNode(Opcodes.ALOAD, 2));
                repl.add(new VarInsnNode(Opcodes.ALOAD, stash));
                repl.add(setTe.clone(null));
                repl.add(skip);

                AbstractInsnNode anchor = insns[i].getPrevious();
                mn.instructions.remove(insns[i + 3]);
                mn.instructions.remove(insns[i + 2]);
                mn.instructions.remove(insns[i + 1]);
                mn.instructions.remove(insns[i]);
                mn.instructions.insert(anchor, repl);
                patched++;
                break;
            }
        }
        if (patched > 0) {
            System.out.println("[LegacyAgent] coreguard: TE dispatch patched onPlacedByWorld x" + patched);
            return write(cn, cb);
        }
        return bytes;
    }

    private static boolean hasBridgeCall(MethodNode mn) {
        for (AbstractInsnNode n : mn.instructions.toArray()) {
            if (n instanceof MethodInsnNode) {
                MethodInsnNode c = (MethodInsnNode) n;
                if (c.getOpcode() == Opcodes.INVOKESTATIC
                        && c.owner.equals("com/legacybridge/bridge/LegacyBlockBridge")) return true;
            }
        }
        return false;
    }

                                                                                

    private static boolean isWrapperCandidateInvalid(MethodNode mn) {
        if (mn.name.endsWith("$raw")) return true;
        if ((mn.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0) return true;
        return mn.instructions == null || mn.instructions.size() == 0;
    }

    private static boolean hasRawTwin(ClassNode cn, String rawName, String desc) {
        for (Object o : cn.methods) {
            MethodNode other = (MethodNode) o;
            if (other.name.equals(rawName) && other.desc.equals(desc)) return true;
        }
        return false;
    }

    private static ClassNode read(byte[] bytes) {
        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);
        return cn;
    }

    private static byte[] write(ClassNode cn, final com.legacybridge.agent.DonorMerger.ClassBytes cb) {
                                                                           
                                                                              
                                                                             
                                                                         
                                                                       
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES) {
            @Override
            protected String getCommonSuperClass(String type1, String type2) {
                return DonorMerger.manualCommonSuper(type1, type2, cb);
            }
        };
        cn.accept(cw);
        return cw.toByteArray();
    }

                                                                               
    private static MethodNode tryCatchWrapper(String owner, MethodNode raw, String origName) {
        MethodNode w = new MethodNode(raw.access, origName, raw.desc, raw.signature, null);
        Type[] args = Type.getArgumentTypes(raw.desc);
        Type ret = Type.getReturnType(raw.desc);
        boolean isStatic = (raw.access & Opcodes.ACC_STATIC) != 0;
        w.visitCode();
        Label start = new Label(), end = new Label(), handler = new Label();
        w.visitTryCatchBlock(start, end, handler, "java/lang/Throwable");
        w.visitLabel(start);
        int slot = 0;
        if (!isStatic) { w.visitVarInsn(Opcodes.ALOAD, 0); slot = 1; }
        for (Type arg : args) {
            w.visitVarInsn(arg.getOpcode(Opcodes.ILOAD), slot);
            slot += arg.getSize();
        }
        w.visitMethodInsn(isStatic ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL,
                owner, raw.name, raw.desc, false);
        w.visitInsn(ret.getOpcode(Opcodes.IRETURN));
        w.visitLabel(end);
        w.visitLabel(handler);
        w.visitInsn(Opcodes.POP);
        defaultReturn(w, ret);
        w.visitMaxs(slot + 2, slot);
        w.visitEnd();
        return w;
    }

                                                                                      
    private static MethodNode nullTeWrapper(String owner, MethodNode raw, String origName) {
        MethodNode w = new MethodNode(raw.access, origName, raw.desc, raw.signature, null);
        Type[] args = Type.getArgumentTypes(raw.desc);
        Type ret = Type.getReturnType(raw.desc);
        boolean isStatic = (raw.access & Opcodes.ACC_STATIC) != 0;
        java.util.List<Integer> teSlots = new java.util.ArrayList<Integer>();
        int slot = isStatic ? 0 : 1;
        for (Type a : args) {
            if ("Lnet/minecraft/core/block/entity/TileEntity;".equals(a.getDescriptor())) {
                teSlots.add(slot);
            }
            slot += a.getSize();
        }
        w.visitCode();
        Label skip = new Label();
        for (int s : teSlots) {
            w.visitVarInsn(Opcodes.ALOAD, s);
            w.visitJumpInsn(Opcodes.IFNULL, skip);
        }
        slot = 0;
        if (!isStatic) { w.visitVarInsn(Opcodes.ALOAD, 0); slot = 1; }
        for (Type arg : args) {
            w.visitVarInsn(arg.getOpcode(Opcodes.ILOAD), slot);
            slot += arg.getSize();
        }
        w.visitMethodInsn(isStatic ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL,
                owner, raw.name, raw.desc, false);
        w.visitInsn(ret.getOpcode(Opcodes.IRETURN));
        w.visitLabel(skip);
        defaultReturn(w, ret);
        w.visitMaxs(slot + 2, slot);
        w.visitEnd();
        return w;
    }

    private static void defaultReturn(MethodNode w, Type ret) {
        switch (ret.getSort()) {
            case Type.VOID: w.visitInsn(Opcodes.RETURN); break;
            case Type.LONG: w.visitInsn(Opcodes.LCONST_0); w.visitInsn(Opcodes.LRETURN); break;
            case Type.FLOAT: w.visitInsn(Opcodes.FCONST_0); w.visitInsn(Opcodes.FRETURN); break;
            case Type.DOUBLE: w.visitInsn(Opcodes.DCONST_0); w.visitInsn(Opcodes.DRETURN); break;
            case Type.OBJECT: case Type.ARRAY:
                w.visitInsn(Opcodes.ACONST_NULL); w.visitInsn(Opcodes.ARETURN); break;
            default: w.visitInsn(Opcodes.ICONST_0); w.visitInsn(Opcodes.IRETURN); break;
        }
    }

                                                                                        
      
                                                                            
                                                                
                                                               
                                                                             
                                                                           
                                                                              
                                                                      
                                   
      
                                                                             
                                                                         
                                                                         
                                                                               
                                                 

    private static final String LOGIC_CLASS = "net/minecraft/core/block/BlockLogic";
                                                                                  
    private static final String TILE_POSC = "net/minecraft/core/world/pos/TilePos";

                                                                                   
    private static final String[][] LOGIC_FORWARDS = {
        {"updateTick", "(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Ljava/util/Random;Z)V", "1"},
        {"animationTick", "(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Ljava/util/Random;)V", "0"},
        {"collidesWithEntity", "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z",
         "(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z", "0"},
        {"isClimbable", "(Lnet/minecraft/core/world/World;III)Z",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z", "0"},
        {"getPistonPushReaction", "(Lnet/minecraft/core/world/World;III)I",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)I", "0"},
        {"getAmbientOcclusionStrength", "(Lnet/minecraft/core/world/WorldSource;III)F",
         "(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)F", "0"},
        {"getBoundingVolume", "(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/util/phys/BoundingVolume;",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/util/phys/BoundingVolume;", "0"},
        {"getSupport", "(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/block/support/ISupport;",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/block/support/ISupport;", "0"},
        {"renderAsNormalBlockOnCondition", "(Lnet/minecraft/core/world/WorldSource;III)Z",
         "(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)Z", "0"},
        {"triggerEvent", "(Lnet/minecraft/core/world/World;IIIII)V",
         "(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;II)V", "0"},
    };

                                                                          
    private static byte[] logicCompat(byte[] bytes) {
        ClassNode cn = read(bytes);
        int added = 0;
        for (String[] f : LOGIC_FORWARDS) {
            boolean exists = false;
            for (MethodNode m : cn.methods) {
                if (f[0].equals(m.name) && f[1].equals(m.desc)) { exists = true; break; }
            }
            if (exists) continue;
            cn.methods.add(genLogicForward(cn.name, f[0], f[1], f[2], "1".equals(f[3])));
            added++;
        }
        if (added == 0) return bytes;
        System.out.println("[LegacyAgent] BlockLogic compat: +" + added
                        + " b1.7.3-signature overloads (super.updateTick et al)");
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }

                                                                         
    private static int[] argSlots(String desc) {
        Type[] at = Type.getArgumentTypes(desc);
        int[] slots = new int[at.length];
        int s = 1;
        for (int i = 0; i < at.length; i++) {
            slots[i] = s;
            s += at[i].getSize();
        }
        return slots;
    }

       
                                                                     
                                                              
                                                                             
                                                                       
       
    private static MethodNode genLogicForward(String owner, String name, String oldDesc,
                    String newDesc, boolean pushTrue) {
        MethodNode mn = new MethodNode(Opcodes.ACC_PUBLIC, name, oldDesc, null, null);
        InsnList il = mn.instructions;
        int[] slots = argSlots(oldDesc);
        Type[] at = Type.getArgumentTypes(oldDesc);
                                                                            
        int triple = -1;
        for (int j = 1; j + 2 < at.length; j++) {
            if (at[j - 1].getSort() == Type.OBJECT
                            && at[j].getSort() == Type.INT
                            && at[j + 1].getSort() == Type.INT
                            && at[j + 2].getSort() == Type.INT) {
                triple = j;
                break;
            }
        }
        if (triple < 0) throw new IllegalStateException("no III triple in " + oldDesc);
        il.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (int i = 0; i < triple; i++) {
            il.add(new VarInsnNode(at[i].getOpcode(Opcodes.ILOAD), slots[i]));
        }
        il.add(new TypeInsnNode(Opcodes.NEW, TILE_POSC));
        il.add(new InsnNode(Opcodes.DUP));
        il.add(new VarInsnNode(Opcodes.ILOAD, slots[triple]));
        il.add(new VarInsnNode(Opcodes.ILOAD, slots[triple + 1]));
        il.add(new VarInsnNode(Opcodes.ILOAD, slots[triple + 2]));
        il.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, TILE_POSC, "<init>", "(III)V", false));
        for (int i = triple + 3; i < at.length; i++) {
            il.add(new VarInsnNode(at[i].getOpcode(Opcodes.ILOAD), slots[i]));
        }
        if (pushTrue) il.add(new InsnNode(Opcodes.ICONST_1));
        il.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, owner, name, newDesc, false));
        Type ret = Type.getReturnType(newDesc);
        il.add(new InsnNode(ret.getOpcode(Opcodes.IRETURN)));
        mn.maxStack = 8;
        mn.maxLocals = 16;
        return mn;
    }
}
