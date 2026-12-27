package com.legacybridge.bridge;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;




public final class LegacyStationLookup {
    static final String METHOD = "legacybridge$stationLookup$v1";
    private static final String DESC = "()Ljava/lang/invoke/MethodHandles$Lookup;";
    private LegacyStationLookup() {}

    public static Set<String> declaredClasses(BabricBridge.BabricMod mod) {
        Set<String> names = new HashSet<>();
        if (!mod.applies()) return names;
        String main = "stationapi:event_bus";
        String side = main + "_" + FabricLoader.getInstance().getEnvironmentType().name().toLowerCase(Locale.ROOT);
        for (String key : List.of(main, side))
            for (String name : mod.entrypoints.getOrDefault(key, List.of()))
                if (name.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*"))
                    names.add(name.replace('.', '/'));
        return names;
    }



    public static byte[] transform(byte[] bytes, Set<String> declared) {
        if (declared.isEmpty()) return bytes;
        ClassReader reader = new ClassReader(bytes);
        if (!declared.contains(reader.getClassName())) return bytes;
        if ((reader.getAccess() & (Opcodes.ACC_INTERFACE | Opcodes.ACC_ANNOTATION | Opcodes.ACC_ABSTRACT)) != 0)
            return bytes;
        ClassWriter writer = new ClassWriter(reader, 0);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                      String signature, String[] exceptions) {
                if (METHOD.equals(name))
                    throw new IllegalArgumentException("Reserved StationAPI lookup method collision: " + reader.getClassName());
                return super.visitMethod(access, name, descriptor, signature, exceptions);
            }
            @Override public void visitEnd() {
                MethodVisitor m = super.visitMethod(Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
                        METHOD, DESC, null, null);
                m.visitCode();
                m.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/invoke/MethodHandles",
                        "lookup", DESC, false);
                m.visitInsn(Opcodes.ARETURN);
                m.visitMaxs(1, 0);
                m.visitEnd();
                super.visitEnd();
            }
        }, 0);
        return writer.toByteArray();
    }

    static MethodHandles.Lookup lookup(Class<?> type) throws ReflectiveOperationException {
        Method method = type.getDeclaredMethod(METHOD);
        if (!method.isSynthetic() || !Modifier.isStatic(method.getModifiers())
                || method.getReturnType() != MethodHandles.Lookup.class)
            throw new IllegalArgumentException("Invalid StationAPI lookup helper");
        method.setAccessible(true);
        MethodHandles.Lookup lookup = (MethodHandles.Lookup) method.invoke(null);
        if (lookup.lookupClass() != type || !lookup.hasFullPrivilegeAccess())
            throw new IllegalAccessException("StationAPI listener lacks full-privilege lookup");
        return lookup;
    }
}
