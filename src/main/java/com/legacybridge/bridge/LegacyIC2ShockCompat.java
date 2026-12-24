package com.legacybridge.bridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;
import org.objectweb.asm.*;

                                                                                
                                                                                  
public final class LegacyIC2ShockCompat {
    private LegacyIC2ShockCompat() {}

    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader=new ClassReader(bytes);
        if (!"ic2/EnergyNet".equals(reader.getClassName())) return bytes;
        ClassWriter writer=new ClassWriter(0);
        reader.accept(new ClassVisitor(Opcodes.ASM9,writer) {
            @Override
            public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] exceptions) {
                MethodVisitor mv=super.visitMethod(access,name,desc,sig,exceptions);
                if (!"onTick".equals(name)||!"()V".equals(desc)) return mv;
                return new MethodVisitor(Opcodes.ASM9,mv) {
                    @Override
                    public void visitMethodInsn(int opcode,String owner,String name,String desc,boolean itf) {
                        if (opcode==Opcodes.INVOKEVIRTUAL&&"ls".equals(owner)
                                &&"a".equals(name)&&"(Lsn;I)Z".equals(desc)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "com/legacybridge/bridge/LegacyIC2ShockCompat","shock",
                                    "(Lnet/minecraft/core/entity/Mob;Lnet/minecraft/core/entity/Entity;I)Z",false);
                        } else super.visitMethodInsn(opcode,owner,name,desc,itf);
                    }
                };
            }
        },0);
        return writer.toByteArray();
    }

                                                                        
                                                                          
    public static boolean shock(Mob target,Entity source,int damage) {
        if (damage<=0) return false;
        if (target instanceof Player) {
            Player player=(Player)target;
            ItemStack boots=player.inventory.armorInventory[0];
            if (boots!=null&&boots.stackSize>0&&boots.getItem()!=null
                    &&"ic2.ItemArmorRubBoots".equals(boots.getItem().getClass().getName())) return false;
        }
        return target.hurt(source,damage,DamageType.GENERIC);
    }
}
